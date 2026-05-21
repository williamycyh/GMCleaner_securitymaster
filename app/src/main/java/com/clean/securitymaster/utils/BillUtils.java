package com.clean.securitymaster.utils;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.android.billingclient.api.AcknowledgePurchaseParams;
import com.android.billingclient.api.AcknowledgePurchaseResponseListener;
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.ProductDetailsResponseListener;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchaseHistoryRecord;
import com.android.billingclient.api.PurchaseHistoryResponseListener;
import com.android.billingclient.api.PurchasesResponseListener;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryProductDetailsResult;
import com.android.billingclient.api.QueryPurchasesParams;
import com.android.billingclient.api.PendingPurchasesParams;
import com.clean.securitymaster.SecurityMasterApp;
import com.clean.securitymaster.ads.ASharePreferenceUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class BillUtils {
    /** Google Play 订阅商品 ID（一个商品下含 monthly / yearly 两个 base plan） */
    public static final String SUBS_PRODUCT_ID = "subs_pro";
    public static final String BASE_PLAN_MONTHLY = "monthly";
    public static final String BASE_PLAN_YEARLY = "yearly";

    /** @deprecated 请使用 {@link #SUBS_PRODUCT_ID} */
    public static final String ONE_MONTH_PRO = SUBS_PRODUCT_ID;
    /** @deprecated 月付/年付请用 {@link #BASE_PLAN_MONTHLY} / {@link #BASE_PLAN_YEARLY} */
    public static final String ONE_YEAR_PRO = SUBS_PRODUCT_ID;

//    public static final String INAPP_NO_AD = "no_ads_pro_id";
//    public static final String INAPP_PRO = "all_life_pro_id";


    private static BillUtils instance = new BillUtils();
    private BillUtils(){}
    public static BillUtils getInstance(){
        return instance;
    }

    public interface PurchasesUpdatedIml{
        void onUpdate(List<Purchase> purchasesList);
    }
    PurchasesUpdatedIml purchasesUpdatedIml = null;

    public void setPurchasesUpdatedIml(PurchasesUpdatedIml purchasesUpdatedIml) {
        this.purchasesUpdatedIml = purchasesUpdatedIml;
    }


    public static final String TAG = "BillCommon";

    private PurchasesUpdatedListener purchaseUpdateListener = new PurchasesUpdatedListener() {
        @Override
        public void onPurchasesUpdated(BillingResult billingResult, List<Purchase> purchases) {

            if (billingResult == null) {
                Log.wtf(TAG, "onPurchasesUpdated: null BillingResult");
                return;
            }
            int responseCode = billingResult.getResponseCode();
            String debugMessage = billingResult.getDebugMessage();
            Log.d(TAG, "onPurchasesUpdated: $responseCode $debugMessage");
            switch (responseCode) {
                case BillingClient.BillingResponseCode.OK:
                    if (purchases == null) {
                        Log.d(TAG, "onPurchasesUpdated: null purchase list");
                        processPurchases(null);
                    } else {
                        processPurchases(purchases);
                    }
                    break;
                case BillingClient.BillingResponseCode.USER_CANCELED:
                    Log.i(TAG, "onPurchasesUpdated: User canceled the purchase");
                    break;
                case BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED:
                    Log.i(TAG, "onPurchasesUpdated: The user already owns this item");
                    break;
                case BillingClient.BillingResponseCode.DEVELOPER_ERROR:
                    Log.e(TAG, "onPurchasesUpdated: Developer error means that Google Play " +
                            "does not recognize the configuration. If you are just getting started, " +
                            "make sure you have configured the application correctly in the " +
                            "Google Play Console. The SKU product ID must match and the APK you " +
                            "are using must be signed with release keys."
                    );
                    break;
            }

//            // To be implemented in a later section.
//            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK
//                    && purchases != null) {
//                for (Purchase purchase : purchases) {
////                    handlePurchase(purchase);
//                    if(purchase.){
//
//                    }
//                }
//            } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.USER_CANCELED) {
//                // Handle an error caused by a user cancelling the purchase flow.
//            } else {
//                // Handle any other error codes.
//            }

        }
    };

    private BillingClient billingClient;
    public void initBill(Context context){

        // 在 Billing Library 8.x 中，必须明确启用一次性产品的待处理购买
        PendingPurchasesParams pendingPurchasesParams = PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build();
        
        billingClient =  BillingClient.newBuilder(context)
                .setListener(purchaseUpdateListener)
                .enablePendingPurchases(pendingPurchasesParams)
                .build();

        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(BillingResult billingResult) {
                if (billingResult.getResponseCode() ==  BillingClient.BillingResponseCode.OK) {
                    // The BillingClient is ready. You can query purchases here.
                    Log.d(TAG,"onBillingSetupFinished");
                    queryProList();
                    queryPurchases();
                    queryAndConsumePurchase();
                    //old subs
                    querySubsPurchases();
                }
            }
            @Override
            public void onBillingServiceDisconnected() {
                // Try to restart the connection on the next request to
                // Google Play by calling the startConnection() method.
                Log.d(TAG,"onBillingServiceDisconnected");
            }
        });
    }

    List<ProductDetails> mSkuDetailsList;
    void queryProList(){
//        List<String> skuList = new ArrayList<>();
//        skuList.add(INAPP_NO_AD);//2.99$
////        skuList.add("six_months_pro");
////        skuList.add("three_month_pro");
//        skuList.add(INAPP_PRO);//4.99$
//        QueryProductDetailsParams.Builder params = QueryProductDetailsParams.newBuilder();
//        params.setSkusList(skuList).setType(BillingClient.SkuType.INAPP);
//
//        billingClient.queryProductDetailsAsync(params.build(),
//                new SkuDetailsResponseListener() {
//                    @Override
//                    public void onSkuDetailsResponse(BillingResult billingResult,
//                                                     List<SkuDetails> skuDetailsList) {
//                        // Process the result.
//                        Log.d(TAG,"queryProList onSkuDetailsResponse");
//                        mSkuDetailsList = skuDetailsList;
//                    }
//                });


        List<QueryProductDetailsParams.Product> productList = new ArrayList<>();
        QueryProductDetailsParams.Product subsProduct = QueryProductDetailsParams.Product.newBuilder()
                .setProductId(SUBS_PRODUCT_ID)
                .setProductType(BillingClient.ProductType.SUBS)
                .build();
        productList.add(subsProduct);

        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder()
                .setProductList(productList)
                .build();

        billingClient.queryProductDetailsAsync(
                params,
                new ProductDetailsResponseListener() {
                    @Override
                    public void onProductDetailsResponse(BillingResult billingResult, QueryProductDetailsResult productDetailsResult) {
                        // Process the result
                        Log.d(TAG,"queryProList onSkuDetailsResponse");
                        if(productDetailsResult != null && productDetailsResult.getProductDetailsList() != null && productDetailsResult.getProductDetailsList().size() > 0){
                            mSkuDetailsList = productDetailsResult.getProductDetailsList();
                        }
                    }
                }
        );
    }

    public boolean dataGotSuccess(){
        if(getSkuList() == null){
            return false;
        }
        return true;
    }

    public List<ProductDetails> getSkuList(){
        if(mSkuDetailsList == null || mSkuDetailsList.size() <= 0){
            return null;
        }
        return mSkuDetailsList;
    }

    public void buyPro(ProductDetails productDetails, Activity activity, String offerToken){

        // Retrieve a value for "productDetails" by calling queryProductDetailsAsync()
// Get the offerToken of the selected offer
//        String offerToken = productDetails
//                .getSubscriptionOfferDetails()
//                .get(selectedOfferIndex)
//                .getOfferToken();

        List<BillingFlowParams.ProductDetailsParams> productDetailsParamsList = new ArrayList<>();
        BillingFlowParams.ProductDetailsParams productDetailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(productDetails)
                .setOfferToken(offerToken)//productDetails.getSubscriptionOfferDetails().get(0).getOfferToken()
                .build();
        productDetailsParamsList.add(productDetailsParams);

        BillingFlowParams billingFlowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(productDetailsParamsList)
                .build();

// Launch the billing flow
        BillingResult billingResult = billingClient.launchBillingFlow(activity, billingFlowParams);
        if(billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK){

        } else{
            Toast.makeText(activity, "error code:" + billingResult.getResponseCode(), Toast.LENGTH_LONG).show();
        }
    }

    public void querySubsPurchases() {
        if (!billingClient.isReady()) {
            Log.e(TAG, "queryPurchases: BillingClient is not ready");
        }
        Log.d(TAG, "queryPurchases: SUBS");
//        Purchase.PurchasesResult result = billingClient.queryPurchases(BillingClient.SkuType.SUBS);
//        if (result == null) {
//            Log.i(TAG, "queryPurchases: null purchase result");
//            processPurchases(null);
//        } else {
//            if (result.getPurchasesList() == null) {
//                Log.i(TAG, "queryPurchases: null purchase list");
//                processPurchases(null);
//            } else {
//                processPurchases(result.getPurchasesList());
//            }
//        }

        billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build(),
                new PurchasesResponseListener() {
                    public void onQueryPurchasesResponse(
                            BillingResult billingResult,
                            List<Purchase> purchases) {
                        // Process the result
                        processPurchases(purchases);
                    }
                }
        );
    }

    public void queryPurchases() {
        if (!billingClient.isReady()) {
            Log.e(TAG, "queryPurchases: BillingClient is not ready");
        }
        Log.d(TAG, "queryPurchases: SUBS");
//        Purchase.PurchasesResult result = billingClient.queryPurchases(BillingClient.SkuType.INAPP);
//        if (result == null) {
//            Log.i(TAG, "queryPurchases: null purchase result");
//            processPurchases(null);
//        } else {
//            if (result.getPurchasesList() == null) {
//                Log.i(TAG, "queryPurchases: null purchase list");
//                processPurchases(null);
//            } else {
//                processPurchases(result.getPurchasesList());
//            }
//        }

        billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build(),
                new PurchasesResponseListener() {
                    public void onQueryPurchasesResponse(
                            BillingResult billingResult,
                            List<Purchase> purchases) {
                        // Process the result
                        processPurchases(purchases);
                    }
                }
        );
    }

    Purchase purchasedItem = null;

    Purchase purchasePendingItem = null;

    public Purchase getPurchasedItem() {
        return purchasedItem;
    }

    public Purchase getPurchasePendingItem() {
        return purchasePendingItem;
    }

    void processPurchases(List<Purchase> purchasesList){
        if(purchasesList == null){
            return;
        }
        for(Purchase purchase: purchasesList){
            if(purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED){
                purchasedItem = purchase;
                Log.d(TAG,"purchaes id:"+purchasedItem.getOrderId()
                        +" " +purchasedItem.getPurchaseTime() +" " +purchasedItem.getDeveloperPayload()
                        +" " +purchasedItem.isAutoRenewing() + " " +purchase.isAcknowledged() +" " +purchasedItem.getProducts());
                if(!purchase.isAcknowledged()){
                    acknowledgePurchase(purchase);
                }
            }
            if(purchase.getPurchaseState() == Purchase.PurchaseState.PENDING){
                purchasePendingItem = purchase;
            }
        }
        if(purchasedItem != null
                && purchasedItem.getProducts().size() > 0){
//            for(String productId : purchasedItem.getProducts()){
//                if(INAPP_NO_AD.equalsIgnoreCase(productId)){
//                    UIConfigManager.setBP_ED_INAPP_NOAD(true);
//                } else {
//                    UIConfigManager.setBP_ED_INAPP(true);
//                }
//            }
            ASharePreferenceUtils.putBoolean(SecurityMasterApp.getInstance(), ASharePreferenceUtils.PRO_VERSION, true);
        } else {
//            UIConfigManager.setBP_ED_INAPP(false);
//            UIConfigManager.setBP_ED_INAPP_NOAD(false);
            ASharePreferenceUtils.putBoolean(SecurityMasterApp.getInstance(), ASharePreferenceUtils.PRO_VERSION, false);
        }
        if(purchasesUpdatedIml != null){
            purchasesUpdatedIml.onUpdate(purchasesList);
        }
    }

    public static boolean isProVersion(){
        return ASharePreferenceUtils.getBoolean(SecurityMasterApp.getInstance(), ASharePreferenceUtils.PRO_VERSION, false);
    }

    /**
     * 从 Purchase JSON 解析订阅 base plan（monthly / yearly）。
     * {@link Purchase#getProducts()} 仅返回商品 ID {@link #SUBS_PRODUCT_ID}。
     */
    @Nullable
    public static String getBasePlanIdFromPurchase(@Nullable Purchase purchase) {
        if (purchase == null) {
            return null;
        }
        try {
            JSONObject json = new JSONObject(purchase.getOriginalJson());
            if (json.has("lineItems")) {
                JSONArray lineItems = json.getJSONArray("lineItems");
                if (lineItems.length() > 0) {
                    String basePlanId = lineItems.getJSONObject(0).optString("basePlanId", null);
                    if (basePlanId != null && !basePlanId.isEmpty()) {
                        return basePlanId;
                    }
                }
            }
        } catch (JSONException e) {
            Log.e(TAG, "getBasePlanIdFromPurchase failed", e);
        }
        return null;
    }

    private void acknowledgePurchase(Purchase purchase) {
        AcknowledgePurchaseParams acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.getPurchaseToken())
                .build();
        AcknowledgePurchaseResponseListener acknowledgePurchaseResponseListener = new AcknowledgePurchaseResponseListener() {
            @Override
            public void onAcknowledgePurchaseResponse(BillingResult billingResult) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    Log.i(TAG, "Acknowledge purchase success");
                } else {
                    Log.i(TAG, "Acknowledge purchase failed,code=" + billingResult.getResponseCode() + ",\nerrorMsg=" + billingResult.getDebugMessage());
                }
            }
        };
        billingClient.acknowledgePurchase(acknowledgePurchaseParams, acknowledgePurchaseResponseListener);
    }

    //查询最近的购买交易，并消耗商品
    // 注意：在 Billing Library 8.x 中，queryPurchaseHistoryAsync 已被移除
    // 购买历史记录现在通过 queryPurchasesAsync 来获取
    private void queryAndConsumePurchase() {
        // 在 Billing Library 8.x 中，购买历史记录功能已被移除
        // 如果需要查询历史记录，应该使用 queryPurchasesAsync 方法
        // 这个方法已经在 queryPurchases() 中实现了
        Log.d(TAG, "queryAndConsumePurchase: Purchase history query is no longer available in Billing Library 8.x");
    }
}
