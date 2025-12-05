package com.clean.securitymaster.securitylock.model;

import org.litepal.crud.LitePalSupport;


public class FaviterInfo extends LitePalSupport {
    public String packageName;

    public FaviterInfo() {
    }

    public FaviterInfo(String packageName) {
        this.packageName = packageName;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }
}
