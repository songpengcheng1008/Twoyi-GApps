package com.twoyigapps.probe;

/** Deterministic presentation policy; never substitutes for privileged validation. */
final class VersionGuide {
    enum Step {
        REFRESH("刷新设备状态", "先读取当前事务及设备状态。"),
        CHOOSE("选择升级包", "选择并离线校验受信任的差异包。"),
        BLOCKED("检查设备", "当前版本、健康状态或后端不满足升级条件；请检查设备及详细诊断。"),
        PREPARE("准备升级", "将备份原文件并建立持久事务，不替换 Core 文件。", Manager.Operation.PREPARE_UPGRADE),
        APPLY("执行升级", "备份已准备。确认后替换受信任差异文件。", Manager.Operation.APPLY_UPGRADE),
        VERIFY("验证升级", "请完整重启两仪，打开商店和应用确认正常，再验证目标版本。", Manager.Operation.VERIFY_UPGRADE),
        COMPLETE("升级验证完成", "已完成版本校验。正常使用无需回滚；仅在需要恢复原版本时操作。", Manager.Operation.ROLLBACK),
        VERIFY_ROLLBACK("验证回滚", "请完整重启两仪，确认商店和应用正常，再验证原版本。", Manager.Operation.VERIFY_ROLLBACK),
        RECOVER("恢复中断事务", "保留备份，确认旧进程已停止，再执行恢复。", Manager.Operation.RECOVER_INTERRUPTED);
        final String title, hint; final Manager.Operation operation;
        Step(String title,String hint){this(title,hint,null);}
        Step(String title,String hint,Manager.Operation operation){this.title=title;this.hint=hint;this.operation=operation;}
    }
    static Step next(Journal.State state,boolean fresh,boolean healthFresh,String health,UpgradePlan plan){
        if(!fresh||state==Journal.State.UNKNOWN)return Step.REFRESH;
        return switch(state){
            case PREPARED->Step.APPLY;
            case DONE->Step.VERIFY;
            case ROLLBACK_READY->Step.COMPLETE;
            case ROLLED_BACK->Step.VERIFY_ROLLBACK;
            case APPLYING,COMMITTED,ROLLING_BACK->Step.RECOVER;
            case NONE,ROLLBACK_VERIFIED->!healthFresh?Step.REFRESH:
                !UpgradePlan.CORE_RC1_TO_FINAL.canPrepare(state,true,health)?Step.BLOCKED:
                plan==null?Step.CHOOSE:plan.canPrepare(state,true,health)?Step.PREPARE:Step.BLOCKED;
            default->Step.REFRESH;
        };
    }
}
