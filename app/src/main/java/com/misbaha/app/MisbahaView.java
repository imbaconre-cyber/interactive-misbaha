package com.misbaha.app;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class MisbahaView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private int beadCount = 100;
    private int currentIndex = 0; // 0..99 active bead at center
    private int beadColor = 0xFF6FB08A;
    private int accentColor = 0xFFBFE3C9;
    private int tasselColor = 0xFFD4A853;

    private int width;
    private int height;
    private float cx;
    private float sx;
    private float topY;
    private float bottomY;

    private OnBeadChangedListener listener;

    public MisbahaView(Context context) {
        super(context);
        init(null, 0);
    }

    public MisbahaView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(attrs, 0);
    }

    public MisbahaView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(attrs, defStyleAttr);
    }

    private void init(@Nullable AttributeSet attrs, int defStyleAttr) {
        if (attrs != null) {
            TypedArray a = getContext().obtainStyledAttributes(attrs,
                    R.styleable.MisbahaView, defStyleAttr, 0);
            beadColor = a.getColor(R.styleable.MisbahaView_beadColor, beadColor);
            accentColor = a.getColor(R.styleable.MisbahaView_accentColor, accentColor);
            tasselColor = a.getColor(R.styleable.MisbahaView_tasselColor, tasselColor);
            a.recycle();
        }
        shadowPaint.setColor(0x55000000);
        shadowPaint.setStyle(Paint.Style.FILL);
        glowPaint.setColor(accentColor);
        glowPaint.setStyle(Paint.Style.FILL);
    }

    public void setBeadColor(int color) { this.beadColor = color; invalidate(); }
    public void setAccentColor(int color) { this.accentColor = color; glowPaint.setColor(color); invalidate(); }
    public void setTasselColor(int color) { this.tasselColor = color; invalidate(); }

    public void setCount(int count) {
        this.currentIndex = count % beadCount;
        if (listener != null) listener.onBeadChanged(currentIndex);
        invalidate();
    }

    public int getCount() { return currentIndex; }

    public void setOnBeadChangedListener(OnBeadChangedListener listener) {
        this.listener = listener;
    }

    public interface OnBeadChangedListener {
        void onBeadChanged(int index);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        width = w;
        height = h;
        cx = w / 2f;
        sx = cx + w * 0.02f;
        topY = h * 0.10f;
        bottomY = h * 0.92f;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (width == 0 || height == 0) return;

        // Draw string
        paint.setColor(0x40D4A853);
        paint.setStrokeWidth(Math.max(2f, width * 0.003f));
        paint.setStyle(Paint.Style.STROKE);
        canvas.drawLine(sx, topY, sx, bottomY, paint);

        int total = 100;
        int activeIndex = currentIndex % total; // bead at center
        float baseR = Math.min(width, height) * 0.026f;
        int visible = 13;
        float step = (bottomY - topY) / (visible * 2f);

        // Draw beads from top to bottom (far first for layering)
        for (int i = visible; i >= -visible; i--) {
            int beadNum = mod(activeIndex - i, total) + 1; // 1..100
            float y = height / 2f + i * step;
            float depth = 1f - Math.abs(i) / (float) visible;
            float scale = 0.55f + depth * 0.45f;
            int type = beadType(beadNum);
            float r = baseR * scale;
            if (type == 2) r *= 1.15f; // imam
            else if (type == 1) r *= 1.05f; // marker
            boolean active = (beadNum == activeIndex + 1 && Math.abs(i) <= 1);

            drawBead(canvas, sx, y, r, type, active);
        }

        // Active marker glow at center
        float ay = height / 2f;
        glowPaint.setShader(null);
        int glowR = (int) (baseR * 2.2f);
        // radial gradient via simple alpha falloff
        for (int g = glowR; g > 0; g -= 4) {
            int alpha = (int) (40 * (g / (float) glowR));
            paint.setColor(0xFF6FB08A & 0x00FFFFFF | (alpha << 24));
            canvas.drawCircle(sx, ay, g, paint);
        }

        // Tick marks
        paint.setColor(0x10FFFFFF);
        paint.setStrokeWidth(1f);
        for (int i = 0; i <= 10; i++) {
            float y = topY + (bottomY - topY) * (i / 10f);
            canvas.drawLine(sx - 14f, y, sx + 14f, y, paint);
        }
    }

    private void drawBead(Canvas canvas, float x, float y, float r, int type, boolean active) {
        // Shadow
        shadowPaint.setColor(0x40000000);
        canvas.drawOval(x + 2, y + r * 0.3f, x + r * 0.95f * 2, y + r * 0.95f * 2 * 0.8f, shadowPaint);

        int main = beadColor;
        int accent = accentColor;

        if (type == 2) {
            // Imam - elongated
            float w = r * 0.9f;
            float h = r * 1.75f;
            RectF rect = new RectF(x - w, y - h, x + w, y + h);
            int lighter = lighten(main, 60);
            int darker = darken(main, 35);
            int darkest = darken(main, 60);
            // vertical gradient approximation with layered ovals
            paint.setColor(main);
            canvas.drawRoundRect(rect, w * 0.85f, w * 0.85f, paint);
            paint.setColor(accent);
            paint.setAlpha(90);
            canvas.drawRect(x - w * 0.9f, y - h * 0.45f, x + w * 1.8f, y - h * 0.45f + r * 0.18f, paint);
            canvas.drawRect(x - w * 0.9f, y + h * 0.25f, x + w * 1.8f, y + h * 0.25f + r * 0.18f, paint);
            paint.setAlpha(255);
            // Tassel
            paint.setColor(tasselColor);
            paint.setStrokeWidth(Math.max(1.5f, r * 0.12f));
            canvas.drawLine(x, y + h, x, y + h + r * 1.3f, paint);
            for (int i = -2; i <= 2; i++) {
                int ta = darken(tasselColor, i * 8);
                paint.setColor(ta);
                paint.setStrokeWidth(Math.max(1f, r * 0.08f));
                canvas.drawLine(x, y + h + r * 0.9f,
                        x + i * r * 0.35f, y + h + r * 2f, paint);
            }
            // Highlight
            paint.setColor(0x2EFFFFFF);
            canvas.drawOval(x - w * 0.25f, y - h * 0.35f,
                    x + w * 0.22f, y + h * 0.35f, paint);
        } else if (type == 1) {
            // Marker - faceted disc (approximated as circle with inner ring)
            float rr = r * 1.3f;
            paint.setColor(main);
            canvas.drawCircle(x, y, rr, paint);
            paint.setColor(accent);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1.5f, r * 0.14f));
            canvas.drawCircle(x, y, rr * 0.9f, paint);
            paint.setStyle(Paint.Style.FILL);
        } else {
            // Normal spherical bead
            int lighter = lighten(main, 75);
            int darker = darken(main, 55);
            // Approximate sphere with two-tone circles
            paint.setColor(main);
            canvas.drawCircle(x, y, r, paint);
            paint.setColor(lighten(main, 40));
            canvas.drawCircle(x - r * 0.3f, y - r * 0.3f, r * 0.4f, paint);
            if (active) {
                paint.setColor(accent);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(Math.max(2f, r * 0.18f));
                canvas.drawCircle(x, y, r, paint);
                paint.setStyle(Paint.Style.FILL);
            }
        }
    }

    private int beadType(int index1) {
        if (index1 == 100) return 2; // imam
        if (index1 == 30 || index1 == 60 || index1 == 90) return 1; // marker
        return 0; // normal
    }

    private int lighten(int color, int amount) {
        int a = color >>> 24;
        int r = Math.min(255, ((color >> 16) & 0xFF) + amount);
        int g = Math.min(255, ((color >> 8) & 0xFF) + amount);
        int b = Math.min(255, (color & 0xFF) + amount);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private int darken(int color, int amount) {
        int a = color >>> 24;
        int r = Math.max(0, ((color >> 16) & 0xFF) - amount);
        int g = Math.max(0, ((color >> 8) & 0xFF) - amount);
        int b = Math.max(0, (color & 0xFF) - amount);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private int mod(int n, int m) { return ((n % m) + m) % m; }
}
