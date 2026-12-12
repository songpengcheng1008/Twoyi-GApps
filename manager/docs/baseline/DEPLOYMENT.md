# Twoyi GApps v1.1.0 统一部署与验收

## 一、先解压本交付包
这是源代码及后端统一交付包，不是可直接安装的 KernelSU ZIP。没有 Google APK、用户账号、GSF ID、设备日志或私钥。保留原上游版权。请自行合法获取所需上游载荷，不能从本包直接安装完整 Core。

| 交付件 | 用途 |
|---|---|
| Twoyi-GApps-v1.1.0-Native-Manager-source.zip | 原生 APK 工程，须使用原构建环境编译并签名 |
| Twoyi-GApps-v1.1-Beta2-Manager.zip | 未修改的后端安装模块（仅缺失时才安装） |
| Twoyi-GApps-v1.0.1-source.zip | 原 Core 构建源码及说明，不是完整可刷包 |
| SHA256SUMS | 校验上述交付件的 SHA256（非签名） |

## 二、已有 RC1 / Beta3.5 用户（当前优先路径）
1. 保持 `twoyi_gapps_core`、`twoyi_gapps_manager` 启用。确认无活动事务或操作；当前已回滚状态可保留。
2. Alpha3.1 及其他实验模块保持关闭；不要同时执行其他工具。勿卸载 Core、Beta2、LiteGapps 或删除任何归档。
3. 编译 v1.1.0 Native Manager，使用相同签名覆盖安装现有 APK；若签名不匹配，应停止，不要卸载旧 APK 以强行安装。
4. 运行刷新、健康检查、备份与完整诊断。预期：Core 版本与原先一致、GSF ID 未变化、后端 35 文件校验通过，事务状态正确、日志历史保留。
5. 打开 Play 商店及此前下载的应用。新 APK 只更新界面和部署说明，不需要再次升级或回滚 Core。

## 三、全新 iOS 两仪环境（尚待独立验收，勿重装日用实例）
前提：Android 13 / ARM64、KernelSU 工作正常、无其他 GApps 模块。先备份必要数据，使用独立空白实例测试；若无法建立独立实例，则记录为未测。
1. 解压 Core 源码 ZIP，按 README 使用 Python 3.11+ 与合法取得的指定上游 LiteGapps 源档运行 `python core/build.py <upstream.zip>`。构建器校验六个载荷的哈希和大小。不要使用旧实验模块或混合其他 GApps。
2. 通过 KernelSU 安装本地构建生成的 `Twoyi-GApps-Android13-arm64-v1.0.1.zip`，确认 PREPARE PASS 后完整重启两仪；不在运行正常的已有 Core 上覆盖安装。
3. 检查 Core Action 的 LIVE CORE PASS 与 pending/blocked 状态。首次 GSF 尚未生成时，按系统实际状态检查网络和商店，待生成后再运行 Core Action 建立本地哈希基线。若需要注册，按 Google 官方页面要求注册当前实例自己的 ID；不要公开原始 ID，不保证服务可用。
4. 安装原 Beta2 Manager（若已存在则不重装）及编译好的 v1.1.0 APK。按系统提示重启、在 KernelSU 手动授权 APK Root。第一次刷新后确认 Core 版本、组件、哈希、GSF 基线状态及事务 NONE（没有活动事务的全新环境）。
5. 运行备份与完整诊断，确认首次归档创建、Android 回读及隔离恢复。当前独立新装中的首次创建尚未验证。不要在正式使用的实例中注入中断。

## 四、旧模块整理
默认仅关闭、不删除。保留 Core、Beta2 和所有归档。可对照以下明确的实验 ID 核实模块名称：twoyi_gapps_lab11、twoyi_gapps_lab12、twoyi_gapps_lab22、twoyi_gapps_lab23、twoyi_gapps_lab3、twoyi_gapps_lab31、twoyi_gapps_webui_probe、twoyi_gapps_webui_minprobe、twoyi_gapps_webui_trace。先检查各模块有无未完成事务或独有备份，逐个关闭，重启后检查商店、应用和 Core。未知模块不得自动清理；Beta1 与 Beta2 共用 ID，不能按名称误删后端。旧 LiteGapps 可能有卸载脚本，不能直接卸载。确认不需要某实验模块、已独立保留其备份且无需其恢复能力后再决定是否手动卸载。本 v1.1.0 不执行清理。

## 五、正式版验收记录（待签名 APK 实测）
| 项目 | 通过标准 |
|---|---|
| APK 覆盖安装 | 同签名、原日志仍保留、版本显示 v1.1.0 |
| 关闭重开 | 彻底结束 APK 后重开；旧日志仍可查看且事务按钮锁定 |
| 复制与导出 | 将指定日志粘贴到本地文本工具；保存 TXT 后回读核对全文 |
| 脚本回传 | 保留 `Download/Twoyi-GApps-Beta2-rc1/script-backup.tar`，复制到 iOS 文件再复制回来命名 `roundtrip.tar`；若 Core 是 final，则用 Beta2-final 目录；运行诊断看到 ROUNDTRIP: PASS |
| 日常应用 | Play 商店与已下载应用正常，完整重启后仍可使用 |
| 全新部署 | 独立空白两仪按第三节安装，首次归档可用 |
| 异常恢复 | 仅在独立实例执行真实中断恢复验收，不能以隔离演练替代 |

本正式版源码不实现跨重装 Google 注册状态恢复，不承诺 Play Protect 认证或 Play Integrity 通过。未完成的项目应保留为发布限制，不得标记为通过。
