package com.drivedeck.tubedeck.ui.theme

import org.junit.Assert.*
import org.junit.Test

class DesktopLayoutPolicyTest {
    @Test fun desktopGridNeverUsesPhoneSizedDesktopColumns() {
        assertEquals(1, DesktopLayoutPolicy.columns(320))
        assertEquals(2, DesktopLayoutPolicy.columns(520))
        assertEquals(3, DesktopLayoutPolicy.columns(780))
        assertEquals(4, DesktopLayoutPolicy.columns(1100))
        assertEquals(5, DesktopLayoutPolicy.columns(1440))
        for (width in 200..2400) {
            val columns = DesktopLayoutPolicy.columns(width)
            assertTrue(columns in 1..5)
            assertTrue(width / columns >= 200)
            assertTrue(columns <= DesktopLayoutPolicy.columns(width + 1))
        }
    }
    @Test fun railsNeverCrowdSmallDisplays() {
        assertFalse(DesktopLayoutPolicy.showRail(390, 844))
        assertTrue(DesktopLayoutPolicy.showRail(800, 360))
        assertFalse(DesktopLayoutPolicy.expandedRail(800, 360, true))
        assertTrue(DesktopLayoutPolicy.expandedRail(1280, 720, true))
        assertFalse(DesktopLayoutPolicy.expandedRail(1280, 720, false))
    }
    @Test fun countFormatIsStableAndLocaleIndependent() {
        assertEquals("", DesktopLayoutPolicy.compactCount(-1))
        assertEquals("999", DesktopLayoutPolicy.compactCount(999))
        assertEquals("1K", DesktopLayoutPolicy.compactCount(1000))
        assertEquals("1.2K", DesktopLayoutPolicy.compactCount(1250))
        assertEquals("150K", DesktopLayoutPolicy.compactCount(150000))
        assertEquals("1.5M", DesktopLayoutPolicy.compactCount(1500000))
        assertEquals("2B", DesktopLayoutPolicy.compactCount(2000000000))
    }
}
