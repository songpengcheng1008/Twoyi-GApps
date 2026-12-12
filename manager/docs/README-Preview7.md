# Twoyi GApps Manager 1.1.1-preview7

Preview7：引导式版本管理。用户已确认 Preview6 实机升级、回滚、重启及应用回归正常。本版在同一受信任升级路线之上新增单步骤向导及持久化回滚验证记录。原 Core 和 Backend v1.1.0 模块保持安装，不重新安装，不清理备份。

## 构建
SDK 35；minSdk 26；targetSdk 33；Java 17；Release；packageName `com.twoyigapps.probe`；versionCode 14；versionName `1.1.1-preview7`。使用原兼容签名覆盖安装。源码内已含生成的 BackendScript.java；复现：`python tools/build_bridge.py fixtures/Beta2-Manager.zip fixtures/Beta3.0-WebUI-Lab.zip`。本次未执行 Android APK 编译或签名。

## 实机验收
1. 保留历史备份，覆盖安装 APK；先进入管理，确认只出现刷新状态入口，未刷新不能升级。刷新首页；Core RC1、后端 v1.1.0、GSF ID 未变化。
2. 上一版已回滚的事务无新版验证记录，因此首次仍显示“已回滚，待重启验证”。确认两仪已完整重启、商店及应用可用，点击验证回滚并确认；日志应有 `ROLLBACK VERIFICATION: RECORDED`、`NATIVE JOURNAL: ROLLED_BACK`、`NATIVE TRANSACTION: PASS`。刷新后首页及向导显示“回滚验证已完成”。若原事务为 NONE 则直接选择包；若为其他状态，先按向导完成现有事务。
3. 关闭并重新打开 APK（不清除应用数据），刷新，应继续显示“回滚验证已完成”，不得误用上次健康状态。完整重启两仪再刷新也应正确显示。
4. 选择 `fixtures/upgrade-v1-invalid.zip`，拒绝。刷新后不得准备升级；选择正常包后再取消，原许可失效。选择 `fixtures/upgrade-v1-rc1-to-final.zip` 并刷新，应出现“准备升级”。仅使用已有测试 ZIP，不通过 KernelSU 安装。
5. 准备升级（PREPARED），仅出现执行升级；执行升级（DONE），仅出现验证升级。完整重启两仪，确认商店和应用正常，刷新，再点击验证升级并确认；显示 ROLLBACK_READY/已验证，可按需回滚。首页 Core v1.0.1、GSF ID 未变化。
6. 按需回滚（ROLLED_BACK），此时不能准备新升级；完整重启两仪、检查商店与应用、刷新并验证回滚，显示回滚验证已完成。Core 恢复 RC1，GSF ID 不变。重开 APK、刷新，确认该状态仍有效。
7. 保留两个 KSU 模块与历史备份。不必再发起一次升级。任何异常保留现场和备份，查看详细诊断；不在主环境故意断电、强杀或篡改记录。

## 设计边界
- `VersionGuide` 根据新鲜事务状态、健康结果及当前所选可信包决定下一步；未刷新不开放事务，重新选择包会撤销旧许可。操作确认仍由后端复查；升级/回滚完成后由用户确认已重启和验证应用，不自动证明实际重启或应用运行。
- `rollback-verified.v1` 为新增 root 私有记录，位于活动事务目录，关联 state 文件的 inode/时间属性。只有明确的 VERIFY_ROLLBACK 成功后在共享锁内原子写入并复读。查询时仅识别安全普通文件及匹配内容；缺失、损坏、符号链接或不匹配均显示待验证。旧事务归档时记录随之归档。底层 state 仍为 ROLLED_BACK；仅 APK journal 查询派生 ROLLBACK_VERIFIED；原能力协议和已安装后端脚本不变。记录不是安全认证、不是实际重启证明；不抵御拥有 root 的任意修改。
- APK Root 适配层准备新事务前要求上一轮回滚记录通过，且仍由原后端重新验证旧事务；旧 KSU Action 不具备新向导门禁，勿并行操作。
- 仍仅支持 RC1 → v1.0.1 三文件路线，不直接执行外部 ZIP、修改 Google 数据/GSF ID、挂载脚本；不支持跨重装注册恢复、任意升级包或全系统备份。真实断电恢复、全新部署、Android SELinux 保留仍未验证。
- 上游 LiteGapps：wahyu6070，保留 LICENSE-LiteGapps。源码不附 Google APK、私钥或用户日志。

主机测试：`sh test-host.sh`；root Linux 临时目录内 `python tests/test_native_transaction.py`。见 `TEST-RESULTS.md`（最后一轮 Shell 复跑状态如实记录）。
