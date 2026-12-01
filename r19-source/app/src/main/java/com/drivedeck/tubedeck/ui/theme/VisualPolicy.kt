package com.drivedeck.tubedeck.ui.theme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.animation.core.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
data class DeckVisuals(val motion: Boolean = true, val ambient: Boolean = false, val performance: String = "Balanced", val thumbnailRatio: String = "Theme", val sidebar: String = "Remember", val haptics: Boolean = true)
val LocalDeckVisuals = compositionLocalOf { DeckVisuals() }
enum class DeckViewport { PHONE, LANDSCAPE, TABLET, TV, AUTOMOTIVE }
object DeckVisualPolicy {
    fun thumbnailRatio(choice: String, fallback: Float = 16f/9f): Float = when (choice) {
        "16:9" -> 16f/9f; "4:3" -> 4f/3f; "Square" -> 1f; "Wide" -> 2.2f; else -> fallback
    }
    fun sidebarLeft(choice: String, saved: Boolean): Boolean = when (choice) { "Left" -> true; "Right" -> false; else -> saved }
    fun blurRadius(mode: String, sdk: Int): Int = if (sdk < 31) 0 else when (mode) { "Premium" -> 24; "Balanced" -> 10; else -> 0 }

    fun viewport(width: Int, height: Int, tv: Boolean, car: Boolean): DeckViewport = when {
        car -> DeckViewport.AUTOMOTIVE
        tv -> DeckViewport.TV
        minOf(width,height) >= 600 -> DeckViewport.TABLET
        width > height -> DeckViewport.LANDSCAPE
        else -> DeckViewport.PHONE
    }
    fun searchWidth(viewport: DeckViewport): Int = when(viewport) {
        DeckViewport.TV -> 900
        DeckViewport.TABLET -> 800
        DeckViewport.AUTOMOTIVE -> 720
        DeckViewport.LANDSCAPE -> 720
        DeckViewport.PHONE -> 640
    }
    fun cardGap(profile: DeckThemeProfile, viewport: DeckViewport): Int =
        if (viewport == DeckViewport.AUTOMOTIVE) profile.contentGapDp.coerceIn(6,10)
        else if (viewport == DeckViewport.TABLET || viewport == DeckViewport.TV) (profile.contentGapDp + 4).coerceAtMost(24)
        else profile.contentGapDp

    fun performance(requested: String, lowRam: Boolean, car: Boolean, lowResource: Boolean): String =
        if (lowResource) "Performance" else when (requested) {
            "Performance", "Balanced", "Premium" -> requested
            else -> if (lowRam || car) "Performance" else "Balanced"
        }
    fun visuals(requested: String, lowRam: Boolean, car: Boolean, lowResource: Boolean, motion: Boolean, ambient: Boolean): DeckVisuals {
        val mode = performance(requested, lowRam, car, lowResource)
        return DeckVisuals(motion && mode != "Performance", ambient && mode != "Performance", mode)
    }
    fun profile(base: DeckThemeProfile, density: String, radius: Int): DeckThemeProfile {
        val gap = when(density) {
            "Compact" -> (base.contentGapDp * .75f).toInt().coerceAtLeast(4)
            "Spacious" -> (base.contentGapDp * 1.35f).toInt().coerceAtMost(20)
            else -> base.contentGapDp
        }
        return base.copy(contentGapDp = gap, cornerRadiusDp = if (radius < 0) base.cornerRadiusDp else radius.coerceIn(0,24))
    }
    fun searchRadius(profile: DeckThemeProfile): Int = if(profile.name!="NOVA") StandardIdentities.of(profile.name).radius else when (profile.surfaceStyle) {
        DeckSurfaceStyle.PLAIN -> if (profile.name.startsWith("YouTube")) 24 else profile.cornerRadiusDp.coerceIn(4,20)
        DeckSurfaceStyle.OLED -> 10
        DeckSurfaceStyle.AUTOMOTIVE -> 12
        else -> profile.cornerRadiusDp.coerceIn(8,24)
    }
    fun titleSize(profile: DeckThemeProfile): Int = when (profile.surfaceStyle) {
        DeckSurfaceStyle.AUTOMOTIVE, DeckSurfaceStyle.EXPRESSIVE -> 16
        DeckSurfaceStyle.CINEMATIC -> 17
        DeckSurfaceStyle.OLED -> 14
        else -> 15
    }
    fun navigation(profile: DeckThemeProfile, width: Int, height: Int): DeckNavigationPlacement {
        if (profile.name == "AURA") return if (width > height && height < 320) DeckNavigationPlacement.SIDE else DeckNavigationPlacement.BOTTOM
        if (width > height && height < 440) return DeckNavigationPlacement.SIDE
        if (width < 520 && profile.navigationPlacement == DeckNavigationPlacement.SIDE) return DeckNavigationPlacement.BOTTOM
        return profile.navigationPlacement
    }
}
@Composable
fun deckThumbnailRatio(fallback: Float = 16f/9f): Float = DeckVisualPolicy.thumbnailRatio(LocalDeckVisuals.current.thumbnailRatio, fallback)

@Composable
fun Modifier.deckBackdrop(): Modifier {
    val style = LocalDeckThemeProfile.current.surfaceStyle
    val visuals = LocalDeckVisuals.current
    val bg = TubeDeckBackground
    if (!visuals.ambient || style in setOf(DeckSurfaceStyle.PLAIN, DeckSurfaceStyle.OLED, DeckSurfaceStyle.AUTOMOTIVE)) return background(bg)
    val strength = if (visuals.performance == "Premium") .17f else .08f
    fun blend(a: Color,b: Color,t: Float) = Color(a.red+(b.red-a.red)*t,a.green+(b.green-a.green)*t,a.blue+(b.blue-a.blue)*t)
    return background(Brush.verticalGradient(listOf(blend(bg, TubeDeckAccentCyan, strength), bg, blend(bg, if (bg.luminance() < .5f) Color(0xFF536FE5) else Color(0xFFF6B8D3), strength*.6f))))
}

// Blur only the decorative artwork layer; text and playback remain sharp.
@Composable
fun AuroraAtmosphere(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val visuals = LocalDeckVisuals.current
    val radius = DeckVisualPolicy.blurRadius(visuals.performance, android.os.Build.VERSION.SDK_INT)
    val base = TubeDeckBackground
    val accent = TubeDeckAccentCyan
    val phase = if (visuals.motion && visuals.ambient && visuals.performance == "Premium") {
        val transition = rememberInfiniteTransition(label = "aurora")
        val value by transition.animateFloat(initialValue=.08f,targetValue=.18f,
            animationSpec=infiniteRepeatable(tween(3600),RepeatMode.Reverse),label="aurora glow")
        value
    } else .10f
    Box(modifier.background(base)) {
        if (visuals.ambient && visuals.performance != "Performance") {
            Box(Modifier.matchParentSize().then(if(radius>0) Modifier.blur(radius.dp) else Modifier)
                .background(Brush.verticalGradient(listOf(
                    androidx.compose.ui.graphics.lerp(base,accent,phase),base,
                    androidx.compose.ui.graphics.lerp(base,Color(0xFF677EE8),phase)))))
        }
        content()
    }
}
