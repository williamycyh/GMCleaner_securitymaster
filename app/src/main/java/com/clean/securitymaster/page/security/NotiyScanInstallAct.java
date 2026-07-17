package com.clean.securitymaster.page.security;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.airbnb.lottie.LottieAnimationView;
import com.clean.securitymaster.R;
import com.clean.securitymaster.ads.InterstitialAdPool;
import com.clean.securitymaster.ads.NativeCacheHelper;
import com.clean.securitymaster.bean.TaskInfo;
import com.clean.securitymaster.databean.TaskScanAntivirus;
import com.clean.securitymaster.page.BaseActivity;
import com.clean.securitymaster.page.ExitActivity;
import com.clean.securitymaster.page.main.MainActivity;
import com.clean.securitymaster.pro.PurchaseActivity;
import com.clean.securitymaster.utils.BillUtils;
import com.clean.securitymaster.service.NotificationUtil;
import com.clean.securitymaster.utils.Config;
import com.daimajia.androidanimations.library.Techniques;
import com.daimajia.androidanimations.library.YoYo;

import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class NotiyScanInstallAct extends BaseActivity {

    @BindView(R.id.av_scan)
    LottieAnimationView avScanView;
    @BindView(R.id.im_iconApp)
    ImageView imIconApp;
    @BindView(R.id.im_iconApp2)
    ImageView imIconApp2;
    @BindView(R.id.ll_content)
    View llContent;
    @BindView(R.id.ll_scan)
    View llScan;
    @BindView(R.id.tv_appname)
    TextView tvAppName;
    @BindView(R.id.tv_pkg_name)
    TextView tvPkgName;
    @BindView(R.id.tv_content)
    TextView tvContent;
    @BindView(R.id.tv_virus_name)
    TextView tvVirusName;
    @BindView(R.id.start_scan_all)
    TextView tvUseNow;

    @BindView(R.id.native_ad_layout)
    FrameLayout native_ad_layout;
    @BindView(R.id.main_native_framelayout)
    FrameLayout main_native_framelayout;

    @BindView(R.id.im_back_toolbar)
    ImageView imBackToolbar;
    @BindView(R.id.tv_toolbar)
    TextView tvToolbar;

    private String pkgName;
    private String virusName;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_service_install);
        ButterKnife.bind(this);
        NotificationUtil.getInstance().cancelNotificationClean(NotificationUtil.ID_NOTIFICATTION_INSTALL);
        initView();
        loadNative();
        try {
            initData();
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
//        InterstitialAdPool.loadScanFullscreen(this);
//        InterstitialAdPool.loadBackFullscreen(this);
    }

