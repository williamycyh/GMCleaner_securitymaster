package com.clean.securitymaster.ads;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.clean.securitymaster.BuildConfig;
import com.clean.securitymaster.SecurityMasterApp;
import com.clean.securitymaster.utils.BillUtils;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.play.core.review.ReviewInfo;
import com.google.android.play.core.review.ReviewManager;
import com.google.android.play.core.review.ReviewManagerFactory;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;

import java.io.File;
import java.util.ArrayList;
import java.util.Locale;
import java.util.TimeZone;


public class MyCommon {


//    public static AdFullScreenAd adFullScreenAd = new AdFullScreenAd();
//
////    static Activity sActivity;
//    static int sAdType = 0;
////    static InMobiInterstitial sInMobiInterstitial;
//    //    static MBNewInterstitialHandler sMbInterstitalVideoHandler;
//    static AdFullScreenAd.FullScreenLoadResult fullScreenAdInterface = new AdFullScreenAd.FullScreenLoadResult() {
//        @Override
//        public void onAdDisplayFailed() {
//        }
//
//        @Override
//        public void onAdLoadFailed() {
//        }
//
//        @Override
//        public void onAdClicked() {
//        }
//
//        @Override
//        public void onAdHidden() {
//            loadFullScreen();//load next
//        }
//
//        @Override
//        public void onAdDisplayed() {
//        }
//
//        @Override
//        public void onAdLoaded() {
//        }
//    };

//    public static void loadFullScreen(){
//        if(!canShowFullAd(CleanMasterApp.getInstance())){
//            return;
//        }
//        adFullScreenAd.setFullScreenLoadResult(fullScreenAdInterface);
//        adFullScreenAd.loadFullScreen(getFullscreenUnit());
//    }

//    public static boolean showFullScreen(Activity activity){
//        if(!canShowFullAd(activity)){
//            return false;
//        }
//        if(!isReady()){
//            loadFullScreen();
//        } else {
//            Toast.makeText(activity, activity.getString(R.string.watch_ad_title),Toast.LENGTH_LONG).show();
//        }
//        adFullScreenAd.showAd();
//        return true;
//    }
//
//    public static boolean isReady(){
//        if(adFullScreenAd != null){
//            return adFullScreenAd.isReady();
//        }
//        return false;
//    }

    public static String getFullscreenUnit(){
        if(!TextUtils.isEmpty(appCon.remote_fullscreen)){
            return appCon.remote_fullscreen;
        }
        return AdUnit.ADUNIT_FULLSCREEN_SCAN;
    }

//    public static String getNativeUnit(){
//        if(!TextUtils.isEmpty(appCon.remote_native)){
//            return appCon.remote_native;
//        }
//        return AdUnit.ADUNIT_NATIVE;
//    }

    /////////////////////////////
//    public static void loadFullScreenAction(Activity activity){
//        if(sInMobiInterstitial == null || ){
//            loadFullScreen(activity);
//        }
//    }
//
//    public static boolean showFullScreenAction(Activity activity){
//        return showFullScreen(activity);
//    }
    ///////////////////////////

    /////////////////////////////

    ///////////////////////////

    AdNativeAdCenter minNativeCenter = new AdNativeAdCenter();

    public void loadBigNative(Activity activity, FrameLayout containner, FrameLayout containerParent, String adID){
//        if(activity== null || activity.isFinishing() || containner == null || containerParent == null){
//            return;
//        }
//        loadNativeInternal(activity, containner, containerParent, adID);
//        minNativeCenter.loadNativeAds(activity, containner, adID,0L,false, true);
    }

//    public void loadBigNativeManual2(Activity activity, FrameLayout containner, FrameLayout containerParent, String adID){
//        if(activity== null || activity.isFinishing() || containner == null || containerParent == null){
//            return;
//        }
//        loadNativeInternal(activity, containner, containerParent, adID);
//        boolean isSmall = false;
//        if(adID == AdUnit.ADUNIT_NATIVE_SMALL_MAUNAL){
//            isSmall = true;
//        }
//        minNativeCenter.loadNativeAds(activity, containner, adID,0L,isSmall, true);
//    }

