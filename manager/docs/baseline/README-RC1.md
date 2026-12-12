# Twoyi GApps v1.1 RC1 — Native Manager (unofficial)

候选发布版，基于已实机验证主要功能的 Beta3.5。APK 包名 `com.twoyigapps.probe` 不变，versionCode 6、versionName `1.1-rc1`。本轮冻结事务及挂载逻辑，仅更新版本标识和设置页部署说明。非官方两仪适配，保留 LiteGapps 上游版权。

## 交付结构

- Core：原 `v1.0.1-RC1` 或 `v1.0.1` KernelSU 模块（正常使用者保留原模块）。
- Backend：原 Beta2 Manager，35 个后端文件由原生 APK 校验；不改名、不重新安装、不删除已有事务记录。
- APK：RC1 Native Manager，原生 Android UI，无 WebView、无网络权限。

统一交付是文件级整合，不是单一 APK 或单一 KernelSU 模块。安装 ZIP 之前应解压外层交付包，绝不可直接将外层 ZIP 当作 KernelSU 模块刷入。Core 本地构建来源及步骤见交付包内 Core 源码文档。

## 已有环境
1. 确认 Core 和 Beta2 已启用；旧实验模块保持关闭（尤其 Alpha3.1）；不并行使用 KernelSU Action 和 APK 执行事务。
2. 保留所有历史备份、事务及已下载应用；无需覆盖安装 Core 或 Beta2。
3. 使用原签名覆盖安装 RC1 APK，不卸载旧 APK。保留原有日志数据；首次打开后手动刷新。
4. 确认健康检查及备份诊断通过，验证商店和已有应用；查看历史日志及导出 TXT。

## 构建 APK
沿用 Beta3.5 环境：AGP 8.7.3、Gradle 8.9、JDK 17、SDK Platform 35。打开含 `settings.gradle` 的目录，运行 `gradle :app:assembleDebug`，或使用原有构建服务。未附 Gradle Wrapper。输出 `app/build/outputs/apk/debug/app-debug.apk`。覆盖安装必须使用相同签名。构建环境不含 SDK/Gradle，当前未构建 APK。

## 新装与维护
详见统一交付包的 `DEPLOYMENT.md`；旧实验模块先禁用而不是删除，逐个检查并完整重启。只允许人工清理确认不再需要的实验模块；不删除 Core、Beta2、旧 LiteGapps 或任何事务归档。未完成新环境实测前，不宣称支持一键安装。

## 验收边界
原生事务仅支持两个已知 Core 版本之间的三个差异文件，不能用于通用 GApps 升级。隔离恢复并非实际断电恢复。Core 检测不等于官方认证或应用可用性；官方注册不保证服务可用。不修改设备标识、不迁移 Google 账号、数据库或注册状态。

主要功能实测证据来自 Beta3.5 与此前版本；RC1 新 APK、覆盖安装后日志持久化、实际 TXT 回读、外部 TAR 回传、新环境部署和真实中断恢复仍需独立验收。历史详细说明及记录见 README-Beta3.5.md 等文件。
