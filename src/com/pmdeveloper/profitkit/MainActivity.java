package com.pmdeveloper.profitkit;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
    private static final String PRIVACY_URL = "https://gist.github.com/motza007";

    private SatinTheme theme;
    private ProEntitlementManager billing;
    private AdMobRewardedManager admob;
    private boolean thai;

    private ProfitViews.AuroraView aurora;
    private ProfitViews.SplitBarView splitBar;
    private TextView profitBigTv, subMetricsTv, simLabelTv, badgeTv, footerTv;
    private EditText etSale, etVoucher, etCogs, etPack, etAd, etFeePct, etVatPct;
    private final Button[] platBtns = new Button[4];
    private ProfitCore.Platform activePlat = ProfitCore.Platform.SHOPEE;
    private int simDeltaPct = 0;
    private final List<String[]> savedCatalog = new ArrayList<>();
    private Dialog unlockDialog;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) getWindow().setDecorFitsSystemWindows(false);
        thai = AppLang.isThai(this);
        theme = new SatinTheme(AppLang.isDark(this));
        admob = new AdMobRewardedManager(this);
        admob.initAndRequestConsent(this);
        billing = new ProEntitlementManager(this, (pro, price, msg) -> runOnUiThread(() -> {
            if (pro) dismissUnlockDialog();
            if (msg != null && !msg.isEmpty()) Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            refreshHeader();
        }));
        buildUi();
        selectPlatform(ProfitCore.Platform.SHOPEE);
    }

    private void buildUi() {
        FrameLayout root = new FrameLayout(this);
        aurora = new ProfitViews.AuroraView(this, theme);
        root.addView(aurora, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        int p = dp(14);
        wrap.setPadding(p, dp(36), p, dp(22));
        root.addView(wrap, new FrameLayout.LayoutParams(-1, -1));

        // Top Bar
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.ic_app_logo_3d);
        top.addView(logo, new LinearLayout.LayoutParams(dp(34), dp(34)));

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(dp(10), 0, 0, 0);
        TextView titleTv = new TextView(this);
        titleTv.setText("ProfitKit");
        titleTv.setTextColor(theme.ink);
        titleTv.setTextSize(19f);
        titleTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        badgeTv = new TextView(this);
        badgeTv.setTextColor(theme.muted);
        badgeTv.setTextSize(11.5f);
        titles.addView(titleTv); titles.addView(badgeTv);
        top.addView(titles, new LinearLayout.LayoutParams(0, -2, 1f));

        ImageButton menuBtn = new ImageButton(this);
        menuBtn.setImageResource(R.drawable.ic_menu);
        menuBtn.setColorFilter(theme.ink);
        menuBtn.setBackground(theme.pillDrawable(this, false));
        menuBtn.setMinimumWidth(dp(48)); menuBtn.setMinimumHeight(dp(48));
        menuBtn.setOnClickListener(v -> showMenuSheet());
        top.addView(menuBtn, new LinearLayout.LayoutParams(dp(48), dp(48)));
        wrap.addView(top);

        // Platform Preset Tabs
        LinearLayout platRow = new LinearLayout(this);
        platRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] names = {"Shopee", "TikTok", "Lazada", t("อื่นๆ/โลก", "Global")};
        ProfitCore.Platform[] plats = ProfitCore.Platform.values();
        for (int i = 0; i < 4; i++) {
            final ProfitCore.Platform pl = plats[i];
            Button b = new Button(this);
            b.setAllCaps(false); b.setText(names[i]); b.setTextSize(12.5f);
            b.setOnClickListener(v -> selectPlatform(pl));
            platBtns[i] = b;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(42), 1f);
            lp.setMargins(dp(3), dp(8), dp(3), dp(4));
            platRow.addView(b, lp);
        }
        wrap.addView(platRow);

        // Compact Hero Profit Card
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setBackground(theme.cardDrawable(this, 20f));
        hero.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(-1, -2);
        heroLp.topMargin = dp(6);
        wrap.addView(hero, heroLp);

        profitBigTv = new TextView(this);
        profitBigTv.setTextSize(28f);
        profitBigTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        profitBigTv.setGravity(Gravity.CENTER);
        hero.addView(profitBigTv);

        subMetricsTv = new TextView(this);
        subMetricsTv.setTextColor(theme.muted);
        subMetricsTv.setTextSize(12.5f);
        subMetricsTv.setGravity(Gravity.CENTER);
        subMetricsTv.setLineSpacing(0f, 1.25f);
        hero.addView(subMetricsTv);

        splitBar = new ProfitViews.SplitBarView(this, theme);
        LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(-1, dp(11));
        sbLp.topMargin = dp(8);
        hero.addView(splitBar, sbLp);

        // Price What-If Simulator Slider (-25% to +25%)
        simLabelTv = new TextView(this);
        simLabelTv.setTextColor(theme.ink); simLabelTv.setTextSize(12f);
        simLabelTv.setPadding(0, dp(8), 0, dp(2));
        hero.addView(simLabelTv);

        SeekBar simSeek = new SeekBar(this);
        simSeek.setMax(50);
        simSeek.setProgress(25);
        simSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int pVal, boolean u) { simDeltaPct = pVal - 25; recalc(); }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        hero.addView(simSeek);

        // Compact 2-Column Glass Input Card
        LinearLayout inCard = new LinearLayout(this);
        inCard.setOrientation(LinearLayout.VERTICAL);
        inCard.setBackground(theme.cardDrawable(this, 20f));
        inCard.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams inLp = new LinearLayout.LayoutParams(-1, 0, 1f);
        inLp.topMargin = dp(8);
        wrap.addView(inCard, inLp);

        etSale = makeNumInput("399");
        etVoucher = makeNumInput("20");
        etCogs = makeNumInput("145");
        etPack = makeNumInput("22");
        etAd = makeNumInput("45");
        etFeePct = makeNumInput("11.63");
        etVatPct = makeNumInput("7");

        inCard.addView(pairRow(t("ราคาขาย (บาท)", "Sale Price"), etSale, t("โค้ดลดร้านค้า", "Shop Voucher"), etVoucher));
        inCard.addView(pairRow(t("ต้นทุนสินค้า", "Unit Cost (COGS)"), etCogs, t("แพ็ก & ส่งเฉลี่ย", "Pack & Ship"), etPack));
        inCard.addView(pairRow(t("ค่าแอด/ออเดอร์", "Ads / Order"), etAd, t("ค่าธรรมเนียมรวม %", "Total Fees %"), etFeePct));

        // Bottom Buttons (Save SKU + Export .xlsx)
        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams btLp = new LinearLayout.LayoutParams(-1, -2); btLp.topMargin = dp(8);

        LinearLayout addBtn = theme.buildSatinButton(this, R.drawable.ic_plus, t("บันทึก SKU (" + savedCatalog.size() + ")", "Save SKU"), false);
        addBtn.setOnClickListener(v -> saveCurrentSku(addBtn));
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, dp(48), 1f); lp1.rightMargin = dp(6);
        btns.addView(addBtn, lp1);

        LinearLayout expBtn = theme.buildSatinButton(this, R.drawable.ic_share, t("ส่งออกตาราง .xlsx", "Export .xlsx Sheet"), true);
        expBtn.setOnClickListener(v -> exportXlsx());
        btns.addView(expBtn, new LinearLayout.LayoutParams(0, dp(48), 1.25f));
        wrap.addView(btns, btLp);

        footerTv = new TextView(this);
        footerTv.setTextColor(theme.muted); footerTv.setTextSize(11.5f); footerTv.setGravity(Gravity.CENTER);
        footerTv.setPadding(0, dp(6), 0, 0);
        wrap.addView(footerTv);

        setContentView(root);
        refreshHeader();
    }

    private LinearLayout pairRow(String l1, EditText e1, String l2, EditText e2) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1f);
        p.setMargins(dp(4), dp(3), dp(4), dp(3));
        row.addView(labeledBox(l1, e1), p);
        row.addView(labeledBox(l2, e2), new LinearLayout.LayoutParams(p));
        return row;
    }

    private LinearLayout labeledBox(String label, EditText et) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        TextView tv = new TextView(this);
        tv.setText(label); tv.setTextColor(theme.muted); tv.setTextSize(11.5f);
        col.addView(tv);
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(-1, -2);
        elp.topMargin = dp(4);
        col.addView(et, elp);
        return col;
    }

    private EditText makeNumInput(String def) {
        EditText et = new EditText(this);
        et.setText(def);
        et.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        et.setTextColor(theme.ink); et.setTextSize(14f);
        et.setBackground(theme.inputBoxDrawable(this));
        et.setPadding(dp(10), dp(9), dp(10), dp(9));
        et.setMinimumHeight(dp(42));
        et.setSingleLine(true);
        et.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) { recalc(); }
        });
        return et;
    }

    private void selectPlatform(ProfitCore.Platform p) {
        activePlat = p;
        ProfitCore.Preset pr = ProfitCore.presetFor(p);
        double totalFee = pr.commissionPct + pr.paymentPct + pr.affPct;
        etFeePct.setText(String.format(Locale.US, "%.2f", totalFee));
        etVatPct.setText(String.format(Locale.US, "%.1f", pr.vatPct));
        ProfitCore.Platform[] all = ProfitCore.Platform.values();
        for (int i = 0; i < 4; i++) {
            boolean act = (all[i] == p);
            platBtns[i].setBackground(theme.pillDrawable(this, act));
            platBtns[i].setTextColor(act ? Color.WHITE : theme.ink);
        }
        recalc();
    }

    private double val(EditText et) {
        try { return Double.parseDouble(et.getText().toString().trim()); }
        catch (Exception e) { return 0.0; }
    }

    private void recalc() {
        double rawSale = val(etSale);
        double simSale = rawSale * (1.0 + simDeltaPct / 100.0);
        double vch = val(etVoucher), cogs = val(etCogs), pack = val(etPack), ad = val(etAd);
        double feePct = val(etFeePct), vatPct = val(etVatPct);

        ProfitCore.CalcResult res = ProfitCore.calculate(simSale, vch, cogs, pack, ad, feePct, 0, 0, vatPct);
        profitBigTv.setTextColor(res.netProfit >= 0 ? theme.accentStart : 0xFFEF4444);
        String cur = t("฿", "$");
        profitBigTv.setText(String.format(Locale.US, "%s%.2f  (%.1f%% GP)", cur, res.netProfit, res.marginPct));
        subMetricsTv.setText(String.format(Locale.US,
            t("รับสุทธิ %s%.0f  |  หักแพลตฟอร์ม %s%.1f  |  จุดคุ้มแอด ROAS %.2fx\nขายขั้นต่ำเพื่อให้กำไร 20%%: %s%.0f",
              "Net %s%.0f  |  Fees %s%.1f  |  Break-Even ROAS %.2fx\nMin Price for 20%% Margin: %s%.0f"),
            cur, res.netRevenue, cur, res.feesTotal, res.breakEvenRoas, cur, res.minPrice20Pct));
        simLabelTv.setText(t("จำลองปรับราคาขาย: ", "Price Simulator: ") + (simDeltaPct >= 0 ? "+" : "") + simDeltaPct + "% -> " + String.format(Locale.US, "%.0f", simSale));
        splitBar.setShares(res.netRevenue, cogs + pack, res.feesTotal, ad, Math.max(0.0, res.netProfit));
    }

    private void saveCurrentSku(LinearLayout btnView) {
        double simSale = val(etSale) * (1.0 + simDeltaPct / 100.0);
        double vch = val(etVoucher), cogs = val(etCogs), pack = val(etPack), ad = val(etAd);
        ProfitCore.CalcResult r = ProfitCore.calculate(simSale, vch, cogs, pack, ad, val(etFeePct), 0, 0, val(etVatPct));
        savedCatalog.add(new String[]{
            activePlat.name(),
            "SKU-" + (savedCatalog.size() + 1),
            String.format(Locale.US, "%.2f", simSale),
            String.format(Locale.US, "%.2f", cogs),
            String.format(Locale.US, "%.2f", r.feesTotal),
            String.format(Locale.US, "%.2f", r.netProfit),
            String.format(Locale.US, "%.2f", r.marginPct)
        });
        ((TextView) btnView.getChildAt(1)).setText(t("บันทึก SKU (" + savedCatalog.size() + ")", "Save SKU (" + savedCatalog.size() + ")"));
        Toast.makeText(this, t("เพิ่มเข้าแคตตาล็อกแล้ว", "Saved to .xlsx catalog"), Toast.LENGTH_SHORT).show();
    }

    private void exportXlsx() {
        if (!billing.hasProAccess() && savedCatalog.size() > 1) { showUnlockDialog(); return; }
        try {
            List<List<String>> rows = new ArrayList<>();
            rows.add(Arrays.asList("Platform", "SKU", "Sale Price", "COGS", "Platform Fees", "Net Profit", "GP %"));
            if (savedCatalog.isEmpty()) {
                double simSale = val(etSale) * (1.0 + simDeltaPct / 100.0);
                ProfitCore.CalcResult r = ProfitCore.calculate(simSale, val(etVoucher), val(etCogs), val(etPack), val(etAd), val(etFeePct), 0, 0, val(etVatPct));
                rows.add(Arrays.asList(activePlat.name(), "SKU-1", String.format(Locale.US, "%.2f", simSale),
                    String.format(Locale.US, "%.2f", val(etCogs)), String.format(Locale.US, "%.2f", r.feesTotal),
                    String.format(Locale.US, "%.2f", r.netProfit), String.format(Locale.US, "%.2f", r.marginPct)));
            } else {
                for (String[] s : savedCatalog) rows.add(Arrays.asList(s));
            }
            File out = new File(AppShareProvider.getExportsDir(this), "ProfitKit_Margin.xlsx");
            OoxmlWriter.writeWorkbook(out, "Margin", rows);
            Uri uri = AppShareProvider.buildUri("ProfitKit_Margin.xlsx");
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            i.putExtra(Intent.EXTRA_STREAM, uri);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(i, t("ส่งออกตาราง .xlsx", "Share Margin .xlsx")));
        } catch (Exception ex) {
            Toast.makeText(this, ex.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void refreshHeader() {
        boolean pro = billing.hasProAccess();
        String tier = billing.isPro() ? t("Pro ถาวร", "Pro Lifetime") : (pro ? t("ปลดล็อก 24 ชม.", "24h Pass") : t("รุ่นฟรี", "Free"));
        badgeTv.setText(tier + "  •  " + t("คำนวณกำไรแม่ค้า", "Seller Margin Lab"));
        footerTv.setText(t("แตะ ≡ เพื่อสลับภาษา EN/TH โหมดมืด หรือส่งออกชุดใหญ่", "Tap ≡ Menu for EN/TH, Theme or Batch Pro"));
    }

    private void dismissUnlockDialog() { if (unlockDialog != null && unlockDialog.isShowing()) unlockDialog.dismiss(); unlockDialog = null; }

    private void showUnlockDialog() {
        dismissUnlockDialog();
        Dialog d = new Dialog(this);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(theme.cardDrawable(this, 22f)); box.setPadding(dp(20), dp(18), dp(20), dp(18));
        TextView h = new TextView(this); h.setText(t("ปลดล็อกส่งออกชุด SKU .xlsx", "Unlock Batch .xlsx Catalog"));
        h.setTextColor(theme.ink); h.setTextSize(17.5f); h.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        TextView sub = new TextView(this); sub.setText(t("ดูโฆษณาเพื่อปลดล็อก 24 ชม. หรืออัปเกรด Pro ถาวร ", "Watch ad for 24h unlock or go lifetime Pro ") + billing.getPriceLabel(thai));
        sub.setTextColor(theme.muted); sub.setTextSize(13f); sub.setPadding(0, dp(8), 0, dp(14));

        LinearLayout adBtn = theme.buildSatinButton(this, R.drawable.ic_play, t("ดูโฆษณา ปลดล็อก 24 ชม.", "Watch Ad • 24h Pass"), true);
        adBtn.setOnClickListener(v -> admob.showRewarded(this, new AdMobRewardedManager.RewardCallback() {
            @Override public void onRewardGranted() { billing.grant24hPass(); runOnUiThread(() -> { dismissUnlockDialog(); refreshHeader(); exportXlsx(); }); }
            @Override public void onAdUnavailable() { runOnUiThread(() -> Toast.makeText(MainActivity.this, t("โฆษณายังไม่พร้อม", "Ad not ready yet"), Toast.LENGTH_SHORT).show()); }
        }));
        LinearLayout proBtn = theme.buildSatinButton(this, R.drawable.ic_crown, t("อัปเกรด Pro ถาวร ", "Upgrade Pro ") + billing.getPriceLabel(thai), false);
        proBtn.setOnClickListener(v -> { dismissUnlockDialog(); billing.launchPurchaseFlow(this, thai); });
        LinearLayout closeBtn = theme.buildSatinButton(this, R.drawable.ic_close, t("ปิด", "Close"), false);
        closeBtn.setOnClickListener(v -> dismissUnlockDialog());
        box.addView(h); box.addView(sub);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(48)); lp.bottomMargin = dp(8);
        box.addView(adBtn, lp); box.addView(proBtn, lp); box.addView(closeBtn, new LinearLayout.LayoutParams(-1, dp(48)));
        d.setContentView(box);
        if (d.getWindow() != null) d.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        unlockDialog = d; d.show();
    }

    private void showMenuSheet() {
        Dialog d = new Dialog(this); d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(theme.cardDrawable(this, 22f)); box.setPadding(dp(18), dp(16), dp(18), dp(16));
        LinearLayout langBtn = theme.buildSatinButton(this, R.drawable.ic_language, t("สลับเป็น English", "Switch to ไทย"), false);
        langBtn.setOnClickListener(v -> { d.dismiss(); AppLang.toggleLang(this); recreate(); });
        LinearLayout darkBtn = theme.buildSatinButton(this, R.drawable.ic_theme_moon, t("สลับโหมด สว่าง / มืด", "Toggle Light / Dark"), false);
        darkBtn.setOnClickListener(v -> { d.dismiss(); AppLang.toggleDark(this); recreate(); });
        LinearLayout proBtn = theme.buildSatinButton(this, R.drawable.ic_crown, t("อัปเกรด ProfitKit Pro ", "Upgrade Pro ") + billing.getPriceLabel(thai), true);
        proBtn.setOnClickListener(v -> { d.dismiss(); billing.launchPurchaseFlow(this, thai); });
        LinearLayout restBtn = theme.buildSatinButton(this, R.drawable.ic_check, t("กู้คืนการซื้อ Pro", "Restore Purchase"), false);
        restBtn.setOnClickListener(v -> { d.dismiss(); billing.restorePurchases(true); });
        LinearLayout privBtn = theme.buildSatinButton(this, R.drawable.ic_shield, t("นโยบายความเป็นส่วนตัว", "Privacy Policy"), false);
        privBtn.setOnClickListener(v -> { d.dismiss(); startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_URL))); });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(48)); lp.bottomMargin = dp(8);
        box.addView(langBtn, lp); box.addView(darkBtn, lp); box.addView(proBtn, lp); box.addView(restBtn, lp);
        box.addView(privBtn, new LinearLayout.LayoutParams(-1, dp(48)));
        d.setContentView(box);
        if (d.getWindow() != null) d.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        d.show();
    }

    private int dp(float v) { return SatinTheme.dp(this, v); }
    private String t(String th, String en) { return AppLang.t(thai, th, en); }
}
