package org.telegram.ui.Components;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;

import java.util.Random;

public class AxionParticlesEffect {

    public static final int TYPE_NONE = 0;
    public static final int TYPE_SNOW = 1;
    public static final int TYPE_SPARKS = 2;
    public static final int TYPE_RAIN = 3;
    public static final int TYPE_SAKURA = 4;

    private static final int COUNT = 64;

    private static class Particle {
        float x, y;
        float prevX, prevY;
        float speedY, speedX;
        float size;
        float alpha;
        float phase;
        int colorIdx;
    }

    private final Particle[] particles = new Particle[COUNT];
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint capPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Path capPath = new Path();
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
        p.colorIdx = random.nextInt(4);

        switch (type) {
            case TYPE_RAIN:
                p.speedY = AndroidUtilities.dpf2(290 + random.nextFloat() * 190);
                p.speedX = -AndroidUtilities.dpf2(48 + random.nextFloat() * 28);
                p.size = AndroidUtilities.dpf2(9 + random.nextFloat() * 9);
                p.alpha = 0.35f + random.nextFloat() * 0.38f;
                break;
            case TYPE_SPARKS:
                p.y = randomY ? random.nextFloat() * height : height + AndroidUtilities.dp(10);
                p.speedY = -AndroidUtilities.dpf2(45 + random.nextFloat() * 68);
                p.speedX = (random.nextFloat() - 0.5f) * AndroidUtilities.dpf2(34);
                p.size = AndroidUtilities.dpf2(1.8f + random.nextFloat() * 2.6f);
                p.alpha = 0.65f + random.nextFloat() * 0.35f;
                break;
            case TYPE_SAKURA:
                p.speedY = AndroidUtilities.dpf2(32 + random.nextFloat() * 34);
                p.speedX = AndroidUtilities.dpf2(12 + random.nextFloat() * 22);
                p.size = AndroidUtilities.dpf2(3.8f + random.nextFloat() * 3.6f);
                p.alpha = 0.55f + random.nextFloat() * 0.40f;
                break;
            case TYPE_SNOW:
            default:
                p.speedY = AndroidUtilities.dpf2(26 + random.nextFloat() * 40);
                p.speedX = (random.nextFloat() - 0.5f) * AndroidUtilities.dpf2(14);
                p.size = AndroidUtilities.dpf2(1.8f + random.nextFloat() * 3.2f);
                p.alpha = 0.50f + random.nextFloat() * 0.45f;
                break;
        }
        p.prevX = p.x;
        p.prevY = p.y;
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
            p.prevX = p.x;
            p.prevY = p.y;
            p.phase += dt * 3.2f;
            float sway = (type == TYPE_SNOW || type == TYPE_SAKURA || type == TYPE_SPARKS)
                    ? (float) Math.sin(p.phase) * AndroidUtilities.dpf2(type == TYPE_SPARKS ? 24 : 15) * dt
                    : 0f;
            p.x += p.speedX * dt + sway;
            p.y += p.speedY * dt;

            if (type == TYPE_SPARKS) {
                if (p.y < -AndroidUtilities.dp(14)) {
                    resetParticle(p, type, false);
                }
            } else {
                if (p.y > height + AndroidUtilities.dp(14)) {
                    resetParticle(p, type, false);
                }
            }
            if (p.x < -AndroidUtilities.dp(16)) {
                p.x = width + AndroidUtilities.dp(8);
                p.prevX = p.x;
            } else if (p.x > width + AndroidUtilities.dp(16)) {
                p.x = -AndroidUtilities.dp(8);
                p.prevX = p.x;
            }

