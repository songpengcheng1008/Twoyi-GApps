package com.twoyigapps.probe;
import java.io.*;
import java.nio.file.*;
final class UpgradePlanTest {
 static int n;
 static void check(boolean v){if(!v)throw new AssertionError("case "+(n+1));n++;}
 public static void main(String[] args)throws Exception{
  UpgradePlan p=UpgradePlan.CORE_RC1_TO_FINAL;
  var good=UpgradePackage.inspect(Files.newInputStream(Path.of("fixtures/upgrade-v1-rc1-to-final.zip")));
  var bad=UpgradePackage.inspect(Files.newInputStream(Path.of("fixtures/upgrade-v1-invalid.zip")));
  check(good.plan==p);check(bad.plan==null);check(UpgradePlan.lookup(p.digest,p.from,p.to)==p);
  check(UpgradePlan.lookup("0".repeat(64),p.from,p.to)==null);check(UpgradePlan.lookup(p.digest,p.to,p.from)==null);
  try{new UpgradePackage.Result(UpgradePackage.Code.PASS);throw new AssertionError();}catch(IllegalArgumentException expected){n++;}
  String h="BETA2 BACKEND: HASH VERIFIED\nBACKEND VERSION: v1.1.0\nCORE VERSION: v1.0.1-RC1\nGSF ID: UNCHANGED\nNATIVE STATUS: PASS";
  for(Journal.State s:Journal.State.values())check(p.canPrepare(s,true,h)==(s==Journal.State.NONE||s==Journal.State.ROLLBACK_VERIFIED));
  check(!p.canPrepare(Journal.State.NONE,false,h));
  check(!p.canPrepare(Journal.State.NONE,true,h.replace(p.from,p.to)));
  check(!p.canPrepare(Journal.State.NONE,true,h.replace("GSF ID: UNCHANGED","GSF ID: UNAVAILABLE")));
  check(!p.canPrepare(Journal.State.NONE,true,h.replace("BACKEND VERSION: v1.1.0","BACKEND VERSION: legacy")));
  check(!p.canPrepare(Journal.State.NONE,true,h.replace("NATIVE STATUS: PASS","NATIVE OPERATION: NOT VERIFIED")));
  check(BackendScript.prepare(p).contains("PACKAGE_PLAN=CORE_RC1_TO_FINAL"));
  try{BackendScript.prepare(null);throw new AssertionError();}catch(IllegalArgumentException expected){n++;}
  try{BackendScript.transaction(Manager.Operation.PREPARE_UPGRADE);throw new AssertionError();}catch(IllegalArgumentException expected){n++;}
  check(Manager.execute(Manager.Operation.PREPARE_UPGRADE).contains("请先选择"));
  try{Manager.execute(Manager.Operation.APPLY_UPGRADE,p);throw new AssertionError();}catch(IllegalArgumentException expected){n++;}
  System.out.println(n+"/"+n+" upgrade plan checks PASS");
 }
}
