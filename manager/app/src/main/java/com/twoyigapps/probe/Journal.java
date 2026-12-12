package com.twoyigapps.probe;

/** Reads fixed journal states; never grants permission to bypass the backend. */
final class Journal {
    enum State {
        UNKNOWN("未确认"), NONE("无活动事务"), PREPARED("已准备，待升级"), APPLYING("升级中断或未完成"), COMMITTED("已提交，待恢复确认"), DONE("已升级，待重启验证"), ROLLBACK_READY("已验证，可回滚"), ROLLING_BACK("回滚中断或未完成"), ROLLED_BACK("已回滚，待重启验证"), ROLLBACK_VERIFIED("回滚验证已完成");
        final String label;
        State(String label){this.label=label;}
        boolean interrupted(){return this==APPLYING||this==COMMITTED||this==ROLLING_BACK;}
        boolean diagnostic(){return this==NONE||this==DONE||this==ROLLBACK_READY||this==ROLLED_BACK||this==ROLLBACK_VERIFIED;}
        boolean permits(Manager.Operation op){
            switch(op){
                case ROOT:case CAPABILITY:return true;
                case STATUS:case BACKUP:return diagnostic();
                case MIGRATE_BACKEND:case VERIFY_BACKEND:case ROLLBACK_BACKEND:case MIGRATION_DRILL:return this==NONE||this==ROLLED_BACK||this==ROLLBACK_VERIFIED;
                case PREPARE_UPGRADE:return this==NONE||this==ROLLED_BACK||this==ROLLBACK_VERIFIED||this==PREPARED;
                case APPLY_UPGRADE:return this==PREPARED;
                case VERIFY_UPGRADE:return this==DONE||this==ROLLBACK_READY;
                case ROLLBACK:return this==ROLLBACK_READY;
                case VERIFY_ROLLBACK:return this==ROLLED_BACK||this==ROLLBACK_VERIFIED;
                case RECOVER_INTERRUPTED:return interrupted();
                default:return false;
            }
        }
    }
    static State query() throws Exception {return parse(Probe.run(new String[]{"su","-c",BackendScript.journal()},30000));}
    static State parse(Probe.Result r){
        if(r.exit!=0||r.timeout||r.truncated)return State.UNKNOWN;
        String[] lines=r.output.trim().split("\\r?\\n");
        String[] prefix={"ROOT: PASS (UID 0)","ENVIRONMENT: PASS","BETA2 BACKEND: HASH VERIFIED","MANAGER LOCK: PASS","SHARED COMMAND SELECTORS: IGNORED"};
        if(lines.length!=7||!lines[6].equals("JOURNAL QUERY: PASS"))return State.UNKNOWN;
        for(int i=0;i<prefix.length;i++)if(!lines[i].equals(prefix[i]))return State.UNKNOWN;
        if(!lines[5].startsWith("JOURNAL STATE: "))return State.UNKNOWN;
        try{return State.valueOf(lines[5].substring(15));}catch(IllegalArgumentException e){return State.UNKNOWN;}
    }
    static boolean line(String result,String exact){for(String l:result.split("\\r?\\n"))if(l.equals(exact))return true;return false;}
    static boolean success(Manager.Operation op,String result){
        return line(result,op.migration()?"MIGRATION LIVE: PASS":op==Manager.Operation.MIGRATION_DRILL?"MIGRATION DRILL: PASS":op==Manager.Operation.CAPABILITY?"CAPABILITY QUERY: PASS":op==Manager.Operation.ROOT?"NATIVE PROBE: PASS":op==Manager.Operation.STATUS?"NATIVE STATUS: PASS":op==Manager.Operation.BACKUP?"NATIVE BACKUP DIAGNOSE: PASS":"NATIVE TRANSACTION: PASS");
    }
    static String version(String result){if(line(result,"CORE VERSION: v1.0.1-RC1"))return "v1.0.1-RC1";if(line(result,"CORE VERSION: v1.0.1"))return "v1.0.1";return "未确认";}
}
