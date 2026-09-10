package com.clean.securitymaster.ads;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Window;

import androidx.annotation.Nullable;

import com.clean.securitymaster.SecurityMasterApp;
import com.clean.securitymaster.R;
import com.clean.securitymaster.dialog.dialog.DialogSubClass;
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback;
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest;
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError;
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError;
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAd;
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback;

import static com.clean.securitymaster.ads.MyCommon.enableLog;

/**
 * 插屏封装：GMA Next-Gen SDK，含超时、重试、Loading、预加载回调。
 */
public final class InterstitialHelper {

    public interface AdCallback {
        void onFinish(boolean shown);
    }

    private static final String TAG = "BackInterstitialHelper";
    private static final long SHOW_TIMEOUT_MS = 10_000;
    private static final long LOAD_RETRY_DELAY_MS = 3_000;
    /** 失败后再重试 2 次，整轮最多 3 次请求（间隔 3s） */
    private static final int MAX_RETRY_TIMES = 2;

    private int retryCount = 0;
    /** 防止同一广告位并发多次 InterstitialAd.load */
    private boolean isLoading = false;
    /** 是否已安排失败重试（等待 postDelayed） */
    private boolean retryPending = false;

    public boolean isReady() {
        return pendingCb == null && interAd != null;
    }

    public void show(@Nullable AdCallback cb, Activity activity, boolean showDialog) {
        retryCount = 0;
        doShow(cb, activity, showDialog);
    }

    public void load() {
        if (!MyCommon.isAdShow() || !MyCommon.canShowFullAd(SecurityMasterApp.getInstance())) {
            log("no load");
            return;
        }
        // 已有缓存、正在加载、或已排重试：不重复发起（也不重置 retryCount）
        if (interAd != null || isLoading || retryPending) {
            return;
        }
        // 本轮重试已耗尽：等展示结束后的 preload 再开新一轮
        if (retryCount >= MAX_RETRY_TIMES) {
            return;
        }
        loadAd();
    }

    private InterstitialAd interAd;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Context context;
    private final String unitId;

    @Nullable
    private AdCallback pendingCb;
    @Nullable
    private Runnable timeoutR;

    /** showDialog=true 时延迟 show 的任务；新一次 doShow 或 Activity 失效时必须取消，否则会「过几秒突然弹」 */
    @Nullable
    private Runnable pendingShowRunnable;

    private void log(String msg) {
        if (enableLog) {
            Log.d(TAG, msg);
        }
    }

    private void cancelPendingDelayedShow() {
        if (pendingShowRunnable != null) {
            handler.removeCallbacks(pendingShowRunnable);
            pendingShowRunnable = null;
        }
    }

    private boolean isActivityInvalid(@Nullable Activity activity) {
        if (activity == null) {
            return true;
        }
        if (activity.isFinishing()) {
            return true;
        }
        return Build.VERSION.SDK_INT >= 17 && activity.isDestroyed();
    }

    public InterstitialHelper(Context ctx, String unitId) {
        this.context = ctx.getApplicationContext();
        this.unitId = unitId;
    }

    private void loadAd() {
        if (interAd != null || isLoading) {
            return;
        }
        if (unitId == null || unitId.isEmpty()) {
            return;
        }
        if (!MyCommon.isAdShow() || !MyCommon.canShowFullAd(SecurityMasterApp.getInstance())) {
            return;
        }
        AdCenter.runWhenInitialized(this::loadAdInternal);
    }

