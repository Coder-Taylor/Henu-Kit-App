# 声触与钢琴

负责交互反馈、调式和钢琴。Android 已有 21 键、26 调式和 6 段示范，iOS 是否跟进待定。授权记录保留在[素材表](../../android-app/SOUND-CREDITS.md)。

- **Android**　[FeedbackDispatcher](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/FeedbackDispatcher.java)、[FeedbackPolicy](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/FeedbackPolicy.java)、[FeedbackSettings](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/FeedbackSettings.java)、[VibrationSettings](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/VibrationSettings.java)、[KitFeedback](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/KitFeedback.java)、[ScaleNotes](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/ScaleNotes.java)、[PianoBoard](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/PianoBoard.java)、[PianoTheme](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/PianoTheme.java)、[TouchPreferencesScreen](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/app/src/main/java/com/quizcraft/android/TouchPreferencesScreen.java)
- **回归检查**　[FeedbackPolicyCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/checks/FeedbackPolicyCheck.java)、[ScaleNotesCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/checks/ScaleNotesCheck.java)、[PianoThemeCheck](https://gitee.com/taylorchengitee/Henu-Kit-App/blob/18b8e18966bce935031a15c31986d656b92b4b92/android-app/checks/PianoThemeCheck.java)
- **验收**　检查静音、无振动器、多指、连滑、离页停止和旧设置恢复。钢琴示范组合检查覆盖 156 种组合。

## 声触与钢琴模板

同一动作分别开关声音与触感，记录设备能力，避免把硬件差异当成回归。

```text
触发动作 …，声触设置 …，预期次数 …
多指或重复操作 …，离页停止 …，旧调式与曲目下标 …
```

## 不能改乱的偏好顺序

ScaleNotes.MODES 只在末尾追加，slideScale 与 pianoScale 独立。PianoTheme 手选下标加一，0 跟随推荐。演奏计时独立于动画倍率。交互优先级见[手势反馈](../../docs/design/手势动效与反馈.md)。

## 待讨论，未排期

### F-008 声音玩法扩展

从旧开发交接备忘迁入的探索建议，不是新增实施承诺。现有钢琴已支持自由弹奏、滑奏、多指和弦，选项已有同音重弹。

| 待讨论扩展 | 还需确定 |
|---|---|
| 按点按间隔模拟力度 | 触发范围、开关与节流；滑轨速度感应已有 |
| 独立模式划选项滑奏 | 不改答案，不抢切题和选字 |
| 和弦名称提示 | 识别范围与显示位置，保留直接演奏 |
| 点快跑建筑演奏 | 与跳跃/游戏手势分流 |
| 录制与回放演奏 | 保存、容量、清理和离页行为 |

复用 ScaleNotes、FeedbackDispatcher、KitFeedback，遵循声触偏好与设置下标兼容；各项确认后再拆任务。
