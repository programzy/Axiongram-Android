package org.telegram.ui;

import android.content.Context;
import android.view.View;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.AxionConfig;
import org.telegram.messenger.AxionPluginManager;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.EditTextBoldCursor;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import java.util.ArrayList;

public class AxionSettingsActivity extends UniversalFragment {

    private static final int ID_PLUGIN_MARKET = 100;
    private static final int ID_LOGS_DIAGNOSTICS = 101;
    private static final int ID_CUSTOM_API = 102;
    private static final int ID_NOTES = 103;
    private static final int ID_DIGITAL_ID = 104;
    private static final int ID_QUICK_COMMANDS = 24;
    private static final int ID_UTM_CLEANER = 25;
    private static final int ID_FANCY_TEXT = 26;
    private static final int ID_LIVE_TRANSLATE = 27;
    private static final int ID_FOCUS_MODE = 28;
    private static final int ID_WORD_FILTER = 29;
    private static final int ID_ACTIVITY_CENTER = 105;
    private static final int ID_STATS = 106;
    private static final int ID_VISUALS = 109;
    private static final int ID_ABOUT_MOD = 110;
    private static final int ID_VOICE_CHANGER = 111;
    private static final int ID_SILENT_SEND = 112;
    private static final int ID_MARK_ALL_READ = 113;
    private static final int ID_DISABLE_NEXT_CHANNEL = 30;
    private static final int ID_IPHONE_BUBBLES = 31;
    private static final int ID_HIDE_STORIES = 32;
    private static final int ID_AXION_HEADER = 33;
    private static final int ID_GHOST_MODE = 1;
    private static final int ID_HIDE_TYPING = 2;
    private static final int ID_HIDE_READ_VOICE = 3;
    private static final int ID_OFFLINE_MODE = 4;
    private static final int ID_ALLOW_SAVE_RESTRICTED = 5;
    private static final int ID_PREVENT_TTL = 6;
    private static final int ID_BLOCK_SPONSORED = 7;
    private static final int ID_SHOW_PEER_ID = 8;
    private static final int ID_SMOOTH_TYPING = 9;
    private static final int ID_ANTI_DELETE = 10;
    private static final int ID_FORWARD_NO_QUOTE = 11;
    private static final int ID_CONFIRM_CALL = 12;
    private static final int ID_CUSTOM_USERNAME = 13;
    private static final int ID_LOCAL_PREMIUM = 14;
    private static final int ID_SHOW_DELETED_MARK = 15;
    private static final int ID_SAVE_EDIT_HISTORY = 16;
    private static final int ID_LOCAL_MESSAGE_EDIT = 17;
    private static final int ID_SHOW_SECONDS = 18;
    private static final int ID_CONFIRM_STICKER = 19;
    private static final int ID_HIDE_PHONE = 20;
    private static final int ID_MESSAGE_DETAILS = 21;
    private static final int ID_LOCAL_DELETE = 22;
    private static final int ID_REPEAT_MESSAGE = 23;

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
        return "Настройки AxionGram";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        AxionConfig.loadConfig();

        items.add(UItem.asHeader("Разделы Axion"));
        items.add(UItem.asButton(ID_PLUGIN_MARKET, R.drawable.msg_add, "Маркет плагинов", AxionPluginManager.getInstalledCount() + " актив."));
        items.add(UItem.asButton(ID_ACTIVITY_CENTER, R.drawable.msg_log, "Центр активности", String.valueOf(AxionConfig.getActivityFeed().size())));
        items.add(UItem.asButton(ID_STATS, R.drawable.msg_info, "Статистика клиента", String.valueOf(AxionConfig.statSent + AxionConfig.statEditsCaught + AxionConfig.statDeletedCaught)));
        items.add(UItem.asButton(ID_NOTES, R.drawable.msg_pin, "Секретные заметки и Pinboard", String.valueOf(AxionConfig.getNotes().size())));
        items.add(UItem.asButton(ID_VISUALS, R.drawable.settings_chat, "Внешний вид и визуал", AxionConfig.bubbleRadius + "dp"));
        items.add(UItem.asButton(ID_DIGITAL_ID, R.drawable.settings_account, "Профиль Axion", "Открыть"));
        items.add(UItem.asButton(ID_VOICE_CHANGER, R.drawable.settings_sounds, "Голосовой модулятор", AxionConfig.getVoiceChangerName()));
        items.add(UItem.asButton(ID_MARK_ALL_READ, R.drawable.msg_markunread, "Прочитать все чаты", "В 1 тап"));
        items.add(UItem.asButton(ID_ABOUT_MOD, R.drawable.msg_info, "О моде AxionGram", "v2.2.0"));
        items.add(UItem.asButton(ID_LOGS_DIAGNOSTICS, R.drawable.msg_info, "Логи и диагностика", "Ошибки и краши"));
        String apiVal = (AxionConfig.customApiId > 0 && AxionConfig.customApiHash != null && !AxionConfig.customApiHash.isEmpty())
                ? String.valueOf(AxionConfig.customApiId) : "Стандарт (21724)";
        items.add(UItem.asButton(ID_CUSTOM_API, R.drawable.settings_privacy, "Свои API_ID и API_HASH", apiVal));
        items.add(UItem.asShadow("Если Telegram отключает сессию (401 AUTH_KEY_UNREGISTERED), укажите свои API_ID и API_HASH с my.telegram.org — тогда вылетов сессии больше никогда не будет."));

