package org.telegram.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import androidx.core.content.FileProvider;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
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
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import java.util.ArrayList;

public class AxionPluginMarketActivity extends UniversalFragment {

    private static final int ID_CREATE_CUSTOM = 10;
    private static final int ID_CATEGORY_PICKER = 11;
    private static final int ID_REFRESH_CATALOG = 12;
    private static final int ID_IMPORT_FILE = 13;
    private static final int ID_PAUSE = 14;
    private static final int REQ_PICK_AXN_FILE = 7401;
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
            if (getParentActivity() != null && listView != null && listView.isAttachedToWindow() && listView.adapter != null) {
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
        return "Маркет плагинов";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        AxionPluginManager.loadPlugins();
        visiblePlugins.clear();
        visiblePlugins.addAll(AxionPluginManager.getPlugins(currentCategory, searchQuery));

        items.add(UItem.asCheck(ID_PAUSE, "Приостановить все плагины")
                .setChecked(org.telegram.messenger.AxionConfig.pluginsPaused));
        items.add(UItem.asButton(ID_CATEGORY_PICKER, R.drawable.settings_folders, "Категория", currentCategory + " (" + visiblePlugins.size() + ")"));
        items.add(UItem.asButton(ID_IMPORT_FILE, R.drawable.msg_openin, "Импорт плагина", "Выбрать файл"));
        items.add(UItem.asButton(ID_CREATE_CUSTOM, R.drawable.msg_add, "Создать или вставить код", "Конструктор"));
        items.add(UItem.asButton(ID_REFRESH_CATALOG, R.drawable.msg_info, "Обновить каталог сообщества"));
        items.add(UItem.asShadow("После импорта проверьте правило замены и включите его вручную. Пауза сохраняет выбранные плагины."));

        items.add(UItem.asHeader(currentCategory.equals(AxionPluginManager.CAT_ALL) ? "Опубликованные плагины" : currentCategory));

        if (visiblePlugins.isEmpty()) {
            items.add(UItem.asShadow("Список пуст. Нажмите «Обновить каталог» или импортируйте .axn файл."));
            return;
        }

        for (int i = 0; i < visiblePlugins.size(); i++) {
            AxionPluginManager.PluginInfo p = visiblePlugins.get(i);
            String status = !p.installed ? "⬇️ Установить" : (p.enabled ? "✅ Вкл" : "⏸ Выкл");
            String iconPrefix = (p.icon != null && !p.icon.isEmpty()) ? (p.icon + " ") : "🧩 ";
            items.add(UItem.asButton(ID_PLUGIN_BASE + i, iconPrefix + p.name, status));
            items.add(UItem.asShadow(p.description + "\nАвтор: " + p.author + " • v" + p.version));
        }
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_PAUSE) {
            org.telegram.messenger.AxionConfig.setPluginsPaused(!org.telegram.messenger.AxionConfig.pluginsPaused);
            if (listView != null && listView.adapter != null) listView.adapter.update(true);
        } else if (item.id == ID_CATEGORY_PICKER) {
            showCategoryDialog();
        } else if (item.id == ID_IMPORT_FILE) {
            openAxnFilePicker();
        } else if (item.id == ID_CREATE_CUSTOM) {
            showCreateOrImportDialog();
        } else if (item.id == ID_REFRESH_CATALOG) {
            BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Обновление каталога...").show();
            AxionPluginManager.fetchRemoteCatalogAsync(true, () -> {
                if (getParentActivity() == null || listView == null || !listView.isAttachedToWindow()) return;
                if (listView != null && listView.adapter != null) {
                    listView.adapter.update(true);
                }
                BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, "Каталог обновлён").show();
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
        builder.setTitle(p.name + " v" + p.version);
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
            builder.setPositiveButton("Установить и включить", (d, w) -> {
                AxionPluginManager.installAndEnable(p.id);
                BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, "Плагин «" + p.name + "» установлен").show();
                if (listView != null && listView.adapter != null) listView.adapter.update(true);
            });
            builder.setNeutralButton("Экспорт .axn", (d, w) -> exportAndSharePlugin(p));
        } else {
            builder.setPositiveButton(p.enabled ? "Выключить" : "Включить", (d, w) -> {
                AxionPluginManager.setEnabled(p.id, !p.enabled);
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, p.enabled ? ("Плагин «" + p.name + "» включён") : ("Плагин «" + p.name + "» выключен")).show();
                if (listView != null && listView.adapter != null) listView.adapter.update(true);
            });
            builder.setNeutralButton("Экспорт .axn", (d, w) -> exportAndSharePlugin(p));
            builder.setNegativeButton("Удалить", (d, w) -> {
                AxionPluginManager.uninstall(p.id);
                BulletinFactory.of(this).createSimpleBulletin(R.raw.chats_infotip, "Плагин «" + p.name + "» удалён").show();
                if (listView != null && listView.adapter != null) listView.adapter.update(true);
            });
            showDialog(builder.create());
            return;
        }
        builder.setNegativeButton(LocaleController.getString(R.string.Close), null);
        showDialog(builder.create());
    }

    private void openAxnFilePicker() {
        Activity act = getParentActivity();
        if (act == null) return;
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            startActivityForResult(intent, REQ_PICK_AXN_FILE);
        } catch (Throwable e) {
            BulletinFactory.of(this).createErrorBulletin("Не удалось открыть проводник").show();
        }
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQ_PICK_AXN_FILE && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            Context ctx = getParentActivity();
            if (ctx == null) return;
            android.content.ContentResolver resolver = ctx.getApplicationContext().getContentResolver();
            org.telegram.messenger.Utilities.globalQueue.postRunnable(() -> {
                AxionPluginManager.PluginInfo result = null;
                try (java.io.InputStream stream = resolver.openInputStream(uri)) {
                    String path = uri.getLastPathSegment();
                    result = AxionPluginManager.importFromInputStream(stream, path != null ? path : "plugin.axn");
                } catch (java.io.IOException | RuntimeException e) {
                    org.telegram.messenger.FileLog.e(e);
                }
                final AxionPluginManager.PluginInfo plugin = result;
                org.telegram.messenger.AndroidUtilities.runOnUIThread(() -> {
                    if (getParentActivity() == null || listView == null || !listView.isAttachedToWindow()) return;
                    if (plugin != null) {
                        BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, "Импорт завершён. Включите правило в маркете").show();
                        if (listView.adapter != null) listView.adapter.update(true);
                    } else {
                        BulletinFactory.of(this).createErrorBulletin("Проверьте правило, повтор ID и размер файла (до 512 КБ)").show();
                    }
                });
            });
        }
    }

    private void exportAndSharePlugin(AxionPluginManager.PluginInfo p) {
        Activity act = getParentActivity();
        if (act == null) return;
        java.io.File file = AxionPluginManager.exportPluginToAxnFile(act, p);
        if (file == null || !file.exists()) {
            BulletinFactory.of(this).createErrorBulletin("Ошибка экспорта .axn").show();
            return;
        }
        try {
            Uri uri = FileProvider.getUriForFile(act, ApplicationLoader.getApplicationId() + ".provider", file);
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("application/octet-stream");
            share.putExtra(Intent.EXTRA_STREAM, uri);
            share.putExtra(Intent.EXTRA_SUBJECT, p.name + ".axn");
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            act.startActivity(Intent.createChooser(share, "Экспорт плагина .axn"));
        } catch (Throwable e) {
            BulletinFactory.of(this).createErrorBulletin("Не удалось поделиться файлом").show();
        }
    }

    private void showCreateOrImportDialog() {
        Context context = getParentActivity();
        if (context == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(context, getResourceProvider());
        builder.setTitle("Новый плагин");
        String[] options = new String[] {
                "Открыть конструктор плагина",
                "Импортировать из JSON"
        };
        builder.setItems(options, (d, which) -> {
            if (which == 0) {
                presentFragment(new AxionCreatePluginActivity(() -> {
                    if (listView != null && listView.adapter != null) listView.adapter.update(true);
                    BulletinFactory.of(AxionPluginMarketActivity.this).createSimpleBulletin(R.raw.contact_check, "Плагин создан").show();
                }));
            } else {
                showImportJsonDialog();
            }
        });
        showDialog(builder.create());
    }

    private void showImportJsonDialog() {
        Context context = getParentActivity();
        if (context == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(context, getResourceProvider());
        builder.setTitle("Импорт плагина (JSON)");

        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(12), AndroidUtilities.dp(24), AndroidUtilities.dp(8));

        final EditTextBoldCursor jsonInput = new EditTextBoldCursor(context);
        jsonInput.setHint("{\"name\":\"Test\",\"pattern\":\"/hi\",\"replacement\":\"Привет!\"}");
        jsonInput.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
        jsonInput.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint, getResourceProvider()));
        jsonInput.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        layout.addView(jsonInput, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        builder.setView(layout);
        builder.setPositiveButton("Импортировать", (d, w) -> {
            if (AxionPluginManager.importFromJson(jsonInput.getText().toString())) {
                BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, "Импорт завершён. Проверьте и включите правило").show();
                if (listView != null && listView.adapter != null) listView.adapter.update(true);
            } else {
                BulletinFactory.of(this).createErrorBulletin("Проверьте правило и уникальность ID").show();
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
