package com.quizcraft.android;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/** A restrained tap ring shared by native cards, navigation, and WebView actions. */
final class KitGlobalFeedbackView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
    private float x, y, age = 1f;
    private float maxRadius;

    KitGlobalFeedbackView(Context context) {
        super(context);
        setWillNotDraw(false);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        animator.setDuration(380);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(value -> {
            age = (float) value.getAnimatedValue();
            invalidate();
        });
    }

    void showAt(float x, float y, float maxRadius) {
        this.x = x;
        this.y = y;
        this.maxRadius = maxRadius;
        age = 0;
        animator.cancel();
        animator.start();
        invalidate();
    }

    private static float smooth(float value) {
        value = Math.max(0, Math.min(1, value));
        return value * value * (3 - 2 * value);
    }

    @Override protected void onDraw(Canvas canvas) {
        if (age >= 1) return;
        float progress = smooth(age);
        float density = getResources().getDisplayMetrics().density;
        paint.setColor(UiKit.ACCENT_TEXT);
        paint.setStrokeWidth(1.5f * density);
        paint.setAlpha((int) (120 * (1 - progress)));
        canvas.drawCircle(x, y, 4 * density + maxRadius * progress, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setAlpha((int) (80 * (1 - progress)));
        canvas.drawCircle(x, y, 2 * density, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setAlpha(255);
    }

    void advance(float seconds) {
        age = Math.min(1, age + seconds / .38f);
        invalidate();
    }

    void dispose() {
        animator.cancel();
    }
}
