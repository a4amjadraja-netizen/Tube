package com.drivedeck.tubedeck.data.repository

import org.junit.Assert.*
import org.junit.Test

class AutoSaveQualityPolicyTest {
    @Test fun defaultAndNetworkSelectionAreIndependent() {
        assertEquals("1080p", AutoSaveQualityPolicy.normalize(null))
        assertEquals("480p", AutoSaveQualityPolicy.choose("480p", false, "720p", "360p", false))
        assertEquals("720p", AutoSaveQualityPolicy.choose("480p", true, "720p", "360p", true))
        assertEquals("360p", AutoSaveQualityPolicy.choose("480p", true, "720p", "360p", false))
        assertEquals("480p", AutoSaveQualityPolicy.choose("480p", true, "720p", "360p", null))
    }
    @Test fun resolutionCapNeverAcceptsUnknownOrHigherVideo() {
        for (quality in AutoSaveQualityPolicy.choices) {
            val ceiling = AutoSaveQualityPolicy.ceiling(quality)
            assertFalse(AutoSaveQualityPolicy.permits(0, ceiling))
            if (ceiling < Int.MAX_VALUE) {
                assertTrue(AutoSaveQualityPolicy.permits(ceiling, ceiling))
                assertFalse(AutoSaveQualityPolicy.permits(ceiling + 1, ceiling))
            }
        }
        assertEquals("1080p", AutoSaveQualityPolicy.normalize("invalid"))
    }
}
