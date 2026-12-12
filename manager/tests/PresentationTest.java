package com.twoyigapps.probe;
final class PresentationTest {
 static int n;static void check(boolean b){if(!b)throw new AssertionError("case "+(n+1));n++;}
 public static void main(String[] args){
  for(boolean valid:new boolean[]{true,false})for(boolean paused:new boolean[]{true,false})for(long e:new long[]{0,1})check(DisplayState.current(valid,paused,0,e)==(valid&&!paused&&e==0));
  History h=new History();check(h.size()==0);check(History.decode(null).size()==0);check(History.decode("bad").size()==0);check(History.decode("1|ROOT|0|@\n").size()==0);check(History.decode("1|NOPE|0|YQ==\n").size()==0);check(History.decode("1|ROOT|2|YQ==\n").size()==0);check(History.decode("-1|ROOT|1|YQ==\n").size()==0);check(History.decode("1|ROOT|1|/w==\n").size()==0);check(History.decode("x".repeat(History.MAX_STORE+1)).size()==0);
  h.add(1,History.Kind.STATUS,true,"ROOT: PASS\n中文结果");check(h.size()==1);check(History.decode(h.encode()).get(0).text.equals(h.get(0).text));check(History.decode(h.encode()).get(0).kind==History.Kind.STATUS);check(History.decode(h.encode()).get(0).ok);check(History.decode(h.encode()).get(0).time==1);
  h.add(0,History.Kind.ROOT,true,"x");h.add(2,null,true,"x");h.add(2,History.Kind.ROOT,true,null);h.add(2,History.Kind.ROOT,true,"");h.add(2,History.Kind.ROOT,true,"x".repeat(History.MAX_BYTES+1));check(h.size()==1);
  for(int i=2;i<=30;i++)h.add(i,History.Kind.BACKUP,false,"NATIVE OPERATION: NOT VERIFIED");check(h.size()==20);check(h.get(0).time==30);check(h.get(19).time==11);check(!h.get(0).ok);History restored=History.decode(h.encode());check(restored.size()==20);check(restored.get(0).time==30);check(restored.get(19).time==11);check(History.decode(h.encode()+h.encode()).size()==20);restored.clear();check(restored.size()==0);check(restored.encode().isEmpty());check(History.decode("bad\n"+h.encode()).size()==20);
  for(Manager.Operation op:Manager.Operation.values())check(!DisplayState.operation(op).isEmpty());check(!DisplayState.operation(null).isEmpty());
  for(String bad:new String[]{"STOP: manager busy","STOP: backend hash mismatch","GSF ID: CHANGED","STOP: unfinished transaction","ROUNDTRIP: REJECTED","ROOT PROBE: TIMEOUT","执行失败"})check(!DisplayState.advice(bad).isEmpty());check(DisplayState.advice("NATIVE STATUS: PASS").isEmpty());
  System.out.println(n+"/"+n+" presentation/history host checks PASS");
 }
}
