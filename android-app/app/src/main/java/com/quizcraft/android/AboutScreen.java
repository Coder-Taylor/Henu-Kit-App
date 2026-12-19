package com.quizcraft.android;

import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** About page kept behind a secondary menu item in 我的. */
public final class AboutScreen {
    private AboutScreen() { }

    public static View create(Context context, Runnable close) {
        ScrollView scroll = new ScrollView(context);
        scroll.setBackground(UiKit.blueprint(context));
        LinearLayout page = UiKit.column(context, 16);
        scroll.addView(page, new ScrollView.LayoutParams(-1, -2));
        TextView back = UiKit.mono(context, "‹  我的", 13, UiKit.ACCENT_TEXT);
        back.setOnClickListener(v -> close.run());
        UiKit.pressable(back);
        page.addView(back);
        TextView eyebrow = UiKit.mono(context, "ABOUT / HENU KIT", 11, UiKit.ACCENT_TEXT);
        UiKit.margin(eyebrow, context, 0, 22, 0, 0);
        page.addView(eyebrow);
        LinearLayout card = UiKit.column(context, 16);
        card.setBackground(UiKit.background(UiKit.PAPER_RAISED, UiKit.LINE, 0, 0, context));
        card.addView(UiKit.text(context, "HENU Kit", 23, UiKit.INK, true));
        card.addView(UiKit.text(context, "面向河南大学学生的非官方校园工具，提供资料库、智能刷题、美食榜、校园互助和求职雷达。", 13, UiKit.MUTED, false));
        card.addView(UiKit.mono(context, "ANDROID CLIENT  /  WEB MODULES", 10, UiKit.ACCENT_TEXT));
        LinearLayout group = UiKit.row(context);
        TextView groupLabel = UiKit.text(context, "QQ 群", 15, UiKit.INK, true);
        group.addView(groupLabel, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView number = UiKit.mono(context, "1031855485", 16, UiKit.ACCENT_TEXT);
        number.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        group.addView(number, new LinearLayout.LayoutParams(UiKit.dp(context, 150), -2));
        group.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("HENU Kit QQ 群号", "1031855485"));
                Toast.makeText(context, "QQ群号已复制", Toast.LENGTH_SHORT).show();
            }
        });
        UiKit.pressable(group);
        card.addView(group);
        ImageView qr = new ImageView(context);
        qr.setImageResource(R.drawable.qq_group_qr);
        qr.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        qr.setAdjustViewBounds(true);
        qr.setBackgroundColor(Color.WHITE);
        card.addView(qr, new LinearLayout.LayoutParams(-1, UiKit.dp(context, 230)));
        TextView caption = UiKit.text(context, "扫描二维码，加入群聊", 12, UiKit.MUTED, false);
        caption.setGravity(Gravity.CENTER);
        card.addView(caption);
        page.addView(card);
        UiKit.revealScale(card, 80);
        return scroll;
    }
}
