package com.drivedeck.tubedeck.ui.theme
import org.junit.Assert.*
import org.junit.Test
class DeckViewportTest {
    @Test fun viewportRules() {
        assertEquals(DeckViewport.PHONE, DeckVisualPolicy.viewport(360,800,false,false))
        assertEquals(DeckViewport.LANDSCAPE, DeckVisualPolicy.viewport(800,360,false,false))
        assertEquals(DeckViewport.TABLET, DeckVisualPolicy.viewport(900,1200,false,false))
        assertEquals(DeckViewport.TV, DeckVisualPolicy.viewport(960,540,true,false))
        assertEquals(DeckViewport.AUTOMOTIVE, DeckVisualPolicy.viewport(800,360,true,true))
    }
    @Test fun featuredLayoutsAreIndividuallyDistinct() {
        assertEquals(8, DeckThemeCatalog.featuredPresets.map { it.homeLayout }.distinct().size)
        assertEquals(8, DeckThemeCatalog.featuredPresets.map { ThemeWatchPolicy.controls(it.name) }.distinct().size)
    }
}
