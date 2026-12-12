# v1.1.0 发布操作清单（待签名构建）

目标仓库： https://github.com/songpengcheng1008/Twoyi-GApps 。本清单不执行发布。

1. 使用原 RC1 构建环境解压 Manager 源码工程，JDK 17 / Gradle 8.9 / AGP 8.7.3 / SDK 35。沿用 RC1 的任务和签名。若是 debug 工作流，则 `gradle :app:assembleDebug`；不要新建不同签名的 keystore。将产物命名为 `Twoyi-GApps-v1.1.0-Native-Manager.apk`。
2. 用 Android build-tools 的 `apksigner verify --print-certs <apk>` 校验原 RC1 与新 APK 签名证书 SHA-256 摘要一致。用 `aapt dump badging <apk>` 核对 package `com.twoyigapps.probe`、versionCode 7、versionName 1.1.0。任何差异都停止发布和覆盖安装。
3. 同签名覆盖安装，不卸载旧 APK。完成 TEST-RESULTS.md 的发布门槛。不要在日用实例上执行真实中断试验。不得宣称未验证能力已支持。
4. 在已有 GitHub 仓库新建发布分支，保留旧版本及上游许可。将解压的 Manager 工程及合法的 Core、Beta2 源码纳入版本目录；保留原仓库其他内容。不上传 Google APK、签名私钥、设备日志、原始 GSF ID、账号资料、测试截图。更新中英文根 README（注意保留旧版本入口）。人工审阅 diff 后合并。
5. 更新 RELEASE-NOTES.md 与验收记录，将实际 APK 加入 Release 附件。生成附件 SHA256SUMS（包含 APK、源码 ZIP、统一交付 ZIP；不要对清单自身求哈希）。核对每个附件，不将统一交付 ZIP 当作 KernelSU 模块刷入。
6. 在最终提交上创建 `v1.1.0` Tag，并创建 GitHub Release 草稿，上传 APK、源码包、统一交付包、SHA256SUMS 与发布说明；确认标签未被占用、附件完整和验收结果准确后发布。不覆盖既有 tag/release。

## 当前状态
源码冻结及发布材料已准备；正式 APK、提交、Tag、Release 尚未完成。无须重装 Core 或 Beta2。
