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

/** Account surface with a real seam, while the website protocol is pending. */
public final class AccountScreen {
    public interface Listener { void login(); void open(String path); void checkUpdates(); }

    private AccountScreen() { }

    public static View create(Context context, Listener listener) {
        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        scroll.setBackground(UiKit.blueprint(context));
        LinearLayout page = UiKit.column(context, 16);
        scroll.addView(page, new ScrollView.LayoutParams(-1, -2));

        TextView eyebrow = UiKit.mono(context, "ACCOUNT", 11, UiKit.ACCENT_TEXT);
        page.addView(eyebrow);
        TextView title = UiKit.text(context, "我的", 29, UiKit.INK, true);
        UiKit.margin(title, context, 0, 10, 0, 0);
        page.addView(title);
        TextView intro = UiKit.text(context, "登录沿用 HENU Kit 的网页会话，成功后可直接访问各个模块。", 14, UiKit.MUTED, false);
        UiKit.margin(intro, context, 0, 0, 0, 18);
        page.addView(intro);

        LinearLayout accountCard = UiKit.column(context, 18);
        accountCard.setBackground(UiKit.background(UiKit.PAPER_RAISED, UiKit.LINE, 0, 0, context));
        TextView status = UiKit.mono(context, "ACCOUNT / WEB SESSION", 11, UiKit.ACCENT_TEXT);
        accountCard.addView(status);
        TextView prompt = UiKit.text(context, "登录 / 注册", 22, UiKit.INK, true);
        UiKit.margin(prompt, context, 0, 12, 0, 4);
        accountCard.addView(prompt);
        TextView hint = UiKit.text(context, "使用 henukit.cn 的真实登录页，Cookie 会保留在应用会话中。", 13, UiKit.MUTED, false);
        accountCard.addView(hint);
        TextView login = UiKit.button(context, "打开登录入口", true);
        UiKit.margin(login, context, 0, 16, 0, 0);
        accountCard.addView(login);
        login.setOnClickListener(v -> listener.login());
        page.addView(accountCard);
        UiKit.revealScale(accountCard, 80);

        TextView section = UiKit.mono(context, "设置", 11, UiKit.MUTED);
        UiKit.margin(section, context, 0, 28, 0, 8);
        page.addView(section);
        addRow(context, page, "账户中心", "打开 HENU Kit 网页账户和会话",
                "/api/v1/auth/login?return_to=/account", listener, false);
        addRow(context, page, "设置", "调整 HENU Kit 的使用偏好", "/settings", listener, false);
        addRow(context, page, "关于 HENU Kit", "项目介绍、版本和交流群", "/about", listener, false);
        addRow(context, page, "检查更新", "获取最新 HENU Kit APK", null, listener, true);
        return scroll;
    }

    private static View aboutCard(Context context) {
        LinearLayout card = UiKit.column(context, 16);
        card.setBackground(UiKit.background(UiKit.PAPER_RAISED, UiKit.LINE, 0, 0, context));
        TextView title = UiKit.text(context, "HENU Kit", 23, UiKit.INK, true);
        card.addView(title);
        TextView description = UiKit.text(context,
                "面向河南大学学生的非官方校园工具，提供资料库、智能刷题、美食榜、校园互助和求职雷达。",
                13, UiKit.MUTED, false);
        UiKit.margin(description, context, 0, 8, 0, 0);
        card.addView(description);
        TextView architecture = UiKit.mono(context, "ANDROID CLIENT  /  WEB MODULES", 10, UiKit.ACCENT_TEXT);
        UiKit.margin(architecture, context, 0, 12, 0, 0);
        card.addView(architecture);

        LinearLayout groupLine = UiKit.row(context);
        TextView groupLabel = UiKit.text(context, "QQ 群", 15, UiKit.INK, true);
        groupLine.addView(groupLabel, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView groupNumber = UiKit.mono(context, "1031855485", 16, UiKit.ACCENT_TEXT);
        groupNumber.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        groupLine.addView(groupNumber, new LinearLayout.LayoutParams(UiKit.dp(context, 150), -2));
        groupLine.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("HENU Kit QQ 群号", "1031855485"));
                Toast.makeText(context, "QQ群号已复制", Toast.LENGTH_SHORT).show();
            }
        });
        UiKit.pressable(groupLine);
        UiKit.margin(groupLine, context, 0, 18, 0, 0);
        card.addView(groupLine);

        ImageView qr = new ImageView(context);
        qr.setImageResource(R.drawable.qq_group_qr);
        qr.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        qr.setAdjustViewBounds(true);
        qr.setBackgroundColor(Color.WHITE);
        LinearLayout.LayoutParams qrParams = new LinearLayout.LayoutParams(-1, UiKit.dp(context, 230));
        qrParams.gravity = Gravity.CENTER_HORIZONTAL;
        card.addView(qr, qrParams);
        TextView caption = UiKit.text(context, "扫描二维码，加入群聊", 12, UiKit.MUTED, false);
        caption.setGravity(Gravity.CENTER);
        UiKit.margin(caption, context, 0, 8, 0, 0);
        card.addView(caption);
        return card;
    }

    private static void addRow(Context context, LinearLayout page, String title, String desc, String path,
                               Listener listener, boolean fromRight) {
        LinearLayout row = UiKit.row(context);
        row.setPadding(UiKit.dp(context, 14), UiKit.dp(context, 14), UiKit.dp(context, 14), UiKit.dp(context, 14));
        row.setBackground(UiKit.background(UiKit.PAPER_RAISED, UiKit.LINE, 0, 0, context));
        LinearLayout texts = UiKit.column(context, 0);
        TextView t = UiKit.text(context, title, 15, UiKit.INK, true);
        texts.addView(t);
        TextView d = UiKit.text(context, desc, 12, UiKit.MUTED, false);
        UiKit.margin(d, context, 0, 5, 0, 0);
        texts.addView(d);
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView arrow = UiKit.mono(context, "→", 17, UiKit.ACCENT_TEXT);
        row.addView(arrow, new LinearLayout.LayoutParams(UiKit.dp(context, 24), -2));
        row.setOnClickListener(v -> {
            if (path != null) listener.open(path);
            else if (title.startsWith("检查")) listener.checkUpdates();
        });
        UiKit.pressable(row);
        UiKit.margin(row, context, 0, 0, 0, 8);
        page.addView(row);
        if (fromRight) UiKit.revealFromRight(row, 120); else UiKit.reveal(row, 110);
    }
}
