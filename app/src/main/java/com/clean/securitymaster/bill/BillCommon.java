package com.clean.securitymaster.bill;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.widget.Toast;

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
import com.android.billingclient.api.QueryPurchasesParams;
import com.clean.securitymaster.SecurityMasterApp;
import com.clean.securitymaster.ads.ASharePreferenceUtils;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

public class BillCommon {
//            skuList.add("one_month_pro");//2.99$
////        skuList.add("six_months_pro");
////        skuList.add("three_month_pro");
//        skuList.add("one_year_pro");//12.99$

    public static final String ONE_MONTH_PRO = "one_month_subs";
    public static final String ONE_YEAR_PRO = "one_year_pro";

//    public static final String INAPP_NO_AD = "no_ads_pro_id";
//    public static final String INAPP_PRO = "all_life_pro_id";


    private static BillCommon instance = new BillCommon();
    private BillCommon(){}
    public static BillCommon getInstance(){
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

        billingClient =  BillingClient.newBuilder(context)
                .setListener(purchaseUpdateListener)
                .enablePendingPurchases()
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
        QueryProductDetailsParams.Product product_one_month= QueryProductDetailsParams.Product.newBuilder()
                .setProductId(ONE_MONTH_PRO)
                .setProductType(BillingClient.ProductType.SUBS)
                .build();

//        QueryProductDetailsParams.Product product_one_year= QueryProductDetailsParams.Product.newBuilder()
//                .setProductId(ONE_YEAR_PRO)
//                .setProductType(BillingClient.ProductType.SUBS)
//                .build();
        productList.add(product_one_month);
//        productList.add(product_one_year);

        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder()
                .setProductList(productList)
                .build();

        billingClient.queryProductDetailsAsync(
                params,
                new ProductDetailsResponseListener() {
                    public void onProductDetailsResponse(BillingResult billingResult, List<ProductDetails> productDetailsList) {
                        // Process the result
                        Log.d(TAG,"queryProList onSkuDetailsResponse");
                        if(productDetailsList != null && productDetailsList.size() > 0){
                            mSkuDetailsList = productDetailsList;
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
    private void queryAndConsumePurchase() {
        //queryPurchases() 方法会使用 Google Play 商店应用的缓存，而不会发起网络请求
        billingClient.queryPurchaseHistoryAsync(BillingClient.SkuType.INAPP,
                new PurchaseHistoryResponseListener() {
                    @Override
                    public void onPurchaseHistoryResponse(BillingResult billingResult,
                                                          List<PurchaseHistoryRecord> purchaseHistoryRecordList) {
                        {
                            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && purchaseHistoryRecordList != null) {
                                for (PurchaseHistoryRecord purchaseHistoryRecord : purchaseHistoryRecordList) {
                                    // Process the result.
                                    //确认购买交易，不然三天后会退款给用户
                                    try {
                                        Purchase purchase = new Purchase(purchaseHistoryRecord.getOriginalJson(), purchaseHistoryRecord.getSignature());
//                                        Log.d("yanghui","history id:"+purchase.getOrderId()
//                                                +" " +purchase.getPurchaseTime() +" " +purchase.getDeveloperPayload()
//                                                +" " +purchase.isAutoRenewing() + " " +purchase.isAcknowledged() +" " +purchase.getPurchaseToken());

                                        if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
                                            //消耗品 开始消耗
//                                            consumePuchase(purchase, consumeImmediately);
                                            //确认购买交易
                                            if (!purchase.isAcknowledged()) {
                                                acknowledgePurchase(purchase);
                                            }
                                            //TODO：这里可以添加订单找回功能，防止变态用户付完钱就杀死App的这种
                                        }
                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                    }
                                }
                            }
                        }
                    }
                });
    }
}