//    MyCommon myCommon = new MyCommon();
    private void loadNative(){
        // 先展示 Ad Loading 占位，避免广告突然出现导致误点
        View loading = findViewById(R.id.native_ad_loading);
        native_ad_layout.setVisibility(View.VISIBLE);
        if (loading != null) {
            loading.setVisibility(View.VISIBLE);
        }
        main_native_framelayout.setVisibility(View.GONE);
        NativeCacheHelper.bindNativeFunctionPage(this, main_native_framelayout, new NativeCacheHelper.NativeAdCallback() {
            @Override
            public void onBindSuccess() {
                if (loading != null) {
                    loading.setVisibility(View.GONE);
                }
                main_native_framelayout.setVisibility(View.VISIBLE);
                native_ad_layout.setVisibility(View.VISIBLE);
            }

            @Override
            public void onBindFail() {
                main_native_framelayout.setVisibility(View.GONE);
                native_ad_layout.setVisibility(View.GONE);
            }
        });
    }
    private void initView() {
        imBackToolbar.setVisibility(View.VISIBLE);
        avScanView.setMaxFrame(140);
        avScanView.setMinFrame(20);
        avScanView.playAnimation();
        YoYo.with(Techniques.Flash).duration(2000).repeat(1000).playOn(imIconApp);

        View scan_all_suggest = findViewById(R.id.scan_all_suggest);
        if (scan_all_suggest != null) {
            if (BillUtils.isProVersion()) {
                scan_all_suggest.setVisibility(View.GONE);
            } else {
                scan_all_suggest.setVisibility(View.VISIBLE);
            }
            scan_all_suggest.setOnClickListener(view -> {
                PurchaseActivity.startMe(this);
                finish();
            });
        }
    }

    private void initData() throws PackageManager.NameNotFoundException {
        pkgName = getIntent().getStringExtra(Config.PKG_RECERVER_DATA);
        ApplicationInfo appInfo = getPackageManager().getApplicationInfo(pkgName, 0);
        PackageManager mPackageManager = getPackageManager();
        tvPkgName.setText(pkgName);
        tvAppName.setText(appInfo.loadLabel(mPackageManager).toString());
        imIconApp.setImageDrawable(appInfo.loadIcon(mPackageManager));
        imIconApp2.setImageDrawable(appInfo.loadIcon(mPackageManager));

        new TaskScanAntivirus(this, pkgName, 0, new TaskScanAntivirus.OnTaskListListener() {
            @Override
            public void OnResult(List<TaskInfo> lstDangerous, List<TaskInfo> lstVirus, List<TaskInfo> lstSignError, List<TaskInfo> lstDebuggable, int scannedAppsTotal) {
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        avScanView.pauseAnimation();
                        llContent.setVisibility(View.VISIBLE);
                        llScan.setVisibility(View.INVISIBLE);
                        virusName = checkVirus(lstVirus);
                        if (virusName != null) {
                            tvContent.setText(getString(R.string.app_virus_contain));
                            tvContent.setTextColor(getResources().getColor(R.color.color_D2221));
                            tvVirusName.setVisibility(View.VISIBLE);
                            tvVirusName.setText(virusName);
                            tvUseNow.setText(getString(R.string.uninstall));
                            tvUseNow.setTextColor(getResources().getColor(R.color.color_f62c2a));
                        }  else if(checkSignError(lstSignError)){
                            tvContent.setText(getString(R.string.app_sign_suspicious));
                            tvContent.setTextColor(getResources().getColor(R.color.color_D2221));
                        } else if(checkDebugableError(lstDebuggable)){
                            tvContent.setText(getString(R.string.app_debugable_suspicious));
                            tvContent.setTextColor(getResources().getColor(R.color.color_D2221));
                        } else {
                            tvContent.setText(getString(R.string.app_safe));
                        }

//                        InterstitialAdPool.showScanFullscreen(new InterstitialHelper.AdCallback() {
//                            @Override
//                            public void onFinish(boolean shown) {
//                            }
//                        }, ScanAppInstallActivityWithAd.this);
                    }
                }, 2000);
            }

            @Override
            public void onProgress(String appName, String virusName, String dangerousSize, String progress) {

            }

        }).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }

    public String checkVirus(List<TaskInfo> mList) {
        if (mList.isEmpty())
            return null;
        for (TaskInfo mTaskInfo : mList) {
            if (mTaskInfo.getPackageName().equals(pkgName))
                return mTaskInfo.getVirusName();
        }
        return null;
    }

    public boolean checkSignError(List<TaskInfo> mList) {
        if (mList.isEmpty())
            return false;
        for (TaskInfo mTaskInfo : mList) {
            if (mTaskInfo.getPackageName().equals(pkgName))
                return mTaskInfo.isSignFlagError();
        }
        return false;
    }

    public boolean checkDebugableError(List<TaskInfo> mList) {
        if (mList.isEmpty())
            return false;
        for (TaskInfo mTaskInfo : mList) {
            if (mTaskInfo.getPackageName().equals(pkgName))
                return mTaskInfo.isDebuggableFlag();
        }
        return false;
    }

    @OnClick({R.id.start_scan_all, R.id.tv_ok})
    void click(View mView) {
        ExitActivity.exitApplicationAndRemoveFromRecent(this);
        switch (mView.getId()) {
            case R.id.tv_ok:
                break;
            case R.id.start_scan_all:
                if (virusName == null) {
//                    Intent launchIntent = getPackageManager().getLaunchIntentForPackage(pkgName);
//                    startActivity(launchIntent);

                    Intent intentAct = new Intent(this, MainActivity.class);
                    intentAct.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT); // 自动 bring to front if exists
                    intentAct.putExtra(Config.DATA_OPEN_FUNCTION, Config.FUNCTION.ANTIVIRUS.id);
                    startActivity(intentAct);

                    finish();
                } else {
                    Intent intent = new Intent(Intent.ACTION_UNINSTALL_PACKAGE);
                    intent.setData(Uri.parse("package:" + pkgName));
                    startActivity(intent);
                }
                break;
        }
    }

    @Override
    public void onBackPressed() {
        MainActivity.setCanMainFullShow(true);

        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT); // 自动 bring to front if exists
        intent.putExtra(MainActivity.MAIN_FROM_TAG, MainActivity.MAIN_FROM_ININSTALL_NOTIFY);
        startActivity(intent);

        super.onBackPressed();
    }
}
