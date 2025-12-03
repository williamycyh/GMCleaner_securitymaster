package com.clean.securitymaster.pro;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.clean.securitymaster.R;
import com.clean.securitymaster.rereads.MyCommon;
import com.clean.securitymaster.screen.main.MainActivity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.List;

public class ProActivity extends AppCompatActivity implements View.OnClickListener {

    public static void startMe(Activity activity){
        Intent intent = new Intent();
        intent.setClass(activity, ProActivity.class);
        activity.startActivity(intent);
    }

    public static final String TAG = "ProActivity";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_page);
        initView();
    }


    ImageView proCheckImg;
    ImageView noadCheckImg;

    ViewGroup proLayout;
    ViewGroup noAdLayout;

    TextView monthMoneyTv;
    TextView yearMoneyTv;
    ViewGroup money_layout;
    ViewGroup purchased_layout;
    Button subBtn;
    ViewGroup purchase_all_layout;
    TextView pay_detail_tv;
    void initView(){
        subBtn = findViewById(R.id.subs_now);
        subBtn.setOnClickListener(this);

        findViewById(R.id.back).setOnClickListener(this);

        purchase_all_layout = findViewById(R.id.purchase_all_layout);
        proLayout = findViewById(R.id.inapp_pro_layout);
        proLayout.setOnClickListener(this);
        noAdLayout = findViewById(R.id.one_month_layout);
        noAdLayout.setOnClickListener(this);

        proCheckImg = findViewById(R.id.check_img_inapp_pro);
        noadCheckImg = findViewById(R.id.check_img_noad);

        monthMoneyTv = findViewById(R.id.no_ad_money);
        yearMoneyTv = findViewById(R.id.inapp_pro_money);

        money_layout = findViewById(R.id.money_layout);
        purchased_layout = findViewById(R.id.purchased_layout);
        pay_detail_tv = findViewById(R.id.pay_detail_tv);
        handlePurchased();


        BillCommon.getInstance().setPurchasesUpdatedIml(new BillCommon.PurchasesUpdatedIml() {
            @Override
            public void onUpdate(List<Purchase> purchasesList) {
                if(purchasesList == null){
                    return;
                }
                handlePurchased();
            }
        });
    }

    void handlePurchased(){
        Purchase purchasedItem = BillCommon.getInstance().getPurchasedItem();
        Purchase pendingItem = BillCommon.getInstance().getPurchasePendingItem();
        if(purchasedItem != null || pendingItem != null){
            money_layout.setVisibility(View.GONE);
            purchased_layout.setVisibility(View.VISIBLE);
            TextView purchased_desc = findViewById(R.id.purchased_desc);

            TextView purchased_type = findViewById(R.id.purchased_type);

            if(purchasedItem != null && purchasedItem.getProducts().size() > 0){
                purchased_desc.setText(getString(R.string.have_purchased));
                String sku = purchasedItem.getProducts().get(0);
                if(BillCommon.ONE_MONTH_PRO.equalsIgnoreCase(sku)){
                    purchased_type.setText(getString(R.string.monthly_billed));
                } else if(BillCommon.ONE_YEAR_PRO.equalsIgnoreCase(sku)){
                    purchased_type.setText(getString(R.string.yearly_billed));
                }
//                else if(BillCommon.INAPP_NO_AD.equalsIgnoreCase(sku)){
//                    purchased_type.setText(getString(R.string.plan_a));
//                } else if(BillCommon.INAPP_PRO.equalsIgnoreCase(sku)){
//                    purchased_type.setText(getString(R.string.plan_b));
//                }

                subBtn.setVisibility(View.GONE);
                RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) purchase_all_layout.getLayoutParams();
                layoutParams.setMargins(0,0,0,0);
            } else {
                purchased_desc.setText(getString(R.string.have_pending));
//                String sku = pendingItem.getSku();
//                if(BillCommon.ONE_MONTH_PRO.equalsIgnoreCase(sku)){
//                    purchased_type.setText(getString(R.string.monthly_billed));
//                } else if(BillCommon.ONE_YEAR_PRO.equalsIgnoreCase(sku)){
//                    purchased_type.setText(getString(R.string.yearly_billed));
//                }
            }
        } else {
            subBtn.setVisibility(View.VISIBLE);
            money_layout.setVisibility(View.VISIBLE);
            purchased_layout.setVisibility(View.GONE);
            setProDetail();
            selectYear();
            if(oneYearDetail == null){
                nullAlert();
            }
        }
    }

    private void nullAlert(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setIcon(R.drawable.pro_version_icon);
        builder.setTitle(getString(R.string.premium_version));

        builder.setMessage("The data is empty, try again late.");
        builder.setCancelable(false);
        builder.setPositiveButton(getString(R.string.exit), new DialogInterface.OnClickListener(){
            @Override
            public void onClick(DialogInterface dialog, int which) {
                finish();
            }
        });
        builder.show();
    }


    final String ONE_MONTH = "one-month-sub-base-plan";
    final String ONE_YEAR = "one-year-subs-base-plan";

    ProductDetails.SubscriptionOfferDetails oneYearDetail;
    ProductDetails.SubscriptionOfferDetails oneMonthDetail;

    ProductDetails subsDetails;

    void setProDetail(){
        if(BillCommon.getInstance().getSkuList() == null){
            return;
        }
        subsDetails = BillCommon.getInstance().getSkuList().get(0);
        if(subsDetails == null || subsDetails.getSubscriptionOfferDetails() == null || subsDetails.getSubscriptionOfferDetails().size() <= 0){
            return;
        }
        for(ProductDetails.SubscriptionOfferDetails details : subsDetails.getSubscriptionOfferDetails()){
            if(ONE_MONTH.equals(details.getBasePlanId())){
                oneMonthDetail = details;
                StringBuilder sb = new StringBuilder();
                sb.append(details.getPricingPhases().getPricingPhaseList().get(0).getFormattedPrice());
                monthMoneyTv.setText(sb.toString());
            }
            if(ONE_YEAR.equals(details.getBasePlanId())){
                oneYearDetail = details;
                StringBuilder sb = new StringBuilder();
//                Double money = details.getPricingPhases().getPricingPhaseList().get(0).getPriceAmountMicros() / 1000000 / 12.0;

//                BigDecimal bd = new BigDecimal(money);
//                bd = bd.setScale(2, RoundingMode.HALF_UP);
//
//                String symbol = Currency.getInstance(details.getPricingPhases().getPricingPhaseList().get(0).getPriceCurrencyCode()).getSymbol();
//                sb.append(symbol);
                sb.append(details.getPricingPhases().getPricingPhaseList().get(0).getFormattedPrice());
                yearMoneyTv.setText(sb.toString());
            }
        }
    }

    @Override
    public void onClick(View view) {
        if(view.getId() == R.id.subs_now){
            if(seletedType == 2){//inapp pro
                if(oneYearDetail == null){
                    Toast.makeText(this, "subs oneYearDetail is Null", Toast.LENGTH_LONG).show();
                    return;
                }
                BillCommon.getInstance().buyPro(subsDetails, this, oneYearDetail.getOfferToken());
                MyCommon.firebaseEventPurchase(this, "sku_year_10", 18.99);
            } else {
                if(oneMonthDetail == null){
                    Toast.makeText(this, "subs oneMonthDetail is Null", Toast.LENGTH_LONG).show();
                    return;
                }
                BillCommon.getInstance().buyPro(subsDetails, this, oneMonthDetail.getOfferToken());
                MyCommon.firebaseEventPurchase(this, "sku_month_10", 3.99);
            }
        } else if(view.getId() == R.id.inapp_pro_layout){
            selectYear();
        } else if(view.getId() == R.id.one_month_layout){
            selectMonth();
        } else if(view.getId() == R.id.back){
            finish();
        }
    }

    int seletedType = 2;//year
    void selectMonth(){
        if(oneMonthDetail == null){
            return;
        }
        seletedType = 1;
        proLayout.setBackgroundResource(R.drawable.security_pro_bg);
        noAdLayout.setBackgroundResource(R.drawable.pro_bg_selected);

        proCheckImg.setImageResource(R.drawable.checkbox_round);
        noadCheckImg.setImageResource(R.drawable.checkbox_round_selected);

        StringBuilder sb = new StringBuilder();
        sb.append(oneMonthDetail.getPricingPhases().getPricingPhaseList().get(0).getFormattedPrice());
        sb.append(" per month");
        pay_detail_tv.setText(sb.toString());
    }

    void selectYear(){
        if(oneYearDetail == null){
            return;
        }
        seletedType = 2;
        noAdLayout.setBackgroundResource(R.drawable.security_pro_bg);
        proLayout.setBackgroundResource(R.drawable.pro_bg_selected);

        proCheckImg.setImageResource(R.drawable.checkbox_round_selected);
        noadCheckImg.setImageResource(R.drawable.checkbox_round);

        Double monthMoney = oneYearDetail.getPricingPhases().getPricingPhaseList().get(0).getPriceAmountMicros() / 1000000 / 12.0;

        BigDecimal bd = new BigDecimal(monthMoney);
        bd = bd.setScale(2, RoundingMode.HALF_UP);

        String symbol = Currency.getInstance(oneYearDetail.getPricingPhases().getPricingPhaseList().get(0).getPriceCurrencyCode()).getSymbol();

        StringBuilder sb = new StringBuilder();
        sb.append(oneYearDetail.getPricingPhases().getPricingPhaseList().get(0).getFormattedPrice());
        sb.append(" per year");
        sb.append("(");
        sb.append(symbol);
        sb.append(bd);
        sb.append("/mo");
        sb.append(")");
        pay_detail_tv.setText(sb.toString());
    }
}
