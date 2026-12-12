# Limited live migration. The persistent backup plus pinned live bytes determine
# the transaction state; no untrusted journal/selector is executed.
case "$OP" in MIGRATE_BACKEND|VERIFY_BACKEND|ROLLBACK_BACKEND) ;; *) stop 'invalid migration operation';; esac
[ "$state" = NONE ] || [ "$state" = ROLLED_BACK ] || stop 'active Core transaction'
# Same preconditions for both recognized backend names, including rollback.
[ "$review" = REVIEW_ONLY ] || [ "$review" = ALREADY_NAMED ] || stop 'migration preflight blocked'
# Recheck all pinned files under the shared lock, including the live property.
__RECHECK__
[ -f "$LAB/action.sh" ] && trusted "$LAB/action.sh" && [ "$(hash_file "$LAB/action.sh")" = __ACTION_HASH__ ] || stop 'migration action unsafe'
{ absent_path "$LAB/customize.sh" || { trusted "$LAB/customize.sh" && [ "$(hash_file "$LAB/customize.sh")" = __INSTALLER_HASH__ ]; }; } || stop 'migration installer unsafe'
for f in disable remove update; do absent_path "$LAB/$f" || stop 'backend disabled or pending update'; done
absent_path /data/adb/modules_update/twoyi_gapps_manager || stop 'backend pending update'
probe_status >/dev/null 2>&1 || stop 'migration health failed'
T="$LAB/module.prop"; P="$LAB/.backend-migration-v1"; B="$P/original.prop"
old=__OLD_HASH__; new=__NEW_HASH__
original_meta=$(stat -c '%a %u %g' "$T") || stop 'migration metadata unavailable'
original_label=$(label "$T") || stop 'migration label unavailable'
case "$original_label" in u:object_r:*:s0*) ;; *) stop 'migration label unknown';; esac
case "$original_label" in *[!a-zA-Z0-9_:,.+-]*) stop 'migration label unsafe';; esac
set -- $original_meta
[ "$#" = 3 ] && [ "$2" = 0 ] || stop 'migration metadata unsafe'
case "$1" in 600|644|700|755) ;; *) stop 'migration mode unsupported';; esac
original_mode=$1; original_uid=$2; original_gid=$3
meta_matches() { plain_file "$1" && [ "$(stat -c '%a %u %g %h' "$1")" = "$original_meta 1" ] && [ "$(label "$1")" = "$original_label" ]; }
check_bytes() { meta_matches "$1" && [ "$(hash_file "$1")" = "$2" ]; }
apply_meta() { chown "$original_uid:$original_gid" "$1" && chmod "$original_mode" "$1" || return 1; if [ "$(label "$1")" != "$original_label" ]; then /system/bin/chcon "$original_label" "$1" || return 1; fi; meta_matches "$1"; }
current=$(hash_file "$T") || stop 'migration live hash unavailable'
case "$current" in "$old"|"$new") check_bytes "$T" "$current" || stop 'migration live metadata unsafe';; *) stop 'migration live hash unknown';; esac
backup_ok() { private_dir "$P" && check_bytes "$B" "$old"; }
# Verify never creates a backup or modifies the installed module.
if [ "$OP" = VERIFY_BACKEND ]; then
  backup_ok || stop 'migration backup not verified'
  echo 'MIGRATION HEALTH: PASS'
  echo 'MIGRATION BACKUP: VERIFIED'
  if [ "$current" = "$new" ]; then echo 'MIGRATION RESULT: FORMAL'; else echo 'MIGRATION RESULT: LEGACY'; fi
  echo 'MIGRATION OPERATION: VERIFY_BACKEND'
  echo 'MIGRATION LIVE: PASS'
  exit 0
fi
# An existing backup is immutable. Unknown or damaged backup blocks all writes.
if ! absent_path "$P"; then backup_ok || stop 'migration backup not verified'; fi
if [ "$OP" = MIGRATE_BACKEND ]; then
  [ "$current" = "$old" ] && [ "$review" = REVIEW_ONLY ] || stop 'migration requires legacy backend'
  target=$new
else
  [ "$current" = "$new" ] && backup_ok || stop 'rollback requires migrated backend and valid backup'
  target=$old
fi
D=$(mktemp -d "$LAB/.backend-migration-stage.XXXXXX") || stop 'migration scratch unavailable'
chmod 700 "$D" && chmod g-s "$D" && private_dir "$D" || stop 'migration scratch unsafe'
[ "${D%/*}" = "$LAB" ] || stop 'migration scratch unsafe'
case "${D##*/}" in .backend-migration-stage.*) ;; *) stop 'migration scratch unsafe';; esac
cleanup_live() { private_dir "$D" && rm -rf "$D"; }
trap 'cleanup_live >/dev/null 2>&1 || :' EXIT
# Publish the verified backup directory atomically before touching the live file.
if absent_path "$P"; then
  Q="$D/backup"; mkdir -m 700 "$Q" && chmod g-s "$Q" && private_dir "$Q" || stop 'migration backup directory failed'
  cp "$T" "$Q/original.prop" && apply_meta "$Q/original.prop" && check_bytes "$Q/original.prop" "$old" && sync || stop 'migration backup failed'
  absent_path "$P" && mv "$Q" "$P" && sync || stop 'migration backup publication failed'
fi
backup_ok || stop 'migration backup not verified'
S="$D/staged.prop"
if [ "$OP" = MIGRATE_BACKEND ]; then
  cat > "$S" <<'PINNED_FORMAL_PROP'
__NEW_PROP__PINNED_FORMAL_PROP
else
  cp "$B" "$S" || stop 'migration rollback staging failed'
fi
apply_meta "$S" && check_bytes "$S" "$target" && sync || stop 'migration candidate failed'
# Last check under the shared lock. A same-filesystem rename is the only live write.
check_bytes "$T" "$current" && backup_ok && check_bytes "$S" "$target" && [ "$(stat -c %d "$S")" = "$(stat -c %d "$T")" ] || stop 'migration precommit mismatch'
for f in disable remove update; do absent_path "$LAB/$f" || stop 'backend pending change'; done
absent_path /data/adb/modules_update/twoyi_gapps_manager || stop 'backend pending update'
mv -f "$S" "$T" && sync && check_bytes "$T" "$target" && backup_ok || stop 'migration commit unconfirmed'
probe_status >/dev/null 2>&1 || stop 'migration postcommit health unconfirmed'
cleanup_live || stop 'migration scratch cleanup failed'
trap - EXIT
echo 'MIGRATION HEALTH: PASS'
echo 'MIGRATION BACKUP: VERIFIED'
if [ "$target" = "$new" ]; then echo 'MIGRATION RESULT: FORMAL'; else echo 'MIGRATION RESULT: LEGACY'; fi
echo "MIGRATION OPERATION: $OP"
echo 'MIGRATION LIVE: PASS'
