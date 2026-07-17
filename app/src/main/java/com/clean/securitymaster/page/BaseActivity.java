package com.clean.securitymaster.page;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.clean.securitymaster.SecurityMasterApp;
import com.clean.securitymaster.R;
//import com.clean.securitymaster.lock.activities.lock.GestureUnlockLockActivity;
import com.clean.securitymaster.securitylock.services.AppService;
import com.clean.securitymaster.utils.BillUtils;
import com.clean.securitymaster.ads.NativeCacheHelper;
import com.clean.securitymaster.dialog.dialog.DialogAskPermission;
import com.clean.securitymaster.ads.MyCommon;
import com.clean.securitymaster.page.security.AntivirusSecurityActivity;
import com.clean.securitymaster.page.security.AppPermissionCheckActivity;
import com.clean.securitymaster.page.security.BatteryInfoActivity;
import com.clean.securitymaster.page.notification.NotiCleanActivity;
import com.clean.securitymaster.page.notification.NotiCleanGuideActivity;
import com.clean.securitymaster.page.notification.NotiCleanSettingActivity;
import com.clean.securitymaster.page.clean.JunkCleanActivity;
//import com.clean.securitymaster.screen.phoneboost.PhoneBoostActivity;
import com.clean.securitymaster.service.NotificationListener;
import com.clean.securitymaster.utils.Config;
import com.clean.securitymaster.utils.PreferenceUtils;
import com.clean.securitymaster.utils.AppLog;
import com.clean.securitymaster.utils.SystemUtil;
import com.clean.securitymaster.utils.Toolbox;
import com.clean.securitymaster.securitylock.uiact.main.FirstLockPageActivity;
import com.cleanmaster.duplicatefile.DuMainActivity;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;


public class BaseActivity extends AppCompatActivity {

