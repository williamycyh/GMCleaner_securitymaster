package com.clean.securitymaster.ads

import android.util.Log
import android.content.Context
import com.ironsource.mediationsdk.adunit.adapter.utility.AdInfo
import com.ironsource.mediationsdk.ads.nativead.LevelPlayNativeAd
import com.ironsource.mediationsdk.ads.nativead.LevelPlayNativeAdListener
import com.ironsource.mediationsdk.logger.IronSourceError


class AdNativeAdCenter: AdCenter() {
    private var cachedNativeAd: LevelPlayNativeAd? = null

    fun preloadNative(context: Context, placementId: String) {
        if (!isAdShow() || !LevelPlayInited || placementId.isEmpty()) return
        if (cachedNativeAd != null) return

        try {
            val listener = object : LevelPlayNativeAdListener {
                override fun onAdLoadFailed(nativeAd: LevelPlayNativeAd?, error: IronSourceError?) {
                    Log.e("NativeAdCenter", "LevelPlay native preload failed: ${error?.errorMessage}")
                }

                override fun onAdLoaded(nativeAd: LevelPlayNativeAd?, adInfo: AdInfo?) {
                    cachedNativeAd = nativeAd
                    Log.d("NativeAdCenter", "LevelPlay native preload success")
                }

                override fun onAdClicked(nativeAd: LevelPlayNativeAd?, adInfo: AdInfo?) {}
                override fun onAdImpression(nativeAd: LevelPlayNativeAd?, adInfo: AdInfo?) {}
            }

            val ad = LevelPlayNativeAd.Builder()
                .withPlacementName(placementId)
                .withListener(listener)
                .build()
            ad.loadAd()
        } catch (e: Exception) {
            Log.e("NativeAdCenter", "LevelPlay native preload error", e)
        }
    }

    override fun initQueue() {

    }
}