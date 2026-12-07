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
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.AxionConfig;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.AvatarDrawable;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;

public class AxionDigitalIdActivity extends BaseFragment {

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle("Axion ID");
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
        root.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(16), AndroidUtilities.dp(16), AndroidUtilities.dp(24));

        TLRPC.User user = UserConfig.getInstance(currentAccount).getCurrentUser();
        long uid = UserConfig.getInstance(currentAccount).getClientUserId();
        String name = user != null ? UserObject.getUserName(user) : "Axion User";
        String username = (AxionConfig.customUsernameEnabled && !AxionConfig.customUsername.isEmpty())
                ? AxionConfig.customUsername : (user != null ? user.username : "");
        String prefix = AxionConfig.getUserPrefix(user);

        // Wallet-style gradient card
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(AndroidUtilities.dp(20), AndroidUtilities.dp(20), AndroidUtilities.dp(20), AndroidUtilities.dp(20));
        GradientDrawable cardBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[] { 0xFF0A84FF, 0xFF0055D4, 0xFF102A6B }
        );
        cardBg.setCornerRadius(AndroidUtilities.dp(20));
        card.setBackground(cardBg);
        card.setElevation(AndroidUtilities.dp(6));

        // Top row: Avatar + AXION ID badge
        LinearLayout topRow = new LinearLayout(context);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        BackupImageView avatarView = new BackupImageView(context);
        avatarView.setRoundRadius(AndroidUtilities.dp(26));
        if (user != null) {
            AvatarDrawable avatarDrawable = new AvatarDrawable(user);
            avatarView.setForUserOrChat(user, avatarDrawable);
        }
        topRow.addView(avatarView, LayoutHelper.createLinear(52, 52, 0, 0, 14, 0));

        LinearLayout nameCol = new LinearLayout(context);
        nameCol.setOrientation(LinearLayout.VERTICAL);

        TextView brandTv = new TextView(context);
        brandTv.setText("AXION WALLET ID" + (prefix != null ? ("  •  " + prefix) : ""));
        brandTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
        brandTv.setTypeface(Typeface.DEFAULT_BOLD);
        brandTv.setTextColor(0xB3FFFFFF);
        nameCol.addView(brandTv);

        TextView nameTv = new TextView(context);
        nameTv.setText(name + (AxionConfig.localPremium ? " ★" : ""));
        nameTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20);
        nameTv.setTypeface(Typeface.DEFAULT_BOLD);
        nameTv.setTextColor(Color.WHITE);
        nameCol.addView(nameTv);

        topRow.addView(nameCol, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        card.addView(topRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // Middle: ID & Username
        TextView idTv = new TextView(context);
        idTv.setText("ID: " + uid);
        idTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        idTv.setTypeface(Typeface.MONOSPACE);
        idTv.setTextColor(0xE6FFFFFF);
        idTv.setPadding(0, AndroidUtilities.dp(18), 0, AndroidUtilities.dp(2));
        card.addView(idTv);

        if (username != null && !username.isEmpty()) {
            TextView unTv = new TextView(context);
            unTv.setText("@" + username);
            unTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            unTv.setTextColor(0xCCFFFFFF);
            card.addView(unTv);
        }

        if (AxionConfig.nftGiftsEnabled && AxionConfig.nftGiftsList != null && !AxionConfig.nftGiftsList.isEmpty()) {
            TextView nftTv = new TextView(context);
            nftTv.setText("NFT Подарки: " + AxionConfig.nftGiftsList);
            nftTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
            nftTv.setTextColor(0xFFD6F0FF);
            nftTv.setPadding(0, AndroidUtilities.dp(10), 0, 0);
            card.addView(nftTv);
        }

        TextView sloganTv = new TextView(context);
        sloganTv.setText("Your communication. Your rules.");
        sloganTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
        sloganTv.setTextColor(0x99FFFFFF);
        sloganTv.setPadding(0, AndroidUtilities.dp(14), 0, 0);
        card.addView(sloganTv);

        root.addView(card, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // Wallet-style action buttons row
        LinearLayout actionsRow = new LinearLayout(context);
        actionsRow.setOrientation(LinearLayout.HORIZONTAL);
        actionsRow.setPadding(0, AndroidUtilities.dp(14), 0, AndroidUtilities.dp(14));

        final String shareText = "Axion ID\n" + name + "\nID: " + uid +
                (username != null && !username.isEmpty() ? ("\nhttps://t.me/" + username) : "") +
                (AxionConfig.nftGiftsEnabled && !AxionConfig.nftGiftsList.isEmpty() ? ("\nNFT: " + AxionConfig.nftGiftsList) : "");

        actionsRow.addView(makeWalletActionButton(context, "Копировать ID", () -> {
            copyToClipboard(String.valueOf(uid), "ID скопирован");
        }), LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 5, 0));

        actionsRow.addView(makeWalletActionButton(context, "Визитка", () -> {
            copyToClipboard(shareText, "Визитка скопирована");
        }), LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 5, 0, 5, 0));

        actionsRow.addView(makeWalletActionButton(context, "NFT Подарки", () -> {
            presentFragment(new AxionNftGiftsActivity());
        }), LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 5, 0, 0, 0));

        root.addView(actionsRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // Details info card
        LinearLayout detailsCard = new LinearLayout(context);
        detailsCard.setOrientation(LinearLayout.VERTICAL);
        detailsCard.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(14), AndroidUtilities.dp(16), AndroidUtilities.dp(14));
        detailsCard.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(14), Theme.getColor(Theme.key_windowBackgroundWhite)));

        addDetailLine(context, detailsCard, "Статус Premium", AxionConfig.localPremium ? "Активен (Локальный)" : "Стандартный");
        addDetailLine(context, detailsCard, "Отправлено сообщений", String.valueOf(AxionConfig.statSent));
        addDetailLine(context, detailsCard, "Перехвачено удалений", String.valueOf(AxionConfig.statDeletedCaught));
        addDetailLine(context, detailsCard, "Сохранено редакций", String.valueOf(AxionConfig.statEditsCaught));

        root.addView(detailsCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        scroll.addView(root);
        return fragmentView = scroll;
    }

    private TextView makeWalletActionButton(Context context, String title, Runnable onClick) {
        TextView btn = new TextView(context);
        btn.setText(title);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText4));
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(12), AndroidUtilities.dp(8), AndroidUtilities.dp(12));
        btn.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(12), Theme.getColor(Theme.key_windowBackgroundWhite)));
        btn.setOnClickListener(v -> onClick.run());
        return btn;
    }

    private void addDetailLine(Context context, LinearLayout parent, String label, String value) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, AndroidUtilities.dp(6), 0, AndroidUtilities.dp(6));
        TextView l = new TextView(context);
        l.setText(label);
        l.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        l.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
        row.addView(l, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
        TextView v = new TextView(context);
        v.setText(value);
        v.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        v.setTypeface(Typeface.DEFAULT_BOLD);
        v.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        row.addView(v);
        parent.addView(row);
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
