package com.clean.securitymaster.screen.antivirus;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.clean.securitymaster.R;
import com.clean.securitymaster.data.TaskScanAntivirus;
import com.clean.securitymaster.model.TaskInfo;
import com.clean.securitymaster.rereads.InterstitialAdPool;
import com.clean.securitymaster.rereads.NativeCacheHelper;
import com.clean.securitymaster.screen.BaseActivity;
import com.clean.securitymaster.screen.antivirus.fragment.ListAppDangerousFragment;
import com.clean.securitymaster.screen.antivirus.fragment.ListAppSuspiciousSignFragment;
import com.clean.securitymaster.screen.antivirus.fragment.ListAppVirusFragment;
import com.clean.securitymaster.screen.main.MainActivity;
import com.clean.securitymaster.utils.Config;
import com.clean.securitymaster.ui.widget.AntivirusScanView;
import com.clean.securitymaster.utils.PreferenceUtils;
import com.daimajia.androidanimations.library.Techniques;
import com.daimajia.androidanimations.library.YoYo;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class AntivirusActivity extends BaseActivity {

    @BindView(R.id.im_back_toolbar)
    ImageView imBackToolbar;
    @BindView(R.id.tv_toolbar)
    TextView tvToolbar;
    @BindView(R.id.antivirusScanView)
    AntivirusScanView mAntivirusScanView;
    @BindView(R.id.tv_number_virus)
    TextView tvVirusNumber;
    @BindView(R.id.tv_number_dangerous)
    TextView tvDangerousNumber;
    @BindView(R.id.ll_background)
    View llBackground;
    @BindView(R.id.tv_total_issues)
    TextView tvTotalIssues;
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

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_work_antivirus);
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
        mAntivirusScanView.setVisibility(View.VISIBLE);
        mAntivirusScanView.startAnimationScan();
        isScanningComplete = false;

        new TaskScanAntivirus(this, 10, new TaskScanAntivirus.OnTaskListListener() {
            @Override
            public void OnResult(List<TaskInfo> lstDangerous, List<TaskInfo> lstVirus, List<TaskInfo> lstSignError, List<TaskInfo> lstDebuggable) {
                YoYo.with(Techniques.FadeOut).duration(1000).playOn(mAntivirusScanView);
                lstAppDangerous.clear();
                lstAppDangerous.addAll(lstDangerous);
                lstAppVirus.clear();
                lstAppVirus.addAll(lstVirus);
                tvToolbar.setVisibility(View.INVISIBLE);
                isScanningComplete = true;
                mAntivirusScanView.stopAnimationScan();
                imMenuToolbar.setVisibility(View.VISIBLE);
                PreferenceUtils.setLastAntivirusTime(System.currentTimeMillis());

                updateSignError(lstSignError);
                updateDevicesCheck();
                updateData();
//                MyCommon.showFullScreen(AntivirusActivity.this);
                InterstitialAdPool.showScanFullscreen(shown -> {},
                        AntivirusActivity.this);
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

        }).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }

    public List<TaskInfo> lstAppSuspiciousError = new ArrayList<>();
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
    }

    void updateDevicesCheck(){

        if(TaskScanAntivirus.mSecurityCheck == null || TaskScanAntivirus.mSecurityCheck.isEmpty()){
            devices_error_layout_1.setVisibility(View.GONE);
            devices_error_layout_2.setVisibility(View.GONE);
        } else {
            if(TaskScanAntivirus.mSecurityCheck.size() == 1){
                devices_error_layout_1.setVisibility(View.VISIBLE);
                // 设置标题（设备安全检测卡片不显示数量）
                tv_number_dangerous_debugable.setText(getString(R.string.device_security_detect));
                tv_dangerous_content_devices.setText(TaskScanAntivirus.mSecurityCheck.get(0).msg);

                devices_error_layout_2.setVisibility(View.GONE);
            } else {
                devices_error_layout_1.setVisibility(View.VISIBLE);
                // 设置标题
                tv_number_dangerous_debugable.setText(getString(R.string.device_security_detect));
                tv_dangerous_content_devices.setText(TaskScanAntivirus.mSecurityCheck.get(0).msg);

                devices_error_layout_2.setVisibility(View.VISIBLE);
                // 设置标题
                tv_number_dangerous_debugable_2.setText(getString(R.string.phone_security_detect));
                tv_dangerous_content_devices_2.setText(TaskScanAntivirus.mSecurityCheck.get(1).msg);
            }
        }
    }

    @OnClick({R.id.tv_check_virus, R.id.tv_check_dangerous, R.id.tv_skip_dangerous,
            R.id.tv_resolve_all, R.id.id_menu_toolbar, R.id.tv_check_dangerous_sign,
            R.id.tv_check_dangerous_devices, R.id.tv_check_dangerous_devices_2})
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
                addFragmentWithTag(ListAppVirusFragment.getInstance(), ListAppDangerousFragment.class.getName());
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
            case R.id.tv_check_dangerous_sign:
                addFragmentWithTag(ListAppSuspiciousSignFragment.getInstance(), "tv_check_dangerous_sign");
                break;
            case R.id.tv_check_dangerous_devices:
            case R.id.tv_check_dangerous_devices_2:
                Intent i = new Intent(Settings.ACTION_SETTINGS);
                startActivity(i);
                break;
        }
    }

    public void updateData() {
//        llVirus.setVisibility(lstAppVirus.isEmpty() ? View.GONE : View.VISIBLE);
        if(lstAppVirus.isEmpty()){
            findViewById(R.id.tv_resolve_all).setVisibility(View.GONE);
        }
        llDangerous.setVisibility(lstAppDangerous.isEmpty() ? View.GONE : View.VISIBLE);
        
        // 拼接数量和标题
        tvVirusNumber.setText(lstAppVirus.size() + " " + getString(R.string.virus_app));
        tvDangerousNumber.setText(lstAppDangerous.size() + " " + getString(R.string.dangerous_app));
        
        int total = lstAppVirus.size() + lstAppDangerous.size() + lstAppSuspiciousError.size();
        if (lstAppVirus.isEmpty()) {
            llBackground.setBackgroundColor(getResources().getColor(R.color.color_ffa800));
        } else {
            llBackground.setBackgroundColor(getResources().getColor(R.color.color_f66051));
        }
        tvTotalIssues.setText(getString(R.string.issues_found, String.valueOf(total)));
        if (total == 0) {
            openScreenResult(Config.FUNCTION.ANTIVIRUS);
            finish();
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
