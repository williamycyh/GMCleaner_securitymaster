package com.clean.securitymaster.rereads;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.applovin.mediation.MaxAd;
import com.applovin.mediation.MaxError; // Corrected import for MaxError
import com.applovin.mediation.MaxRewardedAdListener;
import com.applovin.mediation.ads.MaxRewardedAd;
import com.clean.securitymaster.OneSecurityApp;
import com.clean.securitymaster.R;
import com.clean.securitymaster.pro.ProActivity;
import com.clean.securitymaster.utils.L;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors; // For Java 8 stream API, ensure minSdk is 24+

import static com.clean.securitymaster.rereads.ASharePreferenceUtils.KEY_WATCH_TIMESTAMPS;

public class RewardVideoAdManager implements MaxRewardedAdListener {

    private static final String TAG = "RewardAdManager";
    private static RewardVideoAdManager instance;

    private MaxRewardedAd rewardedAd;
    private int retryAttempt;
//    private Activity currentActivity;
    private Handler handler = new Handler(Looper.getMainLooper());

    // SharedPreferences Keys
//    private static final String PREF_NAME = "AppUnlockPrefs";

    private static final long UNLOCK_DURATION_MS = 48 * 60 * 60 * 1000; // 48小时内观看有效

    private AdUnlockListener unlockListener;
//    private String currentFeatureToUnlock = null; // 用于记录当前尝试解锁的功能

    // 私有构造函数，实现单例模式
    private RewardVideoAdManager(Context context) {
    }

    // 回调接口，用于通知App功能解锁状态
    public interface AdUnlockListener {
        void onFunctionUnlocked(int unLocktype); // 1: 解锁当前功能，2:解锁所有功能 4：解锁所有功能和广告
        void onAdFailedToLoad();
//        void onAdDismissedButNotRewarded(); // 广告关闭但未获得奖励（可能是用户跳过）
    }

    public static synchronized RewardVideoAdManager getInstance() {
        if (instance == null) {
            instance = new RewardVideoAdManager(OneSecurityApp.getInstance());
        }
        return instance;
    }

    /**
     * 预加载激励视频广告
     */
    public void loadRewardedAd() {
        if(!MyCommon.isAdShow()){
            return;
        }

        // 确保 rewardedAd 被正确初始化
        if (rewardedAd == null || !rewardedAd.getAdUnitId().equals(AdUnit.ADUNIT_REWARD_AD)) {
            rewardedAd = MaxRewardedAd.getInstance(AdUnit.ADUNIT_REWARD_AD, OneSecurityApp.getInstance());
            rewardedAd.setListener(this);
        }

        rewardedAd.loadAd();
        MyCommon.log(TAG, "Rewarded Ad Loading Started.");
    }

    public boolean isReady(){
        return rewardedAd != null && rewardedAd.isReady();
    }

    /**
     * 判断所有功能是否已在 24 小时内解锁 (通过有效观看次数判断)
     */
    public boolean areAllFeaturesUnlocked() {
        return getValidWatchCount() >= 2;
    }

    public boolean areTempNoAd(){
        return getValidWatchCount() >= 4;
    }

    /**
     * 尝试使用高级功能时的入口
     */
    public void tryAccessPremiumFeature(Activity activity, AdUnlockListener adUnlockListener) {

        unlockListener = adUnlockListener;

        if (activity == null) {
            if (unlockListener != null) unlockListener.onAdFailedToLoad();
            return;
        }
        if(!isReady()){
            MyCommon.log(TAG, "is not Ready, cannot show ad dialog.");
            if (unlockListener != null) unlockListener.onAdFailedToLoad();
            return;
        }

        int validWatchedCount = getValidWatchCount();
        if (validWatchedCount >= 4) {
            // 所有功能已解锁，直接回调成功
            MyCommon.log(TAG, "All features & AD already unlocked.");
            if (unlockListener != null) unlockListener.onFunctionUnlocked(4);
            return;
        } else if(validWatchedCount >= 2){
            MyCommon.log(TAG, "All features already unlocked.");
            if (unlockListener != null) unlockListener.onFunctionUnlocked(2);
            return;
        }

        // 2. 显示激励视频的弹窗以及说明
        showFunctionAdPromptDialog(activity);
    }

    /**
     * 显示激励视频广告
     */
    public void showRewardedAd(Activity activity, AdUnlockListener adUnlockListener) {
        unlockListener = adUnlockListener;
        showRewardedAd();
    }

