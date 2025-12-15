package com.clean.securitymaster.page.setting;

import android.app.Activity;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.applovin.sdk.AppLovinCmpError;
import com.applovin.sdk.AppLovinCmpService;
import com.applovin.sdk.AppLovinSdk;
import com.applovin.sdk.AppLovinSdkConfiguration;
import com.clean.securitymaster.R;
import com.clean.securitymaster.page.BaseActivity;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class AppSettingActivity extends BaseActivity {

    public static void startMe(Activity activity){
        Intent intent = new Intent();
        intent.setClass(activity, AppSettingActivity.class);
        activity.startActivity(intent);
    }

    @BindView(R.id.im_back_toolbar)
    ImageView imBack;
    @BindView(R.id.tv_toolbar)
    TextView tvToolbar;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.my_activity_settings);
        ButterKnife.bind(this);
        initView();
        initData();
    }

    private void initView() {
        imBack.setVisibility(View.VISIBLE);
        imBack.setColorFilter(getResources().getColor(R.color.color_222222), PorterDuff.Mode.SRC_IN);
        tvToolbar.setText(getString(R.string.settings));
        tvToolbar.setTextColor(getResources().getColor(R.color.color_222222));

        AppLovinSdkConfiguration appLovinSdkConfiguration = AppLovinSdk.getInstance( this ).getConfiguration();

        if(appLovinSdkConfiguration.getConsentFlowUserGeography() == AppLovinSdkConfiguration.ConsentFlowUserGeography.GDPR){
            findViewById(R.id.ll_manage_privacy).setVisibility(View.VISIBLE);
        }
    }

    public void initData() {

    }


    @OnClick({R.id.ll_manage_privacy, R.id.privacy_url})
    void click(View mView) {
        switch (mView.getId()) {
//            case R.id.premium_version:
//                ProActivity.startMe(this);
//                break;
            case R.id.ll_manage_privacy:
                AppLovinCmpService cmpService = AppLovinSdk.getInstance( this ).getCmpService();
                cmpService.showCmpForExistingUser(this, new AppLovinCmpService.OnCompletedListener() {
                    @Override
                    public void onCompleted(@Nullable AppLovinCmpError appLovinCmpError) {

                    }
                });
                break;
            case R.id.privacy_url:
                String url = "https://sites.google.com/view/privasrucirymasterapp/home";
                Intent urlIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(urlIntent);
                break;
        }
    }

}
