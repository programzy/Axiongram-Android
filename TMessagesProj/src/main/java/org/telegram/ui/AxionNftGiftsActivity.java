package org.telegram.ui;

import android.content.Context;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.AxionConfig;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.EditTextBoldCursor;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import java.util.ArrayList;

public class AxionNftGiftsActivity extends UniversalFragment {

    private static final int ID_TOGGLE = 1;
    private static final int ID_ADD_CUSTOM = 2;
    private static final int ID_CLEAR = 3;
    private static final int ID_PRESET_BASE = 100;

    private static final String[] PRESETS = new String[] {
            "🐸 Plush Pepe #777",
            "🧢 Durov's Cap #1",
            "🍑 Precious Peach #404",
            "💎 Astral Shard #88",
            "💰 Loot Bag #999",
            "🧪 Perfume Bottle #33",
            "💠 Ion Gem #12",
            "🧸 Toy Bear #55"
    };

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
        return "Симулятор NFT-подарков";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        AxionConfig.loadConfig();

        items.add(UItem.asCheck(ID_TOGGLE, "Показывать NFT-подарки в профиле и карточке")
                .setChecked(AxionConfig.nftGiftsEnabled));
        items.add(UItem.asShadow("Визуальный симулятор коллекционных Telegram NFT-подарков (как плагин в AyuGram). Отображается в вашем профиле и карточке Axion ID."));

        items.add(UItem.asHeader("Ваша коллекция"));
        items.add(UItem.asShadow(AxionConfig.nftGiftsList.isEmpty() ? "Коллекция пуста. Выберите подарки ниже или добавьте свой." : AxionConfig.nftGiftsList));

        items.add(UItem.asButton(ID_ADD_CUSTOM, R.drawable.msg_add, "Добавить свой NFT-подарок"));
        items.add(UItem.asButton(ID_CLEAR, R.drawable.msg_delete, "Очистить коллекцию"));

        items.add(UItem.asHeader("Быстрый выбор коллекций"));
        for (int i = 0; i < PRESETS.length; i++) {
            boolean has = AxionConfig.nftGiftsList.contains(PRESETS[i]);
            items.add(UItem.asCheck(ID_PRESET_BASE + i, PRESETS[i]).setChecked(has));
        }
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_TOGGLE) {
            AxionConfig.setNftGiftsEnabled(!AxionConfig.nftGiftsEnabled);
            if (listView != null && listView.adapter != null) listView.adapter.update(true);
        } else if (item.id == ID_ADD_CUSTOM) {
            showCustomGiftDialog();
        } else if (item.id == ID_CLEAR) {
            AxionConfig.setNftGiftsList("");
            if (listView != null && listView.adapter != null) listView.adapter.update(true);
            BulletinFactory.of(this).createSimpleBulletin(R.raw.chats_infotip, "Коллекция очищена").show();
        } else if (item.id >= ID_PRESET_BASE) {
            int idx = item.id - ID_PRESET_BASE;
            if (idx >= 0 && idx < PRESETS.length) {
                AxionConfig.toggleNftGift(PRESETS[idx]);
                if (!AxionConfig.nftGiftsEnabled) AxionConfig.setNftGiftsEnabled(true);
                if (listView != null && listView.adapter != null) listView.adapter.update(true);
            }
        }
    }

    private void showCustomGiftDialog() {
        Context context = getParentActivity();
        if (context == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(context, getResourceProvider());
        builder.setTitle("Свой NFT-подарок");

        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(12), AndroidUtilities.dp(24), AndroidUtilities.dp(8));

        TextView info = new TextView(context);
        info.setText("Введите название и номер коллекционного подарка:");
        info.setTextColor(Theme.getColor(Theme.key_dialogTextGray3, getResourceProvider()));
        info.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        layout.addView(info);

        final EditTextBoldCursor input = new EditTextBoldCursor(context);
        input.setHint("Например: 👑 Golden Crown #1");
        input.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
        input.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint, getResourceProvider()));
        input.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        layout.addView(input, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 10, 0, 0));

        builder.setView(layout);
        builder.setPositiveButton("Добавить", (d, w) -> {
            String val = input.getText().toString().trim();
            if (!val.isEmpty()) {
                AxionConfig.toggleNftGift(val);
                AxionConfig.setNftGiftsEnabled(true);
                if (listView != null && listView.adapter != null) listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, "Подарок добавлен").show();
            }
        });
        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        showDialog(builder.create());
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
