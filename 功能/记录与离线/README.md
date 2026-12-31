# 记录与离线

负责本机快照、题库缓存、恢复和联网补交。Android 已发布，iOS 1.3 在模拟器以游客身份完成过一题实际补交，真机中断恢复待验。

- **Android**　[PracticeHistory](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeHistory.java)、[PracticeGrading](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeGrading.java)、[PracticeRun](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeRun.java)、[PracticeSessionStore](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeSessionStore.java)、[PracticeCache](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeCache.java)、[PracticeDownloads](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeDownloads.java)、[CacheManagement](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/CacheManagement.java)、[ScratchCache](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/ScratchCache.java)、[PracticeScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeScreen.java)
- **iOS / iPadOS**　[Records](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/Records.swift)、[Offline](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/Offline.swift)、[Practice](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/Practice.swift)、[API](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/API.swift)
- **回归检查**　[PracticeRecoveryCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/checks/PracticeRecoveryCheck.java)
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

iOS 有 1.2 记录迁移的模拟器证据，1.5 起按相同规则为随机全套补题，自检覆盖 356 补至 389 题，真机待验。Android 模拟数据从 356 补至 389 题时，原序、33 条判题、待批改标记和第 34 题位置都要保留。真实升级包另验。

## 离线练习与联网批改

自动缓存默认开启，只在确认作答后把题库加入前台下载队列，按身份、题库与版本去重，下载题目及题干/选项图片；仅浏览不触发。关闭停止后续下载，已有缓存与进度保留；再次开启按历史补齐。超过 500 题分章节，显示实际缓存量，不能把目录可见当成已下载全库。

随机、章节可本地组卷。难题需联网，Android [新题](../选题与组卷/README.md#创建练习题组)还需登录。离线答案保存待批改；恢复后先核对身份和题目版本，再绑定有效 session。原在线练习沿用原 session，离线新练习重新组卷并逐题匹配。逐题收到结果才移除 pending，中断后只重试未完成部分，身份或版本变化停止；未匹配答案保留。

## 本机数据与恢复

| 内容 | 保存与清理规则 |
|---|---|
| 缓存管理 | 分题库、题图、解析、聊天、已完成草稿和公告日志；批量清理保护旧档及未完成草稿、当前作答和 pending。手动清理题库暂停自动下载，再次练习恢复 |
| 随机全套恢复 | fullTarget 缺省 -1、0 表示限定；仅同账号同题库版本、无重复并覆盖原题 ID/版本时补缺题，保持原题序、下标、来源 session 与计时 |
| 练习历史（F-013） | Android 3.39.000 起，每个账号在本机保留最近 10 套，含已作答的当前练习。更早的未完成记录折叠保留，只清理超出范围的已完成记录。空白练习不占位。旧版已清理的详情无法补回，无归属旧档沿用原恢复方式 |

[附近互传](../附近互传/README.md)仍是讨论稿，不改变现行保留量、清理策略或提交设备。

## Android 内测复习工具

从“我的 → 设置 → 内测功能 → 复习工具”进入。[StudyLab](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/StudyLab.java) 每次打开都从现有快照重建列表，[StudyIndex](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/StudyIndex.java) 只统计当前账号或当前游客的记录。旧记录没有归属时仍可按原方式恢复，不计入复习。

- **错题翻卡**按最近练习优先，按题库、题号和题目版本取最近一次已批改结果。无题号时按练习和题序区分。待批改不覆盖旧成绩。翻面复用结算页的答案和解析。“再看一次”回队尾，“记住了”移出本轮。退出或旋转后重建，不改成绩、收藏或错题本。
- **薄弱章节**按同一题库内的错题归组，错题多的在前。点章节只复习该组。**耗时回看**取有用时的已批改题，按用时从长到短，最多十题，含答对的题。
- **待批改**列出尚有待批题的未完成练习。点选恢复第一道待批题，沿用原来的联网批改和保存退出流程。进入列表不提交答案。
- **离线盘点**按当前目录和题库版本显示完整、部分或无缓存。点题库预选随机练习，由用户决定是否开始。

验收时切换账号、游客和无归属旧记录，检查跨账号不可见。同一道题先错后对、改版重做、后一次待批分别核对。空记录可选题，翻卡后复查原记录，待批练习保存退出后仍能继续。

## 交互试验

### F-003 按连接状态提供离线练习

Android 3.38.001 的“内测功能 → 交互试验 → 按需显示离线练习”默认关闭。开启后，随机或章节模式仅在系统断网、题库目录或组卷请求出现网络错误、408 或 5xx 时显示离线入口。断网恢复后重新检查，已有服务错误在下一次成功请求或重新进入刷题后更新。新题、难题仍需联网。

[PracticeMode](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeMode.java) 不把统计、周榜、登录过期、无权限、题量不足和限流当断网。无缓存时说明原因并禁用离线入口，可联网重试。原组卷的断网回退、未完成练习和答题流程不变。验收应覆盖开关两态、断网恢复、服务超时和无缓存。
