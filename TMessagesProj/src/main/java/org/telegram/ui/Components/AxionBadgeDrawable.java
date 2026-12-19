package org.telegram.ui.Components;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.AxionConfig;

public class AxionBadgeDrawable extends Drawable {

    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint letterPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path aPath = new Path();
    private int style;
    private int sizePx;

    public AxionBadgeDrawable() {
        this(AxionConfig.axionBadgeStyle, AndroidUtilities.dp(17));
    }

    public AxionBadgeDrawable(int style, int sizePx) {
        this.style = style <= 0 ? 1 : style;
        this.sizePx = sizePx > 0 ? sizePx : AndroidUtilities.dp(17);
        letterPaint.setColor(Color.WHITE);
        letterPaint.setStyle(Paint.Style.STROKE);
        letterPaint.setStrokeCap(Paint.Cap.ROUND);
        letterPaint.setStrokeJoin(Paint.Join.ROUND);
        letterPaint.setTypeface(Typeface.DEFAULT_BOLD);
        setBounds(0, 0, this.sizePx, this.sizePx);
    }

    public static int[] getGradientColors(int style) {
        switch (style) {
            case 2: return new int[] { 0xFFA855F7, 0xFF6366F1 }; // Неон Фиолет
            case 3: return new int[] { 0xFFFFD700, 0xFFF59E0B }; // Золотой VIP
            case 4: return new int[] { 0xFF34D399, 0xFF059669 }; // Изумруд
            case 5: return new int[] { 0xFFFF8FAB, 0xFFEC4899 }; // Сакура
            case 6: return new int[] { 0xFFBAE6FD, 0xFF38BDF8 }; // Ледяной
            case 7: return new int[] { 0xFFFB7185, 0xFFE11D48 }; // Рубин
            default: return new int[] { 0xFF00E5FF, 0xFF2563EB }; // Классик Циан (стиль аватарки Axion)
        }
    }

    @Override
    public int getIntrinsicWidth() {
        return sizePx;
    }

    @Override
    public int getIntrinsicHeight() {
        return sizePx;
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        Rect b = getBounds();
        float w = b.width() > 0 ? b.width() : sizePx;
        float h = b.height() > 0 ? b.height() : sizePx;
        float cx = b.left + w / 2f;
        float cy = b.top + h / 2f;
        float rad = Math.min(w, h) * 0.30f;

        int[] colors = getGradientColors(style);
        bgPaint.setShader(new LinearGradient(b.left, b.top, b.left + w, b.top + h, colors[0], colors[1], Shader.TileMode.CLAMP));

        glowPaint.setColor(colors[0]);
        glowPaint.setAlpha(75);
        rect.set(b.left - w * 0.04f, b.top - h * 0.04f, b.left + w * 1.04f, b.top + h * 1.04f);
        canvas.drawRoundRect(rect, rad * 1.15f, rad * 1.15f, glowPaint);

        rect.set(b.left, b.top, b.left + w, b.top + h);
        canvas.drawRoundRect(rect, rad, rad, bgPaint);

        // Stylized Axion "A" glyph
        letterPaint.setStrokeWidth(Math.max(1.4f, w * 0.13f));
        aPath.reset();
        aPath.moveTo(cx - w * 0.24f, cy + h * 0.25f);
        aPath.lineTo(cx, cy - h * 0.26f);
        aPath.lineTo(cx + w * 0.24f, cy + h * 0.25f);
        canvas.drawPath(aPath, letterPaint);

        // Small crossbar
        canvas.drawLine(cx - w * 0.12f, cy + h * 0.08f, cx + w * 0.12f, cy + h * 0.08f, letterPaint);
    }

    @Override
    public void setAlpha(int alpha) {
        bgPaint.setAlpha(alpha);
        letterPaint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        bgPaint.setColorFilter(colorFilter);
        letterPaint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
