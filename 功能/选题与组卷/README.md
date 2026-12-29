# 选题与组卷

负责挑选题库、章节、模式和题量，生成可作答的练习。Android 已交付，iOS 1.3 起支持全套和缓存数，待真机核对。

- **Android**　[BankCarousel](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/BankCarousel.java)、[PracticeModeSwitch](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/PracticeModeSwitch.java)、[PracticePapers](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/PracticePapers.java)、[PracticeScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/PracticeScreen.java)、[PracticeApi](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/PracticeApi.java)
- **iOS / iPadOS**　[Practice](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/ios-app/HENUKit/Practice.swift)、[PracticePages](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/ios-app/HENUKit/PracticePages.swift)、[API](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/ios-app/HENUKit/API.swift)
- **验收**　对比同题库的章节、难度模式、超过 500 题的随机全套和空目录。中途取消不能跳页。

## 选题与组卷模板

用同一题库版本先测限定题量，再测全套。比较题数和来源，不粘贴题面。

```text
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

201 的 data 包含 session_id、题库与版本、mode、questions。题目保存 question_id、question_version_id、type（兼容 question_type）、章节、content 和 options；不预取标准答案。excluded_unavailable_count 缺省为 0，repeat_notice 仅新建章节练习显示一次。blank_count/blank_input_mode 的规则见[填空用例](../作答与判题/README.md#多空填空规则与用例)。

拼卷每题的 sourceSession 是 Android 本地字段，不是服务端字段；提交时回到该题来源 session。没有该值时使用顶层 session_id。目录刷新同时保留题库 ID 和版本，空目录或刷新失败不覆盖最近有效目录；首次加载等待只绑定当前页面，取消后不能继续跳转。

## 待讨论，未排期

### F-002 智能刷题待刷题页的概览与单手操作

2026-12-29 提出，先讨论手机，平板另验。希望进页先看个人概览，随后方便开始、回顾和继续练习。

已提出顶部小块区切换“数据面板/排行榜”，初始个人数据，点击进入完整二级页；下方保留新练习、回顾，继续上次位于这些入口之后、靠近拇指，不能被概览挤出首屏，也不在选择区重复堆数据。

待验证：用标正确率的圆环加累计题数和连续天数，周榜只给当期个人表现；先试手动页签与横滑，无作答显示空态，缺本人名次不猜测。左右手、小屏、大字号、平板、无历史、未登录与加载失败均测；切概览不改变下方按钮位置。B-001 网格修复单独验收，不能混为本需求已做。

参考：[健身圆环](https://www.apple.com/watch/close-your-rings/)、[概览信息取舍](https://learn.microsoft.com/zh-cn/power-bi/create-reports/service-dashboards-design-tips)、[周榜周期](https://blog.duolingo.com/duolingo-leagues-leaderboards/)、[轮播可访问性](https://www.w3.org/WAI/ARIA/apg/patterns/carousel/)。
