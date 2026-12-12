# Twoyi GApps Manager 1.1.1-preview4

产品化第四阶段候选：受限的后端命名原地迁移。保留原 Core、管理后端模块 ID、脚本、Google 数据、已有事务与历史归档。本版本不是正式发布版；未执行 Android 实机迁移。

## 构建
SDK 35，Release，packageName `com.twoyigapps.probe`，versionCode 11，versionName `1.1.1-preview4`。沿用原兼容签名。覆盖安装 APK，不重装或卸载 KernelSU 模块。

## 实机验收顺序
1. 保留两仪外部脚本备份与旧安装包；如事务显示已回滚，先确认重启及商店/应用验证，执行验证回滚。保持其他管理工具关闭。
2. 首页刷新，确认 Core 检查通过、后端为旧版兼容后端、GSF ID 未变化；管理页执行后端迁移安全演练，再刷新首页。
3. 管理页点击“迁移管理后端”，阅读确认。预期 `MIGRATION RESULT: FORMAL`、`MIGRATION BACKUP: VERIFIED`、`MIGRATION LIVE: PASS`。如失败或超时，不盲目重复操作。先核实当前状态及备份，保留所有文件。
4. 完整重启两仪（不是只关闭 APK）。打开 Google Play 及已安装应用；KernelSU 应显示 `Twoyi GApps Manager Backend (unofficial)` v1.1.0。首页刷新确认 Core 版本及 GSF 状态未变化。管理页执行“验证后端迁移状态”，展开脱敏详细诊断。验证操作不会证明已实际重启，需要人工确认。
5. 先回传迁移后验证结果，再安排回滚测试；不必立即回滚。回滚只允许存在本工具已校验的原始元数据备份的环境，不能回滚独立全新安装的正式后端。回滚后同样重启、确认应用并验证。

## 设计边界
- 仅允许已固定哈希的旧版/正式版后端，复用既有 35 文件校验、共享管理锁、Core 健康检查；无活动 Core 事务或已回滚才能运行。
- 以同文件系统原子 rename 发布经校验的私有原始元数据备份，再原子替换 module.prop。保存原 mode、UID、GID、SELinux 标签。私有备份位于后端 `.backend-migration-v1/original.prop`；不覆盖，不自动删除。
- 持久状态由备份和当前 module.prop 的可信字节共同确定，不依赖 UI 历史记录。若写入结果未确认，先刷新再执行验证；未知或损坏备份、元数据、权限、标签均拒绝写入。强制终止可能遗留私有临时目录；不要擅自清理。
- 无任意升级包、完整系统备份或跨重装注册恢复；不更改 Google ID、Google APK、挂载脚本或 Core。真实断电耐久性、Android SELinux 及重启后 KSU 展示需实测。完整备份联调和全新部署仍未完成。
- 上游 LiteGapps：wahyu6070（保留 LICENSE-LiteGapps）。不含 Google APK、签名私钥。

## 测试
`sh test-host.sh`；独立 Linux root 环境 `python tests/test_backend_migration.py`。见 TEST-RESULTS.md。
