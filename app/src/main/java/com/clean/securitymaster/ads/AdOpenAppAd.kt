package com.clean.securitymaster.ads

import android.app.Activity
import android.text.TextUtils
import android.util.Log
//import com.applovin.mediation.MaxAd
//import com.applovin.mediation.MaxAdListener
//import com.applovin.mediation.MaxError
//import com.applovin.mediation.ads.MaxAppOpenAd
import com.clean.securitymaster.BuildConfig
import com.clean.securitymaster.ads.MyCommon.appCon

class AdOpenAppAd: AdCenter() {
    //    val TAG = "FullScreenAd"
//    var activity:Activity? = null
//
//    public fun setFullScreenLoadResult(result: OpenAdLoadResult){
//        mOpenAdLoadResult = result
//    }
//    var mOpenAdLoadResult: OpenAdLoadResult? = null
//    interface OpenAdLoadResult{
//        fun onAdLoaded()
//        fun onAdDisplayed()
//        fun onAdHidden()
//        fun onAdClicked()
//        fun onAdLoadFailed()
//        fun onAdDisplayFailed()
//    }
//
//    override fun initQueue() {
//        if(BuildConfig.DEBUG){
//            return
//        }
//
//        queue.offer(Ad_Type_Mopub)
////        queue.offer(Ad_Type_IRONSOURCE)
//    }
//    var admobclicked = false
//
//    var mopubId = ""
//    var admobId = ""
//    var fbId = ""
//    fun loadFullScreen(activity: Activity, mopubId: String){
//        if(!isAdShow()){
//            return
//        }
//        initQueue()
//        this.mopubId = mopubId
//        this.activity = activity
////        this.admobId = admobId
////        this.fbId = fbId
//        loadByOrder()
//    }
//
//    fun loadByOrder(){
//        var type = queue.poll()
//
//        if(type == Ad_Type_Mopub && !TextUtils.isEmpty(mopubId)){
//            Log.d(TAG, "loadByOrder Ad_Type_Mopub")
//            loadMopubDelay()
//        } else if(type == Ad_Type_IRONSOURCE){
//            Log.d(TAG, "loadByOrder Ad_Type_IRONSOURCE")
////            loadIronAd()
//        }
//    }
//
//    fun showAd(): Boolean{
//        if(appCon.v_version == BuildConfig.VERSION_CODE){
//            return false
//        }
//        if(mInterstitial?.isReady == true){
//            mInterstitial?.showAd()
//            mInterstitial = null
//            loadByOrder()
//            return true
//        }
//        return false
//    }
//
//    fun isReady(): Boolean{
//        if(mInterstitial?.isReady == true
////                || IronSource.isInterstitialReady()
////                || mAdmobInterstitialAd?.isLoaded == true
////                || isFbReady()
//        ){
//            return true
//        }
//        return false
//    }
//
//    ///////////////////////mopub///////////////////
//    fun loadMopubDelay(){
//        if(MoPubInited){
//            loadMopub()
//        } else {
//            android.os.Handler().postDelayed({
//                loadMopubDelay()
//            }, 100)
//        }
//    }
//
//    var failCount = 0;
//    var maxLinstener = object : MaxAdListener {
//        override fun onAdLoaded(ad: MaxAd) {
//            Log.d(TAG, "onAdLoaded:")
//            mOpenAdLoadResult?.onAdLoaded()
//        }
//
//        override fun onAdDisplayed(ad: MaxAd) {
//            mOpenAdLoadResult?.onAdDisplayed()
//        }
//
//        override fun onAdHidden(ad: MaxAd) {
//            mOpenAdLoadResult?.onAdHidden()
//            Log.d(TAG, "onAdHidden:")
//        }
//
//        override fun onAdClicked(ad: MaxAd) {
//            Log.d(TAG, "onAdClicked:")
//            mOpenAdLoadResult?.onAdClicked()
//        }
//
//        override fun onAdLoadFailed(adUnitId: String, error: MaxError) {
//            if(queue.size <= 0 && failCount < 3){
//                queue.offer(Ad_Type_Mopub)
//                failCount = failCount + 1;
//            }
//            loadByOrder()
//            Log.d(TAG, "onAdLoadFailed:")
//            mOpenAdLoadResult?.onAdLoadFailed()
//        }
//
//        override fun onAdDisplayFailed(ad: MaxAd, error: MaxError) {
//            Log.d(TAG, "onAdDisplayFailed:")
//            mOpenAdLoadResult?.onAdDisplayFailed()
//        }
//
//    }
//    var mInterstitial:MaxAppOpenAd? = null
//    fun loadMopub(){
//        mInterstitial = MaxAppOpenAd(mopubId, activity!!) // MaxInterstitialAd(mopubId, activity)
//        mInterstitial?.setListener(maxLinstener)
//
//        // Load the first ad
//        mInterstitial?.loadAd()
//    }
//
//    fun isMopubReady(){
//        mInterstitial?.isReady
//    }
//
//    fun showMopub(){
//        mInterstitial?.showAd()
//    }
    override fun initQueue() {
        TODO("Not yet implemented")
    }
}