# 公告与日志

负责公告、已读状态和版本日志展示。两端已有图文公告，iOS 自 1.3 起支持。改手册不自动修改线上清单。

- **Android**　[AnnouncementScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/AnnouncementScreen.java)、[AnnouncementStore](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/AnnouncementStore.java)、[ChangelogStore](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/ChangelogStore.java)、[VersionScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/VersionScreen.java)
- **iOS / iPadOS**　[App](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/App.swift)
- **验收**　核对有图、无图、旧版纯文本、断网缓存与读过后的更新。失败时保留上次有效内容。

## 公告与日志模板

用本地样例对比旧客户端和新版显示，保留原有线上文件。

```text
公告 ID 和修订号 …，用户原已读状态 …
章节、图片、纯文本和旧缓存结果 …，内置日志回退 …
```

## 清单兼容

| 数据 | 解析与回退 |
|---|---|
| 公告 | announcements.json：非空 revision、items，id/title/body 必需；支持 version/date/pinned/tag（兼容 category）。256 KiB，连接/读取 8/10 秒，失败使用缓存或内置内容；旧 revision 不覆盖有效缓存。图文格式见[公告规范](../../docs/shared/图文公告.md) |
| 更新日志 | changelog.json：非空 revision，items 的 version/text，新版在前，512 KiB；首条落后于安装版时回退内置日志。VersionScreen 先显示 3 版，历史区先 5 条再每次 20 条 |

更新正文用[手册与公告模板](../../docs/shared/图文公告.md#手册与公告模板)。安装包校验由[安装与更新](../安装与更新/README.md)维护。
