package com.drivedeck.tubedeck.ui.theme
import org.junit.Assert.*
import org.junit.Test
class StudioCompletionTest {
    @Test fun aspectRatioOverrides() {
        assertEquals(1f, DeckVisualPolicy.thumbnailRatio("Square"), .001f)
        assertEquals(4f/3f, DeckVisualPolicy.thumbnailRatio("4:3"), .001f)
        assertEquals(2.2f, DeckVisualPolicy.thumbnailRatio("Theme",2.2f), .001f)
    }
    @Test fun sidebarAndBlurFallbacks() {
        assertTrue(DeckVisualPolicy.sidebarLeft("Left",false))
        assertFalse(DeckVisualPolicy.sidebarLeft("Right",true))
        assertTrue(DeckVisualPolicy.sidebarLeft("Remember",true))
        assertEquals(0, DeckVisualPolicy.blurRadius("Premium",30))
        assertEquals(0, DeckVisualPolicy.blurRadius("Performance",36))
        assertTrue(DeckVisualPolicy.blurRadius("Premium",36)>DeckVisualPolicy.blurRadius("Balanced",36))
    }
}
