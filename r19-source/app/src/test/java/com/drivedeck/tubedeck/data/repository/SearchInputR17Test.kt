package com.drivedeck.tubedeck.data.repository

import com.drivedeck.tubedeck.player.YoutubeSearchPolicy
import org.junit.Assert.*
import org.junit.Test

class SearchInputR17Test {
    @Test fun fullUrlsAreNotTruncatedAtTextQueryLimit() {
        val url = "https://www.youtube.com/watch?v=abcdefghijk&list=" + "a".repeat(300)
        assertEquals(url, SearchAssistPolicy.clean(url))
        assertEquals(url, YoutubeSearchPolicy.directHttpsUrl(url))
        assertTrue(SearchAssistPolicy.record(url, emptyList()).isEmpty())
    }
    @Test fun directLinksAreHttpsOnlyAndMustHaveHost() {
        assertEquals("https://youtu.be/abcdefghijk", YoutubeSearchPolicy.directHttpsUrl("youtu.be/abcdefghijk"))
        assertNull(YoutubeSearchPolicy.directHttpsUrl("https://"))
        assertNull(YoutubeSearchPolicy.directHttpsUrl("https://user@example.com"))
        assertNull(YoutubeSearchPolicy.directHttpsUrl("javascript:alert(1)"))
        assertNull(YoutubeSearchPolicy.directHttpsUrl("food delivery"))
    }
    @Test fun unicodeAndDuplicateSuggestionsRetainedWithoutUrlHistory() {
        assertEquals("اردو خبریں", SearchAssistPolicy.clean("  اردو   خبریں  "))
        assertEquals(listOf("Music"), SearchAssistPolicy.merge("mu", listOf("Music"), listOf("MUSIC", "https://example.com")))
        assertTrue(SearchAssistPolicy.record("youtube.com/watch?v=abcdefghijk", emptyList()).isEmpty())
    }
}
