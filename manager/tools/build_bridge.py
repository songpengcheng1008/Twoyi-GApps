#!/usr/bin/env python3
"""Generate immutable root commands from the tested Beta2 package and Beta3.0 status helper."""
import hashlib,json,sys,zipfile
from pathlib import Path
root=Path(__file__).resolve().parents[1]
with zipfile.ZipFile(sys.argv[1]) as z:
    files={n:z.read(n) for n in z.namelist() if n.startswith('candidates/') or n in {'lab.sh','common.sh','verify.sh','portable.sh','import.sh','transaction.sh','manager.sh','module.prop','manifest-rc1.sha256','manifest-final.sha256','allowed-prepare.sh.sha256','allowed-customize.sh.sha256','commands.sh','live-entry.sh','live-transaction.sh'}}
    assert len(files)==35, len(files)
with zipfile.ZipFile(root/'fixtures/Backend-v1.1.0-candidate.zip') as z:
    with zipfile.ZipFile(sys.argv[1]) as legacy:
        assert set(z.namelist()) == set(legacy.namelist())
        assert all(z.read(n)==legacy.read(n) for n in z.namelist() if n!='module.prop')
    final_prop_hash=hashlib.sha256(z.read('module.prop')).hexdigest()
with zipfile.ZipFile(sys.argv[2]) as z:
    status=z.read('status.sh').decode()
