# 设置与备份

负责偏好、设置导航、显示滤镜与恢复。Android 支持备份和护眼，iOS 设置在 App.swift，1.5 新增护眼，备份未做。具体业务开关由对应功能解释。

- **Android**　[SettingsScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/SettingsScreen.java)、[SettingsUi](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/SettingsUi.java)、[SettingsChoices](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/SettingsChoices.java)、[SettingsDefaults](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/SettingsDefaults.java)、[SettingsFiles](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/SettingsFiles.java)、[DisplaySettings](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/DisplaySettings.java)、[DisplayPreferencesScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/DisplayPreferencesScreen.java)、[TouchPreferencesScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/TouchPreferencesScreen.java)、[PracticePreferencesScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/PracticePreferencesScreen.java)
- **iOS / iPadOS**　[App](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/App.swift)、[Style](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/Style.swift)、[EyeCare](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/EyeCare.swift)
- **回归检查**　[KitOptionsCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/checks/KitOptionsCheck.java)
- **验收**　旧版导入、恢复默认、旋转及返回后，检查子页滚动与隐藏选项保留。普通、深色、绿色护眼分别打开弹窗，150% 字号仍可操作。

## 设置与备份模板

选一份脱敏的旧版设置，比较导入前、导入后和恢复默认后的值。

```text
设置入口 …，旧值与默认值 …，修改后 …
导出再导入 …，异常文件 …，重启与恢复默认结果 …
```

## 旧值与恢复

设置只用一个返回栈。新增项同步 differs、restore 与导入白名单。恢复先校验再确认，GONE 仍保留偏好。SettingsChoices 用文字实测宽度与至少 48 dp 触点选分行。

独立 Dialog 调用 applyDialog，深色强度沿旧亮度换算，滤镜不改变系统亮度。夜间与清晨提示按设备当地时间 00:00–03:59 和 04:00–06:59 每日各一次，[学习统计](../学习统计/README.md)另按北京时间。
