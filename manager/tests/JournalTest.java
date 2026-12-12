package com.twoyigapps.probe;
final class JournalTest {
 static int n=0;static void check(boolean b){if(!b)throw new AssertionError("case "+(n+1));n++;}
 static String prefix="ROOT: PASS (UID 0)\nENVIRONMENT: PASS\nBETA2 BACKEND: HASH VERIFIED\nMANAGER LOCK: PASS\nSHARED COMMAND SELECTORS: IGNORED\n";
 static Probe.Result r(String s){return new Probe.Result(0,s,false,false);}
 static String raw(String s){return prefix+"JOURNAL STATE: "+s+"\nJOURNAL QUERY: PASS\n";}
 public static void main(String[] args){
  for(Journal.State s:Journal.State.values())if(s!=Journal.State.UNKNOWN)check(Journal.parse(r(raw(s.name())))==s);
  check(Journal.parse(r(raw("other")))==Journal.State.UNKNOWN);
  check(Journal.parse(r(raw("DONE")+"secret"))==Journal.State.UNKNOWN);
  check(Journal.parse(r(raw("DONE").replace("MANAGER LOCK: PASS\n","")))==Journal.State.UNKNOWN);
  check(Journal.parse(new Probe.Result(1,raw("DONE"),false,false))==Journal.State.UNKNOWN);
  check(Journal.parse(new Probe.Result(0,raw("DONE"),true,false))==Journal.State.UNKNOWN);
  check(Journal.parse(new Probe.Result(0,raw("DONE"),false,true))==Journal.State.UNKNOWN);
  for(Journal.State s:Journal.State.values())for(Manager.Operation op:Manager.Operation.values()){
   String allowed=switch(s){case UNKNOWN->"ROOT";case NONE->"ROOT STATUS BACKUP PREPARE_UPGRADE";case PREPARED->"ROOT PREPARE_UPGRADE APPLY_UPGRADE";case APPLYING,COMMITTED,ROLLING_BACK->"ROOT RECOVER_INTERRUPTED";case DONE->"ROOT STATUS BACKUP VERIFY_UPGRADE";case ROLLBACK_READY->"ROOT STATUS BACKUP VERIFY_UPGRADE ROLLBACK";case ROLLED_BACK,ROLLBACK_VERIFIED->"ROOT STATUS BACKUP PREPARE_UPGRADE VERIFY_ROLLBACK";};
   check(s.permits(op)==(op==Manager.Operation.CAPABILITY||((op==Manager.Operation.MIGRATION_DRILL||op.migration())&&(s==Journal.State.NONE||s==Journal.State.ROLLED_BACK||s==Journal.State.ROLLBACK_VERIFIED))||java.util.Arrays.asList(allowed.split(" ")).contains(op.name())));
  }
  check(!Journal.success(Manager.Operation.STATUS,"NATIVE STATUS: NOT VERIFIED"));
  check(!Journal.success(Manager.Operation.STATUS,"prefix NATIVE STATUS: PASS"));
  check(Journal.success(Manager.Operation.STATUS,"NATIVE STATUS: PASS\n"));
  check(Journal.version("CORE VERSION: v1.0.1-RC1\n").equals("v1.0.1-RC1"));
  check(!BackendScript.JOURNAL.contains("manager_live ")&&!BackendScript.JOURNAL.contains("live_dispatch ")&&!BackendScript.JOURNAL.contains("command_mode "));
  System.out.println(n+"/"+n+" Journal/UI state host checks PASS");
 }
}
