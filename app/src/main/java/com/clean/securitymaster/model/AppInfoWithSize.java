package com.clean.securitymaster.model;

import android.content.pm.ApplicationInfo;

public class AppInfoWithSize {
    private ApplicationInfo appInfo;
    private String size;

    public AppInfoWithSize(ApplicationInfo appInfo, String size) {
        this.appInfo = appInfo;
        this.size = size;
    }

    public ApplicationInfo getAppInfo() {
        return appInfo;
    }

    public String getSize() {
        return size;
    }

    private String formatSize(long sizeInBytes) {
        double size = sizeInBytes / 1024.0;
        String unit = "KB";

        if (size >= 1024) {
            size /= 1024;
            unit = "MB";
        }

        if (size >= 1024) {
            size /= 1024;
            unit = "GB";
        }

        // 将逗号替换为点，防止格式错误
        String sizeString = String.format("%.1f %s", size, unit);
        return sizeString.replace(",", ".");
    }
}

