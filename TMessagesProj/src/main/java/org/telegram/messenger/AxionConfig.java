package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.tgnet.TLRPC;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;

public class AxionConfig {
    public static boolean ghostMode = false;
    public static boolean hideTyping = false;
    public static boolean hideReadVoice = false;
    public static boolean offlineMode = false;
    public static boolean allowSaveRestricted = true;
    public static boolean preventTTL = true;
    public static boolean blockSponsored = true;
    public static boolean showPeerId = true;
    public static boolean smoothTyping = true;
    public static boolean antiDelete = true;
    public static boolean forwardNoQuote = false;
    public static boolean confirmCall = true;
    public static boolean localPremium = true;
    public static boolean showDeletedMark = true;
    public static boolean saveEditHistory = true;
    public static boolean localMessageEdit = true;

    public static boolean showSecondsInTime = false;
    public static boolean confirmSendSticker = false;
    public static boolean hidePhone = false;
    public static boolean showMessageDetails = true;
    public static boolean localDeleteMessage = true;
    public static boolean repeatMessage = true;

    // Base features (moved from Plugin Market + new Axion features)
    public static boolean quickCommands = true;
    public static boolean utmCleaner = false;
    public static boolean fancyText = false;
    public static boolean focusMode = false;
    public static boolean liveTranslate = true;
    public static boolean wordFilterEnabled = false;
    public static String filteredWords = "";
    public static boolean disableNextChannel = false;
    public static boolean iphoneBubbles = false;
    public static int bubbleRadius = 17;
    public static float animationSpeed = 1.0f;
    public static int customFontStyle = 0;
    public static int avatarRadiusDp = 21;
    public static boolean hideStories = false;
    public static boolean axionHeaderTitle = true;
    public static boolean chatSnow = false;
    public static int idColorIndex = 0;
    public static int particleEffect = 0;
    public static int avatarGlowStyle = 0;
    public static boolean privacyBlur = false;
    public static int bubbleAlpha = 100;
    public static boolean iosBlurMenu = true;
    public static boolean parallax3d = true;
    public static int voiceChangerMode = 0;
    public static boolean compactAvatars = true;
    public static int doubleTapAction = 0;
    public static boolean showCharCounter = false;
    public static boolean silentSendDefault = false;
    public static boolean axionBadgeEnabled = true;
    public static int axionBadgeStyle = 1;
    public static int particleDensity = 1;

    public static int statSent = 0;
    public static int statDeletedCaught = 0;
    public static int statEditsCaught = 0;
    public static int statAdsBlocked = 0;
    public static int statFilteredWords = 0;

    public static boolean customUsernameEnabled = false;
    public static String customUsername = "";
    public static String extraUsernames = "";
    public static int customApiId = 0;
    public static String customApiHash = "";

    private static volatile HashMap<String, String> remotePrefixes = new HashMap<>();
    public static final String VERSION = "3.0.0";
    public static volatile boolean pluginsPaused;
    public static void setPluginsPaused(boolean paused) {
        pluginsPaused = paused;
        save("pluginsPaused", paused);
    }

    private static volatile boolean configLoaded = false;
    private static boolean cacheLoaded = false;
    private static boolean prefixesLoaded = false;

