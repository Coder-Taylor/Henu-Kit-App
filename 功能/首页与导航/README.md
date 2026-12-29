# 首页与导航

负责四个一级入口、返回落点和首次使用路径。页面的具体业务由各功能承担。两端已有原生导航，iOS 曾在模拟器查看。

- **Android**　[MainActivity](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/MainActivity.java)、[Module](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/Module.java)、[HomeScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/HomeScreen.java)、[ModuleHubScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/ModuleHubScreen.java)、[BottomNavigation](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/BottomNavigation.java)、[TabletNavigation](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/TabletNavigation.java)、[WebModuleController](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/WebModuleController.java)
- **iOS / iPadOS**　[App](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/ios-app/HENUKit/App.swift)、[WebController](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/ios-app/HENUKit/WebController.swift)
- **回归检查**　[TurnGateCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/checks/TurnGateCheck.java)
- **验收**　冷启动进首页，依次打开四个一级页和二级页。旋转后返回，核对选中项、来路与滚动位置。

## 首页与导航模板

从冷启动开始，把每次点击和返回后的页面写在同一条路径上。

```text
入口 / 设备 …，跳转顺序 …，预期返回 …
实测选中项 …，横竖屏切换 …，退出再启动 …
```

## 返回与冷启动

Android 路由由 MainActivity 的 openRoute、groupFor、titleFor 和 returnToCaller 协作处理。最近 32 次轻量访问在退出登录时清理。底栏按实测高度收放，反向动画从当前位置接管。[路由与网页边界](../../docs/android/开发交接.md#导航与原生外壳)由外壳统一处理。

## 待讨论，未排期

### F-001 首次使用引导

2026-12-29 提出，各端范围待定。让第一次使用的人看懂按钮、知道从哪里起手、向哪里滑，以及操作后发生什么。

引导可覆盖切题、题首下拉草稿、题尾上拉 AI（横屏平板右缘左拉），以及收藏、答题卡、纠错、复制和笔尖/眼睛模式切换。用当前设备与启用方式展示，不复制另一端操作。验收看新人能否独立开答题卡、用草稿并切题。

待决定：首次启动或首次用功能时出现、能否跳过与重看、升级用户如何提示。

### F-004 首页显示优化

2026-12-29 提出。先评估 [F-002](../选题与组卷/README.md#f-002-智能刷题待刷题页的概览与单手操作)，再确定首页信息层级与具体布局，讲清首页“继续上次任务”和刷题“继续上次”各自落点。范围待定。
