package com.clean.securitymaster.ads

import android.content.Context
import android.util.Log

/**
 * 历史预留；主路径使用 {@link NativeCacheHelper}。预加载可为空实现，避免再依赖 LevelPlay。
 */
class AdNativeAdCenter : AdCenter() {

    fun preloadNative(context: Context, placementId: String) {
        if (!isAdShow() || !AdCenter.LevelPlayInited || placementId.isEmpty()) return
        Log.d("NativeAdCenter", "preloadNative skipped (use NativeCacheHelper): $placementId")
    }

    override fun initQueue() {
    }
}