    private void loadAdInternal() {
        if (interAd != null || isLoading) {
            return;
        }
        if (unitId == null || unitId.isEmpty()) {
            return;
        }
        if (!MyCommon.isAdShow() || !MyCommon.canShowFullAd(SecurityMasterApp.getInstance())) {
            return;
        }
        log("loadAd: loading");
        isLoading = true;
        AdRequest adRequest = new AdRequest.Builder(unitId).build();
        InterstitialAd.load(adRequest, new AdLoadCallback<InterstitialAd>() {
            @Override
            public void onAdLoaded(InterstitialAd interstitialAd) {
                handler.post(() -> {
                    isLoading = false;
                    log("loaded");
                    interAd = interstitialAd;
                    interAd.setAdEventCallback(new InterstitialAdEventCallback() {
                        @Override
                        public void onAdShowedFullScreenContent() {
                            handler.post(() -> {
                                log("listener onAdDisplayed");
                                startTimeout();
                                interAd = null;
                            });
                        }

                        @Override
                        public void onAdDismissedFullScreenContent() {
                            handler.post(() -> {
                                log("listener onAdHidden");
                                interAd = null;
                                finish(true);
                            });
                        }

                        @Override
                        public void onAdFailedToShowFullScreenContent(FullScreenContentError adError) {
                            handler.post(() -> {
                                log("display fail " + adError.getMessage());
                                interAd = null;
                                finish(false);
                            });
                        }

                        @Override
                        public void onAdClicked() {
                            log("onAdClicked");
                        }
                    });

                    Runnable cb = onAdLoadedCallback;
                    if (cb != null) {
                        if (!MyCommon.isAdShow() || !MyCommon.canShowFullAd(SecurityMasterApp.getInstance())) {
                            onAdLoadedCallback = null;
                        } else {
                            onAdLoadedCallback = null;
                            cb.run();
                        }
                    }
                    retryCount = 0;
                });
            }

            @Override
            public void onAdFailedToLoad(LoadAdError loadAdError) {
                handler.post(() -> {
                    isLoading = false;
                    log("listener load fail " + loadAdError.getMessage());
                    interAd = null;
                    onAdLoadedCallback = null;
                    if (retryCount < MAX_RETRY_TIMES) {
                        retryCount++;
                        retryLoad();
                    } else {
                        log("Max retry attempts reached. Stop retrying.");
                    }
                });
            }
        });
    }

    private void doShow(@Nullable AdCallback cb, Activity activity, boolean showDialog) {
        boolean hadPendingDelayedShow = pendingShowRunnable != null;
        cancelPendingDelayedShow();
        dismissDialog();
        if (hadPendingDelayedShow && pendingCb != null) {
            log("doShow: superseded pending interstitial callback");
            pendingCb.onFinish(false);
            pendingCb = null;
        }

        if (!MyCommon.isAdShow() || !MyCommon.canShowFullAd(activity)) {
            log("doShow: not show");
            if (cb != null) cb.onFinish(false);
            return;
        }

        if (interAd == null) {
            log("doShow fail not ready");
            if (cb != null) cb.onFinish(false);
            loadAd();
            return;
        }

        pendingCb = cb;

        if (showDialog) {
            showLoadingDialog(activity);
            pendingShowRunnable = () -> {
                pendingShowRunnable = null;
                dismissDialog();
                if (isActivityInvalid(activity)) {
                    log("doShow: delayed show cancelled (activity invalid)");
                    if (pendingCb != null) {
                        pendingCb.onFinish(false);
                        pendingCb = null;
                    }
                    loadAd();
                    return;
                }
                if (interAd != null) {
                    interAd.show(activity);
                } else {
                    if (pendingCb != null) {
                        pendingCb.onFinish(false);
                        pendingCb = null;
                    }
                    loadAd();
                }
            };
            handler.postDelayed(pendingShowRunnable, 1000);
        } else {
            interAd.show(activity);
        }

        log("doShow success");
    }

    private void dismissDialog() {
        try {
            if (adDialog != null && adDialog.isShowing()) {
                adDialog.dismiss();
            }
        } catch (Exception ignored) {
        }
    }

    Dialog adDialog;

    private void showLoadingDialog(Activity activity) {
        try {
            if (activity != null && !activity.isFinishing()) {
                adDialog = new DialogSubClass(activity, R.style.dialog_ad);
                adDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                adDialog.setCanceledOnTouchOutside(false);
                adDialog.show();
            }
        } catch (Exception ignored) {
        }
    }

    private void startTimeout() {
        cancelTimeout();
        timeoutR = () -> {
            log("show timeout");
            finish(false);
        };
        handler.postDelayed(timeoutR, SHOW_TIMEOUT_MS);
    }

    private void cancelTimeout() {
        if (timeoutR != null) {
            handler.removeCallbacks(timeoutR);
            timeoutR = null;
        }
    }

    private void finish(boolean shown) {
        cancelTimeout();
        cancelPendingDelayedShow();
        if (pendingCb != null) {
            pendingCb.onFinish(shown);
            pendingCb = null;
        }
        if (interAd == null) {
            retryCount = 0;
            loadAd();
        }
    }

    private void retryLoad() {
        if (retryPending) {
            return;
        }
        retryPending = true;
        handler.postDelayed(() -> {
            retryPending = false;
            if (interAd == null && !isLoading) {
                loadAd();
            }
        }, LOAD_RETRY_DELAY_MS);
    }

    @Nullable
    private Runnable onAdLoadedCallback = null;

    public void setOnAdLoadedCallback(@Nullable Runnable callback) {
        onAdLoadedCallback = callback;
    }
}
