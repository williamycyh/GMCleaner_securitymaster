package com.clean.securitymaster.page.security;

import android.content.Intent;
import android.content.pm.IPackageStatsObserver;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.clean.securitymaster.R;
import com.clean.securitymaster.ads.InterstitialAdPool;
import com.clean.securitymaster.ads.NativeCacheHelper;
import com.clean.securitymaster.page.BaseActivity;
import com.clean.securitymaster.page.ExitActivity;
import com.clean.securitymaster.page.main.MainActivity;
import com.clean.securitymaster.service.NotificationUtil;
import com.clean.securitymaster.utils.AppLog;
import com.clean.securitymaster.utils.Config;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class NotiyScanUninstallAct extends BaseActivity {

    @BindView(R.id.ll_deleting)
    View llDeleting;
    @BindView(R.id.ll_content)
    View llContent;
    @BindView(R.id.ic_fan)
    ImageView imFan;
    @BindView(R.id.tv_content)
    TextView tvContent;

    @BindView(R.id.native_ad_layout)
    FrameLayout native_ad_layout;
    @BindView(R.id.main_native_framelayout)
    FrameLayout main_native_framelayout;

    @BindView(R.id.im_back_toolbar)
    ImageView imBackToolbar;
    @BindView(R.id.tv_toolbar)
    TextView tvToolbar;
    private String pkgName;

//    MyCommon myCommon = new MyCommon();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_noti_activiti_scan_uninstall);
        ButterKnife.bind(this);
        loadNative();
        NotificationUtil.getInstance().cancelNotificationClean(NotificationUtil.ID_NOTIFICATTION_UNINSTALL);
        initData();
//        InterstitialAdPool.loadScanFullscreen(this);
//        InterstitialAdPool.loadBackFullscreen(this);
    }

//    MyCommon myCommon = new MyCommon();
    private void loadNative(){
        imBackToolbar.setVisibility(View.VISIBLE);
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

    private void initData() {
        pkgName = getIntent().getStringExtra(Config.PKG_RECERVER_DATA);
        String txt = "<b>" + pkgName + "</b>" + " " + getString(R.string.remove_app_unstall);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            tvContent.setText(Html.fromHtml(txt, Html.FROM_HTML_MODE_COMPACT));
        } else {
            tvContent.setText(Html.fromHtml(txt));
        }

        View clean_all_suggest = findViewById(R.id.clean_all_suggest);
        if(clean_all_suggest != null){
            clean_all_suggest.setOnClickListener(view -> {
                Intent intentAct = new Intent(this, MainActivity.class);
                intentAct.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT); // 自动 bring to front if exists
                intentAct.putExtra(Config.DATA_OPEN_FUNCTION, Config.FUNCTION.JUNK_FILES.id);
                startActivity(intentAct);

                finish();
            });
        }
    }

    @OnClick({R.id.tv_cancel, R.id.tv_clean, R.id.layout_padding})
    void click(View mView) {
        switch (mView.getId()) {
            case R.id.tv_cancel:
                ExitActivity.exitApplicationAndRemoveFromRecent(this);
                break;
            case R.id.tv_clean:
                cleanCache(pkgName);
                llDeleting.setVisibility(View.VISIBLE);
                llContent.setVisibility(View.GONE);
                RotateAnimation rotate = new RotateAnimation(0, 360, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
                rotate.setDuration(400);
                rotate.setFillAfter(true);
                rotate.setRepeatCount(Animation.INFINITE);
                rotate.setInterpolator(new LinearInterpolator());
                imFan.startAnimation(rotate);
                new Handler().postDelayed(() -> {
                    openScreenResult(null);
                    finish();
                }, 2000);
                break;
        }
    }

    public void cleanCache(String pkgName) {
        PackageManager mPackageManager = getPackageManager();
        try {
            Method mGetfreeStorage = getPackageManager().getClass().getMethod(
                    "freeStorage", String.class, IPackageStatsObserver.class);
            long desiredFreeStorage = 8 * 1024 * 1024 * 1024; // Request for 8GB of free space
            mGetfreeStorage.invoke(mPackageManager, pkgName, desiredFreeStorage, null);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            AppLog.e("Failed to invoke freeStorage for uninstall cleanup(ad page)", e);
        }
    }

    @Override
    public void onBackPressed() {
        MainActivity.setCanMainFullShow(true);

        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT); // 自动 bring to front if exists
        startActivity(intent);

        super.onBackPressed();
    }
}
