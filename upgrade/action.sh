#!/system/bin/sh
HELP=${0%/*}
MODDIR=/data/adb/modules/twoyi_gapps_core
stop() { echo "STOP: $*"; exit 1; }
check_hashes() {
  local base="$1" expect f sum
  while read -r expect f; do
    [ -f "$base/$f" ] && [ ! -L "$base/$f" ] || return 1
    sum=$(sha256sum "$base/$f") || return 1
    [ "${sum%% *}" = "$expect" ] || return 1
  done
}
check_RC1() {
  check_hashes "$MODDIR" <<'RC1'
670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 common.sh
4c54c8a77084a1a27ca0ec5d4c09844a7f2f62f576f31de88096d0e90794aa67 prepare.sh
6e369e61ba4b6c5ad61ea94161382ba5e5eed79ab5f36e0d191adeaa965c1eae post-fs-data.sh
e7da6695df2313c8585fd1aef81cf27ee1ec7e7a3ab7b314ea84faea8df3e215 boot-completed.sh
6d7789d96df60645f2ff1a1fdd338b42fba40a41019b645b1e2521ddf548ea46 action.sh
86ba8573b8ba2156c0c2c874eb32ee4c257560594bcc5629cd6a24dc6cbe3264 module.prop
RC1
}
check_V10() {
  check_hashes "$MODDIR" <<'V10'
670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 common.sh
4c54c8a77084a1a27ca0ec5d4c09844a7f2f62f576f31de88096d0e90794aa67 prepare.sh
6e369e61ba4b6c5ad61ea94161382ba5e5eed79ab5f36e0d191adeaa965c1eae post-fs-data.sh
e7da6695df2313c8585fd1aef81cf27ee1ec7e7a3ab7b314ea84faea8df3e215 boot-completed.sh
e6f673fc4d56978415043081af1c5f060373f8105668f99cd537a01966d35ada action.sh
38ada616520b37224187d4b4e561c03ba6125daeaa294d7e6bb57e3074be0b2e module.prop
V10
}
check_new() {
  check_hashes "$1" <<'NEW'
0d3bc8e229e46434daa0101ccbc9824eca45ca06f9d8a1093519068ddb8c5980 post-fs-data.sh
b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 boot-completed.sh
b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 service.sh
0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d verify.sh
ab83e1eb153523697ee4b435105517996f1e35e86bb02f194623f5cd3a71dcc5 recover.sh
faae27c274acd4ff7497e707ab3aa1415373c5676bfe47bf8fc7614d6bab3fda gsf.sh
1cf88902a952ff3a55cdfec02bc26c79fa8d772ecdb985d6d2b9c7cbdd0882bc action.sh
9194f4a3380cb992d96a40336d114c34d9666214d44a4e55e920b2743e4b6a95 module.prop
NEW
}
FILES='post-fs-data.sh boot-completed.sh service.sh verify.sh recover.sh gsf.sh action.sh module.prop'
[ "$(id -u)" = 0 ] || stop 'root required'
[ -d "$MODDIR" ] && [ ! -L "$MODDIR" ] || stop 'Core not found'
if check_new "$MODDIR" && [ ! -e "$MODDIR/stage/upgrade_in_progress" ] && [ ! -e "$MODDIR/disable" ]; then echo 'ALREADY PATCHED; use Core Action'; exit 0; fi
check_RC1 || check_V10 || stop 'unknown Core scripts; no changes made'
check_new "$HELP/new" || stop 'patch files corrupt'
. "$MODDIR/common.sh"
. "$HELP/new/verify.sh"
check_device
[ "$(getprop sys.boot_completed)" = 1 ] || stop 'Android not booted'
[ -d "$WORK" ] && canonical "$WORK" || stop 'stage missing'
for f in disable remove update; do [ ! -e "$MODDIR/$f" ] || stop "module flag: $f"; done
for f in upgrade_in_progress blocked pending confirm.lock; do [ ! -e "$WORK/$f" ] || stop "Core not healthy: $f; use existing recovery first"; done
[ ! -e /data/adb/modules_update/twoyi_gapps_core ] || stop 'Core update pending'
[ "$(cat "$WORK/enabled")" = enabled ] || stop 'Core not enabled'
[ "$(getprop ro.build.fingerprint)" = "$(cat "$WORK/fingerprint")" ] || stop 'build changed'
[ ! -e /data/adb/metamodule ] && [ ! -e /data/adb/modules/twoyi_gapps_mount/trial/armed ] || stop 'mount conflict'
for old in litegapps twoyi_gapps_mount; do [ ! -d "/data/adb/modules/$old" ] || [ -e "/data/adb/modules/$old/disable" ] || stop "legacy module active: $old"; done
for f in service.sh verify.sh recover.sh gsf.sh; do [ ! -e "$MODDIR/$f" ] && [ ! -L "$MODDIR/$f" ] || stop "unexpected file: $f"; done
mounts_ok && packages_ok || stop 'live Core not healthy'
core_check "$WORK/tree" hash
# Back up scripts outside module root's active script names; no Google data.
BACK=$(mktemp -d "$WORK/upgrade101.XXXXXX") || stop 'backup directory'
chmod 700 "$BACK" || stop 'backup permissions'
for f in post-fs-data.sh boot-completed.sh action.sh module.prop; do cp "$MODDIR/$f" "$BACK/$f" && cmp -s "$MODDIR/$f" "$BACK/$f" || stop "backup $f"; done
echo "Backup: $BACK"
# A partially applied patch must never execute on boot. Restore on normal failure.
# The disable flag remains after hard interruption, until inspected/recovered.
(umask 077; touch "$MODDIR/disable") || stop 'disable guard'
(umask 077; printf '%s\n' "$BACK" > "$WORK/upgrade_in_progress") || { rm -f "$MODDIR/disable"; stop 'upgrade marker'; }
sync
SUCCESS=0
rollback() {
  rc=$?; trap - EXIT HUP INT TERM
  if [ "$SUCCESS" != 1 ]; then
    echo 'Patch failed; restoring original scripts.'; ok=1
    for f in post-fs-data.sh boot-completed.sh action.sh module.prop; do
      mode=0755; [ "$f" != module.prop ] || mode=0644
      cp "$BACK/$f" "$MODDIR/$f.restore" && chown 0:0 "$MODDIR/$f.restore" && chmod "$mode" "$MODDIR/$f.restore" && mv -f "$MODDIR/$f.restore" "$MODDIR/$f" || ok=0
    done
    for f in service.sh verify.sh recover.sh gsf.sh; do rm -f "$MODDIR/$f" || ok=0; done
    if [ "$ok" = 1 ] && { check_RC1 || check_V10; }; then rm -f "$WORK/upgrade_in_progress" && rm -f "$MODDIR/disable" || ok=0; else ok=0; fi
    [ "$ok" = 1 ] && echo 'ROLLBACK PASS' || echo 'ROLLBACK INCOMPLETE; leave Core disabled; retain backup.'
    sync
  fi
  exit "$rc"
}
trap rollback EXIT
trap 'exit 1' HUP INT TERM
for f in $FILES; do
  mode=0644; case "$f" in post-fs-data.sh|boot-completed.sh|service.sh|action.sh) mode=0755;; esac
  cp "$HELP/new/$f" "$MODDIR/$f.patch" && chown 0:0 "$MODDIR/$f.patch" && chmod "$mode" "$MODDIR/$f.patch" && mv -f "$MODDIR/$f.patch" "$MODDIR/$f" || stop "patch $f"
done
check_new "$MODDIR" || stop 'post-copy verification'
sync
rm "$WORK/upgrade_in_progress" || stop 'clear upgrade marker'
rm "$MODDIR/disable" || stop 'enable Core'
sync
SUCCESS=1
echo 'UPGRADE PASS; fully restart Twoyi once, then use Core Action.'
echo 'No live mount, Google data, device ID or APK changes.'
