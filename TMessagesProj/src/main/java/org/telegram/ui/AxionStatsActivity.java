package org.telegram.ui;

import android.content.Context;
import android.view.View;
import org.telegram.messenger.AxionConfig;
import org.telegram.messenger.AxionPluginManager;
import org.telegram.messenger.R;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import java.util.ArrayList;

public class AxionStatsActivity extends UniversalFragment {

    private static final int ID_RESET = 1;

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
        return "Статистика AxionGram";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        AxionConfig.loadConfig();

        items.add(UItem.asHeader("Активность в чатах"));
        items.add(UItem.asButton(10, R.drawable.settings_chat, "Отправлено сообщений", String.valueOf(AxionConfig.statSent)));
        items.add(UItem.asButton(11, R.drawable.msg_delete, "Перехвачено удалений (Anti-Delete)", String.valueOf(AxionConfig.statDeletedCaught)));
        items.add(UItem.asButton(12, R.drawable.msg_edit, "Сохранено редакций сообщений", String.valueOf(AxionConfig.statEditsCaught)));

        items.add(UItem.asHeader("Защита и фильтры"));
        items.add(UItem.asButton(13, R.drawable.settings_privacy, "Заблокировано рекламы / трекеров", String.valueOf(AxionConfig.statAdsBlocked)));
        items.add(UItem.asButton(14, R.drawable.msg_info, "Скрыто антиспойлером слов", String.valueOf(AxionConfig.statFilteredWords)));

        items.add(UItem.asHeader("Библиотека Axion"));
        items.add(UItem.asButton(15, R.drawable.msg_add, "Активных плагинов", String.valueOf(AxionPluginManager.getInstalledCount())));
        items.add(UItem.asButton(16, R.drawable.msg_pin, "Заметок в Pinboard", String.valueOf(AxionConfig.getNotes().size())));

        items.add(UItem.asHeader("Управление"));
        items.add(UItem.asButton(ID_RESET, R.drawable.msg_delete, "Сбросить счётчики статистики"));
        items.add(UItem.asShadow("Статистика ведётся локально на вашем устройстве и никуда не передаётся."));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_RESET) {
            AxionConfig.resetStats();
            if (listView != null && listView.adapter != null) listView.adapter.update(true);
            BulletinFactory.of(this).createSimpleBulletin(R.raw.chats_infotip, "Статистика сброшена").show();
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
