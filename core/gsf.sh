# Sourced by Action. Never writes Google databases or sends network requests.
valid_gsf_id() {
  case "$1" in ''|*[!0-9]*) return 1;; esac
  [ "${#1}" -le 20 ] && [ -n "$(printf '%s' "$1" | tr -d 0)" ]
}
gsf_status() {
  local user value='' db out uri candidate sum previous
  echo '--- GSF registration (private output) ---'
  echo 'Do not share this section unredacted. Official page: https://www.google.com/android/uncertified/'
  user=$(bounded 5 cmd activity get-current-user 2>/dev/null) || { echo 'Current user unavailable'; return 1; }
  [ "$user" = 0 ] || { echo 'Only Android user 0 supported'; return 1; }
  if ! bounded 8 pm path --user 0 com.google.android.gsf 2>/dev/null | grep -q '^package:'; then
    echo 'GSF package unavailable; ID lookup skipped. Do not clear GSF data.'; return 1
  fi
  if command -v sqlite3 >/dev/null 2>&1; then
    for db in /data/user/0/com.google.android.gsf/databases/gservices.db /data/user_de/0/com.google.android.gsf/databases/gservices.db /data/data/com.google.android.gsf/databases/gservices.db; do
      [ -f "$db" ] || continue
      out=$(bounded 8 sqlite3 -readonly "$db" "SELECT value FROM main WHERE name='android_id' LIMIT 1;" 2>/dev/null) || continue
      if valid_gsf_id "$out"; then value=$out; break; fi
    done
  fi
  if [ -z "$value" ] && command -v content >/dev/null 2>&1; then
    for uri in content://com.google.android.gsf.gservices content://com.google.android.gsf.gservices/main; do
      out=$(bounded 8 content query --user 0 --uri "$uri" --projection value --where "name='android_id'" 2>/dev/null) || continue
      candidate=$(printf '%s\n' "$out" | sed -n 's/^Row: [0-9][0-9]* value=\([0-9][0-9]*\)$/\1/p')
      if valid_gsf_id "$candidate"; then value=$candidate; break; fi
    done
  fi
  [ -n "$value" ] || { echo 'GSF ID LOOKUP NOT AVAILABLE; no baseline changed.'; return 1; }
  printf 'GSF ID (decimal): %s\n' "$value"
  sum=$(printf '%s' "$value" | sha256sum) || return 1; sum=${sum%% *}
  if [ -f "$WORK/gsf_id.sha256" ]; then
    previous=$(cat "$WORK/gsf_id.sha256")
    if [ "$previous" = "$sum" ]; then echo 'GSF ID UNCHANGED vs local baseline'; else echo 'GSF ID CHANGED vs local baseline; verify official registration. Baseline retained.'; fi
  else
    (umask 077; printf '%s\n' "$sum" > "$WORK/gsf_id.sha256") || return 1
    echo 'GSF ID BASELINE SAVED (hash only)'
  fi
  echo 'GSF ID LOOKUP PASS; not proof of certification or service access.'
}
