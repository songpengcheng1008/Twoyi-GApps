package com.twoyigapps.probe;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.zip.*;

/** Bounded offline inspection; only exact trusted bytes may select a fixed transaction route. */
final class UpgradePackage {
    private static final int MAX_ARCHIVE=256*1024, MAX_ENTRY=64*1024, MAX_MANIFEST=4096, MAX_FILES=10;
    private static final Set<String> ALLOWED=Collections.unmodifiableSet(new HashSet<>(Arrays.asList("action.sh","module.prop","prepare.sh","boot-completed.sh","common.sh","gsf.sh","post-fs-data.sh","recover.sh","service.sh","verify.sh")));
    enum Code { PASS, SIZE, ZIP, MANIFEST, PATH, DUPLICATE, PAYLOAD, UNTRUSTED, IO }
    static final class Result {
        final Code code;
        final UpgradePlan plan;
        Result(Code code){if(code==Code.PASS)throw new IllegalArgumentException("PASS requires verified plan");this.code=code;this.plan=null;}
        private Result(UpgradePlan plan){this.code=Code.PASS;this.plan=Objects.requireNonNull(plan);}
        String display(){return switch(code){
            case PASS -> "升级包离线校验通过\n协议：TWY-UPGRADE/1\n目标组件：Core\n来源版本：v1.0.1-RC1\n目标版本：v1.0.1\n差异文件：3\n可信整包 SHA-256：匹配\n仅确认包内容；未检测当前设备适用性，未安装、解压或执行任何脚本。";
            case SIZE -> "拒绝：文件超过大小限制或为空。";
            case ZIP -> "拒绝：归档结构不符合协议。";
            case MANIFEST -> "拒绝：清单格式或版本不受支持。";
            case PATH -> "拒绝：归档包含不允许的路径或文件。";
            case DUPLICATE -> "拒绝：归档存在重复成员。";
            case PAYLOAD -> "拒绝：差异文件缺失、大小或哈希不匹配。";
            case UNTRUSTED -> "拒绝：升级包不在应用内置可信清单中。";
            case IO -> "校验未完成：文件读取失败。";
        };}
    }
    private static class Reject extends Exception {final Code code; Reject(Code code){this.code=code;}}
    private static void require(boolean valid,Code code)throws Reject{if(!valid)throw new Reject(code);}
    private static byte[] read(InputStream in,int max)throws IOException,Reject{
        ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[4096];int n;
        while((n=in.read(buf))!=-1){if(n==0){int one=in.read();if(one==-1)break;require(out.size()<max,Code.SIZE);out.write(one);continue;}require(n<=max-out.size(),Code.SIZE);out.write(buf,0,n);}return out.toByteArray();
    }
    private static String hash(byte[] b){try{byte[] h=MessageDigest.getInstance("SHA-256").digest(b);StringBuilder s=new StringBuilder();for(byte x:h){int v=x&255;s.append("0123456789abcdef".charAt(v>>4)).append("0123456789abcdef".charAt(v&15));}return s.toString();}catch(NoSuchAlgorithmException e){throw new AssertionError(e);}}
    private static boolean version(String s){return s.matches("v[0-9]{1,5}\\.[0-9]{1,5}\\.[0-9]{1,5}(-[A-Za-z0-9]{1,16})?");}
    static Result inspect(InputStream input){
        if(input==null)return new Result(Code.IO);
        try{
            byte[] raw=read(input,MAX_ARCHIVE);require(raw.length>0,Code.SIZE);
            Map<String,byte[]> entries=new LinkedHashMap<>();
            try(ZipInputStream zip=new ZipInputStream(new ByteArrayInputStream(raw))){
                ZipEntry e;while((e=zip.getNextEntry())!=null){String name=e.getName();
                    require(!entries.containsKey(name),Code.DUPLICATE);
                    require(entries.size()<MAX_FILES+1,Code.SIZE);
                    require(!e.isDirectory()&&(name.equals("manifest.txt")||name.startsWith("payload/")&&ALLOWED.contains(name.substring(8))),Code.PATH);
                    require(e.getMethod()==ZipEntry.STORED&&e.getSize()>=0&&e.getSize()<=MAX_ENTRY,Code.ZIP);
                    require(!entries.isEmpty()||name.equals("manifest.txt"),Code.ZIP);
                    byte[] data=read(zip,name.equals("manifest.txt")?MAX_MANIFEST:MAX_ENTRY);
                    require(data.length==e.getSize(),Code.PAYLOAD);zip.closeEntry();entries.put(name,data);
                }
            }catch(ZipException|IllegalArgumentException ex){throw new Reject(Code.ZIP);}
            require(entries.containsKey("manifest.txt"),Code.MANIFEST);
            byte[] m=entries.remove("manifest.txt");for(byte b:m)require(b==9||b==10||b>=32&&b<=126,Code.MANIFEST);
            String manifest=new String(m,StandardCharsets.US_ASCII);require(manifest.endsWith("\n"),Code.MANIFEST);
            String[] lines=manifest.substring(0,manifest.length()-1).split("\n",-1);
            require(lines.length>=5&&lines.length<=4+MAX_FILES&&lines[0].equals("TWY-UPGRADE/1")&&lines[1].equals("component=core")&&lines[2].startsWith("from=")&&lines[3].startsWith("to="),Code.MANIFEST);
            String from=lines[2].substring(5),to=lines[3].substring(3);require(version(from)&&version(to)&&!from.equals(to),Code.MANIFEST);
            Set<String> seen=new HashSet<>();String previous="";
            for(int i=4;i<lines.length;i++){
                require(lines[i].startsWith("file="),Code.MANIFEST);String[] f=lines[i].substring(5).split("\t",-1);
                require(f.length==4,Code.MANIFEST);require(ALLOWED.contains(f[0]),Code.PATH);require(seen.add(f[0]),Code.DUPLICATE);
                require(previous.compareTo(f[0])<0,Code.MANIFEST);previous=f[0];
                require(f[1].matches("[1-9][0-9]{0,4}")&&f[2].matches("[a-f0-9]{64}")&&f[3].matches("[a-f0-9]{64}")&&!f[2].equals(f[3]),Code.MANIFEST);
                byte[] p=entries.get("payload/"+f[0]);require(p!=null&&p.length==Integer.parseInt(f[1])&&hash(p).equals(f[3]),Code.PAYLOAD);
            }
            require(seen.size()==entries.size(),Code.PAYLOAD);
            // Exact archive pin also covers central directory, CRC metadata, trailing bytes and source hashes.
            UpgradePlan plan=UpgradePlan.lookup(hash(raw),from,to);
            require(plan!=null,Code.UNTRUSTED);
            return new Result(plan);
        }catch(Reject e){return new Result(e.code);}catch(IOException|RuntimeException e){return new Result(Code.IO);}
    }
}
