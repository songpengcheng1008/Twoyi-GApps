# Twoyi GApps v1.1 Beta3.3 Native Manager

在 Beta3.2 实测通过的原生 APK 基础上增加六个独立事务操作。保留现有 Beta2 Manager 和 Core，不需新装 KernelSU 模块。包名 `com.twoyigapps.probe`，versionCode 3，versionName 1.1-beta3.3。

## 构建安装
使用构建 Beta3.2 时的 Android Studio 环境，打开解压后包含 settings.gradle 的目录。AGP 8.7.3、Gradle 8.9、JDK 17、SDK Platform 35。Build APK(s) 或 `gradle :app:assembleDebug`；输出 `app/build/outputs/apk/debug/app-debug.apk`。未附 Gradle Wrapper；当前容器没有 Android SDK/Gradle，未编译签名 APK。使用相同签名覆盖原 APK，核实 KernelSU 授权。不要卸载两仪、Core 或 Beta2。

## 实机验收
1. 保持 Core 和 Beta2 开启，Alpha3.1 关闭，保存所有旧备份；确保 Beta2 Commands 目录为空，不同时运行其他管理工具。
2. 安装 APK，执行「健康检查（只读 Core）」，预期 NATIVE STATUS: PASS。
3. 点击「1. 准备升级」并确认。若旧事务是 ROLLED_BACK，将先通过 Beta2 的 VERIFY_ROLLBACK 校验，再在私有 .live-transaction/history.XXXXXX/txn 中保留完整历史事务，最后创建新事务。预期 PREVIOUS TRANSACTION: ARCHIVED; backup retained（存在旧事务时）、NATIVE JOURNAL: PREPARED、NATIVE TRANSACTION: PASS。只做这一步，先检查日志。不修改 Core 文件。
4. 后续按顺序：执行升级（DONE）、完整重启并实测商店和应用、验证升级（ROLLBACK_READY）、执行回滚（ROLLED_BACK）、再次完整重启并实测应用、验证回滚（ROLLED_BACK）。普通健康检查在 PREPARED/APPLYING/ROLLING_BACK/COMMITTED 状态仍拒绝执行，勿误认为故障。
5. 仅在确认发生中断、没有仍在运行的事务且已保留日志时，使用「恢复中断事务」；APPLYING/ROLLING_BACK 恢复旧版，COMMITTED 验证已提交版本。不要为了测试在当前正常环境强制中断。超时不等于子进程已经退出；先核对实际事务和锁，不要立即重试。
6. 外部回传仍待验收：将 Download/Twoyi-GApps-Beta2-rc1/script-backup.tar 复制到两仪之外，再复制回同一目录并命名 roundtrip.tar，保留两个文件；在事务结束后运行备份诊断，确认 ROUNDTRIP: PASS。

## 实现与边界
- 35 个已知 Beta2 文件的固定哈希检查（新增 commands.sh、live-entry.sh、live-transaction.sh），检查文件所有权和权限。复用同一个并发锁，固定操作枚举直达 manager_live；不读取共享选择器，也不执行共享目录中的代码。
- 所有事务按钮需要独立确认。按钮顺序错误由 Beta2 持久事务状态机拒绝；UI 不自动执行下一步。验证按钮仅验证文件和事务，不证明设备实际已经重启。执行过程中按钮禁用；若 App 被关闭，先核对事务状态再操作。
- 旧 ROLLED_BACK 事务先验证，再同目录归档重命名；不删除历史记录。如果归档后新准备失败，历史仍保留。历史目录需后续版本设计管理，当前不自动清理。
- 仅 v1.0.1-RC1 与 v1.0.1 的 action.sh、prepare.sh、module.prop 三个文件允许切换。无开机脚本或 Google APK 更新，无 Google 数据、账号、设备 ID 修改；不能保证跨重装保留 Google 注册状态。
- 无网络权限、无 WebView，显示固定状态行；Root 应用仍具有高权限，仅在自有测试设备上使用。

## 测试与重建
`sh test-host.sh`（JDK 17+）；`python tests/test_native_transaction.py`（一次性 root Linux 容器，dash、BusyBox、flock；只操作临时夹具，模拟 Android 查询、SELinux 标签及 sync）；`python tests/test_bridge.py`（原 Beta3.2 健康和备份测试）；`python tools/build_bridge.py fixtures/Beta2-Manager.zip fixtures/Beta3.0-WebUI-Lab.zip`（重新生成固定后端）。fixtures 为历史源码夹具，不需安装。保留 LiteGapps 上游版权声明。详见 TEST-RESULTS.md。