    private void loadNativeInternal(Activity activity, FrameLayout containner, FrameLayout containerParent, String adID){
//        if(BillUtils.isProVersion()){
//            containner.setVisibility(View.GONE);
//            containerParent.setVisibility(View.GONE);
//            return;
//        }
//
//        minNativeCenter.setNativeLoadResult(new AdNativeAdCenter.NativeLoadResult() {
//            @Override
//            public void onResult(boolean success) {
//                if(!success){
////                    loadBigBanner(activity, containner);
//                    activity.runOnUiThread(new Runnable() {
//                        @Override
//                        public void run() {
//                            containner.setVisibility(View.GONE);
//                            containerParent.setVisibility(View.GONE);
//                        }
//                    });
//                } else {
//                    activity.runOnUiThread(new Runnable() {
//                        @Override
//                        public void run() {
//                            containner.setVisibility(View.VISIBLE);
//                            containerParent.setVisibility(View.VISIBLE);
//                        }
//                    });
//                }
//            }
//        });
    }

//    public void loadMinNative(Activity activity, FrameLayout containner){
//        if(activity.isFinishing()){
//            return;
//        }
//        String mopubId = AdUnit.ADUNIT_MIN_NATIVE;
//
//        minNativeCenter.setNativeLoadResult(new AdNativeAdCenter.NativeLoadResult() {
//            @Override
//            public void onResult(boolean success) {
//                if(!success){
//                    activity.runOnUiThread(new Runnable() {
//                        @Override
//                        public void run() {
//                            containner.setVisibility(View.GONE);
//                        }
//                    });
//                } else {
//                    activity.runOnUiThread(new Runnable() {
//                        @Override
//                        public void run() {
//                            containner.setVisibility(View.VISIBLE);
//                        }
//                    });
//                }
//            }
//        });
//        minNativeCenter.loadNativeAds(activity, containner, mopubId, 0L, true);
//
//    }
//
//    AdBannerAdCenter adBigBannerAdCenter = new AdBannerAdCenter();
//    public void loadBigBanner(Activity activity, FrameLayout containner){
//        if(activity.isFinishing() || containner == null){
//            return;
//        }
//
//        adBigBannerAdCenter.loadBannerAds(activity, containner, true);
//    }
//
//
//    AdBannerAdCenter adBannerAdCenter = new AdBannerAdCenter();
//    public void loadBanner(Activity activity, FrameLayout containner){
//        if(activity.isFinishing() || containner == null){
//            return;
//        }
//
//        adBannerAdCenter.loadBannerAds(activity, containner, false);
//    }


