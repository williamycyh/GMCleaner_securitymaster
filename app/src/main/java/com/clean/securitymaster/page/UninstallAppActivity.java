package com.clean.securitymaster.page;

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
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.clean.securitymaster.myadapter.CustomFragmentPagerAdapter;
import com.clean.securitymaster.databean.ManagerConnect;
import com.clean.securitymaster.bean.AppInfoWithSize;
import com.clean.securitymaster.ads.InterstitialAdPool;
import com.clean.securitymaster.ads.InterstitialHelper;
import com.clean.securitymaster.page.main.MainActivity;
import com.clean.securitymaster.utils.AppLog;
import com.clean.securitymaster.utils.Toolbox;
import com.clean.securitymaster.R;
import com.google.android.material.tabs.TabLayout;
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

public class UninstallAppActivity extends BaseActivity {

    private static final int UNINSTALL_REQUEST_CODE = 1;

    @BindView(R.id.tab_layout)
    TabLayout mTabLayout;
    @BindView(R.id.view_pager)
    ViewPager mViewPager;
    @BindView(R.id.im_back_toolbar)
    ImageView imBackToolbar;
    @BindView(R.id.tv_toolbar)
    TextView tvToolbar;
    @BindView(R.id.google_progress)
    GoogleProgressBar mGoogleProgressBar;

    private Handler mHandlerLocal = new Handler(Looper.getMainLooper());
    private UserAppFragment mUserAppFragment;
    private SystemAppFragment mSystemAppFragment;
    private CustomFragmentPagerAdapter mPagerAdapter;
    private int mUninstallPosition;
    private String mUninstallPackageName;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.acitivity_appmanager);
        try {
            mGetPackageSizeInfoMethod = getPackageManager().getClass().getMethod(
                    "getPackageSizeInfo", String.class, IPackageStatsObserver.class);

        } catch (NoSuchMethodException e) {
            AppLog.e("Failed to reflect getPackageSizeInfo method", e);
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
        tvToolbar.setText(getString(R.string.uninstall_app));
        
        Drawable drawable = new ChromeFloatingCirclesDrawable.Builder(this)
                .colors(Toolbox.getProgressDrawableColors(this))
                .build();
        Rect bounds = mGoogleProgressBar.getIndeterminateDrawable().getBounds();
        mGoogleProgressBar.setIndeterminateDrawable(drawable);
        mGoogleProgressBar.getIndeterminateDrawable().setBounds(bounds);
        
        // 初始化 Fragment
        mUserAppFragment = UserAppFragment.newInstance();
        mSystemAppFragment = SystemAppFragment.newInstance();
        
        // 设置监听器
        mUserAppFragment.setOnAppActionListener(new UserAppFragment.OnAppActionListener() {
            @Override
            public void onUninstallApp(int position) {
                ApplicationInfo app = mUserAppFragment.mAppList.get(position).getAppInfo();
                mUninstallPosition = position;
                mUninstallPackageName = app.packageName;
                Intent intent = new Intent(Intent.ACTION_UNINSTALL_PACKAGE);
                intent.setData(Uri.parse("package:" + app.packageName));
                intent.putExtra(Intent.EXTRA_RETURN_RESULT, true);
                startActivityForResult(intent, UNINSTALL_REQUEST_CODE);
            }

            @Override
            public void onClickItem(int position) {
                ApplicationInfo app = mUserAppFragment.mAppList.get(position).getAppInfo();
                if (app.packageName != null) {
                    Intent intent = new Intent();
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    intent.setAction(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    intent.setData(Uri.parse("package:" + app.packageName));
                    startActivity(intent);
                }
            }
        });
        
        mSystemAppFragment.setOnAppActionListener(position -> {
            ApplicationInfo app = mSystemAppFragment.mAppList.get(position).getAppInfo();
            if (app.packageName != null) {
                Intent intent = new Intent();
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.setAction(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                intent.setData(Uri.parse("package:" + app.packageName));
                startActivity(intent);
            }
        });
        
        // 设置 ViewPager
        mPagerAdapter = new CustomFragmentPagerAdapter(getSupportFragmentManager());
        mPagerAdapter.addFragment(mUserAppFragment, getString(R.string.user_app));
        mPagerAdapter.addFragment(mSystemAppFragment, getString(R.string.system_app));
        mViewPager.setAdapter(mPagerAdapter);
        mTabLayout.setupWithViewPager(mViewPager);
    }

    private void initData() {
        // 数据加载在 loadData() 中完成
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
                    long size = getAppSize(UninstallAppActivity.this, app);
                    AppInfoWithSize appInfoWithSize = new AppInfoWithSize(app, formatSize(size));
                    appInfoWithSizeList.add(appInfoWithSize);
                }

                // 按应用大小降序排序
                Collections.sort(appInfoWithSizeList, (a, b) -> Long.compare(parseSize(b.getSize()), parseSize(a.getSize())));

                // 切回主线程更新 UI
                mHandlerLocal.post(() -> {
                    if (!appInfoWithSizeList.isEmpty()) {
                        // 分离用户应用和系统应用
                        List<AppInfoWithSize> userApps = new ArrayList<>();
                        List<AppInfoWithSize> systemApps = new ArrayList<>();
                        
                        for (AppInfoWithSize appInfoWithSize : appInfoWithSizeList) {
                            if (!appInfoWithSize.getAppInfo().packageName.equals(getPackageName()) &&
                                    Toolbox.isUserApp(appInfoWithSize.getAppInfo())) {
                                userApps.add(appInfoWithSize);
                            } else if (!Toolbox.isUserApp(appInfoWithSize.getAppInfo())) {
                                systemApps.add(appInfoWithSize);
                            }
                        }

                        // 更新 Fragment 数据
                        if (mUserAppFragment != null) {
                            mUserAppFragment.setAppList(userApps);
                        }
                        if (mSystemAppFragment != null) {
                            mSystemAppFragment.setAppList(systemApps);
                        }
                        
                        // 更新 Tab 标题，显示应用数量
                        if (mTabLayout != null && mTabLayout.getTabCount() >= 2) {
                            mTabLayout.getTabAt(0).setText(getString(R.string.user_app) + " (" + userApps.size() + ")");
                            mTabLayout.getTabAt(1).setText(getString(R.string.system_app) + " (" + systemApps.size() + ")");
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
        if (mHandlerLocal != null) {
            mHandlerLocal.removeCallbacksAndMessages(null);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == UNINSTALL_REQUEST_CODE) {
            if (resultCode == RESULT_OK) {
                // 从用户应用列表中移除
                if (mUserAppFragment != null && mUninstallPosition >= 0) {
                    mUserAppFragment.notifyItemRemoved(mUninstallPosition);
                    // 更新 Tab 标题
                    if (mTabLayout != null && mTabLayout.getTabCount() >= 1) {
                        int userAppCount = mUserAppFragment.mAppList.size();
                        mTabLayout.getTabAt(0).setText(getString(R.string.user_app) + " (" + userAppCount + ")");
                    }
                }

                InterstitialAdPool.showBackFullscreen(new InterstitialHelper.AdCallback() {
                    @Override
                    public void onFinish(boolean shown) {
                    }
                }, UninstallAppActivity.this);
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
                    AppLog.e("Failed to query app storage stats", e);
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
                    AppLog.e("Failed to invoke package size info", e);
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
