package com.clean.securitymaster.databean;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import com.clean.securitymaster.utils.AppLog;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ManagerConnect {

    private List<ApplicationInfo> mDatas = new ArrayList<>();

    public void getListManager(final Context context,
                               final OnManagerConnectListener listener) {
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                PackageManager pm = context.getPackageManager();
                Intent intent = new Intent(Intent.ACTION_MAIN, null);
                intent.addCategory(Intent.CATEGORY_LAUNCHER);
                List<ResolveInfo> resolveInfos = context.getPackageManager().queryIntentActivities(intent, 0);

                Set<String> seenPackages = new HashSet<>();

                for (ResolveInfo info : resolveInfos) {
                    String pkgName = info.activityInfo.packageName;

                    // 避免重复添加
                    if (seenPackages.contains(pkgName))
                    {
                        continue;
                    }
                    seenPackages.add(pkgName);

                    try {
                        ApplicationInfo appInfo = pm.getApplicationInfo(pkgName, 0);
                        mDatas.add(appInfo);
                    } catch (PackageManager.NameNotFoundException e) {
                        // 忽略找不到的包
                    }
                }

//                List<ApplicationInfo> mDatas = checkForLaunchIntent(context, context.getPackageManager().
//                        getInstalledApplications(PackageManager.GET_META_DATA));
                if (listener != null) {
                    listener.OnResultManager(mDatas);
                }
            }
        });
        thread.setPriority(Thread.MIN_PRIORITY);
        thread.start();
    }

    private List<ApplicationInfo> checkForLaunchIntent(Context context, List<ApplicationInfo> list) {
        ArrayList<ApplicationInfo> applist = new ArrayList<>();
        for (ApplicationInfo info : list) {
            try {
                if (null != context.getPackageManager().getLaunchIntentForPackage(info.packageName)) {
                    applist.add(info);
                }
            } catch (Exception e) {
                AppLog.e("Failed to resolve launch intent for package", e);
            }
        }

        return applist;
    }

    public interface OnManagerConnectListener {
        void OnResultManager(List<ApplicationInfo> result);
    }
}

