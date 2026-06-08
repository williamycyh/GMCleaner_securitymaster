package com.clean.securitymaster.ads;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import com.clean.securitymaster.R;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.VideoController;
import com.google.android.gms.ads.nativead.MediaView;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.ads.nativead.NativeAdView;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** 单广告位缓存 + 自动挂起渲染 + 有效期控制(30min)，与 GMPhoneCleaner_lab 一致（AdMob Native）。 */
public class NativeCacheHelper {

    public static final int TYPE_SMALL = 1;
    public static final int TYPE_BIG = 2;

    private static final Map<String, CachedAd> cacheMap = new HashMap<>();
    private static final long CACHE_DURATION_MS = 30 * 60 * 1000;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final long ADS_BIND_RETRY_MS = 200L;
    private static final int ADS_BIND_MAX_TRIES = 150;

    public interface NativeAdCallback {
        void onBindSuccess();

        void onBindFail();
    }

//    private static String nativeMinUnitId() {
//        if (AdUnit.ADUNIT_NATIVE_MIN != null && !AdUnit.ADUNIT_NATIVE_MIN.isEmpty()) {
//            return AdUnit.ADUNIT_NATIVE_MIN;
//        }
//        return MyCommon.getNativeUnit();
//    }

    public static void preloadBigNative(Context activity) {
//        preload(activity, MyCommon.getNativeUnit(), TYPE_BIG);
    }

    public static void preloadMinNative(Context activity) {
//        preload(activity, nativeMinUnitId(), TYPE_SMALL);
    }

    public static void preloadMainNative(Context activity) {
//        preloadBigNative(activity);
    }

    public static void bindMinNativePage(Activity activity, ViewGroup container, NativeAdCallback callback) {
//        bind(activity, container, nativeMinUnitId(), TYPE_SMALL, callback);
    }

    public static void bindMainNativePage(Activity activity, ViewGroup container, NativeAdCallback callback) {
//        bind(activity, container, MyCommon.getNativeUnit(), TYPE_BIG, callback);
    }

    public static void bindNativeFunctionPage(Activity activity, ViewGroup container, NativeAdCallback callback) {
//        bind(activity, container, MyCommon.getNativeUnit(), TYPE_BIG, callback);
    }

    private static final Set<String> loadingSet = new HashSet<>();

    private static void preload(Context context, String adUnitId, int type) {
//        if (!MyCommon.isAdShow() || !AdCenter.Companion.getLevelPlayInited()) {
//            return;
//        }
//        MyCommon.log("NativeCacheHelper", "preload native");
//        if (isAdCached(adUnitId) || loadingSet.contains(adUnitId)) return;
//        loadingSet.add(adUnitId);
//
//        AdLoader adLoader = new AdLoader.Builder(context, adUnitId)
//                .forNativeAd(nativeAd -> {
//                    MyCommon.log("NativeCacheHelper", "preload native onNativeAdLoaded");
//                    cacheAd(adUnitId, nativeAd);
//                    loadingSet.remove(adUnitId);
//                })
//                .withAdListener(new com.google.android.gms.ads.AdListener() {
//                    @Override
//                    public void onAdFailedToLoad(LoadAdError loadAdError) {
//                        MyCommon.log("NativeCacheHelper", "preload native onNativeAdLoadFailed:" + loadAdError.getMessage());
//                        loadingSet.remove(adUnitId);
//                    }
//                })
//                .build();
//
//        adLoader.loadAd(new AdRequest.Builder().build());
    }

    public static void bind(Activity activity, ViewGroup container, String adUnitId, int type, NativeAdCallback callback) {
//        if (!MyCommon.isAdShow()) {
//            callback.onBindFail();
//            return;
//        }
//        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
//            MyCommon.log("NativeCacheHelper", "bind native failed: activity invalid");
//            callback.onBindFail();
//            return;
//        }
//        if (!AdCenter.Companion.getLevelPlayInited()) {
//            MyCommon.log("NativeCacheHelper", "bind native: Ads SDK not ready, will retry");
//            scheduleBindWhenAdsReady(activity, container, adUnitId, type, callback, 0);
//            return;
//        }
//
//        bindInternal(activity, container, adUnitId, type, callback);
    }

