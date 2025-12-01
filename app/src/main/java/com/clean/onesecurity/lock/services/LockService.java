package com.clean.onesecurity.lock.services;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
//import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.RemoteViews;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.clean.onesecurity.OneSecurityApp;
import com.clean.onesecurity.R;
import com.clean.onesecurity.lock.activities.lock.GestureUnlockLockViewManager;
import com.clean.onesecurity.lock.activities.main.SplashLockActivity;
import com.clean.onesecurity.lock.base.AppConstants;
import com.clean.onesecurity.lock.db.CommLockInfoManager;
//import com.clean.onesecurity.lock.receiver.BootBroadcastReceiver;
import com.clean.onesecurity.lock.utils.NotificationUtil;
import com.clean.onesecurity.lock.utils.SpUtil;
//import com.clean.onesecurity.lock.activities.lock.GestureUnlockLockActivity;
import com.clean.onesecurity.pro.BillCommon;
import com.clean.onesecurity.rereads.MyCommon;
import com.clean.onesecurity.screen.antivirus.AntivirusActivity;
import com.clean.onesecurity.screen.antivirus.ScanAppInstallActivityTrust;
import com.clean.onesecurity.screen.appManager.AppManagerActivity;
import com.clean.onesecurity.screen.cleanNotification.NotificationCleanActivity;
import com.clean.onesecurity.screen.junkfile.JunkFileActivity;
import com.clean.onesecurity.screen.main.MainActivity;
import com.clean.onesecurity.utils.Config;
import com.clean.onesecurity.utils.PreferenceUtils;
import com.clean.onesecurity.utils.Toolbox;
import com.trustlook.sdk.cloudscan.CloudScanClient;
import com.trustlook.sdk.cloudscan.CloudScanListener;
import com.trustlook.sdk.data.AppInfo;
import com.trustlook.sdk.data.Region;
//import com.clean.onesecurity.lock.receiver.LockRestarterBroadcastReceiver;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;


public class LockService extends MyIntentService {

    public static final String UNLOCK_ACTION = "UNLOCK_ACTION";
    public static final String LOCK_SERVICE_LASTTIME = "LOCK_SERVICE_LASTTIME";
    public static final String LOCK_SERVICE_LASTAPP = "LOCK_SERVICE_LASTAPP";
    private static final String TAG = "LockService";
    public static boolean isActionLock = false;
    public boolean threadIsTerminate = false;
    @Nullable
    public String savePkgName;
    UsageStatsManager sUsageStatsManager;
    Timer timer = new Timer();
    //private boolean isLockTypeAccessibility;
    private long lastUnlockTimeSeconds = 0;
    private String lastUnlockPackageName = "";
    private boolean lockState;
    private ServiceReceiver mServiceReceiver;
    private CommLockInfoManager mLockInfoManager;

    private GestureUnlockLockViewManager mGestureUnlockLockViewManager;
    public WindowManager mWindowManager;
    @Nullable
    private ActivityManager activityManager;

    public LockService() {
        super("LockService");
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    @Override
    public void onCreate() {
        super.onCreate();
//        notificationShow();
        mGestureUnlockLockViewManager = new GestureUnlockLockViewManager();
        mWindowManager = (WindowManager) getSystemService(Context.WINDOW_SERVICE);

        lockState = SpUtil.getInstance().getBoolean(AppConstants.LOCK_STATE);
        mLockInfoManager = new CommLockInfoManager(this);
        activityManager = (ActivityManager) getSystemService(ACTIVITY_SERVICE);

        mServiceReceiver = new ServiceReceiver();
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_SCREEN_ON);
        filter.addAction(Intent.ACTION_SCREEN_OFF);
        filter.addAction(UNLOCK_ACTION);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ 必须加 flags
            registerReceiver(mServiceReceiver, filter, Context.RECEIVER_EXPORTED);
        } else {
            // 低于 API 33 使用传统方式
            registerReceiver(mServiceReceiver, filter);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            sUsageStatsManager = (UsageStatsManager) this.getSystemService(Context.USAGE_STATS_SERVICE);
        }

