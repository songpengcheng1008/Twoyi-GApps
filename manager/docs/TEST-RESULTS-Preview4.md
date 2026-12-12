# Preview4 主机测试结果

- Java 371/371：Probe 13、Manager 42、Journal/UI 状态 145、Presentation/History 57、ProductInfo 9、Capability 42、MigrationDrill 30、BackendMigration 33。未编译 Android MainActivity 或 APK。
- 首轮 Shell 42/42：dash 与 BusyBox 各 21 项。测试生成的真实迁移脚本，但在临时 Linux fixture 内执行；模拟 Android 探测、GSF、SELinux 标签与 sync。覆盖正常迁移/验证/回滚、重复操作拒绝、活动事务、锁冲突、标签缺失、损坏候选、损坏备份、提交前后异常及已正式命名无备份的情况。逐项检查 Core、历史归档、其他脚本及事务文件不变，检查目标字节、mode、UID、GID 与备份不覆盖。
- 追加 SIGKILL 场景的完整复跑超时：dash 下新增提交前/后 SIGKILL、两个后续验证、一次回滚均通过（5 项）；BusyBox 新增 SIGKILL 场景没有跑完，不计通过。测试代码包含未完成场景。测试 fixture 中的强制中止遗留目录由测试工具清理，不代表产品提供自动清理。非真实断电测试。
- Preview3 六个既有生成脚本与两个后端 fixture 字节一致。未运行 Android 实机迁移、实际标签变更、签名构建、完整备份事务联调或全新安装。
- Preview3 实机截图反馈：隔离迁移演练中文摘要通过；尚未收到详细原始脱敏状态行和本轮商店回归结果。
