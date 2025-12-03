package com.clean.securitymaster.screen.appManager;

import android.app.usage.StorageStats;
import android.app.usage.StorageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.IPackageStatsObserver;
import android.content.pm.PackageStats;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.clean.securitymaster.adapter.AppManagerAdapter;
import com.clean.securitymaster.data.ManagerConnect;
import com.clean.securitymaster.model.AppInfoWithSize;
import com.clean.securitymaster.model.GroupItemAppManager;
import com.clean.securitymaster.rereads.InterstitialAdPool;
import com.clean.securitymaster.rereads.InterstitialHelper;
import com.clean.securitymaster.screen.BaseActivity;
import com.clean.securitymaster.screen.main.MainActivity;
import com.clean.securitymaster.utils.Toolbox;
import com.clean.securitymaster.ui.widget.AnimatedExpandableListView;
import com.clean.securitymaster.R;
import com.jpardogo.android.googleprogressbar.library.ChromeFloatingCirclesDrawable;
import com.jpardogo.android.googleprogressbar.library.GoogleProgressBar;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class AppManagerActivity extends BaseActivity {

    private static final int UNINSTALL_REQUEST_CODE = 1;

    @BindView(R.id.recyclerView)
    AnimatedExpandableListView mRecyclerView;
    @BindView(R.id.im_back_toolbar)
    ImageView imBackToolbar;
    @BindView(R.id.tv_toolbar)
    TextView tvToolbar;
    @BindView(R.id.google_progress)
    GoogleProgressBar mGoogleProgressBar;

    private Handler mHandlerLocal = new Handler(Looper.getMainLooper());
    private List<GroupItemAppManager> mGroupItems = new ArrayList<>();
    private int mGroupPosition;
    private int mChildPosition;
    Runnable runnableLocal;
    private AppManagerAdapter mAdapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.acitivity_work_app_manager);
        try {
            mGetPackageSizeInfoMethod = getPackageManager().getClass().getMethod(
                    "getPackageSizeInfo", String.class, IPackageStatsObserver.class);

        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
        ButterKnife.bind(this);
        initView();
        initData();
        loadData();
    }

    @Override
    public void onBackPressed() {
        MainActivity.setCanMainFullShow(true);
        super.onBackPressed();
    }

    private void initView() {
        imBackToolbar.setVisibility(View.VISIBLE);
        tvToolbar.setText(getString(R.string.app_uninstall));
        /**/
        Drawable drawable = new ChromeFloatingCirclesDrawable.Builder(this)
                .colors(Toolbox.getProgressDrawableColors(this))
                .build();
        Rect bounds = mGoogleProgressBar.getIndeterminateDrawable().getBounds();
        mGoogleProgressBar.setIndeterminateDrawable(drawable);
        mGoogleProgressBar.getIndeterminateDrawable().setBounds(bounds);
    }

    private void initData() {
        mAdapter = new AppManagerAdapter(this, mGroupItems, new AppManagerAdapter.OnClickItemListener() {
            @Override
            public void onUninstallApp(int groupPosition, int childPosition) {
                mGroupPosition = groupPosition;
                mChildPosition = childPosition;
                ApplicationInfo app = mGroupItems.get(groupPosition).getItems().get(childPosition).getAppInfo();
                Intent intent = new Intent(Intent.ACTION_UNINSTALL_PACKAGE);
                intent.setData(Uri.parse("package:" + app.packageName));
                intent.putExtra(Intent.EXTRA_RETURN_RESULT, true);
                startActivityForResult(intent, UNINSTALL_REQUEST_CODE);
            }

            @Override
            public void onClickItem(int groupPosition, int childPosition) {
                if (mGroupItems.get(groupPosition).getItems().get(childPosition).getAppInfo().packageName != null) {
                    Intent intent = new Intent();
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    intent.setAction(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    intent.setData(Uri.parse("package:"
                            + mGroupItems.get(groupPosition).getItems().get(childPosition).getAppInfo().packageName));

                    startActivity(intent);
                }
            }
        });
        mRecyclerView.setAdapter(mAdapter);
    }

    private void loadData() {
        mGoogleProgressBar.setVisibility(View.VISIBLE);
        ManagerConnect managerConnect = new ManagerConnect();
        managerConnect.getListManager(this, result -> {
            new Thread(() -> {
                // 封装应用信息及大小
                List<AppInfoWithSize> appInfoWithSizeList = new ArrayList<>();
                for (ApplicationInfo app : result) {
//                    long apkSize = new File(app.publicSourceDir).length(); // 获取 APK 文件大小
                    long size = getAppSize(AppManagerActivity.this, app);
                    AppInfoWithSize appInfoWithSize = new AppInfoWithSize(app, formatSize(size));
                    appInfoWithSizeList.add(appInfoWithSize);
                }

                // 按应用大小降序排序
                Collections.sort(appInfoWithSizeList, (a, b) -> Long.compare(parseSize(b.getSize()), parseSize(a.getSize())));

                // 切回主线程更新 UI
                mHandlerLocal.post(() -> {
                    if (!appInfoWithSizeList.isEmpty()) {
                        mGroupItems.clear();

                        // 用户应用
                        GroupItemAppManager groupItemAppManagerUser = new GroupItemAppManager();
                        groupItemAppManagerUser.setTitle(getString(R.string.user_app));
                        groupItemAppManagerUser.setType(GroupItemAppManager.TYPE_USER_APPS);
                        List<AppInfoWithSize> userApps = new ArrayList<>();
                        for (AppInfoWithSize appInfoWithSize : appInfoWithSizeList) {
                            if (!appInfoWithSize.getAppInfo().packageName.equals(getPackageName()) &&
                                    Toolbox.isUserApp(appInfoWithSize.getAppInfo())) {
                                userApps.add(appInfoWithSize);
                            }
                        }
                        groupItemAppManagerUser.setItems(userApps);
                        groupItemAppManagerUser.setTotal(userApps.size());
                        mGroupItems.add(groupItemAppManagerUser);

                        // 系统应用
                        GroupItemAppManager groupItemAppManagerSystem = new GroupItemAppManager();
                        groupItemAppManagerSystem.setTitle(getString(R.string.system_app));
                        groupItemAppManagerSystem.setType(GroupItemAppManager.TYPE_SYSTEM_APPS);
                        List<AppInfoWithSize> systemApps = new ArrayList<>();
                        for (AppInfoWithSize appInfoWithSize : appInfoWithSizeList) {
                            if (!Toolbox.isUserApp(appInfoWithSize.getAppInfo())) {
                                systemApps.add(appInfoWithSize);
                            }
                        }
                        groupItemAppManagerSystem.setItems(systemApps);
                        groupItemAppManagerSystem.setTotal(systemApps.size());
                        mGroupItems.add(groupItemAppManagerSystem);

                        // 更新 UI
                        mAdapter.notifyDataSetChanged();
                        if (mRecyclerView.isGroupExpanded(0)) {
                            mRecyclerView.collapseGroupWithAnimation(0);
                        } else {
                            mRecyclerView.expandGroupWithAnimation(0);
                        }
                    }
                    mGoogleProgressBar.setVisibility(View.GONE);
                });
            }).start();
        });
    }

    // 格式化大小（带单位）
    private String formatSize(long size) {
        DecimalFormat df = new DecimalFormat("0.0");
        if (size >= 1024 * 1024 * 1024) {
            return df.format(size / (1024.0 * 1024.0 * 1024.0)) + " GB";
        } else if (size >= 1024 * 1024) {
            return df.format(size / (1024.0 * 1024.0)) + " MB";
        } else if (size >= 1024) {
            return df.format(size / 1024.0) + " KB";
        } else {
            return size + " B";
        }
    }

    // 解析格式化的大小为字节数
    private long parseSize(String sizeStr) {
        try {
            String[] parts = sizeStr.split(" ");
            double value = Double.parseDouble(parts[0]);
            switch (parts[1]) {
                case "GB": return (long) (value * 1024 * 1024 * 1024);
                case "MB": return (long) (value * 1024 * 1024);
                case "KB": return (long) (value * 1024);
                default: return (long) value;
            }
        } catch (Exception e) {
            return 0;
        }
    }



    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mHandlerLocal != null)
            mHandlerLocal.removeCallbacks(runnableLocal);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == UNINSTALL_REQUEST_CODE) {
            if (resultCode == RESULT_OK) {
                mGroupItems.get(mGroupPosition).getItems().remove(mChildPosition);
                mAdapter.notifyDataSetChanged();

                InterstitialAdPool.showBackFullscreen(new InterstitialHelper.AdCallback() {
                    @Override
                    public void onFinish(boolean shown) {
                    }
                }, AppManagerActivity.this);
            }
        }
    }

    long sizeByPackage = 0;
    private long getAppSize(Context context, ApplicationInfo item){
        try {
            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.O) {
                StorageStatsManager storageStatsManager = (StorageStatsManager) context.getSystemService(Context.STORAGE_STATS_SERVICE);
                try {
                    ApplicationInfo mApplicationInfo = context.getPackageManager().getApplicationInfo(item.packageName, 0);
                    StorageStats storageStats = storageStatsManager.queryStatsForUid(mApplicationInfo.storageUuid, mApplicationInfo.uid);
                    long size = storageStats.getCacheBytes() + storageStats.getAppBytes() + storageStats.getDataBytes();
//                    addPackage(apps, cacheSize, pkg.activityInfo.packageName);

                    return size;
                } catch (Exception e) {
                    e.printStackTrace();
                    File file = new File(item.publicSourceDir);
                    return file.length();
                }
            } else {
                try {
                    mGetPackageSizeInfoMethod.invoke(context.getPackageManager(), item.packageName,
                            new IPackageStatsObserver.Stub() {
                                @Override
                                public void onGetStatsCompleted(PackageStats pStats,
                                                                boolean succeeded) {
                                    sizeByPackage = pStats.cacheSize + pStats.dataSize + pStats.codeSize;
//                                    addPackage(apps, cacheSize, pkg.activityInfo.packageName);

//                                    tv.setText(Toolbox.formatSize(size));
                                }
                            }
                    );
                    return sizeByPackage;
                } catch (IllegalAccessException | InvocationTargetException e) {
                    e.printStackTrace();
                    File file = new File(item.publicSourceDir);
                    return file.length();
                }
            }
        } catch (Exception e) {
            File file = new File(item.publicSourceDir);
            return file.length();
        }
    }
    private Method mGetPackageSizeInfoMethod;
}
