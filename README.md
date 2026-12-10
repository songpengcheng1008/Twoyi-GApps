# Twoyi GApps

[English](README.en.md) · [发布与维护指南](发布与维护指南.md) · [变更记录](CHANGELOG.md)

Twoyi GApps 是适用于 iOS 版两仪的非官方 Google Play 兼容模块。模块在 Android 13 内复制并合并必要目录，由 KernelSU 启动脚本执行 Bind Mount，保留 SELinux enforcing 和原始系统分区内容。

## 兼容性与验证状态

| 项目 | 环境或结果 |
| --- | --- |
| 两仪 Android 环境 | `twoyi_arm64`，Android 13 / SDK 33，`arm64-v8a` |
| RC1 实测基线 | 定制 KernelSU 3.3.1（32680-5），内核 5.10.0-neo |
| RC1 已验证 | Google Play 登录、联网、应用下载、安装和启动，以及一次持久化启动 |
| v1.0 待实机验证 | 全新安装、旧模块清理工具、连续冷启动和长期稳定性。Play Integrity 及认证状态也未验证 |

## 在本地构建安装包

准备 Python 3.11 或更高版本，以及自行合法取得的原始 `LiteGapps-core-arm64-13.0-20261204-official.zip`。在仓库根目录执行：

```sh
python3 core/build.py /path/to/LiteGapps-core-arm64-13.0-20261204-official.zip -o Twoyi-GApps-Android13-arm64-v1.0.zip
```

构建器校验三个 APK 和三份权限 XML 的 SHA-256 与大小。GitHub Release 提供源码，安装 ZIP 由使用者在本地生成。

## 安装和检查

1. 备份两仪数据，在符合上表条件的环境中通过 KernelSU 安装本地生成的 ZIP。
2. 确认出现 `PREPARE PASS: guarded automatic mount enabled for next boot.`，然后彻底退出并重新打开两仪。
3. 在 KernelSU 中运行模块的执行（Action），检查 `PERSISTENT BOOT PASS; next boot enabled.`，并验证 Google Play 登录、下载和应用启动。

已有 RC1 用户可继续使用 RC1。模块 ID 为 `twoyi_gapps_core`，安装脚本会拒绝同 ID 覆盖。安装前检查、旧模块清理和故障恢复步骤见[发布与维护指南](发布与维护指南.md)。

## 仓库结构与版权

- [core/](core/) 包含 KernelSU 挂载模块及 Python 构建器。
- [cleanup/](cleanup/) 包含针对指定旧版 LiteGapps 的手动清理保护工具。
- [LiteGapps 上游许可声明](core/LICENSE-LiteGapps) 原样保留。Google APK 归其权利人所有，仓库和 Release 源码包均不包含 Google APK 或权限 XML。本项目由社区适配，与两仪、Google 和 LiteGapps 官方无隶属关系。

提交 Issue 时，请先移除日志中的账号、设备唯一标识和其他敏感信息。
