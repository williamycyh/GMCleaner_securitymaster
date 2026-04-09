package com.clean.securitymaster.myadapter;

import android.content.Context;
import android.content.pm.PackageManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.clean.securitymaster.R;
import com.clean.securitymaster.bean.TaskInfo;
import com.clean.securitymaster.utils.Config;

import java.util.List;

public class AppPermissionAdapter extends RecyclerView.Adapter<AppPermissionAdapter.ViewHolder> {

    private Context mContext;
    private List<TaskInfo> mAppList;
    private PackageManager mPackageManager;
    private OnItemClickListener mItemClickListener;

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public AppPermissionAdapter(Context context, List<TaskInfo> appList) {
        this.mContext = context;
        this.mAppList = appList;
        this.mPackageManager = context.getPackageManager();
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.mItemClickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(mContext).inflate(R.layout.cell_app_permission, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TaskInfo taskInfo = mAppList.get(position);
        if (taskInfo == null) return;

        // 设置应用图标和名称
        holder.imgAppIcon.setImageDrawable(taskInfo.getAppinfo().loadIcon(mPackageManager));
        holder.tvAppName.setText(taskInfo.getTitle());

        // 设置权限列表
        List<Config.PERMISSION_DANGEROUS> permissions = taskInfo.getLstPermissonDangerous();
        if (permissions != null && !permissions.isEmpty()) {
            StringBuilder permissionText = new StringBuilder();
            for (int i = 0; i < permissions.size(); i++) {
                Config.PERMISSION_DANGEROUS permission = permissions.get(i);
                permissionText.append(mContext.getString(permission.title));
                if (i < permissions.size() - 1) {
                    permissionText.append(", ");
                }
            }
            holder.tvPermissions.setText(permissionText.toString());
            holder.tvPermissions.setVisibility(View.VISIBLE);
        } else {
            holder.tvPermissions.setVisibility(View.GONE);
        }

        // 设置点击事件
        holder.itemView.setOnClickListener(v -> {
            if (mItemClickListener != null) {
                mItemClickListener.onItemClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mAppList != null ? mAppList.size() : 0;
    }

    public void removeItem(int position) {
        if (position >= 0 && position < mAppList.size()) {
            mAppList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, mAppList.size());
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgAppIcon;
        TextView tvAppName;
        TextView tvPermissions;

        ViewHolder(View itemView) {
            super(itemView);
            imgAppIcon = itemView.findViewById(R.id.img_app_icon);
            tvAppName = itemView.findViewById(R.id.tv_app_name);
            tvPermissions = itemView.findViewById(R.id.tv_permissions);
        }
    }
}