    private ImageView imBackToolbar;
    private View loPanel;
    private List<Callable<Void>> callables = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SecurityMasterApp.getInstance().doForCreate(this);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        SecurityMasterApp.getInstance().doForFinish(this);
    }

    public final void clear() {
        super.finish();
    }

    @Override
    public void setContentView(int layoutResID) {
        super.setContentView(layoutResID);
        imBackToolbar = findViewById(R.id.im_back_toolbar);
        loPanel = findViewById(R.id.layout_padding);
        if (loPanel != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP && Toolbox.getHeightStatusBar(this) > 0) {
                loPanel.setPadding(0, Toolbox.getHeightStatusBar(this), 0, 0);
            }
            Toolbox.setStatusBarHomeTransparent(this);
        }
        initControl();
        initProToolbarEntry();
    }

    /** 带 section_toolbar 的页面：非 Pro 时显示右上角 Pro 图标 */
    private void initProToolbarEntry() {
        View proView = findViewById(R.id.id_go_pro);
        if (proView == null) {
            return;
        }
        if (BillUtils.isProVersion()) {
            proView.setVisibility(View.GONE);
        } else {
            proView.setVisibility(View.VISIBLE);
            proView.setOnClickListener(v ->
                    com.clean.securitymaster.pro.PurchaseActivity.startMe(BaseActivity.this));
        }
    }

    private void initControl() {
        if (imBackToolbar != null)
            imBackToolbar.setOnClickListener(v -> onBackPressed());
    }

    public void openScreenFunction(Config.FUNCTION mFunction) {

        switch (mFunction) {
            case JUNK_FILES:
                try {
                    askPermissionUsageSetting(() -> {
                        askPermissionStorage(() -> {
                            JunkCleanActivity.startActivityWithData(BaseActivity.this);
                            return null;
                        });
                        return null;
                    });
                } catch (Exception e) {

                }
                break;
            case ANTIVIRUS:
                try {
                    askPermissionStorage(() -> {
                        startActivity(new Intent(this, AntivirusSecurityActivity.class));
                        return null;
                    });
                } catch (Exception e) {
                    startActivity(new Intent(this, AntivirusSecurityActivity.class));
                }
                break;


            case APP_LOCK:
                try {
                    checkdrawPermission(() -> {
                        askPermissionUsageSetting(() -> {
                            if(!BillUtils.isProVersion()){
                                startActivity(new Intent(this, FirstLockPageActivity.class));
                            } else {
                                startActivity(new Intent(this, FirstLockPageActivity.class));
                            }
                            return null;
                        });
                        return null;
                    });
                    PreferenceUtils.setFunNotifyShowTime(System.currentTimeMillis(), "applock");
                } catch (Exception e) {
                    startActivity(new Intent(this, FirstLockPageActivity.class));
                }
                break;
            case DEEP_CLEAN:
                try{
                    askPermissionStorage(() -> {
//                        if(!BillCommon.isProVersion()
//                                && MyCommon.isLockFunction()
//                                && !RewardVideoAdManager.getInstance().areAllFeaturesUnlocked()
//                                && RewardVideoAdManager.getInstance().isReady()){
//                            RewardVideoAdManager.getInstance().tryAccessPremiumFeature(BaseActivity.this, new RewardVideoAdManager.AdUnlockListener() {
//                                @Override
//                                public void onFunctionUnlocked(boolean allFeaturesUnlocked) {
//                                    startDeepFun(0);
//                                }
//                                @Override
//                                public void onAdFailedToLoad() {
//                                    startDeepFun(0);
//                                }
//                            });
//                        } else {
//                            startDeepFun(0);
//                        }
                        startDeepFun(0);
                        PreferenceUtils.setFunNotifyShowTime(System.currentTimeMillis(), "deepclean");
                        return null;
                    });
                }catch (Exception e){
                    Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                }
                break;
            case DEEP_CLEAN_PHOTO:
                try{
                    askPermissionStorage(() -> {
                        startDeepFun(5);
                        PreferenceUtils.setFunNotifyShowTime(System.currentTimeMillis(), "similarphoto");
                        return null;
                    });
                }catch (Exception e){
                }
                break;
            case DEEP_CLEAN_VIDEO:
                try{
                    askPermissionStorage(() -> {
                        startDeepFun(6);
                        return null;
                    });
                }catch (Exception e){
                }
                break;

            case APP_UNINSTALL:
                try {
                    askPermissionUsageSetting(() -> {
                        startActivity(new Intent(this, UninstallAppActivity.class));
                        PreferenceUtils.setFunNotifyShowTime(System.currentTimeMillis(), "appmanager");
                        return null;
                    });
                } catch (Exception e) {
                    startActivity(new Intent(this, UninstallAppActivity.class));
                }

                break;
            case WIFI_SAFE:
                try {
                    askPermissionLocationFine(() -> {
                        startActivity(new Intent(this, WifiCheckActivity.class));
                        PreferenceUtils.setFunNotifyShowTime(System.currentTimeMillis(), "wifi");
                        return null;
                    });
                } catch (Exception e) {
                    startActivity(new Intent(this, WifiCheckActivity.class));
                }

                break;
//            case GAME_BOOSTER_MAIN:
//            case GAME_BOOSTER:
//                startActivity(new Intent(this, GameBoostActivity.class));
//                break;
            case NOTIFICATION_MANAGER:
                if (PreferenceUtils.isFirstUsedFunction(mFunction)) {
                    startActivity(new Intent(this, NotiCleanGuideActivity.class));
                } else {
                    try {
                        askPermissionNotificaitonSetting(() -> {
                            if (NotificationListener.getInstance() != null) {
                                if (NotificationListener.getInstance().getLstSave().isEmpty()) {
                                    startActivity(new Intent(BaseActivity.this, NotiCleanSettingActivity.class));
                                } else {
                                    startActivity(new Intent(BaseActivity.this, NotiCleanActivity.class));
                                }
                            } else {
                                startActivity(new Intent(BaseActivity.this, NotiCleanSettingActivity.class));
                            }
                            PreferenceUtils.setFunNotifyShowTime(System.currentTimeMillis(), "notimanage");
                            return null;
                        });
                    } catch (Exception e) {
                        AppLog.e("Failed to open notification manager", e);
                    }
                }
                break;
            case APP_PERMISSION_CHECK:
                try {
                    AppPermissionCheckActivity.startActivity(this);
                    PreferenceUtils.setFunNotifyShowTime(System.currentTimeMillis(), "apppermissioncheck");
                } catch (Exception e) {
                    AppLog.e("Failed to open app permission check", e);
                }
                break;
            case BATTERY_INFO:
                try {
                    BatteryInfoActivity.startActivity(this);
                    PreferenceUtils.setFunNotifyShowTime(System.currentTimeMillis(), "batteryinfo");
                } catch (Exception e) {
                    AppLog.e("Failed to open battery info", e);
                }
                break;
//            case HARASSMENT_FILLTER:
//                break;
//            case SPEEND_PROTECTOR:
//                break;
//            case PAYMENT_SAFE:
//                break;
//            case FILE_MOVE:
//                break;
//            case SPEED_TEST:
//                if(MyCommon.appCon.speed_test == 5){
//                    if(!BillCommon.isProVersion()){
//                        ProActivity.startMe(this);
//                        return;
//                    }
//                    SpeedMainActivity.startMe(this);
//                }
//                break;
        }
    }

    public void openIgnoreScreen() {
        ChooseAppActivity.openSelectAppScreen(this, ChooseAppActivity.TYPE_SCREEN.IGNORE);
    }

    public void openWhileListVirusSceen() {
        ChooseAppActivity.openSelectAppScreen(this, ChooseAppActivity.TYPE_SCREEN.WHILE_LIST_VIRUS);
    }

    public void openScreenResult(Config.FUNCTION mFunction) {
        Intent mIntent = new Intent(this, FunResultPageAcitvity.class);
        if (mFunction != null)
            mIntent.putExtra(Config.DATA_OPEN_RESULT, mFunction.id);
        startActivity(mIntent);
    }

    public void startDeepFun(int type){
        DuMainActivity.startMe(this, type, new DuMainActivity.iBackInterface() {
            @Override
            public void showFullscreen() {
                com.clean.securitymaster.page.main.MainActivity.setCanMainFullShow(true);
            }

            @Override
            public void onLoadNative(Activity activity, FrameLayout containner, FrameLayout containerParent) {
                // 先展示 Ad Loading 占位，避免广告突然出现导致误点
                View loading = containerParent.findViewById(R.id.native_ad_loading);
                containerParent.setVisibility(View.VISIBLE);
                if (loading != null) {
                    loading.setVisibility(View.VISIBLE);
                }
                containner.setVisibility(View.GONE);
                NativeCacheHelper.bindNativeFunctionPage(activity, containner, new NativeCacheHelper.NativeAdCallback() {
                    @Override
                    public void onBindSuccess() {
                        if (loading != null) {
                            loading.setVisibility(View.GONE);
                        }
                        containner.setVisibility(View.VISIBLE);
                        containerParent.setVisibility(View.VISIBLE);
                    }

                    @Override
                    public void onBindFail() {
                        containner.setVisibility(View.GONE);
                        containerParent.setVisibility(View.GONE);
                    }
                });
            }

            @Override
            public void startResult() {
                openScreenResult(Config.FUNCTION.DEEP_CLEAN);
            }
        });

    }

    public void askPermissionStorage(Callable<Void> callable) throws Exception {
        this.callables.clear();
        this.callables.add(callable);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // 先判断有没有权限
            if (Environment.isExternalStorageManager()) {
                callable.call();
            } else {
                DialogAskPermission.getInstance(Manifest.permission.READ_EXTERNAL_STORAGE, () -> {
                    try {
                        Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                        intent.setData(Uri.parse("package:" + getPackageName()));
                        startActivityForResult(intent, Config.MY_PERMISSIONS_REQUEST_STORAGE);
                    } catch (Exception e) {
                        try {
                            Intent intent = new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
                            startActivityForResult(intent, Config.MY_PERMISSIONS_REQUEST_STORAGE);
                        } catch (Exception ignore) {
                        }
                    }
                    GuildPerTranActivity.openActivityGuildPermission(this, Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                }).show(getSupportFragmentManager(), DialogAskPermission.class.getName());

            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                    || ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                DialogAskPermission.getInstance(Manifest.permission.READ_EXTERNAL_STORAGE, () -> {
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.READ_EXTERNAL_STORAGE
                                    , Manifest.permission.WRITE_EXTERNAL_STORAGE}, Config.MY_PERMISSIONS_REQUEST_STORAGE);
                }).show(getSupportFragmentManager(), DialogAskPermission.class.getName());
            } else {
                callable.call();
            }
        } else {
            callable.call();
        }
    }

    public void askPermissionUsageSetting(Callable<Void> callable) throws Exception {
        this.callables.clear();
        this.callables.add(callable);
        if ((Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) && !SystemUtil.isUsageAccessAllowed(this)) {
            DialogAskPermission.getInstance(Settings.ACTION_USAGE_ACCESS_SETTINGS, () -> {
                startActivityForResult(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS), Config.PERMISSIONS_USAGE);
                GuildPerTranActivity.openActivityGuildPermission(this, Settings.ACTION_USAGE_ACCESS_SETTINGS);
            }).show(getSupportFragmentManager(), DialogAskPermission.class.getName());
        } else {
            callable.call();
        }
    }

