package org.telegram.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.AxionConfig;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.SimpleActionBarMenu;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.EditTextBoldCursor;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import java.util.ArrayList;

public class AxionNotesActivity extends UniversalFragment {

    private static final int ID_ADD_NOTE = 1;
    private static final int ID_NOTE_BASE = 100;

    private ArrayList<String> notes = new ArrayList<>();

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

        if (simpleActionBar != null) {
            SimpleActionBarMenu menu = simpleActionBar.createMenu();
            menu.addItem(1, R.drawable.msg_add, getResourceProvider());
            simpleActionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
                @Override
                public void onItemClick(int id) {
                    if (id == -1) {
                        finishFragment();
                    } else if (id == 1) {
                        showAddNoteDialog();
                    }
                }
            });
        }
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
        return "Заметки и Pinboard";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        notes = AxionConfig.getNotes();
        items.add(UItem.asButton(ID_ADD_NOTE, R.drawable.msg_add, "Новая секретная заметка"));
        items.add(UItem.asShadow("Личные заметки и сохранённые сообщения (Pinboard). Хранятся локально на устройстве. Вы можете сохранять сюда любое сообщение из чата через пункт меню «В заметки Axion»."));

        items.add(UItem.asHeader("Сохранённые записи (" + notes.size() + ")"));
        if (notes.isEmpty()) {
            items.add(UItem.asShadow("Список пуст. Нажмите «Новая секретная заметка» или + в правом верхнем углу."));
            return;
        }
        for (int i = 0; i < notes.size(); i++) {
            String text = notes.get(i);
            String preview = text.length() > 60 ? (text.substring(0, 57) + "...") : text;
            items.add(UItem.asButton(ID_NOTE_BASE + i, R.drawable.msg_pin, preview));
        }
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_ADD_NOTE) {
            showAddNoteDialog();
        } else if (item.id >= ID_NOTE_BASE) {
            int idx = item.id - ID_NOTE_BASE;
            if (idx >= 0 && idx < notes.size()) {
                showNoteDetailDialog(idx, notes.get(idx));
            }
        }
    }

    private void showAddNoteDialog() {
        Context context = getParentActivity();
        if (context == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(context, getResourceProvider());
        builder.setTitle("Новая заметка");

        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(12), AndroidUtilities.dp(24), AndroidUtilities.dp(8));

        final EditTextBoldCursor input = new EditTextBoldCursor(context);
        input.setHint("Введите текст заметки...");
        input.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
        input.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint, getResourceProvider()));
        input.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        input.setSingleLine(false);
        input.setMinLines(2);
        layout.addView(input, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        builder.setView(layout);
        builder.setPositiveButton("Сохранить", (d, w) -> {
            String t = input.getText().toString().trim();
            if (!t.isEmpty()) {
                AxionConfig.addNote(t);
                if (listView != null && listView.adapter != null) listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, "Заметка сохранена").show();
            }
        });
        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        showDialog(builder.create());
    }

    private void showNoteDetailDialog(int index, String text) {
        Context context = getParentActivity();
        if (context == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(context, getResourceProvider());
        builder.setTitle("Заметка #" + (index + 1));
        builder.setMessage(text);
        builder.setPositiveButton("Копировать", (d, w) -> {
            try {
                ClipboardManager cm = (ClipboardManager) ApplicationLoader.applicationContext.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("axion_note", text));
                    BulletinFactory.of(this).createCopyBulletin("Скопировано").show();
                }
            } catch (Throwable ignored) {}
        });
        builder.setNeutralButton("Удалить", (d, w) -> {
            AxionConfig.deleteNote(index);
            if (listView != null && listView.adapter != null) listView.adapter.update(true);
            BulletinFactory.of(this).createSimpleBulletin(R.raw.chats_infotip, "Заметка удалена").show();
        });
        builder.setNegativeButton(LocaleController.getString(R.string.Close), null);
        showDialog(builder.create());
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
