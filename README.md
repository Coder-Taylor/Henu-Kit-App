# HENU Kit

> **GitHub 文档快照**　Android 3.40.000 文档对应 [Gitee `3590a07`](https://gitee.com/taylorchengitee/Henu-Kit-App/tree/3590a07997d4a0d514fbb256874891a3bfa7a62a)。本分支仅同步文档、配图与模板查询工具。客户端和清单沿用 GitHub 旧版，请到 Gitee 对应提交构建、检查整仓或参与开发。下方的版本状态以 Gitee 为准。

河南大学学生维护的**非官方校园工具**，提供智能刷题、AI 助手、学习统计与校园服务。

**[按功能接手](功能/README.md)**　[资料库](功能/资料库/README.md) · [作答](功能/作答与判题/README.md) · [记录与离线](功能/记录与离线/README.md) · [AI 助手](功能/AI助手/README.md) · [其他板块](功能/README.md)

只维护一个功能时，打开 `功能/功能名/README.md`。代码入口、两端差异、填写模板和验收条件都在同一页。跨功能工作查[平台与协作模板](docs/README.md)。

## 现在在做什么

| 工作 | 状态 | 接下来做什么 |
|---|---|---|
| [题库增强搜索](功能/选题与组卷/题库搜索计划.md) | Android 3.40.000 内测，默认关闭 | 开启后在题库总览试搜简称、拼音和首字母，核对选中课程与章节 |
| [Android 内测选款](功能/选题与组卷/README.md#f-002-智能刷题待刷题页的概览与单手操作) | 可试用 | 对比手机单手操作与平板布局，记录款式编号、设备和问题 |
| [F-015 安装包 HTTPS 下载](功能/安装与更新/README.md#f-015-自有域名下载) | 待确认 | 核对备案结果与现有镜像，确定分享链接和应用内更新的范围。当前继续用 Gitee |
| 按功能拆分文档 | 待两端复核 | 从负责的功能目录试读，按[当前交接](docs/shared/当前工作与交接.md)试填一项任务 |
| [B-002 资料库大文件下载](功能/资料库/README.md#b-002-大文件下载) | 待认领、未复现 | Android 维护者用设备验证下载上限与错误提示 |
| [AI 登录与退出](https://gitee.com/taylorchengitee/Henu-Kit-App/issues/IL6WT8) | 暂缓 | 双方与服务端确认恢复后联调 |
| [iOS 安装与续期](https://gitee.com/taylorchengitee/Henu-Kit-App/issues/IL6WTA) | 暂缓 | iOS 维护者恢复首装、续期及覆盖升级验收 |

表中两项 Gitee 任务尚未指派，交接约定暂缓。认领前查最新 [Issues](https://gitee.com/taylorchengitee/Henu-Kit-App/issues)和[PR](https://gitee.com/taylorchengitee/Henu-Kit-App/pulls)。详细成果、阻塞与接手条件只在[当前交接](docs/shared/当前工作与交接.md)维护。

## 最近交付

| 客户端 | 到哪一步 | 使用入口 |
|---|---|---|
| Android 7.0+ | **3.40.000（250）已发布**，题库总览可在内测开启简称、拼音和首字母搜索 | [Gitee 下载 APK](https://gitee.com/taylorchengitee/Henu-Kit-App/releases) · [使用手册](docs/android/使用手册.md) · [版本与证据](docs/android/版本历史.md) |
| iOS / iPadOS 16+ | **1.6（build 14）测试包已分发**，对齐 Android 结算页、错题重练、最近 10 套记录和助手输入 | [未签名 IPA](https://gitee.com/taylorchengitee/Henu-Kit-App/tree/ios-release) · [安装与续期](ios-app/安装部署说明.md) |

两端独立发版。源码、自检、模拟器、真机与分发分别记录，不能用“有代码”推定用户已收到功能。

## 接下来做什么

- **验证已发布功能**　Android 已完成[首批业务拆分](docs/android/架构.md)。3.39 系列支持最近 10 套记录、错题重练和助手对话区收键盘。[回归清单](docs/android/回归清单.md#本轮证据)列出还需登录、联网和真机验证的部分。iOS 仍需验证覆盖安装。
- **试用内测功能**　从“我的 → 设置 → 内测功能”试用[八项内测设计](docs/shared/创意与待实现功能.md#已进入-android-内测)和[五个复习工具](功能/记录与离线/README.md#android-内测复习工具)。[五个原生模块](docs/android/开发交接.md#原生模块迁移边界)还需逐项验收。
- **讨论下一步**　附近互传、橙子助手 intelligentUI 和自有域名下载见[待讨论需求](docs/shared/创意与待实现功能.md#待讨论)。认领前查[负责人和阻塞](docs/shared/当前工作与交接.md#接下来做什么)及[双端验收](docs/shared/双端功能与验收.md)。

## 第一次接任务

直接打开负责板块的模板。也可以在仓库根目录执行 `python -X utf8 脚本工具/check_repo.py --template 刷题`，把“刷题”换成板块名。把结果贴回原任务。

[认领与评审](CONTRIBUTING.md#第一次参与) · [冲突处理](CONTRIBUTING.md#冲突模板) · [交给 Agent](CONTRIBUTING.md#agent-模板) · [换人交接](CONTRIBUTING.md#交接模板) · [旧文件去向](docs/archive/README.md)

两个客户端共用 `main`。已发布客户端读取根目录的 `version.json`、`changelog.json`、`announcements.json`，请保留原路径。文档整理不触发发版。

[项目网站](https://henukit.cn/) · [源码快照](https://github.com/Coder-Taylor/Henu-Kit-App) · [界面实验](preview/README.md)

除 [iOS 目录为 AGPL-3.0](ios-app/LICENSE)外，仓库采用 [MIT](LICENSE)。签名续期改编自 [Poki](https://github.com/JosssphZhou/poki)，[署名](ios-app/README.md)随该端保留，iOS 代码不复制到 MIT 部分。
