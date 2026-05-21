package com.clean.securitymaster.page.main;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.clean.securitymaster.R;
import com.clean.securitymaster.myadapter.FunctionAdapter;
import com.clean.securitymaster.page.BaseFragment;
import com.clean.securitymaster.pro.PurchaseActivity;
import com.clean.securitymaster.utils.AppUtil;
import com.clean.securitymaster.utils.BillUtils;
import com.clean.securitymaster.utils.AppLog;
import com.clean.securitymaster.utils.Config;
import com.clean.securitymaster.utils.SDCardInfo;
import com.clean.securitymaster.utils.StorageUtil;

import butterknife.BindView;
import butterknife.ButterKnife;

public class FragmentTool extends BaseFragment implements FunctionAdapter.ClickItemListener {

    @BindView(R.id.rcv_clean_boost)
    RecyclerView rcvCleanBoost;
    @BindView(R.id.rcv_security)
    RecyclerView rcvSecurity;

    @BindView(R.id.rcv_tools)
    RecyclerView rcv_tools;

    @BindView(R.id.tv_tools_battery)
    TextView tvToolsBattery;
    @BindView(R.id.prg_tools_battery)
    ProgressBar prgToolsBattery;
    @BindView(R.id.tv_tools_storage)
    TextView tvToolsStorage;
    @BindView(R.id.prg_tools_storage)
    ProgressBar prgToolsStorage;
    @BindView(R.id.tv_tools_ram)
    TextView tvToolsRam;
    @BindView(R.id.prg_tools_ram)
    ProgressBar prgToolsRam;


    @BindView(R.id.battery_info_layout)
    View battery_info_layout;
    @BindView(R.id.storage_info_layout)
    View storage_info_layout;
    @BindView(R.id.memory_info_layout)
    View memory_info_layout;

    @BindView(R.id.pro_layout_tools)
    View pro_layout_tools;

    private FunctionAdapter mFunctionCleanBoost;
    private FunctionAdapter mFunctionSecurity;


    public static FragmentTool getInstance() {
        FragmentTool mFragmentTool = new FragmentTool();
        Bundle mBundle = new Bundle();
        mFragmentTool.setArguments(mBundle);
        return mFragmentTool;
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View mView = inflater.inflate(R.layout.panel_tools, container, false);
        ButterKnife.bind(this, mView);
        initView();
        initData();
        initControl();
        updateSystemInfo();
        return mView;
    }

//    @BindView(R.id.native_ad_layout)
//    FrameLayout native_ad_layout;
//
//    @BindView(R.id.main_native_framelayout)
//    FrameLayout main_native_framelayout;

//    MyCommon myCommon = new MyCommon();
    public void onPageVisible(){
        loadNative();
        updateSystemInfo();
    }

    private void loadNative(){
//        if(main_native_framelayout != null && main_native_framelayout.getChildCount() <= 0){
////            myCommon.loadBigNative(getActivity(), main_native_framelayout, native_ad_layout, AdUnit.ADUNIT_NATIVE_2);
//
//            NativeCacheHelper.bindNativeFunctionPage(getActivity(), main_native_framelayout, new NativeCacheHelper.NativeAdCallback() {
//                @Override
//                public void onBindSuccess() {
//                    main_native_framelayout.setVisibility(View.VISIBLE);
//                    native_ad_layout.setVisibility(View.VISIBLE);
//                }
//
//                @Override
//                public void onBindFail() {
//                    main_native_framelayout.setVisibility(View.GONE);
//                    native_ad_layout.setVisibility(View.GONE);
//                }
//            });
//        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadNative();
        updateSystemInfo();
        updateProEntryVisibility();
    }

    private void initView() {
        updateProEntryVisibility();
        if (pro_layout_tools != null) {
            pro_layout_tools.setOnClickListener(v -> openPro());
            View upgradeBtn = pro_layout_tools.findViewById(R.id.btn_tools_upgrade);
            if (upgradeBtn != null) {
                upgradeBtn.setOnClickListener(v -> openPro());
            }
        }
    }

    private void updateProEntryVisibility() {
        if (pro_layout_tools == null) {
            return;
        }
        if (BillUtils.isProVersion()) {
            pro_layout_tools.setVisibility(View.GONE);
        } else {
            pro_layout_tools.setVisibility(View.VISIBLE);
        }
    }

    private void openPro() {
        if (getActivity() != null) {
            PurchaseActivity.startMe(getActivity());
        }
    }

