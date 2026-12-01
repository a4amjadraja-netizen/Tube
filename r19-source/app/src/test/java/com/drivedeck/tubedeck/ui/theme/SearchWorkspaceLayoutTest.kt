package com.drivedeck.tubedeck.ui.theme
import org.junit.Assert.*
import org.junit.Test
class SearchWorkspaceLayoutTest {
    @Test fun optionalActionsCannotConsumeInputBudget() {
        for (width in 240..2000) assertTrue(SearchLayoutPolicy.availableInputWidthDp(width) >= 100)
        assertFalse(SearchLayoutPolicy.showHeaderField(179))
        assertTrue(SearchLayoutPolicy.showHeaderField(180))
        assertFalse(SearchLayoutPolicy.showWorkspaceVoice(359))
        assertTrue(SearchLayoutPolicy.showWorkspaceVoice(360))
        assertFalse(SearchLayoutPolicy.showWorkspaceClear(263))
        assertTrue(SearchLayoutPolicy.showWorkspaceClear(264))
    }
    @Test fun typographyUsesStableSizes() {
        assertEquals(16, SearchLayoutPolicy.textSizeSp(false))
        assertEquals(18, SearchLayoutPolicy.textSizeSp(true))
    }
}
