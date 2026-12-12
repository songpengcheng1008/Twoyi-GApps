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
    trusted "$J/txn/state" || stop 'transaction journal unsafe'
  fi
fi
echo 'BETA2 BACKEND: HASH VERIFIED'
echo 'MANAGER LOCK: PASS'
echo 'SHARED COMMAND SELECTORS: IGNORED'
receipt_value() {
  local identity
  identity=$(stat -c '%i %Y %Z' "$J/txn/state") || return 1
  printf 'TWY-ROLLBACK-VERIFIED/1 %s\n' "$identity" | sha256sum | cut -d ' ' -f 1
}
receipt_ok() {
  local r="$J/txn/rollback-verified.v1" expected
  plain_file "$r" && [ "$(stat -c '%a %u %h' "$r")" = '600 0 1' ] || return 1
  expected=$(receipt_value) || return 1
  [ "${#expected}" = 64 ] && [ "$(cat "$r")" = "$expected" ]
}
if [ "$OP" = PREPARE_UPGRADE ]; then
  [ "${PACKAGE_PLAN:-}" = CORE_RC1_TO_FINAL ] || stop 'upgrade plan missing or unsupported'
  [ "$backend_version" = v1.1.0 ] || stop 'formal backend required'
  [ -d "$MODDIR" ] && trusted "$MODDIR" || stop 'upgrade source mismatch'
  # Verify all ten source files before archiving or creating a transaction.
  check_version "$MODDIR" "$LAB/manifest-rc1.sha256" || stop 'upgrade source mismatch'
  for f in action.sh module.prop prepare.sh; do
    cmp -s "$MODDIR/$f" "$LAB/candidates/rc1/$f" || stop 'upgrade source mismatch'
  done
  echo 'UPGRADE PLAN: CORE_RC1_TO_FINAL'
  echo 'UPGRADE SOURCE: MATCHED'
fi

. "$LAB/commands.sh"
. "$LAB/live-entry.sh"
# Only an explicit PREPARE may start a fresh cycle. Verify the completed
# previous transaction with the existing dispatcher before preserving it.
if [ "$OP" = PREPARE_UPGRADE ] && [ -f "$J/txn/state" ] && [ "$(cat "$J/txn/state")" = ROLLED_BACK ]; then
  manager_live VERIFY_ROLLBACK || stop 'previous transaction verification failed'
  receipt_ok || stop 'rollback verification required'
  HISTORY=$(mktemp -d "$J/history.XXXXXX") || stop 'history archive unavailable'
  chmod 700 "$HISTORY" && chmod g-s "$HISTORY" && private_dir "$HISTORY" || stop 'history archive unavailable'
  absent_path "$HISTORY/txn" && mv "$J/txn" "$HISTORY/txn" && sync || stop 'history archive failed; retain journal'
  echo 'PREVIOUS TRANSACTION: ARCHIVED; backup retained'
fi
echo "NATIVE OPERATION: $OP"
manager_live "$OP" || stop 'transaction refused or interrupted; retain Manager and journal'
[ -f "$J/txn/state" ] && trusted "$J/txn/state" || stop 'transaction journal unsafe'
state=$(cat "$J/txn/state") || stop 'transaction journal unsafe'
case "$OP:$state" in
  PREPARE_UPGRADE:PREPARED|APPLY_UPGRADE:DONE|APPLY_UPGRADE:ROLLBACK_READY|VERIFY_UPGRADE:ROLLBACK_READY|ROLLBACK:ROLLED_BACK|VERIFY_ROLLBACK:ROLLED_BACK|RECOVER_INTERRUPTED:ROLLED_BACK|RECOVER_INTERRUPTED:DONE) ;;
  *) stop 'unexpected transaction state';;
esac
if [ "$OP" = VERIFY_ROLLBACK ]; then
  receipt="$J/txn/rollback-verified.v1"
  if ! absent_path "$receipt"; then
    plain_file "$receipt" && [ "$(stat -c '%a %u %h' "$receipt")" = '600 0 1' ] || stop 'rollback receipt unsafe'
  fi
  value=$(receipt_value) || stop 'rollback receipt unavailable'
  [ "${#value}" = 64 ] || stop 'rollback receipt unavailable'
  tmp=$(mktemp "$J/txn/.receipt.XXXXXX") || stop 'rollback receipt unavailable'
  if ! { printf '%s\n' "$value" > "$tmp" && chmod 600 "$tmp" && sync && mv -f "$tmp" "$receipt" && sync && receipt_ok; }; then
    rm -f "$tmp"; stop 'rollback receipt unavailable'
  fi
  echo 'ROLLBACK VERIFICATION: RECORDED'
fi
echo "NATIVE JOURNAL: $state"
echo 'NATIVE TRANSACTION: PASS'
