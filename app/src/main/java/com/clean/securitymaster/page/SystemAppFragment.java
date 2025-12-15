package com.clean.securitymaster.page;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.clean.securitymaster.R;
import com.clean.securitymaster.bean.AppInfoWithSize;

import java.util.ArrayList;
import java.util.List;

public class SystemAppFragment extends BaseFragment {

    private RecyclerView mRecyclerView;
    private SystemAppAdapter mAdapter;
    public List<AppInfoWithSize> mAppList = new ArrayList<>();
    private OnAppActionListener mListener;

    public interface OnAppActionListener {
        void onClickItem(int position);
    }

    public static SystemAppFragment newInstance() {
        return new SystemAppFragment();
    }

    public void setAppList(List<AppInfoWithSize> appList) {
        this.mAppList = appList != null ? appList : new ArrayList<>();
        if (mAdapter != null) {
            mAdapter.notifyDataSetChanged();
        }
    }

    public void setOnAppActionListener(OnAppActionListener listener) {
        this.mListener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_app_list, container, false);
        mRecyclerView = view.findViewById(R.id.recycler_view);
        mRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        mAdapter = new SystemAppAdapter();
        mRecyclerView.setAdapter(mAdapter);
        return view;
    }

    private class SystemAppAdapter extends androidx.recyclerview.widget.RecyclerView.Adapter<SystemAppAdapter.ViewHolder> {

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_appmanager, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            if (getActivity() == null) return;
            
            AppInfoWithSize appInfo = mAppList.get(position);
            ApplicationInfo app = appInfo.getAppInfo();

            holder.tvName.setText(app.loadLabel(getActivity().getPackageManager()));
            holder.tvSize.setText(appInfo.getSize());
            holder.imgIconApp.setImageDrawable(app.loadIcon(getActivity().getPackageManager()));
            holder.btnUninstall.setVisibility(View.GONE);

            holder.itemView.setOnClickListener(v -> {
                // 点击整个item不做任何操作，避免与按钮冲突
            });
            
            // 信息图标点击事件
            holder.imgInfo.setOnClickListener(v -> {
                if (mListener != null) {
                    mListener.onClickItem(position);
                }
            });
        }

        @Override
        public int getItemCount() {
            return mAppList.size();
        }

        class ViewHolder extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
            TextView tvName;
            TextView tvSize;
            ImageView imgIconApp;
            TextView btnUninstall;
            ImageView imgInfo;

            ViewHolder(View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvName);
                tvName.setSelected(true);
                tvSize = itemView.findViewById(R.id.tvSize);
                imgIconApp = itemView.findViewById(R.id.imgIconApp);
                btnUninstall = itemView.findViewById(R.id.btnUninstall);
                imgInfo = itemView.findViewById(R.id.imgInfo);
            }
        }
    }
}

