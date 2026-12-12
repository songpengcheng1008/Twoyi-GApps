package com.twoyigapps.probe;
/** Presentation only. Never uses the display result to authorize an action. */
final class ProductInfo {
    static String backend(String r) {
        if(!Journal.line(r,"BETA2 BACKEND: HASH VERIFIED")) return "未确认";
        boolean current=Journal.line(r,"BACKEND VERSION: v1.1.0");
        boolean legacy=Journal.line(r,"BACKEND VERSION: legacy");
        if(current==legacy)return "未确认";
        return current?"v1.1.0":"v1.1-beta2（兼容）";
    }
    static String summary(String r) {
        if(Journal.line(r,"MIGRATION LIVE: PASS")) return BackendMigration.summary(r);
        if(Journal.line(r,"MIGRATION DRILL: PASS")) return MigrationDrill.summary();
        if(Journal.line(r,"CAPABILITY QUERY: PASS")) return Capability.summary(r);
        StringBuilder b=new StringBuilder();
        if(Journal.line(r,"NATIVE STATUS: PASS")) b.append("核心组件检查通过。\n");
        if(Journal.line(r,"NATIVE PROBE: PASS")) b.append("Root 与 Google 组件存在性检查通过。\n");
        if(Journal.line(r,"NATIVE BACKUP DIAGNOSE: PASS")) b.append("脚本备份及完整诊断通过。\n");
        if(Journal.line(r,"NATIVE TRANSACTION: PASS")) b.append(Journal.line(r,"ROLLBACK VERIFICATION: RECORDED")?"回滚版本验证通过，已保存本次事务验证记录。\n":"本次版本维护步骤通过；按界面提示完成后续验证。\n");
        if(b.length()==0) b.append("结果尚未确认，请查看详细诊断。\n");
        String version=Journal.version(r); if(!version.equals("未确认")) b.append("Core 版本：").append(version).append('\n');
        String backend=backend(r); if(!backend.equals("未确认")) b.append("管理后端：").append(backend).append('\n');
        if(Journal.line(r,"PAYLOAD HASHES: PASS")) b.append("组件文件完整性：通过\n");
        if(Journal.line(r,"GSF ID: UNCHANGED")) b.append("GSF ID：未变化\n");
        if(Journal.line(r,"ROUNDTRIP: NOT TESTED; copy via iOS Files and return as roundtrip.tar")) b.append("外部备份回传：未验证\n");
        if(Journal.line(r,"ROUNDTRIP: PASS (exact byte match; no restore performed)")) b.append("外部备份回传：一致性通过，未执行恢复\n");
        if(Journal.line(r,"ROUNDTRIP: REJECTED; preserve returned file")) b.append("外部备份回传：校验未通过\n");
        return b.append("以上为本次记录，不代表当前设备实时状态。详细诊断保留原始脱敏状态码。").toString();
    }
}