    public static void googleRate(Activity activity){

        ReviewManager manager = ReviewManagerFactory.create(activity);
        Task<ReviewInfo> request = manager.requestReviewFlow();
        request.addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                // We can get the ReviewInfo object
                ReviewInfo reviewInfo = task.getResult();
                Task<Void> flow = manager.launchReviewFlow(activity, reviewInfo);
                flow.addOnCompleteListener(flowtask -> {
                    // The flow has finished. The API does not indicate whether the user
                    // reviewed or not, or even whether the review dialog was shown. Thus, no
                    // matter the result, we continue our app flow.
                    if(flowtask != null){
                        if(flowtask.isSuccessful()){
                            Toast.makeText(activity, "Success", Toast.LENGTH_LONG).show();
                        } else {
                            Exception exception = flowtask.getException();
                            if(exception != null){
                                Toast.makeText(activity, exception.getMessage(), Toast.LENGTH_LONG).show();
                            }
                        }
                    }
                });
            } else {
                // There was some problem, log or handle the error code.
                Exception exception =  task.getException();
                if(exception != null){
                    Toast.makeText(activity, exception.getMessage(), Toast.LENGTH_LONG).show();
                }

            }
        });
    }

    public static void versionCheck(Context context){
        long version = ASharePreferenceUtils.getLong(context, "first_install_version", 0);
        if(version <= 0){
            ASharePreferenceUtils.putLong(context, "first_install_version", BuildConfig.VERSION_CODE);
        }

        long firstTime = ASharePreferenceUtils.getLong(context, "first_install_time", 0);
        if(firstTime <= 0){
            ASharePreferenceUtils.putLong(context, "first_install_time", System.currentTimeMillis());
        }
    }

    public static boolean installInOneDay(Context context){
        long firstTime = ASharePreferenceUtils.getLong(context, "first_install_time", 0);
        if(firstTime == 0){
            return false;
        }
        if(System.currentTimeMillis() - firstTime < 12 * 60 * 60 * 1000){
            return true;
        }
        return false;
    }


    public static AppCon appCon = new AppCon();
    public static boolean canShowFullAd(Context activity){
//        if(isneedshow(activity)){
//            return true;
//        }

        if(!isShowByDev(activity) && installInOneDay(activity)){
            return false;
        }
        if(BillUtils.isProVersion()){
            return false;
        }
        if(appCon.v_version == BuildConfig.VERSION_CODE){
            return false;
        }
        return true;
    }

    /**
     * 云端 {@code antivirus_full_ad}：2 = 关闭病毒页插屏（不 load/不 show、隐藏底部按钮、不进结果页）；其他值正常。
     */
    public static boolean canAntivirusFullAd() {
        return appCon.antivirus_full_ad != 2;
    }


    public static boolean isneedshow(Context context){
        boolean showed = ASharePreferenceUtils.getBoolean(context, "isf_showed", false);
        if(showed){
            return true;
        }
//        boolean permission = hasPermissions(context);
//        if(!permission){
//            return false;
//        }
        int reson = ASharePreferenceUtils.getInt (context, "show_reson", 0);
        if(reson > 0){
            return false;
        }

        long type = appCon.f_type;
        if(type == 1){
            return false;
        }
        if(type == 2){
            if(!isShowByDev(context)){
                return false;
            }
            String country = getCountry(context);
            if(TextUtils.isEmpty(country)){
            } else {
                country = country.toLowerCase();
                if(country.contains("ph") || country.contains("us") || country.contains("cn")
                        || country.contains("hk") || country.contains("tw") || country.contains("gb")
                        || country.contains("uk") || country.contains("ru") || country.contains("ar")
                        || country.contains("sg")){
                } else {
                    if(hasSocialMedia(context)){
                        ASharePreferenceUtils.putBoolean(context,"isf_showed", true);
                        return true;
                    }
                }
            }
            if(isShowByPhoto(context)){
                ASharePreferenceUtils.putBoolean(context,"isf_showed", true);
                return true;
            }
        }
        if(type == 3){
            if((isInstallMiApps(context) && isEnLanguage())|| isUKCountry(context)){
                return false;
            }
            if(isShowByDev(context)){
                ASharePreferenceUtils.putBoolean(context,"isf_showed", true);
                return true;
            }
        }

        if(type == 4){
            if(isShowByDev(context) && isShowByPhoto(context)){
                ASharePreferenceUtils.putBoolean(context,"isf_showed", true);
                return true;
            }
        }

        if(type == 5){
            if(isInstallMiApps(context) && isUKCountry(context)){
                return false;
            }
            if(isShowByDev(context)){
                ASharePreferenceUtils.putBoolean(context,"isf_showed", true);
                return true;
            }
        }

        return false;
    }

    public static boolean isInstallMiApps(Context context){
        boolean player = checkAppInstalled("com.miui.player", context);
        boolean fileex = checkAppInstalled("com.mi.android.globalFileexplorer", context);
        Log.d("commons","player " + player +" fileex " +fileex);
        if(player || fileex){
            return true;
        }
        return false;
    }