        items.add(UItem.asHeader("Умные инструменты и текст"));
        items.add(UItem.asCheck(ID_QUICK_COMMANDS, "Быстрые слэш-команды (/shrug, /time)")
                .setChecked(AxionConfig.quickCommands));
        items.add(UItem.asShadow("Заменяет /shrug, /lenny, /tableflip, /unflip, /time, /fire, /check, /cross при отправке сообщений."));

        items.add(UItem.asCheck(ID_UTM_CLEANER, "Очистка ссылок от трекеров (UTM)")
                .setChecked(AxionConfig.utmCleaner));
        items.add(UItem.asShadow("Автоматически удаляет utm_*, fbclid, gclid, igshid, si из отправляемых ссылок."));

        items.add(UItem.asCheck(ID_LIVE_TRANSLATE, "Live Translate (перевод в меню сообщения)")
                .setChecked(AxionConfig.liveTranslate));
        items.add(UItem.asShadow("Добавляет пункт «Перевести (Axion)» в меню любого сообщения."));

        items.add(UItem.asButton(ID_WORD_FILTER, "🛡️ Антиспойлер / Фильтр слов", AxionConfig.wordFilterEnabled ? "Вкл" : "Выкл"));
        items.add(UItem.asShadow("Скрывает указанные слова или спойлеры в чатах, заменяя их на [скрыто]."));

        items.add(UItem.asHeader("Приватность и статус"));
        items.add(UItem.asCheck(ID_GHOST_MODE, "Режим призрака")
                .setChecked(AxionConfig.ghostMode));
        items.add(UItem.asShadow("Не отправляет на сервер запросы о прочтении сообщений. Вы можете читать любые личные чаты и каналы, оставаясь незамеченным."));

        items.add(UItem.asCheck(ID_HIDE_TYPING, "Скрывать статус набора текста")
                .setChecked(AxionConfig.hideTyping));
        items.add(UItem.asShadow("Блокирует отправку статуса «печатает...» собеседнику при вводе текста в любых чатах."));

        items.add(UItem.asCheck(ID_HIDE_READ_VOICE, "Скрывать прослушивание ГС и видео")
                .setChecked(AxionConfig.hideReadVoice));
        items.add(UItem.asShadow("Голосовые сообщения и видеокружочки не помечаются прослушанными для собеседника."));

        items.add(UItem.asCheck(ID_OFFLINE_MODE, "Режим невидимки (офлайн статус)")
                .setChecked(AxionConfig.offlineMode));
        items.add(UItem.asShadow("Устанавливает статус «был в сети недавно», скрывая вашу онлайн-активность."));

        items.add(UItem.asCheck(ID_HIDE_PHONE, "Режим стримера (скрывать номер телефона)")
                .setChecked(AxionConfig.hidePhone));
        items.add(UItem.asShadow("Маскирует ваш номер телефона в настройках и профиле для безопасных скриншотов и трансляций."));

        items.add(UItem.asHeader("Чаты и сообщения"));
        items.add(UItem.asCheck(ID_ANTI_DELETE, "Защита от удаления сообщений")
                .setChecked(AxionConfig.antiDelete));
        items.add(UItem.asShadow("Удаленные собеседником сообщения остаются в вашей переписке."));

