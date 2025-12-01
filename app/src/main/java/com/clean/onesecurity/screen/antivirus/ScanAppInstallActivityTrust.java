package com.clean.onesecurity.screen.antivirus;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.airbnb.lottie.LottieAnimationView;
import com.clean.onesecurity.R;
import com.clean.onesecurity.data.TaskScanAntivirus;
import com.clean.onesecurity.model.TaskInfo;
import com.clean.onesecurity.screen.BaseActivity;
import com.clean.onesecurity.screen.ExitActivity;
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

public class ScanAppInstallActivityTrust extends BaseActivity {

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
    @BindView(R.id.use_now)
    TextView tvUseNow;

    private String pkgName;
    private String virusName;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activiti_work_app_install);
        ButterKnife.bind(this);
        NotificationUtil.getInstance().cancelNotificationClean(NotificationUtil.ID_NOTIFICATTION_INSTALL);
        initView();
        try {
            initData();
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
    }

    private void initView() {
        avScanView.setMaxFrame(140);
        avScanView.setMinFrame(20);
        avScanView.playAnimation();
        YoYo.with(Techniques.Flash).duration(2000).repeat(1000).playOn(imIconApp);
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

    @OnClick({R.id.use_now, R.id.tv_ok})
    void click(View mView) {
        ExitActivity.exitApplicationAndRemoveFromRecent(this);
        switch (mView.getId()) {
            case R.id.tv_ok:
                break;
            case R.id.use_now:
                if (virusName == null) {
                    Intent launchIntent = getPackageManager().getLaunchIntentForPackage(pkgName);
                    startActivity(launchIntent);
                } else {
                    Intent intent = new Intent(Intent.ACTION_UNINSTALL_PACKAGE);
                    intent.setData(Uri.parse("package:" + pkgName));
                    startActivity(intent);
                }
                break;
        }
    }
}