base='''umask 077
LAB=/data/adb/modules/twoyi_gapps_manager
MODDIR=/data/adb/modules/twoyi_gapps_core
stop() { echo "STOP: $*"; exit 1; }
[ "$(id -u)" = 0 ] || stop 'root required'
echo 'ROOT: PASS (UID 0)'
[ "$(getprop ro.product.device)" = twoyi_arm64 ] && [ "$(getprop ro.build.version.sdk)" = 33 ] && [ "$(getprop ro.product.cpu.abi)" = arm64-v8a ] && [ "$(getprop sys.boot_completed)" = 1 ] || stop 'unsupported device or boot state'
echo 'ENVIRONMENT: PASS'
trusted() {
  [ ! -L "$1" ] && [ "$(readlink -f "$1")" = "$1" ] || return 1
  local m
  m=$(stat -c '%a %u' "$1" 2>/dev/null) || return 1
  case "$m" in *[0145][0145]' 0') return 0;; *) return 1;; esac
}
[ -d "$LAB" ] && trusted "$LAB" || stop 'Beta2 backend missing or unsafe'
for f in disable remove update; do [ ! -e "$LAB/$f" ] && [ ! -L "$LAB/$f" ] || stop 'Beta2 backend disabled or pending update'; done
[ ! -e /data/adb/modules_update/twoyi_gapps_manager ] && [ ! -L /data/adb/modules_update/twoyi_gapps_manager ] || stop 'Beta2 backend disabled or pending update'
for d in candidates candidates/rc1 candidates/final; do [ -d "$LAB/$d" ] && trusted "$LAB/$d" || stop 'backend directory not trusted'; done
backend_version=legacy
while read -r h f; do
  [ -f "$LAB/$f" ] && trusted "$LAB/$f" || stop 'backend file missing or unsafe'
  actual=$(sha256sum "$LAB/$f" 2>/dev/null) || stop 'backend hash unavailable'
  if [ "${actual%% *}" != "$h" ]; then
    [ "$f" = module.prop ] && [ "${actual%% *}" = "__FINAL_PROP_HASH__" ] || stop 'backend hash mismatch'
    backend_version=v1.1.0
  fi
done <<'PINNED_BETA2'
'''+''.join(hashlib.sha256(v).hexdigest()+' '+k+'\n' for k,v in sorted(files.items()))+'''PINNED_BETA2
. "$LAB/lab.sh"
. "$LAB/common.sh"
. "$LAB/verify.sh"
. "$LAB/portable.sh"
. "$LAB/import.sh"
. "$LAB/transaction.sh"
. "$LAB/manager.sh"
command -v flock >/dev/null 2>&1 || stop 'flock unavailable'
LOCKROOT="$LAB/.manager-lock"
if absent_path "$LOCKROOT"; then mkdir -m 700 "$LOCKROOT" && chmod g-s "$LOCKROOT" || stop 'lock directory'; fi
private_dir "$LOCKROOT" || stop 'lock directory unsafe'
if ! absent_path "$LOCKROOT/lock"; then plain_file "$LOCKROOT/lock" && trusted "$LOCKROOT/lock" || stop 'unsafe lock'; fi
exec 9>>"$LOCKROOT/lock" || stop 'lock open'
flock -n 9 || stop 'manager busy'
J="$LAB/.live-transaction"
if ! absent_path "$J"; then
  private_dir "$J" || stop 'transaction journal unsafe'
  if ! absent_path "$J/txn"; then
    private_dir "$J/txn" && plain_file "$J/txn/state" || stop 'transaction journal unsafe'
    case "$(cat "$J/txn/state")" in ROLLED_BACK|DONE|ROLLBACK_READY) ;; *) stop 'unfinished transaction; use Beta2 recovery';; esac
  fi
fi
echo 'BETA2 BACKEND: HASH VERIFIED'
echo 'MANAGER LOCK: PASS'
echo 'SHARED COMMAND SELECTORS: IGNORED'
'''
base=base.replace('__FINAL_PROP_HASH__',final_prop_hash)
# No command_mode, live-entry, live-transaction or action.sh is called or sourced.
# Status uses exact previously tested read-only probe, with Beta2 functions.
version_line='''echo "BACKEND VERSION: $backend_version"
'''
status_body=base+version_line+status+"\necho 'NATIVE OPERATION: STATUS'\nprobe_status || stop 'Core status not verified'\necho 'NATIVE STATUS: PASS'\n"
backup_body=base+version_line+'''echo 'NATIVE OPERATION: BACKUP_DIAGNOSE'
[ -d "$MODDIR" ] || stop 'Core missing'
DOWNLOAD=$(readlink -f /sdcard/Download) && plain_dir "$DOWNLOAD" || stop 'download path'
manager_run "$DOWNLOAD" || stop 'diagnostic or backup failed; preserve existing files'
echo 'NATIVE BACKUP DIAGNOSE: PASS'
'''
# The transaction path uses the same lock but allows the trusted live dispatcher
# to examine unfinished states. No shared directory selector is consulted.
txbase=base.replace("    case \"$(cat \"$J/txn/state\")\" in ROLLED_BACK|DONE|ROLLBACK_READY) ;; *) stop 'unfinished transaction; use Beta2 recovery';; esac\n", "    trusted \"$J/txn/state\" || stop 'transaction journal unsafe'\n")
assert 'unfinished transaction; use Beta2 recovery' not in txbase
ops=['PREPARE_UPGRADE','APPLY_UPGRADE','VERIFY_UPGRADE','ROLLBACK','VERIFY_ROLLBACK','RECOVER_INTERRUPTED']
# Prove the offline archive and the exact pinned backend route are the same at build time.
with zipfile.ZipFile(root/'fixtures/upgrade-v1-rc1-to-final.zip') as z:
    fixture=root/'fixtures/upgrade-v1-rc1-to-final.zip'
    assert hashlib.sha256(fixture.read_bytes()).hexdigest()=='d87a259124b567b698763d89e136fe269b3801c1866369ce85687b018de0d94c'
    changed=sorted(n.split('/')[-1] for n in files if n.startswith('candidates/rc1/') and files[n]!=files['candidates/final/'+n.split('/')[-1]])
    assert changed==['action.sh','module.prop','prepare.sh']
    expected='TWY-UPGRADE/1\ncomponent=core\nfrom=v1.0.1-RC1\nto=v1.0.1\n'
    for f in changed:
        old,new=files['candidates/rc1/'+f],files['candidates/final/'+f]
        assert z.read('payload/'+f)==new
        expected+=f'file={f}\t{len(new)}\t{hashlib.sha256(old).hexdigest()}\t{hashlib.sha256(new).hexdigest()}\n'
    assert z.read('manifest.txt')==expected.encode('ascii')
    assert z.namelist()==['manifest.txt']+['payload/'+f for f in changed]