    public static synchronized void loadConfig() {
        if (configLoaded) return;
        try {
            if (ApplicationLoader.applicationContext != null) {
                SharedPreferences preferences = ApplicationLoader.applicationContext.getSharedPreferences("axionconfig", Context.MODE_PRIVATE);
                ghostMode = preferences.getBoolean("ghostMode", false);
                hideTyping = preferences.getBoolean("hideTyping", false);
                hideReadVoice = preferences.getBoolean("hideReadVoice", false);
                offlineMode = preferences.getBoolean("offlineMode", false);
                allowSaveRestricted = preferences.getBoolean("allowSaveRestricted", true);
                preventTTL = preferences.getBoolean("preventTTL", true);
                blockSponsored = preferences.getBoolean("blockSponsored", true);
                showPeerId = preferences.getBoolean("showPeerId", true);
                smoothTyping = preferences.getBoolean("smoothTyping", true);
                antiDelete = preferences.getBoolean("antiDelete", true);
                forwardNoQuote = preferences.getBoolean("forwardNoQuote", false);
                confirmCall = preferences.getBoolean("confirmCall", true);
                localPremium = preferences.getBoolean("localPremium", true);
                showDeletedMark = preferences.getBoolean("showDeletedMark", true);
                saveEditHistory = preferences.getBoolean("saveEditHistory", true);
                localMessageEdit = preferences.getBoolean("localMessageEdit", true);

                showSecondsInTime = preferences.getBoolean("showSecondsInTime", false);
                confirmSendSticker = preferences.getBoolean("confirmSendSticker", false);
                hidePhone = preferences.getBoolean("hidePhone", false);
                showMessageDetails = preferences.getBoolean("showMessageDetails", true);
                localDeleteMessage = preferences.getBoolean("localDeleteMessage", true);
                repeatMessage = preferences.getBoolean("repeatMessage", true);

                quickCommands = preferences.getBoolean("quickCommands", true);
                utmCleaner = preferences.getBoolean("utmCleaner", false);
                fancyText = preferences.getBoolean("fancyText", false);
                focusMode = preferences.getBoolean("focusMode", false);
                liveTranslate = preferences.getBoolean("liveTranslate", true);
                wordFilterEnabled = preferences.getBoolean("wordFilterEnabled", false);
                filteredWords = preferences.getString("filteredWords", "");
                disableNextChannel = preferences.getBoolean("disableNextChannel", false);
                iphoneBubbles = preferences.getBoolean("iphoneBubbles", false);
                bubbleRadius = Math.min(18, Math.max(4, preferences.getInt("bubbleRadius", 16)));
                animationSpeed = preferences.getFloat("animationSpeed", 1.0f);
                customFontStyle = preferences.getInt("customFontStyle", 0);
                avatarRadiusDp = preferences.getInt("avatarRadiusDp", 21);
                hideStories = preferences.getBoolean("hideStories", false);
                axionHeaderTitle = preferences.getBoolean("axionHeaderTitle", true);
                chatSnow = preferences.getBoolean("chatSnow", false);
                idColorIndex = preferences.getInt("idColorIndex", 0);
                particleEffect = preferences.getInt("particleEffect", chatSnow ? 1 : 0);
                avatarGlowStyle = preferences.getInt("avatarGlowStyle", 0);
                privacyBlur = preferences.getBoolean("privacyBlur", false);
                bubbleAlpha = preferences.getInt("bubbleAlpha", 100);
                iosBlurMenu = preferences.getBoolean("iosBlurMenu", true);
                parallax3d = preferences.getBoolean("parallax3d", true);
                voiceChangerMode = preferences.getInt("voiceChangerMode", 0);
                compactAvatars = preferences.getBoolean("compactAvatars", true);
                doubleTapAction = preferences.getInt("doubleTapAction", 0);
                if (doubleTapAction < 0 || doubleTapAction > 4) doubleTapAction = 0;
                pluginsPaused = preferences.getBoolean("pluginsPaused", false);
                showCharCounter = preferences.getBoolean("showCharCounter", false);
                silentSendDefault = preferences.getBoolean("silentSendDefault", false);
                axionBadgeEnabled = preferences.getBoolean("axionBadgeEnabled", true);
                axionBadgeStyle = preferences.getInt("axionBadgeStyle", 1);
                particleDensity = preferences.getInt("particleDensity", 1);
                SharedPreferences stats = ApplicationLoader.applicationContext.getSharedPreferences("axion_stats", Context.MODE_PRIVATE);
                statSent = stats.getInt("sent", 0);
                statDeletedCaught = stats.getInt("deleted", 0);
                statEditsCaught = stats.getInt("edits", 0);
                statAdsBlocked = stats.getInt("ads", 0);
                statFilteredWords = stats.getInt("filtered", 0);
                SharedConfig.bubbleRadius = bubbleRadius;

                customUsernameEnabled = preferences.getBoolean("customUsernameEnabled", false);
                customUsername = preferences.getString("customUsername", "");
                extraUsernames = preferences.getString("extraUsernames", "");
                customApiId = preferences.getInt("customApiId", 0);
                customApiHash = preferences.getString("customApiHash", "");
                if (customApiId > 0 && customApiHash != null && !customApiHash.trim().isEmpty()) {
                    BuildVars.APP_ID = customApiId;
                    BuildVars.APP_HASH = customApiHash.trim();
                }
                configLoaded = true;
                loadCache();
                AxionPluginManager.loadPlugins();
            }
        } catch (Exception ignored) {}
    }

    public static void setGhostMode(boolean value) { ghostMode = value; save("ghostMode", value); }
    public static void setHideTyping(boolean value) { hideTyping = value; save("hideTyping", value); }
    public static void setHideReadVoice(boolean value) { hideReadVoice = value; save("hideReadVoice", value); }
    public static void setOfflineMode(boolean value) { offlineMode = value; save("offlineMode", value); }
    public static void setAllowSaveRestricted(boolean value) { allowSaveRestricted = value; save("allowSaveRestricted", value); }
    public static void setPreventTTL(boolean value) { preventTTL = value; save("preventTTL", value); }
    public static void setBlockSponsored(boolean value) { blockSponsored = value; save("blockSponsored", value); }
    public static void setShowPeerId(boolean value) { showPeerId = value; save("showPeerId", value); }
    public static void setSmoothTyping(boolean value) { smoothTyping = value; save("smoothTyping", value); }
    public static void setAntiDelete(boolean value) { antiDelete = value; save("antiDelete", value); }
    public static void setForwardNoQuote(boolean value) { forwardNoQuote = value; save("forwardNoQuote", value); }
    public static void setConfirmCall(boolean value) { confirmCall = value; save("confirmCall", value); }
    public static void setLocalPremium(boolean value) { localPremium = value; save("localPremium", value); }
    public static void setShowDeletedMark(boolean value) { showDeletedMark = value; save("showDeletedMark", value); }
    public static void setSaveEditHistory(boolean value) { saveEditHistory = value; save("saveEditHistory", value); }
    public static void setLocalMessageEdit(boolean value) { localMessageEdit = value; save("localMessageEdit", value); }

