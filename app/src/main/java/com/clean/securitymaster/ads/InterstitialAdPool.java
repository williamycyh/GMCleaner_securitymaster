package com.clean.securitymaster.ads;

import android.app.Activity;
import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

import com.clean.securitymaster.BuildConfig;

import java.util.concurrent.ConcurrentHashMap;

import static com.clean.securitymaster.ads.MyCommon.enableLog;

/**
 * 多广告位插屏统一调度器
 * 每个 UnitId 拥有独立 InterstitialHelper 实例，互不干扰
 */
public final class InterstitialAdPool {
    private final static String TAG = "InterstitialAdPool";
    private static void log(String msg){
        if(enableLog){
            Log.d(TAG, msg);
        }
    }
    private static final ConcurrentHashMap<String, InterstitialHelper> POOL = new ConcurrentHashMap<>();
    private static final AdFullScreenAd LEVELPLAY_INTERSTITIAL = new AdFullScreenAd();

    /** 获取或创建插屏实例（线程安全，懒加载） */
//    private static InterstitialHelper with(Context ctx, String unitId) {
//        return POOL.computeIfAbsent(unitId,
//                id -> new InterstitialHelper(ctx.getApplicationContext(), id));
//    }

    /* ========= 便捷静态方法 ========= */

    public static void load(Context ctx, String unitId) {
        if(BuildConfig.DEBUG){
            return;
        }
        log("load start");
        LEVELPLAY_INTERSTITIAL.loadFullScreen(ctx, unitId);
    }

    public static boolean isReady(String unitId) {
        return LEVELPLAY_INTERSTITIAL.isReady();
    }

    public static void show(String unitId,
                            @Nullable InterstitialHelper.AdCallback cb,
                            Activity activity, boolean showDialog) {
        if(BuildConfig.DEBUG){
            return;
        }
        log("show");
        boolean shown = LEVELPLAY_INTERSTITIAL.showAd(activity);
        if (cb != null) {
            cb.onFinish(shown);
        }
    }

    /// //
    public static void loadBackFullscreen(Context context){
        log("loadBackFullscreen");
        if(!isReady(AdUnit.ADUNIT_FULLSCREEN_BACK)){
            load(context, AdUnit.ADUNIT_FULLSCREEN_BACK);
        }
    }
    public static void showBackFullscreen(@Nullable InterstitialHelper.AdCallback cb,
                                          Activity activity){
        show(AdUnit.ADUNIT_FULLSCREEN_BACK, cb, activity, true);
    }


    public static void loadScanFullscreen(Context context){
        log("loadScanFullscreen");
        if(!isReady(MyCommon.getFullscreenUnit())){
            load(context, MyCommon.getFullscreenUnit());
        }
    }
    public static void showScanFullscreen(@Nullable InterstitialHelper.AdCallback cb,
                                          Activity activity){
        if(isReady(MyCommon.getFullscreenUnit())){
            show(MyCommon.getFullscreenUnit(), cb, activity, true);
        } else {
            showBackFullscreen(cb, activity);

            loadScanFullscreen(activity);
        }
    }

    //TODO：注意被覆盖
    public static void setLoadCallback(String unitId, Runnable callback){
        LEVELPLAY_INTERSTITIAL.setFullScreenLoadResult(new AdFullScreenAd.FullScreenLoadResult() {
            @Override
            public void onAdLoaded() {
                if (callback != null) callback.run();
            }

            @Override public void onAdDisplayed() {}
            @Override public void onAdHidden() {}
            @Override public void onAdClicked() {}
            @Override public void onAdLoadFailed() {}
            @Override public void onAdDisplayFailed() {}
        });
    }
}

