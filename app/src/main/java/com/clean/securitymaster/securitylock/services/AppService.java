package com.clean.securitymaster.securitylock.services;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
//import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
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
import androidx.core.app.ServiceCompat;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.clean.securitymaster.SecurityMasterApp;
import com.clean.securitymaster.R;
import com.clean.securitymaster.page.UninstallAppActivity;
import com.clean.securitymaster.page.WifiCheckActivity;
import com.clean.securitymaster.page.notification.NotiCleanActivity;
import com.clean.securitymaster.securitylock.uiact.lock.GestureUnlockLockViewManager;
import com.clean.securitymaster.securitylock.uiact.main.FirstLockPageActivity;
import com.clean.securitymaster.securitylock.base.AppConstants;
import com.clean.securitymaster.securitylock.CommLockInfoManager;
//import com.clean.securitymaster.lock.receiver.BootBroadcastReceiver;
import com.clean.securitymaster.securitylock.utils.NotificationUtil;
import com.clean.securitymaster.securitylock.utils.SpUtil;
//import com.clean.securitymaster.lock.activities.lock.GestureUnlockLockActivity;
import com.clean.securitymaster.page.security.AntivirusSecurityActivity;
import com.clean.securitymaster.page.clean.JunkCleanActivity;
import com.clean.securitymaster.page.main.MainActivity;
import com.clean.securitymaster.utils.Config;
import com.clean.securitymaster.utils.PreferenceUtils;
import com.clean.securitymaster.utils.Toolbox;
import com.clean.securitymaster.utils.AppLog;
//import com.clean.securitymaster.lock.receiver.LockRestarterBroadcastReceiver;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;


public class AppService extends MyIntentService {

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

