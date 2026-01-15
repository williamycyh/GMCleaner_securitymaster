package com.clean.securitymaster.ads;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Window;

import androidx.annotation.Nullable;

//import com.applovin.mediation.MaxAd;
//import com.applovin.mediation.MaxAdListener;
//import com.applovin.mediation.MaxError;
//import com.applovin.mediation.ads.MaxInterstitialAd;
import com.clean.securitymaster.SecurityMasterApp;
import com.clean.securitymaster.R;
import com.clean.securitymaster.dialog.dialog.DialogSubClass;

import static com.clean.securitymaster.ads.MyCommon.enableLog;

public final class InterstitialHelper {

    public interface AdCallback { void onFinish(boolean shown); }
//
//    private static final String TAG = "BackInterstitialHelper";
//    private static final long SHOW_TIMEOUT_MS     = 10_000;  // 10 秒兜底
//    private static final long LOAD_RETRY_DELAY_MS = 3_000;   // 加载失败 3 秒重试
//
//    private static final int MAX_RETRY_TIMES = 4;
//    private int retryCount = 0;
////    private static InterstitialHelper sInstance;
//
////    public static void init(Context ctx, String unitId) {
////        if (sInstance == null) sInstance = new InterstitialHelper(ctx.getApplicationContext(), unitId);
////    }
//
//    public  boolean isReady() {
//        return pendingCb == null
//                && interAd.isReady();
//    }
//
//    public void show(@Nullable AdCallback cb, Activity activity, boolean showDialog) {
//        retryCount = 0;
//        doShow(cb, activity, showDialog);
//    }
//
//    public void load(){
//        if(!MyCommon.isAdShow() || !MyCommon.canShowFullAd(SecurityMasterApp.getInstance())){
//            Log.d(TAG, "BackInterstitialHelper no load");
//            return;
//        }
//        retryCount = 0;
//        loadAd();
//    }
//    // ---------------- internal ----------------
//    private final MaxInterstitialAd interAd;
//    private final Handler handler = new Handler(Looper.getMainLooper());
//
//    @Nullable private AdCallback pendingCb;
//    @Nullable private Runnable   timeoutR;
//
//    private void log(String msg){
//        if(enableLog){
//            Log.d(TAG, msg);
//        }
//    }
//
//    public InterstitialHelper(Context ctx, String unitId) {
//        interAd = new MaxInterstitialAd(unitId);
//        interAd.setListener(listener);
//        if(MyCommon.isAdShow()){
//            interAd.loadAd();
//        }
//    }
//
//    private final MaxAdListener listener = new MaxAdListener() {
//        @Override public void onAdLoaded(MaxAd ad) {
//            log("loaded");
//            if (onAdLoadedCallback != null) {
//                if(!MyCommon.isAdShow() || !MyCommon.canShowFullAd(SecurityMasterApp.getInstance())){
//                    onAdLoadedCallback = null;
//                } else {
//                    Runnable cb = onAdLoadedCallback;
//                    onAdLoadedCallback = null;
//                    cb.run();  // 主动触发展示
//                }
//            }
//        }
//
//        @Override public void onAdLoadFailed(String id, MaxError e) {
//            log("listener load fail " + e.getMessage());
//            onAdLoadedCallback = null;
//
//            if (retryCount < MAX_RETRY_TIMES) {
//                retryCount++;
//                retryLoad();
//            } else {
//                log("Max retry attempts reached. Stop retrying.");
//            }
//        }
//
//        @Override public void onAdDisplayed(MaxAd ad) {
//
//            log("listener onAdDisplayed");
//
//            startTimeout();
//            interAd.loadAd();
//        }
//
//        @Override public void onAdHidden(MaxAd ad)  {
//            log( "listener onAdHidden");
//
//            finish(true);
//        }
//
//        @Override public void onAdDisplayFailed(MaxAd ad, MaxError e) {
//
//            log("display fail " + e.getMessage());
//
//            finish(false);
//        }
//
//        @Override public void onAdClicked(MaxAd ad) { }
//    };
//
//    private void loadAd(){
//        if (!interAd.isReady()) {
//            log("loadAd: isReady false");
//            interAd.loadAd();
//        }
//    }
//
//    private void doShow(@Nullable AdCallback cb, Activity activity, boolean dialogShow) {
//        if(!MyCommon.isAdShow() || !MyCommon.canShowFullAd(activity)){
//            log("doShow: not show");
//            if (cb != null) cb.onFinish(false);
//            return;
//        }
//
//        // 若已有展示中的广告（pendingCb 非空），立即回调失败
////        if (pendingCb != null) {
////            if (cb != null) cb.onFinish(false);
////            return;
////        }
//
//        if (!interAd.isReady()) {
//            log("doShow fail not ready" );
//
//            if (cb != null) cb.onFinish(false);
//            interAd.loadAd();     // 确保再次加载
//            return;
//        }
//
//        pendingCb = cb;
//
//        if(dialogShow){
//            showLoadingDialog(activity);//show Loading AD
//            handler.postDelayed(() -> {
//                dismissDialog();//dismiss
//                interAd.showAd(activity);// 显示插屏广告
//            }, 800);
//
//        } else {
//            interAd.showAd(activity);
//        }
//
//        log("doShow success");
//    }
//
//    private void dismissDialog(){
//        try{
//            if(adDialog != null && adDialog.isShowing()){
//                adDialog.dismiss();
//            }
//        }catch (Exception e){
//        }
//    }
//    Dialog adDialog;
//    private void showLoadingDialog(Activity activity){
//        try{
//            if(activity != null && !activity.isFinishing()){
//                adDialog = new DialogSubClass(activity, R.style.dialog_ad);
//                adDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
//                adDialog.setCanceledOnTouchOutside(false);
//                // dialog.setCancelable(false);
//
//                adDialog.show();
//            }
//        }catch (Exception e){
//        }
//
//    }
//
//    private void startTimeout() {
//        cancelTimeout();
//        timeoutR = () -> {
//            log( "show timeout");
//            finish(false);
//        };
//        handler.postDelayed(timeoutR, SHOW_TIMEOUT_MS);
//    }
//
//    private void cancelTimeout() {
//        if (timeoutR != null) {
//            handler.removeCallbacks(timeoutR);
//            timeoutR = null;
//        }
//    }
//
//    private void finish(boolean shown) {
//        cancelTimeout();
//        if (pendingCb != null) {
//            pendingCb.onFinish(shown);
//            pendingCb = null;
//        }
//        if (!interAd.isReady()) {
//            interAd.loadAd();  // 展示完或失败后，立即预载下一条
//        }
//    }
//
//    private void retryLoad() {
//        handler.postDelayed(() -> {
//            if (!interAd.isReady()) {
//                interAd.loadAd();
//            }
//        }, LOAD_RETRY_DELAY_MS);
//    }
//
    /// load callback
    private @Nullable Runnable onAdLoadedCallback = null;
    public void setOnAdLoadedCallback(@Nullable Runnable callback) {
        onAdLoadedCallback = callback;
    }

}



