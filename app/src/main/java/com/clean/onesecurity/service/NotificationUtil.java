package com.clean.onesecurity.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.os.Build;
import android.service.notification.StatusBarNotification;
import android.text.TextUtils;
import android.widget.RemoteViews;

import androidx.annotation.IdRes;
import androidx.core.app.NotificationCompat;

import com.clean.onesecurity.OneSecurityApp;
import com.clean.onesecurity.R;
import com.clean.onesecurity.pro.BillCommon;
import com.clean.onesecurity.rereads.MyCommon;
import com.clean.onesecurity.screen.antivirus.ScanAppInstallActivity;
import com.clean.onesecurity.screen.antivirus.ScanAppInstallActivityTrust;
import com.clean.onesecurity.screen.antivirus.ScanAppUninstallActivity;
import com.clean.onesecurity.screen.main.MainActivity;
import com.clean.onesecurity.utils.Config;
import com.clean.onesecurity.utils.NotificationCountUtils;
import com.clean.onesecurity.utils.Toolbox;

import static androidx.core.app.NotificationCompat.EXTRA_TEXT;
import static androidx.core.app.NotificationCompat.EXTRA_TITLE;

public class NotificationUtil {
    public static final int ID_NOTIFI_MANAGER = 1000;
    public static final int ID_NOTIFI_HIDE = 10001;
    public static final int ID_NOTIFI_CLEAN = 10002;
    public static final int ID_NOTIFICATTION_FULL_BATTERY = 10003;
    public static final int ID_NOTIFICATTION_PHONE_BOOST = 10004;
    public static final int ID_NOTIFICATTION_CPU_COOLER = 10005;
    public static final int ID_NOTIFICATTION_BATTERY_SAVE = 10006;
    public static final int ID_NOTIFICATTION_JUNK_FILE = 10007;
    public static final int ID_NOTIFICATTION_INSTALL = 10008;
    public static final int ID_NOTIFICATTION_UNINSTALL = 10009;

    public static final int ID_NOTIFICATTION_ANTIVIRUS = 10010;

    public static final int ID_NOTIFICATTION_ANTIVIRUS_1 = 10011;

    public static final int ID_NOTIFICATTION_NOTIFICATION = 10014;

    public static final int ID_NOTIFICATTION_APPLOCK = 10016;

    public static final int ID_NOTIFICATTION_WIFI = 10018;

    public static final int ID_NOTIFICATTION_DEEP_CLEAN = 10020;

    public static final int ID_NOTIFICATTION_PHOTO_LOCK = 10022;

    public static final int ID_NOTIFICATTION_PHOTO_SIMILAR = 10024;

    public static final int ID_NOTIFICATTION_APP_MANAGER = 10026;
    public static final String ACTION_NOTIFICATION_BUTTON_CLICK = "acction click notification";
    public static final String EXTRA_BUTTON_CLICKED = "extra click button";

    private static NotificationUtil instance;

    public NotificationUtil() {
    }

    public static synchronized NotificationUtil getInstance() {
        if (instance == null)
            return new NotificationUtil();
        return instance;
    }

//    public void showNotificationBatteryFull(Context mContext) {
//        NotificationManager manager = (NotificationManager) mContext.getSystemService(Context.NOTIFICATION_SERVICE);
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//            CharSequence name = mContext.getString(R.string.app_name);
//            int importance = NotificationManager.IMPORTANCE_HIGH;
//            NotificationChannel mChannel = new NotificationChannel(NotificationUtil.ID_NOTIFICATTION_FULL_BATTERY + "", name, importance);
//            manager.createNotificationChannel(mChannel);
//        }
//        RemoteViews remoteViews = new RemoteViews(mContext.getPackageName(), R.layout.layout_notification_battery_full);
//        Notification
//                notification = new NotificationCompat.Builder(mContext, NotificationUtil.ID_NOTIFICATTION_FULL_BATTERY + "")
//                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
//                .setCustomContentView(remoteViews)
//                .setSmallIcon(R.drawable.ic_charge_full_reminder)
//                .build();
//        manager.notify(ID_NOTIFICATTION_FULL_BATTERY, notification);
//    }

