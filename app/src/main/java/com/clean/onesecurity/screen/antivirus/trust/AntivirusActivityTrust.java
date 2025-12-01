package com.clean.onesecurity.screen.antivirus.trust;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.admin.DevicePolicyManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.clean.onesecurity.R;
import com.clean.onesecurity.adapter.VirusAdapter;
import com.clean.onesecurity.data.TaskScanPrivacy;
import com.clean.onesecurity.model.TaskInfo;
import com.clean.onesecurity.pro.BillCommon;
import com.clean.onesecurity.pro.ProActivity;
import com.clean.onesecurity.rereads.ASharePreferenceUtils;
import com.clean.onesecurity.rereads.AdUnit;
import com.clean.onesecurity.rereads.InterstitialAdPool;
import com.clean.onesecurity.rereads.MyCommon;
import com.clean.onesecurity.rereads.MyCommonBackFullAd;
import com.clean.onesecurity.rereads.NativeCacheHelper;
import com.clean.onesecurity.screen.BaseActivity;
import com.clean.onesecurity.screen.antivirus.AntivirusActivity;
import com.clean.onesecurity.screen.devicesafe.SecurityStatus;
import com.clean.onesecurity.screen.main.MainActivity;
import com.clean.onesecurity.ui.widget.AntivirusScanView;
import com.clean.onesecurity.utils.Config;
import com.clean.onesecurity.utils.PreferenceUtils;
import com.daimajia.androidanimations.library.Techniques;
import com.daimajia.androidanimations.library.YoYo;
import com.trustlook.sdk.Constants;
import com.trustlook.sdk.cloudscan.CloudScanClient;
import com.trustlook.sdk.cloudscan.CloudScanListener;
import com.trustlook.sdk.data.AppInfo;
import com.trustlook.sdk.data.Error;
import com.trustlook.sdk.data.Region;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

import static com.unity3d.services.core.properties.ClientProperties.getActivity;

public class AntivirusActivityTrust extends BaseActivity {

    @BindView(R.id.im_back_toolbar)
    ImageView imBackToolbar;
    @BindView(R.id.tv_toolbar)
    TextView tvToolbar;
    @BindView(R.id.antivirusScanView)
    AntivirusScanView mAntivirusScanView;
//    @BindView(R.id.tv_number_virus)
//    TextView tvVirusNumber;
//    @BindView(R.id.tv_number_dangerous)
//    TextView tvDangerousNumber;
    @BindView(R.id.ll_background)
    View llBackground;

    @BindView(R.id.tv_harmful_issues_app)
    TextView tvHarmfulIssuesApp;
    @BindView(R.id.tv_total_safe)
    TextView tvTotalSafe;
    @BindView(R.id.scanned_result_tv)
    TextView scannedResultTv;
    @BindView(R.id.tv_total_pua_apps)
    TextView tv_total_pua_apps;

//    @BindView(R.id.ll_virus)
//    View llVirus;
    @BindView(R.id.ll_dangerous)
    View llDangerous;
    @BindView(R.id.id_menu_toolbar)
    ImageView imMenuToolbar;

    @BindView(R.id.antivirus_native_framelayout)
    FrameLayout antivirus_native_framelayout;

    @BindView(R.id.native_ad_layout)
    FrameLayout native_ad_layout;

//    @BindView(R.id.sign_error_layout)
//    View sign_error_layout;
//    @BindView(R.id.tv_number_dangerous_sign)
//    TextView tv_number_dangerous_sign;
//    @BindView(R.id.tv_check_dangerous_sign)
//    TextView tv_check_dangerous_sign;

    @BindView(R.id.devices_error_layout_1)
    View devices_error_layout_1;
    @BindView(R.id.tv_dangerous_content_devices)
    TextView tv_dangerous_content_devices;
    @BindView(R.id.tv_check_dangerous_devices)
    TextView tv_check_dangerous_devices_1;


    @BindView(R.id.devices_error_layout_2)
    View devices_error_layout_2;
    @BindView(R.id.tv_dangerous_content_devices_2)
    TextView tv_dangerous_content_devices_2;
    @BindView(R.id.tv_check_dangerous_devices_2)
    TextView tv_check_dangerous_devices_2;

