package com.drivedeck.tubedeck.ui.theme
import org.junit.Assert.*
import org.junit.Test
class IndependentInterfacesTest {
    @Test fun fourFamiliesAndThreeIntensities() {
        assertEquals(listOf("Standard","NOVA","AXIS","AURA"),IndependentInterfaces.modes)
        assertEquals(14,DeckThemeCatalog.presets.size)
        assertEquals("AXIS",IndependentInterfaces.normalize("AXIS"))
        assertEquals("AURA",IndependentInterfaces.normalize("AURA"))
        assertEquals("Standard",IndependentInterfaces.normalize("unknown"))
        assertEquals("Performance",IndependentInterfaces.effects("AURA","Premium",true))
        assertEquals("Performance",IndependentInterfaces.effects("AXIS","Premium",false))
        assertEquals("Premium",IndependentInterfaces.effects("AURA","Premium",false))
    }
    @Test fun watchQueueLayoutsAreDistinct() {
        assertEquals(QueueCardLayout.NUMBERED,ThemeWatchPolicy.controls("AXIS").queue)
        assertEquals(QueueCardLayout.ARTWORK,ThemeWatchPolicy.controls("AURA").queue)
        assertNotEquals(WatchPresentations.forTheme("AXIS"),WatchPresentations.forTheme("AURA"))
    }
}
