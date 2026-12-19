# HENU Kit Android

[![Version](https://img.shields.io/badge/version-3.7.000-orange)](https://gitee.com/taylorchengitee/Android-exam-solving-assistant/releases)
[![Android](https://img.shields.io/badge/Android-7.0%2B-green)](https://developer.android.com)
[![Java](https://img.shields.io/badge/language-Java-orange)](https://www.java.com)

HENU Kit 的 Android 客户端。应用名采用 **HENU Kit**，包名继续使用
`com.quizcraft.android`，这样可以保留旧 APK 的覆盖安装路径。

新版使用“原生工作台 + Web 业务模块”的混合架构。启动后进入 App 自己的工作台，
不会先跳到网站首页。网站只承载资料库、刷题、美食榜、校园互助和求职雷达等业务页。
视觉参考 [HENU Kit](https://henukit.cn/) 的纸白、墨色、强调橙和几何直角语言，未复用网站源码。

## 页面架构

- **首页**：保留网页端气质的自适应工作台，按手机、平板竖屏和横屏重新分配卡片与留白
- **学习**：短页面入口，资料库、智能刷题，以及刷题页内的收藏和数据面板
- **校园**：美食榜、校园互助、求职雷达
- **我的**：账户入口、通知、安全、更新和反馈的预留位置

底栏固定为“首页 / 学习 / 校园 / 我的”。底栏负责任务分区，业务模块留在分区页面，
避免把五个业务入口挤成五个一级标签。

## 当前状态

- 3.7.000 增加手机、平板竖屏和横屏自适应工作台、真实 WebView 登录、卡片抛掷和声音反馈
- 3.6.001 修复连续双击时彩蛋覆盖层重复和状态叠加
- 3.6.000 增加长按满能量与释放震动、底栏滑动动画、项目源码反馈入口
- 3.5.000 扩大障碍和建筑随机范围，新增 40 个小彩蛋
- 3.4.015 建筑物随机大小，小恐龙边界同步，单击小跳保留低障碍通行
- 3.3.4 优化落地粒子、导航触感和校园元素预览，内含彩蛋
- 3.2.4 加入随机轨道和像素词组，内含彩蛋
- 3.2.3 动态轨道增加台阶、落差和多段起跳轨迹
- 3.2.2 修复 WebView 中底栏首页跳回原生工作台，调整动态轨道
- 3.2.1 修复 3.2.0 自定义动态 View 的启动闪退
- 3.2.0 增加墨黑次级卡片和底栏上方轻量动态轨道
- 3.1.3 控制橙色面积，改为底部动作带
- 3.1.2 修正卡片编号线与编号文字重叠
- 3.1.1 修正学习与校园卡片间距，避免卡片连成一整块

- 生产站点已切换到 `https://henukit.cn`
- 刷题入口为 `https://henukit.cn/practice`
- 登录复用 `henukit.cn` 的真实 WebView 登录页，保留 CSRF 和 HttpOnly Cookie 会话，不在 APK 内复制账号密码表单
- WebView 仅允许 HTTPS 和 `henukit.cn` 域名，SSL 证书错误会终止请求
- 已移除旧的明文 HTTP 诊断、心跳和自动上报逻辑
- App 回到前台会检查更新，之后每 20 分钟检查一次；版本信息从 Gitee 的 `version.json` 读取，安装仍由用户确认
- `version.json` 中的 `apkUrl` 指向 Gitee Release APK；用户确认后 App 通过 HTTPS 下载、校验包名，再交给 Android 系统安装
- 首版继续使用历史 Android Debug 签名以保持覆盖安装能力

公开源码快照只保留当前 Android 源码、预览页面、发布脚本和版本清单。
题库、历史规划文档、旧版脚本、内部记忆和签名文件不会上传到公开 GitHub 仓库。

## 构建

```bash
cd android-app
./gradlew assembleDebug
./gradlew assembleRelease
```

连接已开启 USB 调试的 Android 手机后，可以直接运行
`脚本工具/install_local.bat` 覆盖安装 Release APK，也可以手动执行：

```bash
adb install -r app/build/outputs/apk/release/HENU-Kit-3.7.000.apk
```

输出文件：

```text
app/build/outputs/apk/debug/HENU-Kit-3.7.000.apk
app/build/outputs/apk/release/HENU-Kit-3.7.000.apk
```

构建基线为 Gradle 9.7.1、AGP 8.5.2、compileSdk 35、最低 Android 7.0（API 24）。

## 仓库和链接

- Gitee：[taylorchengitee/Android-exam-solving-assistant](https://gitee.com/taylorchengitee/Android-exam-solving-assistant)
- GitHub 源码：[Coder-Taylor/Henu-Kit-App](https://github.com/Coder-Taylor/Henu-Kit-App)
- HENU Kit 网站：[henukit.cn](https://henukit.cn/)
- 刷题页面：[henukit.cn/practice](https://henukit.cn/practice)

## 发布和更新链路

1. 构建 `HENU-Kit-3.7.000.apk`。
2. 将代码推送到 Gitee，保留线上旧版更新清单。
3. 使用 `脚本工具/release.bat` 创建 Gitee Release 并上传 APK，下载校验通过后同步 `version.json`。
4. 手机 App 从 Gitee Raw 读取 `version.json`，比较 `latestVersionCode`。
5. 发现新版本后，用户点击“下载并安装”，App 下载 `apkUrl` 指向的 Gitee Release APK，
   校验包名后交给 Android 系统确认安装。
6. Android 源码同步到 GitHub 的 `Coder-Taylor/Henu-Kit-App`，公开仓库使用干净源码快照，
   不上传签名 keystore 和本地构建产物。

当前 Gitee 已发布 v3.7.000，Release APK 已完成公开下载校验。

## 许可证

MIT License

