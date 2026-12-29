# 设计手册

[设计规范](../../DESIGN.md) · [验收与无障碍](设计验收与无障碍.md) · [原型模板](../../preview/README.md#原型模板) · [设计决策](../shared/设计决策记录.md#决策模板)

视觉样本来自 Android 3.37.000，现行行为看[双端验收](../shared/双端功能与验收.md)。

## 界面设计模板

复制到设计任务或 PR，附脱敏样例。通用规则改下方对应章节，平台例外随任务记录。

```text
页面 / 适用端　…，用户要 …，主操作 …，返回后保留 …
复用　现有组件 …，改动和原因 …，手势冲突与替代入口 …
状态　正常 …，空和最长内容 …，失败如何重试 …
验收　窄屏 / 横屏平板 …，大字号和读屏 …，键盘、减弱动效 …，样例 …
```

## 按任务选章节

| 任务 | 正文 |
|---|---|
| 颜色、字体、纸面、品牌资源 | [视觉基础与品牌](视觉基础与品牌.md) |
| 页面结构、组件、空错状态、图文渲染 | [组件与页面状态](组件与页面状态.md) |
| 触摸优先级、跟手、停靠、声音触觉 | [手势动效与反馈](手势动效与反馈.md) |
| 手机/平板、窗口、Insets、键盘与顶栏 | [屏幕与窗口适配](屏幕与窗口适配.md) |
| 无障碍检查和完整验证样例 | [设计验收与无障碍](设计验收与无障碍.md) |

参数先核对 UiKit 与实际组件，通用变化同步根规范、对应章节和截图。使用统计/键盘图来自模拟器演示数据，题目/草稿/聊天局部来自使用手册；课程表是虚构离线实验，未接入 App。

## 研究依据

以下保留原设计研究来源，不表示本轮重新核实其最新版本。方法用于解释取舍，具体参数由本项目实现决定。

| 来源 | 采用的方法 |
|---|---|
| [Google Labs · DESIGN.md 格式](https://github.com/google-labs-code/design.md/blob/main/docs/spec.md) | YAML 给精确值，正文写如何选择和例外 |
| [GitHub Primer · Color](https://primer.style/product/primitives/color/) 与 [Primitives](https://github.com/primer/primitives) | 按前景、背景、边线和用途组织颜色 |
| [Material Android · Color](https://github.com/material-components/material-components-android/blob/master/docs/theming/Color.md) 和 [Motion](https://github.com/material-components/material-components-android/blob/master/docs/theming/Motion.md) | 颜色有前景搭配，缓动和时长按目的命名 |
| [Samsung Design · One Thought, One UI](https://design.samsung.com/global/contents/one-ui/) | 区分观看区域和触碰区域，集中当前任务 |
| [Android · Canonical layouts](https://developer.android.com/develop/ui/compose/layouts/adaptive/canonical-layouts) | 按窗口空间选列表详情或辅助窗格 |
| [Android · Haptics design principles](https://developer.android.com/develop/ui/views/haptics/haptics-principles) 与 [Apple HIG · Playing haptics](https://developer.apple.com/design/human-interface-guidelines/playing-haptics) | 触感和动作一一对应，高频事件轻、重要事件明确 |
| [GOV.UK · Button 对照样例](https://github.com/alphagov/govuk-frontend/blob/main/packages/govuk-frontend/src/govuk/components/button/button.yaml) | 为不同用途、属性和防重复点击写清示例 |
| [Geist · 设计系统目录](https://vercel.com/geist/introduction) | 品牌资源、颜色、字体、组件分开检索 |
| [Android · Make apps more accessible](https://developer.android.com/guide/topics/ui/accessibility/apps) 与 [WCAG 文字对比](https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html)、[触摸目标](https://www.w3.org/WAI/WCAG22/Understanding/target-size-minimum.html)、[交互动效](https://www.w3.org/WAI/WCAG22/Understanding/animation-from-interactions.html) | 检查可读性、命中范围和减弱动效 |

[Awesome DESIGN.md](https://github.com/VoltAgent/awesome-design-md) 仅用于观察第三方组织方式，不能替代官方依据。根 YAML 可用 `npx --yes --ignore-scripts @google/design.md@0.5.0 lint DESIGN.md` 检查格式；格式通过不等于真机阅读、触摸或声音验收通过。
