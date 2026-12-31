# 回顾与导出

负责收藏、错题重练和文件导出。Android 已交付，iOS 模拟器已生成 TXT、Markdown、PDF，登录回顾和真机分享待验。

- **Android**　[PracticeFavorites](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeFavorites.java)、[PracticeReview](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeReview.java)、[PracticeExport](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeExport.java)、[WrongPractice](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/WrongPractice.java)、[WrongBookExport](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/WrongBookExport.java)、[WrongBookPdf](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/WrongBookPdf.java)、[ExportNames](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/ExportNames.java)、[PracticeApi](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeApi.java)
- **iOS / iPadOS**　[Results](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/Results.swift)、[Export](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/Export.swift)、[API](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/API.swift)
- **回归检查**　[ExportNamesCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/checks/ExportNamesCheck.java)
- **验收**　带 -ea 运行检查。测题库筛选、切账号、旧版本题、图片失败、A4 分页、K.I.T. 署名与系统分享。

## 回顾与导出模板

选一条仍可练习的记录和一条旧版本记录，比较重练和导出的差异。

```text
来源 / 过滤条件 …，可用与失效题量 …
重练绑定 …，导出格式 …，题图失败、分页与分享结果 …
```

## 请求与返回

| 方法 | 路径 | 请求内容 | 成功解析 |
|---|---|---|---|
| GET | `/api/v1/practice/favorites` | 无 | `data` 为收藏题库/目录数组 |
| GET | `/api/v1/practice/banks/{bank_id}/favorites` | 无 | `data` 为收藏题目数组 |
| PUT | `/api/v1/practice/banks/{bank_id}/favorites/{question_id}` | 空 JSON 对象 | 任意 2xx 成功，不读取字段 |
| DELETE | `/api/v1/practice/banks/{bank_id}/favorites/{question_id}` | 空 JSON 对象 | 任意 2xx 成功，不读取字段 |
| POST | `/api/v1/practice/banks/{bank_id}/favorites/practice-sessions` | 空 JSON 对象 | `data` session |
| GET | `/api/v1/practice/review-questions` | 登录，`source=wrong` 或 `favorites`，可选题库与分页 | `data.items` 复习题与 `data.banks` 题库计数 |

## 收藏与错题回顾

收藏总览读取 bank_id/bank_name/available_count/unavailable_count，单题库收藏读 question_id/question_version_id/available。增删发送 {}，成功 body 可忽略；收藏练习返回普通 session，本地按题量设置截短。不可用收藏关系保留，不能拿来练习。

review-questions 以 source=wrong 或 favorites 查询，可选 bank_id，用 has_more/next_offset 分页；默认 limit=50、offset=0。items 提供题面、版本、answer、analysis、recorded_at 及可选作答次数，区别于判题 expected_answer。Android 回顾页每页 20 题，分批导出每批最多 500 题。

回顾接口不提供逐次作答流水，也不直接创建错题练习。错题重练先取当前版本错题 ID，再从正式组卷取得有效 session，只提交仍匹配的题目与版本；收藏练习用专用组卷端点。不得拿返回的标准答案在本机假装完成正式批改。

iOS 回顾走 review-questions，未见跨题库 favorites 同等调用。收藏详情完整字段与收藏练习 data.mode 仍待联调。

## F-012 本轮复盘与错题重练

Android 3.39.000。[结算页](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeCompletion.java)展示题库、题量、答对、答错和用时。黑橙连续圆环对应对错比例，中心数字沿用六档正确率配色。手机把回看与导出放在同一行，平板拆行，宽屏横向分栏。

B-009（Android 3.39.002）　练习回看、练习结算和重练结算沿用统一返回键与标题，正文从导航栏首行起排。横屏平板两列顶对齐，窄窗口按侧栏剩余宽度排成单列。平板题量在题库名下方。回看返回原记录，普通结算和重练结算返回刷题首页。

| 操作 | 结果 |
|---|---|
| 本轮分析 / 错题回看 | [分析页](../学习统计/README.md#结算和逐题用时)可切回整卷。回看自动筛选并展开首道错题，查看作答、参考答案和解析，不提交 |
| 重练错题 | 从结算、分析或已完成记录开启，按原题序单独计分。提交前隐藏上次作答，批改后可对照。结算显示改对和仍错，下一次只练仍错题。全对时隐藏重练、回看和导出 |
| 再来一组 | 沿用原题库、模式、章节和题量。即使连续重练仍回到原组卷条件。收藏和错题本沿用各自取题规则。旧记录没存题量时用当前设置。历史回看不提供再来一组和难度评价 |

[RoundRetry](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/RoundRetry.java)只选当前账号、本轮已批改的错题。[WrongPractice](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/WrongPractice.java)用[正式组卷](../选题与组卷/README.md#创建练习题组)取得新会话，校验题库、题号、版本、题型和选项顺序。无匹配时停止，部分匹配时先确认数量，不用跨轮错题补齐。按[原判题流程](../作答与判题/README.md#提交时机)提交，原成绩不变，本机沿用[练习历史保存规则](../记录与离线/README.md#本机数据与恢复)。

复测用例及线上待验项见[回归记录](../../docs/android/回归清单.md#本轮证据)。
