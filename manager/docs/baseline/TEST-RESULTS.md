# v1.1.0 源码冻结和验收记录 / Freeze & validation

日期：2026-12-11。对象：从 RC1 原始 ZIP 精确复核后复制的 Manager 源码。本次仅更新 versionCode、versionName 和两处 UI 版本显示，增加或更新文档；其他既有文件保持字节级一致。Core 与 Beta2 安装包按原样保留。

| 检查项 | 本次结果 |
|---|---|
| ProbeTest | 13/13 PASS |
| ManagerTest | 42/42 PASS |
| JournalTest | 100/100 PASS |
| PresentationTest | 52/52 PASS |
| test_journal.py | 30/30 PASS |
| 本次实际执行 | 237/237 PASS |
| test_native_transaction.py | RC1 38/38 PASS；文件与 RC1 一致，本次未重跑 |
| test_bridge.py | RC1 32/32 PASS；文件与 RC1 一致，本次未重跑 |
| RC1 历史完整本地回归 | 307/307 PASS（不是本次重跑数量） |

本轮 Linux 主机使用 OpenJDK 21（javac --release 17）、Dash、BusyBox。主机测试不等同 Android 编译和实际设备测试。RC1 历史报告保存在 TEST-RESULTS-RC1.md；历史报告所写环境为当时报告记录，不作为本轮环境依据。当前环境缺少 Gradle、Android SDK 和原签名配置，未构建 APK。

## RC1 实机证据（用户截图，2026-12-11）
- 覆盖安装 RC1，首页显示 1.1-rc1；Root、环境、Beta2 哈希、Manager 锁、挂载命名空间、Core 及 payload 哈希 PASS；GSF ID UNCHANGED。
- 脚本备份诊断 NATIVE BACKUP DIAGNOSE: PASS，已有归档和导出回读校验通过且未覆盖，隔离导入及七个模拟演练通过。ROUNDTRIP: NOT TESTED。
- 历史日志由 Beta3.5 的 3 条增长为 RC1 的 5 条、7 条，升级前记录保留。
- 复制日志提示成功，系统保存选择器正常打开；未见实际粘贴及 TXT 回读证据。
- Google Play 商店和 Gemini 已登录首页可打开；未验证 Gemini 实际请求、全部应用和官方认证。
- 最终 v1.1.0 APK 尚未生成；全新两仪部署、当前 Beta2 的 iOS TAR 回传及真实中断恢复待独立验证。跨重装 Google 注册状态恢复尚未实现。

## 发布门槛
原签名 APK 构建并校验证书、包名与版本；实机覆盖升级、Core 健康、备份、日志复制粘贴与保存回读、历史重开和商店/已安装应用检查。保留未验证项为明确限制。不得把 RC1 或主机回归写成 v1.1.0 APK 验收通过。
