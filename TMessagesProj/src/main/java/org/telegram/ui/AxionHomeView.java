package org.telegram.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.telegram.messenger.AxionConfig;
import org.telegram.messenger.R;
import org.telegram.ui.Components.AxionBadgeDrawable;
import static org.telegram.messenger.AndroidUtilities.dp;

final class AxionHomeView extends LinearLayout {
    AxionHomeView(Context context, Runnable profile, Runnable appearance, Runnable plugins) {
        super(context);
        setPadding(dp(12), dp(10), dp(12), dp(12));
        LinearLayout panel = new LinearLayout(context);
        panel.setOrientation(VERTICAL);
        panel.setPadding(dp(10), dp(14), dp(10), dp(10));
        int[] accent = AxionBadgeDrawable.getGradientColors(AxionConfig.axionBadgeStyle);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xff101928, dark(accent[0]), dark(accent[1])});
        bg.setCornerRadius(dp(22));
        bg.setStroke(dp(1), 0x30ffffff);
        panel.setBackground(bg);
        addView(panel, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(context);
        title.setText("AxionGram  " + AxionConfig.VERSION);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setTextColor(Color.WHITE);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setCompoundDrawablesRelative(new AxionBadgeDrawable(AxionConfig.axionBadgeStyle, dp(25)), null, null, null);
        title.setCompoundDrawablePadding(dp(10));
        title.setPadding(dp(8), dp(2), dp(8), dp(16));
        panel.addView(title);

        LinearLayout row = new LinearLayout(context);
        row.setBaselineAligned(false);
        panel.addView(row, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        tile(row, R.drawable.settings_account, "Профиль", profile);
        tile(row, R.drawable.settings_chat, "Темы", appearance);
        tile(row, R.drawable.msg_add, "Плагины", plugins);
    }

    private static int dark(int c) {
        return Color.rgb(11 + Color.red(c) / 5, 17 + Color.green(c) / 5, 31 + Color.blue(c) / 5);
    }

    private void tile(LinearLayout row, int icon, String name, Runnable action) {
        TextView v = new TextView(getContext());
        v.setText(name);
        v.setGravity(Gravity.CENTER);
        v.setTextColor(Color.WHITE);
        v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        v.setPadding(dp(2), dp(12), dp(2), dp(12));
        Drawable glyph = getContext().getDrawable(icon);
        if (glyph != null) {
            glyph = glyph.mutate();
            glyph.setTint(Color.WHITE);
            glyph.setBounds(0, 0, dp(23), dp(23));
            v.setCompoundDrawables(null, glyph, null, null);
            v.setCompoundDrawablePadding(dp(6));
        }
        GradientDrawable card = new GradientDrawable();
        card.setColor(0x18ffffff);
        card.setCornerRadius(dp(14));
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x38ffffff), card, null));
        v.setOnClickListener(view -> action.run());
        LayoutParams lp = new LayoutParams(0, LayoutParams.MATCH_PARENT, 1f);
        lp.setMargins(dp(3), 0, dp(3), 0);
        row.addView(v, lp);
    }
}
