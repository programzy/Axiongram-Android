package org.telegram.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.View;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.AxionConfig;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import java.util.ArrayList;

public class AxionActivityCenterActivity extends UniversalFragment {

    private static final int ID_CLEAR = 1;
    private static final int ID_ITEM_BASE = 100;
    private ArrayList<String> feed = new ArrayList<>();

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
        return "Центр активности";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        feed = AxionConfig.getActivityFeed();
        items.add(UItem.asButton(ID_CLEAR, R.drawable.msg_delete, "Очистить ленту событий"));
        items.add(UItem.asShadow("Здесь собраны все перехваченные удаления сообщений (Anti-Delete) и сохранённые версии редактирования."));

        items.add(UItem.asHeader("События (" + feed.size() + ")"));
        if (feed.isEmpty()) {
            items.add(UItem.asShadow("Пока событий нет. Когда собеседник удалит или отредактирует сообщение, оно появится здесь."));
            return;
        }
        for (int i = 0; i < feed.size(); i++) {
            String entry = feed.get(i);
            String title = entry.length() > 64 ? (entry.substring(0, 61) + "...") : entry;
            items.add(UItem.asButton(ID_ITEM_BASE + i, R.drawable.msg_log, title));
        }
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_CLEAR) {
            AxionConfig.clearActivityFeed();
            if (listView != null && listView.adapter != null) listView.adapter.update(true);
            BulletinFactory.of(this).createSimpleBulletin(R.raw.chats_infotip, "Лента активности очищена").show();
        } else if (item.id >= ID_ITEM_BASE) {
            int idx = item.id - ID_ITEM_BASE;
            if (idx >= 0 && idx < feed.size()) {
                final String text = feed.get(idx);
                Context context = getParentActivity();
                if (context == null) return;
                AlertDialog.Builder b = new AlertDialog.Builder(context, getResourceProvider());
                b.setTitle("Событие Axion");
                b.setMessage(text);
                b.setPositiveButton("Копировать", (d, w) -> {
                    try {
                        ClipboardManager cm = (ClipboardManager) ApplicationLoader.applicationContext.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("axion_activity", text));
                            BulletinFactory.of(this).createCopyBulletin("Скопировано").show();
                        }
                    } catch (Throwable ignored) {}
                });
                b.setNegativeButton(LocaleController.getString(R.string.Close), null);
                showDialog(b.create());
            }
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
