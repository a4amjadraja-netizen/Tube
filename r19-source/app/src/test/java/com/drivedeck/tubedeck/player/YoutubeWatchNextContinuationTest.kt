package com.drivedeck.tubedeck.player

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class YoutubeWatchNextContinuationTest {
    @Test fun relatedCursorFromExpectedContainer() {
        val root = JSONObject("""{"secondaryResults":{"results":[{"compactVideoRenderer":{"videoId":"test1234567"}},{"continuationItemRenderer":{"continuationEndpoint":{"continuationCommand":{"token":"related-next"}}}}]}}""")
        assertEquals("related-next", YoutubeWatchNextClient.relatedContinuation(root))
    }
    @Test fun unrelatedCommentOrPlaylistTokensAreIgnored() {
        val root = JSONObject("""{"comments":{"continuationItemRenderer":{"continuationEndpoint":{"continuationCommand":{"token":"comments-next"}}}},"playlist":{"continuationItemRenderer":{"continuationEndpoint":{"continuationCommand":{"token":"playlist-next"}}}}}""")
        assertNull(YoutubeWatchNextClient.relatedContinuation(root))
    }
    @Test fun invalidOrExhaustedResultsReturnNoCursor() {
        assertNull(YoutubeWatchNextClient.relatedContinuation(JSONObject("""{"results":[]}""")))
        assertNull(YoutubeWatchNextClient.relatedContinuation(null))
    }
}
