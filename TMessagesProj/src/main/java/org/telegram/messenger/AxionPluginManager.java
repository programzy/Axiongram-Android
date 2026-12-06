package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;

public class AxionPluginManager {

    public static final String CAT_ALL = "Все";
    public static final String CAT_INSTALLED = "Установленные";
    public static final String CAT_PRIVACY = "Приватность";
    public static final String CAT_CHATS = "Чаты";
    public static final String CAT_AUTOMATION = "Автоматизация";
    public static final String CAT_UTILS = "Утилиты";

    public static class PluginInfo {
        public String id;
        public String name;
        public String author;
        public String version;
        public String category;
        public String description;
        public String icon;
        public String rating;
        public int downloads;
        public boolean installed;
        public boolean enabled;
        public boolean isCustom;
        // For custom text-replace/macro plugins
        public String rulePattern;
        public String ruleReplacement;

        public PluginInfo(String id, String name, String author, String version, String category, String description, String icon, String rating, int downloads, boolean installed, boolean enabled) {
            this.id = id;
            this.name = name;
            this.author = author;
            this.version = version;
            this.category = category;
            this.description = description;
            this.icon = icon;
            this.rating = rating;
            this.downloads = downloads;
            this.installed = installed;
            this.enabled = enabled;
            this.isCustom = false;
        }
    }

    private static final LinkedHashMap<String, PluginInfo> plugins = new LinkedHashMap<>();
    private static boolean loaded = false;
    private static boolean remoteFetched = false;

    public static synchronized void loadPlugins() {
        if (loaded) return;
        loaded = true;
        initBuiltInCatalog();
        loadStateFromPrefs();
    }

    private static void initBuiltInCatalog() {
        addBuiltIn(new PluginInfo(
                "anti_recall_pro",
                "Anti-Recall Pro",
                "AxionTeam",
                "2.1.0",
                CAT_PRIVACY,
                "Сохраняет удалённые собеседником сообщения, ставит метку 🗑️ и ведёт историю всех редакций.",
                "🛡️",
                "4.9",
                14820,
                true,
                AxionConfig.antiDelete
        ));
        addBuiltIn(new PluginInfo(
                "quick_commands",
                "Quick Slash Commands",
                "AxionTeam",
                "1.4.0",
                CAT_AUTOMATION,
                "Быстрые команды при отправке: /shrug → ¯\\_(ツ)_/¯, /lenny → ( ͡° ͜ʖ ͡°), /tableflip → (╯°□°)╯︵ ┻━┻, /unflip, /time, /fire, /check.",
                "⚡",
                "4.8",
                11340,
                true,
                true
        ));
        addBuiltIn(new PluginInfo(
                "utm_cleaner",
                "UTM & Tracker Cleaner",
                "AxionTeam",
                "1.3.0",
                CAT_PRIVACY,
                "Автоматически очищает отправляемые ссылки от трекеров (utm_source, fbclid, igsh, si и др.).",
                "🧹",
                "4.9",
                9650,
                false,
                false
        ));
        addBuiltIn(new PluginInfo(
                "fancy_text",
                "Smart Text Enhancer",
                "AxionTeam",
                "1.2.0",
                CAT_CHATS,
                "Форматирование на лету: /upper текст → КАПС, /vapor текст → ＶＡＰＯＲ, /reverse текст → наоборот.",
                "✨",
                "4.7",
                8120,
                false,
                false
        ));
        addBuiltIn(new PluginInfo(
                "time_seconds",
                "Precise Timestamps",
                "AxionTeam",
                "1.0.5",
                CAT_UTILS,
                "Отображает время сообщений в чатах с точностью до секунды (HH:mm:ss).",
                "⏱️",
                "4.8",
                7490,
                AxionConfig.showSecondsInTime,
                AxionConfig.showSecondsInTime
        ));
        addBuiltIn(new PluginInfo(
                "streamer_mode",
                "Streamer Privacy Guard",
                "AxionTeam",
                "1.5.0",
                CAT_PRIVACY,
                "Скрывает ваш номер телефона в настройках и профиле для безопасных скриншотов и стримов.",
                "🎥",
                "4.9",
                10410,
                AxionConfig.hidePhone,
                AxionConfig.hidePhone
        ));
        addBuiltIn(new PluginInfo(
                "sticker_guard",
                "Misclick Shield (Stickers & GIF)",
                "AxionTeam",
                "1.1.0",
                CAT_CHATS,
                "Запрашивает подтверждение перед отправкой стикеров и GIF, чтобы избежать случайного нажатия.",
                "🎭",
                "4.7",
                6890,
                AxionConfig.confirmSendSticker,
                AxionConfig.confirmSendSticker
        ));
        addBuiltIn(new PluginInfo(
                "msg_inspector",
                "Message Inspector Pro",
                "AxionTeam",
                "1.3.2",
                CAT_UTILS,
                "Добавляет пункт «Подробности» в меню сообщения (ID, чат, отправитель, точное время, флаги).",
                "🔍",
                "4.9",
                12200,
                true,
                AxionConfig.showMessageDetails
        ));
        addBuiltIn(new PluginInfo(
                "ghost_ninja",
                "Ghost Ninja Pack",
                "AxionTeam",
                "2.0.0",
                CAT_PRIVACY,
                "Полный стелс в один клик: режим призрака, скрытие набора текста и прослушивания голосовых.",
                "👻",
                "5.0",
                18900,
                AxionConfig.ghostMode,
                AxionConfig.ghostMode
        ));
        addBuiltIn(new PluginInfo(
                "ttl_keeper",
                "TTL & Screenshot Unlocker",
                "AxionTeam",
                "1.2.4",
                CAT_PRIVACY,
                "Запрещает удаление самоуничтожающихся медиа (TTL) и разрешает скриншоты в защищённых чатах.",
                "📸",
                "4.9",
                15600,
                AxionConfig.preventTTL && AxionConfig.allowSaveRestricted,
                AxionConfig.preventTTL && AxionConfig.allowSaveRestricted
        ));
        addBuiltIn(new PluginInfo(
                "clean_forward",
                "Clean Forward Plus",
                "AxionTeam",
                "1.1.0",
                CAT_CHATS,
                "Пересылает сообщения без упоминания исходного автора.",
                "🔄",
                "4.8",
                9100,
                AxionConfig.forwardNoQuote,
                AxionConfig.forwardNoQuote
        ));
        addBuiltIn(new PluginInfo(
                "local_cleaner",
                "Local Chat Cleaner",
                "AxionTeam",
                "1.0.2",
                CAT_CHATS,
                "Позволяет локально скрывать ненужные сообщения с экрана без удаления на сервере.",
                "🗑️",
                "4.6",
                5320,
                true,
                AxionConfig.localDeleteMessage
        ));
    }

