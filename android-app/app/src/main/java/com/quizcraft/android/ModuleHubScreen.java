package com.quizcraft.android;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Native module chooser used by the Learning and Campus tabs. */
public final class ModuleHubScreen {
    public interface Listener { void open(String path); }

    private ModuleHubScreen() { }

    public static View create(Context context, Module module, Listener listener) {
        LinearLayout page = UiKit.column(context, 16);
        page.setBackground(UiKit.blueprint(context));
        String learning = module == Module.LEARNING ? "LEARNING" : "CAMPUS";
        TextView eyebrow = UiKit.mono(context, learning, 11, UiKit.ACCENT_TEXT);
        page.addView(eyebrow);
        TextView title = UiKit.text(context, module == Module.LEARNING ? "学习" : "校园", 29, UiKit.INK, true);
        UiKit.margin(title, context, 0, 10, 0, 0);
        page.addView(title);
        TextView subtitle = UiKit.text(context, module == Module.LEARNING ? "把资料和练习放在同一个入口。" : "从校园生活中找到有用的信息。", 14, UiKit.MUTED, false);
        UiKit.margin(subtitle, context, 0, 0, 0, 18);
        page.addView(subtitle);

        if (module == Module.LEARNING) {
            add(page, context, "L-01", "LIB.", "资料库", "课程资料、搜索、阅读和下载", "/library", listener, false, 80);
            add(page, context, "L-02", "PRACT.", "智能刷题", "题库、组卷、收藏、数据和排行榜", "/practice", listener, true, 130);
        } else {
            add(page, context, "C-01", "FOOD", "美食榜", "看看校园里大家正在吃什么", "/food", listener, false, 80);
            add(page, context, "C-02", "HELP", "校园互助", "发布、发现和处理校园信息", "/campus", listener, false, 130);
            add(page, context, "C-03", "CAREER", "求职雷达", "岗位扫描与求职工具", "/career", listener, true, 180);
        }
        return page;
    }

    private static void add(LinearLayout page, Context context, String index, String watermarkText,
                            String title, String desc, String path, Listener listener,
                            boolean emphasized, long delay) {
        FrameLayout card = new FrameLayout(context);
        if (emphasized) card.setId(R.id.lastCardRow);
        card.setBackground(UiKit.background(UiKit.PAPER_RAISED, UiKit.LINE, 0, 0, context));

        TextView watermark = UiKit.mono(context, watermarkText, watermarkText.length() > 5 ? 22 : 27,
                UiKit.INK);
        watermark.setSingleLine(true);
        watermark.setIncludeFontPadding(false);
        watermark.setGravity(Gravity.TOP | Gravity.RIGHT);
        watermark.setAlpha(0.035f);
        watermark.setLetterSpacing(0.04f);
        FrameLayout.LayoutParams watermarkParams = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.RIGHT);
        watermarkParams.topMargin = UiKit.dp(context, 10);
        watermarkParams.rightMargin = UiKit.dp(context, 12);
        card.addView(watermark, watermarkParams);

        View marker = new View(context);
        marker.setBackgroundColor(emphasized ? UiKit.INK : UiKit.ACCENT);
        FrameLayout.LayoutParams markerParams = new FrameLayout.LayoutParams(UiKit.dp(context, 3), UiKit.dp(context, 28));
        // Keep the rule to the left of the index text. The card content starts
        // at 18dp, so using the same inset made the rule run through C-01/L-01.
        markerParams.leftMargin = UiKit.dp(context, 8);
        markerParams.topMargin = UiKit.dp(context, 18);
        card.addView(marker, markerParams);

        LinearLayout content = UiKit.column(context, 18);
        FrameLayout.LayoutParams contentParams = new FrameLayout.LayoutParams(-1, -1);
        if (emphasized) contentParams.bottomMargin = UiKit.dp(context, 44);
        card.addView(content, contentParams);
        LinearLayout top = UiKit.row(context);
        TextView code = UiKit.mono(context, index, 10, emphasized ? UiKit.INK : UiKit.ACCENT_TEXT);
        top.addView(code, new LinearLayout.LayoutParams(0, -2, 1f));
        if (!emphasized) {
            TextView arrow = UiKit.mono(context, "→", 17, UiKit.ACCENT_TEXT);
            top.addView(arrow, new LinearLayout.LayoutParams(UiKit.dp(context, 24), -2));
        }
        content.addView(top);
        TextView heading = UiKit.text(context, title, 22, UiKit.INK, true);
        UiKit.margin(heading, context, 0, 8, 0, 0);
        content.addView(heading);
        TextView description = UiKit.text(context, desc, 13, UiKit.MUTED, false);
        content.addView(description);
        if (emphasized) {
            LinearLayout actionBand = UiKit.row(context);
            actionBand.setGravity(Gravity.CENTER_VERTICAL);
            actionBand.setPadding(UiKit.dp(context, 14), 0, UiKit.dp(context, 14), 0);
            actionBand.setBackgroundColor(UiKit.ACCENT);
            TextView action = UiKit.mono(context, "进入模块  /  OPEN", 10, UiKit.INK);
            actionBand.addView(action, new LinearLayout.LayoutParams(0, -2, 1f));
            TextView actionArrow = UiKit.mono(context, "→", 17, UiKit.INK);
            actionBand.addView(actionArrow, new LinearLayout.LayoutParams(UiKit.dp(context, 24), -2));
            FrameLayout.LayoutParams actionParams = new FrameLayout.LayoutParams(-1, UiKit.dp(context, 44),
                    Gravity.BOTTOM);
            card.addView(actionBand, actionParams);
        } else {
            TextView action = UiKit.mono(context, "进入模块  /  OPEN", 10, UiKit.ACCENT_TEXT);
            UiKit.margin(action, context, 0, 8, 0, 0);
            content.addView(action);
        }

        card.setOnClickListener(v -> listener.open(path));
        UiKit.pressable(card);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, UiKit.dp(context, 150));
        cardParams.bottomMargin = UiKit.dp(context, 12);
        page.addView(card, cardParams);
        if (delay == 80) UiKit.revealFromRight(card, delay);
        else if (emphasized) UiKit.revealScale(card, delay);
        else UiKit.reveal(card, delay);
    }
}
