# Twoyi GApps v1.1.0 — Release notes / 发布说明

> 发布草稿：等待沿用 RC1 签名构建 APK 并完成正式版验收。本文不是已发布声明。

## 更新内容
- 原生 GApps 管理中心，支持 Core 健康检查、组件完整性及 GSF ID 一致性检查。
- 脚本备份、导出、独立导入校验；限定 Core v1.0.1-RC1 ↔ v1.0.1 的三个差异文件升级和回滚。
- 状态联动、最近 20 条脱敏历史日志、复制/导出及官方注册辅助。
- 基于 RC1 冻结，正式版仅调整 Manager 版本号与两个显示标识，保留原 Core 和 Beta2 后端。

## 安装
已有用户使用原签名覆盖安装 Manager APK，保留 Core、Beta2 和全部历史备份。不卸载旧 APK 或重刷正常模块。全新环境须自行合法构建 Core，参见部署指南；完整新装尚未独立验证。

## 测试与限制
RC1 的本地回归记录为 307/307，实机确认 Core 健康、脚本备份诊断、日志跨版本保留（3→5→7 条）、Play 商店和 Gemini 首页打开。正式版 APK 的签名、安装及回归结果须在实际构建后更新。TXT 回读、实际粘贴、Beta2 iOS 回传、独立新装、真实中断恢复尚未验证；不支持跨重装 Google 注册状态恢复，不保证设备认证或所有应用可用。仅备份脚本。

## English summary
Native manager with Core health checks, script-only backups, isolated import validation, limited transactional metadata upgrade/rollback, state-aware controls, redacted log history and an official registration link. Final source differs from RC1 only in Manager version metadata/UI labels and documentation. Keep Core and Beta2 unchanged. Install with the previous signing certificate. Clean installation, real interruption recovery, TXT read-back and current Beta2 iOS archive round-trip are unverified. Registration-state migration and device certification are not supported or guaranteed. Google APKs are not distributed.

Upstream: LiteGapps (wahyu6070); see included license.
