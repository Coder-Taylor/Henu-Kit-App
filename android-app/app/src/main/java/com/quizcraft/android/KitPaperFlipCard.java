package com.quizcraft.android;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Outline;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import java.util.Random;

/**
 * A small native paper card. It uses a ballistic lift, fast rotation, a soft
 * landing, and a short back-face hold before returning to the front.
 */
public final class KitPaperFlipCard extends FrameLayout {
    private final FrameLayout edge;
    private final FrameLayout front;
    private final FrameLayout back;
    private final Random random = new Random();
    private ValueAnimator animator;
    private boolean busy;

    public KitPaperFlipCard(Context context) {
        super(context);
        setClipChildren(false);
        setClipToPadding(false);
        setCameraDistance(UiKit.dp(context, 12000));
        setLayerType(View.LAYER_TYPE_HARDWARE, null);

        edge = new FrameLayout(context);
        edge.setBackgroundColor(Color.rgb(222, 217, 208));
        edge.setTranslationX(UiKit.dp(context, 2));
        edge.setTranslationY(UiKit.dp(context, 2));
        addView(edge, new FrameLayout.LayoutParams(-1, -1));

        front = new FrameLayout(context);
        addView(front, new FrameLayout.LayoutParams(-1, -1));

        back = new FrameLayout(context);
        back.setRotationY(180f);
        back.setAlpha(0f);
        addView(back, new FrameLayout.LayoutParams(-1, -1));

        setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline outline) {
                outline.setRect(0, 0, view.getWidth(), view.getHeight());
                outline.setAlpha(.24f);
            }
        });
        setClipToOutline(false);
    }

    public FrameLayout front() { return front; }
    public FrameLayout back() { return back; }

    public void playRandomToss() {
        playToss(2 + random.nextInt(2));
    }

    public void playToss(int turns) {
        if (busy || getWidth() <= 0 || getHeight() <= 0) return;
        busy = true;
        if (animator != null) animator.cancel();

        // The interaction spec intentionally keeps the toss readable. Two or
        // three turns are enough to suggest a coin toss without making the
        // small card feel like it is spinning forever.
        final int loops = Math.max(2, Math.min(3, turns));
        final float direction = random.nextBoolean() ? -1f : 1f;
        final float drift = direction * UiKit.dp(getContext(), 2 + random.nextInt(5));
        final float height = UiKit.dp(getContext(), 68 + random.nextInt(9));
        final float wobble = direction * (.6f + random.nextFloat() * 1.5f);
        final float tilt = -2f + random.nextFloat() * 4f;
        final float totalAngle = loops * 360f + 180f;
        // Keep the angular speed close to the two-turn baseline. More turns
        // extend the flight instead of making the card spin unnaturally fast.
        final long flight = 540L * loops;
        final long hold = 800L;
        final long returnTime = 520L;
        final long landing = 260L;
        final long total = flight + hold + returnTime + landing;

        setPivotX(getWidth() * (.46f + random.nextFloat() * .08f));
        setPivotY(getHeight() * (.46f + random.nextFloat() * .08f));
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(total);
        animator.addUpdateListener(animation -> {
            long elapsed = Math.min(total, (long) (total * (float) animation.getAnimatedValue()));
            float lift = 0f;
            float z = 0f;
            float angle = 0f;
            float roll = 0f;
            float scaleX = 1f;
            float scaleY = 1f;
            float elevation = 0f;

            if (elapsed < flight) {
                float p = elapsed / (float) flight;
                float arc = p * (1f - p) * 4f;
                lift = -height * arc;
                z = height * .82f * arc;
                float spinP = loops == 3
                        ? p + .28f * (float) Math.sin(2 * Math.PI * p) / (2f * (float) Math.PI)
                        : p;
                angle = totalAngle * spinP;
                roll = wobble * (float) Math.sin(Math.PI * p * 2f) + tilt * (float) Math.sin(Math.PI * p);
                elevation = UiKit.dp(getContext(), 2) + UiKit.dp(getContext(), 18) * arc;
            } else if (elapsed < flight + hold) {
                angle = totalAngle;
                float q = (elapsed - flight) / (float) hold;
                float settle = (float) Math.sin(Math.PI * q);
                lift = -UiKit.dp(getContext(), 1) * settle;
                elevation = UiKit.dp(getContext(), 18);
            } else if (elapsed < flight + hold + returnTime) {
                float q = (elapsed - flight - hold) / (float) returnTime;
                float eased = q * q * (3f - 2f * q);
                angle = totalAngle + 180f * eased;
                lift = -UiKit.dp(getContext(), 2) * (float) Math.sin(Math.PI * q);
                elevation = UiKit.dp(getContext(), 12);
            } else {
                float q = (elapsed - flight - hold - returnTime) / (float) landing;
                float rebound = (float) Math.sin(Math.PI * q) * (1f - q);
                lift = -UiKit.dp(getContext(), 7) * rebound;
                angle = totalAngle + 180f + 4f * rebound;
                float compression = q < .4f ? (float) Math.sin(Math.PI * q / .4f) : 0f;
                scaleX = 1f + .035f * compression;
                scaleY = 1f - .06f * compression;
                elevation = UiKit.dp(getContext(), 2) + UiKit.dp(getContext(), 5) * rebound;
            }

            float arc = Math.max(0f, -lift / Math.max(height, 1f));
            setTranslationX(drift * arc);
            setTranslationY(lift);
            setTranslationZ(z);
            setScaleX((1f + arc * .075f) * scaleX);
            setScaleY((1f + arc * .075f) * scaleY);
            setRotationY(angle);
            setRotation(roll);
            setElevation(elevation);
            double radians = Math.toRadians(angle);
            float facing = (float) Math.cos(radians);
            // Keep a very small edge cue at the exact 90° crossing. Fading
            // both faces to zero made the card appear to blink out halfway
            // through the toss on some GPUs.
            front.setAlpha(facing >= 0 ? Math.max(.08f, facing) : 0f);
            back.setAlpha(facing < 0 ? Math.max(.08f, -facing) : 0f);
        });
        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator animation) {
                resetTransforms();
                busy = false;
            }
            @Override public void onAnimationCancel(android.animation.Animator animation) {
                resetTransforms();
                busy = false;
            }
        });
        animator.start();
    }

    private void resetTransforms() {
        setTranslationX(0f);
        setTranslationY(0f);
        setTranslationZ(0f);
        setScaleX(1f);
        setScaleY(1f);
        setRotationY(0f);
        setRotation(0f);
        setElevation(0f);
        front.setAlpha(1f);
        back.setAlpha(0f);
    }
}