    private static void addBuiltIn(PluginInfo info) {
        plugins.put(info.id, info);
    }

    private static void loadStateFromPrefs() {
        try {
            if (ApplicationLoader.applicationContext == null) return;
            SharedPreferences prefs = ApplicationLoader.applicationContext.getSharedPreferences("axion_plugins", Context.MODE_PRIVATE);
            String stateJson = prefs.getString("state_map", null);
            if (stateJson != null) {
                JSONObject obj = new JSONObject(stateJson);
                for (PluginInfo p : plugins.values()) {
                    if (obj.has(p.id)) {
                        JSONObject st = obj.getJSONObject(p.id);
                        p.installed = st.optBoolean("i", p.installed);
                        p.enabled = st.optBoolean("e", p.enabled);
                    }
                }
            }
            String customJson = prefs.getString("custom_plugins", null);
            if (customJson != null) {
                JSONArray arr = new JSONArray(customJson);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    PluginInfo p = new PluginInfo(
                            obj.getString("id"),
                            obj.getString("name"),
                            obj.optString("author", "User"),
                            obj.optString("version", "1.0"),
                            obj.optString("category", CAT_AUTOMATION),
                            obj.optString("description", "Пользовательский плагин автозамены"),
                            obj.optString("icon", "🧩"),
                            "5.0",
                            1,
                            obj.optBoolean("installed", true),
                            obj.optBoolean("enabled", true)
                    );
                    p.isCustom = true;
                    p.rulePattern = obj.optString("pattern", "");
                    p.ruleReplacement = obj.optString("replacement", "");
                    plugins.put(p.id, p);
                }
            }
        } catch (Throwable ignored) {}
    }

    private static synchronized void saveStateToPrefs() {
        try {
            if (ApplicationLoader.applicationContext == null) return;
            JSONObject stateObj = new JSONObject();
            JSONArray customArr = new JSONArray();
            for (PluginInfo p : plugins.values()) {
                JSONObject st = new JSONObject();
                st.put("i", p.installed);
                st.put("e", p.enabled);
                stateObj.put(p.id, st);
                if (p.isCustom) {
                    JSONObject cp = new JSONObject();
                    cp.put("id", p.id);
                    cp.put("name", p.name);
                    cp.put("author", p.author);
                    cp.put("version", p.version);
                    cp.put("category", p.category);
                    cp.put("description", p.description);
                    cp.put("icon", p.icon);
                    cp.put("installed", p.installed);
                    cp.put("enabled", p.enabled);
                    cp.put("pattern", p.rulePattern != null ? p.rulePattern : "");
                    cp.put("replacement", p.ruleReplacement != null ? p.ruleReplacement : "");
                    customArr.put(cp);
                }
            }
            SharedPreferences prefs = ApplicationLoader.applicationContext.getSharedPreferences("axion_plugins", Context.MODE_PRIVATE);
            prefs.edit()
                    .putString("state_map", stateObj.toString())
                    .putString("custom_plugins", customArr.toString())
                    .apply();
        } catch (Throwable ignored) {}
    }

    public static synchronized ArrayList<PluginInfo> getPlugins(String category, String query) {
        loadPlugins();
        ArrayList<PluginInfo> result = new ArrayList<>();
        String q = query != null ? query.trim().toLowerCase() : "";
        for (PluginInfo p : plugins.values()) {
            if (CAT_INSTALLED.equals(category) && !p.installed) {
                continue;
            }
            if (!CAT_ALL.equals(category) && !CAT_INSTALLED.equals(category) && !category.equals(p.category)) {
                continue;
            }
            if (!q.isEmpty()) {
                boolean match = (p.name != null && p.name.toLowerCase().contains(q)) ||
                        (p.description != null && p.description.toLowerCase().contains(q)) ||
                        (p.author != null && p.author.toLowerCase().contains(q));
                if (!match) continue;
            }
            result.add(p);
        }
        return result;
    }

    public static synchronized int getInstalledCount() {
        loadPlugins();
        int count = 0;
        for (PluginInfo p : plugins.values()) {
            if (p.installed) count++;
        }
        return count;
    }

    public static synchronized boolean isPluginActive(String id) {
        loadPlugins();
        PluginInfo p = plugins.get(id);
        return p != null && p.installed && p.enabled;
    }

    public static synchronized void installAndEnable(String id) {
        loadPlugins();
        PluginInfo p = plugins.get(id);
        if (p == null) return;
        p.installed = true;
        p.enabled = true;
        syncPluginToConfig(p, true);
        saveStateToPrefs();
    }

    public static synchronized void setEnabled(String id, boolean enabled) {
        loadPlugins();
        PluginInfo p = plugins.get(id);
        if (p == null) return;
        p.enabled = enabled;
        syncPluginToConfig(p, enabled);
        saveStateToPrefs();
    }

    public static synchronized void uninstall(String id) {
        loadPlugins();
        PluginInfo p = plugins.get(id);
        if (p == null) return;
        p.installed = false;
        p.enabled = false;
        syncPluginToConfig(p, false);
        if (p.isCustom) {
            plugins.remove(id);
        }
        saveStateToPrefs();
    }

    public static synchronized PluginInfo addCustomPlugin(String name, String pattern, String replacement, String description) {
        loadPlugins();
        String id = "custom_" + System.currentTimeMillis();
        String desc = (description != null && !description.trim().isEmpty())
                ? description.trim()
                : ("Автозамена «" + pattern + "» → «" + replacement + "»");
        PluginInfo p = new PluginInfo(id, name, "Вы", "1.0.0", CAT_AUTOMATION, desc, "🧩", "5.0", 1, true, true);
        p.isCustom = true;
        p.rulePattern = pattern;
        p.ruleReplacement = replacement;
        plugins.put(id, p);
        saveStateToPrefs();
        return p;
    }

    public static synchronized boolean importFromJson(String jsonStr) {
        loadPlugins();
        try {
            JSONObject obj = new JSONObject(jsonStr.trim());
            String name = obj.getString("name");
            String pattern = obj.getString("pattern");
            String replacement = obj.getString("replacement");
            String author = obj.optString("author", "Community");
            String version = obj.optString("version", "1.0.0");
            String desc = obj.optString("description", "Импортированный плагин: " + pattern + " → " + replacement);
            String id = obj.optString("id", "custom_" + System.currentTimeMillis());
            PluginInfo p = new PluginInfo(id, name, author, version, CAT_AUTOMATION, desc, "🧩", "5.0", 1, true, true);
            p.isCustom = true;
            p.rulePattern = pattern;
            p.ruleReplacement = replacement;
            plugins.put(id, p);
            saveStateToPrefs();
            return true;
        } catch (Throwable e) {
            return false;
        }
    }

    private static void syncPluginToConfig(PluginInfo p, boolean active) {
        switch (p.id) {
            case "anti_recall_pro":
                AxionConfig.setAntiDelete(active);
                AxionConfig.setShowDeletedMark(active);
                AxionConfig.setSaveEditHistory(active);
                break;
            case "time_seconds":
                AxionConfig.setShowSecondsInTime(active);
                break;
            case "streamer_mode":
                AxionConfig.setHidePhone(active);
                break;
            case "sticker_guard":
                AxionConfig.setConfirmSendSticker(active);
                break;
            case "msg_inspector":
                AxionConfig.setShowMessageDetails(active);
                break;
            case "ghost_ninja":
                AxionConfig.setGhostMode(active);
                AxionConfig.setHideTyping(active);
                AxionConfig.setHideReadVoice(active);
                break;
            case "ttl_keeper":
                AxionConfig.setPreventTTL(active);
                AxionConfig.setAllowSaveRestricted(active);
                break;
            case "clean_forward":
                AxionConfig.setForwardNoQuote(active);
                break;
            case "local_cleaner":
                AxionConfig.setLocalDeleteMessage(active);
                break;
        }
    }

    public static void fetchRemoteCatalogAsync(Runnable onUpdated) {
        if (remoteFetched) return;
        remoteFetched = true;
        Utilities.globalQueue.postRunnable(() -> {
            try {
                URL url = new URL("https://raw.githubusercontent.com/programzy/Axiongram-Android/master/plugins.json");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(4000);
                conn.setReadTimeout(4000);
                if (conn.getResponseCode() == 200) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    br.close();
                    JSONArray arr = new JSONArray(sb.toString());
                    synchronized (AxionPluginManager.class) {
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.getJSONObject(i);
                            String id = o.getString("id");
                            if (!plugins.containsKey(id)) {
                                PluginInfo p = new PluginInfo(
                                        id,
                                        o.getString("name"),
                                        o.optString("author", "Community"),
                                        o.optString("version", "1.0.0"),
                                        o.optString("category", CAT_AUTOMATION),
                                        o.optString("description", ""),
                                        o.optString("icon", "🧩"),
                                        o.optString("rating", "4.8"),
                                        o.optInt("downloads", 100),
                                        false,
                                        false
                                );
                                if (o.has("pattern") && o.has("replacement")) {
                                    p.isCustom = true;
                                    p.rulePattern = o.getString("pattern");
                                    p.ruleReplacement = o.getString("replacement");
                                }
                                plugins.put(id, p);
                            }
                        }
                    }
                    if (onUpdated != null) {
                        AndroidUtilities.runOnUIThread(onUpdated);
                    }
                }
            } catch (Throwable ignored) {}
        });
    }

    /**
     * Real runtime hook called by SendMessagesHelper when sending outgoing messages.
     */
    public static String processOutgoingMessage(String text) {
        if (text == null || text.isEmpty()) return text;
        loadPlugins();
        String result = text;

        if (isPluginActive("quick_commands")) {
            result = result.replace("/shrug", "¯\\_(ツ)_/¯")
                    .replace("/lenny", "( ͡° ͜ʖ ͡°)")
                    .replace("/tableflip", "(╯°□°)╯︵ ┻━┻")
                    .replace("/unflip", "┬─┬ノ( º _ ºノ)")
                    .replace("/check", "✅")
                    .replace("/cross", "❌")
                    .replace("/fire", "🔥");
            if (result.contains("/time")) {
                String now = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
                result = result.replace("/time", now);
            }
        }

        if (isPluginActive("fancy_text")) {
            if (result.startsWith("/upper ")) {
                result = result.substring(7).toUpperCase();
            } else if (result.startsWith("/reverse ")) {
                result = new StringBuilder(result.substring(9)).reverse().toString();
            } else if (result.startsWith("/vapor ")) {
                String raw = result.substring(7);
                StringBuilder vb = new StringBuilder();
                for (int i = 0; i < raw.length(); i++) {
                    char c = raw.charAt(i);
                    if (c >= '!' && c <= '~') {
                        vb.append((char) (c + 0xFEE0));
                    } else if (c == ' ') {
                        vb.append('\u3000');
                    } else {
                        vb.append(c);
                    }
                }
                result = vb.toString();
            }
        }

        if (isPluginActive("utm_cleaner") && (result.contains("http://") || result.contains("https://"))) {
            result = result.replaceAll("([?&])(utm_[^=&\\s]+|fbclid|gclid|igshid|si)=[^&\\s]*", "$1")
                    .replaceAll("\\?&+", "?")
                    .replaceAll("&{2,}", "&")
                    .replaceAll("[?&](\\s|$)", "$1");
        }

        synchronized (AxionPluginManager.class) {
            for (PluginInfo p : plugins.values()) {
                if (p.isCustom && p.installed && p.enabled && p.rulePattern != null && !p.rulePattern.isEmpty() && p.ruleReplacement != null) {
                    result = result.replace(p.rulePattern, p.ruleReplacement);
                }
            }
        }

        return result;
    }
}
