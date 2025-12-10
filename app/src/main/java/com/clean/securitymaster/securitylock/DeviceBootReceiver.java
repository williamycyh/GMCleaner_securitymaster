//package com.clean.securitymaster.lock.receiver;
//
//import android.content.BroadcastReceiver;
//import android.content.Context;
//import android.content.Intent;
//
//import androidx.annotation.NonNull;
//import androidx.work.OneTimeWorkRequest;
//import androidx.work.WorkManager;
//
//import com.clean.securitymaster.lock.base.AppConstants;
//import com.clean.securitymaster.lock.services.AppLoaderWorkder;
//import com.clean.securitymaster.lock.services.BackgroundManager;
////import com.clean.securitymaster.lock.services.AppLockerService;
//import com.clean.securitymaster.lock.services.LockService;
//import com.clean.securitymaster.lock.utils.LogUtil;
//import com.clean.securitymaster.lock.utils.SpUtil;
//
//import java.util.concurrent.TimeUnit;
//
//
//public class BootBroadcastReceiver extends BroadcastReceiver {
//    @Override
//    public void onReceive(@NonNull Context context, Intent intent) {
//        LogUtil.i("Boot service....");
//        //TODO: pie compatable done
//       // context.startService(new Intent(context, LoadAppListService.class));
////        if (SpUtil.getInstance().getBoolean(AppConstants.LOCK_STATE, false)) {
//////            BackgroundManager.getInstance().init(context).startService(AppLockerService.class);
////
////            BackgroundManager.getInstance().init(context).startService(LockService.class);
//////            BackgroundManager.getInstance().init(context).startAlarmManager();
////        }
//
//        WorkManager.getInstance(context).enqueue(
//                new OneTimeWorkRequest.Builder(AppLoaderWorkder.class)
//                        .setInitialDelay(3, TimeUnit.SECONDS) // 延迟几秒启动，系统稳定后再跑
//                        .build()
//        );
//    }
//}
