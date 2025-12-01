package com.clean.onesecurity.screen.main.home;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;

import com.clean.onesecurity.pro.ProActivity;
import com.clean.onesecurity.rereads.MyCommon;
import com.clean.onesecurity.rereads.NativeCacheHelper;
import com.clean.onesecurity.screen.BaseFragment;
import com.clean.onesecurity.R;
import com.clean.onesecurity.ui.widget.circleprogress.ColorfulRingProgressView;
import com.clean.onesecurity.utils.AppUtil;
import com.clean.onesecurity.utils.Config;
import com.clean.onesecurity.utils.SDCardInfo;
import com.clean.onesecurity.utils.StorageUtil;

import java.util.Timer;
import java.util.TimerTask;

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

    @BindView(R.id.crpv_memory)
    ColorfulRingProgressView memoryCircle;
    private InfoViewHolder memoryViewholder;

    @BindView(R.id.crpv_storage)
    ColorfulRingProgressView storeageCircle;
    private InfoViewHolder storeageViewholder;

    @BindView(R.id.main_native_framelayout)
    FrameLayout main_native_framelayout;

    @BindView(R.id.native_ad_layout)
    FrameLayout native_ad_layout;


//    @BindView(R.id.crpv_cpu)
//    ColorfulRingProgressView cpuCircle;
//    @BindView(R.id.main_info_tv)
//    TextView main_info_tv;
    @BindView(R.id.card_deep_clean_two)
    View deepCleanView;

    @BindView(R.id.card_applock)
    View cardApplock;

    @BindView(R.id.card_file_vault)
    View cardFileVault;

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

        View view = inflater.inflate(R.layout.fragment_main_page, container, false);
        ButterKnife.bind(this, view);
        mContext = getActivity();
        initViewHolder(view);
//        getTempC();
        initSwitch(sw_protection_real_time,  tools_real_time_view,
                sw_automatic_junk,  tools_junk_view,
                sw_lock_apps,  tools_applock_view);
        return view;
    }

    private void initViewHolder(View view){
        memoryViewholder = new InfoViewHolder();
        getInfoView(view.findViewById(R.id.memory_info), memoryViewholder);
        memoryViewholder.unit.setText("%");

        storeageViewholder = new InfoViewHolder();
        getInfoView(view.findViewById(R.id.storage_info), storeageViewholder);
        storeageViewholder.percent_num.setTextSize(56);
        storeageViewholder.capacity_num.setVisibility(View.VISIBLE);
        storeageViewholder.unit.setText("%");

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
            if(cardApplock != null){
                View icon = cardApplock.findViewById(R.id.pro_icon);
                icon.setVisibility(View.VISIBLE);
            }
            if(cardFileVault != null){
                View icon = cardFileVault.findViewById(R.id.pro_icon);
                icon.setVisibility(View.VISIBLE);
            }
        }
    }

    private void getInfoView(View view, InfoViewHolder infoViewHolder){
        infoViewHolder.capacity_num = (TextView) view.findViewById(R.id.capacity_num);
        infoViewHolder.percent_num = (TextView) view.findViewById(R.id.percent_num);
        infoViewHolder.type_name = (TextView) view.findViewById(R.id.type_name);
        infoViewHolder.unit = (TextView) view.findViewById(R.id.info_unit);
    }

    @Override
    public void onResume() {
        super.onResume();

        fillData();
        loadNative();
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

    }

    public void onPageVisible(){
        loadNative();
    }

