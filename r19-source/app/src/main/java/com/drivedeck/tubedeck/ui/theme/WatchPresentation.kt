package com.drivedeck.tubedeck.ui.theme

/** Native watch presentation, independent of the playback engine. */
enum class WatchCardStyle { COMPACT, ROW, ARTWORK }
enum class RecommendationLayout { ROWS, ARTWORK, GRID, SHELVES, SPOTLIGHT }
enum class QueueCardLayout { NUMBERED, ARTWORK, COMPACT, METADATA }
enum class WatchSection { PLAYLIST, EPISODES, RELATED }
data class ThemeWatchControls(val recommendations: RecommendationLayout, val queue: QueueCardLayout,
    val searchQueue: Boolean, val thumbnailRadiusDp: Int, val gridMinDp: Int)
object ThemeWatchPolicy {
    fun controls(name: String): ThemeWatchControls = when (name) {
        "AXIS" -> ThemeWatchControls(RecommendationLayout.ROWS,QueueCardLayout.NUMBERED,true,3,160)
        "AURA" -> ThemeWatchControls(RecommendationLayout.SPOTLIGHT,QueueCardLayout.ARTWORK,false,20,180)
        "NOVA" -> ThemeWatchControls(RecommendationLayout.GRID, QueueCardLayout.METADATA, true, 5, 155)
        "SmartTube TV" -> ThemeWatchControls(RecommendationLayout.ARTWORK, QueueCardLayout.ARTWORK, false, 12, 148)
        "YouTube Classic" -> ThemeWatchControls(RecommendationLayout.ROWS, QueueCardLayout.NUMBERED, true, 8, 140)
        "YouTube Desktop" -> ThemeWatchControls(RecommendationLayout.ROWS, QueueCardLayout.NUMBERED, true, 8, 150)
        "Netflix Spotlight" -> ThemeWatchControls(RecommendationLayout.GRID, QueueCardLayout.ARTWORK, false, 4, 130)
        "Plex Library" -> ThemeWatchControls(RecommendationLayout.GRID, QueueCardLayout.METADATA, true, 6, 112)
        "Kodi Media Hub" -> ThemeWatchControls(RecommendationLayout.ROWS, QueueCardLayout.METADATA, true, 3, 140)
        "Apple TV Showcase" -> ThemeWatchControls(RecommendationLayout.SHELVES, QueueCardLayout.ARTWORK, false, 16, 160)
        "VLC Minimal" -> ThemeWatchControls(RecommendationLayout.ROWS, QueueCardLayout.COMPACT, true, 2, 100)
        "Spotify Discovery" -> ThemeWatchControls(RecommendationLayout.ROWS, QueueCardLayout.COMPACT, true, 9, 112)
        "Cinema" -> ThemeWatchControls(RecommendationLayout.SPOTLIGHT, QueueCardLayout.ARTWORK, false, 8, 150)
        "AMOLED Infinity" -> ThemeWatchControls(RecommendationLayout.ROWS, QueueCardLayout.COMPACT, true, 0, 118)
        "Glass Midnight" -> ThemeWatchControls(RecommendationLayout.SHELVES, QueueCardLayout.ARTWORK, true, 18, 168)
        "Material Expressive" -> ThemeWatchControls(RecommendationLayout.GRID, QueueCardLayout.ARTWORK, true, 24, 156)
        "DriveDeck Automotive Pro" -> ThemeWatchControls(RecommendationLayout.ROWS, QueueCardLayout.NUMBERED, true, 12, 180)
        else -> ThemeWatchControls(RecommendationLayout.GRID, QueueCardLayout.NUMBERED, true, 14, 130)
    }
    fun sections(hasPlaylist: Boolean, episodes: Boolean, related: Boolean): List<WatchSection> =
        listOfNotNull(WatchSection.PLAYLIST.takeIf { hasPlaylist }, WatchSection.EPISODES.takeIf { episodes },
            WatchSection.RELATED.takeIf { related })
    fun selected(requested: WatchSection?, available: List<WatchSection>): WatchSection? =
        requested?.takeIf { it in available } ?: available.firstOrNull()
    fun matches(query: String, title: String, channel: String): Boolean =
        query.trim().split(Regex("\\s+")).all { it.isEmpty() || title.contains(it, ignoreCase = true) || channel.contains(it, ignoreCase = true) }
    fun recommendationKey(videoId: String, title: String, duration: Long): String =
        if (title.isBlank() || duration <= 0L) videoId else "${title.trim().lowercase(java.util.Locale.ROOT).replace(Regex("\\s+"), " ")}|$duration"
    fun gridColumns(widthDp: Int, minDp: Int): Int = (widthDp / minDp.coerceAtLeast(1)).coerceIn(1, 3)
}
data class WatchPresentation(val heading: String, val sideFraction: Float, val cardStyle: WatchCardStyle,
    val portraitPlayerRatio: Float, val panelGapDp: Int, val thumbnailDp: Int)
