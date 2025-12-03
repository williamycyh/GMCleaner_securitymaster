package com.clean.securitymaster.page.main.home;

import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.clean.securitymaster.rate.AdmobHelp;
import com.clean.securitymaster.R;
import com.clean.securitymaster.myadapter.FunctionAdapter;
import com.clean.securitymaster.databean.TotalMemoryStorageTask;
import com.clean.securitymaster.databean.TotalRamTask;
import com.clean.securitymaster.observer.ObserverPartener.ObserverInterface;
import com.clean.securitymaster.observer.ObserverPartener.ObserverUtils;
import com.clean.securitymaster.observer.ObserverPartener.eventModel.EvbOnResumeAct;
import com.clean.securitymaster.page.BaseFragment;
import com.clean.securitymaster.page.main.MainActivity;
import com.clean.securitymaster.utils.Config;
import com.clean.securitymaster.dialog.widget.circularprogressindicator.CircularProgressIndicator;

import java.util.Objects;
import java.util.Random;

import butterknife.BindView;
import butterknife.ButterKnife;

public class FragmentHome extends BaseFragment implements FunctionAdapter.ClickItemListener, ObserverInterface {

    @BindView(R.id.rcv_home_horizontal)
    RecyclerView rcvHorizontal;
    @BindView(R.id.prg_storage_used)
    CircularProgressIndicator prgStorageUsed;
    @BindView(R.id.prg_memory_used)
    CircularProgressIndicator prgMemoryUsed;
    @BindView(R.id.tv_memory_used)
    TextView tvMemoryUsed;
    @BindView(R.id.tv_storage_used)
    TextView tvStorageUsed;

    private FunctionAdapter mFunctionAdapterHorizontal;
    private FunctionAdapter mFunctionAdapterVertical;

    public static FragmentHome getInstance() {
        FragmentHome mFragmentHome = new FragmentHome();
        Bundle mBundle = new Bundle();
        mFragmentHome.setArguments(mBundle);
        return mFragmentHome;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View mView = inflater.inflate(R.layout.fragment_home_new, container, false);
        ButterKnife.bind(this, mView);
        ObserverUtils.getInstance().registerObserver(this);
        initView();
        initData();
        initControl();
        return mView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
//        loadAds();
    }

    public void loadAds() {
        if (((MainActivity) Objects.requireNonNull(getActivity())).isLoadAdsNative()) {
            new Handler().postDelayed(() -> {
                AdmobHelp.getInstance().loadNativeFragment(getActivity(), getView());
            }, 1000);
        }
    }

//    @OnClick(R.id.im_main)
//    void click() {
//        openScreenFunction(Config.FUNCTION.PHONE_BOOST);
//    }

    private void initView() {
        prgStorageUsed.setMaxProgress(100);
        prgMemoryUsed.setMaxProgress(100);

        int randomMemnory = new Random().nextInt(20) + 30;
        tvMemoryUsed.setText(randomMemnory + getString(R.string.percent));
        prgMemoryUsed.setCurrentProgress(randomMemnory);

        int randomStorage = new Random().nextInt(20);
        tvStorageUsed.setText(randomStorage + getString(R.string.percent));
        prgStorageUsed.setCurrentProgress(randomStorage);
    }

    private void initData() {
        mFunctionAdapterHorizontal = new FunctionAdapter(Config.LST_HOME_HORIZONTAL, Config.TYPE_DISPLAY_ADAPTER.HORIZOLTAL);
        rcvHorizontal.setAdapter(mFunctionAdapterHorizontal);
        getDataRamMemory();
    }

    public void getDataRamMemory() {
        new TotalRamTask((useRam, totalRam) -> {
            prgMemoryUsed.setCurrentProgress(0);
            float progress = (float) useRam / (float) totalRam;
            if (tvMemoryUsed != null && prgMemoryUsed != null && getActivity() != null) {
                tvMemoryUsed.setText((int) (progress * 100) + getActivity().getString(R.string.percent));
                prgMemoryUsed.setCurrentProgress((int) (progress * 100));
            }
        }).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);

        new TotalMemoryStorageTask((useMemory, totalMemory) -> {
            prgStorageUsed.setCurrentProgress(0);
            float progress = (float) useMemory / (float) totalMemory;
            if (tvStorageUsed != null && prgStorageUsed != null && getActivity() != null) {
                tvStorageUsed.setText((int) (progress * 100) + getActivity().getString(R.string.percent));
                prgStorageUsed.setCurrentProgress((int) (progress * 100));
            }
        }).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }

    private void initControl() {
        mFunctionAdapterHorizontal.setmClickItemListener(this);
    }

    @Override
    public void itemSelected(Config.FUNCTION mFunction) {
        openScreenFunction(mFunction);
    }

    @Override
    public void notifyAction(Object action) {
        if (action instanceof EvbOnResumeAct) {
            getDataRamMemory();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        ObserverUtils.getInstance().removeObserver(this::notifyAction);
    }
}
