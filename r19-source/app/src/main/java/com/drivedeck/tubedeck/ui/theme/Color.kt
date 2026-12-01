package com.drivedeck.tubedeck.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

private val DefaultBackground = Color(0xFF080B11)
private val DefaultAccent = Color(0xFF00D2FF)
private val DefaultText = Color(0xFFFFFFFF)

internal object TubeDeckRuntimeStyle {
    // Compose-observable process state keeps MainActivity, native player and PiP/theme preview
    // surfaces synchronized instead of mutating invisible plain globals.
    var background: Color by mutableStateOf(DefaultBackground)
        private set
    var accent: Color by mutableStateOf(DefaultAccent)
        private set
    var textPrimary: Color by mutableStateOf(DefaultText)
        private set

    var surfaceStyle: DeckSurfaceStyle by mutableStateOf(DeckSurfaceStyle.PLAIN)
        private set
    fun apply(
        backgroundArgb: Long,
        accentArgb: Long,
        textArgb: Long,
        surfaceStyle: DeckSurfaceStyle = DeckSurfaceStyle.PLAIN
    ) {
        background = Color(backgroundArgb.toInt())
        accent = Color(accentArgb.toInt())
        this.surfaceStyle = surfaceStyle
        val requested = Color(textArgb.toInt())
        // A theme may inherit old text settings from a light/dark preset.
        // Never allow title/body text to become illegible against the actual
        // active background: enforce WCAG AAA (7:1) for ordinary text.
        // Check the actual card surface as well as the parent page.
        val card = TubeDeckSurfaceVariant
        val safeColor = if (contrastRatio(requested, background) >= 7f &&
            contrastRatio(requested, card) >= 7f) requested
            else bestReadableText(card)
        textPrimary = safeColor
    }

    fun reset() {
        background = DefaultBackground
        accent = DefaultAccent
        textPrimary = DefaultText
        surfaceStyle = DeckSurfaceStyle.PLAIN
    }
}

/** WCAG relative-luminance contrast ratios: font-safe across theme changes. */
internal fun contrastRatio(first: Color, second: Color): Float {
    val light = maxOf(first.luminance(), second.luminance())
    val dark = minOf(first.luminance(), second.luminance())
    return (light + 0.05f) / (dark + 0.05f)
}

internal fun bestReadableText(background: Color): Color =
    if (contrastRatio(Color.Black, background) >= contrastRatio(Color.White, background))
        Color.Black else Color.White

private fun contrastBlend(foreground: Color, background: Color, maximumMix: Float, minimum: Float): Color {
    var mixAmount = maximumMix
    var candidate = mix(foreground, background, mixAmount)
    while (mixAmount > 0f && contrastRatio(candidate, background) < minimum) {
        mixAmount = (mixAmount - 0.04f).coerceAtLeast(0f)
        candidate = mix(foreground, background, mixAmount)
    }
    return if (contrastRatio(candidate, background) >= minimum) candidate else bestReadableText(background)
}

private fun shifted(color: Color, delta: Float): Color =
    Color(
        red = (color.red + delta).coerceIn(0f, 1f),
        green = (color.green + delta).coerceIn(0f, 1f),
        blue = (color.blue + delta).coerceIn(0f, 1f),
        alpha = color.alpha
    )

private fun isDark(color: Color): Boolean =
    (0.2126f * color.red + 0.7152f * color.green + 0.0722f * color.blue) < 0.50f

private fun surfaceShift(background: Color, darkAmount: Float, lightAmount: Float): Color =
    if (isDark(background)) shifted(background, lightAmount) else shifted(background, -darkAmount)

private fun mix(a: Color, b: Color, ratio: Float): Color {
    val t = ratio.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * t,
        green = a.green + (b.green - a.green) * t,
        blue = a.blue + (b.blue - a.blue) * t,
        alpha = a.alpha + (b.alpha - a.alpha) * t
    )
}

val TubeDeckBackground: Color get() = TubeDeckRuntimeStyle.background
private fun themedSurface(dark: Float, light: Float, level: Float): Color {
    val background = TubeDeckBackground
    val base = surfaceShift(background, dark, light)
    return when (TubeDeckRuntimeStyle.surfaceStyle) {
        DeckSurfaceStyle.OLED -> if (background == Color.Black) mix(Color.Black, Color.White, level * .035f) else base
        DeckSurfaceStyle.AURORA -> mix(base, TubeDeckRuntimeStyle.accent, level * .045f)
        DeckSurfaceStyle.EXPRESSIVE -> mix(base, TubeDeckRuntimeStyle.accent, level * .035f)
        DeckSurfaceStyle.AUTOMOTIVE -> mix(base, Color(0xFF23445E), level * .04f)
        DeckSurfaceStyle.CINEMATIC -> mix(base, TubeDeckRuntimeStyle.accent, level * .022f)
        else -> base
    }
}
val TubeDeckSurface: Color get() = themedSurface(0.035f, 0.025f, 1f)
val TubeDeckSurfaceVariant: Color get() = themedSurface(0.060f, 0.055f, 2f)
val TubeDeckSurfaceHighlight: Color get() = themedSurface(0.085f, 0.085f, 3f)
val TubeDeckBorder: Color get() = surfaceShift(TubeDeckBackground, 0.14f, 0.13f)

val TubeDeckAccentCyan: Color get() = TubeDeckRuntimeStyle.accent
val TubeDeckAccentCyanGlow: Color get() = shifted(TubeDeckRuntimeStyle.accent, 0.08f)
val TubeDeckAccentMint = Color(0xFF00E676)
val TubeDeckAccentAmber = Color(0xFFFF9100)
val TubeDeckAccentOrange = Color(0xFFFF5722)
val TubeDeckAccentPurple = Color(0xFF9D4EDD)

val TubeDeckTextPrimary: Color get() = TubeDeckRuntimeStyle.textPrimary
val TubeDeckSurfaceHighlightText: Color get() = if (contrastRatio(TubeDeckTextPrimary, TubeDeckSurfaceHighlight) >= 4.5f) TubeDeckTextPrimary else bestReadableText(TubeDeckSurfaceHighlight)
val TubeDeckTextSecondary: Color get() =
    contrastBlend(TubeDeckTextPrimary, TubeDeckSurface, 0.32f, 4.5f)
val TubeDeckTextTertiary: Color get() =
    contrastBlend(TubeDeckTextPrimary, TubeDeckSurface, 0.48f, 3.5f)

val TubeDeckActionText: Color get() =
    if (contrastRatio(TubeDeckAccentCyan, TubeDeckSurface) >= 4.5f) TubeDeckAccentCyan
    else TubeDeckTextPrimary

val TubeDeckError = Color(0xFFFF3366)
val TubeDeckSuccess = Color(0xFF00E676)