    public static void setShowSecondsInTime(boolean value) { showSecondsInTime = value; save("showSecondsInTime", value); }
    public static void setConfirmSendSticker(boolean value) { confirmSendSticker = value; save("confirmSendSticker", value); }
    public static void setHidePhone(boolean value) { hidePhone = value; save("hidePhone", value); }
    public static void setShowMessageDetails(boolean value) { showMessageDetails = value; save("showMessageDetails", value); }
    public static void setLocalDeleteMessage(boolean value) { localDeleteMessage = value; save("localDeleteMessage", value); }
    public static void setRepeatMessage(boolean value) { repeatMessage = value; save("repeatMessage", value); }

    public static void setQuickCommands(boolean value) { quickCommands = value; save("quickCommands", value); }
    public static void setUtmCleaner(boolean value) { utmCleaner = value; save("utmCleaner", value); }
    public static void setFancyText(boolean value) { fancyText = value; save("fancyText", value); }
    public static void setFocusMode(boolean value) { focusMode = value; save("focusMode", value); }
    public static void setLiveTranslate(boolean value) { liveTranslate = value; save("liveTranslate", value); }
    public static void setWordFilterEnabled(boolean value) { wordFilterEnabled = value; save("wordFilterEnabled", value); }
    public static void setFilteredWords(String value) { filteredWords = value != null ? value : ""; save("filteredWords", filteredWords); }
    public static void setDisableNextChannel(boolean value) { disableNextChannel = value; save("disableNextChannel", value); }
    public static void setIphoneBubbles(boolean value) {
        iphoneBubbles = value;
        save("iphoneBubbles", value);
        setCustomBubbleRadius(value ? 20 : 17);
    }
    public static void setCustomBubbleRadius(int r) {
        bubbleRadius = Math.min(18, Math.max(4, r));
        iphoneBubbles = (bubbleRadius >= 18);
        SharedConfig.bubbleRadius = bubbleRadius;
        try {
            if (ApplicationLoader.applicationContext != null) {
                ApplicationLoader.applicationContext.getSharedPreferences("axionconfig", Context.MODE_PRIVATE)
                        .edit().putInt("bubbleRadius", bubbleRadius).putBoolean("iphoneBubbles", iphoneBubbles).apply();
            }
        } catch (Exception ignored) {}
    }
    public static void setAnimationSpeed(float speed) {
        animationSpeed = speed;
        try {
            if (ApplicationLoader.applicationContext != null) {
                ApplicationLoader.applicationContext.getSharedPreferences("axionconfig", Context.MODE_PRIVATE)
                        .edit().putFloat("animationSpeed", speed).apply();
            }
        } catch (Exception ignored) {}
    }
    public static long scaleAnimDuration(long ms) {
        if (animationSpeed <= 1.05f) return ms;
        return Math.max(40L, Math.round(ms / animationSpeed));
    }
    public static void setCustomFontStyle(int style) {
        customFontStyle = style;
        try {
            if (ApplicationLoader.applicationContext != null) {
                ApplicationLoader.applicationContext.getSharedPreferences("axionconfig", Context.MODE_PRIVATE)
                        .edit().putInt("customFontStyle", style).apply();
            }
        } catch (Exception ignored) {}
    }
    public static void setAvatarRadiusDp(int dpVal) {
        avatarRadiusDp = dpVal;
        try {
            if (ApplicationLoader.applicationContext != null) {
                ApplicationLoader.applicationContext.getSharedPreferences("axionconfig", Context.MODE_PRIVATE)
                        .edit().putInt("avatarRadiusDp", dpVal).apply();
            }
        } catch (Exception ignored) {}
    }
    public static void setHideStories(boolean value) { hideStories = value; save("hideStories", value); }
    public static void setAxionHeaderTitle(boolean value) { axionHeaderTitle = value; save("axionHeaderTitle", value); }
    public static void setChatSnow(boolean value) {
        chatSnow = value;
        save("chatSnow", value);
        setParticleEffect(value ? 1 : 0);
    }
    public static void setParticleEffect(int type) {
        particleEffect = Math.max(0, Math.min(6, type));
        chatSnow = (particleEffect == 1);
        try {
            if (ApplicationLoader.applicationContext != null) {
                ApplicationLoader.applicationContext.getSharedPreferences("axionconfig", Context.MODE_PRIVATE)
                        .edit().putInt("particleEffect", particleEffect).putBoolean("chatSnow", chatSnow).apply();
            }
        } catch (Exception ignored) {}
    }
    public static String getParticleEffectName() {
        switch (particleEffect) {
            case 1: return "Снег";
            case 2: return "Неоновые искры";
            case 3: return "Дождь";
            case 4: return "Сакура";
            case 5: return "Падающие звёзды";
            case 6: return "Светлячки";
            default: return "Выкл";
        }
    }
    public static void setAvatarGlowStyle(int style) {
        avatarGlowStyle = Math.max(0, Math.min(7, style));
        try {
            if (ApplicationLoader.applicationContext != null) {
                ApplicationLoader.applicationContext.getSharedPreferences("axionconfig", Context.MODE_PRIVATE)
                        .edit().putInt("avatarGlowStyle", avatarGlowStyle).apply();
            }
        } catch (Exception ignored) {}
    }
    public static String getAvatarGlowName() {
        switch (avatarGlowStyle) {
            case 1: return "Неон циан";
            case 2: return "Фиолетовый неон";
            case 3: return "Золотой VIP";
            case 4: return "❄️ Снежная шапка";
            case 5: return "🎄 Еловый венок";
            case 6: return "🎅 Колпак Санты";
            case 7: return "🍬 Леденец Candy";
            default: return "Выкл";
        }
    }
    public static void setIosBlurMenu(boolean value) { iosBlurMenu = value; save("iosBlurMenu", value); }
    public static void setParallax3d(boolean value) { parallax3d = value; save("parallax3d", value); }
    public static void setVoiceChangerMode(int mode) {
        voiceChangerMode = Math.max(0, Math.min(5, mode));
        try {
            if (ApplicationLoader.applicationContext != null) {
                ApplicationLoader.applicationContext.getSharedPreferences("axionconfig", Context.MODE_PRIVATE)
                        .edit().putInt("voiceChangerMode", voiceChangerMode).apply();
            }
        } catch (Exception ignored) {}
    }
    public static void setCompactAvatars(boolean value) { compactAvatars = value; save("compactAvatars", value); }
    public static void setShowCharCounter(boolean value) { showCharCounter = value; save("showCharCounter", value); }
    public static void setSilentSendDefault(boolean value) { silentSendDefault = value; save("silentSendDefault", value); }
    public static void setAxionBadgeEnabled(boolean value) { axionBadgeEnabled = value; save("axionBadgeEnabled", value); }
    public static void setAxionBadgeStyle(int style) {
        axionBadgeStyle = Math.max(0, Math.min(7, style));
        axionBadgeEnabled = (axionBadgeStyle > 0);
        try {
            if (ApplicationLoader.applicationContext != null) {
                ApplicationLoader.applicationContext.getSharedPreferences("axionconfig", Context.MODE_PRIVATE)
                        .edit().putInt("axionBadgeStyle", axionBadgeStyle).putBoolean("axionBadgeEnabled", axionBadgeEnabled).apply();
            }
        } catch (Exception ignored) {}
    }
    public static String getAxionBadgeName() {
        switch (axionBadgeStyle) {
            case 1: return "Классик Циан";
            case 2: return "Неон Фиолет";
            case 3: return "Золотой VIP";
            case 4: return "Изумруд";
            case 5: return "Сакура";
            case 6: return "Ледяной";
            case 7: return "Рубин";
            default: return "Скрыт";
        }
    }
    public static void setParticleDensity(int d) {
        particleDensity = Math.max(0, Math.min(2, d));
        try {
            if (ApplicationLoader.applicationContext != null) {
                ApplicationLoader.applicationContext.getSharedPreferences("axionconfig", Context.MODE_PRIVATE)
                        .edit().putInt("particleDensity", particleDensity).apply();
            }
        } catch (Exception ignored) {}
    }
    public static String getParticleDensityName() {
        switch (particleDensity) {
            case 0: return "Лёгкая";
            case 2: return "Густая";
            default: return "Средняя";
        }
    }
    public static void setDoubleTapAction(int action) {
        doubleTapAction = Math.max(0, Math.min(4, action));
        try {
            if (ApplicationLoader.applicationContext != null) {
                ApplicationLoader.applicationContext.getSharedPreferences("axionconfig", Context.MODE_PRIVATE)
                        .edit().putInt("doubleTapAction", doubleTapAction).apply();
            }
        } catch (Exception ignored) {}
    }
    public static String getDoubleTapActionName() {
        switch (doubleTapAction) {
            case 1: return "Ответить";
            case 2: return "Копировать текст";
            case 3: return "Перевести (Axion)";
            case 4: return "В заметки";
            default: return "Реакция (Стандарт)";
        }
    }
    public static String getVoiceChangerName() {
        switch (voiceChangerMode) {
            case 1: return "🤖 Робот";
            case 2: return "🎸 Глубокий бас";
            case 3: return "🐿 Бурундук";
            case 4: return "📻 Рация";
            case 5: return "🌊 Эхо";
            default: return "Выкл";
        }
    }
    public static int getAvatarGlowColor() {
        switch (avatarGlowStyle) {
            case 1: return 0xFF00D2FF;
            case 2: return 0xFFA855F7;
            case 3: return 0xFFFFB703;
            case 4: return 0xFF10B981;
            default: return 0;
        }
    }
    public static void setPrivacyBlur(boolean value) { privacyBlur = value; save("privacyBlur", value); }
    public static void setBubbleAlpha(int alpha) {
        bubbleAlpha = Math.max(45, Math.min(100, alpha));
        try {
            if (ApplicationLoader.applicationContext != null) {
                ApplicationLoader.applicationContext.getSharedPreferences("axionconfig", Context.MODE_PRIVATE)
                        .edit().putInt("bubbleAlpha", bubbleAlpha).apply();
            }
        } catch (Exception ignored) {}
    }
    public static String getBubbleAlphaName() {
        if (bubbleAlpha <= 58) return "Сильный Glass (55%)";
        if (bubbleAlpha <= 75) return "Glass (70%)";
        if (bubbleAlpha <= 90) return "Лёгкий (85%)";
        return "Обычный (100%)";
    }
    public static void setIdColorIndex(int idx) {
        idColorIndex = Math.max(0, Math.min(4, idx));
        try {
            if (ApplicationLoader.applicationContext != null) {
                ApplicationLoader.applicationContext.getSharedPreferences("axionconfig", Context.MODE_PRIVATE)
                        .edit().putInt("idColorIndex", idColorIndex).apply();
            }
        } catch (Exception ignored) {}
    }
    public static int getIdColorInt() {
        switch (idColorIndex) {
            case 1: return 0xFF5CA0D3;
            case 2: return 0xFF6BC279;
            case 3: return 0xFFA78BFA;
            case 4: return 0xFF00D2FF;
            default: return 0xFF8E9AA0;
        }
    }
    public static String getIdColorName() {
        switch (idColorIndex) {
            case 1: return "Спокойный синий";
            case 2: return "Мятный зелёный";
            case 3: return "Нежный фиолетовый";
            case 4: return "Яркий циан";
            default: return "Мягкий серый";
        }
    }

