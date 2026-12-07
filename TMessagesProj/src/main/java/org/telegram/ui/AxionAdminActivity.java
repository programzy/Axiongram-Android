package org.telegram.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.AxionLogger;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.EditTextBoldCursor;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class AxionAdminActivity extends UniversalFragment {

    private static final int ID_SET_TOKEN = 1;
    private static final int ID_ADD_PREFIX = 2;
    private static final int ID_ADD_PLUGIN = 3;
    private static final int ID_RELOAD = 4;
    private static final int ID_PREFIX_BASE = 200;
    private static final int ID_PLUGIN_BASE = 500;

    private final ArrayList<String> prefixKeys = new ArrayList<>();
    private final ArrayList<String> prefixVals = new ArrayList<>();
    private JSONArray remotePlugins = new JSONArray();
    private JSONObject remotePrefixes = new JSONObject();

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
        loadFromGitHubAsync();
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
        return "Админ-панель Axion";
    }

    private String getGitHubToken() {
        if (ApplicationLoader.applicationContext == null) return "";
        SharedPreferences prefs = ApplicationLoader.applicationContext.getSharedPreferences("axion_admin", Context.MODE_PRIVATE);
        return prefs.getString("gh_token", "");
    }

    private void saveGitHubToken(String token) {
        if (ApplicationLoader.applicationContext == null) return;
        ApplicationLoader.applicationContext.getSharedPreferences("axion_admin", Context.MODE_PRIVATE)
                .edit().putString("gh_token", token != null ? token.trim() : "").apply();
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        String tok = getGitHubToken();
        items.add(UItem.asHeader("Доступ к репозиторию"));
        items.add(UItem.asButton(ID_SET_TOKEN, R.drawable.settings_privacy, "GitHub Token", tok.isEmpty() ? "Не задан" : "Подключён"));
        items.add(UItem.asButton(ID_RELOAD, R.drawable.msg_info, "Загрузить данные с GitHub"));
        items.add(UItem.asShadow("Управляйте приписками пользователей (prefixes.json) и каталогом плагинов (plugins.json) прямо из приложения."));

        items.add(UItem.asHeader("Приписки (prefixes.json)"));
        items.add(UItem.asButton(ID_ADD_PREFIX, R.drawable.msg_add, "Добавить / изменить приписку"));
        for (int i = 0; i < prefixKeys.size(); i++) {
            items.add(UItem.asButton(ID_PREFIX_BASE + i, "@" + prefixKeys.get(i), prefixVals.get(i)));
        }

        items.add(UItem.asHeader("Плагины (plugins.json)"));
        items.add(UItem.asButton(ID_ADD_PLUGIN, R.drawable.msg_add, "Опубликовать плагин в каталог"));
        for (int i = 0; i < remotePlugins.length(); i++) {
            JSONObject obj = remotePlugins.optJSONObject(i);
            if (obj != null) {
                items.add(UItem.asButton(ID_PLUGIN_BASE + i, obj.optString("name", "Plugin"), obj.optString("pattern", "")));
            }
        }
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_SET_TOKEN) {
            showTokenDialog();
        } else if (item.id == ID_RELOAD) {
            loadFromGitHubAsync();
        } else if (item.id == ID_ADD_PREFIX) {
            showPrefixDialog("", "");
        } else if (item.id == ID_ADD_PLUGIN) {
            showAddPluginDialog();
        } else if (item.id >= ID_PREFIX_BASE && item.id < ID_PLUGIN_BASE) {
            int idx = item.id - ID_PREFIX_BASE;
            if (idx >= 0 && idx < prefixKeys.size()) {
                showPrefixDialog(prefixKeys.get(idx), prefixVals.get(idx));
            }
        } else if (item.id >= ID_PLUGIN_BASE) {
            int idx = item.id - ID_PLUGIN_BASE;
            if (idx >= 0 && idx < remotePlugins.length()) {
                confirmDeletePlugin(idx);
            }
        }
    }

    private void showTokenDialog() {
        Context context = getParentActivity();
        if (context == null) return;
        AlertDialog.Builder b = new AlertDialog.Builder(context, getResourceProvider());
        b.setTitle("GitHub Token");
        LinearLayout l = new LinearLayout(context);
        l.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(12), AndroidUtilities.dp(24), AndroidUtilities.dp(8));
        final EditTextBoldCursor input = new EditTextBoldCursor(context);
        input.setHint("ghp_...");
        input.setText(getGitHubToken());
        input.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
        input.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        l.addView(input, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        b.setView(l);
        b.setPositiveButton("Сохранить", (d, w) -> {
            saveGitHubToken(input.getText().toString());
            if (listView != null && listView.adapter != null) listView.adapter.update(true);
            BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, "Токен сохранён").show();
        });
        b.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        showDialog(b.create());
    }

    private void showPrefixDialog(String keyInit, String valInit) {
        Context context = getParentActivity();
        if (context == null) return;
        AlertDialog.Builder b = new AlertDialog.Builder(context, getResourceProvider());
        b.setTitle("Приписка пользователя");
        LinearLayout l = new LinearLayout(context);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(12), AndroidUtilities.dp(24), AndroidUtilities.dp(8));

        final EditTextBoldCursor userInput = new EditTextBoldCursor(context);
        userInput.setHint("username или user_id");
        userInput.setText(keyInit);
        userInput.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
        userInput.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        l.addView(userInput, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        final EditTextBoldCursor prefixInput = new EditTextBoldCursor(context);
        prefixInput.setHint("Текст приписки (например: ⭐ [VIP])");
        prefixInput.setText(valInit);
        prefixInput.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
        prefixInput.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        l.addView(prefixInput, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        b.setView(l);
        b.setPositiveButton("Сохранить на GitHub", (d, w) -> {
            String k = userInput.getText().toString().trim().replace("@", "").toLowerCase();
            String v = prefixInput.getText().toString().trim();
            if (k.isEmpty() || v.isEmpty()) return;
            try {
                JSONObject obj = new JSONObject();
                obj.put("prefix", v);
                remotePrefixes.put(k, obj);
                pushFileToGitHub("prefixes.json", remotePrefixes.toString(2), "Admin: update prefix for " + k);
            } catch (Throwable e) {
                AxionLogger.e("ADMIN", "Prefix save failed", e);
            }
        });
        if (!keyInit.isEmpty()) {
            b.setNeutralButton("Удалить", (d, w) -> {
                remotePrefixes.remove(keyInit);
                try {
                    pushFileToGitHub("prefixes.json", remotePrefixes.toString(2), "Admin: remove prefix " + keyInit);
                } catch (Throwable ignored) {}
            });
        }
        b.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        showDialog(b.create());
    }

    private void showAddPluginDialog() {
        Context context = getParentActivity();
        if (context == null) return;
        AlertDialog.Builder b = new AlertDialog.Builder(context, getResourceProvider());
        b.setTitle("Опубликовать плагин");
        LinearLayout l = new LinearLayout(context);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(12), AndroidUtilities.dp(24), AndroidUtilities.dp(8));

        final EditTextBoldCursor nameIn = new EditTextBoldCursor(context);
        nameIn.setHint("Название");
        nameIn.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
        l.addView(nameIn);

        final EditTextBoldCursor patIn = new EditTextBoldCursor(context);
        patIn.setHint("Триггер (например: /ax)");
        patIn.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
        l.addView(patIn);

        final EditTextBoldCursor repIn = new EditTextBoldCursor(context);
        repIn.setHint("Замена");
        repIn.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
        l.addView(repIn);

        final EditTextBoldCursor descIn = new EditTextBoldCursor(context);
        descIn.setHint("Описание");
        descIn.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
        l.addView(descIn);

        b.setView(l);
        b.setPositiveButton("Опубликовать", (d, w) -> {
            String name = nameIn.getText().toString().trim();
            String pat = patIn.getText().toString();
            String rep = repIn.getText().toString();
            String desc = descIn.getText().toString().trim();
            if (name.isEmpty() || pat.isEmpty()) return;
            try {
                JSONObject o = new JSONObject();
                o.put("id", "pub_" + System.currentTimeMillis());
                o.put("name", name);
                o.put("author", "programzy");
                o.put("version", "1.0.0");
                o.put("category", "От сообщества");
                o.put("description", desc.isEmpty() ? (pat + " → " + rep) : desc);
                o.put("icon", "🧩");
                o.put("pattern", pat);
                o.put("replacement", rep);
                remotePlugins.put(o);
                pushFileToGitHub("plugins.json", remotePlugins.toString(2), "Admin: publish plugin " + name);
            } catch (Throwable e) {
                AxionLogger.e("ADMIN", "Publish plugin failed", e);
            }
        });
        b.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        showDialog(b.create());
    }

    private void confirmDeletePlugin(int idx) {
        Context context = getParentActivity();
        if (context == null) return;
        JSONObject obj = remotePlugins.optJSONObject(idx);
        if (obj == null) return;
        AlertDialog.Builder b = new AlertDialog.Builder(context, getResourceProvider());
        b.setTitle("Удалить плагин?");
        b.setMessage("Удалить «" + obj.optString("name") + "» из общего каталога plugins.json?");
        b.setPositiveButton("Удалить", (d, w) -> {
            JSONArray next = new JSONArray();
            for (int i = 0; i < remotePlugins.length(); i++) {
                if (i != idx) next.put(remotePlugins.opt(i));
            }
            remotePlugins = next;
            try {
                pushFileToGitHub("plugins.json", remotePlugins.toString(2), "Admin: remove plugin");
            } catch (Throwable ignored) {}
        });
        b.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        showDialog(b.create());
    }

    private void loadFromGitHubAsync() {
        Utilities.globalQueue.postRunnable(() -> {
            try {
                String pJson = fetchRaw("https://raw.githubusercontent.com/programzy/Axiongram-Android/master/prefixes.json");
                if (pJson != null) {
                    remotePrefixes = new JSONObject(pJson);
                    prefixKeys.clear();
                    prefixVals.clear();
                    java.util.Iterator<String> keys = remotePrefixes.keys();
                    while (keys.hasNext()) {
                        String k = keys.next();
                        JSONObject o = remotePrefixes.optJSONObject(k);
                        prefixKeys.add(k);
                        prefixVals.add(o != null ? o.optString("prefix", "") : "");
                    }
                }
                String plJson = fetchRaw("https://raw.githubusercontent.com/programzy/Axiongram-Android/master/plugins.json");
                if (plJson != null) {
                    remotePlugins = new JSONArray(plJson);
                }
                AndroidUtilities.runOnUIThread(() -> {
                    if (listView != null && listView.adapter != null) listView.adapter.update(true);
                });
            } catch (Throwable e) {
                AxionLogger.e("ADMIN", "Load failed", e);
            }
        });
    }

    private String fetchRaw(String urlStr) {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            if (conn.getResponseCode() == 200) {
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();
                return sb.toString();
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private void pushFileToGitHub(String path, String content, String commitMsg) {
        final String token = getGitHubToken();
        if (token.isEmpty()) {
            BulletinFactory.of(this).createErrorBulletin("Сначала укажите GitHub Token").show();
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            try {
                String apiUrl = "https://api.github.com/repos/programzy/Axiongram-Android/contents/" + path;
                HttpURLConnection getConn = (HttpURLConnection) new URL(apiUrl).openConnection();
                getConn.setRequestProperty("Authorization", "token " + token);
                getConn.setRequestProperty("Accept", "application/vnd.github.v3+json");
                String sha = "";
                if (getConn.getResponseCode() == 200) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(getConn.getInputStream(), "UTF-8"));
                    StringBuilder sb = new StringBuilder();
                    String l;
                    while ((l = br.readLine()) != null) sb.append(l);
                    br.close();
                    sha = new JSONObject(sb.toString()).optString("sha", "");
                }
                JSONObject body = new JSONObject();
                body.put("message", commitMsg);
                body.put("content", Base64.encodeToString(content.getBytes("UTF-8"), Base64.NO_WRAP));
                body.put("branch", "master");
                if (!sha.isEmpty()) body.put("sha", sha);

                HttpURLConnection putConn = (HttpURLConnection) new URL(apiUrl).openConnection();
                putConn.setRequestMethod("PUT");
                putConn.setDoOutput(true);
                putConn.setRequestProperty("Authorization", "token " + token);
                putConn.setRequestProperty("Accept", "application/vnd.github.v3+json");
                putConn.setRequestProperty("Content-Type", "application/json");
                OutputStream os = putConn.getOutputStream();
                os.write(body.toString().getBytes("UTF-8"));
                os.close();
                int code = putConn.getResponseCode();
                AndroidUtilities.runOnUIThread(() -> {
                    if (code >= 200 && code < 300) {
                        BulletinFactory.of(AxionAdminActivity.this).createSimpleBulletin(R.raw.contact_check, "Сохранено на GitHub!").show();
                        loadFromGitHubAsync();
                    } else {
                        BulletinFactory.of(AxionAdminActivity.this).createErrorBulletin("Ошибка GitHub: HTTP " + code).show();
                    }
                });
            } catch (Throwable e) {
                AxionLogger.e("ADMIN", "Push failed", e);
                AndroidUtilities.runOnUIThread(() -> BulletinFactory.of(AxionAdminActivity.this).createErrorBulletin("Ошибка сети").show());
            }
        });
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
