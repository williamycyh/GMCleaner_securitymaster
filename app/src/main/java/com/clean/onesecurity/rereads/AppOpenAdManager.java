package com.clean.onesecurity.rereads;

import android.app.Activity;
import android.app.Application;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;

import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleObserver;
import androidx.lifecycle.OnLifecycleEvent;
import androidx.lifecycle.ProcessLifecycleOwner;

import com.clean.onesecurity.OneSecurityApp;
import com.clean.onesecurity.screen.guildPermission.GuildPermissionActivity;
import com.clean.onesecurity.screen.main.MainActivity;
import com.clean.onesecurity.screen.splash.SplashActivity;
//import com.applovin.mediation.ads.MaxAppOpenAd;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static com.clean.onesecurity.rereads.MyCommon.enableLog;

public class AppOpenAdManager implements LifecycleObserver, Application.ActivityLifecycleCallbacks {

    private final Application application;
//    private final String adUnitId;
//    private MaxAppOpenAd appOpenAd;
//    private boolean isShowingAd = false;
    private long lastShownTime = 0;
    private static final long COOL_DOWN_MS = 60 * 1000;//2 min

    private static final String PREF_NAME = "ad_pref";
    private static final String KEY_FIRST_LAUNCH = "is_first_launch";

    // 当前在前台的 Activity
    private Activity currentActivity;

    // ✅ 允许展示广告的 Activity 名单
    private static final Set<String> ALLOWED_AD_ACTIVITIES = new HashSet<>(
            Arrays.asList(// <-- 替换成你的包名和类名
//                    "com.clean.onesecurity.screen.splash.SplashActivity",
                    "com.clean.onesecurity.screen.main.MainActivity",
//                    "com.clean.onesecurity.screen.junkfile.JunkFileActivity",
                    "com.clean.onesecurity.screen.appManager.AppManagerActivity",
//                    "com.clean.onesecurity.screen.antivirus.AntivirusActivity",
                    "com.clean.onesecurity.screen.wifi.WifiSafeActivity",
                    "com.clean.onesecurity.pro.ProActivity",
                    "com.clean.onesecurity.screen.setting.MySettingActivity",
                    "com.clean.onesecurity.screen.setting.SettingActivity",
                    "com.clean.onesecurity.screen.setting.LicenseActivity",
                    "com.clean.onesecurity.screen.listAppSelect.AppSelectActivity",
                    "com.clean.onesecurity.screen.cleanNotification.NotificationCleanSettingActivity",
                    "com.clean.onesecurity.lock.activities.main.SplashLockActivity",
                    "com.clean.onesecurity.lock.activities.pwd.CreatePwdLockActivity",
                    "com.clean.onesecurity.lock.activities.main.MainLockActivity",
                    "com.clean.onesecurity.speed.SpeedMainActivity",
                    "com.lib.duplicatefileremover.DuplicateActivity",
                    "com.lib.duplicatefileremover.DuMainActivity",
                    "se.arctosoft.vault.FileMainActivity"
//                    "com.clean.onesecurity.screen.antivirus.trust.AntivirusActivityTrust"
            )
    );

    private static final String TAG = "AppOpenAdManager";
    private void log(String msg){
        if(enableLog){
            Log.d(TAG, msg);
        }
    }

    public AppOpenAdManager(Application application) {
        this.application = application;
//        this.adUnitId = adUnitId;

        application.registerActivityLifecycleCallbacks(this);
        ProcessLifecycleOwner.get().getLifecycle().addObserver(this);

    }

    private boolean isFirstLaunch() {
        SharedPreferences prefs = application.getSharedPreferences(PREF_NAME, Application.MODE_PRIVATE);
        return prefs.getBoolean(KEY_FIRST_LAUNCH, true);
    }

    private void markFirstLaunchHandled() {
        SharedPreferences prefs = application.getSharedPreferences(PREF_NAME, Application.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_FIRST_LAUNCH, false).apply();
    }

    private boolean pendingShowAfterLoad = false;