    public static void incStat(String key) {
        try {
            if ("sent".equals(key)) statSent++;
            else if ("deleted".equals(key)) statDeletedCaught++;
            else if ("edits".equals(key)) statEditsCaught++;
            else if ("ads".equals(key)) statAdsBlocked++;
            else if ("filtered".equals(key)) statFilteredWords++;
            if (ApplicationLoader.applicationContext != null) {
                ApplicationLoader.applicationContext.getSharedPreferences("axion_stats", Context.MODE_PRIVATE)
                        .edit()
                        .putInt("sent", statSent)
                        .putInt("deleted", statDeletedCaught)
                        .putInt("edits", statEditsCaught)
                        .putInt("ads", statAdsBlocked)
                        .putInt("filtered", statFilteredWords)
                        .apply();
            }
        } catch (Throwable ignored) {}
    }

    public static void resetStats() {
        statSent = 0;
        statDeletedCaught = 0;
        statEditsCaught = 0;
        statAdsBlocked = 0;
        statFilteredWords = 0;
        try {
            if (ApplicationLoader.applicationContext != null) {
                ApplicationLoader.applicationContext.getSharedPreferences("axion_stats", Context.MODE_PRIVATE)
                        .edit().clear().apply();
            }
        } catch (Throwable ignored) {}
    }

