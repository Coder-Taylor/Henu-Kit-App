# 账号与登录

负责登录注册、身份切换、退出和账户服务。Android 正式页与内测账户页退出方式不同，iOS 登录使用网页。各功能在开始操作时绑定身份。

Android 3.38.000 [内测布局](../../docs/android/开发交接.md#原生模块迁移边界)　内测总览可切换页签、网格、通知优先与列表。底部直达通知、工单、安全。未登录只显示入口和登录提示，不展示个人数据。

- **Android**　[SessionValues](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/SessionValues.java)、[AppSession](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/AppSession.java)、[NativeAuthClient](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/NativeAuthClient.java)、[NativeLoginScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/NativeLoginScreen.java)、[AccountScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/AccountScreen.java)、[InternalAccountScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/InternalAccountScreen.java)、[AccountApi](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/AccountApi.java)
- **iOS / iPadOS**　[API](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/API.swift)、[WebController](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/WebController.swift)、[App](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/ios-app/HENUKit/App.swift)
- **验收**　游客、登录、过期、切换和断网退出逐项核对原生与网页。用原账号重登后应可继续，切换后不能看到上一人的草稿与消息。

B-007（Android 3.39.000）总览把重复入口合到一处。速览款两列用外边距分隔，检查平板上方四个标题和末行安全设置能否完整显示。已登录时从账户待办进通知，游客可见登录提示。打开通知后，系统返回和标题栏返回都应先回总览，再回内测目录。

## 账号与登录模板

分开记录本机与网页状态。只填身份类别，不贴 Cookie、验证码或账号。

```text
端 / 正式或内测 …，切换前后身份类别 …
本机清理 …，服务端撤销 …，网页状态 …，过期或失败提示 …
```

## 退出与撤销

**待核实**　[IL6WT8](https://gitee.com/taylorchengitee/Henu-Kit-App/issues/IL6WT8) 暂缓。iOS 1.4 已补重新登录和退出提示，未改助手前置校验。iOS 会尝试两次服务端请求，未送达也清本地并提示。2026-12-29 游客退出观察到 logout 200、revoke 401，iOS 将后者视为会话已不存在。

## 登录与会话

认证基址为 `https://henukit.cn/account-auth`。表单 POST 使用 `application/x-www-form-urlencoded`、`Accept: application/json`、`X-Henukit-Form-Response: status`。

1. 用相应 flow 的 bootstrap 获取 `data.flow/csrf_token`，token 至少 32 字符，只留在 client 内存。换 flow 重新取；403 表示流程过期。
2. 认证表单以 HTTP 204 判成功，等待 Set-Cookie 写入共享 CookieManager 后继续。注册或重置后回登录页。
3. 登录成功由隐藏 WebView 打开 `/api/v1/auth/login?return_to=/account&client=android`，完成门户交换，再查 `/api/v1/session`。表单成功不能代替 Portal 登录完成。

| 方法 | 路径 | 表单字段 | 目的 |
|---|---|---|---|
| GET | `/account-auth/account/bootstrap?flow=login` | 无 | 获取登录 flow 与 CSRF token |
| GET | `/account-auth/account/bootstrap?flow=register` | 无 | 获取注册 flow 与 CSRF token |
| GET | `/account-auth/account/bootstrap?flow=recover` | 无 | 获取找回密码 flow 与 CSRF token |
| POST | `/account-auth/login/code` | `csrf_token`, `email`, `return_to=/account` | 发送登录验证码 |
| POST | `/account-auth/login/password` | `csrf_token`, `email`, `password`, `return_to=/account` | 密码登录 |
| POST | `/account-auth/login/verify` | `csrf_token`, `email`, `code`, `return_to=/account` | 验证码登录 |
| POST | `/account-auth/register/code` | `csrf_token`, `email`, `return_to=/account` | 发送注册验证码 |
| POST | `/account-auth/register` | `csrf_token`, `display_name`, `email`, `code`, `password`, `return_to=/account` | 创建账户 |
| POST | `/account-auth/recover/code` | `csrf_token`, `email` | 发送密码找回验证码 |
| POST | `/account-auth/recover` | `csrf_token`, `email`, `code`, `password` | 重置密码 |

session 的根级字段为 `user_id/display_name/expires_at`：200 表示已认证，401 表示会话无效；Android 兼容把 403 当匿名，网络或解析失败为 UNAVAILABLE，保留上次展示缓存。兼容字段不等于服务端契约，session 不提供邮箱；显示名也不是实时账户详情。

优先用 WebView 查询 session，普通 HTTP 对 HttpOnly Cookie 的读取依赖系统实现。正式账户退出只清本地；内测账户页请求 Portal logout、尽力 Core revoke，再清本地。普通撤销为 `{"all_sessions":false}`，不能据此宣称所有已签发 Cookie 立即失效。

认证表单只接受校园邮箱，缺域名时补 `@henu.edu.cn`，验证码为 6 位。官方密码规则是 10–128 个 Unicode code point，显示名最多 80 字；最终由服务端校验，不能擅自 trim 密码。`EMAIL_CODE_LOGIN_REQUIRED` 改用验证码，`ACCOUNT_ALREADY_REGISTERED` 提示已注册，`DEPENDENCY_UNAVAILABLE` 提示依赖异常。精确频控和错误状态仍需联调。

## 账户服务

| 方法 | 路径 | 当前契约与行为 |
|---|---|---|
| GET | `/api/v1/account/summary` | 获取账户总览，成功保留 `data` envelope |
| GET | `/api/v1/account/points?limit=20&cursor=...` | 每页 20 条；cursor 非空、最多 512 字符且不得有首尾空格 |
| GET | `/api/v1/account/membership` | 读取会员状态 |
| GET、POST | `/api/v1/account/membership-orders` | 读取订单；创建发 `{}`，201 返回 `data.order` 与可选 `checkout_url` |
| GET | `/api/v1/account/notifications` | 获取通知 |
| POST | `/api/v1/account/notifications/{notification_id}/read` | 标记已读，只需 `Idempotency-Key`，无 body，成功 200 |
| GET | `/api/v1/account/tickets` | 获取工单 |
| GET | `/api/v1/account/tickets/{ticket_id}` | 读取单个工单 |
| POST | `/api/v1/account/tickets` | body 为 `title/category/body`，成功 201 |
| POST | `/api/v1/account/tickets/{ticket_id}/follow-ups` | body 为 `body/expected_version`，成功 200，409 后重新读取版本 |
| GET | `/api/v1/session` | 有效 Portal Session 返回 200，无效、缺失或过期为 401 |
| POST | `/api/v1/session/logout` | 清除 Portal Cookie并返回 `{"status":"signed_out"}` |
| POST | `/account-auth/api/v1/sessions/revoke` | 登出后尽力撤销 Core Session，普通退出 body 为 `{"all_sessions":false}` |

通知、工单和订单的 key 为 8–200 字符，匹配 `[A-Za-z0-9._:-]+`。订单二维码或 checkout URL 只表示待支付。安全表单另需 Core Session、Cookie、CSRF 和 `flow=security`；改密字段为 `csrf_token/email/code/current_password/new_password`，成功 204，不能仅凭 Portal Cookie 调用。