plan_gate='''if [ "$OP" = PREPARE_UPGRADE ]; then
  [ "${PACKAGE_PLAN:-}" = CORE_RC1_TO_FINAL ] || stop 'upgrade plan missing or unsupported'
  [ "$backend_version" = v1.1.0 ] || stop 'formal backend required'
  [ -d "$MODDIR" ] && trusted "$MODDIR" || stop 'upgrade source mismatch'
  # Verify all ten source files before archiving or creating a transaction.
  check_version "$MODDIR" "$LAB/manifest-rc1.sha256" || stop 'upgrade source mismatch'
  for f in action.sh module.prop prepare.sh; do
    cmp -s "$MODDIR/$f" "$LAB/candidates/rc1/$f" || stop 'upgrade source mismatch'
  done
  echo 'UPGRADE PLAN: CORE_RC1_TO_FINAL'
  echo 'UPGRADE SOURCE: MATCHED'
fi
'''
# A rollback verification receipt belongs to the active root-private transaction.
# State identity binds it to the actual state file; a new journal cannot inherit it.
receipt_functions='''receipt_value() {
  local identity
  identity=$(stat -c '%i %Y %Z' "$J/txn/state") || return 1
  printf 'TWY-ROLLBACK-VERIFIED/1 %s\\n' "$identity" | sha256sum | cut -d ' ' -f 1
}
receipt_ok() {
  local r="$J/txn/rollback-verified.v1" expected
  plain_file "$r" && [ "$(stat -c '%a %u %h' "$r")" = '600 0 1' ] || return 1
  expected=$(receipt_value) || return 1
  [ "${#expected}" = 64 ] && [ "$(cat "$r")" = "$expected" ]
}
'''
tx_tail=receipt_functions+plan_gate+'''
. "$LAB/commands.sh"
. "$LAB/live-entry.sh"
# Only an explicit PREPARE may start a fresh cycle. Verify the completed
# previous transaction with the existing dispatcher before preserving it.
if [ "$OP" = PREPARE_UPGRADE ] && [ -f "$J/txn/state" ] && [ "$(cat "$J/txn/state")" = ROLLED_BACK ]; then
  manager_live VERIFY_ROLLBACK || stop 'previous transaction verification failed'
  receipt_ok || stop 'rollback verification required'
  HISTORY=$(mktemp -d "$J/history.XXXXXX") || stop 'history archive unavailable'
  chmod 700 "$HISTORY" && chmod g-s "$HISTORY" && private_dir "$HISTORY" || stop 'history archive unavailable'
  absent_path "$HISTORY/txn" && mv "$J/txn" "$HISTORY/txn" && sync || stop 'history archive failed; retain journal'
  echo 'PREVIOUS TRANSACTION: ARCHIVED; backup retained'
fi
echo "NATIVE OPERATION: $OP"
manager_live "$OP" || stop 'transaction refused or interrupted; retain Manager and journal'
[ -f "$J/txn/state" ] && trusted "$J/txn/state" || stop 'transaction journal unsafe'
state=$(cat "$J/txn/state") || stop 'transaction journal unsafe'
case "$OP:$state" in
  PREPARE_UPGRADE:PREPARED|APPLY_UPGRADE:DONE|APPLY_UPGRADE:ROLLBACK_READY|VERIFY_UPGRADE:ROLLBACK_READY|ROLLBACK:ROLLED_BACK|VERIFY_ROLLBACK:ROLLED_BACK|RECOVER_INTERRUPTED:ROLLED_BACK|RECOVER_INTERRUPTED:DONE) ;;
  *) stop 'unexpected transaction state';;
esac
if [ "$OP" = VERIFY_ROLLBACK ]; then
  receipt="$J/txn/rollback-verified.v1"
  if ! absent_path "$receipt"; then
    plain_file "$receipt" && [ "$(stat -c '%a %u %h' "$receipt")" = '600 0 1' ] || stop 'rollback receipt unsafe'
  fi
  value=$(receipt_value) || stop 'rollback receipt unavailable'
  [ "${#value}" = 64 ] || stop 'rollback receipt unavailable'
  tmp=$(mktemp "$J/txn/.receipt.XXXXXX") || stop 'rollback receipt unavailable'
  if ! { printf '%s\\n' "$value" > "$tmp" && chmod 600 "$tmp" && sync && mv -f "$tmp" "$receipt" && sync && receipt_ok; }; then
    rm -f "$tmp"; stop 'rollback receipt unavailable'
  fi
  echo 'ROLLBACK VERIFICATION: RECORDED'
fi
echo "NATIVE JOURNAL: $state"
echo 'NATIVE TRANSACTION: PASS'
'''
transaction_body=txbase+tx_tail
# Journal query only: same pinned backend and lock, no live dispatcher.
journal_body=txbase+'''state=NONE
if ! absent_path "$J/txn"; then
  state=$(cat "$J/txn/state") || stop 'transaction journal unsafe'
fi
case "$state" in NONE|PREPARED|APPLYING|COMMITTED|DONE|ROLLBACK_READY|ROLLING_BACK|ROLLED_BACK) ;;
  *) stop 'unexpected transaction state';;
esac
# NONE is only valid when the active transaction directory is absent.
if [ "$state" = NONE ] && ! absent_path "$J/txn"; then stop 'unexpected transaction state'; fi
echo "JOURNAL STATE: $state"
echo 'JOURNAL QUERY: PASS'
'''
# Capability query uses the pinned adapter and the same lock. No live dispatcher.
with zipfile.ZipFile(sys.argv[1]) as z:
    action_hash=hashlib.sha256(z.read('action.sh')).hexdigest()
    installer_hash=hashlib.sha256(z.read('customize.sh')).hexdigest()
