# HENU Kit Android 开发入口

适用于 `android-app/`。[开发模板](README.md#android-开发模板) · [发布模板](../docs/android/版本历史.md#android-发布模板)。共同分工与分支规则见[根目录 AGENTS.md](../AGENTS.md)。下文保存 Android 正式发布流程，版本记录统一写入[版本历史](../docs/android/版本历史.md)。接手先读 [Android 开发交接](../docs/android/开发交接.md) 与[Android 与网站接口参考](../docs/shared/Android与网站接口参考.md)，查看[双端交接](../docs/shared/当前工作与交接.md)里的未完成项。

## 改动前

每轮按[公共规则](../AGENTS.md)重新核对当前任务和已有约定。从仓库根目录可运行 `python -X utf8 脚本工具/check_repo.py --start android`。确定操作入口、现有状态来源、退出与恢复路径、涉及的检查程序，再开始修改。

- Java、原生 View 与受控 WebView。包名 `com.quizcraft.android`。SDK 与版本以 [app/build.gradle](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/build.gradle) 为准。保留已有练习、草稿、聊天与更新兼容性。
- 改界面先读 [DESIGN.md](../DESIGN.md)。从[设计手册](../docs/design/README.md)查组件、手势、声触及窗口适配。系统栏、输入法、分屏和草稿纸需一起检查。
- 改接口先对照[两端实现](../docs/shared/接口实现对照.md)。区分客户端观察和已确认的服务端规则，保留登录与账号隔离。避免改动 `ios-app/`。

## 避免重复实现

- 改页面先查已有组件和调用方。布局与纸张网格查 `UiKit`、`KitPageLayout`，动效和反馈查已有设置与 `FeedbackDispatcher`。跨区域对齐先统一坐标与尺寸来源，避免给单个机型追加固定补偿。
- 在 `PracticeScreen` 等大文件中，页面负责装配与事件分发。可独立验证的计算优先放入对应的现有类，新增复杂规则配套桌面检查。避免复制另一份进度、登录态或缓存索引。
- 异步结果需核对页面、练习与账号归属。检查切题、返回、旋转、离开页面时动画、监听与延迟任务的清理，防止旧回调重新显示已关闭的界面。

## 验证与交接

在此目录使用 JDK 25 和 Gradle Wrapper。调试包用 `./gradlew.bat :app:assembleDebug`。从 [checks/](https://gitee.com/taylorchengitee/Henu-Kit-App/tree/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/checks) 选与变更相关的检查，并记录覆盖范围。

| 变更 | 优先检查 |
|---|---|
| 选项、填空与恢复 | `AnswerGridStateCheck`、`BlankAnswersCheck`、`PracticeRecoveryCheck` |
| 助手、分栏与键盘 | `CoachPullProgressCheck`、`CoachReleaseCheck`、`PracticeImeGeometryCheck` |
| 草稿纸 | `InkFilterCheck`、`InkShapeCheck`、`PaperViewportCheck` |
| 统计 | `UsageHeatmapCheck`、`QuestionTimingCheck` |

验收时区分桌面检查、模拟器和真机结果。能力或接口变化同步到 `docs/shared/`。正式发版按下方六步流程逐项执行，核对历史签名和包名，先验证下载，再同步清单。凭据、签名库、构建产物和原始题库留在本地。

## 工程、模块与文档

运行环境和 Debug 构建统一见[工程 README](README.md)，当前 SDK 与版本以 [app/build.gradle](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/build.gradle) 为准；模块、路由、状态与回归入口见[开发交接](../docs/android/开发交接.md)。当前发布版本查[版本历史](../docs/android/版本历史.md)，用户操作查[使用手册](../docs/android/使用手册.md)。本文件维护执行约束及正式发布顺序。

应用启动进入原生工作台，业务网页由受控 WebView 打开 `https://henukit.cn`。原生实验模块只维护一份实现，经设置内测入口验收后，正式入口是否切换须按[迁移边界](../docs/android/开发交接.md#原生模块迁移边界)确认。通用交互与视觉复用设计手册和已有组件，课程表样例不属于已上线业务。

## 更新链路与兼容性

- 正式更新清单是仓库根目录的 `version.json`。发布顺序固定为先构建并签名 APK，再上传 Gitee Release，确认 Release 下载和 SHA-256 无误后，最后提交 `version.json`。
- `3.9.015` 及更早版本通过 Gitee Raw 读取清单。
- `3.9.016`、`3.9.017`、`3.10.000`、`3.10.001` 和 `3.10.002` 将清单地址写成 Gitee Contents API。接口正常时这些版本可以检查更新，遇到匿名 IP 限流或 Gitee 临时故障时会显示“检查更新失败”，服务恢复后也会恢复。它们没有服务器兜底，失败期间可手动安装服务器上的最新 APK，或从 Gitee Release 页面下载安装。
- `3.11.000` 已带 Raw 回退，`3.11.001` 以 Raw 为首选、Contents API 为备用。新版本不得再把 Contents API 作为唯一更新路径。
- 服务器 `47.94.146.53` 的 `/srv/web/public/` 只保留当前最新 APK，并放置服务器兜底清单 `version.json`。`HENU-Kit.apk` 和 `HENU-Kit-latest.apk` 是指向同一最新文件的兼容入口，不能再上传旧版本 APK。
- APK 必须保持包名 `com.quizcraft.android`、签名证书和递增的 `versionCode`，这样旧安装才能覆盖升级。Android 支持从旧版本直接升级到更高版本，不需要逐级安装。

## 推送脚本
- `脚本工具/push.bat` — 推送当前功能分支到 Gitee
- `脚本工具/旧版/submit_pr.bat` — 提交 PR 到 GitHub
- `脚本工具/旧版/submit_workflow_pr.bat` — 提交 CI 工作流 PR

## 正式发布流程

1. 发布前核对 Gitee `main`、`master` 与服务器清单。按[版本规则](../docs/android/版本历史.md)更新 `android-app/app/build.gradle`，`versionCode` 必须高于已发布的最大值。同步[版本历史](../docs/android/版本历史.md)、`changelog.json` 的 revision 和首条记录、`SettingsScreen.java` 的本地日志。
2. 在 `android-app` 下用 JDK 25 执行 `./gradlew.bat :app:assembleRelease '-Dorg.gradle.jvmargs=-Xmx768m -XX:+UseSerialGC -Dfile.encoding=UTF-8'`。用 `HENU_RELEASE_KEYSTORE` 指定历史签名库。对 `app/build/outputs/apk/release/HENU-Kit-版本号.apk` 执行 `aapt dump badging`、`apksigner verify --print-certs` 和 `Get-FileHash -Algorithm SHA256`。核对包名、版本名和版本码，证书 SHA-256 必须为 `a8226d4c7bfb4646123fcbb66b50691912bbd543934bd1fa093e04a1d357f7d7`。文件摘要每版单独计算，不能填入证书指纹。
3. 只将本版源码、资源、文档和更新日志提交并推送到 Gitee `main`。确认远端已指向该提交。此时保留线上旧清单，不把 `version.json` 放进源码提交。排除调试产物、临时截图、凭据和签名库。
4. 在本地准备根目录 `version.json`，填写新版本码、版本名、Gitee Release 下载地址、APK SHA-256 和更新说明。安全配置 `GITEE_TOKEN`，显式设置 `HENU_VERSION` 为不带 v 的版本号，在仓库根目录运行 `python 脚本工具/release.py`。脚本创建或复用 Release，上传并回下载校验成功后才写入两个分支的清单。`--upload-only` 仅上传和校验。若中断，先核实远端状态，禁止删除已发布资产或用不同文件覆盖同一版本。
5. 另行同步服务器。先校验上传文件摘要，再切换两个兼容链接和兜底清单。服务器清单仅将 `apkUrl` 改为 `http://47.94.146.53/HENU-Kit-latest.apk`。核验后移除旧版本 APK，保留最新文件和两个链接。
6. 回读两个分支和服务器清单，核对版本、地址和摘要，实际下载 Gitee 资产及两个服务器入口比对 SHA-256。将本地 `main` 快进到已发布的清单提交。若任何环节失败，说明已完成与待恢复的步骤。

## 本地构建与常见限制

调试打包、输出路径与安装步骤见[工程 README](README.md)。本机推送脚本 `脚本工具/push.bat` 只用于推送当前功能分支。历史 GitHub PR 脚本位于 `脚本工具/旧版/`，不是本仓库日常协作入口。

- Gitee 中文 APK 名曾多出 `.zip` 后缀，当前沿用英文产物名。
- JDK 25 下构建内存受限时使用正式流程中的 Serial GC 与小堆参数。
