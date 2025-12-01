package com.clean.onesecurity.screen.main;

import android.app.AlertDialog;
import android.app.ComponentCaller;
import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.clean.onesecurity.OneSecurityApp;
import com.clean.onesecurity.pro.BillCommon;
import com.clean.onesecurity.pro.ProActivity;
import com.clean.onesecurity.receiver.ScanWorker;
import com.clean.onesecurity.rereads.ASharePreferenceUtils;
import com.clean.onesecurity.rereads.AdUnit;
import com.clean.onesecurity.rereads.InterstitialAdPool;
//import com.clean.onesecurity.service.ServiceManager;
import com.clean.onesecurity.screen.antivirus.ScanAppInstallActivityTrustWithAd;
import com.clean.onesecurity.screen.antivirus.ScanAppUninstallActivityWithAd;
import com.clean.onesecurity.screen.main.personal.FragmentPersional;
import com.clean.onesecurity.screen.main.tool.FragmentTool;
import com.clean.onesecurity.screen.setting.SettingActivity;
import com.clean.onesecurity.utils.ShortcutIconHelper;
import com.clean.onesecurity.rate.Rate;
import com.clean.onesecurity.R;
import com.clean.onesecurity.adapter.CustomFragmentPagerAdapter;
import com.clean.onesecurity.listener.ObserverPartener.ObserverInterface;
import com.clean.onesecurity.listener.ObserverPartener.ObserverUtils;
import com.clean.onesecurity.listener.ObserverPartener.eventModel.EvbCheckLoadAds;
import com.clean.onesecurity.listener.ObserverPartener.eventModel.EvbOpenFunc;
import com.clean.onesecurity.screen.BaseActivity;
import com.clean.onesecurity.screen.ExitActivity;
import com.clean.onesecurity.screen.main.home.FragmentMainPage;
import com.clean.onesecurity.service.NotificationUtil;
//import com.clean.onesecurity.service.ServiceManager;
import com.clean.onesecurity.utils.Config;
import com.clean.onesecurity.ui.widget.CustomViewPager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import butterknife.BindView;
import butterknife.ButterKnife;

import static com.clean.onesecurity.rereads.MyCommon.appCon;

public class MainActivity extends BaseActivity implements ObserverInterface {
    public static final String MAIN_FROM_TAG = "from";
    public static final int MAIN_FROM_UNKNOWN = -1;
    public static final int MAIN_FROM_UNINSTALL_NOTIFY = 10;
    public static final int MAIN_FROM_ININSTALL_NOTIFY = 11;

    int mfrom = MAIN_FROM_UNKNOWN;

    @BindView(R.id.bottom_control_view)
    BottomNavigationView mBottomNavigationView;
    @BindView(R.id.tv_toolbar)
    TextView tvTitleToolbar;
    @BindView(R.id.viewpager_home)
    CustomViewPager mViewPagerHome;

    private boolean doubleBackToExitPressedOnce = false;
    private CustomFragmentPagerAdapter mCustomFragmentPagerAdapter;
    private boolean loadAdsNative = true;
    private FragmentMainPage mFragmentHome;

    public boolean isLoadAdsNative() {
        return loadAdsNative;
    }

    private boolean firstCreate = true;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        firstCreate = true;
        setContentView(R.layout.activity_main);
        ButterKnife.bind(this);
        ObserverUtils.getInstance().registerObserver(this);

//        NativeAdPool.load(this, AdUnit.ADUNIT_NATIVE_2);
        InterstitialAdPool.loadBackFullscreen(this);
        InterstitialAdPool.loadScanFullscreen(this);

        initView();
        initData();
        initControl();
        ShortcutIconHelper.shortcutCreate(this);
        showDialog();

        startNotifyAlertShow();
        ScanWorker.AppInitializer.scheduleVirusJunkScan(this);
    }

    @Override
    public void onNewIntent(@NonNull Intent intent, @NonNull ComponentCaller caller) {
        super.onNewIntent(intent, caller);
        initControl();
    }

    private void initView() {
        View toolback = findViewById(R.id.im_back_toolbar);
        if(toolback != null){
            toolback.setVisibility(View.GONE);
        }
        View settingsView = findViewById(R.id.id_settings);
        if(settingsView != null){
            settingsView.setVisibility(View.VISIBLE);
            settingsView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    SettingActivity.startMe(MainActivity.this);
                }
            });
        }

        mCustomFragmentPagerAdapter = new CustomFragmentPagerAdapter(getSupportFragmentManager());
        mFragmentHome = FragmentMainPage.getInstance();
        mCustomFragmentPagerAdapter.addFragment(mFragmentHome, getString(R.string.title_home));
        mCustomFragmentPagerAdapter.addFragment(FragmentTool.getInstance(), getString(R.string.title_tool));
        mCustomFragmentPagerAdapter.addFragment(FragmentPersional.getInstance(), getString(R.string.title_persional_1));
        mViewPagerHome.setPagingEnabled(true);
        mViewPagerHome.setOffscreenPageLimit(mCustomFragmentPagerAdapter.getCount());
        mViewPagerHome.setAdapter(mCustomFragmentPagerAdapter);

        tvTitleToolbar.setTextSize(20);
        mViewPagerHome.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            }

            @Override
            public void onPageSelected(int position) {
                Fragment fragment = mCustomFragmentPagerAdapter.getItem(position);
                if(fragment instanceof FragmentMainPage){
                    ((FragmentMainPage) fragment).onPageVisible();
                } else if (fragment instanceof FragmentTool) {
                    ((FragmentTool) fragment).onPageVisible();
                } else if(fragment instanceof FragmentPersional){
                    ((FragmentPersional) fragment).onPageVisible();
                }
            }

            @Override
            public void onPageScrollStateChanged(int state) {
            }
        });
    }

