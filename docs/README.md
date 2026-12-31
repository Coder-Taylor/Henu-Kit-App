# 按板块取模板

**接手一个具体功能，直接进[功能目录](../功能/README.md)。** 例如[资料库](../功能/资料库/README.md)、[刷题与离线](../功能/记录与离线/README.md)、[AI 助手](../功能/AI助手/README.md)。每个功能都有独立模板、代码入口和验收方法。

下表只放跨功能工作。复制所需文本框，结果写回原任务。

本地可直接运行 `python -X utf8 脚本工具/check_repo.py --template 资料库`。换成功能或流程关键词即可取出对应正文，省略关键词列出全部模板。

| 板块 | 查找关键词 | 在哪里工作 |
|---|---|---|
| [Android 开发模板](../android-app/README.md#android-开发模板) | Android、安卓 | [公共外壳](android/开发交接.md#模块与状态来源) · [运行](../android-app/README.md#构建并首次运行) · [回归](android/开发交接.md#验证与回归) |
| [iOS 开发模板](../ios-app/README.md#ios-开发模板) | iOS、iPadOS | [代码位置](ios/开发交接.md#代码位置) · [构建](ios/开发交接.md#构建与发布) · [待验](ios/开发交接.md#还没验证) |
| [产品需求模板](shared/创意与待实现功能.md#产品需求模板) | 需求、创意 | [候选列表](shared/创意与待实现功能.md#待讨论) · [附近互传方案](../功能/附近互传/README.md) |
| [缺陷复现模板](shared/当前工作与交接.md#缺陷复现模板) | 缺陷、Bug | [未建单问题](shared/当前工作与交接.md#待核实缺陷) · [Issue](../.gitee/ISSUE_TEMPLATE.zh-CN.md) |
| [双端验收模板](shared/双端功能与验收.md#双端验收模板) | 测试、验收 | [功能间的约定](shared/双端功能与验收.md#功能对照) · [跨功能回归](shared/双端功能与验收.md#跨功能回归) |
| [接口联调模板](shared/接口实现对照.md#接口联调模板) | 接口、API | [调用方](shared/接口实现对照.md#找到调用方) · [认证与网站](shared/Android与网站接口参考.md) |
| [反馈服务模板](../server/README.md#反馈服务模板) | 反馈、工单 | [设置反馈](../功能/反馈工单/README.md#设置反馈接口) · [题内纠错](../功能/难度与纠错/README.md#题内纠错) |
| [界面设计模板](design/README.md#界面设计模板) | 设计、UI、手势、动效 | [设计规范](../DESIGN.md) · [组件与适配](design/README.md#按任务选章节) · [无障碍](design/设计验收与无障碍.md) |
| [原型模板](../preview/README.md#原型模板) | 原型、预览 | [现有实验](../preview/README.md#按实验打开) |
| [决策模板](shared/设计决策记录.md#决策模板) | 决策、方案 | [已采用的决定](shared/设计决策记录.md#已采用的决定) |
| [手册与公告模板](shared/图文公告.md#手册与公告模板) | 手册、图文 | [用户正文](android/使用手册.md) · [图文格式](shared/图文公告.md#客户端格式) |
| [Android 发布模板](android/版本历史.md#android-发布模板) | APK、安卓发布 | [正式六步](../android-app/AGENTS.md#正式发布流程) · [版本记录](android/版本历史.md#近期发布) · [下载验收](android/回归清单.md#下载通道验收) |
| [安装续期与分发模板](ios/开发交接.md#安装续期与分发模板) | IPA、续期、iOS发布 | [安装说明](../ios-app/安装部署说明.md) · [分发](ios/开发交接.md#发布未签名-ipa) |
| [冲突模板](../CONTRIBUTING.md#冲突模板) | 冲突、协作 | [并行工作](../CONTRIBUTING.md#并行工作与冲突处理) · [PR](../.gitee/PULL_REQUEST_TEMPLATE.zh-CN.md) |
| [Agent 模板](../CONTRIBUTING.md#agent-模板) | Agent、Codex、Claude | [执行规则](../AGENTS.md) · [Claude 入口](../CLAUDE.md) |
| [交接模板](../CONTRIBUTING.md#交接模板) | 交接、换人 | [谁在做](shared/当前工作与交接.md) · [文档同步](../CONTRIBUTING.md#文档同步与交接) |

## 其他资料

[项目概览](../README.md) · [首次参与](../CONTRIBUTING.md#第一次参与) · [Android 规则](../android-app/AGENTS.md) · [iOS 规则](../ios-app/AGENTS.md) · [声音授权](../android-app/SOUND-CREDITS.md) · [历史与旧文件去向](archive/README.md)

## 如何增改表单

在负责该板块的文档中写一个二级或三级标题，名称以“模板”结尾。紧接一段填写和回填说明，再放一个 `text` 代码块。跨功能表单登记在此页，具体功能登记在功能目录。每项只登记一次，链接与标题同名，关键词不重名。运行 `python -X utf8 脚本工具/check_repo.py --review` 检查标题、链接、关键词和模板正文。
