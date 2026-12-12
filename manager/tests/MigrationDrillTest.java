package com.twoyigapps.probe;
final class MigrationDrillTest {
 static int n=0;static void check(boolean b){if(!b)throw new AssertionError("case "+(n+1));n++;}
 static String parse(String s){return MigrationDrill.parse(new Probe.Result(0,s,false,false));}
 public static void main(String[] args){
  String good=CapabilityTest.raw("ROLLED_BACK","legacy","REVIEW_ONLY")+String.join("\n",MigrationDrill.TAIL)+"\n";
  check(Journal.success(Manager.Operation.MIGRATION_DRILL,parse(good)));
  check(ProductInfo.summary(parse(good)).contains("未执行实际迁移"));
  for(String tail:MigrationDrill.TAIL){check(parse(good.replace(tail,"invalid")).equals(MigrationDrill.FAIL));check(parse(good.replace(tail+"\n","")).equals(MigrationDrill.FAIL));}
  check(parse(good+"secret").equals(MigrationDrill.FAIL));check(parse(good.replace("REVIEW_ONLY","BLOCKED")).equals(MigrationDrill.FAIL));
  check(MigrationDrill.parse(new Probe.Result(1,good,false,false)).equals(MigrationDrill.FAIL));
  check(MigrationDrill.parse(new Probe.Result(0,good,true,false)).equals(MigrationDrill.FAIL));
  check(MigrationDrill.parse(new Probe.Result(0,good,false,true)).equals(MigrationDrill.FAIL));
  check(!Manager.Operation.MIGRATION_DRILL.transaction());
  check(!BackendScript.MIGRATION_DRILL.contains("manager_live "));
  History h=new History();h.add(1,History.Kind.MIGRATION_DRILL,true,parse(good));check(History.decode(h.encode()).get(0).kind==History.Kind.MIGRATION_DRILL);
  System.out.println(n+"/"+n+" migration drill Java checks PASS");
 }
}
