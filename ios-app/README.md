# HENU Kit iOS

HENU Kit 的非官方 iPhone/iPad 客户端，SwiftUI、iOS 16 起。界面按 Android 客户端（MIT，© 2026 Taylor Chen）重写。[源码与已分发版本](../docs/ios/开发交接.md#当前版本)分别跟踪。

## iOS 开发模板

复制到任务或 PR。用 Mac 和 Xcode 打开 HENUKit.xcodeproj，按[功能目录](../功能/README.md)找 Swift 页面。签名问题直接用[续期模板](../docs/ios/开发交接.md#安装续期与分发模板)。

```text
任务 / 负责人 / 复核人　…
入口　iPhone 或 iPad 的 … 页面，涉及 … Swift 文件
改动　…，旧记录 / 切账号 / 返回时应保留 …
验证　版本与 build …，自检 …，模拟器 …，真机 …，未测 …
交付　提交或 PR …，是否已分发 …，下一步 …
```

- 用户首装、续期和升级：[安装说明](安装部署说明.md)。
- 开发、源码、构建与待验：[平台交接](../docs/ios/开发交接.md)。
- 每轮执行约束：[AGENTS.md](AGENTS.md)。

## 许可与署名

整个目录按 [AGPL-3.0](LICENSE) 许可，仓库其余部分仍为 MIT，iOS 代码不能复制到 MIT 目录。“签名与续期”的 signer/、签名 Swift 文件及 Pairing.swift 改编自 [Poki](https://github.com/JosssphZhou/poki)（AGPL-3.0）。2026-12-26 修改记录：去除自动化、历史和 Poki 发布渠道，更换 HENU Kit 标识，不用应用组；证书满时可由用户确认替换其他证书。signer/idevice 是 Poki 补丁版 [idevice](https://github.com/jkcoxson/idevice)（MIT），保留其独立署名与许可。
