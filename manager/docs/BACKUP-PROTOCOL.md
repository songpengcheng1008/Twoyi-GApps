# TWY-BACKUP/1

纯 ASCII 文本，LF，末尾 LF，最多 262144 字节。固定结构：
```
TWY-BACKUP/1
version=rc1
<name>=<canonical RFC4648 base64>
...
END
```
version 仅 `rc1`、`final`；10 个文件按字典顺序：action.sh、boot-completed.sh、common.sh、gsf.sh、module.prop、post-fs-data.sh、prepare.sh、recover.sh、service.sh、verify.sh。每个解码文件长度 1..65536 字节。无额外字段、重复、空行、路径或尾随内容；拒绝非 ASCII 和非规范 Base64。

可信来源是构建时固定的候选脚本 SHA-256，非外部包自带哈希。prepare.sh 兼容原后端允许的两个已知哈希（不代表版本升级路线适用）。不包括 installer hook、Google 数据、设备 ID、日志、APK 或权限标签。整包 SHA-256 用于本地去重命名和内容标识，不代表数字签名或 Google 认证。

捕获使用已有可信后端校验与共享锁，固定读源；APK 再验证整个输出。正常导入/校验无需 Root，不提取或执行内容。归档不是恢复包、升级包或 KernelSU 模块，不能直接安装。APK 私有库不替换已有文件，不删除历史归档。导出经 SAF 并复读，不能保证所有外部提供方具备相同权限或持久性。
