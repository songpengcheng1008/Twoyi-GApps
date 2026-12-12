package com.twoyigapps.probe;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/** Fixed read-only operation; no user-supplied shell strings or raw log display. */
final class Probe {
    private static final String SCRIPT = "u=$(id -u 2>/dev/null) || exit 3; " +
        "[ \"$u\" = 0 ] || { echo ROOT_DENIED; exit 4; }; echo ROOT_OK; " +
        "if [ \"$(getprop ro.product.device)\" = twoyi_arm64 ] && [ \"$(getprop ro.build.version.sdk)\" = 33 ] && [ \"$(getprop ro.product.cpu.abi)\" = arm64-v8a ] && [ \"$(getprop sys.boot_completed)\" = 1 ]; then echo ENV_OK; else echo ENV_UNSUPPORTED; exit 5; fi; " +
        "for p in com.google.android.gsf com.google.android.gms com.android.vending; do " +
        "if pm path --user 0 \"$p\" 2>/dev/null | grep -q '^package:'; then echo \"PRESENT:$p\"; else echo \"NOT_VERIFIED:$p\"; fi; done; echo PROBE_END";
    static final class Result {
        final int exit; final String output; final boolean timeout, truncated;
        Result(int exit, String output, boolean timeout, boolean truncated) { this.exit=exit; this.output=output; this.timeout=timeout; this.truncated=truncated; }
    }
    static Result run(String[] command, long timeoutMs) throws Exception {
        return runBounded(command,timeoutMs,8192);
    }
    static Result runBounded(String[] command,long timeoutMs,int limit) throws Exception {
        if(limit<1||limit>262144)throw new IllegalArgumentException("output limit");
        Process p = new ProcessBuilder(command).redirectErrorStream(true).start();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        boolean[] overflow = {false}, failed = {false};
        Thread reader = new Thread(() -> {
            try (InputStream in = p.getInputStream()) {
                byte[] b = new byte[1024]; int n;
                while ((n=in.read(b))!=-1) {
                    int keep=Math.min(n, Math.max(0, limit-out.size()));
                    out.write(b,0,keep); if(keep<n) overflow[0]=true;
                }
            } catch(Exception e) { failed[0]=true; }
        }, "probe-output");
        reader.setDaemon(true); reader.start();
        try {
            p.getOutputStream().close();
            if (!p.waitFor(timeoutMs, TimeUnit.MILLISECONDS)) return new Result(-1,"",true,false);
            reader.join(1000);
            if (reader.isAlive() || failed[0]) return new Result(-1,"",false,true);
            return new Result(p.exitValue(),new String(out.toByteArray(),StandardCharsets.UTF_8),false,overflow[0]);
        } finally { if (p.isAlive()) p.destroyForcibly(); }
    }
    static Result execute() throws Exception { return run(new String[]{"su","-c",SCRIPT},20000); }
    static String summarize(Result r) {
        if(r.timeout) return "ROOT PROBE: TIMEOUT\n未确认 Root；检查 KernelSU 授权。";
        if(r.truncated) return "ROOT PROBE: OUTPUT UNVERIFIED\n未确认 Root。";
        if(r.exit==4 && r.output.trim().equals("ROOT_DENIED")) return "ROOT PROBE: NOT ROOT";
        if(r.exit==5 && r.output.trim().equals("ROOT_OK\nENV_UNSUPPORTED")) return "ROOT: PASS\nENVIRONMENT: NOT VERIFIED";
        String[] l=r.output.trim().split("\\r?\\n",-1);
        String[] names={"com.google.android.gsf","com.google.android.gms","com.android.vending"};
        if(r.exit!=0 || l.length!=6 || !l[0].equals("ROOT_OK") || !l[1].equals("ENV_OK") || !l[5].equals("PROBE_END")) return "ROOT PROBE: NOT VERIFIED\n检查 Root 授权或 su 兼容性。";
        StringBuilder s=new StringBuilder("ROOT: PASS (UID 0)\nENVIRONMENT: PASS\n");
        boolean all=true;
        for(int i=0;i<names.length;i++) {
            boolean yes=l[i+2].equals("PRESENT:"+names[i]);
            if(!yes && !l[i+2].equals("NOT_VERIFIED:"+names[i])) return "PROBE OUTPUT: NOT VERIFIED";
            all &= yes; s.append(names[i]).append(yes?": PRESENT\n":": NOT VERIFIED\n");
        }
        return s.append(all?"NATIVE PROBE: PASS":"NATIVE PROBE: PARTIAL").append("\n只检查 Root、环境和包存在性；未检查挂载、哈希或 GSF ID。\n未执行升级、恢复或数据修改。").toString();
    }
}
