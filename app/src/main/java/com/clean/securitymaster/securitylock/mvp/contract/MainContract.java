package com.clean.securitymaster.securitylock.mvp.contract;

import android.content.Context;

import com.clean.securitymaster.securitylock.base.BasePresenter;
import com.clean.securitymaster.securitylock.base.BaseView;
import com.clean.securitymaster.securitylock.model.CommLockInfo;

import java.util.List;

/**
 * Created by xian on 2017/2/17.
 */

public interface MainContract {
    interface View extends BaseView<Presenter> {
        void loadAppInfoSuccess(List<CommLockInfo> list);
    }

    interface Presenter extends BasePresenter {
        void loadAppInfo(Context context, boolean isSort);

        void loadLockAppInfo(Context context);

        void onDestroy();
    }
}
