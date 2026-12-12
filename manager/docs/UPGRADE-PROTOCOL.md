# TWY-UPGRADE/1 — Preview5 离线校验协议

ZIP 使用 STORED 条目，整包最多 262144 字节。manifest.txt 必须为第一项，最大 4096 字节；最多 10 个 payload 成员，单项最多 65536 字节。文件名必须为固定 Core 文件白名单中的单个 basename，路径为 payload/<basename>。清单使用 ASCII、LF 换行，最后一行必须有 LF。格式如下（TAB 为实际制表符）：

```
TWY-UPGRADE/1
component=core
from=v1.0.1-RC1
to=v1.0.1
file=<basename>TAB<new-size>TAB<old-sha256>TAB<new-sha256>
```

file 行按 basename 严格升序，不能重复；声明和归档成员一一对应。新文件长度和 SHA-256 必须匹配。旧文件 SHA-256 作为未来设备适配校验依据，本版不读设备旧文件。最终必须匹配内置可信整包 SHA-256：d87a259124b567b698763d89e136fe269b3801c1866369ce85687b018de0d94c。固定整包哈希同时限制中央目录、额外元数据和尾部内容；仅结构正确不足以通过。本协议目前不是开放的通用发布签名体系。

样例通过 tools/build_upgrade_fixture.py 从已固定版本的后端候选归档构建。正常包含 action.sh、module.prop、prepare.sh 三个差异文件；损坏包追加 module.prop 内容但不更新清单。两者均只用于 Manager 校验，不是 KernelSU 模块。

本版只读入有界内存、验证、显示固定状态，不将内容写入磁盘、不执行、不请求 Root、不授予安装权限。未来版本需独立实现签名或可信发布清单、当前源文件核验、持久事务备份及回滚，不得将 PASS 直接作为设备升级许可。
