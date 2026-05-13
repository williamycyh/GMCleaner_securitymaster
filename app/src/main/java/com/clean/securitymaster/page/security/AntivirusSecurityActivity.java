package com.clean.securitymaster.page.security;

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
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.clean.securitymaster.R;
import com.clean.securitymaster.ads.MyCommon;
import com.clean.securitymaster.databean.TaskScanAntivirus;
import com.clean.securitymaster.databean.TaskScanPrivacy;
import com.clean.securitymaster.bean.TaskInfo;
import com.clean.securitymaster.ads.InterstitialAdPool;
import com.clean.securitymaster.ads.NativeCacheHelper;
import com.clean.securitymaster.page.BaseActivity;
import com.clean.securitymaster.page.main.MainActivity;
import com.clean.securitymaster.page.mysafe.SecurityStatus;
import com.clean.securitymaster.utils.Config;
import com.clean.securitymaster.dialog.widget.AntivirusScanView;
import com.clean.securitymaster.utils.PreferenceUtils;
import com.daimajia.androidanimations.library.Techniques;
import com.daimajia.androidanimations.library.YoYo;
import com.trustlook.sdk.Constants;
import com.trustlook.sdk.cloudscan.CloudScanClient;
import com.trustlook.sdk.cloudscan.CloudScanListener;
import com.trustlook.sdk.data.AppInfo;
import com.trustlook.sdk.data.Error;
import com.trustlook.sdk.data.Region;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

import static android.app.Activity.RESULT_OK;

public class AntivirusSecurityActivity extends BaseActivity {

    @BindView(R.id.im_back_toolbar)
    ImageView imBackToolbar;
    @BindView(R.id.tv_toolbar)
    TextView tvToolbar;
    @BindView(R.id.antivirusScanView)
    AntivirusScanView mAntivirusScanView;
    @BindView(R.id.tv_scan_result_scanned)
    TextView tvScanResultScanned;
    @BindView(R.id.tv_scan_result_safe)
    TextView tvScanResultSafe;
    @BindView(R.id.tv_scan_result_suspicious)
    TextView tvScanResultSuspicious;
    @BindView(R.id.ll_background)
    View llBackground;
    @BindView(R.id.tv_total_issues)
    TextView tvTotalIssues;
    @BindView(R.id.tv_antivirus_hero_title)
    TextView tvAntivirusHeroTitle;
    @BindView(R.id.fl_antivirus_hero_icon)
    View flAntivirusHeroIcon;
    @BindView(R.id.im_antivirus_hero)
    ImageView imAntivirusHero;
    @BindView(R.id.tv_check_virus)
    TextView tvCheckVirus;
    @BindView(R.id.tv_antivirus_continue)
    TextView tvAntivirusContinue;
    @BindView(R.id.tv_scan_result_title)
    TextView tvScanResultTitle;
    @BindView(R.id.ll_virus)
    View llVirus;
    @BindView(R.id.ll_dangerous)
    View llDangerous;
    @BindView(R.id.id_menu_toolbar)
    ImageView imMenuToolbar;

    @BindView(R.id.antivirus_native_framelayout)
    FrameLayout antivirus_native_framelayout;

    @BindView(R.id.native_ad_layout)
    FrameLayout native_ad_layout;

    @BindView(R.id.sign_error_layout)
    View sign_error_layout;
    @BindView(R.id.tv_number_dangerous_sign)
    TextView tv_number_dangerous_sign;
    @BindView(R.id.tv_check_dangerous_sign)
    TextView tv_check_dangerous_sign;

    @BindView(R.id.devices_error_layout_1)
    View devices_error_layout_1;
    @BindView(R.id.tv_number_dangerous_debugable)
    TextView tv_number_dangerous_debugable;
    @BindView(R.id.tv_dangerous_content_devices)
    TextView tv_dangerous_content_devices;
    @BindView(R.id.tv_check_dangerous_devices)
    TextView tv_check_dangerous_devices;


