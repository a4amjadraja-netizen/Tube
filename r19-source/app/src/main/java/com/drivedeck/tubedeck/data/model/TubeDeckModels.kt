package com.drivedeck.tubedeck.data.model

enum class DownloadMode(val label: String) {
    VIDEO("Video + Audio"),
    AUDIO("Audio only (M4A/WebM)")
}

enum class PlayerMode(val label: String) {
    WEB("YouTube Web Player"),
    NATIVE("Native ExoPlayer")
}

enum class PlaybackContinuationMode(val label: String) {
    LOOP_CURRENT("Loop"),
    AUTO_NEXT("Auto play"),
    EPISODES("Episodes")
}

enum class TaskStatus {
    QUEUED,
    DOWNLOADING,
    PAUSED,
    COMPLETED,
    FAILED,
    CANCELLED,
    RETRIED
}

data class DownloadTask(
    val id: String,
    val url: String,
    val videoId: String,
    val title: String,
    val thumbnailUrl: String,
    val channelTitle: String = "YouTube Media",
    val durationText: String = "",
    val mode: DownloadMode = DownloadMode.VIDEO,
    val quality: String = "Best",
    val outputFormat: String = "",
    val progress: Float = 0f,
    val speed: String = "0 KB/s",
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val status: TaskStatus = TaskStatus.QUEUED,
    val errorMessage: String? = null,
    val retryCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val sessionId: Long = createdAt,
    val eventAt: Long = createdAt,
    // Source-origin metadata survives queue retries, app restarts and download completion.
    val autoSaved: Boolean = false
)

data class OfflineMedia(
    val id: String,
    val title: String,
    val videoId: String,
    val thumbnailUrl: String,
    val mediaUri: String,
    val isAudioOnly: Boolean = false,
    val qualityLabel: String = "Auto",
    val format: String = "",
    val fileSizeBytes: Long = 0L,
    val durationSeconds: Long = 0L,
    val downloadDate: Long = System.currentTimeMillis(),
    val autoSaved: Boolean = false
)

data class SponsorSegment(
    val category: String,
    val startTime: Float,
    val endTime: Float
)

