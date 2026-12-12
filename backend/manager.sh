# Only calls known script checks, copies and isolated rehearsal. Never live replacement.
absent_path() { [ ! -e "$1" ] && [ ! -L "$1" ]; }
verify_old_import() (
  local download="$1" f
  f="$download/Twoyi-GApps-Alpha2/roundtrip.tar"
  if absent_path "$f"; then echo 'LEGACY IMPORT: NOT PRESENT (optional)'; return 0; fi
  plain_dir "$download/Twoyi-GApps-Alpha2" || return 1
  echo '--- Independent Alpha2 import ---'
  import_drill "$f"
)
manager_run() (
  local download="$1" v to value ref f
  download=$(readlink -f "$download" 2>/dev/null) && plain_dir "$download" || { echo 'DOWNLOAD DIRECTORY: NOT VERIFIED'; return 1; }
  # Independent import works before checking whether a live Core exists.
  verify_old_import "$download" || return 1
  if absent_path "$MODDIR"; then echo 'LIVE CORE: ABSENT; import-only session; no installation performed'; return 0; fi
  (check_device) >/dev/null 2>&1 || { echo 'CORE DEVICE CHECK: FAIL'; return 1; }
  if check_version "$MODDIR" "$LAB/manifest-rc1.sha256"; then v=rc1; to=final; echo 'CORE VERSION: v1.0.1-RC1';
  elif check_version "$MODDIR" "$LAB/manifest-final.sha256"; then v=final; to=rc1; echo 'CORE VERSION: v1.0.1';
  else version_diagnostic "$MODDIR"; echo 'CORE VERSION: UNKNOWN'; return 1; fi
  for f in disable remove update stage/pending stage/blocked stage/retry_used stage/upgrade_in_progress stage/confirm.lock; do absent_path "$MODDIR/$f" || { echo "CORE STATE: $f"; return 1; }; done
  absent_path /data/adb/modules_update/twoyi_gapps_core || return 1
  plain_dir "$WORK" && [ "$(cat "$WORK/enabled" 2>/dev/null)" = enabled ] && [ "$(getprop ro.build.fingerprint)" = "$(cat "$WORK/fingerprint" 2>/dev/null)" ] || return 1
  (mounts_ok && packages_ok) >/dev/null 2>&1 || { echo 'LIVE CORE: FAIL'; return 1; }
  echo 'LIVE CORE: PASS'
  (core_check "$WORK/tree" hash) >/dev/null 2>&1 || { echo 'PAYLOAD HASHES: FAIL'; return 1; }
  echo 'PAYLOAD HASHES: PASS'
  value=$(read_gsf) || value=''
  id_status "$value" "$WORK/gsf_id.sha256" || :
  unset value
  snapshot "$MODDIR" "$LAB/snapshots" "$v" "$LAB/manifest-$v.sha256" || return 1
  make_archive "$LAB/snapshots/$v" "$LAB/portable" "$v" "$LAB/manifest-$v.sha256" || return 1
  ref="$LAB/portable/$v.tar"
  export_archive "$ref" "$download" "$v" || return 1
  echo '--- Independent validation of current archive ---'
  import_drill "$download/Twoyi-GApps-Beta2-$v/script-backup.tar" || return 1
  echo '--- Isolated transaction rehearsal ---'
  run_drill "$MODDIR" "$v" "$to" || return 1
  check_version "$MODDIR" "$LAB/manifest-$v.sha256" || return 1
  echo 'BETA2 PASS; Core unchanged; no live upgrade or rollback performed.'
)
