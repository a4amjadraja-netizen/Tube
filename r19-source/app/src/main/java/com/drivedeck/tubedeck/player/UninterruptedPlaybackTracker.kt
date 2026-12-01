package com.drivedeck.tubedeck.player

/**
 * Records a natural start-to-finish play. Buffering alone does not disqualify a view,
 * but pause, seek, or starting from a saved position does.
 */
internal class UninterruptedPlaybackTracker {
    private var started = false
    private var eligible = false
    private var delivered = false

    fun onPlaying(positionMs: Long) {
        if (!started) {
            started = true
            eligible = positionMs in 0L..2_500L
        }
    }

    fun onUserPause() {
        if (started) eligible = false
    }

    fun onSeek() {
        if (started) eligible = false
    }

    fun onEnded(positionMs: Long, durationMs: Long): Boolean {
        if (!started || !eligible || delivered) return false
        if (durationMs < 5_000L || positionMs < durationMs - 3_000L) return false
        delivered = true
        return true
    }
}