    public static synchronized ArrayList<String> getActivityFeed() {
        loadCache();
        ArrayList<String> feed = new ArrayList<>();
        for (int i = editHistoryOrder.size() - 1; i >= 0; i--) {
            String key = editHistoryOrder.get(i);
            ArrayList<MessageEditRecord> list = editHistoryMap.get(key);
            if (list != null && !list.isEmpty()) {
                MessageEditRecord last = list.get(list.size() - 1);
                feed.add("Редакция [" + key + "]: " + last.text);
            }
        }
        for (int i = deletedMessageOrder.size() - 1; i >= 0; i--) {
            feed.add("Удалено сообщение [" + deletedMessageOrder.get(i) + "]");
        }
        return feed;
    }

    public static synchronized void clearActivityFeed() {
        editHistoryMap.clear();
        editHistoryOrder.clear();
        deletedMessageKeys.clear();
        deletedMessageOrder.clear();
        saveCacheAsync();
    }

    public static class MessageEditRecord {
        public final String text;
        public final int date;
        public MessageEditRecord(String text, int date) {
            this.text = text;
            this.date = date;
        }
    }

    private static final HashMap<String, ArrayList<MessageEditRecord>> editHistoryMap = new HashMap<>();
    private static final LinkedList<String> editHistoryOrder = new LinkedList<>();
    private static final HashMap<String, MessageEditRecord> lastKnownTextMap = new HashMap<>();
    private static final LinkedList<String> lastKnownOrder = new LinkedList<>();
    private static final HashSet<String> deletedMessageKeys = new HashSet<>();
    private static final LinkedList<String> deletedMessageOrder = new LinkedList<>();

