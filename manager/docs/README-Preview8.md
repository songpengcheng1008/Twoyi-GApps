# Twoyi GApps Manager 1.1.1-preview8

Preview7 已由用户确认实机验收全部通过。本轮新增独立 Core 脚本备份管理，保留原 Core 与 Backend v1.1.0 模块、原事务逻辑、历史 TAR 备份及日志。无需重新安装 KSU 模块。

## 构建
SDK 35；minSdk 26；targetSdk 33；Java 17；Release；packageName `com.twoyigapps.probe`；versionCode 15；versionName `1.1.1-preview8`。使用原兼容签名覆盖安装。生成文件已包含；复现命令：

```sh
python tools/build_bridge.py fixtures/Beta2-Manager.zip fixtures/Beta3.0-WebUI-Lab.zip
python tools/build_backup_pins.py
sh test-host.sh
python tests/test_independent_backup.py  # root Linux; temporary fixture only
```

未在此环境编译或签名 APK（无 Android SDK/Gradle），需 Dot 构建。APK 无网络权限，allowBackup=false。

## 功能及边界
- 管理 → 独立备份管理 → 创建当前 Core 脚本备份：手动请求 Root，复用固定后端校验与共享事务锁；检查已知 Core、挂载及 GSF 基线，未完成事务拒绝；仅读取固定 10 文件，APK 再校验可信内容后保存。可重复创建，完全相同的归档去重、不覆盖。
- 本地备份列表：保存在 APK 私有 `files/script-backups-v1`，每次列举、打开或导出均重新验证。使用版本与完整归档 SHA-256 命名，列表显示版本及摘要前缀。损坏记录保留、不可选择。最多50条；不自动删除或覆盖；本版没有手动删除归档按钮。卸载或清除 APK 数据会丢失私有备份，需事先导出。
- 导出：通过 Android ACTION_CREATE_DOCUMENT 选择新文件，写入后通过系统内容 URI 复读、逐字节对比并重新检查可信内容；复读失败只显示未确认，保留本地归档。系统提供方的实际写入行为及 iOS 外部回传需实机验证。
- 导入：ACTION_OPEN_DOCUMENT；无需 Root；仅接收规范 TWY-BACKUP/1 文本归档，限制大小、成员及可信哈希，保存通过的归档至私有库。没有路径解压、脚本执行或写回 Core 的操作。未知格式、损坏、缺失、重复、额外成员及未完成读取均拒绝。
- 旧版 TAR 保留在原位置，继续通过“兼容备份与完整诊断”检查；新版独立导入不支持 TAR（未实现转换）。首页旧诊断状态明确标为兼容诊断，不误表示独立归档当前状态。
- 不包含 Google 账户、GSF ID、设备标识、Google APK、应用数据或事务状态；不是完整系统备份，不提供跨重装注册恢复或实机脚本恢复。现有版本维护路线仍为已验证的内置三文件差异方案；真实断电及全新部署仍需独立验证。
- 上游 LiteGapps：wahyu6070；保留 LICENSE-LiteGapps。源码包含测试用可信脚本，不包含 Google APK、私钥或设备日志。

## 实机验收
1. 原签名覆盖安装 Preview8，保留 Core RC1 和 Backend v1.1.0；刷新首页并确认健康、GSF ID 未变化、回滚验证已完成。
2. 在管理 → 独立备份管理，创建脚本备份，预期保存、复读校验成功，显示 RC1；再创建同一备份，预期显示已存在且不覆盖。
3. 查看本地列表，选择归档并独立校验；关闭重新打开 APK，重新查看列表，原归档仍在且校验通过。
4. 选择备份导出到 Download（选择新文件），确认“导出成功，目标文件已复读且字节一致”；取消下一次导出，不修改私有库。通过 iOS 文件复制导出文件到两仪外部再回传，选择回传文件导入，预期相同归档已存在（去重），不执行恢复。注意导出成功本身不是 iOS 回传证明。
5. 导入 `fixtures/backup-final.twybackup`（仅离线可信正式版脚本示例），预期保存另一版本；当前 Core 仍 RC1。导入 `fixtures/backup-invalid.twybackup`，预期拒绝；取消选择，原归档仍可读取。可选 `backup-rc1.twybackup` 是 RC1 候选脚本样例；若实机 prepare 文件为另一受信任变体，其整包摘要可能不同。
6. 完整重启两仪，确认商店与 Google 应用正常，刷新健康；备份列表及 Preview7 版本维护向导正常。不要为了本轮测试故意清空 APK 数据、断电或修改事务状态。可选在正常升级至 v1.0.1 后创建该实际版本的归档，并按向导回滚、重启验证。

本轮主机测试见 TEST-RESULTS.md；Android 实机结果不得从主机测试推定。