    public void showNotificationAlarm(Context mContext, int notificationID, long data) {
        NotificationManager manager = (NotificationManager) mContext.getSystemService(Context.NOTIFICATION_SERVICE);
        Intent resultIntent = new Intent(mContext, MainActivity.class);
        resultIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        RemoteViews remoteViews = new RemoteViews(mContext.getPackageName(), R.layout.layout_notification_alarm);
        int smallIcon = 0;
            if (notificationID == ID_NOTIFICATTION_JUNK_FILE) {
                smallIcon = R.drawable.ic_notifi_small_junk_file;
                remoteViews.setTextViewText(R.id.tv_title, mContext.getString(R.string.junk_notify_title, MyCommon.formatSize(data)));
                remoteViews.setTextViewText(R.id.tv_content, mContext.getString(R.string.junk_notify_desc));
                remoteViews.setImageViewBitmap(R.id.im_icon, Toolbox.drawableToBitmap(mContext, mContext.getResources().getDrawable(R.drawable.logo_small)));
                remoteViews.setTextViewText(R.id.tv_action, mContext.getString(R.string.op_clean));
                resultIntent.putExtra(Config.ALARM_OPEN_FUNTION, Config.FUNCTION.JUNK_FILES.id);
            } else if(notificationID == ID_NOTIFICATTION_ANTIVIRUS){
                smallIcon = R.drawable.ic_antivirus;
                remoteViews.setTextViewText(R.id.tv_title, mContext.getString(R.string.last_scan_virus_notify_title));
                remoteViews.setTextViewText(R.id.tv_content, mContext.getString(R.string.last_scan_virus_notify, String.valueOf(data)));
                remoteViews.setImageViewBitmap(R.id.im_icon, Toolbox.drawableToBitmap(mContext, mContext.getResources().getDrawable(R.drawable.logo_small)));
                remoteViews.setTextViewText(R.id.tv_action, mContext.getString(R.string.last_scan_virus_notify_btn));
                resultIntent.putExtra(Config.ALARM_OPEN_FUNTION, Config.FUNCTION.ANTIVIRUS.id);
            } else if(notificationID == ID_NOTIFICATTION_ANTIVIRUS_1){
                smallIcon = R.drawable.ic_antivirus;
                remoteViews.setTextViewText(R.id.tv_title, mContext.getString(R.string.notification_title_virus_update));
                remoteViews.setTextViewText(R.id.tv_content, mContext.getString(R.string.notification_desc_scan_threats));
                remoteViews.setImageViewBitmap(R.id.im_icon, Toolbox.drawableToBitmap(mContext, mContext.getResources().getDrawable(R.drawable.logo_small)));
                remoteViews.setTextViewText(R.id.tv_action, mContext.getString(R.string.notification_button_full_scan));
                resultIntent.putExtra(Config.ALARM_OPEN_FUNTION, Config.FUNCTION.ANTIVIRUS.id);
            } else if(notificationID == ID_NOTIFICATTION_NOTIFICATION){
                smallIcon = R.drawable.ic_notification_manager;
                remoteViews.setTextViewText(R.id.tv_title, mContext.getString(R.string.notification_title_manage_annoying_notifications));
                remoteViews.setTextViewText(R.id.tv_content, mContext.getString(R.string.notification_desc_clean_notification_bar));
                remoteViews.setImageViewBitmap(R.id.im_icon, Toolbox.drawableToBitmap(mContext, mContext.getResources().getDrawable(R.drawable.logo_small)));
                remoteViews.setTextViewText(R.id.tv_action, mContext.getString(R.string.notification_button_manage_now));
                resultIntent.putExtra(Config.ALARM_OPEN_FUNTION, Config.FUNCTION.NOTIFICATION_MANAGER.id);
            } else if(notificationID == ID_NOTIFICATTION_APPLOCK){
                smallIcon = R.drawable.ic_app_lock;
                remoteViews.setTextViewText(R.id.tv_title, mContext.getString(R.string.notification_title_applock_privacy_upgrade));
                remoteViews.setTextViewText(R.id.tv_content, mContext.getString(R.string.notification_desc_applock_secure_apps));
                remoteViews.setImageViewBitmap(R.id.im_icon, Toolbox.drawableToBitmap(mContext, mContext.getResources().getDrawable(R.drawable.logo_small)));
                remoteViews.setTextViewText(R.id.tv_action, mContext.getString(R.string.notification_button_applock_set_now));
                resultIntent.putExtra(Config.ALARM_OPEN_FUNTION, Config.FUNCTION.APP_LOCK.id);
            } else if(notificationID == ID_NOTIFICATTION_WIFI){
                smallIcon = R.drawable.icon_grant_wifi;
                remoteViews.setTextViewText(R.id.tv_title, mContext.getString(R.string.notification_title_wifi_security_alert));
                remoteViews.setTextViewText(R.id.tv_content, mContext.getString(R.string.notification_desc_check_wifi_privacy));
                remoteViews.setImageViewBitmap(R.id.im_icon, Toolbox.drawableToBitmap(mContext, mContext.getResources().getDrawable(R.drawable.logo_small)));
                remoteViews.setTextViewText(R.id.tv_action, mContext.getString(R.string.notification_button_check_now));
                resultIntent.putExtra(Config.ALARM_OPEN_FUNTION, Config.FUNCTION.WIFI_SAFE.id);
            } else if(notificationID == ID_NOTIFICATTION_DEEP_CLEAN){
                smallIcon = R.drawable.ic_deep_clean;
                remoteViews.setTextViewText(R.id.tv_title, mContext.getString(R.string.notification_title_deep_clean_lagging));
                remoteViews.setTextViewText(R.id.tv_content, mContext.getString(R.string.notification_desc_deep_clean_storage));
                remoteViews.setImageViewBitmap(R.id.im_icon, Toolbox.drawableToBitmap(mContext, mContext.getResources().getDrawable(R.drawable.logo_small)));
                remoteViews.setTextViewText(R.id.tv_action, mContext.getString(R.string.notification_button_deep_clean_now));
                resultIntent.putExtra(Config.ALARM_OPEN_FUNTION, Config.FUNCTION.DEEP_CLEAN.id);
            } else if(notificationID == ID_NOTIFICATTION_PHOTO_LOCK){
                smallIcon = R.drawable.file_vault_icon;
                remoteViews.setTextViewText(R.id.tv_title, mContext.getString(R.string.notification_title_photo_lock_secure_photos));
                remoteViews.setTextViewText(R.id.tv_content, mContext.getString(R.string.notification_desc_photo_lock_hide_photos));
                remoteViews.setImageViewBitmap(R.id.im_icon, Toolbox.drawableToBitmap(mContext, mContext.getResources().getDrawable(R.drawable.logo_small)));
                remoteViews.setTextViewText(R.id.tv_action, mContext.getString(R.string.notification_button_lock_now));
                resultIntent.putExtra(Config.ALARM_OPEN_FUNTION, Config.FUNCTION.FILE_VAULT.id);
            } else if(notificationID == ID_NOTIFICATTION_PHOTO_SIMILAR){
                smallIcon = R.drawable.ic_deep_clean;
                remoteViews.setTextViewText(R.id.tv_title, mContext.getString(R.string.notification_title_similar_photos_low_space));
                remoteViews.setTextViewText(R.id.tv_content, mContext.getString(R.string.notification_desc_similar_photos_free_space));
                remoteViews.setImageViewBitmap(R.id.im_icon, Toolbox.drawableToBitmap(mContext, mContext.getResources().getDrawable(R.drawable.logo_small)));
                remoteViews.setTextViewText(R.id.tv_action, mContext.getString(R.string.notification_button_clean_now));
                resultIntent.putExtra(Config.ALARM_OPEN_FUNTION, Config.FUNCTION.DEEP_CLEAN_PHOTO.id);
            } else if(notificationID == ID_NOTIFICATTION_APP_MANAGER){
                smallIcon = R.drawable.app_manager_1;
                remoteViews.setTextViewText(R.id.tv_title, mContext.getString(R.string.notification_title_app_management_easy_manage));
                remoteViews.setTextViewText(R.id.tv_content, mContext.getString(R.string.notification_desc_app_management_uninstall_clear));
                remoteViews.setImageViewBitmap(R.id.im_icon, Toolbox.drawableToBitmap(mContext, mContext.getResources().getDrawable(R.drawable.logo_small)));
                remoteViews.setTextViewText(R.id.tv_action, mContext.getString(R.string.notification_button_manage_now));
                resultIntent.putExtra(Config.ALARM_OPEN_FUNTION, Config.FUNCTION.APP_UNINSTALL.id);
            }


        int flags;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        } else
            flags = PendingIntent.FLAG_UPDATE_CURRENT;

