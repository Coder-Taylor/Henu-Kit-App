# 美食榜

负责榜单、帖子、菜品图片及编辑。两端正式入口走网页，Android 设置内测有原生实现，发帖会公开。

Android 3.38.000 [内测布局](../../docs/android/开发交接.md#原生模块迁移边界)　首屏可切换图文榜单、文字速览、校区聚焦与价格索引。换版复用已载入的同校区帖子，切校区重新加载。底部可打开我的帖子或发布表单。

- **Android**　[InternalFoodScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/InternalFoodScreen.java)、[FoodApi](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/FoodApi.java)、[NativeImageInput](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/NativeImageInput.java)
- **iOS / iPadOS**　[WebController](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/WebController.swift)
- **验收**　用测试数据检查校区筛选、保留或移除旧图、重复点按和编辑冲突。冲突后重读版本，不能覆盖他人编辑。

## B-008 美食榜缩略图

3.38.002 的经典款在照片返回前显示整块纸色，失败后仍留空。Android 3.39.000 已修。榜单操作集中在底栏，经典款左侧 86 dp。无图、等待和失败都显示校区底色与碗筷，成功后原位裁切。聚焦款共用同一加载逻辑，速览和索引不请求缩略图。

验收时对照同一卡片的标题、校区与点评位置。慢网时换款、换校区、返回，旧图不能盖到新条目上。保留旧图按服务端位置，空地址也不能改变编辑时的位置。实测见[回归清单](../../docs/android/回归清单.md#本轮证据)。

## 美食榜模板

在测试环境用同一帖子模拟两次编辑，记录旧图保留和版本冲突。

```text
校区和分档 …，图片数量与保留位置 …
创建或编辑结果 …，遇到旧版本时 …，是否重复发布 …
```

## 美食接口

| 方法 | 路径 | 当前契约与行为 |
|---|---|---|
| GET | `/api/v1/food/posts?campus=...` | 帖子列表，`campus` 可选 |
| GET | `/api/v1/food/posts/{post_id}` | 帖子详情 |
| GET | `/api/v1/food/posts/mine` | 当前用户投稿，需要 Portal Session；不能被当作详情 ID |
| GET | `/api/v1/food/venues?campus=...` | 场所聚合，`campus` 必填 |
| GET | `/api/v1/food/posts/{post_id}/images/{position}` | 图片读取，使用响应中带摘要 `v` 的 URL |
| GET | `/api/v1/food/posts/{post_id}/edit` | 登录后读取编辑表单和 `version` |
| POST | `/api/v1/food/posts` | 登录后创建，成功即公开，不套用投稿审核状态 |
| PUT | `/api/v1/food/posts/{post_id}` | 完整替换更新，需乐观锁和保留图片位置 |

创建必填 `venue_name/campus/tier/review_text`，可选 `price_reference/hours_reference`；campus 取 `minglun/jinming/longzihu`，tier 取 `hang/top/elite/npc/bad`，dishes 最多 6 项。图片最多 6 张，每张解码后不超过 2 MiB，JPEG/PNG/WebP，对象为 content_type/data，纯 Base64 不含 data URL 前缀。

编辑先取 version 与旧图 position，更新带 `expected_version/retained_image_positions`；全删旧图传 []，409 后重读。创建成功即公开；key 为 8–200 字符，成功字段在根级，错误为嵌套 error。
