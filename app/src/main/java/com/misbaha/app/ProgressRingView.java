package com.misbaha.app;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;

/** Circular progress orb: animated gradient sweep + current/target + tappable + medallion. */
public class ProgressRingView extends View {

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tickPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint numPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint plusPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint innerGlow = new Paint(Paint.ANTI_ALIAS_FLAG);

    private int target = 100;
    private int current = 0;
    private float displayProgress = 0f; // 0..1
    private int accent = 0xFFE9C873;
    private int accent2 = 0xFF3BD18A;

    private ValueAnimator progressAnimator;
    private ValueAnimator pulseAnimator;
    private float pulse = 0f;

    private Typeface numFace;
    private Typeface subFace;
    private int w, h;
    private float scale = 1f;

    public ProgressRingView(Context context) { super(context); init(context); }
    public ProgressRingView(Context context, @Nullable AttributeSet attrs) { super(context, attrs); init(context); }
    public ProgressRingView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); init(context); }

    private void init(Context context) {
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setColor(0x22FFFFFF);
        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);
        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setStrokeCap(Paint.Cap.ROUND);
        tickPaint.setStyle(Paint.Style.STROKE);
        numPaint.setColor(Color.WHITE);
        numPaint.setTextAlign(Paint.Align.CENTER);
        numPaint.setFakeBoldText(true);
        subPaint.setColor(0xFFB7C3D2);
        subPaint.setTextAlign(Paint.Align.CENTER);
        badgePaint.setColor(accent);
        plusPaint.setColor(0xFF0B1119);
        plusPaint.setStrokeWidth(3f);
        plusPaint.setStrokeCap(Paint.Cap.ROUND);
        try { numFace = ResourcesCompat.getFont(context, R.font.marcellus); } catch (Exception e) { numFace = Typeface.SERIF; }
        try { subFace = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL); } catch (Exception e) { subFace = Typeface.DEFAULT; }
        numPaint.setTypeface(numFace);
        subPaint.setTypeface(subFace);
        setClickable(true);
    }

    public void setColors(int accent, int accent2) {
        this.accent = accent; this.accent2 = accent2; invalidate();
    }

    public void setValues(int current, int target) {
        this.current = current;
        this.target = target;
        float goal = target > 0 ? Math.min(1f, current / (float) target) : 0f;
        animateProgress(goal);
    }

    private void animateProgress(float goal) {
        if (progressAnimator != null) progressAnimator.cancel();
        float from = displayProgress;
        progressAnimator = ValueAnimator.ofFloat(from, goal);
        progressAnimator.setDuration(420);
        progressAnimator.setInterpolator(new DecelerateInterpolator());
        progressAnimator.addUpdateListener(a -> { displayProgress = (float) a.getAnimatedValue(); invalidate(); });
        progressAnimator.start();
        // pop
        if (pulseAnimator != null) pulseAnimator.cancel();
        pulseAnimator = ValueAnimator.ofFloat(0f, 1f, 0f);
        pulseAnimator.setDuration(360);
        pulseAnimator.setInterpolator(new OvershootInterpolator(2f));
        pulseAnimator.addUpdateListener(a -> { pulse = (float) a.getAnimatedValue(); invalidate(); });
        pulseAnimator.start();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) { super.onSizeChanged(w, h, oldw, oldh); this.w = w; this.h = h; }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (w == 0 || h == 0) return;
        float cx = w / 2f, cy = h / 2f;
        float stroke = Math.max(10f, Math.min(w, h) * 0.055f);
        float radius = (Math.min(w, h) / 2f) - stroke * 1.7f - 4f;

        // press scale
        float s = scale;
        canvas.save();
        canvas.scale(s, s, cx, cy);

        trackPaint.setStrokeWidth(stroke);
        canvas.drawCircle(cx, cy, radius, trackPaint);

        // ticks
        int ticks = 60;
        tickPaint.setStrokeWidth(Math.max(1f, stroke * 0.12f));
        for (int i = 0; i < ticks; i++) {
            float ang = (float) (Math.PI * 2 * i / ticks);
            boolean major = i % 5 == 0;
            float inner = radius + stroke * 0.55f;
            float outer = inner + (major ? stroke * 0.5f : stroke * 0.28f);
            int a = major ? 90 : 40;
            tickPaint.setColor(Materials.withAlpha(major ? accent : Color.WHITE, a));
            float x1 = cx + (float) Math.cos(ang) * inner, y1 = cy + (float) Math.sin(ang) * inner;
            float x2 = cx + (float) Math.cos(ang) * outer, y2 = cy + (float) Math.sin(ang) * outer;
            canvas.drawLine(x1, y1, x2, y2, tickPaint);
        }

        RectF oval = new RectF(cx - radius, cy - radius, cx + radius, cy + radius);

        // progress arc with sweep gradient
        int sweepAccent = Materials.withAlpha(accent, 255);
        SweepGradient sweep = new SweepGradient(cx, cy,
                new int[]{accent2, accent, Materials.lighten(accent, 40), accent2}, null);
        // start sweep at top
        android.graphics.Matrix m = new android.graphics.Matrix();
        m.setRotate(-90f, cx, cy);
        sweep.setLocalMatrix(m);

        float sweepAngle = 360f * clamp01(displayProgress);
        // glow underlay
        glowPaint.setShader(sweep);
        glowPaint.setStrokeWidth(stroke * 1.9f);
        glowPaint.setColor(Materials.withAlpha(accent, 60));
        canvas.drawArc(oval, -90f, sweepAngle, false, glowPaint);
        // main arc
        progressPaint.setShader(sweep);
        progressPaint.setStrokeWidth(stroke + pulse * stroke * 0.35f);
        canvas.drawArc(oval, -90f, sweepAngle, false, progressPaint);
        progressPaint.setShader(null);
        glowPaint.setShader(null);

        // inner radial glow background
        innerGlow.setShader(new RadialGradient(cx, cy, radius, Materials.withAlpha(accent, 26), Materials.withAlpha(accent, 0), Shader.TileMode.CLAMP));
        innerGlow.setStyle(Paint.Style.FILL);
        canvas.drawCircle(cx, cy, radius - stroke * 0.5f, innerGlow);
        innerGlow.setShader(null);

        // center text
        float scalePop = 1f + 0.06f * pulse;
        numPaint.setTextSize(radius * 0.62f * scalePop);
        numPaint.setColor(Color.WHITE);
        String cur = String.valueOf(current);
        canvas.drawText(cur, cx, cy + numPaint.getTextSize() * 0.34f, numPaint);

        subPaint.setTextSize(radius * 0.17f);
        String sub = "/ " + target + "   " + (target > 0 ? Math.round(clamp01(displayProgress) * 100) : 0) + "%";
        canvas.drawText(sub, cx, cy + radius * 0.42f, subPaint);

        // medallion "+" at bottom inside ring
        float badgeR = stroke * 0.95f;
        float badgeY = cy + radius - badgeR * 0.2f;
        badgePaint.setColor(accent);
        canvas.drawCircle(cx, badgeY, badgeR, badgePaint);
        // little ring around medallion
        Paint ring2 = badgePaint;
        ring2.setStyle(Paint.Style.STROKE); ring2.setStrokeWidth(2f); ring2.setColor(0xFF0B1119);
        canvas.drawCircle(cx, badgeY, badgeR, ring2);
        ring2.setStyle(Paint.Style.FILL);
        // plus sign
        plusPaint.setStrokeWidth(Math.max(2f, badgeR * 0.12f));
        float pl = badgeR * 0.5f;
        canvas.drawLine(cx - pl, badgeY, cx + pl, badgeY, plusPaint);
        canvas.drawLine(cx, badgeY - pl, cx, badgeY + pl, plusPaint);

        canvas.restore();
    }

    private float clamp01(float v) { return Math.max(0f, Math.min(1f, v)); }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                animateScale(0.95f);
                return true;
            case MotionEvent.ACTION_UP:
                animateScale(1f);
                if (event.getX() >= 0 && event.getX() <= w && event.getY() >= 0 && event.getY() <= h) performClick();
                return true;
            case MotionEvent.ACTION_CANCEL:
                animateScale(1f);
                return true;
        }
        return super.onTouchEvent(event);
    }

    private void animateScale(float to) {
        ValueAnimator a = ValueAnimator.ofFloat(scale, to);
        a.setDuration(120);
        a.addUpdateListener(anim -> { scale = (float) anim.getAnimatedValue(); invalidate(); });
        a.start();
    }

    @Override
    public boolean performClick() { super.performClick(); return true; }
}
