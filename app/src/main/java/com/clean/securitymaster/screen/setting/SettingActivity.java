package com.clean.securitymaster.screen.setting;

import android.app.Activity;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;

import com.applovin.sdk.AppLovinCmpError;
import com.applovin.sdk.AppLovinCmpService;
import com.applovin.sdk.AppLovinSdk;
import com.applovin.sdk.AppLovinSdkConfiguration;
import com.clean.securitymaster.R;
import com.clean.securitymaster.lock.activities.setting.LockSettingLockActivity;
import com.clean.securitymaster.lock.services.BackgroundManager;
import com.clean.securitymaster.lock.services.LockService;
import com.clean.securitymaster.pro.BillCommon;
import com.clean.securitymaster.pro.ProActivity;
import com.clean.securitymaster.screen.BaseActivity;
import com.clean.securitymaster.screen.notDissturb.NotDissturbActivity;
//import com.clean.securitymaster.service.ServiceManager;
import com.clean.securitymaster.utils.AlarmUtils;
import com.clean.securitymaster.utils.PreferenceUtils;
import com.clean.securitymaster.utils.Toolbox;
import com.google.android.gms.oss.licenses.OssLicensesMenuActivity;

import java.util.Random;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class SettingActivity extends BaseActivity {

    @BindView(R.id.im_back_toolbar)
    ImageView imBack;
    @BindView(R.id.tv_toolbar)
    TextView tvToolbar;
    @BindView(R.id.sw_uninstall_scan)
    SwitchCompat swUninstall;
//    @BindView(R.id.sw_install_scan)
//    SwitchCompat swInstall;
//    @BindView(R.id.sw_phone_boost)
//    SwitchCompat swPhoneBoost;
//    @BindView(R.id.sw_cpu_cooler)
//    SwitchCompat swCpuCooler;
//    @BindView(R.id.sw_battery_save)
//    SwitchCompat swBatterySave;
    @BindView(R.id.sw_protection_real_time)
    SwitchCompat swProtectRealTime;
    @BindView(R.id.sw_notificaiton_toggle)
    SwitchCompat swNotificationToggle;
    @BindView(R.id.tv_time_junk_remind)
    TextView tvTimeRemind;
    @BindView(R.id.tv_time_dnd)
    TextView tvTimeDnd;

    public static void startMe(Activity activity){
        Intent intent = new Intent();
        intent.setClass(activity, SettingActivity.class);
        activity.startActivity(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        ButterKnife.bind(this);
        initView();
        initData();
    }

    private void initView() {
//        if(PreferenceUtils.isJunkAuto()){
//            tvTimeRemind.setVisibility(View.VISIBLE);
//        } else {
//            tvTimeRemind.setVisibility(View.GONE);
//        }
        imBack.setVisibility(View.VISIBLE);
        imBack.setColorFilter(getResources().getColor(R.color.color_222222), PorterDuff.Mode.SRC_IN);
        tvToolbar.setText(getString(R.string.settings));
        tvToolbar.setTextColor(getResources().getColor(R.color.color_222222));
        switch (PreferenceUtils.getTimeRemindJunkFile()) {
            case 0:
                tvTimeRemind.setText(getString(R.string.never_reminder));
                break;
            case 1:
                tvTimeRemind.setText(getString(R.string.every_day));
                break;
            case 3:
                tvTimeRemind.setText(getString(R.string.every_3days));
                break;
            case 7:
                tvTimeRemind.setText(getString(R.string.every_7days));
                break;
        }


        AppLovinSdkConfiguration appLovinSdkConfiguration = AppLovinSdk.getInstance( this ).getConfiguration();

        if(appLovinSdkConfiguration.getConsentFlowUserGeography() == AppLovinSdkConfiguration.ConsentFlowUserGeography.GDPR){
            findViewById(R.id.ll_manage_privacy).setVisibility(View.VISIBLE);
        }
    }

    public void initData() {
//        swUninstall.setChecked(PreferenceUtils.isScanUninstaillApk());
//        swInstall.setChecked(PreferenceUtils.isScanInstaillApk());
        swProtectRealTime.setChecked(PreferenceUtils.isProtectionRealTime());
        swNotificationToggle.setChecked(PreferenceUtils.isShowHideNotificationManager());
        /**/
//        swPhoneBoost.setChecked(PreferenceUtils.getTimeAlarmPhoneBoost() != 0);
//        swCpuCooler.setChecked(PreferenceUtils.getTimeAlarmCpuCooler() != 0);
//        swBatterySave.setChecked(PreferenceUtils.getTimeAlarmBatterySave() != 0);
    }

    @Override
    public void onResume() {
        super.onResume();
        tvTimeDnd.setText(Toolbox.intTimeOff(PreferenceUtils.getDNDStart()) + " - " + Toolbox.intTimeOn(PreferenceUtils.getDNDEnd()));
    }

    @OnClick({R.id.ll_ignore_list, R.id.ll_junk_reminder, R.id.ll_dissturb
            , R.id.sw_protection_real_time, R.id.sw_notificaiton_toggle
            , R.id.ll_manage_privacy, R.id.privacy_url, R.id.premium_version
            , R.id.ll_opensource_licenses_1, R.id.ll_opensource_licenses})
    void click(View mView) {
        switch (mView.getId()) {
            case R.id.ll_opensource_licenses_1:
                startActivity(new Intent(this, OssLicensesMenuActivity.class));
                break;
            case R.id.ll_opensource_licenses:
                LicenseActivity.startMe(this);
                break;
//            case R.id.ll_create_shortcut:
//                Toolbox.creatShorCutNormal(this);
//                break;
//            case R.id.ll_app_protected:
//                openIgnoreScreen();
//                break;
            case R.id.ll_ignore_list:
                openWhileListVirusSceen();
                break;
            case R.id.sw_uninstall_scan:
                if (PreferenceUtils.isScanUninstaillApk()) {
                    PreferenceUtils.setScanUninstaillApk(false);
                } else {
                    swUninstall.setChecked(false);
                    try {
                        askPermissionStorage(() -> {
                            PreferenceUtils.setScanUninstaillApk(true);
                            swUninstall.setChecked(true);
                            return null;
                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                break;
//            case R.id.sw_install_scan:
//                if (PreferenceUtils.isScanInstaillApk()) {
//                    PreferenceUtils.setScaninstaillApk(false);
//                } else {
//                    swInstall.setChecked(false);
//                    try {
//                        askPermissionStorage(() -> {
//                            PreferenceUtils.setScaninstaillApk(true);
//                            swInstall.setChecked(true);
//                            return null;
//                        });
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
//                }
//                break;
            case R.id.sw_protection_real_time:
                if(!BillCommon.isProVersion()){
                    ProActivity.startMe(this);
                    return;
                }
                if (PreferenceUtils.isProtectionRealTime()) {
                    PreferenceUtils.setProtectionRealTime(false);
                } else {
                    swProtectRealTime.setChecked(false);
                    try {
//                        checkdrawPermission(() -> {
                            askPermissionStorage(() -> {
                                swProtectRealTime.setChecked(true);
                                PreferenceUtils.setProtectionRealTime(true);
                                return null;
                            });
//                            return null;
//                        });
                    } catch (Exception e) {

                    }
                }
                break;
            case R.id.sw_notificaiton_toggle:
                if (LockService.getInstance() != null) {
                    if (!PreferenceUtils.isShowHideNotificationManager()) {
//                        LockService.getInstance().setRestartService(false);
//                        LockService.getInstance().onDestroy();
                        PreferenceUtils.setShowHideNotificationManager(true);
                    } else {
//                        LockService.getInstance().deleteViewNotifi();
                        PreferenceUtils.setShowHideNotificationManager(false);
                    }
                    BackgroundManager.getInstance().init(this).stopService(LockService.class);
                    BackgroundManager.getInstance().init(this).startService(LockService.class);
//                    Intent mIntent = new Intent(this, LockService.class);
//                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//                        ContextCompat.startForegroundService(this, mIntent);
//                    } else {
//                        startService(new Intent(this, LockService.class));
//                    }
                }
                break;
//            case R.id.sw_phone_boost:
//                if (swPhoneBoost.isChecked()) {
//                    long time = new Random().nextInt(30) * 60 * 1000;
//                    PreferenceUtils.setTimeAlarmPhoneBoost(time);
//                    AlarmUtils.setAlarm(this, AlarmUtils.ALARM_PHONE_BOOOST, time);
//                } else {
//                    PreferenceUtils.setTimeAlarmPhoneBoost(0);
//                    AlarmUtils.cancel(this, AlarmUtils.ALARM_PHONE_BOOOST);
//                }
//                break;
//            case R.id.sw_cpu_cooler:
//                if (swCpuCooler.isChecked()) {
//                    long time = new Random().nextInt(30) * 60 * 1000;
//                    PreferenceUtils.setTimeAlarmCpuCooler(time);
//                    AlarmUtils.setAlarm(this, AlarmUtils.ALARM_PHONE_CPU_COOLER, time);
//                } else {
//                    PreferenceUtils.setTimeAlarmCpuCooler(0);
//                    AlarmUtils.cancel(this, AlarmUtils.ALARM_PHONE_CPU_COOLER);
//                }
//                break;
//            case R.id.sw_battery_save:
//                if (swBatterySave.isChecked()) {
//                    long time = new Random().nextInt(30) * 60 * 1000;
//                    PreferenceUtils.setTimeAlarmBatterySave(time);
//                    AlarmUtils.setAlarm(this, AlarmUtils.ALARM_PHONE_BATTERY_SAVE, time);
//                } else {
//                    PreferenceUtils.setTimeAlarmBatterySave(0);
//                    AlarmUtils.cancel(this, AlarmUtils.ALARM_PHONE_BATTERY_SAVE);
//                }
//                break;
            case R.id.ll_junk_reminder:
                selectTimeJunkFile();
                break;
            case R.id.ll_dissturb:
                startActivity(new Intent(this, NotDissturbActivity.class));
                break;
            case R.id.premium_version:
                ProActivity.startMe(this);
                break;
            case R.id.ll_manage_privacy:
                AppLovinCmpService cmpService = AppLovinSdk.getInstance( this ).getCmpService();
                cmpService.showCmpForExistingUser(this, new AppLovinCmpService.OnCompletedListener() {
                    @Override
                    public void onCompleted(@Nullable AppLovinCmpError appLovinCmpError) {

                    }
                });
                break;
            case R.id.privacy_url:
                String url = "https://sites.google.com/view/oneappmobile/home";
                Intent urlIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(urlIntent);
                break;
        }
    }

    public void selectTimeJunkFile() {
        AlertDialog.Builder builderSingle = new AlertDialog.Builder(this);
        builderSingle.setTitle(getString(R.string.junk_reminder_frequency));
        final ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1);
        arrayAdapter.add(getString(R.string.every_day));
        arrayAdapter.add(getString(R.string.every_3days));
        arrayAdapter.add(getString(R.string.every_7days));
        arrayAdapter.add(getString(R.string.never_reminder));

        builderSingle.setAdapter(arrayAdapter, (dialog, which) -> {
            String strName = arrayAdapter.getItem(which);
            tvTimeRemind.setText(strName);
            if (which == 0) {
                PreferenceUtils.setTimeRemindJunkFile(1);
            } else if (which == 1) {
                PreferenceUtils.setTimeRemindJunkFile(3);
            } else if (which == 2) {
                PreferenceUtils.setTimeRemindJunkFile(7);
            } else if (which == 3) {
                PreferenceUtils.setTimeRemindJunkFile(0);
            }
            if (PreferenceUtils.getTimeRemindJunkFile() != 0) {
                AlarmUtils.setAlarm(this, AlarmUtils.ALARM_PHONE_JUNK_FILE, Toolbox.getTimeAlarmJunkFile(true));
            } else {
                AlarmUtils.cancel(this, AlarmUtils.ALARM_PHONE_JUNK_FILE);
            }
        });
        builderSingle.show();
    }
}
