# Twoyi GApps Manager v1.1.1（非官方）

本正式版基于用户确认实机回归通过的 RC1，仅调整 versionName 为 `1.1.1`、versionCode 为 17；业务代码及可信清单保持不变。用户决定正式定版，独立新环境部署和真实中断恢复留待后续专项验证。Final APK 尚待原兼容签名构建及实机冒烟。

## 构建与安装
- JDK 17、Gradle 8.9、AGP 8.7.3、compileSdk 35、minSdk 26、targetSdk 33；applicationId `com.twoyigapps.probe`。
- 沿用原构建签名，Release 构建 `gradle :app:assembleRelease`；若产生未签名 APK，用原兼容签名按既有流程签名。不要创建不同签名或卸载旧 APK 强行覆盖。不要上传密钥。
- 生成桥接和备份可信清单：

```sh
python tools/build_bridge.py fixtures/Beta2-Manager.zip fixtures/Beta3.0-WebUI-Lab.zip
python tools/build_backup_pins.py
sh test-host.sh
```

生成文件与 Preview8 一致，已包含在源码。`tests/test_*.py` 是 Linux 临时目录测试，部分要求 root；不在日用两仪上运行。

已有用户：保留启用 Core v1.0.1-RC1 或 v1.0.1 和 Backend v1.1.0；仅同签名覆盖安装 APK。不得重刷正常运行的 Core/Backend。先刷新设备状态，再进行管理操作；保留全部备份和事务记录。新环境按统一交付包 DEPLOYMENT.md 执行，独立验收，不清空当前使用实例。

## 功能与边界
- 原生管理界面（无 WebView、无网络权限），手动 Root 请求，Core 健康、GSF 本地哈希一致性检查、脱敏日志与历史记录。
- TWY-UPGRADE/1：仅接受内置受信任的 RC1→v1.0.1 三文件差异包，复用固定后端事务，不直接执行外部包。健康检查支持已知 RC1 prepare.sh 变体，但事务要求精确源文件匹配；不匹配时停止，勿手动替换。
- TWY-BACKUP/1：固定 10 文件的脚本及元数据归档，私有库最多 50 条，相同内容去重；系统文件选择器导入导出，导出复读校验；导入不请求 Root、不执行脚本、不写回 Core。卸载/清除 APK 数据会丢失私有备份，请先导出。旧 TAR 备份与兼容诊断保留，不能直接转换为新格式。
- Backend v1.1.0 正式安装件与旧 Beta2 除 module.prop 外逐字节一致；旧测试包和测试样例只供开发/验收，不是日常部署件。
- 不支持任意升级包、完整系统/Google 应用数据备份、跨重装注册状态恢复、自动认证或从外部归档直接恢复 Core。真实断电/进程中断及全新部署尚需独立实机验证。

上游 LiteGapps：wahyu6070，保留 LICENSE-LiteGapps。交付不含 Google APK、账户数据、设备 ID、设备日志或签名私钥。历史设计见 docs；RC 基线及 Final 复跑结果见 TEST-RESULTS.md。
