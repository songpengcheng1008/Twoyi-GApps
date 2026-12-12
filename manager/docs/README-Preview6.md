# Twoyi GApps Manager 1.1.1-preview6

Preview6 第一轮：受信任升级包到实际事务的接入。Preview5 的正常包、损坏包、取消选择、设备健康及应用回归已由用户实机验收。本版使用正式 Backend v1.1.0 现有的受限事务引擎，增加类型化升级路线和来源匹配保护；不重新安装模块。仅支持已知 RC1 → v1.0.1 三文件差异路线，不是可替换任意文件或安装任意 ZIP 的引擎。

## 构建
SDK 35；minSdk 26；targetSdk 33；Java 17；Release；packageName `com.twoyigapps.probe`；versionCode 13；versionName `1.1.1-preview6`。沿用之前兼容签名覆盖安装。保留原 Core 与正式 Backend v1.1.0 两个 KSU 模块及历史备份。源码含已生成的 BackendScript.java。复现：`python tools/build_bridge.py fixtures/Beta2-Manager.zip fixtures/Beta3.0-WebUI-Lab.zip`。

## 实机验收（先充电、保留历史备份及旧 APK；不故意中断现有环境）
1. 覆盖安装 APK，打开首页刷新。Core 为 v1.0.1-RC1，正式后端 v1.1.0，健康通过、GSF ID 未变化。现有事务应为 NONE 或 ROLLED_BACK；若为中断或已准备状态，先按现有事务处理，不开新事务。
2. 未选择包时，“准备升级”应不可点击。选择 `fixtures/upgrade-v1-invalid.zip`，应拒绝；刷新后仍不可准备。选择正常包后再取消文件选择，先前的升级路线应失效。
3. 选择 `fixtures/upgrade-v1-rc1-to-final.zip`（原文件，不解压，不用 KernelSU 安装），离线校验通过并匹配可信路线。返回首页刷新，再进入管理。准备升级可用。若之前事务为 ROLLED_BACK，先确认之前的应用验证已完成；可先执行“验证回滚”后再刷新。
4. 点击“准备升级”，确认。期望详细诊断：`UPGRADE PLAN: CORE_RC1_TO_FINAL`、`UPGRADE SOURCE: MATCHED`、`NATIVE JOURNAL: PREPARED`、`NATIVE TRANSACTION: PASS`。原文件仍为 RC1，原备份保留。此时不要再次点击准备。
5. 点击“执行升级”（若状态待刷新，先刷新；PREPARED 时不执行完整健康检查是原有保护行为），期望 `NATIVE JOURNAL: DONE`、`NATIVE TRANSACTION: PASS`。完整重启两仪，确认 Play 商店与已安装应用运行正常，刷新，点击“验证升级”，期望 `ROLLBACK_READY`；首页 Core 为 v1.0.1、后端 v1.1.0、GSF ID 未变化。来源已是正式版时不得准备同一路线。
6. 点击“执行回滚”，期望 `ROLLED_BACK`。完整重启、检查商店及应用、刷新，再点击“验证回滚”。Core 回到 v1.0.1-RC1，GSF ID 未变化。回滚、恢复及已准备事务不需要重新选择升级包。
7. 可再次选择正常包、刷新并准备新事务，确认旧备份被保留。若只做本轮升级回滚闭环，无须再发起新事务。

任何失败或超时均保留模块、事务记录和备份，先刷新、核对状态；不要盲目重试。真实断电、强杀测试只在可恢复的独立测试环境开展。本版本未验证 Android APK 构建签名或实机事务。

## 边界
- ZIP 只在 APK 有界内存中离线验证，可信整包摘要匹配后取得固定路线；Root 端不读取外部 ZIP，也不执行其脚本，而是使用与该包逐字节一致且独立固定哈希的已安装后端候选文件。
- 新事务必须是正式后端、健康且来源版本匹配；Root 后端在共享锁下重新确认源文件，复用已有备份、原子文件替换、事务记录与恢复机制。旧事务仍可维护，不依赖本次文件选择。界面准备许可只在当前 Activity 内存有效；后端已准备事务独立持久化。
- 不支持任意外部包、签名信任链、完整 Android 数据备份、跨重装 Google 注册状态恢复；不主动修改 Google 数据、设备 ID 或启动挂载脚本。未证明真实断电恢复、实际 SELinux 保留和全新环境部署。旧事务显示“已回滚，需确认验证”的状态区分尚未重构。
- 上游 LiteGapps：wahyu6070；保留 LICENSE-LiteGapps。源码不附 Google APK、私钥或用户日志。

见 `docs/PREVIEW6-TRANSACTION.md` 和 `TEST-RESULTS.md`。测试：`sh test-host.sh`，root Linux 容器内 `python tests/test_native_transaction.py`（仅操作临时测试目录，Android 查询、同步及标签模拟）。
