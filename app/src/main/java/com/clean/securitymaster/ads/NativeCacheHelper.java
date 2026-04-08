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
import android.widget.TextView;

import com.clean.securitymaster.R;
import com.ironsource.mediationsdk.adunit.adapter.utility.AdInfo;
import com.ironsource.mediationsdk.ads.nativead.LevelPlayMediaView;
import com.ironsource.mediationsdk.ads.nativead.LevelPlayNativeAd;
import com.ironsource.mediationsdk.ads.nativead.LevelPlayNativeAdListener;
import com.ironsource.mediationsdk.ads.nativead.NativeAdLayout;
import com.ironsource.mediationsdk.logger.IronSourceError;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** 单广告位缓存 + 自动挂起渲染 + 有效期控制(30min)，底层使用 LevelPlay Native。 */
public class NativeCacheHelper {

    public static final int TYPE_SMALL = 1;
    public static final int TYPE_BIG = 2;

    private static final Map<String, CachedAd> cacheMap = new HashMap<>();
    private static final long CACHE_DURATION_MS = 30 * 60 * 1000;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final long LEVELPLAY_BIND_RETRY_MS = 200L;
    /** 最长约 30s，等待 LevelPlay 初始化后再 bind（避免首页 onResume 早于 init 成功） */
    private static final int LEVELPLAY_BIND_MAX_TRIES = 150;

    public interface NativeAdCallback {
        void onBindSuccess();

        void onBindFail();
    }

    private static String nativeMinUnitId() {
        if (AdUnit.ADUNIT_NATIVE_MIN != null && !AdUnit.ADUNIT_NATIVE_MIN.isEmpty()) {
            return AdUnit.ADUNIT_NATIVE_MIN;
        }
        return MyCommon.getNativeUnit();
    }

    public static void preloadBigNative(Context activity) {
        preload(activity, MyCommon.getNativeUnit(), TYPE_BIG);
    }

    public static void preloadMinNative(Context activity) {
        preload(activity, nativeMinUnitId(), TYPE_SMALL);
    }

    public static void preloadMainNative(Context activity) {
        preloadBigNative(activity);
    }

    public static void bindMinNativePage(Activity activity, ViewGroup container, NativeAdCallback callback) {
        bind(activity, container, nativeMinUnitId(), TYPE_SMALL, callback);
    }

    public static void bindMainNativePage(Activity activity, ViewGroup container, NativeAdCallback callback) {
        bind(activity, container, MyCommon.getNativeUnit(), TYPE_BIG, callback);
    }

    public static void bindNativeFunctionPage(Activity activity, ViewGroup container, NativeAdCallback callback) {
        bind(activity, container, MyCommon.getNativeUnit(), TYPE_BIG, callback);
    }

    private static final Set<String> loadingSet = new HashSet<>();

    private static void preload(Context context, String adUnitId, int type) {
        if (!MyCommon.isAdShow() || !AdCenter.Companion.getLevelPlayInited()) {
            return;
        }
        MyCommon.log("NativeCacheHelper", "preload native");
        if (isAdCached(adUnitId) || loadingSet.contains(adUnitId)) return;
        loadingSet.add(adUnitId);

        LevelPlayNativeAd ad = buildNativeAd(context, adUnitId, new LevelPlayNativeAdListener() {
            @Override
            public void onAdLoaded(LevelPlayNativeAd nativeAd, AdInfo adInfo) {
                MyCommon.log("NativeCacheHelper", "preload native onNativeAdLoaded");
                cacheAd(adUnitId, nativeAd);
                loadingSet.remove(adUnitId);
            }

            @Override
            public void onAdLoadFailed(LevelPlayNativeAd nativeAd, IronSourceError error) {
                MyCommon.log("NativeCacheHelper", "preload native onNativeAdLoadFailed:" + (error == null ? "" : error.getErrorMessage()));
                loadingSet.remove(adUnitId);
            }

            @Override
            public void onAdClicked(LevelPlayNativeAd nativeAd, AdInfo adInfo) {}

            @Override
            public void onAdImpression(LevelPlayNativeAd nativeAd, AdInfo adInfo) {}
        });
        if (ad != null) {
            ad.loadAd();
        } else {
            loadingSet.remove(adUnitId);
        }
    }

