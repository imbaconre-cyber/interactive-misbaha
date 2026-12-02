package com.misbaha.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

import java.util.Random;

/** One-shot celebration confetti. */
public class ConfettiView extends View {
    private static final int[] COLORS = {0xFFE9C873, 0xFF3BD18A, 0xFFFFFFFF, 0xFFB98C3E, 0xFF2FA876, 0xFFF3EFE4};

    private static class Particle {
        float x, y, vx, vy, rot, vr, size, life, maxLife;
        int color;
        int shape;
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Particle[] particles;
    private long start;
    private final Runnable onDone;
    private final Random rnd = new Random();

    public ConfettiView(Context context, Runnable onDone) {
        super(context);
        this.onDone = onDone;
    }

    public void start(float originX, float originY, int count) {
        particles = new Particle[count];
        for (int i = 0; i < count; i++) {
            Particle p = new Particle();
            p.x = originX; p.y = originY;
            double ang = rnd.nextDouble() * Math.PI * 2;
            float speed = 3 + rnd.nextFloat() * 9;
            p.vx = (float) Math.cos(ang) * speed;
            p.vy = (float) Math.sin(ang) * speed - 4f;
            p.rot = rnd.nextFloat() * 360;
            p.vr = rnd.nextFloat() * 14 - 7;
            p.size = 5 + rnd.nextFloat() * 9;
            p.maxLife = 55 + rnd.nextInt(35);
            p.life = 0;
            p.color = COLORS[rnd.nextInt(COLORS.length)];
            p.shape = rnd.nextInt(3);
            particles[i] = p;
        }
        start = System.nanoTime();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (particles == null) return;
        boolean any = false;
        for (Particle p : particles) {
            p.life++;
            p.x += p.vx; p.y += p.vy; p.vy += 0.22f; p.vx *= 0.99f; p.rot += p.vr;
            float alpha = 1f - (p.life / p.maxLife);
            if (alpha <= 0) continue;
            any = true;
            paint.setColor((p.color & 0x00FFFFFF) | ((int) (alpha * 255) << 24));
            canvas.save();
            canvas.translate(p.x, p.y);
            canvas.rotate(p.rot);
            if (p.shape == 0) {
                canvas.drawRect(-p.size / 2, -p.size / 2, p.size / 2, p.size / 2, paint);
            } else if (p.shape == 1) {
                canvas.drawCircle(0, 0, p.size / 2, paint);
            } else {
                Path star = new Path();
                star.moveTo(0, -p.size / 2); star.lineTo(p.size / 4, p.size / 2);
                star.lineTo(-p.size / 4, p.size / 2); star.close();
                canvas.drawPath(star, paint);
            }
            canvas.restore();
        }
        if (any) invalidate();
        else { if (onDone != null) onDone.run(); }
    }
}
