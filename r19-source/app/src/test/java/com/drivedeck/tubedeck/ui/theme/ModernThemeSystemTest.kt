package com.drivedeck.tubedeck.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Regression checks for actual theme structural diversity and readable text. */
class ModernThemeSystemTest {
    @Test fun everyVisibleThemeHasDistinctScreenComposition() {
        val presets = DeckThemeCatalog.presets
        assertEquals("All fourteen standard layouts must be available", 14, presets.size)
        assertEquals(14, presets.map { it.name }.distinct().size)
        assertEquals(14, presets.map { it.displayName }.distinct().size)
        assertFalse(presets.any { it.name == "NOVA" })
        assertEquals(
            "Themes must differ in composition, surface treatment or player chrome",
            presets.size,
            presets.map { Triple(it.homeLayout, it.surfaceStyle, it.playerChrome) }.distinct().size
        )
    }

    @Test fun oldSettingsThemeNamesStillResolve() {
        for (name in listOf("ATV", "YouTube Dark", "Android", "Digital HUD",
            "AMOLED Black", "Retro Neon", "Focus Minimal", "Xtreamity")) {
            assertTrue(DeckThemeCatalog.presets.contains(DeckThemeCatalog.get(name)))
        }
    }

    @Test fun readableTitleColorsReachAtLeastSevenToOneContrast() {
        val backgrounds = listOf(Color.Black, Color.White,
            Color(0xFF17191B), Color(0xFFF9F7F2), Color(0xFF0C1711),
            Color(0xFF0F2334), Color(0xFFB5B5B5))
        backgrounds.forEach { background ->
            assertTrue("Illegible primary text on $background",
                contrastRatio(bestReadableText(background), background) >= 7f)
        }
    }
}
