#!/system/bin/sh
MODDIR=${0%/*}
. "$MODDIR/common.sh"
[ -f "$WORK/enabled" ] || exit 0
[ ! -e "$WORK/upgrade_in_progress" ] || exit 0
[ ! -e "$WORK/blocked" ] || exit 0
# A missing confirmation is not proof of mount failure. Only retry once,
# and only if the previous boot finished ALL mount checks.
if [ -e "$WORK/pending" ]; then
  if [ ! -e "$WORK/retry_used" ] && grep -q '^BOOT MOUNT PASS;' "$WORK/boot.log"; then
    printf '%s\n' retry > "$WORK/retry_used" || exit 1
    sync
  else
    printf '%s\n' 'Previous boot did not confirm packages; automatic mounting stopped.' > "$WORK/blocked"
    sync
    exit 0
  fi
fi
# Retire old logs before setting the new pending state. Never reuse old PASS.
for f in boot.log completed.log; do
  if [ -f "$WORK/$f" ]; then mv -f "$WORK/$f" "$WORK/$f.previous" || exit 1; fi
done
# A lock is boot-local by protocol; previous workers cannot survive full restart.
if [ -d "$WORK/confirm.lock" ]; then rmdir "$WORK/confirm.lock" || exit 1; fi
rm -f "$WORK/recover_requested" || exit 1
printf '%s\n' pending > "$WORK/pending" || exit 1
sync
exec > "$WORK/boot.log" 2>&1
sync
MOUNTED=''
SUCCESS=0
cleanup() {
  rc=$?; trap - EXIT HUP INT TERM
  if [ "$SUCCESS" != 1 ]; then
    echo 'Mount trial stopped; attempting reverse rollback.'
    for t in $MOUNTED; do
      rec=$(records "$t" /proc/self/mountinfo)
      if [ -n "$rec" ]; then "$UMOUNT" "$t" 2>&1 || echo "ROLLBACK FAILED: $t"; fi
      rec=$(records "$t" /proc/1/mountinfo)
      [ -z "$rec" ] && echo "ROLLBACK CLEAR: $t" || echo "ROLLBACK NOT VERIFIED: $t"
    done
    echo 'No automatic retry on next boot.'
    printf '%s\n' 'Mount attempt failed' > "$WORK/blocked"
    sync
  fi
  exit "$rc"
}
trap cleanup EXIT
trap 'exit 1' HUP INT TERM
echo '=== post-fs-data guarded persistent mount ==='
id
check_device
[ ! -e /data/adb/modules/twoyi_gapps_mount/trial/armed ] || fail 'old trial armed'
[ ! -e /data/adb/metamodule ] || fail 'unexpected metamodule'
[ "$(getprop sys.boot_completed)" != 1 ] || fail 'too late: boot completed'
[ -z "$(pidof system_server 2>/dev/null)" ] || fail 'too late: system_server already running'
[ "$(getprop ro.build.fingerprint)" = "$(cat "$WORK/fingerprint")" ] || fail 'build fingerprint changed'
# Staged copies were fully verified while booted; avoid hashing 300 MB during blocking boot hook.
# Check path manifest for each original and staged tree before mounting.
for r in $TARGETS; do
  t="/system/$r"; d="$WORK/tree/$r"; key=$(echo "$r" | tr / _)
  check_target "$t"
  [ -d "$d" ] && canonical "$d" || fail "stage missing: $r"
  manifest "$t" "$WORK/boot-current" && cmp -s "$WORK/boot-current" "$WORK/$key.original" || fail "original paths changed: $r"
  manifest "$d" "$WORK/boot-stage" && cmp -s "$WORK/boot-stage" "$WORK/$key.merged" || fail "staged paths changed: $r"
done
core_check "$WORK/tree" size
for r in $TARGETS; do
  [ -z "$(pidof system_server 2>/dev/null)" ] || fail 'system_server started during mount'
  t="/system/$r"; d="$WORK/tree/$r"; key=$(echo "$r" | tr / _)
  MOUNTED="$t $MOUNTED"
  "$MOUNT" -o bind "$d" "$t" || fail "mount failed: $t"
  rec=$(records "$t" /proc/1/mountinfo) || fail 'init mountinfo read'
  [ -n "$rec" ] || fail "mount not visible to init: $t"
  manifest "$t" "$WORK/boot-visible" && cmp -s "$WORK/boot-visible" "$WORK/$key.merged" || fail "mounted tree differs: $t"
  echo "MOUNT PASS: $t"
done
core_check /system size
[ -z "$(pidof system_server 2>/dev/null)" ] || fail 'system_server started before verification'
SUCCESS=1
echo 'BOOT MOUNT PASS; awaiting Android package scan.'
