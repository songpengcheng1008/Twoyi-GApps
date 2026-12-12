# Preview6：包驱动的受限事务接入

## 设计决策
沿用 Preview5 TWY-UPGRADE/1 及已实机验证的后端事务，而不是增加一套并行 Root 写入实现。UpgradePlan 为固定路线注册表，目前唯一成员 CORE_RC1_TO_FINAL。UpgradePackage 在完成完整归档校验之后才产生路线，不能仅凭 PASS 状态构造。UI 选择新包时立即清空之前的许可；取消、读取失败、校验拒绝均不保留许可。许可不写日志或持久化存储，Activity 重建后必须重新选择。准备时消费许可；已准备的持久事务独立运行。

| 层 | 责任 |
|---|---|
| UpgradePackage | 有界解析、内容哈希、可信整包摘要、来源/目标版本绑定 |
| UpgradePlan | 固定路线注册、首页健康和事务状态门禁 |
| MainActivity | 明确选择、准备确认、后续步骤 UI、取消失效 |
| Manager / BackendScript | 固定操作与计划映射；不拼接用户输入；仅脱敏固定状态 |
| Root bridge | 共享锁、35 文件信任基线、正式后端校验、源文件检查、事务调度 |
| 现有 Backend v1.1.0 | 备份、文件元数据、持久事务、替换、回滚、恢复 |

生成桥接脚本时，检查升级包清单、旧 SHA-256、新 SHA-256、大小、payload 原始字节及全部差异文件集与内置候选一致。Root 端不再打开外部 URI 或 ZIP，防止校验后文件被替换影响 Root 执行。Root 只接收代码内的固定路线标识；它不是防御已具 Root 能力的恶意进程的安全边界。准备升级前检查已安装 Core 的固定清单并逐字节检查三个差异源文件。原有 manager_live 另行检查环境、挂载、Google 三组件、GSF 哈希和事务备份等。未改变现有后端文件。

状态：NONE/ROLLED_BACK → PREPARED → APPLYING → COMMITTED → DONE → ROLLBACK_READY → ROLLING_BACK → ROLLED_BACK。中断恢复沿用原后端：APPLYING/ROLLING_BACK 恢复旧版，COMMITTED 验证目标版；仅限旧/新受信任内容混合状态。Root 后端仍是最终状态判断者。验证状态不证明已重启或应用可用，需人工确认。

本轮是通用化的首条适配路线，不支持由任意 manifest 直接驱动写入；下一轮若扩展路线，需独立的可信发布机制、组件文件白名单、候选映射和事务版本迁移方案。真实中断、Android SELinux、跨环境恢复等不应从主机模拟通过推断。旧 ROLLED_BACK 状态在验证后不区分已验证标记，本轮保留原行为。
