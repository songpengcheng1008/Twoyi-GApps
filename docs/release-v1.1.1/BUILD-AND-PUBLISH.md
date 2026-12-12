# Final APK 构建与发布说明（交给 Dot）

使用 Twoyi-GApps-v1.1.1-Manager-source.zip，JDK 17 / Gradle 8.9 / AGP 8.7.3 / compileSdk 35 / minSdk 26 / targetSdk 33。applicationId `com.twoyigapps.probe`，versionName `1.1.1`，versionCode `17`。Release 构建，必须沿用已安装 RC1 的兼容签名。

```sh
gradle :app:assembleRelease
apksigner verify --print-certs <previous-signed-apk>
apksigner verify --print-certs <final-signed-apk>
aapt dump badging <final-signed-apk>
```

输出 `Twoyi-GApps-v1.1.1-Native-Manager.apk` 及 SHA-256。检查证书 SHA-256 一致、包名和版本正确、非 debuggable、无网络权限、allowBackup=false。不上传密钥，不生成不同签名代替原签名，不通过卸载实现覆盖。覆盖安装后刷新 Root/Core/Backend/GSF 状态，确认历史备份、日志、商店及应用正常。Final APK 尚未构建，不能将源码包称为 APK。

公开发布不包含 Google APK、个人日志、原始 GSF ID、账户数据、签名私钥。Core 提供源码及本地构建说明；完整本地 Core 安装件不上传。用户同意将全新部署和真实中断恢复放到发布后验证，必须如实标注，不承诺任意版本升级或完整系统恢复。
