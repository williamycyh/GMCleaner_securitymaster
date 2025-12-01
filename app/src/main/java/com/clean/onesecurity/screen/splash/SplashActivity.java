package com.clean.onesecurity.screen.splash;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;

import androidx.annotation.Nullable;

import com.airbnb.lottie.LottieAnimationView;
import com.clean.onesecurity.OneSecurityApp;
import com.clean.onesecurity.lock.utils.SpUtil;
import com.clean.onesecurity.rereads.InterstitialAdPool;
import com.clean.onesecurity.rereads.MyCommon;
import com.clean.onesecurity.rereads.NativeCacheHelper;
import com.clean.onesecurity.rereads.RewardVideoAdManager;
import com.clean.onesecurity.rate.AdmobHelp;
import com.clean.onesecurity.R;
import com.clean.onesecurity.screen.BaseActivity;
import com.clean.onesecurity.screen.main.MainActivity;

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

    private void startScanAnimation() {
        LottieAnimationView animationScan = findViewById(R.id.load_scan);
        animationScan.setMaxFrame(140);
        animationScan.setMinFrame(20);
        animationScan.playAnimation();
    }


    private void initView() {
        View agreelayout = findViewById(R.id.agree_layout);
        View already_agreed_layout = findViewById(R.id.already_agreed_layout);

        boolean isAgreed = SpUtil.getInstance().getBoolean("splash_agree", false);
        if(isAgreed){
            already_agreed_layout.setVisibility(View.VISIBLE);
            agreelayout.setVisibility(View.GONE);

            agreelayout.post(() -> startScanAnimation());
            agreelayout.setVisibility(View.INVISIBLE);
            //  YoYo.with(Techniques.SlideInUp).duration(2000).playOn(tvContent);
            new Handler().postDelayed(() -> {
                Intent mIntent = new Intent(SplashActivity.this, MainActivity.class);
                OneSecurityApp.getInstance().getSplashOpenAdManager().canShowOpenAdOnMain = true;
                mIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(mIntent);
                finish();
            }, 4000);

        } else {
            already_agreed_layout.setVisibility(View.GONE);
            agreelayout.setVisibility(View.VISIBLE);

            findViewById(R.id.privacy).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    String url = "https://sites.google.com/view/oneappmobile/home";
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
