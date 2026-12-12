# Subshell: isolate names shared by the isolated transaction library.
manager_live() (
  local op="$1" f value status old oldstate
  CORE=$MODDIR
  JROOT="$LAB/.live-transaction"; TX="$JROOT/txn"
  . "$LAB/live-transaction.sh"
  set_label() { /system/bin/chcon "$1" "$2"; }
  known "$LAB/candidates/rc1" rc1 && known "$LAB/candidates/final" final || return 1
  (check_device) >/dev/null 2>&1 || return 1
  [ "$(getprop sys.boot_completed)" = 1 ] || return 1
  # Do not run alongside an enabled Alpha3.1 or its unfinished journal.
  old=/data/adb/modules/twoyi_gapps_lab31
  if ! absent "$old"; then
    plain_dir "$old" && plain_file "$old/disable" || { echo 'DISABLE ALPHA3.1 FIRST; retain its backup'; return 1; }
    if ! absent "$old/.live-transaction/txn"; then
      plain_file "$old/.live-transaction/txn/state" && [ "$(cat "$old/.live-transaction/txn/state")" = ROLLED_BACK ] || { echo 'ALPHA3.1 TRANSACTION NOT FINISHED'; return 1; }
    fi
  fi
  for f in disable remove update stage/pending stage/blocked stage/retry_used stage/upgrade_in_progress stage/confirm.lock; do absent "$CORE/$f" || { echo "CORE STATE: $f"; return 1; }; done
  absent /data/adb/modules_update/twoyi_gapps_core || return 1
  plain_dir "$WORK" && [ "$(cat "$WORK/enabled" 2>/dev/null)" = enabled ] && [ "$(getprop ro.build.fingerprint)" = "$(cat "$WORK/fingerprint" 2>/dev/null)" ] || return 1
  (mounts_ok && packages_ok) >/dev/null 2>&1 || return 1
  (core_check "$WORK/tree" hash) >/dev/null 2>&1 || return 1
  echo 'LIVE CORE AND PAYLOAD: PASS'
  value=$(read_gsf) || return 1
  status=$(id_status "$value" "$WORK/gsf_id.sha256") || return 1
  unset value
  [ "$status" = 'GSF ID: UNCHANGED' ] || { echo 'GSF BASELINE NOT UNCHANGED; no live changes'; return 1; }
  echo "$status"
  if absent "$JROOT"; then
    [ "$op" = PREPARE_UPGRADE ] || return 1
    mkdir -m 700 "$JROOT" && chmod g-s "$JROOT" || return 1
  fi
  private_dir "$JROOT" || return 1
  live_dispatch "$op" || return 1
  echo 'BOOT SCRIPTS: UNCHANGED (trusted byte comparison)'
  echo 'BETA2 TRANSACTION STEP PASS; limited metadata update only.'
)
