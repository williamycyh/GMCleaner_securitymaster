package com.clean.securitymaster.screen.splash;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;

import androidx.annotation.Nullable;

import com.clean.securitymaster.OneSecurityApp;
import com.clean.securitymaster.lock.utils.SpUtil;
import com.clean.securitymaster.rereads.InterstitialAdPool;
import com.clean.securitymaster.rereads.MyCommon;
import com.clean.securitymaster.rereads.NativeCacheHelper;
import com.clean.securitymaster.rereads.RewardVideoAdManager;
import com.clean.securitymaster.rate.AdmobHelp;
import com.clean.securitymaster.R;
import com.clean.securitymaster.screen.BaseActivity;
import com.clean.securitymaster.screen.main.MainActivity;

import butterknife.ButterKnife;

public class SplashActivity extends BaseActivity {

//    @BindView(R.id.tv_content)
//    TextView tvContent;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_new);
        MyCommon.fetchConfig();
        AdmobHelp.getInstance().init(this);
        ButterKnife.bind(this);
        initView();
        MyCommon.versionCheck(this);

        //preload
        NativeCacheHelper.preloadMainNative(this);

        OneSecurityApp.getInstance().getSplashOpenAdManager().loadAd();

        InterstitialAdPool.loadScanFullscreen(this);

        RewardVideoAdManager.getInstance().loadRewardedAd();
    }

    private void initView() {
        View agreelayout = findViewById(R.id.agree_layout);
        View already_agreed_layout = findViewById(R.id.already_agreed_layout);

        boolean isAgreed = SpUtil.getInstance().getBoolean("splash_agree", false);
        if(isAgreed){
            already_agreed_layout.setVisibility(View.VISIBLE);
            agreelayout.setVisibility(View.GONE);

            agreelayout.setVisibility(View.INVISIBLE);
            // 直接 1s 后跳转首页
            new Handler().postDelayed(() -> {
                Intent mIntent = new Intent(SplashActivity.this, MainActivity.class);
                OneSecurityApp.getInstance().getSplashOpenAdManager().canShowOpenAdOnMain = true;
                mIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(mIntent);
                finish();
            }, 1000);

        } else {
            already_agreed_layout.setVisibility(View.GONE);
            agreelayout.setVisibility(View.VISIBLE);

            findViewById(R.id.privacy).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    String url = "https://sites.google.com/view/tnvddown/home";
                    Intent urlIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(urlIntent);
                }
            });
            findViewById(R.id.agree_btn).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    SpUtil.getInstance().putBoolean("splash_agree", true);

                    Intent mIntent = new Intent(SplashActivity.this, MainActivity.class);
                    mIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(mIntent);

                    finish();
                }
            });
            findViewById(R.id.exit_btn).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    finish();
                }
            });
        }

    }
}