    FunctionAdapter mFunctionToolsAdapter;
    private void initData() {
        int spanCount = 4; // 列数

        mFunctionSecurity = new FunctionAdapter(Config.LST_TOOL_SECURITY, Config.TYPE_DISPLAY_ADAPTER.HORIZOLTAL);
        rcvSecurity.setAdapter(mFunctionSecurity);
        GridLayoutManager securityLayoutManager = new GridLayoutManager(getContext(), spanCount);
        rcvSecurity.setLayoutManager(securityLayoutManager);

        mFunctionCleanBoost = new FunctionAdapter(Config.LST_TOOL_CLEAN, Config.TYPE_DISPLAY_ADAPTER.HORIZOLTAL);
        rcvCleanBoost.setAdapter(mFunctionCleanBoost);
        GridLayoutManager cleanLayoutManager = new GridLayoutManager(getContext(), spanCount);
        rcvCleanBoost.setLayoutManager(cleanLayoutManager);

        mFunctionToolsAdapter = new FunctionAdapter(Config.LST_TOOL_TOOLS, Config.TYPE_DISPLAY_ADAPTER.HORIZOLTAL);
        rcv_tools.setAdapter(mFunctionToolsAdapter);
        GridLayoutManager toolsLayoutManager = new GridLayoutManager(getContext(), spanCount);
        rcv_tools.setLayoutManager(toolsLayoutManager);
    }

    private void initControl() {
        mFunctionCleanBoost.setmClickItemListener(this);
        mFunctionSecurity.setmClickItemListener(this);
        mFunctionToolsAdapter.setmClickItemListener(this);

        if (battery_info_layout != null) {
            battery_info_layout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openScreenFunction(Config.FUNCTION.BATTERY_INFO);
                }
            });
        }

        if (storage_info_layout != null) {
            storage_info_layout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openScreenFunction(Config.FUNCTION.JUNK_FILES);
                }
            });
        }
        if (memory_info_layout != null) {
            memory_info_layout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openScreenFunction(Config.FUNCTION.JUNK_FILES);
                }
            });
        }
    }

    @Override
    public void itemSelected(Config.FUNCTION mFunction) {
        openScreenFunction(mFunction);
    }

    /**
     * 更新系统信息：电池、存储、RAM
     */
    private void updateSystemInfo() {
        if (getContext() == null) {
            return;
        }

        // 更新电池信息
        updateBatteryInfo();

        // 更新存储信息
        updateStorageInfo();

        // 更新RAM信息
        updateRamInfo();
    }

    /**
     * 更新电池信息
     */
    private void updateBatteryInfo() {
        if (tvToolsBattery == null || prgToolsBattery == null) {
            return;
        }

        try {
            int batteryLevel = getBatteryLevel(getContext());
            tvToolsBattery.setText(batteryLevel + "%");
            prgToolsBattery.setProgress(batteryLevel);
        } catch (Exception e) {
            AppLog.e("Failed to update battery info", e);
        }
    }

    /**
     * 获取电池电量百分比
     */
    private int getBatteryLevel(Context context) {
        try {
            Intent intent = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (intent != null) {
                int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
                if (level >= 0 && scale > 0) {
                    return (int) (((float) level / (float) scale) * 100.0f);
                }
            }
        } catch (Exception e) {
            AppLog.e("Failed to read battery level", e);
        }
        return 100;
    }

    /**
     * 更新存储信息
     */
    private void updateStorageInfo() {
        if (tvToolsStorage == null || prgToolsStorage == null) {
            return;
        }

        try {
            SDCardInfo mSDCardInfo = StorageUtil.getSDCardInfo();
            SDCardInfo mSystemInfo = StorageUtil.getSystemSpaceInfo(getContext());

            long nAvailaBlock;
            long TotalBlocks;
            if (mSDCardInfo != null) {
                nAvailaBlock = mSDCardInfo.free + mSystemInfo.free;
                TotalBlocks = mSDCardInfo.total + mSystemInfo.total;
            } else {
                nAvailaBlock = mSystemInfo.free;
                TotalBlocks = mSystemInfo.total;
            }

            long usedBlocks = TotalBlocks - nAvailaBlock;
            final double percentStore = (((double) usedBlocks / (double) TotalBlocks) * 100);

            // 格式化显示：已用 / 总计  百分比
            String usedStr = StorageUtil.convertStorage(usedBlocks);
            String totalStr = StorageUtil.convertStorage(TotalBlocks);
            tvToolsStorage.setText(usedStr + " / " + totalStr + "  " + String.format("%.0f%%", percentStore));

            prgToolsStorage.setProgress((int) percentStore);
        } catch (Exception e) {
            AppLog.e("Failed to update storage info", e);
        }
    }

    /**
     * 更新RAM信息
     */
    private void updateRamInfo() {
        if (tvToolsRam == null || prgToolsRam == null) {
            return;
        }

        try {
            long availMemory = AppUtil.getAvailMemory(getContext());
            long totalMemory = AppUtil.getTotalMemory(getContext());
            long usedMemory = totalMemory - availMemory;

            final float percentRam = (((float) usedMemory / (float) totalMemory) * 100);

            // 格式化显示：已用 / 总计  百分比
            String usedStr = StorageUtil.convertStorage(usedMemory);
            String totalStr = StorageUtil.convertStorage(totalMemory);
            tvToolsRam.setText(usedStr + " / " + totalStr + "  " + String.format("%.0f%%", percentRam));

            prgToolsRam.setProgress((int) percentRam);
        } catch (Exception e) {
            AppLog.e("Failed to update RAM info", e);
        }
    }

}
