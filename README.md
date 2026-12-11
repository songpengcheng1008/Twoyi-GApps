# Twoyi GApps v1.0.1（非官方）

[English](README.en.md) | [版本记录](CHANGELOG.md)

适用于 iOS 版两仪 Android 13 ARM64 的 KernelSU GApps 兼容模块。基于已实机验证的 v1.0.1-RC1 冻结功能代码，保留四目录 Bind Mount、SELinux 配置及原有 Google 数据。

## 已有用户
- 已运行正常的 v1.0.1-RC1：无需升级，仅版本标识不同。
- v1.0 RC1 / v1.0：备份数据，在 Core 健康且启用、旧模块关闭时使用升级补丁。不得覆盖安装完整包。
- 在 KernelSU 安装升级工具，必要时重启，点击执行。出现 `UPGRADE PASS` 后完整重启两仪，再执行 Core。出现 `STOP` 请保留脱敏日志，不要强行卸载或修改。升级中断时保留 stage/upgrade101.* 备份，不要手动启用部分升级的 Core。
- 旧 LiteGapps 卸载脚本可能卸载 Google 应用；旧 cleanup 工具仅适用于 v1.0，不用于 v1.0.1。

## 本地构建
使用 Python 3.11+，从合法来源自行获取原始 `LiteGapps-core-arm64-13.0-20261204-official.zip`，构建器检查六个载荷的大小及 SHA256。

```sh
python core/build.py LiteGapps-core-arm64-13.0-20261204-official.zip
python build_upgrade.py
python test_state.py
```

完整安装包只用于全新两仪环境。不要在现有 Core 上覆盖安装；不依赖 OverlayFS / tmpfs，不要混用其他 GApps 或元模块。

## 改进
- 双入口启动确认（service、boot-completed），最多 24 次检查。
- 完整挂载但未确认时允许一次受保护重试；明确失败或重复中断仍阻断。
- 当前与上一次尝试日志分离；主模块内置已知阻断恢复（首次执行申请，第二次复核后重试）。
- GSF ID 本地只读查询及 SHA256 基线比对，不重写 ID、不自动注册、不伪造认证。官方注册网址：https://www.google.com/android/uncertified/ 。执行输出包含原始 ID，请勿公开未脱敏日志。

## 验收与限制
RC1 原地升级、重启、商店和已下载应用打开、原 GSF ID 保留已在一台设备实测通过。正式版仅修改版本标识、说明及相关校验哈希；重打包尚未独立实测。全新安装、连续冷启动、异常退出恢复、长期稳定性及 Play Integrity 尚待验证。GSF 注册不等于官方设备认证。

公开源码不含 Google APK、权限 XML、个人设备标识或运行日志。保留 LiteGapps 上游版权声明；Google 组件受各自许可约束，不得未经授权分发。
