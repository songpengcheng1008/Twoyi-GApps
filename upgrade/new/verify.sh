# Shared verification: current mount and package state, not old logs.
# Android toybox / BusyBox timeout; fail closed if unavailable.
bounded() { command -v timeout >/dev/null 2>&1 || return 125; timeout "$@"; }
mounts_ok() {
  local r t inf rec
  for r in $TARGETS; do
    t="/system/$r"
    for inf in /proc/self/mountinfo /proc/1/mountinfo; do
      rec=$(records "$t" "$inf") || return 1
      printf '%s\n' "$rec" | awk -v t="$t" -v s="$WORK/tree/$r" '$5==t && $(NF-1)==s {n++} END{exit n!=1}' || return 1
    done
  done
  (core_check /system size) || return 1
}
packages_ok() {
  local p result
  for p in com.google.android.gsf com.google.android.gms com.android.vending; do
    result=$(bounded 8 pm path --user 0 "$p" 2>/dev/null) || return 1
    printf '%s\n' "$result" | grep -q '^package:' || return 1
    echo "PACKAGE PASS: $p"
  done
}
confirm_once() {
  [ -f "$WORK/enabled" ] && [ -f "$WORK/pending" ] && [ ! -e "$WORK/blocked" ] && [ ! -e "$WORK/upgrade_in_progress" ] || return 1
  [ ! -e "$MODDIR/disable" ] && [ ! -e "$MODDIR/remove" ] || return 1
  [ "$(getprop sys.boot_completed)" = 1 ] || return 1
  grep -q '^BOOT MOUNT PASS;' "$WORK/boot.log" || return 1
  mounts_ok && packages_ok || return 1
  # Clear retry first: if interrupted before clearing pending, another retry is
  # allowed only after a fully verified healthy boot.
  rm -f "$WORK/retry_used" || return 1
  rm "$WORK/pending" || return 1
  sync
  echo 'PERSISTENT BOOT PASS; next boot enabled.'
}
confirm_worker() {
  local attempts="$1" i=0
  [ -f "$WORK/pending" ] && [ ! -e "$WORK/blocked" ] || return 0
  mkdir "$WORK/confirm.lock" 2>/dev/null || return 0
  (
    trap 'rmdir "$WORK/confirm.lock" 2>/dev/null || :' EXIT
    trap 'exit 1' HUP INT TERM
    echo "=== v1.0.1 confirmation: $attempts attempts max ==="
    while [ "$i" -lt "$attempts" ]; do
      [ -f "$WORK/pending" ] || exit 0
      [ ! -e "$WORK/blocked" ] && [ ! -e "$WORK/upgrade_in_progress" ] || exit 1
      i=$((i+1)); echo "Attempt $i; boot=$(getprop sys.boot_completed)"
      if confirm_once; then exit 0; fi
      [ "$i" -ge "$attempts" ] || sleep 5
    done
    echo 'CONFIRM DEFERRED: pending retained; no live mount changes.'
    exit 1
  ) >> "$WORK/completed.log" 2>&1
}
