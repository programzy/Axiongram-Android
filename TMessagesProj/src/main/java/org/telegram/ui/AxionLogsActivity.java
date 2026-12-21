package org.telegram.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.AxionLogger;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.ActionBarMenu;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.LayoutHelper;

public class AxionLogsActivity extends BaseFragment {

    private TextView logTextView;
    private boolean crashOnly = true;
    private int requestId;
    private String displayed = "";

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle("Логи и диагностика");

        ActionBarMenu menu = actionBar.createMenu();
        menu.addItem(1, R.drawable.msg_copy);
        menu.addItem(2, R.drawable.msg_delete);

        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else if (id == 1) {
                    copyLogs();
                } else if (id == 2) {
                    org.telegram.messenger.Utilities.globalQueue.postRunnable(AxionLogger::clearLogs);
                    refreshLogs();
                    BulletinFactory.of(AxionLogsActivity.this).createSimpleBulletin(R.raw.chats_infotip, "Логи очищены").show();
                }
            }
        });

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));

        LinearLayout buttonsBar = new LinearLayout(context);
        buttonsBar.setOrientation(LinearLayout.HORIZONTAL);
        buttonsBar.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(10), AndroidUtilities.dp(12), AndroidUtilities.dp(10));

        TextView copyBtn = new TextView(context);
        copyBtn.setText("Весь журнал");
        copyBtn.setContentDescription("Переключить последний сбой и весь журнал");
        copyBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        copyBtn.setTypeface(Typeface.DEFAULT_BOLD);
        copyBtn.setTextColor(0xFFFFFFFF);
        copyBtn.setGravity(Gravity.CENTER);
        copyBtn.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(10), AndroidUtilities.dp(14), AndroidUtilities.dp(10));
        copyBtn.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(8), Theme.getColor(Theme.key_featuredStickers_addButton)));
        copyBtn.setOnClickListener(v -> {
            crashOnly = !crashOnly;
            copyBtn.setText(crashOnly ? "Весь журнал" : "Последний сбой");
            refreshLogs();
        });
        buttonsBar.addView(copyBtn, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 6, 0));

        TextView refreshBtn = new TextView(context);
        refreshBtn.setText("Обновить");
        refreshBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        refreshBtn.setTypeface(Typeface.DEFAULT_BOLD);
        refreshBtn.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        refreshBtn.setGravity(Gravity.CENTER);
        refreshBtn.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(10), AndroidUtilities.dp(14), AndroidUtilities.dp(10));
        refreshBtn.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(8), Theme.getColor(Theme.key_windowBackgroundGray)));
        refreshBtn.setOnClickListener(v -> refreshLogs());
        buttonsBar.addView(refreshBtn, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 6, 0, 0, 0));

        root.addView(buttonsBar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        ScrollView scrollView = new ScrollView(context);
        logTextView = new TextView(context);
        logTextView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
        logTextView.setTypeface(Typeface.MONOSPACE);
        logTextView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        logTextView.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(8), AndroidUtilities.dp(12), AndroidUtilities.dp(24));
        logTextView.setTextIsSelectable(true);
        scrollView.addView(logTextView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        root.addView(scrollView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 0, 1f));

        refreshLogs();
        return fragmentView = root;
    }

    private void refreshLogs() {
        int request = ++requestId;
        boolean lastOnly = crashOnly;
        displayed = "";
        logTextView.setText("Загрузка…");
        org.telegram.messenger.Utilities.globalQueue.postRunnable(() -> {
            String text = lastOnly ? AxionLogger.getLastCrash() : AxionLogger.getFullLogs();
            AndroidUtilities.runOnUIThread(() -> {
                if (request != requestId || getParentActivity() == null || logTextView == null) return;
                displayed = text;
                logTextView.setText(text.isEmpty() ? "Сохранённых сбоев нет.\nСброс сеанса Telegram не является падением приложения." : text);
            });
        });
    }

    private void copyLogs() {
        if (displayed.isEmpty()) return;
        try {
            ClipboardManager cm = (ClipboardManager) ApplicationLoader.applicationContext.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("axion_logs", displayed));
                BulletinFactory.of(this).createCopyBulletin("Отчёт скопирован").show();
            }
        } catch (Throwable ignored) {}
    }
}