    private static void scheduleBindWhenAdsReady(
            Activity activity, ViewGroup container, String adUnitId, int type,
            NativeAdCallback callback, int attempt) {
        if (attempt >= ADS_BIND_MAX_TRIES) {
            MyCommon.log("NativeCacheHelper", "bind native failed: Ads SDK init timeout");
            callback.onBindFail();
            return;
        }
        MAIN_HANDLER.postDelayed(() -> {
            if (!MyCommon.isAdShow()) {
                callback.onBindFail();
                return;
            }
            if (activity.isFinishing() || activity.isDestroyed()) {
                MyCommon.log("NativeCacheHelper", "bind native failed: activity gone while waiting Ads SDK");
                callback.onBindFail();
                return;
            }
            if (!AdCenter.Companion.getLevelPlayInited()) {
                scheduleBindWhenAdsReady(activity, container, adUnitId, type, callback, attempt + 1);
                return;
            }
            bindInternal(activity, container, adUnitId, type, callback);
        }, ADS_BIND_RETRY_MS);
    }

    private static void bindInternal(Activity activity, ViewGroup container, String adUnitId, int type, NativeAdCallback callback) {
        MyCommon.log("NativeCacheHelper", "bind native");
        CachedAd cached = cacheMap.get(adUnitId);
        if (cached != null && !isExpired(cached)) {
            MyCommon.log("NativeCacheHelper", "bind native cached");
            NativeAdView adView = createNativeAdView(activity, type);
            populateNativeAdView(cached.nativeAd, adView, type);
            container.removeAllViews();
            container.addView(adView);
            cacheMap.remove(adUnitId);
            callback.onBindSuccess();
            preload(activity, adUnitId, type);
            return;
        }

        AdLoader adLoader = new AdLoader.Builder(activity, adUnitId)
                .forNativeAd(nativeAd -> {
                    MyCommon.log("NativeCacheHelper", "bind native onNativeAdLoaded");
                    if (activity.isFinishing() || activity.isDestroyed()) {
                        MyCommon.log("NativeCacheHelper", "Activity is finishing/destroyed, skip binding ad");
                        nativeAd.destroy();
                        callback.onBindFail();
                        return;
                    }
                    NativeAdView adView = createNativeAdView(activity, type);
                    populateNativeAdView(nativeAd, adView, type);
                    container.removeAllViews();
                    container.addView(adView);
                    callback.onBindSuccess();
                    preload(activity, adUnitId, type);
                })
                .withAdListener(new com.google.android.gms.ads.AdListener() {
                    @Override
                    public void onAdFailedToLoad(LoadAdError loadAdError) {
                        MyCommon.log("NativeCacheHelper", "bind native onNativeAdLoadFailed:");
                        callback.onBindFail();
                        preload(activity, adUnitId, type);
                    }
                })
                .build();

        adLoader.loadAd(new AdRequest.Builder().build());
    }

    public static boolean isAdCached(String adUnitId) {
        CachedAd cached = cacheMap.get(adUnitId);
        return cached != null && !isExpired(cached);
    }

    public static void cacheAd(String adUnitId, NativeAd nativeAd) {
        CachedAd old = cacheMap.put(adUnitId, new CachedAd(nativeAd, System.currentTimeMillis()));
        if (old != null && old.nativeAd != null) {
            old.nativeAd.destroy();
        }
    }

    private static boolean isExpired(CachedAd cached) {
        return System.currentTimeMillis() - cached.timestamp > CACHE_DURATION_MS;
    }

    private static NativeAdView createNativeAdView(Context context, int type) {
        LayoutInflater inflater = LayoutInflater.from(context);
        if (type == TYPE_SMALL) {
            return (NativeAdView) inflater.inflate(R.layout.adslot_native_small_layout, null);
        } else {
            return (NativeAdView) inflater.inflate(R.layout.adslot_native_big_layout, null);
        }
    }

