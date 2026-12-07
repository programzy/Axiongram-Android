package org.telegram.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.View;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.AxionConfig;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import java.util.ArrayList;

public class AxionDigitalIdActivity extends UniversalFragment {

    private static final int ID_COPY_ID = 1;
    private static final int ID_COPY_LINK = 2;
    private static final int ID_COPY_CARD = 3;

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
        return "Axion Digital ID";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        TLRPC.User user = UserConfig.getInstance(currentAccount).getCurrentUser();
        long uid = UserConfig.getInstance(currentAccount).getClientUserId();
        String name = user != null ? UserObject.getUserName(user) : "Axion User";
        String username = (AxionConfig.customUsernameEnabled && !AxionConfig.customUsername.isEmpty())
                ? AxionConfig.customUsername : (user != null ? user.username : "");

        if (user != null) {
            items.add(UItem.asProfileCell(user));
        }

        items.add(UItem.asHeader("Цифровая визитка"));
        items.add(UItem.asButton(ID_COPY_ID, R.drawable.settings_account, "Telegram ID", String.valueOf(uid)));
        if (username != null && !username.isEmpty()) {
            items.add(UItem.asButton(ID_COPY_LINK, R.drawable.msg_info, "Ссылка профиля", "t.me/" + username));
        }
        if (AxionConfig.customUsernameEnabled && AxionConfig.extraUsernames != null && !AxionConfig.extraUsernames.isEmpty()) {
            items.add(UItem.asButton(ID_COPY_CARD, R.drawable.settings_chat, "Fragment NFT", AxionConfig.extraUsernames));
        }
        items.add(UItem.asButton(ID_COPY_CARD, R.drawable.msg_copy, "Скопировать визитку целиком"));
        items.add(UItem.asShadow("Axion — Your communication. Your rules.\nНажмите на любой пункт, чтобы скопировать данные визитки."));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        TLRPC.User user = UserConfig.getInstance(currentAccount).getCurrentUser();
        long uid = UserConfig.getInstance(currentAccount).getClientUserId();
        String name = user != null ? UserObject.getUserName(user) : "Axion User";
        String username = (AxionConfig.customUsernameEnabled && !AxionConfig.customUsername.isEmpty())
                ? AxionConfig.customUsername : (user != null ? user.username : "");

        String toCopy = null;
        String label = "Скопировано";
        if (item.id == ID_COPY_ID) {
            toCopy = String.valueOf(uid);
            label = "ID скопирован";
        } else if (item.id == ID_COPY_LINK && username != null && !username.isEmpty()) {
            toCopy = "https://t.me/" + username;
            label = "Ссылка скопирована";
        } else if (item.id == ID_COPY_CARD) {
            toCopy = "Axion Digital ID\n" + name + "\nID: " + uid +
                    (username != null && !username.isEmpty() ? ("\nhttps://t.me/" + username) : "");
            label = "Визитка скопирована";
        }
        if (toCopy != null) {
            try {
                ClipboardManager cm = (ClipboardManager) ApplicationLoader.applicationContext.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("axion_id", toCopy));
                    BulletinFactory.of(this).createCopyBulletin(label).show();
                }
            } catch (Throwable ignored) {}
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
