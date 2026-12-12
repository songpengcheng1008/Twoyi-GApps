package com.twoyigapps.probe;
/** Strict v1 adapter envelope; no shell output is copied on failure. Not an authorization token. */
final class Capability {
    static final String FAIL="管理能力未确认：后端、环境、锁或响应校验未通过。未执行迁移。";
    static String parse(Probe.Result r) {
        if(r.exit!=0||r.timeout||r.truncated)return FAIL;
        String[] a=r.output.trim().split("\\r?\\n",-1);
        String[] prefix={"ROOT: PASS (UID 0)","ENVIRONMENT: PASS","BETA2 BACKEND: HASH VERIFIED","MANAGER LOCK: PASS","SHARED COMMAND SELECTORS: IGNORED"};
        if(a.length!=14)return FAIL;
        for(int i=0;i<prefix.length;i++)if(!prefix[i].equals(a[i]))return FAIL;
        if(!a[5].startsWith("JOURNAL STATE: "))return FAIL;
        Journal.State state;
        try{state=Journal.State.valueOf(a[5].substring(15));}catch(IllegalArgumentException e){return FAIL;}
        if((state==Journal.State.UNKNOWN||state==Journal.State.ROLLBACK_VERIFIED)||!a[6].equals("CAPABILITY PROTOCOL: 1"))return FAIL;
        boolean legacy=a[7].equals("BACKEND VERSION: legacy"), named=a[7].equals("BACKEND VERSION: v1.1.0");
        if(!legacy&&!named)return FAIL;
        String[] fixed={"CAPABILITY HEALTH: PINNED_CORE","CAPABILITY BACKUP: SCRIPT_ONLY","CAPABILITY UPGRADE: BUILTIN_ONLY","CAPABILITY RECOVERY: JOURNAL_ONLY"};
        for(int i=0;i<fixed.length;i++)if(!fixed[i].equals(a[8+i]))return FAIL;
        boolean review=a[12].equals("MIGRATION PREFLIGHT: REVIEW_ONLY"),blocked=a[12].equals("MIGRATION PREFLIGHT: BLOCKED"),already=a[12].equals("MIGRATION PREFLIGHT: ALREADY_NAMED");
        if(named!=already||(!review&&!blocked&&!already)||review&&state!=Journal.State.NONE&&state!=Journal.State.ROLLED_BACK||!a[13].equals("CAPABILITY QUERY: PASS"))return FAIL;
        return String.join("\n",a);
    }
    static String summary(String r) {
        String state="未确认";
        for(Journal.State s:Journal.State.values())if(Journal.line(r,"JOURNAL STATE: "+s.name()))state=s.label;
        String review=Journal.line(r,"MIGRATION PREFLIGHT: ALREADY_NAMED")?"已使用正式命名后端":Journal.line(r,"MIGRATION PREFLIGHT: REVIEW_ONLY")?"静态前置检查通过，仍需独立迁移验证":"前置条件不满足，禁止迁移";
        return "管理能力查询通过（接口协议 1）。\n管理后端："+ProductInfo.backend(r)+"\n事务状态："+state+"\n支持：受信任 Core 检查、模块脚本备份、内置版本维护、事务恢复。\n不支持：任意升级包、完整系统备份、跨重装注册恢复。\n迁移预检："+review+"。\n本次未安装或修改模块；预检不代表运行健康或允许迁移。";
    }
}
