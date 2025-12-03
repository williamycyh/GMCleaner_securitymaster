package com.clean.securitymaster.lock.services;//package com.clean.securitymaster.lock.services;

import android.app.IntentService;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.work.ListenableWorker;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.clean.securitymaster.lock.base.AppConstants;
import com.clean.securitymaster.lock.db.CommLockInfoManager;
import com.clean.securitymaster.lock.model.CommLockInfo;
import com.clean.securitymaster.lock.model.FaviterInfo;
import com.clean.securitymaster.lock.utils.NotificationUtil;
import com.clean.securitymaster.lock.utils.SpUtil;

import org.litepal.Operator;
//import org.litepal.crud.DataSupport;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class AppLoaderWorkder extends Worker {

    private PackageManager mPackageManager;
    private CommLockInfoManager mLockInfoManager;

    public AppLoaderWorkder(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        mPackageManager = context.getPackageManager();
        mLockInfoManager = new CommLockInfoManager(context);
    }

    long lasttime = 0L;
    @NonNull
    @Override
    public Result doWork() {
//        boolean status = SpUtil.getInstance().getBoolean(AppConstants.LOCK_STATE, false);
//        Log.d("app_lock","doWork:"+ status);
        Context ctx = getApplicationContext();

        if (SpUtil.getInstance().getBoolean(AppConstants.LOCK_STATE, false)) {
            if (!BackgroundManager.getInstance().init(ctx).isServiceRunning(LockService.class)) {
                BackgroundManager.getInstance().init(ctx).startService(LockService.class);
            }
        }

//        if(lasttime > 0 && (System.currentTimeMillis() - lasttime < 5*60*1000)){
//            return ListenableWorker.Result.success();
//        }
        lasttime = System.currentTimeMillis();
        boolean isInitFaviter = SpUtil.getInstance().getBoolean(AppConstants.LOCK_IS_INIT_FAVITER, false);
        boolean isInitDb = SpUtil.getInstance().getBoolean(AppConstants.LOCK_IS_INIT_DB, false);

        if (!isInitFaviter) {
            SpUtil.getInstance().putBoolean(AppConstants.LOCK_IS_INIT_FAVITER, true);
            initFavoriteApps();
        }

        Intent intent = new Intent(Intent.ACTION_MAIN, null);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> resolveInfos = mPackageManager.queryIntentActivities(intent, 0);

        if (isInitDb) {
            List<ResolveInfo> appList = new ArrayList<>();
            List<CommLockInfo> dbList = mLockInfoManager.getAllCommLockInfos();

            for (ResolveInfo resolveInfo : resolveInfos) {
                if (!resolveInfo.activityInfo.packageName.equals(AppConstants.APP_PACKAGE_NAME)) {
                    appList.add(resolveInfo);
                }
            }

            if (appList.size() > dbList.size()) {
                List<ResolveInfo> reslist = new ArrayList<>();
                HashMap<String, CommLockInfo> hashMap = new HashMap<>();
                for (CommLockInfo info : dbList) {
                    hashMap.put(info.getPackageName(), info);
                }
                for (ResolveInfo info : appList) {
                    if (!hashMap.containsKey(info.activityInfo.packageName)) {
                        reslist.add(info);
                    }
                }
                try {
                    if (!reslist.isEmpty())
                        mLockInfoManager.instanceCommLockInfoTable(reslist);
                } catch (PackageManager.NameNotFoundException e) {
                    e.printStackTrace();
                }
            } else if (appList.size() < dbList.size()) {
                List<CommLockInfo> commlist = new ArrayList<>();
                HashMap<String, ResolveInfo> hashMap = new HashMap<>();
                for (ResolveInfo info : appList) {
                    hashMap.put(info.activityInfo.packageName, info);
                }
                for (CommLockInfo info : dbList) {
                    if (!hashMap.containsKey(info.getPackageName())) {
                        commlist.add(info);
                    }
                }

                if (!commlist.isEmpty())
                    mLockInfoManager.deleteCommLockInfoTable(commlist);
            }

        } else {
            SpUtil.getInstance().putBoolean(AppConstants.LOCK_IS_INIT_DB, true);
            try {
                mLockInfoManager.instanceCommLockInfoTable(resolveInfos);
            } catch (PackageManager.NameNotFoundException e) {
                e.printStackTrace();
            }
        }

        return ListenableWorker.Result.success();
    }

    public void initFavoriteApps() {
        List<String> packageList = new ArrayList<>();
        List<FaviterInfo> faviterInfos = new ArrayList<>();

        //android
        packageList.add("com.android.gallery3d");
        packageList.add("com.android.mms");
        packageList.add("com.android.contacts");
        packageList.add("com.android.email");
        packageList.add("com.android.vending");
        //TODO:
        // packageList.add("com.android.settings");
        packageList.add("com.android.dialer");
        packageList.add("com.android.camera");
        //......

        //google apps
        packageList.add("com.google.android.apps.photos");
        packageList.add("com.google.android.gm");
        packageList.add("com.google.android.youtube");
        packageList.add("com.google.android.apps.tachyon");//duo

        //social app
        packageList.add("org.thoughtcrime.securesms");//signal
        packageList.add("org.telegram.messenger");
        packageList.add("com.whatsapp");
        packageList.add("com.twitter.android");
        packageList.add("com.facebook.katana");
        packageList.add("com.facebook.orca");

        //etc
        packageList.add("org.fdroid.fdroid");
        packageList.add("org.mozilla.firefox");
        packageList.add("org.schabi.newpipe");
        packageList.add("eu.faircode.email");//fair mail
        packageList.add("com.simplemobile.gallery.pro");// simple gallery

        packageList.add("com.mediatek.filemanager");
        packageList.add("com.sec.android.gallery3d");
        packageList.add("com.sec.android.app.myfiles");

        for (String packageName : packageList) {
            FaviterInfo info = new FaviterInfo();
            info.setPackageName(packageName);
            faviterInfos.add(info);
        }

        Operator.deleteAll(FaviterInfo.class);
        Operator.saveAll(faviterInfos);
    }
}

