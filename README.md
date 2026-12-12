# Twoyi GApps v1.1.1（非官方）

适用于两仪 Android 13 ARM64 的 GApps 核心模块和原生管理工具。上游 LiteGapps：wahyu6070，保留上游许可及署名。

| 组件 | 冻结版本 | 源码 |
|---|---|---|
| Core | v1.0.1 | [core/](core/) |
| Manager Backend | v1.1.0 | [backend/](backend/) |
| Native Manager | v1.1.1 | [manager/](manager/) |

- [英文说明](README.en.md)
- [部署说明](docs/release-v1.1.1/DEPLOYMENT.md)
- [构建说明](docs/release-v1.1.1/BUILD-AND-PUBLISH.md)
- [验证记录](docs/release-v1.1.1/TEST-RESULTS.md)
- [Core 本地构建](core/README.txt)
- [历史 Core 文档](docs/core-v1.0.1/)
- [正式交付文件（含 Manager APK）](dist/v1.1.1/)
- [APK 校验与发布状态](docs/releases/v1.1.1.md)
- [Releases](https://github.com/songpengcheng1008/Twoyi-GApps/releases)

当前健康环境仅覆盖安装同签名 Manager APK，不需要重刷两个 KSU 模块。Core 仅分发源码及本地构建工具；不要公开未经授权的 Google APK。仅支持内置可信升级路线。RC1 存量实机回归 15/15 由项目所有者确认；主机基线 1004/1004，Final Java 671/671。全新环境部署、真实中断恢复仍待专项验证；完整系统及 Google 注册状态跨重装恢复未实现。
