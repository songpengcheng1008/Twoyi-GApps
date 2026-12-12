package com.twoyigapps.probe;

import java.util.Set;

/** Fixed operations only. Never display raw shell stdout or stderr. */
final class Manager {
    enum Operation { ROOT, STATUS, BACKUP, CAPABILITY, MIGRATION_DRILL, MIGRATE_BACKEND, VERIFY_BACKEND, ROLLBACK_BACKEND, PREPARE_UPGRADE, APPLY_UPGRADE, VERIFY_UPGRADE, ROLLBACK, VERIFY_ROLLBACK, RECOVER_INTERRUPTED;
        boolean migration() { return this==MIGRATE_BACKEND||this==VERIFY_BACKEND||this==ROLLBACK_BACKEND; }
        boolean transaction() { return ordinal() >= PREPARE_UPGRADE.ordinal(); }
    }
    private static final Set<String> SAFE = new java.util.HashSet<>(java.util.Arrays.asList(
        "ROOT: PASS (UID 0)", "ENVIRONMENT: PASS", "ROOT: PASS", "ROOT: FAIL", "ENVIRONMENT: FAIL",
        "BETA2 BACKEND: HASH VERIFIED", "BACKEND VERSION: v1.1.0", "BACKEND VERSION: legacy", "MANAGER LOCK: PASS", "SHARED COMMAND SELECTORS: IGNORED",
        "NATIVE OPERATION: STATUS", "NATIVE OPERATION: BACKUP_DIAGNOSE",
        "CORE VERSION: v1.0.1-RC1", "CORE VERSION: v1.0.1", "CORE VERSION: UNKNOWN",
        "MOUNT NAMESPACE: PASS", "MOUNT NAMESPACE: NOT VERIFIED", "CORE STATE: NOT READY",
        "LIVE CORE: PASS", "LIVE CORE: FAIL", "PAYLOAD HASHES: PASS", "PAYLOAD HASHES: FAIL",
        "GSF ID: UNCHANGED", "GSF ID: CHANGED; VERIFY OFFICIAL REGISTRATION", "GSF ID: AVAILABLE; NO VERIFIED BASELINE",
        "GSF ID: UNAVAILABLE", "GSF ID: BASELINE UNREADABLE", "GSF ID: BASELINE INVALID",
        "SCRIPT SNAPSHOT: EXISTING VERIFIED", "SCRIPT SNAPSHOT: CREATED AND VERIFIED",
        "PRIVATE ARCHIVE: EXISTING VERIFIED", "PRIVATE ARCHIVE: CREATED AND VERIFIED",
        "DOWNLOAD DIRECTORY: RESOLVED AND VERIFIED", "EXPORT DIRECTORY: CREATED", "EXPORT DIRECTORY: EXISTING",
        "EXPORT FILE: CREATED", "EXPORT FILE: EXISTING; NO OVERWRITE", "EXPORT: VERIFIED (Android read-back)",
        "EXPORT PATH: Download/Twoyi-GApps-Beta2-rc1/script-backup.tar",
        "EXPORT PATH: Download/Twoyi-GApps-Beta2-final/script-backup.tar",
        "ROUNDTRIP: NOT TESTED; copy via iOS Files and return as roundtrip.tar",
        "ROUNDTRIP: PASS (exact byte match; no restore performed)", "ROUNDTRIP: REJECTED; preserve returned file",
        "IMPORT MEMBERS: PASS (fixed allowlist; regular files only)", "IMPORT MANIFEST: PASS",
        "IMPORT TRUSTED VERSION: v1.0.1-RC1", "IMPORT TRUSTED VERSION: v1.0.1",
        "ISOLATED SCRIPT RESTORE: PASS (private files; mode 0600; never executed)", "RESTORE DRILL CLEANUP: PASS",
        "DRILL normal: PASS", "DRILL interrupt1: PASS", "DRILL interrupt5: PASS", "DRILL interrupt10: PASS",
        "DRILL commit_interrupt: PASS", "DRILL bad_candidate: PASS", "DRILL bad_backup: PASS",
        "ORIGINAL CORE HASH CHECK: PASS", "PRIVATE DRILL CLEANUP: PASS",
        "BETA3.0 STATUS PASS; no changes performed.", "BETA2 PASS; Core unchanged; no live upgrade or rollback performed.",
        "NATIVE STATUS: PASS", "NATIVE BACKUP DIAGNOSE: PASS",
        "STOP: root required", "STOP: unsupported device or boot state", "STOP: Beta2 backend missing or unsafe",
        "STOP: Beta2 backend disabled or pending update", "STOP: backend directory not trusted", "STOP: backend file missing or unsafe",
        "STOP: backend hash unavailable", "STOP: backend hash mismatch", "STOP: flock unavailable", "STOP: lock directory",
        "STOP: lock directory unsafe", "STOP: unsafe lock", "STOP: lock open", "STOP: manager busy", "STOP: transaction journal unsafe",
        "STOP: unfinished transaction; use Beta2 recovery", "STOP: Core status not verified", "STOP: Core missing", "STOP: download path",
        "STOP: diagnostic or backup failed; preserve existing files",
        "UPGRADE PLAN: CORE_RC1_TO_FINAL", "UPGRADE SOURCE: MATCHED",
        "STOP: upgrade plan missing or unsupported", "STOP: upgrade source mismatch", "STOP: formal backend required",
        "LIVE CORE AND PAYLOAD: PASS", "BOOT SCRIPTS: UNCHANGED (trusted byte comparison)",
        "BETA2 TRANSACTION STEP PASS; limited metadata update only.",
        "PREVIOUS TRANSACTION: ARCHIVED; backup retained",
        "TRANSACTION: PREPARED; backup verified; no live changes.",
        "TRANSACTION: PREPARED; no further changes",
        "TRANSACTION: DONE; v1.0.1 metadata upgrade committed.",
        "TRANSACTION: already upgraded; no further changes",
        "FINAL VERSION: VERIFIED; rollback requires explicit ROLLBACK selector.",
        "TRANSACTION: ROLLED_BACK; original bytes and metadata verified.",
        "TRANSACTION: ROLLED_BACK; original version verified; no further changes.",
        "TRANSACTION: DONE; committed version verified",
        "TRANSACTION: operation not permitted in current state; no changes",
        "NO TRANSACTION; prepare explicitly first", "DISABLE ALPHA3.1 FIRST; retain its backup",
        "ALPHA3.1 TRANSACTION NOT FINISHED", "GSF BASELINE NOT UNCHANGED; no live changes",
        "STOP: previous transaction verification failed", "STOP: history archive unavailable",
        "STOP: history archive failed; retain journal", "STOP: unexpected transaction state",
        "STOP: transaction refused or interrupted; retain Manager and journal",
        "NATIVE JOURNAL: PREPARED", "NATIVE JOURNAL: DONE", "NATIVE JOURNAL: ROLLBACK_READY", "NATIVE JOURNAL: ROLLED_BACK",
        "NATIVE TRANSACTION: PASS", "ROLLBACK VERIFICATION: RECORDED", "STOP: rollback receipt unsafe", "STOP: rollback receipt unavailable", "STOP: rollback verification required"
    ));
    static String execute(Operation op) throws Exception { return execute(op,null); }
    static String execute(Operation op,UpgradePlan plan) throws Exception {
        if(op==Operation.PREPARE_UPGRADE){
            if(plan==null)return "升级未准备：请先选择并校验受信任升级包。";
            return summarize(op,Probe.run(new String[]{"su","-c",BackendScript.prepare(plan)},180000));
        }
        if(plan!=null)throw new IllegalArgumentException("plan only allowed during prepare");
        if (op==Operation.ROOT) return Probe.summarize(Probe.execute());
        if (op.migration()) return BackendMigration.parse(op,Probe.run(new String[]{"su","-c",BackendScript.migrationLive(op)},180000));
        if (op==Operation.MIGRATION_DRILL) return MigrationDrill.parse(Probe.run(new String[]{"su","-c",BackendScript.migrationDrill()},180000));
        if (op==Operation.CAPABILITY) return Capability.parse(Probe.run(new String[]{"su","-c",BackendScript.capability()},30000));
        return summarize(op,Probe.run(new String[]{"su","-c",op.transaction()?BackendScript.transaction(op):BackendScript.command(op==Operation.BACKUP)},180000));
    }
    static String summarize(Operation op,Probe.Result r) {
        if(op.transaction()) return summarizeTransaction(op,r);
        if(r.timeout) return "执行超时，结果未确认。不要重复操作；先检查管理后端状态及保留备份。";
        if(r.truncated) return "输出异常，结果未确认。未显示原始日志。";
        StringBuilder safe=new StringBuilder();
        java.util.HashSet<String> seen=new java.util.HashSet<>();
        String terminal=op==Operation.BACKUP?"NATIVE BACKUP DIAGNOSE: PASS":"NATIVE STATUS: PASS";
        String last=""; boolean invalid=false;
        for(String line:r.output.split("\\r?\\n")) {
            if(!line.isEmpty()) last=line;
            if(line.startsWith("STOP:")) invalid=true;
            if(SAFE.contains(line)) {seen.add(line); if(!line.equals("NATIVE STATUS: PASS") && !line.equals("NATIVE BACKUP DIAGNOSE: PASS")) safe.append(line).append('\n');}
        }
        boolean ok=r.exit==0 && !invalid && last.equals(terminal) && seen.contains("BETA2 BACKEND: HASH VERIFIED")
            && seen.contains("MANAGER LOCK: PASS") && seen.contains("ROOT: PASS (UID 0)") && seen.contains("ENVIRONMENT: PASS")
            && seen.contains("LIVE CORE: PASS") && seen.contains("PAYLOAD HASHES: PASS")
            && (seen.contains("CORE VERSION: v1.0.1-RC1") || seen.contains("CORE VERSION: v1.0.1"));
        if(op==Operation.STATUS) ok &= seen.contains("MOUNT NAMESPACE: PASS") && seen.contains("GSF ID: UNCHANGED") && seen.contains("BETA3.0 STATUS PASS; no changes performed.");
        else ok &= seen.contains("EXPORT: VERIFIED (Android read-back)") && seen.contains("BETA2 PASS; Core unchanged; no live upgrade or rollback performed.") && seen.contains("ORIGINAL CORE HASH CHECK: PASS") && seen.contains("PRIVATE DRILL CLEANUP: PASS");
        safe.append(ok?terminal:"NATIVE OPERATION: NOT VERIFIED");
        if(!ok) safe.append("\n检查已授权 Root、管理后端及事务状态；不要修改 Core 或删除备份。");
        safe.append("\n仅显示预定义状态；未执行实际升级或回滚。");
        return safe.toString();
    }
    static String summarizeTransaction(Operation op, Probe.Result r) {
        if(r.timeout || r.truncated) return "事务结果未确认（超时或输出异常）。不要重复执行；保留 Manager 和事务日志，先核实锁与实际状态。";
        StringBuilder safe=new StringBuilder();
        java.util.HashSet<String> seen=new java.util.HashSet<>();
        String last="", journal=""; int journals=0, operations=0; boolean invalid=false;
        String operation="NATIVE OPERATION: "+op.name();
        for(String line:r.output.split("\\r?\\n")) {
            if(!line.isEmpty()) last=line;
            if(line.startsWith("STOP:")) invalid=true;
            if(line.startsWith("NATIVE OPERATION:")) {operations++; if(!line.equals(operation)) invalid=true;}
            if(line.startsWith("NATIVE JOURNAL:")) {journals++; journal=line;}
            if(SAFE.contains(line)||line.equals(operation)) {
                seen.add(line);
                if(!line.equals("NATIVE TRANSACTION: PASS") && !line.equals("NATIVE STATUS: PASS") && !line.equals("NATIVE BACKUP DIAGNOSE: PASS")) safe.append(line).append('\n');
            }
        }
        boolean stateOk=false;
        switch(op) {
            case PREPARE_UPGRADE: stateOk=journal.equals("NATIVE JOURNAL: PREPARED") && (seen.contains("TRANSACTION: PREPARED; backup verified; no live changes.")||seen.contains("TRANSACTION: PREPARED; no further changes")); break;
            case APPLY_UPGRADE: stateOk=(journal.equals("NATIVE JOURNAL: DONE")||journal.equals("NATIVE JOURNAL: ROLLBACK_READY")) && (seen.contains("TRANSACTION: DONE; v1.0.1 metadata upgrade committed.")||seen.contains("TRANSACTION: already upgraded; no further changes")); break;
            case VERIFY_UPGRADE: stateOk=journal.equals("NATIVE JOURNAL: ROLLBACK_READY") && seen.contains("FINAL VERSION: VERIFIED; rollback requires explicit ROLLBACK selector."); break;
            case ROLLBACK: case VERIFY_ROLLBACK: stateOk=journal.equals("NATIVE JOURNAL: ROLLED_BACK") && (seen.contains("TRANSACTION: ROLLED_BACK; original bytes and metadata verified.")||seen.contains("TRANSACTION: ROLLED_BACK; original version verified; no further changes.")); break;
            case RECOVER_INTERRUPTED: stateOk=(journal.equals("NATIVE JOURNAL: ROLLED_BACK") && seen.contains("TRANSACTION: ROLLED_BACK; original bytes and metadata verified.")) || (journal.equals("NATIVE JOURNAL: DONE") && seen.contains("TRANSACTION: DONE; committed version verified")); break;
            default: break;
        }
        boolean ok=r.exit==0&&!invalid&&operations==1&&journals==1&&stateOk&&last.equals("NATIVE TRANSACTION: PASS")
            &&seen.contains("ROOT: PASS (UID 0)")&&seen.contains("ENVIRONMENT: PASS")&&seen.contains("BETA2 BACKEND: HASH VERIFIED")
            &&seen.contains("MANAGER LOCK: PASS")&&seen.contains("SHARED COMMAND SELECTORS: IGNORED")&&seen.contains("LIVE CORE AND PAYLOAD: PASS")
            &&seen.contains("GSF ID: UNCHANGED")&&seen.contains("BOOT SCRIPTS: UNCHANGED (trusted byte comparison)")
            &&seen.contains("BETA2 TRANSACTION STEP PASS; limited metadata update only.");
        if(op==Operation.PREPARE_UPGRADE)ok &= seen.contains("UPGRADE PLAN: CORE_RC1_TO_FINAL")&&seen.contains("UPGRADE SOURCE: MATCHED");
        if(op==Operation.VERIFY_ROLLBACK)ok &= seen.contains("ROLLBACK VERIFICATION: RECORDED");
        safe.append(ok?"NATIVE TRANSACTION: PASS":"NATIVE TRANSACTION: NOT VERIFIED");
        if(!ok) safe.append("\n保留事务记录，不要删除备份或盲目重试。");
        else if(op==Operation.APPLY_UPGRADE||op==Operation.ROLLBACK) safe.append("\n请完整重启两仪，验证商店及应用后，再执行对应版本验证。");
        else if(op==Operation.RECOVER_INTERRUPTED) safe.append("\n请核对恢复后的版本及状态，再重启验证。");
        return safe.append("\n仅限内置受支持的版本维护方案；不修改 Google 数据或挂载脚本。").toString();
    }
}
