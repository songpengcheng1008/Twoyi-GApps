package com.twoyigapps.probe;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

public final class ScriptBackupTest {
    static int passed;
    interface Checked {void run()throws Exception;}
    static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);passed++;}
    static void reject(Checked c,String msg)throws Exception{try{c.run();throw new AssertionError(msg);}catch(IOException expected){passed++;}}
    static byte[] bytes(String s){return s.getBytes(StandardCharsets.US_ASCII);}
    static byte[] sample(String v)throws Exception{
        StringBuilder b=new StringBuilder("TWY-BACKUP/1\nversion="+v+"\n");
        try(ZipFile z=new ZipFile("fixtures/Beta2-Manager.zip")){
            for(String n:BackupPins.NAMES){try(InputStream in=z.getInputStream(z.getEntry("candidates/"+v+"/"+n))){b.append(n).append('=').append(Base64.getEncoder().encodeToString(in.readAllBytes())).append('\n');}}
        }
        return bytes(b.append("END\n").toString());
    }
    public static void main(String[] args)throws Exception{
        byte[] rc=sample("rc1"), fin=sample("final");String r=new String(rc,StandardCharsets.US_ASCII);
        ScriptBackup.Archive a=ScriptBackup.inspect(rc), b=ScriptBackup.inspect(fin);
        check(a.version.equals("v1.0.1-RC1"),"rc1");check(b.version.equals("v1.0.1"),"final");check(!a.digest.equals(b.digest),"digest");check(Arrays.equals(a.bytes(),rc),"roundtrip");
        byte[] copy=a.bytes();copy[0]=0;check(a.bytes()[0]=='T',"defensive copy");
        reject(()->ScriptBackup.inspect(new byte[0]),"empty");reject(()->ScriptBackup.inspect(new byte[ScriptBackup.LIMIT+1]),"oversize");
        reject(()->ScriptBackup.inspect(bytes(r.replace("TWY-BACKUP/1","TWY-BACKUP/2"))),"protocol");
        reject(()->ScriptBackup.inspect(bytes(r.replace("version=rc1","version=other"))),"unknown version");
        reject(()->ScriptBackup.inspect(bytes(r.replace("version=rc1","version=final"))),"wrong version");
        reject(()->ScriptBackup.inspect(bytes(r.replaceFirst("action.sh=","../action.sh="))),"traversal");
        reject(()->ScriptBackup.inspect(bytes(r.replaceFirst("action.sh=","gsf.sh="))),"duplicate");
        reject(()->ScriptBackup.inspect(bytes(r.replaceFirst("action.sh=[^\n]*\n",""))),"missing");
        reject(()->ScriptBackup.inspect(bytes(r.replaceFirst("action.sh=[^\n]*","action.sh=YQ=="))),"tamper");
        reject(()->ScriptBackup.inspect(bytes(r.replaceFirst("action.sh=[^\n]*","action.sh=!!!"))),"base64");
        reject(()->ScriptBackup.inspect(bytes(r.replaceFirst("action.sh=[^\n]*","action.sh="))),"empty member");
        reject(()->ScriptBackup.inspect(bytes(r+"extra\n")),"trailing");
        reject(()->ScriptBackup.inspect(bytes(r.substring(0,r.length()-1))),"truncated");
        reject(()->ScriptBackup.inspect(bytes(r.replace("END\n","account=private\nEND\n"))),"extra data");
        reject(()->ScriptBackup.inspect(bytes(r.replace("\n","\r\n"))),"noncanonical");
        reject(()->ScriptBackup.inspect(bytes(r.replaceFirst("action.sh=[^\n]*","action.sh="+"A".repeat(90000)))),"entry size");
        reject(()->ScriptBackup.read(new ByteArrayInputStream(new byte[ScriptBackup.LIMIT+1])),"bounded stream");
        reject(()->ScriptBackup.read(null),"missing stream");
        check(ScriptBackup.fromRoot(new Probe.Result(0,r,false,false)).digest.equals(a.digest),"root success");
        reject(()->ScriptBackup.fromRoot(new Probe.Result(1,r,false,false)),"exit");
        reject(()->ScriptBackup.fromRoot(new Probe.Result(0,r,true,false)),"timeout");
        reject(()->ScriptBackup.fromRoot(new Probe.Result(0,r,false,true)),"truncation");
        reject(()->ScriptBackup.fromRoot(new Probe.Result(0,"log\n"+r,false,false)),"unexpected output");
        Path parent=Files.createTempDirectory("backup-test");
        try{
            ScriptBackup.Vault v=new ScriptBackup.Vault(parent.toFile());check(v.list().isEmpty(),"empty list");check(v.save(a),"create");check(!v.save(a),"dedup");check(v.save(b),"other version");check(v.list().size()==2,"list");
            v=new ScriptBackup.Vault(parent.toFile());check(v.list().size()==2,"reopen");check(Arrays.equals(v.load(a.filename()).bytes(),rc),"reopen bytes");
            final ScriptBackup.Vault reopened=v;reject(()->reopened.load("../x"),"path reject");
            Path file=parent.resolve("script-backups-v1").resolve(a.filename());Files.write(file,bytes("bad"));
            check(v.list().stream().filter(e->!e.valid).count()==1,"bad listed");reject(()->reopened.load(a.filename()),"bad read");reject(()->reopened.save(a),"bad not overwritten");check(Files.readString(file).equals("bad"),"bad preserved");
            Files.delete(file);Files.createSymbolicLink(file,parent.resolve("script-backups-v1").resolve(b.filename()));reject(()->reopened.load(a.filename()),"symlink");reject(()->reopened.save(a),"symlink no overwrite");check(Files.isSymbolicLink(file),"symlink preserved");
            check(v.list().size()==2,"list still available");
        }finally{try(java.util.stream.Stream<Path> paths=Files.walk(parent)){for(Path p:paths.sorted(Comparator.reverseOrder()).toArray(Path[]::new))Files.deleteIfExists(p);}}
        System.out.println(passed+"/"+passed+" ScriptBackup checks PASS");
    }
}
