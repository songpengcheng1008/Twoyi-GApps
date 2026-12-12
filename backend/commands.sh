# Fixed directory names are selectors only. No shared file is executed or sourced.
command_mode() (
  local d e selected= n=0
  d="$1/Twoyi-GApps-Beta2-Commands"
  if absent_path "$d"; then echo DIAGNOSE; return 0; fi
  plain_dir "$d" || return 1
  for e in "$d"/* "$d"/.[!.]* "$d"/..?*; do
    absent_path "$e" && continue
    plain_dir "$e" || return 1
    case "${e##*/}" in PREPARE_UPGRADE|APPLY_UPGRADE|VERIFY_UPGRADE|ROLLBACK|VERIFY_ROLLBACK|RECOVER_INTERRUPTED) selected=${e##*/};; *) return 1;; esac
    n=$((n+1)); [ "$n" -le 1 ] || return 1
  done
  printf '%s\n' "${selected:-DIAGNOSE}"
)
# This is called only by a manual Action with a single explicit selector.
# No live operations are reachable from normal diagnosis.
live_dispatch() {
  local op="$1" state
  if absent "$TX"; then
    [ "$op" = PREPARE_UPGRADE ] || { echo 'NO TRANSACTION; prepare explicitly first'; return 1; }
    prepare; return $?
  fi
  private_dir "$TX" && plain_file "$TX/state" && validate_tx && mixed_ok || return 1
  state=$(cat "$TX/state") || return 1
  case "$op:$state" in
    PREPARE_UPGRADE:PREPARED) match_set "$CORE" "$TX/backup" && echo 'TRANSACTION: PREPARED; no further changes';;
    APPLY_UPGRADE:PREPARED) apply;;
    APPLY_UPGRADE:DONE|APPLY_UPGRADE:ROLLBACK_READY) match_set "$CORE" "$LAB/candidates/final" && echo 'TRANSACTION: already upgraded; no further changes';;
    VERIFY_UPGRADE:DONE|VERIFY_UPGRADE:ROLLBACK_READY) match_set "$CORE" "$LAB/candidates/final" && absent "$CORE/.twoyi-alpha31.tmp" && marker ROLLBACK_READY && echo 'FINAL VERSION: VERIFIED; rollback requires explicit ROLLBACK selector.';;
    ROLLBACK:ROLLBACK_READY) match_set "$CORE" "$LAB/candidates/final" && rollback;;
    ROLLBACK:ROLLED_BACK|VERIFY_ROLLBACK:ROLLED_BACK) match_set "$CORE" "$TX/backup" && absent "$CORE/.twoyi-alpha31.tmp" && echo 'TRANSACTION: ROLLED_BACK; original version verified; no further changes.';;
    RECOVER_INTERRUPTED:APPLYING|RECOVER_INTERRUPTED:ROLLING_BACK) rollback;;
    RECOVER_INTERRUPTED:COMMITTED) match_set "$CORE" "$LAB/candidates/final" && absent "$CORE/.twoyi-alpha31.tmp" && marker DONE && echo 'TRANSACTION: DONE; committed version verified';;
    *) echo 'TRANSACTION: operation not permitted in current state; no changes'; return 1;;
  esac
}
