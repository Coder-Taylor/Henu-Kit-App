# HENU Kit Android · 运行与构建

Java 原生 View 与受控 WebView，包名 com.quizcraft.android。直接从[功能目录](../功能/README.md)定位代码。新装先看[构建](#构建并首次运行)，发版用[发布模板](../docs/android/版本历史.md#android-发布模板)。

[业务分工](../docs/android/架构.md) · [原版动画与交互回归](../docs/android/回归清单.md)

构建 Debug 后，在本目录设好 `ANDROID_HOME`，执行 `python -X utf8 checks/run_checks.py` 跑桌面检查。加 `--device emulator-5554` 可用指定测试模拟器运行旧档和答题状态检查，序列号用 `adb devices` 核对。检查使用 Debug 构建产物和临时文件，无需安装或登录。

## Android 开发模板

把下列内容贴到任务或 PR。先跑功能页列出的检查，涉及外壳时补[通用回归](../docs/android/开发交接.md#验证与回归)，涉及两端时补[功能验收](../docs/shared/双端功能与验收.md#功能对照)。

```text
任务 / 负责人 / 复核人　…
入口　从 … 进入 …（正式 / 内测），返回应到 …
改动　… 类负责 …，需保留的旧数据或行为 …
验证　… 版本，在 … 机型 / 窗口执行 …，预期 …，实际 …
交付　分支或提交 …，未覆盖 …，下一步 …
```

## 准备环境

| 项目 | 仓库配置 |
|---|---|
| JDK / 源码级别 | JDK 25；Java 17 |
| Gradle / AGP | Wrapper 9.7.1 / 8.5.2 |
| Android SDK | compile 35、target 34、min 24 |
| 模块 | android-app/app |

配置以 [app/build.gradle](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/build.gradle) 和 Wrapper 为准。本机参考路径是 C:\Develop\JDK-25、C:\Develop\Android\Sdk，其他机器填自己的安装位置。

## 构建并首次运行

仓库根目录打开 PowerShell，进入工程：

```powershell
$env:JAVA_HOME = 'C:\Develop\JDK-25'
Set-Location android-app
./gradlew.bat :app:assembleDebug
```

产物在 app/build/outputs/apk/debug/，文件名为 HENU-Kit-版本号.apk。用 adb install -r 并附实际 APK 路径安装，打开首页进入“智能刷题 → 开始新练习”。调试证书可能与已安装正式版不同，保留原设备数据，不用卸载正式版来完成普通文档验证。

## 正式包与更新

Release 输出在 app/build/outputs/apk/release/。历史签名用 HENU_RELEASE_KEYSTORE 指定；签名、版本、上传、回下载、双分支清单和服务器校验只按[正式发布六步](AGENTS.md#正式发布流程)，不能把调试包作为发布包。内存不足时沿用流程中的 768 MB 堆与 Serial GC 参数；本机安装辅助脚本为脚本工具/install_local.bat，先核对设备和产物。

客户端进入前台后定时检查更新，优先使用 Gitee，安装由用户确认。查版本用[发布核验](../docs/android/版本历史.md#发布核验)，排查旧版用[兼容说明](AGENTS.md#更新链路与兼容性)。改下载链接前，先核对[客户端接受的地址](../功能/安装与更新/README.md#更新清单与-apk)和[自有域名方案](../功能/安装与更新/README.md#f-015-自有域名下载)。
