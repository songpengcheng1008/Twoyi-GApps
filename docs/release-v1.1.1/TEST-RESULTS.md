# v1.1.1 Final 验证记录

RC1 存量环境 15 项回归由用户确认全部通过。Final 只修改版本配置（16→17，1.1.1-rc1→1.1.1），本轮重新执行 Java 主机测试 671/671 PASS；Shell 322 项及 Core 11 项为 RC1 已通过的基线，未重复运行。最终 APK 构建、签名、冒烟及新环境部署、真实中断恢复未执行。用户已接受后两项延期验证。

## 本轮实际输出

```text
13/13 host checks PASS (Java runner and result parser only)
45/45 Manager host checks PASS
160/160 Journal/UI state host checks PASS
57/57 presentation/history host checks PASS
9/9 product presentation checks PASS
43/43 capability parser and history checks PASS
30/30 migration drill Java checks PASS
33/33 backend migration Java checks PASS
40/40 upgrade package checks PASS
26/26 upgrade plan checks PASS
171/171 guided workflow checks PASS
44/44 ScriptBackup checks PASS
```

---

以下为原 RC1 历史报告（当时的待办状态，不代表当前状态）：

# v1.1.1 RC1 冻结与主机联调结果

用户确认 Preview8 独立备份及应用回归全通过。本轮直接解压 Preview8 发布源码，业务文件不改，仅修改 `app/build.gradle` 的 versionCode 15→16、versionName `1.1.1-preview8`→`1.1.1-rc1`，更新发布文档。重新生成全部 Root bridge 和 BackupPins，除版本配置外，原有业务文件与 Preview8 逐字节一致。

## RC1 实际复跑

| 测试 | 结果 |
|---|---:|
| Java `sh test-host.sh` | 671/671 |
| Shell `test_bridge.py`（正式 Backend fixture） | 32/32 |
| Shell `test_journal.py`（正式 Backend fixture） | 32/32 |
| Shell `test_capability.py`（兼容及正式 Backend） | 84/84 |
| Shell `test_migration_drill.py` | 28/28 |
| Shell `test_backend_migration.py` | 52/52 |
| Shell `test_native_transaction.py` | 68/68 |
| Shell `test_independent_backup.py` | 26/26 |
| Manager Shell 小计（dash + BusyBox） | 322/322 |
| Core `test_state.py`（BusyBox） | 11/11 |
| 合计 | 1004/1004 |

所有以上测试进程成功退出。Shell 在 Linux 临时目录以模拟 Android 条件执行；迁移测试含宿主机 SIGKILL 模拟，不等于 Android 真实中断恢复。Java 不含 Android MainActivity/SAF 运行测试。RC1 实际 Android SDK 构建、签名和实机操作尚未执行。测试原始主机计数及场景见 docs/rc-host-logs/（仅合成 fixture 测试输出，不是设备日志）。

## 三组件静态一致性
- Preview8 源码 ZIP CRC 校验通过；重新生成桥接文件与已验收版本字节一致。
- Backend v1.1.0 候选 ZIP CRC 通过；与原 Beta2 ZIP 相同的 38 个成员中，仅 module.prop 不同，35 个受信任文件的生成校验成功；包含上游许可证。
- 正式 Core v1.0.1 安装档与源码 11 个脚本/元数据（含安装 hook）字节一致；6 个本地 Google 载荷大小及 SHA-256 均与 core/common.sh 固定清单匹配。正式 Core 10 个常驻文件与 Backend 候选 10/10 一致。
- 历史 RC1 完整安装档与 Backend RC1 候选 9/10 一致；prepare.sh 是已知允许的另一哈希。健康/备份兼容不等于精确升级源匹配；升级必须通过实际 Root 比对。当前不修改该门禁。
- 原生 APK 源码 Manifest 不声明网络权限，allowBackup=false；最终合并 Manifest、证书、APK 二进制需构建后验收。

## 发布限制
RC1 为候选，非 Final。当前设备已验收的 Preview8 不自动视为 RC1 通过。正式 Backend 新装、全新 Core 部署、真实 Android 中断恢复、连续冷启动等仍待独立实机验证。完整系统备份、跨重装注册恢复、任意包升级不是实现功能。未运行或未通过场景不得标记 PASS；不可在日用实例强制故障注入。
