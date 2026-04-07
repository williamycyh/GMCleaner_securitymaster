package com.clean.securitymaster.ads

import android.content.Context
import android.util.Log
import android.text.TextUtils
import com.unity3d.mediation.LevelPlay
import com.unity3d.mediation.LevelPlayConfiguration
import com.unity3d.mediation.LevelPlayInitError
import com.unity3d.mediation.LevelPlayInitListener
import com.unity3d.mediation.LevelPlayInitRequest
import android.util.Base64
import java.io.UnsupportedEncodingException
import java.util.LinkedList
import java.util.Queue


abstract class AdCenter {
    var queue: Queue<Int> = LinkedList<Int>()
    companion object{
        val TAG = "AdCenter"

        fun isAdShow(): Boolean{
            return MyCommon.isAdShow()
        }


        val Ad_Type_Admob = 1
        val Ad_Type_Facebook = 2
        val Ad_Type_Mopub = 3
        val Ad_Type_IRONSOURCE = 4
        val Ad_Type_Inmobi = 5
        val Ad_Type_LevelPlay = 6

        var MoPubInited = false
        var InmobiInited = false
        var LevelPlayInited = false

        fun initMaxSDKGDPR(activity: Context){
            if(!isAdShow()){
                return
            }
            initLevelPlay(activity)
        }

        private fun initLevelPlay(context: Context){
            val appKey = AdUnit.LEVELPLAY_APP_KEY
            if (TextUtils.isEmpty(appKey)) {
                Log.e(TAG, "LevelPlay App Key is empty")
                return
            }

            LevelPlay.setMetaData("Vungle_coppa","false")
            LevelPlay.setMetaData("Mintegral_COPPA","false")
            LevelPlay.setMetaData("UnityAds_coppa","false")
            LevelPlay.setMetaData("InMobi_AgeRestricted","false")

            val initRequest = LevelPlayInitRequest.Builder(appKey).build()
            LevelPlay.init(context, initRequest, object: LevelPlayInitListener {
                override fun onInitFailed(error: LevelPlayInitError) {
                    LevelPlayInited = false
                    Log.e(TAG, "LevelPlay init failed: ${error.errorMessage}")
                }

                override fun onInitSuccess(configuration: LevelPlayConfiguration) {
                    LevelPlayInited = true
                    Log.d(TAG, "LevelPlay init success")
                    InterstitialAdPool.loadScanFullscreen(context)
                    InterstitialAdPool.loadBackFullscreen(context)
                    NativeCacheHelper.preloadMainNative(context)
                }
            })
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