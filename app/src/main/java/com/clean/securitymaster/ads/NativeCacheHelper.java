package com.clean.securitymaster.ads;

import android.app.Activity;
import android.content.Context;
import android.view.ViewGroup;

//import com.applovin.mediation.MaxAd;
//import com.applovin.mediation.MaxError;
//import com.applovin.mediation.nativeAds.MaxNativeAdListener;
//import com.applovin.mediation.nativeAds.MaxNativeAdLoader;
//import com.applovin.mediation.nativeAds.MaxNativeAdView;
//import com.applovin.mediation.nativeAds.MaxNativeAdViewBinder;
import com.clean.securitymaster.R;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;


/** 单广告位缓存 + 自动挂起渲染 + 有效期控制(30min) */
public class NativeCacheHelper {
    private static final AdNativeAdCenter LEVELPLAY_NATIVE_CENTER = new AdNativeAdCenter();

//    public static final int TYPE_SMALL = 1;
//    public static final int TYPE_BIG = 2;
//
//    private static final Map<String, CachedAd> cacheMap = new HashMap<>();
//    private static final long CACHE_DURATION_MS = 30 * 60 * 1000; // 30分钟缓存
//
    public interface NativeAdCallback {
        void onBindSuccess();
        void onBindFail();
    }

    public static void preloadMainNative(Context activity){
        LEVELPLAY_NATIVE_CENTER.preloadNative(activity, MyCommon.getNativeUnit());
    }
    public static void bindMainNativePage(Activity activity, ViewGroup container, NativeAdCallback callback){
//        NativeCacheHelper.bind(activity, container, AdUnit.ADUNIT_NATIVE, NativeCacheHelper.TYPE_BIG, callback);
    }
//
////    public static void preloadFunNative(Context activity){
////        NativeCacheHelper.preload(activity, AdUnit.ADUNIT_NATIVE_2, TYPE_BIG);
////    }
    public static void bindNativeFunctionPage(Activity activity, ViewGroup container, NativeAdCallback callback){
//        NativeCacheHelper.bind(activity, container, AdUnit.ADUNIT_NATIVE, NativeCacheHelper.TYPE_BIG, callback);
    }
//
//    private static final Set<String> loadingSet = new HashSet<>();
//    private static void preload(Context context, String adUnitId, int type) {
////        if(!MyCommon.isAdShow()){
////            return;
////        }
//        MyCommon.log("NativeCacheHelper", "preload native");
//        if (isAdCached(adUnitId) || loadingSet.contains(adUnitId)) return;
//        loadingSet.add(adUnitId);
//
//        MaxNativeAdLoader loader = new MaxNativeAdLoader(adUnitId, context);
//        loader.setNativeAdListener(new MaxNativeAdListener() {
//            @Override
//            public void onNativeAdLoaded(MaxNativeAdView adView, MaxAd ad) {
//                MyCommon.log("NativeCacheHelper", "preload native onNativeAdLoaded");
//                cacheAd(adUnitId, adView, ad);
//                loadingSet.remove(adUnitId);
//            }
//
//            @Override
//            public void onNativeAdLoadFailed(String unitId, MaxError error) {
//                // 忽略失败，可定时重试
//                MyCommon.log("NativeCacheHelper", "preload native onNativeAdLoadFailed:"+error.getMessage());
//                MyCommon.log("NativeCacheHelper", "preload native onNativeAdLoadFailed:"+error.getWaterfall());
//
//                loadingSet.remove(adUnitId);
//            }
//        });
//        loader.loadAd(createNativeAdView(context, type));
//    }
//
//    public static void bind(Activity activity, ViewGroup container, String adUnitId, int type, NativeAdCallback callback) {
////        if(!MyCommon.isAdShow()){
////            callback.onAdFailed();
////            return;
////        }
//        MyCommon.log("NativeCacheHelper", "bind native");
//        CachedAd cached = cacheMap.get(adUnitId);
//        if (cached != null && !isExpired(cached) && cached.adView.getParent() == null) {
//            MyCommon.log("NativeCacheHelper", "bind native cached");
//            container.removeAllViews();
//            container.addView(cached.adView);
//            cacheMap.remove(adUnitId);
//            callback.onBindSuccess();
//
//            preload(activity, adUnitId, type);
//            return;
//        }
//
//        MaxNativeAdLoader loader = new MaxNativeAdLoader(adUnitId, activity);
//        loader.setNativeAdListener(new MaxNativeAdListener() {
//            @Override
//            public void onNativeAdLoaded(MaxNativeAdView adView, MaxAd ad) {
//                MyCommon.log("NativeCacheHelper", "bind native onNativeAdLoaded");
//                container.removeAllViews();
//                container.addView(adView);
//                callback.onBindSuccess();
//
//                //load next
//                preload(activity, adUnitId, type);
//            }
//
//            @Override
//            public void onNativeAdLoadFailed(String unitId, MaxError error) {
//                MyCommon.log("NativeCacheHelper", "bind native onNativeAdLoadFailed:");
//                callback.onBindFail();
//
//                //load next
//                preload(activity, adUnitId, type);
//            }
//
//            @Override
//            public void onNativeAdClicked(MaxAd ad) {
//                // 点击事件处理（可选）
//            }
//        });
//        loader.loadAd(createNativeAdView(activity, type));
//    }
//
//    public static boolean isAdCached(String adUnitId) {
//        CachedAd cached = cacheMap.get(adUnitId);
//        return cached != null && !isExpired(cached);
//    }
//
//    public static void cacheAd(String adUnitId, MaxNativeAdView adView, MaxAd ad) {
//        cacheMap.put(adUnitId, new CachedAd(adView, System.currentTimeMillis(), ad));
//    }
//
//    private static boolean isExpired(CachedAd cached) {
//        if(System.currentTimeMillis() - cached.timestamp > CACHE_DURATION_MS){
//            return true;
//        }
//        if(cached.maxAd.getNativeAd() != null && cached.maxAd.getNativeAd().isExpired()){
//            return true;
//        }
//        return false;
//    }

//    private static MaxNativeAdView createNativeAdView(Context context, int type) {
//        MaxNativeAdView adView;
//        if (type == TYPE_SMALL) {
//            adView = createNativeAdViewForMin(context);
//        } else {
//            adView = createNativeAdViewForBig(context);
//        }
//        return adView;
//    }
//
//    private static class CachedAd {
//        MaxNativeAdView adView;
//        long timestamp;
//
//        MaxAd maxAd;
//
//        CachedAd(MaxNativeAdView view, long time, MaxAd maxAd) {
//            this.adView = view;
//            this.timestamp = time;
//            this.maxAd = maxAd;
//        }
//    }

//    private static MaxNativeAdView createNativeAdViewForMin(Context ctx) {
//        ApproveNativeBuilder b = new ApproveNativeBuilder(R.layout.musddown_native_big);
//        b.setTitleTextViewId(R.id.musviddown__title_text_view);
//        b.setAdvertiserTextViewId(R.id.musviddown_advertiser_text_view);
//        b.setBodyTextViewId(R.id.musviddown_body_text_view);
//        b.setIconImageViewId(R.id.musviddown_icon_image_view);
//        b.setIconContentView(R.id.musviddown_icon_view);
//        b.setOptionsContentViewGroupId(R.id.options_view);
//        b.setOptionsContentFrameLayout(R.id.options_view);
//        b.setCallToActionButtonId(R.id.musviddown_cta_button);
//        MaxNativeAdViewBinder binder = b.build();
//        return new MaxNativeAdView(binder, ctx);
//    }
//
//    private static MaxNativeAdView createNativeAdViewForBig(Context ctx) {
//        ApproveNativeBuilder b = new ApproveNativeBuilder(R.layout.musddown_native_big);
//        b.setTitleTextViewId(R.id.musviddown__title_text_view);
//        b.setAdvertiserTextViewId(R.id.musviddown_advertiser_text_view);
//        b.setBodyTextViewId(R.id.musviddown_body_text_view);
//        b.setIconImageViewId(R.id.musviddown_icon_image_view);
//        b.setIconContentView(R.id.musviddown_icon_view);
//        b.setOptionsContentViewGroupId(R.id.options_view);
//        b.setOptionsContentFrameLayout(R.id.options_view);
//        b.setMediaContentViewGroupId(R.id.musviddown_media_content_view);
//        b.setMediaContentFrameLayout(R.id.musviddown_media_content_view);
//        b.setCallToActionButtonId(R.id.musviddown_cta_button);
//        MaxNativeAdViewBinder binder = b.build();
//        return new MaxNativeAdView(binder, ctx);
//    }
}

