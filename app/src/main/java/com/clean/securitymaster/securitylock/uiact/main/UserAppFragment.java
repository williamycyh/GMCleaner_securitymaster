package com.clean.securitymaster.securitylock.uiact.main;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.clean.securitymaster.R;
import com.clean.securitymaster.securitylock.uiact.MainAdapter;
import com.clean.securitymaster.securitylock.base.BaseFragment;
import com.clean.securitymaster.securitylock.model.CommLockInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by xian on 2017/3/1.
 */

public class UserAppFragment extends BaseFragment {

    private RecyclerView mRecyclerView;
    @Nullable
    private List<CommLockInfo> data, list;
    @Nullable
    private MainAdapter mMainAdapter;
    private boolean isViewCreated = false;

    @NonNull
    public static UserAppFragment newInstance() {
        UserAppFragment userAppFragment = new UserAppFragment();
        return userAppFragment;
    }

    @Override
    protected int getContentViewId() {
        return R.layout.fragment_lock_apps;
    }

    @Override
    protected void init(View rootView) {
        mRecyclerView = (RecyclerView) findViewById(R.id.recycler_view);
        mRecyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        mMainAdapter = new MainAdapter(getContext());
        mRecyclerView.setAdapter(mMainAdapter);
        isViewCreated = true;
        if (data != null) {
            applyDataToAdapter();
        }
    }

    public void updateData(@Nullable List<CommLockInfo> source) {
        if (source == null) {
            data = new ArrayList<>();
        } else {
            data = new ArrayList<>(source);
        }

        if (isViewCreated) {
            applyDataToAdapter();
        }
    }

    private void applyDataToAdapter() {
        list = new ArrayList<>();
        for (CommLockInfo info : data) {
            if (!info.isSysApp()) {
                list.add(info);
            }
        }
        if (mMainAdapter != null) {
            mMainAdapter.setLockInfos(list);
        }
    }
}