    private void showRewardedAd(){
        if (rewardedAd != null && rewardedAd.isReady()) {
            rewardedAd.showAd();
//            dismissLoadingDialog(); // 广告准备好并展示后，关闭加载对话框
        } else {
            MyCommon.log(TAG, "Rewarded ad is not ready yet!");
//            dismissLoadingDialog();
            Toast.makeText(OneSecurityApp.getInstance(), OneSecurityApp.getInstance().getString(R.string.reward_being_cache), Toast.LENGTH_LONG).show();
            if (unlockListener != null) unlockListener.onAdFailedToLoad();
        }
        loadRewardedAd(); // 预加载下一个广告
    }

    /**
     * 获取过去 24 小时内有效的观看次数
     */
    private int getValidWatchCount() {
        SharedPreferences prefs = ASharePreferenceUtils.getInstance(OneSecurityApp.getInstance());//currentActivity.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String timestampsString = prefs.getString(KEY_WATCH_TIMESTAMPS, "");

        if (timestampsString.isEmpty()) {
            return 0;
        }

        List<Long> validTimestamps = new ArrayList<>();
        long currentTime = System.currentTimeMillis();

        // 将字符串解析为时间戳列表
        try {
            // Split the string by comma, filter out empty strings, then parse to Long
            validTimestamps = Arrays.stream(timestampsString.split(","))
                    .filter(s -> !s.trim().isEmpty())
                    .map(Long::parseLong)
                    .filter(timestamp -> currentTime - timestamp <= UNLOCK_DURATION_MS)
                    .collect(Collectors.toList());
        } catch (NumberFormatException e) {
            Log.e(TAG, "Error parsing timestamps from SharedPreferences: " + e.getMessage());
            // Clear invalid data to prevent future errors
            prefs.edit().remove(KEY_WATCH_TIMESTAMPS).apply();
            return 0;
        }

        MyCommon.log("yang", "validTimestamps start: " + timestampsString);
        // 可选：清除过期的旧时间戳，保持数据清洁
        if (validTimestamps.size() < timestampsString.split(",").length) { // 如果有时间戳被过滤掉，说明有过期数据
            SharedPreferences.Editor editor = prefs.edit();
            String validStr = validTimestamps.stream()
                    .map(Object::toString)
                    .collect(Collectors.joining(","));
            editor.putString(KEY_WATCH_TIMESTAMPS,validStr);
            editor.apply();
            MyCommon.log("yang", "validTimestamps end: " + validStr);
        }

        return validTimestamps.size();
    }

    private AlertDialog functionDialog;
    public void showFunctionAdPromptDialog(Activity activity) {
        MyCommon.log(TAG, "showFunctionAdPromptDialog");
        if (activity.isFinishing() || activity.isDestroyed()) return; // 防止Activity已销毁

        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        LayoutInflater inflater = activity.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.reward_dialog_function_prompt, null); // 假设你有一个 dialog_ad_prompt.xml 布局
        builder.setView(dialogView);

        TextView watchButton = dialogView.findViewById(R.id.sub_dialog_watch);
        TextView purchaseButton = dialogView.findViewById(R.id.sub_dialog_now); // 假设你也有一个购买高级版的按钮

        watchButton.setOnClickListener(v -> {
            functionDialog.dismiss();
            showRewardedAd();
        });

        purchaseButton.setOnClickListener(v -> {
            functionDialog.dismiss();
            ProActivity.startMe(activity);
        });

        functionDialog = builder.create();
//        functionDialog.setCancelable(false); // 不允许用户点击外部取消
        functionDialog.show();
    }

    // --- MaxRewardedAdListener 回调方法 ---

    @Override
    public void onAdLoaded(final MaxAd maxAd) {
        // Rewarded ad is ready to be shown.
        retryAttempt = 0;
        MyCommon.log(TAG, "Rewarded Ad Loaded!");
    }

    @Override
    public void onAdLoadFailed(final String adUnitId, final MaxError error) { // Changed MaxAdLoadFailure to MaxError
        // Rewarded ad failed to load
        // We recommend retrying with exponentially increasing delays
        if(retryAttempt >= 4){
            return;
        }
        retryAttempt++;
        long delayMillis = TimeUnit.SECONDS.toMillis((long) Math.pow(2, Math.min(6, retryAttempt)));
        MyCommon.log(TAG, "Rewarded Ad Load Failed for " + adUnitId + " with error: " + error.getCode() + ", Retrying in " + delayMillis + "ms");

        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                loadRewardedAd();
            }
        }, delayMillis);

