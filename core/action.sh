#!/system/bin/sh
MODDIR=${0%/*}
. "$MODDIR/common.sh"
echo '=== Twoyi GApps Core persistent v1.0 ==='
for f in enabled pending blocked; do if [ -f "$WORK/$f" ]; then echo "$f: $(cat "$WORK/$f")"; else echo "$f: absent"; fi; done
for f in boot.log completed.log; do echo "--- $f ---"; [ ! -f "$WORK/$f" ] || cat "$WORK/$f"; done
for p in com.google.android.gsf com.google.android.gms com.android.vending; do echo "$p"; pm path "$p" 2>&1 || :; done
for r in $TARGETS; do records "/system/$r" /proc/1/mountinfo; done
echo 'Action is read-only. Disable module then fully restart to stop mounting. Back up account/app data first.'