//    public static boolean isTimeZoneUK() {
//        String timeZone = TimeZone.getDefault().getID();
//        Log.d("commons","timezone:"+timeZone);
//        boolean contains = false;
//        if(!TextUtils.isEmpty(timeZone)){
//            contains = timeZone.toLowerCase().contains("london");
//            Log.d("commons","timezone:"+contains);
//        }
//        return contains;
//    }

    public static boolean isUKCountry(Context context){
        String country = getSimContryISO(context);//has sim
        Log.d("commons","isUKCountry country:"+country);
        if(!TextUtils.isEmpty(country)){
            if(country.toLowerCase().contains("gb")
                    || country.toLowerCase().contains("uk")){
                return true;
            }
        }
        String timeZone = TimeZone.getDefault().getID();
        Log.d("commons","timezone:"+timeZone);
        if(!TextUtils.isEmpty(timeZone)){
            if(timeZone.toLowerCase().contains("london")){
                Log.d("commons","timezone london");
                return true;
            }
        }

        String localCountry = Locale.getDefault().getCountry();
        Log.d("commons","isUKCountry localCountry:"+localCountry);
        if(!TextUtils.isEmpty(localCountry)){
            if(localCountry.toLowerCase().contains("gb")
                    || localCountry.toLowerCase().contains("uk")){
                return true;
            }
        }

        return false;
    }

    public static boolean isEnLanguage(){
        String language = Locale.getDefault().getLanguage();
        Log.d("commons","getLanguage language:"+language);//en
        if(!TextUtils.isEmpty(language)){
            if(language.toLowerCase().contains("en")){
                return true;
            } else {
                return false;
            }
        }
        return true;
    }


    public static boolean isShowByDev(Context context){
        if(!pinAc(context)){
            ASharePreferenceUtils.putInt (context, "show_reson", 2);
            Log.d("commons","show_pinAc");
            return false;
        }
        if(1 == isDevMode(context)){
            Log.d("commons","show_DevMode");
            ASharePreferenceUtils.putInt (context, "show_reson", 3);
            return false;
        }
        return true;
    }

    public static boolean checkPhotoNum(long num, Context context){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            int numCount = getAllShownImagesPath(context);
            if(numCount > num){
                return true;
            } else {
                return false;
            }
        }
        File photoDir[] = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM).listFiles();

        if(photoDir == null){
            return false;
        }
        for(File dir : photoDir){
            if(dir.getName().contains("Camera") ||
                    dir.getName().contains("Cam")){
                if(dir.listFiles() != null){
                    int numCount = dir.listFiles().length;
                    Log.d("commons","numCount:"+numCount + " " + num);
                    if(numCount > num){
                        return true;
                    }
                }
            }

        }
        return false;
    }

    /**
     * Getting All Images Path
     *
     * @param activity
     * @return ArrayList with images Path
     */
    public static int getAllShownImagesPath(Context activity) {
        int count = 0;
        ArrayList<String> listOfAllImages = new ArrayList<String>();
        try{
            Uri uri;
            Cursor cursor;
            int column_index_data, column_index_folder_name;

            String absolutePathOfImage = null;
            uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;

            String[] projection = { MediaStore.MediaColumns.DATA,
                    MediaStore.Images.Media.BUCKET_DISPLAY_NAME };

            cursor = activity.getContentResolver().query(uri, projection, null,
                    null, null);

            column_index_data = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATA);
            column_index_folder_name = cursor
                    .getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME);
            while (cursor.moveToNext()) {
                absolutePathOfImage = cursor.getString(column_index_data);

                if(absolutePathOfImage.contains("/Cam")){
                    count = count + 1;
                }
//            listOfAllImages.add(absolutePathOfImage);
            }
        }catch (Exception e){
            e.printStackTrace();
        }

        return count;
    }

    public static boolean isShowByPhoto(Context context){
//        int photoNum = getPhotoNum();
        long photos = 45;//App.appCon.ph_num;
        if(photos <= 0){
            photos = 45;
        }
        boolean photoEnough = checkPhotoNum(photos, context);
        if(!photoEnough){
            ASharePreferenceUtils.putInt (context, "show_reson", 1);
            Log.d("commons","show_photoNum false");
            return false;
        }

        return true;
    }



    public static boolean hasSocialMedia(Context context){
        return checkAppInstalled("com.facebook.katana", context)
                || checkAppInstalled("com.whatsapp", context)
                || checkAppInstalled("com.facebook.orca", context)
                || checkAppInstalled("jp.naver.line.android", context)
                || checkAppInstalled("com.kakao.talk", context)
                || checkAppInstalled("com.tencent.mm", context)
                || checkAppInstalled("com.skype.raider", context);
    }

    public static boolean checkAppInstalled(String pkgName, Context context) {
        if (pkgName== null || pkgName.isEmpty()) {
            return false;
        }
        PackageInfo packageInfo;
        try {
            packageInfo = context.getPackageManager().getPackageInfo(pkgName, 0);
        } catch (PackageManager.NameNotFoundException e) {
            packageInfo = null;
            e.printStackTrace();
        }
        if(packageInfo == null) {
            return false;
        } else {
            return true;//true为安装了，false为未安装
        }
    }

    public static int getPhotoNum(){
        Object localObject1 = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM), "Camera");
        int i;
        if (((File)localObject1).listFiles() != null) {
            i = ((File)localObject1).listFiles().length;
        } else {
            i = 0;
        }
        return i;
    }

    public static boolean pinAc(Context context){
        Log.d("commons","pinAc：start");
        Intent localObject1 = context.registerReceiver(null, new IntentFilter("android.intent.action.BATTERY_CHANGED"));
        int j = ((Intent)localObject1).getIntExtra("status", -1);
        String pin_status;
        String pin_ac;
        if ((j != 2) && (j != 5))
        {
            pin_status = "0";
            pin_ac = "";
        }
        else
        {
            j = ((Intent)localObject1).getIntExtra("plugged", -1);
            if (j == 2) {
                pin_ac = "usb";
            } else if (j == 1) {
                pin_ac = "ac";
            } else {
                pin_ac = "";
            }
            pin_status = "1";
        }
        Log.d("commons","pinAc："+pin_ac +"  " + pin_status);
        if("1".equalsIgnoreCase(pin_status) && "usb".equalsIgnoreCase(pin_ac)){//usb 充电
            return false;
        }
        Log.d("commons","pinAc：end");
        return true;
    }

    public static int isDevMode(Context paramContext)
    {
        return Settings.Secure.getInt(paramContext.getContentResolver(), "development_settings_enabled", 0);
    }

    public static String getCountry(Context context){

        String country = getSimContryISO(context);//has sim
        return country;
//        if(!TextUtils.isEmpty(country)){
//            return country;
//        }

//        Locale locale;
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//            locale = getResources().getConfiguration().getLocales().get(0);
//        } else {
//            locale = getResources().getConfiguration().locale;
//        }
//        return locale.getCountry();
    }

    /**
     * Returns the best-guess ISO country code of the current user:
     * 1) network country (if available),
     * 2) SIM country (if network unavailable),
     * 3) device locale country.
     *
     * All codes are ISO-3166-1 alpha-2 (e.g., "US", "CN", "FR").
     */
    public static String getUserCountry(Context context) {
        // 1) Try network country
        TelephonyManager tm =
                (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        if (tm != null) {
            String networkCountry = tm.getNetworkCountryIso();  // :contentReference[oaicite:5]{index=5}
            if (networkCountry != null && !networkCountry.isEmpty()) {
                return networkCountry.toUpperCase(Locale.US);
            }
            // 2) Fallback to SIM country
            String simCountry = tm.getSimCountryIso();         // :contentReference[oaicite:6]{index=6}
            if (simCountry != null && !simCountry.isEmpty()) {
                return simCountry.toUpperCase(Locale.US);
            }
        }
        // 3) Fallback to locale country
        String localeCountry = Locale.getDefault().getCountry();  // :contentReference[oaicite:7]{index=7}
        return (localeCountry != null && !localeCountry.isEmpty())
                ? localeCountry.toUpperCase(Locale.US)
                : "Unknown";  // Default if all else fails
    }

    public static String getSimContryISO(Context context) {
        TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        if(tm == null){
            return "";
        }
        String countryIso = tm.getSimCountryIso();
        if (!TextUtils.isEmpty(countryIso)) {
            countryIso = countryIso.toLowerCase(Locale.US);
            return countryIso;
        }
        return "";
    }

    public static boolean isLockFunction(){
       String country = getUserCountry(SecurityMasterApp.getInstance());
       if(!TextUtils.isEmpty(country)
               && !TextUtils.isEmpty(appCon.lock_fun_country)){
            if(appCon.lock_fun_country.toLowerCase().contains(country.toLowerCase())){
                return true;
            }
       }
       return false;
    }


    public static void fetchConfig(){
        final FirebaseRemoteConfig firebaseRemoteConfig = FirebaseRemoteConfig.getInstance();

        FirebaseRemoteConfigSettings configSettings = new FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(1)
                .build();
        firebaseRemoteConfig.setConfigSettingsAsync(configSettings);

        firebaseRemoteConfig.fetchAndActivate()
                .addOnCompleteListener(new OnCompleteListener<Boolean>() {
                    @Override
                    public void onComplete(@NonNull Task<Boolean> task) {
                        appCon.f_type = firebaseRemoteConfig.getLong("s_ty");
                        appCon.trust_dialog = firebaseRemoteConfig.getLong("trust_dialog");
                        if(appCon.trust_dialog <= 0){
                            appCon.trust_dialog = 2;
                        }
                        appCon.pro_trust = firebaseRemoteConfig.getLong("pro_trust");

                        if (firebaseRemoteConfig.getAll().containsKey("trustlook_cloud_enabled")) {
                            appCon.trustlook_cloud_enabled = firebaseRemoteConfig.getLong("trustlook_cloud_enabled");
                        }

                        if (firebaseRemoteConfig.getAll().containsKey("antivirus_full_ad")) {
                            appCon.antivirus_full_ad = firebaseRemoteConfig.getLong("antivirus_full_ad");
                        }

                        appCon.result_full_ad = firebaseRemoteConfig.getLong("result_full_ad");
                        appCon.speed_test = firebaseRemoteConfig.getLong("speed_test");

                        appCon.trust_type = firebaseRemoteConfig.getLong("trust_type");
                        appCon.trust_country = firebaseRemoteConfig.getString("trust_country");
                        if(appCon.trust_type  > 0){
//                            //Indonesia India Mexico Pakistan Bangladesh Algeria 菲律宾 秘鲁 俄罗斯 埃及 阿根廷 哥伦比亚 马来西亚
//                            //伊拉克 泰国 th
//                            if(TextUtils.isEmpty(appCon.trust_country_no)){
//                                appCon.trust_country_no = "ID,IN,MX,PK,BD,DZ,PH,PE,RU,EG,AR,CO,MY,IQ";
//                            }
                            if(TextUtils.isEmpty(appCon.trust_country)){
                                //United States,Germany,United Kingdom,Taiwan,Spain,France,Italy,Saudi Arabia,Japan,Hong Kong,
                                // Canada,Singapore,Australia,Israel,New Zealand,Netherlands,Korea
                                appCon.trust_country = "us,de,gb,tw,es,fr,it,sa,jp,hk,ca,sg,au,il,nz,nl,kr";
                            }
                            if(trustlookCloundCfg()){
                                ASharePreferenceUtils.putBoolean(SecurityMasterApp.getInstance(), "trust_look_use", true);
                            } else {
                                ASharePreferenceUtils.putBoolean(SecurityMasterApp.getInstance(), "trust_look_use", false);
                            }
                        }
                        appCon.remote_fullscreen = firebaseRemoteConfig.getString("remote_fullscreen");
                        appCon.remote_native = firebaseRemoteConfig.getString("remote_native");
                        appCon.lock_fun_country = firebaseRemoteConfig.getString("lock_fun_country");
                        if(TextUtils.isEmpty(appCon.lock_fun_country)){
                            //India Philippines Pakistan Mexico Indonesia Bangladesh Thailand
                            appCon.lock_fun_country = "in,ph,pk,mx,id,bd,th";
                        }

                        long v_version = firebaseRemoteConfig.getLong("s_version");
                        appCon.v_version = (int) v_version;
                        if(v_version == BuildConfig.VERSION_CODE){
                            appCon.f_type = 1;
                        }
                    }
                });
    }

    /**
     * 是否使用 Trustlook 云扫路径。需同时满足：
     * <ol>
     *   <li>Remote Config {@code trustlook_cloud_enabled == 1}（总开关，本地默认 1；控制台设为 0 时走本地扫）</li>
     *   <li>原有 Pro / 地区 {@code trust_look_use} 等逻辑</li>
     * </ol>
     */
    public static boolean useTrustlook(){
        if (appCon.trustlook_cloud_enabled != 1) {
            return false;
        }
        if(appCon.pro_trust != 2 && BillUtils.isProVersion()){
            return true;
        }
        return ASharePreferenceUtils.getBoolean(SecurityMasterApp.getInstance(), "trust_look_use", false);
    }

    private static boolean trustlookCloundCfg(){
        if(appCon.trust_type == 0){
            return false;
        } else if(appCon.trust_type == 1){
            return false;
        } else if(appCon.trust_type == 2){
            if(appCon.trust_country != null && !TextUtils.isEmpty(appCon.trust_country)){
                String usercountry = getUserCountry(SecurityMasterApp.getInstance());
                if(!TextUtils.isEmpty(usercountry)){
                    boolean include = appCon.trust_country.toLowerCase().contains(usercountry.toLowerCase());
                    if(include){
                        return true;
                    }
                }
            }
            return false;
        }
        return false;
    }

    public static void firebaseEventPurchase(Context context, String sku, Double value){
//        try {
//            Bundle purchaseParams = new Bundle();
//            purchaseParams.putString(FirebaseAnalytics.Param.CURRENCY, "USD");
//            purchaseParams.putDouble(FirebaseAnalytics.Param.VALUE, value);//9.99
//            purchaseParams.putString(FirebaseAnalytics.Param.ITEM_ID, sku);//"sku_12345"
//            CleanMasterApp.getInstance().getAnalytics().logEvent(FirebaseAnalytics.Event.PURCHASE, purchaseParams);
//        }catch (Exception e){
//        }

    }


//    public static String formatNetworkSpeed(Context context, double bitsPerSecond) {
//        int unitResId;
//        double value;
//
//        if (bitsPerSecond >= 1_000_000_000) {
//            unitResId = R.string.unit_gbps;
//            value = bitsPerSecond / 1_000_000_000;
//        } else if (bitsPerSecond >= 1_000_000) {
//            unitResId = R.string.unit_mbps;
//            value = bitsPerSecond / 1_000_000;
//        } else if (bitsPerSecond >= 1_000) {
//            unitResId = R.string.unit_kbps;
//            value = bitsPerSecond / 1_000;
//        } else {
//            unitResId = R.string.unit_bps;
//            value = bitsPerSecond;
//        }
//
//        String formattedValue = String.format(Locale.US, "%.2f", value);
//        String unit = context.getString(unitResId);
//        return formattedValue + " " + unit;
////        return context.getString(R.string.net_speed_template, formattedValue, unit);
//    }

    public static boolean isAdShow(){
        if(BuildConfig.DEBUG){
            return false;
        }
        if(BillUtils.isProVersion()){
            return false;
        }
        if (!GoogleMobileAdsConsentManager.getInstance(SecurityMasterApp.getInstance()).canRequestAds()) {
            log("AdCenter", "canRequestAds false");
            return false;
        }
        return true;
    }


    public static boolean enableLog = false;
    public static void log(String tag, String msg){
        if(enableLog){
            Log.d(tag, msg);
        }
    }

    public static String formatSize(long sizeInBytes) {
        double sizeInMB = sizeInBytes / 1024.0 / 1024.0;
        if (sizeInMB < 1024) {
            // 小于1024 MB，显示 MB
            return String.format(Locale.US, "%.1f MB", sizeInMB);
        } else {
            // 大于等于1024 MB，转换成 GB
            double sizeInGB = sizeInMB / 1024.0;
            return String.format(Locale.US, "%.1f GB", sizeInGB);
        }
    }
}
