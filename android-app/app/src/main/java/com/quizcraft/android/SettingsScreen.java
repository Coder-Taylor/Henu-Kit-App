package com.quizcraft.android;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.view.View;
import android.widget.SeekBar;
import android.widget.ScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Native settings page opened from the secondary menu in 我的. */
public final class SettingsScreen {
    private SettingsScreen() { }

    public static View create(Context context, Runnable close) {
        ScrollView scroll = new ScrollView(context);
        scroll.setBackground(UiKit.blueprint(context));
        LinearLayout page = UiKit.column(context, 16);
        scroll.addView(page, new ScrollView.LayoutParams(-1, -2));

        TextView back = UiKit.mono(context, "‹  我的", 13, UiKit.ACCENT_TEXT);
        back.setOnClickListener(v -> close.run());
        UiKit.pressable(back);
        page.addView(back);
        TextView eyebrow = UiKit.mono(context, "SETTINGS", 11, UiKit.ACCENT_TEXT);
        UiKit.margin(eyebrow, context, 0, 22, 0, 0);
        page.addView(eyebrow);
        TextView title = UiKit.text(context, "设置", 29, UiKit.INK, true);
        UiKit.margin(title, context, 0, 8, 0, 0);
        page.addView(title);
        TextView intro = UiKit.text(context, "调整 HENU Kit 的反馈方式。", 14, UiKit.MUTED, false);
        UiKit.margin(intro, context, 0, 0, 0, 18);
        page.addView(intro);

        LinearLayout card = UiKit.column(context, 16);
        card.setBackground(UiKit.background(UiKit.PAPER_RAISED, UiKit.LINE, 0, 0, context));
        LinearLayout row = UiKit.row(context);
        TextView label = UiKit.text(context, "震动强度", 17, UiKit.INK, true);
        row.addView(label, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView value = UiKit.mono(context, "", 12, UiKit.ACCENT_TEXT);
        row.addView(value);
        card.addView(row);
        SeekBar slider = new SeekBar(context);
        slider.setMax(100);
        slider.setProgress(VibrationSettings.getPercent(context));
        card.addView(slider, new LinearLayout.LayoutParams(-1, UiKit.dp(context, 42)));
        TextView hint = UiKit.text(context, "用于彩蛋反馈和底部导航的触感。设为 0 可关闭震动。", 13, UiKit.MUTED, false);
        card.addView(hint);
        SeekBar.OnSeekBarChangeListener listener = new SeekBar.OnSeekBarChangeListener() {
            private void update(int progress) {
                VibrationSettings.setPercent(context, progress);
                value.setText(progress == 0 ? "关闭" : progress + "%");
            }
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) { update(progress); }
            @Override public void onStartTrackingTouch(SeekBar bar) { }
            @Override public void onStopTrackingTouch(SeekBar bar) {
                VibrationSettings.preview(context);
            }
        };
        slider.setOnSeekBarChangeListener(listener);
        listener.onProgressChanged(slider, slider.getProgress(), false);
        page.addView(card);
        UiKit.revealScale(card, 80);

        LinearLayout soundCard = UiKit.column(context, 12);
        soundCard.setBackground(UiKit.background(UiKit.PAPER_RAISED, UiKit.LINE, 0, 0, context));
        LinearLayout soundRow = UiKit.row(context);
        TextView soundLabel = UiKit.text(context, "声音反馈", 17, UiKit.INK, true);
        soundRow.addView(soundLabel, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView soundToggle = UiKit.mono(context, "", 12, UiKit.ACCENT_TEXT);
        soundRow.addView(soundToggle);
        soundCard.addView(soundRow);
        TextView soundHint = UiKit.text(context,
                "默认关闭。打开后，平板或无震动设备会用轻量提示音补充点击、蓄力和大彩蛋反馈。",
                13, UiKit.MUTED, false);
        soundCard.addView(soundHint);
        Runnable renderSound = () -> soundToggle.setText(
                FeedbackSettings.isSoundEnabled(context) ? "已开启" : "已关闭");
        soundCard.setOnClickListener(v -> {
            FeedbackSettings.setSoundEnabled(context, !FeedbackSettings.isSoundEnabled(context));
            renderSound.run();
            KitFeedback.play(context, KitFeedback.Cue.TAP);
        });
        UiKit.pressable(soundCard);
        renderSound.run();
        page.addView(soundCard);
        UiKit.revealScale(soundCard, 100);

        TextView releaseSection = UiKit.mono(context, "VERSION / CHANGELOG", 11, UiKit.MUTED);
        UiKit.margin(releaseSection, context, 0, 28, 0, 8);
        page.addView(releaseSection);
        LinearLayout releaseCard = UiKit.column(context, 14);
        releaseCard.setBackground(UiKit.background(UiKit.PAPER_RAISED, UiKit.LINE, 0, 0, context));
        LinearLayout versionRow = UiKit.row(context);
        TextView versionLabel = UiKit.text(context, "当前版本", 16, UiKit.INK, true);
        versionRow.addView(versionLabel, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView version = UiKit.mono(context, "v" + BuildConfig.VERSION_NAME, 14, UiKit.ACCENT_TEXT);
        versionRow.addView(version);
        releaseCard.addView(versionRow);
        TextView logTitle = UiKit.text(context, "更新日志", 15, UiKit.INK, true);
        UiKit.margin(logTitle, context, 0, 10, 0, 0);
        releaseCard.addView(logTitle);
        TextView log = UiKit.text(context,
                "• 3.7.000 首页按手机、平板竖屏和横屏自适应布局，主卡显示上次访问模块\n"
                        + "• 小卡片随机抛掷 2～3 圈，中间一圈减速，背面停留后带回弹回正\n"
                        + "• 登录复用 HENU Kit 真实 WebView 页面，沿用 CSRF 和 HttpOnly Cookie 会话\n"
                        + "• 声音反馈单独开关，默认关闭，补充无震动设备的提示\n"
                        + "• 长按 150ms 即进入蓄力，未达到阈值时用小型按下提示\n"
                        + "• FULL ENERGY 完成后双环从外环向外扩散并淡出\n"
                        + "• 长按填充采用分段指数曲线，中心从 30% 透明度起步\n"
                        + "• 每次按下清空上一轮长按状态，避免相邻长按串状态\n"
                        + "• 小恐龙撞墙结束时立即清除长按提示\n"
                        + "• 普通障碍和建筑尺寸扩大随机范围，小恐龙碰撞边界同步\n"
                        + "• 新增 40 个小彩蛋效果，随机效果袋扩展到 99 种\n"
                        + "• 大彩蛋触发长震动，长按满能量和释放分别反馈震动\n"
                        + "• 满能量扩散圈扩大到略大于双击范围，蓄力圈缩小到原来的 7/9\n"
                        + "• 底部导航增加滑动指示条和选中项动画\n"
                        + "• 设置页底部增加项目源码和 GitHub 反馈入口\n"
                        + "• 单击小跳只够越过低矮障碍，填充越多跳得越高\n"
                        + "• 4 秒后触发随机重力橙子雨，橙子之间有碰撞和地板反弹\n"
                        + "• 小橙子支持单击普通跳和长按大跳，反馈同步放大\n"
                        + "• TRY? 使用独立的大圆形触摸区域\n"
                        + "• 震动强度同时映射振幅和时长，滑块松手提供预览\n"
                        + "• 复用普通障碍、像素文字和校园地标碰撞",
                13, UiKit.MUTED, false);
        log.setLineSpacing(UiKit.dp(context, 3), 1f);
        releaseCard.addView(log);
        TextView historyTitle = UiKit.text(context, "历史版本", 15, UiKit.INK, true);
        UiKit.margin(historyTitle, context, 0, 10, 0, 0);
        releaseCard.addView(historyTitle);
        String historyPreviewText =
                "v3.7.000  响应式工作台、真实登录会话、卡片抛掷和声音反馈\n"
                        + "v3.6.001  修复连续双击时彩蛋覆盖层重复和状态叠加\n"
                        + "v3.6.000  长按满能量和释放震动、底栏滑动动画、作者反馈入口\n"
                        + "v3.5.000  扩大障碍随机范围，新增 40 个小彩蛋，大彩蛋长震动\n"
                        + "v3.4.015  建筑物随机大小、小恐龙边界同步、单击小跳保留低障碍通行";
        String historyFullText = historyPreviewText + "\n"
                        + "v3.4.014  单击小跳降低、满能量倍率提高、填充映射更明显\n"
                        + "v3.4.013  分段指数临界点调整到 3/10 并保持速度连续\n"
                        + "v3.4.012  FULL ENERGY 双环扩散、分段指数填充、中心 30% 透明度\n"
                        + "v3.4.011  单一外环、中心透明向外填充、长按状态隔离\n"
                        + "v3.4.010  150ms 长按判定、去掉内圈边界、厚填充呼吸带\n"
                        + "v3.4.009  满能量外环向外扩散并收回，收回更快\n"
                        + "v3.4.008  按下立即显示、指数填充和非对称呼吸\n"
                        + "v3.4.007  缩小双环、改为内外半径 2:1，TRY? 两分钟无动作隐藏\n"
                        + "v3.4.006  统一彩蛋和小恐龙环尺寸，改为 2:1 细环并松手跳跃\n"
                        + "v3.4.005  保留实际蓄力进度，提前松手不再伪造填满\n"
                        + "v3.4.004  橙子弹性、逐个破裂和统一双层能量环\n"
                        + "v3.4.003  修正历史日志展开时重复显示的问题\n"
                        + "v3.4.002  前五个版本条目折叠显示，展开后查看完整历史\n"
                        + "v3.4.001  双层能量环、碰撞橙子雨和森林绿 B 方案\n"
                        + "v3.4.0  放大长按反馈、重力橙子雨、震动强度预览和完整历史日志\n"
                        + "v3.3.9  全局点击反馈、设置页版本信息和小橙子反馈修复\n"
                        + "v3.3.8  增加小橙子游戏、单击跳和长按大跳\n"
                        + "v3.3.7  修复彩蛋叠加层清理和游戏画面冻结\n"
                        + "v3.3.6  增加 TRY? 入口、障碍物碰撞和跑动特效\n"
                        + "v3.3.5  重做碰撞回弹、补跳和轨道物理\n"
                        + "v3.3.4  优化落地粒子、导航触感和校园元素预览\n"
                        + "v3.3.3  优化应用图标与动效表现\n"
                        + "v3.3.2  优化大彩蛋视觉组合\n"
                        + "v3.3.1  优化动效表现\n"
                        + "v3.3.0  优化动效表现\n"
                        + "v3.2.9  增加 20 种小彩蛋效果和大彩蛋样式\n"
                        + "v3.2.8  修正网页首页入口并增加大彩蛋样式\n"
                        + "v3.2.7  首页入口回到原生工作台并增强触感\n"
                        + "v3.2.6  修正首页路由，增加设置与关于页面\n"
                        + "v3.2.5  优化动效与触感\n"
                        + "v3.2.4  增加随机轨道和像素词组彩蛋\n"
                        + "v3.2.3  动态轨道增加台阶、落差和多段起跳\n"
                        + "v3.2.2  修复 WebView 首页路由并调整动态轨道\n"
                        + "v3.2.1  修复自定义动态 View 启动闪退\n"
                        + "v3.2.0  增加墨黑次级卡片和动态轨道\n"
                        + "v3.1.0–v3.1.3  重排原生工作台、卡片和底栏\n"
                        + "v3.0.0–v3.0.9  原生工作台、WebView、安全边界和安装流程重构\n"
                        + "v2.0.0–v2.0.2  初始版本、SplashScreen 和白底图标";
        TextView history = UiKit.text(context, historyPreviewText, 12, UiKit.MUTED, false);
        history.setLineSpacing(UiKit.dp(context, 2), 1f);
        releaseCard.addView(history);
        TextView fullHistory = UiKit.text(context, historyFullText, 12, UiKit.MUTED, false);
        fullHistory.setLineSpacing(UiKit.dp(context, 2), 1f);
        fullHistory.setVisibility(View.GONE);
        releaseCard.addView(fullHistory);
        TextView historyToggle = UiKit.mono(context, "展开全部  ↓", 12, UiKit.ACCENT_TEXT);
        UiKit.margin(historyToggle, context, 0, 4, 0, 0);
        UiKit.pressable(historyToggle);
        historyToggle.setOnClickListener(v -> {
            boolean expanded = fullHistory.getVisibility() == View.VISIBLE;
            if (expanded) {
                fullHistory.setVisibility(View.GONE);
                history.setVisibility(View.VISIBLE);
                historyToggle.setText("展开全部  ↓");
            } else {
                history.setVisibility(View.GONE);
                fullHistory.setVisibility(View.VISIBLE);
                historyToggle.setText("收起历史  ↑");
            }
        });
        releaseCard.addView(historyToggle);
        page.addView(releaseCard);
        UiKit.revealScale(releaseCard, 120);

        TextView contactSection = UiKit.mono(context, "CONTACT / FEEDBACK", 11, UiKit.MUTED);
        UiKit.margin(contactSection, context, 0, 28, 0, 8);
        page.addView(contactSection);
        LinearLayout contactCard = UiKit.column(context, 14);
        contactCard.setBackground(UiKit.background(UiKit.PAPER_RAISED, UiKit.LINE, 0, 0, context));
        TextView contactTitle = UiKit.text(context, "项目源码与反馈", 16, UiKit.INK, true);
        contactCard.addView(contactTitle);
        TextView contactHint = UiKit.text(context, "可以在 GitHub 查看源码、提交反馈或参与改进。", 13, UiKit.MUTED, false);
        contactCard.addView(contactHint);
        TextView githubUrl = UiKit.mono(context, "github.com/Coder-Taylor/Henu-Kit-App", 12, UiKit.ACCENT_TEXT);
        UiKit.margin(githubUrl, context, 0, 4, 0, 0);
        contactCard.addView(githubUrl);
        TextView github = UiKit.button(context, "打开项目 GitHub", false);
        github.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://github.com/Coder-Taylor/Henu-Kit-App"));
            context.startActivity(intent);
        });
        contactCard.addView(github, new LinearLayout.LayoutParams(-1, UiKit.dp(context, 44)));
        page.addView(contactCard);
        UiKit.revealScale(contactCard, 160);
        return scroll;
    }
}
