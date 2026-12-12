package com.twoyigapps.probe;
final class CapabilityTest {
 static int n; static void check(boolean b){if(!b)throw new AssertionError("case "+(n+1));n++;}
 static String raw(String state,String version,String migration){return "ROOT: PASS (UID 0)\nENVIRONMENT: PASS\nBETA2 BACKEND: HASH VERIFIED\nMANAGER LOCK: PASS\nSHARED COMMAND SELECTORS: IGNORED\nJOURNAL STATE: "+state+"\nCAPABILITY PROTOCOL: 1\nBACKEND VERSION: "+version+"\nCAPABILITY HEALTH: PINNED_CORE\nCAPABILITY BACKUP: SCRIPT_ONLY\nCAPABILITY UPGRADE: BUILTIN_ONLY\nCAPABILITY RECOVERY: JOURNAL_ONLY\nMIGRATION PREFLIGHT: "+migration+"\nCAPABILITY QUERY: PASS\n";}
 static String parse(String s){return Capability.parse(new Probe.Result(0,s,false,false));}
 public static void main(String[] args){
   for(Journal.State s:Journal.State.values())if(s!=Journal.State.UNKNOWN&&s!=Journal.State.ROLLBACK_VERIFIED){
     check(Journal.success(Manager.Operation.CAPABILITY,parse(raw(s.name(),"legacy","BLOCKED"))));
     check(Journal.success(Manager.Operation.CAPABILITY,parse(raw(s.name(),"v1.1.0","ALREADY_NAMED"))));
     check(Journal.success(Manager.Operation.CAPABILITY,parse(raw(s.name(),"legacy","REVIEW_ONLY")))==(s==Journal.State.NONE||s==Journal.State.ROLLED_BACK));
   }
   String r=raw("NONE","legacy","REVIEW_ONLY");
   check(Capability.summary(parse(r)).contains("静态前置检查通过"));
   check(ProductInfo.summary(parse(r)).contains("不支持：任意升级包"));
   for(String invalid:new String[]{r+"secret",r.replace("PROTOCOL: 1","PROTOCOL: 2"),r.replace("legacy","fake"),r.replace("BUILTIN_ONLY","ANY"),r.replace("REVIEW_ONLY","ALREADY_NAMED"),r.replace("NONE","UNKNOWN"),r.replace("NONE","ROLLBACK_VERIFIED"),r.replace("MANAGER LOCK: PASS\n",""),r.replace("legacy","v1.1.0"),r.replace("CAPABILITY QUERY: PASS","CAPABILITY QUERY: FAIL")})check(parse(invalid).equals(Capability.FAIL));
   for(Probe.Result bad:new Probe.Result[]{new Probe.Result(1,r,false,false),new Probe.Result(0,r,true,false),new Probe.Result(0,r,false,true)})check(Capability.parse(bad).equals(Capability.FAIL));
   check(!Manager.Operation.CAPABILITY.transaction());check(!BackendScript.CAPABILITY.contains("manager_live "));check(!BackendScript.CAPABILITY.contains("live_dispatch "));
   History h=new History();h.add(1,History.Kind.CAPABILITY,true,parse(r));check(History.decode(h.encode()).get(0).kind==History.Kind.CAPABILITY);
   System.out.println(n+"/"+n+" capability parser and history checks PASS");
 }
}