            if (type == TYPE_RAIN) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(AndroidUtilities.dpf2(1.4f));
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setColor(0xFF9CD4FF);
                paint.setAlpha((int) (255 * p.alpha));
                canvas.drawLine(p.x, p.y, p.x - p.size * 0.25f, p.y + p.size, paint);
            } else if (type == TYPE_SPARKS) {
                int c = p.colorIdx == 0 ? 0xFF00E5FF : (p.colorIdx == 1 ? 0xFFFFB703 : (p.colorIdx == 2 ? 0xFFFF5E97 : 0xFF70F8BA));
                float flicker = 0.65f + 0.35f * (float) Math.sin(p.phase * 2.7f);
                float a = p.alpha * flicker;

                // Soft outer neon halo
                glowPaint.setStyle(Paint.Style.FILL);
                glowPaint.setColor(c);
                glowPaint.setAlpha((int) (68 * a));
                canvas.drawCircle(p.x, p.y, p.size * 3.1f, glowPaint);

                // Glowing ember tail
                glowPaint.setStyle(Paint.Style.STROKE);
                glowPaint.setStrokeCap(Paint.Cap.ROUND);
                glowPaint.setStrokeWidth(p.size * 1.1f);
                glowPaint.setAlpha((int) (145 * a));
                float tx = p.x - (p.x - p.prevX) * 3.5f;
                float ty = p.y - (p.y - p.prevY) * 3.5f;
                canvas.drawLine(tx, ty, p.x, p.y, glowPaint);

                // Bright saturated core + hot white center
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(c);
                paint.setAlpha((int) (235 * a));
                canvas.drawCircle(p.x, p.y, p.size, paint);

                paint.setColor(0xFFFFFFFF);
                paint.setAlpha((int) (210 * a));
                canvas.drawCircle(p.x, p.y, p.size * 0.45f, paint);
            } else if (type == TYPE_SAKURA) {
                paint.setStyle(Paint.Style.FILL);
                int c = p.colorIdx <= 1 ? 0xFFFF9EBB : (p.colorIdx == 2 ? 0xFFFFB7CE : 0xFFFFC8DD);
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

    public static void drawInputCap(Canvas canvas, int width, int topY, int type) {
        drawInputCap(canvas, 0, width, topY, type);
    }

    public static void drawInputCap(Canvas canvas, int leftX, int rightX, int topY, int type) {
        int width = rightX - leftX;
        if (canvas == null || width <= 0 || type <= TYPE_NONE) return;
        float dp1 = AndroidUtilities.dpf2(1f);

        if (type == TYPE_SNOW) {
            // Мягкая снежная шапка вдоль верхнего края поля ввода + мини-сосульки
            capPaint.setStyle(Paint.Style.FILL);
            capPaint.setColor(0xFFEAF6FF);
            capPaint.setAlpha(235);
            capPath.reset();
            capPath.moveTo(leftX, topY + dp1 * 2);
            int segs = 12;
            float segW = width / (float) segs;
            for (int i = 0; i < segs; i++) {
                float x1 = leftX + i * segW;
                float mid = x1 + segW * 0.5f;
                float x2 = x1 + segW;
                float bump = dp1 * (3.5f + (i % 3) * 1.4f);
                capPath.quadTo(mid, topY - bump, x2, topY + dp1 * 1.5f);
            }
            capPath.lineTo(rightX, topY + dp1 * 4);
            capPath.lineTo(leftX, topY + dp1 * 4);
            capPath.close();
            canvas.drawPath(capPath, capPaint);

            capPaint.setColor(0xFFFFFFFF);
            capPaint.setAlpha(200);
            for (int i = 1; i < segs; i += 2) {
                float ix = leftX + i * segW + segW * 0.3f;
                canvas.drawCircle(ix, topY + dp1 * 4.5f, dp1 * 1.8f, capPaint);
            }
        } else if (type == TYPE_SAKURA) {
            // Веточка сакуры с цветами по краям поля ввода
            capPaint.setStyle(Paint.Style.STROKE);
            capPaint.setStrokeCap(Paint.Cap.ROUND);
            capPaint.setStrokeWidth(dp1 * 2.2f);
            capPaint.setColor(0xFF5D3A3A);
            capPaint.setAlpha(220);

            capPath.reset();
            capPath.moveTo(leftX, topY + dp1 * 3);
            capPath.quadTo(leftX + dp1 * 38, topY - dp1 * 4, leftX + dp1 * 78, topY + dp1 * 1);
            capPath.moveTo(rightX, topY + dp1 * 3);
            capPath.quadTo(rightX - dp1 * 40, topY - dp1 * 4, rightX - dp1 * 82, topY + dp1 * 1);
            canvas.drawPath(capPath, capPaint);

            capPaint.setStyle(Paint.Style.FILL);
            float[][] blossoms = new float[][] {
                    { leftX + dp1 * 18, topY - dp1 * 1.5f },
                    { leftX + dp1 * 46, topY - dp1 * 2.2f },
                    { leftX + dp1 * 72, topY + dp1 * 0.8f },
                    { rightX - dp1 * 20, topY - dp1 * 1.5f },
                    { rightX - dp1 * 50, topY - dp1 * 2.5f },
                    { rightX - dp1 * 76, topY + dp1 * 0.8f },
            };
            for (float[] b : blossoms) {
                capPaint.setColor(0xFFFF8FAB);
                capPaint.setAlpha(240);
                for (int p = 0; p < 5; p++) {
                    double a = Math.PI * 2.0 * p / 5.0;
                    canvas.drawCircle(b[0] + (float) Math.cos(a) * dp1 * 3.2f, b[1] + (float) Math.sin(a) * dp1 * 3.2f, dp1 * 2.3f, capPaint);
                }
                capPaint.setColor(0xFFFFE5EC);
                canvas.drawCircle(b[0], b[1], dp1 * 1.6f, capPaint);
            }
        } else if (type == TYPE_SPARKS) {
            // Неоновая линия + огоньки над полем ввода
            capPaint.setStyle(Paint.Style.STROKE);
            capPaint.setStrokeWidth(dp1 * 2.0f);
            capPaint.setColor(0xFF00E5FF);
            capPaint.setAlpha(185);
            canvas.drawLine(leftX + dp1 * 12, topY + dp1, rightX - dp1 * 12, topY + dp1, capPaint);

            capPaint.setStyle(Paint.Style.FILL);
            for (int i = 1; i <= 7; i++) {
                float sx = leftX + width * (i / 8f);
                capPaint.setColor(i % 2 == 0 ? 0xFFFFB703 : 0xFF00E5FF);
                capPaint.setAlpha(230);
                canvas.drawCircle(sx, topY + dp1, dp1 * 2.4f, capPaint);
            }
        } else if (type == TYPE_RAIN) {
            // Капли дождя по краю ввода
            capPaint.setStyle(Paint.Style.FILL);
            capPaint.setColor(0xFF7DD3FC);
            capPaint.setAlpha(170);
            for (int i = 1; i < 12; i++) {
                float rx = leftX + width * (i / 12f);
                canvas.drawCircle(rx, topY + dp1 * (1.5f + (i % 3)), dp1 * 1.9f, capPaint);
            }
        }
    }
}
