package org.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.AxionConfig;
import org.telegram.messenger.DocumentObject;
import org.telegram.messenger.ImageLocation;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.SvgHelper;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_stars;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.EditTextBoldCursor;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Stars.StarsController;
import java.util.ArrayList;

public class AxionNftGiftsActivity extends BaseFragment implements NotificationCenter.NotificationCenterDelegate {

    private static final int[][] PALETTES = new int[][] {
            { 0xFF1E3C72, 0xFF2A5298 },
            { 0xFF4776E6, 0xFF8E54E9 },
            { 0xFF134E5E, 0xFF71B280 },
            { 0xFF833AB4, 0xFFFD1D1D },
            { 0xFF5C258D, 0xFF4389A2 },
            { 0xFFCB2D3E, 0xFFEF473A },
            { 0xFF0F2027, 0xFF2C5364 },
            { 0xFFAA4B6B, 0xFF6B6B83 }
    };

    private LinearLayout gridContainer;
    private TextView statusBanner;

    @Override
    public boolean onFragmentCreate() {
        NotificationCenter.getInstance(currentAccount).addObserver(this, NotificationCenter.starGiftsLoaded);
        StarsController.getInstance(currentAccount).loadStarGifts();
        return super.onFragmentCreate();
    }

    @Override
    public void onFragmentDestroy() {
        NotificationCenter.getInstance(currentAccount).removeObserver(this, NotificationCenter.starGiftsLoaded);
        super.onFragmentDestroy();
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.starGiftsLoaded && getParentActivity() != null) {
            rebuildGrid(getParentActivity());
        }
    }

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle("3D NFT-подарки");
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
        root.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(12), AndroidUtilities.dp(12), AndroidUtilities.dp(24));

        LinearLayout topBar = new LinearLayout(context);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setPadding(0, 0, 0, AndroidUtilities.dp(10));

        final TextView toggleBtn = new TextView(context);
        toggleBtn.setText(AxionConfig.nftGiftsEnabled ? "Показ в профиле: Вкл" : "Показ в профиле: Выкл");
        toggleBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        toggleBtn.setTypeface(Typeface.DEFAULT_BOLD);
        toggleBtn.setTextColor(Color.WHITE);
        toggleBtn.setGravity(Gravity.CENTER);
        toggleBtn.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(11), AndroidUtilities.dp(10), AndroidUtilities.dp(11));
        toggleBtn.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(12), AxionConfig.nftGiftsEnabled ? 0xFF1F9D55 : 0xFF555E6D));
        toggleBtn.setOnClickListener(v -> {
            AxionConfig.setNftGiftsEnabled(!AxionConfig.nftGiftsEnabled);
            toggleBtn.setText(AxionConfig.nftGiftsEnabled ? "Показ в профиле: Вкл" : "Показ в профиле: Выкл");
            toggleBtn.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(12), AxionConfig.nftGiftsEnabled ? 0xFF1F9D55 : 0xFF555E6D));
        });
        topBar.addView(toggleBtn, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 6, 0));

        TextView addCustomBtn = new TextView(context);
        addCustomBtn.setText("+ Свой подарок");
        addCustomBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13.5f);
        addCustomBtn.setTypeface(Typeface.DEFAULT_BOLD);
        addCustomBtn.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText4));
        addCustomBtn.setGravity(Gravity.CENTER);
        addCustomBtn.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(11), AndroidUtilities.dp(10), AndroidUtilities.dp(11));
        addCustomBtn.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(12), Theme.getColor(Theme.key_windowBackgroundWhite)));
        addCustomBtn.setOnClickListener(v -> showCustomGiftDialog());
        topBar.addView(addCustomBtn, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 6, 0, 0, 0));

        root.addView(topBar);

        statusBanner = new TextView(context);
        statusBanner.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        statusBanner.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText3));
        statusBanner.setPadding(AndroidUtilities.dp(4), 0, AndroidUtilities.dp(4), AndroidUtilities.dp(10));
        root.addView(statusBanner);

        gridContainer = new LinearLayout(context);
        gridContainer.setOrientation(LinearLayout.VERTICAL);
        root.addView(gridContainer);
        rebuildGrid(context);

        scroll.addView(root);
        return fragmentView = scroll;
    }

    private void rebuildGrid(Context context) {
        if (gridContainer == null) return;
        gridContainer.removeAllViews();

        ArrayList<TL_stars.StarGift> realGifts = StarsController.getInstance(currentAccount).gifts;
        if (realGifts == null || realGifts.isEmpty()) {
            if (statusBanner != null) {
                statusBanner.setText("Загрузка 3D-каталога подарков Telegram...");
            }
            return;
        }

        int count = Math.min(realGifts.size(), 30);
        if (statusBanner != null) {
            statusBanner.setText("3D-подарки Telegram (" + realGifts.size() + "). Нажмите на любой подарок для просмотра и добавления.");
        }

        for (int i = 0; i < count; i += 3) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, 0, 0, AndroidUtilities.dp(8));
            for (int j = 0; j < 3; j++) {
                int idx = i + j;
                if (idx < count) {
                    row.addView(makeReal3DGiftCard(context, realGifts.get(idx), idx), LayoutHelper.createLinear(0, AndroidUtilities.dp(138), 1f, j == 0 ? 0 : 4, 0, j == 2 ? 0 : 4, 0));
                } else {
                    row.addView(new View(context), LayoutHelper.createLinear(0, AndroidUtilities.dp(138), 1f));
                }
            }
            gridContainer.addView(row);
        }
    }

    private View makeReal3DGiftCard(Context context, final TL_stars.StarGift gift, int index) {
        String giftLabel = (gift.title != null && !gift.title.isEmpty()) ? gift.title : ("Gift #" + gift.id);
        boolean owned = AxionConfig.nftGiftsList != null && AxionConfig.nftGiftsList.contains(giftLabel);
        int[] pal = PALETTES[index % PALETTES.length];

        FrameLayout card = new FrameLayout(context);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, pal);
        bg.setCornerRadius(AndroidUtilities.dp(14));
        if (owned) {
            bg.setStroke(AndroidUtilities.dp(2), 0xFF00E676);
        }
        card.setBackground(bg);

        String badgeText = owned ? "✓ В профиле" : (gift.limited ? ("1 из " + gift.availability_total) : (gift.stars + " ★"));
        TextView rarityTv = new TextView(context);
        rarityTv.setText(badgeText);
        rarityTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
        rarityTv.setTypeface(Typeface.DEFAULT_BOLD);
        rarityTv.setTextColor(Color.WHITE);
        rarityTv.setPadding(AndroidUtilities.dp(6), AndroidUtilities.dp(2), AndroidUtilities.dp(6), AndroidUtilities.dp(2));
        rarityTv.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(8), owned ? 0xCC1F9D55 : 0x55000000));
        card.addView(rarityTv, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP | Gravity.RIGHT, 0, 6, 6, 0));

        LinearLayout inner = new LinearLayout(context);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setGravity(Gravity.CENTER);
        inner.setPadding(AndroidUtilities.dp(6), AndroidUtilities.dp(22), AndroidUtilities.dp(6), AndroidUtilities.dp(8));

        BackupImageView stickerView = new BackupImageView(context);
        stickerView.setLayerNum(1);
        stickerView.getImageReceiver().setAutoRepeat(1);
        if (gift.sticker != null) {
            SvgHelper.SvgDrawable thumb = DocumentObject.getSvgThumb(gift.sticker.thumbs, Theme.key_windowBackgroundGray, 0.2f);
            stickerView.setImage(ImageLocation.getForDocument(gift.sticker), "76_76", thumb, gift);
        }
        inner.addView(stickerView, LayoutHelper.createLinear(76, 76));

        TextView nameTv = new TextView(context);
        nameTv.setText(giftLabel);
        nameTv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
        nameTv.setTypeface(Typeface.DEFAULT_BOLD);
        nameTv.setTextColor(Color.WHITE);
        nameTv.setGravity(Gravity.CENTER);
        nameTv.setMaxLines(2);
        nameTv.setPadding(0, AndroidUtilities.dp(4), 0, 0);
        inner.addView(nameTv);

        card.addView(inner, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        card.setOnClickListener(v -> showGiftInspectorDialog(gift, giftLabel, owned));
        return card;
    }

    private void showGiftInspectorDialog(TL_stars.StarGift gift, String giftLabel, boolean owned) {
        Context context = getParentActivity();
        if (context == null) return;
        TLRPC.User user = UserConfig.getInstance(currentAccount).getCurrentUser();
        String ownerName = user != null ? UserObject.getUserName(user) : "Вы";

        AlertDialog.Builder b = new AlertDialog.Builder(context, getResourceProvider());
        b.setTitle(giftLabel);
        String msg = "Владелец: " + ownerName + "\n"
                + "Модель: " + giftLabel + "\n"
                + "Стоимость: " + gift.stars + " Telegram Stars\n"
                + (gift.limited ? ("Тираж: " + gift.availability_total + " шт.\n") : "")
                + "Статус: " + (owned ? "Добавлен в профиль Axion" : "Не добавлен");
        b.setMessage(msg);
        b.setPositiveButton(owned ? "Убрать из профиля" : "Добавить в профиль", (d, w) -> {
            AxionConfig.toggleNftGift(giftLabel);
            if (!owned) AxionConfig.setNftGiftsEnabled(true);
            rebuildGrid(context);
            BulletinFactory.of(AxionNftGiftsActivity.this).createSimpleBulletin(R.raw.contact_check, owned ? "Удалено из коллекции" : "Добавлено в профиль").show();
        });
        b.setNegativeButton(LocaleController.getString(R.string.Close), null);
        showDialog(b.create());
    }

    private void showCustomGiftDialog() {
        Context context = getParentActivity();
        if (context == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(context, getResourceProvider());
        builder.setTitle("Свой NFT-подарок");

        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(12), AndroidUtilities.dp(24), AndroidUtilities.dp(8));

        final EditTextBoldCursor input = new EditTextBoldCursor(context);
        input.setHint("Например: Plush Pepe #2658");
        input.setTextColor(Theme.getColor(Theme.key_dialogTextBlack, getResourceProvider()));
        input.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint, getResourceProvider()));
        input.setLineColors(Theme.getColor(Theme.key_windowBackgroundWhiteInputField, getResourceProvider()), Theme.getColor(Theme.key_windowBackgroundWhiteInputFieldActivated, getResourceProvider()), Theme.getColor(Theme.key_text_RedBold, getResourceProvider()));
        input.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        layout.addView(input, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        builder.setView(layout);
        builder.setPositiveButton("Добавить", (d, w) -> {
            String val = input.getText().toString().trim();
            if (!val.isEmpty()) {
                AxionConfig.toggleNftGift(val);
                AxionConfig.setNftGiftsEnabled(true);
                BulletinFactory.of(this).createSimpleBulletin(R.raw.contact_check, "Подарок добавлен").show();
            }
        });
        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        showDialog(builder.create());
    }
}
