# 题目渲染

负责题面、图片、数学公式、表格与代码排版。两端已有实现，iOS 真机待验。渲染不能改动作答内容或提交状态。

- **Android**　[QuestionContent](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/android-app/app/src/main/java/com/quizcraft/android/QuestionContent.java)、[QuestionMarkup](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/android-app/app/src/main/java/com/quizcraft/android/QuestionMarkup.java)、[MarkdownRenderer](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/android-app/app/src/main/java/com/quizcraft/android/MarkdownRenderer.java)、[MathRenderer](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/android-app/app/src/main/java/com/quizcraft/android/MathRenderer.java)、[QuestionImageLoader](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/android-app/app/src/main/java/com/quizcraft/android/QuestionImageLoader.java)、[QuestionImageGallery](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/android-app/app/src/main/java/com/quizcraft/android/QuestionImageGallery.java)、[CodeScrollView](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/android-app/app/src/main/java/com/quizcraft/android/CodeScrollView.java)
- **iOS / iPadOS**　[RichText](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/ios-app/HENUKit/RichText.swift)、[Pictures](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/ios-app/HENUKit/Pictures.swift)
- **回归检查**　[MathRendererCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/android-app/checks/MathRendererCheck.java)
- **验收**　在窄屏、大字号、长公式、宽表和图片失败下验证。代码横滑与翻题、系统返回互不抢手势。

## 题目渲染模板

固定一段虚构的长内容，记录最先出现截断或误触的窗口和字号。

```text
内容类型 / 视口 / 字号 …，最长行 …
换行与滚动 …，缺图或解析失败 …，原答案是否保留 …
```

## F-017 语音读题

暂缓。以后重新讨论时再确定朗读范围和语音合成方式。题库搜索不引入 TTS 依赖、权限或设置项。

## 图片加载

QuestionImageLoader 只接受 HTTPS henukit.cn 主域/子域，带共享 Cookie，禁止重定向，最大声明体积 12 MB，连接/读取 12/15 秒；LRU 内存缓存，失败保留文字提示。渲染见[组件手册](../../docs/design/组件与页面状态.md#android-题目渲染实现边界)
