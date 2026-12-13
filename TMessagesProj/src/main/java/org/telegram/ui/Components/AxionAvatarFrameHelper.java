package org.telegram.ui.Components;

import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.SweepGradient;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.AxionConfig;
import org.telegram.messenger.ImageReceiver;

public class AxionAvatarFrameHelper {

    private static final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF rect = new RectF();
    private static final Path path = new Path();
    private static final Matrix gradMatrix = new Matrix();

    private static SweepGradient purpleGrad;
    private static SweepGradient goldGrad;
    private static SweepGradient candyGrad;

    private static void ensureGradients() {
        if (purpleGrad == null) {
            purpleGrad = new SweepGradient(0, 0,
                    new int[] { 0xFFA855F7, 0xFFEC4899, 0xFF00D2FF, 0xFFA855F7 }, null);
            goldGrad = new SweepGradient(0, 0,
                    new int[] { 0xFFFFD700, 0xFFFF8C00, 0xFFFFF59D, 0xFFFFD700 }, null);
            candyGrad = new SweepGradient(0, 0,
                    new int[] {
                            0xFFFF2A54, 0xFFFF2A54, 0xFFFFFFFF, 0xFFFFFFFF,
                            0xFFFF2A54, 0xFFFF2A54, 0xFFFFFFFF, 0xFFFFFFFF,
                            0xFFFF2A54, 0xFFFF2A54, 0xFFFFFFFF, 0xFFFFFFFF,
                            0xFFFF2A54
                    }, null);
        }
    }

    public static void drawFrame(Canvas canvas, ImageReceiver img) {
        if (img == null || canvas == null || !img.getVisible()) return;
        int style = AxionConfig.avatarGlowStyle;
        if (style <= 0) return;

        float x = img.getImageX();
        float y = img.getImageY();
        float w = img.getImageWidth();
        float h = img.getImageHeight();
        if (w <= AndroidUtilities.dp(10) || h <= AndroidUtilities.dp(10)) return;

        float alpha = img.getAlpha();
        if (alpha <= 0.02f) return;

        float cx = x + w / 2f;
        float cy = y + h / 2f;
        int[] radii = img.getRoundRadius();
        float rad = (radii != null && radii.length > 0 && radii[0] > 0)
                ? Math.min(w / 2f, radii[0])
                : Math.min(w / 2f, AndroidUtilities.dp(AxionConfig.avatarRadiusDp));

        drawFrame(canvas, x, y, w, h, cx, cy, rad, alpha, style);
    }

