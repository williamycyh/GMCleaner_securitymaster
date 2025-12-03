package com.clean.securitymaster.screen;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

import com.clean.securitymaster.R;
import com.clean.securitymaster.lock.activities.main.SplashLockActivity;
import com.clean.securitymaster.lock.base.AppConstants;
import com.clean.securitymaster.lock.utils.SpUtil;
import com.clean.securitymaster.pro.BillCommon;
import com.clean.securitymaster.pro.ProActivity;
import com.clean.securitymaster.receiver.ScanWorker;
import com.clean.securitymaster.rereads.RewardVideoAdManager;
import com.clean.securitymaster.utils.Config;
import com.clean.securitymaster.utils.PreferenceUtils;
import com.clean.securitymaster.utils.Toolbox;

public class BaseFragment extends Fragment {
    private View loPanel;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        loPanel = view.findViewById(R.id.layout_padding);
        if (loPanel != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP && Toolbox.getHeightStatusBar(getActivity()) > 0) {
                loPanel.setPadding(0, Toolbox.getHeightStatusBar(getActivity()), 0, 0);
            }
            Toolbox.setStatusBarHomeTransparent(getActivity());
        }
    }

    public void openScreenFunction(Config.FUNCTION mFunction) {
        if (getActivity() != null)
            ((BaseActivity) getActivity()).openScreenFunction(mFunction);
    }

    public void openScreenResult(Config.FUNCTION mFunction) {
        if (getActivity() != null)
            ((BaseActivity) getActivity()).openScreenResult(mFunction);
    }

    public void openScreenResult(String packageName) {
        if (getActivity() != null)
            ((BaseActivity) getActivity()).openSettingApplication(packageName);
    }

    @SuppressLint("ClickableViewAccessibility")
    public void initSwitch(SwitchCompat sw_protection_real_time, View tools_real_time_view,
                           SwitchCompat sw_automatic_junk, View tools_junk_view,
                           SwitchCompat ad_free_exp, View tools_adfree_view){

        if(BillCommon.isProVersion() || RewardVideoAdManager.getInstance().areAllFeaturesUnlocked() || RewardVideoAdManager.getInstance().areTempNoAd()){
            sw_protection_real_time.setChecked(PreferenceUtils.isProtectionRealTime());
            sw_automatic_junk.setChecked(PreferenceUtils.isJunkAuto());
            ad_free_exp.setChecked(true);

            sw_protection_real_time.setOnCheckedChangeListener((buttonView, isChecked) -> {
                PreferenceUtils.setProtectionRealTime(isChecked);
            });
            sw_automatic_junk.setOnCheckedChangeListener((buttonView, isChecked) -> {
                PreferenceUtils.setJunkAuto(isChecked);
            });

        } else {
            sw_protection_real_time.setChecked(false);
            sw_automatic_junk.setChecked(false);
            ad_free_exp.setChecked(false);

            tools_real_time_view.setOnClickListener(v -> {
                startPro();
            });
            sw_protection_real_time.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        startPro();
                    }
                    return true;
                }
            });

            tools_junk_view.setOnClickListener(v -> {
                startPro();
            });
            sw_automatic_junk.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        startPro();
                    }
                    return true;
                }
            });

            tools_adfree_view.setOnClickListener(v -> {
                ProActivity.startMe(getActivity());
            });
            ad_free_exp.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    if (event.getAction() == MotionEvent.ACTION_UP) {
                        ProActivity.startMe(getActivity());
                    }
                    return true;
                }
            });

        }
    }

    public void startPro(){
        if(getActivity() == null){
            return;
        }
        RewardVideoAdManager.getInstance().showMainAdPromptDialog(getActivity());
    }
}
