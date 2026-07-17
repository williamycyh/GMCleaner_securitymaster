package com.clean.securitymaster.page.main;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.clean.securitymaster.ads.MyCommon;
import com.clean.securitymaster.ads.NativeCacheHelper;
import com.clean.securitymaster.page.BaseFragment;
import com.clean.securitymaster.R;
import com.clean.securitymaster.pro.PurchaseActivity;
import com.clean.securitymaster.utils.BillUtils;
import com.clean.securitymaster.utils.AppUtil;
import com.clean.securitymaster.utils.Config;
import com.clean.securitymaster.utils.PreferenceUtils;
import com.clean.securitymaster.utils.SDCardInfo;
import com.clean.securitymaster.utils.StorageUtil;

import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;


public class FragmentMainPage extends BaseFragment {

    public static FragmentMainPage getInstance() {
        FragmentMainPage mFragmentHome = new FragmentMainPage();
        Bundle mBundle = new Bundle();
        mFragmentHome.setArguments(mBundle);
        return mFragmentHome;
    }

//    @BindView(R.id.crpv_memory)
//    ColorfulRingProgressView memoryCircle;
//    private InfoViewHolder memoryViewholder;

//    @BindView(R.id.crpv_storage)
//    ColorfulRingProgressView storeageCircle;
//    private InfoViewHolder storeageViewholder;

    @BindView(R.id.main_native_framelayout)
    FrameLayout main_native_framelayout;

    @BindView(R.id.native_ad_layout)
    FrameLayout native_ad_layout;

    @BindView(R.id.tv_home_risk_title)
    TextView tvHomeRiskTitle;
    @BindView(R.id.tv_home_risk_desc)
    TextView tvHomeRiskDesc;
    @BindView(R.id.btn_one_key_check)
    Button btnOneKeyCheck;


//    @BindView(R.id.crpv_cpu)
//    ColorfulRingProgressView cpuCircle;
//    @BindView(R.id.main_info_tv)
//    TextView main_info_tv;
    @BindView(R.id.card_deep_clean_two)
    View deepCleanView;

    @BindView(R.id.card_applock)
    View cardApplock;

    @BindView(R.id.pro_card)
    View proCard;

    private InfoViewHolder cpuViewholder;

    Context mContext;

    private Timer memoryTimer;
    private Timer storageTimer;
    private Timer cpuTimer;
    private int tempC;
    public static boolean mIsTempCleaned = false;
    public static boolean mIsBatteryCleaned = false;
    private int reduceC = -1;

    static class InfoViewHolder{
        TextView percent_num;
        TextView capacity_num;
        TextView type_name;
        TextView unit;
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.panel_main, container, false);
        ButterKnife.bind(this, view);
        mContext = getActivity();
        initViewHolder(view);
//        getTempC();
        // PRO 开关区域已移除，不再初始化对应的开关视图
//        initSwitch(sw_protection_real_time,  tools_real_time_view,
//                sw_automatic_junk,  tools_junk_view,
//                sw_lock_apps,  tools_applock_view);
        updateRiskStatus();
        updateProEntryVisibility();
        return view;
    }

    private void updateProEntryVisibility() {
        if (proCard == null) {
            return;
        }
        if (BillUtils.isProVersion()) {
            proCard.setVisibility(View.GONE);
        } else {
            proCard.setVisibility(View.VISIBLE);
        }
    }

    private void initViewHolder(View view){
//        memoryViewholder = new InfoViewHolder();
//        getInfoView(view.findViewById(R.id.memory_info), memoryViewholder);
//        memoryViewholder.unit.setText("%");
//
//        storeageViewholder = new InfoViewHolder();
//        getInfoView(view.findViewById(R.id.storage_info), storeageViewholder);
//        storeageViewholder.percent_num.setTextSize(56);
//        storeageViewholder.capacity_num.setVisibility(View.VISIBLE);
//        storeageViewholder.unit.setText("%");

//        cpuViewholder = new InfoViewHolder();
//        getInfoView(view.findViewById(R.id.cpu_info), cpuViewholder);
//        cpuViewholder.unit.setText("℃");

        proFunction();
    }

    private void proFunction(){
        if(MyCommon.isLockFunction()){
//            if(deepCleanView != null){
//                View icon = deepCleanView.findViewById(R.id.pro_icon);
//                icon.setVisibility(View.VISIBLE);
//            }
//            if(cardApplock != null){
//                View icon = cardApplock.findViewById(R.id.pro_icon);
//                icon.setVisibility(View.VISIBLE);
//            }
        }
    }

    @OnClick(R.id.btn_one_key_check)
    void onOneKeyCheck(){
        // 体检入口，复用现有的病毒扫描功能
        openScreenFunction(Config.FUNCTION.ANTIVIRUS);
    }

