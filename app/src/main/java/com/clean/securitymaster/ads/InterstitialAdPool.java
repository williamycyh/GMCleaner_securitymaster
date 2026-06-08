package com.clean.securitymaster.ads;

import android.app.Activity;
import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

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

    private static InterstitialHelper with(Context ctx, String unitId) {
        return POOL.computeIfAbsent(unitId,
                id -> new InterstitialHelper(ctx.getApplicationContext(), id));
    }

    /* ========= 便捷静态方法 ========= */

    public static void load(Context ctx, String unitId) {
        if(!AdCenter.Companion.isAdShow()){
            return;
        }
        log("load start");
        with(ctx, unitId).load();
    }

    public static boolean isReady(String unitId) {
        InterstitialHelper h = POOL.get(unitId);
        return h != null && h.isReady();
    }

    public static void show(String unitId,
                            @Nullable InterstitialHelper.AdCallback cb,
                            Activity activity, boolean showDialog) {
        if(!AdCenter.Companion.isAdShow()){
            if (cb != null) {
                cb.onFinish(false);
            }
            return;
        }
        log("show");
        InterstitialHelper h = POOL.get(unitId);
        if (h != null) {
            h.show(cb, activity, showDialog);
        } else if (cb != null) {
            cb.onFinish(false);
        }
    }

    /// //
    public static void loadBackFullscreen(Context context){
//        log("loadBackFullscreen");
//        if(!isReady(AdUnit.ADUNIT_FULLSCREEN_BACK)){
//            load(context, AdUnit.ADUNIT_FULLSCREEN_BACK);
//        }
    }
    public static void showBackFullscreen(@Nullable InterstitialHelper.AdCallback cb,
                                          Activity activity) {
        showBackFullscreen(cb, activity, true);
    }

    /**
     * @param showDialog true：Loading + 约 800ms 后 show；false：就绪则立即 show（推荐首页 onResume）。
     */
    public static void showBackFullscreen(@Nullable InterstitialHelper.AdCallback cb,
                                          Activity activity,
                                          boolean showDialog) {
//        show(AdUnit.ADUNIT_FULLSCREEN_BACK, cb, activity, showDialog);
    }


    public static void loadScanFullscreen(Context context){
        log("loadScanFullscreen");
        if(!isReady(MyCommon.getFullscreenUnit())){
            load(context, MyCommon.getFullscreenUnit());
        }
    }
    public static void showScanFullscreen(@Nullable InterstitialHelper.AdCallback cb,
                                          Activity activity){
        if (!AdCenter.Companion.isAdShow()) {
            if (cb != null) {
                cb.onFinish(false);
            }
            return;
        }
        // 确保 Helper 已创建；show() 会 reset retry，未就绪时走 loadAd 补货
        with(activity, MyCommon.getFullscreenUnit()).show(cb, activity, true);
    }

    //TODO：注意被覆盖
    public static void setLoadCallback(String unitId, Runnable callback){
        InterstitialHelper interstitialHelper = POOL.get(unitId);
        if(interstitialHelper != null){
            interstitialHelper.setOnAdLoadedCallback(callback);
        }
    }
}

