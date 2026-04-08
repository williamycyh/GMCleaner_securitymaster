package com.clean.securitymaster.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.unity3d.mediation.LevelPlayAdError
import com.unity3d.mediation.LevelPlayAdInfo
import com.unity3d.mediation.interstitial.LevelPlayInterstitialAd
import com.unity3d.mediation.interstitial.LevelPlayInterstitialAdListener

class AdFullScreenAd: AdCenter() {
    private var interstitialAd: LevelPlayInterstitialAd? = null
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
        if (!LevelPlayInited) return
        loadInternal()
    }

    fun isReady(): Boolean = interstitialAd?.isAdReady() == true

    fun showAd(activity: Activity): Boolean {
        val ad = interstitialAd
        if (ad != null && ad.isAdReady()) {
            ad.showAd(activity)
            return true
        }
        return false
    }

    private fun loadInternal() {
        try {
            interstitialAd = LevelPlayInterstitialAd(adUnitId)
            interstitialAd?.setListener(object : LevelPlayInterstitialAdListener {
                override fun onAdLoaded(levelPlayAdInfo: LevelPlayAdInfo) {
                    failCount = 0
                    loadResult?.onAdLoaded()
                    onAdLoadedCallback?.run()
                    onAdLoadedCallback = null
                }

                override fun onAdLoadFailed(levelPlayAdError: LevelPlayAdError) {
                    failCount++
                    loadResult?.onAdLoadFailed()
                    if (failCount < 3) {
                        interstitialAd?.loadAd()
                    }
                }

                override fun onAdDisplayed(levelPlayAdInfo: LevelPlayAdInfo) {
                    loadResult?.onAdDisplayed()
                }

                override fun onAdDisplayFailed(
                    levelPlayAdError: LevelPlayAdError,
                    levelPlayAdInfo: LevelPlayAdInfo
                ) {
                    loadResult?.onAdDisplayFailed()
                }

                override fun onAdClicked(levelPlayAdInfo: LevelPlayAdInfo) {
                    loadResult?.onAdClicked()
                }

                override fun onAdClosed(levelPlayAdInfo: LevelPlayAdInfo) {
                    loadResult?.onAdHidden()
                    interstitialAd?.loadAd()
                }

                override fun onAdInfoChanged(levelPlayAdInfo: LevelPlayAdInfo) {
                    Log.d("AdFullScreenAd", "onAdInfoChanged")
                }
            })
            interstitialAd?.loadAd()
        } catch (e: Exception) {
            Log.e("AdFullScreenAd", "LevelPlay interstitial load error", e)
            loadResult?.onAdLoadFailed()
        }
    }

    override fun initQueue() {

    }
}