package com.clean.onesecurity.receiver;

// 1. 引入必要的包
import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.clean.onesecurity.lock.base.AppConstants;
import com.clean.onesecurity.lock.utils.SpUtil;
import com.clean.onesecurity.pro.BillCommon;
import com.clean.onesecurity.screen.junkfile.MyCleanTask;
import com.clean.onesecurity.service.NotificationUtil;
import com.clean.onesecurity.utils.AlarmUtils;
import com.clean.onesecurity.utils.NotificationCountUtils;
import com.clean.onesecurity.utils.PreferenceUtils;
import com.clean.onesecurity.utils.SystemUtil;
import com.clean.onesecurity.utils.Toolbox;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

// 2. 定义扫描任务
public class ScanWorker extends Worker {
    Context mContext;
    public ScanWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
        this.mContext = context;
    }

    public static int getDaysSinceLast(long lastTimeMillis) {
        long nowMillis = System.currentTimeMillis();

        long diffMillis = nowMillis - lastTimeMillis;
        if (diffMillis <= 0) {
            return 0; // 防止时间倒流
        }
        long days = diffMillis / (1000 * 60 * 60 * 24);
        return (int) days;
    }

    public static long ONE_DAY_MILLI = 24L * 60 * 60 * 1000;
    @NonNull
    @Override
    public Result doWork() {
        // 在此执行病毒与垃圾扫描逻辑
        if (!SystemUtil.checkDNDDoing() || !NotificationCountUtils.canSendNotification()){
            return Result.success();
        }

        int randomDays = new Random().nextInt(20 - 4 + 1) + 4;//2-5days
        long millis = randomDays * ONE_DAY_MILLI;

        if(System.currentTimeMillis() - PreferenceUtils.getFunNotifyShowTime("security")  > ONE_DAY_MILLI){
            PreferenceUtils.setFunNotifyShowTime(System.currentTimeMillis(), "security");
            if(PreferenceUtils.getLastAntivirusTime() <= 0 || System.currentTimeMillis() - PreferenceUtils.getLastAntivirusTime() > 5* 24L * 60 * 60 * 1000){
                NotificationUtil.getInstance().showNotificationAlarm(mContext, NotificationUtil.ID_NOTIFICATTION_ANTIVIRUS_1, 0);
                return Result.success();
            } else {
                if((System.currentTimeMillis() - PreferenceUtils.getLastAntivirusTime()) >  millis){
                    int days = getDaysSinceLast(PreferenceUtils.getLastAntivirusTime());
                    NotificationUtil.getInstance().showNotificationAlarm(mContext, NotificationUtil.ID_NOTIFICATTION_ANTIVIRUS, days);
                    return Result.success();
                }
            }
        }

        if(System.currentTimeMillis() - PreferenceUtils.getFunNotifyShowTime("junk") > ONE_DAY_MILLI){
            PreferenceUtils.setFunNotifyShowTime(System.currentTimeMillis(), "junk");
            long junkTimeInterval = Toolbox.getTimeAlarmJunkFile(false);
            if(junkTimeInterval > 0
                    && (System.currentTimeMillis() - PreferenceUtils.getLastCleanTime()) >  junkTimeInterval){
                MyCleanTask myCleanTask = new MyCleanTask(mContext, new MyCleanTask.BgScanCallback() {
                    @Override
                    public void onScanFinish(long size) {
                        NotificationUtil.getInstance().showNotificationAlarm(mContext, NotificationUtil.ID_NOTIFICATTION_JUNK_FILE, size);
                    }
                });
                myCleanTask.getFilesFromDirApkOld();
                return Result.success();
            }
        }

        //性能提醒： “您的手机内存已满/存储空间不足，一键清理可提升手机速度！”
        //
        //电池提醒： “手机电量即将耗尽，打开App可查看省电方案。”
        List<String> recommendList = checkRecommendNotify();
        if(!recommendList.isEmpty()){
            Random random = new Random();
            int randomIndex = random.nextInt(recommendList.size());
            String chosenKey = recommendList.get(randomIndex);
            int notificationId = -1;
            switch (chosenKey){
                case "notimanage":
                    notificationId = NotificationUtil.ID_NOTIFICATTION_NOTIFICATION;
                    break;
                case "applock":
                    notificationId = NotificationUtil.ID_NOTIFICATTION_APPLOCK;
                    break;
                case "wifi":
                    notificationId = NotificationUtil.ID_NOTIFICATTION_WIFI;
                    break;
                case "deepclean":
                    notificationId = NotificationUtil.ID_NOTIFICATTION_DEEP_CLEAN;
                    break;
                case "filelock": // 对应 Photo Lock
                    notificationId = NotificationUtil.ID_NOTIFICATTION_PHOTO_LOCK;
                    break;
                case "similarphoto":
                    notificationId = NotificationUtil.ID_NOTIFICATTION_PHOTO_SIMILAR;
                    break;
                case "appmanager":
                    notificationId = NotificationUtil.ID_NOTIFICATTION_APP_MANAGER;
                    break;
            }
            if (notificationId != -1) {
                // 发送通知
                NotificationUtil.getInstance().showNotificationAlarm(mContext, notificationId, 0);
                // 更新该功能键的通知显示时间
                PreferenceUtils.setFunNotifyShowTime(System.currentTimeMillis(), chosenKey);
            }
        }

        return Result.success();
    }

    private List<String> checkRecommendNotify(){
        List<String> eligibleNotificationKeys = new ArrayList<>();

        if(!SystemUtil.isNotificationListenerEnabled(mContext) && (System.currentTimeMillis() - PreferenceUtils.getFunNotifyShowTime("notimanage")) > ONE_DAY_MILLI){
//            PreferenceUtils.setFunNotifyShowTime(System.currentTimeMillis(), "notimanage");
//            NotificationUtil.getInstance().showNotificationAlarm(mContext, NotificationUtil.ID_NOTIFICATTION_NOTIFICATION, 0);
            eligibleNotificationKeys.add("notimanage");
        }

        boolean lock = SpUtil.getInstance().getBoolean(AppConstants.LOCK_STATE);
        if(!lock && (System.currentTimeMillis() - PreferenceUtils.getFunNotifyShowTime("applock") > ONE_DAY_MILLI)){
//            PreferenceUtils.setFunNotifyShowTime(System.currentTimeMillis(), "applock");
//            NotificationUtil.getInstance().showNotificationAlarm(mContext, NotificationUtil.ID_NOTIFICATTION_APPLOCK, 0);
            eligibleNotificationKeys.add("applock");
        }

        if(System.currentTimeMillis() - PreferenceUtils.getFunNotifyShowTime("wifi") > ONE_DAY_MILLI){
//            PreferenceUtils.setFunNotifyShowTime(System.currentTimeMillis(), "wifi");
//            NotificationUtil.getInstance().showNotificationAlarm(mContext, NotificationUtil.ID_NOTIFICATTION_WIFI, 0);
            eligibleNotificationKeys.add("wifi");
        }

        if(System.currentTimeMillis() - PreferenceUtils.getFunNotifyShowTime("deepclean") > ONE_DAY_MILLI){
//            PreferenceUtils.setFunNotifyShowTime(System.currentTimeMillis(), "deepclean");
//            NotificationUtil.getInstance().showNotificationAlarm(mContext, NotificationUtil.ID_NOTIFICATTION_DEEP_CLEAN, 0);
            eligibleNotificationKeys.add("deepclean");
        }

        if(System.currentTimeMillis() - PreferenceUtils.getFunNotifyShowTime("filelock") > ONE_DAY_MILLI){
//            PreferenceUtils.setFunNotifyShowTime(System.currentTimeMillis(), "filelock");
//            NotificationUtil.getInstance().showNotificationAlarm(mContext, NotificationUtil.ID_NOTIFICATTION_PHOTO_LOCK, 0);
            eligibleNotificationKeys.add("filelock");
        }

        if(System.currentTimeMillis() - PreferenceUtils.getFunNotifyShowTime("similarphoto") > ONE_DAY_MILLI){
//            PreferenceUtils.setFunNotifyShowTime(System.currentTimeMillis(), "similarphoto");
//            NotificationUtil.getInstance().showNotificationAlarm(mContext, NotificationUtil.ID_NOTIFICATTION_PHOTO_SIMILAR, 0);
            eligibleNotificationKeys.add("similarphoto");
        }

        if(System.currentTimeMillis() - PreferenceUtils.getFunNotifyShowTime("appmanager") > ONE_DAY_MILLI){
//            PreferenceUtils.setFunNotifyShowTime(System.currentTimeMillis(), "appmanager");
//            NotificationUtil.getInstance().showNotificationAlarm(mContext, NotificationUtil.ID_NOTIFICATTION_APP_MANAGER, 0);
            eligibleNotificationKeys.add("appmanager");
        }
        return eligibleNotificationKeys;
    }

    // 3. 在应用启动或合适位置调度任务
    public static class AppInitializer {

        public static void scheduleVirusJunkScan(Context context) {
            try{
                // 1 天（24 小时）为重复间隔
                long repeatInterval = 6 * 60 * 60 * 1000;//Toolbox.getTimeAlarmJunkFile(false);

                long fistInterval = TimeUnit.HOURS.toMillis(20 + new Random().nextInt(4) + 1);

                TimeUnit timeUnit = TimeUnit.MILLISECONDS;

                // 可选：仅在设备充电时执行
                Constraints constraints = new Constraints.Builder()
//                    .setRequiresCharging(true)
                        .build();

                // 构建周期性任务请求 :contentReference[oaicite:0]{index=0}
                PeriodicWorkRequest scanRequest = new PeriodicWorkRequest.Builder(
                        ScanWorker.class,
                        repeatInterval, timeUnit
                )
                        .setConstraints(constraints)
                        .setInitialDelay(fistInterval, timeUnit)
                        .addTag("ONEVirusJunkScan")
                        .build();

                // 保持任务唯一性：若已存在则保留旧任务 :contentReference[oaicite:1]{index=1}
                WorkManager.getInstance(context)
                        .enqueueUniquePeriodicWork(
                                "ONEVirusJunkScanWork",
                                ExistingPeriodicWorkPolicy.KEEP,
                                scanRequest
                        );
            }catch (Exception e){

            }

        }

        public static void cancelScheduleVirusJunkScan(Context context) {
            try{
                WorkManager.getInstance(context)
                        .cancelUniqueWork("ONEVirusJunkScanWork");
            }catch (Exception e){

            }

        }
    }
}