    private static String makeKey(long dialogId, long messageId) {
        return dialogId + "_" + messageId;
    }

    public static synchronized void trackMessageText(long dialogId, long messageId, String text, int date) {
        if (!saveEditHistory || text == null || text.isEmpty() || messageId == 0) return;
        String key = makeKey(dialogId, messageId);
        if (!lastKnownTextMap.containsKey(key)) {
            lastKnownOrder.add(key);
            if (lastKnownOrder.size() > 1200) {
                String oldest = lastKnownOrder.removeFirst();
                lastKnownTextMap.remove(oldest);
            }
        }
        lastKnownTextMap.put(key, new MessageEditRecord(text, date));
    }

    public static synchronized void onMessageEdited(long dialogId, long messageId, String newText, int newDate) {
        if (!saveEditHistory || messageId == 0) return;
        String key = makeKey(dialogId, messageId);
        MessageEditRecord prev = lastKnownTextMap.get(key);
        if (prev == null && dialogId != 0) {
            prev = lastKnownTextMap.get(makeKey(0, messageId));
        }
        if (prev != null && prev.text != null && !prev.text.equals(newText)) {
            addEditHistory(dialogId, messageId, prev.text, prev.date);
        }
        if (newText != null) {
            lastKnownTextMap.put(key, new MessageEditRecord(newText, newDate));
        }
    }