//    private void getInfoView(View view, InfoViewHolder infoViewHolder){
//        infoViewHolder.capacity_num = (TextView) view.findViewById(R.id.capacity_num);
//        infoViewHolder.percent_num = (TextView) view.findViewById(R.id.percent_num);
//        infoViewHolder.type_name = (TextView) view.findViewById(R.id.type_name);
//        infoViewHolder.unit = (TextView) view.findViewById(R.id.info_unit);
//    }

    @Override
    public void onResume() {
        super.onResume();

//        fillData();
        loadNative();
        updateRiskStatus();
        updateProEntryVisibility();
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

    }

    public void onPageVisible(){
        loadNative();
    }

    private void loadNative(){
        if(main_native_framelayout != null && main_native_framelayout.getChildCount() <= 0){
            // 先展示 Ad Loading 占位，避免广告突然出现导致误点
            View loading = getView() != null ? getView().findViewById(R.id.native_ad_loading) : null;
            native_ad_layout.setVisibility(View.VISIBLE);
            if (loading != null) {
                loading.setVisibility(View.VISIBLE);
            }
            main_native_framelayout.setVisibility(View.GONE);
            NativeCacheHelper.bindMainNativePage(getActivity(), main_native_framelayout, new NativeCacheHelper.NativeAdCallback() {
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
    }

//    private void fillData() {
//        memoryTimer = null;
//        storageTimer = null;
//        cpuTimer = null;
//        memoryTimer = new Timer();
//        storageTimer = new Timer();
//        cpuTimer = new Timer();
//
//        long l = AppUtil.getAvailMemory(mContext);
//        long y = AppUtil.getTotalMemory(mContext);
//        final float x = (((y - l) / (float) y) * 100);
//        memoryViewholder.type_name.setText(getResources().getString(R.string.main_circle_memory));
////        memoryViewholder.capacity_num.setText(StorageUtil.convertStorage(y - l) + "/" + StorageUtil.convertStorage(y));
//        memoryCircle.setPercent(1);
//        memoryViewholder.percent_num.setText("1");
//        memoryTimer.schedule(new TimerTask() {
//            @Override
//            public void run() {
//                if(getActivity() == null || getActivity().isFinishing()){
//                    return;
//                }
//                getActivity().runOnUiThread(new Runnable() {
//                    @Override
//                    public void run() {
//                        if(getActivity() == null || getActivity().isFinishing()){
//                            return;
//                        }
//                        if (memoryCircle.getPercent() >= (int) x) {
//                            memoryTimer.cancel();
//                        } else {
//                            float temp = memoryCircle.getPercent() + 1;
//                            memoryCircle.setPercent(temp);
//                            memoryViewholder.percent_num.setText(""+(int)temp);
//                        }
//                    }
//                });
//            }
//        }, 30, 20);
//
//        SDCardInfo mSDCardInfo = StorageUtil.getSDCardInfo();
//        SDCardInfo mSystemInfo = StorageUtil.getSystemSpaceInfo(mContext);
//
//        long nAvailaBlock;
//        long TotalBlocks;
//        if (mSDCardInfo != null) {
//            nAvailaBlock = mSDCardInfo.free + mSystemInfo.free;
//            TotalBlocks = mSDCardInfo.total + mSystemInfo.total;
//        } else {
//            nAvailaBlock = mSystemInfo.free;
//            TotalBlocks = mSystemInfo.total;
//        }
//
//        final double percentStore = (((TotalBlocks - nAvailaBlock) / (double) TotalBlocks) * 100);
//        storeageViewholder.type_name.setText(getResources().getString(R.string.main_circle_storage));
//        storeageViewholder.capacity_num.setText(StorageUtil.convertStorage(TotalBlocks - nAvailaBlock) + "/" + StorageUtil.convertStorage(TotalBlocks));
//        storeageCircle.setPercent(1);
//        storeageViewholder.percent_num.setText("1");
//
//        storageTimer.schedule(new TimerTask() {
//            @Override
//            public void run() {
//                if(getActivity() == null || getActivity().isFinishing()){
//                    return;
//                }
//                getActivity().runOnUiThread(new Runnable() {
//                    @Override
//                    public void run() {
//                        if(getActivity() == null || getActivity().isFinishing()){
//                            return;
//                        }
//                        if (storeageCircle.getPercent() >= (int) percentStore) {
//                            storageTimer.cancel();
//                        } else {
//                            int storePer = (int) storeageCircle.getPercent() + 1;
//                            storeageCircle.setPercent(storePer);
//                            storeageViewholder.percent_num.setText(""+storePer);
//                        }
//
//                    }
//                });
//            }
//        }, 30, 20);


////        cpuViewholder.percent_num.setText("1");
////        cpuCircle.setPercent(1);
////        cpuViewholder.type_name.setText(getResources().getString(R.string.main_circle_cpu));
////        cpuTimer.schedule(new TimerTask() {
////            @Override
////            public void run() {
////                getActivity().runOnUiThread(new Runnable() {
////                    @Override
////                    public void run() {
////                        if(cpuCircle.getPercent() >= tempC){
////                            cpuTimer.cancel();
////                        } else {
////                            int cpuPer = (int) cpuCircle.getPercent() + 1;
////                            cpuCircle.setPercent(cpuPer);
////                            cpuViewholder.percent_num.setText(""+cpuPer);
////                        }
////                    }
////                });
////            }
////        }, 30, 20);
//
//
////        main_info_tv.setText(getString(R.string.cumulative_clean_str, StorageUtil.convertStorage(SpHelper.getInstance().getCleanSum())));
//    }

//    private void getTempC(){
//        Temperature temperature = CpuTempUtil.getInstance(getActivity()).getCpuInfo();
//        if(temperature != null && reduceC <= 0){
//            tempC = (int) temperature.mTemp;
//            if(tempC < 1 || tempC > 90){
//                Random random = new Random();
//                tempC = 3 * random.nextInt(10) + 6;
//            }
//        }
//    }

//    @OnClick({R.id.card_boost, R.id.crpv_memory})
//    void speedUp() {
//        openScreenFunction(Config.FUNCTION.PHONE_BOOST);
//    }

    @OnClick({R.id.card_antivirus})
    void antivirus(){
        openScreenFunction(Config.FUNCTION.ANTIVIRUS);
    }

    @OnClick({R.id.card_clean, R.id.crpv_storage})
    void rubbishClean() {
        openScreenFunction(Config.FUNCTION.JUNK_FILES);
    }


    @OnClick({R.id.pro_card, R.id.btn_tools_upgrade})
    void openProV() {
        if (getActivity() != null) {
            PurchaseActivity.startMe(getActivity());
        }
    }

    @OnClick({R.id.card_applock})
    void cardApplock() {
        openScreenFunction(Config.FUNCTION.APP_LOCK);
    }

    @OnClick({R.id.card_wifi})
    void cardWifi() {
        openScreenFunction(Config.FUNCTION.WIFI_SAFE);
    }

    @OnClick({R.id.card_notification})
    void cardNotification() {
        openScreenFunction(Config.FUNCTION.NOTIFICATION_MANAGER);
    }

//    @OnClick({ R.id.card_app_manager})
//    void softwareManage() {
//        openScreenFunction(Config.FUNCTION.APP_UNINSTALL);
//    }
//    @OnClick({R.id.card_data_monitor})
//    void dataMonitor(){
//        openScreenFunction(Config.FUNCTION.DATA_MONITOR);
//    }

    @OnClick({R.id.card_deep_clean_two})
    void deepClean(){
        openScreenFunction(Config.FUNCTION.APP_UNINSTALL);
    }

    @OnClick(R.id.item_more_deep_clean)
    void openMoreDeepClean() {
        openScreenFunction(Config.FUNCTION.DEEP_CLEAN);
    }

    @OnClick(R.id.item_more_permission_check)
    void openMorePermissionCheck() {
        openScreenFunction(Config.FUNCTION.APP_PERMISSION_CHECK);
    }

    @OnClick(R.id.item_more_battery_info)
    void openMoreBatteryInfo() {
        openScreenFunction(Config.FUNCTION.BATTERY_INFO);
    }

//    @OnClick({R.id.card_duplicate_photo})
//    void simlarPhotoClean(){
//        openScreenFunction(Config.FUNCTION.DEEP_CLEAN_PHOTO);
//    }
//
//    @OnClick({R.id.card_duplicate_video})
//    void simlarVideoClean(){
//        openScreenFunction(Config.FUNCTION.DEEP_CLEAN_VIDEO);
//    }

//    @OnClick({R.id.card_speed_test})
//    void speedTest(){
//        openScreenFunction(Config.FUNCTION.SPEED_TEST);
//    }

//    @OnClick({R.id.card_file_vault})
//    void fileVault(){
//        openScreenFunction(Config.FUNCTION.FILE_VAULT);
//    }
//    @OnClick(R.id.app_lock_card)
//    void appLock(){
//        openScreenFunction(Config.FUNCTION.APP_LOCK);
//    }

//    @OnClick(R.id.privacy_card)
//    void onPrivacy(){
//        String url = "https://sites.google.com/view/oneappmobile/home";
//        Intent urlIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
//        startActivity(urlIntent);
//    }

//    @OnClick(R.id.card_settings)
//    void onPrivacy(){
//        MySettingActivity.startMe(getActivity());
//    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
//        ButterKnife.reset(this);
    }

    @Override
    public void onDestroy() {
        try{
            memoryTimer.cancel();
            storageTimer.cancel();
            cpuTimer.cancel();
            mIsTempCleaned = false;
            mIsBatteryCleaned = false;
        } catch (Exception e){
        }
        super.onDestroy();
    }

    /**
     * 根据上次病毒扫描时间更新首页风险文案
     */
    private void updateRiskStatus() {
        if (tvHomeRiskTitle == null || tvHomeRiskDesc == null) {
            return;
        }

        // 默认按钮：一键体检 -> 病毒扫描
        setOneKeyAction(Config.FUNCTION.ANTIVIRUS, getString(R.string.home_one_key_check));

        long lastAnti = PreferenceUtils.getLastAntivirusTime();
        if (lastAnti <= 0) {
            tvHomeRiskTitle.setText(getString(R.string.home_risk_title));
            tvHomeRiskDesc.setText(getString(R.string.home_risk_not_scanned));
            return;
        }

        long antiDays = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - lastAnti);
        if (antiDays >= 2) {
            tvHomeRiskTitle.setText(getString(R.string.home_risk_title));
            tvHomeRiskDesc.setText(getString(R.string.home_risk_days_no_scan, antiDays));
            return;
        }

        // 病毒扫描 2 天内完成，检查垃圾清理
        long lastClean = PreferenceUtils.getLastCleanTime();
        long cleanDays = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - lastClean);
        if (lastClean <= 0 || cleanDays >= 1) {
            tvHomeRiskTitle.setText(getString(R.string.home_risk_junk_found_1));
            tvHomeRiskDesc.setText("");
            setOneKeyAction(Config.FUNCTION.JUNK_FILES, getString(R.string.home_clean_now));
            return;
        }

        // 安全状态
        tvHomeRiskTitle.setText(getString(R.string.home_safe_title));
        tvHomeRiskDesc.setText("");
    }

    /**
     * 设置底部按钮的动作与文案
     */
    private void setOneKeyAction(Config.FUNCTION function, String text) {
        if (btnOneKeyCheck == null) return;
        btnOneKeyCheck.setText(text);
        btnOneKeyCheck.setOnClickListener(v -> openScreenFunction(function));
    }
    // PRO 相关开关视图已从布局中移除，对应绑定字段删除
}
