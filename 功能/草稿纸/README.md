# 草稿纸

负责逐题笔迹、视口和书写工具。Android 有平滑、套索、选笔与试写，iOS 1.3 起按题保存，用 PencilKit 工具栏。

- **Android**　[ScratchPadDialog](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/ScratchPadDialog.java)、[ScratchCache](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/ScratchCache.java)、[InkFilter](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/InkFilter.java)、[InkShape](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/InkShape.java)、[InkSelection](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/InkSelection.java)、[InkPreviewPath](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/InkPreviewPath.java)、[PaperViewport](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/PaperViewport.java)
- **iOS / iPadOS**　[Scratch](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/ios-app/HENUKit/Scratch.swift)
- **回归检查**　[InkFilterCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/checks/InkFilterCheck.java)、[InkShapeCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/checks/InkShapeCheck.java)、[PaperViewportCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/checks/PaperViewportCheck.java)、[RecentInkColorsCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/checks/RecentInkColorsCheck.java)
- **验收**　书写时切题、旋转、看题输入、重进、结算清理与保留分别测。检查手写笔侧键、长按橡皮和 Apple Pencil，不串题。

## 草稿纸模板

用两道演示题分别画不同记号，切题再重开，记录各自的笔迹和视口。

```text
练习 / 题目切换顺序 …，笔或手指 …，视口 …
重开笔迹 …，工具偏好 …，结算与账号切换后的保留范围 …
```

## 切题与清理

Android 看题区按内容高度布局。离页使旧回调失效，删除走 clearScratch。批量清理只清已完成草稿，未完成练习的笔迹必须保留。与助手并用时核对输入焦点。

| 内容 | 保存与清理规则 |
|---|---|
| 草稿 | 按身份、练习、题库与版本保存笔迹/视口，撤销历史不落盘；结算默认清理，可设置保留，主动放弃或删除按组清理 |
| 工具偏好 | scratch_tools 保存笔刷、各笔宽度、平滑度与最近十个自定义色；旧 pen 值兼容。eraserHoldMs 默认 350 ms，试写不写正式草稿 |
