package com.drivedeck.tubedeck.data.repository

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoDownloadPolicyTest {
    @Test fun excludesHeadlines() {
        assertTrue(AutoDownloadPolicy.isNews(title = "Latest Headlines Today"))
        assertTrue(AutoDownloadPolicy.isNews(title = "Amazing recipe", channelTitle = "World News Network"))
        assertTrue(AutoDownloadPolicy.isNews(title = "Interview", category = "News & Politics"))
        assertTrue(AutoDownloadPolicy.isNews(title = "Breaking: Live Update"))
        assertTrue(AutoDownloadPolicy.isNews(title = "آج کی تازہ خبریں"))
        assertTrue(AutoDownloadPolicy.isNews(title = "Aaj ki taaza khabrein"))
        assertTrue(AutoDownloadPolicy.isNews(title = "Sports highlights", channelTitle = "Metro Newsroom"))
    }

    @Test fun doesNotBanOrdinaryVideos() {
        assertFalse(AutoDownloadPolicy.isNews(title = "Good news! I finally finished my guitar"))
        assertFalse(AutoDownloadPolicy.isNews(title = "Beginner guitar tutorial", channelTitle = "Acoustic Academy"))
        assertFalse(AutoDownloadPolicy.isNews(title = "Nature documentary", description = "News about our next stream later this year"))
    }
}
