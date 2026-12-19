package com.quizcraft.android;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Responsive native HENU Kit workbench. */
public final class HomeScreen {
    public interface Listener { void open(String path); }

    private HomeScreen() { }

    public static View create(Context context, Listener listener) {
        FrameLayout page = new FrameLayout(context);
        page.setBackground(UiKit.blueprint(context));
        boolean tablet = isTablet(context);
        boolean landscape = context.getResources().getConfiguration().orientation
                == Configuration.ORIENTATION_LANDSCAPE;
        if (tablet && landscape) page.addView(buildLandscape(context, listener), new FrameLayout.LayoutParams(-1, -1));
        else page.addView(buildPortrait(context, listener, tablet), new FrameLayout.LayoutParams(-1, -1));
        return page;
    }

    private static View buildPortrait(Context context, Listener listener, boolean tablet) {
        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        FrameLayout viewport = new FrameLayout(context);
        scroll.addView(viewport, new ScrollView.LayoutParams(-1, -2));
        int widthDp = Math.round(context.getResources().getDisplayMetrics().widthPixels
                / context.getResources().getDisplayMetrics().density);
        int canvasWidth = tablet ? Math.min(760, widthDp - 64) : Math.max(280, widthDp - 32);
        LinearLayout canvas = new LinearLayout(context);
        canvas.setOrientation(LinearLayout.VERTICAL);
        canvas.setPadding(0, UiKit.dp(context, tablet ? 28 : 18), 0, UiKit.dp(context, 28));
        viewport.addView(canvas, new FrameLayout.LayoutParams(UiKit.dp(context, canvasWidth), -2,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL));
        buildHomeContent(canvas, context, listener, tablet, false);
        return scroll;
    }

    private static View buildLandscape(Context context, Listener listener) {
        LinearLayout shell = new LinearLayout(context);
        shell.setOrientation(LinearLayout.HORIZONTAL);
        shell.setClipChildren(false);
        LinearLayout rail = new LinearLayout(context);
        rail.setOrientation(LinearLayout.VERTICAL);
        rail.setPadding(UiKit.dp(context, 22), UiKit.dp(context, 26), UiKit.dp(context, 18), UiKit.dp(context, 20));
        rail.setBackgroundColor(UiKit.PAPER_RAISED);
        rail.addView(UiKit.text(context, "HENU  KIT", 22, UiKit.INK, true), new LinearLayout.LayoutParams(-1, UiKit.dp(context, 50)));
        TextView marker = UiKit.mono(context, "WORKBENCH / 01", 10, UiKit.ACCENT_TEXT);
        UiKit.margin(marker, context, 0, 6, 0, 32);
        rail.addView(marker);
        addRailItem(rail, context, "首页", "/", listener, true);
        addRailItem(rail, context, "学习", "/practice", listener, false);
        addRailItem(rail, context, "校园", "/campus", listener, false);
        rail.addView(new View(context), new LinearLayout.LayoutParams(1, 0, 1f));
        addRailItem(rail, context, "我的", "/account", listener, false);
        shell.addView(rail, new LinearLayout.LayoutParams(UiKit.dp(context, 196), -1));

        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        int widthDp = Math.round(context.getResources().getDisplayMetrics().widthPixels
                / context.getResources().getDisplayMetrics().density);
        int canvasWidth = Math.min(1200, Math.max(680, widthDp - 244));
        FrameLayout viewport = new FrameLayout(context);
        scroll.addView(viewport, new ScrollView.LayoutParams(-1, -2));
        LinearLayout canvas = new LinearLayout(context);
        canvas.setOrientation(LinearLayout.VERTICAL);
        canvas.setPadding(0, UiKit.dp(context, 28), 0, UiKit.dp(context, 30));
        viewport.addView(canvas, new FrameLayout.LayoutParams(UiKit.dp(context, canvasWidth), -2,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL));
        buildHomeContent(canvas, context, listener, true, true);
        shell.addView(scroll, new LinearLayout.LayoutParams(0, -1, 1f));
        return shell;
    }

    private static void addRailItem(LinearLayout rail, Context context, String label, String path,
                                    Listener listener, boolean active) {
        TextView item = UiKit.text(context, label, 15, active ? UiKit.ACCENT_TEXT : UiKit.MUTED, active);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(UiKit.dp(context, 12), 0, 0, 0);
        item.setMinHeight(UiKit.dp(context, 46));
        item.setOnClickListener(v -> listener.open(path));
        UiKit.pressable(item);
        rail.addView(item, new LinearLayout.LayoutParams(-1, UiKit.dp(context, 46)));
    }

