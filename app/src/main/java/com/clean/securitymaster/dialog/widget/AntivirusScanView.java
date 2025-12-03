package com.clean.securitymaster.dialog.widget;

import android.content.Context;
import android.os.Handler;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.airbnb.lottie.LottieAnimationView;
import com.clean.securitymaster.R;
import com.clean.securitymaster.dialog.widget.circularprogressindicator.CircularProgressIndicator;
import com.daimajia.androidanimations.library.Techniques;
import com.daimajia.androidanimations.library.YoYo;

import butterknife.BindView;
import butterknife.ButterKnife;

public class AntivirusScanView extends LinearLayout {

    @BindView(R.id.tv_progress)
    TextView tvProgress;
    @BindView(R.id.tv_appname)
    TextView tvAppName;
    @BindView(R.id.tv_status)
    TextView tvStatus;
    @BindView(R.id.scan_animation)
    LottieAnimationView scanAnimation;
    @BindView(R.id.ll_virus)
    FrameLayout llVirus;
    @BindView(R.id.ll_dangerous)
    FrameLayout llDangerous;
    @BindView(R.id.progress_virus)
    CircularProgressIndicator progressVirus;
    @BindView(R.id.progress_vulnerability)
    CircularProgressIndicator progressVulnerability;
    @BindView(R.id.progress_privacy)
    CircularProgressIndicator progressPrivacy;

    // 进度分配：前30%病毒，30%-60%漏洞，60%-100%隐私
    private static final int VIRUS_PHASE_END = 30;
    private static final int VULNERABILITY_PHASE_START = 30;
    private static final int VULNERABILITY_PHASE_END = 60;
    private static final int PRIVACY_PHASE_START = 60;

    public AntivirusScanView(Context context) {
        super(context);
        initView();
    }

    public AntivirusScanView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView();
    }

    private void initView() {
        View mView = LayoutInflater.from(getContext()).inflate(R.layout.layout_animation_antivirus, this);
        ButterKnife.bind(this, mView);
        
        // 初始化进度条
        if (progressVirus != null) {
            progressVirus.setMaxProgress(100);
            progressVirus.setCurrentProgress(0);
        }
        if (progressVulnerability != null) {
            progressVulnerability.setMaxProgress(100);
            progressVulnerability.setCurrentProgress(0);
        }
        if (progressPrivacy != null) {
            progressPrivacy.setMaxProgress(100);
            progressPrivacy.setCurrentProgress(0);
        }
    }

    public void startAnimationScan() {
        if (scanAnimation != null) {
            scanAnimation.setVisibility(View.VISIBLE);
            scanAnimation.playAnimation();
        }
    }

    public void stopAnimationScan() {
        if (scanAnimation != null) {
            scanAnimation.pauseAnimation();
        }
        new Handler().postDelayed(() -> setVisibility(GONE), 1000);
    }

    public void setProgress(int progress) {
        if (tvProgress != null) {
            tvProgress.setText(progress + "%");
        }
        
        // 根据进度范围更新对应的进度条和状态文本
        if (progress <= VIRUS_PHASE_END) {
            // 前30%：病毒威胁进度 (0-100%)
            if (tvStatus != null) {
                tvStatus.setText(getContext().getString(R.string.scanning_virus) + " " + progress + "%");
            }
            double virusProgress = (progress * 100.0) / VIRUS_PHASE_END;
            if (progressVirus != null) {
                progressVirus.setCurrentProgress(virusProgress);
            }
        } else if (progress <= VULNERABILITY_PHASE_END) {
            // 30%-60%：漏洞威胁进度
            if (tvStatus != null) {
                tvStatus.setText(getContext().getString(R.string.scanning_vulnerability) + " " + progress + "%");
            }
            // 先完成病毒威胁
            if (progressVirus != null) {
                progressVirus.setCurrentProgress(100);
            }
            // 计算漏洞威胁进度 (0-100%)
            double vulnerabilityProgress = ((progress - VULNERABILITY_PHASE_START) * 100.0) / 
                    (VULNERABILITY_PHASE_END - VULNERABILITY_PHASE_START);
            if (progressVulnerability != null) {
                progressVulnerability.setCurrentProgress(vulnerabilityProgress);
            }
        } else {
            // 60%-100%：隐私威胁进度
            if (tvStatus != null) {
                tvStatus.setText(getContext().getString(R.string.scanning_privacy) + " " + progress + "%");
            }
            // 先完成病毒和漏洞威胁
            if (progressVirus != null) {
                progressVirus.setCurrentProgress(100);
            }
            if (progressVulnerability != null) {
                progressVulnerability.setCurrentProgress(100);
            }
            // 计算隐私威胁进度 (0-100%)
            double privacyProgress = ((progress - PRIVACY_PHASE_START) * 100.0) / 
                    (100 - PRIVACY_PHASE_START);
            if (progressPrivacy != null) {
                progressPrivacy.setCurrentProgress(privacyProgress);
            }
        }
    }

    public void setContent(String content) {
        if (!TextUtils.isEmpty(content) && tvAppName != null)
            tvAppName.setText(content);
    }

    public void showBgVirus() {
        if (llVirus != null && llVirus.getAlpha() == 0.0f)
            YoYo.with(Techniques.FadeIn).duration(1000).playOn(llVirus);
    }

    public void showBgDangerous() {
        if (llDangerous != null && llDangerous.getAlpha() == 0.0f)
            YoYo.with(Techniques.FadeIn).duration(1000).playOn(llDangerous);
    }
}