    @BindView(R.id.devices_error_layout_2)
    View devices_error_layout_2;
    @BindView(R.id.tv_number_dangerous_debugable_2)
    TextView tv_number_dangerous_debugable_2;
    @BindView(R.id.tv_dangerous_content_devices_2)
    TextView tv_dangerous_content_devices_2;
    @BindView(R.id.tv_check_dangerous_devices_2)
    TextView tv_check_dangerous_devices_2;

    private boolean isScanningComplete = true;
    private List<TaskInfo> lstAppDangerous = new ArrayList<>();
    private List<TaskInfo> lstAppVirus = new ArrayList<>();
    private int startResolve = 0;

    /** Snapshot at scan start: Trustlook path uses {@link TaskScanPrivacy} + cloud scan. */
    private boolean trustlookScanMode;
    private boolean isScanAppComplete;
    private boolean isScanPrivacyComplete;
    private boolean isScanAppStarted;

    private int mScannedAppCount;
    private int mTrustPrivacyScannedCount;
    private int mTrustCloudResultCount;

    /** Trust 云结果摘要：score 小于 6 计安全，大于等于 6 计可疑（与列表阈值一致）。 */
    private int mSummarySafeCount;
    private int mSummarySuspiciousCount;

    /** 云扫 {@link CloudScanListener#onScanError} 时置位；收尾时把「安全」与「已扫」对齐，避免三方异常时摘要全 0。 */
    private boolean mTrustlookCloudScanError;

    public List<TaskInfo> lstAppSuspiciousError = new ArrayList<>();

