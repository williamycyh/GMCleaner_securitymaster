package com.clean.securitymaster.securitylock.uiact.lock;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.clean.securitymaster.R;
import com.clean.securitymaster.securitylock.uiact.main.MainLockActivity;
import com.clean.securitymaster.securitylock.uiact.LockSecuSetActivity;
import com.clean.securitymaster.securitylock.base.AppConstants;
import com.clean.securitymaster.securitylock.CommLockInfoManager;
import com.clean.securitymaster.securitylock.services.AppService;
import com.clean.securitymaster.securitylock.utils.LockPatternUtils;
import com.clean.securitymaster.securitylock.utils.LockUtil;
import com.clean.securitymaster.securitylock.utils.SpUtil;
import com.clean.securitymaster.securitylock.ui.LockPatternView;
import com.clean.securitymaster.securitylock.ui.LockPatternViewPattern;
import com.clean.securitymaster.securitylock.ui.UnLockMenuPopWindow;
import com.clean.securitymaster.utils.AppLog;

import java.util.List;


/**
 * Created by xian on 2017/2/17.
 */

public class GestureUnlockLockViewManager  implements View.OnClickListener {

    public static final String FINISH_UNLOCK_THIS_APP = "finish_unlock_this_app";
    private ImageView mIconMore;
    private LockPatternView mLockPatternView;
    private ImageView mUnLockIcon, mBgLayout, mAppLogo;
    private TextView mUnLockText, mUnlockFailTip, mAppLabel;
    private RelativeLayout mUnLockLayout;
    private PackageManager packageManager;
    private String pkgName;
    private String actionFrom;
    private LockPatternUtils mLockPatternUtils;
    private int mFailedPatternAttemptsSinceLastTimeout = 0;
    private CommLockInfoManager mLockInfoManager;
    private UnLockMenuPopWindow mPopWindow;
    private LockPatternViewPattern mPatternViewPattern;
    private GestureUnlockReceiver mGestureUnlockReceiver;
    private ApplicationInfo appInfo;
    private Drawable iconDrawable;
    private String appLabel;
    @NonNull
    private Runnable mClearPatternRunnable = new Runnable() {
        public void run() {
            mLockPatternView.clearPattern();
        }
    };


    Context mContext;
    View mRootView;

    public void removeViewCallback(){
        if(mContext != null && mContext instanceof AppService){
            ((AppService) mContext).dismissLockView();
        }
    }

    public void onDestroy() {
        try {
            if (mContext != null && mGestureUnlockReceiver != null) {
                mContext.unregisterReceiver(mGestureUnlockReceiver);
            }
        } catch (Exception ignore) {
        }
    }
    public void onCreate(String pkg, String from, Context context) {
        mContext = context;
//        setContentView(getLayoutId());
        mRootView = LayoutInflater.from(context).inflate(getLayoutId(), null);
        initViews();
        initData(pkg, from);
        initAction();
    }

    public View getLockView(){
        return mRootView;
    }

    public int getLayoutId() {
        return R.layout.activity_lockgst_unlock;
    }