    public static void bind(Activity activity, ViewGroup container, String adUnitId, int type, NativeAdCallback callback) {
        if (!MyCommon.isAdShow()) {
            callback.onBindFail();
            return;
        }
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            MyCommon.log("NativeCacheHelper", "bind native failed: activity invalid");
            callback.onBindFail();
            return;
        }
        if (!AdCenter.Companion.getLevelPlayInited()) {
            MyCommon.log("NativeCacheHelper", "bind native: LevelPlay not ready, will retry");
            scheduleBindWhenLevelPlayReady(activity, container, adUnitId, type, callback, 0);
            return;
        }

        bindInternal(activity, container, adUnitId, type, callback);
    }

    private static void scheduleBindWhenLevelPlayReady(
            Activity activity, ViewGroup container, String adUnitId, int type,
            NativeAdCallback callback, int attempt) {
        if (attempt >= LEVELPLAY_BIND_MAX_TRIES) {
            MyCommon.log("NativeCacheHelper", "bind native failed: LevelPlay init timeout");
            callback.onBindFail();
            return;
        }
        MAIN_HANDLER.postDelayed(() -> {
            if (!MyCommon.isAdShow()) {
                callback.onBindFail();
                return;
            }
            if (activity.isFinishing() || activity.isDestroyed()) {
                MyCommon.log("NativeCacheHelper", "bind native failed: activity gone while waiting LevelPlay");
                callback.onBindFail();
                return;
            }
            if (!AdCenter.Companion.getLevelPlayInited()) {
                scheduleBindWhenLevelPlayReady(activity, container, adUnitId, type, callback, attempt + 1);
                return;
            }
            bindInternal(activity, container, adUnitId, type, callback);
        }, LEVELPLAY_BIND_RETRY_MS);
    }

    private static void bindInternal(Activity activity, ViewGroup container, String adUnitId, int type, NativeAdCallback callback) {
        MyCommon.log("NativeCacheHelper", "bind native");
        CachedAd cached = cacheMap.get(adUnitId);
        if (cached != null && !isExpired(cached)) {
            MyCommon.log("NativeCacheHelper", "bind native cached");

            if (renderIntoContainer(activity, container, cached.nativeAd, type)) {
                cacheMap.remove(adUnitId);
                callback.onBindSuccess();
                preload(activity, adUnitId, type);
            } else {
                callback.onBindFail();
            }
            return;
        }

        LevelPlayNativeAd ad = buildNativeAd(activity, adUnitId, new LevelPlayNativeAdListener() {
            @Override
            public void onAdLoaded(LevelPlayNativeAd nativeAd, AdInfo adInfo) {
                MyCommon.log("NativeCacheHelper", "bind native onNativeAdLoaded");

                if (activity.isFinishing() || activity.isDestroyed()) {
                    MyCommon.log("NativeCacheHelper", "Activity is finishing/destroyed, skip binding ad");
                    nativeAd.destroyAd();
                    callback.onBindFail();
                    return;
                }

                if (renderIntoContainer(activity, container, nativeAd, type)) {
                    callback.onBindSuccess();
                } else {
                    callback.onBindFail();
                }

                preload(activity, adUnitId, type);
            }

            @Override
            public void onAdLoadFailed(LevelPlayNativeAd nativeAd, IronSourceError error) {
                MyCommon.log("NativeCacheHelper", "bind native onNativeAdLoadFailed:");
                callback.onBindFail();
                preload(activity, adUnitId, type);
            }

            @Override
            public void onAdClicked(LevelPlayNativeAd nativeAd, AdInfo adInfo) {}

            @Override
            public void onAdImpression(LevelPlayNativeAd nativeAd, AdInfo adInfo) {}
        });

        if (ad != null) {
            ad.loadAd();
        } else {
            callback.onBindFail();
        }
    }

    private static LevelPlayNativeAd buildNativeAd(Context context, String adUnitId, LevelPlayNativeAdListener listener) {
        try {
            LevelPlayNativeAd.Builder builder = new LevelPlayNativeAd.Builder()
                    .withPlacementName(adUnitId)
                    .withListener(listener);
            if (context instanceof Activity) {
                builder.withActivity((Activity) context);
            }
            return builder.build();
        } catch (Throwable e) {
            MyCommon.log("NativeCacheHelper", "build native exception");
            return null;
        }
    }

    public static boolean isAdCached(String adUnitId) {
        CachedAd cached = cacheMap.get(adUnitId);
        return cached != null && !isExpired(cached);
    }

    public static void cacheAd(String adUnitId, LevelPlayNativeAd nativeAd) {
        CachedAd old = cacheMap.put(adUnitId, new CachedAd(nativeAd, System.currentTimeMillis()));
        if (old != null && old.nativeAd != null) {
            old.nativeAd.destroyAd();
        }
    }

    private static boolean isExpired(CachedAd cached) {
        return System.currentTimeMillis() - cached.timestamp > CACHE_DURATION_MS;
    }

    private static NativeAdLayout createNativeAdView(Context context, int type) {
        LayoutInflater inflater = LayoutInflater.from(context);
        if (type == TYPE_SMALL) {
            return (NativeAdLayout) inflater.inflate(R.layout.musviddown_native_small_layout, null);
        } else {
            return (NativeAdLayout) inflater.inflate(R.layout.musviddown_native_big_layout, null);
        }
    }

    private static boolean renderIntoContainer(Activity activity, ViewGroup container, LevelPlayNativeAd nativeAd, int type) {
        try {
            NativeAdLayout adView = createNativeAdView(activity, type);
            TextView title = adView.findViewById(R.id.ad_headline);
            TextView body = adView.findViewById(R.id.ad_body);
            TextView advertiser = adView.findViewById(R.id.ad_advertiser);
            Button cta = adView.findViewById(R.id.ad_call_to_action);
            ImageView icon = adView.findViewById(R.id.ad_app_icon);
            LevelPlayMediaView media = adView.findViewById(R.id.ad_media);

            adView.setTitleView(title);
            adView.setBodyView(body);
            adView.setAdvertiserView(advertiser);
            adView.setCallToActionView(cta);
            adView.setIconView(icon);
            if (media != null) {
                adView.setMediaView(media);
                media.setVisibility(type == TYPE_SMALL ? View.GONE : View.VISIBLE);
            }

            if (title != null) title.setText(nativeAd.getTitle());
            if (body != null) {
                String text = nativeAd.getBody();
                if (text == null || text.isEmpty()) {
                    body.setVisibility(View.GONE);
                } else {
                    body.setVisibility(View.VISIBLE);
                    body.setText(text);
                }
            }
            if (advertiser != null) {
                String text = nativeAd.getAdvertiser();
                if (text == null || text.isEmpty()) {
                    advertiser.setVisibility(View.GONE);
                } else {
                    advertiser.setVisibility(View.VISIBLE);
                    advertiser.setText(text);
                }
            }
            if (cta != null) {
                String text = nativeAd.getCallToAction();
                if (text == null || text.isEmpty()) {
                    cta.setVisibility(View.GONE);
                } else {
                    cta.setVisibility(View.VISIBLE);
                    cta.setText(text);
                }
            }
            if (icon != null) {
                LevelPlayNativeAd nativeData = nativeAd;
                if (nativeData.getIcon() != null && nativeData.getIcon().getDrawable() != null) {
                    icon.setVisibility(View.VISIBLE);
                    icon.setImageDrawable(nativeData.getIcon().getDrawable());
                } else {
                    icon.setVisibility(View.GONE);
                }
            }

            container.removeAllViews();
            container.addView(adView);
            adView.registerNativeAdViews(nativeAd);
            return true;
        } catch (Throwable e) {
            MyCommon.log("NativeCacheHelper", "render native exception");
            return false;
        }
    }

    private static class CachedAd {
        LevelPlayNativeAd nativeAd;
        long timestamp;

        CachedAd(LevelPlayNativeAd nativeAd, long time) {
            this.nativeAd = nativeAd;
            this.timestamp = time;
        }
    }
}
