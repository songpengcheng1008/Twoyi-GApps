# 管理能力协议 1 / Backend migration preflight

本阶段是受信任适配层协议，而非可加载任意后端插件的通用接口。生成脚本先验证设备、Root、35 个固定后端文件、后端目录、禁用及更新标记，并获得现有事务锁；再检查事务状态。支持原 Beta2 和正式命名候选的精确 module.prop 哈希。版本字段不可单独作为信任依据。

响应固定为 14 行：
```
ROOT: PASS (UID 0)
ENVIRONMENT: PASS
BETA2 BACKEND: HASH VERIFIED
MANAGER LOCK: PASS
SHARED COMMAND SELECTORS: IGNORED
JOURNAL STATE: <fixed enum>
CAPABILITY PROTOCOL: 1
BACKEND VERSION: <legacy|v1.1.0>
CAPABILITY HEALTH: PINNED_CORE
CAPABILITY BACKUP: SCRIPT_ONLY
CAPABILITY UPGRADE: BUILTIN_ONLY
CAPABILITY RECOVERY: JOURNAL_ONLY
MIGRATION PREFLIGHT: <REVIEW_ONLY|BLOCKED|ALREADY_NAMED>
CAPABILITY QUERY: PASS
```
Java 严格检查行数、顺序、枚举、退出码、超时、截断和状态/结果一致性。错误时只显示固定脱敏提示，不转发原始输出。历史只用于展示；预检不解锁事务按钮。当前支持的能力为适配器静态声明，在可信后端匹配后返回；不代表当前 Core 已通过健康检查。

- REVIEW_ONLY: 原后端，事务为 NONE 或 ROLLED_BACK，action.sh 精确哈希匹配，安装 hook 缺失或精确匹配，Core module.prop 匹配两种受支持版本，未发现列出的禁用、异常或待更新标记。仅表示静态前置条件满足。
- BLOCKED: 原后端未满足静态前置条件。未知/篡改的受信任文件、错误环境、锁占用等则整个查询失败。
- ALREADY_NAMED: 35 项受信任校验匹配正式命名版本；只说明命名已完成，不证明 Core 健康、action.sh 完整或事务可执行。

下一阶段迁移：先在独立环境验证实际迁移方式、备份/事务/权限/SELinux 标签保留及重启行为；不得直接覆盖安装正在运行的后端。需要精确源与目标哈希、事务无冲突、完整健康验证、可回滚备份和失败恢复；迁移实现尚未交付。通用升级清单与签名、文件范围、版本协商及可恢复事务另行设计，不接受外部任意脚本。
