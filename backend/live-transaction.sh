# Narrow live transaction: only non-boot files differing between trusted releases.
# No live mounts, Google writes, startup flags or boot-script changes.
FILES='action.sh common.sh prepare.sh post-fs-data.sh boot-completed.sh service.sh verify.sh recover.sh gsf.sh module.prop'
CHANGED='action.sh prepare.sh module.prop'
known() { case "$2" in rc1|final) check_version "$1" "$LAB/manifest-$2.sha256";; *) return 1;; esac; }
private_dir() { plain_dir "$1" && [ "$(stat -c '%a %u' "$1")" = "700 $(id -u)" ]; }
absent() { [ ! -e "$1" ] && [ ! -L "$1" ]; }
safe_meta() {
  plain_file "$1" || return 1
  local m
  m=$(stat -c '%a %u %g %h' "$1") || return 1
  set -- $m; [ "$#" = 4 ] && [ "$2" = 0 ] && [ "$4" = 1 ] || return 1
  case "$1" in 600|644|700|755) ;; *) return 1;; esac
  case "$3" in ''|*[!0-9]*) return 1;; esac
}
# Capture only permissions, ownership and SELinux label. No private device ID.
file_meta() {
  safe_meta "$1" || return 1
  local m l
  m=$(stat -c '%a %u %g' "$1") && l=$(label "$1") || return 1
  case "$l" in u:object_r:*:s0*) ;; *) return 1;; esac
  case "$l" in *[!a-zA-Z0-9_:,.+-]*) return 1;; esac
  printf '%s %s\n' "$m" "$l"
}
meta_ok() { [ "$(file_meta "$1")" = "$(cat "$2")" ] && [ -n "$(cat "$2")" ]; }
copy_set() {
  local src="$1" dst="$2" f
  plain_dir "$src" && private_dir "$dst" || return 1
  for f in $FILES; do
    plain_file "$src/$f" && absent "$dst/$f" || return 1
    cp "$src/$f" "$dst/$f" && chmod 600 "$dst/$f" && cmp -s "$src/$f" "$dst/$f" || return 1
  done
}
match_set() {
  local a="$1" b="$2" f
  for f in $FILES; do plain_file "$a/$f" && plain_file "$b/$f" && cmp -s "$a/$f" "$b/$f" || return 1; done
}
# Validate the actual journal and its backup against packaged trusted fixtures.
validate_tx() {
  private_dir "$TX" && private_dir "$TX/backup" && private_dir "$TX/meta" || return 1
  known "$TX/backup" rc1 && known "$LAB/candidates/final" final && [ "$(hash_file "$LAB/candidates/final/prepare.sh")" = 70175a95cc61e22299712b4d9a05d569f1ca448f165889b72d1d9dcd90caa27c ] || return 1
  local f
  for f in $FILES; do
    case " $CHANGED " in *" $f "*) plain_file "$TX/meta/$f" || return 1;;
      *) cmp -s "$TX/backup/$f" "$LAB/candidates/final/$f" || return 1;; esac
  done
}
# On recovery, each live file must be either the old or the intended new bytes.
# Refuse external edits even if the journal is valid.
mixed_ok() {
  local f
  plain_dir "$CORE" && validate_tx || return 1
  if ! absent "$CORE/customize.sh"; then
    local h; h=$(hash_file "$CORE/customize.sh") || return 1
    grep -Fxq "$h" "$LAB/allowed-customize.sh.sha256" || return 1
  fi
  for f in $FILES; do
    plain_file "$CORE/$f" || return 1
    if ! cmp -s "$CORE/$f" "$TX/backup/$f"; then cmp -s "$CORE/$f" "$LAB/candidates/final/$f" || return 1; fi
    case " $CHANGED " in *" $f "*) meta_ok "$CORE/$f" "$TX/meta/$f" || return 1;; esac
  done
}
marker() {
  private_dir "$TX" || return 1
  if ! absent "$TX/state.next"; then plain_file "$TX/state.next" && rm "$TX/state.next" || return 1; fi
  if ! absent "$TX/state"; then plain_file "$TX/state" || return 1; fi
  printf '%s\n' "$1" > "$TX/state.next" && chmod 600 "$TX/state.next" && sync && mv -f "$TX/state.next" "$TX/state" && sync
}
prepare() {
  local f d
  absent "$TX" && absent "$CORE/.twoyi-alpha31.tmp" && known "$CORE" rc1 && known "$LAB/candidates/final" final && [ "$(hash_file "$LAB/candidates/final/prepare.sh")" = 70175a95cc61e22299712b4d9a05d569f1ca448f165889b72d1d9dcd90caa27c ] || return 1
  d=$(mktemp -d "$JROOT/preparing.XXXXXX") || return 1
  chmod 700 "$d" && chmod g-s "$d" && mkdir -m 700 "$d/backup" "$d/meta" && chmod g-s "$d/backup" "$d/meta" || return 1
  copy_set "$CORE" "$d/backup" && known "$d/backup" rc1 && match_set "$CORE" "$d/backup" || return 1
  for f in $FILES; do
    case " $CHANGED " in *" $f "*) file_meta "$CORE/$f" > "$d/meta/$f" || return 1;;
      *) cmp -s "$CORE/$f" "$LAB/candidates/final/$f" || return 1;; esac
  done
  printf '%s\n' PREPARED > "$d/state" && chmod 600 "$d/state" && sync && mv "$d" "$TX" && sync || return 1
  validate_tx && mixed_ok && match_set "$CORE" "$TX/backup" || return 1
  echo 'TRANSACTION: PREPARED; backup verified; no live changes.'
}
clear_temp() {
  local p="$CORE/.twoyi-alpha31.tmp"
  absent "$p" && return 0
  plain_file "$p" && [ "$(stat -c '%u %h' "$p")" = '0 1' ] && rm "$p"
}
replace_live() {
  local src="$1" f="$2" tmp="$CORE/.twoyi-alpha31.tmp" m
  case " $CHANGED " in *" $f "*) ;; *) return 1;; esac
  plain_file "$src/$f" && meta_ok "$CORE/$f" "$TX/meta/$f" && absent "$tmp" || return 1
  m=$(cat "$TX/meta/$f") || return 1
  set -- $m; [ "$#" = 4 ] || return 1
  cp "$src/$f" "$tmp" && chown "$2:$3" "$tmp" && chmod "$1" "$tmp" || return 1
  if [ "$(label "$tmp")" != "$4" ]; then set_label "$4" "$tmp" || return 1; fi
  meta_ok "$tmp" "$TX/meta/$f" && cmp -s "$src/$f" "$tmp" && sync && mv -f "$tmp" "$CORE/$f" && sync && meta_ok "$CORE/$f" "$TX/meta/$f" && cmp -s "$src/$f" "$CORE/$f"
}
apply() {
  local f
  mixed_ok && match_set "$CORE" "$TX/backup" && absent "$CORE/.twoyi-alpha31.tmp" || return 1
  marker APPLYING || return 1
  for f in $CHANGED; do replace_live "$LAB/candidates/final" "$f" || return 1; done
  mixed_ok && match_set "$CORE" "$LAB/candidates/final" && known "$CORE" final || return 1
  marker COMMITTED && marker DONE || return 1
  echo 'TRANSACTION: DONE; v1.0.1 metadata upgrade committed.'
}
rollback() {
  local f
  mixed_ok || return 1
  marker ROLLING_BACK && clear_temp || return 1
  for f in $CHANGED; do replace_live "$TX/backup" "$f" || return 1; done
  mixed_ok && match_set "$CORE" "$TX/backup" && known "$CORE" rc1 || return 1
  marker ROLLED_BACK || return 1
  echo 'TRANSACTION: ROLLED_BACK; original bytes and metadata verified.'
}
step() {
  local state
  if absent "$TX"; then prepare; return $?; fi
  private_dir "$TX" && plain_file "$TX/state" && validate_tx && mixed_ok || return 1
  state=$(cat "$TX/state") || return 1
  case "$state" in
    PREPARED) apply;;
    APPLYING|ROLLING_BACK) echo 'INTERRUPTED TRANSACTION: recovering original files'; rollback;;
    COMMITTED) match_set "$CORE" "$LAB/candidates/final" && absent "$CORE/.twoyi-alpha31.tmp" && marker DONE && echo 'TRANSACTION: DONE; committed version verified';;
    DONE) match_set "$CORE" "$LAB/candidates/final" && absent "$CORE/.twoyi-alpha31.tmp" && marker ROLLBACK_READY && echo 'FINAL VERSION: VERIFIED; next Action will roll back to RC1.';;
    ROLLBACK_READY) match_set "$CORE" "$LAB/candidates/final" && rollback;;
    ROLLED_BACK) match_set "$CORE" "$TX/backup" && absent "$CORE/.twoyi-alpha31.tmp" && echo 'TRANSACTION: ROLLED_BACK; already verified; no further changes.';;
    *) return 1;;
  esac
}