    private static void populateNativeAdView(NativeAd nativeAd, NativeAdView adView, int type) {
        MediaView mediaView = adView.findViewById(R.id.ad_media);
        adView.setMediaView(mediaView);

        adView.setHeadlineView(adView.findViewById(R.id.ad_headline));
        adView.setBodyView(adView.findViewById(R.id.ad_body));
        adView.setCallToActionView(adView.findViewById(R.id.ad_call_to_action));
        adView.setIconView(adView.findViewById(R.id.ad_app_icon));
        adView.setPriceView(adView.findViewById(R.id.ad_price));
        adView.setStarRatingView(adView.findViewById(R.id.ad_stars));
        adView.setStoreView(adView.findViewById(R.id.ad_store));
        adView.setAdvertiserView(adView.findViewById(R.id.ad_advertiser));

        if (adView.getHeadlineView() instanceof TextView) {
            ((TextView) adView.getHeadlineView()).setText(nativeAd.getHeadline());
        }
        if (type != TYPE_SMALL && mediaView != null && nativeAd.getMediaContent() != null) {
            mediaView.setMediaContent(nativeAd.getMediaContent());
        }

        if (nativeAd.getBody() == null || adView.getBodyView() == null) {
            if (adView.getBodyView() != null) {
                adView.getBodyView().setVisibility(View.INVISIBLE);
            }
        } else {
            adView.getBodyView().setVisibility(View.VISIBLE);
            ((TextView) adView.getBodyView()).setText(nativeAd.getBody());
        }

        if (nativeAd.getCallToAction() == null || adView.getCallToActionView() == null) {
            if (adView.getCallToActionView() != null) {
                adView.getCallToActionView().setVisibility(View.INVISIBLE);
            }
        } else {
            adView.getCallToActionView().setVisibility(View.VISIBLE);
            ((Button) adView.getCallToActionView()).setText(nativeAd.getCallToAction());
        }

        if (nativeAd.getIcon() == null || adView.getIconView() == null) {
            if (adView.getIconView() != null) {
                adView.getIconView().setVisibility(View.GONE);
            }
        } else {
            ((ImageView) adView.getIconView()).setImageDrawable(nativeAd.getIcon().getDrawable());
            adView.getIconView().setVisibility(View.VISIBLE);
        }

        if (nativeAd.getPrice() == null || adView.getPriceView() == null) {
            if (adView.getPriceView() != null) {
                adView.getPriceView().setVisibility(View.INVISIBLE);
            }
        } else {
            adView.getPriceView().setVisibility(View.VISIBLE);
            ((TextView) adView.getPriceView()).setText(nativeAd.getPrice());
        }

        if (nativeAd.getStore() == null || adView.getStoreView() == null) {
            if (adView.getStoreView() != null) {
                adView.getStoreView().setVisibility(View.INVISIBLE);
            }
        } else {
            adView.getStoreView().setVisibility(View.VISIBLE);
            ((TextView) adView.getStoreView()).setText(nativeAd.getStore());
        }

        if (nativeAd.getStarRating() == null || adView.getStarRatingView() == null) {
            if (adView.getStarRatingView() != null) {
                adView.getStarRatingView().setVisibility(View.INVISIBLE);
            }
        } else {
            ((RatingBar) adView.getStarRatingView()).setRating(nativeAd.getStarRating().floatValue());
            adView.getStarRatingView().setVisibility(View.VISIBLE);
        }

        if (nativeAd.getAdvertiser() == null || adView.getAdvertiserView() == null) {
            if (adView.getAdvertiserView() != null) {
                adView.getAdvertiserView().setVisibility(View.INVISIBLE);
            }
        } else {
            ((TextView) adView.getAdvertiserView()).setText(nativeAd.getAdvertiser());
            adView.getAdvertiserView().setVisibility(View.VISIBLE);
        }

        adView.setNativeAd(nativeAd);

        if (nativeAd.getMediaContent() != null) {
            VideoController vc = nativeAd.getMediaContent().getVideoController();
            if (nativeAd.getMediaContent().hasVideoContent()) {
                vc.setVideoLifecycleCallbacks(new VideoController.VideoLifecycleCallbacks() {
                    @Override
                    public void onVideoEnd() {
                        super.onVideoEnd();
                    }
                });
            }
        }
    }

    private static class CachedAd {
        NativeAd nativeAd;
        long timestamp;

        CachedAd(NativeAd nativeAd, long time) {
            this.nativeAd = nativeAd;
            this.timestamp = time;
        }
    }
}
