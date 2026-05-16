package com.clean.securitymaster.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

/** 备用全屏插屏（AdMob）；主流程使用 {@link InterstitialAdPool}。 */
class AdFullScreenAd : AdCenter() {
    private var interstitialAd: InterstitialAd? = null
    private var adUnitId: String = ""
    private var failCount: Int = 0

    interface FullScreenLoadResult {
        fun onAdLoaded()
        fun onAdDisplayed()
        fun onAdHidden()
        fun onAdClicked()
        fun onAdLoadFailed()
        fun onAdDisplayFailed()
    }

    private var loadResult: FullScreenLoadResult? = null
    private var onAdLoadedCallback: Runnable? = null

    fun setFullScreenLoadResult(result: FullScreenLoadResult?) {
        loadResult = result
    }

    fun setOnAdLoadedCallback(callback: Runnable?) {
        onAdLoadedCallback = callback
    }

    fun loadFullScreen(context: Context, adUnitId: String) {
        if (!isAdShow() || adUnitId.isEmpty()) return
        this.adUnitId = adUnitId
        if (!AdCenter.LevelPlayInited) return
        loadInternal(context.applicationContext)
    }

    fun isReady(): Boolean = interstitialAd != null

    fun showAd(activity: Activity): Boolean {
        val ad = interstitialAd ?: return false
        ad.show(activity)
        return true
    }

    private fun loadInternal(context: Context) {
        val id = adUnitId
        InterstitialAd.load(
            context,
            id,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    failCount = 0
                    interstitialAd = ad
                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            interstitialAd = null
                            loadResult?.onAdHidden()
                            loadInternal(context)
                        }

                        override fun onAdFailedToShowFullScreenContent(error: AdError) {
                            interstitialAd = null
                            loadResult?.onAdDisplayFailed()
                        }

                        override fun onAdShowedFullScreenContent() {
                            loadResult?.onAdDisplayed()
                        }

                        override fun onAdClicked() {
                            loadResult?.onAdClicked()
                        }
                    }
                    loadResult?.onAdLoaded()
                    onAdLoadedCallback?.run()
                    onAdLoadedCallback = null
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    failCount++
                    loadResult?.onAdLoadFailed()
                    if (failCount < 3) {
                        loadInternal(context)
                    }
                }
            }
        )
    }

    override fun initQueue() {
    }
}
