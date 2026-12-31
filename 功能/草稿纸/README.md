# 草稿纸

负责逐题笔迹、视口和书写工具。Android 有平滑、套索、选笔与试写，iOS 1.3 起按题保存，用 PencilKit 工具栏，1.5 新增停笔识别与变形。

- **Android**　[InkStroke](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/InkStroke.java)、[InkEdit](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/InkEdit.java)、[ScratchPadDialog](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/ScratchPadDialog.java)、[ScratchCache](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/ScratchCache.java)、[InkFilter](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/InkFilter.java)、[InkShape](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/InkShape.java)、[InkSelection](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/InkSelection.java)、[InkPreviewPath](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/InkPreviewPath.java)、[PaperViewport](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PaperViewport.java)
- **iOS / iPadOS**　[Scratch](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/Scratch.swift)、[Shapes](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/Shapes.swift)
- **回归检查**　[InkFilterCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/checks/InkFilterCheck.java)、[InkShapeCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/checks/InkShapeCheck.java)、[InkCornersCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/checks/InkCornersCheck.java)、[InkTransformCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/checks/InkTransformCheck.java)、[PaperViewportCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/checks/PaperViewportCheck.java)、[RecentInkColorsCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/checks/RecentInkColorsCheck.java)
- **验收**　书写时切题、旋转、看题输入、重进、结算清理与保留分别测。检查手写笔侧键、长按橡皮和 Apple Pencil，不串题。

## 草稿纸模板

用两道演示题分别画不同记号，切题再重开，记录各自的笔迹和视口。

```text
练习 / 题目切换顺序 …，笔或手指 …，视口 …
重开笔迹 …，工具偏好 …，结算与账号切换后的保留范围 …
```

## B-005 看题与书写切换闪动

看题时只有工具条接收触摸，下方题目仍由练习页处理。切换模式会改变弹窗焦点和窗口原点。Android 按题面和弹窗的实际屏幕坐标对齐，两者更新时先完成测量，再画第一帧。保留从折角图标展开与收回的动效。

回归时先写一笔，连续点笔尖和眼睛。看题时快速横滑应切题并收起草稿，超过 350 毫秒的慢拖不切题。回到原题重开，笔迹仍在。书写时相同横滑应留下笔迹，双指缩放不翻题。横屏分栏与手机竖屏各测一次，核对[逐帧记录](../../docs/android/回归清单.md#本轮证据)。

## B-006 停笔识别

3.38.001 按短轴与长轴的比例区分圆和椭圆，低于 85% 时近圆容易变成椭圆。两段直角沿用第一笔的斜率，多段折线没有对应的直角识别路径。

3.38.002 的 InkShape 对拟合后短长轴比至少 74% 的圆润闭环优先取圆。[InkCorners](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/InkCorners.java) 按屏幕坐标找横竖段，分别归并相近行列，保留不同高度的台阶。验收时对照近圆和长椭圆、轻斜 L 和刻意倾斜的角、波浪线及旋转矩形。

## F-010 连续直角与套索变形

[InkContinuation](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/InkContinuation.java) 只临时记录同笔、同色、同宽、视口不变的接续笔画。相邻两笔间隔至多 1.5 秒，端点相距至多 9 dp。预览时暂藏旧笔，抬笔后一次替换，取消预览保留原笔。横竖段至少 12 dp，转折次数没有固定上限，过短、倾斜太大或圆滑的弯仍可能无法识别。

[InkTransform](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/InkTransform.java) 分辨拖柄与缩放比例。旋转拖到整 90° 附近会吸附，精调使用“调整”。验收开口容器、阶梯、回折和小选区。画到最后一段再停笔，抬笔后圈选，依次调宽、高、角度，检查预览、撤销、重做和重开后的结果。

### iOS 实现

iOS 1.5 沿用 Android 的识别规则与阈值，停笔 0.4 秒显示橙色预览，抬笔后替换，撤销一次回到原笔迹。PencilKit 不能隐藏已画的笔，预览时原笔迹仍可见。设置中可关闭。“变形”用圈选或点选取笔迹，围绕中心旋转、拉伸，每次“完成”记一步撤销。

画布取得尺寸前载入笔迹，PencilKit 偶尔会漏画上半页，1.5 改为布局后载入。只改变换矩阵的笔画不会重绘，变形时需新建笔画。

## 切题与清理

Android 看题区按内容高度布局。离页使旧回调失效，删除走 clearScratch。批量清理只清已完成草稿，未完成练习的笔迹必须保留。与助手并用时核对输入焦点。

| 内容 | 保存与清理规则 |
|---|---|
| 草稿 | 按身份、练习、题库与版本保存笔迹/视口，撤销历史不落盘；结算默认清理，可设置保留，主动放弃或删除按组清理 |
| 工具偏好 | scratch_tools 保存笔刷、各笔宽度、平滑度与最近十个自定义色；旧 pen 值兼容。eraserHoldMs 默认 350 ms，试写不写正式草稿 |
