package com.twoyigapps.probe;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.*;
final class UpgradePackageTest {
 static int n;
 static void expect(byte[] b,UpgradePackage.Code code){UpgradePackage.Result r=UpgradePackage.inspect(new ByteArrayInputStream(b));if(r.code!=code)throw new AssertionError("expected "+code+" actual "+r.code);n++;}
 static Map<String,byte[]> entries(byte[] b)throws Exception{Map<String,byte[]> m=new LinkedHashMap<>();try(ZipInputStream z=new ZipInputStream(new ByteArrayInputStream(b))){ZipEntry e;while((e=z.getNextEntry())!=null)m.put(e.getName(),z.readAllBytes());}return m;}
 static byte[] zip(Map<String,byte[]> m,boolean stored)throws Exception{ByteArrayOutputStream o=new ByteArrayOutputStream();try(ZipOutputStream z=new ZipOutputStream(o)){for(var e:m.entrySet()){ZipEntry item=new ZipEntry(e.getKey());if(stored){CRC32 c=new CRC32();c.update(e.getValue());item.setMethod(ZipEntry.STORED);item.setSize(e.getValue().length);item.setCrc(c.getValue());}z.putNextEntry(item);z.write(e.getValue());z.closeEntry();}}return o.toByteArray();}
 static byte[] txt(String s){return s.getBytes(StandardCharsets.US_ASCII);}
 static String manifest(Map<String,byte[]> m){return new String(m.get("manifest.txt"),StandardCharsets.US_ASCII);}
 static void edit(Map<String,byte[]> m,String a,String b){m.put("manifest.txt",txt(manifest(m).replace(a,b)));}
 public static void main(String[] args)throws Exception{
  byte[] good=Files.readAllBytes(Path.of("fixtures/upgrade-v1-rc1-to-final.zip"));
  expect(good,UpgradePackage.Code.PASS);
  expect(Files.readAllBytes(Path.of("fixtures/upgrade-v1-invalid.zip")),UpgradePackage.Code.PAYLOAD);
  expect(new byte[0],UpgradePackage.Code.SIZE);expect(new byte[256*1024+1],UpgradePackage.Code.SIZE);
  expect(txt("not a zip"),UpgradePackage.Code.MANIFEST);
  expect(zip(entries(good),false),UpgradePackage.Code.ZIP);
  expect(zip(entries(good),true),UpgradePackage.Code.UNTRUSTED); // same content, different archive bytes
  byte[] appended=Arrays.copyOf(good,good.length+1);expect(appended,UpgradePackage.Code.UNTRUSTED);
  byte[] truncated=Arrays.copyOf(good,good.length-22);expect(truncated,UpgradePackage.Code.UNTRUSTED);
  for(String name:new String[]{"../escape","payload/../../escape","/absolute","payload/Google.apk","payload/sub/action.sh","payload/action.sh/","payload\\action.sh","extra.txt","payload/unknown.sh"}){
    Map<String,byte[]> m=entries(good);m.put(name,txt("x"));expect(zip(m,true),UpgradePackage.Code.PATH);
  }
  Map<String,byte[]> m=entries(good);m.remove("payload/prepare.sh");expect(zip(m,true),UpgradePackage.Code.PAYLOAD);
  m=entries(good);m.put("payload/verify.sh",txt("x"));expect(zip(m,true),UpgradePackage.Code.PAYLOAD);
  m=entries(good);m.put("payload/action.sh",new byte[65537]);expect(zip(m,true),UpgradePackage.Code.ZIP);
  m=entries(good);m.put("manifest.txt",new byte[4097]);expect(zip(m,true),UpgradePackage.Code.SIZE);
  for(String[] pair:new String[][]{{"TWY-UPGRADE/1","TWY-UPGRADE/2"},{"component=core","component=backend"},{"from=v1.0.1-RC1","from=../../x"},{"from=v1.0.1-RC1","from=v1.0.1"},{"to=v1.0.1\n","to=v1.0.1\n\n"},{"file=action.sh","file=action.sh\r"},{"file=action.sh","file=action.sh\t"}}){m=entries(good);edit(m,pair[0],pair[1]);expect(zip(m,true),UpgradePackage.Code.MANIFEST);}
  m=entries(good);edit(m,"file=module.prop","file=action.sh");expect(zip(m,true),UpgradePackage.Code.DUPLICATE);
  m=entries(good);edit(m,"file=action.sh","file=../action.sh");expect(zip(m,true),UpgradePackage.Code.PATH);
  m=entries(good);edit(m,"from=v1.0.1-RC1","from=v1.0.0");expect(zip(m,true),UpgradePackage.Code.UNTRUSTED);
  m=entries(good);String[] lines=manifest(m).split("\n");String[] f=lines[4].split("\t");edit(m,f[2],"0".repeat(64));expect(zip(m,true),UpgradePackage.Code.UNTRUSTED);
  m=entries(good);edit(m,f[3],"0".repeat(64));expect(zip(m,true),UpgradePackage.Code.PAYLOAD);
  m=entries(good);edit(m,f[2],f[3]);expect(zip(m,true),UpgradePackage.Code.MANIFEST);
  m=entries(good);edit(m,"\t"+f[1]+"\t","\t0\t");expect(zip(m,true),UpgradePackage.Code.MANIFEST);
  m=entries(good);edit(m,"\t"+f[1]+"\t","\t99999\t");expect(zip(m,true),UpgradePackage.Code.PAYLOAD);
  if(UpgradePackage.inspect(null).code!=UpgradePackage.Code.IO)throw new AssertionError();n++;
  if(UpgradePackage.inspect(new InputStream(){public int read()throws IOException{throw new IOException("private path");}}).code!=UpgradePackage.Code.IO)throw new AssertionError();n++;
  if(UpgradePackage.inspect(new ByteArrayInputStream(good)).display().contains("未检测当前设备适用性"))n++;else throw new AssertionError();
  System.out.println(n+"/"+n+" upgrade package checks PASS");
 }
}
