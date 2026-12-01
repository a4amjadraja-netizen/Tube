package com.drivedeck.tubedeck.ui.theme
import org.junit.Assert.*
import org.junit.Test
class ThemeWatchPolicyTest {
    @Test fun allThemesHaveIndividualProfiles() {
        assertEquals(DeckThemeCatalog.presets.size, DeckThemeCatalog.presets.map { ThemeWatchPolicy.controls(it.name) }.distinct().size)
    }
    @Test fun tabsAndSearchPreserveSelectionSemantics() {
        val sections = ThemeWatchPolicy.sections(true, true, true)
        assertEquals(3, sections.size)
        assertEquals(WatchSection.PLAYLIST, ThemeWatchPolicy.selected(null, sections))
        assertEquals(WatchSection.RELATED, ThemeWatchPolicy.selected(WatchSection.RELATED, sections))
        assertEquals(WatchSection.EPISODES, ThemeWatchPolicy.selected(WatchSection.PLAYLIST, listOf(WatchSection.EPISODES)))
        assertNull(ThemeWatchPolicy.selected(null, emptyList()))
        assertTrue(ThemeWatchPolicy.matches("long channel", "Long title", "Channel name"))
        assertFalse(ThemeWatchPolicy.matches("missing", "Long title", "Channel name"))
        assertEquals(1, ThemeWatchPolicy.gridColumns(100, 150))
        assertEquals(3, ThemeWatchPolicy.gridColumns(1000, 150))
    }
}
