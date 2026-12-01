package com.drivedeck.tubedeck.ui.theme
import org.junit.Assert.*
import org.junit.Test
class WatchSidebarPolicyTest {
    @Test fun narrowPanelsSwitchToFullWidthCards() {
        assertTrue(WatchSidebarPolicy.useArtwork(259f))
        assertFalse(WatchSidebarPolicy.useArtwork(260f))
        assertTrue(WatchSidebarPolicy.useArtwork(350f, 2f))
    }
    @Test fun rowReservesTitleWidthAtDifferentFontScales() {
        for (scale in listOf(0.85f, 1f, 1.3f, 1.5f, 2f)) for (width in 1..2400) {
            if (!WatchSidebarPolicy.useArtwork(width.toFloat(), scale)) {
                val thumb = WatchSidebarPolicy.thumbnailWidth(width.toFloat(), 168f, scale)
                assertTrue(thumb > 0 && thumb <= 168f)
                assertTrue(thumb <= width * .43f)
                assertTrue(width - thumb + .001f >= 144f * scale.coerceAtLeast(1f) + 8f)
            }
        }
    }
}
