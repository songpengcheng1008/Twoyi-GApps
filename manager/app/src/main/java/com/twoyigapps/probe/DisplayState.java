package com.twoyigapps.probe;
/** Presentation policy only; persistent backend remains authoritative. */
final class DisplayState {
    static boolean current(boolean valid, boolean paused, long startedEpoch, long currentEpoch){return valid&&!paused&&startedEpoch==currentEpoch;}
    static String operation(Manager.Operation op){
        if(op==null)return "刷新设备状态";
        switch(op){case MIGRATE_BACKEND:return "迁移管理后端";case VERIFY_BACKEND:return "验证后端迁移状态";case ROLLBACK_BACKEND:return "回滚管理后端";case MIGRATION_DRILL:return "后端迁移安全演练";case CAPABILITY:return "管理能力与迁移预检";case ROOT:return "Root 与组件检测";case STATUS:return "Core 健康检查";case BACKUP:return "备份与完整诊断";case PREPARE_UPGRADE:return "准备升级";case APPLY_UPGRADE:return "执行升级";case VERIFY_UPGRADE:return "验证升级";case ROLLBACK:return "执行回滚";case VERIFY_ROLLBACK:return "验证回滚";case RECOVER_INTERRUPTED:return "恢复中断事务";default:return "未知操作";}
    }
    static String advice(String result){
        if(result.contains("STOP: rollback verification required"))return "请刷新状态，完成回滚验证后再开始新一轮升级。";
        if(result.contains("STOP: rollback receipt"))return "回滚验证记录未确认。请保留事务及备份，不要手工修改记录。";
        if(result.contains("STOP: manager busy"))return "另一个管理操作占用事务锁。等待结束，再刷新；不要删除锁文件。";
        if(result.contains("STOP: backend hash mismatch")||result.contains("STOP: backend file missing or unsafe")||result.contains("STOP: Beta2 backend"))return "后端缺失、禁用或校验失败。核对已安装的管理后端模块；不要绕过完整性校验。";
        if(result.contains("GSF ID: CHANGED")||result.contains("GSF BASELINE NOT UNCHANGED"))return "GSF 状态有变化或基线未确认。请核对官方注册状态；不要修改设备 ID。";
        if(result.contains("STOP: unfinished transaction")||result.contains("事务结果未确认")||result.contains("STOP: transaction refused"))return "事务结果未确认。保留备份，确认旧进程已停止，再刷新并检查恢复入口。";
        if(result.contains("ROUNDTRIP: REJECTED"))return "外部回传文件校验未通过，保留原归档及返回文件，不执行恢复。";
        if(result.contains("ROOT PROBE:")||result.contains("STOP: root required"))return "检查 KernelSU 中本应用的授权及两仪运行状态。";
        if(result.contains("超时")||result.contains("NOT VERIFIED")||result.contains("未确认")||result.contains("执行失败"))return "结果未确认。保留历史备份，先刷新状态，不要盲目重复事务操作。";
        return "";
    }
}
