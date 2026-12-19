package com.quizcraft.android;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Four-tab bottom navigation for the native shell. */
public final class BottomNavigation {
    public interface Listener { void select(Module module); }
    private final Context context;
    private final LinearLayout root;
    private final TextView[] labels = new TextView[4];
    private final NavIcon[] icons = new NavIcon[4];
    private final View[] indicators = new View[4];
    private final LinearLayout[] items = new LinearLayout[4];
    private final View slidingIndicator;
    private boolean indicatorPlaced;
    private Module selected = Module.HOME;

    public BottomNavigation(Context context, LinearLayout root, Listener listener) {
        this.context = context;
        this.root = root;
        add(Module.HOME, listener);
        add(Module.LEARNING, listener);
        add(Module.CAMPUS, listener);
        add(Module.ACCOUNT, listener);
        slidingIndicator = new View(context);
        slidingIndicator.setBackgroundColor(UiKit.ACCENT);
        slidingIndicator.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        slidingIndicator.setClickable(false);
        root.getOverlay().add(slidingIndicator);
        render();
        root.post(() -> moveIndicator(false));
    }

    public void setSelected(Module module) {
        if (module == null) return;
        boolean changed = selected != module;
        selected = module;
        render();
        if (changed) root.post(() -> moveIndicator(true));
    }

    private void add(Module module, Listener listener) {
        LinearLayout item = new LinearLayout(context);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setPadding(UiKit.dp(context, 2), 0, UiKit.dp(context, 2), 0);
        View indicator = new View(context);
        item.addView(indicator, new LinearLayout.LayoutParams(-1, UiKit.dp(context, 2)));
        NavIcon iconView = new NavIcon(context, module);
        item.addView(iconView, new LinearLayout.LayoutParams(-1, UiKit.dp(context, 28)));
        TextView label = UiKit.text(context, module.label, 13, UiKit.MUTED, false);
        label.setGravity(Gravity.CENTER);
        item.addView(label, new LinearLayout.LayoutParams(-1, UiKit.dp(context, 20)));
        item.setOnClickListener(v -> {
            VibrationSettings.vibrateNavigation(context);
            listener.select(module);
        });
        UiKit.pressable(item);
        labels[module.ordinal()] = label;
        icons[module.ordinal()] = iconView;
        indicators[module.ordinal()] = indicator;
        items[module.ordinal()] = item;
        root.addView(item, new LinearLayout.LayoutParams(0, -1, 1f));
    }

    private void render() {
        for (int i = 0; i < labels.length; i++) {
            TextView label = labels[i];
            if (label == null) continue;
            boolean active = Module.values()[i] == selected;
            label.setTextColor(active ? UiKit.ACCENT_TEXT : UiKit.MUTED);
            label.setTypeface(android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT,
                    active ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL));
            icons[i].setColor(active ? UiKit.ACCENT_TEXT : UiKit.MUTED);
            // The shared overlay indicator slides between tabs as the selection changes.
            indicators[i].setBackgroundColor(android.graphics.Color.TRANSPARENT);
            items[i].setBackgroundColor(android.graphics.Color.TRANSPARENT);
            items[i].animate()
                    .scaleX(active ? 1.035f : 1f)
                    .scaleY(active ? 1.035f : 1f)
                    .setDuration(220)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
            label.animate().alpha(active ? 1f : .72f).setDuration(180).start();
        }
    }

    private void moveIndicator(boolean animate) {
        if (root.getWidth() <= 0 || items[0].getWidth() <= 0) {
            root.post(() -> moveIndicator(animate));
            return;
        }
        View target = items[selected.ordinal()];
        int width = Math.max(UiKit.dp(context, 26), Math.round(target.getWidth() * .58f));
        int left = target.getLeft() + (target.getWidth() - width) / 2;
        int height = UiKit.dp(context, 2);
        float oldLeft = slidingIndicator.getLeft() + slidingIndicator.getTranslationX();
        slidingIndicator.animate().cancel();
        slidingIndicator.layout(left, 0, left + width, height);
        if (!indicatorPlaced || !animate) {
            slidingIndicator.setTranslationX(0);
            slidingIndicator.setAlpha(1f);
            indicatorPlaced = true;
            return;
        }
        slidingIndicator.setTranslationX(oldLeft - left);
        slidingIndicator.setAlpha(1f);
        slidingIndicator.animate()
                .translationX(0)
                .setDuration(260)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    /** Same-size geometric glyphs keep the four tabs optically balanced. */
    private static final class NavIcon extends View {
        private final Module module;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private int color = UiKit.MUTED;

        NavIcon(Context context, Module module) {
            super(context);
            this.module = module;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.SQUARE);
            paint.setStrokeJoin(Paint.Join.MITER);
            paint.setStrokeWidth(UiKit.dp(context, 2));
            setContentDescription(module.label + "图标");
        }

        void setColor(int color) {
            this.color = color;
            invalidate();
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            paint.setColor(color);
            float d = UiKit.dp(getContext(), 20);
            float left = (getWidth() - d) / 2f;
            float top = (getHeight() - d) / 2f;
            float right = left + d;
            float bottom = top + d;
            path.reset();
            if (module == Module.HOME) {
                path.moveTo(left + d * .1f, top + d * .48f);
                path.lineTo(left + d * .5f, top + d * .12f);
                path.lineTo(left + d * .9f, top + d * .48f);
                path.moveTo(left + d * .2f, top + d * .4f);
                path.lineTo(left + d * .2f, bottom - d * .08f);
                path.lineTo(right - d * .2f, bottom - d * .08f);
                path.lineTo(right - d * .2f, top + d * .4f);
            } else if (module == Module.LEARNING) {
                path.addRect(left + d * .12f, top + d * .12f, right - d * .12f, bottom - d * .12f, Path.Direction.CW);
                path.moveTo(left + d * .34f, top + d * .5f);
                path.lineTo(right - d * .34f, top + d * .5f);
                path.moveTo(left + d * .5f, top + d * .34f);
                path.lineTo(left + d * .5f, bottom - d * .2f);
            } else if (module == Module.CAMPUS) {
                path.moveTo(left + d * .5f, top + d * .08f);
                path.lineTo(right - d * .08f, top + d * .5f);
                path.lineTo(left + d * .5f, bottom - d * .08f);
                path.lineTo(left + d * .08f, top + d * .5f);
                path.close();
            } else {
                canvas.drawCircle(left + d * .5f, top + d * .5f, d * .38f, paint);
                return;
            }
            canvas.drawPath(path, paint);
        }
    }
}
