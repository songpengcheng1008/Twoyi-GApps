# Preview5 主机测试结果

本轮重新执行 `sh test-host.sh`，411/411 Java 主机检查通过：Probe 13，Manager 42，Journal/UI 145，Presentation/History 57，ProductInfo 9，Capability 42，MigrationDrill 30，BackendMigration 33，UpgradePackage 40。

新增 40 项覆盖：正常固定样例、损坏样例、空文件和大小限制、非法归档、非 STORED 条目、不同整包哈希、尾部附加和截断、非法路径、缺失和额外成员、非法清单、重复清单项、内容哈希、读取失败和结果边界说明。

与 Preview4 对比：既有 Java 业务类（MainActivity 除外）、后端生成脚本及三个既有 ZIP fixture 无变化。Android MainActivity 未编译运行；未重跑 Preview4 Shell 迁移测试，不将此前未完成的 BusyBox 强制终止或真实断电场景计为通过。Preview4 实机迁移、回滚和再次迁移由用户确认正常。

待实测：APK 编译签名、Android 文件选择器正常/损坏样例及取消、Core 与商店应用回归。无实际外部包升级能力。
