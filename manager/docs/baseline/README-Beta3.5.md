# Twoyi GApps v1.1 Beta3.5 Native Manager

基于 Beta3.4 原生 APK 增量开发。包名 `com.twoyigapps.probe` 不变，versionCode 5，versionName `1.1-beta3.5`。Core、Beta2 Manager、事务脚本和原有 Java 后端不变。非官方两仪适配，保留 LiteGapps 上游版权。

## 本轮变化
- 首页逐项显示状态，保留本次 Activity 内上次检查结果及时间；过期结果明确标为“上次”。回到前台仍须手动刷新，不能以缓存解锁事务。执行中离开前台再返回也不会自动解锁。
- 选中导航、主按钮与禁用样式优化；事务分步指引，执行中使用不确定进度条（不虚构百分比）。后端权限、锁、状态机及二次确认保持不变。
- 日志中心保存最近20条已脱敏结果，包含时间、操作和结果。仅存 APK 私有 SharedPreferences（不是加密保险库）；单条最多16000 UTF-8 字节。可查看、复制、导出所选记录或清空历史。日志仅作展示，绝不用于状态授权。不记录原始 Shell 输出、不增加网络权限。清空日志不删除模块归档、事务记录或导出的文件。
- 设置页提供 Google 官方注册网址复制入口；不展示原始 ID，不代提交，不改写标识。注册不等于 Play Protect 设备认证。无跨重装注册状态恢复。
- 诊断失败时展示常见中文排查建议，未知错误仍以脱敏日志为准。

## 构建
沿用 Beta3.4 环境：AGP 8.7.3、Gradle 8.9、JDK 17、SDK Platform 35。打开含 settings.gradle 的目录，运行 `gradle :app:assembleDebug` 或 IDE Build APK(s)。未附 Gradle Wrapper。使用原签名覆盖安装，不卸载现有 Core/Beta2。输出 `app/build/outputs/apk/debug/app-debug.apk`。当前源码生成环境没有 Android SDK/Gradle，未构建或签名 APK。

## 实机验收（先不执行新事务）
1. 保留并启用 Core、Beta2；Alpha3.1 保持关闭，不并行操作其他管理工具。打开 APK，确认首页及四页导航正常。
2. 手动刷新设备状态；确认 RC1、GSF 未变、组件通过、ROLLED_BACK（以实机为准）。管理页仅允许对应状态操作；状态未知或过期时事务禁用。
3. 运行健康检查、备份诊断；确认日志历史增加。切换历史记录，核对时间、操作和内容；退出再打开 APK，历史应仍存在，但不应自动解锁事务。
4. 导出一条历史日志，点击保存并重新打开 TXT；核对与所选记录一致。复制后粘贴到本地文本编辑器核对。文件选择器返回后状态待刷新是预期；首页应保留带“上次”的结果（同一 Activity 未被回收时）。再手动刷新确认恢复。
5. 设置页检查官方注册网址复制结果。清空本地日志，确认重新打开无历史；模块归档不受影响。此操作可选。
6. 外部回传独立测试：复制 Download/Twoyi-GApps-Beta2-rc1/script-backup.tar 到两仪之外，再复制回来命名 roundtrip.tar，保留原文件。备份诊断确认 ROUNDTRIP: PASS。仅验证脚本归档，不是恢复 Google 数据。

## 边界与未验证
事务仅针对 RC1 与 v1.0.1 的三个差异文件，不修改 Google 数据、APK 或挂载脚本；实际功能仍需人工打开商店及应用确认。真实中断/断电恢复、首次归档创建、外部回传、跨重装注册状态恢复仍有未验收项。Android UI、SharedPreferences 真机持久化、文件选择器和 APK 构建尚待验证。若 Android 销毁 Activity 导致导出会话丢失，应重新选日志导出。Beta3.4 完整说明保留于 README-Beta3.4.md。