    public AppService() {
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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !isForegroundRunning) {
            try {
                if (notificationShow()) {
                    isForegroundRunning = true;
                }
            } catch (Exception e) {
                AppLog.e("AppService early foreground", e);
            }
        }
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
        if (!isForegroundRunning) {
            if (!notificationShow()) {
                stopSelf(startId);
                return START_STICKY;
            }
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
            OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(CMSecurityLockWorkder.class).build();
            WorkManager.getInstance(getApplicationContext()).enqueue(request);

            runForever();
        }
    }

    private static AppService instance;
    private static void setInstance(AppService instance) {
        AppService.instance = instance;
    }
    public static AppService getInstance() {
        return instance;
    }

    /** @return false if {@link Service#startForeground} was not allowed (e.g. app in background on API 31+). */
    private boolean notificationShow() {
        boolean ok;
        if (!PreferenceUtils.isShowHideNotificationManager()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ok = NotificationUtil.createNotification(this);
            } else {
                ok = true;
            }
        } else {
            createNotificationChannel(this);
            ok = updateNotification();
        }
        if (ok) {
            notificationClick(this);
        }
        return ok;
    }

    private void runForever() {

        while (threadIsTerminate) {
            String packageName = getLauncherTopApp(AppService.this, activityManager);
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
            SecurityMasterApp.getInstance().clearAllActivity();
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
        com.clean.securitymaster.service.NotificationUtil.getInstance().showNotificationInstallUninstallApk(this, pkgName, com.clean.securitymaster.service.NotificationUtil.ID_NOTIFICATTION_UNINSTALL);
    }


    public void startInstall(String pkgName) {
//        if (PreferenceUtils.isProtectionRealTime() ) {}
        // 不能后台启动了activity
//            NativeAdPool.loadNativeFunctionPage(this);
        com.clean.securitymaster.service.NotificationUtil.getInstance().showNotificationInstallUninstallApk(this, pkgName, com.clean.securitymaster.service.NotificationUtil.ID_NOTIFICATTION_INSTALL);
    }

    View lockView;
    public void showLockView(String packageName) {
        if (lockView != null) {
            Log.i("LockView", "lockView 已显示");
            return;
        }
        mGestureUnlockLockViewManager.onCreate(packageName, AppConstants.LOCK_FROM_FINISH, this);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
                !Settings.canDrawOverlays(SecurityMasterApp.getInstance())) {
            Log.e("LockView", "缺少悬浮窗权限");
            return;
        }

        Log.i("LockView", "showLockView");

        mWindowManager = (WindowManager) SecurityMasterApp.getInstance().getSystemService(Context.WINDOW_SERVICE);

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
            NotificationChannel mChannel = new NotificationChannel(com.clean.securitymaster.service.NotificationUtil.ID_NOTIFI_MANAGER + "", name, importance);
            mNotificationManager.createNotificationChannel(mChannel);
        }
    }

    public Notification showNotification(Context mContext) {
        RemoteViews notificationLayout =
                new RemoteViews(mContext.getPackageName(), R.layout.section_noti_mnger);
        setupViewNotifi(notificationLayout);
//        notificationLayout.setOnClickPendingIntent(R.id.ll_home,
//                com.clean.securitymaster.service.NotificationUtil.getInstance().onButtonNotificationClick(mContext, R.id.ll_home));
        notificationLayout.setOnClickPendingIntent(R.id.ll_cleanup,
                com.clean.securitymaster.service.NotificationUtil.getInstance().onButtonNotificationClick(mContext, R.id.ll_cleanup));
        notificationLayout.setOnClickPendingIntent(R.id.ll_wifi,
                com.clean.securitymaster.service.NotificationUtil.getInstance().onButtonNotificationClick(mContext, R.id.ll_wifi));
        notificationLayout.setOnClickPendingIntent(R.id.ll_appmanager,
                com.clean.securitymaster.service.NotificationUtil.getInstance().onButtonNotificationClick(mContext, R.id.ll_appmanager));
        notificationLayout.setOnClickPendingIntent(R.id.ll_notification,
                com.clean.securitymaster.service.NotificationUtil.getInstance().onButtonNotificationClick(mContext, R.id.ll_notification));
        notificationLayout.setOnClickPendingIntent(R.id.virus_clean,
                com.clean.securitymaster.service.NotificationUtil.getInstance().onButtonNotificationClick(mContext, R.id.virus_clean));

        Notification
                notification = new NotificationCompat.Builder(mContext, com.clean.securitymaster.service.NotificationUtil.ID_NOTIFI_MANAGER + "")
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setSmallIcon(R.drawable.logo_small)
                .setCustomContentView(notificationLayout)
                .build();
        return notification;
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    private void notificationClick(Context mContext){
        IntentFilter intentFilterControl = new IntentFilter();
        intentFilterControl.addAction(com.clean.securitymaster.service.NotificationUtil.ACTION_NOTIFICATION_BUTTON_CLICK);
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
            int id = intent.getIntExtra(com.clean.securitymaster.service.NotificationUtil.EXTRA_BUTTON_CLICKED, -1);
            Config.FUNCTION mFunction = null;
            boolean nothingAction = false;
            switch (id) {
//                case R.id.ll_home:
//                    if (SecurityMasterApp.getInstance().getTopActivity() instanceof MainActivity) {
//                        nothingAction = true;
//                    }
//                    break;
                case R.id.ll_cleanup:
                    if (SecurityMasterApp.getInstance().getTopActivity() instanceof JunkCleanActivity) {
                        nothingAction = true;
                    }
                    mFunction = Config.FUNCTION.JUNK_FILES;
                    break;
                case R.id.ll_wifi:
                    if (SecurityMasterApp.getInstance().getTopActivity() instanceof WifiCheckActivity) {
                        nothingAction = true;
                    }
                    mFunction = Config.FUNCTION.WIFI_SAFE;
                    break;
                case R.id.ll_appmanager:
                    if (SecurityMasterApp.getInstance().getTopActivity() instanceof UninstallAppActivity) {
                        nothingAction = true;
                    }
                    mFunction = Config.FUNCTION.APP_UNINSTALL;
                    break;
                case R.id.virus_clean:
                    if (SecurityMasterApp.getInstance().getTopActivity() instanceof AntivirusSecurityActivity) {
                        nothingAction = true;
                    }
                    mFunction = Config.FUNCTION.ANTIVIRUS;
                    break;
                case R.id.ll_notification:
                case R.id.tv_clean_spam:
                    if (SecurityMasterApp.getInstance().getTopActivity() instanceof NotiCleanActivity) {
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
                AppLog.e("Failed to close system dialogs from notification action", e);
            }

        }
    };

    public boolean updateNotification() {
        try {
            ServiceCompat.startForeground(
                    this,
                    com.clean.securitymaster.service.NotificationUtil.ID_NOTIFI_MANAGER,
                    showNotification(this),
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
            if (!PreferenceUtils.isShowHideNotificationManager()) {
                deleteViewNotifi();
            }
            return true;
        } catch (Exception e) {
            if (NotificationUtil.isForegroundServiceStartNotAllowed(e)) {
                AppLog.e("AppService updateNotification FGS not allowed", e);
            } else {
                AppLog.e("AppService updateNotification failed", e);
            }
            stopSelf();
            return false;
        }
    }

    public void deleteViewNotifi() {
        if (mNotificationManager != null) {
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                //mNotificationManager.deleteNotificationChannel(String.valueOf(NotificationUtil.ID_NOTIFI_MANAGER));
//            }
//            stopForeground(true);
            mNotificationManager.cancel(com.clean.securitymaster.service.NotificationUtil.ID_NOTIFI_MANAGER);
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
