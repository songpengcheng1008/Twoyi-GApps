#!/system/bin/sh
MODDIR=$1
. "$MODDIR/common.sh"
check_device
[ "$(getprop sys.boot_completed)" = 1 ] || fail 'prepare only after boot'
[ ! -e /data/adb/metamodule ] || fail 'unexpected metamodule'
[ ! -e "$WORK" ] || fail 'stage already exists'
OLD=/data/adb/modules/twoyi_gapps_mount/trial
[ ! -e "$OLD/armed" ] || fail 'old trial armed; conflict'
[ ! -d /data/adb/modules/twoyi_gapps_core ] || fail 'Core only supports first installation, not live replacement'
mkdir -m 0700 "$WORK" || fail 'mkdir stage'
getprop ro.build.fingerprint > "$WORK/fingerprint" || fail 'fingerprint'
core_check "$SRC" hash
# Assign known successful trial metadata only to bundled payload, never to system files.
find "$SRC" -print > "$WORK/payload.abs" || fail 'payload manifest'
while IFS= read -r p; do
  canonical "$p" || fail "noncanonical payload: $p"
  if [ -d "$p" ]; then mode=755; elif [ -f "$p" ]; then mode=644; else fail "unsupported payload: $p"; fi
  chown 0:0 "$p" && chmod "$mode" "$p" && /system/bin/chcon u:object_r:system_file:s0 "$p" || fail "payload metadata: $p"
  [ "$(label "$p")" = u:object_r:system_file:s0 ] || fail "payload label: $p"
done < "$WORK/payload.abs"
# Recognize either four known live Trial1 mounts or no target mounts. Never mix.
live=0
for r in $TARGETS; do
 t="/system/$r"; rec=$(records "$t" /proc/1/mountinfo) || fail 'mountinfo'
 if [ -n "$rec" ]; then
   [ "$(printf '%s\n' "$rec" | wc -l)" = 1 ] || fail "nested mounts: $t"
   printf '%s\n' "$rec" | awk -v t="$t" -v s="$OLD/tree/$r" '$5==t && $(NF-1)==s {ok=1} END{exit !ok}' || fail "unknown mount: $t"
   live=$((live+1))
 fi
done
[ "$live" = 0 ] || [ "$live" = 4 ] || fail 'partial live trial'
if [ "$live" = 4 ]; then
 [ -f "$OLD/consumed" ] && [ "$(cat "$OLD/fingerprint")" = "$(cat "$WORK/fingerprint")" ] || fail 'unrecognized prior trial'
 echo 'MIGRATION: preserving verified original manifest from active Trial1'
fi
for r in $TARGETS; do
 t="/system/$r"; d="$WORK/tree/$r"; key=$(echo "$r" | tr / _)
 if [ "$live" = 4 ]; then
   manifest "$t" "$WORK/current" && cmp -s "$WORK/current" "$OLD/$key.merged" || fail "live trial tree changed: $r"
   cp "$OLD/$key.original" "$WORK/$key.original" || fail 'copy original manifest'
 else
   check_target "$t"
   manifest "$t" "$WORK/$key.original" || fail "original manifest: $t"
 fi
 n=$(wc -l < "$WORK/$key.original"); [ "$n" -le 1500 ] || fail 'too many original entries'
 total=0
 while IFS= read -r line; do
   type=${line%% *}; rel=${line#* }
   case "$rel" in ''|/*) ;; *) fail 'invalid relative path';; esac
   case "$rel" in *[!a-zA-Z0-9_./+-]*|*/../*|*/..|*/./*|*/.) fail 'invalid path';; esac
   p="$t$rel"; q="$d$rel"
   canonical "$p" || fail "noncanonical: $p"
   case "$type" in d) [ -d "$p" ] || fail "missing dir: $p";; f) [ -f "$p" ] || fail "missing file: $p"; s=$(stat -c %s "$p") || fail 'stat'; total=$((total+s)); [ "$total" -le 536870912 ] || fail 'tree size limit';; *) fail 'invalid manifest type';; esac
   copy_entry "$p" "$q"
 done < "$WORK/$key.original"
 manifest "$d" "$WORK/clone" && cmp -s "$WORK/clone" "$WORK/$key.original" || fail "original clone differs: $r"
 echo "ORIGINAL CLONE PASS: $r"
done
for r in system_ext/priv-app/GoogleServicesFramework product/priv-app/GmsCore product/priv-app/Phonesky system_ext/etc/permissions/com.google.android.gsf.xml product/etc/permissions/com.google.android.gms.xml product/etc/permissions/com.android.vending.xml; do
 a="$SRC/$r"; b="$WORK/tree/$r"
 [ ! -e "$b" ] && [ ! -L "$b" ] || fail "refusing overwrite: $r"
 manifest "$a" "$WORK/payload-list" || fail 'payload list'
 while IFS= read -r p; do copy_entry "$p" "$b${p#"$a"}"; done < "$WORK/payload-list.abs"
done
core_check "$WORK/tree" hash
for r in $TARGETS; do
 t="/system/$r"; d="$WORK/tree/$r"; key=$(echo "$r" | tr / _)
 while IFS= read -r line; do rel=${line#* }; verify_entry "$t$rel" "$d$rel" || fail "original changed: $r$rel"; done < "$WORK/$key.original"
 manifest "$d" "$WORK/$key.merged" || fail 'merged manifest'
 echo "MERGED TREE PASS: $r"
done
printf '%s\n' enabled > "$WORK/enabled" || fail 'enable marker'
sync
echo 'PREPARE PASS; PERSISTENT MODE READY'