capability_body=journal_body.replace("echo 'JOURNAL QUERY: PASS'", "")+'''echo 'CAPABILITY PROTOCOL: 1'
echo "BACKEND VERSION: $backend_version"
echo 'CAPABILITY HEALTH: PINNED_CORE'
echo 'CAPABILITY BACKUP: SCRIPT_ONLY'
echo 'CAPABILITY UPGRADE: BUILTIN_ONLY'
echo 'CAPABILITY RECOVERY: JOURNAL_ONLY'
# Additional migration preflight checks. This is not authorization to write.
review=BLOCKED
if [ "$backend_version" = v1.1.0 ]; then
  review=ALREADY_NAMED
elif [ "$state" = NONE ] || [ "$state" = ROLLED_BACK ]; then
  if [ -f "$LAB/action.sh" ] && trusted "$LAB/action.sh" &&
     [ "$(hash_file "$LAB/action.sh")" = __ACTION_HASH__ ] &&
     { absent_path "$LAB/customize.sh" || { trusted "$LAB/customize.sh" && [ "$(hash_file "$LAB/customize.sh")" = __INSTALLER_HASH__ ]; }; } &&
     [ -d "$MODDIR" ] && trusted "$MODDIR" &&
     [ -f "$MODDIR/module.prop" ] && trusted "$MODDIR/module.prop" &&
     { cmp -s "$MODDIR/module.prop" "$LAB/candidates/rc1/module.prop" || cmp -s "$MODDIR/module.prop" "$LAB/candidates/final/module.prop"; }; then
    review=REVIEW_ONLY
    for f in disable remove update stage/pending stage/blocked stage/retry_used stage/upgrade_in_progress stage/confirm.lock; do
      absent_path "$MODDIR/$f" || review=BLOCKED
    done
    absent_path /data/adb/modules_update/twoyi_gapps_core || review=BLOCKED
  fi
fi
echo "MIGRATION PREFLIGHT: $review"
echo 'CAPABILITY QUERY: PASS'
'''.replace('__ACTION_HASH__',action_hash).replace('__INSTALLER_HASH__',installer_hash)
# Reuse exact locked preflight and health check, then operate only on scratch copies.
with zipfile.ZipFile(root/'fixtures/Backend-v1.1.0-candidate.zip') as z:
    formal_prop=z.read('module.prop').decode('ascii')
