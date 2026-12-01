package com.drivedeck.tubedeck.ui.theme
import org.junit.Assert.*
import org.junit.Test
class StandardIdentityTest {
    @Test fun allStandardPresetsOwnDistinctIdentities() {
        val all=DeckThemeCatalog.presets.map { StandardIdentities.of(it.name) }
        assertEquals(14,all.size)
        assertEquals(all.size,all.map{it.nav}.distinct().size)
        assertEquals(all.size,all.map{it.motion}.distinct().size)
        assertTrue(all.all{it.labels.size==4})
    }
}
