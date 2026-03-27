package com.clean.securitymaster.rate;

import android.app.Activity;
import android.content.Context;
import android.preference.PreferenceManager;

import com.clean.securitymaster.utils.AppLog;
import com.cleanmaster.control.R;


public class Rate {
    public static void Show(final Context mContext) {
        try {
            if (UtilsApp.isConnectionAvailable(mContext)) {
                if (!PreferenceManager.getDefaultSharedPreferences(mContext).getBoolean("Show_rate", false)) {
                    RateApp a = new RateApp(mContext, mContext.getString(R.string.email_feedback), mContext.getString(R.string.Title_email));
                    a.getWindow().getAttributes().windowAnimations = R.style.DialogTheme;
                    a.show();
                } else {
                    ((Activity) (mContext)).finish();
                }

            } else {
                ((Activity) (mContext)).finish();
            }

        } catch (Exception e) {
            AppLog.e("Failed to show rate dialog", e);
            ((Activity) (mContext)).finish();
        }

    }

    public static void Show(final Context mContext, OnResult mOnResult) {
        try {
            if (UtilsApp.isConnectionAvailable(mContext)) {
                if (!PreferenceManager.getDefaultSharedPreferences(mContext).getBoolean("Show_rate", false)) {
                    RateApp a = new RateApp(mContext, mContext.getString(R.string.email_feedback), mContext.getString(R.string.Title_email),  mOnResult);
                    a.getWindow().getAttributes().windowAnimations = R.style.DialogTheme;
                    a.show();
                } else {
                    if (mOnResult != null)
                        mOnResult.callActionAfter();
                }

            } else {
                if (mOnResult != null)
                    mOnResult.callActionAfter();
            }

        } catch (Exception e) {
            AppLog.e("Failed to show rate dialog with callback", e);
            if (mOnResult != null)
                mOnResult.callActionAfter();
        }

    }

    public interface OnResult {
        void callActionAfter();
    }
}
