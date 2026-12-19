package com.quizcraft.android;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

/** Keep card sizing independent of the space available for the interactive area. */
public final class KitPageLayout extends ViewGroup {
    private View content, motion;

    public KitPageLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override protected void onFinishInflate() {
        super.onFinishInflate();
        content = findViewById(R.id.contentHost);
        motion = findViewById(R.id.motionTrack);
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        int height = MeasureSpec.getSize(heightSpec);
        setMeasuredDimension(width, height);
        int strip = motion.getVisibility() == GONE ? 0
                : Math.min(height, getResources().getDimensionPixelSize(R.dimen.track_height));
        content.measure(widthSpec, MeasureSpec.makeMeasureSpec(height - strip, MeasureSpec.EXACTLY));
        if (strip > 0) motion.measure(widthSpec, MeasureSpec.makeMeasureSpec(strip, MeasureSpec.EXACTLY));
    }

    @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
        content.layout(0, 0, getWidth(), content.getMeasuredHeight());
        if (motion.getVisibility() == GONE) return;
        int top = content.getHeight();
        View lastRow = content.findViewById(R.id.lastCardRow);
        if (lastRow != null) {
            int bottom = lastRow.getBottom();
            for (View parent = (View) lastRow.getParent(); parent != content; parent = (View) parent.getParent()) {
                bottom += parent.getTop();
            }
            top = Math.min(top, bottom);
        }
        // Extend the real touch target over all whitespace without scaling the animation.
        int height = getHeight() - top;
        if (motion.getMeasuredHeight() != height) {
            motion.measure(MeasureSpec.makeMeasureSpec(getWidth(), MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
        }
        motion.layout(0, top, getWidth(), getHeight());
    }
}