    private boolean isScanAppComplete = false;
    private boolean isScanPrivacyComplete = false;

    private boolean isScanAppStarted = false;

    private List<TaskInfo> lstAppDangerous = new ArrayList<>();//permission
    private List<TaskInfo> lstAppVirus = new ArrayList<>();
    private int startResolve = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_work_antivirus_trust);
        ButterKnife.bind(this);
        InterstitialAdPool.loadScanFullscreen(this);
        NativeCacheHelper.preloadMainNative(this);

        initView();
        initData();
        loadNative();
    }

//    MyCommon myCommon = new MyCommon();
    private void loadNative(){
        if(antivirus_native_framelayout.getChildCount() <= 0){
//             myCommon.loadBigNative(this, antivirus_native_framelayout, native_ad_layout, MyCommon.getNativeUnit());

            NativeCacheHelper.bindMainNativePage(this, antivirus_native_framelayout, new NativeCacheHelper.NativeAdCallback() {
                @Override
                public void onBindSuccess() {
                    antivirus_native_framelayout.setVisibility(View.VISIBLE);
                    native_ad_layout.setVisibility(View.VISIBLE);
                }

                @Override
                public void onBindFail() {
                    antivirus_native_framelayout.setVisibility(View.GONE);
                    native_ad_layout.setVisibility(View.GONE);
                }
            });
        }
    }

    private void initView() {
        imBackToolbar.setVisibility(View.VISIBLE);
        tvToolbar.setText(getString(R.string.security));
    }

    int malware = 0;
    int pua = 0;

    private void initData() {
        mAntivirusScanView.setVisibility(View.VISIBLE);
        mAntivirusScanView.startAnimationScan();
        isScanAppComplete = false;
        isScanPrivacyComplete = false;

        startPrivacyScan();

        //trust look scan
        CloudScanClient cloudScanClient = new CloudScanClient.Builder(this)
                // 设置服务地区，
                // 海外地区设置：Region.INTL，百度用户设置：Region.BAIDU
                .setRegion(Region.INTL)
                // 设置连接超时时长，单位为毫秒
                .setConnectionTimeout(30000)
                //设置传输超时时长，单位为毫秒
                .setSocketTimeout(30000)
                .build();
        cloudScanClient.startComprehensiveScan(new CloudScanListener() {
            @Override
            public void onScanStarted() {
                Log.d(Constants.TAG, "startQuickScan onScanStarted");
            }

            @Override
            public void onScanProgress(int curr, int total, AppInfo result) {
                isScanAppStarted = true;
                Log.d(Constants.TAG, "startQuickScan onScanProgress " + curr + "/" + total);
                float temp =  curr / (float) total;
                int progress = 1;
                if(curr == total){
                    progress = 100;
                } else {
                    progress = (int) (temp * 100);
                }
                if(progress <= 5){
                    progress = 5;
                }
                if(progress >= 90 && !isScanPrivacyComplete){
                    progress = 90;
                }
                mAntivirusScanView.setContent(result.getPackageName());
                mAntivirusScanView.setProgress(progress);

                if (result.getScore() >= 8) {
                    mAntivirusScanView.showBgVirus();
                } else if (result.getScore() >= 6) {
                    mAntivirusScanView.showBgDangerous();
                }
            }

            @Override
            public void onScanError(int errCode, String message) {
                Log.d(Constants.TAG, "startQuickScan onScanError " + errCode);
                String ErrorMessage = "";

                if (errCode == com.trustlook.sdk.data.Error.HOST_NOT_DEFINED) {
                    ErrorMessage = "Error " + errCode + ": HOST_NOT_DEFINED";
                } else if (errCode == com.trustlook.sdk.data.Error.INVALID_INPUT) {
                    ErrorMessage = "Error  " + errCode + ": INVALID_INPUT, no samples to scan";
                } else if (errCode == com.trustlook.sdk.data.Error.SERVER_NOT_AVAILABLE) {
                    ErrorMessage = "Error " + errCode + ": SERVER_NOT_AVAILABLE";
                } else if (errCode == com.trustlook.sdk.data.Error.KEY_SERVER_NOT_AVAILABLE) {
                    ErrorMessage = "Error " + errCode + ": KEY_SERVER_NOT_AVAILABLE";
                } else if (errCode == com.trustlook.sdk.data.Error.SCAN_SERVER_NOT_AVAILABLE) {
                    ErrorMessage = "Error " + errCode + ": SCAN_SERVER_NOT_AVAILABLE";
                } else if (errCode == com.trustlook.sdk.data.Error.JSON_EXCEPTION) {
                    ErrorMessage = "Error " + errCode + ": JSON_EXCEPTION";
                } else if (errCode == com.trustlook.sdk.data.Error.IO_EXCEPTION) {
                    ErrorMessage = "Error " + errCode + ": IO_EXCEPTION";
                } else if (errCode == com.trustlook.sdk.data.Error.NO_NETWORK) {
                    ErrorMessage = "Error " + errCode + ": NO_NETWORK";
                } else if (errCode == com.trustlook.sdk.data.Error.SOCKET_TIMEOUT_EXCEPTION) {
                    ErrorMessage = "Error " + errCode + ": SOCKET_TIMEOUT_EXCEPTION";
                } else if (errCode == com.trustlook.sdk.data.Error.INVALID_KEY) {
                    ErrorMessage = "Error " + errCode + ": INVALID_KEY, please check the key in AndroidManifest.xml";
                } else if (errCode == com.trustlook.sdk.data.Error.UNSTABLE_NETWORK) {
                    ErrorMessage = "Error " + errCode + ": UNSTABLE_NETWORT";
                } else if (errCode == Error.INVALID_SIGNATURE) {
                    ErrorMessage = "Error " + errCode + ": INVALID_SIGNATURE";
                }else {
                    ErrorMessage = "Error " + errCode + " " + message;
                }
                Toast.makeText(AntivirusActivityTrust.this, ErrorMessage, Toast.LENGTH_LONG).show();

                mAntivirusScanView.setContent(ErrorMessage);
            }

            @Override
            public void onScanCanceled() {
                Toast.makeText(AntivirusActivityTrust.this, "startQuickScan onScanCanceled", Toast.LENGTH_LONG).show();
            }

            @Override
            public void onScanInterrupt() {
            }

            @Override
            public void onScanFinished(List<AppInfo> results) {
                Log.d(Constants.TAG, "startQuickScan onScanFinished " + results.size() + " APPs");
                lstAppVirus.clear();

                if (results.size() > 0){
                    addToVirusList(results);
                }
                PreferenceUtils.setLastAntivirusTime(System.currentTimeMillis());
                isScanAppComplete = true;

                onAllScanFinish();

            }
        });
    }

    Set<String> allPkgs = new HashSet<>();
    public void addToVirusList(List<AppInfo> results){

        for(AppInfo appInfo: results){
            if(TextUtils.isEmpty(appInfo.getPackageName())){
                continue;
            }
            allPkgs.add(appInfo.getPackageName());
            if (appInfo.getScore() < 6) {
                continue;
            }

            if(PreferenceUtils.getListAppWhileVirus().contains(appInfo.getPackageName())){
                Toast.makeText(AntivirusActivityTrust.this, "risk app in while list", Toast.LENGTH_LONG).show();
                continue;
            }
            TaskInfo taskInfo = getTaskInfo(appInfo);
            if(taskInfo == null){
                continue;
            }

            // Check if any existing item has the same pkg
            boolean alreadyExists = false;
            for (TaskInfo existing : lstAppVirus) {
                if (existing == null) {
                    continue; // 跳过此循环，处理下一个元素
                }
                if (!TextUtils.isEmpty(existing.getPackageName()) && !TextUtils.isEmpty(taskInfo.getPackageName())
                        && existing.getPackageName().equals(taskInfo.getPackageName())) {
                    alreadyExists = true;
                    break;
                }
            }

            // Only add if not found
            if (!alreadyExists) {
                lstAppVirus.add(taskInfo);
                if(appInfo.getScore() >= 8){
                    malware++;
                } else if(appInfo.getScore() >= 6){
                    pua++;
                }
            }
        }
    }

    public void startPrivacyScan(){
        new TaskScanPrivacy(this, 0L, new TaskScanPrivacy.OnTaskListListener() {

            @Override
            public void OnResult(List<TaskInfo> lstDangerous, List<TaskInfo> lstVirus) {
                isScanPrivacyComplete = true;
                lstAppDangerous.clear();
                lstAppDangerous.addAll(lstDangerous);

                onAllScanFinish();
            }

            @Override
            public void onProgress(String appName, String virusName, String dangerousSize, String progress) {
                if(isScanAppComplete){
//                    mAntivirusScanView.setContent("Privacy Scanning...");
                    mAntivirusScanView.setProgress(99);
                }
                if(!isScanAppStarted){
                    mAntivirusScanView.setContent(appName);
                    mAntivirusScanView.setProgress(5);
                }
            }
        }).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);

    }

    public TaskInfo getTaskInfo(AppInfo truskAppInfo){
        TaskInfo mTaskInfo = null;
        ApplicationInfo appInfo = null;
        try {
            appInfo = getPackageManager().getApplicationInfo(truskAppInfo.getPackageName(), 0);

            if ((appInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0) {
                mTaskInfo = new TaskInfo(this, appInfo);

                mTaskInfo.setVirusName(truskAppInfo.getVirusName());
                String sumry[] = truskAppInfo.getSummary();
//                truskAppInfo.getApkPath()
                if(sumry.length > 1){
                    mTaskInfo.setSummary(sumry[1]);
                }
            }
        } catch (PackageManager.NameNotFoundException e) {
        }
        return mTaskInfo;
    }

    public List<TaskInfo> getLstAppVirus() {
        return lstAppVirus;
    }

    public List<TaskInfo> getLstAppDangerous() {
        return lstAppDangerous;
    }

    void updateDevicesCheck(){

        if(TaskScanPrivacy.mSecurityCheck == null || TaskScanPrivacy.mSecurityCheck.isEmpty()){
            devices_error_layout_1.setVisibility(View.GONE);
            devices_error_layout_2.setVisibility(View.GONE);
        } else {
            if(TaskScanPrivacy.mSecurityCheck.size() == 1){
                devices_error_layout_1.setVisibility(View.VISIBLE);
                tv_dangerous_content_devices.setText(TaskScanPrivacy.mSecurityCheck.get(0).msg);
                tv_check_dangerous_devices_1.setOnClickListener(view -> onSecurityResolve(TaskScanPrivacy.mSecurityCheck.get(0)));
                devices_error_layout_2.setVisibility(View.GONE);
            } else {
                devices_error_layout_1.setVisibility(View.VISIBLE);
                tv_check_dangerous_devices_1.setOnClickListener(view -> onSecurityResolve(TaskScanPrivacy.mSecurityCheck.get(0)));
                tv_dangerous_content_devices.setText(TaskScanPrivacy.mSecurityCheck.get(0).msg);

                devices_error_layout_2.setVisibility(View.VISIBLE);
                tv_check_dangerous_devices_2.setOnClickListener(view -> onSecurityResolve(TaskScanPrivacy.mSecurityCheck.get(1)));
                tv_dangerous_content_devices_2.setText(TaskScanPrivacy.mSecurityCheck.get(1).msg);
            }
        }
    }

    private void onSecurityResolve(SecurityStatus.SecurityBean bean){
        if(bean.id == 1){// developer_options_enabled
            Intent intent = new Intent("android.settings.APPLICATION_DEVELOPMENT_SETTINGS");
            startActivity(intent);
        } else if(bean.id == 2){
            Intent intent = new Intent(DevicePolicyManager.ACTION_SET_NEW_PASSWORD);
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                // 回退到通用安全设置
                startActivity(new Intent(Settings.ACTION_SECURITY_SETTINGS));
            }
        } else {
            Intent i = new Intent(Settings.ACTION_SETTINGS);
            startActivity(i);
        }
    }

    @OnClick({R.id.tv_check_dangerous,
            R.id.tv_resolve_all, R.id.id_menu_toolbar})
    void click(View mView) {
        switch (mView.getId()) {
            case R.id.id_menu_toolbar:
                PopupMenu popupMenu = new PopupMenu(this, imMenuToolbar);
                popupMenu.getMenuInflater().inflate(R.menu.scan_virus_menu, popupMenu.getMenu());
                popupMenu.setOnMenuItemClickListener(item -> {
                    openWhileListVirusSceen();
                    return true;
                });
                popupMenu.show();
                break;
//            case R.id.tv_check_virus:
//                addFragmentWithTag(ListAppVirusFragmentTrust.getInstance(), ListAppVirusFragmentTrust.class.getName());
//                break;
            case R.id.tv_check_dangerous:
                addFragmentWithTag(ListAppDangerousFragmentTrust.getInstance(() -> {
                    lstAppDangerous.clear();
//                    updateData();
                }), ListAppDangerousFragmentTrust.class.getName());
                break;
//            case R.id.tv_skip_dangerous:
//                lstAppDangerous.clear();
//                updateData();
//                break;
            case R.id.tv_resolve_all:
                if (!lstAppVirus.isEmpty()) {
                    startResolve = lstAppVirus.size() - 1;
                    uninstall(startResolve);
                } else {
                    openScreenResult(Config.FUNCTION.ANTIVIRUS);
                    finish();
                }
                break;
//            case R.id.tv_check_dangerous_debugable:
//                addFragmentWithTag(ListAppSuspiciousDebugFragment.getInstance(), "tv_check_dangerous_debugable");
//                break;
//            case R.id.tv_check_dangerous_sign:
//                addFragmentWithTag(ListAppSuspiciousSignFragment.getInstance(), "tv_check_dangerous_sign");
//                break;
//            case R.id.tv_check_dangerous_devices:
//            case R.id.tv_check_dangerous_devices_2:
//                Intent i = new Intent(Settings.ACTION_SETTINGS);
//                startActivity(i);
//                break;
        }
    }

    public void onAllScanFinish(){
        if(isScanPrivacyComplete && isScanAppComplete){
            YoYo.with(Techniques.FadeOut).duration(1000).playOn(mAntivirusScanView);

            InterstitialAdPool.showScanFullscreen(shown -> {},
                    AntivirusActivityTrust.this);

            tvToolbar.setVisibility(View.INVISIBLE);
            if(mAntivirusScanView != null){
                mAntivirusScanView.stopAnimationScan();
            }
            imMenuToolbar.setVisibility(View.VISIBLE);

            updateDevicesCheck();
            setVirusAdapter();

            updateData();
            proVersionDialog();
        }
    }

    public void updateData() {

        llDangerous.setVisibility(View.VISIBLE);
//        tvVirusNumber.setText(String.valueOf(lstAppVirus.size()));
//        tvDangerousNumber.setText(String.valueOf(lstAppDangerous.size()));
        int harmfulPuaTotal = lstAppVirus.size(); //+ lstAppDangerous.size();
        if (lstAppVirus.isEmpty()) {
            llBackground.setBackgroundColor(getResources().getColor(R.color.color_0757d4));
        } else {
            llBackground.setBackgroundColor(getResources().getColor(R.color.color_f66051));
        }
        tvHarmfulIssuesApp.setText(getString(R.string.high_risk_app, String.valueOf(malware)));

        tvTotalSafe.setText(getString(R.string.safe_apps, String.valueOf(allPkgs.size() - harmfulPuaTotal)));
        if(harmfulPuaTotal <= 0){
            scannedResultTv.setText(getString(R.string.all_safe_found));
        } else {
            scannedResultTv.setText(getString(R.string.app_dangerous, String.valueOf(harmfulPuaTotal)));
        }
        tv_total_pua_apps.setText(getString(R.string.suspicious_apps, String.valueOf(pua)));
    }

    @Override
    public void onBackPressed() {

//        if (!isScanAppComplete){
//           showExitDialog(this);
//        } else {
        if(getSupportFragmentManager().getBackStackEntryCount() > 0){
            super.onBackPressed();
        } else {
//            MyCommonBackFullAd.showFullScreen(this);
            MainActivity.setCanMainFullShow(true);
            super.onBackPressed();
        }
//        }
    }

    public void showExitDialog(Activity activity){
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setMessage(activity.getString(R.string.confirm_to_exit));
        builder.setCancelable(true);
        builder.setPositiveButton(getString(R.string.exit), new DialogInterface.OnClickListener(){
            @Override
            public void onClick(DialogInterface dialog, int which) {
                finish();
            }
        });

        builder.setNegativeButton(getString(R.string.cancel), new DialogInterface.OnClickListener(){
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    public void uninstall(int position) {
        TaskInfo info = lstAppVirus.get(position);
        if(info == null){
            return;
        }
        Intent intent = new Intent(Intent.ACTION_UNINSTALL_PACKAGE);
        intent.setData(Uri.parse("package:" + lstAppVirus.get(position).getPackageName()));
        intent.putExtra(Intent.EXTRA_RETURN_RESULT, true);
        startActivityForResult(intent, Config.UNINSTALL_REQUEST_CODE_ACTIVITY);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Config.UNINSTALL_REQUEST_CODE_ACTIVITY) {
            if (resultCode == RESULT_OK) {
                lstAppVirus.remove(startResolve);
                lstApp.remove(startResolve);
                updateData();
                mVirusAdapter.notifyItemRemoved(startResolve);
                startResolve--;
                if (startResolve >= 0){
                    uninstall(startResolve);
                } else {
                    openScreenResult(Config.FUNCTION.ANTIVIRUS);
                    finish();
                }
            }
        } else if(requestCode == Config.UNINSTALL_REQUEST_CODE){
            if (resultCode == RESULT_OK) {
                getLstAppVirus().remove(positionSelect);
                lstApp.remove(positionSelect);
                updateData();
                mVirusAdapter.notifyItemRemoved(positionSelect);
            }
        }
    }


    @BindView(R.id.rcv_app)
    RecyclerView rcvApp;

    private VirusAdapter mVirusAdapter;
    private int positionSelect = -1;
    private List<TaskInfo> lstApp = new ArrayList<>();
    public void setVirusAdapter(){

        lstApp.clear();
        lstApp.addAll(getLstAppVirus());

        mVirusAdapter = new VirusAdapter(lstApp, new VirusAdapter.ClickButtonListener() {
            @Override
            public void onClickUninstall(int position) {
                if(lstApp.get(position) == null || TextUtils.isEmpty(lstApp.get(position).getPackageName())){
                    return;
                }
                positionSelect = position;
                Intent intent = new Intent(Intent.ACTION_UNINSTALL_PACKAGE);
                intent.setData(Uri.parse("package:" + lstApp.get(position).getPackageName()));
                intent.putExtra(Intent.EXTRA_RETURN_RESULT, true);
                startActivityForResult(intent, Config.UNINSTALL_REQUEST_CODE);
            }

            @Override
            public void onClickIgnore(int position) {
                if(lstApp.get(position) == null || TextUtils.isEmpty(lstApp.get(position).getPackageName())){
                    return;
                }
                List<String> whilteList = PreferenceUtils.getListAppWhileVirus();
                String pkgName = lstApp.get(position).getPackageName();
                if (!whilteList.contains(pkgName)) {
                    whilteList.add(pkgName);
                }
                PreferenceUtils.setListAppWhileVirus(whilteList);
                positionSelect = position;

                getLstAppVirus().remove(positionSelect);
                lstApp.remove(positionSelect);
                updateData();
                mVirusAdapter.notifyItemRemoved(positionSelect);
            }
        });
        rcvApp.setAdapter(mVirusAdapter);

    }

    AlertDialog proDialog = null;
    private void proVersionDialog(){
        if(isFinishing()){
            return;
        }
        boolean got = BillCommon.getInstance().dataGotSuccess();
        if(!got){
            return;
        }
        boolean showed = ASharePreferenceUtils.getBoolean(this, "pro_dialog_showed_result", false);
        if(showed){
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setIcon(R.drawable.pro_version_icon);
        builder.setTitle(getString(R.string.premium_version));

        builder.setMessage(getString(R.string.pro_desc_dialog_1));
        builder.setCancelable(false);
        builder.setPositiveButton(getString(R.string.ok), new DialogInterface.OnClickListener(){
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                ProActivity.startMe(AntivirusActivityTrust.this);
            }
        });

        builder.setNegativeButton(getString(R.string.cancel), new DialogInterface.OnClickListener(){
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show();
        ASharePreferenceUtils.putBoolean(this, "pro_dialog_showed_result", true);

    }
}
