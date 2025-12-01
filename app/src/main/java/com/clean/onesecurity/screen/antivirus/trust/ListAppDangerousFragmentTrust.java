package com.clean.onesecurity.screen.antivirus.trust;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.clean.onesecurity.R;
import com.clean.onesecurity.adapter.AppSelectAdapter;
import com.clean.onesecurity.model.TaskInfo;
import com.clean.onesecurity.screen.BaseFragment;
import com.clean.onesecurity.screen.antivirus.AntivirusActivity;
import com.clean.onesecurity.ui.dialog.DialogAppInfor;
import com.clean.onesecurity.utils.Config;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

import static android.app.Activity.RESULT_OK;


public class ListAppDangerousFragmentTrust extends BaseFragment {
    @BindView(R.id.im_back_toolbar)
    ImageView imBackToolbar;
    @BindView(R.id.tv_toolbar)
    TextView tvToolbar;
    @BindView(R.id.rcv_app)
    RecyclerView rcvApp;
    @BindView(R.id.tv_title)
    TextView tvTitle;

    @BindView(R.id.tv_total_issues)
    TextView tv_total_issues;

    private AppSelectAdapter mAppSelectAdapter;
    private List<TaskInfo> lstApp = new ArrayList<>();
    private int positionSelect = -1;
    private ClickButtonListener mClickButtonListener;

    public static ListAppDangerousFragmentTrust getInstance(ClickButtonListener mClickButtonListener) {
        ListAppDangerousFragmentTrust mListAppDangerousFragment = new ListAppDangerousFragmentTrust();
        mListAppDangerousFragment.mClickButtonListener = mClickButtonListener;
        return mListAppDangerousFragment;
    }

    public interface ClickButtonListener {
        void onClickSkipAllListerner();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View mView = inflater.inflate(R.layout.fragment_list_app_dangerous, container, false);
        ButterKnife.bind(this, mView);
        return mView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initView();
        initData();
    }

    private void initView() {
        imBackToolbar.setVisibility(View.VISIBLE);
        tvToolbar.setVisibility(View.INVISIBLE);
    }

    private void initData() {
        lstApp.clear();
        lstApp.addAll(((AntivirusActivityTrust) getActivity()).getLstAppDangerous());
        tvTitle.setText(getString(R.string.some_app_use_permission));
        tvTitle.setTextSize(18);
        tv_total_issues.setVisibility(View.INVISIBLE);

        mAppSelectAdapter = new AppSelectAdapter(getActivity(), AppSelectAdapter.TYPE_SELECT.ONLY_VIEW, lstApp);
        mAppSelectAdapter.setmItemClickListener(position -> {
            positionSelect = position;
            DialogAppInfor.getInstance(lstApp.get(position), mTaskInfo -> {
                Intent intent = new Intent(Intent.ACTION_UNINSTALL_PACKAGE);
                intent.setData(Uri.parse("package:" + mTaskInfo.getPackageName()));
                intent.putExtra(Intent.EXTRA_RETURN_RESULT, true);
                startActivityForResult(intent, Config.UNINSTALL_REQUEST_CODE);
            }).show(getFragmentManager(), "");
        });
        rcvApp.setAdapter(mAppSelectAdapter);
    }

    @OnClick({R.id.im_back_toolbar, R.id.tv_skip_all})
    void click(View mView) {
        switch (mView.getId()) {
            case R.id.im_back_toolbar:
                getFragmentManager().popBackStack();
                break;
            case R.id.tv_skip_all:
                if (mClickButtonListener != null)
                    mClickButtonListener.onClickSkipAllListerner();
                getFragmentManager().popBackStack();
                break;
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Config.UNINSTALL_REQUEST_CODE) {
            if (resultCode == RESULT_OK) {
                ((AntivirusActivityTrust) getActivity()).getLstAppDangerous().remove(positionSelect);
                lstApp.remove(positionSelect);
                mAppSelectAdapter.notifyItemRemoved(positionSelect);
//                tvTitle.setText(getString(R.string.app_dangerous, String.valueOf(lstApp.size())));
            }
        }
    }
}
