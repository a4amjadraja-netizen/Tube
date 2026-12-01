package com.drivedeck.tubedeck.ui.theme
import org.junit.Assert.*
import org.junit.Test
class WatchPresentationTest {
    @Test fun profilesAreDistinctAndWithinUsableBounds() {
        val profiles = DeckThemeCatalog.presets.map { WatchPresentations.forTheme(it.name) }
        assertEquals(DeckThemeCatalog.presets.size, profiles.distinct().size)
        assertTrue(profiles.all { it.sideFraction in .25f.. .42f && it.thumbnailDp > 0 })
    }
    @Test fun resizeKeepsBothPanelsUsable() {
        for (width in listOf(560f, 640f, 873f, 1280f)) {
            for (fraction in listOf(.50f, .60f, .70f, .80f)) {
                val player = WatchPresentations.playerWidth(width, fraction)
                assertTrue(player >= 260f)
                assertTrue(width - player - 8f >= 200f)
            }
        }
        for (height in listOf(180f, 300f, 390f, 873f)) {
            val player = WatchPresentations.stackedHeight(height, 640f, 16f / 9f, .70f, true)
            assertTrue(player >= 0f && player <= height - 8f)
        }
    }
    @Test fun sidePanelNeverOverridesFullscreenOrPip() {
        assertTrue(WatchPresentations.sideEnabled(873, 393, false, false))
        assertFalse(WatchPresentations.sideEnabled(393, 873, false, false))
        assertFalse(WatchPresentations.sideEnabled(873, 393, true, false))
        assertFalse(WatchPresentations.sideEnabled(873, 393, false, true))
        assertTrue(WatchPresentations.sideEnabled(600, 390, false, false))
        assertFalse(WatchPresentations.sideEnabled(520, 390, false, false))
    }
}