object WatchPresentations {
    fun forTheme(name: String): WatchPresentation = when (name) {
        "AXIS" -> WatchPresentation("Command queue",.40f,WatchCardStyle.COMPACT,16f/9f,4,100)
        "AURA" -> WatchPresentation("Continue the story",.29f,WatchCardStyle.ARTWORK,16f/9f,15,180)
        "NOVA" -> WatchPresentation("Explore", .38f, WatchCardStyle.ROW, 16f/9f, 12, 128)
        "SmartTube TV" -> WatchPresentation("Up next", .38f, WatchCardStyle.ARTWORK, 16f/9f, 12, 148)
        "YouTube Classic" -> WatchPresentation("Up next", .34f, WatchCardStyle.ROW, 16f/9f, 8, 120)
        "YouTube Desktop" -> WatchPresentation("Up next", .34f, WatchCardStyle.ROW, 16f/9f, 8, 168)
        "Netflix Spotlight" -> WatchPresentation("More like this", .30f, WatchCardStyle.ARTWORK, 16f/9f, 10, 144)
        "Plex Library" -> WatchPresentation("Play queue", .32f, WatchCardStyle.ROW, 16f/10f, 8, 104)
        "Kodi Media Hub" -> WatchPresentation("Now playing queue", .36f, WatchCardStyle.ROW, 16f/10f, 10, 116)
        "Apple TV Showcase" -> WatchPresentation("Watch next", .31f, WatchCardStyle.ARTWORK, 16f/9f, 14, 152)
        "VLC Minimal" -> WatchPresentation("Playlist", .30f, WatchCardStyle.COMPACT, 16f/9f, 4, 72)
        "Spotify Discovery" -> WatchPresentation("Queue / Discover", .33f, WatchCardStyle.COMPACT, 16f/11f, 9, 88)
        "Cinema" -> WatchPresentation("Coming up", .28f, WatchCardStyle.ARTWORK, 16f/9f, 13, 144)
        "Glass Midnight" -> WatchPresentation("Explore more", .36f, WatchCardStyle.ARTWORK, 16f/9f, 16, 158)
        "AMOLED Infinity" -> WatchPresentation("Your library", .30f, WatchCardStyle.COMPACT, 16f/9f, 6, 112)
        "Material Expressive" -> WatchPresentation("Discover next", .35f, WatchCardStyle.ARTWORK, 16f/9f, 14, 150)
        "DriveDeck Automotive Pro" -> WatchPresentation("Up next", .34f, WatchCardStyle.ROW, 16f/9f, 6, 140)
        else -> WatchPresentation("Up next", .35f, WatchCardStyle.ROW, 16f/13f, 8, 120)
    }
    // All dimensions are measured after safeDrawing insets. Preserve a usable queue and player.
    fun maxPlayerFraction(width: Float): Float = ((width - 208f) / width.coerceAtLeast(1f)).coerceIn(.50f, .80f)
    fun playerWidth(width: Float, requested: Float, divider: Float = 8f): Float {
        val usable = (width - divider).coerceAtLeast(0f)
        val minimum = 260f.coerceAtMost(usable * .5f)
        val maximum = (usable - 200f).coerceAtLeast(minimum)
        return (width * requested.coerceIn(.50f, .80f)).coerceIn(minimum, maximum)
    }
    fun stackedHeight(height: Float, width: Float, ratio: Float, requested: Float, theater: Boolean, divider: Float = 8f): Float {
        val usable = (height - divider).coerceAtLeast(0f)
        val maximum = (usable - 112f).coerceAtLeast(usable * .35f)
        // The preferred fraction can intentionally letterbox; resizing must remain effective beyond 16:9.
        val fallback = if (theater) .58f else (width / ratio.coerceAtLeast(1f) / height.coerceAtLeast(1f)).coerceIn(.25f, .60f)
        val preferred = height * (if (requested.isFinite()) requested.coerceIn(.25f, .70f) else fallback)
        return preferred.coerceIn(usable * .25f, maximum.coerceAtMost(usable))
    }
    fun sideEnabled(widthDp: Int, heightDp: Int, fullscreen: Boolean, pip: Boolean): Boolean =
        !fullscreen && !pip && widthDp >= 560 && widthDp > heightDp
}
