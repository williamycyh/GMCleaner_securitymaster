package com.clean.securitymaster.ads

import android.content.Context
import android.util.Log
import com.clean.securitymaster.BuildConfig
import com.clean.securitymaster.utils.BillUtils
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationStatus
import java.util.LinkedList
import java.util.Queue

abstract class AdCenter {
    var queue: Queue<Int> = LinkedList<Int>()
    companion object {
        val TAG = "AdCenter"
        private val pendingInitActions = mutableListOf<Runnable>()

        fun isAdShow(): Boolean {
            return MyCommon.isAdShow()
        }

        @JvmStatic
        fun isAdMobInitialized(): Boolean = MoPubInited

        /** Next-Gen requires initialize() before load; queue until init completes. */
        @JvmStatic
        fun runWhenInitialized(action: Runnable) {
            if (MoPubInited) {
                action.run()
                return
            }
            synchronized(pendingInitActions) {
                if (MoPubInited) {
                    action.run()
                } else {
                    pendingInitActions.add(action)
                }
            }
        }

        private fun flushPendingInitActions() {
            val actions: List<Runnable>
            synchronized(pendingInitActions) {
                actions = ArrayList(pendingInitActions)
                pendingInitActions.clear()
            }
            for (action in actions) {
                action.run()
            }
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
            if (BuildConfig.DEBUG) {
                return
            }
            // App ID 与 Manifest APPLICATION_ID 保持一致，勿改
            val initConfig = InitializationConfig.Builder(
                "ca-app-pub-5295480527446367~2818781786"
            ).build()
            MobileAds.initialize(activity, initConfig) { initializationStatus: InitializationStatus ->
                MoPubInited = true
                LevelPlayInited = true
                Log.d(TAG, "AdMob Initialized")
                logAdapterStatus(initializationStatus)
                flushPendingInitActions()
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
