# 界面实验与预览

这里放浏览器原型，不参与 App 构建，也不代表功能已上线。看真实能力用[功能验收](../docs/shared/双端功能与验收.md)，看现版截图和规则用[设计手册](../docs/design/README.md)。实验采纳后把结论与例外写回[决策记录](../docs/shared/设计决策记录.md)。

## 原型模板

贴到设计讨论。入库的演示在下表登记，用脱敏或虚构数据。

```text
要验证的操作　…，与现版的区别 …
文件与启动方式　…，演示数据依赖 …，视口 …
比较　方案 A …，方案 B …，用 … 判断是否改善
结论　采用 / 待议 / 放弃 …，仍缺的设备证据 …
```

## 按实验打开

| 文件 | 页面标题 |
|------|------|
| [answer-feedback-colors.html](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/preview/answer-feedback-colors.html) | HENU Kit 答题反馈配色预览 |
| [henu-campus-preview.html](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/preview/henu-campus-preview.html) | HENU Kit · 校园线稿 |
| [henu-home-flip-preview.html](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/preview/henu-home-flip-preview.html) | HENU Kit 首页卡片翻转预览 |
| [henu-home-flip-variants.html](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/preview/henu-home-flip-variants.html) | HENU Kit 卡片物理方案对比 |
| [henu-icon-preview.html](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/preview/henu-icon-preview.html) | HENU Kit · 应用图标对比 |
| [henu-leaf-variants.html](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/preview/henu-leaf-variants.html) | HENU Kit · 叶片颜色方案 |
| [henu-longpress-fill-preview.html](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/preview/henu-longpress-fill-preview.html) | HENU Kit 长按填充 A/B 预览 |
| [henu-paper-lift-preview.html](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/preview/henu-paper-lift-preview.html) | HENU Kit 纸片浮起翻转预览 |
| [kit-motion-preview.html](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/preview/kit-motion-preview.html) | HENU Kit 动态轨道预览 |
| [time-easter-egg-preview.html](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/preview/time-easter-egg-preview.html) | HENU Kit · 时间彩蛋橙子预览 |
| [smart-practice/](https://gitee.com/taylorchengitee/Henu-Kit-App/tree/c35ccd377b60946ab8d7606329a42456caa1491f/preview/smart-practice) | 智能刷题预览 |

## 智能刷题原型

在项目根目录启动：

```powershell
python -m http.server 4173 --directory preview
```

打开 <http://127.0.0.1:4173/smart-practice/>。题目依赖 quiz-mobile/data 的本地 JSON 快照，未纳入源码，缺少时不能加载；不要提交原始题库。页面不调用线上写接口，切五种终端只改布局，保留本轮题目状态。

原型验证短练习入口、抽屉选题库、单一主按钮、长解析折叠，以及手机单列/宽屏双栏和 App 安全区。题文支持代码与换行，视觉沿纸白、墨黑、橙色和直角。

默认五题、临时难题启发式、五端布局都是该阶段实验，当前客户端不应照搬。正式难题由后端选，实际默认题数和交互查使用手册；样例既不是离线数据发布渠道，也不替代平台验收。