//        if (unlockListener != null) unlockListener.onAdFailedToLoad();
    }

    @Override
    public void onAdDisplayed(final MaxAd maxAd) {
        MyCommon.log(TAG, "Rewarded Ad Displayed.");
    }

    @Override
    public void onAdClicked(final MaxAd maxAd) {
        MyCommon.log(TAG, "Rewarded Ad Clicked.");
    }

    @Override
    public void onAdHidden(final MaxAd maxAd) {
        // Rewarded ad is hidden. Pre-load the next ad
        MyCommon.log(TAG, "Rewarded Ad Hidden.");

        loadRewardedAd();
        // 广告关闭后，检查并更新解锁状态
        updateUnlockStatusAfterAd();
    }

    @Override
    public void onAdDisplayFailed(final MaxAd maxAd, final MaxError error) { // Changed MaxAdDisplayFailure to MaxError
        // Rewarded ad failed to display. We recommend loading the next ad
        MyCommon.log(TAG, "Rewarded Ad Display Failed for " + maxAd.getAdUnitId() + " with error: " + error.getCode());
        loadRewardedAd(); // 预加载下一个广告
        if (unlockListener != null) unlockListener.onAdFailedToLoad(); // 视为失败
    }

    @Override
    public void onUserRewarded(final MaxAd maxAd, final com.applovin.mediation.MaxReward maxReward) {
        // Rewarded ad was displayed and user was rewarded
        MyCommon.log(TAG, "User Rewarded: " + maxReward.getAmount() + " " + maxReward.getLabel());
        Toast.makeText(OneSecurityApp.getInstance(), R.string.congra_got_reward, Toast.LENGTH_SHORT).show();

        SharedPreferences prefs = ASharePreferenceUtils.getInstance(OneSecurityApp.getInstance());
        SharedPreferences.Editor editor = prefs.edit();

        // 获取当前所有时间戳
        String timestampsString = prefs.getString(KEY_WATCH_TIMESTAMPS, "");
        List<String> timestampList = new ArrayList<>(Arrays.asList(timestampsString.split(",")));
        // 移除空字符串，这在 split 后可能出现
        timestampList.removeIf(String::isEmpty);

        // 添加新的时间戳
        timestampList.add(String.valueOf(System.currentTimeMillis()));

        // 将更新后的列表转回字符串存储
        editor.putString(KEY_WATCH_TIMESTAMPS, String.join(",", timestampList));
        editor.apply();

        // 此时不立即通知解锁，等到 onAdHidden 中统一处理
        // 因为用户奖励后，广告还没完全关闭，UI可能还在展示广告
    }

    // Helper method to update unlock status and notify listener after ad is hidden
    private void updateUnlockStatusAfterAd() {
        int validWatchedCount = getValidWatchCount();
        if(validWatchedCount >= 4){
            MyCommon.log(TAG, "All features unlocked for 48 hours!");
            Toast.makeText(OneSecurityApp.getInstance(), OneSecurityApp.getInstance().getString(R.string.congra_all_unlock), Toast.LENGTH_LONG).show();
            if (unlockListener != null) unlockListener.onFunctionUnlocked(4); // 通知所有功能解锁
        } else if (validWatchedCount >= 2) {
            MyCommon.log(TAG, "All features unlocked for 48 hours!");
            Toast.makeText(OneSecurityApp.getInstance(), OneSecurityApp.getInstance().getString(R.string.congra_all_unlock), Toast.LENGTH_LONG).show();
            if (unlockListener != null) unlockListener.onFunctionUnlocked(2); // 通知所有功能解锁
        } else if (validWatchedCount == 1) { // 如果只看了1个有效视频
            MyCommon.log(TAG, "Current feature '" + "' temporarily unlocked.");
            if (unlockListener != null) unlockListener.onFunctionUnlocked(1); // 通知临时解锁当前功能
        } else { // 0个有效视频，可能之前有过期
            MyCommon.log(TAG, "Not enough videos watched for unlock. Valid count: " + validWatchedCount);
        }
    }


    private AlertDialog mainDialog;
    public void showMainAdPromptDialog(Activity currentActivity) {
        MyCommon.log(TAG, "showMainAdPromptDialog");

        if (currentActivity.isFinishing() || currentActivity.isDestroyed()) return; // 防止Activity已销毁

        int validCount = getValidWatchCount();
        AlertDialog.Builder builder = new AlertDialog.Builder(currentActivity);
        LayoutInflater inflater = currentActivity.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.reward_dialog_desc_prompt, null); // 假设你有一个 dialog_ad_prompt.xml 布局
        builder.setView(dialogView);

        TextView watchButton = dialogView.findViewById(R.id.sub_dialog_watch);
        TextView purchaseButton = dialogView.findViewById(R.id.sub_dialog_now); // 假设你也有一个购买高级版的按钮