        PendingIntent resultPendingIntent = PendingIntent.getActivity(mContext, notificationID, resultIntent,
                flags);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = mContext.getString(R.string.app_name);
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel mChannel = new NotificationChannel(notificationID + "", name, importance);
            manager.createNotificationChannel(mChannel);
        }

        Notification
                notification = new NotificationCompat.Builder(mContext, notificationID + "")
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setCustomContentView(remoteViews)
                .setContentIntent(resultPendingIntent)
                .setSmallIcon(smallIcon)
                .build();
        manager.notify(notificationID, notification);

        NotificationCountUtils.recordNotificationSent();
    }

    public void showNotificationInstallUninstallApk(Context mContext, String pkgName, int notificationID) {
        NotificationManager manager = (NotificationManager) mContext.getSystemService(Context.NOTIFICATION_SERVICE);
        RemoteViews remoteViews = new RemoteViews(mContext.getPackageName(), R.layout.layout_notification_alarm);
        int smallIcon = 0;
        Intent resultIntent = null;
        if (notificationID == ID_NOTIFICATTION_UNINSTALL) {
            if(BillCommon.isProVersion()){
                resultIntent = new Intent(mContext, ScanAppUninstallActivity.class);
                resultIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            } else {
                resultIntent = new Intent(mContext, MainActivity.class);
                resultIntent.putExtra(Config.DATA_OPEN_OTHER, Config.DATA_OPEN_OTHER_UNINSTALL_AD);
                resultIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            }

            resultIntent.putExtra(Config.PKG_RECERVER_DATA, pkgName);
            smallIcon = R.drawable.ic_notifi_small_junk_file;
            remoteViews.setTextViewText(R.id.tv_title, mContext.getString(R.string.dectect_apk_uninstall_1));
            remoteViews.setTextViewText(R.id.tv_content, mContext.getString(R.string.conduct_cleanup));
            remoteViews.setImageViewBitmap(R.id.im_icon, Toolbox.drawableToBitmap(mContext, mContext.getResources().getDrawable(R.drawable.ic_junk_file)));
//            remoteViews.setViewVisibility(R.id.tv_action, View.GONE);
            remoteViews.setTextViewText(R.id.tv_action, mContext.getString(R.string.clean_up));
        } else if (notificationID == ID_NOTIFICATTION_INSTALL) {
            if(BillCommon.isProVersion()){
                if(MyCommon.useTrustlook()){
                    resultIntent = new Intent(mContext, ScanAppInstallActivityTrust.class);
                } else {
                    resultIntent = new Intent(mContext, ScanAppInstallActivity.class);
                }
                resultIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            } else {
                resultIntent = new Intent(mContext, MainActivity.class);
                resultIntent.putExtra(Config.DATA_OPEN_OTHER, Config.DATA_OPEN_OTHER_INSTALL_AD);
                resultIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            }

            resultIntent.putExtra(Config.PKG_RECERVER_DATA, pkgName);
            smallIcon = R.drawable.ic_debug;
            remoteViews.setTextViewText(R.id.tv_content, mContext.getString(R.string.conduct_scan_virus));

            ApplicationInfo appInfo = null;
            String appName = "";
            try {
                appInfo = mContext.getPackageManager().getApplicationInfo(pkgName, 0);
                appName = appInfo.loadLabel(mContext.getPackageManager()).toString();
            } catch (Exception e) {
            }
            if(TextUtils.isEmpty(appName)){
                remoteViews.setTextViewText(R.id.tv_title, mContext.getString(R.string.dectect_apk_install));
            } else {
                remoteViews.setTextViewText(R.id.tv_title, mContext.getString(R.string.dectect_apk_install_1, appName));
            }
            remoteViews.setImageViewBitmap(R.id.im_icon, Toolbox.drawableToBitmap(mContext, mContext.getResources().getDrawable(R.drawable.ic_security_guide)));
//            remoteViews.setViewVisibility(R.id.tv_action, View.GONE);
            remoteViews.setTextViewText(R.id.tv_action, mContext.getString(com.lib.duplicatefileremover.R.string.scan));
        }


        int flags;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        } else
            flags = PendingIntent.FLAG_UPDATE_CURRENT;

        PendingIntent resultPendingIntent = PendingIntent.getActivity(mContext, notificationID, resultIntent, flags);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = mContext.getString(R.string.app_name);
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel mChannel = new NotificationChannel(notificationID + "", name, importance);
            manager.createNotificationChannel(mChannel);
        }
        Notification
                notification = new NotificationCompat.Builder(mContext, notificationID + "")
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setCustomContentView(remoteViews)
                .setContentIntent(resultPendingIntent)
                .setSmallIcon(smallIcon)
                .build();
        manager.notify(notificationID, notification);
    }

