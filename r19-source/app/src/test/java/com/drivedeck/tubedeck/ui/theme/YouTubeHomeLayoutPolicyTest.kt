package com.drivedeck.tubedeck.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class YouTubeHomeLayoutPolicyTest {
    @Test fun listRemainsDefaultAndThemeCompositionIsPreserved() {
        assertEquals("List", YouTubeHomeLayoutPolicy.DEFAULT_VIEW_MODE)
        assertTrue(YouTubeHomeLayoutPolicy.usesThemeComposition("List", playlistMode = false))
        assertTrue(YouTubeHomeLayoutPolicy.usesThemeComposition("Theme", playlistMode = false))
        assertFalse(YouTubeHomeLayoutPolicy.usesThemeComposition("Tiles", playlistMode = false))
        assertFalse(YouTubeHomeLayoutPolicy.usesThemeComposition("List", playlistMode = true))
    }

    @Test fun responsiveThresholds() {
        for ((w, c) in listOf(599 to 1, 600 to 2, 899 to 2, 900 to 3, 1199 to 3, 1200 to 4)) {
            assertEquals(c, YouTubeHomeLayoutPolicy.mobileColumns(w))
        }
    }
    @Test fun noOvercrowding() {
        for (w in 1..4000) {
            val c = YouTubeHomeLayoutPolicy.mobileColumns(w)
            assertTrue(c in 1..4)
            assertTrue(c == 1 || w / c >= 300)
            assertTrue(w == 1 || c >= YouTubeHomeLayoutPolicy.mobileColumns(w - 1))
        }
    }
}
