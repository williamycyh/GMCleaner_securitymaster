package com.clean.securitymaster.data.apps;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.text.TextUtils;

import com.clean.securitymaster.bean.TaskInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PackageManagerAppListDataSource implements AppListDataSource {

    @Override
    public List<TaskInfo> getLaunchableUserApps(Context context) {
        Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> pkgAppsList = context.getPackageManager().queryIntentActivities(mainIntent, 0);
        List<TaskInfo> appList = new ArrayList<>();

        if (pkgAppsList == null) {
            return appList;
        }

        for (ResolveInfo resolveInfo : pkgAppsList) {
            if (resolveInfo == null || resolveInfo.activityInfo == null) {
                continue;
            }
            try {
                ApplicationInfo appInfo = context.getPackageManager().getApplicationInfo(resolveInfo.activityInfo.packageName, 0);
                if ((appInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0) {
                    appList.add(new TaskInfo(context, appInfo));
                }
            } catch (PackageManager.NameNotFoundException ignored) {
            }
        }

        Collections.sort(appList, (o1, o2) -> {
            String t1 = o1 == null ? "" : o1.getTitle();
            String t2 = o2 == null ? "" : o2.getTitle();
            if (TextUtils.isEmpty(t1)) t1 = "";
            if (TextUtils.isEmpty(t2)) t2 = "";
            return t1.compareToIgnoreCase(t2);
        });
        return appList;
    }
}
