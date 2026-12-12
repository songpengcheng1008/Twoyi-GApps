# Preview6 主机测试结果

基线：用户确认 Preview5 实机验收通过；Preview6 尚无 Android 实机证据。

## Java 主机测试
`sh test-host.sh` 执行成功：438/438。

| 测试集 | 通过/总数 |
|---|---:|
| Probe | 13/13 |
| Manager | 44/44 |
| Journal/UI state | 145/145 |
| Presentation/history | 57/57 |
| ProductInfo | 9/9 |
| Capability | 42/42 |
| MigrationDrill | 30/30 |
| BackendMigration | 33/33 |
| UpgradePackage | 40/40 |
| UpgradePlan | 25/25 |

## Shell 事务测试
`python tests/test_native_transaction.py` 首轮 dash 22/22 检查全部通过；BusyBox 首轮受执行时限中断，随后 `TX_SHELL=busybox python tests/test_native_transaction.py` 单独完整复跑 22/22 通过。两种 Shell 共 44/44 不重复检查通过。实际运行的是生成的 Root 桥接和正式后端原事务脚本，目录重定向至 Linux 临时测试目录。设备查询、挂载检测、GSF 读取、SELinux 标签及 sync 模拟，不触及真实 Android 或用户数据。

新增拒绝场景：无路线、未知路线、错误来源 prepare.sh；断言拒绝后不创建事务。复跑准备、提交、验证、回滚、重复准备、旧事务保留、模拟中断恢复、损坏备份和后端篡改拒绝等。构建生成器核对整包 SHA-256、清单、旧/新文件摘要、候选内容逐字节及差异集合一致性。

## 未验证
Android SDK/Gradle 构建和签名未执行；未实测 Preview6 Android UI、实际文件替换、重启、应用功能、SELinux 标签或真实中断/断电恢复。既有迁移和备份 Shell 专项未全部复跑，相关脚本内容不变。不是任意 ZIP 或任意版本升级的验收。
