# 资料库

负责资料搜索、筛选、下载、预览与投稿。Android 正式入口走网页，设置内测走原生。iOS 1.4 测试包提供原生资料库，投稿仍走网页。

- **Android**　[InternalLibraryScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/InternalLibraryScreen.java)、[LibraryApi](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/LibraryApi.java)、[LibraryDownloader](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/LibraryDownloader.java)、[LibraryUploadClient](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/LibraryUploadClient.java)
- **iOS / iPadOS**　[Library](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/Library.swift)、[LibraryPages](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/LibraryPages.swift)、[API](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/API.swift)、[Checks](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/Checks.swift)
- **验收**　同组关键词、科目简称与筛选条件核对两端。再测取消、不完整文件、断网重开、已下载文件和旧 PPT。

## Android 内测列表

3.38.000 起目录按科目稳定分配 13 种浅色底，文字保留科目、格式、标题与下载量。列表不请求封面。打开单份详情后才加载图片，保留失败重试。底部可对比经典、速览、聚焦、索引，换版不清空关键词和科目。正式网页与 iOS 的列表展示另验。

## 资料库模板

结果写回原任务。复核 [B-002](#b-002-大文件下载) 时记录字节数，分别测试超限与限内文件。搜索问题用相同关键词、简称和筛选条件。

```text
平台 / 版本 / 入口　Android 正式网页、内测原生或 iOS 原生 …
检索　关键词和筛选 …，预期命中 …，实际 …，另一端差异 …
下载　系统与网络 …，目录字节数 …，读取量或报错阶段 …，对照文件 …
验收　完成或取消后的文件状态 …，重开 / 离线预览 …，未测 …
```

## iOS 下载与预览

iOS 缓存上次目录，下载只跟随已知存储域并核对 fileSize。MD/TXT 在应用内读，其他类型用系统预览。模拟器已打开 PDF、DOCX、PPTX、MD、TXT，已测取消与截断。贡献榜走 API.contributors，Android 的目录和上传分别由 LibraryApi、LibraryUploadClient 负责。

## B-002 大文件下载

Android 内测待复现。[任务交接](../../docs/shared/当前工作与交接.md#待核实缺陷)只跟踪认领和状态。2026-12-29 的目录共 636 份，抽查 7 份大小相符。最大一份 103,993,926 字节，LibraryDownloader 对声明和实际读取量均设 100,000,000 字节上限。

- 复核：进入设置内测原生资料库，确认条目仍在且经过该下载器，记录系统/版本、文件大小、结果和错误提示；再下载上限内文件对照。与正式网页入口分开。
- 完成条件：明确是否受限，提示能否说明原因和下一步。复现后关联 Issue，未复现写条件；是否调整上限仍待决定。

## 资料接口

| 方法 | 路径 | 当前契约与行为 |
|---|---|---|
| GET | `/api/v1/library/courses` | 获取科目列表 |
| GET | `/api/v1/library/materials` | **不得携带查询参数**；读取完整目录后在客户端筛选 `type/subject/q`。响应为顶层 `materials` 和 `statistics` |
| GET | `/api/v1/library/material-counts` | 同样拒绝所有查询参数 |
| GET | `/api/v1/library/materials/{material_id}` | 读取资料详情 |
| GET | `/api/v1/library/leaderboard` | 读取贡献榜 |
| GET | `/api/v1/library/materials/{material_id}/cover` | 公开封面代理，支持 ETag/304，使用返回的 `coverUrl`，上限 2 MiB |
| GET | `/api/v1/library/materials/{material_id}/download` | 公开下载，返回 303 `Location`；随后对受验证的短期 OSS URL 发 GET，不读取 JSON |
| POST | `/api/v1/library/submissions/upload-intents` | 登录后申请上传，201 的 `data` 返回 `submission/upload_url/upload_method/upload_headers/expires_at` |
| POST | `/api/v1/library/submissions/{submission_id}/finalize` | 文件上传完成后以 `{sha256,byte_size}` 完成投稿 |
| GET | `/api/v1/library/submissions/mine` | 查询我的投稿 |
| POST | `/api/v1/library/submissions/{submission_id}/withdraw` | body 必须包含 `{version}` |

投稿字段为 `subject/material_type/title/original_filename/content_type/byte_size/sha256/attribution_mode/attribution_role/source_type/source_note/license_status`，确认 `no_pii_confirmed/copyright_confirmed=true`；`year/college/public_display_name` 按规则可选。扩展名支持 PDF/PPT/PPTX/DOCX/MD/TXT/ZIP，上限 100,000,000 字节。按意向的 PUT 方法和 upload_headers 上传原始字节，再 finalize；签名 URL 不持久化或写日志。创建和完成使用各自的稳定 key（8–200 字符），撤回携带 version。Android 下载器的同量级上限另有 [B-002](#b-002-大文件下载) 待设备核实，不能混同上传限制。
