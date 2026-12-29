# HENU Kit

> **GitHub 文档快照**　对应 [Gitee `18b8e18`](https://gitee.com/taylorchengitee/Henu-Kit-App/tree/18b8e18966bce935031a15c31986d656b92b4b92)。本分支仅同步文档、配图与模板查询工具。客户端和清单沿用 GitHub 旧版，请到 Gitee 对应提交构建、检查整仓或参与开发。下方的版本状态以 Gitee 为准。

河南大学学生维护的**非官方校园工具**：智能刷题、AI 助手、学习统计与校园服务。

**[按功能接手](功能/README.md)**　[资料库](功能/资料库/README.md) · [作答](功能/作答与判题/README.md) · [记录与离线](功能/记录与离线/README.md) · [AI 助手](功能/AI助手/README.md) · [其他板块](功能/README.md)

只维护一个功能时，打开 `功能/功能名/README.md`。代码入口、两端差异、填写模板和验收条件都在同一页。跨功能工作查[平台与协作模板](docs/README.md)。

## 现在在做什么

| 工作 | 状态 | 接下来做什么 |
|---|---|---|
| 按功能拆分文档 | 待两端复核 | 从负责的功能目录试读，按[当前交接](docs/shared/当前工作与交接.md)试填一项任务 |
| [B-002 资料库大文件下载](功能/资料库/README.md#b-002-大文件下载) | 待认领、未复现 | Android 维护者用设备验证下载上限与错误提示 |
| [AI 登录与退出](https://gitee.com/taylorchengitee/Henu-Kit-App/issues/IL6WT8) | 暂缓 | 双方与服务端确认恢复后联调 |
| [iOS 安装与续期](https://gitee.com/taylorchengitee/Henu-Kit-App/issues/IL6WTA) | 暂缓 | iOS 维护者恢复首装、续期及覆盖升级验收 |

两项开放任务尚未指派，交接约定暂缓。认领前查最新 [Issues](https://gitee.com/taylorchengitee/Henu-Kit-App/issues)和[PR](https://gitee.com/taylorchengitee/Henu-Kit-App/pulls)。详细成果、阻塞与接手条件只在[当前交接](docs/shared/当前工作与交接.md)维护。

## 最近交付

| 客户端 | 到哪一步 | 使用入口 |
|---|---|---|
| Android 7.0+ | **3.37.001（243）已发布**，修复网格接缝与长文字离场；3.37.000 加入学习足迹、修复键盘留白 | [APK](https://gitee.com/taylorchengitee/Henu-Kit-App/releases) · [使用手册](docs/android/使用手册.md) · [版本与证据](docs/android/版本历史.md) |
| iOS / iPadOS 16+ | **1.3（build 5）测试包已分发**；**1.4（build 7）源码**增加原生资料库和续期前连接检查，真机验收及分发未完成 | [未签名 IPA](https://gitee.com/taylorchengitee/Henu-Kit-App/tree/ios-release) · [安装与续期](ios-app/安装部署说明.md) |

两端独立发版。源码、自检、模拟器、真机与分发分别记录，不能用“有代码”推定用户已收到功能。

## 接下来做什么

文档已按功能拆开。客户端尚未迁移，是否启动[源码拆分试点](docs/shared/双端功能与验收.md#源码迁移建议)待讨论。

[当前交接](docs/shared/当前工作与交接.md)列出负责人、阻塞和下一步。[双端验收](docs/shared/双端功能与验收.md)区分已实现与待验证的功能。Android 五个原生实验模块待逐项验收，iOS 待真机续期与覆盖安装验证。

[未来想法](docs/shared/创意与待实现功能.md)包括首次引导、待刷题页、离线入口、首页、纠错动效、附近互传、AI 历史和声音玩法，均未排期。

## 第一次接任务

直接打开负责板块的模板。也可以在仓库根目录执行 `python -X utf8 脚本工具/check_repo.py --template 刷题`，把“刷题”换成板块名。把结果贴回原任务。

[认领与评审](CONTRIBUTING.md#第一次参与) · [冲突处理](CONTRIBUTING.md#冲突模板) · [交给 Agent](CONTRIBUTING.md#agent-模板) · [换人交接](CONTRIBUTING.md#交接模板) · [旧文件去向](docs/archive/README.md)

两个客户端共用 main。version.json、changelog.json、announcements.json 供已发布客户端读取，位置不变；文档整理不触发发版。

[项目网站](https://henukit.cn/) · [源码快照](https://github.com/Coder-Taylor/Henu-Kit-App) · [界面实验](preview/README.md)

除 [iOS 目录为 AGPL-3.0](ios-app/LICENSE)外，仓库采用 [MIT](LICENSE)。签名续期改编自 [Poki](https://github.com/JosssphZhou/poki)，[署名](ios-app/README.md)随该端保留，iOS 代码不复制到 MIT 部分。
