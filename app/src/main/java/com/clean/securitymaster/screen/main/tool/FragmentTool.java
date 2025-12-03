package com.clean.securitymaster.screen.main.tool;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.clean.securitymaster.rereads.AdUnit;
import com.clean.securitymaster.rereads.MyCommon;
import com.clean.securitymaster.rereads.NativeCacheHelper;
import com.clean.securitymaster.rate.AdmobHelp;
import com.clean.securitymaster.R;
import com.clean.securitymaster.adapter.FunctionAdapter;
import com.clean.securitymaster.screen.BaseFragment;
import com.clean.securitymaster.utils.Config;

import butterknife.BindView;
import butterknife.ButterKnife;

public class FragmentTool extends BaseFragment implements FunctionAdapter.ClickItemListener {

    @BindView(R.id.rcv_clean_boost)
    RecyclerView rcvCleanBoost;
    @BindView(R.id.rcv_security)
    RecyclerView rcvSecurity;

    @BindView(R.id.rcv_tools)
    RecyclerView rcv_tools;

//    @BindView(R.id.pro_layout_tools)
//    View pro_layout_tools;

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
        AdmobHelp.getInstance().loadBannerFragment(getActivity(), view);
    }
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View mView = inflater.inflate(R.layout.fragment_tool_new, container, false);
        ButterKnife.bind(this, mView);
        initView();
        initData();
        initControl();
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
    }

    private void initView() {
//        if(BillCommon.isProVersion()){
//            pro_layout_tools.setVisibility(View.GONE);
//        } else {
//            pro_layout_tools.setVisibility(View.VISIBLE);
//            btn_tools_upgrade.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    ProActivity.startMe(getActivity());
//                }
//            });
//
//        }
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
    }

    @Override
    public void itemSelected(Config.FUNCTION mFunction) {
        openScreenFunction(mFunction);
    }

}
