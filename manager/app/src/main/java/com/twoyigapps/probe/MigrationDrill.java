package com.twoyigapps.probe;
/** Fixed output envelope; no raw output on failure. Never grants live migration. */
final class MigrationDrill {
    static final String FAIL="后端迁移演练未确认。请保留模块及备份，刷新状态；不要安装候选后端或盲目重复操作。";
    static final String[] TAIL={"MIGRATION HEALTH: PASS","MIGRATION NORMAL: PASS","MIGRATION ROLLBACK: PASS","MIGRATION PRECOMMIT INTERRUPTION: PASS","MIGRATION POSTCOMMIT INTERRUPTION: PASS","MIGRATION BAD CANDIDATE: REJECTED","MIGRATION BAD BACKUP: REJECTED","MIGRATION LIVE PROP: UNCHANGED","MIGRATION SCRATCH CLEANUP: PASS","MIGRATION DRILL: PASS"};
    static String parse(Probe.Result r){
        if(r.exit!=0||r.timeout||r.truncated)return FAIL;
        String[] a=r.output.trim().split("\\r?\\n",-1);
        if(a.length!=14+TAIL.length)return FAIL;
        String prefix=String.join("\n",java.util.Arrays.copyOfRange(a,0,14));
        if(Capability.parse(new Probe.Result(0,prefix,false,false)).equals(Capability.FAIL)||!Journal.line(prefix,"MIGRATION PREFLIGHT: REVIEW_ONLY"))return FAIL;
        for(int i=0;i<TAIL.length;i++)if(!TAIL[i].equals(a[14+i]))return FAIL;
        return String.join("\n",a);
    }
    static String summary(){return "后端迁移安全演练通过。\n核心健康检查通过；隔离目录中的元数据替换、回滚、提交前后中断模拟均通过。\n损坏候选及备份已拒绝；已安装后端元数据未变化，临时目录已清理。\n本次未执行实际迁移，也不代表真实断电恢复已验证。";}
}
