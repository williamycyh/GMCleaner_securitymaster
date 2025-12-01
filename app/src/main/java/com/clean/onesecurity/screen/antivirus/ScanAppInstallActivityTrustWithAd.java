package com.clean.onesecurity.screen.antivirus;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.airbnb.lottie.LottieAnimationView;
import com.clean.onesecurity.R;
import com.clean.onesecurity.model.TaskInfo;
import com.clean.onesecurity.pro.ProActivity;
import com.clean.onesecurity.rereads.AdUnit;
import com.clean.onesecurity.rereads.InterstitialAdPool;
import com.clean.onesecurity.rereads.InterstitialHelper;
import com.clean.onesecurity.rereads.MyCommon;
import com.clean.onesecurity.rereads.NativeCacheHelper;
import com.clean.onesecurity.screen.BaseActivity;
import com.clean.onesecurity.screen.ExitActivity;
import com.clean.onesecurity.screen.main.MainActivity;
import com.clean.onesecurity.service.NotificationUtil;
import com.clean.onesecurity.utils.Config;
import com.daimajia.androidanimations.library.Techniques;
import com.daimajia.androidanimations.library.YoYo;
import com.trustlook.sdk.cloudscan.CloudScanClient;
import com.trustlook.sdk.cloudscan.CloudScanListener;
import com.trustlook.sdk.data.AppInfo;
import com.trustlook.sdk.data.Region;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class ScanAppInstallActivityTrustWithAd extends BaseActivity {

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

//    MyCommon myCommon = new MyCommon();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activiti_work_app_install_withad);
        ButterKnife.bind(this);
        NotificationUtil.getInstance().cancelNotificationClean(NotificationUtil.ID_NOTIFICATTION_INSTALL);
        initView();
        loadNative();
        try {
            initData();
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        InterstitialAdPool.loadScanFullscreen(this);
        InterstitialAdPool.loadBackFullscreen(this);
    }

    private void loadNative(){
        NativeCacheHelper.bindNativeFunctionPage(this, main_native_framelayout, new NativeCacheHelper.NativeAdCallback() {
            @Override
            public void onBindSuccess() {
                main_native_framelayout.setVisibility(View.VISIBLE);
                native_ad_layout.setVisibility(View.VISIBLE);
            }

            @Override
            public void onBindFail() {
                main_native_framelayout.setVisibility(View.GONE);
                native_ad_layout.setVisibility(View.GONE);
            }
        });
//        myCommon.loadBigNative(this, main_native_framelayout, native_ad_layout, AdUnit.ADUNIT_NATIVE_2);
    }

    private void initView() {
        imBackToolbar.setVisibility(View.VISIBLE);
        avScanView.setMaxFrame(140);
        avScanView.setMinFrame(20);
        avScanView.playAnimation();
        YoYo.with(Techniques.Flash).duration(2000).repeat(1000).playOn(imIconApp);

        View scan_all_suggest = findViewById(R.id.scan_all_suggest);
        if(scan_all_suggest != null){
            scan_all_suggest.setOnClickListener(view -> {
//                Intent intentAct = new Intent(this, MainActivity.class);
//                intentAct.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT); // 自动 bring to front if exists
//                intentAct.putExtra(Config.DATA_OPEN_FUNCTION, Config.FUNCTION.ANTIVIRUS.id);
//                startActivity(intentAct);
//
//                finish();
                ProActivity.startMe(this);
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

        CloudScanClient cloudScanClient = new CloudScanClient.Builder(this)
                // 设置服务地区，
                // 海外地区设置：Region.INTL，百度用户设置：Region.BAIDU
                .setRegion(Region.INTL)
                // 设置连接超时时长，单位为毫秒
                .setConnectionTimeout(30000)
                //设置传输超时时长，单位为毫秒
                .setSocketTimeout(30000)
                .build();
        List plist = new ArrayList();
        plist.add(pkgName);
        cloudScanClient.startQuickScan(plist, new CloudScanListener() {
            @Override
            public void onScanStarted() {
            }

            @Override
            public void onScanProgress(int curr, int total, AppInfo result) {
            }

            @Override
            public void onScanError(int errCode, String message) {
            }

            @Override
            public void onScanCanceled() {
            }

            @Override
            public void onScanInterrupt() {
            }

            @Override
            public void onScanFinished(List<AppInfo> results) {
                if(results == null || results.isEmpty()){
                    return;
                }
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        AppInfo riskAppinfo = null;
                        for(AppInfo appInfo: results){
                            if(appInfo.getPackageName().equals(pkgName)){
                                if(appInfo.getScore() >= 6){
                                    riskAppinfo = appInfo;
                                    virusName = appInfo.getVirusName();
                                }
                            }
                        }

                        avScanView.pauseAnimation();
                        llContent.setVisibility(View.VISIBLE);
                        llScan.setVisibility(View.INVISIBLE);
//                        virusName = //checkVirus(lstVirus);
                        if (riskAppinfo != null) {
                            if(riskAppinfo.getScore() >= 8){
                                tvContent.setText(getString(R.string.this_high_risk));
                            } else if(riskAppinfo.getScore() >= 6){
                                tvContent.setText(getString(R.string.this_suspicious));
                            }
                            tvContent.setTextColor(getResources().getColor(R.color.color_D2221));
                            tvVirusName.setVisibility(View.VISIBLE);
                            tvVirusName.setText(riskAppinfo.getVirusName());

                            String sumry[] = riskAppinfo.getSummary();
                            if(sumry.length > 1){
                                if(!TextUtils.isEmpty(sumry[1])){
                                    tvPkgName.setText(sumry[1]);
                                }
                            }
                            tvUseNow.setText(getString(R.string.uninstall));
                            tvUseNow.setTextColor(getResources().getColor(R.color.color_f62c2a));
                        }  else {
                            tvContent.setText(getString(R.string.app_safe));
                        }
                        InterstitialAdPool.showScanFullscreen(new InterstitialHelper.AdCallback() {
                            @Override
                            public void onFinish(boolean shown) {
                            }
                        }, ScanAppInstallActivityTrustWithAd.this);
                    }
                }, 2000);

            }
        });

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

        // 广告关闭后再调用父类返回
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT); // 自动 bring to front if exists
        startActivity(intent);

        super.onBackPressed();

    }
}
