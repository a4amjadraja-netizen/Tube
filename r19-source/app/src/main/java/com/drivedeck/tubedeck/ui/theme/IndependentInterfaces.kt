package com.drivedeck.tubedeck.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.text.font.FontFamily

object IndependentInterfaces {
    val modes = listOf("Standard", "NOVA", "AXIS", "AURA")
    val intensities = listOf("Lite", "Balanced", "Premium")
    fun normalize(mode: String?): String = mode?.takeIf { it in modes } ?: "Standard"
    fun intensity(value: String?): String = value?.takeIf { it in intensities } ?: "Balanced"
    fun profile(mode: String, intensity: String, accent: Long, background: Long): DeckThemeProfile {
        val lite = intensity == "Lite"
        val premium = intensity == "Premium"
        val axis = mode == "AXIS"
        val p = novaPalette(accent, background)
        return DeckThemeProfile(
            name = mode, accentArgb = accent, backgroundArgb = background,
            textArgb = if (p.text == androidx.compose.ui.graphics.Color.Black) 0xFF000000L else 0xFFFFFFFFL,
            fontFamily = if (axis) FontFamily.SansSerif else FontFamily.Serif,
            cornerRadiusDp = if (axis) 3 else if (lite) 8 else if (premium) 24 else 16,
            contentGapDp = if (lite) 5 else if (premium) 14 else 9,
            navigationPlacement = if (axis) DeckNavigationPlacement.SIDE else DeckNavigationPlacement.BOTTOM,
            navigationHeightDp = if (lite) 52 else 64,
            navigationRailWidthDp = if (lite) 64 else if (premium) 96 else 78,
            geometry = if (axis) DeckCardGeometry.COMPACT else DeckCardGeometry.CINEMA,
            homeLayout = if (axis) DeckHomeLayout.AUTOMOTIVE_DASHBOARD else DeckHomeLayout.HERO_BANNER,
            searchStyle = if (axis) DeckSearchStyle.COMPACT else DeckSearchStyle.COLLAPSIBLE,
            playerChrome = if (axis) DeckPlayerChrome.LIVING_ROOM else DeckPlayerChrome.CINEMA,
            surfaceStyle = if (axis) DeckSurfaceStyle.AUTOMOTIVE else DeckSurfaceStyle.CINEMATIC
        )
    }
    fun effects(mode: String, intensity: String, constrained: Boolean): String =
        if (constrained || mode == "AXIS" || intensity == "Lite") "Performance"
        else if (intensity == "Premium") "Premium" else "Balanced"
}
val LocalIndependentIntensity = compositionLocalOf { "Balanced" }
