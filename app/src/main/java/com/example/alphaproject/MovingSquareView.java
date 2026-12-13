package com.example.alphaproject;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** The drawing surface; positions are based on the canvas size, not the screen size. */
public final class MovingSquareView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float squareSize;
    private final int squareColor;
    private final int frameColor;
    private ValueAnimator animator;
    private boolean started;
    private float progress;

    public MovingSquareView(Context context, AttributeSet attrs) {
        super(context, attrs);
        squareSize = 36 * getResources().getDisplayMetrics().density;
        squareColor = context.getColor(R.color.canvas_square);
        frameColor = context.getColor(R.color.canvas_frame);
    }

    void start() {
        if (animator != null) animator.cancel();
        started = true;
        progress = 0f;
        invalidate();

        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(1600);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(animation -> {
            progress = (float) animation.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float width = getWidth();
        float height = getHeight();
        if (width <= 2 || height <= 2) return;

        paint.setColor(frameColor);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1f);
        canvas.drawRect(0.5f, 0.5f, width - 0.5f, height - 0.5f, paint);
        if (!started) return;

        float size = Math.min(squareSize, Math.min(width, height) - 2f);
        // Keep the complete square inside the frame and use physical left/right in RTL too.
        float left = 1f + (width - 2f - size) * (1f - progress);
        float top = 1f + (height - 2f - size) * progress;
        paint.setColor(squareColor);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRect(left, top, left + size, top + size, paint);
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
        super.onDetachedFromWindow();
    }
}
