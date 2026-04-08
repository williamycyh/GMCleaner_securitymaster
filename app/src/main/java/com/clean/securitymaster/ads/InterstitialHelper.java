package com.clean.securitymaster.ads;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Window;

import androidx.annotation.Nullable;

import com.clean.securitymaster.SecurityMasterApp;
import com.clean.securitymaster.R;
import com.clean.securitymaster.dialog.dialog.DialogSubClass;
import com.unity3d.mediation.LevelPlayAdError;
import com.unity3d.mediation.LevelPlayAdInfo;
import com.unity3d.mediation.interstitial.LevelPlayInterstitialAd;
import com.unity3d.mediation.interstitial.LevelPlayInterstitialAdListener;

import static com.clean.securitymaster.ads.MyCommon.enableLog;

/**
 * 插屏封装：行为对齐 lab 的 InterstitialHelper（超时、重试、Loading 弹窗、预加载回调），底层使用 LevelPlay 插屏。
 */
public final class InterstitialHelper {

    public interface AdCallback {
        void onFinish(boolean shown);
    }

    private static final String TAG = "BackInterstitialHelper";
    private static final long SHOW_TIMEOUT_MS = 10_000;
    private static final long LOAD_RETRY_DELAY_MS = 3_000;
    private static final int MAX_RETRY_TIMES = 4;

    private int retryCount = 0;

    public boolean isReady() {
        return pendingCb == null
                && interAd != null
                && interAd.isAdReady();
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
        retryCount = 0;
        tryLoadAd();
    }

    private LevelPlayInterstitialAd interAd;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final String unitId;

    @Nullable
    private AdCallback pendingCb;
    @Nullable
    private Runnable timeoutR;

    private void log(String msg) {
        if (enableLog) {
            Log.d(TAG, msg);
        }
    }

    public InterstitialHelper(Context ctx, String unitId) {
        this.unitId = unitId;
        if (MyCommon.isAdShow()) {
            tryLoadAd();
        }
    }

    private void tryLoadAd() {
        handler.post(this::loadAdInternal);
    }

    private void loadAdInternal() {
        if (!MyCommon.isAdShow() || !MyCommon.canShowFullAd(SecurityMasterApp.getInstance())) {
            return;
        }
        if (!AdCenter.Companion.getLevelPlayInited()) {
            handler.postDelayed(this::loadAdInternal, 200);
            return;
        }
        if (unitId == null || unitId.isEmpty()) {
            return;
        }
        if (interAd != null) {
            if (interAd.isAdReady()) {
                return;
            }
            interAd.loadAd();
            return;
        }
        log("loadAd: creating LevelPlay interstitial");
        try {
            interAd = new LevelPlayInterstitialAd(unitId);
            interAd.setListener(new LevelPlayInterstitialAdListener() {
                @Override
                public void onAdLoaded(LevelPlayAdInfo levelPlayAdInfo) {
                    log("loaded");
                    retryCount = 0;
                    Runnable cb = onAdLoadedCallback;
                    if (cb != null) {
                        if (!MyCommon.isAdShow() || !MyCommon.canShowFullAd(SecurityMasterApp.getInstance())) {
                            onAdLoadedCallback = null;
                        } else {
                            onAdLoadedCallback = null;
                            cb.run();
                        }
                    }
                }

                @Override
                public void onAdLoadFailed(LevelPlayAdError levelPlayAdError) {
                    String em = levelPlayAdError != null ? levelPlayAdError.getErrorMessage() : "";
                    log("listener load fail " + em);
                    onAdLoadedCallback = null;
                    if (retryCount < MAX_RETRY_TIMES) {
                        retryCount++;
                        retryLoad();
                    } else {
                        log("Max retry attempts reached. Stop retrying.");
                    }
                }

                @Override
                public void onAdDisplayed(LevelPlayAdInfo levelPlayAdInfo) {
                    log("listener onAdDisplayed");
                    startTimeout();
                }

                @Override
                public void onAdDisplayFailed(LevelPlayAdError levelPlayAdError, LevelPlayAdInfo levelPlayAdInfo) {
                    String em = levelPlayAdError != null ? levelPlayAdError.getErrorMessage() : "";
                    log("display fail " + em);
                    finish(false);
                    preloadNextIfNeeded();
                }

                @Override
                public void onAdClicked(LevelPlayAdInfo levelPlayAdInfo) {
                    log("onAdClicked");
                }

                @Override
                public void onAdClosed(LevelPlayAdInfo levelPlayAdInfo) {
                    log("listener onAdClosed");
                    finish(true);
                    preloadNextIfNeeded();
                }

                @Override
                public void onAdInfoChanged(LevelPlayAdInfo levelPlayAdInfo) {
                }
            });
            interAd.loadAd();
        } catch (Exception e) {
            log("loadAd exception " + e.getMessage());
            interAd = null;
            if (retryCount < MAX_RETRY_TIMES) {
                retryCount++;
                retryLoad();
            }
        }
    }

    private void preloadNextIfNeeded() {
        if (interAd == null || !MyCommon.isAdShow() || !MyCommon.canShowFullAd(SecurityMasterApp.getInstance())) {
            return;
        }
        handler.post(() -> {
            if (interAd != null && !interAd.isAdReady()) {
                interAd.loadAd();
            }
        });
    }

    private void doShow(@Nullable AdCallback cb, Activity activity, boolean dialogShow) {
        if (!MyCommon.isAdShow() || !MyCommon.canShowFullAd(activity)) {
            log("doShow: not show");
            if (cb != null) cb.onFinish(false);
            return;
        }

        if (interAd == null || !interAd.isAdReady()) {
            log("doShow fail not ready");
            if (cb != null) cb.onFinish(false);
            tryLoadAd();
            return;
        }

        pendingCb = cb;

        if (dialogShow) {
            showLoadingDialog(activity);
            handler.postDelayed(() -> {
                dismissDialog();
                if (interAd != null && interAd.isAdReady()) {
                    interAd.showAd(activity);
                } else {
                    if (pendingCb != null) {
                        pendingCb.onFinish(false);
                        pendingCb = null;
                    }
                    tryLoadAd();
                }
            }, 800);
        } else {
            interAd.showAd(activity);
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
            preloadNextIfNeeded();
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
        if (pendingCb != null) {
            pendingCb.onFinish(shown);
            pendingCb = null;
        }
    }

    private void retryLoad() {
        handler.postDelayed(() -> {
            if (interAd == null) {
                loadAdInternal();
            } else if (!interAd.isAdReady()) {
                interAd.loadAd();
            }
        }, LOAD_RETRY_DELAY_MS);
    }

    @Nullable
    private Runnable onAdLoadedCallback = null;

    public void setOnAdLoadedCallback(@Nullable Runnable callback) {
        onAdLoadedCallback = callback;
    }
}
