package com.clean.securitymaster.ads

import android.app.Activity
import android.content.Context
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAd
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback

/** 备用全屏插屏（GMA Next-Gen）；主流程使用 {@link InterstitialAdPool}。 */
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
        AdCenter.runWhenInitialized {
            loadInternal()
        }
    }

    fun isReady(): Boolean = interstitialAd != null

    fun showAd(activity: Activity): Boolean {
        val ad = interstitialAd ?: return false
        ad.show(activity)
        return true
    }

    private fun loadInternal() {
        val id = adUnitId
        if (id.isEmpty()) return
        InterstitialAd.load(
            AdRequest.Builder(id).build(),
            object : AdLoadCallback<InterstitialAd> {
                override fun onAdLoaded(ad: InterstitialAd) {
                    failCount = 0
                    interstitialAd = ad
                    ad.adEventCallback = object : InterstitialAdEventCallback {
                        override fun onAdDismissedFullScreenContent() {
                            interstitialAd = null
                            loadResult?.onAdHidden()
                            loadInternal()
                        }

                        override fun onAdFailedToShowFullScreenContent(error: FullScreenContentError) {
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
                        loadInternal()
                    }
                }
            }
        )
    }

    override fun initQueue() {
    }
}
