package com.clean.securitymaster.page.security;

import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.clean.securitymaster.R;
import com.clean.securitymaster.bean.TaskInfo;
import com.clean.securitymaster.databean.TaskScanPermission;
import com.clean.securitymaster.dialog.dialog.DialogAppInfor;
import com.clean.securitymaster.myadapter.AppSelectAdapter;
import com.clean.securitymaster.page.BaseActivity;
import com.clean.securitymaster.utils.Config;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

import static android.app.Activity.RESULT_OK;

public class AppPermissionCheckActivity extends BaseActivity {

    @BindView(R.id.im_back_toolbar)
    ImageView imBackToolbar;
    @BindView(R.id.tv_toolbar)
    TextView tvToolbar;
    @BindView(R.id.rcv_app)
    RecyclerView rcvApp;
    @BindView(R.id.tv_title)
    TextView tvTitle;
    @BindView(R.id.tv_total_issues)
    TextView tvTotalIssues;

    private AppSelectAdapter mAppSelectAdapter;
    private List<TaskInfo> lstApp = new ArrayList<>();
    private int positionSelect = -1;

    public static void startActivity(android.content.Context context) {
        Intent intent = new Intent(context, AppPermissionCheckActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_app_permission_check);
        ButterKnife.bind(this);
        initView();
        initData();
    }

    private void initView() {
        imBackToolbar.setVisibility(View.VISIBLE);
        tvToolbar.setText(getString(R.string.app_permission_check));
        tvToolbar.setVisibility(View.VISIBLE);
    }

    private void initData() {
        mAppSelectAdapter = new AppSelectAdapter(this, AppSelectAdapter.TYPE_SELECT.ONLY_VIEW, lstApp);
        mAppSelectAdapter.setmItemClickListener(position -> {
            positionSelect = position;
            DialogAppInfor.getInstance(lstApp.get(position), mTaskInfo -> {
                Intent intent = new Intent(Intent.ACTION_UNINSTALL_PACKAGE);
                intent.setData(Uri.parse("package:" + mTaskInfo.getPackageName()));
                intent.putExtra(Intent.EXTRA_RETURN_RESULT, true);
                startActivityForResult(intent, Config.UNINSTALL_REQUEST_CODE);
            }).show(getSupportFragmentManager(), "");
        });
        rcvApp.setLayoutManager(new LinearLayoutManager(this));
        rcvApp.setAdapter(mAppSelectAdapter);

        // 开始扫描权限
        startPermissionScan();
    }

    private void startPermissionScan() {
        new TaskScanPermission(this, 10, new TaskScanPermission.OnTaskListListener() {
            @Override
            public void OnResult(List<TaskInfo> lstDangerous) {
                lstApp.clear();
                lstApp.addAll(lstDangerous);
                mAppSelectAdapter.notifyDataSetChanged();
                updateUI();
            }

            @Override
            public void onProgress(String appName, String dangerousSize, String progress) {
                // 可以在这里更新进度，如果需要的话
            }
        }).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }

    private void updateUI() {
        tvTitle.setText(getString(R.string.app_dangerous, String.valueOf(lstApp.size())));
        tvTotalIssues.setText(getString(R.string.some_app_use_permission));
    }

    @OnClick({R.id.im_back_toolbar})
    void click(View mView) {
        switch (mView.getId()) {
            case R.id.im_back_toolbar:
                onBackPressed();
                break;
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Config.UNINSTALL_REQUEST_CODE) {
            if (resultCode == RESULT_OK) {
                lstApp.remove(positionSelect);
                mAppSelectAdapter.notifyItemRemoved(positionSelect);
                updateUI();
            }
        }
    }
}

