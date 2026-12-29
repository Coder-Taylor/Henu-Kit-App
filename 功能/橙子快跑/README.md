# 橙子快跑

负责跑酷轨道、校园建筑和时段动效。Android 已发布，iOS 未跟进。纸张网格由公共界面提供，游戏手势与翻页隔离。

- **Android**　[KitTrack](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/KitTrack.java)、[KitMotionView](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/KitMotionView.java)、[TimeOrangeSchedule](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/TimeOrangeSchedule.java)、[MainActivity](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/MainActivity.java)
- **回归检查**　[KitTrackCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/checks/KitTrackCheck.java)、[RainTimingCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/checks/RainTimingCheck.java)
- **验收**　用长短文字核对离场速度，必要时加 --orange-run。手机、平板分别进出页面，检查轨道接缝和首页网格。

## 橙子快跑模板

用相同种子和速度复测短字与长字，写明最后一次落地和离场位置。

```text
机型与方向 …，文字长度 / 随机种子 …
末次落脚点和离场表现 …，返回首页的网格 …
```

## 历史修复与回归

3.37.001 统一 BlueprintDrawable.drawGrid 的坐标，预留条带续接页面顶部偏移。B-001 和长文字离场的[修复证据](../../docs/android/版本历史.md#近期修复的验证入口)保留。建筑资源在 res/drawable 和 preview/landmarks，改矢量时检查 landmark_vectors.py --check。
