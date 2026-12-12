# Isolated metadata migration rehearsal. Never target installed module.prop.
[ "$review" = REVIEW_ONLY ] || stop 'migration rehearsal preflight blocked'
probe_status >/dev/null 2>&1 || stop 'migration rehearsal health check failed'
[ "$(stat -c '%u %h' "$LAB/module.prop")" = '0 1' ] || stop 'migration metadata unsafe'
original_meta=$(stat -c '%a %u %g' "$LAB/module.prop") || stop 'migration metadata unavailable'
original_label=$(label "$LAB/module.prop") || stop 'migration label unavailable'
case "$original_label" in u:object_r:*:s0*) ;; *) stop 'migration label unknown';; esac
case "$original_label" in *[!a-zA-Z0-9_:,.+-]*) stop 'migration label unsafe';; esac
set -- $original_meta
[ "$#" = 3 ] && [ "$2" = 0 ] || stop 'migration metadata unsafe'
case "$1" in 600|644|700|755) ;; *) stop 'migration mode unsupported';; esac
original_mode=$1; original_uid=$2; original_gid=$3
original_hash=__OLD_HASH__
candidate_hash=__NEW_HASH__
D=$(mktemp -d "$LAB/.migration-drill.XXXXXX") || stop 'migration scratch unavailable'
# Only this freshly created private directory is removed, never an old journal.
cleanup_drill() { private_dir "$D" && rm -rf "$D"; }
trap 'cleanup_drill >/dev/null 2>&1 || :' EXIT
chmod 700 "$D" && chmod g-s "$D" && private_dir "$D" || stop 'migration scratch unsafe'
[ "${D%/*}" = "$LAB" ] || stop 'migration scratch unsafe'
case "${D##*/}" in .migration-drill.*) ;; *) stop 'migration scratch unsafe';; esac
meta_matches() {
  plain_file "$1" && [ "$(stat -c '%a %u %g %h' "$1")" = "$original_meta 1" ] && [ "$(label "$1")" = "$original_label" ];
}
apply_meta() {
  chown "$original_uid:$original_gid" "$1" && chmod "$original_mode" "$1" || return 1
  if [ "$(label "$1")" != "$original_label" ]; then /system/bin/chcon "$original_label" "$1" || return 1; fi
  meta_matches "$1"
}
check_bytes() { meta_matches "$1" && [ "$(hash_file "$1")" = "$2" ]; }
T="$D/target.prop"; B="$D/backup.prop"; C="$D/candidate.prop"; S="$D/staged.prop"
cp "$LAB/module.prop" "$B" && apply_meta "$B" && check_bytes "$B" "$original_hash" || stop 'migration backup failed'
cat > "$C" <<'PINNED_FORMAL_PROP'
__NEW_PROP__PINNED_FORMAL_PROP
apply_meta "$C" && check_bytes "$C" "$candidate_hash" || stop 'migration candidate failed'
cp "$B" "$T" && apply_meta "$T" && check_bytes "$T" "$original_hash" || stop 'migration target setup failed'
# Fixed paths under private scratch. Verify source and target immediately before rename.
stage_replace() {
  check_bytes "$T" "$2" && check_bytes "$1" "$3" && absent_path "$S" || return 1
  cp "$1" "$S" && apply_meta "$S" && check_bytes "$S" "$3" && sync
}
commit_replace() {
  check_bytes "$T" "$1" && check_bytes "$S" "$2" && mv -f "$S" "$T" && sync && check_bytes "$T" "$2"
}
recover_drill() {
  check_bytes "$B" "$original_hash" || return 1
  if check_bytes "$T" "$original_hash"; then
    if ! absent_path "$S"; then check_bytes "$S" "$candidate_hash" && rm "$S" || return 1; fi
  elif check_bytes "$T" "$candidate_hash"; then
    absent_path "$S" && stage_replace "$B" "$candidate_hash" "$original_hash" && commit_replace "$candidate_hash" "$original_hash" || return 1
  else return 1; fi
  check_bytes "$T" "$original_hash" && absent_path "$S"
}
echo 'MIGRATION HEALTH: PASS'
# Normal migration and explicit rollback.
stage_replace "$C" "$original_hash" "$candidate_hash" && commit_replace "$original_hash" "$candidate_hash" || stop 'migration normal drill failed'
echo 'MIGRATION NORMAL: PASS'
recover_drill || stop 'migration rollback drill failed'
echo 'MIGRATION ROLLBACK: PASS'
# Simulated interruption before and after the single atomic rename.
stage_replace "$C" "$original_hash" "$candidate_hash" && recover_drill || stop 'migration precommit drill failed'
echo 'MIGRATION PRECOMMIT INTERRUPTION: PASS'
stage_replace "$C" "$original_hash" "$candidate_hash" && commit_replace "$original_hash" "$candidate_hash" && recover_drill || stop 'migration postcommit drill failed'
echo 'MIGRATION POSTCOMMIT INTERRUPTION: PASS'
# Corrupted input must not replace target; restore the scratch fixture only.
printf '\n# invalid\n' >> "$C" || stop 'migration corrupt drill setup failed'
if stage_replace "$C" "$original_hash" "$candidate_hash"; then stop 'migration bad candidate accepted'; fi
check_bytes "$T" "$original_hash" && absent_path "$S" || stop 'migration bad candidate changed target'
echo 'MIGRATION BAD CANDIDATE: REJECTED'
printf '\n# invalid\n' >> "$B" || stop 'migration corrupt drill setup failed'
if recover_drill; then stop 'migration bad backup accepted'; fi
check_bytes "$T" "$original_hash" && absent_path "$S" || stop 'migration bad backup changed target'
echo 'MIGRATION BAD BACKUP: REJECTED'
# Revalidate installed bytes and metadata, not just scratch state.
check_bytes "$LAB/module.prop" "$original_hash" || stop 'migration live metadata changed'
cleanup_drill || stop 'migration scratch cleanup failed'
trap - EXIT
echo 'MIGRATION LIVE PROP: UNCHANGED'
echo 'MIGRATION SCRATCH CLEANUP: PASS'
echo 'MIGRATION DRILL: PASS'
