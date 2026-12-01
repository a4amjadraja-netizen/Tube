package com.drivedeck.tubedeck.ui.theme
import org.junit.Assert.*
import org.junit.Test
class NovaPolicyTest {
    @Test fun separateFromStandardCatalog() {
        assertEquals("NOVA",DeckThemeCatalog.get("NOVA").name)
        assertFalse(DeckThemeCatalog.presets.any { it.name=="NOVA" })
    }
    @Test fun intensityAndHardwareSafety() {
        assertEquals("Performance",NovaPolicy.performance("Lite",false))
        assertEquals("Performance",NovaPolicy.performance("Premium",true))
        assertEquals("Balanced",NovaPolicy.performance("Balanced",false))
        assertEquals("Premium",NovaPolicy.performance("Premium",false))
    }
    @Test fun responsiveColumns() {
        assertEquals(2,NovaPolicy.columns(360));assertEquals(3,NovaPolicy.columns(720));assertEquals(4,NovaPolicy.columns(1080))
        assertFalse(NovaPolicy.wide(320,640));assertTrue(NovaPolicy.wide(800,400))
    }
}
