# 选题与组卷

负责挑选题库、章节、模式和题量，生成可作答的练习。Android 已交付，iOS 1.3 起支持全套和缓存数，1.5 新增新题，待真机核对。

- **Android**　[PracticePicker](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/android-app/app/src/main/java/com/quizcraft/android/PracticePicker.java)、[BankCarousel](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/android-app/app/src/main/java/com/quizcraft/android/BankCarousel.java)、[PracticeModeSwitch](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/android-app/app/src/main/java/com/quizcraft/android/PracticeModeSwitch.java)、[PracticePapers](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/android-app/app/src/main/java/com/quizcraft/android/PracticePapers.java)、[PracticeScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/android-app/app/src/main/java/com/quizcraft/android/PracticeScreen.java)、[PracticeApi](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/android-app/app/src/main/java/com/quizcraft/android/PracticeApi.java)
- **iOS / iPadOS**　[Practice](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/ios-app/HENUKit/Practice.swift)、[PracticePages](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/ios-app/HENUKit/PracticePages.swift)、[API](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/ios-app/HENUKit/API.swift)
- **验收**　对比同题库的章节、难度模式、超过 500 题的随机全套和空目录。中途取消不能跳页。

## 选题与组卷模板

按任务填写。做搜索时核对命中与选中结果。做组卷时用同一版本先测限定题量，再测全套。不粘贴题面。

```text
搜索　输入 …，开关状态 …，预期与实际顺序 …，点选后卡片、ID 和版本 …，清空与返回 …
题库版本 / 模式 / 章节 …，可用数 …，申请数 …
实际唯一题数 …，每题来源是否保留 …，取消与失败重进 …
```

## 组卷与恢复的分工

已有练习由[记录与离线](../记录与离线/README.md)恢复。交给[作答与判题](../作答与判题/README.md)时保留每题来源和版本。

## 请求与返回

| 方法 | 路径 | 请求内容 | 成功解析 |
|---|---|---|---|
| GET | `/api/v1/practice/catalog` | 无 | 根对象 `banks` 数组 |
| POST | `/api/v1/practice/sessions` | 题库、版本、模式、题量，可选章节 | `data` 对象为练习 session |

## 创建练习题组

创建发送 bank_id、bank_version_id、mode、question_count；mode 为 random/chapter/difficult，chapter 模式再加 chapter_id。单次通常最多 500 题，大随机全套按章节请求后去重，难题排序由服务端负责。

Android 3.38.000 新增“新题”。[官网选题页](https://henukit.cn/practice/quiz)与[上游实现](https://github.com/jry21223/HENU-Kit-DEV/blob/acf4703e5555a8044674d1694578c7536027dc6b/products/quizcraft/go-service/practice_http.go#L1038)均按账号筛选。请求用 `mode=random` 和 `unanswered_only=true`，不带章节。`unanswered` 只作本机选择与历史标记。登录、联网后一次最多 500 题，大题库选全套也不拼章节。剩余不足时按实际数量练习，409 `no_unanswered_questions` 提示已刷完，断网不能改开随机练习。

iOS 1.5 用相同请求。2026-12-30 实测游客带 `unanswered_only=true` 仍返回 201 和随机题，服务端不拒绝，因此客户端须在组卷前核对登录。登录后的筛选结果未实测。

201 的 data 包含 session_id、题库与版本、mode、questions。题目保存 question_id、question_version_id、type（兼容 question_type）、章节、content 和 options；不预取标准答案。excluded_unavailable_count 缺省为 0，repeat_notice 仅新建章节练习显示一次。blank_count/blank_input_mode 的规则见[填空用例](../作答与判题/README.md#多空填空规则与用例)。

拼卷每题的 sourceSession 是 Android 本地字段，不是服务端字段；提交时回到该题来源 session。没有该值时使用顶层 session_id。目录刷新同时保留题库 ID 和版本，空目录或刷新失败不覆盖最近有效目录；首次加载等待只绑定当前页面，取消后不能继续跳转。

## F-016 题库简称与拼音搜索

Android 3.40.000 在“设置 → 内测功能 → 交互试验”新增「题库增强搜索」，默认关闭。开启后，总览搜「毛概」「毛泽东」或 `maozedong` 可找到同一题库。见[匹配规则、代码入口与验收](题库搜索计划.md)。

## Android 内测

### F-002 智能刷题待刷题页的概览与单手操作

从“设置 → 内测功能 → 待刷题页试验场”比较 16 种方案。正式入口仍用原版。`PracticeEntryLab` 只排版，`PracticeGauge` 绘制指标，`LayoutDeck` 管理当前模块的切换和本机编号。所有真实操作复用原有练习页。

- 手机顶部看正确率、累计题数和连续天数，中下部开始或继续。平板宽窗口把练习和辅助入口分开。双环外圈为正确率，内圈为当前练习的已批改比例，无记录时留空。
- B-007（Android 3.39.000）统计、练习和辅助入口之间固定留 12 dp，换款栏上方留 16 dp。空余高度分给内容。正文可用宽度达到 640 dp 时两组操作并排，高度不超过 700 dp 的窄窗口把图文并排，辅助键横排。长标题最多两行，内容过高可滚动。
- 先比较 01 双环、04 双线、16 口袋。记录编号、窗口、字号、左右手能否点到继续和换版。进入回顾再返回、旋转、切换示例后确认实际练习不变。
- 未定项为正式选款、是否增加可横滑的个人周榜概览。不要推测名次，不能用示例替代本人数据。B-001 网格验收另记。

参考：[健身圆环](https://www.apple.com/watch/close-your-rings/)、[概览信息取舍](https://learn.microsoft.com/zh-cn/power-bi/create-reports/service-dashboards-design-tips)、[周榜周期](https://blog.duolingo.com/duolingo-leagues-leaderboards/)、[轮播可访问性](https://www.w3.org/WAI/ARIA/apg/patterns/carousel/)。