//        TextView reward_desc_count_tv = dialogView.findViewById(R.id.reward_desc_count_tv);
//        reward_desc_count_tv.setText(currentActivity.getString(R.string.reward_ad_count, String.valueOf(validCount)));

        TextView watch_ad_1 = dialogView.findViewById(R.id.watch_ad_1);
        TextView watch_ad_2 = dialogView.findViewById(R.id.watch_ad_2);
        TextView watch_ad_3 = dialogView.findViewById(R.id.watch_ad_3);
        TextView watch_ad_4 = dialogView.findViewById(R.id.watch_ad_4);
        if(validCount == 0){
            if(isReady()){
                watch_ad_1.setText(currentActivity.getString(R.string.watch_ads));
                watch_ad_1.setOnClickListener(v -> {
                    mainDialog.dismiss();
                    showRewardedAd();
                });
            } else {
                watch_ad_1.setText("Loading...");
            }
            watch_ad_2.setText("Loading...");
            watch_ad_3.setText("Loading...");
            watch_ad_4.setText("Loading...");
        }
        if(validCount == 1){
            watch_ad_1.setText(currentActivity.getString(R.string.notification_manager_result));
            if(isReady()){
                watch_ad_2.setText(currentActivity.getString(R.string.watch_ads));
                watch_ad_2.setOnClickListener(v -> {
                    mainDialog.dismiss();
                    showRewardedAd();
                });
            } else {
                watch_ad_2.setText("Loading...");
            }
            watch_ad_3.setText("Loading...");
            watch_ad_4.setText("Loading...");
        }
        if(validCount == 2){
            watch_ad_1.setText(currentActivity.getString(R.string.notification_manager_result));
            watch_ad_2.setText(currentActivity.getString(R.string.notification_manager_result));
            if(isReady()){
                watch_ad_3.setText(currentActivity.getString(R.string.watch_ads));
                watch_ad_3.setOnClickListener(v -> {
                    mainDialog.dismiss();
                    showRewardedAd();
                });
            } else {
                watch_ad_3.setText("Loading...");
            }
            watch_ad_4.setText("Loading...");
        }
        if(validCount == 3){
            watch_ad_1.setText(currentActivity.getString(R.string.notification_manager_result));
            watch_ad_2.setText(currentActivity.getString(R.string.notification_manager_result));
            watch_ad_3.setText(currentActivity.getString(R.string.notification_manager_result));
            if(isReady()){
                watch_ad_4.setText(currentActivity.getString(R.string.watch_ads));
                watch_ad_4.setOnClickListener(v -> {
                    mainDialog.dismiss();
                    showRewardedAd();
                });
            } else {
                watch_ad_4.setText("Loading...");
            }
        }
        if(validCount >= 4){
            watch_ad_1.setText(currentActivity.getString(R.string.notification_manager_result));
            watch_ad_2.setText(currentActivity.getString(R.string.notification_manager_result));
            watch_ad_3.setText(currentActivity.getString(R.string.notification_manager_result));
            watch_ad_4.setText(currentActivity.getString(R.string.notification_manager_result));
        }

        watchButton.setOnClickListener(v -> {
            mainDialog.dismiss();
            showRewardedAd();
        });

        purchaseButton.setOnClickListener(v -> {
            mainDialog.dismiss();
            ProActivity.startMe(currentActivity);
        });

        mainDialog = builder.create();
//        mainDialog.setCancelable(false); // 不允许用户点击外部取消
        mainDialog.show();
    }

//    private void showLoadingDialog(String message) {
//        if (currentActivity == null || currentActivity.isFinishing()) return;
//
//        AlertDialog.Builder builder = new AlertDialog.Builder(currentActivity);
//        LayoutInflater inflater = currentActivity.getLayoutInflater();
//        // 假设你有一个名为 dialog_ad_loading.xml 的布局文件，其中包含一个 ProgressBar 和一个 TextView
//        View dialogView = inflater.inflate(R.layout.dialog_ad_loading, null);
//        TextView loadingText = dialogView.findViewById(R.id.loadingText);
//        loadingText.setText(message);
//        builder.setView(dialogView);
//        builder.setCancelable(false); // 加载广告时不让用户取消
//
//        if (loadingDialog != null && loadingDialog.isShowing()) {
//            loadingDialog.dismiss(); // 确保旧的加载对话框被关闭
//        }
//        loadingDialog = builder.create();
//        if (loadingDialog.getWindow() != null) {
//            loadingDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
//        }
//        loadingDialog.show();
//    }
//
//    private void dismissLoadingDialog() {
//        if (loadingDialog != null && loadingDialog.isShowing()) {
//            loadingDialog.dismiss();
//            loadingDialog = null; // 清除引用
//        }
//    }

    //    /**
