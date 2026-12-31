# 首页与导航

负责四个一级入口、返回落点和首次使用路径。页面的具体业务由各功能承担。两端已有原生导航，iOS 曾在模拟器查看。

- **Android**　[HomeRows](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/HomeRows.java)、[InternalPage](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/InternalPage.java)、[InternalScreens](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/InternalScreens.java)、[MainActivity](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/MainActivity.java)、[Module](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/Module.java)、[HomeScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/HomeScreen.java)、[ModuleHubScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/ModuleHubScreen.java)、[BottomNavigation](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/BottomNavigation.java)、[TabletNavigation](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/TabletNavigation.java)、[WebModuleController](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/WebModuleController.java)
- **iOS / iPadOS**　[App](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/App.swift)、[WebController](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/WebController.swift)
- **回归检查**　[HomeRowsCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/checks/HomeRowsCheck.java)、[InternalPageCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/checks/InternalPageCheck.java)、[TurnGateCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/checks/TurnGateCheck.java)
- **验收**　冷启动进首页，依次打开四个一级页和二级页。旋转后返回，核对选中项、来路与滚动位置。

## 首页与导航模板

从冷启动开始，把每次点击和返回后的页面写在同一条路径上。

```text
入口 / 设备 …，跳转顺序 …，预期返回 …
实测选中项 …，横竖屏切换 …，退出再启动 …
```

## 返回与冷启动

Android 路由由 MainActivity 的 openRoute、groupFor、titleFor 和 returnToCaller 协作处理。最近 32 次轻量访问在退出登录时清理。底栏按实测高度收放，反向动画从当前位置接管。[路由与网页边界](../../docs/android/开发交接.md#导航与原生外壳)由外壳统一处理。

## 横屏首页被裁切

B-003 原版横屏平板三行卡片均设 156 dp 最小高度。系统栏和底部跑道占高后，末行只露编号。HomeScreen 先按实际文字和控件测量，HomeRows 把剩余高度优先分给矮行。极矮窗口可滚动，不缩字。复测检查末行标题、箭头、首卡对齐和跑道触区，见[记录](../../docs/android/回归清单.md#本轮证据)。

## Android 内测

### F-001 首次使用引导

Android 自 3.38.000 起仅从内测主动打开。没有首次启动弹窗，彩蛋不做提示。两种入口共用 [ChalkHint](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/ChalkHint.java) 的手绘圈、箭头与指尖轨迹。3.38.001 起引导里的橙子直接复用应用图标前景。

- [第一次使用](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/FirstPractice.java)是独立演练。答题卡选 02、横滑切题、题首下拉草稿与笔尖切看题、题尾上拉 AI。横屏平板从右侧左拉。按本机设置改用下一题或悬浮球。能跳过和重练，不建练习、不发送消息、不保存笔迹。
- B-007（Android 3.39.000）标题与演练卡间隔 16 dp，空余高度留给实际手势区。验收时核对提示圈是否仍指向目标。
- [逛逛隐藏手势](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/ChalkTour.java)进入真实刷题页。跟随已打开的原生页面提示题库滑选、历史入口、纠错长按、草稿临时擦除、助手分栏和足迹等。只在本次导览中记忆已看提示，点“结束引导”或从内测关闭。真实操作仍会保存。

验证看新人能否独立打开答题卡、用草稿并切题。首次自动出现、升级用户策略、iOS 适配待定。

## 交互试验

### F-004 首页显示优化

Android 3.38.001 在“内测功能 → 交互试验”提供“首页直达上次练习”，默认关闭。开启后，[HomeScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/HomeScreen.java) 的主卡显示本账号最近未完成练习的题库、题号和待批数量。点主卡与刷题页“继续上次”都走历史恢复，右上角“选题”仍进智能刷题页。无可恢复记录或归属不明时，主卡只打开智能刷题。

手机、横屏平板分别验证主卡和右上角，确认不覆盖其他账号进度。关闭开关可恢复原布局。最终层级与 [F-002](../选题与组卷/README.md#f-002-智能刷题待刷题页的概览与单手操作) 一起评估。
