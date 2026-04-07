//package com.clean.securitymaster.ads;
//
//import android.app.Application;
//
////import com.applovin.mediation.MaxAd;
////import com.applovin.mediation.MaxAdListener;
////import com.applovin.mediation.MaxError;
////import com.applovin.mediation.ads.MaxAppOpenAd;
//import com.clean.securitymaster.BuildConfig;
//
//public class SplashOpenAdManager{
//    private static final String TAG = "SplashOpenAdManager";
//    private final Application application;
//    private final String adUnitId;
////    private MaxAppOpenAd appOpenAd;
//
//    public boolean canShowOpenAdOnMain = false;
//
//    public SplashOpenAdManager(Application application, String adUnitId) {
//        this.application = application;
//        this.adUnitId = adUnitId;
//    }
//
//    public void loadAd() {
////        if(BuildConfig.DEBUG){
////            return;
////        }
////        if(!MyCommon.canShowFullAd(application)){
////            return;
////        }
////        if(!MyCommon.isAdShow()){
////            return;
////        }
////        if (appOpenAd == null) {
////            appOpenAd = new MaxAppOpenAd(adUnitId, application);
////            appOpenAd.setListener(this);
////        }
////        if (!appOpenAd.isReady()) {
////            appOpenAd.loadAd();
////        }
////        MyCommon.log(TAG,"loadAd start");
//    }
//
//    public boolean showOpenAd(){
////        if(appOpenAd != null && appOpenAd.isReady()
////                && MyCommon.isAdShow() && MyCommon.canShowFullAd(application)){
////            MyCommon.log(TAG,"showOpenAd");
////            canShowOpenAdOnMain = false;
////            appOpenAd.showAd();
////            return true;
////        }
//        return false;
//    }
////
////    // -------------------------
////    // MaxAdListener 接口
////    // -------------------------
////
////    @Override
////    public void onAdLoaded(MaxAd ad) {
////        MyCommon.log(TAG,"loaded");
////    }
////
////    @Override public void onAdLoadFailed(String adUnitId, MaxError error) {
////        MyCommon.log(TAG,"onAdLoadFailed");
////    }
////
////    @Override public void onAdDisplayed(MaxAd ad) {}
////
////    @Override public void onAdClicked(MaxAd ad) {}
////
////    @Override
////    public void onAdHidden(MaxAd ad) {
////        loadAd();
////    }
////
////    @Override
////    public void onAdDisplayFailed(MaxAd ad, MaxError error) {
////        loadAd();
////    }
//}