//     * 重置所有解锁状态和观看视频计数。
//     * 调用此方法后，所有高级功能将重新锁定，需要重新观看视频解锁。
//     * 主要用于测试或特定应用逻辑。
//     */
//    public void resetUnlockState() {
//        if (currentActivity == null) {
//            Log.e(TAG, "Activity context is null, cannot reset unlock state.");
//            return;
//        }
//        SharedPreferences prefs = currentActivity.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
//        SharedPreferences.Editor editor = prefs.edit();
//        editor.remove(KEY_WATCH_TIMESTAMPS); // 移除所有观看时间戳
//        editor.apply();
//        Log.d(TAG, "Unlock state reset. All premium features are now locked.");
//        Toast.makeText(currentActivity, "解锁状态已重置，请重新解锁高级功能。", Toast.LENGTH_SHORT).show();
//        // 如果有必要，可以通知监听器状态已改变
//        if (unlockListener != null) {
//            unlockListener.onFunctionUnlocked(false); // 通知所有功能都已锁定
//        }
//    }

    //    private AlertDialog mainDialog;
//    public void showMainAdPromptDialog(int validWatchedCount, Activity currentActivity) {
//        if (currentActivity.isFinishing() || currentActivity.isDestroyed()) return; // 防止Activity已销毁
//
//        AlertDialog.Builder builder = new AlertDialog.Builder(currentActivity);
//        LayoutInflater inflater = currentActivity.getLayoutInflater();
//        View dialogView = inflater.inflate(R.layout.reward_dialog_prompt, null); // 假设你有一个 dialog_ad_prompt.xml 布局
//        builder.setView(dialogView);
//
//        TextView watchButton = dialogView.findViewById(R.id.sub_dialog_watch);
//        TextView purchaseButton = dialogView.findViewById(R.id.sub_dialog_now); // 假设你也有一个购买高级版的按钮
//        TextView adButton = dialogView.findViewById(R.id.sub_dialog_ad);
//
//        adButton.setOnClickListener(v->{
//            mainDialog.dismiss();
//            InterstitialAdPool.showBackFullscreen(shown -> {
//            }, currentActivity);
//        });
//        watchButton.setOnClickListener(v -> {
//            mainDialog.dismiss();
////            showLoadingDialog("正在加载广告...");
////            handler.postDelayed(this::showRewardedAd, 500);
//            showRewardedAd();
//        });
//
//        purchaseButton.setOnClickListener(v -> {
//            mainDialog.dismiss();
//            ProActivity.startMe(currentActivity);
//        });
//
//        mainDialog = builder.create();
//        mainDialog.setCancelable(false); // 不允许用户点击外部取消
//        mainDialog.show();
//    }

//    private void showLoadingDialog(String message) {
//        if (currentActivity == null || currentActivity.isFinishing()) return;
//
//        AlertDialog.Builder builder = new AlertDialog.Builder(currentActivity);
//        LayoutInflater inflater = currentActivity.getLayoutInflater();
//        // 假设你有一个名为 dialog_ad_loading.xml 的布局文件，其中包含一个 ProgressBar 和一个 TextView
//        View dialogView = inflater.inflate(R.layout.dialog_ad_loading, null);
//        TextView loadingText = dialogView.findViewById(R.id.loadingText);
//        loadingText.setText(message);
//        builder.setView(dialogView);
//        builder.setCancelable(false); // 加载广告时不让用户取消
//
//        if (loadingDialog != null && loadingDialog.isShowing()) {
//            loadingDialog.dismiss(); // 确保旧的加载对话框被关闭
//        }
//        loadingDialog = builder.create();
//        if (loadingDialog.getWindow() != null) {
//            loadingDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
//        }
//        loadingDialog.show();
//    }

//    private void dismissLoadingDialog() {
//        if (loadingDialog != null && loadingDialog.isShowing()) {
//            loadingDialog.dismiss();
//            loadingDialog = null; // 清除引用
//        }
//    }
}