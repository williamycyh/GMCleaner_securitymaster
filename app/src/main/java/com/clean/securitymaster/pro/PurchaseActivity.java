package com.clean.securitymaster.pro;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.clean.securitymaster.R;
import com.clean.securitymaster.ads.MyCommon;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Currency;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PurchaseActivity extends AppCompatActivity implements View.OnClickListener {

    public static void startMe(Activity activity) {
        Intent intent = new Intent(activity, PurchaseActivity.class);
        activity.startActivity(intent);
    }

    private ImageView proCheckImg;
    private ImageView noadCheckImg;
    private ViewGroup proLayout;
    private ViewGroup noAdLayout;
    private TextView monthMoneyTv;
    private TextView yearMoneyTv;
    private ViewGroup moneyLayout;
//    private ViewGroup purchasedLayout;
    private ViewGroup subscribedLayout;
    private Button subBtn;
    private ViewGroup purchaseAllLayout;
    private TextView payDetailTv;
    private TextView yearSaveBadge;
    private TextView subscribedExpireTv;
    private TextView subscribedCycleTv;

    private static final String BASE_PLAN_MONTHLY = PurchaseUtils.BASE_PLAN_MONTHLY;
    private static final String BASE_PLAN_YEARLY = PurchaseUtils.BASE_PLAN_YEARLY;

    private ProductDetails.SubscriptionOfferDetails oneYearDetail;
    private ProductDetails.SubscriptionOfferDetails oneMonthDetail;
    private ProductDetails subsDetails;

    private int selectedType = 2; // 2: yearly, 1: monthly

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_pro_page);
        initView();
    }

    private void initView() {
        subBtn = findViewById(R.id.subs_now);
        subBtn.setOnClickListener(this);
        findViewById(R.id.back).setOnClickListener(this);

        purchaseAllLayout = findViewById(R.id.purchase_all_layout);
        proLayout = findViewById(R.id.inapp_pro_layout);
        noAdLayout = findViewById(R.id.one_month_layout);
        findViewById(R.id.month_plan_card).setOnClickListener(this);
        findViewById(R.id.year_plan_card).setOnClickListener(this);

        proCheckImg = findViewById(R.id.check_img_inapp_pro);
        noadCheckImg = findViewById(R.id.check_img_noad);
        monthMoneyTv = findViewById(R.id.no_ad_money);
        yearMoneyTv = findViewById(R.id.inapp_pro_money);
        moneyLayout = findViewById(R.id.money_layout);
//        purchasedLayout = findViewById(R.id.purchased_layout);
        subscribedLayout = findViewById(R.id.subscribed_layout);
        payDetailTv = findViewById(R.id.pay_detail_tv);
        yearSaveBadge = findViewById(R.id.year_save_badge);
        subscribedExpireTv = findViewById(R.id.subscribed_expire_value);
        subscribedCycleTv = findViewById(R.id.subscribed_cycle_value);

        handlePurchased();

        PurchaseUtils.getInstance().setPurchasesUpdatedIml(purchasesList -> {
            if (purchasesList != null) {
                handlePurchased();
            }
        });
    }

    private void handlePurchased() {
        Purchase purchasedItem = PurchaseUtils.getInstance().getPurchasedItem();
        Purchase pendingItem = PurchaseUtils.getInstance().getPurchasePendingItem();
        if (purchasedItem != null || pendingItem != null) {
            showSubscribedLayout();
            if (purchasedItem != null) {
                String basePlanId = PurchaseUtils.getBasePlanIdFromPurchase(purchasedItem);
                subscribedCycleTv.setText(getSubscribedCycle(basePlanId));
                String expireDate = calculateExpireDate(purchasedItem.getPurchaseTime(), basePlanId);
                if (expireDate != null) {
                    subscribedExpireTv.setText(expireDate);
                } else {
                    subscribedExpireTv.setText(getString(R.string.pro_subscribed_expire_unknown));
                }
            } else {
                subscribedCycleTv.setText(getString(R.string.pro_subscribed_expire_unknown));
                subscribedExpireTv.setText(getString(R.string.pro_subscribed_expire_unknown));
            }
        } else {
            showPurchaseLayout();
            setProDetail();
            selectYear();
            if (oneYearDetail == null) {
                nullAlert();
            }
        }
    }

    private void showSubscribedLayout() {
        subBtn.setVisibility(View.GONE);
        payDetailTv.setVisibility(View.GONE);
        purchaseAllLayout.setVisibility(View.GONE);
        subscribedLayout.setVisibility(View.VISIBLE);
        moneyLayout.setVisibility(View.GONE);
//        purchasedLayout.setVisibility(View.GONE);
    }

    private void showPurchaseLayout() {
        subBtn.setVisibility(View.VISIBLE);
        payDetailTv.setVisibility(View.VISIBLE);
        purchaseAllLayout.setVisibility(View.VISIBLE);
        subscribedLayout.setVisibility(View.GONE);
        moneyLayout.setVisibility(View.VISIBLE);
//        purchasedLayout.setVisibility(View.GONE);
    }

    private String calculateExpireDate(long purchaseTime, String basePlanId) {
        if (purchaseTime <= 0 || basePlanId == null) {
            return null;
        }
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(purchaseTime);
        if (BASE_PLAN_MONTHLY.equalsIgnoreCase(basePlanId)) {
            calendar.add(Calendar.MONTH, 1);
        } else if (BASE_PLAN_YEARLY.equalsIgnoreCase(basePlanId)) {
            calendar.add(Calendar.YEAR, 1);
        } else {
            return null;
        }
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date(calendar.getTimeInMillis()));
    }

    private String getSubscribedCycle(String basePlanId) {
        if (BASE_PLAN_MONTHLY.equalsIgnoreCase(basePlanId)) {
            return getString(R.string.pro_monthly_plan);
        }
        if (BASE_PLAN_YEARLY.equalsIgnoreCase(basePlanId)) {
            return getString(R.string.pro_yearly_plan);
        }
        return getString(R.string.pro_subscribed_expire_unknown);
    }

    /**
     * Yearly price in micros → monthly major currency units, 2 decimal places (year / 12).
     */
    private static BigDecimal yearlyMicrosToMonthlyMajor(long yearMicros) {
        return BigDecimal.valueOf(yearMicros)
                .divide(BigDecimal.valueOf(12_000_000L), 2, RoundingMode.HALF_UP);
    }

    /**
     * e.g. "$2.91" for badge / detail line (symbol + amount, 2 dp).
     */
    private String formatYearlyAsMonthlyWithSymbol(ProductDetails.SubscriptionOfferDetails yearOffer) {
        if (yearOffer == null) {
            return "";
        }
        ProductDetails.PricingPhase phase = yearOffer.getPricingPhases().getPricingPhaseList().get(0);
        long yearMicros = phase.getPriceAmountMicros();
        if (yearMicros <= 0) {
            return "";
        }
        String symbol = Currency.getInstance(phase.getPriceCurrencyCode()).getSymbol(Locale.getDefault());
        return symbol + yearlyMicrosToMonthlyMajor(yearMicros).toPlainString();
    }

    /**
     * 产品固定同时提供月付与年付 SKU；无单独「仅年付」展示分支。
     */
    private void updateYearSaveLabel() {
        if (yearSaveBadge == null) {
            return;
        }
        if (oneMonthDetail == null || oneYearDetail == null) {
            yearSaveBadge.setVisibility(View.GONE);
            return;
        }
        String monthlyWithSymbol = formatYearlyAsMonthlyWithSymbol(oneYearDetail);
        if (monthlyWithSymbol.isEmpty()) {
            yearSaveBadge.setVisibility(View.GONE);
            return;
        }

        long monthMicros = oneMonthDetail.getPricingPhases().getPricingPhaseList().get(0).getPriceAmountMicros();
        long yearMicros = oneYearDetail.getPricingPhases().getPricingPhaseList().get(0).getPriceAmountMicros();
        if (monthMicros <= 0 || yearMicros <= 0) {
            yearSaveBadge.setVisibility(View.GONE);
            return;
        }

        double fullYearAtMonthly = monthMicros * 12d;
        if (yearMicros >= fullYearAtMonthly) {
            yearSaveBadge.setText(getString(R.string.pro_year_monthly_equiv, monthlyWithSymbol));
            yearSaveBadge.setVisibility(View.VISIBLE);
            return;
        }

        int pct = (int) Math.round((1d - yearMicros / fullYearAtMonthly) * 100d);
        if (pct < 1) {
            yearSaveBadge.setText(getString(R.string.pro_year_monthly_equiv, monthlyWithSymbol));
        } else {
            yearSaveBadge.setText(getString(R.string.pro_year_save_with_monthly, pct, monthlyWithSymbol));
        }
        yearSaveBadge.setVisibility(View.VISIBLE);
    }

    private void nullAlert() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setIcon(R.drawable.pro_version_icon);
        builder.setTitle(getString(R.string.premium_version));
        builder.setMessage("No Data Found. Please check back later.");
        builder.setCancelable(false);
        builder.setPositiveButton(getString(R.string.exit), (dialog, which) -> finish());
        builder.show();
    }

    private void setProDetail() {
        try {
            List<ProductDetails> detailsList = PurchaseUtils.getInstance().getSkuList();
            if (detailsList == null || detailsList.isEmpty()) {
                return;
            }
            subsDetails = null;
            for (ProductDetails details : detailsList) {
                if (PurchaseUtils.SUBS_PRODUCT_ID.equals(details.getProductId())) {
                    subsDetails = details;
                    break;
                }
            }
            if (subsDetails == null) {
                subsDetails = detailsList.get(0);
            }
            if (subsDetails == null || subsDetails.getSubscriptionOfferDetails() == null || subsDetails.getSubscriptionOfferDetails().isEmpty()) {
                return;
            }
            for (ProductDetails.SubscriptionOfferDetails details : subsDetails.getSubscriptionOfferDetails()) {
                if (BASE_PLAN_MONTHLY.equals(details.getBasePlanId())) {
                    oneMonthDetail = details;
                    monthMoneyTv.setText(details.getPricingPhases().getPricingPhaseList().get(0).getFormattedPrice());
                }
                if (BASE_PLAN_YEARLY.equals(details.getBasePlanId())) {
                    oneYearDetail = details;
                    yearMoneyTv.setText(details.getPricingPhases().getPricingPhaseList().get(0).getFormattedPrice());
                }
            }
        } finally {
            updateYearSaveLabel();
        }
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.subs_now) {
            if (subsDetails == null) {
                return;
            }
            if (selectedType == 2) {
                if (oneYearDetail == null) {
                    return;
                }
                PurchaseUtils.getInstance().buyPro(subsDetails, this, oneYearDetail.getOfferToken());
                MyCommon.firebaseEventPurchase(this, "sku_year_10", 18.99);
            } else {
                if (oneMonthDetail == null) {
                    return;
                }
                PurchaseUtils.getInstance().buyPro(subsDetails, this, oneMonthDetail.getOfferToken());
                MyCommon.firebaseEventPurchase(this, "sku_month_10", 3.99);
            }
        } else if (id == R.id.year_plan_card) {
            selectYear();
        } else if (id == R.id.month_plan_card) {
            selectMonth();
        } else if (id == R.id.back) {
            finish();
        }
    }

    private void selectMonth() {
        if (oneMonthDetail == null) {
            return;
        }
        selectedType = 1;
        proLayout.setBackgroundResource(R.drawable.pro_plan_unselected_bg);
        noAdLayout.setBackgroundResource(R.drawable.pro_plan_selected_bg);
        proCheckImg.setImageResource(R.drawable.checkbox_round);
        noadCheckImg.setImageResource(R.drawable.checkbox_round_selected);
        String mPrice = oneMonthDetail.getPricingPhases().getPricingPhaseList().get(0).getFormattedPrice();
        payDetailTv.setText(getString(R.string.pro_pay_detail_monthly, mPrice));
    }

    private void selectYear() {
        if (oneYearDetail == null) {
            return;
        }
        selectedType = 2;
        noAdLayout.setBackgroundResource(R.drawable.pro_plan_unselected_bg);
        proLayout.setBackgroundResource(R.drawable.pro_plan_selected_bg);
        proCheckImg.setImageResource(R.drawable.checkbox_round_selected);
        noadCheckImg.setImageResource(R.drawable.checkbox_round);

        ProductDetails.PricingPhase yearPhase = oneYearDetail.getPricingPhases().getPricingPhaseList().get(0);
        BigDecimal bd = yearlyMicrosToMonthlyMajor(yearPhase.getPriceAmountMicros());
        String symbol = Currency.getInstance(yearPhase.getPriceCurrencyCode()).getSymbol(Locale.getDefault());
        String yPrice = yearPhase.getFormattedPrice();
        payDetailTv.setText(getString(R.string.pro_pay_detail_yearly, yPrice, symbol, bd.toPlainString()));
    }
}