//    private void proDialog(){
//        boolean got = BillCommon.getInstance().dataGotSuccess();
//        if(got){
//            proVersionDialog();
//        }
//        else {
//            tvTitleToolbar.postDelayed(new Runnable() {
//                @Override
//                public void run() {
//                    proVersionDialog();
//                }
//            }, 1000);
//        }
//    }

    AlertDialog proDialog = null;
    private boolean proVersionDialog(){
        if(proDialog != null && proDialog.isShowing()){
            return false;
        }
        boolean got = BillCommon.getInstance().dataGotSuccess();
        if(!got){
            return false;
        }
        boolean showed = ASharePreferenceUtils.getBoolean(this, "pro_dialog_showed", false);
        if(showed){
            return false;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        View view = LayoutInflater.from(this).inflate(R.layout.pro_dialog, null);
        builder.setView(view);
//        builder.setIcon(R.drawable.pro_version_icon);
//        builder.setTitle(getString(R.string.premium_version));

//        builder.setMessage(getString(R.string.pro_desc_dialog));
        builder.setCancelable(false);

        view.findViewById(R.id.sub_dialog_cancel).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                InterstitialAdPool.showBackFullscreen(shown -> {
                }, MainActivity.this);

                proDialog.dismiss();
            }
        });
        view.findViewById(R.id.sub_dialog_now).setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View view) {
                ProActivity.startMe(MainActivity.this);
                proDialog.dismiss();
            }
        });
        proDialog = builder.create();
        proDialog.show();
        ASharePreferenceUtils.putBoolean(this, "pro_dialog_showed", true);
        return true;
    }
    private void initData() {
        mBottomNavigationView.setOnNavigationItemSelectedListener(menuItem -> {
            switch (menuItem.getItemId()) {
                case R.id.navigation_home:
                    tvTitleToolbar.setText(getString(R.string.app_name));
                    mViewPagerHome.setCurrentItem(0);
                    return true;
                case R.id.navigation_tools:
                    tvTitleToolbar.setText(getString(R.string.title_tool));
                    mViewPagerHome.setCurrentItem(1);
                    return true;
                case R.id.navigation_persional:
                    tvTitleToolbar.setText("");
                    mViewPagerHome.setCurrentItem(2);
                    return true;
            }
            return false;
        });
        mBottomNavigationView.setSelectedItemId(R.id.navigation_home);

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if(requestCode == 100){
            startLockservice(false);
        }
    }

    public boolean toOtherPage = false;
    private void initControl() {
        toOtherPage = false;
        int openOtherPage = getIntent().getIntExtra(Config.DATA_OPEN_OTHER, 0);

        Config.FUNCTION mFunction = Config.getFunctionById(getIntent().getIntExtra(Config.DATA_OPEN_RESULT, 0));
        if(openOtherPage > 0){
            toOtherPage = true;
            if(openOtherPage == Config.DATA_OPEN_OTHER_INSTALL_AD){
                String pkgName = getIntent().getStringExtra(Config.PKG_RECERVER_DATA);
                Intent resultIntent = new Intent(this, ScanAppInstallActivityTrustWithAd.class);
                resultIntent.putExtra(Config.PKG_RECERVER_DATA, pkgName);
                startActivity(resultIntent);
            } else if(openOtherPage == Config.DATA_OPEN_OTHER_UNINSTALL_AD){
                String pkgName = getIntent().getStringExtra(Config.PKG_RECERVER_DATA);
                Intent resultIntent = new Intent(this, ScanAppUninstallActivityWithAd.class);
                resultIntent.putExtra(Config.PKG_RECERVER_DATA, pkgName);
                startActivity(resultIntent);
            }
        } else if (mFunction != null) {
            toOtherPage = true;
            loadAdsNative = false;
            openScreenResult(mFunction);
        } else {
            Config.FUNCTION mFunctionService = Config.getFunctionById(getIntent().getIntExtra(Config.DATA_OPEN_FUNCTION, 0));
            if (mFunctionService != null) {
//                for (Config.FUNCTION item : Config.LST_TOOL_CLEAN) {
//                    if (item == mFunctionService) {
//                        mBottomNavigationView.setSelectedItemId(R.id.navigation_tools);
//                        break;
//                    }
//                }
//                for (Config.FUNCTION item : Config.LST_TOOL_SECURITY) {
//                    if (item == mFunctionService) {
//                        mBottomNavigationView.setSelectedItemId(R.id.navigation_tools);
//                        break;
//                    }
//                }
                toOtherPage = true;
                loadAdsNative = false;
                openScreenFunction(mFunctionService);
            } else {
                int idFunc = getIntent().getIntExtra(Config.ALARM_OPEN_FUNTION, 0);
                Config.FUNCTION mFunctionAlarm = Config.getFunctionById(idFunc);
                if (mFunctionAlarm != null) {
                    toOtherPage = true;
                    loadAdsNative = false;
                    openScreenFunction(mFunctionAlarm);
                    if (mFunctionAlarm == Config.FUNCTION.JUNK_FILES) {
                        NotificationUtil.getInstance().cancelNotificationClean(NotificationUtil.ID_NOTIFICATTION_JUNK_FILE);
                    }
                } else {
                    boolean isResultDeepClean = getIntent().getBooleanExtra(Config.REUSLT_DEEP_CLEAN_DATA, false);
                    if (isResultDeepClean) {
                        mBottomNavigationView.setSelectedItemId(R.id.navigation_tools);
                        loadAdsNative = false;
                        toOtherPage = true;
                        openScreenResult(Config.FUNCTION.DEEP_CLEAN);
                    }
                }
            }
        }
    }

    private void judgeShowAd(){
        mfrom = getIntent().getIntExtra(MAIN_FROM_TAG, MAIN_FROM_UNKNOWN);
        if(mfrom == MAIN_FROM_UNINSTALL_NOTIFY || mfrom == MAIN_FROM_ININSTALL_NOTIFY){
            canMainFullShow = true;
        }
    }

    //首页onresume显示的一个ad标识
    public static boolean canMainFullShow = false;
    public static void setCanMainFullShow(boolean show){
        canMainFullShow = show;
    }
    @Override
    protected void onResume() {
        super.onResume();

        //show main ad
        if(canMainFullShow){
            InterstitialAdPool.showBackFullscreen(shown -> {
            }, this);
            canMainFullShow = false;
        }
//        if(!NativeAdPool.isReady(AdUnit.ADUNIT_NATIVE_2)){
//            NativeAdPool.load(this, AdUnit.ADUNIT_NATIVE_2);
//        }

        firstCreate = false;
    }

    private void showDialog(){

        boolean showpro = proVersionDialog();
        if(!showpro){
            showOpenAd();
        }
    }

    Dialog trustDialog;
    private boolean showTrustLookDialog(){
        if(trustDialog != null && trustDialog.isShowing()){
            return true;
        }
        if(appCon.trust_dialog == 2){
            return false;
        }
        boolean showed = ASharePreferenceUtils.getBoolean(this, "trust_dialog_agreed", false);
        if(showed){
            return false;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.trustlook_dialog, null);
        builder.setView(view);

        builder.setCancelable(false);
        view.findViewById(R.id.privacy_open).setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View view) {
                String url = "https://sites.google.com/view/oneappmobile/home";
                Intent urlIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(urlIntent);
            }
        });

        view.findViewById(R.id.trust_deny).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                trustDialog.dismiss();
                finish();
            }
        });
        view.findViewById(R.id.trust_agree).setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View view) {
                trustDialog.dismiss();
                ASharePreferenceUtils.putBoolean(MainActivity.this, "trust_dialog_agreed", true);
            }
        });
        trustDialog = builder.create();
        trustDialog.show();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        canMainFullShow = false;
        ObserverUtils.getInstance().removeObserver(this);
    }

    @Override
    public void notifyAction(Object action) {
        if (action instanceof EvbOpenFunc) {
            openScreenFunction(((EvbOpenFunc) action).mFunction);
        } else if (action instanceof EvbCheckLoadAds) {
//            loadAdsNative = true;
//            if (mFragmentHome != null)
//                mFragmentHome.loadAds();
        }
    }

    @Override
    public void onBackPressed() {
        if (mViewPagerHome.getCurrentItem() != 0) {
            mBottomNavigationView.setSelectedItemId(R.id.navigation_home);
            return;
        }
        Rate.Show(this, new Rate.OnResult() {
            @Override
            public void callActionAfter() {
                ExitActivity.exitApplicationAndRemoveFromRecent(MainActivity.this);
            }
        });
    }

    public void showOpenAd(){
        if(OneSecurityApp.getInstance().getSplashOpenAdManager().canShowOpenAdOnMain){
            if(InterstitialAdPool.isReady(AdUnit.ADUNIT_FULLSCREEN_BACK)){
                InterstitialAdPool.show(AdUnit.ADUNIT_FULLSCREEN_BACK, shown -> {
                }, this, false);
            } else {
                OneSecurityApp.getInstance().getSplashOpenAdManager().showOpenAd();
            }
        }
    }
}
