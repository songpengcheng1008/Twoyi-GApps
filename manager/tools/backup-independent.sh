exec 3>&1; exec 1>/dev/null
umask 077
LAB=/data/adb/modules/twoyi_gapps_manager
MODDIR=/data/adb/modules/twoyi_gapps_core
stop() { echo "STOP: $*"; exit 1; }
[ "$(id -u)" = 0 ] || stop 'root required'
echo 'ROOT: PASS (UID 0)'
[ "$(getprop ro.product.device)" = twoyi_arm64 ] && [ "$(getprop ro.build.version.sdk)" = 33 ] && [ "$(getprop ro.product.cpu.abi)" = arm64-v8a ] && [ "$(getprop sys.boot_completed)" = 1 ] || stop 'unsupported device or boot state'
echo 'ENVIRONMENT: PASS'
trusted() {
  [ ! -L "$1" ] && [ "$(readlink -f "$1")" = "$1" ] || return 1
  local m
  m=$(stat -c '%a %u' "$1" 2>/dev/null) || return 1
  case "$m" in *[0145][0145]' 0') return 0;; *) return 1;; esac
}
[ -d "$LAB" ] && trusted "$LAB" || stop 'Beta2 backend missing or unsafe'
for f in disable remove update; do [ ! -e "$LAB/$f" ] && [ ! -L "$LAB/$f" ] || stop 'Beta2 backend disabled or pending update'; done
[ ! -e /data/adb/modules_update/twoyi_gapps_manager ] && [ ! -L /data/adb/modules_update/twoyi_gapps_manager ] || stop 'Beta2 backend disabled or pending update'
for d in candidates candidates/rc1 candidates/final; do [ -d "$LAB/$d" ] && trusted "$LAB/$d" || stop 'backend directory not trusted'; done
backend_version=legacy
while read -r h f; do
  [ -f "$LAB/$f" ] && trusted "$LAB/$f" || stop 'backend file missing or unsafe'
  actual=$(sha256sum "$LAB/$f" 2>/dev/null) || stop 'backend hash unavailable'
  if [ "${actual%% *}" != "$h" ]; then
    [ "$f" = module.prop ] && [ "${actual%% *}" = "c79f3342a9f400c7e655040d087e77111958f71d41fe8f203e6ecb54cb2216e2" ] || stop 'backend hash mismatch'
    backend_version=v1.1.0
  fi
