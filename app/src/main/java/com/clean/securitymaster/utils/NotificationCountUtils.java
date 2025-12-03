package com.clean.securitymaster.utils;

import android.content.SharedPreferences;
import java.util.Calendar;

public class NotificationCountUtils {

    private static final String PREF_LAST_NOTIFICATION_DATE = "last_notification_date_timestamp"; // 更改key名以避免潜在混淆
    private static final String PREF_NOTIFICATION_COUNT_TODAY = "notification_count_today";
    private static final int MAX_NOTIFICATIONS_PER_DAY = 2; // 每天最大通知数量

//    private SharedPreferences prefs = PreferenceUtils.preferences;;

    // 建议使用Application Context，避免内存泄漏
//    public NotificationManager() {
//        if (context == null) {
//            throw new IllegalArgumentException("Context cannot be null.");
//        }
//        this.context = context.getApplicationContext(); // 使用Application Context
//        this.prefs = PreferenceUtils.preferences;this.context.getSharedPreferences("app_notifications_prefs", Context.MODE_PRIVATE); // 更改文件名以避免潜在冲突
//    }

    /**
     * 内部辅助方法：获取当前日期（午夜0点的毫秒时间戳）
     */
    private static long getCurrentDateMidnightMillis() {
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);
        return today.getTimeInMillis();
    }

    /**
     * 检查是否可以发送通知
     * 逻辑：
     * 1. 获取上次记录的日期和当日已发送数量。
     * 2. 获取当前日期（午夜0点）。
     * 3. 如果当前日期比上次记录日期晚（即是新的一天），则重置计数并允许发送。
     * 4. 如果仍是同一天，则检查是否达到每日上限。
     * @return true 如果可以发送，false 如果已达到今日上限
     */
    public static boolean canSendNotification() {
        long lastRecordedDateMillis = PreferenceUtils.preferences.getLong(PREF_LAST_NOTIFICATION_DATE, 0);
        int notificationCount = PreferenceUtils.preferences.getInt(PREF_NOTIFICATION_COUNT_TODAY, 0);
        long currentDateMidnightMillis = getCurrentDateMidnightMillis();

        if (currentDateMidnightMillis > lastRecordedDateMillis) {
            // 是新的一天，重置计数。新的一天总是可以发送至少一次。
            resetDailyNotificationCount(currentDateMidnightMillis); // 确保重置
            return true;
        } else {
            // 还是今天，检查是否超过上限
            return notificationCount < MAX_NOTIFICATIONS_PER_DAY;
        }
    }

    /**
     * 发送通知后调用，更新计数
     * 务必在实际通知发送成功后（或确定会发送）调用此方法。
     */
    public static void recordNotificationSent() {
        long lastRecordedDateMillis = PreferenceUtils.preferences.getLong(PREF_LAST_NOTIFICATION_DATE, 0);
        int notificationCount = PreferenceUtils.preferences.getInt(PREF_NOTIFICATION_COUNT_TODAY, 0);
        long currentDateMidnightMillis = getCurrentDateMidnightMillis();

        SharedPreferences.Editor editor = PreferenceUtils.preferences.edit();

        if (currentDateMidnightMillis > lastRecordedDateMillis) {
            // 如果是新的一天，先重置再增加
            editor.putLong(PREF_LAST_NOTIFICATION_DATE, currentDateMidnightMillis);
            editor.putInt(PREF_NOTIFICATION_COUNT_TODAY, 1); // 新的一天的第一次发送
        } else {
            // 还是今天，直接增加计数
            editor.putInt(PREF_NOTIFICATION_COUNT_TODAY, notificationCount + 1);
        }
        editor.apply(); // 使用 apply() 进行异步写入，避免阻塞 UI 线程
    }

    /**
     * 重置每日通知计数。主要由 canSendNotification 内部调用。
     * @param newDateMillis 新的日期毫秒值（午夜0点）
     */
    private static void resetDailyNotificationCount(long newDateMillis) {
        PreferenceUtils.preferences.edit()
                .putLong(PREF_LAST_NOTIFICATION_DATE, newDateMillis)
                .putInt(PREF_NOTIFICATION_COUNT_TODAY, 0) // 重置为0
                .apply();
    }

    // 可以在需要时添加一些用于调试的方法
    public static int getCurrentNotificationCount() {
        return PreferenceUtils.preferences.getInt(PREF_NOTIFICATION_COUNT_TODAY, 0);
    }

    public static long getLastNotificationDate() {
        return PreferenceUtils.preferences.getLong(PREF_LAST_NOTIFICATION_DATE, 0);
    }
}