assert formal_prop.endswith('\n')
migration_tail=(root/'tools/migration-drill-tail.sh').read_text().replace('__OLD_HASH__',hashlib.sha256(files['module.prop']).hexdigest()).replace('__NEW_HASH__',final_prop_hash).replace('__NEW_PROP__',formal_prop)
migration_body=capability_body+status+'\n'+migration_tail
# Revalidate the complete pinned manifest under the shared lock before live changes.
recheck=base[base.index('backend_version=legacy'):base.index('. "$LAB/lab.sh"')]
live_tail=(root/'tools/migration-live-tail.sh').read_text().replace('__RECHECK__',recheck).replace('__ACTION_HASH__',action_hash).replace('__INSTALLER_HASH__',installer_hash).replace('__OLD_HASH__',hashlib.sha256(files['module.prop']).hexdigest()).replace('__NEW_HASH__',final_prop_hash).replace('__NEW_PROP__',formal_prop)
live_body=capability_body+status+'\n'+live_tail
journal_body=journal_body.replace('echo "JOURNAL STATE: $state"',receipt_functions+'''if [ "$state" = ROLLED_BACK ] && receipt_ok; then state=ROLLBACK_VERIFIED; fi
echo "JOURNAL STATE: $state"''')
independent_body='exec 3>&1; exec 1>/dev/null\n'+status_body+'\n'+(root/'tools/backup-independent-tail.sh').read_text()
for name,body in [('backup-independent',independent_body),('status',status_body),('backup',backup_body),('transaction',transaction_body),('journal',journal_body),('capability',capability_body),('migration-drill',migration_body),('migration-live',live_body)]:
    (root/'tools'/f'{name}.sh').write_text(body)
def js(s): return json.dumps(s,ensure_ascii=True)
java='''package com.twoyigapps.probe;
/** Generated from pinned Beta2 files. No user-controlled shell input. */
final class BackendScript {
'''
for name,body in [('BACKUP_INDEPENDENT',independent_body),('STATUS',status_body),('BACKUP',backup_body),('TRANSACTION',transaction_body),('JOURNAL',journal_body),('CAPABILITY',capability_body),('MIGRATION_DRILL',migration_body),('MIGRATION_LIVE',live_body)]:
    java+='    static final String '+name+' =\n        '+' +\n        '.join(js(line+'\n') for line in body.splitlines())+';\n'
java+='''    private static String quote(String s) { return "'"+s.replace("'", "'\\\"'\\\"'")+"'"; }
    static String command(boolean backup) {
        return shell(backup?BACKUP:STATUS);
    }
    static String independentBackup() { return shell(BACKUP_INDEPENDENT); }
    static String journal() { return shell(JOURNAL); }
    static String capability() { return shell(CAPABILITY); }
    static String migrationDrill() { return shell(MIGRATION_DRILL); }
    static String migrationLive(Manager.Operation op) {
        switch(op) {
            case MIGRATE_BACKEND: case VERIFY_BACKEND: case ROLLBACK_BACKEND:
                return shell("OP="+op.name()+"\\n"+MIGRATION_LIVE);
            default: throw new IllegalArgumentException("not backend migration");
        }
    }
    static String prepare(UpgradePlan plan) {
        if(plan!=UpgradePlan.CORE_RC1_TO_FINAL)throw new IllegalArgumentException("unsupported plan");
        return shell("OP=PREPARE_UPGRADE\\nPACKAGE_PLAN=CORE_RC1_TO_FINAL\\n"+TRANSACTION);
    }
    static String transaction(Manager.Operation op) {
        switch(op) {
            case APPLY_UPGRADE: case VERIFY_UPGRADE: case ROLLBACK: case VERIFY_ROLLBACK: case RECOVER_INTERRUPTED:
                return shell("OP="+op.name()+"\\n"+TRANSACTION);
            default: throw new IllegalArgumentException("not transaction");
        }
    }
    private static String shell(String script) {
        String body=quote(script);
        return "PATH=/system/bin:/system/xbin:/data/adb/ksu/bin; export PATH; " +
          "if [ -x /data/adb/ksu/bin/busybox ]; then ASH_STANDALONE=1 /data/adb/ksu/bin/busybox sh -c " + body +
          "; else /system/bin/sh -c " + body + "; fi";
    }
}
'''
(root/'app/src/main/java/com/twoyigapps/probe/BackendScript.java').write_text(java)
print('Pinned',len(files),'backend files')
