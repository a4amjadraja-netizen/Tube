package com.drivedeck.tubedeck.ui.theme

import android.os.Build
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider

/** Real compositor blur behind a floating dialog on supported Android 12+ devices.
 * Android automatically falls back when cross-window blur is disabled by hardware or battery policy. */
@Composable
fun DeckDialogGlass() {
    val profile = LocalDeckThemeProfile.current
    val mode = LocalDeckVisuals.current.performance
    val view = LocalView.current
    val window = (view.parent as? DialogWindowProvider)?.window
    val radius = DeckVisualPolicy.blurRadius(mode, Build.VERSION.SDK_INT)
    DisposableEffect(window,profile.surfaceStyle,radius) {
        if (Build.VERSION.SDK_INT >= 31 && window != null && profile.surfaceStyle == DeckSurfaceStyle.AURORA && radius > 0) {
            val attrs = window.attributes
            val hadBlur = attrs.flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND != 0
            val oldRadius = attrs.blurBehindRadius
            window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            window.attributes = window.attributes.apply { blurBehindRadius = radius * 2 }
            onDispose {
                window.attributes = window.attributes.apply { blurBehindRadius = oldRadius }
                if (!hadBlur) window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            }
        } else onDispose { }
    }
}