    protected void initViews() {
        mUnLockLayout = mRootView.findViewById(R.id.unlock_layout);
        mIconMore = mRootView.findViewById(R.id.btn_more);
        mLockPatternView = mRootView.findViewById(R.id.unlock_lock_view);
        mUnLockIcon = mRootView.findViewById(R.id.unlock_icon);
        mBgLayout = mRootView.findViewById(R.id.bg_layout);
        mUnLockText = mRootView.findViewById(R.id.unlock_text);
        mUnlockFailTip = mRootView.findViewById(R.id.unlock_fail_tip);
        mAppLogo = mRootView.findViewById(R.id.app_logo);
        mAppLabel = mRootView.findViewById(R.id.app_label);
    }


    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    protected void initData(String pkg, String from) {
        pkgName = pkg;
        actionFrom = from;
        packageManager = mContext.getPackageManager();
        mLockInfoManager = new CommLockInfoManager(mContext);
        mPopWindow = new UnLockMenuPopWindow(mContext, pkgName, true);


        initLayoutBackground();
        initLockPatternView();


        mGestureUnlockReceiver = new GestureUnlockReceiver();
        IntentFilter filter = new IntentFilter();
        //  filter.addAction(UnLockMenuPopWindow.UPDATE_LOCK_VIEW);
        filter.addAction(FINISH_UNLOCK_THIS_APP);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ 必须带 flag
            try{
                mContext.registerReceiver(mGestureUnlockReceiver, filter,Context.RECEIVER_NOT_EXPORTED);
            }catch (IllegalStateException e){
            }

        } else {
            try {
                mContext.registerReceiver(mGestureUnlockReceiver, filter);
            } catch (IllegalStateException e) {
            }
        }

    }

    private void initLayoutBackground() {
        try {
            appInfo = packageManager.getApplicationInfo(pkgName, PackageManager.GET_UNINSTALLED_PACKAGES);
            if (appInfo != null) {
                iconDrawable = packageManager.getApplicationIcon(appInfo);
                appLabel = packageManager.getApplicationLabel(appInfo).toString();
                mUnLockIcon.setImageDrawable(iconDrawable);
                mUnLockText.setText(appLabel);
                mUnlockFailTip.setText(mContext.getString(R.string.passw_estrue_tips));
                final Drawable icon = packageManager.getApplicationIcon(appInfo);
                mUnLockLayout.setBackgroundDrawable(icon);
                mUnLockLayout.getViewTreeObserver().addOnPreDrawListener(
                        new ViewTreeObserver.OnPreDrawListener() {
                            @Override
                            public boolean onPreDraw() {
                                mUnLockLayout.getViewTreeObserver().removeOnPreDrawListener(this);
                                mUnLockLayout.buildDrawingCache();
                                int width = mUnLockLayout.getWidth(), height = mUnLockLayout.getHeight();
                                if (width == 0 || height == 0) {
                                    Display display  = ((AppService)mContext).mWindowManager.getDefaultDisplay();// .getDefaultDisplay();
                                    Point size = new Point();
                                    display.getSize(size);
                                    width = size.x;
                                    height = size.y;
                                }
                                Bitmap bmp = LockUtil.drawableToBitmap(icon, width, height);
                                try {
                                    LockUtil.blur(mContext, LockUtil.big(bmp), mUnLockLayout, width, height);
                                } catch (IllegalArgumentException ignore) {

                                }
                                return true;
                            }
                        });
            }
        } catch (PackageManager.NameNotFoundException e) {
            AppLog.e("Failed to load lock view app info", e);
        }
    }

    private void initLockPatternView() {
        mLockPatternView.setLineColorRight(0x80ffffff);
        mLockPatternUtils = new LockPatternUtils(mContext);
        mPatternViewPattern = new LockPatternViewPattern(mLockPatternView);
        mPatternViewPattern.setPatternListener(new LockPatternViewPattern.onPatternListener() {
            @Override
            public void onPatternDetected(@NonNull List<LockPatternView.Cell> pattern) {
                if (mLockPatternUtils.checkPattern(pattern)) { //
                    mLockPatternView.setDisplayMode(LockPatternView.DisplayMode.Correct);
                    if (actionFrom.equals(AppConstants.LOCK_FROM_LOCK_MAIN_ACITVITY)) {
                        mContext.startActivity(new Intent(mContext, MainLockActivity.class));
                        removeViewCallback();//finish();
                    } else {
                        SpUtil.getInstance().putLong(AppConstants.LOCK_CURR_MILLISECONDS, System.currentTimeMillis());
                        SpUtil.getInstance().putString(AppConstants.LOCK_LAST_LOAD_PKG_NAME, pkgName);

                        //Send the last unlocked time to the app lock service
                        Intent intent = new Intent(AppService.UNLOCK_ACTION);
                        intent.putExtra(AppService.LOCK_SERVICE_LASTTIME, System.currentTimeMillis());
                        intent.putExtra(AppService.LOCK_SERVICE_LASTAPP, pkgName);
                        mContext.sendBroadcast(intent);

                        mLockInfoManager.unlockCommApplication(pkgName);
                        removeViewCallback();//finish();
                    }
                } else {
                    mLockPatternView.setDisplayMode(LockPatternView.DisplayMode.Wrong);
                    if (pattern.size() >= LockPatternUtils.MIN_PATTERN_REGISTER_FAIL) {
                        mFailedPatternAttemptsSinceLastTimeout++;
                        int retry = LockPatternUtils.FAILED_ATTEMPTS_BEFORE_TIMEOUT - mFailedPatternAttemptsSinceLastTimeout;
                        if (retry >= 0) {
                            String format = mContext.getResources().getString(R.string.passw_rror_count);
                            mUnlockFailTip.setText(format);
                            //TODO: click a pic of intruder
                        }
                    } else {

                        //ToastUtil.showShort(getString(R.string.password_short));
                    }
                    if (mFailedPatternAttemptsSinceLastTimeout >= 3) {
                        mLockPatternView.postDelayed(mClearPatternRunnable, 500);
                    }
                    if (mFailedPatternAttemptsSinceLastTimeout >= LockPatternUtils.FAILED_ATTEMPTS_BEFORE_TIMEOUT) { // The number of failures is greater than the maximum number of error attempts before blocking the user
                        mLockPatternView.postDelayed(mClearPatternRunnable, 500);
                    } else {
                        mLockPatternView.postDelayed(mClearPatternRunnable, 500);
                    }
                }
            }
        });
        mLockPatternView.setOnPatternListener(mPatternViewPattern);
        mLockPatternView.setTactileFeedbackEnabled(true);
    }

//    @Override
//    public void onBackPressed() {
//        if (actionFrom.equals(AppConstants.LOCK_FROM_FINISH)) {
//            LockUtil.goHome(this);
//        } else if (actionFrom.equals(AppConstants.LOCK_FROM_LOCK_MAIN_ACITVITY)) {
//            finish();
//        } else {
//            startActivity(new Intent(this, MainLockActivity.class));
//        }
//    }


    protected void initAction() {
        mIconMore.setOnClickListener(this);
    }

    @Override
    public void onClick(@NonNull View view) {
        if (view.getId() == R.id.btn_more) {
            PopupMenu popupMenu = new PopupMenu(mContext, mIconMore);
            popupMenu.getMenuInflater().inflate(R.menu.unlock_menu, popupMenu.getMenu());
            popupMenu.setOnMenuItemClickListener(item -> {
                LockSecuSetActivity.openSettingSecurytiScreen(mContext, LockSecuSetActivity.TYPE_OPEN.FORGOT_PASS);
                return true;
            });
            popupMenu.show();
        }
    }

    private class GestureUnlockReceiver extends BroadcastReceiver {

        @Override
        public void onReceive(Context context, @NonNull Intent intent) {
            String action = intent.getAction();
//            if (action.equals(UnLockMenuPopWindow.UPDATE_LOCK_VIEW)) {
//                mLockPatternView.initRes();
//            } else
            if (action.equals(FINISH_UNLOCK_THIS_APP)) {
                removeViewCallback();
            }
        }
    }
}
