package com.clean.securitymaster.domain.usecase;

import android.content.Context;

import com.clean.securitymaster.bean.TaskInfo;
import com.clean.securitymaster.data.apps.AppListDataSource;

import java.util.List;

public class GetLaunchableUserAppsUseCase {

    private final AppListDataSource appListDataSource;

    public GetLaunchableUserAppsUseCase(AppListDataSource appListDataSource) {
        this.appListDataSource = appListDataSource;
    }

    public List<TaskInfo> execute(Context context) {
        return appListDataSource.getLaunchableUserApps(context);
    }
}
