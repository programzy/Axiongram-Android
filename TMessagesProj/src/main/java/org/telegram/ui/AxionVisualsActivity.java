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
        items.add(UItem.asButton(ID_APP_ICON, R.drawable.msg_settings_old, "Иконка приложения", getAppIconLabel()));
        items.add(UItem.asButton(ID_FONT_STYLE, R.drawable.msg_edit, "Шрифт интерфейса", getFontLabel()));
        items.add(UItem.asButton(ID_AVATAR_RADIUS, R.drawable.settings_account, "Форма аватарок", getAvatarLabel()));
        items.add(UItem.asButton(ID_AVATAR_GLOW, R.drawable.msg_palette, "Обводка аватарок (свечение)", AxionConfig.getAvatarGlowName()));
        items.add(UItem.asButton(ID_BUBBLE_RADIUS, R.drawable.settings_chat, "Форма пузырей сообщений", getBubbleLabel()));
        items.add(UItem.asButton(ID_BUBBLE_ALPHA, R.drawable.msg_theme, "Прозрачность пузырей (Glass)", AxionConfig.getBubbleAlphaName()));
        items.add(UItem.asButton(ID_ANIM_SPEED, R.drawable.settings_power, "Скорость анимаций", getSpeedLabel()));
        items.add(UItem.asCheck(ID_SMOOTH_TYPING, "Плавный курсор и набор текста").setChecked(AxionConfig.smoothTyping));
        items.add(UItem.asCheck(ID_SHOW_SECONDS, "Секунды во времени сообщений (HH:mm:ss)").setChecked(AxionConfig.showSecondsInTime));
        items.add(UItem.asButton(ID_CHAT_SNOW, R.drawable.msg_theme, "Эффект частиц в чатах (снег и др.)", AxionConfig.getParticleEffectName()));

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
            case 1: return "Системный";
            case 2: return "Рукописный (Casual)";
            case 3: return "Тонкий (Light)";
            case 4: return "Сжатый (Condensed)";
            case 5: return "Классический (Serif)";
            case 6: return "Хакерский (Monospace)";
            default: return "Telegram (Roboto)";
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
        if (item.id == ID_APP_ICON) {
            showAppIconPicker();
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
        final String[] labels = new String[] { "Выкл", "❄️ Снег", "✨ Неоновые искры", "🌧️ Дождь", "🌸 Сакура" };
        new AlertDialog.Builder(context, getResourceProvider())
                .setTitle("Эффект частиц в чатах")
                .setItems(labels, (d, which) -> {
                    AxionConfig.setParticleEffect(which);
                    broadcastLiveVisualUpdate();
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, "Эффект: " + AxionConfig.getParticleEffectName()).show();
                })
                .show();
    }

    private void showAvatarGlowPicker() {
        Context context = getParentActivity();
        if (context == null) return;
        final String[] labels = new String[] { "Выкл", "Неон циан", "Фиолетовый", "Золото", "Изумруд" };
        new AlertDialog.Builder(context, getResourceProvider())
                .setTitle("Обводка аватарок")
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

    private void showAppIconPicker() {
        Context context = getParentActivity();
        if (context == null) return;
        final LauncherIconController.LauncherIcon[] icons = LauncherIconController.LauncherIcon.values();
        String[] labels = new String[icons.length];
        for (int i = 0; i < icons.length; i++) {
            labels[i] = LocaleController.getString(icons[i].title);
        }
        new AlertDialog.Builder(context, getResourceProvider())
                .setTitle("Иконка приложения")
                .setItems(labels, (d, which) -> {
                    LauncherIconController.setIcon(icons[which]);
                    broadcastLiveVisualUpdate();
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, "Иконка изменена").show();
                })
                .show();
    }

    private void showFontPicker() {
        Context context = getParentActivity();
        if (context == null) return;
        final String[] labels = new String[] {
                "Telegram (Roboto)",
                "Системный (Sans-Serif)",
                "Рукописный (Casual)",
                "Тонкий (Light)",
                "Сжатый (Condensed)",
                "Классический (Serif)",
                "Хакерский (Monospace)"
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

    private void showBubblePicker() {
        Context context = getParentActivity();
        if (context == null) return;
        final String[] labels = new String[] { "Острые (4dp)", "Строгие (8dp)", "Стандарт (17dp)", "iPhone (20dp)", "Капля (24dp)" };
        final int[] values = new int[] { 4, 8, 17, 20, 24 };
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
