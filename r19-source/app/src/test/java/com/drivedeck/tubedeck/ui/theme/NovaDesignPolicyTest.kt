package com.drivedeck.tubedeck.ui.theme
import org.junit.Assert.*
import org.junit.Test
class NovaDesignPolicyTest {
    @Test fun layoutsReallyDiffer() {
        val layouts=listOf("Lite","Balanced","Premium").map(NovaPolicy::layout)
        assertEquals(3,layouts.map { it.spotlightRatio }.distinct().size)
        assertEquals(3,layouts.map { it.dockHeight }.distinct().size)
        assertEquals(3,layouts.map { it.gap }.distinct().size)
        assertEquals("Performance",NovaPolicy.performance("Premium",true))
    }
    @Test fun arbitraryHex() {
        assertEquals(0xFF123ABCL,NovaPolicy.parseHex("#123abc"))
        assertNull(NovaPolicy.parseHex("#123"))
        assertNull(NovaPolicy.parseHex("123x56"))
        assertEquals("#123ABC",NovaPolicy.hex(0xFF123ABCL))
    }
}