        items.add(UItem.asCheck(ID_SHOW_DELETED_MARK, "Метка на удаленных сообщениях (🗑️)")
                .setChecked(AxionConfig.showDeletedMark));
        items.add(UItem.asShadow("Отображает значок корзины рядом со временем удаленных собеседником сообщений."));

        items.add(UItem.asCheck(ID_SAVE_EDIT_HISTORY, "История изменений сообщений")
                .setChecked(AxionConfig.saveEditHistory));
        items.add(UItem.asShadow("Сохраняет редакции сообщений и позволяет просматривать историю изменений в меню сообщения."));

        items.add(UItem.asCheck(ID_LOCAL_MESSAGE_EDIT, "Локальное редактирование любых сообщений")
                .setChecked(AxionConfig.localMessageEdit));
        items.add(UItem.asShadow("Добавляет пункт «Изменить (локально)» в контекстное меню для визуального изменения текста."));

        items.add(UItem.asCheck(ID_MESSAGE_DETAILS, "Инспектор сообщений (Подробности)")
                .setChecked(AxionConfig.showMessageDetails));
        items.add(UItem.asShadow("Добавляет пункт «Подробности» в меню сообщения для просмотра ID, точного времени и флагов."));

        items.add(UItem.asCheck(ID_REPEAT_MESSAGE, "Кнопка «Повторить» в меню сообщения")
                .setChecked(AxionConfig.repeatMessage));
        items.add(UItem.asShadow("Позволяет быстро продублировать текст выбранного сообщения в чат."));

        items.add(UItem.asCheck(ID_LOCAL_DELETE, "Кнопка «Скрыть локально» в меню сообщения")
                .setChecked(AxionConfig.localDeleteMessage));
        items.add(UItem.asShadow("Удаляет сообщение только с вашего экрана без отправки запроса на сервер."));

        items.add(UItem.asCheck(ID_SHOW_SECONDS, "Секунды во времени сообщений (HH:mm:ss)")
                .setChecked(AxionConfig.showSecondsInTime));
        items.add(UItem.asShadow("Отображает точное время отправки сообщений с точностью до секунды."));

        items.add(UItem.asCheck(ID_FORWARD_NO_QUOTE, "Пересылка без авторства (Clean Forward)")
                .setChecked(AxionConfig.forwardNoQuote));
        items.add(UItem.asShadow("Пересылает любые сообщения без плашки «Переслано от...»."));

        items.add(UItem.asCheck(ID_CONFIRM_STICKER, "Подтверждение отправки стикеров и GIF")
                .setChecked(AxionConfig.confirmSendSticker));
        items.add(UItem.asShadow("Защищает от случайного нажатия на стикер или GIF в панели выбора."));

        items.add(UItem.asCheck(ID_CONFIRM_CALL, "Подтверждение перед звонком")
                .setChecked(AxionConfig.confirmCall));
        items.add(UItem.asShadow("Показывает диалог подтверждения перед началом голосового или видеозвонка."));

        items.add(UItem.asCheck(ID_SILENT_SEND, "Тихая отправка сообщений по умолчанию")
                .setChecked(AxionConfig.silentSendDefault));
        items.add(UItem.asShadow("Отправляет все сообщения без звука уведомления у собеседника."));

        items.add(UItem.asCheck(ID_DISABLE_NEXT_CHANNEL, "Отключить переход на следующий канал")
                .setChecked(AxionConfig.disableNextChannel));
        items.add(UItem.asShadow("Убирает переключение на следующий канал при прокрутке в самом низу ленты."));

        items.add(UItem.asHeader("Защита контента и интерфейс"));
        items.add(UItem.asCheck(ID_ALLOW_SAVE_RESTRICTED, "Разрешить скриншоты и сохранение")
                .setChecked(AxionConfig.allowSaveRestricted));
        items.add(UItem.asShadow("Снимает системный запрет на создание скриншотов (FLAG_SECURE) в секретных чатах и позволяет сохранять медиа из защищенных каналов."));

        items.add(UItem.asCheck(ID_PREVENT_TTL, "Запрет самоуничтожения медиа (TTL)")
                .setChecked(AxionConfig.preventTTL));
        items.add(UItem.asShadow("Медиа с таймером самоуничтожения не удаляются после истечения времени и доступны для повторного просмотра."));

