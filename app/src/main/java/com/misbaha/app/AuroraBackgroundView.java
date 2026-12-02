package com.misbaha.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.Random;

/** Animated dark Islamic-geometric / aurora background with repeating 8-point star lattice. */
public class AuroraBackgroundView extends View {

    public static final int STYLE_EMERALD = 0;
    public static final int STYLE_ROYAL = 1;
    public static final int STYLE_ORBITAL = 2;
    public static final int STYLE_ONYX = 3;
    public static final int STYLE_SAND = 4;
    public static final int STYLE_CUSTOM = 5;

    public static final int[] STYLES = {STYLE_EMERALD, STYLE_ROYAL, STYLE_ORBITAL, STYLE_ONYX, STYLE_SAND, STYLE_CUSTOM};

    private int style = STYLE_EMERALD;
    private int accent = 0xFF3BD18A;
    private Bitmap customImage;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint overlay = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint scrimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Paint tilePaint;
    private Bitmap tile;
    private final Matrix tileMatrix = new Matrix();
    private final Paint starPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private int w, h;
    private long startTime;
    private final float[] stars = new float[3 * 90]; // x,y,phase
    private final Random rnd = new Random(99);

    public AuroraBackgroundView(Context context) { super(context); init(); }
    public AuroraBackgroundView(Context context, @Nullable AttributeSet attrs) { super(context, attrs); init(); }
    public AuroraBackgroundView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); init(); }

    private void init() {
        startTime = System.nanoTime();
        overlay.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
        starPaint.setColor(Color.WHITE);
        rebuildTile();
    }

    public void setStyle(int style) { this.style = style; rebuildTile(); invalidate(); }
    public int getStyle() { return style; }

    public void setAccent(int color) { this.accent = color; rebuildTile(); invalidate(); }

    public void setCustomImage(@Nullable Bitmap bmp) { this.customImage = bmp; invalidate(); }

    private int[] baseColors() {
        switch (style) {
            case STYLE_ROYAL: return new int[]{0xFF040918, 0xFF0B1230, 0xFF070D22};
            case STYLE_ORBITAL: return new int[]{0xFF02030A, 0xFF070A1A, 0xFF02030A};
            case STYLE_ONYX: return new int[]{0xFF0A0A0C, 0xFF141416, 0xFF0A0A0C};
            case STYLE_SAND: return new int[]{0xFF120C08, 0xFF1B130C, 0xFF120C08};
            case STYLE_EMERALD:
            default: return new int[]{0xFF03110D, 0xFF071A14, 0xFF04100C};
        }
    }

    private int tileInk() {
        switch (style) {
            case STYLE_ROYAL: return 0xFF8FA6E8;
            case STYLE_ONYX: return 0xFFC9D1D9;
            case STYLE_SAND: return 0xFFE9C873;
            case STYLE_ORBITAL: return 0xFF9DB8FF;
            default: return 0xFF5FE3A8;
        }
    }

    private int auroraColor() {
        switch (style) {
            case STYLE_ROYAL: return 0xFF4A6CFF;
            case STYLE_ONYX: return 0xFF8895A7;
            case STYLE_SAND: return 0xFFE9C873;
            case STYLE_ORBITAL: return 0xFF6C8CFF;
            default: return 0xFF3BD18A;
        }
    }

    private void rebuildTile() {
        int size = 192;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        int ink = Materials.withAlpha(tileInk(), style == STYLE_ONYX ? 38 : 46);
        int ink2 = Materials.withAlpha(0xFFE9C873, 30);
        // khatim 8-point star
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.4f);
        p.setColor(ink);
        drawKhatim(c, p, size / 2f, size / 2f, size * 0.40f);
        // corner khatims for seamless lattice
        drawKhatim(c, p, 0, 0, size * 0.24f);
        drawKhatim(c, p, size, 0, size * 0.24f);
        drawKhatim(c, p, 0, size, size * 0.24f);
        drawKhatim(c, p, size, size, size * 0.24f);
        // little gold center
        p.setStyle(Paint.Style.FILL);
        p.setColor(ink2);
        c.drawCircle(size / 2f, size / 2f, 3f, p);
        // inner diamond ring
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.1f);
        p.setColor(Materials.withAlpha(ink2, 90));
        Path dia = new Path();
        float d = size * 0.14f;
        dia.moveTo(size / 2f, size / 2f - d); dia.lineTo(size / 2f + d, size / 2f);
        dia.lineTo(size / 2f, size / 2f + d); dia.lineTo(size / 2f - d, size / 2f); dia.close();
        c.drawPath(dia, p);

        tile = bmp;
        tilePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        tilePaint.setShader(new BitmapShader(bmp, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
    }

    private void drawKhatim(Canvas c, Paint p, float cx, float cy, float r) {
        // 8-point star = square + rotated square
        Path square = new Path();
        square.moveTo(cx, cy - r); square.lineTo(cx + r, cy); square.lineTo(cx, cy + r); square.lineTo(cx - r, cy); square.close();
        c.drawPath(square, p);
        Path diamond = new Path();
        float k = r * 0.7071f;
        diamond.moveTo(cx - k, cy - k); diamond.lineTo(cx + k, cy - k); diamond.lineTo(cx + k, cy + k); diamond.lineTo(cx - k, cy + k); diamond.close();
        c.drawPath(diamond, p);
        c.drawCircle(cx, cy, r * 0.34f, p);
    }

    @Override
    protected void onSizeChanged(int nw, int nh, int oldw, int oldh) {
        super.onSizeChanged(nw, nh, oldw, oldh);
        w = nw; h = nh;
        // stars
        rnd.setSeed(99);
        int n = stars.length / 3;
        for (int i = 0; i < n; i++) {
            stars[i * 3] = rnd.nextFloat() * nw;
            stars[i * 3 + 1] = rnd.nextFloat() * nh;
            stars[i * 3 + 2] = rnd.nextFloat() * (float) Math.PI * 2;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (w == 0 || h == 0) return;
        float t = (System.nanoTime() - startTime) / 1_000_000_000.0f;

        // base
        int[] base = baseColors();
        LinearGradient bg = new LinearGradient(0, 0, w * 0.3f, h, base, null, Shader.TileMode.CLAMP);
        paint.setShader(bg);
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);

        if (style == STYLE_CUSTOM && customImage != null) {
            drawCustomImage(canvas, t);
        } else {
            // aurora blooms (additive)
            int aurora = auroraColor();
            float cx1 = w * (0.5f + 0.18f * (float) Math.sin(t * 0.15f));
            float cy1 = h * (0.35f + 0.10f * (float) Math.cos(t * 0.12f));
            overlay.setShader(new RadialGradient(cx1, cy1, Math.max(w, h) * 0.55f,
                    Materials.withAlpha(aurora, 46), Materials.withAlpha(aurora, 0), Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, overlay);
            float cx2 = w * (0.5f + 0.22f * (float) Math.cos(t * 0.10f + 1.2f));
            float cy2 = h * (0.7f + 0.12f * (float) Math.sin(t * 0.09f + 0.5f));
            overlay.setShader(new RadialGradient(cx2, cy2, Math.max(w, h) * 0.5f,
                    Materials.withAlpha(0xFFE9C873, 22), Materials.withAlpha(0xFFE9C873, 0), Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, overlay);
            overlay.setShader(null);

            if (style == STYLE_ORBITAL) drawOrbital(canvas, t);
            drawLattice(canvas, t);
            if (style != STYLE_ONYX) drawStars(canvas, t);
        }

        // vignette
        paint.setShader(new RadialGradient(w / 2f, h / 2f, Math.max(w, h) * 0.75f,
                0x00000000, 0xAA000000, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);
        // subtle top emerald wash
        overlay.setShader(new LinearGradient(0, 0, 0, h * 0.4f, Materials.withAlpha(auroraColor(), 28), 0x00000000, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, overlay);
        overlay.setShader(null);

        postInvalidateOnAnimation();
    }

    private void drawLattice(Canvas canvas, float t) {
        if (tilePaint == null) return;
        float scale = 1f;
        canvas.save();
        // layer 1
        tileMatrix.reset();
        tileMatrix.postScale(scale, scale);
        tileMatrix.postRotate(t * 1.2f, w / 2f, h / 2f);
        tileMatrix.postTranslate((t * 4f) % 192, 0);
        tilePaint.setShader(new BitmapShader(tile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
        tilePaint.getShader().setLocalMatrix(tileMatrix);
        canvas.drawRect(0, 0, w, h, tilePaint);
        canvas.restore();
    }

    private void drawStars(Canvas canvas, float t) {
        starPaint.setStyle(Paint.Style.FILL);
        int n = stars.length / 3;
        for (int i = 0; i < n; i++) {
            float x = stars[i * 3], y = stars[i * 3 + 1], ph = stars[i * 3 + 2];
            float tw = 0.35f + 0.65f * (0.5f + 0.5f * (float) Math.sin(t * 1.5f + ph));
            int a = (int) (tw * 120);
            starPaint.setColor(Materials.withAlpha(Color.WHITE, a));
            canvas.drawCircle(x, y, 1.1f, starPaint);
        }
    }

    private void drawOrbital(Canvas canvas, float t) {
        Paint p = starPaint;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.2f);
        float cx = w / 2f, cy = h * 0.42f;
        int rings = 4;
        for (int i = 0; i < rings; i++) {
            float rr = (Math.max(w, h) * 0.18f) * (i + 1);
            p.setColor(Materials.withAlpha(0xFF8FA6E8, 26 - i * 4));
            canvas.save();
            canvas.rotate(t * (i % 2 == 0 ? 3f : -3f), cx, cy);
            canvas.drawCircle(cx, cy, rr, p);
            // orbiting node
            float ang = t * (0.4f + 0.1f * i) + i;
            float nx = cx + (float) Math.cos(ang) * rr, ny = cy + (float) Math.sin(ang) * rr;
            p.setStyle(Paint.Style.FILL);
            p.setColor(Materials.withAlpha(0xFFE9C873, 140));
            canvas.drawCircle(nx, ny, 3f, p);
            p.setStyle(Paint.Style.STROKE);
            canvas.restore();
        }
        // central faint planet
        p.setStyle(Paint.Style.FILL);
        p.setShader(new RadialGradient(cx - 20, cy - 20, 120, 0xFF1A2C5C, 0xFF05081A, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, 90, p);
        p.setShader(null);
    }

    private void drawCustomImage(Canvas canvas, float t) {
        // center-crop with slow ken-burns
        float scale = Math.max(w / (float) customImage.getWidth(), h / (float) customImage.getHeight()) * (1.06f + 0.02f * (float) Math.sin(t * 0.1f));
        Matrix m = new Matrix();
        m.postScale(scale, scale);
        float dx = (w - customImage.getWidth() * scale) / 2f + 6f * (float) Math.sin(t * 0.08f);
        float dy = (h - customImage.getHeight() * scale) / 2f;
        m.postTranslate(dx, dy);
        canvas.drawBitmap(customImage, m, paint);
        // dark scrim
        scrimPaint.setShader(new LinearGradient(0, 0, 0, h, 0xCC050B12, 0xE6050B12, Shader.TileMode.CLAMP));
        canvas.drawRect(new Rect(0, 0, w, h), scrimPaint);
        scrimPaint.setShader(null);
    }
}
