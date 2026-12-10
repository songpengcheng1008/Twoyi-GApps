#!/system/bin/sh
set -u
fail() { echo "STOP: $*"; exit 1; }
canon() { [ ! -L "$1" ] && [ "$(readlink -f "$1")" = "$1" ]; }
sha() { sha256sum "$1" | awk '{print $1}'; }
CORE=/data/adb/modules/twoyi_gapps_core
OLD=/data/adb/modules/litegapps
U="$OLD/uninstall.sh"
B="$OLD/uninstall.sh.twoyi-original"
T="$OLD/uninstall.sh.twoyi-new"
EXPECTED=3fc8b147ac55147e449f05b4f417abf11ac977f0c9dc463c7e4c5ac55e0d95f5
STUB='#!/system/bin/sh
# Twoyi cleanup guard: intentionally no package or data removal.
exit 0'
echo '=== Twoyi legacy cleanup guard v1.0 ==='
[ "$(id -u)" = 0 ] || fail 'root required'
[ "$(getprop ro.product.device)" = twoyi_arm64 ] && [ "$(getprop ro.build.version.sdk)" = 33 ] && [ "$(getprop ro.product.cpu.abi)" = arm64-v8a ] || fail 'wrong device'
[ "$(getprop sys.boot_completed)" = 1 ] || fail 'boot incomplete'
[ -d "$CORE" ] && canon "$CORE" || fail 'core missing'
grep -Eq '^version=v1\.0(-rc1)?$' "$CORE/module.prop" || fail 'unknown core version'
for flag in disable remove update; do [ ! -e "$CORE/$flag" ] || fail "core $flag flag"; done
[ -f "$CORE/stage/enabled" ] && [ ! -e "$CORE/stage/pending" ] && [ ! -e "$CORE/stage/blocked" ] || fail 'core not healthy'
grep -q '^PERSISTENT BOOT PASS;' "$CORE/stage/completed.log" || fail 'no completed boot evidence'
[ "$(getprop ro.build.fingerprint)" = "$(cat "$CORE/stage/fingerprint")" ] || fail 'fingerprint differs'
for r in product/etc/permissions system_ext/etc/permissions product/priv-app system_ext/priv-app; do
 t="/system/$r"; s="$CORE/stage/tree/$r"
 awk -v t="$t" -v s="$s" '$5==t || index($5,t "/")==1 {n++; if($5==t && $(NF-1)==s) ok++} END{exit !(n==1 && ok==1)}' /proc/1/mountinfo || fail "not independently mounted: $t"
 echo "MOUNT PASS: $t"
done
for p in com.google.android.gsf com.google.android.gms com.android.vending; do pm path "$p" | grep -q '^package:' || fail "missing $p"; done
[ ! -e /data/adb/modules_update/litegapps ] && [ ! -e /data/adb/modules_update/twoyi_gapps_core ] || fail 'pending module update'
for m in twoyi_gapps_mount twoyi_mount_probe; do
 d="/data/adb/modules/$m"; if [ -d "$d" ]; then [ -f "$d/disable" ] || fail "disable $m and restart first"; fi
done
[ ! -e /data/adb/modules/twoyi_gapps_mount/trial/armed ] || fail 'old trial armed'
if [ ! -d "$OLD" ]; then echo 'Old LiteGapps already absent. Nothing changed.'; exit 0; fi
canon "$OLD" && [ -f "$OLD/disable" ] && [ ! -e "$OLD/remove" ] && [ ! -e "$OLD/update" ] || fail 'disable LiteGapps and restart before cleanup; do not mark remove yet'
grep -q '^id=litegapps$' "$OLD/module.prop" && grep -q '^version=v5.1-twoyi-test1$' "$OLD/module.prop" || fail 'unknown old module'
[ -f "$U" ] && canon "$U" || fail 'unexpected uninstall path'
if [ "$(cat "$U")" = "$STUB" ]; then
 [ -f "$B" ] && canon "$B" && [ "$(sha "$B")" = "$EXPECTED" ] || fail 'guard present but backup invalid'
 echo 'CLEANUP GUARD READY (already applied).'; exit 0
fi
[ "$(sha "$U")" = "$EXPECTED" ] || fail 'uninstall.sh does not match the audited original'
[ ! -e "$B" ] && [ ! -L "$B" ] && [ ! -e "$T" ] && [ ! -L "$T" ] || fail 'unexpected existing backup or temporary file'
cp "$U" "$B" && [ "$(sha "$B")" = "$EXPECTED" ] || fail 'backup failed'
# Keep the original executable's mode, owner, and label for the replacement.
mode=$(stat -c %a "$U") || fail 'stat mode'
owner=$(stat -c %u:%g "$U") || fail 'stat owner'
label=$(ls -ldZ "$U" | awk '{for(i=1;i<=NF;i++) if($i ~ /^u:object_r:/){print $i; exit}}')
[ -n "$label" ] || fail 'label unavailable'
printf '%s\n' "$STUB" > "$T" || fail 'write guard'
chown "$owner" "$T" && chmod "$mode" "$T" || fail 'guard metadata'
/system/bin/chcon "$label" "$T" || fail 'guard label'
[ "$(cat "$T")" = "$STUB" ] || fail 'guard validation'
mv -f "$T" "$U" || fail 'guard replacement'
[ "$(cat "$U")" = "$STUB" ] && [ "$(sha "$B")" = "$EXPECTED" ] || fail 'post-replacement verification'
sync
echo 'CLEANUP GUARD READY. Now use KernelSU UI to uninstall old LiteGapps, Trial1 and Probe; keep Core enabled.'
echo 'No package removal, data deletion, or live mount changes performed.'