    private static void buildHomeContent(LinearLayout canvas, Context context, Listener listener,
                                         boolean tablet, boolean landscape) {
        if (!landscape) {
            LinearLayout brand = UiKit.row(context);
            brand.addView(UiKit.text(context, "HENU  KIT", tablet ? 27 : 25, UiKit.INK, true),
                    new LinearLayout.LayoutParams(0, -2, 1f));
            TextView menu = UiKit.mono(context, "☰", 22, UiKit.INK);
            menu.setGravity(Gravity.CENTER);
            menu.setContentDescription("打开我的");
            menu.setOnClickListener(v -> listener.open("/account"));
            UiKit.pressable(menu);
            brand.addView(menu, new LinearLayout.LayoutParams(UiKit.dp(context, 44), UiKit.dp(context, 44)));
            canvas.addView(brand, new LinearLayout.LayoutParams(-1, UiKit.dp(context, 48)));
        }

        int topGap = landscape ? 8 : (tablet ? 26 : 22);
        TextView eyebrow = UiKit.mono(context, "WORKBENCH / 01", 10, UiKit.ACCENT_TEXT);
        UiKit.margin(eyebrow, context, 0, topGap, 0, 7);
        canvas.addView(eyebrow);
        String lastPath = context.getSharedPreferences("henu_kit", Context.MODE_PRIVATE)
                .getString("last_module", "/practice");
        String lastTitle = titleFor(lastPath);
        TextView prompt = UiKit.text(context, "继续上次的工作", tablet ? 31 : 28, UiKit.INK, true);
        canvas.addView(prompt);
        TextView state = UiKit.text(context, "上次打开 · " + lastTitle + "    随时继续", 13, UiKit.MUTED, false);
        UiKit.margin(state, context, 0, 8, 0, tablet ? 18 : 14);
        canvas.addView(state);

        List<KitPaperFlipCard> flipCards = new ArrayList<>();
        int primaryHeight = tablet ? (landscape ? 172 : 180) : 150;
        addFeaturedModule(canvas, context, "01", lastTitle, "继续打开  →", lastPath, listener, primaryHeight);
        int secondaryHeight = tablet ? (landscape ? 172 : 180) : 142;
        LinearLayout firstRow = UiKit.row(context);
        flipCards.add(addModule(firstRow, context, "02", "资料库", "把常用资料放在手边。", "/library", listener, true));
        flipCards.add(addModule(firstRow, context, "03", "美食榜", "今天也可以换个口味。", "/food", listener, false));
        addRow(canvas, firstRow, context, tablet ? 14 : 10, secondaryHeight);
        LinearLayout secondRow = UiKit.row(context);
        secondRow.setId(R.id.lastCardRow);
        flipCards.add(addModule(secondRow, context, "04", "校园互助", "看看附近的新消息。", "/campus", listener, true));
        flipCards.add(addModule(secondRow, context, "05", "求职雷达", "为下一步留意一个机会。", "/career", listener, false));
        addRow(canvas, secondRow, context, tablet ? 14 : 10, secondaryHeight);
        TextView trackLabel = UiKit.mono(context, "ORANGE RUN / LIVE", 10, UiKit.MUTED);
        UiKit.margin(trackLabel, context, 0, tablet ? 26 : 20, 0, 0);
        canvas.addView(trackLabel);
        UiKit.reveal(prompt, 40);
        schedulePaperFlips(canvas, flipCards);
    }