    /** 当前是否展示「病毒 + 设备安全」全无问题的结果页（用于返回键与完成按钮一致收尾） */
    private boolean mShowingAllClearResult;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_page_antivirus);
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

    public List<TaskInfo> getLstAppVirus() {
        return lstAppVirus;
    }

    public List<TaskInfo> getLstAppDangerous() {
        return lstAppDangerous;
    }

    private void initView() {
        imBackToolbar.setVisibility(View.VISIBLE);
        tvToolbar.setText(getString(R.string.security));
    }

    private void initData() {
        mScannedAppCount = 0;
        mTrustPrivacyScannedCount = 0;
        mTrustCloudResultCount = 0;
        mSummarySafeCount = 0;
        mSummarySuspiciousCount = 0;
        mTrustlookCloudScanError = false;
        mShowingAllClearResult = false;
        mAntivirusScanView.setVisibility(View.VISIBLE);
        mAntivirusScanView.startAnimationScan();
        isScanningComplete = false;
        trustlookScanMode = MyCommon.useTrustlook();

        if (trustlookScanMode) {
            startAntivirusScanTrustlook();
        } else {
            startAntivirusScanLocal();
        }
    }

    /** 本地 {@link TaskScanAntivirus}：病毒库扫描（签名校验已关闭）。 */
    private void startAntivirusScanLocal() {
        new TaskScanAntivirus(this, 10, new TaskScanAntivirus.OnTaskListListener() {
            @Override
            public void OnResult(List<TaskInfo> lstDangerous, List<TaskInfo> lstVirus, List<TaskInfo> lstSignError, List<TaskInfo> lstDebuggable, int scannedAppsTotal) {
                YoYo.with(Techniques.FadeOut).duration(1000).playOn(mAntivirusScanView);
                mScannedAppCount = scannedAppsTotal;
                lstAppDangerous.clear();
                lstAppDangerous.addAll(lstDangerous);
                lstAppVirus.clear();
                lstAppVirus.addAll(lstVirus);
                tvToolbar.setVisibility(View.INVISIBLE);
                isScanningComplete = true;
                mAntivirusScanView.stopAnimationScan();
                imMenuToolbar.setVisibility(View.VISIBLE);
                PreferenceUtils.setLastAntivirusTime(System.currentTimeMillis());

                updateSignError(null);
                mSummarySuspiciousCount = 0;
                mSummarySafeCount = Math.max(0, mScannedAppCount - lstAppVirus.size());
                updateDevicesCheck();
                updateData();
//                MyCommon.showFullScreen(AntivirusActivity.this);
                InterstitialAdPool.showScanFullscreen(shown -> {},
                        AntivirusSecurityActivity.this);
            }

            @Override
            public void onProgress(String appName, String virusName, String dangerousSize, String progress) {
                mAntivirusScanView.setContent(appName);
                mAntivirusScanView.setProgress(Integer.parseInt(progress));
                if (virusName != null && !virusName.isEmpty()) {
                    mAntivirusScanView.showBgVirus();
                } else if (dangerousSize != null && !dangerousSize.isEmpty() && Integer.parseInt(dangerousSize) != 0) {
                    mAntivirusScanView.showBgDangerous();
                }
            }

        }).execute();
    }

    /** Trustlook 云扫 + 并行 {@link TaskScanPrivacy}（仅设备安全项；已不做敏感权限扫描）。 */
    private void startAntivirusScanTrustlook() {
        isScanAppComplete = false;
        isScanPrivacyComplete = false;
        isScanAppStarted = false;

        startPrivacyScanForTrust();

        CloudScanClient cloudScanClient = new CloudScanClient.Builder(this)
                .setRegion(Region.INTL)
                .setConnectionTimeout(30000)
                .setSocketTimeout(30000)
                .build();
        cloudScanClient.startComprehensiveScan(new CloudScanListener() {
            @Override
            public void onScanStarted() {
                Log.d(Constants.TAG, "Trustlook onScanStarted");
            }

            @Override
            public void onScanProgress(int curr, int total, AppInfo result) {
                runOnUiThread(() -> {
                    isScanAppStarted = true;
                    if (total <= 0) {
                        return;
                    }
                    float temp = curr / (float) total;
                    int progress;
                    if (curr == total) {
                        progress = 100;
                    } else {
                        progress = (int) (temp * 100);
                    }
                    if (progress <= 5) {
                        progress = 5;
                    }
                    if (progress >= 90 && !isScanPrivacyComplete) {
                        progress = 90;
                    }
                    mAntivirusScanView.setContent(result.getPackageName());
                    mAntivirusScanView.setProgress(progress);

                    if (result.getScore() >= 8) {
                        mAntivirusScanView.showBgVirus();
                    } else if (result.getScore() >= 6) {
                        mAntivirusScanView.showBgDangerous();
                    }
                });
            }

            @Override
            public void onScanError(int errCode, String message) {
                runOnUiThread(() -> {
                    String errorMessage;
                    if (errCode == Error.HOST_NOT_DEFINED) {
                        errorMessage = "Error " + errCode + ": HOST_NOT_DEFINED";
                    } else if (errCode == Error.INVALID_INPUT) {
                        errorMessage = "Error  " + errCode + ": INVALID_INPUT, no samples to scan";
                    } else if (errCode == Error.SERVER_NOT_AVAILABLE) {
                        errorMessage = "Error " + errCode + ": SERVER_NOT_AVAILABLE";
                    } else if (errCode == Error.KEY_SERVER_NOT_AVAILABLE) {
                        errorMessage = "Error " + errCode + ": KEY_SERVER_NOT_AVAILABLE";
                    } else if (errCode == Error.SCAN_SERVER_NOT_AVAILABLE) {
                        errorMessage = "Error " + errCode + ": SCAN_SERVER_NOT_AVAILABLE";
                    } else if (errCode == Error.JSON_EXCEPTION) {
                        errorMessage = "Error " + errCode + ": JSON_EXCEPTION";
                    } else if (errCode == Error.IO_EXCEPTION) {
                        errorMessage = "Error " + errCode + ": IO_EXCEPTION";
                    } else if (errCode == Error.NO_NETWORK) {
                        errorMessage = "Error " + errCode + ": NO_NETWORK";
                    } else if (errCode == Error.SOCKET_TIMEOUT_EXCEPTION) {
                        errorMessage = "Error " + errCode + ": SOCKET_TIMEOUT_EXCEPTION";
                    } else if (errCode == Error.INVALID_KEY) {
                        errorMessage = "Error " + errCode + ": INVALID_KEY, please check the key in AndroidManifest.xml";
                    } else if (errCode == Error.UNSTABLE_NETWORK) {
                        errorMessage = "Error " + errCode + ": UNSTABLE_NETWORT";
                    } else if (errCode == Error.INVALID_SIGNATURE) {
                        errorMessage = "Error " + errCode + ": INVALID_SIGNATURE";
                    } else {
                        errorMessage = "Error " + errCode + " " + message;
                    }
                    Toast.makeText(AntivirusSecurityActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    mAntivirusScanView.setContent(errorMessage);
                    // lab 此处不结束扫描会卡在等待云扫；仍结束以便并行 TaskScanPrivacy 结果能展示
                    isScanAppComplete = true;
                    mTrustlookCloudScanError = true;
                    mTrustCloudResultCount = 0;
                    mSummarySuspiciousCount = 0;
                    lstAppVirus.clear();
                    onTrustlookScansFinished();
                });
            }

            @Override
            public void onScanCanceled() {
                runOnUiThread(() -> Toast.makeText(AntivirusSecurityActivity.this,
                        "startQuickScan onScanCanceled", Toast.LENGTH_LONG).show());
            }

            @Override
            public void onScanInterrupt() {
            }

            @Override
            public void onScanFinished(List<AppInfo> results) {
                runOnUiThread(() -> {
                    mTrustlookCloudScanError = false;
                    mTrustCloudResultCount = results != null ? results.size() : 0;
                    applyTrustSummaryCountsFromCloud(results);
                    loadNative();
                    lstAppVirus.clear();
                    if (results != null && !results.isEmpty()) {
                        addToVirusListFromTrust(results);
                    }
                    PreferenceUtils.setLastAntivirusTime(System.currentTimeMillis());
                    isScanAppComplete = true;
                    onTrustlookScansFinished();
                });
            }
        });
    }

    /* ---------- Trustlook：并行隐私扫、收尾、云结果转 TaskInfo ---------- */

    private void startPrivacyScanForTrust() {
        new TaskScanPrivacy(this, 0L, new TaskScanPrivacy.OnTaskListListener() {
            @Override
            public void OnResult(List<TaskInfo> lstDangerous, List<TaskInfo> lstVirus, int scannedAppsTotal) {
                runOnUiThread(() -> {
                    isScanPrivacyComplete = true;
                    mTrustPrivacyScannedCount = scannedAppsTotal;
                    lstAppDangerous.clear();
                    lstAppDangerous.addAll(lstDangerous);
                    onTrustlookScansFinished();
                });
            }

            @Override
            public void onProgress(String appName, String virusName, String dangerousSize, String progress) {
                runOnUiThread(() -> {
                    if (isScanAppComplete) {
                        mAntivirusScanView.setProgress(99);
                    }
                    if (!isScanAppStarted) {
                        mAntivirusScanView.setContent(appName);
                        mAntivirusScanView.setProgress(5);
                    }
                });
            }
        }).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }

    private void onTrustlookScansFinished() {
        if (!isScanPrivacyComplete || !isScanAppComplete) {
            return;
        }
        YoYo.with(Techniques.FadeOut).duration(1000).playOn(mAntivirusScanView);
        tvToolbar.setVisibility(View.INVISIBLE);
        isScanningComplete = true;
        mAntivirusScanView.stopAnimationScan();
        imMenuToolbar.setVisibility(View.VISIBLE);

        lstAppSuspiciousError.clear();
        sign_error_layout.setVisibility(View.GONE);

        mScannedAppCount = Math.max(mTrustPrivacyScannedCount, mTrustCloudResultCount);
        if (mTrustlookCloudScanError) {
            mSummarySafeCount = mScannedAppCount;
            mSummarySuspiciousCount = 0;
        }

        updateDevicesCheck();
        updateData();
        InterstitialAdPool.showScanFullscreen(shown -> {},
                AntivirusSecurityActivity.this);
    }

    private void addToVirusListFromTrust(List<AppInfo> results) {
        for (AppInfo appInfo : results) {
            if (TextUtils.isEmpty(appInfo.getPackageName())) {
                continue;
            }
            if (appInfo.getScore() < 6) {
                continue;
            }
            if (PreferenceUtils.getListAppWhileVirus().contains(appInfo.getPackageName())) {
                Toast.makeText(AntivirusSecurityActivity.this, "risk app in while list", Toast.LENGTH_LONG).show();
                continue;
            }
            TaskInfo taskInfo = buildTaskInfoFromTrust(appInfo);
            if (taskInfo == null) {
                continue;
            }
            boolean exists = false;
            for (TaskInfo existing : lstAppVirus) {
                if (existing != null
                        && !TextUtils.isEmpty(existing.getPackageName())
                        && existing.getPackageName().equals(taskInfo.getPackageName())) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                lstAppVirus.add(taskInfo);
            }
        }
    }

    private void applyTrustSummaryCountsFromCloud(List<AppInfo> results) {
        mSummarySafeCount = 0;
        mSummarySuspiciousCount = 0;
        if (results == null) {
            return;
        }
        for (AppInfo ai : results) {
            if (TextUtils.isEmpty(ai.getPackageName())) {
                continue;
            }
            try {
                ApplicationInfo appInfo = getPackageManager().getApplicationInfo(ai.getPackageName(), 0);
                if ((appInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0) {
                    continue;
                }
            } catch (PackageManager.NameNotFoundException e) {
                continue;
            }
            int sc = ai.getScore();
            if (sc < 6) {
                mSummarySafeCount++;
            } else {
                mSummarySuspiciousCount++;
            }
        }
    }

    private TaskInfo buildTaskInfoFromTrust(AppInfo trustAppInfo) {
        try {
            ApplicationInfo appInfo = getPackageManager().getApplicationInfo(trustAppInfo.getPackageName(), 0);
            if ((appInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0) {
                return null;
            }
            TaskInfo mTaskInfo = new TaskInfo(this, appInfo);
            mTaskInfo.setVirusName(trustAppInfo.getVirusName());
            String[] summary = trustAppInfo.getSummary();
            if (summary != null && summary.length > 1) {
                mTaskInfo.setSummary(summary[1]);
            }
            return mTaskInfo;
        } catch (PackageManager.NameNotFoundException e) {
            return null;
        }
    }

//    public List<TaskInfo> lstAppDebuggableError = new ArrayList<>();
    void updateSignError(List<TaskInfo> lstSignError){
        if(lstSignError != null && !lstSignError.isEmpty()){
            lstAppSuspiciousError = lstSignError;
            sign_error_layout.setVisibility(View.VISIBLE);
            // 拼接数量和标题
            tv_number_dangerous_sign.setText(lstSignError.size() + " " + getString(R.string.suspicious_app_found));
        } else {
            lstAppSuspiciousError.clear();
            sign_error_layout.setVisibility(View.GONE);
        }
        bindScanResultSummary();
    }

    void updateDevicesCheck(){
        List<SecurityStatus.SecurityBean> checks = trustlookScanMode
                ? TaskScanPrivacy.mSecurityCheck
                : TaskScanAntivirus.mSecurityCheck;

        if(checks == null || checks.isEmpty()){
            devices_error_layout_1.setVisibility(View.GONE);
            devices_error_layout_2.setVisibility(View.GONE);
            tv_check_dangerous_devices.setOnClickListener(null);
            tv_check_dangerous_devices_2.setOnClickListener(null);
        } else {
            if(checks.size() == 1){
                devices_error_layout_1.setVisibility(View.VISIBLE);
                // 设置标题（设备安全检测卡片不显示数量）
                tv_number_dangerous_debugable.setText(getString(R.string.device_security_detect));
                tv_dangerous_content_devices.setText(checks.get(0).msg);

                devices_error_layout_2.setVisibility(View.GONE);
                tv_check_dangerous_devices.setOnClickListener(v -> onSecurityResolve(checks.get(0)));
                tv_check_dangerous_devices_2.setOnClickListener(null);
            } else {
                devices_error_layout_1.setVisibility(View.VISIBLE);
                // 设置标题
                tv_number_dangerous_debugable.setText(getString(R.string.device_security_detect));
                tv_dangerous_content_devices.setText(checks.get(0).msg);

                devices_error_layout_2.setVisibility(View.VISIBLE);
                // 设置标题
                tv_number_dangerous_debugable_2.setText(getString(R.string.phone_security_detect));
                tv_dangerous_content_devices_2.setText(checks.get(1).msg);
                tv_check_dangerous_devices.setOnClickListener(v -> onSecurityResolve(checks.get(0)));
                tv_check_dangerous_devices_2.setOnClickListener(v -> onSecurityResolve(checks.get(1)));
            }
        }
    }

    /** 设备安全卡片「检查」：按 {@link SecurityStatus.SecurityBean#id} 打开对应系统页 */
    private void onSecurityResolve(SecurityStatus.SecurityBean bean) {
        if (bean == null) {
            startActivity(new Intent(Settings.ACTION_SETTINGS));
            return;
        }
        if (bean.id == 1) {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS);
            try {
                startActivity(intent);
            } catch (Exception e) {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            }
        } else if (bean.id == 2) {
            Intent intent = new Intent(DevicePolicyManager.ACTION_SET_NEW_PASSWORD);
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                startActivity(new Intent(Settings.ACTION_SECURITY_SETTINGS));
            }
        } else if (bean.id == 3) {
            startActivity(new Intent(Settings.ACTION_SECURITY_SETTINGS));
        } else if (bean.id == 4) {
            startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
        } else if (bean.id == 5) {
            Intent intent = new Intent(Settings.ACTION_VPN_SETTINGS);
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                startActivity(new Intent(Settings.ACTION_WIRELESS_SETTINGS));
            }
        } else {
            startActivity(new Intent(Settings.ACTION_SECURITY_SETTINGS));
        }
    }

    @OnClick({R.id.tv_check_virus, R.id.tv_antivirus_continue, R.id.tv_check_dangerous, R.id.tv_skip_dangerous,
            R.id.id_menu_toolbar, R.id.tv_check_dangerous_sign})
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
            case R.id.tv_check_virus:
                onScanResultCheckClick();
                break;
            case R.id.tv_antivirus_continue:
                openScreenResult(Config.FUNCTION.ANTIVIRUS);
                finish();
                break;
            case R.id.tv_check_dangerous:
                addFragmentWithTag(ListAppDangerousFragment.getInstance(() -> {
                    lstAppDangerous.clear();
                    updateData();
                }), ListAppDangerousFragment.class.getName());
                break;
            case R.id.tv_skip_dangerous:
                lstAppDangerous.clear();
                updateData();
                break;
