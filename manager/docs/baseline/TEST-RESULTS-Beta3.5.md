# Beta3.5 本地检查记录

- `sh test-host.sh`：原有 Probe、Manager、Journal 测试及新增 PresentationTest（以实际输出为准）。
- 与 Beta3.4 比较：tools 全部、fixtures 全部及 BackendScript/Manager/Journal/Probe Java 文件字节一致。
- 未重跑原有 Shell 实机模拟事务测试；本次不修改它们。Beta3.4 的回归缺口继续保留。
- 未执行 Android 编译、签名及实机 UI 测试；Java host 测试不覆盖 Android Activity、SharedPreferences 或 SAF。
13/13 host checks PASS (Java runner and result parser only)
42/42 Manager host checks PASS
100/100 Journal/UI state host checks PASS
52/52 presentation/history host checks PASS