        threadIsTerminate = true;

        if (mPackageRecerver == null) {
            mPackageRecerver = new PackageRecerver();
            mPackageRecerver.OnCreate(this);
        }
    }

    private boolean isForegroundRunning = false;
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // 1. 确保在调用父类之前设置前台状态，这是最关键的一步
        if (!isForegroundRunning) {
            notificationShow();
            isForegroundRunning = true;
        }

        // 2. 调用父类方法，触发 onHandleIntent()
        // 由于父类是 IntentService，它会在内部处理启动/停止逻辑
        super.onStartCommand(intent, flags, startId);

        // 3. 返回 START_STICKY 确保服务被杀死后能够被系统尝试重启
        return START_STICKY;
    }

    @Override
    protected void onHandleIntent(Intent intent) {
        if (instance == null) {
//            restartService = false;
            setInstance(this);
        }

        lockState = SpUtil.getInstance().getBoolean(AppConstants.LOCK_STATE);
        if(lockState){
            OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(AppLoaderWorkder.class).build();
            WorkManager.getInstance(getApplicationContext()).enqueue(request);

            runForever();
        }
    }

    private static LockService instance;
    private static void setInstance(LockService instance) {
        LockService.instance = instance;
    }
    public static LockService getInstance() {
        return instance;
    }

    private void notificationShow(){
        if(!PreferenceUtils.isShowHideNotificationManager()){
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationUtil.createNotification(this);
            }
        } else {
            createNotificationChannel(this);
            updateNotification();
        }
        notificationClick(this);
    }

    private void runForever() {

        while (threadIsTerminate) {
            String packageName = getLauncherTopApp(LockService.this, activityManager);
//            Log.d("app_lock","lockState:"+lockState);
            if (lockState && !TextUtils.isEmpty(packageName) && !inWhiteList(packageName)) {
                boolean isLockOffScreenTime = SpUtil.getInstance().getBoolean(AppConstants.LOCK_AUTO_SCREEN_TIME, false);
                boolean isLockOffScreen = SpUtil.getInstance().getBoolean(AppConstants.LOCK_AUTO_SCREEN, false);
                savePkgName = SpUtil.getInstance().getString(AppConstants.LOCK_LAST_LOAD_PKG_NAME, "");

                if (isLockOffScreenTime && !isLockOffScreen) {
                    long time = SpUtil.getInstance().getLong(AppConstants.LOCK_CURR_MILLISECONDS, 0);
                    long leaverTime = SpUtil.getInstance().getLong(AppConstants.LOCK_APART_MILLISECONDS, 0);
                    if (!TextUtils.isEmpty(savePkgName) && !TextUtils.isEmpty(packageName) && !savePkgName.equals(packageName)) {
                        if (getHomes().contains(packageName) || packageName.contains("launcher")) {
                            boolean isSetUnLock = mLockInfoManager.isSetUnLock(savePkgName);
                            if (!isSetUnLock) {
                                if (System.currentTimeMillis() - time > leaverTime) {
                                    mLockInfoManager.lockCommApplication(savePkgName);
                                }
                            }
                        }
                    }
                }

                if (isLockOffScreenTime && isLockOffScreen) {
                    long time = SpUtil.getInstance().getLong(AppConstants.LOCK_CURR_MILLISECONDS, 0);
                    long leaverTime = SpUtil.getInstance().getLong(AppConstants.LOCK_APART_MILLISECONDS, 0);
                    if (!TextUtils.isEmpty(savePkgName) && !TextUtils.isEmpty(packageName) && !savePkgName.equals(packageName)) {
                        if (getHomes().contains(packageName) || packageName.contains("launcher")) {
                            boolean isSetUnLock = mLockInfoManager.isSetUnLock(savePkgName);
                            if (!isSetUnLock) {
                                if (System.currentTimeMillis() - time > leaverTime) {
                                    mLockInfoManager.lockCommApplication(savePkgName);
                                }
                            }
                        }
                    }
                }


                if (!isLockOffScreenTime && isLockOffScreen && !TextUtils.isEmpty(savePkgName) && !TextUtils.isEmpty(packageName)) {
                    if (!savePkgName.equals(packageName)) {
                        isActionLock = false;
                        if (getHomes().contains(packageName) || packageName.contains("launcher")) {
                            boolean isSetUnLock = mLockInfoManager.isSetUnLock(savePkgName);
                            if (!isSetUnLock) {
                                mLockInfoManager.lockCommApplication(savePkgName);
                            }
                        }
                    } else {
                        isActionLock = true;
                    }
                }
                if (!isLockOffScreenTime && !isLockOffScreen && !TextUtils.isEmpty(savePkgName) && !TextUtils.isEmpty(packageName) && !savePkgName.equals(packageName)) {
                    if (getHomes().contains(packageName) || packageName.contains("launcher")) {
                        boolean isSetUnLock = mLockInfoManager.isSetUnLock(savePkgName);
                        if (!isSetUnLock) {
                            mLockInfoManager.lockCommApplication(savePkgName);
                        }
                    }
                }
                boolean lock = mLockInfoManager.isLockedPackageName(packageName);
//                Log.d("app_lock","packageName:"+packageName);
                if (lock) {
                    passwordLock(packageName);
                    continue;
                }
            }
            try {
                Thread.sleep(210);
            } catch (Exception ignore) {
            }
        }
    }

    private boolean inWhiteList(String packageName) {
        return packageName.equals(AppConstants.APP_PACKAGE_NAME);
    }

    public String getLauncherTopApp(@NonNull Context context, @NonNull ActivityManager activityManager) {
        //isLockTypeAccessibility = SpUtil.getInstance().getBoolean(AppConstants.LOCK_TYPE, false);
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
            List<ActivityManager.RunningTaskInfo> appTasks = activityManager.getRunningTasks(1);
            if (null != appTasks && !appTasks.isEmpty()) {
                return appTasks.get(0).topActivity.getPackageName();
            }
        } else {
            long endTime = System.currentTimeMillis();
            long beginTime = endTime - 10000;
            String result = "";
            UsageEvents.Event event = new UsageEvents.Event();
            UsageEvents usageEvents = sUsageStatsManager.queryEvents(beginTime, endTime);
            while (usageEvents.hasNextEvent()) {
                usageEvents.getNextEvent(event);
                if (event.getEventType() == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                    result = event.getPackageName();
                }
            }
            if (!TextUtils.isEmpty(result)) {
                return result;
            }
        }
        return "";
    }

    @NonNull
    private List<String> getHomes() {
        List<String> names = new ArrayList<>();
        PackageManager packageManager = this.getPackageManager();
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_HOME);
        List<ResolveInfo> resolveInfo = packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY);
        for (ResolveInfo ri : resolveInfo) {
            names.add(ri.activityInfo.packageName);
        }
        return names;
    }

    private void passwordLock(String packageName) {
        try {
            OneSecurityApp.getInstance().clearAllActivity();
        } catch (Exception e) {

        }
//        Intent intent = new Intent(this, GestureUnlockLockActivity.class);
//        intent.putExtra(AppConstants.LOCK_PACKAGE_NAME, packageName);
//        intent.putExtra(AppConstants.LOCK_FROM, AppConstants.LOCK_FROM_FINISH);
//        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//        startActivity(intent);

        showLockView(packageName);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        threadIsTerminate = false;
        timer.cancel();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationUtil.cancelNotification(this);
        }
        lockState = SpUtil.getInstance().getBoolean(AppConstants.LOCK_STATE);
