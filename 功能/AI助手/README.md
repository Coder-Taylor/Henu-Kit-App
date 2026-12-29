# AI 助手

负责题内助手的登录检查、对话、流式响应和面板。Android 支持磁吸分屏、全屏和悬浮球，iOS 用系统中/大面板。

- **Android**　[PracticeCoach](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/PracticeCoach.java)、[PracticeApi](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/PracticeApi.java)、[CoachPullProgress](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/CoachPullProgress.java)、[CoachSnapPhysics](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/CoachSnapPhysics.java)、[PracticeImeGeometry](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/PracticeImeGeometry.java)
- **iOS / iPadOS**　[Coach](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/ios-app/HENUKit/Coach.swift)、[API](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/ios-app/HENUKit/API.swift)
- **回归检查**　[CoachPromptPolicyCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/checks/CoachPromptPolicyCheck.java)、[CoachPullProgressCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/checks/CoachPullProgressCheck.java)、[CoachReleaseCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/checks/CoachReleaseCheck.java)、[CoachSnapPhysicsCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/checks/CoachSnapPhysicsCheck.java)、[PracticeImeGeometryCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/checks/PracticeImeGeometryCheck.java)
- **验收**　测底栏和悬浮球四种组合，横竖屏同时用草稿。收键盘、切题和返回后旧回调不能重开面板。

## AI 助手模板

把结果贴到对应任务。接口行为看[对话](#助手与对话)，键盘与分屏看[窗口规则](../../docs/design/屏幕与窗口适配.md)。不要附原始对话。

```text
入口　平台 / 设备 / 方向 …，面板状态 …，键盘或草稿纸 …
会话　身份类别 …，打开前 …，发送前 …，过期或切换账号后 …
操作与预期　…，流式结束 / 中断 / 重试 …，收起后应返回 …
实测　…，是否串题或重开 …，仍待确认 …
```

## 面板与登录

Android 手势只用一份预拉进度，分栏稳定后按同窗口重叠计算键盘。登录与退出联调 [IL6WT8](https://gitee.com/taylorchengitee/Henu-Kit-App/issues/IL6WT8) 暂缓。2026-12-29 游客和无效会话的请求约 31 秒后均为 524，不能据此判定权限。

## 助手与对话

POST `/api/v1/practice/ask-ai`。2026-12-26 实测 meta → delta(content) → done，429 按 Retry-After 等待。

两端打开和发送前都校验登录；服务端游客策略仍待核实。ask-ai 使用 question/mode/stream/messages，mode 为 hint/explain/direct_answer。Android 仅修饰末条出站 user 提问，本机保留原文；末条约束上限 1000 字符，总消息 8000 字符、body 32 KiB，优先保留题目及完整问答。

Android 另兼容 `[DONE]`，meta 记录请求编号。断流保留已显示回答，502/断流后手动重试用 stream=false，不自动重发。

对话与输入草稿只存本机，按账号、练习、题库与题目版本隔离。清空停止生成，5 秒内可恢复；放弃或删除练习清理该组聊天。独立历史入口仍是 [F-007](#f-007-ai-右滑查看历史对话)。

## 待讨论，未排期

### F-007 AI 右滑查看历史对话

在橙子 LLM 右滑找上次内容，返回继续当前题。Android 已有按题保存，独立历史入口尚未实现；iOS 手势由该端复核。

待定仅本题还是跨题、是否有可点入口、清空/删练习后的保留范围。历史与输入按账号隔离。验收包括返回原题/输入、空列表、删记录、切账号/退出及重进；代码横滚、系统返回、切题与横屏手柄不误开历史。
