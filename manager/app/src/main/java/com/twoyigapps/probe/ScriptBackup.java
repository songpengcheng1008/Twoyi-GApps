package com.twoyigapps.probe;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

/** Canonical, bounded, non-executable script archive. No extraction or root import. */
final class ScriptBackup {
    static final int LIMIT=256*1024, MAX_RECORDS=50;
    static final String EXT=".twybackup";
    static final class Archive {
        final String version, digest;
        private final byte[] raw;
        private Archive(String version, byte[] raw) {this.version=version;this.raw=raw.clone();this.digest=hash(raw);}
        byte[] bytes(){return raw.clone();}
        String filename(){return "Core-"+version+"-"+digest+EXT;}
        String label(){return version+" · "+digest.substring(0,12);}
    }
    static byte[] read(InputStream in) throws IOException {
        if(in==null)throw new IOException("missing input");
        ByteArrayOutputStream out=new ByteArrayOutputStream(); byte[] buf=new byte[4096];int n;
        while((n=in.read(buf))!=-1){if(n==0){int c=in.read();if(c==-1)break;if(out.size()==LIMIT)throw new IOException("size");out.write(c);}else{if(n>LIMIT-out.size())throw new IOException("size");out.write(buf,0,n);}}
        if(out.size()==0)throw new IOException("empty");return out.toByteArray();
    }
    static String hash(byte[] b) {
        try{StringBuilder s=new StringBuilder();for(byte x:MessageDigest.getInstance("SHA-256").digest(b)){int v=x&255;s.append("0123456789abcdef".charAt(v>>4)).append("0123456789abcdef".charAt(v&15));}return s.toString();}
        catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}
    }
    static Archive inspect(byte[] raw) throws IOException {
        if(raw==null||raw.length==0||raw.length>LIMIT)throw new IOException("size");
        for(byte b:raw)if(b!=10&&(b<32||b>126))throw new IOException("encoding");
        String[] l=new String(raw,StandardCharsets.US_ASCII).split("\n",-1);
        int count=BackupPins.NAMES.length;
        if(l.length!=count+4||!l[0].equals("TWY-BACKUP/1")||!l[count+2].equals("END")||!l[count+3].isEmpty())throw new IOException("format");
        boolean rc=l[1].equals("version=rc1");if(!rc&&!l[1].equals("version=final"))throw new IOException("version");
        String[] pins=rc?BackupPins.RC1:BackupPins.FINAL;
        for(int i=0;i<count;i++){
            String name=BackupPins.NAMES[i], prefix=name+"=";if(!l[i+2].startsWith(prefix))throw new IOException("member");
            String encoded=l[i+2].substring(prefix.length());byte[] content;
            try{content=Base64.getDecoder().decode(encoded);}catch(IllegalArgumentException e){throw new IOException("base64");}
            if(content.length==0||content.length>65536||!Base64.getEncoder().encodeToString(content).equals(encoded))throw new IOException("encoding");
            String h=hash(content);
            if(!h.equals(pins[i])&&!(name.equals("prepare.sh")&&Arrays.asList(BackupPins.PREPARE).contains(h)))throw new IOException("untrusted content");
        }
        return new Archive(rc?"v1.0.1-RC1":"v1.0.1",raw);
    }
    static Archive fromRoot(Probe.Result r)throws IOException {
        if(r.exit!=0||r.timeout||r.truncated)throw new IOException("root result");
        return inspect(r.output.getBytes(StandardCharsets.UTF_8));
    }
    static Archive capture()throws Exception{return fromRoot(Probe.runBounded(new String[]{"su","-c",BackendScript.independentBackup()},60000,LIMIT));}
    static final class Entry {
        final String filename, label; final boolean valid;
        Entry(String filename,String label,boolean valid){this.filename=filename;this.label=label;this.valid=valid;}
    }
    /** App-private vault only. All callers serialized on a single worker. */
    static final class Vault {
        private final Path dir;
        Vault(File parent)throws IOException{
            dir=parent.toPath().resolve("script-backups-v1");
            if(!Files.exists(dir,LinkOption.NOFOLLOW_LINKS))Files.createDirectory(dir);
            if(!Files.isDirectory(dir,LinkOption.NOFOLLOW_LINKS))throw new IOException("vault");
        }
        private Path path(String filename)throws IOException{
            if(filename==null||!filename.matches("Core-v1\\.0\\.1(?:-RC1)?-[a-f0-9]{64}\\.twybackup"))throw new IOException("name");return dir.resolve(filename);
        }
        Archive load(String name)throws IOException{
            Path p=path(name);if(!Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS))throw new IOException("file");
            try(InputStream in=Files.newInputStream(p,LinkOption.NOFOLLOW_LINKS)){Archive a=inspect(read(in));if(!name.equals(a.filename()))throw new IOException("digest");return a;}
        }
        List<Entry> list()throws IOException{
            List<Entry> entries=new ArrayList<>();
            try(DirectoryStream<Path> files=Files.newDirectoryStream(dir,"*"+EXT)){
                for(Path p:files){if(entries.size()>=MAX_RECORDS)throw new IOException("vault limit");String name=p.getFileName().toString();try{Archive a=load(name);entries.add(new Entry(name,a.label(),true));}catch(IOException e){entries.add(new Entry(name,"损坏或未知备份（已保留）",false));}}
            }
            entries.sort(Comparator.comparing(e->e.filename));return entries;
        }
        boolean save(Archive a)throws IOException{
            // Revalidate input; a duplicate must still match its filename and content.
            a=inspect(a.bytes());Path p=path(a.filename());
            if(Files.exists(p,LinkOption.NOFOLLOW_LINKS)){if(!Arrays.equals(load(a.filename()).bytes(),a.bytes()))throw new IOException("existing mismatch");return false;}
            if(list().size()>=MAX_RECORDS)throw new IOException("vault full");
            Path tmp=Files.createTempFile(dir,".pending-",".tmp");
            try{try(FileOutputStream out=new FileOutputStream(tmp.toFile())){out.write(a.bytes());out.getFD().sync();}
                try(InputStream in=Files.newInputStream(tmp)){if(!Arrays.equals(inspect(read(in)).bytes(),a.bytes()))throw new IOException("readback");}
                // Same directory, atomic publication by the sole app worker; never replace existing archives.
                if(Files.exists(p,LinkOption.NOFOLLOW_LINKS))throw new IOException("existing file");
                Files.move(tmp,p);load(a.filename());return true;
            }finally{Files.deleteIfExists(tmp);}
        }
    }
}
