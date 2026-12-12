# Twoyi GApps v1.1 Beta3.4 Native Manager

Beta3.3 原生事务主流程实机通过后的产品化界面测试版。包名保持 `com.twoyigapps.probe`，versionCode 4，versionName `1.1-beta3.4`。

## 新功能
- 首页：手动刷新真实事务状态；可用时运行 Core 健康检查，显示 Core 版本、Root、完整性、GSF 状态及本会话备份状态。未检查或失败时不显示健康通过。Google 官方设备认证及应用实际可用性不在检查范围内。
- 管理：分区展示脚本备份及事务操作。依据锁内读取的固定持久状态联动按钮，操作前重新查询，底层仍执行独立校验；所有事务操作均需二次确认。
- 日志：最近一次脱敏结果，可复制、通过 Android 系统文件选择器导出 TXT。日志仅存于本次 Activity 会话，不保存原始输出，不上传，不做历史日志数据库。
- 设置：版本与兼容边界。仍无 WebView、无网络权限、无自动启动操作。首次请求 Root 需手动点击。
- 新增 `Journal.java` 和 `tools/journal.sh`，复用 35 个固定哈希及同一把锁。只查询状态；可能创建锁目录/锁文件，但不写 Core、事务状态或备份。查询失败则禁用事务操作。进入后台后状态失效，返回应用需重新刷新；写操作后刷新状态，健康检查结果可能需重新获取。

## 构建
使用成功构建 Beta3.3 的 Android Studio 环境，打开解压后包含 settings.gradle 的目录。AGP 8.7.3、Gradle 8.9、JDK 17、SDK Platform 35；`gradle :app:assembleDebug` 或 IDE Build APK(s)。输出 `app/build/outputs/apk/debug/app-debug.apk`。未附 Gradle Wrapper。当前容器没有 Android SDK/Gradle，未进行 Android 编译、签名或真实界面渲染验证。使用相同签名覆盖 Beta3.3，勿卸载两仪/Core/Beta2。

## 首轮实机验证
1. Core 与 Beta2 保持开启，Alpha3.1 保持关闭，Beta2 Commands 目录保持为空，不同时使用其他管理入口。
2. 安装并启动 APK，检查首页、管理、日志、设置能切换。尚未刷新时事务按钮应禁用。
3. 首页点击「刷新设备状态」。当前实机基线为 RC1 / ROLLED_BACK；若实际状态不同，以真实查询为准。预期 `JOURNAL STATE: ROLLED_BACK`、`NATIVE STATUS: PASS`、`GSF ID: UNCHANGED`。管理页仅开放准备升级、验证回滚及备份等对应入口，升级、回滚、中断恢复按钮应禁用。
4. 先仅检查界面，不执行新的升级。日志页复制或导出 TXT，确认只含预定义状态；若系统文件选择器不可用，记录缺陷。
5. 退出到桌面再回到应用，检查状态是否要求刷新。后续按既有五步事务流程实测，不为测试故意制造真实中断。
6. 可将 `Download/Twoyi-GApps-Beta2-rc1/script-backup.tar` 复制到两仪之外，再复制回来命名 `roundtrip.tar`，保留原文件。执行备份诊断，确认 `ROUNDTRIP: PASS`。此测试不是恢复账号/注册状态。

## 状态与安全边界
- NONE：准备升级；PREPARED：准备（幂等）/执行升级；DONE：验证升级；ROLLBACK_READY：验证升级/回滚；ROLLED_BACK：验证回滚/准备新事务；APPLYING、COMMITTED、ROLLING_BACK：仅中断恢复（须确认无旧进程）；UNKNOWN：仅 Root 探测与刷新。正常状态还可执行诊断；所有状态允许手动 Root 探测。UI 仅作提示及前置限制，后端持久状态机负责最终拒绝。事务操作不自动推进。
- 回滚后 ROLLED_BACK 状态本身不能区分是否已重启验证，因此确认弹窗要求人工完成此步骤；界面不声称自动证明重启。状态查询与操作分别持锁，后端再次检查。状态在其他管理器操作后可能变化，请刷新且不要并发操作。
- 实际事务仅涉及 RC1 与正式版的三个差异文件。不修改 Google 数据、账号、设备 ID 或挂载脚本。真实进程崩溃/断电、跨重装注册状态恢复未验证。保留全部历史记录，不自动清理。日志输出采用原有白名单过滤。

## 测试及可复现构建
`sh test-host.sh`；`python tests/test_journal.py`；`python tests/test_native_transaction.py`；`python tests/test_bridge.py`（后两项及 journal 测试只在一次性 root Linux 容器中运行，Android 接口采用模拟）。重新生成后端：`python tools/build_bridge.py fixtures/Beta2-Manager.zip fixtures/Beta3.0-WebUI-Lab.zip`。本轮保留 Beta3.3 原有 status/backup/transaction 脚本及 Manager/Probe Java 内容不变；新增状态查询。详见 TEST-RESULTS.md。保留 LiteGapps 上游版权声明。