    public static void drawFrame(Canvas canvas, float x, float y, float w, float h, float cx, float cy, float rad, float alpha, int style) {
        if (style <= 0 || canvas == null) return;
        ensureGradients();

        float stroke = Math.min(AndroidUtilities.dpf2(2.1f), Math.max(AndroidUtilities.dpf2(1.3f), w * 0.036f));
        float inset = stroke * 0.45f;
        rect.set(x + inset, y + inset, x + w - inset, y + h - inset);
        float drawRad = Math.max(0f, rad - inset);

        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeWidth(stroke);
        ringPaint.setShader(null);

        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setStrokeWidth(stroke * 1.9f);
        glowPaint.setShader(null);

        if (style == 1) {
            glowPaint.setColor(0xFF00D2FF);
            glowPaint.setAlpha((int) (65 * alpha));
            canvas.drawRoundRect(rect, drawRad, drawRad, glowPaint);
            ringPaint.setColor(0xFF00E5FF);
            ringPaint.setAlpha((int) (235 * alpha));
            canvas.drawRoundRect(rect, drawRad, drawRad, ringPaint);
        } else if (style == 2) {
            gradMatrix.setTranslate(cx, cy);
            purpleGrad.setLocalMatrix(gradMatrix);
            ringPaint.setShader(purpleGrad);
            ringPaint.setAlpha((int) (240 * alpha));
            canvas.drawRoundRect(rect, drawRad, drawRad, ringPaint);
        } else if (style == 3) {
            gradMatrix.setTranslate(cx, cy);
            goldGrad.setLocalMatrix(gradMatrix);
            ringPaint.setShader(goldGrad);
            ringPaint.setAlpha((int) (245 * alpha));
            canvas.drawRoundRect(rect, drawRad, drawRad, ringPaint);
        } else if (style == 4) {
            // Аккуратная снежная шапка внутри верхнего края
            ringPaint.setColor(0xFF7DD3FC);
            ringPaint.setAlpha((int) (215 * alpha));
            canvas.drawRoundRect(rect, drawRad, drawRad, ringPaint);

            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(0xFFFFFFFF);
            fillPaint.setAlpha((int) (240 * alpha));
            float capR = w * 0.11f;
            canvas.drawCircle(cx - w * 0.18f, y + capR * 0.45f, capR * 0.85f, fillPaint);
            canvas.drawCircle(cx, y + capR * 0.25f, capR * 1.05f, fillPaint);
            canvas.drawCircle(cx + w * 0.18f, y + capR * 0.48f, capR * 0.8f, fillPaint);
        } else if (style == 5) {
            // Еловый венок с мини-огоньками
            ringPaint.setColor(0xFF15803D);
            ringPaint.setStrokeWidth(stroke * 1.15f);
            ringPaint.setAlpha((int) (235 * alpha));
            canvas.drawRoundRect(rect, drawRad, drawRad, ringPaint);

            fillPaint.setStyle(Paint.Style.FILL);
            float rOrb = Math.min(AndroidUtilities.dpf2(2.6f), w * 0.055f);
            float rRing = (w * 0.5f) - inset;
            int[] colors = { 0xFFEF4444, 0xFFFACC15, 0xFF38BDF8, 0xFFEF4444, 0xFFFACC15, 0xFF38BDF8 };
            for (int i = 0; i < 6; i++) {
                double ang = (Math.PI * 2.0 * i / 6.0) - Math.PI / 2.0;
                float ox = cx + (float) Math.cos(ang) * rRing;
                float oy = cy + (float) Math.sin(ang) * rRing;
                fillPaint.setColor(colors[i]);
                fillPaint.setAlpha((int) (245 * alpha));
                canvas.drawCircle(ox, oy, rOrb, fillPaint);
            }
        } else if (style == 6) {
            // Компактный колпак Санты (не выпирает на соседний ряд)
            ringPaint.setColor(0xFFE11D48);
            ringPaint.setAlpha((int) (225 * alpha));
            canvas.drawRoundRect(rect, drawRad, drawRad, ringPaint);

            fillPaint.setStyle(Paint.Style.FILL);
            path.reset();
            path.moveTo(x + w * 0.22f, y + h * 0.12f);
            path.lineTo(x + w * 0.54f, y - h * 0.07f);
            path.lineTo(x + w * 0.78f, y + h * 0.12f);
            path.close();
            fillPaint.setColor(0xFFDC2626);
            fillPaint.setAlpha((int) (245 * alpha));
            canvas.drawPath(path, fillPaint);

            fillPaint.setColor(0xFFFFFFFF);
            fillPaint.setAlpha((int) (250 * alpha));
            RectF fur = new RectF(x + w * 0.18f, y + h * 0.06f, x + w * 0.82f, y + h * 0.16f);
            canvas.drawRoundRect(fur, h * 0.05f, h * 0.05f, fillPaint);
            canvas.drawCircle(x + w * 0.56f, y - h * 0.07f, w * 0.065f, fillPaint);
        } else if (style == 7) {
            // Леденец Candy Cane
            gradMatrix.setTranslate(cx, cy);
            candyGrad.setLocalMatrix(gradMatrix);
            ringPaint.setShader(candyGrad);
            ringPaint.setAlpha((int) (240 * alpha));
            canvas.drawRoundRect(rect, drawRad, drawRad, ringPaint);
        }
    }
}
