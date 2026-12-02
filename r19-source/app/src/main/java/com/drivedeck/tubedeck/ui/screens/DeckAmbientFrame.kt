package com.drivedeck.tubedeck.ui.screens

import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import android.view.SurfaceView
import android.view.TextureView
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.media3.ui.PlayerView
import com.drivedeck.tubedeck.ui.theme.LocalDeckVisuals
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/** Small, infrequent samples of the already-rendered frame. Never starts a decoder,
 * stores video frames, samples in blackout/PiP, or changes playback surface type. */
@Composable
internal fun rememberDeckAmbientFrame(view: PlayerView?, enabled: Boolean, performance: String): Color? {
    var sample by remember(view, enabled) { mutableStateOf<Color?>(null) }
    LaunchedEffect(view, enabled, performance) {
        if (!enabled || view == null) return@LaunchedEffect
        while (isActive) {
            if (view.isAttachedToWindow) {
                sample = readAmbientFrame(view) ?: sample
            }
            delay(if (performance == "Premium") 1200L else 2800L)
        }
    }
    val target = sample ?: Color.Black
    // Reduced-motion is a real opt-out: keep frame sampling, but apply new tints immediately.
    val motionEnabled = LocalDeckVisuals.current.motion
    val animated by animateColorAsState(
        target,
        animationSpec = if (motionEnabled) tween(450) else snap(),
        label = "video ambient"
    )
    return if (enabled && sample != null) animated else null
}

private fun average(bitmap: Bitmap): Color {
    val pixels = IntArray(bitmap.width * bitmap.height)
    bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
    var r = 0L; var g = 0L; var b = 0L; var count = 0L
    pixels.forEach { color ->
        val red = android.graphics.Color.red(color)
        val green = android.graphics.Color.green(color)
        val blue = android.graphics.Color.blue(color)
        // Disregard letterbox bars and fully transparent pixels.
        if (maxOf(red, green, blue) > 12 && android.graphics.Color.alpha(color) > 0) {
            r += red; g += green; b += blue; count++
        }
    }
    return if (count == 0L) Color.Black else Color((r.toFloat()/count/255f).coerceIn(0f,1f),
        (g.toFloat()/count/255f).coerceIn(0f,1f),(b.toFloat()/count/255f).coerceIn(0f,1f))
}

private suspend fun readAmbientFrame(view: PlayerView): Color? {
    val surface = view.videoSurfaceView
    return when (surface) {
        is TextureView -> if (!surface.isAvailable) null else runCatching {
            val bitmap = surface.getBitmap(16,16) ?: return@runCatching null
            try { average(bitmap) } finally { bitmap.recycle() }
        }.getOrNull()
        is SurfaceView -> if (!surface.holder.surface.isValid) null else suspendCancellableCoroutine { continuation ->
            val bitmap = Bitmap.createBitmap(16,16,Bitmap.Config.ARGB_8888)
            try {
                PixelCopy.request(surface,bitmap,{ result ->
                    val color = try { if (result == PixelCopy.SUCCESS) average(bitmap) else null }
                        catch (_: Exception) { null } finally { bitmap.recycle() }
                    if (continuation.isActive) continuation.resume(color)
                },Handler(Looper.getMainLooper()))
            } catch (_: Exception) {
                bitmap.recycle()
                if (continuation.isActive) continuation.resume(null)
            }
        }
        else -> null
    }
}
