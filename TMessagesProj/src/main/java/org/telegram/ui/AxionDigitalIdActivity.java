package org.telegram.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.AxionConfig;
import org.telegram.messenger.AxionPluginManager;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.AvatarDrawable;
import org.telegram.ui.Components.AxionBadgeDrawable;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;

public class AxionDigitalIdActivity extends BaseFragment {

    private View heroCard;
    private ImageView badgePreview;
    private TextView badgeChipTv;

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle("Карточка Axion");
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) finishFragment();
            }
        });

        ScrollView scroll = new ScrollView(context);
        scroll.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(16), AndroidUtilities.dp(16), AndroidUtilities.dp(28));

        TLRPC.User user = UserConfig.getInstance(currentAccount).getCurrentUser();
        long uid = UserConfig.getInstance(currentAccount).getClientUserId();
        String name = user != null ? UserObject.getUserName(user) : "Axion User";
        String alias = AxionConfig.customUsernameEnabled && AxionConfig.customUsername != null
                ? AxionConfig.customUsername.trim().replace("@", "") : "";
        String username = !alias.isEmpty() ? alias : (user != null ? user.username : "");
        String prefix = AxionConfig.getUserPrefix(user);

        // Glassmorphic Hero Card
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(AndroidUtilities.dp(22), AndroidUtilities.dp(22), AndroidUtilities.dp(22), AndroidUtilities.dp(20));
        heroCard = card;
        applyHeroCardStyle();
        card.setElevation(AndroidUtilities.dp(2));

        // Top tags bar
        LinearLayout tagsRow = new LinearLayout(context);
        tagsRow.setOrientation(LinearLayout.HORIZONTAL);
        tagsRow.setGravity(Gravity.CENTER_VERTICAL);
        tagsRow.addView(makePill(context, "AXIONGRAM ID", 0x3300E5FF, 0xFF9BE7FF));
        if (prefix != null && !prefix.isEmpty()) {
            tagsRow.addView(makePill(context, prefix.toUpperCase(), 0x33A855F7, 0xFFE9D5FF),
                    LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 6, 0, 0, 0));
        }
        if (AxionConfig.localPremium) {
            tagsRow.addView(makePill(context, "★ PRO", 0x33FFD700, 0xFFFDE047),
                    LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 6, 0, 0, 0));
        }
        card.addView(tagsRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 16));

        // Avatar + Name + Axion Badge
        LinearLayout topRow = new LinearLayout(context);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        BackupImageView avatarView = new BackupImageView(context);
        avatarView.setRoundRadius(AndroidUtilities.dp(34));
        if (user != null) {
            avatarView.setForUserOrChat(user, new AvatarDrawable(user));
        }
        topRow.addView(avatarView, LayoutHelper.createLinear(68, 68, 0, 0, 14, 0));

        LinearLayout nameCol = new LinearLayout(context);
        nameCol.setOrientation(LinearLayout.VERTICAL);

        LinearLayout nameLine = new LinearLayout(context);
        nameLine.setOrientation(LinearLayout.HORIZONTAL);
        nameLine.setGravity(Gravity.CENTER_VERTICAL);

        TextView nameTv = new TextView(context);
        nameTv.setText(name);
        nameTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 21);
        nameTv.setTypeface(Typeface.DEFAULT_BOLD);
        nameTv.setTextColor(Color.WHITE);
        nameTv.setSingleLine(true);
        nameTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        nameLine.addView(nameTv, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

        badgePreview = new ImageView(context);
        badgePreview.setImageDrawable(new AxionBadgeDrawable(AxionConfig.axionBadgeStyle, AndroidUtilities.dp(20)));
        badgePreview.setContentDescription("Выбрать значок Axion");
        badgePreview.setVisibility(AxionConfig.axionBadgeEnabled && AxionConfig.axionBadgeStyle > 0 ? View.VISIBLE : View.GONE);
        badgePreview.setOnClickListener(v -> showBadgePicker(context));
        nameLine.addView(badgePreview, LayoutHelper.createLinear(20, 20, 8, 0, 0, 0));

        nameCol.addView(nameLine, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

        if (username != null && !username.isEmpty()) {
            TextView unTv = new TextView(context);
            unTv.setText("@" + username);
            unTv.setSingleLine(true);
            unTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
            unTv.setOnClickListener(v -> copyToClipboard("@" + username, "Ник скопирован"));
            unTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            unTv.setTextColor(0xE0FFFFFF);
            unTv.setPadding(0, AndroidUtilities.dp(2), 0, 0);
            nameCol.addView(unTv);
        }

        topRow.addView(nameCol, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        card.addView(topRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        View divider = new View(context);
        divider.setBackgroundColor(0x28FFFFFF);
        card.addView(divider, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 1, 0, 18, 0, 14));

        // ID Box inside card
        LinearLayout idRow = new LinearLayout(context);
        idRow.setOrientation(LinearLayout.HORIZONTAL);
        idRow.setGravity(Gravity.CENTER_VERTICAL);
        idRow.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(10), AndroidUtilities.dp(14), AndroidUtilities.dp(10));
        GradientDrawable idBg = new GradientDrawable();
        idBg.setColor(0x28000000);
        idBg.setCornerRadius(AndroidUtilities.dp(12));
        idBg.setStroke(AndroidUtilities.dp(1), 0x22FFFFFF);
        idRow.setBackground(idBg);

        TextView idTv = new TextView(context);
        idTv.setText("ID: " + uid);
        idTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        idTv.setTypeface(Typeface.MONOSPACE);
        idTv.setTextColor(Color.WHITE);
        idRow.addView(idTv, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

        TextView copyHint = new TextView(context);
        copyHint.setText("КОПИРОВАТЬ");
        copyHint.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
        copyHint.setTypeface(Typeface.DEFAULT_BOLD);
        copyHint.setTextColor(0xFF7CE8FF);
        idRow.addView(copyHint);
        idRow.setOnClickListener(v -> copyToClipboard(String.valueOf(uid), "ID скопирован"));

        card.addView(idRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        TextView sloganTv = new TextView(context);
        sloganTv.setText(alias.isEmpty() ? "AxionGram" : "Локальный ник виден только вам");
        sloganTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
        sloganTv.setTextColor(0xCCFFFFFF);
        sloganTv.setPadding(0, AndroidUtilities.dp(14), 0, 0);
        card.addView(sloganTv);

        root.addView(card, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // Badge style selector card
        LinearLayout badgeCard = new LinearLayout(context);
        badgeCard.setOrientation(LinearLayout.HORIZONTAL);
        badgeCard.setGravity(Gravity.CENTER_VERTICAL);
        badgeCard.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(14), AndroidUtilities.dp(16), AndroidUtilities.dp(14));
        badgeCard.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(16), Theme.getColor(Theme.key_windowBackgroundWhite)));
        badgeCard.setOnClickListener(v -> showBadgePicker(context));

        TextView bLabel = new TextView(context);
        bLabel.setText("Значок у имени");
        bLabel.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        bLabel.setTypeface(Typeface.DEFAULT_BOLD);
        bLabel.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        badgeCard.addView(bLabel, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

        badgeChipTv = new TextView(context);
        badgeChipTv.setText(AxionConfig.getAxionBadgeName() + " ▸");
        badgeChipTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        badgeChipTv.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText4));
        badgeCard.addView(badgeChipTv);

        root.addView(badgeCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 14, 0, 12));

        // 2x2 Stats Grid
        LinearLayout statsRow1 = new LinearLayout(context);
        statsRow1.setOrientation(LinearLayout.HORIZONTAL);
        statsRow1.addView(makeStatTile(context, String.valueOf(AxionConfig.statSent), "Отправлено"),
                LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 6, 0));
        statsRow1.addView(makeStatTile(context, String.valueOf(AxionConfig.statDeletedCaught), "Перехвачено удалений"),
                LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 6, 0, 0, 0));
        root.addView(statsRow1, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        LinearLayout statsRow2 = new LinearLayout(context);
        statsRow2.setOrientation(LinearLayout.HORIZONTAL);
        statsRow2.addView(makeStatTile(context, String.valueOf(AxionConfig.statEditsCaught), "Сохранено правок"),
                LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 6, 0));
        statsRow2.addView(makeStatTile(context, String.valueOf(AxionPluginManager.getInstalledCount()), "Активных плагинов"),
                LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 6, 0, 0, 0));
        root.addView(statsRow2, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));

        // Action buttons
        LinearLayout actionsRow = new LinearLayout(context);
        actionsRow.setOrientation(LinearLayout.HORIZONTAL);
        final String shareText = name + "\nID: " + uid +
                (!AxionConfig.customUsernameEnabled && username != null && !username.isEmpty()
                        ? ("\nhttps://t.me/" + username) : "");
        TextView share = makeActionButton(context, "Поделиться", () -> {
            android.app.Activity activity = getParentActivity();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            android.content.Intent send = new android.content.Intent(android.content.Intent.ACTION_SEND)
                    .setType("text/plain").putExtra(android.content.Intent.EXTRA_TEXT, shareText);
            try {
                activity.startActivity(android.content.Intent.createChooser(send, "Поделиться профилем"));
            } catch (android.content.ActivityNotFoundException | SecurityException e) {
                copyToClipboard(shareText, "Данные скопированы");
            }
        });
        share.setOnLongClickListener(v -> {
            copyToClipboard(shareText, "Данные скопированы");
            return true;
        });
        actionsRow.addView(share, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 5, 0));
        actionsRow.addView(makeActionButton(context, "Темы", () -> presentFragment(new AxionVisualsActivity())),
                LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 5, 0, 5, 0));
        actionsRow.addView(makeActionButton(context, "Статистика", () -> presentFragment(new AxionStatsActivity())),
                LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 5, 0, 0, 0));
        root.addView(actionsRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        scroll.addView(root);
        return fragmentView = scroll;
    }

    private void applyHeroCardStyle() {
        if (heroCard == null) return;
        int[] grad = AxionBadgeDrawable.getGradientColors(AxionConfig.axionBadgeStyle);
        int c1 = Color.argb(255, Color.red(grad[0]) / 4 + 8, Color.green(grad[0]) / 4 + 12, Color.blue(grad[0]) / 4 + 20);
        int c2 = Color.argb(255, Color.red(grad[1]) / 3 + 10, Color.green(grad[1]) / 3 + 14, Color.blue(grad[1]) / 3 + 26);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[] { 0xFF0B101D, c1, c2 });
        bg.setCornerRadius(AndroidUtilities.dp(24));
        bg.setStroke(AndroidUtilities.dp(1.2f), (grad[0] & 0x00FFFFFF) | 0x66000000);
        heroCard.setBackground(bg);
    }

    private void showBadgePicker(Context context) {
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
        new AlertDialog.Builder(context, getResourceProvider())
                .setTitle("Значок Axion рядом с ником")
                .setItems(labels, (d, which) -> {
                    AxionConfig.setAxionBadgeStyle(which);
                    applyHeroCardStyle();
                    if (badgePreview != null) {
                        badgePreview.setVisibility(which > 0 ? View.VISIBLE : View.GONE);
                        if (which > 0) {
                            badgePreview.setImageDrawable(new AxionBadgeDrawable(which, AndroidUtilities.dp(20)));
                        }
                    }
                    if (badgeChipTv != null) {
                        badgeChipTv.setText(AxionConfig.getAxionBadgeName() + " ▸");
                    }
                    NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.reloadInterface);
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, "Значок: " + AxionConfig.getAxionBadgeName()).show();
                })
                .show();
    }

    private TextView makePill(Context ctx, String text, int bgColor, int textColor) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(textColor);
        tv.setPadding(AndroidUtilities.dp(9), AndroidUtilities.dp(4), AndroidUtilities.dp(9), AndroidUtilities.dp(4));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(AndroidUtilities.dp(10));
        tv.setBackground(bg);
        return tv;
    }

    private LinearLayout makeStatTile(Context ctx, String value, String label) {
        LinearLayout tile = new LinearLayout(ctx);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(14), AndroidUtilities.dp(16), AndroidUtilities.dp(14));
        tile.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(16), Theme.getColor(Theme.key_windowBackgroundWhite)));

        TextView v = new TextView(ctx);
        v.setText(value);
        v.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 22);
        v.setTypeface(Typeface.DEFAULT_BOLD);
        v.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        tile.addView(v);

        TextView l = new TextView(ctx);
        l.setText(label);
        l.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        l.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
        tile.addView(l);
        return tile;
    }

    private TextView makeActionButton(Context context, String title, Runnable onClick) {
        TextView btn = new TextView(context);
        btn.setText(title);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText4));
        btn.setGravity(Gravity.CENTER);
        btn.setMinHeight(AndroidUtilities.dp(52));
        btn.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(12), AndroidUtilities.dp(8), AndroidUtilities.dp(12));
        btn.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(14), Theme.getColor(Theme.key_windowBackgroundWhite)));
        btn.setOnClickListener(v -> onClick.run());
        return btn;
    }

    private void copyToClipboard(String text, String toast) {
        try {
            ClipboardManager cm = (ClipboardManager) ApplicationLoader.applicationContext.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("axion_id", text));
                BulletinFactory.of(this).createCopyBulletin(toast).show();
            }
        } catch (Throwable ignored) {}
    }
}
