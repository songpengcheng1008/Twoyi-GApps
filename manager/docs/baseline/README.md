# Twoyi GApps v1.1.0 — 原生管理中心（非官方）

基于 2026-12-11 实机验证的 RC1 冻结功能基线。正式版源码，签名 APK 尚待原构建环境生成、验收和发布。适用于 iOS 两仪内 Android 13 ARM64（twoyi_arm64）；不保证其他环境可用。非两仪或 Google 官方产品。

## 功能
- 原生 Android 界面：Root 与 Google 组件、Core 完整性、GSF ID 一致性检查；无 WebView、无网络权限。
- 模块脚本备份、导出、独立导入校验；保留历史归档，不备份 Google 账号、数据库或设备 ID。
- 仅支持 Core v1.0.1-RC1 与 v1.0.1 间三个差异文件的事务升级、回滚与状态联动；不是通用 GApps 升级工具。
- 最近 20 条本地脱敏日志，可复制、导出；Google 官方注册辅助，不修改标识、不自动提交注册。

## 安装与构建
保留 Core v1.0.1-RC1 / v1.0.1 和原 Beta2 Manager 后端（APK 校验其中 35 个文件）。已有用户仅以相同证书覆盖安装 APK，不卸载旧 APK、不重刷 Core 或 Beta2。旧实验模块先保持关闭，尤其 Alpha3.1；不同时执行其他管理工具，不删除备份。全新部署尚需独立实测，见 DEPLOYMENT.md。

Android 工程：applicationId `com.twoyigapps.probe`、versionCode 7、versionName `1.1.0`；AGP 8.7.3、Gradle 8.9、JDK 17、SDK Platform 35。使用与 RC1 相同的构建和签名配置。未附 Gradle Wrapper。原构建为 debug 时可使用 `gradle :app:assembleDebug`（必须使用原 debug keystore）；如使用正式签名则沿用原签名构建任务。不要将私钥打包或提交。不能确认签名一致时停止，不要卸载旧 APK 来安装。

## 验收和限制
RC1 实机已确认健康检查、备份诊断、历史日志跨版本保留、Play 商店与 Gemini 首页启动。v1.1.0 APK 尚未编译或实测。日志实际粘贴、TXT 文件回读、当前 Beta2 的 iOS 备份回传、完整新装及真实事务中断恢复未完成。隔离演练不代表真实中断恢复；不恢复跨重装 Google 注册状态，不保证 Play Protect 认证、Play Integrity 或所有应用正常运行。

上游 LiteGapps：wahyu6070，保留 LICENSE-LiteGapps 及原始通知。源码包不包含 Google APK；用户自行取得合法载荷并遵守对应许可。历史说明保留在 README-Beta3.*.md 和 README-RC1.md 中。