done <<'PINNED_BETA2'
d01276a5dcdb5a407861444090d895a2d243407be30f85a82d9bb864189f4d5e allowed-customize.sh.sha256
ba466e6b24d9cc0505be5074f4fb611f7641e1a67f3fca80701f200d951c1d78 allowed-prepare.sh.sha256
1cf88902a952ff3a55cdfec02bc26c79fa8d772ecdb985d6d2b9c7cbdd0882bc candidates/final/action.sh
b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/final/boot-completed.sh
670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 candidates/final/common.sh
faae27c274acd4ff7497e707ab3aa1415373c5676bfe47bf8fc7614d6bab3fda candidates/final/gsf.sh
9194f4a3380cb992d96a40336d114c34d9666214d44a4e55e920b2743e4b6a95 candidates/final/module.prop
0d3bc8e229e46434daa0101ccbc9824eca45ca06f9d8a1093519068ddb8c5980 candidates/final/post-fs-data.sh
70175a95cc61e22299712b4d9a05d569f1ca448f165889b72d1d9dcd90caa27c candidates/final/prepare.sh
ab83e1eb153523697ee4b435105517996f1e35e86bb02f194623f5cd3a71dcc5 candidates/final/recover.sh
b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/final/service.sh
0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d candidates/final/verify.sh
96bdcbbf9444b210dbbae3fe65a32ba6d51c88c00e13fef853cc1d4ce09aa0e0 candidates/rc1/action.sh
b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/rc1/boot-completed.sh
670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 candidates/rc1/common.sh
faae27c274acd4ff7497e707ab3aa1415373c5676bfe47bf8fc7614d6bab3fda candidates/rc1/gsf.sh
650fd001a843c29afaa68d5a0820e01c5d68b6750b10525758fcc0438e5ee6ff candidates/rc1/module.prop
0d3bc8e229e46434daa0101ccbc9824eca45ca06f9d8a1093519068ddb8c5980 candidates/rc1/post-fs-data.sh
4c54c8a77084a1a27ca0ec5d4c09844a7f2f62f576f31de88096d0e90794aa67 candidates/rc1/prepare.sh
ab83e1eb153523697ee4b435105517996f1e35e86bb02f194623f5cd3a71dcc5 candidates/rc1/recover.sh
b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/rc1/service.sh
0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d candidates/rc1/verify.sh
3767e740de7beb3b37406aeb224581ed6e1a2f50d56d65b96245e830cdef3b34 commands.sh
670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 common.sh
a3bab69f7de66238d92d054f37280d9526a588d3eca240f394ae906c45347dfc import.sh
ad9de635fd3f23c74cea0528e6f96a5edc3c028732b629bfce04609a516c7bbe lab.sh
f9e4ba1634a609f7c2d493836fc825471248aa36509fcb3ee527705e18ea08a5 live-entry.sh
206f5575fbcb147bc74c4e34d4102ca33711837b8fff5582c189f2be738212cc live-transaction.sh
0da98485e64e4f6db444ba51b855419c9a5d00019949a760c0e2ec96ebbed8d0 manager.sh
b93bd2f0e5bc073f80733c14fa13bc365033fb9fda4549c5773f2483bab9e66c manifest-final.sha256
0f19c5bff36c7a91c5a4c97458d8f1b96a17bb85e0b498ba271968f6129ae072 manifest-rc1.sha256
09b80289e85adf240c1fa1aa78182b39fa5c10941b7b26ebeaa1cdde811e9f0e module.prop
2da308f5a4153b668192eec5fc4884620f7582233a668a385a7ca8e563cb47b0 portable.sh
ba6c9bc21a5d32bc5630a2f698ccc8fd5bbfdaa29cc362ed88528eed59fe228e transaction.sh
0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d verify.sh
PINNED_BETA2
. "$LAB/lab.sh"
. "$LAB/common.sh"
. "$LAB/verify.sh"
. "$LAB/portable.sh"
. "$LAB/import.sh"
. "$LAB/transaction.sh"
. "$LAB/manager.sh"
command -v flock >/dev/null 2>&1 || stop 'flock unavailable'
LOCKROOT="$LAB/.manager-lock"
if absent_path "$LOCKROOT"; then mkdir -m 700 "$LOCKROOT" && chmod g-s "$LOCKROOT" || stop 'lock directory'; fi
private_dir "$LOCKROOT" || stop 'lock directory unsafe'
if ! absent_path "$LOCKROOT/lock"; then plain_file "$LOCKROOT/lock" && trusted "$LOCKROOT/lock" || stop 'unsafe lock'; fi
exec 9>>"$LOCKROOT/lock" || stop 'lock open'
flock -n 9 || stop 'manager busy'
J="$LAB/.live-transaction"
if ! absent_path "$J"; then
  private_dir "$J" || stop 'transaction journal unsafe'
  if ! absent_path "$J/txn"; then
    private_dir "$J/txn" && plain_file "$J/txn/state" || stop 'transaction journal unsafe'
    case "$(cat "$J/txn/state")" in ROLLED_BACK|DONE|ROLLBACK_READY) ;; *) stop 'unfinished transaction; use Beta2 recovery';; esac
  fi
