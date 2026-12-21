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
    public static final String CAT_COMMUNITY = "От сообщества";
    public static final String CAT_MINE = "Мои плагины";

    public static class PluginInfo {
        public String id;
        public String name;
        public String author;
        public String version;
        public String category;
        public String description;
        public String icon;
        public boolean installed;
        public boolean enabled;
        public boolean isMine;
        public String rulePattern;
        public String ruleReplacement;
        public String rawCode;

        public PluginInfo(String id, String name, String author, String version, String category, String description, String icon, boolean installed, boolean enabled, boolean isMine) {
            this.id = id;
            this.name = name;
            this.author = author;
            this.version = version;
            this.category = category;
            this.description = description;
            this.icon = icon;
            this.installed = installed;
            this.enabled = enabled;
            this.isMine = isMine;
        }
    }

    private static final LinkedHashMap<String, PluginInfo> plugins = new LinkedHashMap<>();
    private static boolean loaded = false;
    private static boolean remoteFetched = false;

    public static synchronized void loadPlugins() {
        if (loaded) return;
        loaded = true;
        loadStateFromPrefs();
    }

    private static void loadStateFromPrefs() {
        try {
            if (ApplicationLoader.applicationContext == null) return;
            SharedPreferences prefs = ApplicationLoader.applicationContext.getSharedPreferences("axion_plugins_v2", Context.MODE_PRIVATE);
            String savedJson = prefs.getString("plugins_list", null);
            if (savedJson != null) {
                JSONArray arr = new JSONArray(savedJson);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    PluginInfo p = new PluginInfo(
                            obj.getString("id"),
                            obj.getString("name"),
                            obj.optString("author", "Community"),
                            obj.optString("version", "1.0.0"),
                            obj.optString("category", CAT_COMMUNITY),
                            obj.optString("description", ""),
                            obj.optString("icon", "🧩"),
                            obj.optBoolean("installed", false),
                            obj.optBoolean("enabled", false),
                            obj.optBoolean("isMine", false)
                    );
                    p.rulePattern = obj.optString("pattern", "");
                    p.ruleReplacement = obj.optString("replacement", "");
                    p.rawCode = obj.optString("rawCode", "");
                    plugins.put(p.id, p);
                }
            }
        } catch (Throwable ignored) {}
    }

    private static synchronized void saveStateToPrefs() {
        try {
            if (ApplicationLoader.applicationContext == null) return;
            JSONArray arr = new JSONArray();
            for (PluginInfo p : plugins.values()) {
                if (!p.installed && !p.isMine) continue;
                JSONObject obj = new JSONObject();
                obj.put("id", p.id);
                obj.put("name", p.name);
                obj.put("author", p.author);
                obj.put("version", p.version);
                obj.put("category", p.category);
                obj.put("description", p.description);
                obj.put("icon", p.icon);
                obj.put("installed", p.installed);
                obj.put("enabled", p.enabled);
                obj.put("isMine", p.isMine);
                obj.put("pattern", p.rulePattern != null ? p.rulePattern : "");
                obj.put("replacement", p.ruleReplacement != null ? p.ruleReplacement : "");
                obj.put("rawCode", p.rawCode != null ? p.rawCode : "");
                arr.put(obj);
            }
            SharedPreferences prefs = ApplicationLoader.applicationContext.getSharedPreferences("axion_plugins_v2", Context.MODE_PRIVATE);
            prefs.edit().putString("plugins_list", arr.toString()).apply();
        } catch (Throwable ignored) {}
    }

    public static synchronized ArrayList<PluginInfo> getPlugins(String category, String query) {
        loadPlugins();
        ArrayList<PluginInfo> result = new ArrayList<>();
        String q = query != null ? query.trim().toLowerCase() : "";
        for (PluginInfo p : plugins.values()) {
            if (CAT_INSTALLED.equals(category) && !p.installed) continue;
            if (CAT_MINE.equals(category) && !p.isMine) continue;
            if (CAT_COMMUNITY.equals(category) && p.isMine) continue;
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
            if (p.installed && p.enabled) count++;
        }
        return count;
    }

    public static synchronized void installAndEnable(String id) {
        loadPlugins();
        PluginInfo p = plugins.get(id);
        if (p == null) return;
        p.installed = true;
        p.enabled = true;
        saveStateToPrefs();
    }

    public static synchronized void setEnabled(String id, boolean enabled) {
        loadPlugins();
        PluginInfo p = plugins.get(id);
        if (p == null) return;
        p.enabled = enabled;
        saveStateToPrefs();
    }

    public static synchronized void uninstall(String id) {
        loadPlugins();
        PluginInfo p = plugins.get(id);
        if (p == null) return;
        p.installed = false;
        p.enabled = false;
        if (p.isMine) {
            plugins.remove(id);
        }
        saveStateToPrefs();
    }

    public static synchronized PluginInfo addCustomPlugin(String name, String pattern, String replacement, String description) {
        loadPlugins();
        String id = "user_" + System.currentTimeMillis();
        String desc = (description != null && !description.trim().isEmpty())
                ? description.trim()
                : ("Автозамена «" + pattern + "» → «" + replacement + "»");
        PluginInfo p = new PluginInfo(id, name, "Вы", "1.0.0", CAT_MINE, desc, "🧩", true, true, true);
        p.rulePattern = pattern;
        p.ruleReplacement = replacement;
        plugins.put(id, p);
        saveStateToPrefs();
        return p;
    }

    public static synchronized boolean importFromJson(String jsonStr) {
        return importFromAxnString(jsonStr, null) != null;
    }

    public static synchronized PluginInfo importFromAxnString(String rawContent, String fileName) {
        loadPlugins();
        if (rawContent == null || rawContent.trim().isEmpty()) return null;
        String trimmed = rawContent.trim();
        try {
            if (trimmed.startsWith("{")) {
                JSONObject obj = new JSONObject(trimmed);
                String name = obj.optString("name", fileName != null ? fileName.replace(".axn", "") : "Axion Plugin");
                String pattern = obj.optString("pattern", "");
                String replacement = obj.optString("replacement", "");
                if (pattern.isEmpty() && obj.has("rules")) {
                    JSONArray rules = obj.optJSONArray("rules");
                    if (rules != null && rules.length() > 0) {
                        JSONObject r0 = rules.optJSONObject(0);
                        if (r0 != null) {
                            pattern = r0.optString("pattern", "");
                            replacement = r0.optString("replacement", "");
                        }
                    }
                }
                String author = obj.optString("author", "Community");
                String version = obj.optString("version", "1.0.0");
                String desc = obj.optString("description", pattern.isEmpty() ? "Плагин (.axn)" : ("Плагин: " + pattern + " → " + replacement));
                String id = obj.optString("id", "axn_" + System.currentTimeMillis());
                PluginInfo p = new PluginInfo(id, name, author, version, CAT_MINE, desc, obj.optString("icon", "🧩"), true, true, true);
                p.rulePattern = pattern;
                p.ruleReplacement = replacement;
                p.rawCode = trimmed;
                plugins.put(id, p);
                saveStateToPrefs();
                return p;
            } else if (trimmed.startsWith("[")) {
                JSONArray arr = new JSONArray(trimmed);
                PluginInfo last = null;
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.optJSONObject(i);
                    if (obj != null) {
                        last = importFromAxnString(obj.toString(), fileName);
                    }
                }
                return last;
            } else {
                // Python-style .axn / .py metadata & simple rule parser (__name__, __author__, __version__, __description__, pattern/replacement)
                String name = extractPyVar(trimmed, "__name__", fileName != null ? fileName.replace(".axn", "").replace(".py", "") : "Python Plugin");
                String author = extractPyVar(trimmed, "__author__", "Community");
                String version = extractPyVar(trimmed, "__version__", "1.0.0");
                String desc = extractPyVar(trimmed, "__description__", "Python/Script плагин (.axn)");
                String id = extractPyVar(trimmed, "__id__", "py_" + Math.abs(name.hashCode()));
                String pattern = extractPyVar(trimmed, "__pattern__", "");
                String replacement = extractPyVar(trimmed, "__replacement__", "");
                PluginInfo p = new PluginInfo(id, name, author, version, CAT_MINE, desc, "🐍", true, true, true);
                p.rulePattern = pattern;
                p.ruleReplacement = replacement;
                p.rawCode = trimmed;
                plugins.put(id, p);
                saveStateToPrefs();
                return p;
            }
        } catch (Throwable e) {
            AxionLogger.e("PLUGINS", "importFromAxnString failed", e);
            return null;
        }
    }

    private static String extractPyVar(String src, String varName, String defVal) {
        try {
            java.util.regex.Matcher m = java.util.regex.Pattern
                    .compile("(?m)^\\s*" + java.util.regex.Pattern.quote(varName) + "\\s*=\\s*[\"']([^\"']+)[\"']")
                    .matcher(src);
            if (m.find()) {
                return m.group(1).trim();
            }
        } catch (Throwable ignored) {}
        return defVal;
    }

    public static PluginInfo importFromFile(java.io.File file) {
        if (file == null || !file.exists()) return null;
        try (java.io.FileInputStream fis = new java.io.FileInputStream(file)) {
            return importFromInputStream(fis, file.getName());
        } catch (Throwable e) {
            return null;
        }
    }

    public static PluginInfo importFromInputStream(java.io.InputStream is, String fileName) {
        if (is == null) return null;
        try {
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) != -1) {
                if (n <= 0 || n > 512 * 1024 - baos.size()) return null;
                baos.write(buf, 0, n);
            }
            return importFromAxnString(baos.toString("UTF-8"), fileName);
        } catch (Throwable e) {
            return null;
        }
    }

    public static java.io.File exportPluginToAxnFile(Context context, PluginInfo p) {
        if (context == null || p == null) return null;
        try {
            String content;
            if (p.rawCode != null && !p.rawCode.trim().isEmpty()) {
                content = p.rawCode;
            } else {
                JSONObject obj = new JSONObject();
                obj.put("id", p.id);
                obj.put("name", p.name);
                obj.put("author", p.author);
                obj.put("version", p.version);
                obj.put("description", p.description);
                obj.put("icon", p.icon);
                obj.put("pattern", p.rulePattern != null ? p.rulePattern : "");
                obj.put("replacement", p.ruleReplacement != null ? p.ruleReplacement : "");
                content = obj.toString(2);
            }
            String safeName = (p.id != null ? p.id : "plugin").replaceAll("[^a-zA-Z0-9_\\-]", "_");
            java.io.File outDir = new java.io.File(context.getCacheDir(), "axion_plugins");
            if (!outDir.exists()) outDir.mkdirs();
            java.io.File outFile = new java.io.File(outDir, safeName + ".axn");
            try (java.io.FileOutputStream fos = new java.io.FileOutputStream(outFile)) {
                fos.write(content.getBytes("UTF-8"));
            }
            return outFile;
        } catch (Throwable e) {
            return null;
        }
    }

    public static void fetchRemoteCatalogAsync(boolean forceRefresh, Runnable onUpdated) {
        if (remoteFetched && !forceRefresh) return;
        remoteFetched = true;
        Utilities.globalQueue.postRunnable(() -> {
            try {
                URL url = new URL("https://raw.githubusercontent.com/programzy/Axiongram-Android/master/plugins.json");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                int code = conn.getResponseCode();
                if (code == 200) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    br.close();
                    JSONArray arr = new JSONArray(sb.toString());
                    synchronized (AxionPluginManager.class) {
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.getJSONObject(i);
                            String id = o.getString("id");
                            PluginInfo existing = plugins.get(id);
                            if (existing == null) {
                                PluginInfo p = new PluginInfo(
                                        id,
                                        o.getString("name"),
                                        o.optString("author", "Community"),
                                        o.optString("version", "1.0.0"),
                                        CAT_COMMUNITY,
                                        o.optString("description", ""),
                                        o.optString("icon", "🧩"),
                                        false,
                                        false,
                                        false
                                );
                                p.rulePattern = o.optString("pattern", "");
                                p.ruleReplacement = o.optString("replacement", "");
                                plugins.put(id, p);
                            } else {
                                existing.name = o.optString("name", existing.name);
                                existing.description = o.optString("description", existing.description);
                                existing.version = o.optString("version", existing.version);
                                existing.rulePattern = o.optString("pattern", existing.rulePattern);
                                existing.ruleReplacement = o.optString("replacement", existing.ruleReplacement);
                            }
                        }
                    }
                    if (onUpdated != null) {
                        AndroidUtilities.runOnUIThread(onUpdated);
                    }
                } else {
                    AxionLogger.w("PLUGINS", "Catalog HTTP " + code);
                }
            } catch (Throwable e) {
                AxionLogger.e("PLUGINS", "Failed to fetch plugins.json", e);
            }
        });
    }

    /**
     * Processes outgoing text using AxionConfig base features AND active community/user plugins.
     */
    public static String processOutgoingMessage(String text) {
        if (text == null || text.isEmpty()) return text;
        AxionConfig.loadConfig();
        loadPlugins();
        String result = text;

        if (AxionConfig.quickCommands) {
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

        if (AxionConfig.fancyText) {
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

        if (AxionConfig.utmCleaner && (result.contains("http://") || result.contains("https://"))) {
            result = result.replaceAll("([?&])(utm_[^=&\\s]+|fbclid|gclid|igshid|si)=[^&\\s]*", "$1")
                    .replaceAll("\\?&+", "?")
                    .replaceAll("&{2,}", "&")
                    .replaceAll("[?&](\\s|$)", "$1");
        }

        synchronized (AxionPluginManager.class) {
            for (PluginInfo p : plugins.values()) {
                if (p.installed && p.enabled && p.rulePattern != null && !p.rulePattern.isEmpty() && p.ruleReplacement != null) {
                    result = result.replace(p.rulePattern, p.ruleReplacement);
                }
            }
        }

        return result;
    }
}
