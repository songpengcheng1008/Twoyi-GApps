# Export only known module scripts. Never export Google data or identifiers.
# No external archive is extracted or executed. Read-back uses exact byte comparison.
archive_matches() (
  local src="$1" a="$2" list="$3" tmp f names
  check_version "$src" "$list" || return 1
  plain_file "$a" || return 1
  [ "$(stat -c %s "$a")" -le 131072 ] || return 1
  names='common.sh prepare.sh post-fs-data.sh boot-completed.sh service.sh verify.sh recover.sh gsf.sh action.sh module.prop'
  [ ! -f "$src/customize.sh" ] || names="$names customize.sh"
  tmp=$(mktemp -d "$LAB/.archivecheck.XXXXXX") || return 1
  trap 'rm -f "$tmp/list" "$tmp/expected" "$tmp/item" "$tmp/hashes"; rmdir "$tmp"' EXIT
  tar -tf "$a" > "$tmp/list" || return 1
  printf '%s\n' $names SHA256SUMS | sort > "$tmp/expected" || return 1
  sort "$tmp/list" > "$tmp/item" && cmp -s "$tmp/item" "$tmp/expected" || return 1
  for f in $names; do
    tar -xOf "$a" "$f" > "$tmp/item" && cmp -s "$tmp/item" "$src/$f" || return 1
  done
  (cd "$src" && sha256sum $names) > "$tmp/hashes" || return 1
  tar -xOf "$a" SHA256SUMS > "$tmp/item" && cmp -s "$tmp/item" "$tmp/hashes"
)
make_archive() (
  umask 077
  local src="$1" private="$2" v="$3" list="$4" dest tmp f names
  case "$v" in rc1|final) ;; *) return 1;; esac
  check_version "$src" "$list" || return 1
  if [ ! -e "$private" ] && [ ! -L "$private" ]; then mkdir -m 700 "$private" && chmod g-s "$private" || return 1; fi
  plain_dir "$private" && [ "$(stat -c '%a %u' "$private")" = "700 $(id -u)" ] || return 1
  dest="$private/$v.tar"
  if [ -e "$dest" ] || [ -L "$dest" ]; then archive_matches "$src" "$dest" "$list" || return 1; echo 'PRIVATE ARCHIVE: EXISTING VERIFIED'; return 0; fi
  tmp=$(mktemp -d "$private/.partial.XXXXXX") || return 1
  names='common.sh prepare.sh post-fs-data.sh boot-completed.sh service.sh verify.sh recover.sh gsf.sh action.sh module.prop'
  [ ! -f "$src/customize.sh" ] || names="$names customize.sh"
  for f in $names; do plain_file "$src/$f" && cp "$src/$f" "$tmp/$f" && cmp -s "$src/$f" "$tmp/$f" || return 1; done
  (cd "$tmp" && sha256sum $names > SHA256SUMS && tar -cf archive.tar $names SHA256SUMS) || return 1
  archive_matches "$src" "$tmp/archive.tar" "$list" || return 1
  [ ! -e "$dest" ] && [ ! -L "$dest" ] || return 1
  mv "$tmp/archive.tar" "$dest" || return 1
  for f in $names SHA256SUMS; do rm -f "$tmp/$f" || return 1; done
  rmdir "$tmp" || return 1
  archive_matches "$src" "$dest" "$list" || return 1
  echo 'PRIVATE ARCHIVE: CREATED AND VERIFIED'
)
# Keep export failures actionable. Never overwrite or remove any shared file.
export_compare() (
  local ref="$1" file="$2" kind="$3" n m rc
  if [ -L "$file" ]; then echo "$kind: SYMLINK REJECTED"; return 1; fi
  if [ ! -e "$file" ]; then echo "$kind: FILE MISSING"; return 1; fi
  if ! plain_file "$file"; then echo "$kind: NOT A CANONICAL REGULAR FILE"; return 1; fi
  n=$(stat -c %s "$ref" 2>/dev/null) && m=$(stat -c %s "$file" 2>/dev/null) || { echo "$kind: STAT FAILED"; return 1; }
  case "$n:$m" in *[!0-9:]*|:*|*:) echo "$kind: INVALID SIZE"; return 1;; esac
  if [ "$n" != "$m" ]; then echo "$kind: SIZE MISMATCH (expected $n, actual $m bytes)"; return 1; fi
  cmp -s "$ref" "$file"; rc=$?
  case "$rc" in 0) return 0;; 1) echo "$kind: CONTENT MISMATCH"; return 1;; *) echo "$kind: READ/COMPARE FAILED (exit $rc)"; return 1;; esac
)
export_archive() (
  local ref="$1" download="$2" version="$3" dir out back
  case "$version" in rc1|final) ;; *) return 1;; esac
  plain_file "$ref" || { echo 'EXPORT: PRIVATE REFERENCE NOT VERIFIED'; return 1; }
  download=$(readlink -f "$download" 2>/dev/null) || { echo 'EXPORT: DOWNLOAD PATH RESOLUTION FAILED'; return 1; }
  [ -n "$download" ] && plain_dir "$download" || { echo 'EXPORT: DOWNLOAD DIRECTORY NOT VERIFIED'; return 1; }
  echo 'DOWNLOAD DIRECTORY: RESOLVED AND VERIFIED'
  # Separate folder from Alpha2.0 to avoid conflicts with previous partial exports
  # or a newly generated private archive with different TAR metadata.
  dir="$download/Twoyi-GApps-Beta2-$version"
  out="$dir/script-backup.tar"
  back="$dir/roundtrip.tar"
  if [ ! -e "$dir" ] && [ ! -L "$dir" ]; then
    (umask 022; mkdir "$dir") || { echo 'EXPORT: DIRECTORY CREATE FAILED'; return 1; }
    echo 'EXPORT DIRECTORY: CREATED'
  else echo 'EXPORT DIRECTORY: EXISTING'; fi
  plain_dir "$dir" || { echo 'EXPORT: DIRECTORY NOT VERIFIED (SYMLINK OR NONCANONICAL)'; return 1; }
  if [ ! -e "$out" ] && [ ! -L "$out" ]; then
    # Existing directory without a backup is safe to use. Refuse clobber.
    (umask 022; set -C; cat "$ref" > "$out") || { echo 'EXPORT: FILE WRITE FAILED; partial file may remain, preserve it'; return 1; }
    echo 'EXPORT FILE: CREATED'
    sync || { echo 'EXPORT: SYNC FAILED'; return 1; }
  else echo 'EXPORT FILE: EXISTING; NO OVERWRITE'; fi
  if ! export_compare "$ref" "$out" 'EXPORT'; then
    echo 'EXPORT: NOT VERIFIED; preserve existing folder and inspect status above'
    return 1
  fi
  echo 'EXPORT: VERIFIED (Android read-back)'
  echo "EXPORT PATH: Download/Twoyi-GApps-Beta2-$version/script-backup.tar"
  if [ -e "$back" ] || [ -L "$back" ]; then
    if export_compare "$ref" "$back" 'ROUNDTRIP'; then
      echo 'ROUNDTRIP: PASS (exact byte match; no restore performed)'
    else echo 'ROUNDTRIP: REJECTED; preserve returned file'; return 1; fi
  else echo 'ROUNDTRIP: NOT TESTED; copy via iOS Files and return as roundtrip.tar'; fi
)
