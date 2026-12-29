# 求职雷达

负责求职偏好、简历分析与岗位信息。两端正式入口走网页，Android 原生实现仅用于内测。会员身份由账号服务判定。

- **Android**　[InternalCareerScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/InternalCareerScreen.java)、[CareerApi](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/CareerApi.java)、[InternalFilePicker](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/InternalFilePicker.java)
- **iOS / iPadOS**　[WebController](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/ios-app/HENUKit/WebController.swift)
- **验收**　分别检查未登录、无会员、会员和依赖异常。用虚构简历验证格式、大小、任务进度和失败后重试。

## 求职雷达模板

在测试环境用虚构简历复核权限和任务状态，记录错误类别即可。

```text
身份类别与权限响应 …，测试文件类型和字节数 …
任务状态变化 …，取消 / 失败后的显示 …，不得提交简历原文
```

## 求职接口

| 方法 | 路径 | 当前契约与行为 |
|---|---|---|
| GET | `/api/v1/career/profile` | 读取求职画像 |
| PUT | `/api/v1/career/profile` | JSON 更新画像；只有显式 PUT 才保存 |
| POST | `/api/v1/career/profile/extractions` | multipart 上传简历，字段 `file`，成功读取根级 `extraction` |
| GET | `/api/v1/career/profile/extractions/{extraction_id}` | 按 queued/running/completed/failed 轮询解析状态 |
| POST | `/api/v1/career/searches` | 创建搜索，JSON body 为 `{profile:...}`，带稳定幂等键 |
| GET | `/api/v1/career/searches` | 查询搜索历史 |
| GET | `/api/v1/career/searches/{search_id}` | 查询单次搜索详情/状态 |
| POST | `/api/v1/career/profile/suifications` | **正式路径就是此拼写**；body 为 `resume_text`，返回临时 draft，不保存画像 |

所有读写和上传都检查 Lifetime 会员：匿名 401，免费用户 403 lifetime_required，会员依赖异常 503 membership_unavailable。简历为 PDF/DOCX/TXT，最大 10 MiB；multipart 的 file 上传后轮询 queued/running/completed/failed，上传不要求幂等键。suifications 是现有正式拼写，返回 draft，只有显式 PUT profile 才保存。成功字段在根级，错误为嵌套 error；不记录简历、签名地址或 Cookie。
