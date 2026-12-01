package com.drivedeck.tubedeck.ui.theme

import org.junit.Assert.*
import org.junit.Test

class SearchLayoutPolicyTest {
    @Test fun thresholdsPreventOvercrowdedToolbar() {
        assertFalse(SearchLayoutPolicy.inlineDesktopSearch(719))
        assertTrue(SearchLayoutPolicy.inlineDesktopSearch(720))
        assertFalse(SearchLayoutPolicy.horizontalResults(559))
        assertTrue(SearchLayoutPolicy.horizontalResults(560))
        assertFalse(SearchLayoutPolicy.showVoice(239))
        assertTrue(SearchLayoutPolicy.showVoice(240))
    }
}
