package com.clean.securitymaster.databean;

import android.content.Context;
import android.os.AsyncTask;

import com.clean.securitymaster.bean.TaskInfo;
import com.clean.securitymaster.data.apps.AppListDataSource;
import com.clean.securitymaster.data.apps.PackageManagerAppListDataSource;
import com.clean.securitymaster.domain.usecase.GetLaunchableUserAppsUseCase;

import java.util.List;

public class TaskGetListApp extends AsyncTask<Void, Void, List<TaskInfo>> {

    private Context mContext;
    private OnResult mOnResult;
    private GetLaunchableUserAppsUseCase getLaunchableUserAppsUseCase;

    public interface OnResult {
        void getListAp(List<TaskInfo> lstApp);
    }

    public TaskGetListApp(Context mContext, OnResult mOnResult) {
        this.mContext = mContext;
        this.mOnResult = mOnResult;
        this.getLaunchableUserAppsUseCase = new GetLaunchableUserAppsUseCase(new PackageManagerAppListDataSource());
    }

    public TaskGetListApp(Context mContext, OnResult mOnResult, AppListDataSource appListDataSource) {
        this.mContext = mContext;
        this.mOnResult = mOnResult;
        AppListDataSource dataSource = appListDataSource == null ? new PackageManagerAppListDataSource() : appListDataSource;
        this.getLaunchableUserAppsUseCase = new GetLaunchableUserAppsUseCase(dataSource);
    }

    @Override
    protected List<TaskInfo> doInBackground(Void... voids) {
        return getLaunchableUserAppsUseCase.execute(mContext);
    }

    @Override
    protected void onPostExecute(List<TaskInfo> resolveInfos) {
        super.onPostExecute(resolveInfos);
        if (mOnResult != null)
            mOnResult.getListAp(resolveInfos);
    }
}
