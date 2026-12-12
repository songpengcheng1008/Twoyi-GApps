package com.twoyigapps.probe;
final class ProductInfoTest {
 public static void main(String[] args){
  int n=0; String pin="BETA2 BACKEND: HASH VERIFIED\n";
  for(String[] t:new String[][]{{pin+"BACKEND VERSION: legacy","v1.1-beta2（兼容）"},{pin+"BACKEND VERSION: v1.1.0","v1.1.0"},{"BACKEND VERSION: v1.1.0","未确认"},{pin,"未确认"},{pin+"BACKEND VERSION: v1.1.0\nBACKEND VERSION: legacy","未确认"}}){if(!ProductInfo.backend(t[0]).equals(t[1]))throw new AssertionError();n++;}
  for(String[] t:new String[][]{{"NATIVE STATUS: PASS","核心组件检查通过"},{"NATIVE OPERATION: NOT VERIFIED","结果尚未确认"},{"NATIVE BACKUP DIAGNOSE: PASS\nROUNDTRIP: NOT TESTED; copy via iOS Files and return as roundtrip.tar","外部备份回传：未验证"},{"NATIVE TRANSACTION: PASS","本次版本维护步骤通过"}}){if(!ProductInfo.summary(t[0]).contains(t[1]))throw new AssertionError();n++;}
  System.out.println(n+"/"+n+" product presentation checks PASS");
 }
}
