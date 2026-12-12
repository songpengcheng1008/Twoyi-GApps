# Import Alpha2 TAR into a private, non-executable scratch directory only.
# Never extract arbitrary paths, source imported files, or replace Core.
import_drill() (
  umask 077
  local src="$1" scratch base names n mode v f size
  plain_file "$src" || { echo 'IMPORT: MISSING OR UNSAFE FILE'; return 1; }
  size=$(stat -c %s "$src") || return 1
  case "$size" in ''|*[!0-9]*) return 1;; esac
  [ "$size" -gt 0 ] && [ "$size" -le 131072 ] && [ $((size % 512)) = 0 ] || { echo 'IMPORT: SIZE REJECTED'; return 1; }
  plain_dir "$LAB" || return 1
  scratch=$(mktemp -d "$LAB/.import-drill.XXXXXX") || return 1
  trap 'rm -rf "$scratch"' EXIT
  trap 'exit 1' HUP INT TERM
  plain_dir "$scratch" && [ "$(stat -c '%a %u' "$scratch")" = "700 $(id -u)" ] || return 1
  # Copy first, so later validation reads only a private, bounded file.
  head -c 131073 "$src" > "$scratch/input.tar" || return 1
  [ "$(stat -c %s "$scratch/input.tar")" = "$size" ] && cmp -s "$src" "$scratch/input.tar" || { echo 'IMPORT: COPY CHANGED'; return 1; }
  # Alpha2 archives start with common.sh, an uncompressed TAR member.
  [ "$(head -c 9 "$scratch/input.tar")" = common.sh ] || { echo 'IMPORT: UNSUPPORTED ARCHIVE'; return 1; }
  base="$scratch/input.tar"
  names='common.sh prepare.sh post-fs-data.sh boot-completed.sh service.sh verify.sh recover.sh gsf.sh action.sh module.prop'
  LC_ALL=C tar -tf "$base" > "$scratch/names" 2>/dev/null || { echo 'IMPORT: TAR LIST FAILED'; return 1; }
  if grep -Fxq customize.sh "$scratch/names"; then names="$names customize.sh"; fi
  printf '%s\n' $names SHA256SUMS | LC_ALL=C sort > "$scratch/expected" || return 1
  LC_ALL=C sort "$scratch/names" > "$scratch/sorted" && cmp -s "$scratch/sorted" "$scratch/expected" || { echo 'IMPORT: MEMBER LIST REJECTED'; return 1; }
  n=$(wc -l < "$scratch/expected") || return 1
  LC_ALL=C tar -tvf "$base" > "$scratch/verbose" 2>/dev/null || { echo 'IMPORT: TAR TYPE CHECK FAILED'; return 1; }
  awk -v n="$n" 'substr($0,1,1)!="-" {bad=1} END{exit (bad || NR!=n)}' "$scratch/verbose" || { echo 'IMPORT: NONREGULAR MEMBER REJECTED'; return 1; }
  echo 'IMPORT MEMBERS: PASS (fixed allowlist; regular files only)'
  mkdir -m 700 "$scratch/restored" || return 1
  for f in $names; do
    # f comes exclusively from the fixed names above; stdout only, no archive paths written.
    tar -xOf "$base" "$f" > "$scratch/restored/$f" 2>/dev/null && chmod 600 "$scratch/restored/$f" || { echo "IMPORT: READ FAILED $f"; return 1; }
    [ "$(stat -c %a "$scratch/restored/$f")" = 600 ] || return 1
  done
  (cd "$scratch/restored" && sha256sum $names) > "$scratch/computed" || return 1
  tar -xOf "$base" SHA256SUMS > "$scratch/embedded" 2>/dev/null && cmp -s "$scratch/computed" "$scratch/embedded" || { echo 'IMPORT: EMBEDDED MANIFEST MISMATCH'; return 1; }
  echo 'IMPORT MANIFEST: PASS'
  if check_version "$scratch/restored" "$LAB/manifest-rc1.sha256"; then v=rc1
  elif check_version "$scratch/restored" "$LAB/manifest-final.sha256"; then v=final
  else echo 'IMPORT: UNKNOWN TRUSTED VERSION; REJECTED'; return 1; fi
  case "$v" in rc1) echo 'IMPORT TRUSTED VERSION: v1.0.1-RC1';; final) echo 'IMPORT TRUSTED VERSION: v1.0.1';; esac
  # Independent validation does not read the old Core or Alpha2 private archive.
  check_version "$scratch/restored" "$LAB/manifest-$v.sha256" || return 1
  echo 'ISOLATED SCRIPT RESTORE: PASS (private files; mode 0600; never executed)'
  rm -rf "$scratch" || return 1
  [ ! -e "$scratch" ] && [ ! -L "$scratch" ] || return 1
  trap - EXIT HUP INT TERM
  echo 'RESTORE DRILL CLEANUP: PASS'
)
