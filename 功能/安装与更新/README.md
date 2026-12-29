# 安装与更新

负责检查新版本、覆盖安装与签名续期。Android 自动检查，iOS 手选 IPA，续期不会更新版本。分发步骤由平台维护者负责。

- **Android**　[UpdateManager](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/UpdateManager.java)、[UpdateForcePolicy](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/UpdateForcePolicy.java)、[VersionScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/VersionScreen.java)
- **iOS / iPadOS**　[Signer](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/ios-app/HENUKit/Signer.swift)、[SigningPage](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/ios-app/HENUKit/SigningPage.swift)、[Pairing](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/ios-app/HENUKit/Pairing.swift)、[SignerBridge](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/ios-app/HENUKit/SignerBridge.swift)
- **回归检查**　[UpdateForcePolicyCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/checks/UpdateForcePolicyCheck.java)
- **验收**　Android 测旧版覆盖、忽略与强制更新、断网和回退。iOS 用真机分别验证首装、续期和升级，核对旧记录与登录状态。

## 安装与更新模板

分开记录安装、续期和覆盖升级。验收记录无需附签名材料。

```text
平台 / 原版本 → 目标版本 …，安装或续期方式 …
下载与校验 …，系统确认 …，升级后账号和历史 …，失败恢复点 …
```

## 各端发布入口

发布分别用 [Android 六步](../../android-app/AGENTS.md#正式发布流程)和 [iOS 续期与分发模板](../../docs/ios/开发交接.md#安装续期与分发模板)。iOS 的本机连接需配对握手，只有蜂窝网络或开热点无法续期，见[真机记录](../../docs/ios/开发交接.md#验证记录)。

## 更新清单与 APK

更新顺序为 Gitee Raw main/master，Contents API 备用，最终回退服务器清单；API 403/429 后冷却 15 分钟。Contents 响应解码 content，Raw 与镜像直接读 JSON。清单字段及当前值直接查 [version.json](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/version.json)，避免在样例里维护第二个“最新版本”。

`UpdateManager` 校验递增版本码、三段版本名、可信 APK URL 与 64 位 SHA-256。APK 下载只接受 HTTPS Gitee 或允许的服务器 IP/apk 路径，最多跟随三次受信任重定向，取回后核对摘要、包名和版本再交系统安装。HTTP 明文仅对 `47.94.146.53` 开放。

3.24.001 起支持 forceUpdate、forcedVersionCodes 与 minimumSupportedVersionCode。只有可信 HTTPS 新清单可触发强制更新；HTTP 镜像只提供普通更新。命中门槛后不能忽略，但安装仍由系统确认；旧客户端与离线状态不能保证强制生效。解除时关闭总开关、清列表并将门槛归零。发布、双分支清单及服务器顺序按[正式六步](../../android-app/AGENTS.md#正式发布流程)，本文不另设流程。
