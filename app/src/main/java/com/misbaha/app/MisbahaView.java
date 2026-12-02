package com.misbaha.app;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.util.AttributeSet;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.animation.OvershootInterpolator;

import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;

import java.util.Random;

/**
 * Realistic curved 100-bead misbaha rendered on Canvas with procedurally
 * generated 3D bead sprites (wood / agate / metal / stone), a glowing focus,
 * distinct marker beads at 30/60/90 and an elongated Imam bead with collar + tassel.
 */
public class MisbahaView extends View {

    public static final int TOTAL = 100;

    private final Paint spritePaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cordPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cordShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint starPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    // material
    private int finish = Materials.FINISH_WOOD;
    private int beadColor = 0xFFC9A06B;
    private int accentColor = 0xFFE8D5A8;
    private int tasselColor = 0xFFB98C3E;
    private int collarColor = 0xFFD4AF37;

    private Bitmap beadSprite;
    private Bitmap markerSprite;
    private Bitmap imamSprite;
    private int spritePx = 0;

    // curve
    private Path cordPath;
    private final Path cordPath2 = new Path();
    private float[] arcTable; // cumulative length at sampled params
    private float[] arcX;
    private float[] arcY;
    private int arcSamples = 240;
    private float totalLength;
    private float sFocus;
    private float spacing;
    private float beadBaseR;
    private int visible = 15;
    private int w, h;

    // animation state
    private float scroll = 0f;
    private float dragDelta = 0f;
    private ValueAnimator scrollAnimator;
    private final float[] tmp = new float[2];

    private Typeface numTypeface;