//    public void fullPower(Context mContext) {
//        if (PreferenceUtils.checkTimeBatteryFull()) {
//            PreferenceUtils.setTimeBatteryFull();
//            if (SystemUtil.checkDNDDoing()) {
//                showNotificationBatteryFull(mContext);
//                SystemUtil.intSound(mContext);
//            }
//        }
//    }

    public void postNotificationHide(Context context, StatusBarNotification sbn) {
        NotificationCompat.Builder ncb;
        try {
            String title = (String) sbn.getNotification().extras.get(EXTRA_TITLE);
            String contextdesc = (String) sbn.getNotification().extras.get(EXTRA_TEXT);
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel channel = new NotificationChannel(context.getString(R.string.app_name), "message", NotificationManager.IMPORTANCE_DEFAULT);
                channel.enableVibration(true);
                nm.createNotificationChannel(channel);
                ncb = new NotificationCompat.Builder(context, context.getString(R.string.app_name));
            } else {
                ncb = new NotificationCompat.Builder(context);
            }
            if (ncb != null) {
                RemoteViews rv = new RemoteViews(context.getPackageName(), R.layout.layout_notification_hide_normal);
                rv.setImageViewBitmap(R.id.icon_iv, Toolbox.loadAppIcon(context, sbn.getPackageName()));
                rv.setTextViewText(R.id.title_tv, title);
                rv.setTextViewText(R.id.content_tv, contextdesc);
                ncb.setContentIntent(sbn.getNotification().contentIntent);
                ncb.setContent(rv);
                ncb.setSmallIcon(R.drawable.ic_notifi_small_hide);
                ncb.setOngoing(false);
                ncb.setAutoCancel(true);
                ncb.setPriority(2);
                ncb.setTicker("");
                nm.notify(ID_NOTIFI_HIDE, ncb.build());
            }
        } catch (Exception e) {
        }
    }

    public void postNotificationSpam(StatusBarNotification sbn, int numberNotifi) {
        Context context = OneSecurityApp.getInstance();
        NotificationCompat.Builder ncb;
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(context.getString(R.string.app_name), "message", NotificationManager.IMPORTANCE_LOW);
            channel.enableVibration(true);
            nm.createNotificationChannel(channel);
            ncb = new NotificationCompat.Builder(context, context.getString(R.string.app_name));
        } else {
            ncb = new NotificationCompat.Builder(context);
        }
        RemoteViews rv = new RemoteViews(context.getPackageName(), R.layout.layout_notification_clean);
        rv.setImageViewBitmap(R.id.icon_iv, Toolbox.loadAppIcon(context, sbn.getPackageName()));
        rv.setTextViewText(R.id.tv_content, numberNotifi + "");
        rv.setOnClickPendingIntent(R.id.tv_clean_spam,
                onButtonNotificationClick(context, R.id.tv_clean_spam));
        ncb.setContent(rv);
        ncb.setSmallIcon(R.drawable.ic_notifi_small_hide);
        ncb.setAutoCancel(true);
        nm.notify(ID_NOTIFI_CLEAN, ncb.build());
    }

    public void cancelNotificationClean(int id) {
        NotificationManager notificationManager = (NotificationManager) OneSecurityApp.getInstance().getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.cancel(id);
    }

    public PendingIntent onButtonNotificationClick(Context mContext, @IdRes int id) {
        Intent intent = new Intent(NotificationUtil.ACTION_NOTIFICATION_BUTTON_CLICK);
        intent.putExtra(NotificationUtil.EXTRA_BUTTON_CLICKED, id);

        int flags;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        } else
            flags = PendingIntent.FLAG_UPDATE_CURRENT;

        return PendingIntent.getBroadcast(mContext, id, intent, flags);
    }


}