//    MyCommon myCommon = new MyCommon();
    private void loadNative(){
        if(main_native_framelayout != null && main_native_framelayout.getChildCount() <= 0){
//            if(getActivity() != null){
//                myCommon.loadBigNative(getActivity(), main_native_framelayout, native_ad_layout, MyCommon.getNativeUnit());
//            }
            NativeCacheHelper.bindMainNativePage(getActivity(), main_native_framelayout, new NativeCacheHelper.NativeAdCallback() {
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
        }
    }

    private void fillData() {
        memoryTimer = null;
        storageTimer = null;
        cpuTimer = null;
        memoryTimer = new Timer();
        storageTimer = new Timer();
        cpuTimer = new Timer();

        long l = AppUtil.getAvailMemory(mContext);
        long y = AppUtil.getTotalMemory(mContext);
        final float x = (((y - l) / (float) y) * 100);
        memoryViewholder.type_name.setText(getResources().getString(R.string.main_circle_memory));
//        memoryViewholder.capacity_num.setText(StorageUtil.convertStorage(y - l) + "/" + StorageUtil.convertStorage(y));
        memoryCircle.setPercent(1);
        memoryViewholder.percent_num.setText("1");
        memoryTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                if(getActivity() == null || getActivity().isFinishing()){
                    return;
                }
                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if(getActivity() == null || getActivity().isFinishing()){
                            return;
                        }
                        if (memoryCircle.getPercent() >= (int) x) {
                            memoryTimer.cancel();
                        } else {
                            float temp = memoryCircle.getPercent() + 1;
                            memoryCircle.setPercent(temp);
                            memoryViewholder.percent_num.setText(""+(int)temp);
                        }
                    }
                });
            }
        }, 30, 20);

        SDCardInfo mSDCardInfo = StorageUtil.getSDCardInfo();
        SDCardInfo mSystemInfo = StorageUtil.getSystemSpaceInfo(mContext);

        long nAvailaBlock;
        long TotalBlocks;
        if (mSDCardInfo != null) {
            nAvailaBlock = mSDCardInfo.free + mSystemInfo.free;
            TotalBlocks = mSDCardInfo.total + mSystemInfo.total;
        } else {
            nAvailaBlock = mSystemInfo.free;
            TotalBlocks = mSystemInfo.total;
        }

        final double percentStore = (((TotalBlocks - nAvailaBlock) / (double) TotalBlocks) * 100);
        storeageViewholder.type_name.setText(getResources().getString(R.string.main_circle_storage));
        storeageViewholder.capacity_num.setText(StorageUtil.convertStorage(TotalBlocks - nAvailaBlock) + "/" + StorageUtil.convertStorage(TotalBlocks));
        storeageCircle.setPercent(1);
        storeageViewholder.percent_num.setText("1");

        storageTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                if(getActivity() == null || getActivity().isFinishing()){
                    return;
                }
                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if(getActivity() == null || getActivity().isFinishing()){
                            return;
                        }
                        if (storeageCircle.getPercent() >= (int) percentStore) {
                            storageTimer.cancel();
                        } else {
                            int storePer = (int) storeageCircle.getPercent() + 1;
                            storeageCircle.setPercent(storePer);
                            storeageViewholder.percent_num.setText(""+storePer);
                        }

                    }
                });
            }
        }, 30, 20);


//        cpuViewholder.percent_num.setText("1");
//        cpuCircle.setPercent(1);
//        cpuViewholder.type_name.setText(getResources().getString(R.string.main_circle_cpu));
//        cpuTimer.schedule(new TimerTask() {
//            @Override
//            public void run() {
//                getActivity().runOnUiThread(new Runnable() {
//                    @Override
//                    public void run() {
//                        if(cpuCircle.getPercent() >= tempC){
//                            cpuTimer.cancel();
//                        } else {
//                            int cpuPer = (int) cpuCircle.getPercent() + 1;
//                            cpuCircle.setPercent(cpuPer);
//                            cpuViewholder.percent_num.setText(""+cpuPer);
//                        }
//                    }
//                });
//            }
//        }, 30, 20);


//        main_info_tv.setText(getString(R.string.cumulative_clean_str, StorageUtil.convertStorage(SpHelper.getInstance().getCleanSum())));
    }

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


    @OnClick({R.id.pro_card})
    void openProV(){
        ProActivity.startMe(getActivity());
    }


    @OnClick({R.id.card_applock})
    void cardApplock() {
        openScreenFunction(Config.FUNCTION.APP_LOCK);
    }

    @OnClick({R.id.card_wifi})
    void cardWifi() {
        openScreenFunction(Config.FUNCTION.WIFI_SAFE);
    }

    @OnClick({R.id.card_notification_manager, R.id.card_notification})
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
        openScreenFunction(Config.FUNCTION.DEEP_CLEAN);
    }

    @OnClick({R.id.card_duplicate_photo})
    void simlarPhotoClean(){
        openScreenFunction(Config.FUNCTION.DEEP_CLEAN_PHOTO);
    }

    @OnClick({R.id.card_duplicate_video})
    void simlarVideoClean(){
        openScreenFunction(Config.FUNCTION.DEEP_CLEAN_VIDEO);
    }

//    @OnClick({R.id.card_speed_test})
//    void speedTest(){
//        openScreenFunction(Config.FUNCTION.SPEED_TEST);
//    }

    @OnClick({R.id.card_file_vault})
    void fileVault(){
        openScreenFunction(Config.FUNCTION.FILE_VAULT);
    }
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


    @BindView(R.id.sw_protection_real_time)
    SwitchCompat sw_protection_real_time;
    @BindView(R.id.tools_real_time_view)
    View tools_real_time_view;

    @BindView(R.id.sw_automatic_junk)
    SwitchCompat sw_automatic_junk;
    @BindView(R.id.tools_junk_view)
    View tools_junk_view;

    @BindView(R.id.ad_free_exp)
    SwitchCompat sw_lock_apps;
    @BindView(R.id.tools_adfree_view)
    View tools_applock_view;


}
