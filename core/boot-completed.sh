#!/system/bin/sh
MODDIR=${0%/*}
. "$MODDIR/common.sh"
[ -f "$WORK/pending" ] && [ ! -e "$WORK/blocked" ] || exit 0
{
 echo '=== persistent boot verification ==='
 [ "$(getprop sys.boot_completed)" = 1 ] || exit 1
 grep -q '^BOOT MOUNT PASS;' "$WORK/boot.log" || exit 1
 for r in $TARGETS; do
   t="/system/$r"; rec=$(records "$t" /proc/1/mountinfo) || exit 1
   printf '%s\n' "$rec" | awk -v t="$t" -v s="$WORK/tree/$r" '$5==t && $(NF-1)==s {ok=1} END{exit !ok}' || exit 1
 done
 for p in com.google.android.gsf com.google.android.gms com.android.vending; do
   result=$(pm path "$p") || exit 1
   [ -n "$result" ] || exit 1
   printf '%s\n' "$p: $result"
 done
 core_check /system size
 rm "$WORK/pending" || exit 1
 sync
 echo 'PERSISTENT BOOT PASS; next boot enabled.'
} > "$WORK/completed.log" 2>&1
