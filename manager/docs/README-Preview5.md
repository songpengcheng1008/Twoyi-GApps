# Twoyi GApps Manager 1.1.1-preview5

产品化第五阶段候选：离线差异升级包协议 TWY-UPGRADE/1 与可信内容校验。此前 Preview4 后端迁移、回滚和再次迁移已由用户反馈实机通过；本阶段不改变后端、Core 或 Google 数据，不安装外部升级包。

## 构建
SDK 35，Release，packageName `com.twoyigapps.probe`，versionCode 12，versionName `1.1.1-preview5`。沿用原兼容签名。覆盖安装 APK，不重装或卸载 KernelSU 模块。保留历史备份。源码包含已生成的 BackendScript.java；无需重生成。若需复现桥接脚本：`python tools/build_bridge.py fixtures/Beta2-Manager.zip fixtures/Beta3.0-WebUI-Lab.zip`。

## 实机验收
1. 将 fixtures/upgrade-v1-rc1-to-final.zip 和 fixtures/upgrade-v1-invalid.zip 原样复制到两仪 Download；不要解压、不要通过 KernelSU 安装。
2. 覆盖安装 Preview5 APK。在“管理 → 升级包校验 → 选择升级包并校验”选择正常包；应显示“升级包离线校验通过”、协议 TWY-UPGRADE/1、Core、来源 v1.0.1-RC1、目标 v1.0.1、差异文件 3、可信整包 SHA-256 匹配。
3. 选择损坏包；应拒绝并提示差异文件缺失、大小或哈希不匹配。再次选择正常包，应通过。取消选择不应触发校验或管理操作。
4. 本功能不请求 Root，不安装、解压到磁盘或执行包内脚本，不校验当前设备版本是否适用。校验后界面状态要求刷新属预期。
5. 首页刷新，核实 Core 健康、GSF ID 未变化、管理后端 v1.1.0；打开商店和已安装应用。保留两个既有 KSU 模块。

## 范围与限制
- 本阶段协议解析器只支持 Core 已知差异文件，内置可信整包 SHA-256 仅放行一个 RC1 → v1.0.1 样例。不是任意版本或任意第三方包的授权机制，也不是数字签名分发机制。
- 归档与条目设上限；拒绝未知路径、重复条目、非法清单、内容损坏及非固定哈希归档。不会从归档提取可执行文件到磁盘。读取使用系统文件选择器的内容流，Android 文件提供器阻塞/取消行为仍需实测。
- 真实升级、源文件实时匹配、事务提交与回滚不属于新协议校验入口；原有受限维护功能保持不变。完整系统备份、跨重装 Google 注册恢复、真实断电恢复、全新部署仍未完成独立验证。
- 上游 LiteGapps：wahyu6070（保留 LICENSE-LiteGapps）。不含 Google APK 或签名私钥。

## 主机测试
`python tools/build_upgrade_fixture.py` 可复现固定样例；`sh test-host.sh` 运行 Java 主机测试。详见 TEST-RESULTS.md 和 docs/UPGRADE-PROTOCOL.md。Android APK 编译签名及实机 UI 验收尚未执行。
