package com.clean.securitymaster.screen.main.personal;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;

import com.clean.securitymaster.pro.BillCommon;
import com.clean.securitymaster.pro.ProActivity;
import com.clean.securitymaster.rereads.AdUnit;
import com.clean.securitymaster.rereads.MyCommon;
import com.clean.securitymaster.rereads.NativeCacheHelper;
import com.clean.securitymaster.rereads.RewardVideoAdManager;
import com.clean.securitymaster.rate.AdmobHelp;
import com.clean.securitymaster.rate.UtilsApp;
import com.clean.securitymaster.R;
import com.clean.securitymaster.screen.BaseFragment;
import com.clean.securitymaster.screen.setting.SettingActivity;
import com.clean.securitymaster.utils.PreferenceUtils;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class FragmentPersional extends BaseFragment {

    @BindView(R.id.sw_protection_real_time)
    SwitchCompat sw_protection_real_time;
    @BindView(R.id.tools_real_time_view)
    View tools_real_time_view;

    @BindView(R.id.sw_automatic_junk)
    SwitchCompat sw_automatic_junk;
    @BindView(R.id.tools_junk_view)
    View tools_junk_view;

    @BindView(R.id.ad_free_exp)
    SwitchCompat ad_free_exp;
    @BindView(R.id.tools_adfree_view)
    View tools_adfree_view;

    @BindView(R.id.btn_tools_upgrade)
    View btn_tools_upgrade;

//    @BindView(R.id.tv_header_persional)
//    TextView tvPersionalHeader;

    public static FragmentPersional getInstance() {
        FragmentPersional mFragmentPersional = new FragmentPersional();
        Bundle mBundle = new Bundle();
        mFragmentPersional.setArguments(mBundle);
        return mFragmentPersional;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View mView = inflater.inflate(R.layout.fragment_persional_new, container, false);
        ButterKnife.bind(this, mView);
        initData();
        initSwitch(sw_protection_real_time,  tools_real_time_view,
                sw_automatic_junk,  tools_junk_view,
                ad_free_exp, tools_adfree_view);
        return mView;
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        AdmobHelp.getInstance().loadBannerFragment(getActivity(), view);
    }


    @BindView(R.id.native_ad_layout)
    FrameLayout native_ad_layout;

    @BindView(R.id.main_native_framelayout)
    FrameLayout main_native_framelayout;
//    MyCommon myCommon = new MyCommon();
//    boolean hasLoadedAd = false;


    @Override
    public void onResume() {
        super.onResume();
        loadNative();
    }

    public void onPageVisible(){
        loadNative();
    }

    private void loadNative(){
        if(main_native_framelayout != null && main_native_framelayout.getChildCount() <= 0){
//             myCommon.loadBigNative(getActivity(), main_native_framelayout, native_ad_layout, AdUnit.ADUNIT_NATIVE_2);

            NativeCacheHelper.bindNativeFunctionPage(getActivity(), main_native_framelayout, new NativeCacheHelper.NativeAdCallback() {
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

    private void initData() {
        int day = (int) ((System.currentTimeMillis() - PreferenceUtils.getTimeInstallApp()) / (24 * 60 * 60 * 1000));
//        tvPersionalHeader.setText(getString(R.string.has_protected_your_phone, getString(R.string.app_name), String.valueOf(day == 0 ? 1 : day)));

        if(BillCommon.isProVersion()){
            btn_tools_upgrade.setVisibility(View.GONE);
        } else {
            btn_tools_upgrade.setVisibility(View.VISIBLE);
            btn_tools_upgrade.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
//                    ProActivity.startMe(getActivity());
                    if(getActivity() == null){
                        return;
                    }
                    RewardVideoAdManager.getInstance().showMainAdPromptDialog(getActivity());
                }
            });
        }
    }

    @OnClick({R.id.ll_settings,  R.id.ll_share, R.id.ll_rate, R.id.ll_pro_me})
    void click(View mView) {
        switch (mView.getId()) {
            case R.id.ll_pro_me:
                ProActivity.startMe(getActivity());
                break;
            case R.id.ll_settings:
                startActivity(new Intent(getActivity(), SettingActivity.class));
                break;
//            case R.id.ll_feedback:
//                UtilsApp.SendFeedBack(getActivity(),getString(com.clean.securitymaster.R.string.email_feedback),getString(com.clean.securitymaster.R.string.Title_email));
//                break;
//            case R.id.ll_game:
//                UtilsApp.OpenBrower(getActivity(),getResources().getString(R.string.link_store_more_app));
//                break;
//            case R.id.ll_like_fb:
//                UtilsApp.OpenBrower(getActivity(),getResources().getString(R.string.link_fb));
//                break;
            case R.id.ll_share:
                UtilsApp.shareApp(getActivity());
                break;
//            case R.id.ll_upgrade:
//                UtilsApp.RateApp(getActivity());
//                break;
            case R.id.ll_rate:
                UtilsApp.RateApp(getActivity());
                break;
        }
    }
}