    private static void addRow(LinearLayout canvas, LinearLayout row, Context context,
                               int topMargin, int heightDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, UiKit.dp(context, heightDp));
        params.topMargin = UiKit.dp(context, topMargin);
        canvas.addView(row, params);
    }

    private static void addFeaturedModule(LinearLayout page, Context context, String index, String title,
                                          String action, String path, Listener listener, int height) {
        FrameLayout card = new FrameLayout(context);
        card.setBackground(UiKit.background(UiKit.PAPER_RAISED, UiKit.LINE, 0, 0, context));
        card.addView(watermark(context, "LAST VISIT", 24), watermarkParams(context, 8, 8));
        LinearLayout content = UiKit.column(context, 14);
        FrameLayout.LayoutParams contentParams = new FrameLayout.LayoutParams(-1, -1);
        contentParams.bottomMargin = UiKit.dp(context, 44);
        card.addView(content, contentParams);
        content.addView(UiKit.mono(context, index + " / PRIMARY", 10, UiKit.MUTED));
        TextView titleView = UiKit.text(context, title, 25, UiKit.INK, true);
        UiKit.margin(titleView, context, 0, 8, 0, 0);
        content.addView(titleView);
        LinearLayout actionBand = UiKit.row(context);
        actionBand.setGravity(Gravity.CENTER_VERTICAL);
        actionBand.setPadding(UiKit.dp(context, 14), 0, UiKit.dp(context, 14), 0);
        actionBand.setBackgroundColor(UiKit.ACCENT);
        actionBand.addView(UiKit.mono(context, action, 11, UiKit.INK), new LinearLayout.LayoutParams(0, -2, 1f));
        actionBand.addView(UiKit.mono(context, "→", 18, UiKit.INK), new LinearLayout.LayoutParams(UiKit.dp(context, 24), -2));
        card.addView(actionBand, new FrameLayout.LayoutParams(-1, UiKit.dp(context, 44), Gravity.BOTTOM));
        card.setOnClickListener(v -> listener.open(path));
        UiKit.pressable(card);
        page.addView(card, new LinearLayout.LayoutParams(-1, UiKit.dp(context, height)));
        UiKit.revealScale(card, 90);
    }

    private static KitPaperFlipCard addModule(LinearLayout row, Context context, String index, String title,
                                              String note, String path, Listener listener, boolean first) {
        KitPaperFlipCard card = new KitPaperFlipCard(context);
        FrameLayout front = card.front();
        FrameLayout back = card.back();
        boolean dark = "05".equals(index);
        front.setBackground(UiKit.background(dark ? UiKit.INK : UiKit.PAPER_RAISED, dark ? UiKit.INK : UiKit.LINE, 0, 0, context));
        String watermarkText = "02".equals(index) ? "LIB." : "03".equals(index) ? "FOOD" : "04".equals(index) ? "CAMP." : "CAREER";
        front.addView(watermark(context, watermarkText, 24, dark ? UiKit.PAPER_RAISED : UiKit.INK), watermarkParams(context, 8, 8));
        LinearLayout content = UiKit.column(context, 12);
        content.setGravity(Gravity.CENTER_VERTICAL);
        front.addView(content, new FrameLayout.LayoutParams(-1, -1));
        content.addView(UiKit.mono(context, index, 10, dark ? UiKit.PAPER : UiKit.MUTED));
        LinearLayout titleLine = UiKit.row(context);
        titleLine.addView(UiKit.text(context, title, 18, dark ? UiKit.PAPER_RAISED : UiKit.INK, true), new LinearLayout.LayoutParams(0, -2, 1f));
        titleLine.addView(UiKit.mono(context, "→", 18, UiKit.ACCENT), new LinearLayout.LayoutParams(UiKit.dp(context, 24), -2));
        content.addView(titleLine);
        back.setBackground(UiKit.background(dark ? UiKit.INK : UiKit.PAPER_RAISED, dark ? UiKit.INK : UiKit.LINE, 0, 0, context));
        LinearLayout backContent = UiKit.column(context, 12);
        backContent.setGravity(Gravity.CENTER_VERTICAL);
        back.addView(backContent, new FrameLayout.LayoutParams(-1, -1));
        backContent.addView(UiKit.mono(context, index + " / NOTE", 10, dark ? UiKit.PAPER : UiKit.MUTED));
        backContent.addView(UiKit.text(context, title, 18, dark ? UiKit.PAPER_RAISED : UiKit.INK, true));
        backContent.addView(UiKit.text(context, note, 12, dark ? UiKit.PAPER : UiKit.MUTED, false));
        backContent.addView(UiKit.mono(context, "KIT NOTE", 10, UiKit.ACCENT_TEXT));
        card.setOnClickListener(v -> listener.open(path));
        UiKit.pressable(card);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -1, 1f);
        int gap = UiKit.dp(context, 7);
        if (first) params.rightMargin = gap; else params.leftMargin = gap;
        row.addView(card, params);
        if (first) UiKit.revealFromRight(card, 140); else UiKit.reveal(card, 180);
        return card;
    }

    private static void schedulePaperFlips(View page, List<KitPaperFlipCard> cards) {
        Handler handler = new Handler(Looper.getMainLooper());
        Random random = new Random();
        Runnable[] task = new Runnable[1];
        task[0] = () -> {
            if (!page.isAttachedToWindow()) return;
            cards.get(random.nextInt(cards.size())).playRandomToss();
            handler.postDelayed(task[0], 35000L + random.nextInt(35001));
        };
        page.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { handler.postDelayed(task[0], 18000L + random.nextInt(10001)); }
            @Override public void onViewDetachedFromWindow(View v) { handler.removeCallbacks(task[0]); }
        });
    }

    private static boolean isTablet(Context context) {
        return context.getResources().getConfiguration().smallestScreenWidthDp >= 600;
    }

    private static String titleFor(String path) {
        if (path == null) return "智能刷题";
        if (path.startsWith("/library")) return "资料库";
        if (path.startsWith("/food")) return "美食榜";
        if (path.startsWith("/campus")) return "校园互助";
        if (path.startsWith("/career")) return "求职雷达";
        return "智能刷题";
    }

    private static TextView watermark(Context context, String value, float sizeSp) { return watermark(context, value, sizeSp, UiKit.INK); }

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
