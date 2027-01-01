# 安装与更新

**Android 正式包优先从 [Gitee Release](https://gitee.com/taylorchengitee/Henu-Kit-App/releases) 下载。** [自有域名](#f-015-自有域名下载)还在准备中，对外继续分享 Gitee 链接。iOS 手选 IPA，签名续期不升级版本。

- **Android**　[AppConfig](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/android-app/app/src/main/java/com/quizcraft/android/AppConfig.java)、[UpdateManager](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/android-app/app/src/main/java/com/quizcraft/android/UpdateManager.java)、[UpdateForcePolicy](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/android-app/app/src/main/java/com/quizcraft/android/UpdateForcePolicy.java)、[VersionScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/android-app/app/src/main/java/com/quizcraft/android/VersionScreen.java)
- **iOS / iPadOS**　[Signer](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/ios-app/HENUKit/Signer.swift)、[SigningPage](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/ios-app/HENUKit/SigningPage.swift)、[Pairing](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/ios-app/HENUKit/Pairing.swift)、[SignerBridge](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/ios-app/HENUKit/SignerBridge.swift)
- **回归检查**　[UpdateForcePolicyCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/android-app/checks/UpdateForcePolicyCheck.java)
- **验收**　Android 测旧版覆盖、忽略与强制更新、断网和回退。iOS 用真机分别验证首装、续期和升级，核对旧记录与登录状态。

## 安装与更新模板

按平台把结果填回原任务，勿附签名材料。Android 改地址时加做[下载通道验收](../../docs/android/回归清单.md#下载通道验收)。

```text
平台 / 原版本 → 目标版本 …，安装或续期方式 …
Android 清单来源 …，下载入口 → 最终主机 …，证书与文件摘要 …
iOS 配对和网络 …，首装 / 续期 / 升级结果 …
系统确认 …，账号和历史 …，取消或失败时的表现 …，回退结果 …
```

## 各端发布入口

发布分别用 [Android 六步](../../android-app/AGENTS.md#正式发布流程)和 [iOS 续期与分发模板](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/docs/ios/%E5%BC%80%E5%8F%91%E4%BA%A4%E6%8E%A5.md#安装续期与分发模板)。iOS 的本机连接需配对握手，只有蜂窝网络或开热点无法续期，见[真机记录](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/docs/ios/%E5%BC%80%E5%8F%91%E4%BA%A4%E6%8E%A5.md#验证记录)。

## 更新清单与 APK

线上版本、下载地址和文件摘要以 [version.json](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/3590a07997d4a0d514fbb256874891a3bfa7a62a/version.json) 为准。[发布记录](../../docs/android/版本历史.md)保留各版源码和清单提交。以下是 Android 3.40.000 的行为。

| 阶段 | 客户端如何选择 |
|---|---|
| 检查更新 | 读取 Gitee 的 `main`、`master` 两份 Raw 清单，取有效结果中版本较高的一份。两份都不可用时尝试 `main` 的 Contents API，最后才读服务器清单。Raw 和镜像直接读 JSON，Contents API 先解码 `content`。API 返回 403 或 429 后暂停使用 15 分钟。 |
| 判断版本 | 版本码为正数，版本名为三段数字，APK 地址通过校验，SHA-256 为 64 个十六进制字符。先比较版本码，同码时再比较版本名。正式包仍须递增版本码。 |
| 下载安装 | 先用清单的 `apkUrl`。下载失败时再试一次固定镜像。用户取消或原地址已是该镜像时不再尝试。核对文件格式、SHA-256、包名和版本名，通过后交系统确认安装。 |
| 强制更新 | 自 3.24.001 起，只有 HTTPS 清单开启 `forceUpdate` 且新版版本码更高时，才检查已装版本码。命中 `forcedVersionCodes` 或低于有效的 `minimumSupportedVersionCode` 即强制。最低版本码不能超过新版版本码。 |

**强制更新**不能忽略，安装仍由系统确认。HTTP 镜像清单只提示普通更新，离线或不支持该规则的旧版无法保证强制生效。解除强制时关闭总开关、清空名单、门槛归零。

**清单与 APK 的跳转规则不同。** 清单最多跟随三次跳转，每次校验目标。APK 由系统网络库跟随跳转，客户端检查起点和终点。APK 允许 Gitee 主域及子域的 HTTPS 地址，以及 `47.94.146.53` 上以 `.apk` 结尾的 HTTP 地址。当前服务器清单是 `http://47.94.146.53/version.json`，固定下载路径为 `/HENU-Kit-latest.apk`。旧版差异见[兼容说明](../../android-app/AGENTS.md#更新链路与兼容性)。

## F-015 自有域名下载

**待讨论，未切换。** 维护者希望用自己的域名提供 HTTPS 下载。建议先提供一个固定的分享地址，发新版时可沿用原二维码。应用内更新可以另行迁移。`henukit.cn` 业务接口、iOS 分发、公告、日志和[应用反馈](../反馈工单/README.md#设置反馈接口)维持现状。

### 当前条件

截至 2026-12-31，根域名已解析到服务器，备案结果和 HTTPS 下载仍待确认。

| 项目 | 已知结果 | 还需确认 |
|---|---|---|
| 备案 | 维护者收到阿里云已提交管局的通知，尚无最终通过凭据。 | 按[短信核验说明](https://help.aliyun.com/zh/icp-filing/basic-icp-service/user-guide/sms-check)核对是否已完成验证，收到核验短信后须在 24 小时内处理。以[备案系统结果](https://help.aliyun.com/zh/icp-filing/basic-icp-service/user-guide/icp-progress-and-result-inquires)为准。 |
| 根域名 | 两台权威 DNS 均返回 `orangeplus.icu` 的 A 记录 `47.94.146.53`，TTL 600 秒。 | 根域名 HTTPS 连接测试遇到重置，原因未确定。直接访问 IP 的 HTTPS 证书未通过信任校验。 |
| 下载子域名 | `download.orangeplus.icu` 查询结果为 NXDOMAIN（域名不存在）。 | 候选固定地址为 `https://download.orangeplus.icu/HENU-Kit-latest.apk`，尚未验证可用，未发布。 |

**先核实现有 IP 镜像。** 该入口目前可下载。按[阿里云网站备案要求](https://help.aliyun.com/zh/icp-filing/basic-icp-service/product-overview/icp-filing-requirements-for-a-regular-website)，中国内地网站通过 IP、域名或 HTTPS 提供服务均需完成备案。维护者需核对现有备案是否涵盖这项服务，未满足条件时应暂停相应公开服务。

### 建议的迁移顺序

1. **先确认分发范围。** 由维护者确认备案、下载域名和用途。建议先只换对外分享链接。是否把自有站点用作应用内首选或备用、是否同时托管 `/version.json`，分别决定。
2. **再验证固定链接。** 选用子域名后，配置 `download` 的 A 记录、匹配主机名的有效证书和自动续期。用实际下载验证 APK 与同版 Release 一致，再更新对外链接或二维码。仅新增分享链接无需发布客户端。
3. **应用内切换另行发版。** 3.39.002 和 3.40.000 均不接受新域名。直接替换现有清单里的 `apkUrl` 会让它拒绝整份清单。先通过 Gitee 分发支持新域名的客户端，配套修改 `AppConfig`、`UpdateManager` 和发布流程。若新版需要不同的 `apkUrl`，可给新版单设清单。保留 `main`、`master` 上旧版可读的 Gitee 清单，避免将旧版重定向到新域名。
4. **切换前复核强制更新。** 现有服务器清单沿用 Gitee 的强制更新字段。如果改用受信任的 HTTPS 清单，原本被忽略的字段可能生效。先核实受影响的版本，对照[本地判断结果](../../docs/android/回归清单.md#f-015-更新判断复核)，再完成[下载通道验收](../../docs/android/回归清单.md#下载通道验收)。失败时暂缓切换，对外恢复同版 Gitee 下载，检查旧版仍能更新。不能以跳过证书验证或退回明文作为 HTTPS 验收结果。
