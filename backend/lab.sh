# No mounts, no changes to Core or Google data. Only write own private snapshot.
plain_file() { [ -f "$1" ] && [ ! -L "$1" ] && [ "$(readlink -f "$1")" = "$1" ]; }
plain_dir() { [ -d "$1" ] && [ ! -L "$1" ] && [ "$(readlink -f "$1")" = "$1" ]; }
hash_file() { plain_file "$1" || return 1; local h; h=$(sha256sum "$1" 2>/dev/null) || return 1; printf '%s\n' "${h%% *}"; }
check_version() {
  local base="$1" list="$2" h f actual
  plain_dir "$base" || return 1
  while read -r h f; do
    case "$f" in common.sh|post-fs-data.sh|boot-completed.sh|service.sh|verify.sh|recover.sh|gsf.sh|action.sh|module.prop) ;; *) return 1;; esac
    actual=$(hash_file "$base/$f") || return 1
    [ "$actual" = "$h" ] || return 1
  done < "$list"
  actual=$(hash_file "$base/prepare.sh") || return 1
  grep -Fxq "$actual" "$LAB/allowed-prepare.sh.sha256" || return 1
  # customize.sh is an installer hook, removed after install by standard KSU.
  # If present it must still match a known hash; dangling symlinks fail closed.
  if [ -e "$base/customize.sh" ] || [ -L "$base/customize.sh" ]; then
    actual=$(hash_file "$base/customize.sh") || return 1
    grep -Fxq "$actual" "$LAB/allowed-customize.sh.sha256" || return 1
  fi
}
# Report only fixed filenames and statuses, not paths, raw hashes or contents.
version_diagnostic() {
  local base="$1" f actual r q
  plain_dir "$base" || { echo 'CORE DIRECTORY: NOT VERIFIED'; return 1; }
  for f in common.sh prepare.sh customize.sh post-fs-data.sh boot-completed.sh service.sh verify.sh recover.sh gsf.sh action.sh module.prop; do
    if [ -L "$base/$f" ]; then echo "FILE $f: SYMLINK REJECTED"; continue; fi
    if [ ! -e "$base/$f" ]; then
      if [ "$f" = customize.sh ]; then echo "FILE $f: OPTIONAL ABSENT"; else echo "FILE $f: REQUIRED MISSING"; fi
      continue
    fi
    actual=$(hash_file "$base/$f") || { echo "FILE $f: UNREADABLE OR NONCANONICAL"; continue; }
    case "$f" in
      prepare.sh|customize.sh)
        if grep -Fxq "$actual" "$LAB/allowed-$f.sha256"; then echo "FILE $f: KNOWN"; else echo "FILE $f: HASH MISMATCH"; fi;;
      *)
        r=0; q=0
        grep -Fxq "$actual  $f" "$LAB/manifest-rc1.sha256" && r=1
        grep -Fxq "$actual  $f" "$LAB/manifest-final.sha256" && q=1
        case "$r$q" in 11) echo "FILE $f: BOTH";; 10) echo "FILE $f: RC1";; 01) echo "FILE $f: FINAL";; *) echo "FILE $f: HASH MISMATCH";; esac;;
    esac
  done
}
# Output only predefined statuses. Never output raw ID, digest, package path or logs.
valid_id() { case "$1" in ''|*[!0-9]*) return 1;; esac; [ "${#1}" -le 20 ] && [ -n "$(printf '%s' "$1" | tr -d 0)" ]; }
id_status() {
  local value="$1" baseline="$2" h old
  valid_id "$value" || { echo 'GSF ID: UNAVAILABLE'; return 1; }
  if ! plain_file "$baseline"; then echo 'GSF ID: AVAILABLE; NO VERIFIED BASELINE'; return 0; fi
  old=$(cat "$baseline" 2>/dev/null) || { echo 'GSF ID: BASELINE UNREADABLE'; return 1; }
  case "$old" in *[!0-9a-f]*|'') echo 'GSF ID: BASELINE INVALID'; return 1;; esac
  [ "${#old}" = 64 ] || { echo 'GSF ID: BASELINE INVALID'; return 1; }
  h=$(printf '%s' "$value" | sha256sum) || return 1
  if [ "${h%% *}" = "$old" ]; then echo 'GSF ID: UNCHANGED'; else echo 'GSF ID: CHANGED; VERIFY OFFICIAL REGISTRATION'; fi
}
read_gsf() {
  local db out uri candidate user
  user=$(bounded 5 cmd activity get-current-user 2>/dev/null) || return 1
  [ "$user" = 0 ] || return 1
  if command -v sqlite3 >/dev/null 2>&1; then
    for db in /data/user/0/com.google.android.gsf/databases/gservices.db /data/user_de/0/com.google.android.gsf/databases/gservices.db /data/data/com.google.android.gsf/databases/gservices.db; do
      [ -f "$db" ] || continue
      out=$(bounded 8 sqlite3 -readonly "$db" "SELECT value FROM main WHERE name='android_id' LIMIT 1;" 2>/dev/null) || continue
      if valid_id "$out"; then printf '%s\n' "$out"; return 0; fi
    done
  fi
  if command -v content >/dev/null 2>&1; then
    for uri in content://com.google.android.gsf.gservices content://com.google.android.gsf.gservices/main; do
      out=$(bounded 8 content query --user 0 --uri "$uri" --projection value --where "name='android_id'" 2>/dev/null) || continue
      candidate=$(printf '%s\n' "$out" | sed -n 's/^Row: [0-9][0-9]* value=\([0-9][0-9]*\)$/\1/p')
      if valid_id "$candidate"; then printf '%s\n' "$candidate"; return 0; fi
    done
  fi
  return 1
}
snapshot() (
  umask 077
  local src="$1" root="$2" v="$3" list="$4" dest tmp f h
  case "$v" in rc1|final) ;; *) return 1;; esac
  check_version "$src" "$list" || return 1
  if [ ! -e "$root" ] && [ ! -L "$root" ]; then mkdir -m 700 "$root" && chmod g-s "$root" || return 1; fi
  plain_dir "$root" && [ "$(stat -c '%a %u' "$root")" = "700 $(id -u)" ] || return 1
  dest="$root/$v"
  if [ -e "$dest" ] || [ -L "$dest" ]; then
    plain_dir "$dest" && [ "$(stat -c '%a %u' "$dest")" = "700 $(id -u)" ] && check_version "$dest" "$list" || return 1
    for f in common.sh prepare.sh customize.sh post-fs-data.sh boot-completed.sh service.sh verify.sh recover.sh gsf.sh action.sh module.prop; do
      if [ "$f" = customize.sh ] && [ ! -e "$src/$f" ] && [ ! -L "$src/$f" ]; then
        [ ! -e "$dest/$f" ] && [ ! -L "$dest/$f" ] || return 1
      else cmp -s "$src/$f" "$dest/$f" || return 1; fi
    done
    echo 'SCRIPT SNAPSHOT: EXISTING VERIFIED'; return 0
  fi
  tmp=$(mktemp -d "$root/.partial.XXXXXX") || return 1
  for f in common.sh prepare.sh customize.sh post-fs-data.sh boot-completed.sh service.sh verify.sh recover.sh gsf.sh action.sh module.prop; do
    if [ "$f" = customize.sh ] && [ ! -e "$src/$f" ] && [ ! -L "$src/$f" ]; then continue; fi
    plain_file "$src/$f" && cp "$src/$f" "$tmp/$f" && chmod 600 "$tmp/$f" && cmp -s "$src/$f" "$tmp/$f" || return 1
  done
  check_version "$tmp" "$list" && check_version "$src" "$list" || return 1
  for f in common.sh prepare.sh customize.sh post-fs-data.sh boot-completed.sh service.sh verify.sh recover.sh gsf.sh action.sh module.prop; do
    if [ "$f" = customize.sh ] && [ ! -e "$src/$f" ] && [ ! -L "$src/$f" ]; then
      [ ! -e "$tmp/$f" ] && [ ! -L "$tmp/$f" ] || return 1
    else cmp -s "$src/$f" "$tmp/$f" || return 1; fi
  done
  [ ! -e "$dest" ] && [ ! -L "$dest" ] || return 1
  mv "$tmp" "$dest" || return 1
  check_version "$dest" "$list" || return 1
  echo 'SCRIPT SNAPSHOT: CREATED AND VERIFIED'
)
