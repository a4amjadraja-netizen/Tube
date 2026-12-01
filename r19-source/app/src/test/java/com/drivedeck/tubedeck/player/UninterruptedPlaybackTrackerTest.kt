package com.drivedeck.tubedeck.player

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UninterruptedPlaybackTrackerTest {
    @Test fun naturalCompletionEmitsOnce() {
        val tracker = UninterruptedPlaybackTracker()
        tracker.onPlaying(500)
        assertTrue(tracker.onEnded(60_000, 60_000))
        assertFalse(tracker.onEnded(60_000, 60_000))
    }
    @Test fun pausedPlaybackIsExcluded() {
        val tracker = UninterruptedPlaybackTracker()
        tracker.onPlaying(0)
        tracker.onUserPause()
        assertFalse(tracker.onEnded(60_000, 60_000))
    }
    @Test fun seeksAndResumeAreExcluded() {
        val seek = UninterruptedPlaybackTracker()
        seek.onPlaying(0)
        seek.onSeek()
        assertFalse(seek.onEnded(60_000, 60_000))
        val resumed = UninterruptedPlaybackTracker()
        resumed.onPlaying(10_000)
        assertFalse(resumed.onEnded(60_000, 60_000))
    }
}
