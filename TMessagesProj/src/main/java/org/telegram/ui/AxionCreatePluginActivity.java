package org.telegram.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.AxionPluginManager;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.EditTextBoldCursor;
import org.telegram.ui.Components.LayoutHelper;

public class AxionCreatePluginActivity extends BaseFragment {

    private String selectedIcon = "🧩";
    private static final String[] ICONS = new String[] { "🧩", "⚡", "👋", "🔥", "✨", "🛡️", "💬", "🎯" };
    private final Runnable onCreated;

    public AxionCreatePluginActivity(Runnable onCreated) {
        this.onCreated = onCreated;
    }

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle("Новый плагин");
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) finishFragment();
            }
        });

        ScrollView scroll = new ScrollView(context);
        scroll.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(16), AndroidUtilities.dp(16), AndroidUtilities.dp(24));

        // Preview card
        LinearLayout previewCard = new LinearLayout(context);
        previewCard.setOrientation(LinearLayout.VERTICAL);
        previewCard.setPadding(AndroidUtilities.dp(18), AndroidUtilities.dp(16), AndroidUtilities.dp(18), AndroidUtilities.dp(16));
        previewCard.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(16), Theme.getColor(Theme.key_windowBackgroundWhite)));

        final TextView previewTitle = new TextView(context);
        previewTitle.setText(selectedIcon + " Предпросмотр плагина");
        previewTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 17);
        previewTitle.setTypeface(Typeface.DEFAULT_BOLD);
        previewTitle.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        previewCard.addView(previewTitle);

        final TextView previewSub = new TextView(context);
        previewSub.setText("Триггер в чате будет автоматически заменён на ваш текст.");
        previewSub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        previewSub.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
        previewSub.setPadding(0, AndroidUtilities.dp(4), 0, 0);
        previewCard.addView(previewSub);

        root.addView(previewCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));

        // Icon picker row
        LinearLayout iconRow = new LinearLayout(context);
        iconRow.setOrientation(LinearLayout.HORIZONTAL);
        iconRow.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(10), AndroidUtilities.dp(8), AndroidUtilities.dp(10));
        iconRow.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(14), Theme.getColor(Theme.key_windowBackgroundWhite)));
        for (final String ic : ICONS) {
            TextView tv = new TextView(context);
            tv.setText(ic);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20);
            tv.setGravity(Gravity.CENTER);
            tv.setOnClickListener(v -> {
                selectedIcon = ic;
                previewTitle.setText(selectedIcon + " Предпросмотр плагина");
            });
            iconRow.addView(tv, LayoutHelper.createLinear(0, AndroidUtilities.dp(36), 1f));
        }
        root.addView(iconRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));

        // Form card
        LinearLayout formCard = new LinearLayout(context);
        formCard.setOrientation(LinearLayout.VERTICAL);
        formCard.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(14), AndroidUtilities.dp(16), AndroidUtilities.dp(16));
        formCard.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(16), Theme.getColor(Theme.key_windowBackgroundWhite)));

        final EditTextBoldCursor nameInput = makeField(context, "Название плагина (например: Моя подпись)");
        final EditTextBoldCursor patternInput = makeField(context, "Триггер / команда (например: /sig)");
        final EditTextBoldCursor replaceInput = makeField(context, "Текст замены (например: С уважением, Axion)");
        final EditTextBoldCursor descInput = makeField(context, "Краткое описание (необязательно)");

        formCard.addView(nameInput, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));
        formCard.addView(patternInput, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));
        formCard.addView(replaceInput, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));
        formCard.addView(descInput, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        root.addView(formCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 16));

        TextView createBtn = new TextView(context);
        createBtn.setText("Создать и активировать");
        createBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        createBtn.setTypeface(Typeface.DEFAULT_BOLD);
        createBtn.setTextColor(0xFFFFFFFF);
        createBtn.setGravity(Gravity.CENTER);
        createBtn.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(14), AndroidUtilities.dp(16), AndroidUtilities.dp(14));
        createBtn.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(12), Theme.getColor(Theme.key_featuredStickers_addButton)));
        createBtn.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            String pattern = patternInput.getText().toString();
            String replacement = replaceInput.getText().toString();
            String desc = descInput.getText().toString().trim();
            if (name.isEmpty() || pattern.isEmpty()) {
                BulletinFactory.of(AxionCreatePluginActivity.this).createErrorBulletin("Укажите название и триггер").show();
                return;
            }
            AxionPluginManager.PluginInfo created = AxionPluginManager.addCustomPlugin(name, pattern, replacement, desc, selectedIcon);
            if (created == null) {
                BulletinFactory.of(this).createErrorBulletin("Проверьте длину правила и количество плагинов").show();
                return;
            }
            if (onCreated != null) onCreated.run();
            finishFragment();
        });
        root.addView(createBtn, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        scroll.addView(root);
        return fragmentView = scroll;
    }

    private EditTextBoldCursor makeField(Context context, String hint) {
        EditTextBoldCursor et = new EditTextBoldCursor(context);
        et.setHint(hint);
        et.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        et.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        et.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteHintText));
        et.setPadding(AndroidUtilities.dp(4), AndroidUtilities.dp(10), AndroidUtilities.dp(4), AndroidUtilities.dp(10));
        return et;
    }
}
