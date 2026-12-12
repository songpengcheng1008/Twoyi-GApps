#!/system/bin/sh
umask 077
LAB=${0%/*}
MODDIR=/data/adb/modules/twoyi_gapps_core
. "$LAB/lab.sh"
. "$LAB/common.sh"
. "$LAB/verify.sh"
. "$LAB/portable.sh"
. "$LAB/import.sh"
. "$LAB/transaction.sh"
. "$LAB/manager.sh"
. "$LAB/commands.sh"
. "$LAB/live-entry.sh"
echo '=== Twoyi GApps Manager v1.1 Beta2 ==='
stop() { echo "STOP: $*"; exit 1; }
[ "$(id -u)" = 0 ] && plain_dir "$LAB" || stop 'root or canonical manager directory unavailable'
[ "$(getprop ro.product.device)" = twoyi_arm64 ] && [ "$(getprop ro.build.version.sdk)" = 33 ] && [ "$(getprop ro.product.cpu.abi)" = arm64-v8a ] && [ "$(getprop sys.boot_completed)" = 1 ] || stop 'unsupported device or boot state'
command -v flock >/dev/null 2>&1 || stop 'flock unavailable'
LOCKROOT="$LAB/.manager-lock"
if absent_path "$LOCKROOT"; then mkdir -m 700 "$LOCKROOT" && chmod g-s "$LOCKROOT" || stop 'lock directory'; fi
private_dir "$LOCKROOT" || stop 'lock directory unsafe'
if ! absent_path "$LOCKROOT/lock"; then plain_file "$LOCKROOT/lock" || stop 'unsafe lock'; fi
exec 9>>"$LOCKROOT/lock" || stop 'lock open'
flock -n 9 || stop 'manager busy'
DOWNLOAD=$(readlink -f /sdcard/Download) && plain_dir "$DOWNLOAD" || stop 'download path'
MODE=$(command_mode "$DOWNLOAD") || stop 'invalid or multiple command selectors; no live changes'
echo "OPERATION: $MODE"
if [ "$MODE" = DIAGNOSE ]; then
  manager_run "$DOWNLOAD" || stop 'one or more checks failed; preserve existing files'
else
  manager_live "$MODE" || stop 'transaction refused or interrupted; retain Manager and journal; inspect before retrying'
fi
