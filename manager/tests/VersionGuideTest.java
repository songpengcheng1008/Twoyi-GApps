package com.twoyigapps.probe;
final class VersionGuideTest {
 static int n; static void ck(boolean b){if(!b)throw new AssertionError("case "+(n+1));n++;}
 public static void main(String[] a){
  String h="BETA2 BACKEND: HASH VERIFIED\nBACKEND VERSION: v1.1.0\nCORE VERSION: v1.0.1-RC1\nGSF ID: UNCHANGED\nNATIVE STATUS: PASS";
  UpgradePlan p=UpgradePlan.CORE_RC1_TO_FINAL;
  for(Journal.State s:Journal.State.values())for(boolean fresh:new boolean[]{false,true})for(boolean hf:new boolean[]{false,true})for(UpgradePlan plan:new UpgradePlan[]{null,p}){
   VersionGuide.Step step=VersionGuide.next(s,fresh,hf,h,plan);
   VersionGuide.Step expected=!fresh?VersionGuide.Step.REFRESH:switch(s){case UNKNOWN->VersionGuide.Step.REFRESH;case NONE,ROLLBACK_VERIFIED->!hf?VersionGuide.Step.REFRESH:plan==null?VersionGuide.Step.CHOOSE:VersionGuide.Step.PREPARE;case PREPARED->VersionGuide.Step.APPLY;case DONE->VersionGuide.Step.VERIFY;case ROLLBACK_READY->VersionGuide.Step.COMPLETE;case ROLLED_BACK->VersionGuide.Step.VERIFY_ROLLBACK;default->VersionGuide.Step.RECOVER;};
   ck(step==expected);ck(step.operation==null||s.permits(step.operation));
  }
  for(String bad:new String[]{"",h.replace("v1.0.1-RC1","v1.0.1"),h.replace("v1.1.0","legacy"),h.replace("UNCHANGED","UNAVAILABLE"),h.replace("NATIVE STATUS: PASS","NATIVE OPERATION: NOT VERIFIED")})for(UpgradePlan plan:new UpgradePlan[]{null,p})ck(VersionGuide.next(Journal.State.ROLLBACK_VERIFIED,true,true,bad,plan)==VersionGuide.Step.BLOCKED);
  ck(ProductInfo.summary("ROLLBACK VERIFICATION: RECORDED\nNATIVE TRANSACTION: PASS").contains("已保存"));
  System.out.println(n+"/"+n+" guided workflow checks PASS");
 }
}