fi
echo 'BETA2 BACKEND: HASH VERIFIED'
echo 'MANAGER LOCK: PASS'
echo 'SHARED COMMAND SELECTORS: IGNORED'
echo "BACKEND VERSION: $backend_version"
# Only fixed, redacted status strings are emitted; never execute Core scripts.
probe_status() (
  echo '=== Twoyi GApps Beta3.0 WebUI probe ==='
  [ "$(id -u)" = 0 ] || { echo 'ROOT: FAIL'; return 1; }
  echo 'ROOT: PASS'
  [ "$(getprop ro.product.device)" = twoyi_arm64 ] && [ "$(getprop ro.build.version.sdk)" = 33 ] && [ "$(getprop ro.product.cpu.abi)" = arm64-v8a ] && [ "$(getprop sys.boot_completed)" = 1 ] || { echo 'ENVIRONMENT: FAIL'; return 1; }
  echo 'ENVIRONMENT: PASS'
  if check_version "$MODDIR" "$LAB/manifest-rc1.sha256"; then echo 'CORE VERSION: v1.0.1-RC1';
  elif check_version "$MODDIR" "$LAB/manifest-final.sha256"; then echo 'CORE VERSION: v1.0.1';
  else echo 'CORE VERSION: UNKNOWN'; return 1; fi
  (check_device) >/dev/null 2>&1 || { echo 'MOUNT NAMESPACE: NOT VERIFIED'; return 1; }
  echo 'MOUNT NAMESPACE: PASS'
  for f in disable remove update stage/pending stage/blocked stage/retry_used stage/upgrade_in_progress stage/confirm.lock; do
    if [ -e "$MODDIR/$f" ] || [ -L "$MODDIR/$f" ]; then echo 'CORE STATE: NOT READY'; return 1; fi
  done
  [ ! -e /data/adb/modules_update/twoyi_gapps_core ] && [ ! -L /data/adb/modules_update/twoyi_gapps_core ] || { echo 'CORE STATE: NOT READY'; return 1; }
  plain_dir "$WORK" && [ "$(cat "$WORK/enabled" 2>/dev/null)" = enabled ] && [ "$(getprop ro.build.fingerprint)" = "$(cat "$WORK/fingerprint" 2>/dev/null)" ] || { echo 'CORE STATE: NOT READY'; return 1; }
  (mounts_ok && packages_ok) >/dev/null 2>&1 || { echo 'LIVE CORE: FAIL'; return 1; }
  echo 'LIVE CORE: PASS'
  (core_check "$WORK/tree" hash) >/dev/null 2>&1 || { echo 'PAYLOAD HASHES: FAIL'; return 1; }
  echo 'PAYLOAD HASHES: PASS'
  local value result
  value=$(read_gsf 2>/dev/null) || value=''
  result=$(id_status "$value" "$WORK/gsf_id.sha256" 2>/dev/null) || :
  unset value
  case "$result" in 'GSF ID: UNCHANGED'|'GSF ID: CHANGED; VERIFY OFFICIAL REGISTRATION'|'GSF ID: AVAILABLE; NO VERIFIED BASELINE'|'GSF ID: UNAVAILABLE'|'GSF ID: BASELINE UNREADABLE'|'GSF ID: BASELINE INVALID') echo "$result";; *) echo 'GSF ID: UNAVAILABLE';; esac
  [ "$result" = 'GSF ID: UNCHANGED' ] || { echo 'PROBE COMPLETE: GSF status needs attention'; return 1; }
  echo 'BETA3.0 STATUS PASS; no changes performed.'
)

echo 'NATIVE OPERATION: STATUS'
probe_status || stop 'Core status not verified'
echo 'NATIVE STATUS: PASS'

# The pinned status check and common transaction lock are already held.
# Emit only known Core scripts, never Google data. Java verifies all bytes again.
if check_version "$MODDIR" "$LAB/manifest-rc1.sha256"; then v=rc1
elif check_version "$MODDIR" "$LAB/manifest-final.sha256"; then v=final
else stop 'Core version unknown'; fi
names='action.sh boot-completed.sh common.sh gsf.sh module.prop post-fs-data.sh prepare.sh recover.sh service.sh verify.sh'
# Installer hook is intentionally not included; it is not a runtime script.
printf 'TWY-BACKUP/1\nversion=%s\n' "$v" >&3
for f in $names; do
  plain_file "$MODDIR/$f" && trusted "$MODDIR/$f" || stop 'unsafe backup source'
  [ "$(stat -c %s "$MODDIR/$f")" -le 65536 ] || stop 'backup source too large'
  encoded=$(base64 < "$MODDIR/$f") || stop 'backup encoding failed'
  encoded=$(printf '%s' "$encoded" | tr -d '\r\n') || stop 'backup encoding failed'
  printf '%s=%s\n' "$f" "$encoded" >&3
  unset encoded
done
check_version "$MODDIR" "$LAB/manifest-$v.sha256" || stop 'Core changed during backup'
printf 'END\n' >&3
