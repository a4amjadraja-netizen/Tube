package com.drivedeck.tubedeck.ui.theme

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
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
    val identity=StandardIdentities.of(LocalDeckThemeProfile.current.name)
    val motion = LocalDeckVisuals.current.motion && identity.duration>0
    val frame = scene.previousFrame
    val flight = scene.flight
    val density = LocalDensity.current
    if (frame != null) {
        val fade = remember(frame) { Animatable(1f) }
        LaunchedEffect(frame,motion) {
            if (motion) fade.animateTo(0f,if(identity.motion==StandardMotion.SPRING)spring(dampingRatio=.85f,stiffness=380f) else tween(identity.duration,easing=if(identity.motion in setOf(StandardMotion.SNAP,StandardMotion.DIM))LinearEasing else FastOutSlowInEasing))
            scene.clearFrame()
        }
        Image(frame.asImageBitmap(),null,Modifier.fillMaxSize().graphicsLayer {
            val t=1f-fade.value.coerceIn(0f,1f)
            alpha=fade.value.coerceIn(0f,1f)
            when(identity.motion){
                StandardMotion.SLIDE->translationX=-size.width*.12f*t
                StandardMotion.FOCUS-> {scaleX=1f-.07f*t;scaleY=scaleX}
                StandardMotion.ZOOM-> {scaleX=1f+.09f*t;scaleY=scaleX}
                StandardMotion.SHELF->translationY=-size.height*.08f*t
                StandardMotion.WIPE->translationX=size.width*.20f*t
                StandardMotion.FLOAT->translationY=size.height*.04f*t
                StandardMotion.SWEEP->translationX=-size.width*.20f*t
                StandardMotion.PAGE->{rotationZ=-2f*t;translationX=-size.width*.08f*t}
                StandardMotion.DRIFT->{scaleX=1f+.035f*t;scaleY=scaleX;translationY=-size.height*.025f*t}
                StandardMotion.SPRING->{scaleX=1f-.045f*t;scaleY=scaleX}
                else->Unit
            }
        },contentScale=ContentScale.FillBounds)
    }
    if (flight != null) {
        val progress = remember(flight) { Animatable(0f) }
        LaunchedEffect(flight,motion) {
            if (motion) progress.animateTo(1f,tween(identity.duration.coerceIn(140,420)))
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


/** Animate non-playing workspaces only. No retained second screen, decoder or WebView. */
@Composable
fun Modifier.standardWorkspaceEntry(key: String, enabled: Boolean): Modifier {
    val profile=LocalDeckThemeProfile.current
    val identity=StandardIdentities.of(profile.name)
    val motion=enabled && profile.name!="NOVA" && LocalDeckVisuals.current.motion && identity.duration>0
    val progress=remember(key,profile.name,motion){Animatable(if(motion)0f else 1f)}
    LaunchedEffect(key,profile.name,motion) {
        if(motion)progress.animateTo(1f,if(identity.motion==StandardMotion.SPRING)spring(dampingRatio=.85f,stiffness=400f) else tween(identity.duration))
    }
    if(!motion)return this
    return graphicsLayer {
        val t=(1f-progress.value).coerceIn(0f,1f)
        alpha=1f-.40f*t
        when(identity.motion) {
            StandardMotion.SLIDE->translationX=size.width*.08f*t
            StandardMotion.FOCUS->{scaleX=.96f+.04f*(1f-t);scaleY=scaleX}
            StandardMotion.ZOOM->{scaleX=1f+.05f*t;scaleY=scaleX}
            StandardMotion.SHELF->translationY=size.height*.08f*t
            StandardMotion.WIPE->translationX=-size.width*.10f*t
            StandardMotion.FLOAT->translationY=-size.height*.035f*t
            StandardMotion.SWEEP->translationX=size.width*.12f*t
            StandardMotion.PAGE->{rotationZ=1.2f*t;translationX=size.width*.06f*t}
            StandardMotion.DRIFT->{scaleX=1f-.035f*t;scaleY=scaleX;translationY=size.height*.025f*t}
            StandardMotion.SPRING->{scaleX=1f-.055f*t;scaleY=scaleX}
            StandardMotion.DIM->alpha=1f-.24f*t
            StandardMotion.SNAP->alpha=1f-.16f*t
            else->Unit
        }
    }
}
