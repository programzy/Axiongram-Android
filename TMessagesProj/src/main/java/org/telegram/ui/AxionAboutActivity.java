package org.telegram.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.AxionConfig;
import org.telegram.messenger.AxionPluginManager;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.R;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;

import java.io.File;

public class AxionAboutActivity extends BaseFragment {

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setTitle("О моде AxionGram");
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        ScrollView scrollView = new ScrollView(context);
        scrollView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(16), AndroidUtilities.dp(16), AndroidUtilities.dp(24));
        scrollView.addView(root, LayoutHelper.createScroll(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP));

        // Hero Banner Card
        LinearLayout hero = new LinearLayout(context);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        hero.setPadding(AndroidUtilities.dp(20), AndroidUtilities.dp(26), AndroidUtilities.dp(20), AndroidUtilities.dp(22));
        GradientDrawable heroBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[] { 0xFF091526, 0xFF0E294B, 0xFF006D9C }
        );
        heroBg.setCornerRadius(AndroidUtilities.dp(22));
        heroBg.setStroke(AndroidUtilities.dp(1), 0x4400D2FF);
        hero.setBackground(heroBg);

        TextView badge = new TextView(context);
        badge.setText("AX");
        badge.setTextColor(Color.WHITE);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 28);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setGravity(Gravity.CENTER);
        GradientDrawable badgeBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[] { 0xFF00E5FF, 0xFF2563EB }
        );
        badgeBg.setShape(GradientDrawable.OVAL);
        badge.setBackground(badgeBg);
        hero.addView(badge, LayoutHelper.createLinear(74, 74, Gravity.CENTER_HORIZONTAL, 0, 0, 0, 12));

        TextView title = new TextView(context);
        title.setText("AxionGram");
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 24);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        hero.addView(title, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 0, 0, 0, 6));

        TextView verPill = new TextView(context);
        verPill.setText("  v" + AxionConfig.VERSION + " • Telegram 13.2.2 • arm64-v8a  ");
        verPill.setTextColor(0xFF9BE7FF);
        verPill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        verPill.setTypeface(Typeface.DEFAULT_BOLD);
        verPill.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(4), AndroidUtilities.dp(10), AndroidUtilities.dp(4));
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setColor(0x3300D2FF);
        pillBg.setCornerRadius(AndroidUtilities.dp(12));
        verPill.setBackground(pillBg);
        hero.addView(verPill, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 0, 0, 0, 12));

        TextView sub = new TextView(context);
        sub.setText("Двойное касание для заметок, пауза плагинов и отдельный отчёт о последнем сбое.");
        sub.setTextColor(0xFFD6E6F2);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        sub.setGravity(Gravity.CENTER);
        hero.addView(sub, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        root.addView(hero, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));

        // Quick Action Buttons Row
        LinearLayout actionsRow = new LinearLayout(context);
        actionsRow.setOrientation(LinearLayout.HORIZONTAL);

        actionsRow.addView(makeActionButton(context, "📢 Канал @axion_gram", 0xFF0284C7, v -> {
            Browser.openUrl(context, "https://t.me/axion_gram");
        }), LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 6, 0));

        actionsRow.addView(makeActionButton(context, "📦 GitHub Releases", 0xFF334155, v -> {
            Browser.openUrl(context, "https://github.com/programzy/Axiongram-Android/releases");
        }), LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 6, 0, 0, 0));

        root.addView(actionsRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        LinearLayout toolsRow = new LinearLayout(context);
        toolsRow.setOrientation(LinearLayout.HORIZONTAL);

        toolsRow.addView(makeActionButton(context, "🧹 Очистить кэш", 0xFF0F766E, v -> {
            long freed = clearTempCache(context);
            BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check,
                    "Очищено: " + AndroidUtilities.formatFileSize(freed)).show();
        }), LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 6, 0));

        toolsRow.addView(makeActionButton(context, "📋 Копировать инфо", 0xFF475569, v -> {
            String info = "AxionGram v" + AxionConfig.VERSION + " | Telegram 13.2.2 | Android " + Build.VERSION.RELEASE + " (SDK " + Build.VERSION.SDK_INT + ") | " + Build.MANUFACTURER + " " + Build.MODEL;
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("axion_info", info));
                BulletinFactory.of(this).createCopyBulletin("Информация о клиенте скопирована").show();
            }
        }), LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 6, 0, 0, 0));

        root.addView(toolsRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 16));

        // Feature Highlight Cards
        root.addView(makeFeatureCard(context, "🧩 Платформа плагинов .axn",
                "Устанавливайте и экспортируйте плагины в 1 тап прямо из чата или проводника. Активных: " + AxionPluginManager.getInstalledCount()));
        root.addView(makeFeatureCard(context, "🎨 Живой визуал и темы",
                "Встроенные темы, 10 шрифтов, новогодние и неоновые рамки аватарок, 3D-параллакс и декор поля ввода."));
        root.addView(makeFeatureCard(context, "🎙 Голосовой модулятор и инструменты",
                "Меняйте голос на лету (Робот, Бас, Бурундук, Рация, Эхо), настраивайте двойной тап и быстрые команды."));
        root.addView(makeFeatureCard(context, "🛡 Приватность и защита",
                "Режим призрака, режим стримера, Privacy Blur в недавних, анти-удаление (пойманных: " + AxionConfig.statDeletedCaught + ") и история правок."));

        fragmentView = scrollView;
        return fragmentView;
    }

    private View makeActionButton(Context ctx, String label, int color, View.OnClickListener listener) {
        TextView btn = new TextView(ctx);
        btn.setText(label);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(12), AndroidUtilities.dp(10), AndroidUtilities.dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(AndroidUtilities.dp(14));
        btn.setBackground(bg);
        btn.setOnClickListener(listener);
        return btn;
    }

    private View makeFeatureCard(Context ctx, String title, String desc) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(14), AndroidUtilities.dp(16), AndroidUtilities.dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        bg.setCornerRadius(AndroidUtilities.dp(16));
        card.setBackground(bg);

        TextView t = new TextView(ctx);
        t.setText(title);
        t.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        t.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(t, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 4));

        TextView d = new TextView(ctx);
        d.setText(desc);
        d.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2));
        d.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        card.addView(d, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        LinearLayout.LayoutParams lp = LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10);
        card.setLayoutParams(lp);
        return card;
    }

    private long clearTempCache(Context ctx) {
        long freed = 0;
        try {
            File cache = ctx.getCacheDir();
            freed += deleteDirContents(cache);
            File ext = ctx.getExternalCacheDir();
            freed += deleteDirContents(ext);
        } catch (Throwable ignored) {}
        return freed;
    }

    private long deleteDirContents(File dir) {
        long size = 0;
        if (dir == null || !dir.exists() || !dir.isDirectory()) return 0;
        File[] files = dir.listFiles();
        if (files == null) return 0;
        for (File f : files) {
            if (f.isDirectory()) {
                size += deleteDirContents(f);
                f.delete();
            } else {
                long len = f.length();
                if (f.delete()) size += len;
            }
        }
        return size;
    }
}
