package com.drivedeck.tubedeck.data.model
import org.junit.Assert.*
import org.junit.Test
class IndividualQualityOverrideTest {
    @Test fun defaultsInheritAndExplicitOverridesWin() {
        val settings=TubeDeckSettings(preferredPlaybackQualityHeight=720)
        assertEquals(720,settings.effectivePlaybackQualityHeight)
        assertEquals("720p",GlobalVideoQuality.downloadOverride(720,settings.customQualityOverride,false))
        assertEquals("1080p",GlobalVideoQuality.downloadOverride(720,"1080p",false))
        assertEquals("360p",GlobalVideoQuality.downloadOverride(720,"Auto",false))
        assertEquals("Best",GlobalVideoQuality.downloadOverride(720,"Best",false))
        assertEquals(720,GlobalVideoQuality.effectiveHeight(720,"invalid"))
    }
    @Test fun globalResetDoesNotChangeOtherSettings() {
        val s=TubeDeckSettings(preferredPlaybackQualityHeight=720,playbackQualityOverride="480p",instantQualityOverride="Best",customQualityOverride="1080p",playlistQualityOverride="360p",autoSaveQualityOverride="Auto",homeHistoryEnabled=false)
        val reset=s.withGlobalQuality("2160p")
        assertEquals(2160,reset.effectivePlaybackQualityHeight)
        assertTrue(listOf(reset.playbackQualityOverride,reset.instantQualityOverride,reset.customQualityOverride,reset.playlistQualityOverride,reset.autoSaveQualityOverride).all{it==GlobalVideoQuality.INHERIT})
        assertFalse(reset.homeHistoryEnabled)
    }
}