    public MisbahaView(Context context) { super(context); init(context); }
    public MisbahaView(Context context, @Nullable AttributeSet attrs) { super(context, attrs); init(context); }
    public MisbahaView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); init(context); }

    private void init(Context context) {
        shadowPaint.setColor(0x55000000);
        cordPaint.setColor(0x66201A12);
        cordPaint.setStyle(Paint.Style.STROKE);
        cordPaint.setStrokeCap(Paint.Cap.ROUND);
        cordShadowPaint.setColor(0x33000000);
        cordShadowPaint.setStyle(Paint.Style.STROKE);
        cordShadowPaint.setStrokeCap(Paint.Cap.ROUND);
        glowPaint.setStyle(Paint.Style.FILL);
        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeCap(Paint.Cap.ROUND);
        starPaint.setStyle(Paint.Style.FILL);
        try { numTypeface = ResourcesCompat.getFont(context, R.font.amiri_bold); } catch (Exception e) { numTypeface = Typeface.SERIF; }
        setLayerType(LAYER_TYPE_SOFTWARE, null);
        rebuildSprites();
    }

    // ---------- public API ----------

    public void setMaterial(int finish, int bead, int accent, int tassel, int collar) {
        this.finish = finish;
        this.beadColor = bead;
        this.accentColor = accent;
        this.tasselColor = tassel;
        this.collarColor = collar;
        rebuildSprites();
        invalidate();
    }

    public void setCount(int count) { animateScrollTo((float) count); }

    public void setCountImmediate(int count) {
        if (scrollAnimator != null) scrollAnimator.cancel();
        scroll = (float) count;
        invalidate();
    }

    private void animateScrollTo(float target) {
        if (scrollAnimator != null) scrollAnimator.cancel();
        float from = scroll;
        scrollAnimator = ValueAnimator.ofFloat(from, target);
        scrollAnimator.setDuration(380);
        scrollAnimator.setInterpolator(new OvershootInterpolator(0.8f));
        scrollAnimator.addUpdateListener(a -> { scroll = (float) a.getAnimatedValue(); invalidate(); });
        scrollAnimator.start();
    }

    // ---------- sizing ----------

    @Override
    protected void onSizeChanged(int nw, int nh, int oldw, int oldh) {
        super.onSizeChanged(nw, nh, oldw, oldh);
        w = nw; h = nh;
        float minDim = Math.min(w, h);
        beadBaseR = Math.max(4f, minDim * 0.016f); // normal size
        visible = 9; // only 9 visible at once, top arc of a full circle
        buildCurve();
        rebuildSprites();
    }

    private void buildCurve() {
        if (w == 0 || h == 0) return;
        float cx = w / 2f, cy = h / 2f;
        float pad = beadBaseR + 1f; // edge-to-edge: ring hugs the screen
        float ringR = Math.max(10f, Math.min(w, h) / 2f - pad);

        // NOT a full tiny circle: render only the top arc, edge-to-edge.
        // Circle math (arc table) is full-circle; only the drawn cord is the top arc.
        android.graphics.RectF ring = new android.graphics.RectF(cx - ringR, cy - ringR, cx + ringR, cy + ringR);
        cordPath = new Path();
        cordPath.arcTo(ring, 180f, 180f, true); // left edge -> top -> right edge
        cordPath2.reset();
        cordPath2.arcTo(ring, 180f, 180f, true);

        int samples = arcSamples;
        arcTable = new float[samples + 1];
        arcX = new float[samples + 1];
        arcY = new float[samples + 1];
        // full circle, start at top, clockwise
        float prevX = 0, prevY = 0, len = 0;
        for (int i = 0; i <= samples; i++) {
            float frac = i / (float) samples;
            float ang = (float) (-Math.PI / 2.0 + frac * 2.0 * Math.PI);
            float x = cx + ringR * (float) Math.cos(ang);
            float y = cy + ringR * (float) Math.sin(ang);
            if (i > 0) len += (float) Math.hypot(x - prevX, y - prevY);
            arcTable[i] = len;
            arcX[i] = x;
            arcY[i] = y;
            prevX = x; prevY = y;
        }
        totalLength = len;
        sFocus = 0f; // active bead at top
        spacing = totalLength / (float) TOTAL; // one slot per bead around the ring
        float cordW = Math.max(1.4f, beadBaseR * 0.16f);
        cordPaint.setStrokeWidth(cordW);
        cordShadowPaint.setStrokeWidth(cordW * 1.6f);
    }

    private void pointOnCurve(float f, float[] px, float[] py, float[] out) {
        float mt = 1f - f;
        float a = mt * mt * mt;
        float b = 3 * mt * mt * f;
        float c = 3 * mt * f * f;
        float d = f * f * f;
        out[0] = a * px[0] + b * px[1] + c * px[2] + d * px[3];
        out[1] = a * py[0] + b * py[1] + c * py[2] + d * py[3];
    }

    // find param f at arc length s
    private float paramAtArc(float s) {
        if (arcTable == null) return 0f;
        if (s <= 0f) return 0f;
        if (s >= totalLength) return 1f;
        int lo = 0, hi = arcSamples;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (arcTable[mid] < s) lo = mid + 1; else hi = mid;
        }
        int i = Math.max(1, lo);
        float seg = arcTable[i] - arcTable[i - 1];
        float t = seg > 0 ? (s - arcTable[i - 1]) / seg : 0f;
        return (i - 1 + t) / arcSamples;
    }

    private void pointAtArc(float s, float[] out) {
        if (arcX == null || arcY == null || arcSamples == 0 || totalLength <= 0) {
            out[0] = w / 2f; out[1] = h / 2f; return;
        }
        // wrap around full ring
        if (totalLength > 0) {
            s = s % totalLength;
            if (s < 0) s += totalLength;
        }
        float f = paramAtArc(s);
        // sample stored table
        float idxF = f * arcSamples;
        int i0 = (int) Math.floor(idxF);
        if (i0 < 0) i0 = 0;
        if (i0 >= arcSamples) i0 = arcSamples - 1;
        int i1 = i0 + 1;
        float t = idxF - i0;
        out[0] = arcX[i0] + (arcX[i1] - arcX[i0]) * t;
        out[1] = arcY[i0] + (arcY[i1] - arcY[i0]) * t;
    }

    // ---------- sprite generation ----------

    private void rebuildSprites() {
        spritePx = 192;
        beadSprite = renderSphereSprite(spritePx, false);
        markerSprite = renderSphereSprite(spritePx, true);
        imamSprite = renderImamSprite(spritePx);
        if (getWidth() > 0 && getHeight() > 0) buildCurve();
    }

    private Bitmap renderSphereSprite(int size, boolean marker) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float cx = size / 2f, cy = size / 2f;
        float r = size / 2f - 4f;

        // transparent margin
        int light = Materials.lighten(beadColor, finish == Materials.FINISH_METAL ? 110 : 70);
        int mid = beadColor;
        int dark = Materials.darken(beadColor, finish == Materials.FINISH_METAL ? 60 : 55);
        int darker = Materials.darken(beadColor, 90);

        // base sphere shading
        Shader base = new RadialGradient(cx - r * 0.32f, cy - r * 0.38f, r * 1.15f,
                new int[]{light, mid, dark, darker},
                new float[]{0f, 0.45f, 0.82f, 1f}, Shader.TileMode.CLAMP);
        p.setShader(base);
        p.setColor(Color.WHITE);
        c.drawCircle(cx, cy, r, p);
        p.setShader(null);

        // material-specific texture
        if (finish == Materials.FINISH_WOOD) {
            drawWoodGrain(c, p, cx, cy, r, beadColor);
        } else if (finish == Materials.FINISH_AGATE) {
            drawAgateBands(c, p, cx, cy, r, beadColor, accentColor);
        } else if (finish == Materials.FINISH_METAL) {
            drawMetalStreaks(c, p, cx, cy, r, beadColor, light);
        } else { // stone
            drawStoneSpeckle(c, p, cx, cy, r, beadColor);
        }

        // rim light bottom-right (subtle) using accent
        Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(r * 0.06f);
        rim.setColor(Materials.withAlpha(light, 90));
        rim.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP));
        c.drawCircle(cx + r * 0.02f, cy + r * 0.02f, r * 0.985f, rim);

        // specular highlight top-left
        Paint spec = new Paint(Paint.ANTI_ALIAS_FLAG);
        spec.setColor(Materials.withAlpha(Color.WHITE, finish == Materials.FINISH_METAL ? 210 : 150));
        c.save();
        c.rotate(-18f, cx - r * 0.35f, cy - r * 0.42f);
        c.drawOval(new RectF(cx - r * 0.62f, cy - r * 0.62f, cx - r * 0.10f, cy - r * 0.18f), spec);
        c.restore();
        // tiny secondary sparkle
        spec.setColor(Materials.withAlpha(Color.WHITE, 120));
        c.drawCircle(cx + r * 0.30f, cy - r * 0.28f, r * 0.07f, spec);

        // accent thin ring
        Paint acc = new Paint(Paint.ANTI_ALIAS_FLAG);
        acc.setStyle(Paint.Style.STROKE);
        acc.setStrokeWidth(Math.max(1f, r * 0.04f));
        acc.setColor(Materials.withAlpha(accentColor, 70));
        c.drawCircle(cx, cy, r * 0.96f, acc);

        if (marker) {
            // carved double ring for marker beads
            Paint mk = new Paint(Paint.ANTI_ALIAS_FLAG);
            mk.setStyle(Paint.Style.STROKE);
            mk.setStrokeWidth(Math.max(1.5f, r * 0.07f));
            mk.setColor(Materials.withAlpha(Color.BLACK, 90));
            c.drawCircle(cx, cy, r * 0.62f, mk);
            mk.setColor(Materials.withAlpha(light, 110));
            mk.setStrokeWidth(Math.max(1f, r * 0.045f));
            c.drawCircle(cx, cy, r * 0.58f, mk);
        }
        return bmp;
    }

    private void drawWoodGrain(Canvas c, Paint p, float cx, float cy, float r, int color) {
        Paint grain = new Paint(Paint.ANTI_ALIAS_FLAG);
        grain.setStyle(Paint.Style.STROKE);
        grain.setStrokeWidth(r * 0.05f);
        Random rnd = new Random(11);
        int grains = 9;
        for (int i = 0; i < grains; i++) {
            float off = (i - grains / 2f) * (r * 0.11f) + rnd.nextFloat() * r * 0.04f;
            int a = 28 + rnd.nextInt(30);
            grain.setColor(Materials.withAlpha(Materials.darken(color, 45), a));
            Path path = new Path();
            float start = cx + off;
            float wig1 = (rnd.nextFloat() * 2 - 1) * r * 0.18f;
            float wig2 = (rnd.nextFloat() * 2 - 1) * r * 0.18f;
            path.moveTo(start, cy - r);
            path.cubicTo(start + wig1, cy - r * 0.3f, start + wig2, cy + r * 0.3f, start + (wig1 + wig2) * 0.5f, cy + r);
            Path circle = new Path();
            circle.addCircle(cx, cy, r, Path.Direction.CW);
            c.save();
            c.clipPath(circle);
            c.drawPath(path, grain);
            c.restore();
        }
        // soft center light already from shader
    }

    private void drawAgateBands(Canvas c, Paint p, float cx, float cy, float r, int color, int accent) {
        Paint band = new Paint(Paint.ANTI_ALIAS_FLAG);
        band.setStyle(Paint.Style.STROKE);
        Random rnd = new Random(23);
        int bands = 5;
        for (int i = 0; i < bands; i++) {
            float rad = r * (0.25f + 0.14f * i) + rnd.nextFloat() * r * 0.04f;
            band.setStrokeWidth(r * (0.04f + rnd.nextFloat() * 0.05f));
            int tint = (i % 2 == 0) ? Materials.lighten(color, 35 + rnd.nextInt(25))
                    : Materials.darken(color, 25 + rnd.nextInt(25));
            band.setColor(Materials.withAlpha(tint, 110));
            c.save();
            c.rotate(rnd.nextFloat() * 30f - 15f, cx, cy);
            c.translate(rnd.nextFloat() * r * 0.08f - r * 0.04f, rnd.nextFloat() * r * 0.08f - r * 0.04f);
            c.drawCircle(cx, cy, rad, band);
            c.restore();
        }
        // subtle accent swirl
        band.setStrokeWidth(r * 0.03f);
        band.setColor(Materials.withAlpha(accent, 120));
        c.drawCircle(cx, cy, r * 0.5f, band);
    }

    private void drawMetalStreaks(Canvas c, Paint p, float cx, float cy, float r, int color, int light) {
        Paint streak = new Paint(Paint.ANTI_ALIAS_FLAG);
        streak.setStrokeWidth(r * 0.018f);
        int n = 14;
        for (int i = 0; i < n; i++) {
            float y = cy - r + (2f * r) * (i / (float) n) + r / (2f * n);
            int a = (i % 2 == 0) ? 26 : 16;
            int col = (i % 3 == 0) ? Materials.withAlpha(Color.WHITE, a + 10) : Materials.withAlpha(Color.BLACK, a);
            streak.setColor(col);
            float half = (float) Math.sqrt(Math.max(0f, r * r - (y - cy) * (y - cy)));
            c.drawLine(cx - half, y, cx + half, y, streak);
        }
        // horizontal mirror gradient
        Shader mirror = new LinearGradient(cx, cy - r, cx, cy + r,
                new int[]{Materials.withAlpha(Color.WHITE, 55), Materials.withAlpha(Color.WHITE, 0), Materials.withAlpha(Color.BLACK, 70)},
                new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP);
        Paint overlay = new Paint(Paint.ANTI_ALIAS_FLAG);
        overlay.setShader(mirror);
        c.save();
        c.drawCircle(cx, cy, r, overlay);
        c.restore();
    }

    private void drawStoneSpeckle(Canvas c, Paint p, float cx, float cy, float r, int color) {
        Paint sp = new Paint(Paint.ANTI_ALIAS_FLAG);
        Random rnd = new Random(31);
        int n = 26;
        for (int i = 0; i < n; i++) {
            float ang = rnd.nextFloat() * (float) Math.PI * 2;
            float rad = rnd.nextFloat() * r * 0.9f;
            float x = cx + (float) Math.cos(ang) * rad;
            float y = cy + (float) Math.sin(ang) * rad;
            int a = 18 + rnd.nextInt(28);
            sp.setColor(Materials.withAlpha(rnd.nextBoolean() ? Color.WHITE : Color.BLACK, a));
            c.drawCircle(x, y, r * (0.02f + rnd.nextFloat() * 0.03f), sp);
        }
    }

    private Bitmap renderImamSprite(int size) {
        int wdt = (int) (size * 0.78f);
        int hgt = (int) (size * 1.55f);
        Bitmap bmp = Bitmap.createBitmap(wdt, hgt, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float cx = wdt / 2f;
        float r = wdt / 2f - 4f;
        float top = 4f, bottom = hgt - 4f;

        int light = Materials.lighten(beadColor, finish == Materials.FINISH_METAL ? 110 : 70);
        int mid = beadColor;
        int dark = Materials.darken(beadColor, 55);

        // body
        RectF body = new RectF(cx - r, top, cx + r, bottom);
        Shader shader = new LinearGradient(cx - r, 0, cx + r, 0,
                new int[]{Materials.darken(mid, 40), light, mid, dark, Materials.darken(mid, 45)},
                new float[]{0f, 0.28f, 0.5f, 0.75f, 1f}, Shader.TileMode.CLAMP);
        p.setShader(shader);
        c.drawRoundRect(body, r, r, p);
        p.setShader(null);

        if (finish == Materials.FINISH_WOOD) drawWoodGrain(c, p, cx, (top + bottom) / 2f, r, beadColor);
        else if (finish == Materials.FINISH_AGATE) {
            // vertical banding
            Paint band = new Paint(Paint.ANTI_ALIAS_FLAG); band.setStyle(Paint.Style.STROKE); band.setStrokeWidth(r * 0.12f);
            band.setColor(Materials.withAlpha(Materials.lighten(beadColor, 30), 90));
            c.drawRoundRect(new RectF(cx - r * 0.7f, top + r * 0.6f, cx + r * 0.7f, bottom - r * 0.6f), r * 0.6f, r * 0.6f, band);
        }

        // specular
        Paint spec = new Paint(Paint.ANTI_ALIAS_FLAG);
        spec.setColor(Materials.withAlpha(Color.WHITE, 150));
        c.save(); c.rotate(-12f, cx - r * 0.3f, top + r);
        c.drawOval(new RectF(cx - r * 0.55f, top + r * 0.4f, cx - r * 0.1f, (top + bottom) / 2f), spec);
        c.restore();

        // gold collars
        drawCollar(c, cx, r, top + r * 0.55f);
        drawCollar(c, cx, r, bottom - r * 0.55f);
        return bmp;
    }

    private void drawCollar(Canvas c, float cx, float r, float cy) {
        Paint gold = new Paint(Paint.ANTI_ALIAS_FLAG);
        RectF band = new RectF(cx - r * 1.08f, cy - r * 0.16f, cx + r * 1.08f, cy + r * 0.16f);
        Shader shader = new LinearGradient(0, band.top, 0, band.bottom,
                new int[]{Materials.darken(collarColor, 40), Materials.lighten(collarColor, 70), collarColor, Materials.darken(collarColor, 45)},
                new float[]{0f, 0.4f, 0.6f, 1f}, Shader.TileMode.CLAMP);
        gold.setShader(shader);
        c.drawRect(band, gold);
        // little notches
        gold.setShader(null);
        gold.setColor(Materials.darken(collarColor, 55));
        int notches = 5;
        for (int i = 0; i < notches; i++) {
            float x = cx - r + (2f * r) * (i / (float) (notches - 1));
            c.drawRect(x - 1f, band.top, x + 1f, band.bottom, gold);
        }
    }

    // ---------- drawing ----------

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (w == 0 || h == 0 || cordPath == null) return;

        // cord shadow + cord
        canvas.drawPath(cordPath, cordShadowPaint);
        canvas.save();
        canvas.translate(0.5f, beadBaseR * 0.12f);
        canvas.drawPath(cordPath, cordPaint);
        canvas.restore();
        canvas.drawPath(cordPath, cordPaint);
        // tiny highlight on cord
        Paint hl = cordShadowPaint;
        // draw beads far -> near
        float scrollEff = scroll + dragDelta;
        float pulse = 0.5f + 0.5f * (float) Math.sin(System.nanoTime() / 1_000_000_000.0 * 2 * Math.PI * 1.1);

        // full-circle geometry, only render the top arc (not the entire ring)
        for (int k = visible; k >= 1; k--) {
            drawBeadAt(canvas, -k, scrollEff, pulse, beadBaseR);
            drawBeadAt(canvas, +k, scrollEff, pulse, beadBaseR);
        }
        drawBeadAt(canvas, 0, scrollEff, pulse, beadBaseR);

        // focus glow at sFocus
        pointAtArc(sFocus, tmp);
        float fx = tmp[0], fy = tmp[1];
        int glowR = (int) (beadBaseR * 3.0f);
        RadialGradient glow = new RadialGradient(fx, fy, glowR,
                new int[]{Materials.withAlpha(accentColor, (int) (60 + 50 * pulse)), Materials.withAlpha(accentColor, 0)},
                new float[]{0f, 1f}, Shader.TileMode.CLAMP);
        glowPaint.setShader(glow);
        canvas.drawCircle(fx, fy, glowR, glowPaint);
        // focus ring
        ringPaint.setColor(Materials.withAlpha(accentColor, 150));
        ringPaint.setStrokeWidth(Math.max(1.5f, beadBaseR * 0.16f));
        canvas.drawCircle(fx, fy, beadBaseR * (1.18f + 0.10f * pulse), ringPaint);
        // 8-point sparkle at focus
        drawSparkle(canvas, fx, fy, beadBaseR * (1.7f + 0.2f * pulse), Materials.withAlpha(accentColor, 120));

        postInvalidateOnAnimation();
    }

    private void drawBeadAt(Canvas canvas, int p, float scrollEff, float pulse, float baseR) {
        // find bead number at offset p from active
        int activeNum = ((int) Math.floor(scrollEff)) % TOTAL;
        if (activeNum < 0) activeNum += TOTAL; // 0-based active
        int num0 = mod(activeNum + p, TOTAL); // 0-based bead number
        int num1 = num0 + 1; // 1..100
        float frac = scrollEff - (float) Math.floor(scrollEff);
        float pReal = p - frac; // fractional position along arc
        float s = sFocus + pReal * spacing;
        pointAtArc(s, tmp); // wraps around full ring
        float x = tmp[0], y = tmp[1];

        float scale = 1f; // full ring: uniform beads
        int type = beadType(num1);
        float r = baseR * scale;
        boolean active = (p == 0);
        if (active) { r *= 1.06f + 0.05f * pulse; }
        if (type == 1) r *= 1.18f;
        if (type == 2) r *= 1.30f;

        // shadow
        shadowPaint.setColor(0x44000000);
        canvas.drawOval(new RectF(x + r * 0.10f - r, y + r * 0.55f - r * 0.5f,
                x + r * 0.10f + r, y + r * 0.55f + r * 0.5f), shadowPaint);

        Bitmap sprite = type == 2 ? imamSprite : (type == 1 ? markerSprite : beadSprite);
        if (sprite == null) return;
        float sx = x, sy = y;
        if (type == 2) {
            // tassel behind
            drawTassel(canvas, sx, sy + r * 0.9f, r);
            float sw = sprite.getWidth() / (float) spritePx * r * 2.0f;
            float sh = sprite.getHeight() / (float) spritePx * r * 2.0f;
            canvas.drawBitmap(sprite, null, new RectF(sx - sw / 2f, sy - sh / 2f, sx + sw / 2f, sy + sh / 2f), spritePaint);
        } else {
            float d = r * 2f;
            canvas.drawBitmap(sprite, null, new RectF(sx - r, sy - r, sx + r, sy + r), spritePaint);
        }
    }

    private void drawTassel(Canvas canvas, float x, float y, float r) {
        Paint t = new Paint(Paint.ANTI_ALIAS_FLAG);
        t.setColor(tasselColor);
        t.setStrokeWidth(Math.max(1.2f, r * 0.10f));
        t.setStrokeCap(Paint.Cap.ROUND);
        // stem
        canvas.drawLine(x, y, x, y + r * 1.1f, t);
        // knot
        Paint knot = new Paint(Paint.ANTI_ALIAS_FLAG);
        knot.setColor(collarColor);
        canvas.drawCircle(x, y + r * 0.25f, r * 0.14f, knot);
        // threads
        int threads = 6;
        for (int i = 0; i < threads; i++) {
            float spread = (i - (threads - 1) / 2f) / ((threads - 1) / 2f);
            float endX = x + spread * r * 0.9f;
            float endY = y + r * 1.1f + r * (0.5f + 0.15f * Math.abs(spread));
            int c = Materials.blend(tasselColor, Materials.darken(tasselColor, 50), Math.abs(spread));
            t.setColor(c);
            t.setStrokeWidth(Math.max(1f, r * 0.075f));
            canvas.drawLine(x, y + r * 0.5f, endX, endY, t);
        }
    }

    private void drawSparkle(Canvas canvas, float cx, float cy, float r, int color) {
        starPaint.setColor(color);
        Path star = new Path();
        int points = 8;
        for (int i = 0; i < points * 2; i++) {
            float ang = (float) (Math.PI * i / points - Math.PI / 2);
            float rad = (i % 2 == 0) ? r : r * 0.32f;
            float x = cx + (float) Math.cos(ang) * rad;
            float y = cy + (float) Math.sin(ang) * rad;
            if (i == 0) star.moveTo(x, y); else star.lineTo(x, y);
        }
        star.close();
        canvas.drawPath(star, starPaint);
    }

    private int beadType(int num1) {
        if (num1 == TOTAL) return 2; // imam
        if (num1 == 30 || num1 == 60 || num1 == 90) return 1; // marker
        return 0;
    }

    private int mod(int n, int m) { int r = n % m; return r < 0 ? r + m : r; }

    // ---------- touch ----------

    private float downX, downY, lastY;
    private int touchSlop;
    private boolean dragging = false;
    private float dragStartScroll = 0f;
    private int lastDragStep = 0;

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (touchSlop == 0) touchSlop = ViewConfiguration.get(getContext()).getScaledTouchSlop();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getX(); downY = event.getY(); lastY = downY;
                dragging = false;
                dragStartScroll = scroll;
                lastDragStep = (int) Math.floor(scroll);
                if (scrollAnimator != null) scrollAnimator.cancel();
                return true;
            case MotionEvent.ACTION_MOVE: {
                float dy = event.getY() - downY;
                if (!dragging && Math.abs(dy) > touchSlop) dragging = true;
                if (dragging) {
                    // drag up -> next beads move up; convert px to arc spacing
                    float deltaArc = -(event.getY() - lastY);
                    dragDelta += deltaArc / Math.max(1f, spacing);
                    lastY = event.getY();
                    int curStep = (int) Math.floor(scroll + dragDelta);
                    if (curStep != lastDragStep) {
                        lastDragStep = curStep;
                        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                    }
                    invalidate();
                }
                return true;
            }
            case MotionEvent.ACTION_UP:
                if (!dragging) {
                    performClick();
                } else {
                    // snap back to actual count (tactile scrubbing without changing count)
                    animateScrollTo((float) Math.round(dragStartScroll));
                }
                dragDelta = 0f;
                dragging = false;
                invalidate();
                return true;
            case MotionEvent.ACTION_CANCEL:
                dragDelta = 0f;
                dragging = false;
                animateScrollTo((float) Math.round(dragStartScroll));
                return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (scrollAnimator != null) scrollAnimator.cancel();
        if (beadSprite != null) { beadSprite.recycle(); beadSprite = null; }
        if (markerSprite != null) { markerSprite.recycle(); markerSprite = null; }
        if (imamSprite != null) { imamSprite.recycle(); imamSprite = null; }
    }
}
