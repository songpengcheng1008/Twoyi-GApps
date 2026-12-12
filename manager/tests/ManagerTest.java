package com.twoyigapps.probe;
final class ManagerTest {
 static int n=0;
 static void check(boolean b){if(!b)throw new AssertionError("case "+(n+1));n++;}
 static Probe.Result r(int x,String s){return new Probe.Result(x,s,false,false);}
 public static void main(String[] args) throws Exception {
  String base="ROOT: PASS (UID 0)\nENVIRONMENT: PASS\nBETA2 BACKEND: HASH VERIFIED\nMANAGER LOCK: PASS\nCORE VERSION: v1.0.1-RC1\nLIVE CORE: PASS\nPAYLOAD HASHES: PASS\n";
  String status=base+"MOUNT NAMESPACE: PASS\nGSF ID: UNCHANGED\nBETA3.0 STATUS PASS; no changes performed.\nNATIVE STATUS: PASS\n";
  String backup=base+"EXPORT: VERIFIED (Android read-back)\nORIGINAL CORE HASH CHECK: PASS\nPRIVATE DRILL CLEANUP: PASS\nBETA2 PASS; Core unchanged; no live upgrade or rollback performed.\nNATIVE BACKUP DIAGNOSE: PASS\n";
  check(Manager.summarize(Manager.Operation.STATUS,r(0,status)).contains("NATIVE STATUS: PASS"));
  check(Manager.summarize(Manager.Operation.BACKUP,r(0,backup)).contains("NATIVE BACKUP DIAGNOSE: PASS"));
  check(Manager.summarize(Manager.Operation.STATUS,r(1,status)).contains("NOT VERIFIED"));
  check(!Manager.summarize(Manager.Operation.STATUS,r(1,status)).contains("NATIVE STATUS: PASS"));
  check(Manager.summarize(Manager.Operation.STATUS,r(0,status.replace("GSF ID: UNCHANGED","GSF ID: UNAVAILABLE"))).contains("NOT VERIFIED"));
  check(Manager.summarize(Manager.Operation.BACKUP,r(0,backup.replace("EXPORT: VERIFIED (Android read-back)",""))).contains("NOT VERIFIED"));
  check(!Manager.summarize(Manager.Operation.STATUS,r(0,status+"SECRET_ID\n")).contains("SECRET_ID"));
  check(Manager.summarize(Manager.Operation.STATUS,r(0,status+"SECRET_ID\n")).contains("NOT VERIFIED"));
  check(Manager.summarize(Manager.Operation.STATUS,r(0,status.replace("LIVE CORE: PASS",""))).contains("NOT VERIFIED"));
  check(Manager.summarize(Manager.Operation.STATUS,new Probe.Result(-1,"",true,false)).contains("超时"));
  check(Manager.summarize(Manager.Operation.STATUS,new Probe.Result(0,status,false,true)).contains("输出异常"));
  check(Manager.summarize(Manager.Operation.STATUS,r(1,"STOP: backend hash mismatch\n")).contains("backend hash mismatch"));
  check(Manager.summarize(Manager.Operation.STATUS,r(0,status.replace("BETA2 BACKEND: HASH VERIFIED",""))).contains("NOT VERIFIED"));
  check(Manager.summarize(Manager.Operation.STATUS,r(0,status.replace("NATIVE STATUS: PASS","NATIVE BACKUP DIAGNOSE: PASS"))).contains("NOT VERIFIED"));
  check(!BackendScript.STATUS.contains("live_dispatch ")&&!BackendScript.BACKUP.contains("command_mode ")&&!BackendScript.BACKUP.contains(". \"$LAB/live-entry.sh\""));
  check(BackendScript.command(false).contains("ASH_STANDALONE=1") && BackendScript.command(true).contains("NATIVE BACKUP DIAGNOSE"));
  String txbase="ROOT: PASS (UID 0)\nENVIRONMENT: PASS\nBETA2 BACKEND: HASH VERIFIED\nMANAGER LOCK: PASS\nSHARED COMMAND SELECTORS: IGNORED\nLIVE CORE AND PAYLOAD: PASS\nGSF ID: UNCHANGED\nBOOT SCRIPTS: UNCHANGED (trusted byte comparison)\nBETA2 TRANSACTION STEP PASS; limited metadata update only.\n";
  String prep=txbase+"UPGRADE PLAN: CORE_RC1_TO_FINAL\nUPGRADE SOURCE: MATCHED\nNATIVE OPERATION: PREPARE_UPGRADE\nTRANSACTION: PREPARED; backup verified; no live changes.\nNATIVE JOURNAL: PREPARED\nNATIVE TRANSACTION: PASS\n";
  Manager.Operation P=Manager.Operation.PREPARE_UPGRADE;
  check(Manager.summarize(P,r(0,prep)).contains("NATIVE TRANSACTION: PASS"));
  check(!Manager.summarize(P,r(0,prep.replace("UPGRADE SOURCE: MATCHED",""))).contains("NATIVE TRANSACTION: PASS"));
  check(!Manager.summarize(P,r(0,prep.replace("UPGRADE PLAN: CORE_RC1_TO_FINAL",""))).contains("NATIVE TRANSACTION: PASS"));
  check(!Manager.summarize(P,r(1,prep)).contains("NATIVE TRANSACTION: PASS"));
  check(!Manager.summarize(P,r(0,prep.replace("NATIVE JOURNAL: PREPARED","NATIVE JOURNAL: DONE"))).contains("NATIVE TRANSACTION: PASS"));
  check(!Manager.summarize(P,r(0,prep.replace("NATIVE OPERATION: PREPARE_UPGRADE","NATIVE OPERATION: ROLLBACK"))).contains("NATIVE TRANSACTION: PASS"));
  check(!Manager.summarize(P,r(0,prep.replace("GSF ID: UNCHANGED","GSF ID: UNAVAILABLE"))).contains("NATIVE TRANSACTION: PASS"));
  check(!Manager.summarize(P,r(0,"STOP: refused\n"+prep)).contains("NATIVE TRANSACTION: PASS"));
  check(!Manager.summarize(P,r(0,prep+"SECRET\n")).contains("SECRET"));
  check(!Manager.summarize(P,r(0,prep+"SECRET\n")).contains("NATIVE TRANSACTION: PASS"));
  check(!Manager.summarize(P,r(0,prep.replace("NATIVE JOURNAL: PREPARED","NATIVE JOURNAL: DONE\nNATIVE JOURNAL: PREPARED"))).contains("NATIVE TRANSACTION: PASS"));
  check(!Manager.summarize(P,new Probe.Result(-1,"",true,false)).contains("NATIVE TRANSACTION: PASS"));
  String[] operations={"APPLY_UPGRADE","VERIFY_UPGRADE","ROLLBACK","VERIFY_ROLLBACK","RECOVER_INTERRUPTED"};
  String[] messages={"TRANSACTION: DONE; v1.0.1 metadata upgrade committed.","FINAL VERSION: VERIFIED; rollback requires explicit ROLLBACK selector.","TRANSACTION: ROLLED_BACK; original bytes and metadata verified.","TRANSACTION: ROLLED_BACK; original version verified; no further changes.","TRANSACTION: DONE; committed version verified"};
  String[] states={"DONE","ROLLBACK_READY","ROLLED_BACK","ROLLED_BACK","DONE"};
  for(int i=0;i<operations.length;i++) {
    Manager.Operation op=Manager.Operation.valueOf(operations[i]);
    String output=txbase+"NATIVE OPERATION: "+operations[i]+"\n"+messages[i]+"\nNATIVE JOURNAL: "+states[i]+"\nNATIVE TRANSACTION: PASS\n";
    if(op==Manager.Operation.VERIFY_ROLLBACK){
      check(!Manager.summarize(op,r(0,output)).contains("NATIVE TRANSACTION: PASS"));
      output=output.replace("NATIVE JOURNAL:","ROLLBACK VERIFICATION: RECORDED\nNATIVE JOURNAL:");
    }
    check(Manager.summarize(op,r(0,output)).contains("NATIVE TRANSACTION: PASS"));
    check(!Manager.summarize(op,r(0,output.replace(messages[i],"unknown"))).contains("NATIVE TRANSACTION: PASS"));
    check(BackendScript.transaction(op).contains("OP="+operations[i]));
  }
  try { BackendScript.transaction(Manager.Operation.STATUS); throw new AssertionError("non-transaction accepted"); } catch(IllegalArgumentException expected) { check(true); }
  System.out.println(n+"/"+n+" Manager host checks PASS");
 }
}
