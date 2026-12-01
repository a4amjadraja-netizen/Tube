package com.drivedeck.tubedeck.ui.theme
import org.junit.Assert.*
import org.junit.Test
class ThemePlayerIdentitiesTest {
    @Test fun allSeventeenHaveDedicatedWatchPresentation() {
        val names=DeckThemeCatalog.presets.map{it.name}+listOf("NOVA","AXIS","AURA")
        assertEquals(names.toSet(),ThemePlayerIdentities.all.keys)
        assertEquals(17,names.map{ThemePlayerIdentities.of(it)}.distinct().size)
        assertTrue(names.all{ThemePlayerIdentities.of(it).trackDp>0})
        assertTrue(names.all{ThemePlayerIdentities.shell(it,true)==WatchShell.FLAT})
    }
    @Test fun desktopAndCockpitUseDockWhileCinemaUsesCenter() {
        assertEquals(TransportPlacement.DOCK,ThemePlayerIdentities.of("YouTube Desktop").placement)
        assertEquals(TransportPlacement.DOCK,ThemePlayerIdentities.of("AXIS").placement)
        assertEquals(TransportPlacement.CENTER,ThemePlayerIdentities.of("Cinema").placement)
        assertEquals(WatchTabStyle.UNDERLINE,ThemePlayerIdentities.of("VLC Minimal").tabs)
    }
}
