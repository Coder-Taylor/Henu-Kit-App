# 作答与判题

负责输入、答题卡、提交和显示判题结果。两端均有实现，iOS 的输入和提交仍待真机核对。离线队列由[记录与离线](../记录与离线/README.md)维护。

- **Android**　[PracticeScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/PracticeScreen.java)、[PracticeApi](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/PracticeApi.java)、[BlankAnswers](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/BlankAnswers.java)、[AnswerGridState](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/AnswerGridState.java)、[PracticeAnswerFeedback](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/PracticeAnswerFeedback.java)
- **iOS / iPadOS**　[Practice](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/ios-app/HENUKit/Practice.swift)、[Blanks](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/ios-app/HENUKit/Blanks.swift)、[API](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/ios-app/HENUKit/API.swift)
- **回归检查**　[AnswerGridStateCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/checks/AnswerGridStateCheck.java)、[BlankAnswersCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/checks/BlankAnswersCheck.java)
- **验收**　依次检查首选项 0、判断 false、清空多选、部分填空和答题卡回跳。已选择、待批改、已批改必须可区分。

## 作答与判题模板

用演示题比较输入值、提交类型和回执，注意区分未答与值为 0 的答案。

```text
题型 / 前置状态 …，输入 …，最终提交的类型和位置 …
答题卡状态 …，重试次数 …，判题与计数 …
```

## 提交时机

先保存请求键，再用该题原练习提交。同一次重试只计一次，改答换键。见[共同请求规则](../../docs/shared/智能刷题接口.md#请求与重试)。自动切题遇触摸、失焦、切题或离页取消，末题不自动结算。

## 请求与返回

| 方法 | 路径 | 请求内容 | 成功解析 |
|---|---|---|---|
| POST | `/api/v1/practice/sessions/{session_id}/answers` | 题目 ID、题目版本、原生类型答案 | `data` 为判题结果 |

## 提交答案

body 为 question_id、question_version_id 与原生 JSON 类型的 answer：

| 题型 | answer | 必须保留 |
|---|---|---|
| single | 0 等整数下标 | 第一项 0 是有效输入 |
| multi | [0,2] 等非空下标数组 | 清空后不能提交 |
| judge | true / false | false 是有效答案 |
| blank | 单空字符串；多空 ["A","","C"] | 至少填一空，不能丢中间位置 |

判题读取 correct、replayed、expected_answer、analysis。replayed 按已完成结果处理，不重复计数。多空 blank_results 用从 1 开始的 index 对应 user_value/correct/expected_value；没有明细则退回整题结果，统计始终按整题 correct。客户端不替代服务端判分。

## 多空填空规则与用例

以下规则对照 Android 3.37.000 与 iOS 1.4 build 7 源码，3.37.001 未改此行为。输入框与实际提交仍需分别在真机核对。

两端有正数空位声明时优先使用声明，最多 50 空。缺失时从题干填空标记推断，最少 1 空。全部空白时无法提交，只填部分允许提交。单空传字符串，多空按顺序传数组，不能丢掉中间的空位。

在三空题上从第一格粘贴，除最后一项外各格初始为空。以下为按两端源码推导的结果，待在真实输入框复测。

| 操作 | Android | iOS | 核对点 |
|---|---|---|---|
| 粘贴 `A；;C` | A、空、C | A、空、C | 保留空位，逐空判分与位置一致 |
| 粘贴 `A;B;C;D` | 不拆分 | 不拆分 | 超过剩余容量时不覆盖后面的输入 |
| 手输 ` A ` 并提交 | 裁去首尾空格 | 1.3 起裁去首尾空格 | 代码题是否需要保留空格，需确认判题约定 |
| 粘贴 `A;;` | 去掉一个末尾空段，自动拆得 A 和空 | 1.3 起与 Android 相同 | 确认连续空位和尾部分隔符的含义 |
| 第二格预填 B，再从第一格粘贴 `A;C` | 目标已有内容，拒绝自动分发 | 1.3 起拒绝自动分发 | 确认是否允许覆盖已填写内容 |

输入与提交分别查 [BlankAnswers.java](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/BlankAnswers.java)、[PracticeScreen.java](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/PracticeScreen.java)、[Blanks.swift](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/ios-app/HENUKit/Blanks.swift) 和 [Practice.swift](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/ios-app/HENUKit/Practice.swift)。Android 的[拆分检查](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/checks/BlankAnswersCheck.java)覆盖中间空位和超长输入。补充判题规则前请在两端分别记录拆分结果和实际提交值。
