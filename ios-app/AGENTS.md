# HENU Kit iOS 开发入口

适用于 `ios-app/`。[开发模板](README.md#ios-开发模板) · [续期模板](../docs/ios/开发交接.md#安装续期与分发模板)。共同分工与分支规则见[根目录 AGENTS.md](../AGENTS.md)。接手先读 [iOS 开发交接与构建发布](../docs/ios/开发交接.md)，再查[真机待验事项](../docs/ios/开发交接.md#还没验证)和[对应功能](../功能/README.md)的 iOS 实现。

## 改动前

- 每轮先运行 `python -X utf8 脚本工具/check_repo.py --start ios`，按[文档同步与交接](../CONTRIBUTING.md#文档同步与交接)更新受影响的文档。
- SwiftUI，iOS 16 起，iPhone 和 iPad。包名 `top.autumnmoon.henukit` 不能改，否则旧安装无法覆盖更新。
- `HENUKit/` 是同步文件夹，新增 `.swift` 文件会自动进工程，不用改 `project.pbxproj`。
- 整个目录是 AGPL-3.0，代码不能复制到仓库其他目录。不要改 `android-app/` 和根目录三个 JSON。
- 行为以 Android 现版为准，规则查[共同业务规则与验收](../docs/shared/双端功能与验收.md)。界面先读 [DESIGN.md](../DESIGN.md)，平台手势可以不同。

## 不能破坏的约定

- 确认答案时先把请求键写进本地记录，再发送。重试必须用原来的键和原来的服务端练习。
- 练习、对话、草稿和使用统计按账号分开存放，游客单独一份。只用开始练习时的身份提交。
- 旧版本的本地数据要能读。给 `Run` 加字段时，在 `init(from:)` 里给默认值。

## 验证

- 模拟器运行 Debug 版，设环境变量 `HK_CHECK=1`，控制台应输出 `HK CHECK OK`。规则改动要在 `Checks.swift` 补用例。
- `HK_PAGE` 可直接打开某个页面，取值见 `App.swift` 的 `startPath`。资料库可配合 `HK_QUERY`、`HK_KIND` 筛选，`HK_AUTO=download` 会真的下载一份资料。`auto` 和 `offline` 配合 `HK_AUTO=sync` 会以游客身份真的提交一题。
- 发布前再编译一次 Release 真机版。区分自检、模拟器和真机结果，写进对应功能的验收记录。

## 不要提交

安装包、证书、描述文件、签名材料、构建产物、题库原文和真实对话。安装包只放 `ios-release` 分支。