//        if (lockState) {
//            Intent intent = new Intent(this, LockRestarterBroadcastReceiver.class);
//            intent.putExtra("type", "lockservice");
//            sendBroadcast(intent);
//        }
//        if (lockState) {
//            WorkManager.getInstance(this).enqueue(
//                    new OneTimeWorkRequest.Builder(AppLoaderWorkder.class)
//                            .setInitialDelay(1, TimeUnit.SECONDS) // 延迟几秒启动，系统稳定后再跑
//                            .build());
//        }
        dismissLockView();

        try {
            if (mPackageRecerver != null) {
                mPackageRecerver.OnDestroy(this);
                mPackageRecerver = null;
            }
        } catch (Exception e) {}
        try {
            unregisterReceiver(mServiceReceiver);
        } catch (Exception e) {}
        try {
            unregisterReceiver(receiver);
        } catch (Exception e) {}
    }

    private PackageRecerver mPackageRecerver;
    @Override
    public void onTaskRemoved(Intent rootIntent) {
        super.onTaskRemoved(rootIntent);
        threadIsTerminate = false;
        timer.cancel();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationUtil.cancelNotification(this);
        }
        lockState = SpUtil.getInstance().getBoolean(AppConstants.LOCK_STATE);
        if (lockState) {
//            Intent restartServiceTask = new Intent(getApplicationContext(), this.getClass());
//            restartServiceTask.setPackage(getPackageName());
//
//
//            int flags;
//            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
//                flags = PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE;
//            } else
//                flags = PendingIntent.FLAG_ONE_SHOT;
//
//            PendingIntent restartPendingIntent = PendingIntent.getService(getApplicationContext(), 1495, restartServiceTask, flags);
//            AlarmManager myAlarmService = (AlarmManager) getApplicationContext().getSystemService(Context.ALARM_SERVICE);
//            myAlarmService.set(
//                    AlarmManager.ELAPSED_REALTIME,
//                    SystemClock.elapsedRealtime() + 1500,
//                    restartPendingIntent);

//            WorkManager.getInstance(this).enqueue(
//                    new OneTimeWorkRequest.Builder(AppLoaderWorkder.class)
//                            .setInitialDelay(1, TimeUnit.SECONDS) // 延迟几秒启动，系统稳定后再跑
//                            .build());
        }

    }

    public class ServiceReceiver extends BroadcastReceiver {

        @Override
        public void onReceive(Context context, @NonNull Intent intent) {
            String action = intent.getAction();

            boolean isLockOffScreen = SpUtil.getInstance().getBoolean(AppConstants.LOCK_AUTO_SCREEN, false);
            boolean isLockOffScreenTime = SpUtil.getInstance().getBoolean(AppConstants.LOCK_AUTO_SCREEN_TIME, false);

            switch (action) {
                case UNLOCK_ACTION:
                    lastUnlockPackageName = intent.getStringExtra(LOCK_SERVICE_LASTAPP);
                    lastUnlockTimeSeconds = intent.getLongExtra(LOCK_SERVICE_LASTTIME, lastUnlockTimeSeconds);
                    break;
                case Intent.ACTION_SCREEN_OFF:
                    SpUtil.getInstance().putLong(AppConstants.LOCK_CURR_MILLISECONDS, System.currentTimeMillis());

                    if (!isLockOffScreenTime && isLockOffScreen) {
                        String savePkgName = SpUtil.getInstance().getString(AppConstants.LOCK_LAST_LOAD_PKG_NAME, "");
                        if (!TextUtils.isEmpty(savePkgName)) {
                            if (isActionLock) {
                                mLockInfoManager.lockCommApplication(lastUnlockPackageName);
                            }
                        }
                    }
                    break;
            }
        }
    }

    public class PackageRecerver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action.equals(Intent.ACTION_PACKAGE_ADDED)) {
                String pkgName = intent.getData().getSchemeSpecificPart();
                startInstall(pkgName);
            } else if (action.equals(Intent.ACTION_PACKAGE_REMOVED)) {
                String pkgName = intent.getData().getSchemeSpecificPart();
                if (PreferenceUtils.isScanUninstaillApk() ){
                    startUninstall(pkgName);
                }
            }
        }

        public final void OnCreate(Context context) {
            IntentFilter filter = new IntentFilter();
            filter.addAction(Intent.ACTION_PACKAGE_ADDED);
            filter.addAction(Intent.ACTION_PACKAGE_REMOVED);
            filter.addDataScheme("package");
            context.registerReceiver(this, filter);
        }

        public final void OnDestroy(Context context) {
            if (context != null) {
                context.unregisterReceiver(this);
            }
        }
    }


      public void startUninstall(String pkgName) {
          //不能后台启动了activity
//        NativeAdPool.loadNativeFunctionPage(this);
        com.clean.onesecurity.service.NotificationUtil.getInstance().showNotificationInstallUninstallApk(this, pkgName, com.clean.onesecurity.service.NotificationUtil.ID_NOTIFICATTION_UNINSTALL);
    }


    public void startInstall(String pkgName) {
//        if (PreferenceUtils.isProtectionRealTime() ) {}
        // 不能后台启动了activity
        if(BillCommon.isProVersion() && MyCommon.useTrustlook()){
            startCheckPkg(pkgName);
        } else {
//            NativeAdPool.loadNativeFunctionPage(this);
            com.clean.onesecurity.service.NotificationUtil.getInstance().showNotificationInstallUninstallApk(this, pkgName, com.clean.onesecurity.service.NotificationUtil.ID_NOTIFICATTION_INSTALL);
        }
    }

    public void startCheckPkg(String pkgName){
        CloudScanClient cloudScanClient = new CloudScanClient.Builder(this)
                // 设置服务地区，
                // 海外地区设置：Region.INTL，百度用户设置：Region.BAIDU
                .setRegion(Region.INTL)
                // 设置连接超时时长，单位为毫秒
                .setConnectionTimeout(30000)
                //设置传输超时时长，单位为毫秒
                .setSocketTimeout(30000)
                .build();
        List plist = new ArrayList();
        plist.add(pkgName);
        cloudScanClient.startQuickScan(plist, new CloudScanListener() {
            @Override
            public void onScanStarted() {
            }

            @Override
            public void onScanProgress(int curr, int total, AppInfo result) {
            }

            @Override
            public void onScanError(int errCode, String message) {
            }

            @Override
            public void onScanCanceled() {
            }

            @Override
            public void onScanInterrupt() {
            }

            @Override
            public void onScanFinished(List<AppInfo> results) {
                if(results == null || results.isEmpty()){
                    return;
                }

                showNotificationInstallApk(LockService.this, pkgName,com.clean.onesecurity.service.NotificationUtil.ID_NOTIFICATTION_INSTALL, results);
            }
        });
    }

    public void showNotificationInstallApk(Context mContext, String pkgName, int notificationID, List<AppInfo> results) {
        AppInfo riskAppInfo = null;
        for(AppInfo appInfo: results){
            if(appInfo.getPackageName().equals(pkgName)){
                if(appInfo.getScore() >= 6){
                    riskAppInfo = appInfo;
                }
            }
        }

        NotificationManager manager = (NotificationManager) mContext.getSystemService(Context.NOTIFICATION_SERVICE);
        RemoteViews remoteViews = new RemoteViews(mContext.getPackageName(), R.layout.layout_notification_alarm);
        int smallIcon = 0;
        Intent resultIntent = null;

        try {
            ApplicationInfo appInfo = getPackageManager().getApplicationInfo(pkgName, 0);

            PackageManager mPackageManager = getPackageManager();

            resultIntent = new Intent(mContext, ScanAppInstallActivityTrust.class);
            resultIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            resultIntent.putExtra(Config.PKG_RECERVER_DATA, pkgName);
            smallIcon = R.drawable.logo_small;
            remoteViews.setTextViewText(R.id.tv_content, mContext.getString(R.string.dectect_apk_install_1, appInfo.loadLabel(mPackageManager).toString()));

            if(riskAppInfo != null){
                if(riskAppInfo.getScore() >= 8){
                    remoteViews.setTextViewText(R.id.tv_title, mContext.getString(R.string.this_high_risk));
                } else if(riskAppInfo.getScore() >= 6){
                    remoteViews.setTextViewText(R.id.tv_title, mContext.getString(R.string.this_suspicious));
                }
            } else {
                remoteViews.setTextViewText(R.id.tv_title, mContext.getString(R.string.app_safe));
            }

            remoteViews.setImageViewBitmap(R.id.im_icon, Toolbox.drawableToBitmap(mContext, mContext.getResources().getDrawable(R.drawable.logo_small)));
//            remoteViews.setViewVisibility(R.id.tv_action, View.GONE);
            remoteViews.setTextViewText(R.id.tv_action, getString(R.string.check));

            int flags;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
            } else
                flags = PendingIntent.FLAG_UPDATE_CURRENT;

            PendingIntent resultPendingIntent = PendingIntent.getActivity(mContext, notificationID, resultIntent, flags);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                CharSequence name = mContext.getString(R.string.app_name);
                int importance = NotificationManager.IMPORTANCE_HIGH;
                NotificationChannel mChannel = new NotificationChannel(notificationID + "", name, importance);
                manager.createNotificationChannel(mChannel);
            }
            Notification
                    notification = new NotificationCompat.Builder(mContext, notificationID + "")
                    .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                    .setCustomContentView(remoteViews)
                    .setContentIntent(resultPendingIntent)
                    .setSmallIcon(smallIcon)
                    .build();
            manager.notify(notificationID, notification);
        } catch (PackageManager.NameNotFoundException e) {

        }

    }

    View lockView;
    public void showLockView(String packageName) {
        if (lockView != null) {
            Log.i("LockView", "lockView 已显示");
            return;
        }
        mGestureUnlockLockViewManager.onCreate(packageName, AppConstants.LOCK_FROM_FINISH, this);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
                !Settings.canDrawOverlays(OneSecurityApp.getInstance())) {
            Log.e("LockView", "缺少悬浮窗权限");
            return;
        }

        Log.i("LockView", "showLockView");

        mWindowManager = (WindowManager) OneSecurityApp.getInstance().getSystemService(Context.WINDOW_SERVICE);

        lockView = mGestureUnlockLockViewManager.getLockView();

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ?
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY :
                        WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN |
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 0;
        params.y = 0;

        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                mWindowManager.addView(lockView, params);
                Log.e("LockView", "添加chenggong");
            } catch (Exception e) {
                Log.e("LockView", "添加失败", e);
            }
        });
    }

    public void dismissLockView() {
        if (lockView != null) {
            mGestureUnlockLockViewManager.onDestroy();
            mWindowManager.removeView(lockView);
            lockView = null;
        }
    }


    //notification


    NotificationManager mNotificationManager;
    public void createNotificationChannel(Context mContext) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = mContext.getString(R.string.app_name);
            int importance = NotificationManager.IMPORTANCE_HIGH;
            mNotificationManager = (NotificationManager) mContext.getSystemService(Context.NOTIFICATION_SERVICE);
            NotificationChannel mChannel = new NotificationChannel(com.clean.onesecurity.service.NotificationUtil.ID_NOTIFI_MANAGER + "", name, importance);
            mNotificationManager.createNotificationChannel(mChannel);
        }
    }

    public Notification showNotification(Context mContext) {
        RemoteViews notificationLayout =
                new RemoteViews(mContext.getPackageName(), R.layout.layout_notification_manager);
        setupViewNotifi(notificationLayout);
        notificationLayout.setOnClickPendingIntent(R.id.ll_home,
                com.clean.onesecurity.service.NotificationUtil.getInstance().onButtonNotificationClick(mContext, R.id.ll_home));
        notificationLayout.setOnClickPendingIntent(R.id.ll_cleanup,
                com.clean.onesecurity.service.NotificationUtil.getInstance().onButtonNotificationClick(mContext, R.id.ll_cleanup));
        notificationLayout.setOnClickPendingIntent(R.id.ll_applock,
                com.clean.onesecurity.service.NotificationUtil.getInstance().onButtonNotificationClick(mContext, R.id.ll_applock));
        notificationLayout.setOnClickPendingIntent(R.id.ll_appmanager,
                com.clean.onesecurity.service.NotificationUtil.getInstance().onButtonNotificationClick(mContext, R.id.ll_appmanager));
        notificationLayout.setOnClickPendingIntent(R.id.ll_notification,
                com.clean.onesecurity.service.NotificationUtil.getInstance().onButtonNotificationClick(mContext, R.id.ll_notification));
        notificationLayout.setOnClickPendingIntent(R.id.virus_clean,
                com.clean.onesecurity.service.NotificationUtil.getInstance().onButtonNotificationClick(mContext, R.id.virus_clean));

        Notification
                notification = new NotificationCompat.Builder(mContext, com.clean.onesecurity.service.NotificationUtil.ID_NOTIFI_MANAGER + "")
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setSmallIcon(R.drawable.logo_small)
                .setCustomContentView(notificationLayout)
                .build();
        return notification;
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    private void notificationClick(Context mContext){
        IntentFilter intentFilterControl = new IntentFilter();
        intentFilterControl.addAction(com.clean.onesecurity.service.NotificationUtil.ACTION_NOTIFICATION_BUTTON_CLICK);
        try {
            mContext.unregisterReceiver(receiver);
        } catch (Exception e) {

        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ 必须带 flag
            mContext.registerReceiver(receiver, intentFilterControl,Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(receiver, intentFilterControl);
        }

    }
    private void setupViewNotifi(RemoteViews notificationLayout) {

    }

    public BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            int id = intent.getIntExtra(com.clean.onesecurity.service.NotificationUtil.EXTRA_BUTTON_CLICKED, -1);
            Config.FUNCTION mFunction = null;
            boolean nothingAction = false;
            switch (id) {
                case R.id.ll_home:
                    if (OneSecurityApp.getInstance().getTopActivity() instanceof MainActivity) {
                        nothingAction = true;
                    }
                    break;
                case R.id.ll_cleanup:
                    if (OneSecurityApp.getInstance().getTopActivity() instanceof JunkFileActivity) {
                        nothingAction = true;
                    }
                    mFunction = Config.FUNCTION.JUNK_FILES;
                    break;
                case R.id.ll_applock:
                    if (OneSecurityApp.getInstance().getTopActivity() instanceof SplashLockActivity) {
                        nothingAction = true;
                    }
                    mFunction = Config.FUNCTION.APP_LOCK;
                    break;
                case R.id.ll_appmanager:
                    if (OneSecurityApp.getInstance().getTopActivity() instanceof AppManagerActivity) {
                        nothingAction = true;
                    }
                    mFunction = Config.FUNCTION.APP_UNINSTALL;
                    break;
                case R.id.virus_clean:
                    if (OneSecurityApp.getInstance().getTopActivity() instanceof AntivirusActivity) {
                        nothingAction = true;
                    }
                    mFunction = Config.FUNCTION.ANTIVIRUS;
                    break;
                case R.id.ll_notification:
                case R.id.tv_clean_spam:
                    if (OneSecurityApp.getInstance().getTopActivity() instanceof NotificationCleanActivity) {
                        nothingAction = true;
                    }
                    mFunction = Config.FUNCTION.NOTIFICATION_MANAGER;
                    break;
            }
            if (!Toolbox.isAppOnForeground(context))
                nothingAction = false;
            if (!nothingAction)
                openScreenFromNoti(mFunction);
            try{
                Intent it = new Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS);
                context.sendBroadcast(it);
            }catch (Exception e){
                e.printStackTrace();
            }

        }
    };

    public void updateNotification() {
        startForeground(com.clean.onesecurity.service.NotificationUtil.ID_NOTIFI_MANAGER, showNotification(this));
        if (!PreferenceUtils.isShowHideNotificationManager())
            deleteViewNotifi();
    }

    public void deleteViewNotifi() {
        if (mNotificationManager != null) {
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                //mNotificationManager.deleteNotificationChannel(String.valueOf(NotificationUtil.ID_NOTIFI_MANAGER));
//            }
//            stopForeground(true);
            mNotificationManager.cancel(com.clean.onesecurity.service.NotificationUtil.ID_NOTIFI_MANAGER);
        }
    }

    public void openScreenFromNoti(Config.FUNCTION mFunction) {
        Intent intentAct = new Intent(this, MainActivity.class);
        intentAct.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        if (mFunction != null)
            intentAct.putExtra(Config.DATA_OPEN_FUNCTION, mFunction.id);
        startActivity(intentAct);
    }

}
