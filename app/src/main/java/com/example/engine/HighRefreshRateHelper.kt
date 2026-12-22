package com.example.engine

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.view.Display
import android.view.Window
import android.view.WindowManager

object HighRefreshRateHelper {

    const val CLOUDWALKERS_HOME_URL = "https://walkerscloud.ai.studio/#home"

    /**
     * Enables system-compositor frosted background blur behind translucent windows on Android 12+
     * when cross-window blurs are supported.
     */
    fun applyGlassWindowBlur(window: Window?, enabled: Boolean = true) {
        window ?: return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        try {
            val wm = window.windowManager
            val allowBlur = enabled && wm.isCrossWindowBlurEnabled
            if (allowBlur) {
                window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                window.setBackgroundBlurRadius(72)
                val params = window.attributes
                if (params.blurBehindRadius != 42) {
                    params.blurBehindRadius = 42
                    window.attributes = params
                }
            } else {
                window.setBackgroundBlurRadius(0)
                window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                val params = window.attributes
                if (params.blurBehindRadius != 0) {
                    params.blurBehindRadius = 0
                    window.attributes = params
                }
            }
        } catch (_: Exception) {
            // Safe no-op on OEM/emulator displays without cross-window blur
        }
    }

    /**
     * Requests the highest refresh rate supported at the display's current physical resolution
     * (e.g., 144Hz, 120Hz, or 90Hz) for ultra-fluid keyboard animations and scrolling.
     */
    fun applyMaxRefreshRate(window: Window?) {
        window ?: return
        try {
            val display: Display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                window.context.display
            } else {
                @Suppress("DEPRECATION")
                window.windowManager.defaultDisplay
            } ?: return

            val currentMode = display.mode
            val bestMode = display.supportedModes
                .filter {
                    it.physicalWidth == currentMode.physicalWidth &&
                        it.physicalHeight == currentMode.physicalHeight
                }
                .maxByOrNull { it.refreshRate }
                ?: display.supportedModes.maxByOrNull { it.refreshRate }
                ?: return

            val params = window.attributes
            if (params.preferredDisplayModeId != bestMode.modeId ||
                params.preferredRefreshRate != bestMode.refreshRate
            ) {
                params.preferredDisplayModeId = bestMode.modeId
                params.preferredRefreshRate = bestMode.refreshRate
                window.attributes = params
            }
        } catch (_: Exception) {
            // Safe no-op on restricted OEM/emulator displays
        }
    }

    fun openCloudwalkersHome(context: Context) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(CLOUDWALKERS_HOME_URL)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            // Safe no-op if no browser is installed
        }
    }
}
