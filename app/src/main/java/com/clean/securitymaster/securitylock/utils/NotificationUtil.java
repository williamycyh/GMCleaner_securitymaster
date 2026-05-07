package com.clean.securitymaster.securitylock.utils;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;

import androidx.annotation.RequiresApi;
import androidx.core.app.ServiceCompat;

import com.clean.securitymaster.R;
import com.clean.securitymaster.page.main.MainActivity;
import com.clean.securitymaster.utils.AppLog;

@RequiresApi(api = Build.VERSION_CODES.O)
public class NotificationUtil {

    private static final String NOTIFICATION_CHANNEL_ID = "10101";


    /**
     * API 31+ may throw when promoting from background; we match by class name so minSdk &lt; 31 does not
     * reference {@code android.app.ForegroundServiceStartNotAllowedException} in bytecode.
     */
    public static boolean isForegroundServiceStartNotAllowed(Throwable t) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return false;
        }
        while (t != null) {
            if ("android.app.ForegroundServiceStartNotAllowedException".equals(t.getClass().getName())) {
                return true;
            }
            t = t.getCause();
        }
        return false;
    }

    /** @return false if foreground promotion failed */
    @RequiresApi(api = Build.VERSION_CODES.O)
    public static boolean createNotification(Service mContext) {
        Intent resultIntent = new Intent(mContext, MainActivity.class);
        resultIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);


        int flags;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        } else
            flags = PendingIntent.FLAG_UPDATE_CURRENT;

        PendingIntent resultPendingIntent = PendingIntent.getActivity(mContext, 112 /* Request code */, resultIntent,
               flags);

        NotificationManager mNotificationManager = (NotificationManager) mContext.getSystemService(Context.NOTIFICATION_SERVICE);

        int importance = NotificationManager.IMPORTANCE_LOW;
        NotificationChannel notificationChannel = new NotificationChannel(NOTIFICATION_CHANNEL_ID, mContext.getString(R.string.app_background_task), importance);
        mNotificationManager.createNotificationChannel(notificationChannel);

        Notification.Builder mBuilder = new Notification.Builder(mContext);
        mBuilder.setSmallIcon(android.R.color.transparent);
        mBuilder.setChannelId(NOTIFICATION_CHANNEL_ID);
        mBuilder
                .setContentText(mContext.getString(R.string.app_ruround_protected))
                .setAutoCancel(false)
                .setSmallIcon(R.drawable.logo_small)
                .setContentIntent(resultPendingIntent);

        try {
            ServiceCompat.startForeground(
                    mContext, 145, mBuilder.build(), ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
            return true;
        } catch (Exception e) {
            if (isForegroundServiceStartNotAllowed(e)) {
                AppLog.e("startForeground not allowed (background)", e);
            } else {
                AppLog.e("createNotification startForeground failed", e);
            }
            // Started via startForegroundService: must not linger without startForeground (timeout ANR/crash).
            mContext.stopSelf();
            return false;
        }

//        new Handler().postDelayed(() -> {
//            /*if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//                mNotificationManager.deleteNotificationChannel(NOTIFICATION_CHANNEL_ID);
//            }*/
//            mNotificationManager.cancel(145);
//        }, 300);
    }

    public static void cancelNotification(Service mContext) {
        NotificationManager mNotificationManager = (NotificationManager) mContext.getSystemService(Context.NOTIFICATION_SERVICE);
        mNotificationManager.cancel(145);
    }


}