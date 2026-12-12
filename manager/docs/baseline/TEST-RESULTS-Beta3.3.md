# Beta3.3 本轮测试记录

实际执行（当前容器）：
- `sh test-host.sh`：Probe 13/13、Manager 42/42（原 16 项 + 新增 26 项）。
- `python tests/test_native_transaction.py`：Dash 19/19，BusyBox 19/19，合计 38/38。覆盖无事务升级拒绝、准备及重复准备、错误顺序、升级及重复升级、验证、回滚、重新发起事务保留旧记录、旧模块开启时拒绝、混合版本恢复、已提交恢复、损坏历史拒绝、后端篡改拒绝。
- `dash -n` 和 `busybox sh -n`：status、backup、transaction 三个脚本全部通过。
- 合计 93 项 Java/Shell 检查通过（不含语法检查）。

限制：Shell 测试使用实际 Beta2 事务库与临时文件，Android 查询、SELinux 标签和 sync 为模拟；中断通过修改夹具状态模拟，并非真实杀进程或断电。未运行 Android APK 构建和原生界面测试；未在两仪实测新事务入口。原 Beta3.2 完整备份桥接测试本轮未重新全部执行。未提交 GitHub。
