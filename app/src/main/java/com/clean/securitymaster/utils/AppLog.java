package com.clean.securitymaster.utils;

import android.util.Log;

public final class AppLog {

    private static final String TAG = "SecurityMaster";

    private AppLog() {
    }

    public static void e(String message, Throwable throwable) {
        Log.e(TAG, message, throwable);
    }
}
