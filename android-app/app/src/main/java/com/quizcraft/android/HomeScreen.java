package com.quizcraft.android;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Native HENU Kit home. It is a fixed launcher, not a second website feed. */
public final class HomeScreen {
    public interface Listener { void open(String path); }

    private HomeScreen() { }

    /**
     * Keep the landing page intentionally quiet. One brand line, one useful
     * question, and five large touch targets are easier to scan than a second
     * copy of the website hero section.
     */
    public static View create(Context context, Listener listener) {
        LinearLayout page = UiKit.column(context, 16);
        page.setBackground(UiKit.blueprint(context));

        LinearLayout brand = UiKit.row(context);
        TextView logo = UiKit.text(context, "HENUKIT", 25, UiKit.INK, true);
        brand.addView(logo, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView menu = UiKit.mono(context, "☰", 22, UiKit.INK);
        menu.setGravity(Gravity.CENTER);
        menu.setContentDescription("打开我的");
        menu.setOnClickListener(v -> listener.open("/account"));
        UiKit.pressable(menu);
        brand.addView(menu, new LinearLayout.LayoutParams(UiKit.dp(context, 44), UiKit.dp(context, 44)));
        page.addView(brand, new LinearLayout.LayoutParams(-1, UiKit.dp(context, 48)));

        // Keep the working set close to the brand bar. The old centered group
        // created two large empty slabs on tall phones.
        LinearLayout modules = UiKit.column(context, 0);
        modules.setGravity(Gravity.TOP);
        modules.setPadding(0, UiKit.dp(context, 26), 0, 0);
        page.addView(modules, new LinearLayout.LayoutParams(-1, 0, 1f));

        TextView prompt = UiKit.text(context, "今天用什么？", 29, UiKit.INK, true);
        UiKit.margin(prompt, context, 0, 0, 0, 14);
        modules.addView(prompt);

        addFeaturedModule(modules, context, "01", "智能刷题", "进入题库  →", "/practice", listener);

        LinearLayout firstRow = UiKit.row(context);
        addModule(firstRow, context, "02", "资料库", "/library", listener, true);
        addModule(firstRow, context, "03", "美食榜", "/food", listener, false);
        LinearLayout.LayoutParams firstRowParams = new LinearLayout.LayoutParams(-1, UiKit.dp(context, 126));
        firstRowParams.topMargin = UiKit.dp(context, 8);
        modules.addView(firstRow, firstRowParams);

        LinearLayout secondRow = UiKit.row(context);
        secondRow.setId(R.id.lastCardRow);
        addModule(secondRow, context, "04", "校园互助", "/campus", listener, true);
        addModule(secondRow, context, "05", "求职雷达", "/career", listener, false);
        LinearLayout.LayoutParams secondRowParams = new LinearLayout.LayoutParams(-1, UiKit.dp(context, 126));
        secondRowParams.topMargin = UiKit.dp(context, 8);
        modules.addView(secondRow, secondRowParams);

        UiKit.reveal(prompt, 40);
        return page;
    }

    private static void addFeaturedModule(LinearLayout page, Context context, String index, String title,
                                          String action, String path, Listener listener) {
        FrameLayout card = new FrameLayout(context);
        card.setBackground(UiKit.background(UiKit.PAPER_RAISED, UiKit.LINE, 0, 0, context));
        TextView watermark = watermark(context, "PRACT.", 24);
        card.addView(watermark, watermarkParams(context, 8, 8));
        LinearLayout content = UiKit.column(context, 14);
        content.setGravity(Gravity.TOP);
        FrameLayout.LayoutParams contentParams = new FrameLayout.LayoutParams(-1, -1);
        contentParams.bottomMargin = UiKit.dp(context, 44);
        card.addView(content, contentParams);
        TextView indexView = UiKit.mono(context, index, 10, UiKit.MUTED);
        content.addView(indexView);
        TextView titleView = UiKit.text(context, title, 25, UiKit.INK, true);
        UiKit.margin(titleView, context, 0, 8, 0, 0);
        content.addView(titleView);

        LinearLayout actionBand = UiKit.row(context);
        actionBand.setGravity(Gravity.CENTER_VERTICAL);
        actionBand.setPadding(UiKit.dp(context, 14), 0, UiKit.dp(context, 14), 0);
        actionBand.setBackgroundColor(UiKit.ACCENT);
        TextView actionView = UiKit.mono(context, action, 11, UiKit.INK);
        actionBand.addView(actionView, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView arrow = UiKit.mono(context, "→", 18, UiKit.INK);
        actionBand.addView(arrow, new LinearLayout.LayoutParams(UiKit.dp(context, 24), -2));
        FrameLayout.LayoutParams actionParams = new FrameLayout.LayoutParams(-1, UiKit.dp(context, 44),
                Gravity.BOTTOM);
        card.addView(actionBand, actionParams);
        card.setOnClickListener(v -> listener.open(path));
        UiKit.pressable(card);
        page.addView(card, new LinearLayout.LayoutParams(-1, UiKit.dp(context, 150)));
        UiKit.revealScale(card, 90);
    }

    private static void addModule(LinearLayout row, Context context, String index, String title,
                                  String path, Listener listener, boolean first) {
        FrameLayout card = new FrameLayout(context);
        boolean dark = "05".equals(index);
        card.setBackground(UiKit.background(dark ? UiKit.INK : UiKit.PAPER_RAISED,
                dark ? UiKit.INK : UiKit.LINE, 0, 0, context));
        String watermarkText = "02".equals(index) ? "LIB."
                : "03".equals(index) ? "FOOD"
                : "04".equals(index) ? "CAMP." : "CAREER";
        TextView watermark = watermark(context, watermarkText, 24,
                dark ? UiKit.PAPER_RAISED : UiKit.INK);
        card.addView(watermark, watermarkParams(context, 8, 8));
        LinearLayout content = UiKit.column(context, 12);
        content.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(content, new FrameLayout.LayoutParams(-1, -1));
        TextView indexView = UiKit.mono(context, index, 10, dark ? UiKit.PAPER : UiKit.MUTED);
        content.addView(indexView);
        LinearLayout titleLine = UiKit.row(context);
        TextView titleView = UiKit.text(context, title, 18, dark ? UiKit.PAPER_RAISED : UiKit.INK, true);
        titleLine.addView(titleView, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView arrow = UiKit.mono(context, "→", 18, UiKit.ACCENT);
        titleLine.addView(arrow, new LinearLayout.LayoutParams(UiKit.dp(context, 24), -2));
        content.addView(titleLine);
        card.setOnClickListener(v -> listener.open(path));
        UiKit.pressable(card);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -1, 1f);
        int gap = UiKit.dp(context, 6);
        if (first) params.rightMargin = gap;
        else params.leftMargin = gap;
        row.addView(card, params);
        if (first) UiKit.revealFromRight(card, 140); else UiKit.reveal(card, 180);
    }

    private static TextView watermark(Context context, String value, float sizeSp) {
        return watermark(context, value, sizeSp, UiKit.INK);
    }

    private static TextView watermark(Context context, String value, float sizeSp, int color) {
        TextView view = UiKit.mono(context, value, sizeSp, color);
        view.setSingleLine(true);
        view.setGravity(Gravity.TOP | Gravity.RIGHT);
        view.setIncludeFontPadding(false);
        view.setAlpha(0.035f);
        view.setLetterSpacing(0.04f);
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return view;
    }

    private static FrameLayout.LayoutParams watermarkParams(Context context, int rightDp, int topDp) {
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.RIGHT);
        params.rightMargin = UiKit.dp(context, rightDp);
        params.topMargin = UiKit.dp(context, topDp);
        return params;
    }
}
