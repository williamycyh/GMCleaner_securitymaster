package com.clean.securitymaster.pro;

import android.app.Activity;

import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.clean.securitymaster.utils.BillUtils;

import java.util.List;

/**
 * Compatibility wrapper for old BillCommon API.
 * Internally delegates to the existing BillUtils implementation.
 */
public final class PurchaseUtils {
    public static final String SUBS_PRODUCT_ID = BillUtils.SUBS_PRODUCT_ID;
    public static final String BASE_PLAN_MONTHLY = BillUtils.BASE_PLAN_MONTHLY;
    public static final String BASE_PLAN_YEARLY = BillUtils.BASE_PLAN_YEARLY;

    /** @deprecated Use {@link #SUBS_PRODUCT_ID} */
    public static final String ONE_MONTH_PRO = BillUtils.ONE_MONTH_PRO;
    /** @deprecated Use {@link #BASE_PLAN_YEARLY} */
    public static final String ONE_YEAR_PRO = BillUtils.ONE_YEAR_PRO;

    private static final PurchaseUtils INSTANCE = new PurchaseUtils();

    private PurchaseUtils() {}

    public static PurchaseUtils getInstance() {
        return INSTANCE;
    }

    public interface PurchasesUpdatedIml {
        void onUpdate(List<Purchase> purchasesList);
    }

    public void setPurchasesUpdatedIml(PurchasesUpdatedIml purchasesUpdatedIml) {
        BillUtils.getInstance().setPurchasesUpdatedIml(purchasesUpdatedIml::onUpdate);
    }

    public boolean dataGotSuccess() {
        return BillUtils.getInstance().dataGotSuccess();
    }

    public List<ProductDetails> getSkuList() {
        return BillUtils.getInstance().getSkuList();
    }

    public void buyPro(ProductDetails productDetails, Activity activity, String offerToken) {
        BillUtils.getInstance().buyPro(productDetails, activity, offerToken);
    }

    public Purchase getPurchasedItem() {
        return BillUtils.getInstance().getPurchasedItem();
    }

    public Purchase getPurchasePendingItem() {
        return BillUtils.getInstance().getPurchasePendingItem();
    }

    public static boolean isProVersion() {
        return BillUtils.isProVersion();
    }

    public static String getBasePlanIdFromPurchase(Purchase purchase) {
        return BillUtils.getBasePlanIdFromPurchase(purchase);
    }
}
