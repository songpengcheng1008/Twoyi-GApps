package com.twoyigapps.probe;
final class ProbeTest {
    static void check(boolean p) { if(!p) throw new AssertionError(); }
    static Probe.Result r(int code,String out) { return new Probe.Result(code,out,false,false); }
    public static void main(String[] args) throws Exception {
        String good="ROOT_OK\nENV_OK\nPRESENT:com.google.android.gsf\nPRESENT:com.google.android.gms\nPRESENT:com.android.vending\nPROBE_END\n";
        check(Probe.summarize(r(0,good)).contains("NATIVE PROBE: PASS"));
        check(Probe.summarize(r(0,good.replace("PRESENT:com.google.android.gsf","NOT_VERIFIED:com.google.android.gsf"))).contains("PARTIAL"));
        check(Probe.summarize(r(1,good)).contains("NOT VERIFIED"));
        check(Probe.summarize(r(4,"ROOT_DENIED\n")).contains("NOT ROOT"));
        check(Probe.summarize(r(5,"ROOT_OK\nENV_UNSUPPORTED\n")).contains("ENVIRONMENT: NOT VERIFIED"));
        check(Probe.summarize(r(0,good+"PRIVATE_DATA")).contains("NOT VERIFIED"));
        check(!Probe.summarize(r(0,good+"PRIVATE_DATA")).contains("PRIVATE_DATA"));
        check(Probe.summarize(r(0,good.replace("PROBE_END",""))).contains("NOT VERIFIED"));
        check(Probe.summarize(new Probe.Result(-1,"",true,false)).contains("TIMEOUT"));
        check(Probe.summarize(new Probe.Result(0,good,false,true)).contains("UNVERIFIED"));
        check(Probe.run(new String[]{"sh","-c","printf hello"},1000).output.equals("hello"));
        check(Probe.run(new String[]{"sh","-c","sleep 3"},50).timeout);
        check(Probe.run(new String[]{"sh","-c","head -c 9000 /dev/zero"},1000).truncated);
        System.out.println("13/13 host checks PASS (Java runner and result parser only)");
    }
}