//            case R.id.tv_check_dangerous_debugable:
//                addFragmentWithTag(ListAppSuspiciousDebugFragment.getInstance(), "tv_check_dangerous_debugable");
//                break;
            case R.id.tv_check_dangerous_sign:
                addFragmentWithTag(ListAppSuspiciousSignFragment.getInstance(), "tv_check_dangerous_sign");
                break;
        }
    }

    private void onScanResultCheckClick() {
        if (!lstAppVirus.isEmpty()) {
            addFragmentWithTag(ListAppVirusFragment.getInstance(), ListAppDangerousFragment.class.getName());
        } else {
            Toast.makeText(this, R.string.antivirus_scan_result_nothing_to_check, Toast.LENGTH_SHORT).show();
        }
    }

    private void bindScanResultSummary() {
        tvScanResultScanned.setText(getString(R.string.antivirus_stat_scanned_line, mScannedAppCount));
        tvScanResultSafe.setText(getString(R.string.antivirus_stat_safe_line, mSummarySafeCount));
        tvScanResultSuspicious.setText(getString(R.string.antivirus_stat_suspicious_line, mSummarySuspiciousCount));
    }

    /**
     * 顶部「发现 N 个问题」：病毒列表条数 + 签名问题数 + **实际展示的设备安全卡片数**（1 或 2）。
     * 设备列表可能多于 2 条，但界面最多只渲染两张卡片，不能再按 {@code checks.size()} 加总，否则会翻倍。
     * 云摘要 {@link #mSummarySuspiciousCount} 仅在「列表为空且无任何签名/设备卡片」时作为问题数。
     */
    private int computeHeadlineIssueCount() {
        int n = lstAppVirus.size();

        if (sign_error_layout.getVisibility() == View.VISIBLE && lstAppSuspiciousError != null) {
            n += lstAppSuspiciousError.size();
        }
        if (devices_error_layout_1.getVisibility() == View.VISIBLE) {
            n += 1;
        }
        if (devices_error_layout_2.getVisibility() == View.VISIBLE) {
            n += 1;
        }

        if (n == 0 && mSummarySuspiciousCount > 0) {
            n = mSummarySuspiciousCount;
        }
        return n;
    }

    public void updateData() {
        llVirus.setVisibility(View.VISIBLE);
        findViewById(R.id.tv_resolve_all).setVisibility(View.GONE);
        llDangerous.setVisibility(View.GONE);

        bindScanResultSummary();

        int total = computeHeadlineIssueCount();
        boolean hasDeviceWarning = devices_error_layout_1.getVisibility() == View.VISIBLE
                || devices_error_layout_2.getVisibility() == View.VISIBLE;
        boolean hasSignCard = sign_error_layout.getVisibility() == View.VISIBLE;
        boolean allClear = lstAppVirus.isEmpty() && mSummarySuspiciousCount == 0 && !hasDeviceWarning && !hasSignCard;

        if (allClear) {
            mShowingAllClearResult = true;
            llBackground.setBackgroundResource(R.drawable.bg_antivirus_success_gradient);
            tvAntivirusHeroTitle.setText(R.string.antivirus_hero_clear);
            tvTotalIssues.setText(R.string.antivirus_subtitle_all_clear);
            flAntivirusHeroIcon.setBackgroundResource(R.drawable.bg_antivirus_icon_success_soft);
            imAntivirusHero.setImageResource(R.drawable.ic_antivirus_success_badge);
            tvScanResultTitle.setText(R.string.antivirus_all_clear_card_title);
            tvCheckVirus.setVisibility(View.GONE);
            tvAntivirusContinue.setVisibility(View.VISIBLE);
        } else {
            mShowingAllClearResult = false;
            llBackground.setBackgroundColor(getResources().getColor(R.color.color_f66051));
            tvAntivirusHeroTitle.setText(R.string.in_danger);
            tvTotalIssues.setText(getString(R.string.issues_found, String.valueOf(total)));
            flAntivirusHeroIcon.setBackgroundResource(R.drawable.bg_antivirus_icon_soft);
            imAntivirusHero.setImageResource(R.drawable.ic_antivirus_scan_hero);
            tvScanResultTitle.setText(R.string.antivirus_scan_result_title);
            tvCheckVirus.setVisibility(View.VISIBLE);
            tvAntivirusContinue.setVisibility(View.GONE);
        }
    }

    @Override
    public void onBackPressed() {

//        if (!isScanningComplete){
//           showExitDialog(this);
//        } else {
            if(getSupportFragmentManager().getBackStackEntryCount() > 0){
                super.onBackPressed();
            } else {
                if (mShowingAllClearResult) {
                    openScreenResult(Config.FUNCTION.ANTIVIRUS);
                }
                MainActivity.setCanMainFullShow(true);
                super.onBackPressed();
            }
//        }
    }

    public void showExitDialog(Activity activity){
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setMessage(activity.getString(R.string.coirm_to_exit));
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
                updateData();
                startResolve--;
                if (startResolve >= 0)
                    uninstall(startResolve);
            }
        }
    }
}
