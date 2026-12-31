# AI 助手

负责题内助手的登录检查、对话、流式响应和面板。Android 支持磁吸分屏、全屏和悬浮球，iOS 用系统中/大面板，1.5 新增 AI 首页。

- **Android**　[CoachChatStore](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/CoachChatStore.java)、[PracticeCoach](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeCoach.java)、[PracticeApi](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeApi.java)、[CoachPullProgress](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/CoachPullProgress.java)、[CoachSnapPhysics](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/CoachSnapPhysics.java)、[PracticeImeGeometry](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeImeGeometry.java)
- **iOS / iPadOS**　[Coach](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/Coach.swift)、[Assistant](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/Assistant.swift)、[API](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/API.swift)
- **回归检查**　[CoachPromptPolicyCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/checks/CoachPromptPolicyCheck.java)、[CoachPullProgressCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/checks/CoachPullProgressCheck.java)、[CoachReleaseCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/checks/CoachReleaseCheck.java)、[CoachSnapPhysicsCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/checks/CoachSnapPhysicsCheck.java)、[PracticeImeGeometryCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/checks/PracticeImeGeometryCheck.java)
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

F-014　Android 3.39.001 在消息或对话留白处轻点、长按或滑动，收起软键盘。面板保持打开，不清空草稿，原手势继续传给消息选字、复制和列表滚动。输入框、发送、快捷提问和分屏手柄沿用各自触摸逻辑。

Android 3.39.000。手势面板、全屏和悬浮窗共用输入框，随行数平滑伸缩，最多五行，再输入在框内滚动。空间不足时先收起快捷提示，极矮横屏优先显示光标和发送键。收起键盘后恢复工具栏。保留 1000 字符限制、逐题草稿和原发送流程。

Android 手势只用一份预拉进度，分栏稳定后按同窗口重叠计算键盘。登录与退出联调 [IL6WT8](https://gitee.com/taylorchengitee/Henu-Kit-App/issues/IL6WT8) 暂缓。2026-12-29 游客和无效会话的请求约 31 秒后均为 524，不能据此判定权限。

## 助手与对话

POST `/api/v1/practice/ask-ai`。2026-12-26 实测 meta → delta(content) → done，429 按 Retry-After 等待。

两端打开和发送前都校验登录；服务端游客策略仍待核实。ask-ai 使用 question/mode/stream/messages，mode 为 hint/explain/direct_answer。Android 仅修饰末条出站 user 提问，本机保留原文；末条约束上限 1000 字符，总消息 8000 字符、body 32 KiB，优先保留题目及完整问答。

Android 另兼容 `[DONE]`，meta 记录请求编号。断流保留已显示回答，502/断流后手动重试用 stream=false，不自动重发。

对话与输入草稿只存本机，按账号、练习、题库与题目版本隔离。清空停止生成，5 秒内可恢复；放弃或删除练习清理该组聊天。本题索引见 [F-007](#f-007-ai-右滑查看历史对话)。

## iOS AI 首页

iOS 1.5 在首页增加“橙子 LLM”，Android 没有对应页面。[AssistantPage](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/Assistant.swift) 从本机记录列出当前未完成的题、已有对话和尚未问过的错题，点开即进入该题对话，题面显示在面板顶部。只读当前账号的记录，不另存对话，发送前沿用原登录检查。关闭“AI 刷题助手”后入口隐藏。

题尾另有“点我，问本题”。空对话按未作答、答对、答错显示不同问候，与 Android 一致。登录后的回答未实测。

## 交互试验

### F-007 AI 右滑查看历史对话

Android 3.38.001 在“内测功能 → 交互试验”提供“本题对话索引”，默认关闭。开启后，在已登录的助手标题上从橙子或 LLM 向右滑，也可直接点它。按从新到旧查看本题消息摘要，点一条定位原文，保留当前输入。

[PracticeCoach](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticeCoach.java) 只索引当前对话，不另存、不跨题读取。沿用原登录、清空与删除规则。验收包括返回原题与输入、空列表、删除记录、切账号及重进。代码横滚、系统返回、切题与横屏手柄不应误开历史。

## 待讨论，未排期

### F-009 橙子助手 intelligentUI

给 🍊LM 加上 intelligentUI。待 Android 业务拆分和回归完成后再讨论。具体使用场景、交互形式、平台范围和验收条件待定。
