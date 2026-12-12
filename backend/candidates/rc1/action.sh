#!/system/bin/sh
MODDIR=${0%/*}
. "$MODDIR/common.sh"
. "$MODDIR/verify.sh"
. "$MODDIR/recover.sh"
. "$MODDIR/gsf.sh"
check_device
[ ! -e "$WORK/upgrade_in_progress" ] || fail 'incomplete upgrade; inspect backup'
echo '=== Twoyi GApps Core v1.0.1 RC1 ==='
for f in enabled pending blocked retry_used; do if [ -f "$WORK/$f" ]; then echo "$f: $(cat "$WORK/$f")"; else echo "$f: absent"; fi; done
for f in boot.log completed.log; do echo "--- current $f ---"; [ ! -f "$WORK/$f" ] || cat "$WORK/$f"; done
for f in boot.log.previous completed.log.previous; do [ ! -f "$WORK/$f" ] || echo "Previous log available: $f"; done
if [ -f "$WORK/blocked" ]; then
  manual_rearm; exit $?
fi
if [ -f "$WORK/pending" ]; then confirm_worker 1 || :; fi
if mounts_ok && packages_ok; then echo 'LIVE CORE PASS'; else echo 'LIVE CORE NOT VERIFIED'; fi
for f in pending blocked retry_used; do [ ! -f "$WORK/$f" ] && echo "FINAL $f: absent" || echo "FINAL $f: present"; done
gsf_status || :