        items.add(UItem.asCheck(ID_BLOCK_SPONSORED, "Блокировка рекламы")
                .setChecked(AxionConfig.blockSponsored));
        items.add(UItem.asShadow("Скрывает спонсорские рекламные посты в публичных Telegram-каналах."));

        items.add(UItem.asCheck(ID_SHOW_PEER_ID, "Отображать ID пользователя / чата")
                .setChecked(AxionConfig.showPeerId));
        items.add(UItem.asShadow("Показывает точный Telegram ID в профилях пользователей и чатов. Долгое зажатие копирует ID."));

        items.add(UItem.asHeader("Telegram Premium"));
        items.add(UItem.asCheck(ID_LOCAL_PREMIUM, "Локальный Telegram Premium")
                .setChecked(AxionConfig.localPremium));
        items.add(UItem.asShadow("Активирует премиум-статус клиента: звезда в профиле, кастомные эмодзи и реакции, расшифровка голосовых (Speech-to-Text), удвоенные лимиты чатов и папок, эксклюзивные иконки приложения."));

        items.add(UItem.asHeader("Кастомизация профиля"));

        String unVal = AxionConfig.customUsernameEnabled ?
            (AxionConfig.customUsername.isEmpty() ? "Вкл" : ("@" + AxionConfig.customUsername)) : "Выкл";
        String unDesc = AxionConfig.customUsernameEnabled ? 
            ("Активно: @" + (AxionConfig.customUsername.isEmpty() ? "не задан" : AxionConfig.customUsername) + 
            (AxionConfig.extraUsernames.isEmpty() ? "" : (" + Fragment NFT: " + AxionConfig.extraUsernames))) : 
            "Нажмите для настройки визуального никнейма и коллекционных Fragment NFT юзернеймов.";
        items.add(UItem.asButton(ID_CUSTOM_USERNAME, "Визуальные и Fragment NFT юзернеймы", unVal));
        items.add(UItem.asShadow(unDesc));
    }

    public static void showAboutModDialog(org.telegram.ui.ActionBar.BaseFragment fragment) {
        if (fragment == null || fragment.getParentActivity() == null) return;
        Context context = fragment.getParentActivity();
        new AlertDialog.Builder(context, fragment.getResourceProvider())
                .setTitle("AxionGram v2.0.0")
                .setMessage(
                        "Кастомный Android-клиент Telegram с акцентом на визуал, плагины, приватность и удобство:\n\n" +
                        "• Маркет плагинов с импортом/экспортом .axn прямо из чатов и проводника\n" +
                        "• Голосовой модулятор (Voice Changer), 3D-параллакс в чатах\n" +
                        "• Новогодние и неоновые рамки аватарок, шапки над полем ввода, iOS-выделение, Glass-пузыри и темы Axion\n" +
                        "• Режим призрака и стримера, анти-удаление и история изменений\n\n" +
                        "База Telegram: 13.2.2 (arm64-v8a)\nНаш канал: @axion_gram"
                )
                .setPositiveButton("Наш Telegram-канал", (d, w) -> {
                    org.telegram.messenger.browser.Browser.openUrl(context, "https://t.me/axion_gram");
                })
                .setNeutralButton("GitHub Releases", (d, w) -> {
                    org.telegram.messenger.browser.Browser.openUrl(context, "https://github.com/programzy/Axiongram-Android/releases");
                })
                .setNegativeButton("Закрыть", null)
                .show();
    }

    private void markAllDialogsRead() {
        try {
            org.telegram.messenger.MessagesController mc = getMessagesController();
            if (mc == null) return;
            java.util.ArrayList<org.telegram.tgnet.TLRPC.Dialog> dialogs = mc.getAllDialogs();
            int count = 0;
            for (int i = 0; i < dialogs.size(); i++) {
                org.telegram.tgnet.TLRPC.Dialog d = dialogs.get(i);
                if (d != null && d.unread_count > 0) {
                    mc.markDialogAsRead(d.id, d.top_message, d.top_message, d.last_message_date, false, 0, 0, true, 0);
                    count++;
                }
            }
            BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, "Отмечено прочитанными: " + count).show();
        } catch (Throwable e) {
            BulletinFactory.of(this).createErrorBulletin("Ошибка при чтении чатов").show();
        }
    }

    private void showVoiceChangerPicker() {
        Context context = getParentActivity();
        if (context == null) return;
        final String[] labels = new String[] { "Выкл (Обычный голос)", "🤖 Робот", "🎸 Глубокий бас", "🐿 Бурундук", "📻 Рация", "🌊 Эхо" };
        new AlertDialog.Builder(context, getResourceProvider())
                .setTitle("Голосовой модулятор")
                .setItems(labels, (d, which) -> {
                    AxionConfig.setVoiceChangerMode(which);
                    if (listView != null && listView.adapter != null) listView.adapter.update(true);
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, "Голос: " + AxionConfig.getVoiceChangerName()).show();
                })
                .show();
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_PLUGIN_MARKET) {
            presentFragment(new AxionPluginMarketActivity());
            return;
        } else if (item.id == ID_LOGS_DIAGNOSTICS) {
            presentFragment(new AxionLogsActivity());
            return;
        } else if (item.id == ID_CUSTOM_API) {
            showCustomApiDialog();
            return;
        } else if (item.id == ID_NOTES) {
            presentFragment(new AxionNotesActivity());
            return;
        } else if (item.id == ID_DIGITAL_ID) {
            presentFragment(new AxionDigitalIdActivity());
            return;
        } else if (item.id == ID_ACTIVITY_CENTER) {
            presentFragment(new AxionActivityCenterActivity());
            return;
        } else if (item.id == ID_STATS) {
            presentFragment(new AxionStatsActivity());
            return;
        } else if (item.id == ID_VISUALS) {
            presentFragment(new AxionVisualsActivity());
            return;
        } else if (item.id == ID_ABOUT_MOD) {
            presentFragment(new AxionAboutActivity());
            return;
        } else if (item.id == ID_VOICE_CHANGER) {
            showVoiceChangerPicker();
            return;
        } else if (item.id == ID_MARK_ALL_READ) {
            markAllDialogsRead();
            return;
        } else if (item.id == ID_SILENT_SEND) {
            AxionConfig.setSilentSendDefault(!AxionConfig.silentSendDefault);
        } else if (item.id == ID_IPHONE_BUBBLES) {
            AxionConfig.setIphoneBubbles(!AxionConfig.iphoneBubbles);
        } else if (item.id == ID_HIDE_STORIES) {
            AxionConfig.setHideStories(!AxionConfig.hideStories);
        } else if (item.id == ID_AXION_HEADER) {
            AxionConfig.setAxionHeaderTitle(!AxionConfig.axionHeaderTitle);
        } else if (item.id == ID_DISABLE_NEXT_CHANNEL) {
            AxionConfig.setDisableNextChannel(!AxionConfig.disableNextChannel);
        } else if (item.id == ID_QUICK_COMMANDS) {
            AxionConfig.setQuickCommands(!AxionConfig.quickCommands);
        } else if (item.id == ID_UTM_CLEANER) {
            AxionConfig.setUtmCleaner(!AxionConfig.utmCleaner);
        } else if (item.id == ID_FANCY_TEXT) {
            AxionConfig.setFancyText(!AxionConfig.fancyText);
        } else if (item.id == ID_LIVE_TRANSLATE) {
            AxionConfig.setLiveTranslate(!AxionConfig.liveTranslate);
        } else if (item.id == ID_FOCUS_MODE) {
            AxionConfig.setFocusMode(!AxionConfig.focusMode);
        } else if (item.id == ID_WORD_FILTER) {
            showWordFilterDialog();
            return;
        } else if (item.id == ID_GHOST_MODE) {
            AxionConfig.setGhostMode(!AxionConfig.ghostMode);
        } else if (item.id == ID_HIDE_TYPING) {
            AxionConfig.setHideTyping(!AxionConfig.hideTyping);
        } else if (item.id == ID_HIDE_READ_VOICE) {
            AxionConfig.setHideReadVoice(!AxionConfig.hideReadVoice);
        } else if (item.id == ID_OFFLINE_MODE) {
            AxionConfig.setOfflineMode(!AxionConfig.offlineMode);
        } else if (item.id == ID_HIDE_PHONE) {
            AxionConfig.setHidePhone(!AxionConfig.hidePhone);
        } else if (item.id == ID_ALLOW_SAVE_RESTRICTED) {
            AxionConfig.setAllowSaveRestricted(!AxionConfig.allowSaveRestricted);
        } else if (item.id == ID_PREVENT_TTL) {
            AxionConfig.setPreventTTL(!AxionConfig.preventTTL);
        } else if (item.id == ID_BLOCK_SPONSORED) {
            AxionConfig.setBlockSponsored(!AxionConfig.blockSponsored);
        } else if (item.id == ID_SHOW_PEER_ID) {
            AxionConfig.setShowPeerId(!AxionConfig.showPeerId);
        } else if (item.id == ID_SMOOTH_TYPING) {
            AxionConfig.setSmoothTyping(!AxionConfig.smoothTyping);
        } else if (item.id == ID_ANTI_DELETE) {
            AxionConfig.setAntiDelete(!AxionConfig.antiDelete);
        } else if (item.id == ID_FORWARD_NO_QUOTE) {
            AxionConfig.setForwardNoQuote(!AxionConfig.forwardNoQuote);
        } else if (item.id == ID_CONFIRM_STICKER) {
            AxionConfig.setConfirmSendSticker(!AxionConfig.confirmSendSticker);
        } else if (item.id == ID_CONFIRM_CALL) {
            AxionConfig.setConfirmCall(!AxionConfig.confirmCall);
        } else if (item.id == ID_LOCAL_PREMIUM) {
            AxionConfig.setLocalPremium(!AxionConfig.localPremium);
            getNotificationCenter().postNotificationName(org.telegram.messenger.NotificationCenter.currentUserPremiumStatusChanged);
            org.telegram.messenger.NotificationCenter.getGlobalInstance().postNotificationName(org.telegram.messenger.NotificationCenter.premiumStatusChangedGlobal);
        } else if (item.id == ID_SHOW_DELETED_MARK) {
            AxionConfig.setShowDeletedMark(!AxionConfig.showDeletedMark);
        } else if (item.id == ID_SAVE_EDIT_HISTORY) {
            AxionConfig.setSaveEditHistory(!AxionConfig.saveEditHistory);
        } else if (item.id == ID_LOCAL_MESSAGE_EDIT) {
            AxionConfig.setLocalMessageEdit(!AxionConfig.localMessageEdit);
        } else if (item.id == ID_SHOW_SECONDS) {
            AxionConfig.setShowSecondsInTime(!AxionConfig.showSecondsInTime);
        } else if (item.id == ID_MESSAGE_DETAILS) {
            AxionConfig.setShowMessageDetails(!AxionConfig.showMessageDetails);
        } else if (item.id == ID_LOCAL_DELETE) {
            AxionConfig.setLocalDeleteMessage(!AxionConfig.localDeleteMessage);
        } else if (item.id == ID_REPEAT_MESSAGE) {
            AxionConfig.setRepeatMessage(!AxionConfig.repeatMessage);
        } else if (item.id == ID_CUSTOM_USERNAME) {
            showVisualUsernamesDialog();
            return;
        }
        if (listView != null && listView.adapter != null) listView.adapter.update(true);
    }

    private void showWordFilterDialog() {
        Context context = getContext();
        if (context == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(context, getResourceProvider());
        builder.setTitle("🛡️ Антиспойлер / Фильтр слов");

        android.widget.LinearLayout layout = new android.widget.LinearLayout(context);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(12), AndroidUtilities.dp(24), AndroidUtilities.dp(8));

        android.widget.TextView info = new android.widget.TextView(context);
        info.setText("Укажите слова через запятую, которые нужно скрывать в сообщениях (заменяются на [скрыто]):");
        info.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText4, getResourceProvider()));
        info.setTextSize(13);
        layout.addView(info);

        final EditTextBoldCursor wordsInput = new EditTextBoldCursor(context);
        wordsInput.setHint("Например: спойлер, финал, казино");
        wordsInput.setText(AxionConfig.filteredWords);
        wordsInput.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
        wordsInput.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint, getResourceProvider()));
        wordsInput.setLineColors(Theme.getColor(Theme.key_windowBackgroundWhiteInputField, getResourceProvider()), Theme.getColor(Theme.key_windowBackgroundWhiteInputFieldActivated, getResourceProvider()), Theme.getColor(Theme.key_text_RedBold, getResourceProvider()));
        wordsInput.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, 16);
        layout.addView(wordsInput, org.telegram.ui.Components.LayoutHelper.createLinear(org.telegram.ui.Components.LayoutHelper.MATCH_PARENT, org.telegram.ui.Components.LayoutHelper.WRAP_CONTENT, 0, 10, 0, 4));

        builder.setView(layout);
        builder.setPositiveButton("Включить и сохранить", (dialog, which) -> {
            String w = wordsInput.getText().toString().trim();
            AxionConfig.setFilteredWords(w);
            AxionConfig.setWordFilterEnabled(!w.isEmpty());
            if (listView != null && listView.adapter != null) listView.adapter.update(true);
        });
        builder.setNeutralButton("Отключить", (dialog, which) -> {
            AxionConfig.setWordFilterEnabled(false);
            if (listView != null && listView.adapter != null) listView.adapter.update(true);
        });
        builder.setNegativeButton("Отмена", null);
        showDialog(builder.create());
    }

    private void showCustomApiDialog() {
        Context context = getContext();
        if (context == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(context, getResourceProvider());
        builder.setTitle("🔑 Свои API_ID и API_HASH");

        android.widget.LinearLayout layout = new android.widget.LinearLayout(context);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(12), AndroidUtilities.dp(24), AndroidUtilities.dp(8));

        android.widget.TextView info = new android.widget.TextView(context);
        info.setText("Получите личные ключи на my.telegram.org/apps. Это полностью отключает серверную проверку официального клиента (401 AUTH_KEY_UNREGISTERED). После сохранения перезапустите приложение.");
        info.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText4, getResourceProvider()));
        info.setTextSize(13);
        layout.addView(info);

        final EditTextBoldCursor idInput = new EditTextBoldCursor(context);
        idInput.setHint("API_ID (например: 12345678)");
        idInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        idInput.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
        idInput.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint, getResourceProvider()));
        idInput.setLineColors(Theme.getColor(Theme.key_windowBackgroundWhiteInputField, getResourceProvider()), Theme.getColor(Theme.key_windowBackgroundWhiteInputFieldActivated, getResourceProvider()), Theme.getColor(Theme.key_text_RedBold, getResourceProvider()));
        idInput.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, 16);
        if (AxionConfig.customApiId > 0) {
            idInput.setText(String.valueOf(AxionConfig.customApiId));
        }
        layout.addView(idInput, org.telegram.ui.Components.LayoutHelper.createLinear(org.telegram.ui.Components.LayoutHelper.MATCH_PARENT, org.telegram.ui.Components.LayoutHelper.WRAP_CONTENT, 0, 10, 0, 6));

        final EditTextBoldCursor hashInput = new EditTextBoldCursor(context);
        hashInput.setHint("API_HASH (32 символа)");
        hashInput.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
        hashInput.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint, getResourceProvider()));
        hashInput.setLineColors(Theme.getColor(Theme.key_windowBackgroundWhiteInputField, getResourceProvider()), Theme.getColor(Theme.key_windowBackgroundWhiteInputFieldActivated, getResourceProvider()), Theme.getColor(Theme.key_text_RedBold, getResourceProvider()));
        hashInput.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, 16);
        if (AxionConfig.customApiHash != null) {
            hashInput.setText(AxionConfig.customApiHash);
        }
        layout.addView(hashInput, org.telegram.ui.Components.LayoutHelper.createLinear(org.telegram.ui.Components.LayoutHelper.MATCH_PARENT, org.telegram.ui.Components.LayoutHelper.WRAP_CONTENT, 0, 4, 0, 4));

        builder.setView(layout);
        builder.setPositiveButton("Сохранить", (dialog, which) -> {
            String idStr = idInput.getText().toString().trim();
            String hashStr = hashInput.getText().toString().trim();
            int parsedId = 0;
            try {
                parsedId = Integer.parseInt(idStr);
            } catch (Exception ignored) {}
            if (parsedId <= 0 || hashStr.length() < 16) {
                android.widget.Toast.makeText(context, "Введите корректные API_ID и API_HASH", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }
            AxionConfig.setCustomApiId(parsedId);
            AxionConfig.setCustomApiHash(hashStr);
            org.telegram.messenger.BuildVars.APP_ID = parsedId;
            org.telegram.messenger.BuildVars.APP_HASH = hashStr;
            android.widget.Toast.makeText(context, "Сохранено! Перезапустите AxionGram и войдите заново.", android.widget.Toast.LENGTH_LONG).show();
            if (listView != null && listView.adapter != null) listView.adapter.update(true);
        });
        builder.setNeutralButton("Сбросить", (dialog, which) -> {
            AxionConfig.setCustomApiId(0);
            AxionConfig.setCustomApiHash("");
            android.widget.Toast.makeText(context, "Сброшено. Перезапустите приложение.", android.widget.Toast.LENGTH_SHORT).show();
            if (listView != null && listView.adapter != null) listView.adapter.update(true);
        });
        builder.setNegativeButton("Отмена", null);
        showDialog(builder.create());
    }

    private void showVisualUsernamesDialog() {
        Context context = getContext();
        if (context == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(context, getResourceProvider());
        builder.setTitle("Визуальные юзернеймы");

        android.widget.LinearLayout layout = new android.widget.LinearLayout(context);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(10), AndroidUtilities.dp(24), AndroidUtilities.dp(8));

        android.widget.TextView info = new android.widget.TextView(context);
        info.setText("Задайте основной юзернейм и коллекционные Fragment NFT для отображения в профиле.");
        info.setTextColor(Theme.getColor(Theme.key_dialogTextGray3, getResourceProvider()));
        info.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, 14);
        layout.addView(info, org.telegram.ui.Components.LayoutHelper.createLinear(org.telegram.ui.Components.LayoutHelper.MATCH_PARENT, org.telegram.ui.Components.LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        final EditTextBoldCursor primaryInput = new EditTextBoldCursor(context);
        primaryInput.setHint("Основной юзернейм (например: durov)");
        primaryInput.setText(AxionConfig.customUsername);
        primaryInput.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
        primaryInput.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint, getResourceProvider()));
        primaryInput.setLineColors(Theme.getColor(Theme.key_windowBackgroundWhiteInputField, getResourceProvider()), Theme.getColor(Theme.key_windowBackgroundWhiteInputFieldActivated, getResourceProvider()), Theme.getColor(Theme.key_text_RedBold, getResourceProvider()));
        primaryInput.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, 16);
        layout.addView(primaryInput, org.telegram.ui.Components.LayoutHelper.createLinear(org.telegram.ui.Components.LayoutHelper.MATCH_PARENT, org.telegram.ui.Components.LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        final EditTextBoldCursor extraInput = new EditTextBoldCursor(context);
        extraInput.setHint("Fragment NFT (через запятую: nft, ton)");
        extraInput.setText(AxionConfig.extraUsernames);
        extraInput.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
        extraInput.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint, getResourceProvider()));
        extraInput.setLineColors(Theme.getColor(Theme.key_windowBackgroundWhiteInputField, getResourceProvider()), Theme.getColor(Theme.key_windowBackgroundWhiteInputFieldActivated, getResourceProvider()), Theme.getColor(Theme.key_text_RedBold, getResourceProvider()));
        extraInput.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, 16);
        layout.addView(extraInput, org.telegram.ui.Components.LayoutHelper.createLinear(org.telegram.ui.Components.LayoutHelper.MATCH_PARENT, org.telegram.ui.Components.LayoutHelper.WRAP_CONTENT));

        builder.setView(layout);
        builder.setPositiveButton("Применить", (dialog, which) -> {
            String primary = primaryInput.getText().toString().trim().replace("@", "");
            String extra = extraInput.getText().toString().trim();
            AxionConfig.setCustomUsername(primary);
            AxionConfig.setExtraUsernames(extra);
            AxionConfig.setCustomUsernameEnabled(!primary.isEmpty() || !extra.isEmpty());
            android.widget.Toast.makeText(context, "Визуальные юзернеймы сохранены!", android.widget.Toast.LENGTH_SHORT).show();
            if (listView != null && listView.adapter != null) listView.adapter.update(true);
        });
        builder.setNeutralButton("Отключить", (dialog, which) -> {
            AxionConfig.setCustomUsername("");
            AxionConfig.setExtraUsernames("");
            AxionConfig.setCustomUsernameEnabled(false);
            android.widget.Toast.makeText(context, "Визуальные юзернеймы отключены", android.widget.Toast.LENGTH_SHORT).show();
            if (listView != null && listView.adapter != null) listView.adapter.update(true);
        });
        builder.setNegativeButton("Отмена", null);
        showDialog(builder.create());
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
