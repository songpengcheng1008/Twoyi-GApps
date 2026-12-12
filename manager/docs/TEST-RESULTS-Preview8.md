# Preview8 主机测试结果

基线：Preview7 用户确认实机验收通过。Preview8 尚未 Android 编译或实机验收。

## Java 主机测试
`sh test-host.sh`：671/671 通过。

| 测试集 | 通过/总数 |
|---|---:|
| Probe | 13/13 |
| Manager | 45/45 |
| Journal/UI state | 160/160 |
| Presentation/history | 57/57 |
| ProductInfo | 9/9 |
| Capability | 43/43 |
| MigrationDrill | 30/30 |
| BackendMigration | 33/33 |
| UpgradePackage | 40/40 |
| UpgradePlan | 26/26 |
| VersionGuide | 171/171 |
| ScriptBackup | 44/44 |

新增覆盖：RC1/final 识别、整包摘要、不可变字节、超限、格式/版本、成员路径/重复/缺失、内容篡改、Base64 非规范、额外成员、截断、Root 返回异常、私有库创建/去重/重新打开/损坏保留/符号链接拒绝。测试未运行 Android MainActivity 或 SAF。

## Shell 新增独立备份
`python tests/test_independent_backup.py`：dash 13/13、BusyBox 13/13，共26/26通过。真实生成的 shell bridge 在 Linux 临时文件夹执行，Android 设备/挂载/GSF 检查使用模拟函数；核心文件、状态及共享目录无修改（管理锁文件除外）。

两套均通过：RC1 精确字节、重复读取、回滚后备份、未完成事务拒绝、GSF 不匹配拒绝、挂载检查失败拒绝、编码失败拒绝、非可信脚本拒绝、可写脚本拒绝、符号链接拒绝、锁冲突拒绝、final 精确字节、后端篡改拒绝。

原 status、backup、transaction、journal、capability、migration-drill、migration-live 生成 shell 与 Preview7 压缩包中的文件逐字节一致。未重新完成 Preview7 的完整 Shell 事务回归；其报告保留在 docs/TEST-RESULTS-Preview7.md。原始 Java 回归已包含在 671 项中。

未验证：Android SDK 编译、签名、实际 Root 命令传输、SAF 写入和复读、Android 私有文件 NIO 行为、实机 SELinux、iOS 外部回传、真实断电和全新部署。无完整系统备份或注册恢复功能。