//    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
//    public void askPermissionNotification(Callable<Void> callable) throws Exception {
//
//        this.callables.clear();
//        this.callables.add(callable);
//        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
//            DialogAskPermission.getInstance(Manifest.permission.POST_NOTIFICATIONS, () -> {
//                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
//            }).show(getSupportFragmentManager(), DialogAskPermission.class.getName());
//        } else {
//            callable.call();
//        }
//    }

    public void askPermissionLocationFine(Callable<Void> callable) throws Exception {

        this.callables.clear();
        this.callables.add(callable);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            DialogAskPermission.getInstance(Manifest.permission.ACCESS_FINE_LOCATION, () -> {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, 100);
            }).show(getSupportFragmentManager(), DialogAskPermission.class.getName());
        } else {
            callable.call();
        }

//        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
//            // TODO: Consider calling
//            //    ActivityCompat#requestPermissions
//            // here to request the missing permissions, and then overriding
//            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
//            //                                          int[] grantResults)
//            // to handle the case where the user grants the permission. See the documentation
//            // for ActivityCompat#requestPermissions for more details.
//            return;
//        }
    }

    public void askPermissionWriteSetting(Callable<Void> callable) throws Exception {
        this.callables.clear();
        this.callables.add(callable);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.System.canWrite(this)) {
            DialogAskPermission.getInstance(Settings.ACTION_MANAGE_WRITE_SETTINGS, () -> {
                Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivityForResult(intent, Config.PERMISSIONS_WRITE_SETTINGS);
                GuildPerTranActivity.openActivityGuildPermission(this, Settings.ACTION_MANAGE_WRITE_SETTINGS);
            }).show(getSupportFragmentManager(), DialogAskPermission.class.getName());
        } else {
            callable.call();
        }
    }

    public void askPermissionNotificaitonSetting(Callable<Void> callable) throws Exception {
        this.callables.clear();
        this.callables.add(callable);
        if ((Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) && !SystemUtil.isNotificationListenerEnabled(this)) {
            DialogAskPermission.getInstance(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS, () -> {
                startActivityForResult(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS), Config.PERMISSIONS_NOTIFICATION_LISTENER);
                GuildPerTranActivity.openActivityGuildPermission(this, Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);
            }).show(getSupportFragmentManager(), DialogAskPermission.class.getName());
        } else {
            callable.call();
        }
    }

    public void checkdrawPermission(Callable<Void> callable) throws Exception {
        this.callables.clear();
        this.callables.add(callable);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            DialogAskPermission.getInstance(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, () -> {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivityForResult(intent, Config.PERMISSIONS_DRAW_APPICATION);
                GuildPerTranActivity.openActivityGuildPermission(this, Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
            }).show(getSupportFragmentManager(), DialogAskPermission.class.getName());
        } else {
            callable.call();
        }
    }

    public void requestDetectHome() {
        DialogAskPermission.getInstance(Settings.ACTION_ACCESSIBILITY_SETTINGS, () -> {
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            GuildPerTranActivity.openActivityGuildPermission(this, Settings.ACTION_ACCESSIBILITY_SETTINGS);
        }).show(getSupportFragmentManager(), DialogAskPermission.class.getName());
    }

    public void openSettingApplication(String packageName) {
        Intent intent = new Intent();
        intent.setAction(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.parse("package:" + packageName));
        startActivity(intent);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {
            case Config.PERMISSIONS_DRAW_APPICATION:
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Settings.canDrawOverlays(this))
                    callListener();
                break;
            case Config.PERMISSIONS_USAGE:
                if (SystemUtil.isUsageAccessAllowed(this)) {
                    callListener();
                }
                break;
            case Config.PERMISSIONS_NOTIFICATION_LISTENER:
                if (SystemUtil.isNotificationListenerEnabled(this))
                    callListener();
                break;
            case Config.PERMISSIONS_WRITE_SETTINGS:
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Settings.System.canWrite(this))
                    callListener();
                break;
        }
    }

    public void callListener() {
        for (Callable callable : callables) {
            try {
                callable.call();
            } catch (Exception e) {
                AppLog.e("Permission callback execution failed", e);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        switch (requestCode) {
            case Config.MY_PERMISSIONS_REQUEST_CLEAN_CACHE:
            case Config.MY_PERMISSIONS_REQUEST_STORAGE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    for (Callable callable : callables) {
                        try {
                            callable.call();
                        } catch (Exception e) {
                            AppLog.e("Permission request callback failed", e);
                        }
                    }
                    callables.clear();
                }
                break;
        }
    }

    public void addFragmentWithTag(Fragment targetFragment, String tag) {
        FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
        ft.setCustomAnimations(R.anim.pull_in_right, R.anim.push_out_left, R.anim.pull_in_left, R.anim.push_out_right);
        if (targetFragment != null) {
            ft.addToBackStack(null);
            ft.add(R.id.layout_fragment, targetFragment, tag).commitAllowingStateLoss();
        }
    }


    public boolean startNotifyAlertShow(){
        startLockservice(true);
        return true;

//        boolean agreed = ASharePreferenceUtils.getBoolean(this, "dialog_notificatioin_agreed", false);
//        if(agreed){
//            startLockservice(true);
//            return false;
//        }
//
//        boolean showed = ASharePreferenceUtils.getBoolean(this, "dialog_notificatioin_showed", false);
//        if(showed){
//            return false;
//        }
//        AlertDialog.Builder builder = new AlertDialog.Builder(this);
//        LayoutInflater inflater = getLayoutInflater();
//        View mView = inflater.inflate(R.layout.dialog_notificatioin_ask_permission, null);
//        builder.setView(mView);
//        builder.setCancelable(true);
//        AlertDialog dialog = builder.create();
//        dialog.show();
//
////        View deny = mView.findViewById(R.id.tv_action_deny);
////        if(deny != null){
////            deny.setOnClickListener(v -> {
////                dialog.dismiss();
////            });
////        }
////        if(forceShow){
////            deny.setVisibility(View.GONE);
////        }
//        View agree = mView.findViewById(R.id.tv_action_agree);
//        if(agree != null){
//            agree.setOnClickListener(v -> {
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//                    ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
//                }
//                ASharePreferenceUtils.putBoolean(this, "dialog_notificatioin_agreed", true);
//                startLockservice(true);
//                dialog.dismiss();
//            });
//        }
//        ASharePreferenceUtils.putBoolean(this, "dialog_notificatioin_showed", true);
//        return true;
    }

    public void startLockservice(boolean denyReqeustAgain){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            if(ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                Intent mIntent = new Intent(this, AppService.class);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    ContextCompat.startForegroundService(this, mIntent);
                } else {
                    startService(mIntent);
                }
            } else {
                if(denyReqeustAgain){
                    ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
                }
            }
        } else {
            Intent mIntent = new Intent(this, AppService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ContextCompat.startForegroundService(this, mIntent);
            } else {
                startService(mIntent);
            }
        }
    }

}

