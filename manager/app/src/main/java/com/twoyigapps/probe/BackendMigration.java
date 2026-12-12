package com.twoyigapps.probe;
/** Parse fixed response; never persist raw output on a failed or interrupted operation. */
final class BackendMigration {
    static final String FAIL="后端迁移结果未确认。保留模块和备份，先刷新并验证当前后端状态；不要盲目重复或覆盖安装。";
    static String parse(Manager.Operation op, Probe.Result r) {
        if(!op.migration()||r.exit!=0||r.timeout||r.truncated)return FAIL;
        String[] a=r.output.trim().split("\\r?\\n",-1);
        if(a.length!=19)return FAIL;
        String prefix=String.join("\n",java.util.Arrays.copyOfRange(a,0,14));
        if(Capability.parse(new Probe.Result(0,prefix,false,false)).equals(Capability.FAIL))return FAIL;
        if(!a[5].equals("JOURNAL STATE: NONE")&&!a[5].equals("JOURNAL STATE: ROLLED_BACK"))return FAIL;
        boolean formal=a[16].equals("MIGRATION RESULT: FORMAL"),legacy=a[16].equals("MIGRATION RESULT: LEGACY");
        if(!formal&&!legacy||!a[14].equals("MIGRATION HEALTH: PASS")||!a[15].equals("MIGRATION BACKUP: VERIFIED")||!a[17].equals("MIGRATION OPERATION: "+op.name())||!a[18].equals("MIGRATION LIVE: PASS"))return FAIL;
        boolean wasFormal=a[7].equals("BACKEND VERSION: v1.1.0");
        if(op==Manager.Operation.MIGRATE_BACKEND&&(!formal||wasFormal||!a[12].equals("MIGRATION PREFLIGHT: REVIEW_ONLY")))return FAIL;
        if(op==Manager.Operation.ROLLBACK_BACKEND&&(!legacy||!wasFormal))return FAIL;
        if(op==Manager.Operation.VERIFY_BACKEND&&formal!=wasFormal)return FAIL;
        return String.join("\n",a);
    }
    static String summary(String r){
        String action=Journal.line(r,"MIGRATION OPERATION: VERIFY_BACKEND")?"后端迁移状态验证通过。":Journal.line(r,"MIGRATION OPERATION: ROLLBACK_BACKEND")?"后端元数据回滚通过。":"后端元数据迁移通过。";
        return action+"\n当前后端："+(Journal.line(r,"MIGRATION RESULT: FORMAL")?"v1.1.0":"旧版兼容后端")+"\n原始元数据备份已验证；Core 健康检查通过。\n本操作仅涉及后端元数据，不证明已重启或 Google 设备认证。若刚迁移或回滚，请完整重启两仪后验证商店和应用。";
    }
}
