package com.clean.securitymaster.screen.junkfile;

import android.app.usage.StorageStats;
import android.app.usage.StorageStatsManager;
import android.bluetooth.le.ScanCallback;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.IPackageStatsObserver;
import android.content.pm.PackageManager;
import android.content.pm.PackageStats;
import android.content.pm.ResolveInfo;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Environment;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.clean.securitymaster.R;
import com.clean.securitymaster.model.ChildItem;
import com.clean.securitymaster.model.GroupItem;
import com.clean.securitymaster.utils.Config;
import com.clean.securitymaster.utils.PreferenceUtils;
import com.clean.securitymaster.utils.Toolbox;
import com.daimajia.androidanimations.library.Techniques;
import com.daimajia.androidanimations.library.YoYo;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MyCleanTask {
    BgScanCallback mBgScanCallback;
    public MyCleanTask(Context context, BgScanCallback bgScanCallback){
        this.mContext = context;
        this.mBgScanCallback = bgScanCallback;
    }
    public interface  BgScanCallback{
        void onScanFinish(long size);
    }

    private long mTotalJunk;
    private ArrayList<File> mFileListLarge = new ArrayList<>();
    Context mContext;
    private ArrayList<GroupItem> mGroupItems = new ArrayList<>();

    public void getFilesFromDirApkOld() {
        new ScanApkFiles(result -> {
            if (result != null && result.size() > 0) {
                GroupItem groupItem = new GroupItem();
                groupItem.setTitle(mContext.getString(R.string.obsolete_apk));
                groupItem.setIsCheck(true);
                groupItem.setType(GroupItem.TYPE_FILE);
                List<ChildItem> childItems = new ArrayList<>();
                long size = 0;
                for (File currentFile : result) {
                    if (currentFile.getName().endsWith(".apk")) {
                        ChildItem childItem = new ChildItem(currentFile.getName(),
                                currentFile.getName(), ContextCompat.getDrawable(mContext,
                                R.drawable.ic_android_white_24dp),
                                currentFile.length(), ChildItem.TYPE_APKS,
                                currentFile.getPath(), true);
                        childItems.add(childItem);
                        size += currentFile.length();
                    }
                }
                groupItem.setTotal(size);
                groupItem.setItems(childItems);
                mGroupItems.add(groupItem);
            }
//            mRotateloadingApks.stop();
            getCacheFile();
        }).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }

    private void getCacheFile() {
        new TaskScan((totalSize, result) -> {
            if (result.size() != 0) {
                GroupItem groupItem = new GroupItem();
                groupItem.setTitle(mContext.getString(R.string.system_cache));
                groupItem.setTotal(totalSize);
                groupItem.setIsCheck(true);
                groupItem.setType(GroupItem.TYPE_CACHE);
                groupItem.setItems(result);
                mGroupItems.add(groupItem);
            }
            getFilesFromDirFileDownload();
        }).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }

    public void getFilesFromDirFileDownload() {
        new ScanDownLoadFiles(result -> {

            if (result != null && result.length > 0) {
                GroupItem groupItem = new GroupItem();
                groupItem.setTitle(mContext.getString(R.string.downloader_files));
                groupItem.setIsCheck(false);
                groupItem.setType(GroupItem.TYPE_FILE);
                List<ChildItem> childItems = new ArrayList<>();
                long size = 0;
                for (File currentFile : result) {
                    size += currentFile.length();
                    ChildItem childItem = new ChildItem(currentFile.getName(),
                            currentFile.getName(), ContextCompat.getDrawable(mContext,
                            R.drawable.ic_android_white_24dp),
                            currentFile.length(), ChildItem.TYPE_DOWNLOAD_FILE,
                            currentFile.getPath(), false);
                    childItems.add(childItem);
                }
                groupItem.setTotal(size);
                groupItem.setItems(childItems);
                mGroupItems.add(groupItem);
            }
//            mRotateloadingDownloadFiles.stop();
            getLargeFile();
        }).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }

    private void getLargeFile() {
        new ScanLargeFiles(result -> {
            if (result.size() != 0) {
                GroupItem groupItem = new GroupItem();
                groupItem.setTitle(mContext.getString(R.string.large_files));
                groupItem.setIsCheck(false);
                groupItem.setType(GroupItem.TYPE_FILE);
                List<ChildItem> childItems = new ArrayList<>();
                long size = 0;
                for (File currentFile : result) {
                    ChildItem childItem = new ChildItem(currentFile.getName(),
                            currentFile.getName(), ContextCompat.getDrawable(mContext,
                            R.drawable.ic_android_white_24dp),
                            currentFile.length(), ChildItem.TYPE_LARGE_FILES,
                            currentFile.getPath(), false);
                    childItems.add(childItem);
                    size += currentFile.length();
                }
                groupItem.setItems(childItems);
                groupItem.setTotal(size);
                mGroupItems.add(groupItem);
            }
            updateAdapter();
        }).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }

    private void updateAdapter() {
        for (GroupItem mGroupItem : mGroupItems) {
            for (ChildItem mChildItem : mGroupItem.getItems()) {
                if (mChildItem.isCheck())
                    mTotalJunk += mChildItem.getCacheSize();
            }
        }
        if(mBgScanCallback != null){
            mBgScanCallback.onScanFinish(mTotalJunk);
        }
    }

    public interface OnScanLargeFilesListener {
        void onScanCompleted(List<File> result);
    }

    private class ScanApkFiles extends AsyncTask<Void, String, List<File>> {

        private JunkFileActivity.OnScanApkFilesListener mOnScanLargeFilesListener;

        public ScanApkFiles(JunkFileActivity.OnScanApkFilesListener onActionListener) {
            mOnScanLargeFilesListener = onActionListener;
        }

        @Override
        protected void onProgressUpdate(String... values) {
            super.onProgressUpdate(values);
//            if (!TextUtils.isEmpty((values[0])))
//                tvPkgName.setText(values[0]);
        }

        @Override
        protected List<File> doInBackground(Void... params) {
            List<File> filesResult = new ArrayList<>();
            File downloadDir = new File(Environment.getExternalStorageDirectory().getAbsolutePath());
            File[] files = downloadDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    publishProgress(file.getName());
                    if (file.getName().endsWith(".apk")) {
                        filesResult.add(file);
                    }
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
            return filesResult;
        }

        @Override
        protected void onPostExecute(List<File> result) {
            if (mOnScanLargeFilesListener != null) {
                mOnScanLargeFilesListener.onScanCompleted(result);
            }
        }
    }

    public interface OnScanApkFilesListener {
        void onScanCompleted(List<File> result);
    }

    private class ScanDownLoadFiles extends AsyncTask<Void, String, File[]> {

        private JunkFileActivity.OnScanDownloadFilesListener mOnScanLargeFilesListener;

        public ScanDownLoadFiles(JunkFileActivity.OnScanDownloadFilesListener onActionListener) {
            mOnScanLargeFilesListener = onActionListener;
        }

        @Override
        protected void onProgressUpdate(String... values) {
            super.onProgressUpdate(values);
//            if (!TextUtils.isEmpty(values[0]))
//                tvPkgName.setText(values[0]);
        }

        @Override
        protected File[] doInBackground(Void... params) {
            File downloadDir = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS).getAbsolutePath());
            File[] lst = downloadDir.listFiles();
            if(lst!=null && lst.length!=0){
                for (File mFile : lst) {
                    publishProgress(mFile.getPath());
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
            return lst;
        }

        @Override
        protected void onPostExecute(File[] result) {
            if (mOnScanLargeFilesListener != null) {
                mOnScanLargeFilesListener.onScanCompleted(result);
            }
        }
    }

    public interface OnScanDownloadFilesListener {
        void onScanCompleted(File[] result);
    }

    private class TaskScan extends AsyncTask<Void, String, List<ChildItem>> {

        private JunkFileActivity.OnActionListener mOnActionListener;
        private long mTotalSize;

        public TaskScan(JunkFileActivity.OnActionListener onActionListener) {
            mOnActionListener = onActionListener;
        }

        @Override
        protected void onProgressUpdate(String... values) {
            super.onProgressUpdate(values);
//            if (!TextUtils.isEmpty(values[0]))
//                tvPkgName.setText(values[0]);
        }

        @Override
        protected List<ChildItem> doInBackground(Void... params) {
//            List<ApplicationInfo> packages = getPackageManager().getInstalledApplications(PackageManager.GET_META_DATA);
            Method mGetPackageSizeInfoMethod = null;
            try {
                mGetPackageSizeInfoMethod = mContext.getPackageManager().getClass().getMethod(
                        "getPackageSizeInfo", String.class, IPackageStatsObserver.class);
            } catch (NoSuchMethodException e) {
                e.printStackTrace();
            }
            Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
            mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> pkgAppsList = mContext.getPackageManager().queryIntentActivities(mainIntent, 0);
            List<ChildItem> apps = new ArrayList<>();
            for (ResolveInfo pkg : pkgAppsList) {
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.O) {
                    StorageStatsManager storageStatsManager = (StorageStatsManager) mContext.getSystemService(Context.STORAGE_STATS_SERVICE);
                    try {
                        ApplicationInfo mApplicationInfo = mContext.getPackageManager().getApplicationInfo(pkg.activityInfo.packageName, 0);
                        StorageStats storageStats = storageStatsManager.queryStatsForUid(mApplicationInfo.storageUuid, mApplicationInfo.uid);
                        long cacheSize = storageStats.getCacheBytes();
                        addPackage(apps, cacheSize, pkg.activityInfo.packageName);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    try {
                        mGetPackageSizeInfoMethod.invoke(mContext.getPackageManager(), pkg.activityInfo.packageName,
                                new IPackageStatsObserver.Stub() {
                                    @Override
                                    public void onGetStatsCompleted(PackageStats pStats,
                                                                    boolean succeeded) {
                                        long cacheSize = pStats.cacheSize;
                                        addPackage(apps, cacheSize, pkg.activityInfo.packageName);
                                    }
                                }
                        );
                    } catch (IllegalAccessException | InvocationTargetException e) {
                        e.printStackTrace();
                    }
                }
                publishProgress(pkg.activityInfo.packageName);
            }

            return apps;
        }

        @Override
        protected void onPostExecute(List<ChildItem> result) {
            Collections.sort(result, (o1, o2) -> Long.compare(o2.getCacheSize(), o1.getCacheSize()));
            if (mOnActionListener != null) {
                mOnActionListener.onScanCompleted(mTotalSize, result);
            }
        }

        private void addPackage(List<ChildItem> apps, long cacheSize, String pgkName) {
            try {
                PackageManager packageManager = mContext.getPackageManager();
                ApplicationInfo info = packageManager.getApplicationInfo(pgkName, PackageManager.GET_META_DATA);
                if (cacheSize > 1024 * 100 && PreferenceUtils.isCleanCache(pgkName)) {
                    mTotalSize += cacheSize;
                    apps.add(new ChildItem(pgkName,
                            packageManager.getApplicationLabel(info).toString(),
                            info.loadIcon(packageManager),
                            cacheSize, ChildItem.TYPE_CACHE, null, true));
                }
            } catch (PackageManager.NameNotFoundException e) {
                e.printStackTrace();
            }
        }
    }

    public interface OnActionListener {
        void onScanCompleted(long totalSize, List<ChildItem> result);
    }

    private class ScanLargeFiles extends AsyncTask<Void, String, List<File>> {

        private JunkFileActivity.OnScanLargeFilesListener mOnScanLargeFilesListener;

        public ScanLargeFiles(JunkFileActivity.OnScanLargeFilesListener onActionListener) {
            mOnScanLargeFilesListener = onActionListener;
        }

        @Override
        protected void onProgressUpdate(String... values) {
            super.onProgressUpdate(values);
//            if (!TextUtils.isEmpty(values[0]))
//                tvPkgName.setText(values[0]);
        }

        @Override
        protected List<File> doInBackground(Void... params) {
            File root = new File(Environment.getExternalStorageDirectory()
                    .getAbsolutePath());
            return getfile(root, true);
        }

        @Override
        protected void onPostExecute(List<File> result) {
            if (mOnScanLargeFilesListener != null) {
                mOnScanLargeFilesListener.onScanCompleted(result);
            }
        }

        public ArrayList<File> getfile(File dir, boolean isSleep) {
            File[] listFile = dir.listFiles();
            if (listFile != null && listFile.length > 0) {
                for (File aListFile : listFile) {
                    publishProgress(aListFile.getPath());
                    if (aListFile.isDirectory() && !aListFile.getName().equals(Environment.DIRECTORY_DOWNLOADS)) {
                        getfile(aListFile, false);
                    } else {
                        long fileSizeInBytes = aListFile.length();
                        long fileSizeInKB = fileSizeInBytes / 1024;
                        long fileSizeInMB = fileSizeInKB / 1024;
                        if (fileSizeInMB >= 10 && !aListFile.getName().endsWith(".apk")) {
                            mTotalJunk += aListFile.length();
                            mFileListLarge.add(aListFile);
                        }
                    }
                    if (isSleep)
                        try {
                            Thread.sleep(100);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                }
            }
            return mFileListLarge;
        }
    }
}
