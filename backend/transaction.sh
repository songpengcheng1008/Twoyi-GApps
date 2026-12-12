# Private scratch only. These functions are not an actual live updater.
# Never execute or source candidate files. No APK, mount, account or GSF writes.
FILES='action.sh common.sh prepare.sh post-fs-data.sh boot-completed.sh service.sh verify.sh recover.sh gsf.sh module.prop'
known() { case "$2" in rc1|final) check_version "$1" "$LAB/manifest-$2.sha256";; *) return 1;; esac; }
private_dir() { plain_dir "$1" && [ "$(stat -c '%a %u' "$1")" = "700 $(id -u)" ]; }
copy_set() {
  local src="$1" dst="$2" f
  plain_dir "$src" && private_dir "$dst" || return 1
  for f in $FILES; do
    plain_file "$src/$f" || return 1
    [ ! -e "$dst/$f" ] && [ ! -L "$dst/$f" ] || return 1
    cp "$src/$f" "$dst/$f" && chmod 600 "$dst/$f" && cmp -s "$src/$f" "$dst/$f" || return 1
  done
}
match_set() {
  local a="$1" b="$2" f
  for f in $FILES; do
    plain_file "$a/$f" && plain_file "$b/$f" && cmp -s "$a/$f" "$b/$f" || return 1
  done
}
# Only accept a private transaction directory directly under the lab's scratch.
check_tx() {
  private_dir "$1" && private_dir "${1%/*}" || return 1
  case "${1%/*}" in "$LAB"/.txn-drill.*) ;; *) return 1;; esac
  case "${1##*/}" in normal|interrupt1|interrupt5|interrupt10|commit_interrupt|bad_candidate|bad_backup) ;; *) return 1;; esac
}
marker() {
  local d="$1" value="$2"
  check_tx "$d" || return 1
  [ ! -e "$d/state.tmp" ] && [ ! -L "$d/state.tmp" ] || return 1
  printf '%s\n' "$value" > "$d/state.tmp" && chmod 600 "$d/state.tmp" && mv -f "$d/state.tmp" "$d/state" && sync
}
prepare_tx() {
  local d="$1" original="$2" from="$3" to="$4" p
  check_tx "$d" && known "$original" "$from" && known "$LAB/candidates/$to" "$to" || return 1
  for p in live backup candidate; do mkdir -m 700 "$d/$p" || return 1; done
  copy_set "$original" "$d/live" && copy_set "$original" "$d/backup" && copy_set "$LAB/candidates/$to" "$d/candidate" || return 1
  known "$d/live" "$from" && known "$d/backup" "$from" && known "$d/candidate" "$to" && match_set "$d/live" "$d/backup" || return 1
  marker "$d" PREPARED
}
replace_one() {
  local from="$1" to="$2" f="$3"
  private_dir "$from" && private_dir "$to" && plain_file "$from/$f" && plain_file "$to/$f" || return 1
  [ ! -e "$to/$f.tmp" ] && [ ! -L "$to/$f.tmp" ] || return 1
  cp "$from/$f" "$to/$f.tmp" && chmod 600 "$to/$f.tmp" && cmp -s "$from/$f" "$to/$f.tmp" && mv -f "$to/$f.tmp" "$to/$f" && cmp -s "$from/$f" "$to/$f"
}
apply_tx() {
  local d="$1" from="$2" to="$3" stop="$4" f n=0
  check_tx "$d" && plain_file "$d/state" && [ "$(cat "$d/state")" = PREPARED ] || return 1
  known "$d/live" "$from" && known "$d/backup" "$from" && match_set "$d/live" "$d/backup" && known "$d/candidate" "$to" || return 1
  marker "$d" APPLYING || return 1
  for f in $FILES; do
    replace_one "$d/candidate" "$d/live" "$f" || return 1
    n=$((n+1))
    [ "$n" != "$stop" ] || return 75 # injected stop, NOT real kill or power loss
  done
  known "$d/live" "$to" && match_set "$d/live" "$d/candidate" || return 1
  sync
  marker "$d" COMMITTED || return 1
  [ "$stop" != committed ] || return 75
  marker "$d" DONE
}
recover_tx() {
  local d="$1" from="$2" to="$3" f state
  check_tx "$d" && plain_file "$d/state" || return 1
  state=$(cat "$d/state") || return 1
  case "$state" in
    PREPARED|APPLYING|ROLLING_BACK)
      # Validate trusted backup before changing ANY simulated live files.
      known "$d/backup" "$from" || return 1
      marker "$d" ROLLING_BACK || return 1
      for f in $FILES; do replace_one "$d/backup" "$d/live" "$f" || return 1; done
      known "$d/live" "$from" && match_set "$d/live" "$d/backup" || return 1
      marker "$d" ROLLED_BACK;;
    COMMITTED|DONE)
      known "$d/candidate" "$to" && known "$d/live" "$to" && match_set "$d/live" "$d/candidate" || return 1
      marker "$d" DONE;;
    ROLLED_BACK)
      known "$d/backup" "$from" && known "$d/live" "$from" && match_set "$d/live" "$d/backup";;
    *) return 1;;
  esac
}
run_drill() (
  umask 077
  local original="$1" from="$2" to="$3" scratch d c stop rc h
  plain_dir "$LAB" && known "$original" "$from" || return 1
  scratch=$(mktemp -d "$LAB/.txn-drill.XXXXXX") || return 1
  trap 'rm -rf "$scratch"' EXIT
  trap 'exit 1' HUP INT TERM
  chmod 700 "$scratch" && chmod g-s "$scratch" && private_dir "$scratch" || return 1
  # A separate transaction for each case; no reuse of real module directories.
  for c in normal interrupt1 interrupt5 interrupt10 commit_interrupt bad_candidate bad_backup; do
    d="$scratch/$c"; mkdir -m 700 "$d" || return 1
    prepare_tx "$d" "$original" "$from" "$to" || return 1
    case "$c" in
      normal) apply_tx "$d" "$from" "$to" none && [ "$(cat "$d/state")" = DONE ] && known "$d/live" "$to" || return 1;;
      interrupt1|interrupt5|interrupt10|commit_interrupt)
        case "$c" in commit_interrupt) stop=committed;; *) stop=${c#interrupt};; esac
        rc=0; apply_tx "$d" "$from" "$to" "$stop" || rc=$?
        [ "$rc" = 75 ] && recover_tx "$d" "$from" "$to" && recover_tx "$d" "$from" "$to" || return 1
        if [ "$c" = commit_interrupt ]; then [ "$(cat "$d/state")" = DONE ] && known "$d/live" "$to" || return 1
        else [ "$(cat "$d/state")" = ROLLED_BACK ] && match_set "$original" "$d/live" || return 1; fi;;
      bad_candidate)
        printf '\n# simulated corruption\n' >> "$d/candidate/action.sh" || return 1
        if apply_tx "$d" "$from" "$to" none; then return 1; fi
        [ "$(cat "$d/state")" = PREPARED ] && match_set "$original" "$d/live" || return 1;;
      bad_backup)
        rc=0; apply_tx "$d" "$from" "$to" 1 || rc=$?
        [ "$rc" = 75 ] || return 1
        printf '\n# simulated corruption\n' >> "$d/backup/action.sh" || return 1
        h=$(hash_file "$d/live/action.sh") || return 1
        if recover_tx "$d" "$from" "$to"; then return 1; fi
        [ "$(cat "$d/state")" = APPLYING ] && [ "$(hash_file "$d/live/action.sh")" = "$h" ] || return 1;;
    esac
    echo "DRILL $c: PASS"
  done
  known "$original" "$from" || return 1
  echo 'ORIGINAL CORE HASH CHECK: PASS'
  rm -rf "$scratch" && [ ! -e "$scratch" ] && [ ! -L "$scratch" ] || return 1
  trap - EXIT HUP INT TERM
  echo 'PRIVATE DRILL CLEANUP: PASS'
)
