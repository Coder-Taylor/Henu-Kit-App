# 难度与纠错

负责题库难度和题目纠错回执。Android 已有入口，iOS 已测游客读难度，登录评价和纠错待联调。应用建议归[反馈工单](../反馈工单/README.md)。

- **Android**　[QuestionFeedback](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/QuestionFeedback.java)、[PracticeApi](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeApi.java)、[PracticeScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeScreen.java)
- **iOS / iPadOS**　[API](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/API.swift)、[Practice](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/Practice.swift)、[Results](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/Results.swift)
- **验收**　核对匿名阅读、资格不足、重试与版本失配。提交失败保留输入，未获回执不显示已处理。

## 难度与纠错模板

分别记录能否提交与提交后是否获得回执，只附脱敏状态。

```text
题目版本与资格 …，读取或提交 …
返回结果和回执状态 …，失败重试 …，界面退出方式 …
```

## 请求与返回

| 方法 | 路径 | 请求内容 | 成功解析 |
|---|---|---|---|
| GET | `/api/v1/practice/banks/{bank_id}/difficulty` | 无，可匿名 | `data` 为题库难度与本人评价资格 |
| PUT | `/api/v1/practice/banks/{bank_id}/difficulty-rating` | 登录、幂等键和 `{"rating":2}` | `data` 为更新后的难度详情 |
| POST | `/api/v1/practice/feedback` | 题目纠错内容 | `data.resource_id` |
| GET | `/api/v1/practice/feedback/{resource_id}/status` | 无 | `data.status` |

## 题库难度参考与体感评价

GET 返回 objective_difficulty、community_difficulty、本人评价及 can_rate 等资格字段。客观 correct_rate 为 0–1 比例，样本不足 20 次为 insufficient_data；分档直接使用服务端 level，不能按显示四舍五入值重算。体感少于 3 人时也标样本不足。

PUT 的 rating 为 1 偏易、2 适中、3 偏难，须登录并复用本次操作 key。已有契约门槛为至少 10 次有效作答或完成 1 组，界面以 can_rate 为准；再次提交修改本人评价。写入尚未在生产环境验证。

## 题内纠错

POST 发送 bank_id/question_id/question_version_id/category/detail，detail 最多 4000 字。五档为 wrong_answer/ambiguous/other/typo/outdated；“其他”下另有 explanation_issue/question_issue/media_or_formula。成功保存 data.resource_id 与当前账号的题目摘要。

状态接口读取 data.status：pending/in_progress/blocked/resolved/archived。服务端按账号与回执授权，缺少状态时不编造结果。此接口不同于设置页应用反馈工单。

iOS 未见对应状态查询，不能将提交入口视为已支持查回执。

## 交互试验

### F-005 题内纠错放大镜在关闭时反向旋转

Android 3.38.001 在“内测功能 → 交互试验”提供“纠错放大镜回转”，默认关闭。[PracticePanelMotion](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticePanelMotion.java) 只在面板开始关闭时通知 [PracticeToolButton](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeToolButton.java)。打开时绕镜片中心顺时针一圈，关闭时从当前角度逆时针复位。

验收覆盖返回、手势与提交成功关闭，只反转一次；打开中立刻关闭从当前角度原路退回。关帮助说明、提交失败面板仍在时不触发。遵循全局速度，关闭动画直接到终态。
