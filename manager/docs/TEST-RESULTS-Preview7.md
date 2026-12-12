# Preview7 主机测试结果

基线：用户确认 Preview6 实机验收通过。本版尚未在 Android 上构建或验证。

## Java 主机测试（最终源码）
`sh test-host.sh`：627/627 通过。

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

## Shell 事务测试
加入持久回滚记录后，dash 与 BusyBox 初轮完整执行各 32/32，通过 64/64。随后增加 Root 适配层在归档前要求回滚验证记录的门禁，并再次执行两套测试。最终复跑因工具时限终止，已输出的 PASS 记录如下；不将未完成项目计为通过。Android 环境、挂载、GSF、SELinux 标签及 sync 为主机模拟，真实文件替换只在临时目录进行。

最终复跑 dash：31/34；BusyBox：30/34。

### dash

```text
PASS dash no transaction apply rejected
PASS dash missing plan rejected
PASS dash unknown plan rejected
PASS dash wrong source prepare rejected
PASS dash prepare
PASS dash prepare repeat
PASS dash early rollback denied
PASS dash apply
PASS dash apply repeat
PASS dash verify
PASS dash rollback
PASS dash journal ROLLED_BACK
PASS dash new cycle before verification denied
PASS dash verify rollback
PASS dash journal ROLLBACK_VERIFIED
PASS dash journal ROLLBACK_VERIFIED
PASS dash journal ROLLED_BACK
PASS dash journal ROLLED_BACK
PASS dash unsafe receipt rejected
PASS dash journal ROLLED_BACK
PASS dash journal ROLLBACK_VERIFIED
PASS dash new cycle archives verified prior journal
PASS dash journal PREPARED
PASS dash legacy module enabled blocks
PASS dash recover mixed upgrade
PASS dash journal ROLLED_BACK
PASS dash verify recovered rollback
PASS dash prepare third cycle
PASS dash apply third cycle
PASS dash recover committed
PASS dash verify third cycle

```

### busy

```text
PASS busybox no transaction apply rejected
PASS busybox missing plan rejected
PASS busybox unknown plan rejected
PASS busybox wrong source prepare rejected
PASS busybox prepare
PASS busybox prepare repeat
PASS busybox early rollback denied
PASS busybox apply
PASS busybox apply repeat
PASS busybox verify
PASS busybox rollback
PASS busybox journal ROLLED_BACK
PASS busybox new cycle before verification denied
PASS busybox verify rollback
PASS busybox journal ROLLBACK_VERIFIED
PASS busybox journal ROLLBACK_VERIFIED
PASS busybox journal ROLLED_BACK
PASS busybox journal ROLLED_BACK
PASS busybox unsafe receipt rejected
PASS busybox journal ROLLED_BACK
PASS busybox journal ROLLBACK_VERIFIED
PASS busybox new cycle archives verified prior journal
PASS busybox journal PREPARED
PASS busybox legacy module enabled blocks
PASS busybox recover mixed upgrade
PASS busybox journal ROLLED_BACK
PASS busybox verify recovered rollback
PASS busybox prepare third cycle
PASS busybox apply third cycle
PASS busybox recover committed

```

## 未验证
Android SDK/Gradle 构建、签名、实际 UI、真实重启、应用回归、Android SELinux 和真实断电恢复尚未完成。未重新执行所有旧迁移、备份 Shell 专项；其脚本及两个 KSU 模块包保持不变。最终 Shell 完整复跑仍需补齐。验证记录只表示明确的后端验证成功，不代表自动确认实际重启、应用可用或 Google 认证。
