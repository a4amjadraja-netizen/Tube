package com.drivedeck.tubedeck.ui.theme
import org.junit.Assert.*
import org.junit.Test
class DeckVisualPolicyTest {
    @Test fun featuredAndLegacyNamesResolve() {
        assertEquals(8, DeckThemeCatalog.featuredPresets.size)
        assertEquals("YouTube Desktop", DeckThemeCatalog.get("YouTube Desktop Pro").name)
        assertEquals("Glass Midnight", DeckThemeCatalog.get("Aurora Glass").name)
        assertEquals(DeckSurfaceStyle.OLED, DeckThemeCatalog.get("AMOLED Black").surfaceStyle)
    }
    @Test fun lowResourceModeWinsAndCarAutoIsCheap() {
        assertEquals("Performance", DeckVisualPolicy.performance("Premium", false, false, true))
        assertFalse(DeckVisualPolicy.visuals("Auto", false, true, false, true, true).ambient)
        assertFalse(DeckVisualPolicy.visuals("Auto", true, false, false, true, true).motion)
        assertTrue(DeckVisualPolicy.visuals("Premium", false, false, false, true, true).ambient)
    }
    @Test fun appearanceOverridesPreserveLayoutIdentity() {
        val base = DeckThemeCatalog.get("YouTube Desktop")
        val changed = DeckVisualPolicy.profile(base, "Compact", 0)
        assertEquals(base.name, changed.name)
        assertEquals(base.homeLayout, changed.homeLayout)
        assertEquals(0, changed.cornerRadiusDp)
        assertTrue(changed.contentGapDp < base.contentGapDp)
        assertEquals(DeckNavigationPlacement.BOTTOM, DeckVisualPolicy.navigation(DeckThemeCatalog.get("SmartTube TV"), 360, 800))
        assertEquals(DeckNavigationPlacement.SIDE, DeckVisualPolicy.navigation(base, 800, 360))
    }
}
