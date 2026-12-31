# 校园互助

负责互助信息、留言和联系方式交换。两端正式入口走网页，Android 另有原生内测。已接受交换才可展示联系方式。

Android 3.38.000 [内测布局](../../docs/android/开发交接.md#原生模块迁移边界)　首屏可对照条目、紧凑列表、发布优先和类型索引。换版复用当前类型的条目。详情、留言和交换页收起切换栏。

- **Android**　[InternalCampusScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/InternalCampusScreen.java)、[CampusApi](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/CampusApi.java)、[NativeImageInput](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/NativeImageInput.java)
- **iOS / iPadOS**　[WebController](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/WebController.swift)
- **验收**　分别验证未接受、已接受、拒绝，查看双方可见范围。网络结果未知时保留上下文，不自动重发。

Android 3.39.000 列表保留底部换类型、联系簿和发布。处理交换须先打开自己发布的具体条目，再点“查看交换申请”。用两个不同条目确认申请对应所选条目，不能默认取列表第一条。

## 校园互助模板

用测试双方的视角分别写结果。不要在任务中贴联系方式。

```text
角色和交换阶段 …，展示范围 …
操作 …，中断后的处理 …，对方所见 …，不得贴真实号码
```

## 互助接口

| 方法 | 路径 | 当前契约与行为 |
|---|---|---|
| GET | `/api/v1/campus/items?type=...&category=...&q=...` | 列表筛选参数均可选 |
| GET | `/api/v1/campus/items/{item_id}` | 互助/闲置条目详情 |
| GET | `/api/v1/campus/categories` | 分类列表 |
| POST | `/api/v1/campus/items` | 发布字段为 `type/category/title/desc/price/place/deadline/images`，201 返回根级 `item` |
| GET | `/api/v1/campus/contact-book` | 联系簿返回根级 `contact` |
| PUT | `/api/v1/campus/contact-book` | 更新 `{qq,wechat,phone,note}`，`note` 最多 200 字符 |
| POST | `/api/v1/campus/items/{item_id}/messages` | 发送 `{text}`，201 返回根级 `message` |
| GET | `/api/v1/campus/items/{item_id}/exchanges` | 读取联系/交换申请 |
| POST | `/api/v1/campus/items/{item_id}/exchanges` | 创建申请，201 返回根级 `exchange`；channels 仅 `qq/wechat/phone` |
| POST | `/api/v1/campus/items/{item_id}/exchanges/{exchange_id}/respond` | body 为 `decision/channels`，decision 为 `accept/decline`，200 返回 `exchange/item_status` |
| POST | `/api/v1/campus/items/{item_id}/complete` | 200 返回 `item_id` 和 `status:"done"` |

成功按端点读取根级 item/contact/message/exchange 等字段。图片为 content_type/data 纯 Base64，最多 6 张；原契约记录的单张限制是解码前 2 MiB，联调时与服务端复核。联系快照只在交换接受后返回给双方，不能提前展示私人号码。

Campus 当前链路没有通用服务端幂等承诺；客户端阻止重复点击，提交结果未知时不自动重放创建、留言或交换申请。仅添加 header 不能证明已经去重。