data class TubeDeckSettings(
    val downloadDir: String = "MyTube",
    val downloadTreeUri: String? = null,
    
    val autoSaveCompletedVideos: Boolean = true,
    val excludeNewsFromAutoSave: Boolean = true,
    val autoSaveQuality: String = "1080p",
    val autoSaveNetworkQuality: Boolean = false,
    val autoSaveUnmeteredQuality: String = "720p",
    val autoSaveMeteredQuality: String = "360p",
    // Standard, Close, or Ask. TV/car keep their dedicated Back flow.
    val playbackBackMode: String = "Standard",

    // Separate settings for different download types
    val instantMode: DownloadMode = DownloadMode.VIDEO,
    val instantQuality: String = "1080p",
    val customMode: DownloadMode = DownloadMode.VIDEO,
    val customQuality: String = "Best",
    
    // Playlist settings
    val playlistMode: DownloadMode = DownloadMode.VIDEO,
    val playlistQuality: String = "1080p",
    
    // Player settings
    val playerMode: PlayerMode = PlayerMode.NATIVE,
    val xyAutoCompatibilityMode: Boolean = false,
    val forceTvNavigation: Boolean = false,
    // 0 = adaptive Auto. Positive values remember a fixed preferred height.
    val preferredPlaybackQualityHeight: Int = 0,
    val preferredPlaybackSpeed: Float = 1.0f,
    val seekIntervalSeconds: Int = 10,
    val autoRotatePlayback: Boolean = true,
    val playbackContinuationMode: PlaybackContinuationMode = PlaybackContinuationMode.AUTO_NEXT,
    val homeSuggestionsEnabled: Boolean = true,
    val homeHistoryEnabled: Boolean = true,
    val homeTrendingEnabled: Boolean = true,
    val homeOfflineEnabled: Boolean = true,
    
    // Movable browser buttons, stored in screen pixels.
    val fabInstantX: Float = 40f,
    val fabInstantY: Float = 120f,
    val fabCustomX: Float = 40f,
    val fabCustomY: Float = 190f,
    
    val adBlockEnabled: Boolean = true,
    val blockVideoAds: Boolean = true,
    val blockBannerAds: Boolean = true,
    val blockTrackers: Boolean = false,
    val sponsorBlockEnabled: Boolean = true,
    val blockShortsEnabled: Boolean = true,
    val pipEnabled: Boolean = true,
    // Performance-first: expensive companion shelves are opt-in by default.
    val autoLoadEpisodes: Boolean = false,
    val autoLoadUpNext: Boolean = false,
    val sideBySideEpisodeFeeds: Boolean = true,
    val desktopYoutubeUiEnabled: Boolean = false,

    // Native-player controller and upward-swipe continuation shelf.
    val playerControllerScale: Float = 1.30f,
    val equalizerTextScale: Float = 1.25f,
    val showRelevantShelf: Boolean = true,
    val showEpisodesShelf: Boolean = true,
    // Next-generation TV improvements are opt-in where extra work is involved.
    val floatingCardsMode: String = "Manual",
    val animatedCardPreviews: Boolean = false, // Off, Manual, Last 15 seconds
    val hideWatchedRecommendations: Boolean = true,
    val lowResourceMode: Boolean = false,
    val resumeAfterInterruptions: Boolean = true,
    val subtitleTextScale: Float = 1.0f,
    val subtitleBottomInsetDp: Int = 0,
    val remoteNextKeyCode: Int = 0,
    val remotePreviousKeyCode: Int = 0,

    // Appearance customization.
    // Independent of themes: Auto follows the theme; all 4 edges can be selected.
    val toolbarPlacement: String = "Auto",
    val appearancePreset: String = "Glass Midnight",
    val fontScale: Float = 1.10f,
    val themeAccentArgb: Long = 0xFF00D2FFL,
    val themeBackgroundArgb: Long = 0xFF080B11L,
    val themeTextArgb: Long = 0xFFFFFFFFL,
    val themeAppearanceMode: String = "Preset",
    val themeDensity: String = "Theme",
    val themeRadiusDp: Int = -1,
    val themePerformance: String = "Auto",
    val themeMotionEnabled: Boolean = true,
    val themeAmbientEnabled: Boolean = true,
    val themeThumbnailRatio: String = "Theme",
    val themeSidebar: String = "Remember",
    val themeHaptics: Boolean = true,
    val interfaceMode: String = "Standard",
    val novaIntensity: String = "Balanced",
    val novaAccentArgb: Long = 0xFFCBF56BL,
    val novaBackgroundArgb: Long = 0xFF111713L,
    val axisIntensity: String = "Balanced",
    val axisAccentArgb: Long = 0xFFFFBE55L,
    val axisBackgroundArgb: Long = 0xFF101820L,
    val auraIntensity: String = "Balanced",
    val auraAccentArgb: Long = 0xFFE4B7D7L,
    val auraBackgroundArgb: Long = 0xFF17121CL,
    val playbackQualityOverride: String = GlobalVideoQuality.INHERIT,
    val instantQualityOverride: String = GlobalVideoQuality.INHERIT,
    val customQualityOverride: String = GlobalVideoQuality.INHERIT,
    val playlistQualityOverride: String = GlobalVideoQuality.INHERIT,
    val autoSaveQualityOverride: String = GlobalVideoQuality.INHERIT
) {
    val effectivePlaybackQualityHeight: Int get() = GlobalVideoQuality.effectiveHeight(preferredPlaybackQualityHeight,playbackQualityOverride)
    fun withGlobalQuality(label:String):TubeDeckSettings = copy(preferredPlaybackQualityHeight=GlobalVideoQuality.height(label),
        playbackQualityOverride=GlobalVideoQuality.INHERIT,instantQualityOverride=GlobalVideoQuality.INHERIT,
        customQualityOverride=GlobalVideoQuality.INHERIT,playlistQualityOverride=GlobalVideoQuality.INHERIT,autoSaveQualityOverride=GlobalVideoQuality.INHERIT)
}


data class HomeVideo(
    val videoId: String,
    val title: String,
    val url: String,
    val thumbnailUrl: String,
    val channelTitle: String = "YouTube",
    val durationText: String = "",
    val viewCount: Long = -1L,
    val watchedAt: Long = System.currentTimeMillis()
)

data class PlaylistCandidate(
    val title: String,
    val url: String,
    val channel: String = "YouTube",
    val itemCount: Long = 0L,
    val thumbnailUrl: String = "",
    val kind: String = "Playlist",
    val items: List<PlaylistItem> = emptyList()
)

data class PlaylistItem(
    val videoId: String,
    val title: String,
    val channel: String = "YouTube",
    val duration: String = "",
    val thumbnailUrl: String = "",
    val viewCount: Long = -1L,
    var isSelected: Boolean = true
)

data class DownloadChoices(val videoQualities: List<String>, val audioAvailable: Boolean)

