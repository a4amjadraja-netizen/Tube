package com.drivedeck.tubedeck.ui.theme

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import coil.compose.AsyncImage
import kotlin.math.roundToInt

/** Activity-owned, ephemeral animation state; no files or playback state are captured. */
class DeckSceneMotion {
    private val sourceBounds = LinkedHashMap<String, Rect>()
    var previousFrame by mutableStateOf<Bitmap?>(null)
        private set
    var flight by mutableStateOf<ArtworkFlight?>(null)
        private set
    private var pending: Pair<String, Rect>? = null
    fun rememberBounds(url: String, rect: Rect) {
        if (url.isBlank() || rect.width < 2 || rect.height < 2) return
        sourceBounds.remove(url)
        sourceBounds[url] = rect
        if (sourceBounds.size > 100) sourceBounds.remove(sourceBounds.keys.first())
    }
    fun begin(url: String, enabled: Boolean) {
        flight = null
        pending = if (enabled) sourceBounds[url]?.let { url to it } else null
    }
    fun arrive(url: String, rect: Rect) {
        val start = pending ?: return
        if (start.first != url || rect.width < 2 || rect.height < 2) return
        pending = null
        flight = ArtworkFlight(url, start.second, rect)
    }
    fun clearFlight() { pending = null; flight = null }
    fun capture(view: View) {
        if (view.width <= 0 || view.height <= 0 || previousFrame != null) return
        // Cap allocation; never write a screen image to disk.
        val scale = minOf(1f, 960f / maxOf(view.width,view.height))
        runCatching {
            val image = Bitmap.createBitmap((view.width*scale).roundToInt().coerceAtLeast(1),
                (view.height*scale).roundToInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888)
            val canvas = Canvas(image)
            canvas.scale(scale,scale)
            view.draw(canvas)
            previousFrame = image
        }
    }
    fun clearFrame() { previousFrame = null }
}
data class ArtworkFlight(val url: String, val start: Rect, val end: Rect)
val LocalDeckSceneMotion = compositionLocalOf<DeckSceneMotion?> { null }

@Composable
fun Modifier.deckArtworkSource(url: String): Modifier {
    val scene = LocalDeckSceneMotion.current
    return if (scene == null || !LocalDeckVisuals.current.motion) this else onGloballyPositioned {
        scene.rememberBounds(url,it.boundsInRoot())
    }
}

@Composable
fun Modifier.deckArtworkDestination(url: String): Modifier {
    val scene = LocalDeckSceneMotion.current
    return if (scene == null || !LocalDeckVisuals.current.motion) this else onGloballyPositioned {
        scene.arrive(url,it.boundsInRoot())
    }
}

@Composable
fun DeckSceneOverlays(scene: DeckSceneMotion?) {
    if (scene == null) return
    val motion = LocalDeckVisuals.current.motion
    val frame = scene.previousFrame
    val flight = scene.flight
    val density = LocalDensity.current
    if (frame != null) {
        val fade = remember(frame) { Animatable(1f) }
        LaunchedEffect(frame,motion) {
            if (motion) fade.animateTo(0f,tween(240))
            scene.clearFrame()
        }
        Image(frame.asImageBitmap(),null,Modifier.fillMaxSize().graphicsLayer { alpha = fade.value },contentScale=ContentScale.FillBounds)
    }
    if (flight != null) {
        val progress = remember(flight) { Animatable(0f) }
        LaunchedEffect(flight,motion) {
            if (motion) progress.animateTo(1f,tween(280))
            scene.clearFlight()
        }
        val t = progress.value
        fun blend(a:Float,b:Float) = a+(b-a)*t
        val rect = Rect(blend(flight.start.left,flight.end.left),blend(flight.start.top,flight.end.top),
            blend(flight.start.right,flight.end.right),blend(flight.start.bottom,flight.end.bottom))
        AsyncImage(model=flight.url,contentDescription=null,contentScale=ContentScale.Crop,
            modifier=Modifier.offset { IntOffset(rect.left.roundToInt(),rect.top.roundToInt()) }
                .size(with(density){rect.width.toDp()},with(density){rect.height.toDp()})
                .graphicsLayer { alpha = if(t>.75f) (1f-t)*4f else 1f })
    }
}
