package com.clean.securitymaster.securitylock.mvp.contract;

import android.content.Context;

import com.clean.securitymaster.securitylock.base.BasePresenter;
import com.clean.securitymaster.securitylock.base.BaseView;
import com.clean.securitymaster.securitylock.model.CommLockInfo;
import com.clean.securitymaster.securitylock.mvp.p.LockMainPresenter;

import java.util.List;

/**
 * Created by xian on 2017/2/17.
 */

public interface LockMainContract {
    interface View extends BaseView<Presenter> {

        void loadAppInfoSuccess(List<CommLockInfo> list);

        void showProgressbar(boolean isShow);
    }

    interface Presenter extends BasePresenter {
        void loadAppInfo(Context context);

        void searchAppInfo(String search, LockMainPresenter.ISearchResultListener listener);

        void onDestroy();
    }
}
