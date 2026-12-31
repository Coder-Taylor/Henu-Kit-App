# 反馈工单

负责设置页意见反馈与工单回执。Android 客户端连接本仓库[反馈服务](../../server/README.md)，iOS 同等入口待核实。题目问题交给[难度与纠错](../难度与纠错/README.md)。

- **Android**　[FeedbackForm](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/FeedbackForm.java)、[FeedbackApi](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/FeedbackApi.java)、[FeedbackMailComposer](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/FeedbackMailComposer.java)、[SettingsScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/java/com/quizcraft/android/SettingsScreen.java)
- **验收**　在测试环境验证必填条件、节流和保存结果。未配置邮件服务时仍以落盘回执判断。

## 反馈工单模板

测试工单只记录回执是否存在。邮件没发出时另查落盘结果。

```text
反馈类别 …，位置和字段 …，期望 …
响应码 …，保存结果 …，是否收到回执 …，不要粘贴联系方式
```

## 设置反馈接口

应用反馈独立于题内纠错。POST `http://47.94.146.53/api/feedback.php`，JSON，无登录 Cookie，按来源 20 秒节流、body 最大 128 KiB。部署见[反馈服务](../../server/README.md#部署与同机服务)。

Android 的[明文访问配置](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/c35ccd377b60946ab8d7606329a42456caa1491f/android-app/app/src/main/res/xml/network_security_config.xml)仅允许该 IP。即使[安装包改用 HTTPS](../安装与更新/README.md#f-015-自有域名下载)，设置反馈仍依赖这项配置。移除前需单独迁移反馈接口，并在测试环境核对提交和回执。

| 输入 | 约束 |
|---|---|
| feedback_type | bug / suggestion / ui，必填 |
| location | home / practice_entry / practice_question / bank_picker / chapter_picker / answer_sheet / favorites / settings / ranking / other，必填 |
| current_state / desired_state | 必填，各最多 6000 字符 |
| other_location | location=other 时必填，最多 200 字符 |
| details / other_detail | details 为 animation/vibration/sound/layout/dialog/logic 数组；补充最多 600 字符 |
| contact / app_version / device | 可选，分别最多 200/40/300 字符；版本取当前安装包 |

2xx 且 ok=true 才成功，保留 ticket_id；email_sent=false 仍表示工单已保存。400 为无效 JSON，405 为错误方法，413 超体积，422 校验失败，429 过频，500 保存失败。OPTIONS 204 不创建工单。
