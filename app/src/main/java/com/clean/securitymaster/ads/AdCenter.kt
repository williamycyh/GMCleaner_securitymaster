package com.clean.securitymaster.ads

import android.content.Context
import android.util.Log
import com.clean.securitymaster.utils.BillUtils
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.initialization.InitializationStatus
import java.util.LinkedList
import java.util.Queue

abstract class AdCenter {
    var queue: Queue<Int> = LinkedList<Int>()
    companion object {
        val TAG = "AdCenter"

        fun isAdShow(): Boolean {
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

        /** Mobile Ads SDK 初始化完成后为 true（沿用历史命名，供 Java 侧 {@code AdCenter.Companion.getLevelPlayInited()}）。 */
        var LevelPlayInited = false

        fun initMaxSDKGDPR(activity: Context) {
            if (BillUtils.isProVersion()) {
                return
            }
            if (!isAdShow()) {
                return
            }
            MobileAds.initialize(activity) { initializationStatus: InitializationStatus ->
                MoPubInited = true
                LevelPlayInited = true
                Log.d(TAG, "AdMob Initialized")
                logAdapterStatus(initializationStatus)
                InterstitialAdPool.loadBackFullscreen(activity)
                InterstitialAdPool.loadScanFullscreen(activity)
                NativeCacheHelper.preloadMainNative(activity)
            }
        }

        private fun logAdapterStatus(initializationStatus: InitializationStatus) {
            for ((adapterClass, status) in initializationStatus.adapterStatusMap) {
                Log.d(
                    TAG,
                    "Adapter: $adapterClass, Status: ${status.description}, Latency: ${status.latency}ms"
                )
            }
        }
    }

    abstract fun initQueue()
}
