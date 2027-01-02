---
version: alpha
name: HENU Kit
description: 河南大学学习与校园工具。纸白、墨黑、直角、工程网格和有节制的橙色反馈。
colors:
  primary: "{colors.ink}"
  paper: "#F2F0EA"
  surface: "#FFFFFF"
  ink: "#161513"
  muted: "#6E6964"
  rule: "#16151324"
  accent: "#FF4D00"
  accent-text: "#BB3800"
  action: "#FF8925"
  fruit: "#FF8A00"
  leaf: "#245238"
  code-bg: "#191A1C"
  code-text: "#BCBEC4"
typography:
  metric:
    fontFamily: system-ui
    fontSize: 26px
    fontWeight: 700
  section:
    fontFamily: system-ui
    fontSize: 18px
    fontWeight: 700
  page-title:
    fontFamily: system-ui
    fontSize: 17px
    fontWeight: 700
  body:
    fontFamily: system-ui
    fontSize: 15px
    fontWeight: 400
  button:
    fontFamily: system-ui
    fontSize: 14px
    fontWeight: 700
  caption:
    fontFamily: system-ui
    fontSize: 12px
    fontWeight: 400
spacing:
  hairline: 1px
  tight: 4px
  related: 8px
  group: 12px
  gutter: 16px
  section: 24px
  grid: 32px
rounded:
  square: 0px
  cell: 2px
motion:
  surface-enter:
    duration: 260ms
  calendar-enter:
    duration: 400ms
components:
  page:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.ink}"
    typography: "{typography.body}"
  caption:
    textColor: "{colors.muted}"
    typography: "{typography.caption}"
  divider:
    backgroundColor: "{colors.rule}"
    height: "{spacing.hairline}"
  selected-indicator:
    backgroundColor: "{colors.accent}"
  highlighted-text:
    textColor: "{colors.accent-text}"
  orange:
    backgroundColor: "{colors.fruit}"
  orange-leaf:
    backgroundColor: "{colors.leaf}"
  code-block:
    backgroundColor: "{colors.code-bg}"
    textColor: "{colors.code-text}"
  button-primary:
    backgroundColor: "{colors.primary}"
    textColor: "{colors.surface}"
    typography: "{typography.button}"
    rounded: "{rounded.square}"
  button-secondary:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.ink}"
    rounded: "{rounded.square}"
  practice-ready:
    backgroundColor: "{colors.action}"
    textColor: "{colors.ink}"
    rounded: "{rounded.square}"
  paper-card:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.ink}"
    rounded: "{rounded.square}"
    padding: "{spacing.gutter}"
---

# HENU Kit 设计指南

纸白、墨黑、直角和有节制的橙色反馈。先让学生知道正在做什么、下一步点哪里、离开后能否继续，再添加装饰。

当前 Android 源码为 3.40.001（251）。视觉与截图基线为 3.37.000（d9c1a73）。iOS/Web 可沿用信息层级，平台控件与手势分别验收。新页面用[界面设计模板](docs/design/README.md#界面设计模板)，详细数值、组件和例外见[设计手册](docs/design/README.md)。

## Overview

首屏优先当前任务：首页给刷题入口，答题给题干，统计给时长。每个任务区只突出一个主动作；新页面先找最接近的已有结构。橙子与校园图形用于入口、等待和里程碑，读写输入时保持安静。

## Colors

| 角色 | 颜色与用法 |
|---|---|
| 纸面与内容 | #F2F0EA / #FFFFFF，靠留白和细线分组 |
| 正文与辅助 | #161513 / #6E6964，重要条件保持对比 |
| 标记与强调字 | #FF4D00 用于选中/图表；#BB3800 用于小号强调字 |
| 就绪动作 | #FF8925 配墨字，仅在准备开始等特定场景使用 |
| 品牌 | 果实 #FF8A00、叶片 #245238，不扩成通用状态色 |

亮橙在纸白上约 2.92∶1，小字使用约 5.01∶1 的文字橙。选择、错误、完成同时给文字或图形；认证页与代码区保留各自配色。

## Typography

正文系统无衬线，代码 JetBrains Mono。起稿可用关键数字 26、分组 18、标题 17、正文 15、操作 14、辅助 12–13。YAML 的 px 是原型基准，Android 布局/文字分别落为 dp/sp；通过 UiKit.text 注册，测 75/100/150% 字号，允许换行，不缩字硬塞。

## Layout

页边约 16 dp，关联间隔 4–8、组间 12–16、章节 18–24。手机单列，平板按实际窗口分配主辅区域，先扣系统栏和导航再布局。32 dp 工程网格只在底层，长文、图表、代码下面保持干净。输入区按真实键盘重叠避让一次，旋转与返回保留状态。

## Elevation & Depth

默认平面纸面与细线，少投影。冻结顶栏采用静态纸白透明渐变，正文可从后方滚过，不重新加入实时背景采样。需要同时操作两区时用分屏，确认模态才弱化背景。

## Shapes

卡片、按钮与输入框直角；热力格、手柄、闭环和橙子可保留局部圆形。返回键外观 44 dp，新控件优先 48 × 48 dp 独立触点，扩大热区不能盖住相邻动作。

## Motion & Micro-interaction

按住跟手、停止就停，反向可沿原路返回；松手按距离与速度停靠，再次按住从当前画面接管。关闭动画直接到终态。一次操作只发一次反馈，声音与触觉独立遵循偏好；没有声音仍能理解结果。系统返回、输入、选择、书写与内部滚动优先，手势另有可点入口。

## Voice & Content Strategy

按钮用明确动作：「继续上次」「保存并退出」「查看解析」。保留题库、练习、草稿纸、学习足迹、橙子 LLM 等术语；校园署名使用 HENU Web Studio。空状态给产生内容的入口，失败保留输入及重试，提交结果未知不能写成失败后已撤销。不向用户展示原始枚举或异常堆栈。

## Components

入口用名称、状态与箭头；少量互斥选项用分段，多选项可用滚轮；主按钮墨底白字、次按钮白底墨字并留缝。答题区区分已选、已提交、待批改；图表给口径、时间范围、图例与具体值。跨日历格和窄手柄提供前后选择、还原或关闭入口。

## Do's and Don'ts

交付前写清主任务、主动作、返回落点及保留状态，展示窄手机与横屏平板、最长内容、空态和失败恢复。测大字号、返回、键盘、旋转、取消、静音与关闭动画。七个 48 dp 日期按钮至少需 336 dp 净宽，空间不足换行或提供逐日导航。例外要说明解决的问题、范围与验证结果。

[组件与页面状态](docs/design/组件与页面状态.md) · [窗口适配](docs/design/屏幕与窗口适配.md) · [无障碍与验收](docs/design/设计验收与无障碍.md)
