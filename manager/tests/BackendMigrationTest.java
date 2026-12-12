package com.twoyigapps.probe;
final class BackendMigrationTest {
 static int n=0;static void check(boolean b){if(!b)throw new AssertionError("case "+(n+1));n++;}
 static String raw(String version,String review,String result,Manager.Operation op){return CapabilityTest.raw("ROLLED_BACK",version,review)+"MIGRATION HEALTH: PASS\nMIGRATION BACKUP: VERIFIED\nMIGRATION RESULT: "+result+"\nMIGRATION OPERATION: "+op.name()+"\nMIGRATION LIVE: PASS\n";}
 static String parse(Manager.Operation op,String s){return BackendMigration.parse(op,new Probe.Result(0,s,false,false));}
 public static void main(String[] args){
  Manager.Operation apply=Manager.Operation.MIGRATE_BACKEND,verify=Manager.Operation.VERIFY_BACKEND,rollback=Manager.Operation.ROLLBACK_BACKEND;
  String good=raw("legacy","REVIEW_ONLY","FORMAL",apply);
  check(Journal.success(apply,parse(apply,good)));check(ProductInfo.summary(parse(apply,good)).contains("v1.1.0"));
  check(Journal.success(verify,parse(verify,raw("v1.1.0","ALREADY_NAMED","FORMAL",verify))));
  check(Journal.success(verify,parse(verify,raw("legacy","REVIEW_ONLY","LEGACY",verify))));
  check(Journal.success(rollback,parse(rollback,raw("v1.1.0","ALREADY_NAMED","LEGACY",rollback))));
  for(String line:good.trim().split("\\n"))check(parse(apply,good.replace(line+"\n","")).equals(BackendMigration.FAIL));
  check(parse(apply,good.replace("FORMAL","LEGACY")).equals(BackendMigration.FAIL));check(parse(verify,good).equals(BackendMigration.FAIL));
  check(parse(apply,good+"secret").equals(BackendMigration.FAIL));check(parse(apply,good.replace("REVIEW_ONLY","BLOCKED")).equals(BackendMigration.FAIL));
  check(BackendMigration.parse(apply,new Probe.Result(1,good,false,false)).equals(BackendMigration.FAIL));check(BackendMigration.parse(apply,new Probe.Result(0,good,true,false)).equals(BackendMigration.FAIL));check(BackendMigration.parse(apply,new Probe.Result(0,good,false,true)).equals(BackendMigration.FAIL));
  check(!apply.transaction()&&!rollback.transaction());check(BackendScript.migrationLive(apply).contains("OP=MIGRATE_BACKEND"));
  System.out.println(n+"/"+n+" backend migration Java checks PASS");
 }
}
