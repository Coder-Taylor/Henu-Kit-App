# 记录与离线

负责本机快照、题库缓存、恢复和联网补交。Android 已发布，iOS 1.3 在模拟器以游客身份完成过一题实际补交，真机中断恢复待验。

- **Android**　[PracticeSessionStore](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/PracticeSessionStore.java)、[PracticeCache](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/PracticeCache.java)、[PracticeDownloads](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/PracticeDownloads.java)、[CacheManagement](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/CacheManagement.java)、[ScratchCache](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/ScratchCache.java)、[PracticeScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/PracticeScreen.java)
- **iOS / iPadOS**　[Records](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/ios-app/HENUKit/Records.swift)、[Offline](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/ios-app/HENUKit/Offline.swift)、[Practice](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/ios-app/HENUKit/Practice.swift)、[API](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/ios-app/HENUKit/API.swift)
- **回归检查**　[PracticeRecoveryCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/checks/PracticeRecoveryCheck.java)
- **验收**　断网答题、杀进程、重启再联网。按原身份、题目版本与来源练习提交。改答、换账号和中断重试分别验证。

## 刷题与离线模板

把结果贴到对应任务。用演示题复核[恢复](#本机数据与恢复)和[联网批改](#离线练习与联网批改)，不要附原题或用户答案。

```text
版本 / 身份类别 / 模式　…，题型 …，开始时进度 …
操作　在 … 断网，答题后 …，退出重启再联网 …
验收　题序、空位及草稿 …，待批改数 …，重试是否沿用原练习与请求键 …
结果　补交后次数和进度 …，改答 …，旧数据或未测条件 …
```

## 旧记录与补题

Android 默认显示最近三组。iOS 有 1.2 记录迁移的模拟器证据，新增题恢复尚未跟进。Android 模拟数据从 356 补至 389 题时，原序、33 条判题、待批改标记和第 34 题位置都要保留。真实升级包另验。

## 离线练习与联网批改

自动缓存默认开启，只在确认作答后把题库加入前台下载队列，按身份、题库与版本去重，下载题目及题干/选项图片；仅浏览不触发。关闭停止后续下载，已有缓存与进度保留；再次开启按历史补齐。超过 500 题分章节，显示实际缓存量，不能把目录可见当成已下载全库。

随机、章节可本地组卷，难题需联网。离线答案保存待批改；恢复后先核对身份和题目版本，再绑定有效 session。原在线练习沿用原 session，离线新练习重新组卷并逐题匹配。逐题收到结果才移除 pending，中断后只重试未完成部分，身份或版本变化停止；未匹配答案保留。

## 本机数据与恢复

| 内容 | 保存与清理规则 |
|---|---|
| 缓存管理 | 分题库、题图、解析、聊天、已完成草稿和公告日志；批量清理保护旧档及未完成草稿、当前作答和 pending。手动清理题库暂停自动下载，再次练习恢复 |
| 随机全套恢复 | fullTarget 缺省 -1、0 表示限定；仅同账号同题库版本、无重复并覆盖原题 ID/版本时补缺题，保持原题序、下标、来源 session 与计时 |
| 练习历史 | 默认最近三组，较早未完成记录折叠保留，窗口外已完成项清理；空白练习不占位。旧版已删除详情无法重建，旧无归属快照沿原恢复方式读取 |

[附近互传](../附近互传/README.md)仍是讨论稿，不改变现行保留量、清理策略或提交设备。

## 待讨论，未排期

### F-003 按连接状态提供离线练习

2026-12-29 提出。当前 Android 入口在新练习的题库选择中；期望练习服务正常时隐藏，断网或练习服务不可达才显示，保留历史与未完成练习访问。

按实际练习请求和本机缓存判断，统计/周榜失败、登录过期或无权限不算离线。无缓存说明原因并可重试；有缓存说明可用题库和模式。验证断网、超时与恢复，不能打断进行中练习。检测方案与各端范围待定。
