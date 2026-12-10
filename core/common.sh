# sourced from module scripts. Keep all mount targets canonical.
SRC="$MODDIR/payload"
WORK="$MODDIR/stage"
TARGETS='product/etc/permissions system_ext/etc/permissions product/priv-app system_ext/priv-app'
MOUNT=/system/bin/mount
UMOUNT=/system/bin/umount
[ -x "$MOUNT" ] || MOUNT=mount
[ -x "$UMOUNT" ] || UMOUNT=umount
fail() { echo "STOP: $*"; exit 1; }
label() { ls -ldZ "$1" | awk '{for(i=1;i<=NF;i++) if($i ~ /^u:object_r:/){print $i; exit}}'; }
meta() { stat -c '%a %u %g' "$1"; }
records() { awk -v p="$1" '$5==p || index($5,p "/")==1 {print}' "$2"; }
canonical() { [ "$(readlink -f "$1")" = "$1" ] && [ ! -L "$1" ]; }
check_device() {
  [ "$(id -u)" = 0 ] || fail 'root required'
  [ "$(getprop ro.product.device)" = twoyi_arm64 ] || fail 'not Twoyi arm64'
  [ "$(getprop ro.build.version.sdk)" = 33 ] || fail 'not SDK 33'
  [ "$(getprop ro.product.cpu.abi)" = arm64-v8a ] || fail 'wrong ABI'
  [ -r /proc/self/mountinfo ] && [ -r /proc/1/mountinfo ] || fail 'mountinfo unavailable'
  [ -n "$(readlink /proc/self/ns/mnt)" ] && [ "$(readlink /proc/self/ns/mnt)" = "$(readlink /proc/1/ns/mnt)" ] || fail 'mount namespace mismatch'
}
check_target() {
  local t="$1" inf rec
  [ -d "$t" ] && canonical "$t" || fail "not canonical target: $t"
  for inf in /proc/self/mountinfo /proc/1/mountinfo; do
    rec=$(records "$t" "$inf") || fail 'mountinfo read failure'
    [ -z "$rec" ] || fail "existing mount: $t"
  done
}
verify_entry() {
  local a="$1" b="$2" am bm al bl
  [ ! -L "$a" ] && [ ! -L "$b" ] || return 1
  am=$(meta "$a") && bm=$(meta "$b") || return 1
  al=$(label "$a") && bl=$(label "$b") || return 1
  [ -n "$al" ] && [ "$al" = "$bl" ] && [ "$am" = "$bm" ] || return 1
  if [ -d "$a" ]; then [ -d "$b" ]; elif [ -f "$a" ]; then [ -f "$b" ] && cmp -s "$a" "$b"; else return 1; fi
}
copy_entry() {
  local a="$1" b="$2" m l
  [ ! -L "$a" ] && [ ! -L "$b" ] || fail "symlink: $a or $b"
  if [ -d "$a" ]; then mkdir -p "$b" || fail "mkdir: $b"
  elif [ -f "$a" ]; then cp "$a" "$b" || fail "copy: $a"
  else fail "unsupported entry: $a"; fi
  m=$(meta "$a") || fail "stat: $a"
  set -- $m; [ "$#" = 3 ] || fail 'bad metadata'
  chown "$2:$3" "$b" && chmod "$1" "$b" || fail "metadata: $b"
  l=$(label "$a"); [ -n "$l" ] || fail "missing label: $a"
  if [ "$(label "$b")" != "$l" ]; then /system/bin/chcon "$l" "$b" || fail "chcon: $b"; fi
  verify_entry "$a" "$b" || fail "copy verify: $a"
}
# Generate relative tree manifest, rejecting links, unusual filenames and special files.
manifest() {
  local root="$1" out="$2" p r
  find "$root" -print > "$out.abs" || return 1
  : > "$out.raw" || return 1
  while IFS= read -r p; do
    case "$p" in "$root"|"$root"/*) ;; *) return 1;; esac
    r=${p#"$root"}; case "$r" in *[!a-zA-Z0-9_./+-]*) return 1;; esac
    [ ! -L "$p" ] || return 1
    if [ -d "$p" ]; then printf 'd %s\n' "$r"; elif [ -f "$p" ]; then printf 'f %s\n' "$r"; else return 1; fi
  done < "$out.abs" > "$out.raw" || return 1
  sort "$out.raw" > "$out" || return 1
}
core_check() {
  local sum f expected size
  while read -r expected size f; do
    [ "$(stat -c %s "$1/$f" 2>/dev/null)" = "$size" ] || fail "core size mismatch: $f"
    if [ "$2" = hash ]; then
      sum=$(sha256sum "$1/$f") || fail "hash failed: $f"
      [ "${sum%% *}" = "$expected" ] || fail "hash mismatch: $f"
    fi
    echo "CORE $2 PASS: $f"
  done <<'HASHES'
2ff902e11f47aaeb7c434b79cb04c28ca73ca96626f7beb6ee474c57f4ba6c20 10643 system_ext/etc/permissions/com.google.android.gsf.xml
beb0c569f84ac93a1eaf2f245f76541ebbdb17b9172ecaeb91d56c6d7049a53e 7309894 system_ext/priv-app/GoogleServicesFramework/GoogleServicesFramework.apk
f7718f0e6fde9f8469729877c91bb383aa65d321a30ac8a915913c5000702df4 32867 product/etc/permissions/com.google.android.gms.xml
be42ab9f23215cb89ef67c7c22f4aec3a0b6d412dffc8e7f34721aff373f33f2 10617 product/etc/permissions/com.android.vending.xml
436a10a75c2b8404dda688698f85683ffc30ced6115af8f02856601d113aca7b 220802082 product/priv-app/GmsCore/GmsCore.apk
16a73a6a8f3e5e51c89caed20e15ab29f475bd4959a3c0176d642e7518a57d42 77328224 product/priv-app/Phonesky/Phonesky.apk
HASHES
}
