# Manual retry for the known unconfirmed boot case only. No live mounts.
manual_rearm() (
  check_device
  [ "$(getprop sys.boot_completed)" = 1 ] || fail 'Android not booted'
  [ "$(cat "$WORK/blocked")" = 'Previous boot did not confirm packages; automatic mounting stopped.' ] || fail 'different block cause; inspect logs'
  [ -f "$WORK/enabled" ] && [ -f "$WORK/pending" ] || fail 'unexpected markers'
  [ ! -e "$WORK/upgrade_in_progress" ] && [ ! -e "$MODDIR/disable" ] && [ ! -e "$MODDIR/remove" ] || fail 'module disabled or upgrade pending'
  [ ! -e /data/adb/modules_update/twoyi_gapps_core ] || fail 'module update pending'
  [ "$(getprop ro.build.fingerprint)" = "$(cat "$WORK/fingerprint")" ] || fail 'system build changed'
  [ ! -e /data/adb/metamodule ] && [ ! -e /data/adb/modules/twoyi_gapps_mount/trial/armed ] || fail 'mount conflict'
  for old in litegapps twoyi_gapps_mount; do
    [ ! -d "/data/adb/modules/$old" ] || [ -e "/data/adb/modules/$old/disable" ] || fail "legacy module active: $old"
  done
  for r in $TARGETS; do check_target "/system/$r"; done
  [ -f "$WORK/recover_requested" ] || { (umask 077; touch "$WORK/recover_requested") || fail 'request marker'; echo 'RECOVERY REQUESTED: press Action again to verify and rearm one guarded boot. No changes to mounts.'; exit 0; }
  BACK=$(mktemp -d "$WORK/recovery101.XXXXXX") || fail 'backup'
  chmod 700 "$BACK" || fail 'backup permissions'
  for f in pending blocked retry_used boot.log completed.log; do
    [ ! -f "$WORK/$f" ] || { cp "$WORK/$f" "$BACK/$f" && cmp -s "$WORK/$f" "$BACK/$f"; } || fail "backup $f"
  done
  for r in $TARGETS; do
    t="/system/$r"; d="$WORK/tree/$r"; key=$(echo "$r" | tr / _)
    [ -d "$d" ] && canonical "$d" || fail "stage missing: $r"
    manifest "$t" "$BACK/current" && cmp -s "$BACK/current" "$WORK/$key.original" || fail "original paths changed: $r"
    manifest "$d" "$BACK/merged" && cmp -s "$BACK/merged" "$WORK/$key.merged" || fail "stage paths changed: $r"
    while IFS= read -r line; do rel=${line#* }; verify_entry "$t$rel" "$d$rel" || fail "original mismatch: $r$rel"; done < "$WORK/$key.original"
  done
  core_check "$WORK/tree" hash
  # Keep blocked until last. This manual retry must not get an extra automatic retry.
  printf '%s\n' retry > "$WORK/retry_used" || fail 'retry marker'
  rm -f "$WORK/pending" "$WORK/recover_requested" || fail 'clear markers'
  sync
  if ! rm "$WORK/blocked"; then cp "$BACK/pending" "$WORK/pending"; fail 'clear block'; fi
  sync
  echo 'RECOVERY REARM PASS; fully restart Twoyi once. Google data untouched.'
)