    private boolean shouldShowAdForActivity(Activity activity) {
        return activity != null && ALLOWED_AD_ACTIVITIES.contains(activity.getClass().getName());
    }

    private void showAdIfReady(Activity activity) {
        log("showAdIfReady called");
        if (activity == null ) return;//|| isShowingAd
        if (isFirstLaunch()) {
            log("markFirstLaunch false");
            markFirstLaunchHandled();
            return;
        }
        if (!shouldShowAdForActivity(activity)) {
            log("shouldShowAdForActivity false");
            return;
        }
        if(!MyCommon.canShowFullAd(application)){
            log("canShowFullAd false");
            return;
        }

        long now = SystemClock.elapsedRealtime();
        if ((now - lastShownTime) < COOL_DOWN_MS) return;

        if(InterstitialAdPool.isReady(AdUnit.ADUNIT_FULLSCREEN_BACK)){
            log("Ad isReady and show:");
            lastShownTime = SystemClock.elapsedRealtime();
            InterstitialAdPool.show(AdUnit.ADUNIT_FULLSCREEN_BACK, shown -> {
            }, currentActivity, false);
        } else {
            OneSecurityApp.getInstance().getSplashOpenAdManager().showOpenAd();
        }

//        else {
//            final long requestTime = SystemClock.elapsedRealtime();
//            log("Ad not isReady start load");
//            InterstitialAdPool.loadBackFullscreen(currentActivity);
//            InterstitialAdPool.setLoadCallback(AdUnit.ADUNIT_FULLSCREEN_BACK, () -> {
//                //show when ad loaded
//                long loadedTime = SystemClock.elapsedRealtime();
//                long delay = loadedTime - requestTime;
//                if(delay > 2000){
//                    log("Ad loaded but delay:"+delay);
//                    return;
//                }
//                Activity top = currentActivity;
//                if (top != null && shouldShowAdForActivity(top)) {//&& !isShowingAd
//                    lastShownTime = loadedTime;
//                    InterstitialAdPool.showBackFullscreen(shown -> {
//                    }, currentActivity);
//                    log("Ad loaded and show.");
//                } else {
//                    log("Ad loaded but context changed, skip showing.");
//                }
//            });
//        }
    }

    // -------------------------
    // ProcessLifecycle: App 前后台切换
    // -------------------------

    boolean mCanShowForegroundedAd = false;
    @OnLifecycleEvent(Lifecycle.Event.ON_START)
    public void onAppForegrounded() {
        mCanShowForegroundedAd = true;
    }

    // -------------------------
    // Activity 生命周期回调：记录当前 activity
    // -------------------------
    Activity preCurrentActivity;
    @Override
    public void onActivityResumed(Activity activity) {
        log("onActivityResumed:"+activity);
        currentActivity = activity;
        if(mCanShowForegroundedAd){
            if(currentActivity instanceof SplashActivity
                || preCurrentActivity instanceof GuildPermissionActivity){
                //直接为false,本次这里不展示插屏，而去SplashOpenAdManager展示开屏广告
                //https://support.google.com/admob/answer/6201362
                mCanShowForegroundedAd = false;
                log("onActivityResumed mCanShowForegroundedAd false");
                return;//ignore
            }
            if(currentActivity instanceof MainActivity){
                if(((MainActivity)currentActivity).toOtherPage){
                    ((MainActivity)currentActivity).toOtherPage = false;
                    mCanShowForegroundedAd = false;
                    log("onActivityResumed toOtherPage false");
                    return;
                }
            }
            showAdIfReady(currentActivity);
            mCanShowForegroundedAd = false;
        }
        preCurrentActivity = currentActivity;
    }

    @Override public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}
    @Override public void onActivityStarted(Activity activity) {}
    @Override public void onActivityPaused(Activity activity) {}
    @Override public void onActivityStopped(Activity activity) {}
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
    @Override public void onActivityDestroyed(Activity activity) {
        if (activity == currentActivity) {
            currentActivity = null;
        }
    }
}
