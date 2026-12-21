package org.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.AxionConfig;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import java.util.ArrayList;

public class AxionVisualsActivity extends UniversalFragment {

    private static final int ID_PREVIEW = 1;
    private static final int ID_BUBBLE_RADIUS = 2;
    private static final int ID_ANIM_SPEED = 3;
    private static final int ID_AXION_HEADER = 4;
    private static final int ID_HIDE_STORIES = 5;
    private static final int ID_SMOOTH_TYPING = 6;
    private static final int ID_SHOW_SECONDS = 7;
    private static final int ID_DISABLE_NEXT_CHANNEL = 8;
    private static final int ID_SHOW_PEER_ID = 9;
    private static final int ID_APP_ICON = 10;
    private static final int ID_FONT_STYLE = 11;
    private static final int ID_AVATAR_RADIUS = 12;
    private static final int ID_CHAT_SNOW = 13;
    private static final int ID_ID_COLOR = 14;
    private static final int ID_HIDE_PHONE = 15;
    private static final int ID_AVATAR_GLOW = 16;
    private static final int ID_BUBBLE_ALPHA = 17;
    private static final int ID_PRIVACY_BLUR = 18;
    private static final int ID_AXION_THEMES = 19;
    private static final int ID_PARALLAX_3D = 20;
    private static final int ID_IOS_BLUR_MENU = 21;
    private static final int ID_COMPACT_AVATARS = 22;
    private static final int ID_DOUBLE_TAP = 23;
    private static final int ID_CHAR_COUNTER = 24;
    private static final int ID_BADGE_STYLE = 25;
    private static final int ID_PARTICLE_DENSITY = 26;

