package com.twoyigapps.probe;
/** Generated from pinned Beta2 files. No user-controlled shell input. */
final class BackendScript {
    static final String BACKUP_INDEPENDENT =
        "exec 3>&1; exec 1>/dev/null\n" +
        "umask 077\n" +
        "LAB=/data/adb/modules/twoyi_gapps_manager\n" +
        "MODDIR=/data/adb/modules/twoyi_gapps_core\n" +
        "stop() { echo \"STOP: $*\"; exit 1; }\n" +
        "[ \"$(id -u)\" = 0 ] || stop 'root required'\n" +
        "echo 'ROOT: PASS (UID 0)'\n" +
        "[ \"$(getprop ro.product.device)\" = twoyi_arm64 ] && [ \"$(getprop ro.build.version.sdk)\" = 33 ] && [ \"$(getprop ro.product.cpu.abi)\" = arm64-v8a ] && [ \"$(getprop sys.boot_completed)\" = 1 ] || stop 'unsupported device or boot state'\n" +
        "echo 'ENVIRONMENT: PASS'\n" +
        "trusted() {\n" +
        "  [ ! -L \"$1\" ] && [ \"$(readlink -f \"$1\")\" = \"$1\" ] || return 1\n" +
        "  local m\n" +
        "  m=$(stat -c '%a %u' \"$1\" 2>/dev/null) || return 1\n" +
        "  case \"$m\" in *[0145][0145]' 0') return 0;; *) return 1;; esac\n" +
        "}\n" +
        "[ -d \"$LAB\" ] && trusted \"$LAB\" || stop 'Beta2 backend missing or unsafe'\n" +
        "for f in disable remove update; do [ ! -e \"$LAB/$f\" ] && [ ! -L \"$LAB/$f\" ] || stop 'Beta2 backend disabled or pending update'; done\n" +
        "[ ! -e /data/adb/modules_update/twoyi_gapps_manager ] && [ ! -L /data/adb/modules_update/twoyi_gapps_manager ] || stop 'Beta2 backend disabled or pending update'\n" +
        "for d in candidates candidates/rc1 candidates/final; do [ -d \"$LAB/$d\" ] && trusted \"$LAB/$d\" || stop 'backend directory not trusted'; done\n" +
        "backend_version=legacy\n" +
        "while read -r h f; do\n" +
        "  [ -f \"$LAB/$f\" ] && trusted \"$LAB/$f\" || stop 'backend file missing or unsafe'\n" +
        "  actual=$(sha256sum \"$LAB/$f\" 2>/dev/null) || stop 'backend hash unavailable'\n" +
        "  if [ \"${actual%% *}\" != \"$h\" ]; then\n" +
        "    [ \"$f\" = module.prop ] && [ \"${actual%% *}\" = \"c79f3342a9f400c7e655040d087e77111958f71d41fe8f203e6ecb54cb2216e2\" ] || stop 'backend hash mismatch'\n" +
        "    backend_version=v1.1.0\n" +
        "  fi\n" +
        "done <<'PINNED_BETA2'\n" +
        "d01276a5dcdb5a407861444090d895a2d243407be30f85a82d9bb864189f4d5e allowed-customize.sh.sha256\n" +
        "ba466e6b24d9cc0505be5074f4fb611f7641e1a67f3fca80701f200d951c1d78 allowed-prepare.sh.sha256\n" +
        "1cf88902a952ff3a55cdfec02bc26c79fa8d772ecdb985d6d2b9c7cbdd0882bc candidates/final/action.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/final/boot-completed.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 candidates/final/common.sh\n" +
        "faae27c274acd4ff7497e707ab3aa1415373c5676bfe47bf8fc7614d6bab3fda candidates/final/gsf.sh\n" +
        "9194f4a3380cb992d96a40336d114c34d9666214d44a4e55e920b2743e4b6a95 candidates/final/module.prop\n" +
        "0d3bc8e229e46434daa0101ccbc9824eca45ca06f9d8a1093519068ddb8c5980 candidates/final/post-fs-data.sh\n" +
        "70175a95cc61e22299712b4d9a05d569f1ca448f165889b72d1d9dcd90caa27c candidates/final/prepare.sh\n" +
        "ab83e1eb153523697ee4b435105517996f1e35e86bb02f194623f5cd3a71dcc5 candidates/final/recover.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/final/service.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d candidates/final/verify.sh\n" +
        "96bdcbbf9444b210dbbae3fe65a32ba6d51c88c00e13fef853cc1d4ce09aa0e0 candidates/rc1/action.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/rc1/boot-completed.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 candidates/rc1/common.sh\n" +
        "faae27c274acd4ff7497e707ab3aa1415373c5676bfe47bf8fc7614d6bab3fda candidates/rc1/gsf.sh\n" +
        "650fd001a843c29afaa68d5a0820e01c5d68b6750b10525758fcc0438e5ee6ff candidates/rc1/module.prop\n" +
        "0d3bc8e229e46434daa0101ccbc9824eca45ca06f9d8a1093519068ddb8c5980 candidates/rc1/post-fs-data.sh\n" +
        "4c54c8a77084a1a27ca0ec5d4c09844a7f2f62f576f31de88096d0e90794aa67 candidates/rc1/prepare.sh\n" +
        "ab83e1eb153523697ee4b435105517996f1e35e86bb02f194623f5cd3a71dcc5 candidates/rc1/recover.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/rc1/service.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d candidates/rc1/verify.sh\n" +
        "3767e740de7beb3b37406aeb224581ed6e1a2f50d56d65b96245e830cdef3b34 commands.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 common.sh\n" +
        "a3bab69f7de66238d92d054f37280d9526a588d3eca240f394ae906c45347dfc import.sh\n" +
        "ad9de635fd3f23c74cea0528e6f96a5edc3c028732b629bfce04609a516c7bbe lab.sh\n" +
        "f9e4ba1634a609f7c2d493836fc825471248aa36509fcb3ee527705e18ea08a5 live-entry.sh\n" +
        "206f5575fbcb147bc74c4e34d4102ca33711837b8fff5582c189f2be738212cc live-transaction.sh\n" +
        "0da98485e64e4f6db444ba51b855419c9a5d00019949a760c0e2ec96ebbed8d0 manager.sh\n" +
        "b93bd2f0e5bc073f80733c14fa13bc365033fb9fda4549c5773f2483bab9e66c manifest-final.sha256\n" +
        "0f19c5bff36c7a91c5a4c97458d8f1b96a17bb85e0b498ba271968f6129ae072 manifest-rc1.sha256\n" +
        "09b80289e85adf240c1fa1aa78182b39fa5c10941b7b26ebeaa1cdde811e9f0e module.prop\n" +
        "2da308f5a4153b668192eec5fc4884620f7582233a668a385a7ca8e563cb47b0 portable.sh\n" +
        "ba6c9bc21a5d32bc5630a2f698ccc8fd5bbfdaa29cc362ed88528eed59fe228e transaction.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d verify.sh\n" +
        "PINNED_BETA2\n" +
        ". \"$LAB/lab.sh\"\n" +
        ". \"$LAB/common.sh\"\n" +
        ". \"$LAB/verify.sh\"\n" +
        ". \"$LAB/portable.sh\"\n" +
        ". \"$LAB/import.sh\"\n" +
        ". \"$LAB/transaction.sh\"\n" +
        ". \"$LAB/manager.sh\"\n" +
        "command -v flock >/dev/null 2>&1 || stop 'flock unavailable'\n" +
        "LOCKROOT=\"$LAB/.manager-lock\"\n" +
        "if absent_path \"$LOCKROOT\"; then mkdir -m 700 \"$LOCKROOT\" && chmod g-s \"$LOCKROOT\" || stop 'lock directory'; fi\n" +
        "private_dir \"$LOCKROOT\" || stop 'lock directory unsafe'\n" +
        "if ! absent_path \"$LOCKROOT/lock\"; then plain_file \"$LOCKROOT/lock\" && trusted \"$LOCKROOT/lock\" || stop 'unsafe lock'; fi\n" +
        "exec 9>>\"$LOCKROOT/lock\" || stop 'lock open'\n" +
        "flock -n 9 || stop 'manager busy'\n" +
        "J=\"$LAB/.live-transaction\"\n" +
        "if ! absent_path \"$J\"; then\n" +
        "  private_dir \"$J\" || stop 'transaction journal unsafe'\n" +
        "  if ! absent_path \"$J/txn\"; then\n" +
        "    private_dir \"$J/txn\" && plain_file \"$J/txn/state\" || stop 'transaction journal unsafe'\n" +
        "    case \"$(cat \"$J/txn/state\")\" in ROLLED_BACK|DONE|ROLLBACK_READY) ;; *) stop 'unfinished transaction; use Beta2 recovery';; esac\n" +
        "  fi\n" +
        "fi\n" +
        "echo 'BETA2 BACKEND: HASH VERIFIED'\n" +
        "echo 'MANAGER LOCK: PASS'\n" +
        "echo 'SHARED COMMAND SELECTORS: IGNORED'\n" +
        "echo \"BACKEND VERSION: $backend_version\"\n" +
        "# Only fixed, redacted status strings are emitted; never execute Core scripts.\n" +
        "probe_status() (\n" +
        "  echo '=== Twoyi GApps Beta3.0 WebUI probe ==='\n" +
        "  [ \"$(id -u)\" = 0 ] || { echo 'ROOT: FAIL'; return 1; }\n" +
        "  echo 'ROOT: PASS'\n" +
        "  [ \"$(getprop ro.product.device)\" = twoyi_arm64 ] && [ \"$(getprop ro.build.version.sdk)\" = 33 ] && [ \"$(getprop ro.product.cpu.abi)\" = arm64-v8a ] && [ \"$(getprop sys.boot_completed)\" = 1 ] || { echo 'ENVIRONMENT: FAIL'; return 1; }\n" +
        "  echo 'ENVIRONMENT: PASS'\n" +
        "  if check_version \"$MODDIR\" \"$LAB/manifest-rc1.sha256\"; then echo 'CORE VERSION: v1.0.1-RC1';\n" +
        "  elif check_version \"$MODDIR\" \"$LAB/manifest-final.sha256\"; then echo 'CORE VERSION: v1.0.1';\n" +
        "  else echo 'CORE VERSION: UNKNOWN'; return 1; fi\n" +
        "  (check_device) >/dev/null 2>&1 || { echo 'MOUNT NAMESPACE: NOT VERIFIED'; return 1; }\n" +
        "  echo 'MOUNT NAMESPACE: PASS'\n" +
        "  for f in disable remove update stage/pending stage/blocked stage/retry_used stage/upgrade_in_progress stage/confirm.lock; do\n" +
        "    if [ -e \"$MODDIR/$f\" ] || [ -L \"$MODDIR/$f\" ]; then echo 'CORE STATE: NOT READY'; return 1; fi\n" +
        "  done\n" +
        "  [ ! -e /data/adb/modules_update/twoyi_gapps_core ] && [ ! -L /data/adb/modules_update/twoyi_gapps_core ] || { echo 'CORE STATE: NOT READY'; return 1; }\n" +
        "  plain_dir \"$WORK\" && [ \"$(cat \"$WORK/enabled\" 2>/dev/null)\" = enabled ] && [ \"$(getprop ro.build.fingerprint)\" = \"$(cat \"$WORK/fingerprint\" 2>/dev/null)\" ] || { echo 'CORE STATE: NOT READY'; return 1; }\n" +
        "  (mounts_ok && packages_ok) >/dev/null 2>&1 || { echo 'LIVE CORE: FAIL'; return 1; }\n" +
        "  echo 'LIVE CORE: PASS'\n" +
        "  (core_check \"$WORK/tree\" hash) >/dev/null 2>&1 || { echo 'PAYLOAD HASHES: FAIL'; return 1; }\n" +
        "  echo 'PAYLOAD HASHES: PASS'\n" +
        "  local value result\n" +
        "  value=$(read_gsf 2>/dev/null) || value=''\n" +
        "  result=$(id_status \"$value\" \"$WORK/gsf_id.sha256\" 2>/dev/null) || :\n" +
        "  unset value\n" +
        "  case \"$result\" in 'GSF ID: UNCHANGED'|'GSF ID: CHANGED; VERIFY OFFICIAL REGISTRATION'|'GSF ID: AVAILABLE; NO VERIFIED BASELINE'|'GSF ID: UNAVAILABLE'|'GSF ID: BASELINE UNREADABLE'|'GSF ID: BASELINE INVALID') echo \"$result\";; *) echo 'GSF ID: UNAVAILABLE';; esac\n" +
        "  [ \"$result\" = 'GSF ID: UNCHANGED' ] || { echo 'PROBE COMPLETE: GSF status needs attention'; return 1; }\n" +
        "  echo 'BETA3.0 STATUS PASS; no changes performed.'\n" +
        ")\n" +
        "\n" +
        "echo 'NATIVE OPERATION: STATUS'\n" +
        "probe_status || stop 'Core status not verified'\n" +
        "echo 'NATIVE STATUS: PASS'\n" +
        "\n" +
        "# The pinned status check and common transaction lock are already held.\n" +
        "# Emit only known Core scripts, never Google data. Java verifies all bytes again.\n" +
        "if check_version \"$MODDIR\" \"$LAB/manifest-rc1.sha256\"; then v=rc1\n" +
        "elif check_version \"$MODDIR\" \"$LAB/manifest-final.sha256\"; then v=final\n" +
        "else stop 'Core version unknown'; fi\n" +
        "names='action.sh boot-completed.sh common.sh gsf.sh module.prop post-fs-data.sh prepare.sh recover.sh service.sh verify.sh'\n" +
        "# Installer hook is intentionally not included; it is not a runtime script.\n" +
        "printf 'TWY-BACKUP/1\\nversion=%s\\n' \"$v\" >&3\n" +
        "for f in $names; do\n" +
        "  plain_file \"$MODDIR/$f\" && trusted \"$MODDIR/$f\" || stop 'unsafe backup source'\n" +
        "  [ \"$(stat -c %s \"$MODDIR/$f\")\" -le 65536 ] || stop 'backup source too large'\n" +
        "  encoded=$(base64 < \"$MODDIR/$f\") || stop 'backup encoding failed'\n" +
        "  encoded=$(printf '%s' \"$encoded\" | tr -d '\\r\\n') || stop 'backup encoding failed'\n" +
        "  printf '%s=%s\\n' \"$f\" \"$encoded\" >&3\n" +
        "  unset encoded\n" +
        "done\n" +
        "check_version \"$MODDIR\" \"$LAB/manifest-$v.sha256\" || stop 'Core changed during backup'\n" +
        "printf 'END\\n' >&3\n";
    static final String STATUS =
        "umask 077\n" +
        "LAB=/data/adb/modules/twoyi_gapps_manager\n" +
        "MODDIR=/data/adb/modules/twoyi_gapps_core\n" +
        "stop() { echo \"STOP: $*\"; exit 1; }\n" +
        "[ \"$(id -u)\" = 0 ] || stop 'root required'\n" +
        "echo 'ROOT: PASS (UID 0)'\n" +
        "[ \"$(getprop ro.product.device)\" = twoyi_arm64 ] && [ \"$(getprop ro.build.version.sdk)\" = 33 ] && [ \"$(getprop ro.product.cpu.abi)\" = arm64-v8a ] && [ \"$(getprop sys.boot_completed)\" = 1 ] || stop 'unsupported device or boot state'\n" +
        "echo 'ENVIRONMENT: PASS'\n" +
        "trusted() {\n" +
        "  [ ! -L \"$1\" ] && [ \"$(readlink -f \"$1\")\" = \"$1\" ] || return 1\n" +
        "  local m\n" +
        "  m=$(stat -c '%a %u' \"$1\" 2>/dev/null) || return 1\n" +
        "  case \"$m\" in *[0145][0145]' 0') return 0;; *) return 1;; esac\n" +
        "}\n" +
        "[ -d \"$LAB\" ] && trusted \"$LAB\" || stop 'Beta2 backend missing or unsafe'\n" +
        "for f in disable remove update; do [ ! -e \"$LAB/$f\" ] && [ ! -L \"$LAB/$f\" ] || stop 'Beta2 backend disabled or pending update'; done\n" +
        "[ ! -e /data/adb/modules_update/twoyi_gapps_manager ] && [ ! -L /data/adb/modules_update/twoyi_gapps_manager ] || stop 'Beta2 backend disabled or pending update'\n" +
        "for d in candidates candidates/rc1 candidates/final; do [ -d \"$LAB/$d\" ] && trusted \"$LAB/$d\" || stop 'backend directory not trusted'; done\n" +
        "backend_version=legacy\n" +
        "while read -r h f; do\n" +
        "  [ -f \"$LAB/$f\" ] && trusted \"$LAB/$f\" || stop 'backend file missing or unsafe'\n" +
        "  actual=$(sha256sum \"$LAB/$f\" 2>/dev/null) || stop 'backend hash unavailable'\n" +
        "  if [ \"${actual%% *}\" != \"$h\" ]; then\n" +
        "    [ \"$f\" = module.prop ] && [ \"${actual%% *}\" = \"c79f3342a9f400c7e655040d087e77111958f71d41fe8f203e6ecb54cb2216e2\" ] || stop 'backend hash mismatch'\n" +
        "    backend_version=v1.1.0\n" +
        "  fi\n" +
        "done <<'PINNED_BETA2'\n" +
        "d01276a5dcdb5a407861444090d895a2d243407be30f85a82d9bb864189f4d5e allowed-customize.sh.sha256\n" +
        "ba466e6b24d9cc0505be5074f4fb611f7641e1a67f3fca80701f200d951c1d78 allowed-prepare.sh.sha256\n" +
        "1cf88902a952ff3a55cdfec02bc26c79fa8d772ecdb985d6d2b9c7cbdd0882bc candidates/final/action.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/final/boot-completed.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 candidates/final/common.sh\n" +
        "faae27c274acd4ff7497e707ab3aa1415373c5676bfe47bf8fc7614d6bab3fda candidates/final/gsf.sh\n" +
        "9194f4a3380cb992d96a40336d114c34d9666214d44a4e55e920b2743e4b6a95 candidates/final/module.prop\n" +
        "0d3bc8e229e46434daa0101ccbc9824eca45ca06f9d8a1093519068ddb8c5980 candidates/final/post-fs-data.sh\n" +
        "70175a95cc61e22299712b4d9a05d569f1ca448f165889b72d1d9dcd90caa27c candidates/final/prepare.sh\n" +
        "ab83e1eb153523697ee4b435105517996f1e35e86bb02f194623f5cd3a71dcc5 candidates/final/recover.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/final/service.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d candidates/final/verify.sh\n" +
        "96bdcbbf9444b210dbbae3fe65a32ba6d51c88c00e13fef853cc1d4ce09aa0e0 candidates/rc1/action.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/rc1/boot-completed.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 candidates/rc1/common.sh\n" +
        "faae27c274acd4ff7497e707ab3aa1415373c5676bfe47bf8fc7614d6bab3fda candidates/rc1/gsf.sh\n" +
        "650fd001a843c29afaa68d5a0820e01c5d68b6750b10525758fcc0438e5ee6ff candidates/rc1/module.prop\n" +
        "0d3bc8e229e46434daa0101ccbc9824eca45ca06f9d8a1093519068ddb8c5980 candidates/rc1/post-fs-data.sh\n" +
        "4c54c8a77084a1a27ca0ec5d4c09844a7f2f62f576f31de88096d0e90794aa67 candidates/rc1/prepare.sh\n" +
        "ab83e1eb153523697ee4b435105517996f1e35e86bb02f194623f5cd3a71dcc5 candidates/rc1/recover.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/rc1/service.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d candidates/rc1/verify.sh\n" +
        "3767e740de7beb3b37406aeb224581ed6e1a2f50d56d65b96245e830cdef3b34 commands.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 common.sh\n" +
        "a3bab69f7de66238d92d054f37280d9526a588d3eca240f394ae906c45347dfc import.sh\n" +
        "ad9de635fd3f23c74cea0528e6f96a5edc3c028732b629bfce04609a516c7bbe lab.sh\n" +
        "f9e4ba1634a609f7c2d493836fc825471248aa36509fcb3ee527705e18ea08a5 live-entry.sh\n" +
        "206f5575fbcb147bc74c4e34d4102ca33711837b8fff5582c189f2be738212cc live-transaction.sh\n" +
        "0da98485e64e4f6db444ba51b855419c9a5d00019949a760c0e2ec96ebbed8d0 manager.sh\n" +
        "b93bd2f0e5bc073f80733c14fa13bc365033fb9fda4549c5773f2483bab9e66c manifest-final.sha256\n" +
        "0f19c5bff36c7a91c5a4c97458d8f1b96a17bb85e0b498ba271968f6129ae072 manifest-rc1.sha256\n" +
        "09b80289e85adf240c1fa1aa78182b39fa5c10941b7b26ebeaa1cdde811e9f0e module.prop\n" +
        "2da308f5a4153b668192eec5fc4884620f7582233a668a385a7ca8e563cb47b0 portable.sh\n" +
        "ba6c9bc21a5d32bc5630a2f698ccc8fd5bbfdaa29cc362ed88528eed59fe228e transaction.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d verify.sh\n" +
        "PINNED_BETA2\n" +
        ". \"$LAB/lab.sh\"\n" +
        ". \"$LAB/common.sh\"\n" +
        ". \"$LAB/verify.sh\"\n" +
        ". \"$LAB/portable.sh\"\n" +
        ". \"$LAB/import.sh\"\n" +
        ". \"$LAB/transaction.sh\"\n" +
        ". \"$LAB/manager.sh\"\n" +
        "command -v flock >/dev/null 2>&1 || stop 'flock unavailable'\n" +
        "LOCKROOT=\"$LAB/.manager-lock\"\n" +
        "if absent_path \"$LOCKROOT\"; then mkdir -m 700 \"$LOCKROOT\" && chmod g-s \"$LOCKROOT\" || stop 'lock directory'; fi\n" +
        "private_dir \"$LOCKROOT\" || stop 'lock directory unsafe'\n" +
        "if ! absent_path \"$LOCKROOT/lock\"; then plain_file \"$LOCKROOT/lock\" && trusted \"$LOCKROOT/lock\" || stop 'unsafe lock'; fi\n" +
        "exec 9>>\"$LOCKROOT/lock\" || stop 'lock open'\n" +
        "flock -n 9 || stop 'manager busy'\n" +
        "J=\"$LAB/.live-transaction\"\n" +
        "if ! absent_path \"$J\"; then\n" +
        "  private_dir \"$J\" || stop 'transaction journal unsafe'\n" +
        "  if ! absent_path \"$J/txn\"; then\n" +
        "    private_dir \"$J/txn\" && plain_file \"$J/txn/state\" || stop 'transaction journal unsafe'\n" +
        "    case \"$(cat \"$J/txn/state\")\" in ROLLED_BACK|DONE|ROLLBACK_READY) ;; *) stop 'unfinished transaction; use Beta2 recovery';; esac\n" +
        "  fi\n" +
        "fi\n" +
        "echo 'BETA2 BACKEND: HASH VERIFIED'\n" +
        "echo 'MANAGER LOCK: PASS'\n" +
        "echo 'SHARED COMMAND SELECTORS: IGNORED'\n" +
        "echo \"BACKEND VERSION: $backend_version\"\n" +
        "# Only fixed, redacted status strings are emitted; never execute Core scripts.\n" +
        "probe_status() (\n" +
        "  echo '=== Twoyi GApps Beta3.0 WebUI probe ==='\n" +
        "  [ \"$(id -u)\" = 0 ] || { echo 'ROOT: FAIL'; return 1; }\n" +
        "  echo 'ROOT: PASS'\n" +
        "  [ \"$(getprop ro.product.device)\" = twoyi_arm64 ] && [ \"$(getprop ro.build.version.sdk)\" = 33 ] && [ \"$(getprop ro.product.cpu.abi)\" = arm64-v8a ] && [ \"$(getprop sys.boot_completed)\" = 1 ] || { echo 'ENVIRONMENT: FAIL'; return 1; }\n" +
        "  echo 'ENVIRONMENT: PASS'\n" +
        "  if check_version \"$MODDIR\" \"$LAB/manifest-rc1.sha256\"; then echo 'CORE VERSION: v1.0.1-RC1';\n" +
        "  elif check_version \"$MODDIR\" \"$LAB/manifest-final.sha256\"; then echo 'CORE VERSION: v1.0.1';\n" +
        "  else echo 'CORE VERSION: UNKNOWN'; return 1; fi\n" +
        "  (check_device) >/dev/null 2>&1 || { echo 'MOUNT NAMESPACE: NOT VERIFIED'; return 1; }\n" +
        "  echo 'MOUNT NAMESPACE: PASS'\n" +
        "  for f in disable remove update stage/pending stage/blocked stage/retry_used stage/upgrade_in_progress stage/confirm.lock; do\n" +
        "    if [ -e \"$MODDIR/$f\" ] || [ -L \"$MODDIR/$f\" ]; then echo 'CORE STATE: NOT READY'; return 1; fi\n" +
        "  done\n" +
        "  [ ! -e /data/adb/modules_update/twoyi_gapps_core ] && [ ! -L /data/adb/modules_update/twoyi_gapps_core ] || { echo 'CORE STATE: NOT READY'; return 1; }\n" +
        "  plain_dir \"$WORK\" && [ \"$(cat \"$WORK/enabled\" 2>/dev/null)\" = enabled ] && [ \"$(getprop ro.build.fingerprint)\" = \"$(cat \"$WORK/fingerprint\" 2>/dev/null)\" ] || { echo 'CORE STATE: NOT READY'; return 1; }\n" +
        "  (mounts_ok && packages_ok) >/dev/null 2>&1 || { echo 'LIVE CORE: FAIL'; return 1; }\n" +
        "  echo 'LIVE CORE: PASS'\n" +
        "  (core_check \"$WORK/tree\" hash) >/dev/null 2>&1 || { echo 'PAYLOAD HASHES: FAIL'; return 1; }\n" +
        "  echo 'PAYLOAD HASHES: PASS'\n" +
        "  local value result\n" +
        "  value=$(read_gsf 2>/dev/null) || value=''\n" +
        "  result=$(id_status \"$value\" \"$WORK/gsf_id.sha256\" 2>/dev/null) || :\n" +
        "  unset value\n" +
        "  case \"$result\" in 'GSF ID: UNCHANGED'|'GSF ID: CHANGED; VERIFY OFFICIAL REGISTRATION'|'GSF ID: AVAILABLE; NO VERIFIED BASELINE'|'GSF ID: UNAVAILABLE'|'GSF ID: BASELINE UNREADABLE'|'GSF ID: BASELINE INVALID') echo \"$result\";; *) echo 'GSF ID: UNAVAILABLE';; esac\n" +
        "  [ \"$result\" = 'GSF ID: UNCHANGED' ] || { echo 'PROBE COMPLETE: GSF status needs attention'; return 1; }\n" +
        "  echo 'BETA3.0 STATUS PASS; no changes performed.'\n" +
        ")\n" +
        "\n" +
        "echo 'NATIVE OPERATION: STATUS'\n" +
        "probe_status || stop 'Core status not verified'\n" +
        "echo 'NATIVE STATUS: PASS'\n";
    static final String BACKUP =
        "umask 077\n" +
        "LAB=/data/adb/modules/twoyi_gapps_manager\n" +
        "MODDIR=/data/adb/modules/twoyi_gapps_core\n" +
        "stop() { echo \"STOP: $*\"; exit 1; }\n" +
        "[ \"$(id -u)\" = 0 ] || stop 'root required'\n" +
        "echo 'ROOT: PASS (UID 0)'\n" +
        "[ \"$(getprop ro.product.device)\" = twoyi_arm64 ] && [ \"$(getprop ro.build.version.sdk)\" = 33 ] && [ \"$(getprop ro.product.cpu.abi)\" = arm64-v8a ] && [ \"$(getprop sys.boot_completed)\" = 1 ] || stop 'unsupported device or boot state'\n" +
        "echo 'ENVIRONMENT: PASS'\n" +
        "trusted() {\n" +
        "  [ ! -L \"$1\" ] && [ \"$(readlink -f \"$1\")\" = \"$1\" ] || return 1\n" +
        "  local m\n" +
        "  m=$(stat -c '%a %u' \"$1\" 2>/dev/null) || return 1\n" +
        "  case \"$m\" in *[0145][0145]' 0') return 0;; *) return 1;; esac\n" +
        "}\n" +
        "[ -d \"$LAB\" ] && trusted \"$LAB\" || stop 'Beta2 backend missing or unsafe'\n" +
        "for f in disable remove update; do [ ! -e \"$LAB/$f\" ] && [ ! -L \"$LAB/$f\" ] || stop 'Beta2 backend disabled or pending update'; done\n" +
        "[ ! -e /data/adb/modules_update/twoyi_gapps_manager ] && [ ! -L /data/adb/modules_update/twoyi_gapps_manager ] || stop 'Beta2 backend disabled or pending update'\n" +
        "for d in candidates candidates/rc1 candidates/final; do [ -d \"$LAB/$d\" ] && trusted \"$LAB/$d\" || stop 'backend directory not trusted'; done\n" +
        "backend_version=legacy\n" +
        "while read -r h f; do\n" +
        "  [ -f \"$LAB/$f\" ] && trusted \"$LAB/$f\" || stop 'backend file missing or unsafe'\n" +
        "  actual=$(sha256sum \"$LAB/$f\" 2>/dev/null) || stop 'backend hash unavailable'\n" +
        "  if [ \"${actual%% *}\" != \"$h\" ]; then\n" +
        "    [ \"$f\" = module.prop ] && [ \"${actual%% *}\" = \"c79f3342a9f400c7e655040d087e77111958f71d41fe8f203e6ecb54cb2216e2\" ] || stop 'backend hash mismatch'\n" +
        "    backend_version=v1.1.0\n" +
        "  fi\n" +
        "done <<'PINNED_BETA2'\n" +
        "d01276a5dcdb5a407861444090d895a2d243407be30f85a82d9bb864189f4d5e allowed-customize.sh.sha256\n" +
        "ba466e6b24d9cc0505be5074f4fb611f7641e1a67f3fca80701f200d951c1d78 allowed-prepare.sh.sha256\n" +
        "1cf88902a952ff3a55cdfec02bc26c79fa8d772ecdb985d6d2b9c7cbdd0882bc candidates/final/action.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/final/boot-completed.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 candidates/final/common.sh\n" +
        "faae27c274acd4ff7497e707ab3aa1415373c5676bfe47bf8fc7614d6bab3fda candidates/final/gsf.sh\n" +
        "9194f4a3380cb992d96a40336d114c34d9666214d44a4e55e920b2743e4b6a95 candidates/final/module.prop\n" +
        "0d3bc8e229e46434daa0101ccbc9824eca45ca06f9d8a1093519068ddb8c5980 candidates/final/post-fs-data.sh\n" +
        "70175a95cc61e22299712b4d9a05d569f1ca448f165889b72d1d9dcd90caa27c candidates/final/prepare.sh\n" +
        "ab83e1eb153523697ee4b435105517996f1e35e86bb02f194623f5cd3a71dcc5 candidates/final/recover.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/final/service.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d candidates/final/verify.sh\n" +
        "96bdcbbf9444b210dbbae3fe65a32ba6d51c88c00e13fef853cc1d4ce09aa0e0 candidates/rc1/action.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/rc1/boot-completed.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 candidates/rc1/common.sh\n" +
        "faae27c274acd4ff7497e707ab3aa1415373c5676bfe47bf8fc7614d6bab3fda candidates/rc1/gsf.sh\n" +
        "650fd001a843c29afaa68d5a0820e01c5d68b6750b10525758fcc0438e5ee6ff candidates/rc1/module.prop\n" +
        "0d3bc8e229e46434daa0101ccbc9824eca45ca06f9d8a1093519068ddb8c5980 candidates/rc1/post-fs-data.sh\n" +
        "4c54c8a77084a1a27ca0ec5d4c09844a7f2f62f576f31de88096d0e90794aa67 candidates/rc1/prepare.sh\n" +
        "ab83e1eb153523697ee4b435105517996f1e35e86bb02f194623f5cd3a71dcc5 candidates/rc1/recover.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/rc1/service.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d candidates/rc1/verify.sh\n" +
        "3767e740de7beb3b37406aeb224581ed6e1a2f50d56d65b96245e830cdef3b34 commands.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 common.sh\n" +
        "a3bab69f7de66238d92d054f37280d9526a588d3eca240f394ae906c45347dfc import.sh\n" +
        "ad9de635fd3f23c74cea0528e6f96a5edc3c028732b629bfce04609a516c7bbe lab.sh\n" +
        "f9e4ba1634a609f7c2d493836fc825471248aa36509fcb3ee527705e18ea08a5 live-entry.sh\n" +
        "206f5575fbcb147bc74c4e34d4102ca33711837b8fff5582c189f2be738212cc live-transaction.sh\n" +
        "0da98485e64e4f6db444ba51b855419c9a5d00019949a760c0e2ec96ebbed8d0 manager.sh\n" +
        "b93bd2f0e5bc073f80733c14fa13bc365033fb9fda4549c5773f2483bab9e66c manifest-final.sha256\n" +
        "0f19c5bff36c7a91c5a4c97458d8f1b96a17bb85e0b498ba271968f6129ae072 manifest-rc1.sha256\n" +
        "09b80289e85adf240c1fa1aa78182b39fa5c10941b7b26ebeaa1cdde811e9f0e module.prop\n" +
        "2da308f5a4153b668192eec5fc4884620f7582233a668a385a7ca8e563cb47b0 portable.sh\n" +
        "ba6c9bc21a5d32bc5630a2f698ccc8fd5bbfdaa29cc362ed88528eed59fe228e transaction.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d verify.sh\n" +
        "PINNED_BETA2\n" +
        ". \"$LAB/lab.sh\"\n" +
        ". \"$LAB/common.sh\"\n" +
        ". \"$LAB/verify.sh\"\n" +
        ". \"$LAB/portable.sh\"\n" +
        ". \"$LAB/import.sh\"\n" +
        ". \"$LAB/transaction.sh\"\n" +
        ". \"$LAB/manager.sh\"\n" +
        "command -v flock >/dev/null 2>&1 || stop 'flock unavailable'\n" +
        "LOCKROOT=\"$LAB/.manager-lock\"\n" +
        "if absent_path \"$LOCKROOT\"; then mkdir -m 700 \"$LOCKROOT\" && chmod g-s \"$LOCKROOT\" || stop 'lock directory'; fi\n" +
        "private_dir \"$LOCKROOT\" || stop 'lock directory unsafe'\n" +
        "if ! absent_path \"$LOCKROOT/lock\"; then plain_file \"$LOCKROOT/lock\" && trusted \"$LOCKROOT/lock\" || stop 'unsafe lock'; fi\n" +
        "exec 9>>\"$LOCKROOT/lock\" || stop 'lock open'\n" +
        "flock -n 9 || stop 'manager busy'\n" +
        "J=\"$LAB/.live-transaction\"\n" +
        "if ! absent_path \"$J\"; then\n" +
        "  private_dir \"$J\" || stop 'transaction journal unsafe'\n" +
        "  if ! absent_path \"$J/txn\"; then\n" +
        "    private_dir \"$J/txn\" && plain_file \"$J/txn/state\" || stop 'transaction journal unsafe'\n" +
        "    case \"$(cat \"$J/txn/state\")\" in ROLLED_BACK|DONE|ROLLBACK_READY) ;; *) stop 'unfinished transaction; use Beta2 recovery';; esac\n" +
        "  fi\n" +
        "fi\n" +
        "echo 'BETA2 BACKEND: HASH VERIFIED'\n" +
        "echo 'MANAGER LOCK: PASS'\n" +
        "echo 'SHARED COMMAND SELECTORS: IGNORED'\n" +
        "echo \"BACKEND VERSION: $backend_version\"\n" +
        "echo 'NATIVE OPERATION: BACKUP_DIAGNOSE'\n" +
        "[ -d \"$MODDIR\" ] || stop 'Core missing'\n" +
        "DOWNLOAD=$(readlink -f /sdcard/Download) && plain_dir \"$DOWNLOAD\" || stop 'download path'\n" +
        "manager_run \"$DOWNLOAD\" || stop 'diagnostic or backup failed; preserve existing files'\n" +
        "echo 'NATIVE BACKUP DIAGNOSE: PASS'\n";
    static final String TRANSACTION =
        "umask 077\n" +
        "LAB=/data/adb/modules/twoyi_gapps_manager\n" +
        "MODDIR=/data/adb/modules/twoyi_gapps_core\n" +
        "stop() { echo \"STOP: $*\"; exit 1; }\n" +
        "[ \"$(id -u)\" = 0 ] || stop 'root required'\n" +
        "echo 'ROOT: PASS (UID 0)'\n" +
        "[ \"$(getprop ro.product.device)\" = twoyi_arm64 ] && [ \"$(getprop ro.build.version.sdk)\" = 33 ] && [ \"$(getprop ro.product.cpu.abi)\" = arm64-v8a ] && [ \"$(getprop sys.boot_completed)\" = 1 ] || stop 'unsupported device or boot state'\n" +
        "echo 'ENVIRONMENT: PASS'\n" +
        "trusted() {\n" +
        "  [ ! -L \"$1\" ] && [ \"$(readlink -f \"$1\")\" = \"$1\" ] || return 1\n" +
        "  local m\n" +
        "  m=$(stat -c '%a %u' \"$1\" 2>/dev/null) || return 1\n" +
        "  case \"$m\" in *[0145][0145]' 0') return 0;; *) return 1;; esac\n" +
        "}\n" +
        "[ -d \"$LAB\" ] && trusted \"$LAB\" || stop 'Beta2 backend missing or unsafe'\n" +
        "for f in disable remove update; do [ ! -e \"$LAB/$f\" ] && [ ! -L \"$LAB/$f\" ] || stop 'Beta2 backend disabled or pending update'; done\n" +
        "[ ! -e /data/adb/modules_update/twoyi_gapps_manager ] && [ ! -L /data/adb/modules_update/twoyi_gapps_manager ] || stop 'Beta2 backend disabled or pending update'\n" +
        "for d in candidates candidates/rc1 candidates/final; do [ -d \"$LAB/$d\" ] && trusted \"$LAB/$d\" || stop 'backend directory not trusted'; done\n" +
        "backend_version=legacy\n" +
        "while read -r h f; do\n" +
        "  [ -f \"$LAB/$f\" ] && trusted \"$LAB/$f\" || stop 'backend file missing or unsafe'\n" +
        "  actual=$(sha256sum \"$LAB/$f\" 2>/dev/null) || stop 'backend hash unavailable'\n" +
        "  if [ \"${actual%% *}\" != \"$h\" ]; then\n" +
        "    [ \"$f\" = module.prop ] && [ \"${actual%% *}\" = \"c79f3342a9f400c7e655040d087e77111958f71d41fe8f203e6ecb54cb2216e2\" ] || stop 'backend hash mismatch'\n" +
        "    backend_version=v1.1.0\n" +
        "  fi\n" +
        "done <<'PINNED_BETA2'\n" +
        "d01276a5dcdb5a407861444090d895a2d243407be30f85a82d9bb864189f4d5e allowed-customize.sh.sha256\n" +
        "ba466e6b24d9cc0505be5074f4fb611f7641e1a67f3fca80701f200d951c1d78 allowed-prepare.sh.sha256\n" +
        "1cf88902a952ff3a55cdfec02bc26c79fa8d772ecdb985d6d2b9c7cbdd0882bc candidates/final/action.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/final/boot-completed.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 candidates/final/common.sh\n" +
        "faae27c274acd4ff7497e707ab3aa1415373c5676bfe47bf8fc7614d6bab3fda candidates/final/gsf.sh\n" +
        "9194f4a3380cb992d96a40336d114c34d9666214d44a4e55e920b2743e4b6a95 candidates/final/module.prop\n" +
        "0d3bc8e229e46434daa0101ccbc9824eca45ca06f9d8a1093519068ddb8c5980 candidates/final/post-fs-data.sh\n" +
        "70175a95cc61e22299712b4d9a05d569f1ca448f165889b72d1d9dcd90caa27c candidates/final/prepare.sh\n" +
        "ab83e1eb153523697ee4b435105517996f1e35e86bb02f194623f5cd3a71dcc5 candidates/final/recover.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/final/service.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d candidates/final/verify.sh\n" +
        "96bdcbbf9444b210dbbae3fe65a32ba6d51c88c00e13fef853cc1d4ce09aa0e0 candidates/rc1/action.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/rc1/boot-completed.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 candidates/rc1/common.sh\n" +
        "faae27c274acd4ff7497e707ab3aa1415373c5676bfe47bf8fc7614d6bab3fda candidates/rc1/gsf.sh\n" +
        "650fd001a843c29afaa68d5a0820e01c5d68b6750b10525758fcc0438e5ee6ff candidates/rc1/module.prop\n" +
        "0d3bc8e229e46434daa0101ccbc9824eca45ca06f9d8a1093519068ddb8c5980 candidates/rc1/post-fs-data.sh\n" +
        "4c54c8a77084a1a27ca0ec5d4c09844a7f2f62f576f31de88096d0e90794aa67 candidates/rc1/prepare.sh\n" +
        "ab83e1eb153523697ee4b435105517996f1e35e86bb02f194623f5cd3a71dcc5 candidates/rc1/recover.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/rc1/service.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d candidates/rc1/verify.sh\n" +
        "3767e740de7beb3b37406aeb224581ed6e1a2f50d56d65b96245e830cdef3b34 commands.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 common.sh\n" +
        "a3bab69f7de66238d92d054f37280d9526a588d3eca240f394ae906c45347dfc import.sh\n" +
        "ad9de635fd3f23c74cea0528e6f96a5edc3c028732b629bfce04609a516c7bbe lab.sh\n" +
        "f9e4ba1634a609f7c2d493836fc825471248aa36509fcb3ee527705e18ea08a5 live-entry.sh\n" +
        "206f5575fbcb147bc74c4e34d4102ca33711837b8fff5582c189f2be738212cc live-transaction.sh\n" +
        "0da98485e64e4f6db444ba51b855419c9a5d00019949a760c0e2ec96ebbed8d0 manager.sh\n" +
        "b93bd2f0e5bc073f80733c14fa13bc365033fb9fda4549c5773f2483bab9e66c manifest-final.sha256\n" +
        "0f19c5bff36c7a91c5a4c97458d8f1b96a17bb85e0b498ba271968f6129ae072 manifest-rc1.sha256\n" +
        "09b80289e85adf240c1fa1aa78182b39fa5c10941b7b26ebeaa1cdde811e9f0e module.prop\n" +
        "2da308f5a4153b668192eec5fc4884620f7582233a668a385a7ca8e563cb47b0 portable.sh\n" +
        "ba6c9bc21a5d32bc5630a2f698ccc8fd5bbfdaa29cc362ed88528eed59fe228e transaction.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d verify.sh\n" +
        "PINNED_BETA2\n" +
        ". \"$LAB/lab.sh\"\n" +
        ". \"$LAB/common.sh\"\n" +
        ". \"$LAB/verify.sh\"\n" +
        ". \"$LAB/portable.sh\"\n" +
        ". \"$LAB/import.sh\"\n" +
        ". \"$LAB/transaction.sh\"\n" +
        ". \"$LAB/manager.sh\"\n" +
        "command -v flock >/dev/null 2>&1 || stop 'flock unavailable'\n" +
        "LOCKROOT=\"$LAB/.manager-lock\"\n" +
        "if absent_path \"$LOCKROOT\"; then mkdir -m 700 \"$LOCKROOT\" && chmod g-s \"$LOCKROOT\" || stop 'lock directory'; fi\n" +
        "private_dir \"$LOCKROOT\" || stop 'lock directory unsafe'\n" +
        "if ! absent_path \"$LOCKROOT/lock\"; then plain_file \"$LOCKROOT/lock\" && trusted \"$LOCKROOT/lock\" || stop 'unsafe lock'; fi\n" +
        "exec 9>>\"$LOCKROOT/lock\" || stop 'lock open'\n" +
        "flock -n 9 || stop 'manager busy'\n" +
        "J=\"$LAB/.live-transaction\"\n" +
        "if ! absent_path \"$J\"; then\n" +
        "  private_dir \"$J\" || stop 'transaction journal unsafe'\n" +
        "  if ! absent_path \"$J/txn\"; then\n" +
        "    private_dir \"$J/txn\" && plain_file \"$J/txn/state\" || stop 'transaction journal unsafe'\n" +
        "    trusted \"$J/txn/state\" || stop 'transaction journal unsafe'\n" +
        "  fi\n" +
        "fi\n" +
        "echo 'BETA2 BACKEND: HASH VERIFIED'\n" +
        "echo 'MANAGER LOCK: PASS'\n" +
        "echo 'SHARED COMMAND SELECTORS: IGNORED'\n" +
        "receipt_value() {\n" +
        "  local identity\n" +
        "  identity=$(stat -c '%i %Y %Z' \"$J/txn/state\") || return 1\n" +
        "  printf 'TWY-ROLLBACK-VERIFIED/1 %s\\n' \"$identity\" | sha256sum | cut -d ' ' -f 1\n" +
        "}\n" +
        "receipt_ok() {\n" +
        "  local r=\"$J/txn/rollback-verified.v1\" expected\n" +
        "  plain_file \"$r\" && [ \"$(stat -c '%a %u %h' \"$r\")\" = '600 0 1' ] || return 1\n" +
        "  expected=$(receipt_value) || return 1\n" +
        "  [ \"${#expected}\" = 64 ] && [ \"$(cat \"$r\")\" = \"$expected\" ]\n" +
        "}\n" +
        "if [ \"$OP\" = PREPARE_UPGRADE ]; then\n" +
        "  [ \"${PACKAGE_PLAN:-}\" = CORE_RC1_TO_FINAL ] || stop 'upgrade plan missing or unsupported'\n" +
        "  [ \"$backend_version\" = v1.1.0 ] || stop 'formal backend required'\n" +
        "  [ -d \"$MODDIR\" ] && trusted \"$MODDIR\" || stop 'upgrade source mismatch'\n" +
        "  # Verify all ten source files before archiving or creating a transaction.\n" +
        "  check_version \"$MODDIR\" \"$LAB/manifest-rc1.sha256\" || stop 'upgrade source mismatch'\n" +
        "  for f in action.sh module.prop prepare.sh; do\n" +
        "    cmp -s \"$MODDIR/$f\" \"$LAB/candidates/rc1/$f\" || stop 'upgrade source mismatch'\n" +
        "  done\n" +
        "  echo 'UPGRADE PLAN: CORE_RC1_TO_FINAL'\n" +
        "  echo 'UPGRADE SOURCE: MATCHED'\n" +
        "fi\n" +
        "\n" +
        ". \"$LAB/commands.sh\"\n" +
        ". \"$LAB/live-entry.sh\"\n" +
        "# Only an explicit PREPARE may start a fresh cycle. Verify the completed\n" +
        "# previous transaction with the existing dispatcher before preserving it.\n" +
        "if [ \"$OP\" = PREPARE_UPGRADE ] && [ -f \"$J/txn/state\" ] && [ \"$(cat \"$J/txn/state\")\" = ROLLED_BACK ]; then\n" +
        "  manager_live VERIFY_ROLLBACK || stop 'previous transaction verification failed'\n" +
        "  receipt_ok || stop 'rollback verification required'\n" +
        "  HISTORY=$(mktemp -d \"$J/history.XXXXXX\") || stop 'history archive unavailable'\n" +
        "  chmod 700 \"$HISTORY\" && chmod g-s \"$HISTORY\" && private_dir \"$HISTORY\" || stop 'history archive unavailable'\n" +
        "  absent_path \"$HISTORY/txn\" && mv \"$J/txn\" \"$HISTORY/txn\" && sync || stop 'history archive failed; retain journal'\n" +
        "  echo 'PREVIOUS TRANSACTION: ARCHIVED; backup retained'\n" +
        "fi\n" +
        "echo \"NATIVE OPERATION: $OP\"\n" +
        "manager_live \"$OP\" || stop 'transaction refused or interrupted; retain Manager and journal'\n" +
        "[ -f \"$J/txn/state\" ] && trusted \"$J/txn/state\" || stop 'transaction journal unsafe'\n" +
        "state=$(cat \"$J/txn/state\") || stop 'transaction journal unsafe'\n" +
        "case \"$OP:$state\" in\n" +
        "  PREPARE_UPGRADE:PREPARED|APPLY_UPGRADE:DONE|APPLY_UPGRADE:ROLLBACK_READY|VERIFY_UPGRADE:ROLLBACK_READY|ROLLBACK:ROLLED_BACK|VERIFY_ROLLBACK:ROLLED_BACK|RECOVER_INTERRUPTED:ROLLED_BACK|RECOVER_INTERRUPTED:DONE) ;;\n" +
        "  *) stop 'unexpected transaction state';;\n" +
        "esac\n" +
        "if [ \"$OP\" = VERIFY_ROLLBACK ]; then\n" +
        "  receipt=\"$J/txn/rollback-verified.v1\"\n" +
        "  if ! absent_path \"$receipt\"; then\n" +
        "    plain_file \"$receipt\" && [ \"$(stat -c '%a %u %h' \"$receipt\")\" = '600 0 1' ] || stop 'rollback receipt unsafe'\n" +
        "  fi\n" +
        "  value=$(receipt_value) || stop 'rollback receipt unavailable'\n" +
        "  [ \"${#value}\" = 64 ] || stop 'rollback receipt unavailable'\n" +
        "  tmp=$(mktemp \"$J/txn/.receipt.XXXXXX\") || stop 'rollback receipt unavailable'\n" +
        "  if ! { printf '%s\\n' \"$value\" > \"$tmp\" && chmod 600 \"$tmp\" && sync && mv -f \"$tmp\" \"$receipt\" && sync && receipt_ok; }; then\n" +
        "    rm -f \"$tmp\"; stop 'rollback receipt unavailable'\n" +
        "  fi\n" +
        "  echo 'ROLLBACK VERIFICATION: RECORDED'\n" +
        "fi\n" +
        "echo \"NATIVE JOURNAL: $state\"\n" +
        "echo 'NATIVE TRANSACTION: PASS'\n";
    static final String JOURNAL =
        "umask 077\n" +
        "LAB=/data/adb/modules/twoyi_gapps_manager\n" +
        "MODDIR=/data/adb/modules/twoyi_gapps_core\n" +
        "stop() { echo \"STOP: $*\"; exit 1; }\n" +
        "[ \"$(id -u)\" = 0 ] || stop 'root required'\n" +
        "echo 'ROOT: PASS (UID 0)'\n" +
        "[ \"$(getprop ro.product.device)\" = twoyi_arm64 ] && [ \"$(getprop ro.build.version.sdk)\" = 33 ] && [ \"$(getprop ro.product.cpu.abi)\" = arm64-v8a ] && [ \"$(getprop sys.boot_completed)\" = 1 ] || stop 'unsupported device or boot state'\n" +
        "echo 'ENVIRONMENT: PASS'\n" +
        "trusted() {\n" +
        "  [ ! -L \"$1\" ] && [ \"$(readlink -f \"$1\")\" = \"$1\" ] || return 1\n" +
        "  local m\n" +
        "  m=$(stat -c '%a %u' \"$1\" 2>/dev/null) || return 1\n" +
        "  case \"$m\" in *[0145][0145]' 0') return 0;; *) return 1;; esac\n" +
        "}\n" +
        "[ -d \"$LAB\" ] && trusted \"$LAB\" || stop 'Beta2 backend missing or unsafe'\n" +
        "for f in disable remove update; do [ ! -e \"$LAB/$f\" ] && [ ! -L \"$LAB/$f\" ] || stop 'Beta2 backend disabled or pending update'; done\n" +
        "[ ! -e /data/adb/modules_update/twoyi_gapps_manager ] && [ ! -L /data/adb/modules_update/twoyi_gapps_manager ] || stop 'Beta2 backend disabled or pending update'\n" +
        "for d in candidates candidates/rc1 candidates/final; do [ -d \"$LAB/$d\" ] && trusted \"$LAB/$d\" || stop 'backend directory not trusted'; done\n" +
        "backend_version=legacy\n" +
        "while read -r h f; do\n" +
        "  [ -f \"$LAB/$f\" ] && trusted \"$LAB/$f\" || stop 'backend file missing or unsafe'\n" +
        "  actual=$(sha256sum \"$LAB/$f\" 2>/dev/null) || stop 'backend hash unavailable'\n" +
        "  if [ \"${actual%% *}\" != \"$h\" ]; then\n" +
        "    [ \"$f\" = module.prop ] && [ \"${actual%% *}\" = \"c79f3342a9f400c7e655040d087e77111958f71d41fe8f203e6ecb54cb2216e2\" ] || stop 'backend hash mismatch'\n" +
        "    backend_version=v1.1.0\n" +
        "  fi\n" +
        "done <<'PINNED_BETA2'\n" +
        "d01276a5dcdb5a407861444090d895a2d243407be30f85a82d9bb864189f4d5e allowed-customize.sh.sha256\n" +
        "ba466e6b24d9cc0505be5074f4fb611f7641e1a67f3fca80701f200d951c1d78 allowed-prepare.sh.sha256\n" +
        "1cf88902a952ff3a55cdfec02bc26c79fa8d772ecdb985d6d2b9c7cbdd0882bc candidates/final/action.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/final/boot-completed.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 candidates/final/common.sh\n" +
        "faae27c274acd4ff7497e707ab3aa1415373c5676bfe47bf8fc7614d6bab3fda candidates/final/gsf.sh\n" +
        "9194f4a3380cb992d96a40336d114c34d9666214d44a4e55e920b2743e4b6a95 candidates/final/module.prop\n" +
        "0d3bc8e229e46434daa0101ccbc9824eca45ca06f9d8a1093519068ddb8c5980 candidates/final/post-fs-data.sh\n" +
        "70175a95cc61e22299712b4d9a05d569f1ca448f165889b72d1d9dcd90caa27c candidates/final/prepare.sh\n" +
        "ab83e1eb153523697ee4b435105517996f1e35e86bb02f194623f5cd3a71dcc5 candidates/final/recover.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/final/service.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d candidates/final/verify.sh\n" +
        "96bdcbbf9444b210dbbae3fe65a32ba6d51c88c00e13fef853cc1d4ce09aa0e0 candidates/rc1/action.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/rc1/boot-completed.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 candidates/rc1/common.sh\n" +
        "faae27c274acd4ff7497e707ab3aa1415373c5676bfe47bf8fc7614d6bab3fda candidates/rc1/gsf.sh\n" +
        "650fd001a843c29afaa68d5a0820e01c5d68b6750b10525758fcc0438e5ee6ff candidates/rc1/module.prop\n" +
        "0d3bc8e229e46434daa0101ccbc9824eca45ca06f9d8a1093519068ddb8c5980 candidates/rc1/post-fs-data.sh\n" +
        "4c54c8a77084a1a27ca0ec5d4c09844a7f2f62f576f31de88096d0e90794aa67 candidates/rc1/prepare.sh\n" +
        "ab83e1eb153523697ee4b435105517996f1e35e86bb02f194623f5cd3a71dcc5 candidates/rc1/recover.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/rc1/service.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d candidates/rc1/verify.sh\n" +
        "3767e740de7beb3b37406aeb224581ed6e1a2f50d56d65b96245e830cdef3b34 commands.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 common.sh\n" +
        "a3bab69f7de66238d92d054f37280d9526a588d3eca240f394ae906c45347dfc import.sh\n" +
        "ad9de635fd3f23c74cea0528e6f96a5edc3c028732b629bfce04609a516c7bbe lab.sh\n" +
        "f9e4ba1634a609f7c2d493836fc825471248aa36509fcb3ee527705e18ea08a5 live-entry.sh\n" +
        "206f5575fbcb147bc74c4e34d4102ca33711837b8fff5582c189f2be738212cc live-transaction.sh\n" +
        "0da98485e64e4f6db444ba51b855419c9a5d00019949a760c0e2ec96ebbed8d0 manager.sh\n" +
        "b93bd2f0e5bc073f80733c14fa13bc365033fb9fda4549c5773f2483bab9e66c manifest-final.sha256\n" +
        "0f19c5bff36c7a91c5a4c97458d8f1b96a17bb85e0b498ba271968f6129ae072 manifest-rc1.sha256\n" +
        "09b80289e85adf240c1fa1aa78182b39fa5c10941b7b26ebeaa1cdde811e9f0e module.prop\n" +
        "2da308f5a4153b668192eec5fc4884620f7582233a668a385a7ca8e563cb47b0 portable.sh\n" +
        "ba6c9bc21a5d32bc5630a2f698ccc8fd5bbfdaa29cc362ed88528eed59fe228e transaction.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d verify.sh\n" +
        "PINNED_BETA2\n" +
        ". \"$LAB/lab.sh\"\n" +
        ". \"$LAB/common.sh\"\n" +
        ". \"$LAB/verify.sh\"\n" +
        ". \"$LAB/portable.sh\"\n" +
        ". \"$LAB/import.sh\"\n" +
        ". \"$LAB/transaction.sh\"\n" +
        ". \"$LAB/manager.sh\"\n" +
        "command -v flock >/dev/null 2>&1 || stop 'flock unavailable'\n" +
        "LOCKROOT=\"$LAB/.manager-lock\"\n" +
        "if absent_path \"$LOCKROOT\"; then mkdir -m 700 \"$LOCKROOT\" && chmod g-s \"$LOCKROOT\" || stop 'lock directory'; fi\n" +
        "private_dir \"$LOCKROOT\" || stop 'lock directory unsafe'\n" +
        "if ! absent_path \"$LOCKROOT/lock\"; then plain_file \"$LOCKROOT/lock\" && trusted \"$LOCKROOT/lock\" || stop 'unsafe lock'; fi\n" +
        "exec 9>>\"$LOCKROOT/lock\" || stop 'lock open'\n" +
        "flock -n 9 || stop 'manager busy'\n" +
        "J=\"$LAB/.live-transaction\"\n" +
        "if ! absent_path \"$J\"; then\n" +
        "  private_dir \"$J\" || stop 'transaction journal unsafe'\n" +
        "  if ! absent_path \"$J/txn\"; then\n" +
        "    private_dir \"$J/txn\" && plain_file \"$J/txn/state\" || stop 'transaction journal unsafe'\n" +
        "    trusted \"$J/txn/state\" || stop 'transaction journal unsafe'\n" +
        "  fi\n" +
        "fi\n" +
        "echo 'BETA2 BACKEND: HASH VERIFIED'\n" +
        "echo 'MANAGER LOCK: PASS'\n" +
        "echo 'SHARED COMMAND SELECTORS: IGNORED'\n" +
        "state=NONE\n" +
        "if ! absent_path \"$J/txn\"; then\n" +
        "  state=$(cat \"$J/txn/state\") || stop 'transaction journal unsafe'\n" +
        "fi\n" +
        "case \"$state\" in NONE|PREPARED|APPLYING|COMMITTED|DONE|ROLLBACK_READY|ROLLING_BACK|ROLLED_BACK) ;;\n" +
        "  *) stop 'unexpected transaction state';;\n" +
        "esac\n" +
        "# NONE is only valid when the active transaction directory is absent.\n" +
        "if [ \"$state\" = NONE ] && ! absent_path \"$J/txn\"; then stop 'unexpected transaction state'; fi\n" +
        "receipt_value() {\n" +
        "  local identity\n" +
        "  identity=$(stat -c '%i %Y %Z' \"$J/txn/state\") || return 1\n" +
        "  printf 'TWY-ROLLBACK-VERIFIED/1 %s\\n' \"$identity\" | sha256sum | cut -d ' ' -f 1\n" +
        "}\n" +
        "receipt_ok() {\n" +
        "  local r=\"$J/txn/rollback-verified.v1\" expected\n" +
        "  plain_file \"$r\" && [ \"$(stat -c '%a %u %h' \"$r\")\" = '600 0 1' ] || return 1\n" +
        "  expected=$(receipt_value) || return 1\n" +
        "  [ \"${#expected}\" = 64 ] && [ \"$(cat \"$r\")\" = \"$expected\" ]\n" +
        "}\n" +
        "if [ \"$state\" = ROLLED_BACK ] && receipt_ok; then state=ROLLBACK_VERIFIED; fi\n" +
        "echo \"JOURNAL STATE: $state\"\n" +
        "echo 'JOURNAL QUERY: PASS'\n";
    static final String CAPABILITY =
        "umask 077\n" +
        "LAB=/data/adb/modules/twoyi_gapps_manager\n" +
        "MODDIR=/data/adb/modules/twoyi_gapps_core\n" +
        "stop() { echo \"STOP: $*\"; exit 1; }\n" +
        "[ \"$(id -u)\" = 0 ] || stop 'root required'\n" +
        "echo 'ROOT: PASS (UID 0)'\n" +
        "[ \"$(getprop ro.product.device)\" = twoyi_arm64 ] && [ \"$(getprop ro.build.version.sdk)\" = 33 ] && [ \"$(getprop ro.product.cpu.abi)\" = arm64-v8a ] && [ \"$(getprop sys.boot_completed)\" = 1 ] || stop 'unsupported device or boot state'\n" +
        "echo 'ENVIRONMENT: PASS'\n" +
        "trusted() {\n" +
        "  [ ! -L \"$1\" ] && [ \"$(readlink -f \"$1\")\" = \"$1\" ] || return 1\n" +
        "  local m\n" +
        "  m=$(stat -c '%a %u' \"$1\" 2>/dev/null) || return 1\n" +
        "  case \"$m\" in *[0145][0145]' 0') return 0;; *) return 1;; esac\n" +
        "}\n" +
        "[ -d \"$LAB\" ] && trusted \"$LAB\" || stop 'Beta2 backend missing or unsafe'\n" +
        "for f in disable remove update; do [ ! -e \"$LAB/$f\" ] && [ ! -L \"$LAB/$f\" ] || stop 'Beta2 backend disabled or pending update'; done\n" +
        "[ ! -e /data/adb/modules_update/twoyi_gapps_manager ] && [ ! -L /data/adb/modules_update/twoyi_gapps_manager ] || stop 'Beta2 backend disabled or pending update'\n" +
        "for d in candidates candidates/rc1 candidates/final; do [ -d \"$LAB/$d\" ] && trusted \"$LAB/$d\" || stop 'backend directory not trusted'; done\n" +
        "backend_version=legacy\n" +
        "while read -r h f; do\n" +
        "  [ -f \"$LAB/$f\" ] && trusted \"$LAB/$f\" || stop 'backend file missing or unsafe'\n" +
        "  actual=$(sha256sum \"$LAB/$f\" 2>/dev/null) || stop 'backend hash unavailable'\n" +
        "  if [ \"${actual%% *}\" != \"$h\" ]; then\n" +
        "    [ \"$f\" = module.prop ] && [ \"${actual%% *}\" = \"c79f3342a9f400c7e655040d087e77111958f71d41fe8f203e6ecb54cb2216e2\" ] || stop 'backend hash mismatch'\n" +
        "    backend_version=v1.1.0\n" +
        "  fi\n" +
        "done <<'PINNED_BETA2'\n" +
        "d01276a5dcdb5a407861444090d895a2d243407be30f85a82d9bb864189f4d5e allowed-customize.sh.sha256\n" +
        "ba466e6b24d9cc0505be5074f4fb611f7641e1a67f3fca80701f200d951c1d78 allowed-prepare.sh.sha256\n" +
        "1cf88902a952ff3a55cdfec02bc26c79fa8d772ecdb985d6d2b9c7cbdd0882bc candidates/final/action.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/final/boot-completed.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 candidates/final/common.sh\n" +
        "faae27c274acd4ff7497e707ab3aa1415373c5676bfe47bf8fc7614d6bab3fda candidates/final/gsf.sh\n" +
        "9194f4a3380cb992d96a40336d114c34d9666214d44a4e55e920b2743e4b6a95 candidates/final/module.prop\n" +
        "0d3bc8e229e46434daa0101ccbc9824eca45ca06f9d8a1093519068ddb8c5980 candidates/final/post-fs-data.sh\n" +
        "70175a95cc61e22299712b4d9a05d569f1ca448f165889b72d1d9dcd90caa27c candidates/final/prepare.sh\n" +
        "ab83e1eb153523697ee4b435105517996f1e35e86bb02f194623f5cd3a71dcc5 candidates/final/recover.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/final/service.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d candidates/final/verify.sh\n" +
        "96bdcbbf9444b210dbbae3fe65a32ba6d51c88c00e13fef853cc1d4ce09aa0e0 candidates/rc1/action.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/rc1/boot-completed.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 candidates/rc1/common.sh\n" +
        "faae27c274acd4ff7497e707ab3aa1415373c5676bfe47bf8fc7614d6bab3fda candidates/rc1/gsf.sh\n" +
        "650fd001a843c29afaa68d5a0820e01c5d68b6750b10525758fcc0438e5ee6ff candidates/rc1/module.prop\n" +
        "0d3bc8e229e46434daa0101ccbc9824eca45ca06f9d8a1093519068ddb8c5980 candidates/rc1/post-fs-data.sh\n" +
        "4c54c8a77084a1a27ca0ec5d4c09844a7f2f62f576f31de88096d0e90794aa67 candidates/rc1/prepare.sh\n" +
        "ab83e1eb153523697ee4b435105517996f1e35e86bb02f194623f5cd3a71dcc5 candidates/rc1/recover.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/rc1/service.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d candidates/rc1/verify.sh\n" +
        "3767e740de7beb3b37406aeb224581ed6e1a2f50d56d65b96245e830cdef3b34 commands.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 common.sh\n" +
        "a3bab69f7de66238d92d054f37280d9526a588d3eca240f394ae906c45347dfc import.sh\n" +
        "ad9de635fd3f23c74cea0528e6f96a5edc3c028732b629bfce04609a516c7bbe lab.sh\n" +
        "f9e4ba1634a609f7c2d493836fc825471248aa36509fcb3ee527705e18ea08a5 live-entry.sh\n" +
        "206f5575fbcb147bc74c4e34d4102ca33711837b8fff5582c189f2be738212cc live-transaction.sh\n" +
        "0da98485e64e4f6db444ba51b855419c9a5d00019949a760c0e2ec96ebbed8d0 manager.sh\n" +
        "b93bd2f0e5bc073f80733c14fa13bc365033fb9fda4549c5773f2483bab9e66c manifest-final.sha256\n" +
        "0f19c5bff36c7a91c5a4c97458d8f1b96a17bb85e0b498ba271968f6129ae072 manifest-rc1.sha256\n" +
        "09b80289e85adf240c1fa1aa78182b39fa5c10941b7b26ebeaa1cdde811e9f0e module.prop\n" +
        "2da308f5a4153b668192eec5fc4884620f7582233a668a385a7ca8e563cb47b0 portable.sh\n" +
        "ba6c9bc21a5d32bc5630a2f698ccc8fd5bbfdaa29cc362ed88528eed59fe228e transaction.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d verify.sh\n" +
        "PINNED_BETA2\n" +
        ". \"$LAB/lab.sh\"\n" +
        ". \"$LAB/common.sh\"\n" +
        ". \"$LAB/verify.sh\"\n" +
        ". \"$LAB/portable.sh\"\n" +
        ". \"$LAB/import.sh\"\n" +
        ". \"$LAB/transaction.sh\"\n" +
        ". \"$LAB/manager.sh\"\n" +
        "command -v flock >/dev/null 2>&1 || stop 'flock unavailable'\n" +
        "LOCKROOT=\"$LAB/.manager-lock\"\n" +
        "if absent_path \"$LOCKROOT\"; then mkdir -m 700 \"$LOCKROOT\" && chmod g-s \"$LOCKROOT\" || stop 'lock directory'; fi\n" +
        "private_dir \"$LOCKROOT\" || stop 'lock directory unsafe'\n" +
        "if ! absent_path \"$LOCKROOT/lock\"; then plain_file \"$LOCKROOT/lock\" && trusted \"$LOCKROOT/lock\" || stop 'unsafe lock'; fi\n" +
        "exec 9>>\"$LOCKROOT/lock\" || stop 'lock open'\n" +
        "flock -n 9 || stop 'manager busy'\n" +
        "J=\"$LAB/.live-transaction\"\n" +
        "if ! absent_path \"$J\"; then\n" +
        "  private_dir \"$J\" || stop 'transaction journal unsafe'\n" +
        "  if ! absent_path \"$J/txn\"; then\n" +
        "    private_dir \"$J/txn\" && plain_file \"$J/txn/state\" || stop 'transaction journal unsafe'\n" +
        "    trusted \"$J/txn/state\" || stop 'transaction journal unsafe'\n" +
        "  fi\n" +
        "fi\n" +
        "echo 'BETA2 BACKEND: HASH VERIFIED'\n" +
        "echo 'MANAGER LOCK: PASS'\n" +
        "echo 'SHARED COMMAND SELECTORS: IGNORED'\n" +
        "state=NONE\n" +
        "if ! absent_path \"$J/txn\"; then\n" +
        "  state=$(cat \"$J/txn/state\") || stop 'transaction journal unsafe'\n" +
        "fi\n" +
        "case \"$state\" in NONE|PREPARED|APPLYING|COMMITTED|DONE|ROLLBACK_READY|ROLLING_BACK|ROLLED_BACK) ;;\n" +
        "  *) stop 'unexpected transaction state';;\n" +
        "esac\n" +
        "# NONE is only valid when the active transaction directory is absent.\n" +
        "if [ \"$state\" = NONE ] && ! absent_path \"$J/txn\"; then stop 'unexpected transaction state'; fi\n" +
        "echo \"JOURNAL STATE: $state\"\n" +
        "\n" +
        "echo 'CAPABILITY PROTOCOL: 1'\n" +
        "echo \"BACKEND VERSION: $backend_version\"\n" +
        "echo 'CAPABILITY HEALTH: PINNED_CORE'\n" +
        "echo 'CAPABILITY BACKUP: SCRIPT_ONLY'\n" +
        "echo 'CAPABILITY UPGRADE: BUILTIN_ONLY'\n" +
        "echo 'CAPABILITY RECOVERY: JOURNAL_ONLY'\n" +
        "# Additional migration preflight checks. This is not authorization to write.\n" +
        "review=BLOCKED\n" +
        "if [ \"$backend_version\" = v1.1.0 ]; then\n" +
        "  review=ALREADY_NAMED\n" +
        "elif [ \"$state\" = NONE ] || [ \"$state\" = ROLLED_BACK ]; then\n" +
        "  if [ -f \"$LAB/action.sh\" ] && trusted \"$LAB/action.sh\" &&\n" +
        "     [ \"$(hash_file \"$LAB/action.sh\")\" = 4d859ab6ca39127e3344d177ab5320ee714e7734867a8f453ae148a88ea46205 ] &&\n" +
        "     { absent_path \"$LAB/customize.sh\" || { trusted \"$LAB/customize.sh\" && [ \"$(hash_file \"$LAB/customize.sh\")\" = 602ebf307a86b54651204002e824f1f2470ac4f806a86815c5f6cd4fcd77ab4a ]; }; } &&\n" +
        "     [ -d \"$MODDIR\" ] && trusted \"$MODDIR\" &&\n" +
        "     [ -f \"$MODDIR/module.prop\" ] && trusted \"$MODDIR/module.prop\" &&\n" +
        "     { cmp -s \"$MODDIR/module.prop\" \"$LAB/candidates/rc1/module.prop\" || cmp -s \"$MODDIR/module.prop\" \"$LAB/candidates/final/module.prop\"; }; then\n" +
        "    review=REVIEW_ONLY\n" +
        "    for f in disable remove update stage/pending stage/blocked stage/retry_used stage/upgrade_in_progress stage/confirm.lock; do\n" +
        "      absent_path \"$MODDIR/$f\" || review=BLOCKED\n" +
        "    done\n" +
        "    absent_path /data/adb/modules_update/twoyi_gapps_core || review=BLOCKED\n" +
        "  fi\n" +
        "fi\n" +
        "echo \"MIGRATION PREFLIGHT: $review\"\n" +
        "echo 'CAPABILITY QUERY: PASS'\n";
    static final String MIGRATION_DRILL =
        "umask 077\n" +
        "LAB=/data/adb/modules/twoyi_gapps_manager\n" +
        "MODDIR=/data/adb/modules/twoyi_gapps_core\n" +
        "stop() { echo \"STOP: $*\"; exit 1; }\n" +
        "[ \"$(id -u)\" = 0 ] || stop 'root required'\n" +
        "echo 'ROOT: PASS (UID 0)'\n" +
        "[ \"$(getprop ro.product.device)\" = twoyi_arm64 ] && [ \"$(getprop ro.build.version.sdk)\" = 33 ] && [ \"$(getprop ro.product.cpu.abi)\" = arm64-v8a ] && [ \"$(getprop sys.boot_completed)\" = 1 ] || stop 'unsupported device or boot state'\n" +
        "echo 'ENVIRONMENT: PASS'\n" +
        "trusted() {\n" +
        "  [ ! -L \"$1\" ] && [ \"$(readlink -f \"$1\")\" = \"$1\" ] || return 1\n" +
        "  local m\n" +
        "  m=$(stat -c '%a %u' \"$1\" 2>/dev/null) || return 1\n" +
        "  case \"$m\" in *[0145][0145]' 0') return 0;; *) return 1;; esac\n" +
        "}\n" +
        "[ -d \"$LAB\" ] && trusted \"$LAB\" || stop 'Beta2 backend missing or unsafe'\n" +
        "for f in disable remove update; do [ ! -e \"$LAB/$f\" ] && [ ! -L \"$LAB/$f\" ] || stop 'Beta2 backend disabled or pending update'; done\n" +
        "[ ! -e /data/adb/modules_update/twoyi_gapps_manager ] && [ ! -L /data/adb/modules_update/twoyi_gapps_manager ] || stop 'Beta2 backend disabled or pending update'\n" +
        "for d in candidates candidates/rc1 candidates/final; do [ -d \"$LAB/$d\" ] && trusted \"$LAB/$d\" || stop 'backend directory not trusted'; done\n" +
        "backend_version=legacy\n" +
        "while read -r h f; do\n" +
        "  [ -f \"$LAB/$f\" ] && trusted \"$LAB/$f\" || stop 'backend file missing or unsafe'\n" +
        "  actual=$(sha256sum \"$LAB/$f\" 2>/dev/null) || stop 'backend hash unavailable'\n" +
        "  if [ \"${actual%% *}\" != \"$h\" ]; then\n" +
        "    [ \"$f\" = module.prop ] && [ \"${actual%% *}\" = \"c79f3342a9f400c7e655040d087e77111958f71d41fe8f203e6ecb54cb2216e2\" ] || stop 'backend hash mismatch'\n" +
        "    backend_version=v1.1.0\n" +
        "  fi\n" +
        "done <<'PINNED_BETA2'\n" +
        "d01276a5dcdb5a407861444090d895a2d243407be30f85a82d9bb864189f4d5e allowed-customize.sh.sha256\n" +
        "ba466e6b24d9cc0505be5074f4fb611f7641e1a67f3fca80701f200d951c1d78 allowed-prepare.sh.sha256\n" +
        "1cf88902a952ff3a55cdfec02bc26c79fa8d772ecdb985d6d2b9c7cbdd0882bc candidates/final/action.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/final/boot-completed.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 candidates/final/common.sh\n" +
        "faae27c274acd4ff7497e707ab3aa1415373c5676bfe47bf8fc7614d6bab3fda candidates/final/gsf.sh\n" +
        "9194f4a3380cb992d96a40336d114c34d9666214d44a4e55e920b2743e4b6a95 candidates/final/module.prop\n" +
        "0d3bc8e229e46434daa0101ccbc9824eca45ca06f9d8a1093519068ddb8c5980 candidates/final/post-fs-data.sh\n" +
        "70175a95cc61e22299712b4d9a05d569f1ca448f165889b72d1d9dcd90caa27c candidates/final/prepare.sh\n" +
        "ab83e1eb153523697ee4b435105517996f1e35e86bb02f194623f5cd3a71dcc5 candidates/final/recover.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/final/service.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d candidates/final/verify.sh\n" +
        "96bdcbbf9444b210dbbae3fe65a32ba6d51c88c00e13fef853cc1d4ce09aa0e0 candidates/rc1/action.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/rc1/boot-completed.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 candidates/rc1/common.sh\n" +
        "faae27c274acd4ff7497e707ab3aa1415373c5676bfe47bf8fc7614d6bab3fda candidates/rc1/gsf.sh\n" +
        "650fd001a843c29afaa68d5a0820e01c5d68b6750b10525758fcc0438e5ee6ff candidates/rc1/module.prop\n" +
        "0d3bc8e229e46434daa0101ccbc9824eca45ca06f9d8a1093519068ddb8c5980 candidates/rc1/post-fs-data.sh\n" +
        "4c54c8a77084a1a27ca0ec5d4c09844a7f2f62f576f31de88096d0e90794aa67 candidates/rc1/prepare.sh\n" +
        "ab83e1eb153523697ee4b435105517996f1e35e86bb02f194623f5cd3a71dcc5 candidates/rc1/recover.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/rc1/service.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d candidates/rc1/verify.sh\n" +
        "3767e740de7beb3b37406aeb224581ed6e1a2f50d56d65b96245e830cdef3b34 commands.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 common.sh\n" +
        "a3bab69f7de66238d92d054f37280d9526a588d3eca240f394ae906c45347dfc import.sh\n" +
        "ad9de635fd3f23c74cea0528e6f96a5edc3c028732b629bfce04609a516c7bbe lab.sh\n" +
        "f9e4ba1634a609f7c2d493836fc825471248aa36509fcb3ee527705e18ea08a5 live-entry.sh\n" +
        "206f5575fbcb147bc74c4e34d4102ca33711837b8fff5582c189f2be738212cc live-transaction.sh\n" +
        "0da98485e64e4f6db444ba51b855419c9a5d00019949a760c0e2ec96ebbed8d0 manager.sh\n" +
        "b93bd2f0e5bc073f80733c14fa13bc365033fb9fda4549c5773f2483bab9e66c manifest-final.sha256\n" +
        "0f19c5bff36c7a91c5a4c97458d8f1b96a17bb85e0b498ba271968f6129ae072 manifest-rc1.sha256\n" +
        "09b80289e85adf240c1fa1aa78182b39fa5c10941b7b26ebeaa1cdde811e9f0e module.prop\n" +
        "2da308f5a4153b668192eec5fc4884620f7582233a668a385a7ca8e563cb47b0 portable.sh\n" +
        "ba6c9bc21a5d32bc5630a2f698ccc8fd5bbfdaa29cc362ed88528eed59fe228e transaction.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d verify.sh\n" +
        "PINNED_BETA2\n" +
        ". \"$LAB/lab.sh\"\n" +
        ". \"$LAB/common.sh\"\n" +
        ". \"$LAB/verify.sh\"\n" +
        ". \"$LAB/portable.sh\"\n" +
        ". \"$LAB/import.sh\"\n" +
        ". \"$LAB/transaction.sh\"\n" +
        ". \"$LAB/manager.sh\"\n" +
        "command -v flock >/dev/null 2>&1 || stop 'flock unavailable'\n" +
        "LOCKROOT=\"$LAB/.manager-lock\"\n" +
        "if absent_path \"$LOCKROOT\"; then mkdir -m 700 \"$LOCKROOT\" && chmod g-s \"$LOCKROOT\" || stop 'lock directory'; fi\n" +
        "private_dir \"$LOCKROOT\" || stop 'lock directory unsafe'\n" +
        "if ! absent_path \"$LOCKROOT/lock\"; then plain_file \"$LOCKROOT/lock\" && trusted \"$LOCKROOT/lock\" || stop 'unsafe lock'; fi\n" +
        "exec 9>>\"$LOCKROOT/lock\" || stop 'lock open'\n" +
        "flock -n 9 || stop 'manager busy'\n" +
        "J=\"$LAB/.live-transaction\"\n" +
        "if ! absent_path \"$J\"; then\n" +
        "  private_dir \"$J\" || stop 'transaction journal unsafe'\n" +
        "  if ! absent_path \"$J/txn\"; then\n" +
        "    private_dir \"$J/txn\" && plain_file \"$J/txn/state\" || stop 'transaction journal unsafe'\n" +
        "    trusted \"$J/txn/state\" || stop 'transaction journal unsafe'\n" +
        "  fi\n" +
        "fi\n" +
        "echo 'BETA2 BACKEND: HASH VERIFIED'\n" +
        "echo 'MANAGER LOCK: PASS'\n" +
        "echo 'SHARED COMMAND SELECTORS: IGNORED'\n" +
        "state=NONE\n" +
        "if ! absent_path \"$J/txn\"; then\n" +
        "  state=$(cat \"$J/txn/state\") || stop 'transaction journal unsafe'\n" +
        "fi\n" +
        "case \"$state\" in NONE|PREPARED|APPLYING|COMMITTED|DONE|ROLLBACK_READY|ROLLING_BACK|ROLLED_BACK) ;;\n" +
        "  *) stop 'unexpected transaction state';;\n" +
        "esac\n" +
        "# NONE is only valid when the active transaction directory is absent.\n" +
        "if [ \"$state\" = NONE ] && ! absent_path \"$J/txn\"; then stop 'unexpected transaction state'; fi\n" +
        "echo \"JOURNAL STATE: $state\"\n" +
        "\n" +
        "echo 'CAPABILITY PROTOCOL: 1'\n" +
        "echo \"BACKEND VERSION: $backend_version\"\n" +
        "echo 'CAPABILITY HEALTH: PINNED_CORE'\n" +
        "echo 'CAPABILITY BACKUP: SCRIPT_ONLY'\n" +
        "echo 'CAPABILITY UPGRADE: BUILTIN_ONLY'\n" +
        "echo 'CAPABILITY RECOVERY: JOURNAL_ONLY'\n" +
        "# Additional migration preflight checks. This is not authorization to write.\n" +
        "review=BLOCKED\n" +
        "if [ \"$backend_version\" = v1.1.0 ]; then\n" +
        "  review=ALREADY_NAMED\n" +
        "elif [ \"$state\" = NONE ] || [ \"$state\" = ROLLED_BACK ]; then\n" +
        "  if [ -f \"$LAB/action.sh\" ] && trusted \"$LAB/action.sh\" &&\n" +
        "     [ \"$(hash_file \"$LAB/action.sh\")\" = 4d859ab6ca39127e3344d177ab5320ee714e7734867a8f453ae148a88ea46205 ] &&\n" +
        "     { absent_path \"$LAB/customize.sh\" || { trusted \"$LAB/customize.sh\" && [ \"$(hash_file \"$LAB/customize.sh\")\" = 602ebf307a86b54651204002e824f1f2470ac4f806a86815c5f6cd4fcd77ab4a ]; }; } &&\n" +
        "     [ -d \"$MODDIR\" ] && trusted \"$MODDIR\" &&\n" +
        "     [ -f \"$MODDIR/module.prop\" ] && trusted \"$MODDIR/module.prop\" &&\n" +
        "     { cmp -s \"$MODDIR/module.prop\" \"$LAB/candidates/rc1/module.prop\" || cmp -s \"$MODDIR/module.prop\" \"$LAB/candidates/final/module.prop\"; }; then\n" +
        "    review=REVIEW_ONLY\n" +
        "    for f in disable remove update stage/pending stage/blocked stage/retry_used stage/upgrade_in_progress stage/confirm.lock; do\n" +
        "      absent_path \"$MODDIR/$f\" || review=BLOCKED\n" +
        "    done\n" +
        "    absent_path /data/adb/modules_update/twoyi_gapps_core || review=BLOCKED\n" +
        "  fi\n" +
        "fi\n" +
        "echo \"MIGRATION PREFLIGHT: $review\"\n" +
        "echo 'CAPABILITY QUERY: PASS'\n" +
        "# Only fixed, redacted status strings are emitted; never execute Core scripts.\n" +
        "probe_status() (\n" +
        "  echo '=== Twoyi GApps Beta3.0 WebUI probe ==='\n" +
        "  [ \"$(id -u)\" = 0 ] || { echo 'ROOT: FAIL'; return 1; }\n" +
        "  echo 'ROOT: PASS'\n" +
        "  [ \"$(getprop ro.product.device)\" = twoyi_arm64 ] && [ \"$(getprop ro.build.version.sdk)\" = 33 ] && [ \"$(getprop ro.product.cpu.abi)\" = arm64-v8a ] && [ \"$(getprop sys.boot_completed)\" = 1 ] || { echo 'ENVIRONMENT: FAIL'; return 1; }\n" +
        "  echo 'ENVIRONMENT: PASS'\n" +
        "  if check_version \"$MODDIR\" \"$LAB/manifest-rc1.sha256\"; then echo 'CORE VERSION: v1.0.1-RC1';\n" +
        "  elif check_version \"$MODDIR\" \"$LAB/manifest-final.sha256\"; then echo 'CORE VERSION: v1.0.1';\n" +
        "  else echo 'CORE VERSION: UNKNOWN'; return 1; fi\n" +
        "  (check_device) >/dev/null 2>&1 || { echo 'MOUNT NAMESPACE: NOT VERIFIED'; return 1; }\n" +
        "  echo 'MOUNT NAMESPACE: PASS'\n" +
        "  for f in disable remove update stage/pending stage/blocked stage/retry_used stage/upgrade_in_progress stage/confirm.lock; do\n" +
        "    if [ -e \"$MODDIR/$f\" ] || [ -L \"$MODDIR/$f\" ]; then echo 'CORE STATE: NOT READY'; return 1; fi\n" +
        "  done\n" +
        "  [ ! -e /data/adb/modules_update/twoyi_gapps_core ] && [ ! -L /data/adb/modules_update/twoyi_gapps_core ] || { echo 'CORE STATE: NOT READY'; return 1; }\n" +
        "  plain_dir \"$WORK\" && [ \"$(cat \"$WORK/enabled\" 2>/dev/null)\" = enabled ] && [ \"$(getprop ro.build.fingerprint)\" = \"$(cat \"$WORK/fingerprint\" 2>/dev/null)\" ] || { echo 'CORE STATE: NOT READY'; return 1; }\n" +
        "  (mounts_ok && packages_ok) >/dev/null 2>&1 || { echo 'LIVE CORE: FAIL'; return 1; }\n" +
        "  echo 'LIVE CORE: PASS'\n" +
        "  (core_check \"$WORK/tree\" hash) >/dev/null 2>&1 || { echo 'PAYLOAD HASHES: FAIL'; return 1; }\n" +
        "  echo 'PAYLOAD HASHES: PASS'\n" +
        "  local value result\n" +
        "  value=$(read_gsf 2>/dev/null) || value=''\n" +
        "  result=$(id_status \"$value\" \"$WORK/gsf_id.sha256\" 2>/dev/null) || :\n" +
        "  unset value\n" +
        "  case \"$result\" in 'GSF ID: UNCHANGED'|'GSF ID: CHANGED; VERIFY OFFICIAL REGISTRATION'|'GSF ID: AVAILABLE; NO VERIFIED BASELINE'|'GSF ID: UNAVAILABLE'|'GSF ID: BASELINE UNREADABLE'|'GSF ID: BASELINE INVALID') echo \"$result\";; *) echo 'GSF ID: UNAVAILABLE';; esac\n" +
        "  [ \"$result\" = 'GSF ID: UNCHANGED' ] || { echo 'PROBE COMPLETE: GSF status needs attention'; return 1; }\n" +
        "  echo 'BETA3.0 STATUS PASS; no changes performed.'\n" +
        ")\n" +
        "\n" +
        "# Isolated metadata migration rehearsal. Never target installed module.prop.\n" +
        "[ \"$review\" = REVIEW_ONLY ] || stop 'migration rehearsal preflight blocked'\n" +
        "probe_status >/dev/null 2>&1 || stop 'migration rehearsal health check failed'\n" +
        "[ \"$(stat -c '%u %h' \"$LAB/module.prop\")\" = '0 1' ] || stop 'migration metadata unsafe'\n" +
        "original_meta=$(stat -c '%a %u %g' \"$LAB/module.prop\") || stop 'migration metadata unavailable'\n" +
        "original_label=$(label \"$LAB/module.prop\") || stop 'migration label unavailable'\n" +
        "case \"$original_label\" in u:object_r:*:s0*) ;; *) stop 'migration label unknown';; esac\n" +
        "case \"$original_label\" in *[!a-zA-Z0-9_:,.+-]*) stop 'migration label unsafe';; esac\n" +
        "set -- $original_meta\n" +
        "[ \"$#\" = 3 ] && [ \"$2\" = 0 ] || stop 'migration metadata unsafe'\n" +
        "case \"$1\" in 600|644|700|755) ;; *) stop 'migration mode unsupported';; esac\n" +
        "original_mode=$1; original_uid=$2; original_gid=$3\n" +
        "original_hash=09b80289e85adf240c1fa1aa78182b39fa5c10941b7b26ebeaa1cdde811e9f0e\n" +
        "candidate_hash=c79f3342a9f400c7e655040d087e77111958f71d41fe8f203e6ecb54cb2216e2\n" +
        "D=$(mktemp -d \"$LAB/.migration-drill.XXXXXX\") || stop 'migration scratch unavailable'\n" +
        "# Only this freshly created private directory is removed, never an old journal.\n" +
        "cleanup_drill() { private_dir \"$D\" && rm -rf \"$D\"; }\n" +
        "trap 'cleanup_drill >/dev/null 2>&1 || :' EXIT\n" +
        "chmod 700 \"$D\" && chmod g-s \"$D\" && private_dir \"$D\" || stop 'migration scratch unsafe'\n" +
        "[ \"${D%/*}\" = \"$LAB\" ] || stop 'migration scratch unsafe'\n" +
        "case \"${D##*/}\" in .migration-drill.*) ;; *) stop 'migration scratch unsafe';; esac\n" +
        "meta_matches() {\n" +
        "  plain_file \"$1\" && [ \"$(stat -c '%a %u %g %h' \"$1\")\" = \"$original_meta 1\" ] && [ \"$(label \"$1\")\" = \"$original_label\" ];\n" +
        "}\n" +
        "apply_meta() {\n" +
        "  chown \"$original_uid:$original_gid\" \"$1\" && chmod \"$original_mode\" \"$1\" || return 1\n" +
        "  if [ \"$(label \"$1\")\" != \"$original_label\" ]; then /system/bin/chcon \"$original_label\" \"$1\" || return 1; fi\n" +
        "  meta_matches \"$1\"\n" +
        "}\n" +
        "check_bytes() { meta_matches \"$1\" && [ \"$(hash_file \"$1\")\" = \"$2\" ]; }\n" +
        "T=\"$D/target.prop\"; B=\"$D/backup.prop\"; C=\"$D/candidate.prop\"; S=\"$D/staged.prop\"\n" +
        "cp \"$LAB/module.prop\" \"$B\" && apply_meta \"$B\" && check_bytes \"$B\" \"$original_hash\" || stop 'migration backup failed'\n" +
        "cat > \"$C\" <<'PINNED_FORMAL_PROP'\n" +
        "id=twoyi_gapps_manager\n" +
        "name=Twoyi GApps Manager Backend (unofficial)\n" +
        "version=v1.1.0\n" +
        "versionCode=3\n" +
        "author=Unofficial Twoyi adaptation; upstream LiteGapps wahyu6070\n" +
        "description=Local GApps diagnostics, script backup, supported version maintenance and recovery. No boot hooks.\n" +
        "PINNED_FORMAL_PROP\n" +
        "apply_meta \"$C\" && check_bytes \"$C\" \"$candidate_hash\" || stop 'migration candidate failed'\n" +
        "cp \"$B\" \"$T\" && apply_meta \"$T\" && check_bytes \"$T\" \"$original_hash\" || stop 'migration target setup failed'\n" +
        "# Fixed paths under private scratch. Verify source and target immediately before rename.\n" +
        "stage_replace() {\n" +
        "  check_bytes \"$T\" \"$2\" && check_bytes \"$1\" \"$3\" && absent_path \"$S\" || return 1\n" +
        "  cp \"$1\" \"$S\" && apply_meta \"$S\" && check_bytes \"$S\" \"$3\" && sync\n" +
        "}\n" +
        "commit_replace() {\n" +
        "  check_bytes \"$T\" \"$1\" && check_bytes \"$S\" \"$2\" && mv -f \"$S\" \"$T\" && sync && check_bytes \"$T\" \"$2\"\n" +
        "}\n" +
        "recover_drill() {\n" +
        "  check_bytes \"$B\" \"$original_hash\" || return 1\n" +
        "  if check_bytes \"$T\" \"$original_hash\"; then\n" +
        "    if ! absent_path \"$S\"; then check_bytes \"$S\" \"$candidate_hash\" && rm \"$S\" || return 1; fi\n" +
        "  elif check_bytes \"$T\" \"$candidate_hash\"; then\n" +
        "    absent_path \"$S\" && stage_replace \"$B\" \"$candidate_hash\" \"$original_hash\" && commit_replace \"$candidate_hash\" \"$original_hash\" || return 1\n" +
        "  else return 1; fi\n" +
        "  check_bytes \"$T\" \"$original_hash\" && absent_path \"$S\"\n" +
        "}\n" +
        "echo 'MIGRATION HEALTH: PASS'\n" +
        "# Normal migration and explicit rollback.\n" +
        "stage_replace \"$C\" \"$original_hash\" \"$candidate_hash\" && commit_replace \"$original_hash\" \"$candidate_hash\" || stop 'migration normal drill failed'\n" +
        "echo 'MIGRATION NORMAL: PASS'\n" +
        "recover_drill || stop 'migration rollback drill failed'\n" +
        "echo 'MIGRATION ROLLBACK: PASS'\n" +
        "# Simulated interruption before and after the single atomic rename.\n" +
        "stage_replace \"$C\" \"$original_hash\" \"$candidate_hash\" && recover_drill || stop 'migration precommit drill failed'\n" +
        "echo 'MIGRATION PRECOMMIT INTERRUPTION: PASS'\n" +
        "stage_replace \"$C\" \"$original_hash\" \"$candidate_hash\" && commit_replace \"$original_hash\" \"$candidate_hash\" && recover_drill || stop 'migration postcommit drill failed'\n" +
        "echo 'MIGRATION POSTCOMMIT INTERRUPTION: PASS'\n" +
        "# Corrupted input must not replace target; restore the scratch fixture only.\n" +
        "printf '\\n# invalid\\n' >> \"$C\" || stop 'migration corrupt drill setup failed'\n" +
        "if stage_replace \"$C\" \"$original_hash\" \"$candidate_hash\"; then stop 'migration bad candidate accepted'; fi\n" +
        "check_bytes \"$T\" \"$original_hash\" && absent_path \"$S\" || stop 'migration bad candidate changed target'\n" +
        "echo 'MIGRATION BAD CANDIDATE: REJECTED'\n" +
        "printf '\\n# invalid\\n' >> \"$B\" || stop 'migration corrupt drill setup failed'\n" +
        "if recover_drill; then stop 'migration bad backup accepted'; fi\n" +
        "check_bytes \"$T\" \"$original_hash\" && absent_path \"$S\" || stop 'migration bad backup changed target'\n" +
        "echo 'MIGRATION BAD BACKUP: REJECTED'\n" +
        "# Revalidate installed bytes and metadata, not just scratch state.\n" +
        "check_bytes \"$LAB/module.prop\" \"$original_hash\" || stop 'migration live metadata changed'\n" +
        "cleanup_drill || stop 'migration scratch cleanup failed'\n" +
        "trap - EXIT\n" +
        "echo 'MIGRATION LIVE PROP: UNCHANGED'\n" +
        "echo 'MIGRATION SCRATCH CLEANUP: PASS'\n" +
        "echo 'MIGRATION DRILL: PASS'\n";
    static final String MIGRATION_LIVE =
        "umask 077\n" +
        "LAB=/data/adb/modules/twoyi_gapps_manager\n" +
        "MODDIR=/data/adb/modules/twoyi_gapps_core\n" +
        "stop() { echo \"STOP: $*\"; exit 1; }\n" +
        "[ \"$(id -u)\" = 0 ] || stop 'root required'\n" +
        "echo 'ROOT: PASS (UID 0)'\n" +
        "[ \"$(getprop ro.product.device)\" = twoyi_arm64 ] && [ \"$(getprop ro.build.version.sdk)\" = 33 ] && [ \"$(getprop ro.product.cpu.abi)\" = arm64-v8a ] && [ \"$(getprop sys.boot_completed)\" = 1 ] || stop 'unsupported device or boot state'\n" +
        "echo 'ENVIRONMENT: PASS'\n" +
        "trusted() {\n" +
        "  [ ! -L \"$1\" ] && [ \"$(readlink -f \"$1\")\" = \"$1\" ] || return 1\n" +
        "  local m\n" +
        "  m=$(stat -c '%a %u' \"$1\" 2>/dev/null) || return 1\n" +
        "  case \"$m\" in *[0145][0145]' 0') return 0;; *) return 1;; esac\n" +
        "}\n" +
        "[ -d \"$LAB\" ] && trusted \"$LAB\" || stop 'Beta2 backend missing or unsafe'\n" +
        "for f in disable remove update; do [ ! -e \"$LAB/$f\" ] && [ ! -L \"$LAB/$f\" ] || stop 'Beta2 backend disabled or pending update'; done\n" +
        "[ ! -e /data/adb/modules_update/twoyi_gapps_manager ] && [ ! -L /data/adb/modules_update/twoyi_gapps_manager ] || stop 'Beta2 backend disabled or pending update'\n" +
        "for d in candidates candidates/rc1 candidates/final; do [ -d \"$LAB/$d\" ] && trusted \"$LAB/$d\" || stop 'backend directory not trusted'; done\n" +
        "backend_version=legacy\n" +
        "while read -r h f; do\n" +
        "  [ -f \"$LAB/$f\" ] && trusted \"$LAB/$f\" || stop 'backend file missing or unsafe'\n" +
        "  actual=$(sha256sum \"$LAB/$f\" 2>/dev/null) || stop 'backend hash unavailable'\n" +
        "  if [ \"${actual%% *}\" != \"$h\" ]; then\n" +
        "    [ \"$f\" = module.prop ] && [ \"${actual%% *}\" = \"c79f3342a9f400c7e655040d087e77111958f71d41fe8f203e6ecb54cb2216e2\" ] || stop 'backend hash mismatch'\n" +
        "    backend_version=v1.1.0\n" +
        "  fi\n" +
        "done <<'PINNED_BETA2'\n" +
        "d01276a5dcdb5a407861444090d895a2d243407be30f85a82d9bb864189f4d5e allowed-customize.sh.sha256\n" +
        "ba466e6b24d9cc0505be5074f4fb611f7641e1a67f3fca80701f200d951c1d78 allowed-prepare.sh.sha256\n" +
        "1cf88902a952ff3a55cdfec02bc26c79fa8d772ecdb985d6d2b9c7cbdd0882bc candidates/final/action.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/final/boot-completed.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 candidates/final/common.sh\n" +
        "faae27c274acd4ff7497e707ab3aa1415373c5676bfe47bf8fc7614d6bab3fda candidates/final/gsf.sh\n" +
        "9194f4a3380cb992d96a40336d114c34d9666214d44a4e55e920b2743e4b6a95 candidates/final/module.prop\n" +
        "0d3bc8e229e46434daa0101ccbc9824eca45ca06f9d8a1093519068ddb8c5980 candidates/final/post-fs-data.sh\n" +
        "70175a95cc61e22299712b4d9a05d569f1ca448f165889b72d1d9dcd90caa27c candidates/final/prepare.sh\n" +
        "ab83e1eb153523697ee4b435105517996f1e35e86bb02f194623f5cd3a71dcc5 candidates/final/recover.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/final/service.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d candidates/final/verify.sh\n" +
        "96bdcbbf9444b210dbbae3fe65a32ba6d51c88c00e13fef853cc1d4ce09aa0e0 candidates/rc1/action.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/rc1/boot-completed.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 candidates/rc1/common.sh\n" +
        "faae27c274acd4ff7497e707ab3aa1415373c5676bfe47bf8fc7614d6bab3fda candidates/rc1/gsf.sh\n" +
        "650fd001a843c29afaa68d5a0820e01c5d68b6750b10525758fcc0438e5ee6ff candidates/rc1/module.prop\n" +
        "0d3bc8e229e46434daa0101ccbc9824eca45ca06f9d8a1093519068ddb8c5980 candidates/rc1/post-fs-data.sh\n" +
        "4c54c8a77084a1a27ca0ec5d4c09844a7f2f62f576f31de88096d0e90794aa67 candidates/rc1/prepare.sh\n" +
        "ab83e1eb153523697ee4b435105517996f1e35e86bb02f194623f5cd3a71dcc5 candidates/rc1/recover.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/rc1/service.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d candidates/rc1/verify.sh\n" +
        "3767e740de7beb3b37406aeb224581ed6e1a2f50d56d65b96245e830cdef3b34 commands.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 common.sh\n" +
        "a3bab69f7de66238d92d054f37280d9526a588d3eca240f394ae906c45347dfc import.sh\n" +
        "ad9de635fd3f23c74cea0528e6f96a5edc3c028732b629bfce04609a516c7bbe lab.sh\n" +
        "f9e4ba1634a609f7c2d493836fc825471248aa36509fcb3ee527705e18ea08a5 live-entry.sh\n" +
        "206f5575fbcb147bc74c4e34d4102ca33711837b8fff5582c189f2be738212cc live-transaction.sh\n" +
        "0da98485e64e4f6db444ba51b855419c9a5d00019949a760c0e2ec96ebbed8d0 manager.sh\n" +
        "b93bd2f0e5bc073f80733c14fa13bc365033fb9fda4549c5773f2483bab9e66c manifest-final.sha256\n" +
        "0f19c5bff36c7a91c5a4c97458d8f1b96a17bb85e0b498ba271968f6129ae072 manifest-rc1.sha256\n" +
        "09b80289e85adf240c1fa1aa78182b39fa5c10941b7b26ebeaa1cdde811e9f0e module.prop\n" +
        "2da308f5a4153b668192eec5fc4884620f7582233a668a385a7ca8e563cb47b0 portable.sh\n" +
        "ba6c9bc21a5d32bc5630a2f698ccc8fd5bbfdaa29cc362ed88528eed59fe228e transaction.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d verify.sh\n" +
        "PINNED_BETA2\n" +
        ". \"$LAB/lab.sh\"\n" +
        ". \"$LAB/common.sh\"\n" +
        ". \"$LAB/verify.sh\"\n" +
        ". \"$LAB/portable.sh\"\n" +
        ". \"$LAB/import.sh\"\n" +
        ". \"$LAB/transaction.sh\"\n" +
        ". \"$LAB/manager.sh\"\n" +
        "command -v flock >/dev/null 2>&1 || stop 'flock unavailable'\n" +
        "LOCKROOT=\"$LAB/.manager-lock\"\n" +
        "if absent_path \"$LOCKROOT\"; then mkdir -m 700 \"$LOCKROOT\" && chmod g-s \"$LOCKROOT\" || stop 'lock directory'; fi\n" +
        "private_dir \"$LOCKROOT\" || stop 'lock directory unsafe'\n" +
        "if ! absent_path \"$LOCKROOT/lock\"; then plain_file \"$LOCKROOT/lock\" && trusted \"$LOCKROOT/lock\" || stop 'unsafe lock'; fi\n" +
        "exec 9>>\"$LOCKROOT/lock\" || stop 'lock open'\n" +
        "flock -n 9 || stop 'manager busy'\n" +
        "J=\"$LAB/.live-transaction\"\n" +
        "if ! absent_path \"$J\"; then\n" +
        "  private_dir \"$J\" || stop 'transaction journal unsafe'\n" +
        "  if ! absent_path \"$J/txn\"; then\n" +
        "    private_dir \"$J/txn\" && plain_file \"$J/txn/state\" || stop 'transaction journal unsafe'\n" +
        "    trusted \"$J/txn/state\" || stop 'transaction journal unsafe'\n" +
        "  fi\n" +
        "fi\n" +
        "echo 'BETA2 BACKEND: HASH VERIFIED'\n" +
        "echo 'MANAGER LOCK: PASS'\n" +
        "echo 'SHARED COMMAND SELECTORS: IGNORED'\n" +
        "state=NONE\n" +
        "if ! absent_path \"$J/txn\"; then\n" +
        "  state=$(cat \"$J/txn/state\") || stop 'transaction journal unsafe'\n" +
        "fi\n" +
        "case \"$state\" in NONE|PREPARED|APPLYING|COMMITTED|DONE|ROLLBACK_READY|ROLLING_BACK|ROLLED_BACK) ;;\n" +
        "  *) stop 'unexpected transaction state';;\n" +
        "esac\n" +
        "# NONE is only valid when the active transaction directory is absent.\n" +
        "if [ \"$state\" = NONE ] && ! absent_path \"$J/txn\"; then stop 'unexpected transaction state'; fi\n" +
        "echo \"JOURNAL STATE: $state\"\n" +
        "\n" +
        "echo 'CAPABILITY PROTOCOL: 1'\n" +
        "echo \"BACKEND VERSION: $backend_version\"\n" +
        "echo 'CAPABILITY HEALTH: PINNED_CORE'\n" +
        "echo 'CAPABILITY BACKUP: SCRIPT_ONLY'\n" +
        "echo 'CAPABILITY UPGRADE: BUILTIN_ONLY'\n" +
        "echo 'CAPABILITY RECOVERY: JOURNAL_ONLY'\n" +
        "# Additional migration preflight checks. This is not authorization to write.\n" +
        "review=BLOCKED\n" +
        "if [ \"$backend_version\" = v1.1.0 ]; then\n" +
        "  review=ALREADY_NAMED\n" +
        "elif [ \"$state\" = NONE ] || [ \"$state\" = ROLLED_BACK ]; then\n" +
        "  if [ -f \"$LAB/action.sh\" ] && trusted \"$LAB/action.sh\" &&\n" +
        "     [ \"$(hash_file \"$LAB/action.sh\")\" = 4d859ab6ca39127e3344d177ab5320ee714e7734867a8f453ae148a88ea46205 ] &&\n" +
        "     { absent_path \"$LAB/customize.sh\" || { trusted \"$LAB/customize.sh\" && [ \"$(hash_file \"$LAB/customize.sh\")\" = 602ebf307a86b54651204002e824f1f2470ac4f806a86815c5f6cd4fcd77ab4a ]; }; } &&\n" +
        "     [ -d \"$MODDIR\" ] && trusted \"$MODDIR\" &&\n" +
        "     [ -f \"$MODDIR/module.prop\" ] && trusted \"$MODDIR/module.prop\" &&\n" +
        "     { cmp -s \"$MODDIR/module.prop\" \"$LAB/candidates/rc1/module.prop\" || cmp -s \"$MODDIR/module.prop\" \"$LAB/candidates/final/module.prop\"; }; then\n" +
        "    review=REVIEW_ONLY\n" +
        "    for f in disable remove update stage/pending stage/blocked stage/retry_used stage/upgrade_in_progress stage/confirm.lock; do\n" +
        "      absent_path \"$MODDIR/$f\" || review=BLOCKED\n" +
        "    done\n" +
        "    absent_path /data/adb/modules_update/twoyi_gapps_core || review=BLOCKED\n" +
        "  fi\n" +
        "fi\n" +
        "echo \"MIGRATION PREFLIGHT: $review\"\n" +
        "echo 'CAPABILITY QUERY: PASS'\n" +
        "# Only fixed, redacted status strings are emitted; never execute Core scripts.\n" +
        "probe_status() (\n" +
        "  echo '=== Twoyi GApps Beta3.0 WebUI probe ==='\n" +
        "  [ \"$(id -u)\" = 0 ] || { echo 'ROOT: FAIL'; return 1; }\n" +
        "  echo 'ROOT: PASS'\n" +
        "  [ \"$(getprop ro.product.device)\" = twoyi_arm64 ] && [ \"$(getprop ro.build.version.sdk)\" = 33 ] && [ \"$(getprop ro.product.cpu.abi)\" = arm64-v8a ] && [ \"$(getprop sys.boot_completed)\" = 1 ] || { echo 'ENVIRONMENT: FAIL'; return 1; }\n" +
        "  echo 'ENVIRONMENT: PASS'\n" +
        "  if check_version \"$MODDIR\" \"$LAB/manifest-rc1.sha256\"; then echo 'CORE VERSION: v1.0.1-RC1';\n" +
        "  elif check_version \"$MODDIR\" \"$LAB/manifest-final.sha256\"; then echo 'CORE VERSION: v1.0.1';\n" +
        "  else echo 'CORE VERSION: UNKNOWN'; return 1; fi\n" +
        "  (check_device) >/dev/null 2>&1 || { echo 'MOUNT NAMESPACE: NOT VERIFIED'; return 1; }\n" +
        "  echo 'MOUNT NAMESPACE: PASS'\n" +
        "  for f in disable remove update stage/pending stage/blocked stage/retry_used stage/upgrade_in_progress stage/confirm.lock; do\n" +
        "    if [ -e \"$MODDIR/$f\" ] || [ -L \"$MODDIR/$f\" ]; then echo 'CORE STATE: NOT READY'; return 1; fi\n" +
        "  done\n" +
        "  [ ! -e /data/adb/modules_update/twoyi_gapps_core ] && [ ! -L /data/adb/modules_update/twoyi_gapps_core ] || { echo 'CORE STATE: NOT READY'; return 1; }\n" +
        "  plain_dir \"$WORK\" && [ \"$(cat \"$WORK/enabled\" 2>/dev/null)\" = enabled ] && [ \"$(getprop ro.build.fingerprint)\" = \"$(cat \"$WORK/fingerprint\" 2>/dev/null)\" ] || { echo 'CORE STATE: NOT READY'; return 1; }\n" +
        "  (mounts_ok && packages_ok) >/dev/null 2>&1 || { echo 'LIVE CORE: FAIL'; return 1; }\n" +
        "  echo 'LIVE CORE: PASS'\n" +
        "  (core_check \"$WORK/tree\" hash) >/dev/null 2>&1 || { echo 'PAYLOAD HASHES: FAIL'; return 1; }\n" +
        "  echo 'PAYLOAD HASHES: PASS'\n" +
        "  local value result\n" +
        "  value=$(read_gsf 2>/dev/null) || value=''\n" +
        "  result=$(id_status \"$value\" \"$WORK/gsf_id.sha256\" 2>/dev/null) || :\n" +
        "  unset value\n" +
        "  case \"$result\" in 'GSF ID: UNCHANGED'|'GSF ID: CHANGED; VERIFY OFFICIAL REGISTRATION'|'GSF ID: AVAILABLE; NO VERIFIED BASELINE'|'GSF ID: UNAVAILABLE'|'GSF ID: BASELINE UNREADABLE'|'GSF ID: BASELINE INVALID') echo \"$result\";; *) echo 'GSF ID: UNAVAILABLE';; esac\n" +
        "  [ \"$result\" = 'GSF ID: UNCHANGED' ] || { echo 'PROBE COMPLETE: GSF status needs attention'; return 1; }\n" +
        "  echo 'BETA3.0 STATUS PASS; no changes performed.'\n" +
        ")\n" +
        "\n" +
        "# Limited live migration. The persistent backup plus pinned live bytes determine\n" +
        "# the transaction state; no untrusted journal/selector is executed.\n" +
        "case \"$OP\" in MIGRATE_BACKEND|VERIFY_BACKEND|ROLLBACK_BACKEND) ;; *) stop 'invalid migration operation';; esac\n" +
        "[ \"$state\" = NONE ] || [ \"$state\" = ROLLED_BACK ] || stop 'active Core transaction'\n" +
        "# Same preconditions for both recognized backend names, including rollback.\n" +
        "[ \"$review\" = REVIEW_ONLY ] || [ \"$review\" = ALREADY_NAMED ] || stop 'migration preflight blocked'\n" +
        "# Recheck all pinned files under the shared lock, including the live property.\n" +
        "backend_version=legacy\n" +
        "while read -r h f; do\n" +
        "  [ -f \"$LAB/$f\" ] && trusted \"$LAB/$f\" || stop 'backend file missing or unsafe'\n" +
        "  actual=$(sha256sum \"$LAB/$f\" 2>/dev/null) || stop 'backend hash unavailable'\n" +
        "  if [ \"${actual%% *}\" != \"$h\" ]; then\n" +
        "    [ \"$f\" = module.prop ] && [ \"${actual%% *}\" = \"c79f3342a9f400c7e655040d087e77111958f71d41fe8f203e6ecb54cb2216e2\" ] || stop 'backend hash mismatch'\n" +
        "    backend_version=v1.1.0\n" +
        "  fi\n" +
        "done <<'PINNED_BETA2'\n" +
        "d01276a5dcdb5a407861444090d895a2d243407be30f85a82d9bb864189f4d5e allowed-customize.sh.sha256\n" +
        "ba466e6b24d9cc0505be5074f4fb611f7641e1a67f3fca80701f200d951c1d78 allowed-prepare.sh.sha256\n" +
        "1cf88902a952ff3a55cdfec02bc26c79fa8d772ecdb985d6d2b9c7cbdd0882bc candidates/final/action.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/final/boot-completed.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 candidates/final/common.sh\n" +
        "faae27c274acd4ff7497e707ab3aa1415373c5676bfe47bf8fc7614d6bab3fda candidates/final/gsf.sh\n" +
        "9194f4a3380cb992d96a40336d114c34d9666214d44a4e55e920b2743e4b6a95 candidates/final/module.prop\n" +
        "0d3bc8e229e46434daa0101ccbc9824eca45ca06f9d8a1093519068ddb8c5980 candidates/final/post-fs-data.sh\n" +
        "70175a95cc61e22299712b4d9a05d569f1ca448f165889b72d1d9dcd90caa27c candidates/final/prepare.sh\n" +
        "ab83e1eb153523697ee4b435105517996f1e35e86bb02f194623f5cd3a71dcc5 candidates/final/recover.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/final/service.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d candidates/final/verify.sh\n" +
        "96bdcbbf9444b210dbbae3fe65a32ba6d51c88c00e13fef853cc1d4ce09aa0e0 candidates/rc1/action.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/rc1/boot-completed.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 candidates/rc1/common.sh\n" +
        "faae27c274acd4ff7497e707ab3aa1415373c5676bfe47bf8fc7614d6bab3fda candidates/rc1/gsf.sh\n" +
        "650fd001a843c29afaa68d5a0820e01c5d68b6750b10525758fcc0438e5ee6ff candidates/rc1/module.prop\n" +
        "0d3bc8e229e46434daa0101ccbc9824eca45ca06f9d8a1093519068ddb8c5980 candidates/rc1/post-fs-data.sh\n" +
        "4c54c8a77084a1a27ca0ec5d4c09844a7f2f62f576f31de88096d0e90794aa67 candidates/rc1/prepare.sh\n" +
        "ab83e1eb153523697ee4b435105517996f1e35e86bb02f194623f5cd3a71dcc5 candidates/rc1/recover.sh\n" +
        "b3a945bac9f6c3fd28cca9aac4fca3dbe29b47b952eee931d93a7247e756b9c8 candidates/rc1/service.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d candidates/rc1/verify.sh\n" +
        "3767e740de7beb3b37406aeb224581ed6e1a2f50d56d65b96245e830cdef3b34 commands.sh\n" +
        "670f8e6bbca844188df333486c8392384ed7f89c7453014c0ae6a9ffa5eb3810 common.sh\n" +
        "a3bab69f7de66238d92d054f37280d9526a588d3eca240f394ae906c45347dfc import.sh\n" +
        "ad9de635fd3f23c74cea0528e6f96a5edc3c028732b629bfce04609a516c7bbe lab.sh\n" +
        "f9e4ba1634a609f7c2d493836fc825471248aa36509fcb3ee527705e18ea08a5 live-entry.sh\n" +
        "206f5575fbcb147bc74c4e34d4102ca33711837b8fff5582c189f2be738212cc live-transaction.sh\n" +
        "0da98485e64e4f6db444ba51b855419c9a5d00019949a760c0e2ec96ebbed8d0 manager.sh\n" +
        "b93bd2f0e5bc073f80733c14fa13bc365033fb9fda4549c5773f2483bab9e66c manifest-final.sha256\n" +
        "0f19c5bff36c7a91c5a4c97458d8f1b96a17bb85e0b498ba271968f6129ae072 manifest-rc1.sha256\n" +
        "09b80289e85adf240c1fa1aa78182b39fa5c10941b7b26ebeaa1cdde811e9f0e module.prop\n" +
        "2da308f5a4153b668192eec5fc4884620f7582233a668a385a7ca8e563cb47b0 portable.sh\n" +
        "ba6c9bc21a5d32bc5630a2f698ccc8fd5bbfdaa29cc362ed88528eed59fe228e transaction.sh\n" +
        "0e1b4ea48efce3ce61bbde97ea136760ec957f77433938d18694385da20d2d5d verify.sh\n" +
        "PINNED_BETA2\n" +
        "\n" +
        "[ -f \"$LAB/action.sh\" ] && trusted \"$LAB/action.sh\" && [ \"$(hash_file \"$LAB/action.sh\")\" = 4d859ab6ca39127e3344d177ab5320ee714e7734867a8f453ae148a88ea46205 ] || stop 'migration action unsafe'\n" +
        "{ absent_path \"$LAB/customize.sh\" || { trusted \"$LAB/customize.sh\" && [ \"$(hash_file \"$LAB/customize.sh\")\" = 602ebf307a86b54651204002e824f1f2470ac4f806a86815c5f6cd4fcd77ab4a ]; }; } || stop 'migration installer unsafe'\n" +
        "for f in disable remove update; do absent_path \"$LAB/$f\" || stop 'backend disabled or pending update'; done\n" +
        "absent_path /data/adb/modules_update/twoyi_gapps_manager || stop 'backend pending update'\n" +
        "probe_status >/dev/null 2>&1 || stop 'migration health failed'\n" +
        "T=\"$LAB/module.prop\"; P=\"$LAB/.backend-migration-v1\"; B=\"$P/original.prop\"\n" +
        "old=09b80289e85adf240c1fa1aa78182b39fa5c10941b7b26ebeaa1cdde811e9f0e; new=c79f3342a9f400c7e655040d087e77111958f71d41fe8f203e6ecb54cb2216e2\n" +
        "original_meta=$(stat -c '%a %u %g' \"$T\") || stop 'migration metadata unavailable'\n" +
        "original_label=$(label \"$T\") || stop 'migration label unavailable'\n" +
        "case \"$original_label\" in u:object_r:*:s0*) ;; *) stop 'migration label unknown';; esac\n" +
        "case \"$original_label\" in *[!a-zA-Z0-9_:,.+-]*) stop 'migration label unsafe';; esac\n" +
        "set -- $original_meta\n" +
        "[ \"$#\" = 3 ] && [ \"$2\" = 0 ] || stop 'migration metadata unsafe'\n" +
        "case \"$1\" in 600|644|700|755) ;; *) stop 'migration mode unsupported';; esac\n" +
        "original_mode=$1; original_uid=$2; original_gid=$3\n" +
        "meta_matches() { plain_file \"$1\" && [ \"$(stat -c '%a %u %g %h' \"$1\")\" = \"$original_meta 1\" ] && [ \"$(label \"$1\")\" = \"$original_label\" ]; }\n" +
        "check_bytes() { meta_matches \"$1\" && [ \"$(hash_file \"$1\")\" = \"$2\" ]; }\n" +
        "apply_meta() { chown \"$original_uid:$original_gid\" \"$1\" && chmod \"$original_mode\" \"$1\" || return 1; if [ \"$(label \"$1\")\" != \"$original_label\" ]; then /system/bin/chcon \"$original_label\" \"$1\" || return 1; fi; meta_matches \"$1\"; }\n" +
        "current=$(hash_file \"$T\") || stop 'migration live hash unavailable'\n" +
        "case \"$current\" in \"$old\"|\"$new\") check_bytes \"$T\" \"$current\" || stop 'migration live metadata unsafe';; *) stop 'migration live hash unknown';; esac\n" +
        "backup_ok() { private_dir \"$P\" && check_bytes \"$B\" \"$old\"; }\n" +
        "# Verify never creates a backup or modifies the installed module.\n" +
        "if [ \"$OP\" = VERIFY_BACKEND ]; then\n" +
        "  backup_ok || stop 'migration backup not verified'\n" +
        "  echo 'MIGRATION HEALTH: PASS'\n" +
        "  echo 'MIGRATION BACKUP: VERIFIED'\n" +
        "  if [ \"$current\" = \"$new\" ]; then echo 'MIGRATION RESULT: FORMAL'; else echo 'MIGRATION RESULT: LEGACY'; fi\n" +
        "  echo 'MIGRATION OPERATION: VERIFY_BACKEND'\n" +
        "  echo 'MIGRATION LIVE: PASS'\n" +
        "  exit 0\n" +
        "fi\n" +
        "# An existing backup is immutable. Unknown or damaged backup blocks all writes.\n" +
        "if ! absent_path \"$P\"; then backup_ok || stop 'migration backup not verified'; fi\n" +
        "if [ \"$OP\" = MIGRATE_BACKEND ]; then\n" +
        "  [ \"$current\" = \"$old\" ] && [ \"$review\" = REVIEW_ONLY ] || stop 'migration requires legacy backend'\n" +
        "  target=$new\n" +
        "else\n" +
        "  [ \"$current\" = \"$new\" ] && backup_ok || stop 'rollback requires migrated backend and valid backup'\n" +
        "  target=$old\n" +
        "fi\n" +
        "D=$(mktemp -d \"$LAB/.backend-migration-stage.XXXXXX\") || stop 'migration scratch unavailable'\n" +
        "chmod 700 \"$D\" && chmod g-s \"$D\" && private_dir \"$D\" || stop 'migration scratch unsafe'\n" +
        "[ \"${D%/*}\" = \"$LAB\" ] || stop 'migration scratch unsafe'\n" +
        "case \"${D##*/}\" in .backend-migration-stage.*) ;; *) stop 'migration scratch unsafe';; esac\n" +
        "cleanup_live() { private_dir \"$D\" && rm -rf \"$D\"; }\n" +
        "trap 'cleanup_live >/dev/null 2>&1 || :' EXIT\n" +
        "# Publish the verified backup directory atomically before touching the live file.\n" +
        "if absent_path \"$P\"; then\n" +
        "  Q=\"$D/backup\"; mkdir -m 700 \"$Q\" && chmod g-s \"$Q\" && private_dir \"$Q\" || stop 'migration backup directory failed'\n" +
        "  cp \"$T\" \"$Q/original.prop\" && apply_meta \"$Q/original.prop\" && check_bytes \"$Q/original.prop\" \"$old\" && sync || stop 'migration backup failed'\n" +
        "  absent_path \"$P\" && mv \"$Q\" \"$P\" && sync || stop 'migration backup publication failed'\n" +
        "fi\n" +
        "backup_ok || stop 'migration backup not verified'\n" +
        "S=\"$D/staged.prop\"\n" +
        "if [ \"$OP\" = MIGRATE_BACKEND ]; then\n" +
        "  cat > \"$S\" <<'PINNED_FORMAL_PROP'\n" +
        "id=twoyi_gapps_manager\n" +
        "name=Twoyi GApps Manager Backend (unofficial)\n" +
        "version=v1.1.0\n" +
        "versionCode=3\n" +
        "author=Unofficial Twoyi adaptation; upstream LiteGapps wahyu6070\n" +
        "description=Local GApps diagnostics, script backup, supported version maintenance and recovery. No boot hooks.\n" +
        "PINNED_FORMAL_PROP\n" +
        "else\n" +
        "  cp \"$B\" \"$S\" || stop 'migration rollback staging failed'\n" +
        "fi\n" +
        "apply_meta \"$S\" && check_bytes \"$S\" \"$target\" && sync || stop 'migration candidate failed'\n" +
        "# Last check under the shared lock. A same-filesystem rename is the only live write.\n" +
        "check_bytes \"$T\" \"$current\" && backup_ok && check_bytes \"$S\" \"$target\" && [ \"$(stat -c %d \"$S\")\" = \"$(stat -c %d \"$T\")\" ] || stop 'migration precommit mismatch'\n" +
        "for f in disable remove update; do absent_path \"$LAB/$f\" || stop 'backend pending change'; done\n" +
        "absent_path /data/adb/modules_update/twoyi_gapps_manager || stop 'backend pending update'\n" +
        "mv -f \"$S\" \"$T\" && sync && check_bytes \"$T\" \"$target\" && backup_ok || stop 'migration commit unconfirmed'\n" +
        "probe_status >/dev/null 2>&1 || stop 'migration postcommit health unconfirmed'\n" +
        "cleanup_live || stop 'migration scratch cleanup failed'\n" +
        "trap - EXIT\n" +
        "echo 'MIGRATION HEALTH: PASS'\n" +
        "echo 'MIGRATION BACKUP: VERIFIED'\n" +
        "if [ \"$target\" = \"$new\" ]; then echo 'MIGRATION RESULT: FORMAL'; else echo 'MIGRATION RESULT: LEGACY'; fi\n" +
        "echo \"MIGRATION OPERATION: $OP\"\n" +
        "echo 'MIGRATION LIVE: PASS'\n";
    private static String quote(String s) { return "'"+s.replace("'", "'\"'\"'")+"'"; }
    static String command(boolean backup) {
        return shell(backup?BACKUP:STATUS);
    }
    static String independentBackup() { return shell(BACKUP_INDEPENDENT); }
    static String journal() { return shell(JOURNAL); }
    static String capability() { return shell(CAPABILITY); }
    static String migrationDrill() { return shell(MIGRATION_DRILL); }
    static String migrationLive(Manager.Operation op) {
        switch(op) {
            case MIGRATE_BACKEND: case VERIFY_BACKEND: case ROLLBACK_BACKEND:
                return shell("OP="+op.name()+"\n"+MIGRATION_LIVE);
            default: throw new IllegalArgumentException("not backend migration");
        }
    }
    static String prepare(UpgradePlan plan) {
        if(plan!=UpgradePlan.CORE_RC1_TO_FINAL)throw new IllegalArgumentException("unsupported plan");
        return shell("OP=PREPARE_UPGRADE\nPACKAGE_PLAN=CORE_RC1_TO_FINAL\n"+TRANSACTION);
    }
    static String transaction(Manager.Operation op) {
        switch(op) {
            case APPLY_UPGRADE: case VERIFY_UPGRADE: case ROLLBACK: case VERIFY_ROLLBACK: case RECOVER_INTERRUPTED:
                return shell("OP="+op.name()+"\n"+TRANSACTION);
            default: throw new IllegalArgumentException("not transaction");
        }
    }
    private static String shell(String script) {
        String body=quote(script);
        return "PATH=/system/bin:/system/xbin:/data/adb/ksu/bin; export PATH; " +
          "if [ -x /data/adb/ksu/bin/busybox ]; then ASH_STANDALONE=1 /data/adb/ksu/bin/busybox sh -c " + body +
          "; else /system/bin/sh -c " + body + "; fi";
    }
}
