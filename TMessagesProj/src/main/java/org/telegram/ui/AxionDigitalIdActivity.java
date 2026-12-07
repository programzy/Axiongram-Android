package org.telegram.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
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
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;

public class AxionDigitalIdActivity extends BaseFragment {

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle("Axion Digital ID");
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) finishFragment();
            }
        });

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        root.setPadding(AndroidUtilities.dp(20), AndroidUtilities.dp(24), AndroidUtilities.dp(20), AndroidUtilities.dp(24));

        TLRPC.User user = UserConfig.getInstance(currentAccount).getCurrentUser();
        String name = user != null ? UserObject.getUserName(user) : "Axion User";
        long uid = UserConfig.getInstance(currentAccount).getClientUserId();
        String username = (AxionConfig.customUsernameEnabled && !AxionConfig.customUsername.isEmpty())
                ? AxionConfig.customUsername : (user != null ? user.username : "");

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(AndroidUtilities.dp(22), AndroidUtilities.dp(22), AndroidUtilities.dp(22), AndroidUtilities.dp(22));
        card.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(16), Theme.getColor(Theme.key_windowBackgroundWhite)));

        TextView badge = new TextView(context);
        badge.setText("AXION DIGITAL ID");
        badge.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setTextColor(0xFF00B4FF);
        card.addView(badge);

        TextView nameTv = new TextView(context);
        nameTv.setText(name + (AxionConfig.localPremium ? " ⭐" : ""));
        nameTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 22);
        nameTv.setTypeface(Typeface.DEFAULT_BOLD);
        nameTv.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        nameTv.setPadding(0, AndroidUtilities.dp(10), 0, AndroidUtilities.dp(4));
        card.addView(nameTv);

        TextView idTv = new TextView(context);
        idTv.setText("Telegram ID: " + uid);
        idTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        idTv.setTypeface(Typeface.MONOSPACE);
        idTv.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
        card.addView(idTv);

        if (username != null && !username.isEmpty()) {
            TextView unTv = new TextView(context);
            unTv.setText("Ссылка: https://t.me/" + username);
            unTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            unTv.setTextColor(0xFF00B4FF);
            unTv.setPadding(0, AndroidUtilities.dp(6), 0, 0);
            card.addView(unTv);
        }

        if (AxionConfig.customUsernameEnabled && AxionConfig.extraUsernames != null && !AxionConfig.extraUsernames.isEmpty()) {
            TextView nftTv = new TextView(context);
            nftTv.setText("Fragment NFT: " + AxionConfig.extraUsernames);
            nftTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            nftTv.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
            nftTv.setPadding(0, AndroidUtilities.dp(4), 0, 0);
            card.addView(nftTv);
        }

        TextView sloganTv = new TextView(context);
        sloganTv.setText("Your communication. Your rules.");
        sloganTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        sloganTv.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText4));
        sloganTv.setPadding(0, AndroidUtilities.dp(16), 0, 0);
        card.addView(sloganTv);

        root.addView(card, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        final String shareText = "Axion Digital ID\n" + name + "\nID: " + uid +
                (username != null && !username.isEmpty() ? ("\nhttps://t.me/" + username) : "");

        TextView copyBtn = new TextView(context);
        copyBtn.setText("📋 Скопировать визитку");
        copyBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        copyBtn.setTypeface(Typeface.DEFAULT_BOLD);
        copyBtn.setTextColor(0xFFFFFFFF);
        copyBtn.setGravity(Gravity.CENTER);
        copyBtn.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(13), AndroidUtilities.dp(16), AndroidUtilities.dp(13));
        copyBtn.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(12), 0xFF0099FF));
        copyBtn.setOnClickListener(v -> {
            try {
                ClipboardManager cm = (ClipboardManager) ApplicationLoader.applicationContext.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("axion_digital_id", shareText));
                    BulletinFactory.of(AxionDigitalIdActivity.this).createCopyBulletin("Визитка скопирована").show();
                }
            } catch (Throwable ignored) {}
        });
        root.addView(copyBtn, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 18, 0, 0));

        return fragmentView = root;
    }
}