    private LinearLayout previewContainer;
    private TextView headerPreviewTv;
    private TextView avatarPreviewTv;
    private LinearLayout inBubble;
    private LinearLayout outBubble;
    private TextView inTv;
    private TextView outTv;
    private TextView timeInTv;
    private TextView timeOutTv;

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        fragmentView = super.createView(context);
        listView.setSections();
        listView.setSectionsDrawBackground(true);
        return fragmentView;
    }

    @Override
    protected RecyclerListView getListViewForSimpleGlass() {
        return listView;
    }

    @Override
    public boolean isSupportEdgeToEdge() {
        return true;
    }

    @Override
    protected CharSequence getTitle() {
        return "Внешний вид и визуал";
    }

    private View getOrCreatePreview(Context context) {
        if (previewContainer == null) {
            previewContainer = new LinearLayout(context);
            previewContainer.setOrientation(LinearLayout.VERTICAL);
            previewContainer.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(12), AndroidUtilities.dp(14), AndroidUtilities.dp(14));
            GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[] { 0xFF0E1621, 0xFF182533 });
            bg.setCornerRadius(AndroidUtilities.dp(16));
            previewContainer.setBackground(bg);

            headerPreviewTv = new TextView(context);
            headerPreviewTv.setTextColor(Color.WHITE);
            headerPreviewTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            headerPreviewTv.setTypeface(Typeface.DEFAULT_BOLD);
            headerPreviewTv.setPadding(AndroidUtilities.dp(2), 0, 0, AndroidUtilities.dp(10));
            previewContainer.addView(headerPreviewTv);

            LinearLayout inRow = new LinearLayout(context);
            inRow.setOrientation(LinearLayout.HORIZONTAL);
            inRow.setGravity(Gravity.BOTTOM);

            avatarPreviewTv = new TextView(context);
            avatarPreviewTv.setText("A");
            avatarPreviewTv.setTextColor(Color.WHITE);
            avatarPreviewTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            avatarPreviewTv.setTypeface(Typeface.DEFAULT_BOLD);
            avatarPreviewTv.setGravity(Gravity.CENTER);
            inRow.addView(avatarPreviewTv, LayoutHelper.createLinear(38, 38, 0, 0, 8, 0));

            inBubble = new LinearLayout(context);
            inBubble.setOrientation(LinearLayout.VERTICAL);
            inBubble.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(8), AndroidUtilities.dp(12), AndroidUtilities.dp(8));
            inTv = new TextView(context);
            inTv.setText("Привет! Оцени новый стиль и шрифт в AxionGram");
            inTv.setTextColor(Color.WHITE);
            inTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            inBubble.addView(inTv);
            timeInTv = new TextView(context);
            timeInTv.setTextColor(0x99FFFFFF);
            timeInTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
            timeInTv.setGravity(Gravity.RIGHT);
            inBubble.addView(timeInTv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 0));
            inRow.addView(inBubble, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));
            previewContainer.addView(inRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 28, 10));

            outBubble = new LinearLayout(context);
            outBubble.setOrientation(LinearLayout.VERTICAL);
            outBubble.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(8), AndroidUtilities.dp(12), AndroidUtilities.dp(8));
            outTv = new TextView(context);
            outTv.setText("Всё меняется прямо в реальном времени ✨");
            outTv.setTextColor(Color.WHITE);
            outTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            outBubble.addView(outTv);
            timeOutTv = new TextView(context);
            timeOutTv.setTextColor(0xBBFFFFFF);
            timeOutTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
            timeOutTv.setGravity(Gravity.RIGHT);
            outBubble.addView(timeOutTv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 0));
            previewContainer.addView(outBubble, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.RIGHT, 48, 0, 0, 0));
        }
        updatePreviewStyles();
        return previewContainer;
    }

    private void updatePreviewStyles() {
        if (inBubble == null || outBubble == null) return;
        float r = AndroidUtilities.dp(AxionConfig.bubbleRadius);
        int bAlpha = Math.round(255f * (AxionConfig.bubbleAlpha / 100f));
        GradientDrawable inBg = new GradientDrawable();
        inBg.setColor(0xFF212D3B);
        inBg.setAlpha(bAlpha);
        inBg.setCornerRadius(r);
        inBubble.setBackground(inBg);

        GradientDrawable outBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[] { 0xFF2B5278, 0xFF2366A8 });
        outBg.setAlpha(bAlpha);
        outBg.setCornerRadius(r);
        outBubble.setBackground(outBg);

        if (avatarPreviewTv != null) {
            GradientDrawable avBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[] { 0xFF00C6FF, 0xFF0072FF });
            avBg.setCornerRadius(AndroidUtilities.dp(AxionConfig.avatarRadiusDp));
            int glow = AxionConfig.getAvatarGlowColor();
            if (glow != 0) {
                avBg.setStroke(AndroidUtilities.dp(2), glow);
            }
            avatarPreviewTv.setBackground(avBg);
        }

        Typeface tf = AndroidUtilities.getTypeface("fonts/rmedium.ttf");
        Typeface tfReg = AndroidUtilities.getTypeface("fonts/rregular.ttf");
        if (inTv != null) inTv.setTypeface(tfReg);
        if (outTv != null) outTv.setTypeface(tfReg);
        if (headerPreviewTv != null) {
            headerPreviewTv.setTypeface(tf);
            headerPreviewTv.setText(AxionConfig.axionHeaderTitle ? "AxionGram" : "Telegram");
        }
        if (timeInTv != null) timeInTv.setTypeface(tfReg);
        if (timeOutTv != null) timeOutTv.setTypeface(tfReg);

        timeInTv.setText(AxionConfig.showSecondsInTime ? "21:48:12" : "21:48");
        timeOutTv.setText(AxionConfig.showSecondsInTime ? "21:48:35 ✓✓" : "21:48 ✓✓");
    }

    private void broadcastLiveVisualUpdate() {
        updatePreviewStyles();
        try {
            NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.reloadInterface);
            NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.updateInterfaces, MessagesController.UPDATE_MASK_ALL);
        } catch (Throwable ignored) {}
        if (listView != null && listView.adapter != null) listView.adapter.update(true);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        AxionConfig.loadConfig();
        Context ctx = getContext();
        if (ctx != null) {
            items.add(UItem.asCustom(ID_PREVIEW, getOrCreatePreview(ctx)));
        }

        items.add(UItem.asHeader("Стиль чатов и анимации"));
        items.add(UItem.asButton(ID_AXION_THEMES, R.drawable.msg_theme, "Темы AxionGram", Theme.getCurrentTheme() != null ? Theme.getCurrentTheme().name : "Axion Dark"));
        items.add(UItem.asButton(ID_APP_ICON, R.drawable.msg_settings_old, "Иконка приложения", getAppIconLabel()));
        items.add(UItem.asButton(ID_FONT_STYLE, R.drawable.msg_edit, "Шрифт интерфейса", getFontLabel()));
        items.add(UItem.asButton(ID_AVATAR_RADIUS, R.drawable.settings_account, "Форма аватарок", getAvatarLabel()));
        items.add(UItem.asCheck(ID_COMPACT_AVATARS, "Компактные аватарки в списке чатов").setChecked(AxionConfig.compactAvatars));
        items.add(UItem.asButton(ID_AVATAR_GLOW, R.drawable.msg_palette, "Рамка аватарок (новогодние и неон)", AxionConfig.getAvatarGlowName()));
        items.add(UItem.asButton(ID_BUBBLE_RADIUS, R.drawable.settings_chat, "Форма пузырей сообщений", getBubbleLabel()));
        items.add(UItem.asButton(ID_BUBBLE_ALPHA, R.drawable.msg_theme, "Прозрачность пузырей (Glass)", AxionConfig.getBubbleAlphaName()));
        items.add(UItem.asButton(ID_DOUBLE_TAP, R.drawable.msg_forward, "Двойной тап по сообщению", AxionConfig.getDoubleTapActionName()));
        items.add(UItem.asCheck(ID_CHAR_COUNTER, "Счётчик символов при вводе").setChecked(AxionConfig.showCharCounter));
        items.add(UItem.asButton(ID_ANIM_SPEED, R.drawable.settings_power, "Скорость анимаций", getSpeedLabel()));
        items.add(UItem.asCheck(ID_SMOOTH_TYPING, "Плавный курсор и набор текста").setChecked(AxionConfig.smoothTyping));
        items.add(UItem.asCheck(ID_SHOW_SECONDS, "Секунды во времени сообщений (HH:mm:ss)").setChecked(AxionConfig.showSecondsInTime));
        items.add(UItem.asButton(ID_CHAT_SNOW, R.drawable.msg_theme, "Эффект частиц и шапка ввода", AxionConfig.getParticleEffectName()));
        items.add(UItem.asButton(ID_PARTICLE_DENSITY, R.drawable.settings_power, "Интенсивность частиц", AxionConfig.getParticleDensityName()));
        items.add(UItem.asButton(ID_BADGE_STYLE, R.drawable.msg_palette, "Значок Axion рядом с ником", AxionConfig.getAxionBadgeName()));
        items.add(UItem.asCheck(ID_PARALLAX_3D, "3D-параллакс в чатах (гироскоп)").setChecked(AxionConfig.parallax3d));
        items.add(UItem.asCheck(ID_IOS_BLUR_MENU, "Выделение сообщений как на iPhone (размытый фон)").setChecked(AxionConfig.iosBlurMenu));

        items.add(UItem.asHeader("Главный экран, профиль и приватность"));
        items.add(UItem.asCheck(ID_AXION_HEADER, "Заголовок «AxionGram» вместо Telegram").setChecked(AxionConfig.axionHeaderTitle));
        items.add(UItem.asCheck(ID_HIDE_STORIES, "Скрыть истории (Stories)").setChecked(AxionConfig.hideStories));
        items.add(UItem.asCheck(ID_DISABLE_NEXT_CHANNEL, "Отключить переход на следующий канал").setChecked(AxionConfig.disableNextChannel));
        items.add(UItem.asCheck(ID_SHOW_PEER_ID, "Отображать ID пользователя / чата").setChecked(AxionConfig.showPeerId));
        items.add(UItem.asButton(ID_ID_COLOR, R.drawable.msg_palette, "Цвет ID в профиле", AxionConfig.getIdColorName()));
        items.add(UItem.asCheck(ID_HIDE_PHONE, "Режим стримера (скрывать номер)").setChecked(AxionConfig.hidePhone));
        items.add(UItem.asCheck(ID_PRIVACY_BLUR, "Скрывать экран в фоне (Privacy Blur)").setChecked(AxionConfig.privacyBlur));
        items.add(UItem.asShadow("Все визуальные изменения применяются и отображаются в реальном времени."));
    }

    private String getAppIconLabel() {
        for (LauncherIconController.LauncherIcon icon : LauncherIconController.LauncherIcon.values()) {
            if (LauncherIconController.isEnabled(icon)) {
                return LocaleController.getString(icon.title);
            }
        }
        return "Стандарт";
    }

    private String getFontLabel() {
        switch (AxionConfig.customFontStyle) {
            case 1: return "System Sans";
            case 2: return "Merriweather Serif";
            case 3: return "Gram Display";
            case 4: return "Light";
            case 5: return "Condensed";
            case 6: return "Monospace";
            case 7: return "Extra Bold";
            case 8: return "Casual";
            case 9: return "Thin";
            default: return "Roboto";
        }
    }

    private String getAvatarLabel() {
        int r = AxionConfig.avatarRadiusDp;
        if (r <= 4) return "Квадратные (4dp)";
        if (r <= 8) return "Закруглённые (8dp)";
        if (r <= 14) return "Мягкие (14dp)";
        return "Круглые (21dp)";
    }

    private String getBubbleLabel() {
        int r = AxionConfig.bubbleRadius;
        if (r <= 4) return "Острые (4dp)";
        if (r <= 8) return "Строгие (8dp)";
        if (r == 17) return "Стандарт (17dp)";
        if (r == 20) return "iPhone (20dp)";
        return "Капля (" + r + "dp)";
    }

    private String getSpeedLabel() {
        if (AxionConfig.animationSpeed >= 1.9f) return "Молниеносная (2.0x)";
        if (AxionConfig.animationSpeed >= 1.4f) return "Быстрая (1.5x)";
        return "Обычная (1.0x)";
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_AXION_THEMES) {
            showThemesPicker();
            return;
        } else if (item.id == ID_APP_ICON) {
            showAppIconPicker();
            return;
        } else if (item.id == ID_PARALLAX_3D) {
            AxionConfig.setParallax3d(!AxionConfig.parallax3d);
        } else if (item.id == ID_IOS_BLUR_MENU) {
            AxionConfig.setIosBlurMenu(!AxionConfig.iosBlurMenu);
        } else if (item.id == ID_COMPACT_AVATARS) {
            AxionConfig.setCompactAvatars(!AxionConfig.compactAvatars);
        } else if (item.id == ID_CHAR_COUNTER) {
            AxionConfig.setShowCharCounter(!AxionConfig.showCharCounter);
        } else if (item.id == ID_DOUBLE_TAP) {
            showDoubleTapPicker();
            return;
        } else if (item.id == ID_BADGE_STYLE) {
            showBadgeStylePicker();
            return;
        } else if (item.id == ID_PARTICLE_DENSITY) {
            showParticleDensityPicker();
            return;
        } else if (item.id == ID_FONT_STYLE) {
            showFontPicker();
            return;
        } else if (item.id == ID_AVATAR_RADIUS) {
            showAvatarPicker();
            return;
        } else if (item.id == ID_BUBBLE_RADIUS) {
            showBubblePicker();
            return;
        } else if (item.id == ID_ANIM_SPEED) {
            showSpeedPicker();
            return;
        } else if (item.id == ID_AXION_HEADER) {
            AxionConfig.setAxionHeaderTitle(!AxionConfig.axionHeaderTitle);
        } else if (item.id == ID_HIDE_STORIES) {
            AxionConfig.setHideStories(!AxionConfig.hideStories);
        } else if (item.id == ID_SMOOTH_TYPING) {
            AxionConfig.setSmoothTyping(!AxionConfig.smoothTyping);
        } else if (item.id == ID_SHOW_SECONDS) {
            AxionConfig.setShowSecondsInTime(!AxionConfig.showSecondsInTime);
        } else if (item.id == ID_DISABLE_NEXT_CHANNEL) {
            AxionConfig.setDisableNextChannel(!AxionConfig.disableNextChannel);
        } else if (item.id == ID_SHOW_PEER_ID) {
            AxionConfig.setShowPeerId(!AxionConfig.showPeerId);
        } else if (item.id == ID_CHAT_SNOW) {
            showParticlesPicker();
            return;
        } else if (item.id == ID_AVATAR_GLOW) {
            showAvatarGlowPicker();
            return;
        } else if (item.id == ID_BUBBLE_ALPHA) {
            showBubbleAlphaPicker();
            return;
        } else if (item.id == ID_PRIVACY_BLUR) {
            AxionConfig.setPrivacyBlur(!AxionConfig.privacyBlur);
        } else if (item.id == ID_ID_COLOR) {
            showIdColorPicker();
            return;
        } else if (item.id == ID_HIDE_PHONE) {
            AxionConfig.setHidePhone(!AxionConfig.hidePhone);
        }
        broadcastLiveVisualUpdate();
    }

    private void showParticlesPicker() {
        Context context = getParentActivity();
        if (context == null) return;
        final String[] labels = new String[] { "Выкл", "❄️ Снег", "✨ Неоновые искры", "🌧️ Дождь", "🌸 Сакура", "🌠 Падающие звёзды", "💫 Светлячки" };
        new AlertDialog.Builder(context, getResourceProvider())
                .setTitle("Эффект частиц в чатах")
                .setItems(labels, (d, which) -> {
                    AxionConfig.setParticleEffect(which);
                    broadcastLiveVisualUpdate();
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, "Эффект: " + AxionConfig.getParticleEffectName()).show();
                })
                .show();
    }

    private void showParticleDensityPicker() {
        Context context = getParentActivity();
        if (context == null) return;
        final String[] labels = new String[] { "Лёгкая (32 частицы)", "Средняя (64 частицы)", "Густая (96 частиц)" };
        new AlertDialog.Builder(context, getResourceProvider())
                .setTitle("Интенсивность частиц")
                .setItems(labels, (d, which) -> {
                    AxionConfig.setParticleDensity(which);
                    broadcastLiveVisualUpdate();
                })
                .show();
    }

    private void showBadgeStylePicker() {
        Context context = getParentActivity();
        if (context == null) return;
        final String[] labels = new String[] {
                "Скрыт",
                "Классик Циан (стиль аватарки)",
                "Неон Фиолет",
                "Золотой VIP",
                "Изумруд",
                "Сакура",
                "Ледяной",
                "Рубин"
        };
        android.widget.ScrollView sv = new android.widget.ScrollView(context);
        LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(8), AndroidUtilities.dp(16), AndroidUtilities.dp(8));
        sv.addView(list);
        final AlertDialog[] holder = new AlertDialog[1];
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(10), AndroidUtilities.dp(8), AndroidUtilities.dp(10));
            if (idx > 0) {
                android.widget.ImageView iv = new android.widget.ImageView(context);
                iv.setImageDrawable(new org.telegram.ui.Components.AxionBadgeDrawable(idx, AndroidUtilities.dp(24)));
                row.addView(iv, LayoutHelper.createLinear(24, 24, 0, 0, 14, 0));
            } else {
                View empty = new View(context);
                row.addView(empty, LayoutHelper.createLinear(24, 24, 0, 0, 14, 0));
            }
            TextView tv = new TextView(context);
            tv.setText(labels[i] + (AxionConfig.axionBadgeStyle == idx ? "  ✓" : ""));
            tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            tv.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
            row.addView(tv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
            row.setOnClickListener(v -> {
                AxionConfig.setAxionBadgeStyle(idx);
                broadcastLiveVisualUpdate();
                BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, "Значок: " + AxionConfig.getAxionBadgeName()).show();
                if (holder[0] != null) holder[0].dismiss();
            });
            list.addView(row);
        }
        holder[0] = new AlertDialog.Builder(context, getResourceProvider())
                .setTitle("Значок Axion рядом с ником")
                .setView(sv)
                .setNegativeButton("Закрыть", null)
                .create();
        holder[0].show();
    }

    private void showAvatarGlowPicker() {
        Context context = getParentActivity();
        if (context == null) return;
        final String[] labels = new String[] {
                "Выкл",
                "Неон циан",
                "Фиолетовый неон",
                "Золотой VIP",
                "❄️ Снежная шапка (Новый год)",
                "🎄 Еловый венок (Новый год)",
                "🎅 Колпак Санты (Новый год)",
                "🍬 Леденец Candy (Новый год)"
        };
        new AlertDialog.Builder(context, getResourceProvider())
                .setTitle("Рамка аватарок")
                .setItems(labels, (d, which) -> {
                    AxionConfig.setAvatarGlowStyle(which);
                    broadcastLiveVisualUpdate();
                })
                .show();
    }

    private void showBubbleAlphaPicker() {
        Context context = getParentActivity();
        if (context == null) return;
        final String[] labels = new String[] { "Обычный (100%)", "Лёгкий (85%)", "Glass (70%)", "Сильный Glass (55%)" };
        final int[] vals = new int[] { 100, 85, 70, 55 };
        new AlertDialog.Builder(context, getResourceProvider())
                .setTitle("Прозрачность пузырей")
                .setItems(labels, (d, which) -> {
                    AxionConfig.setBubbleAlpha(vals[which]);
                    broadcastLiveVisualUpdate();
                })
                .show();
    }

    private void showIdColorPicker() {
        Context context = getParentActivity();
        if (context == null) return;
        final String[] labels = new String[] {
                "Мягкий серый (по умолчанию)",
                "Спокойный синий",
                "Мятный зелёный",
                "Нежный фиолетовый",
                "Яркий циан"
        };
        new AlertDialog.Builder(context, getResourceProvider())
                .setTitle("Цвет ID в профиле")
                .setItems(labels, (d, which) -> {
                    AxionConfig.setIdColorIndex(which);
                    broadcastLiveVisualUpdate();
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, "Цвет ID обновлён").show();
                })
                .show();
    }

    private void showThemesPicker() {
        Context context = getParentActivity();
        if (context == null) return;
        final String[][] items = new String[][] {
                {"Axion Dark", "Axion Dark (Cyber Cyan)", "0xFF00D2FF"},
                {"Axion OLED", "Axion OLED (Чистый чёрный)", "0xFF00A8FF"},
                {"Axion Sakura", "Axion Sakura (Сакура)", "0xFFFF7597"},
                {"Axion Emerald", "Axion Emerald (Изумруд)", "0xFF10B981"},
                {"Axion Amethyst", "Axion Amethyst (Аметист)", "0xFFA855F7"},
                {"Axion Sunset", "Axion Sunset (Золотой закат)", "0xFFF59E0B"},
                {"Axion Frost", "Axion Frost (Ледяная)", "0xFF7DD3FC"},
                {"Axion Crimson", "Axion Crimson (Рубин)", "0xFFFF3B5C"},
                {"Axion Ocean", "Axion Ocean (Океан)", "0xFF06B6D4"},
                {"Axion Lavender", "Axion Lavender (Лаванда)", "0xFFC084FC"},
                {"Axion Neon Mint", "Axion Neon Mint (Кибер-мята)", "0xFF2DD4BF"},
                {"Axion Rose Gold", "Axion Rose Gold (Розовое золото)", "0xFFFB7185"},
                {"Dark Blue", "Dark Blue (Тёмно-синяя)", "0xFF3E88F7"},
                {"Night", "Night (Тёмная)", "0xFF5288C1"},
                {"Arctic Blue", "Arctic (Светлая)", "0xFF3A86FF"},
                {"Day", "Day (Классическая)", "0xFF2AABEE"}
        };

        android.widget.ScrollView sv = new android.widget.ScrollView(context);
        LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(8), AndroidUtilities.dp(16), AndroidUtilities.dp(8));
        sv.addView(list);

        final AlertDialog[] holder = new AlertDialog[1];
        String activeName = Theme.getCurrentTheme() != null ? Theme.getCurrentTheme().name : "";
        for (final String[] entry : items) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(10), AndroidUtilities.dp(8), AndroidUtilities.dp(10));

            View dot = new View(context);
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setColor((int) Long.parseLong(entry[2].substring(2), 16));
            dot.setBackground(gd);
            row.addView(dot, LayoutHelper.createLinear(28, 28, 0, 0, 14, 0));

            TextView tv = new TextView(context);
            tv.setText(entry[1] + (entry[0].equals(activeName) ? "  ✓" : ""));
            tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            tv.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
            row.addView(tv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

            row.setOnClickListener(v -> {
                Theme.ThemeInfo ti = Theme.getTheme(entry[0]);
                if (ti != null) {
                    try {
                        Theme.selectedAutoNightType = Theme.AUTO_NIGHT_TYPE_NONE;
                        MessagesController.getGlobalMainSettings().edit().putInt("selectedAutoNightType", Theme.AUTO_NIGHT_TYPE_NONE).apply();
                    } catch (Throwable ignored) {}
                    boolean dark = ti.isDark();
                    Theme.applyTheme(ti, false);
                    if (dark) {
                        Theme.applyTheme(ti, true);
                    }
                    NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.didSetNewTheme, 0);
                    if (getParentLayout() != null) {
                        getParentLayout().rebuildAllFragmentViews(true, true);
                    }
                    broadcastLiveVisualUpdate();
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, "Тема «" + entry[0] + "» применена").show();
                }
                if (holder[0] != null) holder[0].dismiss();
            });
            list.addView(row);
        }

        holder[0] = new AlertDialog.Builder(context, getResourceProvider())
                .setTitle("Темы AxionGram")
                .setView(sv)
                .setNegativeButton("Закрыть", null)
                .create();
        holder[0].show();
    }

    private void showAppIconPicker() {
        Context context = getParentActivity();
        if (context == null) return;
        final LauncherIconController.LauncherIcon[] icons = LauncherIconController.LauncherIcon.values();

        android.widget.ScrollView sv = new android.widget.ScrollView(context);
        LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(8), AndroidUtilities.dp(16), AndroidUtilities.dp(8));
        sv.addView(list);

        final AlertDialog[] holder = new AlertDialog[1];
        for (final LauncherIconController.LauncherIcon icon : icons) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(8), AndroidUtilities.dp(8), AndroidUtilities.dp(8));

            android.widget.ImageView iconPreview = new android.widget.ImageView(context);
            try {
                if (android.os.Build.VERSION.SDK_INT >= 26) {
                    android.graphics.drawable.Drawable bgD = androidx.core.content.ContextCompat.getDrawable(context, icon.background);
                    android.graphics.drawable.Drawable fgD = androidx.core.content.ContextCompat.getDrawable(context, icon.foreground);
                    iconPreview.setImageDrawable(new android.graphics.drawable.AdaptiveIconDrawable(bgD, fgD));
                } else {
                    iconPreview.setBackgroundResource(icon.background);
                    iconPreview.setImageResource(icon.foreground);
                }
                iconPreview.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
            } catch (Throwable ignored) {}
            if (android.os.Build.VERSION.SDK_INT >= 21) {
                iconPreview.setClipToOutline(true);
                iconPreview.setOutlineProvider(new android.view.ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, android.graphics.Outline outline) {
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), AndroidUtilities.dp(12));
                    }
                });
            }
            row.addView(iconPreview, LayoutHelper.createLinear(46, 46, 0, 0, 14, 0));

            TextView tv = new TextView(context);
            boolean active = LauncherIconController.isEnabled(icon);
            tv.setText(LocaleController.getString(icon.title) + (active ? "  ✓" : ""));
            tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            tv.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            tv.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
            row.addView(tv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

            row.setOnClickListener(v -> {
                LauncherIconController.setIcon(icon);
                broadcastLiveVisualUpdate();
                BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, "Иконка изменена").show();
                if (holder[0] != null) holder[0].dismiss();
            });
            list.addView(row);
        }

        holder[0] = new AlertDialog.Builder(context, getResourceProvider())
                .setTitle("Иконка приложения")
                .setView(sv)
                .setNegativeButton("Закрыть", null)
                .create();
        holder[0].show();
    }

    private void showFontPicker() {
        Context context = getParentActivity();
        if (context == null) return;
        final String[] labels = new String[] {
                "Roboto",
                "System Sans",
                "Merriweather Serif",
                "Gram Display",
                "Light",
                "Condensed",
                "Monospace",
                "Extra Bold",
                "Casual",
                "Thin"
        };
        new AlertDialog.Builder(context, getResourceProvider())
                .setTitle("Шрифт интерфейса")
                .setItems(labels, (d, which) -> {
                    AxionConfig.setCustomFontStyle(which);
                    AndroidUtilities.clearTypefaceCache();
                    broadcastLiveVisualUpdate();
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, "Шрифт применён").show();
                })
                .show();
    }

    private void showAvatarPicker() {
        Context context = getParentActivity();
        if (context == null) return;
        final String[] labels = new String[] { "Круглые (21dp)", "Мягкие (14dp)", "Закруглённые (8dp)", "Квадратные (4dp)" };
        final int[] vals = new int[] { 21, 14, 8, 4 };
        new AlertDialog.Builder(context, getResourceProvider())
                .setTitle("Форма аватарок")
                .setItems(labels, (d, which) -> {
                    AxionConfig.setAvatarRadiusDp(vals[which]);
                    broadcastLiveVisualUpdate();
                })
                .show();
    }

    private void showDoubleTapPicker() {
        Context context = getParentActivity();
        if (context == null) return;
        final String[] labels = new String[] { "Реакция (Стандарт)", "Ответить на сообщение", "Копировать текст", "Перевести (Axion)", "Сохранить в заметки" };
        new AlertDialog.Builder(context, getResourceProvider())
                .setTitle("Двойной тап по сообщению")
                .setItems(labels, (d, which) -> {
                    AxionConfig.setDoubleTapAction(which);
                    broadcastLiveVisualUpdate();
                })
                .show();
    }

    private void showBubblePicker() {
        Context context = getParentActivity();
        if (context == null) return;
        final String[] labels = new String[] { "Острые (4dp)", "Строгие (8dp)", "Умеренные (13dp)", "Стандарт (17dp)", "Мягкие iOS (18dp)" };
        final int[] values = new int[] { 4, 8, 13, 17, 18 };
        new AlertDialog.Builder(context, getResourceProvider())
                .setTitle("Форма пузырей сообщений")
                .setItems(labels, (d, which) -> {
                    AxionConfig.setCustomBubbleRadius(values[which]);
                    broadcastLiveVisualUpdate();
                })
                .show();
    }

    private void showSpeedPicker() {
        Context context = getParentActivity();
        if (context == null) return;
        final String[] labels = new String[] { "Обычная (1.0x)", "Быстрая (1.5x)", "Молниеносная (2.0x)" };
        final float[] values = new float[] { 1.0f, 1.5f, 2.0f };
        new AlertDialog.Builder(context, getResourceProvider())
                .setTitle("Скорость анимаций")
                .setItems(labels, (d, which) -> {
                    AxionConfig.setAnimationSpeed(values[which]);
                    broadcastLiveVisualUpdate();
                })
                .show();
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
