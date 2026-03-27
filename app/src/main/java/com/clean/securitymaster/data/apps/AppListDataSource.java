package com.clean.securitymaster.data.apps;

import android.content.Context;

import com.clean.securitymaster.bean.TaskInfo;

import java.util.List;

public interface AppListDataSource {
    List<TaskInfo> getLaunchableUserApps(Context context);
}
