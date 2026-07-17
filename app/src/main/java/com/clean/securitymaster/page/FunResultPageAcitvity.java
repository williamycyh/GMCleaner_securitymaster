package com.clean.securitymaster.page;

import android.animation.Animator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.RecyclerView;

import com.clean.securitymaster.ads.InterstitialAdPool;
import com.clean.securitymaster.ads.MyCommon;
import com.clean.securitymaster.ads.NativeCacheHelper;
import com.airbnb.lottie.LottieAnimationView;
import com.clean.securitymaster.SecurityMasterApp;
import com.clean.securitymaster.R;
import com.clean.securitymaster.myadapter.FunctionAdapter;
import com.clean.securitymaster.observer.ObserverPartener.ObserverUtils;
import com.clean.securitymaster.observer.ObserverPartener.eventModel.EvbCheckLoadAds;
import com.clean.securitymaster.observer.ObserverPartener.eventModel.EvbOnResumeAct;
import com.clean.securitymaster.observer.ObserverPartener.eventModel.EvbOpenFunc;
import com.clean.securitymaster.page.main.MainActivity;
import com.clean.securitymaster.utils.Config;
import com.clean.securitymaster.utils.PreferenceUtils;
import com.daimajia.androidanimations.library.Techniques;
import com.daimajia.androidanimations.library.YoYo;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class FunResultPageAcitvity extends BaseActivity {

    @BindView(R.id.rcv_funtion_suggest)
    RecyclerView rcvFunctionSuggest;
    @BindView(R.id.tv_toolbar)
    TextView tvToolbar;
    @BindView(R.id.im_back_toolbar)
    ImageView imBack;
    @BindView(R.id.imgDone)
    LottieAnimationView imgDone;
//    @BindView(R.id.img_congratulations)
//    LottieAnimationView imCongratulation;
    @BindView(R.id.ll_infor)
    NestedScrollView scvInfor;
    @BindView(R.id.ll_done)
    View llDone;
    @BindView(R.id.ll_main_result)
    View llMainResut;
    @BindView(R.id.ll_background)
    View llBackground;
    @BindView(R.id.layout_padding)
    View llToolbar;
    @BindView(R.id.tv_title)
    TextView tvTitle;

    @BindView(R.id.result_native_framelayout)
    FrameLayout result_native_framelayout;

    @BindView(R.id.native_ad_layout)
    FrameLayout native_ad_layout;

    private Config.FUNCTION mFunction;
    private FunctionAdapter mFunctionAdapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen_result_page);
        ButterKnife.bind(this);
        initView();
        initData();
        loadNative();

        if (mFunction != Config.FUNCTION.ANTIVIRUS || MyCommon.canAntivirusFullAd()) {
            InterstitialAdPool.showScanFullscreen(shown -> {},
                    FunResultPageAcitvity.this);
        }
    }

//    MyCommon myCommon = new MyCommon();
    private void loadNative(){
        if(result_native_framelayout.getChildCount() <= 0){
            // 先展示 Ad Loading 占位，避免广告突然出现导致误点
            View loading = findViewById(R.id.native_ad_loading);
            native_ad_layout.setVisibility(View.VISIBLE);
            if (loading != null) {
                loading.setVisibility(View.VISIBLE);
            }
            result_native_framelayout.setVisibility(View.GONE);
            NativeCacheHelper.bindMainNativePage(this, result_native_framelayout, new NativeCacheHelper.NativeAdCallback() {
                @Override
                public void onBindSuccess() {
                    if (loading != null) {
                        loading.setVisibility(View.GONE);
                    }
                    result_native_framelayout.setVisibility(View.VISIBLE);
                    native_ad_layout.setVisibility(View.VISIBLE);
                }

                @Override
                public void onBindFail() {
                    result_native_framelayout.setVisibility(View.GONE);
                    native_ad_layout.setVisibility(View.GONE);
                }
            });
        }
    }

    private void initView() {
        llToolbar.setAlpha(0.0f);
        scvInfor.setAlpha(0.0f);
        if (getIntent() != null)
            mFunction = Config.getFunctionById(getIntent().getIntExtra(Config.DATA_OPEN_RESULT, 0));
        if (mFunction != null) {
            tvToolbar.setText(getString(mFunction.title));
            tvTitle.setText(getString(mFunction.titleResult));
            PreferenceUtils.setLastTimeUseFunction(mFunction);
        }
        imBack.setVisibility(View.VISIBLE);
        imgDone.playAnimation();
        imgDone.addAnimatorListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animation) {

            }

            @Override
            public void onAnimationEnd(Animator animation) {

                imgDone.pauseAnimation();
                llDone.setVisibility(View.GONE);
//                imCongratulation.setAnimation(mFunction != null ? mFunction.jsonResult : "restult_like.json");
//                if (mFunction != null)
//                    imCongratulation.setColorFilter(getResources().getColor(mFunction.color));
//                imCongratulation.playAnimation();
                YoYo.with(Techniques.SlideInUp).duration(1000).playOn(scvInfor);
                YoYo.with(Techniques.FadeIn).duration(1000).playOn(llBackground);
                YoYo.with(Techniques.FadeIn).duration(1000).playOn(llToolbar);

//                if(appCon.result_full_ad == 1){
//                    MyCommon.showFullScreen(ResultAcitvity.this);
//                }
            }

            @Override
            public void onAnimationCancel(Animator animation) {

            }

            @Override
            public void onAnimationRepeat(Animator animation) {

            }
        });
    }

    private void initData() {
        List<Config.FUNCTION> lstShow = new ArrayList<>();
        for (int i = 0; i < Config.LST_SUGGEST.length; i++) {
            if (PreferenceUtils.checkLastTimeUseFunction(Config.LST_SUGGEST[i]))
                if (mFunction != null) {
                    if (Config.LST_SUGGEST[i] != mFunction)
                        lstShow.add(Config.LST_SUGGEST[i]);
                } else {
                    lstShow.add(Config.LST_SUGGEST[i]);
                }
        }
        Config.FUNCTION[] lstAdapter = new Config.FUNCTION[lstShow.size()];
        for (int i = 0; i < lstShow.size(); i++) {
            lstAdapter[i] = lstShow.get(i);
        }
        mFunctionAdapter = new FunctionAdapter(lstAdapter, Config.TYPE_DISPLAY_ADAPTER.SUGGEST);
        mFunctionAdapter.setmClickItemListener(mFunction -> {
            if (SecurityMasterApp.getInstance().getActivityList().size() == 1) {
                Intent intentAct = new Intent(this, MainActivity.class);
                intentAct.putExtra(Config.DATA_OPEN_FUNCTION, mFunction.id);
                startActivity(intentAct);
            } else {
                ObserverUtils.getInstance().notifyObservers(new EvbOpenFunc(mFunction));
            }
            finish();
        });
        rcvFunctionSuggest.setAdapter(mFunctionAdapter);
        ObserverUtils.getInstance().notifyObservers(new EvbOnResumeAct());
    }

    @Override
    public void onBackPressed() {
//        if (mFunction == Config.FUNCTION.DEEP_CLEAN) {
//            ObserverUtils.getInstance().notifyObservers(new EvbOpenFunc(mFunction));
//            finish();
//        } else
        if (mFunction == null) {
//            ExitActivity.exitApplicationAndRemoveFromRecent(this);
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT); // 自动 bring to front if exists
            startActivity(intent);
            super.onBackPressed();
        } else {
            ObserverUtils.getInstance().notifyObservers(new EvbCheckLoadAds());
            super.onBackPressed();
        }
    }
}
