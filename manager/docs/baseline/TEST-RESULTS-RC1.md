# RC1 本地验证记录

2026-12-11；测试对象为本次 RC1 工程；Linux host，JDK 17，Dash、BusyBox。全部事务测试在临时目录使用实际事务脚本，Android 查询、挂载、SELinux 标签及磁盘同步等由模拟替代。没有访问或修改用户设备。

| 测试 | 结果 |
|---|---|
| ProbeTest | 13/13 PASS |
| ManagerTest | 42/42 PASS |
| JournalTest | 100/100 PASS |
| PresentationTest | 52/52 PASS |
| test_journal.py | 30/30 PASS |
| test_native_transaction.py | 38/38 PASS |
| test_bridge.py | 32/32 PASS |
| 合计 | 307/307 PASS |

首轮限时的事务/桥接测试未跑完，后续完整重跑均退出 0，不重复计数。与 Beta3.5 源档逐文件比较，已有文件仅 README.md、app/build.gradle、MainActivity.java 不同；后端、Shell 工具、测试和 fixture 字节一致。新增 RC1 维护说明及保留历史文档。不修改 root 命令或原生事务状态机。

未验证 Android 编译、签名、安装、实际 Android Activity 或 SharedPreferences/SAF、真实中断或断电、完整新装、Google 官方设备认证。测试结果不代表这些项目通过。当前环境没有 Gradle 或 Android SDK。
