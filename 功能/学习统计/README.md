# 学习统计

负责在线学习数据、排行、本机足迹、计时与结算分析。两端都有实现，iOS 登录统计待联调。在线统计和设备使用时长分开计算。

- **Android**　[PracticeReport](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeReport.java)、[PracticeLeaderboard](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeLeaderboard.java)、[PersonalUsage](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PersonalUsage.java)、[UsageScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/UsageScreen.java)、[UsageHeatmapData](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/UsageHeatmapData.java)、[UsageHeatmapView](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/UsageHeatmapView.java)、[LeaderboardOrder](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/LeaderboardOrder.java)、[QuestionTiming](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/QuestionTiming.java)、[PracticeMilestones](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeMilestones.java)
- **iOS / iPadOS**　[Usage](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/Usage.swift)、[UsageBook](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/UsageBook.swift)、[Results](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/Results.swift)、[PracticePages](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/PracticePages.swift)、[API](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/API.swift)
- **回归检查**　[UsageHeatmapCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/checks/UsageHeatmapCheck.java)、[QuestionTimingCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/checks/QuestionTimingCheck.java)、[LeaderboardOrderCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/checks/LeaderboardOrderCheck.java)、[MilestonesCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/checks/MilestonesCheck.java)
- **验收**　跨北京时间午夜、闰日、前后台和账号切换各测一次。核对整轮与逐题时间、旧值缺失和排行榜空状态。

## 学习统计模板

先选本机足迹、在线排行或本轮分析中的一个，再用同一时间区间复核。

```text
统计口径 / 身份 …，日期和前后台区间 …
计时与结算 …，排行样本 …，缺失值和跨日结果 …
```

## 请求与返回

| 方法 | 路径 | 请求内容 | 成功解析 |
|---|---|---|---|
| GET | `/api/v1/practice/stats` | 无 | `data` 为学习统计 |
| GET | `/api/v1/rankings/overall?period=weekly` | `weekly` 或 `lifetime` | `data` 为排行榜对象 |
| GET | `/api/v1/banks/{bank_id}/rankings` | `period=weekly` 或 `lifetime` | `data.scope=bank`，按题库返回排名 |

## 学习数据和排行榜

stats 的 data 读取 total_answers/correct_answers/accuracy/streak_days/mastery。mastery 项为 bank_id/label/value/correct_questions/total_questions；百分比按 0–100，兼容小数后显示整数，无作答显示“—”。本机使用足迹不由 stats 提供。

总榜与题库榜用 period=weekly/lifetime，并请求 include_accuracy=true。读取 rank/nickname/system_avatar/correct_answer_count/accuracy（兼容 accuracy_percent）；先按答对数、再按正确率排序，缺少正确率保留服务端顺序，两者相同并列。

公开榜移除 user_id 与 guest_key 是隐私约定。Android 依据固定服务端算法推导公开昵称和头像，唯一匹配才定位“我”，有歧义不猜测；保留旧响应别名只为兼容。2026-12-23 已用四组固定向量核对算法，YLP-W00 真机验证登录用户标记与定位，游客尚未另做真机验收。这不构成额外的身份授权。

## 设备内数据

Android 内测的[复习工具](../记录与离线/README.md#android-内测复习工具)只汇总本机保留的已批改结果。章节错题量和耗时排序不代表账号全部历史，也不计入排行榜。

| 内容 | 保存与清理规则 |
|---|---|
| 逐题用时 | questionTimes 按题序存毫秒，旧缺省 -1；未提交题前台累计，切题/后台暂停，判题等待与解析只计整轮 |

### 本机学习足迹

我的 → 使用统计按账号与游客隔离，以北京时间聚合 day/practice/finished 明细，保留近 12 个月；累计总量不随明细清理归零。里程碑去重留在各自本地空间，切维度、浏览和动效不调用在线排行。跨日、闰日与连续天数由对应检查覆盖。

### 结算和逐题用时

本轮分析可按题号、耗时或错题查看。使用草稿与助手计入当前未提交题，旧缺失值不计入均值。Android 从结算或已完成的本机记录重建分析，不另存报告。

Android [F-012](../回顾与导出/README.md#f-012-本轮复盘与错题重练) 在 3.39.000 展示全部题型及各自的正确率和平均时间。多章只先列前四章，可展开和收起。单章省略重复统计。横屏平板左侧看统计，右侧切换筛选和逐题解析。

Android 3.37.000 起、iOS 1.3 起提供本机足迹。登录后的统计是否含图谱扩展，仍需测试账号验证。
