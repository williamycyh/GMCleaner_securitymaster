package com.clean.securitymaster;

import androidx.multidex.MultiDexApplication;

import com.clean.securitymaster.utils.BillUtils;
import com.clean.securitymaster.ads.AdCenter;
import com.clean.securitymaster.ads.AdUnit;
//import com.clean.securitymaster.ads.AppOpenAdManager;
//import com.clean.securitymaster.ads.SplashOpenAdManager;
import com.clean.securitymaster.page.BaseActivity;
import com.clean.securitymaster.page.main.MainActivity;
import com.clean.securitymaster.utils.PreferenceUtils;
//import com.clean.securitymaster.lock.activities.lock.GestureUnlockLockActivity;
import com.clean.securitymaster.securitylock.utils.SpUtil;
import com.google.firebase.FirebaseApp;
import com.google.firebase.analytics.FirebaseAnalytics;

import org.litepal.LitePal;

import java.util.ArrayList;
import java.util.List;

public class SecurityMasterApp extends MultiDexApplication {

    private static List<BaseActivity> activityList;

    private static SecurityMasterApp instance;

    public static SecurityMasterApp getInstance() {
        return instance;
    }

    private synchronized static void setInstance(SecurityMasterApp instance) {
        SecurityMasterApp.instance = instance;
    }

//    private AppOpenAdManager openAdManager;
//    private SplashOpenAdManager splashOpenAdManager;
//    public SplashOpenAdManager getSplashOpenAdManager() {
//        return splashOpenAdManager;
//    }

    @Override
    public void onCreate() {
        super.onCreate();
        if (instance == null)
            setInstance(SecurityMasterApp.this);

        LitePal.initialize(this);

        // initialize firebase
        FirebaseApp.initializeApp(this);

        PreferenceUtils.init(this);
        if (PreferenceUtils.getTimeInstallApp() == 0)
            PreferenceUtils.setTimeInstallApp(System.currentTimeMillis());
        SpUtil.getInstance().init(instance);
        activityList = new ArrayList<>();

        BillUtils.getInstance().initBill(this);

        analytics = FirebaseAnalytics.getInstance(this);
//        openAdManager = new AppOpenAdManager(this);
//        splashOpenAdManager = new SplashOpenAdManager(this, AdUnit.OPEN_APP_AD);
        AdCenter.Companion.initMaxSDKGDPR(this);

//        registerActivityLifecycleCallbacks(oneActivityCallback);
    }

    private FirebaseAnalytics analytics;
    public FirebaseAnalytics getAnalytics() {
        return analytics;
    }

    public void doForCreate(BaseActivity activity) {
        activityList.add(activity);
    }

    public void doForFinish(BaseActivity activity) {
        activityList.remove(activity);
    }

    public BaseActivity getTopActivity() {
        if (activityList.isEmpty())
            return null;
        return activityList.get(activityList.size() - 1);
    }

    public void clearAllActivity() {
        for (BaseActivity activity : activityList) {
            if (activity != null ) //&& !(activity instanceof GestureUnlockLockActivity)
                activity.clear();
        }
        activityList.clear();
    }

    public List<BaseActivity> getActivityList() {
        return activityList;
    }

    public void clearAllActivityUnlessMain() {
        for (BaseActivity activity : activityList) {
            if (activity != null && !(activity instanceof MainActivity))
                activity.clear();
        }
        activityList.clear();
    }


//    private int startedActivityCount = 0;
//    private boolean isInBackground = true;
//    private boolean isFirstLaunch = true;
//    private long lastAdShownTime = 0;
//    private static final long MIN_AD_INTERVAL_MS =  60 * 1000; // 60 秒冷却
//    class OneActivityCallback implements ActivityLifecycleCallbacks {
//
//        @Override
//        public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle bundle) {
//
//        }
//
//        @Override
//        public void onActivityStarted(@NonNull Activity activity) {
//            startedActivityCount++;
////            Log.d("yh","onActivityStarted");
//            if (isInBackground && startedActivityCount == 1) {
//                isInBackground = false;
//
//                // 忽略首次启动
//                if (isFirstLaunch) {
//                    isFirstLaunch = false;
//                    return;
//                }
//
//                // 冷却控制
//                long now = System.currentTimeMillis();
//                if (now - lastAdShownTime > MIN_AD_INTERVAL_MS) {
////                    MyCommon.showFullScreen(activity);
////                    Log.d("yh","onActivityStarted show ad");
//                    lastAdShownTime = now;
//                }
//            }
//        }
//
//        @Override
//        public void onActivityResumed(@NonNull Activity activity) {
//
//        }
//
//        @Override
//        public void onActivityPaused(@NonNull Activity activity) {
//
//        }
//
//        @Override
//        public void onActivityStopped(@NonNull Activity activity) {
//            startedActivityCount--;
//            if (startedActivityCount == 0) {
//                isInBackground = true;
////                Log.d("yh","onActivityStopped isInBackground");
//            }
//        }
//
//        @Override
//        public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle bundle) {
//
//        }
//
//        @Override
//        public void onActivityDestroyed(@NonNull Activity activity) {
//
//        }
//    }
}
