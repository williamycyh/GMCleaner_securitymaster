package com.clean.securitymaster.databean;

import android.app.ActivityManager;
import android.content.Context;
import android.os.AsyncTask;

import com.clean.securitymaster.SecurityMasterApp;
import com.clean.securitymaster.utils.AppLog;
import com.clean.securitymaster.utils.Toolbox;

public class TotalRamTask extends AsyncTask<Void, Integer, Boolean> {

    private long totalRam;
    private long useRam;
    private DataCallBack mDataCallBack;

    public interface DataCallBack {
        void getDataRam(long useRam, long totalRam);
    }

    public TotalRamTask( DataCallBack mDataCallBack) {
        this.mDataCallBack = mDataCallBack;
    }

    @Override
    protected Boolean doInBackground(Void... params) {
        totalRam = Toolbox.getTotalRAM();
        long availableRam = getAvaiableRam(SecurityMasterApp.getInstance());
        useRam = totalRam - availableRam;
        int percentRam = (int) (((double) useRam / (double) totalRam) * 100);

        if (percentRam > 100) {
            percentRam = percentRam % 100;
        }

        for (int i = 0; i <= percentRam; i++) {
            publishProgress(i);
            try {
                Thread.sleep(2);
            } catch (InterruptedException e) {
                AppLog.e("TotalRamTask interrupted while publishing progress", e);
            }
        }
        return null;
    }

    @Override
    protected void onProgressUpdate(Integer... values) {
        super.onProgressUpdate(values);
    }

    @Override
    protected void onPostExecute(Boolean aBoolean) {
        super.onPostExecute(aBoolean);
        if (mDataCallBack != null)
            mDataCallBack.getDataRam(useRam, totalRam);
    }


    private long getAvaiableRam(Context context) {
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        ActivityManager activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (activityManager != null) {
            activityManager.getMemoryInfo(mi);
        }
        return mi.availMem;
    }
}