    private static synchronized void loadCache() {
        if (cacheLoaded || ApplicationLoader.applicationContext == null) return;
        cacheLoaded = true;
        try {
            SharedPreferences prefs = ApplicationLoader.applicationContext.getSharedPreferences("axion_cache", Context.MODE_PRIVATE);
            String delJson = prefs.getString("deleted_keys", null);
            if (delJson != null) {
                JSONArray arr = new JSONArray(delJson);
                for (int i = 0; i < arr.length(); i++) {
                    String k = arr.getString(i);
                    deletedMessageKeys.add(k);
                    deletedMessageOrder.add(k);
                }
            }
            String editJson = prefs.getString("edit_history", null);
            if (editJson != null) {
                JSONObject obj = new JSONObject(editJson);
                java.util.Iterator<String> keys = obj.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    JSONArray arr = obj.getJSONArray(k);
                    ArrayList<MessageEditRecord> list = new ArrayList<>();
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject rec = arr.getJSONObject(i);
                        list.add(new MessageEditRecord(rec.optString("t", ""), rec.optInt("d", 0)));
                    }
                    if (!list.isEmpty()) {
                        editHistoryMap.put(k, list);
                        editHistoryOrder.add(k);
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    private static synchronized void saveCacheAsync() {
        if (ApplicationLoader.applicationContext == null) return;
        final JSONArray delArr = new JSONArray();
        for (String k : deletedMessageOrder) {
            delArr.put(k);
        }
        final JSONObject editObj = new JSONObject();
        try {
            for (String k : editHistoryOrder) {
                ArrayList<MessageEditRecord> list = editHistoryMap.get(k);
                if (list != null && !list.isEmpty()) {
                    JSONArray arr = new JSONArray();
                    for (MessageEditRecord r : list) {
                        JSONObject rec = new JSONObject();
                        rec.put("t", r.text);
                        rec.put("d", r.date);
                        arr.put(rec);
                    }
                    editObj.put(k, arr);
                }
            }
        } catch (Throwable ignored) {}
        Utilities.globalQueue.postRunnable(() -> {
            try {
                SharedPreferences prefs = ApplicationLoader.applicationContext.getSharedPreferences("axion_cache", Context.MODE_PRIVATE);
                prefs.edit()
                    .putString("deleted_keys", delArr.toString())
                    .putString("edit_history", editObj.toString())
                    .apply();
            } catch (Throwable ignored) {}
        });
    }

    public static synchronized void addEditHistory(long messageId, String text, int date) {
        addEditHistory(0, messageId, text, date);
    }

    public static synchronized void addEditHistory(long dialogId, long messageId, String text, int date) {
        if (!saveEditHistory || text == null) return;
        loadCache();
        String key = makeKey(dialogId, messageId);
        ArrayList<MessageEditRecord> list = editHistoryMap.get(key);
        if (list == null) {
            list = new ArrayList<>();
            editHistoryMap.put(key, list);
            editHistoryOrder.add(key);
            if (editHistoryOrder.size() > 200) {
                String oldest = editHistoryOrder.removeFirst();
                editHistoryMap.remove(oldest);
            }
        }
        if (!list.isEmpty() && text.equals(list.get(list.size() - 1).text)) {
            return;
        }
        if (list.size() >= 10) {
            list.remove(0);
        }
        list.add(new MessageEditRecord(text, date));
        incStat("edits");
        saveCacheAsync();
    }

    public static synchronized ArrayList<MessageEditRecord> getEditHistory(long messageId) {
        return getEditHistory(0, messageId);
    }

    public static synchronized ArrayList<MessageEditRecord> getEditHistory(long dialogId, long messageId) {
        loadCache();
        ArrayList<MessageEditRecord> list = editHistoryMap.get(makeKey(dialogId, messageId));
        if (list == null && dialogId != 0) {
            list = editHistoryMap.get(makeKey(0, messageId));
        }
        return list;
    }

    public static synchronized boolean hasEditHistory(long messageId) {
        return hasEditHistory(0, messageId);
    }

    public static synchronized boolean hasEditHistory(long dialogId, long messageId) {
        ArrayList<MessageEditRecord> list = getEditHistory(dialogId, messageId);
        return list != null && !list.isEmpty();
    }

    public static synchronized void markMessageDeleted(long messageId) {
        markMessageDeleted(0, messageId);
    }

    public static synchronized void markMessageDeleted(long dialogId, long messageId) {
        loadCache();
        String key = makeKey(dialogId, messageId);
        if (deletedMessageKeys.add(key)) {
            deletedMessageOrder.add(key);
            if (deletedMessageOrder.size() > 500) {
                String oldest = deletedMessageOrder.removeFirst();
                deletedMessageKeys.remove(oldest);
            }
            incStat("deleted");
            saveCacheAsync();
        }
    }

    public static synchronized boolean isMessageDeleted(long messageId) {
        return isMessageDeleted(0, messageId);
    }

    public static synchronized boolean isMessageDeleted(long dialogId, long messageId) {
        loadCache();
        if (deletedMessageKeys.contains(makeKey(dialogId, messageId))) {
            return true;
        }
        if (dialogId > 0 || (dialogId < 0 && dialogId > -1000000000000L)) {
            return deletedMessageKeys.contains(makeKey(0, messageId));
        }
        return false;
    }

    public static String applyWordFilter(String text) {
        if (!wordFilterEnabled || text == null || text.isEmpty() || filteredWords == null || filteredWords.trim().isEmpty()) {
            return text;
        }
        String res = text;
        String[] words = filteredWords.split("[,\\n]+");
        for (String w : words) {
            String clean = w.trim();
            if (!clean.isEmpty()) {
                res = res.replaceAll("(?iu)" + java.util.regex.Pattern.quote(clean), "[скрыто]");
            }
        }
        if (!res.equals(text)) {
            incStat("filtered");
        }
        return res;
    }

    // Secret Notes & Message Pinboard storage
    public static synchronized ArrayList<String> getNotes() {
        ArrayList<String> list = new ArrayList<>();
        try {
            if (ApplicationLoader.applicationContext == null) return list;
            SharedPreferences prefs = ApplicationLoader.applicationContext.getSharedPreferences("axion_notes", Context.MODE_PRIVATE);
            String json = prefs.getString("notes_list", "[]");
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                list.add(arr.getString(i));
            }
        } catch (Throwable ignored) {}
        return list;
    }

    public static synchronized void addNote(String note) {
        if (note == null || note.trim().isEmpty()) return;
        ArrayList<String> list = getNotes();
        list.add(0, note.trim());
        saveNotes(list);
    }

    public static synchronized void deleteNote(int index) {
        ArrayList<String> list = getNotes();
        if (index >= 0 && index < list.size()) {
            list.remove(index);
            saveNotes(list);
        }
    }

    private static synchronized void saveNotes(ArrayList<String> list) {
        try {
            if (ApplicationLoader.applicationContext == null) return;
            JSONArray arr = new JSONArray();
            for (String s : list) arr.put(s);
            ApplicationLoader.applicationContext.getSharedPreferences("axion_notes", Context.MODE_PRIVATE)
                    .edit().putString("notes_list", arr.toString()).apply();
        } catch (Throwable ignored) {}
    }

    public static void setCustomUsernameEnabled(boolean value) { customUsernameEnabled = value; save("customUsernameEnabled", value); }
    public static void setCustomUsername(String value) { customUsername = value; save("customUsername", value); }
    public static void setExtraUsernames(String value) { extraUsernames = value; save("extraUsernames", value); }
    // Apply the pair at next startup, before creating any account connections.
    public static void saveApiSettings(int id, String hash) {
        ApplicationLoader.applicationContext.getSharedPreferences("axionconfig", Context.MODE_PRIVATE)
                .edit().putInt("customApiId", id).putString("customApiHash", hash).apply();
        customApiId = id;
        customApiHash = hash;
    }

    public static void applyVisualUsernames(TLRPC.User user, long clientUserId) {
        loadConfig();
        if (user == null || user.id != clientUserId || !customUsernameEnabled) {
            return;
        }
        String customPrimary = customUsername != null ? customUsername.trim().replace("@", "") : "";
        if (!customPrimary.isEmpty()) {
            user.username = customPrimary;
        }
        ArrayList<TLRPC.TL_username> list = new ArrayList<>();
        if (user.username != null && !user.username.isEmpty()) {
            TLRPC.TL_username primary = new TLRPC.TL_username();
            primary.username = user.username;
            primary.active = true;
            primary.editable = customPrimary.isEmpty();
            list.add(primary);
        }
        if (extraUsernames != null && !extraUsernames.trim().isEmpty()) {
            String[] parts = extraUsernames.split("[, ]+");
            for (String p : parts) {
                p = p.trim().replace("@", "");
                if (!p.isEmpty() && (user.username == null || !p.equalsIgnoreCase(user.username))) {
                    TLRPC.TL_username nft = new TLRPC.TL_username();
                    nft.username = p;
                    nft.active = true;
                    nft.editable = false;
                    list.add(nft);
                }
            }
        }
        user.usernames = list;
    }

    public static String getUserPrefix(TLRPC.User user) {
        if (user == null) return null;
        loadPrefixesAsync();

        String idStr = String.valueOf(user.id);
        if (remotePrefixes.containsKey(idStr)) return remotePrefixes.get(idStr);

        if (user.username != null) {
            String u = user.username.toLowerCase();
            if (remotePrefixes.containsKey(u)) return remotePrefixes.get(u);
        }

        if (user.usernames != null) {
            for (int i = 0; i < user.usernames.size(); ++i) {
                TLRPC.TL_username un = user.usernames.get(i);
                if (un != null && un.username != null) {
                    String u = un.username.toLowerCase();
                    if (remotePrefixes.containsKey(u)) return remotePrefixes.get(u);
                }
            }
        }


        return null;
    }

    public static void loadPrefixesAsync() {
        if (prefixesLoaded) return;
        prefixesLoaded = true;
        Utilities.globalQueue.postRunnable(() -> {
            try {
                URL url = new URL("https://raw.githubusercontent.com/programzy/Axiongram-Android/master/prefixes.json");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                if (conn.getResponseCode() == 200) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    br.close();
                    JSONObject json = new JSONObject(sb.toString());
                    HashMap<String, String> map = new HashMap<>();
                    java.util.Iterator<String> keys = json.keys();
                    while (keys.hasNext()) {
                        String key = keys.next().toLowerCase();
                        JSONObject obj = json.getJSONObject(key);
                        if (obj.has("prefix")) {
                            map.put(key, obj.getString("prefix"));
                        }
                    }
                    remotePrefixes = map;
                }
            } catch (Throwable ignored) {}
        });
    }

    public static boolean shouldFilterRequest(Object obj) {
        if (obj == null) return false;
        loadConfig();
        String className = obj.getClass().getSimpleName();
        if (ghostMode) {
            if (className.equals("TL_messages_readHistory") ||
                className.equals("TL_channels_readHistory") ||
                className.equals("TL_messages_readDiscussion") ||
                className.equals("TL_messages_readEncryptedHistory")) {
                return true;
            }
        }
        if (hideReadVoice) {
            if (className.equals("TL_messages_readMessageContents") ||
                className.equals("TL_channels_readMessageContents")) {
                return true;
            }
        }
        if (hideTyping) {
            if (className.equals("TL_messages_setTyping") ||
                className.equals("TL_messages_setEncryptedTyping")) {
                return true;
            }
        }
        if (blockSponsored) {
            if (className.contains("Sponsored") || className.contains("sponsored")) {
                return true;
            }
        }
        return false;
    }

    private static void save(String key, boolean value) {
        try {
            if (ApplicationLoader.applicationContext != null) {
                SharedPreferences preferences = ApplicationLoader.applicationContext.getSharedPreferences("axionconfig", Context.MODE_PRIVATE);
                preferences.edit().putBoolean(key, value).apply();
            }
        } catch (Exception ignored) {}
    }

    private static void save(String key, String value) {
        try {
            if (ApplicationLoader.applicationContext != null) {
                SharedPreferences preferences = ApplicationLoader.applicationContext.getSharedPreferences("axionconfig", Context.MODE_PRIVATE);
                preferences.edit().putString(key, value).apply();
            }
        } catch (Exception ignored) {}
    }
}
