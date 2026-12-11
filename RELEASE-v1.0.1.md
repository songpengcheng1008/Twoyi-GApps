## Twoyi GApps v1.0.1

基于实机验证通过的 v1.0.1-RC1 定版，冻结核心功能代码。修复启动确认中断引起的长期挂载阻断，增加有限重试、手动恢复及 GSF ID 只读查询和变化检测。已有健康 v1.0.1-RC1 用户无需升级。v1.0 / v1.0 RC1 用户可使用独立升级工具。

本次实测：原地升级、重启、商店及应用启动、原 GSF ID 保留。全新安装、多次冷启动、异常退出恢复和长期稳定性仍待验证。未认证状态不等于服务不可用。

公开发布仅源码及不含 Google APK 的升级工具；完整安装包由用户自行本地构建。保留上游版权声明。

## English

Frozen v1.0.1 release based on device-tested RC1: bounded boot confirmation, guarded retry, manual recovery, read-only GSF ID lookup and local hash comparison. Healthy v1.0.1-RC1 installations need no update. In-place upgrade from healthy v1.0/RC1 only; fresh installs must be built locally. RC1 upgrade, reboot, Store/app launch and ID retention passed on one device; fresh installation, repeated cold starts, interrupted boot recovery and long-term stability remain unverified. No Google APKs or device logs are distributed.
