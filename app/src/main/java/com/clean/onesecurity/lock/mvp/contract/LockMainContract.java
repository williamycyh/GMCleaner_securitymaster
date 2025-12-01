package com.clean.onesecurity.lock.mvp.contract;

import android.content.Context;

import com.clean.onesecurity.lock.base.BasePresenter;
import com.clean.onesecurity.lock.base.BaseView;
import com.clean.onesecurity.lock.model.CommLockInfo;
import com.clean.onesecurity.lock.mvp.p.LockMainPresenter;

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
