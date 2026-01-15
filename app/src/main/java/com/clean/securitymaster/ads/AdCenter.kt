package com.clean.securitymaster.ads

import android.content.Context
import android.net.Uri
import android.util.Base64
import android.util.Log
//import com.applovin.mediation.MaxSegment
//import com.applovin.mediation.MaxSegmentCollection
//import com.applovin.sdk.AppLovinMediationProvider
//import com.applovin.sdk.AppLovinSdk
//import com.applovin.sdk.AppLovinSdkInitializationConfiguration
import com.google.android.gms.common.util.CollectionUtils.listOf
//import com.inmobi.sdk.InMobiSdk
import org.json.JSONObject
import java.io.UnsupportedEncodingException
import java.util.LinkedList
import java.util.Queue


abstract class AdCenter {
    var queue: Queue<Int> = LinkedList<Int>()
    companion object{
        val TAG = "AdCenter"
        private var appOpenAdManager: AppOpenAdManager? = null


        fun isAdShow(): Boolean{
            return MyCommon.isAdShow()
        }


        val Ad_Type_Admob = 1
        val Ad_Type_Facebook = 2
        val Ad_Type_Mopub = 3
        val Ad_Type_IRONSOURCE = 4
        val Ad_Type_Inmobi = 5

        var MoPubInited = false
        var InmobiInited = false

        fun initMaxSDKGDPR(activity: Context){
            if(!isAdShow()){
                return
            }

            // Create the initialization configuration
//            val initConfig = AppLovinSdkInitializationConfiguration.builder("4H_0TsIcexuKDttqHWKNaZq2FUgDWF9wRulnqw5T42I8N6m3Hc_1ngS2i_aGfsZb_OgCq3PvA8sQBTqlNCJ7ET", activity)
//                .setMediationProvider(AppLovinMediationProvider.MAX)
//                .setSegmentCollection(
//                    MaxSegmentCollection.builder()
//                    .addSegment(MaxSegment(849, listOf(1, 3)))
//                    .build()
//                )
////                .setTestDeviceAdvertisingIds(Arrays.asList("77e10438-302e-4cb9-bbf0-134c6ce6c289"))
//                .build()
//
//            val settings = AppLovinSdk.getInstance(activity).settings
//            settings.termsAndPrivacyPolicyFlowSettings.isEnabled = false
//            settings.termsAndPrivacyPolicyFlowSettings.privacyPolicyUri = Uri.parse("https://sites.google.com/view/privasrucirymasterapp/home")
//
//            // Terms of Service URL is optional
////            settings.termsAndPrivacyPolicyFlowSettings.termsOfServiceUri = Uri.parse("«https://your-company-name.com/terms-of-service»")
//            // Showing Terms & Privacy Policy flow in GDPR region is optional (disabled by default)
////            settings.termsAndPrivacyPolicyFlowSettings.setShowTermsAndPrivacyPolicyAlertInGdpr(true)
//
////            AppLovinSdk.getInstance(activity).settings.setVerboseLogging(true)
//            // Initialize the SDK with the configuration
//            AppLovinSdk.getInstance(activity).initialize(initConfig) { sdkConfig ->
//                // Start loading ads
//                MoPubInited = true
//                android.util.Log.d("AdCenter", "MoPubInited")
////                AppLovinSdk.getInstance(activity).showMediationDebugger()
//
//                InterstitialAdPool.loadBackFullscreen(activity)
////                NativeCacheHelper.preloadFunNative(activity)
//            }

        }


        fun MydecodeToString(str: String): String? {
            try {
                val mystr =
                    String(Base64.decode(str.toByteArray(charset("UTF-8")), Base64.DEFAULT))
                if (mystr.length > 4) {
                    return mystr.substring(4)
                }
            } catch (e: UnsupportedEncodingException) {
                e.printStackTrace()
            }
            return ""
        }

        open fun decodeToString(str: String): String {
            try {
                return String(Base64.decode(str.toByteArray(charset("UTF-8")), Base64.DEFAULT))
            } catch (e: UnsupportedEncodingException) {
                e.printStackTrace()
            }
            return ""
        }
    }

    abstract fun initQueue()


}