package org.telegram.ui;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.AxionPluginManager;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.ActionBarMenu;
import org.telegram.ui.ActionBar.ActionBarMenuItem;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.SimpleActionBarMenu;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.EditTextBoldCursor;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import java.util.ArrayList;

public class AxionPluginMarketActivity extends UniversalFragment {

    private static final int ID_CREATE_CUSTOM = 10;
    private static final int ID_CATEGORY_PICKER = 11;
    private static final int ID_REFRESH_CATALOG = 12;
    private static final int ID_PLUGIN_BASE = 1000;

    private String currentCategory = AxionPluginManager.CAT_ALL;
    private String searchQuery = "";
    private final ArrayList<AxionPluginManager.PluginInfo> visiblePlugins = new ArrayList<>();

    private static final String[] CATEGORIES = new String[] {
            AxionPluginManager.CAT_ALL,
            AxionPluginManager.CAT_INSTALLED,
            AxionPluginManager.CAT_COMMUNITY,
            AxionPluginManager.CAT_MINE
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

        final ActionBarMenuItem.ActionBarMenuItemSearchListener searchListener = new ActionBarMenuItem.ActionBarMenuItemSearchListener() {
            @Override
            public void onTextChanged(android.widget.EditText editText) {
                searchQuery = editText.getText().toString();
                if (listView != null && listView.adapter != null) {
                    listView.adapter.update(true);
                }
            }

            @Override
            public void onSearchCollapse() {
                searchQuery = "";
                if (listView != null && listView.adapter != null) {
                    listView.adapter.update(true);
                }
            }
        };

        final ActionBar.ActionBarMenuOnItemClick menuClick = new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else if (id == 1) {
                    showCreateOrImportDialog();
                }
            }
        };

        if (simpleActionBar != null) {
            SimpleActionBarMenu menu = simpleActionBar.createMenu();
            menu.addItem(0, R.drawable.outline_header_search, getResourceProvider())
                    .setIsSearchField(true)
                    .setActionBarMenuItemSearchListener(searchListener)
                    .setSearchFieldHint("Поиск плагинов...");
            menu.addItem(1, R.drawable.msg_add, getResourceProvider());
            simpleActionBar.setActionBarMenuOnItemClick(menuClick);
        } else if (actionBar != null) {
            ActionBarMenu menu = actionBar.createMenu();
            menu.addItem(0, R.drawable.outline_header_search)
                    .setIsSearchField(true)
                    .setActionBarMenuItemSearchListener(searchListener)
                    .setSearchFieldHint("Поиск плагинов...");
            menu.addItem(1, R.drawable.msg_add);
            actionBar.setActionBarMenuOnItemClick(menuClick);
        }

        AxionPluginManager.fetchRemoteCatalogAsync(false, () -> {
            if (listView != null && listView.adapter != null) {
                listView.adapter.update(true);
            }
        });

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
        return "Маркет плагинов Axion";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        AxionPluginManager.loadPlugins();
        visiblePlugins.clear();
        visiblePlugins.addAll(AxionPluginManager.getPlugins(currentCategory, searchQuery));

        items.add(UItem.asButton(ID_CATEGORY_PICKER, "Категория", currentCategory + " (" + visiblePlugins.size() + ")"));
        items.add(UItem.asButton(ID_CREATE_CUSTOM, "➕ Опубликовать / создать плагин", "JSON / Макрос"));
        items.add(UItem.asButton(ID_REFRESH_CATALOG, "🔄 Обновить каталог сообщества", ""));
        items.add(UItem.asShadow("Здесь отображаются только плагины, опубликованные вами или сообществом в каталоге AxionGram. Все базовые функции находятся в Настройках AxionGram."));

        items.add(UItem.asHeader(currentCategory.equals(AxionPluginManager.CAT_ALL) ? "Опубликованные плагины" : currentCategory));

        if (visiblePlugins.isEmpty()) {
            items.add(UItem.asShadow("Пока нет плагинов в этой категории. Нажмите «Обновить каталог» или создайте свой плагин!"));
            return;
        }

        for (int i = 0; i < visiblePlugins.size(); i++) {
            AxionPluginManager.PluginInfo p = visiblePlugins.get(i);
            String status;
            if (!p.installed) {
                status = "Добавить";
            } else if (p.enabled) {
                status = "✅ Вкл";
            } else {
                status = "⏸️ Выкл";
            }
            items.add(UItem.asButton(ID_PLUGIN_BASE + i, p.icon + " " + p.name, status));
            items.add(UItem.asShadow(p.description + "\nАвтор: " + p.author + " • v" + p.version));
        }
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_CATEGORY_PICKER) {
            showCategoryDialog();
        } else if (item.id == ID_CREATE_CUSTOM) {
            showCreateOrImportDialog();
        } else if (item.id == ID_REFRESH_CATALOG) {
            BulletinFactory.of(this).createSimpleBulletin(R.drawable.msg_info, "Обновление каталога...").show();
            AxionPluginManager.fetchRemoteCatalogAsync(true, () -> {
                if (listView != null && listView.adapter != null) {
                    listView.adapter.update(true);
                }
                BulletinFactory.of(this).createSimpleBulletin(R.drawable.msg_info, "Каталог обновлён!").show();
            });
        } else if (item.id >= ID_PLUGIN_BASE) {
            int idx = item.id - ID_PLUGIN_BASE;
            if (idx >= 0 && idx < visiblePlugins.size()) {
                showPluginDetailsDialog(visiblePlugins.get(idx));
            }
        }
    }

    private void showCategoryDialog() {
        Context context = getParentActivity();
        if (context == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(context, getResourceProvider());
        builder.setTitle("Выберите категорию");
        builder.setItems(CATEGORIES, (dialog, which) -> {
            currentCategory = CATEGORIES[which];
            if (listView != null && listView.adapter != null) {
                listView.adapter.update(true);
            }
        });
        showDialog(builder.create());
    }

    private void showPluginDetailsDialog(AxionPluginManager.PluginInfo p) {
        Context context = getParentActivity();
        if (context == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(context, getResourceProvider());
        builder.setTitle(p.icon + " " + p.name + " v" + p.version);
        StringBuilder sb = new StringBuilder();
        sb.append(p.description).append("\n\n");
        sb.append("Автор: ").append(p.author).append("\n");
        sb.append("Раздел: ").append(p.category).append("\n");
        sb.append("Статус: ").append(!p.installed ? "Не добавлен" : (p.enabled ? "Добавлен и включён" : "Добавлен, но выключен"));
        if (p.rulePattern != null && !p.rulePattern.isEmpty()) {
            sb.append("\n\nПравило: «").append(p.rulePattern).append("» → «").append(p.ruleReplacement).append("»");
        }
        builder.setMessage(sb.toString());

        if (!p.installed) {
            builder.setPositiveButton("Добавить и включить", (d, w) -> {
                AxionPluginManager.installAndEnable(p.id);
                BulletinFactory.of(this).createSimpleBulletin(R.drawable.msg_add, "Плагин «" + p.name + "» добавлен").show();
                if (listView != null && listView.adapter != null) listView.adapter.update(true);
            });
        } else {
            builder.setPositiveButton(p.enabled ? "Выключить" : "Включить", (d, w) -> {
                AxionPluginManager.setEnabled(p.id, !p.enabled);
                BulletinFactory.of(this).createSimpleBulletin(R.drawable.msg_info, p.enabled ? ("Плагин «" + p.name + "» включён") : ("Плагин «" + p.name + "» выключен")).show();
                if (listView != null && listView.adapter != null) listView.adapter.update(true);
            });
            builder.setNeutralButton("Удалить", (d, w) -> {
                AxionPluginManager.uninstall(p.id);
                BulletinFactory.of(this).createSimpleBulletin(R.drawable.msg_delete, "Плагин «" + p.name + "» удалён").show();
                if (listView != null && listView.adapter != null) listView.adapter.update(true);
            });
        }
        builder.setNegativeButton(LocaleController.getString(R.string.Close), null);
        showDialog(builder.create());
    }

    private void showCreateOrImportDialog() {
        Context context = getParentActivity();
        if (context == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(context, getResourceProvider());
        builder.setTitle("➕ Новый плагин Axion");
        String[] options = new String[] {
                "Создать свой макрос-плагин",
                "Импортировать из JSON"
        };
        builder.setItems(options, (d, which) -> {
            if (which == 0) {
                showCreateMacroDialog();
            } else {
                showImportJsonDialog();
            }
        });
        showDialog(builder.create());
    }

    private void showCreateMacroDialog() {
        Context context = getParentActivity();
        if (context == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(context, getResourceProvider());
        builder.setTitle("🧩 Создать макрос-плагин");

        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(12), AndroidUtilities.dp(24), AndroidUtilities.dp(8));

        TextView info = new TextView(context);
        info.setText("При отправке сообщения указанный триггер будет автоматически заменяться на ваш текст.");
        info.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText4, getResourceProvider()));
        info.setTextSize(13);
        layout.addView(info);

        final EditTextBoldCursor nameInput = new EditTextBoldCursor(context);
        nameInput.setHint("Название (например: Моя подпись)");
        layout.addView(nameInput);

        final EditTextBoldCursor patternInput = new EditTextBoldCursor(context);
        patternInput.setHint("Триггер (например: /sig)");
        layout.addView(patternInput);

        final EditTextBoldCursor replaceInput = new EditTextBoldCursor(context);
        replaceInput.setHint("Замена (например: С уважением, Axion)");
        layout.addView(replaceInput);

        builder.setView(layout);
        builder.setPositiveButton("Создать", (d, w) -> {
            String name = nameInput.getText().toString().trim();
            String pattern = patternInput.getText().toString();
            String replacement = replaceInput.getText().toString();
            if (name.isEmpty() || pattern.isEmpty()) {
                BulletinFactory.of(this).createErrorBulletin("Укажите название и триггер").show();
                return;
            }
            AxionPluginManager.addCustomPlugin(name, pattern, replacement, null);
            BulletinFactory.of(this).createSimpleBulletin(R.drawable.msg_add, "Плагин «" + name + "» создан и активирован!").show();
            if (listView != null && listView.adapter != null) listView.adapter.update(true);
        });
        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        showDialog(builder.create());
    }

    private void showImportJsonDialog() {
        Context context = getParentActivity();
        if (context == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(context, getResourceProvider());
        builder.setTitle("📥 Импорт плагина (JSON)");

        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(12), AndroidUtilities.dp(24), AndroidUtilities.dp(8));

        final EditTextBoldCursor jsonInput = new EditTextBoldCursor(context);
        jsonInput.setHint("{\"name\":\"Test\",\"pattern\":\"/hi\",\"replacement\":\"Привет!\"}");
        layout.addView(jsonInput);

        builder.setView(layout);
        builder.setPositiveButton("Импортировать", (d, w) -> {
            if (AxionPluginManager.importFromJson(jsonInput.getText().toString())) {
                BulletinFactory.of(this).createSimpleBulletin(R.drawable.msg_add, "Плагин успешно импортирован!").show();
                if (listView != null && listView.adapter != null) listView.adapter.update(true);
            } else {
                BulletinFactory.of(this).createErrorBulletin("Неверный формат JSON").show();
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
