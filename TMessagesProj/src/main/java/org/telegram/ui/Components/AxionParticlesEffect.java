package org.telegram.ui.Components;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;

import java.util.Random;

public class AxionParticlesEffect {

    public static final int TYPE_NONE = 0;
    public static final int TYPE_SNOW = 1;
    public static final int TYPE_SPARKS = 2;
    public static final int TYPE_RAIN = 3;
    public static final int TYPE_SAKURA = 4;

    private static final int COUNT = 55;

    private static class Particle {
        float x, y;
        float speedY, speedX;
        float size;
        float alpha;
        float phase;
        int colorIdx;
    }

    private final Particle[] particles = new Particle[COUNT];
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random();
    private int width;
    private int height;
    private int currentType = TYPE_NONE;
    private long lastTime = 0;

    public AxionParticlesEffect() {
        for (int i = 0; i < COUNT; i++) {
            particles[i] = new Particle();
        }
    }

    private void resetParticle(Particle p, int type, boolean randomY) {
        if (width <= 0 || height <= 0) return;
        p.x = random.nextFloat() * width;
        p.y = randomY ? random.nextFloat() * height : -AndroidUtilities.dp(12);
        p.phase = random.nextFloat() * 6.28f;
        p.colorIdx = random.nextInt(3);

        switch (type) {
            case TYPE_RAIN:
                p.speedY = AndroidUtilities.dpf2(260 + random.nextFloat() * 180);
                p.speedX = -AndroidUtilities.dpf2(45 + random.nextFloat() * 25);
                p.size = AndroidUtilities.dpf2(8 + random.nextFloat() * 8);
                p.alpha = 0.35f + random.nextFloat() * 0.35f;
                break;
            case TYPE_SPARKS:
                p.y = randomY ? random.nextFloat() * height : height + AndroidUtilities.dp(10);
                p.speedY = -AndroidUtilities.dpf2(28 + random.nextFloat() * 42);
                p.speedX = (random.nextFloat() - 0.5f) * AndroidUtilities.dpf2(18);
                p.size = AndroidUtilities.dpf2(1.6f + random.nextFloat() * 2.4f);
                p.alpha = 0.45f + random.nextFloat() * 0.45f;
                break;
            case TYPE_SAKURA:
                p.speedY = AndroidUtilities.dpf2(32 + random.nextFloat() * 34);
                p.speedX = AndroidUtilities.dpf2(10 + random.nextFloat() * 20);
                p.size = AndroidUtilities.dpf2(3.5f + random.nextFloat() * 3.5f);
                p.alpha = 0.50f + random.nextFloat() * 0.40f;
                break;
            case TYPE_SNOW:
            default:
                p.speedY = AndroidUtilities.dpf2(26 + random.nextFloat() * 38);
                p.speedX = (random.nextFloat() - 0.5f) * AndroidUtilities.dpf2(12);
                p.size = AndroidUtilities.dpf2(1.8f + random.nextFloat() * 3.0f);
                p.alpha = 0.45f + random.nextFloat() * 0.45f;
                break;
        }
    }

    public void onDraw(View parent, Canvas canvas, int type) {
        if (parent == null || canvas == null || type <= TYPE_NONE) {
            return;
        }
        int w = parent.getMeasuredWidth();
        int h = parent.getMeasuredHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        if (width != w || height != h || currentType != type) {
            width = w;
            height = h;
            currentType = type;
            for (Particle p : particles) {
                resetParticle(p, type, true);
            }
            lastTime = System.currentTimeMillis();
        }

        long now = System.currentTimeMillis();
        float dt = Math.min(0.05f, Math.max(0.001f, (now - lastTime) / 1000f));
        lastTime = now;

        for (Particle p : particles) {
            p.phase += dt * 2.2f;
            float sway = (type == TYPE_SNOW || type == TYPE_SAKURA)
                    ? (float) Math.sin(p.phase) * AndroidUtilities.dpf2(14) * dt
                    : 0f;
            p.x += p.speedX * dt + sway;
            p.y += p.speedY * dt;

            if (type == TYPE_SPARKS) {
                if (p.y < -AndroidUtilities.dp(12)) {
                    resetParticle(p, type, false);
                }
            } else {
                if (p.y > height + AndroidUtilities.dp(14)) {
                    resetParticle(p, type, false);
                }
            }
            if (p.x < -AndroidUtilities.dp(16)) {
                p.x = width + AndroidUtilities.dp(8);
            } else if (p.x > width + AndroidUtilities.dp(16)) {
                p.x = -AndroidUtilities.dp(8);
            }

            if (type == TYPE_RAIN) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(AndroidUtilities.dpf2(1.3f));
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setColor(0xFF9CD4FF);
                paint.setAlpha((int) (255 * p.alpha));
                canvas.drawLine(p.x, p.y, p.x - p.size * 0.25f, p.y + p.size, paint);
            } else if (type == TYPE_SPARKS) {
                paint.setStyle(Paint.Style.FILL);
                int c = p.colorIdx == 0 ? 0xFF00D2FF : (p.colorIdx == 1 ? 0xFF7CE8FF : 0xFFFFD166);
                paint.setColor(c);
                paint.setAlpha((int) (255 * p.alpha));
                canvas.drawCircle(p.x, p.y, p.size, paint);
            } else if (type == TYPE_SAKURA) {
                paint.setStyle(Paint.Style.FILL);
                int c = p.colorIdx == 0 ? 0xFFFF9EBB : (p.colorIdx == 1 ? 0xFFFFB7CE : 0xFFFFC8DD);
                paint.setColor(c);
                paint.setAlpha((int) (255 * p.alpha));
                canvas.save();
                canvas.translate(p.x, p.y);
                canvas.rotate(p.phase * 45f);
                canvas.drawOval(-p.size, -p.size * 0.55f, p.size, p.size * 0.55f, paint);
                canvas.restore();
            } else {
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(0xFFFFFFFF);
                paint.setAlpha((int) (255 * p.alpha));
                canvas.drawCircle(p.x, p.y, p.size, paint);
            }
        }
        parent.postInvalidateOnAnimation();
    }
}
