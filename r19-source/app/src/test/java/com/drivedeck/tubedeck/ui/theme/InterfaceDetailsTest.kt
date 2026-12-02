package com.drivedeck.tubedeck.ui.theme
import org.junit.Assert.*
import org.junit.Test
class InterfaceDetailsTest {
    @Test fun allModesHaveExplicitDetailContracts() {
        val names=DeckThemeCatalog.presets.map{it.name}+listOf("NOVA","AXIS","AURA")
        assertEquals(names.toSet(),InterfaceDetails.all.keys)
        assertEquals(17,names.map{InterfaceDetails.of(it)}.distinct().size)
        assertTrue(names.all{InterfaceDetails.animation(it,false)==0})
        assertTrue(names.all{InterfaceDetails.of(it).miniHeight>=44})
        assertTrue(names.all{InterfaceDetails.of(it).progressHeight>0})
    }
}
