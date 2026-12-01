@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package com.drivedeck.tubedeck.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.media.AudioManager
import android.text.Html
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.URLSpan
import android.text.style.ClickableSpan
import android.text.util.Linkify
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.view.MotionEvent
import android.view.LayoutInflater
import android.view.OrientationEventListener
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import android.content.Intent
import android.os.SystemClock
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector
import com.drivedeck.tubedeck.R
import com.drivedeck.tubedeck.player.PlaybackHardwareButtonBridge
import com.drivedeck.tubedeck.player.PlaybackDiagnostics
import com.drivedeck.tubedeck.player.PlaybackQualityPolicy
import com.drivedeck.tubedeck.player.PlaybackResourcePolicy
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MediaItem.SubtitleConfiguration
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.text.CueGroup
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.MergingMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.exoplayer.upstream.DefaultBandwidthMeter
import androidx.media3.session.MediaSession
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.drivedeck.tubedeck.auth.GoogleAccountProfile
import com.drivedeck.tubedeck.data.model.OfflineMedia
import com.drivedeck.tubedeck.data.model.GlobalVideoQuality
import com.drivedeck.tubedeck.data.model.PlayerMode
import com.drivedeck.tubedeck.data.model.PlaybackContinuationMode
import com.drivedeck.tubedeck.data.model.PlaylistItem
import com.drivedeck.tubedeck.data.model.SponsorSegment
import com.drivedeck.tubedeck.player.LiveDubEngine
import com.drivedeck.tubedeck.player.LiveDubLanguages
import com.drivedeck.tubedeck.player.LiveDubInputMode
import com.drivedeck.tubedeck.player.PlaybackPcmTapProcessor
import com.drivedeck.tubedeck.player.PlaybackEqualizerController
import com.drivedeck.tubedeck.player.XyAutoEqualizerLauncher
import com.drivedeck.tubedeck.player.PlaybackStartupTelemetry
import com.drivedeck.tubedeck.player.PlaybackSurfaceGesture
import com.drivedeck.tubedeck.player.PlaybackSurfaceGesturePolicy
import com.drivedeck.tubedeck.player.CarHeadUnitPolicy
import com.drivedeck.tubedeck.player.LiveDubVoiceProfiles
import com.drivedeck.tubedeck.player.YoutubeWatchNextClient
import com.drivedeck.tubedeck.player.PlaylistQueuePolicy
import com.drivedeck.tubedeck.player.YoutubeStreamResolver
import com.drivedeck.tubedeck.player.YoutubeUrls
import com.drivedeck.tubedeck.ui.components.GoogleAccountButton
import com.drivedeck.tubedeck.ui.components.isTvLikeNavigationDevice
import com.drivedeck.tubedeck.ui.components.CompactQualityDropdown
import com.drivedeck.tubedeck.ui.components.tvInputHighlight
import com.drivedeck.tubedeck.ui.components.TvRemoteNavigationPolicy
import com.drivedeck.tubedeck.ui.components.TvPlayerKeyAction
import com.drivedeck.tubedeck.ui.components.TvRemoteKeyLearningPolicy
import com.drivedeck.tubedeck.ui.components.VideoBookmarksDialog
import com.drivedeck.tubedeck.ui.components.FocusAnimatedThumbs
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.compose.AsyncImagePainter
import com.drivedeck.tubedeck.player.PlaybackErrorAdvisor
import com.drivedeck.tubedeck.player.VideoResumeStore
import com.drivedeck.tubedeck.player.CreatorLinksPolicy
import com.drivedeck.tubedeck.ui.theme.*
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.withTimeoutOrNull

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    media: OfflineMedia,
    playerMode: PlayerMode,
    sponsorSegments: List<SponsorSegment> = emptyList(),
    pipEnabled: Boolean = true,
    autoRotatePlayback: Boolean = true,
    inPictureInPicture: Boolean = false,
    autoLoadEpisodes: Boolean = false,
    autoLoadUpNext: Boolean = false,
    sideBySideEpisodeFeeds: Boolean = true,
    showRelevantShelf: Boolean = true,
    showEpisodesShelf: Boolean = true,
    floatingCardsMode: String = "Manual",
    animatedCardPreviews: Boolean = false,
    hideWatchedRecommendations: Boolean = true,
    lowResourceMode: Boolean = false,
    resumeAfterInterruptions: Boolean = true,
    subtitleTextScale: Float = 1.0f,
    subtitleBottomInsetDp: Int = 0,
    remoteNextKeyCode: Int = 0,
    remotePreviousKeyCode: Int = 0,
    playerControllerScale: Float = 1.20f,
    equalizerTextScale: Float = 1.25f,
    playbackContinuationMode: PlaybackContinuationMode = PlaybackContinuationMode.AUTO_NEXT,
    onPlaybackContinuationModeChanged: (PlaybackContinuationMode) -> Unit = {},
    preferredPlaybackQualityHeight: Int = 0,
    preferredPlaybackSpeed: Float = 1.0f,
    seekIntervalSeconds: Int = 10,
    initialPositionMs: Long = 0L,
    resumeGeneration: Int = 0,
    pauseGeneration: Int = 0,
    miniToggleGeneration: Int = 0,
    onMiniPlayingChanged: (Boolean) -> Unit = {},
    foregroundPlaybackAllowed: Boolean = true,
    onClose: () -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    onEnterPip: () -> Unit,
    onAudioOnly: () -> Unit = {},
    onPlaybackPreferenceChanged: (Float, Int, Int) -> Unit = { _, _, _ -> },
    onDownloadVideo: (() -> Unit)? = null,
    onDownloadPlaylist: (() -> Unit)? = null,
    onPlayRelated: ((OfflineMedia) -> Unit)? = null,
    onPreviousItem: (() -> Unit)? = null,
    onNextItem: (() -> Unit)? = null,
    playedVideoIds: Set<String> = emptySet(),
    onPlaybackEnded: (() -> Unit)? = null,
    onFullPlayback: (() -> Unit)? = null,
    playlistItems: List<PlaylistItem> = emptyList(),
    playlistIndex: Int = -1,
    onPlayPlaylistItem: ((Int) -> Unit)? = null,
    googleAccount: GoogleAccountProfile? = null,
    onGoogleAccountClick: () -> Unit = {},
    onPlaybackPositionChanged: (Long) -> Unit = {},
    onPlaybackRequestedChanged: (Boolean) -> Unit = {},
    onResolvedTitleChanged: (String) -> Unit = {},
    xyAutoCompatibilityMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val carHeadUnit = xyAutoCompatibilityMode

    // Normal playback Back is intentionally owned by the parent Activity so its
    // single/double-Back state machine cannot be bypassed by a nested Compose handler.

    // Portrait override is an independent playback control, not fullscreen.
    // Keep it through activity recreation / next video while PlayerScreen remains.
    var forcePortrait by rememberSaveable { mutableStateOf(false) }
    var manualOrientation by rememberSaveable {
        mutableIntStateOf(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED)
    }
    val originalOrientation = remember(activity) {
        activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    }
    // Restore the app's original orientation ONLY when leaving the player,
    // never during a simple toggle (which would create an orientation race).
    DisposableEffect(activity) {
        onDispose {
            activity?.requestedOrientation = originalOrientation
            activity?.let { setFullscreen(it, false) }
        }
    }
    LaunchedEffect(activity, inPictureInPicture, forcePortrait, manualOrientation,
        autoRotatePlayback, carHeadUnit) {
        activity?.requestedOrientation = when {
            inPictureInPicture -> originalOrientation
            forcePortrait -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            manualOrientation != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED -> manualOrientation
            autoRotatePlayback && !carHeadUnit -> ActivityInfo.SCREEN_ORIENTATION_SENSOR
            else -> originalOrientation
        }
    }
    val onPortraitLockChanged: (Boolean) -> Unit = { enabled ->
        forcePortrait = enabled
        // On unlock, restore the auto-rotation preference instead of trapping
        // the player in an old manually requested orientation.
        manualOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    }
    val onManualRotate: (Boolean) -> Unit = { currentlyPortrait ->
        forcePortrait = false
        manualOrientation = if (currentlyPortrait)
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        else ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }

    var useWebFallback by remember(media.id) { mutableStateOf(false) }
    val youtube = YoutubeUrls.videoId(media.mediaUri) != null

    when {
        youtube && (playerMode == PlayerMode.WEB || useWebFallback) -> WebPlayer(
            media = media,
            onClose = onClose,
            onDownloadVideo = onDownloadVideo,
            onDownloadPlaylist = onDownloadPlaylist,
            googleAccount = googleAccount,
            onGoogleAccountClick = onGoogleAccountClick,
            forcePortrait = forcePortrait,
            onForcePortraitChange = onPortraitLockChanged,
            modifier = modifier.fillMaxSize()
        )

        else -> NativeExoPlayer(
            media = media,
            xyAutoCompatibilityMode = xyAutoCompatibilityMode,
            sponsorSegments = sponsorSegments,
            pipEnabled = pipEnabled,
            inPictureInPicture = inPictureInPicture,
            autoLoadEpisodes = autoLoadEpisodes,
            autoLoadUpNext = autoLoadUpNext,
            sideBySideEpisodeFeeds = sideBySideEpisodeFeeds,
            showRelevantShelf = showRelevantShelf,
            showEpisodesShelf = showEpisodesShelf,
            floatingCardsMode = floatingCardsMode,
            animatedCardPreviews = animatedCardPreviews,
            hideWatchedRecommendations = hideWatchedRecommendations,
            lowResourceMode = lowResourceMode,
            resumeAfterInterruptions = resumeAfterInterruptions,
            subtitleTextScale = subtitleTextScale,
            subtitleBottomInsetDp = subtitleBottomInsetDp,
            remoteNextKeyCode = remoteNextKeyCode,
            remotePreviousKeyCode = remotePreviousKeyCode,
            playerControllerScale = playerControllerScale,
            equalizerTextScale = equalizerTextScale,
            playbackContinuationMode = playbackContinuationMode,
            onPlaybackContinuationModeChanged = onPlaybackContinuationModeChanged,
            preferredPlaybackQualityHeight = preferredPlaybackQualityHeight,
            preferredPlaybackSpeed = preferredPlaybackSpeed,
            seekIntervalSeconds = seekIntervalSeconds,
            initialPositionMs = initialPositionMs,
            resumeGeneration = resumeGeneration,
            pauseGeneration = pauseGeneration,
            miniToggleGeneration = miniToggleGeneration,
            onMiniPlayingChanged = onMiniPlayingChanged,
            foregroundPlaybackAllowed = foregroundPlaybackAllowed,
            onClose = onClose,
            onNavigateBack = onNavigateBack,
            onEnterPip = onEnterPip,
            onAudioOnly = onAudioOnly,
            onPlaybackPreferenceChanged = onPlaybackPreferenceChanged,
            forcePortrait = forcePortrait,
            onForcePortraitChange = onPortraitLockChanged,
            onRotateTo = onManualRotate,
            onWebFallback = { useWebFallback = true },
            onDownloadVideo = onDownloadVideo,
            onDownloadPlaylist = onDownloadPlaylist,
            onPlayRelated = onPlayRelated,
            onPreviousItem = onPreviousItem,
            onNextItem = onNextItem,
            playedVideoIds = playedVideoIds,
            onPlaybackEnded = onPlaybackEnded,
            onFullPlayback = onFullPlayback,
            playlistItems = playlistItems,
            playlistIndex = playlistIndex,
            onPlayPlaylistItem = onPlayPlaylistItem,
            googleAccount = googleAccount,
            onGoogleAccountClick = onGoogleAccountClick,
            onPlaybackPositionChanged = onPlaybackPositionChanged,
            onPlaybackRequestedChanged = onPlaybackRequestedChanged,
            onResolvedTitleChanged = onResolvedTitleChanged,
            modifier = modifier.fillMaxSize()
        )
    }
}

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun WebPlayer(
    media: OfflineMedia,
    onClose: () -> Unit,
    onDownloadVideo: (() -> Unit)? = null,
    onDownloadPlaylist: (() -> Unit)? = null,
    googleAccount: GoogleAccountProfile? = null,
    onGoogleAccountClick: () -> Unit = {},
    forcePortrait: Boolean = false,
    onForcePortraitChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    var customView by remember { mutableStateOf<View?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }
    var isCustomViewShowing by remember { mutableStateOf(false) }
    var downloadActionsVisible by remember { mutableStateOf(true) }
    var webRenderCrashed by remember(media.id) { mutableStateOf(false) }
    var webViewGeneration by remember(media.id) { mutableIntStateOf(0) }
    val qualityRepository = com.drivedeck.tubedeck.data.repository.TubeDeckRepository.get(context)
    val qualitySettings by qualityRepository.settings.collectAsState()
    val requestedWebQuality = GlobalVideoQuality.webLevel(qualitySettings.preferredPlaybackQualityHeight)
    var webQualityView by remember { mutableStateOf<WebView?>(null) }
    LaunchedEffect(webQualityView, requestedWebQuality) {
        val view = webQualityView ?: return@LaunchedEffect
        repeat(3) {
            view.evaluateJavascript("""(function(){var f=document.querySelector('iframe');if(f&&f.contentWindow){f.contentWindow.postMessage(JSON.stringify({event:'command',func:'setPlaybackQuality',args:['$requestedWebQuality']}),'https://www.youtube-nocookie.com');}})();""",null)
            delay(1500)
        }
    }

    LaunchedEffect(downloadActionsVisible, isCustomViewShowing) {
        if (downloadActionsVisible && !isCustomViewShowing) {
            delay(3800)
            downloadActionsVisible = false
        }
    }

    BackHandler(enabled = isCustomViewShowing) { customViewCallback?.onCustomViewHidden() }
    DisposableEffect(Unit) {
        onDispose {
            customView?.let { view -> (activity?.window?.decorView as? FrameLayout)?.removeView(view) }
        }
    }

    Box(modifier = modifier.fillMaxSize().background(Color.Black)
        .then(if (!isCustomViewShowing) Modifier.windowInsetsPadding(WindowInsets.safeDrawing) else Modifier)) {
        key(webViewGeneration) {
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    webQualityView = this
                    layoutParams = ViewGroup.LayoutParams(-1, -1)
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.mediaPlaybackRequiresUserGesture = false
                    settings.useWideViewPort = true
                    settings.loadWithOverviewMode = true
                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.javaScriptCanOpenWindowsAutomatically = false
                    setOnTouchListener { _, event ->
                        if (event.actionMasked == MotionEvent.ACTION_DOWN || event.actionMasked == MotionEvent.ACTION_UP) {
                            downloadActionsVisible = true
                        }
                        false
                    }
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean =
                            request?.url?.scheme != "https"

                        override fun onRenderProcessGone(
                            view: WebView?,
                            detail: android.webkit.RenderProcessGoneDetail?
                        ): Boolean {
                            // Returning true contains a renderer crash inside the player instead of
                            // letting Android terminate the MyTube process. The dead WebView is
                            // replaced only when the user taps Retry.
                            webRenderCrashed = true
                            return true
                        }
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                            val decor = activity?.window?.decorView as? FrameLayout ?: return
                            if (view == null) return
                            customView?.let { decor.removeView(it) }
                            customView = view
                            customViewCallback = callback
                            isCustomViewShowing = true
                            decor.addView(view, FrameLayout.LayoutParams(-1, -1))
                        }

                        override fun onHideCustomView() {
                            val decor = activity?.window?.decorView as? FrameLayout
                            customView?.let { decor?.removeView(it) }
                            customView = null
                            customViewCallback = null
                            isCustomViewShowing = false
                            downloadActionsVisible = true
                        }
                    }
                    val videoId = YoutubeUrls.videoId(media.mediaUri) ?: media.videoId
                    val embedHtml = """
                        <!doctype html><html><head>
                        <meta name="referrer" content="strict-origin-when-cross-origin">
                        <meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
                        <style>html,body{margin:0;padding:0;width:100%;height:100%;background:#000;overflow:hidden}iframe{position:fixed;inset:0;width:100%;height:100%;border:0}</style>
                        </head><body>
                        <iframe type="text/html" src="https://www.youtube-nocookie.com/embed/$videoId?autoplay=1&playsinline=1&enablejsapi=1&rel=0&origin=https%3A%2F%2Fwww.youtube-nocookie.com&widget_referrer=https%3A%2F%2Fwww.youtube-nocookie.com%2F"
                            referrerpolicy="strict-origin-when-cross-origin"
                            allow="autoplay; encrypted-media; picture-in-picture; fullscreen" allowfullscreen></iframe>
                        </body></html>
                    """.trimIndent()
                    loadDataWithBaseURL("https://www.youtube-nocookie.com/", embedHtml, "text/html", "UTF-8", "https://www.youtube-nocookie.com/")
                }
            },
            modifier = Modifier.fillMaxSize(),
            onRelease = { view ->
                if (webQualityView === view) webQualityView = null
                // Embedded video must not keep its audio renderer after a player switch.
                runCatching {
                    view.evaluateJavascript(
                        """(function(){document.querySelectorAll('video,audio').forEach(function(v){v.pause();});return true;})();""", null
                    )
                    view.loadUrl("about:blank")
                    view.onPause()
                    view.stopLoading()
                }
                runCatching { view.destroy() }
            }
        )
        }

        if (webRenderCrashed) {
            Surface(
                color = Color.Black.copy(alpha = .92f),
                modifier = Modifier.align(Alignment.Center).padding(24.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ErrorOutline, null, tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                    Text("Web player stopped", color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        "The Android WebView renderer exited. MyTube stayed open.",
                        color = Color.White.copy(alpha = .8f),
                        fontSize = 12.sp
                    )
                    TextButton(
                        onClick = {
                            webRenderCrashed = false
                            webViewGeneration += 1
                        }
                    ) { Text("Retry web player") }
                }
            }
        }

        if (!isCustomViewShowing) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(16.dp)
                    .background(Color.Black.copy(alpha = .55f), CircleShape)
            ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White) }

            GoogleAccountButton(
                account = googleAccount,
                onClick = onGoogleAccountClick,
                modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(top = 12.dp, end = 12.dp)
                    .background(Color.Black.copy(alpha = .55f), CircleShape)
            )

            AnimatedVisibility(
                visible = downloadActionsVisible,
                enter = if (LocalDeckVisuals.current.motion) slideInVertically(initialOffsetY = { it }) + fadeIn() else EnterTransition.None,
                exit = if (LocalDeckVisuals.current.motion) slideOutVertically(targetOffsetY = { it }) + fadeOut() else ExitTransition.None,
                modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(top = 68.dp, end = 12.dp)
            ) {
                Column(Modifier.widthIn(max = 235.dp).background(TubeDeckSurface, RoundedCornerShape(12.dp)).padding(4.dp)) {
                    CompactQualityDropdown(selected = GlobalVideoQuality.label(qualitySettings.preferredPlaybackQualityHeight), options = GlobalVideoQuality.options,
                        onSelect = qualityRepository::setGlobalVideoQuality, label = "Global quality", display = GlobalVideoQuality::display)
                    Text("Web quality is provider-controlled", color = TubeDeckTextSecondary, fontSize = 10.sp)
                    DownloadActionStrip(onDownloadVideo, onDownloadPlaylist)
                }
            }
            IconToggleButton(
                checked = forcePortrait,
                onCheckedChange = onForcePortraitChange,
                modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding()
                    .padding(end = 10.dp, bottom = 10.dp)
                    .background(Color.Black.copy(alpha = .65f), CircleShape)
            ) {
                Icon(
                    if (forcePortrait) Icons.Default.StayCurrentPortrait
                        else Icons.Default.ScreenRotation,
                    if (forcePortrait) "Force portrait enabled" else "Force portrait disabled",
                    tint = if (forcePortrait) TubeDeckAccentCyan else Color.White
                )
            }
            BlackoutEyeButton(
                onClick = { com.drivedeck.tubedeck.data.repository.TubeDeckRepository.get(context).enableScreenBlackout() },
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 10.dp)
            )
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
fun NativeExoPlayer(
    media: OfflineMedia,
    sponsorSegments: List<SponsorSegment>,
    pipEnabled: Boolean,
    inPictureInPicture: Boolean,
    autoLoadEpisodes: Boolean,
    autoLoadUpNext: Boolean,
    sideBySideEpisodeFeeds: Boolean,
    showRelevantShelf: Boolean,
    showEpisodesShelf: Boolean,
    floatingCardsMode: String,
    animatedCardPreviews: Boolean,
    hideWatchedRecommendations: Boolean,
    lowResourceMode: Boolean,
    resumeAfterInterruptions: Boolean,
    subtitleTextScale: Float,
    subtitleBottomInsetDp: Int,
    remoteNextKeyCode: Int,
    remotePreviousKeyCode: Int,
    playerControllerScale: Float,
    equalizerTextScale: Float,
    playbackContinuationMode: PlaybackContinuationMode,
    onPlaybackContinuationModeChanged: (PlaybackContinuationMode) -> Unit,
    preferredPlaybackQualityHeight: Int,
    preferredPlaybackSpeed: Float,
    seekIntervalSeconds: Int,
    initialPositionMs: Long,
    resumeGeneration: Int,
    pauseGeneration: Int,
    miniToggleGeneration: Int = 0,
    onMiniPlayingChanged: (Boolean) -> Unit = {},
    foregroundPlaybackAllowed: Boolean,
    onClose: () -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    onEnterPip: () -> Unit,
    onAudioOnly: () -> Unit,
    onPlaybackPreferenceChanged: (Float, Int, Int) -> Unit,
    forcePortrait: Boolean,
    onForcePortraitChange: (Boolean) -> Unit,
    onRotateTo: (Boolean) -> Unit,
    onWebFallback: () -> Unit,
    onDownloadVideo: (() -> Unit)? = null,
    onDownloadPlaylist: (() -> Unit)? = null,
    onPlayRelated: ((OfflineMedia) -> Unit)? = null,
    onPreviousItem: (() -> Unit)? = null,
    onNextItem: (() -> Unit)? = null,
    playedVideoIds: Set<String> = emptySet(),
    onPlaybackEnded: (() -> Unit)? = null,
    onFullPlayback: (() -> Unit)? = null,
    playlistItems: List<PlaylistItem> = emptyList(),
    playlistIndex: Int = -1,
    onPlayPlaylistItem: ((Int) -> Unit)? = null,
    googleAccount: GoogleAccountProfile? = null,
    onGoogleAccountClick: () -> Unit = {},
    onPlaybackPositionChanged: (Long) -> Unit = {},
    onPlaybackRequestedChanged: (Boolean) -> Unit = {},
    onResolvedTitleChanged: (String) -> Unit = {},
    xyAutoCompatibilityMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val carHeadUnit = xyAutoCompatibilityMode
    val constrainedDevice = remember(context) { com.drivedeck.tubedeck.player.DevicePerformancePolicy.detect(context) }
    val resourceLimits = remember(context, carHeadUnit, lowResourceMode, constrainedDevice) {
        if (lowResourceMode || constrainedDevice) PlaybackResourcePolicy.choose(true, 160, 2, true)
        else PlaybackResourcePolicy.detect(context.applicationContext, carHeadUnit)
    }
    val latestForegroundPlaybackAllowed by rememberUpdatedState(foregroundPlaybackAllowed)
    val configuration = LocalConfiguration.current
    val isPortrait = configuration.orientation == Configuration.ORIENTATION_PORTRAIT
    val playerTheme = LocalDeckThemeProfile.current
    val watchPresentation = WatchPresentations.forTheme(playerTheme.name)
    // Player chrome reacts to theme selection as well as the user's own
    // accessibility/size preference; never compromise transport actions.
    // Each featured theme gets a different control rhythm and silhouette.
    val identity=StandardIdentities.of(playerTheme.name)
    val playerIdentity=ThemePlayerIdentities.of(playerTheme.name)
    val dockTransport=playerIdentity.placement == TransportPlacement.DOCK && playerTheme.name != "YouTube Desktop"
    val chromeScale=identity.scale
    val controllerScale=(playerControllerScale*chromeScale).coerceIn(.80f,1.75f)
    val controllerHeight=(38f*controllerScale).coerceIn(44f,62f).dp
    val controllerIconSize=(21f*controllerScale).coerceIn(22f,33f).dp
    val controllerFontSize=(12f*controllerScale).coerceIn(13f,19f).sp
    val controllerGap=(identity.gap*controllerScale).dp
    val transportShape=when(identity.nav) {
        StandardNav.MOBILE,StandardNav.MARQUEE -> CircleShape
        StandardNav.GLASS,StandardNav.SHOWCASE -> RoundedCornerShape(32.dp)
        else -> RoundedCornerShape(identity.radius.dp)
    }
    val controlScrim=identity.scrim
    val transportColor=when(identity.nav) {
        StandardNav.MOBILE,StandardNav.DESKTOP,StandardNav.MONO -> Color.White
        else -> TubeDeckAccentCyan
    }
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val trackSelector = remember(media.id, carHeadUnit, resourceLimits) {
        DefaultTrackSelector(context).apply {
            if (carHeadUnit) {
                setParameters(buildUponParameters()
                    .setPreferredVideoMimeTypes(MimeTypes.VIDEO_H264)
                    .setPreferredAudioMimeTypes(MimeTypes.AUDIO_AAC)
                    .setMaxVideoSize(resourceLimits.maxAutoVideoWidth, resourceLimits.maxAutoVideoHeight))
            } else if (resourceLimits.constrained) {
                // Limit AUTO adaptive representations on low-end hardware, not manual user choices.
                setParameters(buildUponParameters()
                    .setMaxVideoSize(resourceLimits.maxAutoVideoWidth, resourceLimits.maxAutoVideoHeight))
            }
        }
    }
    val bandwidthMeter = remember(media.id) { DefaultBandwidthMeter.Builder(context).build() }
    val dataSourceFactory = remember(media.id) {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 Chrome/140.0 Mobile Safari/537.36")
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(30_000)
            .setAllowCrossProtocolRedirects(true)
        DefaultDataSource.Factory(context, httpFactory).setTransferListener(bandwidthMeter)
    }

    var resolved by remember(media.id) { mutableStateOf<YoutubeStreamResolver.ResolvedMedia?>(null) }
    var resolveError by remember(media.id) { mutableStateOf<String?>(null) }
    var appliedQualityPreference by remember(media.id) { mutableIntStateOf(preferredPlaybackQualityHeight) }
    var selectedHeight by remember(media.id) { mutableIntStateOf(preferredPlaybackQualityHeight.coerceAtLeast(0)) }
    var autoQuality by remember(media.id) { mutableStateOf(preferredPlaybackQualityHeight <= 0) }
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(1L) }
    var controlsVisible by remember { mutableStateOf(true) }
    val tvNavigation = remember(context) { isTvLikeNavigationDevice(context) }
    val tvSurfaceFocus = remember { FocusRequester() }
    val tvPlayPauseFocus = remember { FocusRequester() }
    val tvTopBackFocus = remember { FocusRequester() }
    val tvCardsFocus = remember { FocusRequester() }
    var tvSurfaceFocused by remember { mutableStateOf(false) }
    var tvControlsFocused by remember { mutableStateOf(false) }
    var tvPendingControlFocus by remember { mutableStateOf(false) }
    var tvPendingTopFocus by remember { mutableStateOf(false) }
    var tvRestoreSurfaceFocus by remember { mutableStateOf(false) }
    var isFullscreen by rememberSaveable(media.id) { mutableStateOf(false) }
    var resizeMode by rememberSaveable(media.id) { mutableIntStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT) }
    var playbackSpeed by remember(media.id) { mutableFloatStateOf(preferredPlaybackSpeed.coerceIn(0.25f, 5.0f)) }
    // Right-side long press is transient and must not modify the saved playback-speed setting.
    var holdFastForwardActive by remember(media.id) { mutableStateOf(false) }
    var holdFastForwardOriginalSpeed by remember(media.id) { mutableFloatStateOf(1f) }
    var holdFastForwardSpeed by remember(media.id) { mutableFloatStateOf(2f) }
    // Standard player behavior: captions start off and are enabled explicitly from CC.
    // This also prevents every side-loaded subtitle source from becoming active at first frame.
    var captionsEnabled by remember { mutableStateOf(false) }
    var captionLanguageTag by rememberSaveable(media.id) { mutableStateOf("auto") }
    var qualityLabel by remember { mutableStateOf("Auto") }
    var hasCaptions by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showQuickActions by remember { mutableStateOf(false) }
    var showQualityMenu by remember { mutableStateOf(false) }
    var showCaptionMenu by remember { mutableStateOf(false) }
    var captionTrackFetchInProgress by remember(media.id) { mutableStateOf(false) }
    var pendingCaptionLanguage by remember(media.id) { mutableStateOf<String?>(null) }
    var showPlaybackModeCards by remember { mutableStateOf(false) }
    var showBookmarks by remember(media.id) { mutableStateOf(false) }
    var novaTools by rememberSaveable(media.id) { mutableStateOf<String?>(null) }
    var cardsDismissedThisVideo by remember(media.id) { mutableStateOf(false) }
    var fallbackRecommendations by remember(media.id) {
        mutableStateOf<List<YoutubeStreamResolver.RelatedVideo>>(emptyList())
    }
    var fallbackRecommendationsLoading by remember(media.id) { mutableStateOf(false) }
    var fallbackRecommendationsAttempted by remember(media.id) { mutableStateOf(false) }
    var recommendationRetry by remember(media.id) { mutableIntStateOf(0) }
    var fallbackRecommendationsError by remember(media.id) { mutableStateOf(false) }
    var manualRecoveryAttempts by remember(media.id) { mutableIntStateOf(0) }
    var continuationModeHint by remember { mutableStateOf<String?>(null) }
    var continuationEpisodeShelf by remember(media.id) { mutableStateOf<YoutubeStreamResolver.DiscoveredPlaylist?>(null) }
    var continuationEpisodesLoading by remember(media.id) { mutableStateOf(false) }
    var continuationEpisodesLoaded by remember(media.id) { mutableStateOf(false) }
    var episodeRetry by remember(media.id) { mutableIntStateOf(0) }
    var scrubFraction by remember(media.id) { mutableStateOf<Float?>(null) }
    var gestureEnabled by remember { mutableStateOf(true) }
    var autoHideControls by remember { mutableStateOf(true) }
    var gestureOverlayVisible by remember { mutableStateOf(false) }
    var gestureIcon by remember { mutableStateOf(Icons.AutoMirrored.Filled.VolumeUp) }
    var gestureValue by remember { mutableFloatStateOf(0f) }
    var showComments by rememberSaveable(media.id) { mutableStateOf(false) }
    var liveDubEnabled by rememberSaveable(media.id) { mutableStateOf(false) }
    var dubSourceCode by rememberSaveable(media.id) { mutableStateOf("auto") }
    var dubMethod by rememberSaveable(media.id) { mutableStateOf("auto") }
    var dubTargetCode by rememberSaveable(media.id) { mutableStateOf("ur") }
    var dubVoiceProfile by rememberSaveable(media.id) { mutableStateOf("natural") }
    var dubOriginalVolume by rememberSaveable(media.id) { mutableFloatStateOf(0.18f) }
    var dubStatus by remember(media.id) { mutableStateOf("Live Dub off") }
    // The device's original XY AUTO DSP is the only EQ. No app-side audio effects.
    var showXyEqSetup by rememberSaveable { mutableStateOf(false) }
    var showAllEqApps by rememberSaveable { mutableStateOf(false) }
    var setupForCarSettings by rememberSaveable { mutableStateOf(false) }
    fun chooseManualXyEq() {
        setupForCarSettings = false
        showAllEqApps = false
        showXyEqSetup = true
    }
    fun openXyAutoEq() {
        if (!XyAutoEqualizerLauncher.launch(context)) {
            setupForCarSettings = false
            showXyEqSetup = true
        }
    }
    fun openXyCarSettings() {
        if (!XyAutoEqualizerLauncher.launchCarSettings(context)) {
            setupForCarSettings = true
            showAllEqApps = true
            showXyEqSetup = true
            Toast.makeText(context, "Select the original Car Settings app below",
                Toast.LENGTH_LONG).show()
        }
    }
    var currentCueText by remember(media.id) { mutableStateOf("") }
    var currentCuePresentationUs by remember(media.id) { mutableLongStateOf(-1L) }
    var playbackRecoveryAttempts by remember(media.id) { mutableIntStateOf(0) }
    var playbackRecoveryActive by remember(media.id) { mutableStateOf(false) }
    var firstFrameRendered by remember(media.id) { mutableStateOf(false) }
    var endActionDispatched by remember(media.id) { mutableStateOf(false) }
    var isPreparing by remember(media.id) { mutableStateOf(true) }
    var isBuffering by remember(media.id) { mutableStateOf(false) }
    var lastAutoSwitchMs by remember(media.id) { mutableLongStateOf(0L) }
    var autoStableSamples by remember(media.id) { mutableIntStateOf(0) }
    var autoUpgradeCount by remember(media.id) { mutableIntStateOf(0) }
    var lifecycleResumePending by remember(media.id) { mutableStateOf(false) }
    val playbackScope = rememberCoroutineScope()
    val latestOnPlaybackEnded by rememberUpdatedState(onPlaybackEnded)
    val latestOnFullPlayback by rememberUpdatedState(onFullPlayback)
    val uninterruptedPlayback = remember(media.id) { com.drivedeck.tubedeck.player.UninterruptedPlaybackTracker() }
    val liveDubEngine = remember(media.id) { LiveDubEngine(context.applicationContext) }
    val tvSafePlayback = isTvLikePlaybackDevice(context) || resourceLimits.constrained
    val pcmTap = remember(media.id) {
        PlaybackPcmTapProcessor(
            shouldCapture = liveDubEngine::isAudioCaptureEnabled,
            consumer = liveDubEngine::onPlaybackPcm
        )
    }

    val exoPlayer = remember(media.id, carHeadUnit, resourceLimits) {
        val renderersFactory: DefaultRenderersFactory = if (carHeadUnit) {
            // Older vendor audio drivers can fail when custom PCM processors are attached.
            // Prefer the stock Media3 sink over the Live Dub PCM tap on these head units.
            DefaultRenderersFactory(context)
                .setEnableDecoderFallback(true)
                .forceDisableMediaCodecAsynchronousQueueing()
                .setMediaCodecSelector(MediaCodecSelector.PREFER_SOFTWARE)
        } else {
            object : DefaultRenderersFactory(context) {
                override fun buildAudioSink(
                    context: Context,
                    enableFloatOutput: Boolean,
                    enableAudioTrackPlaybackParams: Boolean
                ): AudioSink {
                    return DefaultAudioSink.Builder(context)
                        .setEnableFloatOutput(false)
                        .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
                        .setAudioProcessors(arrayOf(pcmTap))
                        .build()
                }
            }.setEnableDecoderFallback(true)
        }
        // Heap-aware buffering: small devices cannot afford a 90-second decode/input queue.
        // Faster devices keep the original buffer so streaming remains resilient.
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                resourceLimits.minBufferMs,
                resourceLimits.maxBufferMs,
                500,
                1_250
            )
            .setTargetBufferBytes(if (resourceLimits.constrained) resourceLimits.targetBufferBytes else C.LENGTH_UNSET)
            .setPrioritizeTimeOverSizeThresholds(!resourceLimits.constrained)
            .build()
        ExoPlayer.Builder(context, renderersFactory)
            // Let Android stop/duck competing audio sessions immediately on player takeover.
            .setAudioAttributes(androidx.media3.common.AudioAttributes.DEFAULT, true)
            .setTrackSelector(trackSelector)
            .setBandwidthMeter(bandwidthMeter)
            .setLoadControl(loadControl)
            .build()
    }
    LaunchedEffect(exoPlayer, preferredPlaybackSpeed) {
        playbackSpeed = preferredPlaybackSpeed.coerceIn(0.25f, 5.0f)
        if (!holdFastForwardActive) exoPlayer.setPlaybackSpeed(playbackSpeed)
    }

    LaunchedEffect(exoPlayer, playbackContinuationMode) {
        exoPlayer.repeatMode = if (playbackContinuationMode == PlaybackContinuationMode.LOOP_CURRENT) {
            Player.REPEAT_MODE_ONE
        } else {
            Player.REPEAT_MODE_OFF
        }
    }

    LaunchedEffect(showPlaybackModeCards, continuationEpisodesLoading, tvNavigation) {
        // Keep TV cards open while a remote user navigates them.
        if (showPlaybackModeCards && !continuationEpisodesLoading && !tvNavigation) {
            delay(15_000L)
            showPlaybackModeCards = false
            cardsDismissedThisVideo = true
        }
    }
    LaunchedEffect(showPlaybackModeCards, tvNavigation) {
        if (tvNavigation && showPlaybackModeCards) {
            delay(100)
            runCatching { tvCardsFocus.requestFocus() }
        }
    }
    LaunchedEffect(currentPosition, duration, firstFrameRendered, floatingCardsMode) {
        if (floatingCardsMode == "Last 15 seconds" && firstFrameRendered &&
            duration > 30_000L && currentPosition >= duration - 15_000L &&
            !cardsDismissedThisVideo && !showPlaybackModeCards && !inPictureInPicture
        ) showPlaybackModeCards = true
    }

    LaunchedEffect(continuationModeHint) {
        if (continuationModeHint != null) {
            delay(1_500L)
            continuationModeHint = null
        }
    }

    LaunchedEffect(
        showPlaybackModeCards,
        showEpisodesShelf,
        autoLoadEpisodes,
        playbackContinuationMode,
        firstFrameRendered,
        media.mediaUri,
        resolved?.title,
        resolved != null,
        episodeRetry
    ) {
        if (YoutubeUrls.videoId(media.mediaUri) == null || (!firstFrameRendered && resolved == null)) return@LaunchedEffect
        if ((!showPlaybackModeCards || !showEpisodesShelf) &&
            playbackContinuationMode != PlaybackContinuationMode.EPISODES &&
            !autoLoadEpisodes
        ) {
            return@LaunchedEffect
        }
        if (continuationEpisodesLoaded || continuationEpisodesLoading) return@LaunchedEffect

        val titleHint = resolved?.title?.takeIf { it.isNotBlank() }
            ?: media.title.takeIf { it.isNotBlank() }
            ?: return@LaunchedEffect
        if (titleHint.equals("Now Playing", ignoreCase = true)) return@LaunchedEffect

        continuationEpisodesLoading = true
        try {
            continuationEpisodeShelf = YoutubeStreamResolver.discoverEpisodeShelf(
                url = media.mediaUri,
                titleHint = titleHint
            )
            continuationEpisodesLoaded = continuationEpisodeShelf?.episodes?.isNotEmpty() == true
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (_: Throwable) {
            continuationEpisodeShelf = null
        } finally {
            continuationEpisodesLoading = false
        }
    }

    LaunchedEffect(isPlaying) { onMiniPlayingChanged(isPlaying) }
    LaunchedEffect(miniToggleGeneration) {
        if (miniToggleGeneration > 0) {
            if (exoPlayer.playWhenReady) exoPlayer.pause() else exoPlayer.play()
        }
    }
    LaunchedEffect(pauseGeneration) {
        if (pauseGeneration > 0) {
            exoPlayer.pause()
            controlsVisible = true
        }
    }

    // The source player contains only one resolved CDN stream, not a Media3 playlist.
    // Consequently Media3's default seekToNext() silently does nothing for remote
    // Next/Previous buttons. Send both remote and pointer actions through one queue
    // selection path rather than seeking within that single source.
    val sourceVideoId = YoutubeUrls.videoId(media.mediaUri).orEmpty()
    val creatorDescriptionLinks = remember(resolved?.description) {
        CreatorLinksPolicy.extract(resolved?.description.orEmpty())
    }
    val readyRelated = resolved?.relatedVideos.orEmpty()
    val readyUnplayed = readyRelated.filter { it.videoId != sourceVideoId &&
        (!hideWatchedRecommendations || it.videoId !in playedVideoIds) }
    val isDesktopWatch = playerTheme.name == "YouTube Desktop"
    var desktopExtraControls by rememberSaveable { mutableStateOf(false) }
    var desktopRelated by remember(media.id) { mutableStateOf<List<YoutubeStreamResolver.RelatedVideo>>(emptyList()) }
    var desktopPageCursor by remember(media.id) { mutableStateOf<String?>(null) }
    val desktopSeenCursors = remember(media.id) { mutableSetOf<String>() }
    var desktopPageExhausted by remember(media.id) { mutableStateOf(false) }
    var desktopPageLoading by remember(media.id) { mutableStateOf(false) }
    var desktopPageError by remember(media.id) { mutableStateOf(false) }
    var desktopPageRequest by remember(media.id) { mutableIntStateOf(0) }
    var desktopPageVersion by remember(media.id) { mutableIntStateOf(0) }
    fun requestDesktopRelatedPage() {
        if (isDesktopWatch && autoLoadUpNext && sourceVideoId.isNotBlank() && !desktopPageLoading && !desktopPageExhausted) {
            desktopPageError = false
            desktopPageLoading = true
            desktopPageRequest++
        }
    }
    LaunchedEffect(media.id, desktopPageRequest) {
        if (desktopPageRequest == 0 || !isDesktopWatch) return@LaunchedEffect
        try {
            val page = com.drivedeck.tubedeck.player.YoutubeWatchNextClient.relatedPage(media.mediaUri, sourceVideoId, desktopPageCursor)
            val additions = page.items.map { item -> YoutubeStreamResolver.RelatedVideo(item.videoId, item.title,
                "https://www.youtube.com/watch?v=${item.videoId}", item.thumbnailUrl, item.uploader, item.durationSeconds, item.viewCount) }
            desktopRelated = (desktopRelated + additions).distinctBy { it.videoId }
            desktopPageCursor?.let { desktopSeenCursors.add(it) }
            desktopPageExhausted = page.nextCursor == null || page.nextCursor in desktopSeenCursors
            desktopPageCursor = page.nextCursor
            desktopPageVersion++
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (_: Exception) {
            desktopPageError = true
        } finally { desktopPageLoading = false }
    }
    val availableRelated = remember(readyUnplayed, fallbackRecommendations, desktopRelated) {
        (readyUnplayed + fallbackRecommendations + desktopRelated).distinctBy { it.videoId }
    }
    val shelfRelated = remember(availableRelated, sourceVideoId, hideWatchedRecommendations, playedVideoIds, lowResourceMode) {
        availableRelated.asSequence().filter { it.videoId != sourceVideoId &&
            (!hideWatchedRecommendations || it.videoId !in playedVideoIds)
        }.take(if (lowResourceMode) 6 else 12).toList()
    }

    // Start companion recovery after the first video frame; opening cards is optional.
    // The attempt flag is deliberately NOT an effect key (it used to cancel its own request).
    val companionPlaybackReady = firstFrameRendered || resolved != null
    val wantsRecommendationFallback = companionPlaybackReady && autoLoadUpNext ||
        (showPlaybackModeCards && floatingCardsMode != "Off")
    LaunchedEffect(wantsRecommendationFallback, media.id, readyUnplayed.isNotEmpty(), recommendationRetry) {
        if (!wantsRecommendationFallback || sourceVideoId.isBlank() || (readyUnplayed.isNotEmpty() && recommendationRetry == 0) ||
            fallbackRecommendationsAttempted
        ) return@LaunchedEffect
        fallbackRecommendationsAttempted = true
        fallbackRecommendationsLoading = true
        fallbackRecommendationsError = false
        try {
            val items = withTimeoutOrNull(9_000L) {
                YoutubeWatchNextClient.resolve(media.mediaUri, sourceVideoId).relatedVideos
            }.orEmpty()
            val newRecommendations = items.asSequence()
                .filter { it.videoId.matches(Regex("[A-Za-z0-9_-]{11}")) }
                .distinctBy { it.videoId }
                .take(if (lowResourceMode) 12 else 60)
                .map { item ->
                    YoutubeStreamResolver.RelatedVideo(
                        videoId = item.videoId,
                        title = item.title,
                        url = "https://www.youtube.com/watch?v=${item.videoId}",
                        thumbnailUrl = item.thumbnailUrl,
                        channelTitle = item.uploader,
                        durationSeconds = item.durationSeconds,
                        viewCount = item.viewCount
                    )
                }.toList()
            fallbackRecommendations = (fallbackRecommendations + newRecommendations).distinctBy { it.videoId }.take(if (lowResourceMode) 12 else 90)
            fallbackRecommendationsError = fallbackRecommendations.isEmpty()
        } catch (cancel: CancellationException) {
            fallbackRecommendationsAttempted = false
            throw cancel
        } catch (_: Exception) {
            fallbackRecommendationsError = true
        } finally {
            fallbackRecommendationsLoading = false
        }
    }
    val episodeList = continuationEpisodeShelf?.episodes.orEmpty().distinctBy { it.videoId }
    val episodeIndex = episodeList.indexOfFirst { it.videoId == sourceVideoId }
    val nextEpisode = if (episodeIndex in 0 until episodeList.lastIndex) {
        episodeList.drop(episodeIndex + 1).firstOrNull {
            PlaylistQueuePolicy.nextUnplayed(listOf(it.videoId), sourceVideoId, playedVideoIds) != null
        }
    } else null
    val relatedNextId = PlaylistQueuePolicy.nextUnplayed(
        availableRelated.map { it.videoId }, sourceVideoId, playedVideoIds
    )
    val relatedNext = availableRelated.firstOrNull { it.videoId == relatedNextId }
    var nextLookupInProgress by remember(media.id) { mutableStateOf(false) }
    val sharedNextAction: (() -> Unit)? = when {
        onNextItem != null -> onNextItem
        playbackContinuationMode == PlaybackContinuationMode.EPISODES &&
            nextEpisode != null && onPlayRelated != null -> {
            {
                onPlayRelated(
                    OfflineMedia(
                        id = "episode-next-${nextEpisode.videoId}-${System.nanoTime()}",
                        title = nextEpisode.title,
                        videoId = nextEpisode.videoId,
                        thumbnailUrl = nextEpisode.thumbnailUrl,
                        mediaUri = "https://www.youtube.com/watch?v=${nextEpisode.videoId}"
                    )
                )
            }
        }
        relatedNext != null && onPlayRelated != null -> {
            {
                onPlayRelated(
                    OfflineMedia(
                        id = "remote-next-${relatedNext.videoId}-${System.nanoTime()}",
                        title = relatedNext.title,
                        videoId = relatedNext.videoId,
                        thumbnailUrl = relatedNext.thumbnailUrl,
                        mediaUri = relatedNext.url
                    )
                )
            }
        }
        // A single direct ExoPlayer item has no media-session next entry. The
        // native resolver may also finish after the Next button is pressed.
        // Provide a bounded on-demand fallback instead of a disabled button.
        onPlayRelated != null && sourceVideoId.isNotBlank() -> {
            {
                if (!nextLookupInProgress) {
                    val title = resolved?.title?.takeIf { it.isNotBlank() && it != "Now Playing" }
                        ?: media.title.takeIf { it.isNotBlank() && it != "Now Playing" }
                    if (title == null) {
                        Toast.makeText(context, "Next video is still loading", Toast.LENGTH_SHORT).show()
                    } else {
                        nextLookupInProgress = true
                        playbackScope.launch {
                            try {
                                // First use the current video's actual Watch-Next
                                // recommendations. Only fall back to title search when the
                                // watch endpoint returns nothing or is unavailable.
                                val directNext = runCatching {
                                    withTimeoutOrNull(8_000L) {
                                        YoutubeWatchNextClient.resolve(media.mediaUri, sourceVideoId)
                                            .relatedVideos.firstOrNull {
                                                PlaylistQueuePolicy.nextUnplayed(
                                                    listOf(it.videoId), sourceVideoId, playedVideoIds
                                                ) != null
                                            }
                                    }
                                }.getOrNull()
                                val nextMedia = if (directNext != null) {
                                    OfflineMedia(
                                        id = "watch-next-${directNext.videoId}-${System.nanoTime()}",
                                        title = directNext.title,
                                        videoId = directNext.videoId,
                                        thumbnailUrl = directNext.thumbnailUrl,
                                        mediaUri = "https://www.youtube.com/watch?v=${directNext.videoId}"
                                    )
                                } else {
                                    val candidates = withTimeoutOrNull(8_000L) {
                                        YoutubeStreamResolver.searchVideos(title, 16)
                                    }.orEmpty()
                                    candidates.firstOrNull {
                                        PlaylistQueuePolicy.nextUnplayed(
                                            listOf(it.videoId), sourceVideoId, playedVideoIds
                                        ) != null
                                    }?.let { next ->
                                        OfflineMedia(
                                            id = "search-next-${next.videoId}-${System.nanoTime()}",
                                            title = next.title,
                                            videoId = next.videoId,
                                            thumbnailUrl = next.thumbnailUrl,
                                            mediaUri = next.url
                                        )
                                    }
                                }
                                if (nextMedia == null) {
                                    Toast.makeText(context, "No next video available", Toast.LENGTH_SHORT).show()
                                } else {
                                    onPlayRelated(nextMedia)
                                }
                            } catch (cancel: CancellationException) {
                                throw cancel
                            } catch (_: Exception) {
                                Toast.makeText(context, "Unable to find next video", Toast.LENGTH_SHORT).show()
                            } finally {
                                nextLookupInProgress = false
                            }
                        }
                    }
                }
            }
        }
        else -> null
    }
    val currentNextAction by rememberUpdatedState(sharedNextAction)
    val latestSharedNextAction by rememberUpdatedState(sharedNextAction)
    val currentPreviousAction by rememberUpdatedState(onPreviousItem)
    var lastNextKeyTime by remember(media.id) { mutableLongStateOf(0L) }
    var lastPreviousKeyTime by remember(media.id) { mutableLongStateOf(0L) }

    fun dispatchNextKey(): Boolean {
        val action = currentNextAction ?: return false
        val now = SystemClock.elapsedRealtime()
        if (now - lastNextKeyTime >= 350L) {
            lastNextKeyTime = now
            action()
        }
        return true
    }

    fun dispatchPreviousKey(): Boolean {
        val action = currentPreviousAction ?: return false
        val now = SystemClock.elapsedRealtime()
        if (now - lastPreviousKeyTime >= 450L) {
            lastPreviousKeyTime = now
            action()
        }
        return true
    }

    val currentDispatchNext by rememberUpdatedState(::dispatchNextKey)
    val currentDispatchPrevious by rememberUpdatedState(::dispatchPreviousKey)
    val mediaSession = remember(exoPlayer) {
        MediaSession.Builder(context, exoPlayer)
            .setId("drivedeck-${media.id}-${System.identityHashCode(exoPlayer)}")
            .setCallback(object : MediaSession.Callback {
                override fun onMediaButtonEvent(
                    session: MediaSession,
                    controllerInfo: MediaSession.ControllerInfo,
                    intent: Intent
                ): Boolean {
                    @Suppress("DEPRECATION")
                    val event: AndroidKeyEvent? = if (android.os.Build.VERSION.SDK_INT >= 33) {
                        intent.getParcelableExtra(Intent.EXTRA_KEY_EVENT, AndroidKeyEvent::class.java)
                    } else {
                        intent.getParcelableExtra(Intent.EXTRA_KEY_EVENT)
                    }
                    if (event?.action != AndroidKeyEvent.ACTION_DOWN || event.repeatCount != 0) {
                        return false
                    }
                    return when (event.keyCode) {
                        AndroidKeyEvent.KEYCODE_MEDIA_NEXT -> currentDispatchNext()
                        AndroidKeyEvent.KEYCODE_MEDIA_PREVIOUS -> currentDispatchPrevious()
                        else -> false // Media3 retains play/pause, headset and seek handling.
                    }
                }
            })
            .build()
    }
    val resumeStore = remember(context) { VideoResumeStore(context) }
    val privateSession by remember(context) {
        com.drivedeck.tubedeck.data.repository.TubeDeckRepository.get(context).privateSession
    }.collectAsState()
    val resumeEnabled = resumeAfterInterruptions && !privateSession
    val savedResume = remember(media.mediaUri, resumeEnabled, initialPositionMs) {
        if (resumeEnabled && initialPositionMs < 1_000L) {
            resumeStore.find(media.mediaUri)
        } else null
    }
    var showResumePrompt by remember(media.id) { mutableStateOf(savedResume != null) }

    LaunchedEffect(isPlaying, resumeEnabled, showResumePrompt, media.mediaUri) {
        if (resumeEnabled && !showResumePrompt && isPlaying) {
            while (isActive) {
                delay(12_000L)
                if (exoPlayer.isPlaying) {
                    resumeStore.record(media.mediaUri, exoPlayer.currentPosition.coerceAtLeast(0L))
                }
            }
        }
    }
    LaunchedEffect(showResumePrompt, isPlaying) {
        if (showResumePrompt && isPlaying) exoPlayer.pause()
    }
    DisposableEffect(exoPlayer, resumeEnabled) {
        onDispose {
            if (resumeEnabled) {
                runCatching {
                    val pos = if (exoPlayer.playbackState == Player.STATE_ENDED) 0L
                        else exoPlayer.currentPosition.coerceAtLeast(0L)
                    resumeStore.record(media.mediaUri, pos)
                }
            }
        }
    }
    LaunchedEffect(privateSession) {
        if (privateSession) showResumePrompt = false
    }
    val youtubeVideo = YoutubeUrls.videoId(media.mediaUri) != null
    val compactPortrait = isPortrait && !isFullscreen && !inPictureInPicture && !isPipMode(activity)
    val watchPrefs = remember(context) { context.getSharedPreferences("mytube_watch_layout", Context.MODE_PRIVATE) }
    val layoutKey = playerTheme.name
    var nativeTheater by rememberSaveable(layoutKey) { mutableStateOf(watchPrefs.getBoolean("theater_$layoutKey", playerIdentity.theater)) }
    var playerFraction by rememberSaveable(layoutKey) { mutableFloatStateOf(watchPrefs.getFloat("split_$layoutKey", 1f - watchPresentation.sideFraction).coerceIn(.50f, .80f)) }
    val stackKey = "stack_${layoutKey}_${if (isPortrait) "portrait" else "landscape"}"
    var stackedFraction by rememberSaveable(stackKey) { mutableFloatStateOf(watchPrefs.getFloat(stackKey,
        if (isPortrait) (configuration.screenWidthDp / watchPresentation.portraitPlayerRatio / configuration.screenHeightDp.coerceAtLeast(1)).coerceIn(.25f, .60f) else .58f).coerceIn(.25f, .70f)) }
    val companionStateHolder = rememberSaveableStateHolder()
    val studioSidebar = LocalDeckVisuals.current.sidebar
    var playlistOnLeft by rememberSaveable(layoutKey) { mutableStateOf(DeckVisualPolicy.sidebarLeft(studioSidebar, watchPrefs.getBoolean("left_$layoutKey", playerIdentity.leftQueue))) }
    LaunchedEffect(studioSidebar, layoutKey) { playlistOnLeft = DeckVisualPolicy.sidebarLeft(studioSidebar, playlistOnLeft) }
    var compactQueue by rememberSaveable(layoutKey) { mutableStateOf(watchPrefs.getBoolean("compact_$layoutKey", playerIdentity.compactQueue)) }
    fun saveWatchLayout() {
        watchPrefs.edit().putBoolean("theater_$layoutKey", nativeTheater)
            .putFloat("split_$layoutKey", playerFraction).putFloat(stackKey, stackedFraction)
            .putBoolean("left_$layoutKey", playlistOnLeft).putBoolean("compact_$layoutKey", compactQueue).apply()
    }
    val canUseNativeTheater = !isPortrait && !inPictureInPicture && !isPipMode(activity) &&
        (youtubeVideo || playlistItems.isNotEmpty()) && (autoLoadUpNext || autoLoadEpisodes || playlistItems.isNotEmpty())
    val wideCompanion = canUseNativeTheater && !nativeTheater && WatchPresentations.sideEnabled(configuration.screenWidthDp,
        configuration.screenHeightDp, isFullscreen, inPictureInPicture || isPipMode(activity))
    val landscapeCompanion = canUseNativeTheater && !isFullscreen
    val hasCompanion = compactPortrait || landscapeCompanion
    val centerControlDiameter = if(playerTheme.name!="NOVA") ((if(compactPortrait)52f else 60f)*identity.scale).coerceIn(44f,80f).dp else when (playerTheme.playerChrome) {
        DeckPlayerChrome.LIVING_ROOM -> if (compactPortrait) 56.dp else 74.dp
        DeckPlayerChrome.DESKTOP -> if (compactPortrait) 46.dp else 51.dp
        DeckPlayerChrome.CINEMA -> if (compactPortrait) 55.dp else 66.dp
        DeckPlayerChrome.CLASSIC -> if (compactPortrait) 52.dp else 60.dp
    }
    // The spinner and central Play/Pause row must share the exact same offset.
    // More importantly, BOTH are positioned inside safeDrawing insets. The old
    // spinner was centered on the raw screen while Play was centered inside
    // the system-bar-safe area, causing an obvious landscape/TV-box drift.
    val centerPlayYOffset = if (compactPortrait) 12.dp else 10.dp

    fun loadResolvedStream(
        sourceMedia: YoutubeStreamResolver.ResolvedMedia,
        requestedHeight: Int,
        autoSelected: Boolean,
        preservePosition: Boolean
    ) {
        val liveManifest = sourceMedia.liveManifestUrl
            ?.takeIf { sourceMedia.isLive && it.startsWith("https://") }
        if (liveManifest != null) {
            PlaybackStartupTelemetry.markPrepare(media.mediaUri)
            isPreparing = true
            firstFrameRendered = false
            exoPlayer.setMediaItem(
                MediaItem.Builder()
                    .setUri(Uri.parse(liveManifest))
                    .setMimeType(MimeTypes.APPLICATION_M3U8)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(sourceMedia.title)
                            .build()
                    )
                    .build()
            )
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
            selectedHeight = 0
            autoQuality = true
            qualityLabel = "LIVE"
            return
        }

        val effectiveHeight = if (autoSelected) {
            requestedHeight.coerceAtMost(resourceLimits.maxAutoVideoHeight)
        } else requestedHeight
        val option = selectResolvedOption(sourceMedia, effectiveHeight, carHeadUnit) ?: return
        val position = if (preservePosition) {
            exoPlayer.currentPosition
        } else {
            initialPositionMs.coerceAtLeast(0L)
        }
        PlaybackStartupTelemetry.markPrepare(media.mediaUri)
        isPreparing = true
        firstFrameRendered = false
        val preparedSource = runCatching {
            buildResolvedSource(dataSourceFactory, sourceMedia, option)
        }.getOrElse { sourceError ->
            isPreparing = false
            isBuffering = false
            resolveError = "Could not prepare video source: ${sourceError.message ?: sourceError.javaClass.simpleName}"
            return
        }
        runCatching {
            exoPlayer.setMediaSource(preparedSource, position)
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        }.onFailure { sourceError ->
            isPreparing = false
            isBuffering = false
            resolveError = "Could not start video playback: ${sourceError.message ?: sourceError.javaClass.simpleName}"
            return
        }
        selectedHeight = option.height
        autoQuality = autoSelected
        qualityLabel = if (autoSelected) "Auto" else "${option.height}p"
    }

    fun applyGlobalQuality(height: Int, persist: Boolean) {
        val request = GlobalVideoQuality.normalize(height)
        appliedQualityPreference = request
        if (persist) onPlaybackPreferenceChanged(playbackSpeed, request, seekIntervalSeconds)
        val sourceMedia = resolved ?: return
        if (sourceMedia.isLive && !sourceMedia.liveManifestUrl.isNullOrBlank()) {
            controlsVisible = true
            return
        }
        val wasPlaying = exoPlayer.playWhenReady
        val target = if (request == 0) chooseAutoHeight(context, sourceMedia.options.map { it.height }, bandwidthMeter.bitrateEstimate) else request
        loadResolvedStream(sourceMedia, target, autoSelected = request == 0, preservePosition = true)
        exoPlayer.playWhenReady = wasPlaying
        controlsVisible = true
    }
    fun switchQuality(height: Int?) = applyGlobalQuality(height ?: 0, true)
    LaunchedEffect(preferredPlaybackQualityHeight) {
        if (preferredPlaybackQualityHeight != appliedQualityPreference) applyGlobalQuality(preferredPlaybackQualityHeight, false)
    }

    fun selectCaptionLanguage(tag: String) {
        val requestedBase = tag.substringBefore('-').lowercase(Locale.US)
        if (tag == "auto") {
            captionLanguageTag = "auto"
            captionsEnabled = true
            controlsVisible = true
            return
        }

        val existing = resolved?.subtitles.orEmpty().firstOrNull {
            it.languageTag.substringBefore('-').equals(requestedBase, ignoreCase = true)
        }
        if (existing != null) {
            captionLanguageTag = existing.languageTag
            captionsEnabled = true
            controlsVisible = true
            return
        }

        if (requestedBase !in setOf("en", "ur") || captionTrackFetchInProgress) return
        captionTrackFetchInProgress = true
        pendingCaptionLanguage = requestedBase
        controlsVisible = true
        Toast.makeText(
            context,
            if (requestedBase == "ur") "Loading Urdu captions…" else "Loading English captions…",
            Toast.LENGTH_SHORT
        ).show()

        playbackScope.launch {
            try {
                val extra = YoutubeStreamResolver.preferredSubtitleTracks(
                    context = context,
                    url = media.mediaUri,
                    languages = setOf(requestedBase)
                )
                val track = extra.firstOrNull {
                    it.languageTag.substringBefore('-').equals(requestedBase, ignoreCase = true)
                }
                val current = resolved
                if (track == null || current == null) {
                    Toast.makeText(
                        context,
                        if (requestedBase == "ur") {
                            "Urdu captions are not exposed by YouTube for this video"
                        } else {
                            "English captions are not exposed by YouTube for this video"
                        },
                        Toast.LENGTH_LONG
                    ).show()
                    return@launch
                }

                val updated = current.copy(
                    subtitles = YoutubeStreamResolver.prioritizeSubtitlesForPlayer(
                        current.subtitles + extra,
                        preferredLanguage = requestedBase
                    )
                )
                resolved = updated
                hasCaptions = true
                captionLanguageTag = track.languageTag
                captionsEnabled = true

                val target = if (autoQuality) {
                    chooseAutoHeight(
                        context,
                        updated.options.map { it.height },
                        bandwidthMeter.bitrateEstimate
                    )
                } else {
                    selectedHeight.takeIf { it > 0 }
                        ?: updated.options.maxOfOrNull { it.height }
                        ?: 720
                }
                loadResolvedStream(
                    sourceMedia = updated,
                    requestedHeight = target,
                    autoSelected = autoQuality,
                    preservePosition = true
                )
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (_: Throwable) {
                Toast.makeText(
                    context,
                    "Could not load the requested caption language",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                captionTrackFetchInProgress = false
                pendingCaptionLanguage = null
            }
        }
    }

    fun rotatePlayer() {
        onRotateTo(isPortrait)
        controlsVisible = true
    }

    val latestContinuationMode by rememberUpdatedState(playbackContinuationMode)
    val latestResolvedMedia by rememberUpdatedState(resolved)
    val latestContinuationEpisodeShelf by rememberUpdatedState(continuationEpisodeShelf)
    val latestOnNextItem by rememberUpdatedState(onNextItem)
    val latestOnPlayRelated by rememberUpdatedState(onPlayRelated)
    val latestOnPlayPlaylistItem by rememberUpdatedState(onPlayPlaylistItem)
    val latestPlaylistItems by rememberUpdatedState(playlistItems)
    val latestPlaylistIndex by rememberUpdatedState(playlistIndex)
    val latestOnPlaybackRequestedChanged by rememberUpdatedState(onPlaybackRequestedChanged)

    DisposableEffect(exoPlayer, mediaSession) {
        val listener = object : Player.Listener {
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                latestOnPlaybackRequestedChanged(playWhenReady)
                if (!playWhenReady && exoPlayer.playbackState != Player.STATE_ENDED) {
                    uninterruptedPlayback.onUserPause()
                }
            }
            override fun onIsPlayingChanged(playing: Boolean) {
                if (playing && !latestForegroundPlaybackAllowed) {
                    exoPlayer.pause()
                    return
                }
                isPlaying = playing
                if (playing) uninterruptedPlayback.onPlaying(exoPlayer.currentPosition)
                if (!playing && !exoPlayer.playWhenReady && liveDubEnabled) liveDubEngine.pauseForPlayback()
            }
            override fun onPlaybackStateChanged(state: Int) {
                isBuffering = state == Player.STATE_BUFFERING
                if (state == Player.STATE_READY) {
                    // READY can arrive before the decoder has rendered a visible frame.
                    // Keep the central loading indicator until onRenderedFirstFrame().
                    duration = exoPlayer.duration.coerceAtLeast(1L)
                    playbackRecoveryAttempts = 0
                    endActionDispatched = false
                    if (resolveError?.startsWith("Media3 playback error") == true) resolveError = null
                } else if (state == Player.STATE_ENDED || state == Player.STATE_IDLE) {
                    isPreparing = false
                    isBuffering = false
                    if (state == Player.STATE_ENDED && !endActionDispatched) {
                        endActionDispatched = true
                        if (YoutubeUrls.videoId(media.mediaUri) != null &&
                            uninterruptedPlayback.onEnded(exoPlayer.currentPosition, exoPlayer.duration)
                        ) {
                            latestOnFullPlayback?.invoke()
                        }
                        when (latestContinuationMode) {
                            PlaybackContinuationMode.LOOP_CURRENT -> {
                                exoPlayer.seekTo(0L)
                                exoPlayer.playWhenReady = true
                                exoPlayer.play()
                                endActionDispatched = false
                            }

                            PlaybackContinuationMode.EPISODES -> {
                                val currentVideoId = YoutubeUrls.videoId(media.mediaUri).orEmpty()
                                val episodes = latestContinuationEpisodeShelf?.episodes.orEmpty()
                                    .distinctBy { it.videoId }
                                val currentEpisodeIndex = episodes.indexOfFirst { it.videoId == currentVideoId }
                                val nextEpisode = if (
                                    currentEpisodeIndex >= 0 &&
                                    currentEpisodeIndex < episodes.lastIndex
                                ) {
                                    episodes.drop(currentEpisodeIndex + 1).firstOrNull {
                                        PlaylistQueuePolicy.nextUnplayed(
                                            listOf(it.videoId), currentVideoId, playedVideoIds
                                        ) != null
                                    }
                                } else {
                                    null
                                }

                                when {
                                    nextEpisode != null && latestOnPlayRelated != null -> {
                                        latestOnPlayRelated?.invoke(
                                            OfflineMedia(
                                                id = "episode-${nextEpisode.videoId}-${System.nanoTime()}",
                                                title = nextEpisode.title,
                                                videoId = nextEpisode.videoId,
                                                thumbnailUrl = nextEpisode.thumbnailUrl,
                                                mediaUri = "https://www.youtube.com/watch?v=${nextEpisode.videoId}"
                                            )
                                        )
                                    }

                                    latestPlaylistIndex >= 0 &&
                                        latestPlaylistIndex < latestPlaylistItems.lastIndex &&
                                        latestOnPlayPlaylistItem != null -> {
                                        latestOnPlayPlaylistItem?.invoke(latestPlaylistIndex + 1)
                                    }

                                    else -> { if (latestSharedNextAction != null) latestSharedNextAction?.invoke() else latestOnPlaybackEnded?.invoke() }
                                }
                            }

                            PlaybackContinuationMode.AUTO_NEXT -> {
                                // Manual Next and end-of-stream use one selection policy.
                                // An empty related shelf triggers the same bounded Watch-Next lookup.
                                if (latestSharedNextAction != null) {
                                    latestSharedNextAction?.invoke()
                                } else {
                                    latestOnPlaybackEnded?.invoke()
                                }
                            }
                        }
                    }
                }
            }
            override fun onRenderedFirstFrame() {
                isPreparing = false
                isBuffering = false
                if (!firstFrameRendered) {
                    firstFrameRendered = true
                    PlaybackStartupTelemetry.markFirstFrame(media.mediaUri)
                    PlaybackDiagnostics.record(context, "first_frame", "compat=$carHeadUnit")
                }
            }
            override fun onTracksChanged(tracks: androidx.media3.common.Tracks) {
                hasCaptions = youtubeVideo ||
                    tracks.groups.any { it.type == C.TRACK_TYPE_TEXT && it.isSupported } ||
                    resolved?.subtitles?.isNotEmpty() == true
            }
            override fun onCues(cueGroup: CueGroup) {
                val cue = cueGroup.cues
                    .mapNotNull { it.text?.toString()?.trim() }
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
                    .trim()
                if (cue.isNotBlank()) {
                    currentCueText = cue
                    currentCuePresentationUs = cueGroup.presentationTimeUs
                }
            }
            override fun onPositionDiscontinuity(
                oldPosition: Player.PositionInfo,
                newPosition: Player.PositionInfo,
                reason: Int
            ) {
                if (reason == Player.DISCONTINUITY_REASON_SEEK ||
                    reason == Player.DISCONTINUITY_REASON_SEEK_ADJUSTMENT ||
                    reason == Player.DISCONTINUITY_REASON_SKIP
                ) {
                    uninterruptedPlayback.onSeek()
                    currentCueText = ""
                    currentCuePresentationUs = -1L
                    if (liveDubEnabled) liveDubEngine.resetForSeek()
                }
            }
            override fun onPlayerError(error: PlaybackException) {
                PlaybackDiagnostics.record(context, "player_error", "${error.errorCodeName}: ${error.cause?.javaClass?.simpleName.orEmpty()}")
                isPreparing = false
                isBuffering = false
                val retryable = error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED ||
                    error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ||
                    error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS ||
                    error.errorCode == PlaybackException.ERROR_CODE_IO_UNSPECIFIED
                val decoderFailure =
                    error.errorCode == PlaybackException.ERROR_CODE_DECODER_INIT_FAILED ||
                    error.errorCode == PlaybackException.ERROR_CODE_DECODER_QUERY_FAILED ||
                    error.errorCode == PlaybackException.ERROR_CODE_DECODING_FAILED ||
                    error.errorCode == PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES ||
                    error.errorCode == PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED

                if ((retryable || decoderFailure) && youtubeVideo && playbackRecoveryAttempts < 3 && !playbackRecoveryActive) {
                    playbackRecoveryAttempts += 1
                    playbackRecoveryActive = true
                    resolveError = null
                    isPreparing = true
                    playbackScope.launch {
                        try {
                            delay(if (decoderFailure) 120L else 350L)
                            val fresh = YoutubeStreamResolver.resolve(
                                context,
                                media.mediaUri,
                                forceRefresh = true
                            )
                            resolved = fresh
                            hasCaptions = fresh.subtitles.isNotEmpty() || youtubeVideo

                            val decoderSafeHeight = fresh.progressiveOptions
                                .filter { it.videoMimeType == "video/mp4" && it.height <= (if (carHeadUnit) 480 else 720) }
                                .maxByOrNull { it.height }
                                ?.height
                                ?: fresh.progressiveOptions
                                    .filter { it.videoMimeType == "video/mp4" }
                                    .minByOrNull { it.height }
                                    ?.height

                            val target = when {
                                decoderFailure && decoderSafeHeight != null -> decoderSafeHeight
                                autoQuality -> {
                                    val safeHeight = chooseAutoHeight(
                                        context, fresh.options.map { it.height },
                                        bandwidthMeter.bitrateEstimate
                                    )
                                    // After network failure, prefer a lower fallback rather
                                    // than starting the same too-heavy stream repeatedly.
                                    if (retryable) {
                                        val lower = fresh.options.map { it.height }
                                            .filter { it > 0 && it < selectedHeight }
                                            .maxOrNull()
                                        if (lower != null) minOf(lower, safeHeight)
                                        else safeHeight
                                    } else safeHeight
                                }
                                else -> selectedHeight.takeIf { it > 0 }
                                    ?: fresh.options.maxOfOrNull { it.height }
                                    ?: 720
                            }

                            loadResolvedStream(
                                sourceMedia = fresh,
                                requestedHeight = target,
                                autoSelected = if (decoderFailure) false else autoQuality,
                                preservePosition = true
                            )
                        } catch (cancel: CancellationException) {
                            throw cancel
                        } catch (recoveryError: Throwable) {
                            resolveError = "Playback recovery failed: ${recoveryError.message ?: recoveryError.javaClass.simpleName}"
                        } finally {
                            playbackRecoveryActive = false
                        }
                    }
                } else if (retryable && playbackRecoveryAttempts < 3) {
                    playbackRecoveryAttempts += 1
                    resolveError = null
                    exoPlayer.prepare()
                    exoPlayer.playWhenReady = true
                } else {
                    // Keep the Activity/player visible on a terminal Media3 error. Automatically
                    // replacing the native player with WebView looked like a sudden player/app exit
                    // and could trigger extra lifecycle transitions on OEM Android builds.
                    resolveError = "Media3 playback error: ${error.errorCodeName}"
                }
            }
        }
        val analytics = object : AnalyticsListener {
            override fun onVideoDecoderInitialized(eventTime: AnalyticsListener.EventTime, decoderName: String, initializedTimestampMs: Long, initializationDurationMs: Long) {
                PlaybackDiagnostics.record(context, "video_decoder", decoderName)
            }
            override fun onAudioDecoderInitialized(eventTime: AnalyticsListener.EventTime, decoderName: String, initializedTimestampMs: Long, initializationDurationMs: Long) {
                PlaybackDiagnostics.record(context, "audio_decoder", decoderName)
            }
        }
        PlaybackDiagnostics.record(context, "player_created", "compat=$carHeadUnit")
        exoPlayer.addAnalyticsListener(analytics)
        exoPlayer.addListener(listener)
        PlaybackHardwareButtonBridge.register(exoPlayer, { currentDispatchNext() }, { currentDispatchPrevious() })
        onDispose {
            PlaybackHardwareButtonBridge.unregister(exoPlayer)
            exoPlayer.removeListener(listener)
            exoPlayer.removeAnalyticsListener(analytics)
            liveDubEngine.close()
            mediaSession.release()
            exoPlayer.release()
        }
    }

    LaunchedEffect(media.id, media.mediaUri, manualRecoveryAttempts) {
        isPreparing = true
        isBuffering = false
        val online = YoutubeUrls.videoId(media.mediaUri) != null
        if (online) {
            resolveError = null
            try {
                val result = YoutubeStreamResolver.resolve(context, media.mediaUri)
                resolved = result
                result.title.takeIf { it.isNotBlank() }?.let(onResolvedTitleChanged)
                hasCaptions = result.subtitles.isNotEmpty() || youtubeVideo
                if (tvSafePlayback) {
                    // TV boxes frequently ship fragile vendor codecs. Start on a single-file MP4
                    // representation at a conservative height; higher qualities remain selectable.
                    val requestedTarget = if (preferredPlaybackQualityHeight > 0) {
                        preferredPlaybackQualityHeight
                    } else {
                        chooseAutoHeight(
                            context,
                            result.options.map { it.height },
                            bandwidthMeter.bitrateEstimate
                        )
                    }
                    val safeTarget = chooseFastStartHeight(
                        result, requestedTarget.coerceAtMost(if (resourceLimits.constrained) resourceLimits.maxAutoVideoHeight else 720)
                    )
                    loadResolvedStream(
                        result,
                        safeTarget,
                        autoSelected = preferredPlaybackQualityHeight <= 0,
                        preservePosition = false
                    )
                } else if (preferredPlaybackQualityHeight > 0) {
                    loadResolvedStream(
                        result,
                        preferredPlaybackQualityHeight,
                        autoSelected = false,
                        preservePosition = false
                    )
                } else {
                    val autoTarget = chooseAutoHeight(
                        context,
                        result.options.map { it.height },
                        bandwidthMeter.bitrateEstimate
                    )
                    val startupTarget = chooseFastStartHeight(result, autoTarget)
                    loadResolvedStream(
                        result,
                        startupTarget,
                        autoSelected = true,
                        preservePosition = false
                    )
                }
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (t: Exception) {
                isPreparing = false
                isBuffering = false
                // Do not switch hosts automatically. Keep the error card in the current player
                // and let the user choose "Open web player" explicitly.
                resolveError = "Could not resolve video stream: ${t.message ?: t.javaClass.simpleName}"
            }
        } else {
            if (media.mediaUri.isBlank()) {
                resolveError = "The downloaded file is missing."
                return@LaunchedEffect
            }
            val targetUri = Uri.parse(media.mediaUri)
            val subtitleConfigurations = emptyList<SubtitleConfiguration>()
            isPreparing = true
            firstFrameRendered = false
            exoPlayer.setMediaItem(
                MediaItem.Builder().setUri(targetUri).setSubtitleConfigurations(subtitleConfigurations).build(),
                initialPositionMs.coerceAtLeast(0L)
            )
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
            autoQuality = false
            qualityLabel = media.qualityLabel.ifBlank { "Local" }
        }
    }

    LaunchedEffect(foregroundPlaybackAllowed) {
        if (!foregroundPlaybackAllowed) {
            lifecycleResumePending = exoPlayer.playWhenReady || exoPlayer.isPlaying
            exoPlayer.pause()
        } else if (lifecycleResumePending) {
            lifecycleResumePending = false
            exoPlayer.playWhenReady = true
        }
    }

    LaunchedEffect(resumeGeneration) {
        if (resumeGeneration <= 0 || YoutubeUrls.videoId(media.mediaUri) == null) return@LaunchedEffect
        val positionBeforeRefresh = exoPlayer.currentPosition.coerceAtLeast(0L)
        resolveError = null
        try {
            // A UI/lifecycle resume is not a stream failure. Reuse the existing resolver entry
            // and let the normal playback-error recovery perform a forced refresh only if needed.
            YoutubeStreamResolver.promoteForHandoffResume(media.mediaUri)
            val fresh = YoutubeStreamResolver.resolve(
                context,
                media.mediaUri
            )
            resolved = fresh
            hasCaptions = fresh.subtitles.isNotEmpty() || youtubeVideo
            val target = if (autoQuality) {
                chooseAutoHeight(
                    context,
                    fresh.options.map { it.height },
                    bandwidthMeter.bitrateEstimate
                )
            } else {
                selectedHeight.takeIf { it > 0 }
                    ?: fresh.options.maxOfOrNull { it.height }
                    ?: 720
            }
            loadResolvedStream(
                sourceMedia = fresh,
                requestedHeight = target,
                autoSelected = autoQuality,
                preservePosition = true
            )
            if (positionBeforeRefresh > 0L) exoPlayer.seekTo(positionBeforeRefresh)
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (t: Throwable) {
            resolveError = "Could not refresh video after returning to MyTube: ${t.message ?: t.javaClass.simpleName}"
        }
    }

    LaunchedEffect(firstFrameRendered, autoQuality, resolved, inPictureInPicture, playbackSpeed) {
        // Keep downshifts enabled even on devices where upgrades are disabled.
        // A low-memory car head-unit or phone still needs to escape a stalled
        // high-bitrate stream. Never forcibly change manually selected quality.
        if (!firstFrameRendered || !autoQuality || !youtubeVideo || inPictureInPicture) return@LaunchedEffect
        while (isActive && autoQuality) {
            delay(3_000L)
            val source = resolved ?: continue
            if (source.isLive && !source.liveManifestUrl.isNullOrBlank()) continue
            val heights = source.options.map { it.height }.filter { it > 0 }.distinct().sorted()
            if (heights.isEmpty()) continue
            // Fast-forward playback consumes more data per second of wall time.
            val effectiveBitrate = (bandwidthMeter.bitrateEstimate.toDouble() /
                playbackSpeed.coerceAtLeast(1f).toDouble()).toLong()
            val recommended = chooseAutoHeight(context, heights, effectiveBitrate)
            val current = selectedHeight.takeIf { it > 0 } ?: recommended
            val now = android.os.SystemClock.elapsedRealtime()
            val bufferAhead = (exoPlayer.bufferedPosition - exoPlayer.currentPosition).coerceAtLeast(0L)
            val stall = exoPlayer.playbackState == Player.STATE_BUFFERING
            val lower = heights.filter { it < current }.maxOrNull()
            val urgent = stall && bufferAhead < 2_000L && lower != null
            val constrained = recommended < current && (stall || bufferAhead < 12_000L)
            val downTarget = when {
                urgent && recommended >= current -> lower
                constrained -> recommended
                else -> null
            }
            // Emergency downshift after 6s, normal downshift after 9s;
            // upgrades only after multiple healthy samples and a long cooldown.
            val downCooldown = if (urgent) 6_000L else 9_000L
            val downReady = downTarget != null && downTarget < current &&
                now - lastAutoSwitchMs >= downCooldown
            val upgradeStable = resourceLimits.allowAdaptiveUpgrade &&
                recommended > current && !stall && exoPlayer.isPlaying &&
                bufferAhead >= 30_000L
            if (upgradeStable) autoStableSamples += 1 else autoStableSamples = 0
            val upgradeReady = upgradeStable && autoStableSamples >= 8 &&
                now - lastAutoSwitchMs >= 35_000L
            val upgradeStep = heights.firstOrNull { it > current }
            val target = when {
                downReady -> downTarget
                upgradeReady -> upgradeStep?.coerceAtMost(recommended)
                else -> null
            }
            if (target != null && target != current) {
                PlaybackDiagnostics.record(context, "quality_auto_switch",
                    "${current}p->${target}p buffer=${bufferAhead}ms stalled=$stall")
                loadResolvedStream(sourceMedia = source, requestedHeight = target,
                    autoSelected = true, preservePosition = true)
                if (target > current) autoUpgradeCount += 1
                lastAutoSwitchMs = now
                autoStableSamples = 0
            }
        }
    }

    LaunchedEffect(firstFrameRendered, resolved?.relatedVideos, autoLoadUpNext, resourceLimits) {
        if (!firstFrameRendered || !autoLoadUpNext || resourceLimits.constrained) return@LaunchedEffect
        // Up Next prefetch is optional because even post-first-frame extraction can compete for
        // network/CPU on modest devices. When disabled in Settings no related item is prewarmed.
        resolved?.relatedVideos.orEmpty()
            .asSequence()
            .map { it.url }
            .distinct()
            .take(resourceLimits.relatedPrefetchCount)
            .forEach { YoutubeStreamResolver.prefetch(context, it) }
    }

    val activeDubSourceTag = remember(resolved, dubSourceCode) {
        chooseDubSourceTag(resolved, dubSourceCode)
    }
    val captionDubbingActive = liveDubEnabled && (
        dubMethod == "captions" || (dubMethod == "auto" && activeDubSourceTag != null)
    )
    val audioDubbingActive = liveDubEnabled && !captionDubbingActive
    val activeCaptionTag = remember(resolved, captionLanguageTag) {
        if (captionLanguageTag != "auto") {
            captionLanguageTag
        } else {
            val subtitles = resolved?.subtitles.orEmpty()
            val deviceLanguage = Locale.getDefault().language
            subtitles.firstOrNull {
                !it.autoGenerated &&
                    it.languageTag.substringBefore('-').equals(deviceLanguage, ignoreCase = true)
            }?.languageTag
                ?: subtitles.firstOrNull {
                    it.languageTag.substringBefore('-').equals(deviceLanguage, ignoreCase = true)
                }?.languageTag
                ?: subtitles.firstOrNull { !it.autoGenerated }?.languageTag
                ?: subtitles.firstOrNull()?.languageTag
        }
    }

    LaunchedEffect(
        liveDubEnabled, activeDubSourceTag, dubTargetCode, dubVoiceProfile, dubMethod,
        captionsEnabled, captionLanguageTag, activeCaptionTag
    ) {
        if (!liveDubEnabled) {
            liveDubEngine.stop()
            dubStatus = "Live Dub off"
            exoPlayer.volume = 1f
        } else if (captionDubbingActive) {
            val sourceTag = activeDubSourceTag
            if (sourceTag == null) {
                liveDubEngine.stop()
                dubStatus = "Caption dubbing unavailable • choose Audio (Whisper)"
            } else {
                exoPlayer.volume = dubOriginalVolume.coerceIn(0f, 1f)
                liveDubEngine.configure(
                    sourceTag,
                    dubTargetCode,
                    dubVoiceProfile,
                    LiveDubInputMode.CAPTIONS
                ) { status -> dubStatus = status }
            }
        } else if (audioDubbingActive) {
            val sourceHint = dubSourceCode.ifBlank { "auto" }
            exoPlayer.volume = dubOriginalVolume.coerceIn(0f, 1f)
            liveDubEngine.configure(
                sourceHint,
                dubTargetCode,
                dubVoiceProfile,
                LiveDubInputMode.AUDIO
            ) { status -> dubStatus = status }
        }

        val textBuilder = exoPlayer.trackSelectionParameters.buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !captionsEnabled && !captionDubbingActive)
            .setSelectUndeterminedTextLanguage(captionsEnabled || captionDubbingActive)
        when {
            captionDubbingActive && activeDubSourceTag != null ->
                textBuilder.setPreferredTextLanguage(activeDubSourceTag)
            captionsEnabled && activeCaptionTag != null ->
                textBuilder.setPreferredTextLanguage(activeCaptionTag)
            else ->
                textBuilder.setPreferredTextLanguage(null)
        }
        exoPlayer.trackSelectionParameters = textBuilder.build()
    }

    LaunchedEffect(liveDubEnabled, dubOriginalVolume) {
        exoPlayer.volume = if (liveDubEnabled) {
            dubOriginalVolume.coerceIn(0f, 1f)
        } else {
            1f
        }
    }

    LaunchedEffect(currentCueText, currentCuePresentationUs, captionDubbingActive, activeDubSourceTag, dubTargetCode) {
        if (captionDubbingActive && currentCueText.isNotBlank() && activeDubSourceTag != null) {
            liveDubEngine.speak(currentCueText, currentCuePresentationUs)
        }
    }

    // Direct YouTube URLs are discrete representations. Rebuilding Media3 every few seconds
    // caused visible black frames and decoder churn, so Auto chooses the safest representation
    // when playback starts (or when the user explicitly re-selects Auto) and keeps it stable.

    val latestControlsVisible by rememberUpdatedState(controlsVisible)
    val latestSponsorSegments by rememberUpdatedState(sponsorSegments)
    LaunchedEffect(isPlaying, resourceLimits.constrained) {
        while (isPlaying) {
            currentPosition = exoPlayer.currentPosition
            onPlaybackPositionChanged(currentPosition)
            val seconds = currentPosition / 1000f
            latestSponsorSegments.firstOrNull { seconds >= it.startTime && seconds < it.endTime - .1f }?.let {
                exoPlayer.seekTo((it.endTime * 1000).toLong())
            }
            delay(com.drivedeck.tubedeck.player.DevicePerformancePolicy.positionPollMs(resourceLimits.constrained, latestControlsVisible, latestSponsorSegments.isNotEmpty()))
        }
    }

    LaunchedEffect(controlsVisible, autoHideControls, tvControlsFocused) {
        // Do not hide TV controls while a remote or keyboard has focus inside them.
        if (controlsVisible && autoHideControls && !tvControlsFocused) {
            delay(4200)
            if (!tvControlsFocused) controlsVisible = false
        }
    }

    LaunchedEffect(gestureOverlayVisible, gestureValue) {
        if (gestureOverlayVisible && !inPictureInPicture) {
            delay(900)
            gestureOverlayVisible = false
        }
    }

    BackHandler(
        enabled = !inPictureInPicture && !isPipMode(activity) &&
            (showSettings || showQuickActions || showCaptionMenu || showQualityMenu || showBookmarks || novaTools != null || isFullscreen || (showComments && hasCompanion))
    ) {
        when {
            showQualityMenu -> showQualityMenu = false
            showCaptionMenu -> showCaptionMenu = false
            showQuickActions -> showQuickActions = false
            novaTools != null -> novaTools = null
            showBookmarks -> showBookmarks = false
            showSettings -> showSettings = false
            showComments && hasCompanion -> showComments = false
            isFullscreen -> isFullscreen = false
            else -> Unit
        }
    }

    LaunchedEffect(inPictureInPicture) {
        if (inPictureInPicture) {
            if (holdFastForwardActive) {
                exoPlayer.setPlaybackSpeed(holdFastForwardOriginalSpeed)
                holdFastForwardActive = false
            }
            isFullscreen = false
            controlsVisible = false
            showSettings = false
            showQuickActions = false
            novaTools = null
            gestureOverlayVisible = false
        }
    }

    LaunchedEffect(activity, isFullscreen) {
        activity?.let { setFullscreen(it, isFullscreen) }
    }

    // TV Back first dismisses a visible player overlay, as it does in SmartTube.
    // A subsequent Back is owned by the Activity and its PiP/exit state machine.
    BackHandler(enabled = showPlaybackModeCards && !inPictureInPicture) {
        showPlaybackModeCards = false
        cardsDismissedThisVideo = true
        controlsVisible = true
        tvPendingControlFocus = true
    }

    BackHandler(
        enabled = tvNavigation && controlsVisible && !inPictureInPicture &&
            !showSettings && !showQuickActions &&
            !showCaptionMenu && !showQualityMenu && !showComments &&
            !showPlaybackModeCards
    ) {
        controlsVisible = false
        tvRestoreSurfaceFocus = true
    }

    LaunchedEffect(controlsVisible, tvRestoreSurfaceFocus) {
        if (!controlsVisible && tvRestoreSurfaceFocus) {
            withFrameNanos { }
            runCatching { tvSurfaceFocus.requestFocus() }
            tvRestoreSurfaceFocus = false
        }
    }

    LaunchedEffect(media.id, tvNavigation) {
        if (tvNavigation && !inPictureInPicture) tvSurfaceFocus.requestFocus()
    }

    LaunchedEffect(controlsVisible, tvPendingControlFocus, tvPendingTopFocus) {
        // Do not dispatch a D-pad focus request until the control overlay is attached.
        if (controlsVisible && (tvPendingControlFocus || tvPendingTopFocus)) {
            withFrameNanos { }
            runCatching {
                if (tvPendingTopFocus) tvTopBackFocus.requestFocus()
                else tvPlayPauseFocus.requestFocus()
            }
            tvPendingControlFocus = false
            tvPendingTopFocus = false
        }
    }

    val tvRemoteKeys = if (tvNavigation) Modifier
        .focusRequester(tvSurfaceFocus)
        .onFocusChanged { tvSurfaceFocused = it.isFocused }
        .onPreviewKeyEvent { key ->
            if (key.type != KeyEventType.KeyDown || inPictureInPicture) {
                false
            } else {
                val modalVisible = showSettings || showQuickActions ||
                    showCaptionMenu || showQualityMenu || showPlaybackModeCards || showComments || showBookmarks || novaTools != null
                val decision = if (!modalVisible) {
                    TvRemoteKeyLearningPolicy.remap(
                        key.nativeKeyEvent.keyCode, key.nativeKeyEvent.repeatCount,
                        remoteNextKeyCode, remotePreviousKeyCode
                    )
                } else null
                val actionDecision = decision ?: TvRemoteNavigationPolicy.decide(
                    keyCode = key.nativeKeyEvent.keyCode,
                    repeatCount = key.nativeKeyEvent.repeatCount,
                    surfaceFocused = tvSurfaceFocused,
                    controlsVisible = controlsVisible,
                    modalVisible = modalVisible
                )
                fun showCenterControls() {
                    controlsVisible = true
                    tvPendingControlFocus = true
                }
                when (actionDecision.action) {
                    TvPlayerKeyAction.IGNORE -> false
                    TvPlayerKeyAction.REVEAL_CENTER_CONTROLS -> {
                        showCenterControls()
                        true
                    }
                    TvPlayerKeyAction.REVEAL_TOP_CONTROLS -> {
                        controlsVisible = true
                        tvPendingTopFocus = true
                        true
                    }
                    TvPlayerKeyAction.HIDE_CONTROLS -> {
                        controlsVisible = false
                        tvRestoreSurfaceFocus = true
                        true
                    }
                    TvPlayerKeyAction.TOGGLE_CONTROLS -> {
                        controlsVisible = !controlsVisible
                        if (controlsVisible) tvPendingControlFocus = true
                        else tvRestoreSurfaceFocus = true
                        true
                    }
                    TvPlayerKeyAction.PLAY_PAUSE -> {
                        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                        true
                    }
                    TvPlayerKeyAction.PLAY -> {
                        exoPlayer.play()
                        true
                    }
                    TvPlayerKeyAction.PAUSE -> {
                        exoPlayer.pause()
                        true
                    }
                    TvPlayerKeyAction.STOP -> {
                        exoPlayer.pause()
                        onClose()
                        true
                    }
                    TvPlayerKeyAction.NEXT -> dispatchNextKey()
                    TvPlayerKeyAction.PREVIOUS -> dispatchPreviousKey()
                    TvPlayerKeyAction.SEEK_BACKWARD,
                    TvPlayerKeyAction.SEEK_FORWARD -> {
                        val sign = if (actionDecision.action == TvPlayerKeyAction.SEEK_FORWARD) 1L else -1L
                        val seekMs = sign * actionDecision.multiplier * seekIntervalSeconds * 1000L
                        exoPlayer.seekTo(
                            (exoPlayer.currentPosition + seekMs)
                                .coerceIn(0L, duration.coerceAtLeast(0L))
                        )
                        // Seek while the overlay is hidden, then reveal the position
                        // on the next OK/Down rather than stealing directional focus.
                        true
                    }
                    TvPlayerKeyAction.SEEK_PERCENT -> {
                        if (duration > 0L) {
                            exoPlayer.seekTo((duration * actionDecision.percent / 100L).coerceIn(0L, duration))
                        }
                        true
                    }
                }
            }
        }
        .focusable() else Modifier

    // Optional frame-sampled ambient light, isolated from decoding and playback state.
    val ambientVisuals = LocalDeckVisuals.current
    val ambientBlackout by com.drivedeck.tubedeck.data.repository.TubeDeckRepository.get(context).screenBlackoutEnabled.collectAsState()
    var ambientPlayerView by remember { mutableStateOf<PlayerView?>(null) }
    val ambientAllowed = ambientVisuals.ambient && !lowResourceMode && !carHeadUnit && !ambientBlackout &&
        isPlaying && firstFrameRendered && hasCompanion && !isFullscreen && !inPictureInPicture && !isPipMode(activity)
    val ambientFrame = rememberDeckAmbientFrame(ambientPlayerView, ambientAllowed, ambientVisuals.performance)
    val ambientBase = TubeDeckBackground
    val ambientTint = if (ambientFrame == null) ambientBase else androidx.compose.ui.graphics.lerp(ambientBase, ambientFrame,
        if (ambientVisuals.performance == "Premium") .17f else .075f)
    BoxWithConstraints(modifier = modifier.fillMaxSize().background(if (ambientAllowed) ambientTint else Color.Black)
        .then(if (!isFullscreen && !inPictureInPicture && !isPipMode(activity)) Modifier.windowInsetsPadding(WindowInsets.safeDrawing) else Modifier)) {
        val split = wideCompanion && maxWidth >= 560.dp
        val desktopInfoBelowPlayer = isDesktopWatch && split && maxHeight >= 420.dp
        val desktopInfoHeight = if (desktopInfoBelowPlayer) 104.dp else 0.dp
        val stacked = hasCompanion && !split
        val dividerSize = 8.dp
        val playerWidth = WatchPresentations.playerWidth(maxWidth.value, playerFraction, dividerSize.value).dp
        val companionWidth = (maxWidth - playerWidth - dividerSize).coerceAtLeast(0.dp)
        val desktopControlWidth = if (split) playerWidth else maxWidth
        val portraitPlayerHeight = WatchPresentations.stackedHeight(maxHeight.value, maxWidth.value,
            watchPresentation.portraitPlayerRatio, stackedFraction, !isPortrait, dividerSize.value).dp
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val heightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val splitDrag = rememberDraggableState { delta ->
            val next = if (playlistOnLeft) -delta else delta
            playerFraction = (playerFraction + next / widthPx).coerceIn(.50f, WatchPresentations.maxPlayerFraction(maxWidth.value))
        }
        val stackDrag = rememberDraggableState { delta ->
            stackedFraction = (stackedFraction + delta / heightPx).coerceIn(.25f, .70f)
        }
        Box(
            modifier = (when {
                split -> Modifier.width(playerWidth).height((maxHeight - desktopInfoHeight).coerceAtLeast(0.dp)).align(if (playlistOnLeft) Alignment.TopEnd else Alignment.TopStart)
                stacked -> Modifier.fillMaxWidth().height(portraitPlayerHeight).align(Alignment.TopStart)
                else -> Modifier.fillMaxSize()
            }).background(Color.Black).deckArtworkDestination(media.thumbnailUrl).then(tvRemoteKeys)
        ) {
            key(carHeadUnit) {
            AndroidView(
                factory = { ctx ->
                    val view = if (carHeadUnit) {
                        LayoutInflater.from(ctx).inflate(R.layout.mytube_car_player_view, null, false) as PlayerView
                    } else PlayerView(ctx)
                    ambientPlayerView = view
                    PlaybackDiagnostics.record(ctx, "video_surface", view.videoSurfaceView?.javaClass?.simpleName.orEmpty())
                    view.apply {
                        player = exoPlayer
                        useController = false
                        setKeepContentOnPlayerReset(true)
                        this.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                        layoutParams = FrameLayout.LayoutParams(-1, -1)
                    }
                },
                update = { view ->
                    view.player = exoPlayer
                    view.resizeMode = resizeMode
                    view.subtitleView?.visibility = if (captionsEnabled) View.VISIBLE else View.GONE
                    view.subtitleView?.setFixedTextSize(
                        android.util.TypedValue.COMPLEX_UNIT_SP,
                        18f * subtitleTextScale.coerceIn(.8f, 1.8f)
                    )
                    view.subtitleView?.setBottomPaddingFraction(
                        (0.08f + subtitleBottomInsetDp.coerceIn(0, 120) / 900f).coerceIn(0.08f, 0.25f)
                    )
                },
                modifier = Modifier.fillMaxSize(),
                onRelease = { view -> if (ambientPlayerView === view) ambientPlayerView = null; view.player = null }
            )
            }

            // Cover only initial preparation, never the active video or controls.
            // No player recreation, extra decoder, or shared-state mutation.
            var entryArtworkAllowed by remember(media.id) { mutableStateOf(true) }
            LaunchedEffect(media.id) { delay(1600); entryArtworkAllowed = false }
            AnimatedVisibility(
                visible = entryArtworkAllowed && !firstFrameRendered && isPreparing && resolveError == null &&
                    !inPictureInPicture && !carHeadUnit && !lowResourceMode && !ambientBlackout &&
                    LocalDeckVisuals.current.motion && media.thumbnailUrl.isNotBlank(),
                enter = EnterTransition.None, exit = fadeOut(animationSpec = androidx.compose.animation.core.tween(220)),
                modifier = Modifier.fillMaxSize()
            ) {
                AsyncImage(model = media.thumbnailUrl, contentDescription = null, contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().background(Color.Black))
            }
            if (gestureEnabled) {
                Box(
                    Modifier.fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .pointerInput(gestureEnabled, duration, inPictureInPicture) {
                            detectTapGestures(
                                onTap = { controlsVisible = !controlsVisible },
                                onPress = {
                                    try {
                                        tryAwaitRelease()
                                    } finally {
                                        // Cancellation, release or PiP transition restores the prior speed.
                                        if (holdFastForwardActive) {
                                            exoPlayer.setPlaybackSpeed(holdFastForwardOriginalSpeed)
                                            holdFastForwardActive = false
                                        }
                                    }
                                },
                                onLongPress = { position ->
                                    if (PlaybackSurfaceGesturePolicy.longPress(position.x, size.width.toFloat()) ==
                                        PlaybackSurfaceGesture.HOLD_FAST_FORWARD
                                    ) {
                                        if (exoPlayer.isPlaying && !inPictureInPicture) {
                                            holdFastForwardOriginalSpeed = exoPlayer.playbackParameters.speed
                                            holdFastForwardSpeed = (holdFastForwardOriginalSpeed * 2f).coerceIn(2f, 5f)
                                            exoPlayer.setPlaybackSpeed(holdFastForwardSpeed)
                                            holdFastForwardActive = true
                                            gestureOverlayVisible = false
                                        }
                                    } else {
                                        showQuickActions = true
                                        controlsVisible = true
                                    }
                                },
                                onDoubleTap = { position ->
                                    val action = PlaybackSurfaceGesturePolicy.doubleTap(position.x, size.width.toFloat())
                                    when (action) {
                                        PlaybackSurfaceGesture.SEEK_BACK, PlaybackSurfaceGesture.SEEK_FORWARD -> {
                                            val direction = if (action == PlaybackSurfaceGesture.SEEK_FORWARD) 1 else -1
                                            exoPlayer.seekTo(
                                                (exoPlayer.currentPosition + direction * seekIntervalSeconds * 1_000L)
                                                    .coerceIn(0L, duration.coerceAtLeast(0L))
                                            )
                                            gestureIcon = if (direction > 0) Icons.Default.FastForward else Icons.Default.FastRewind
                                            gestureValue = (exoPlayer.currentPosition.toFloat() / duration.coerceAtLeast(1L)).coerceIn(0f, 1f)
                                            gestureOverlayVisible = true
                                        }
                                        PlaybackSurfaceGesture.TOGGLE_PLAY_PAUSE -> {
                                            if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                                            gestureIcon = if (exoPlayer.isPlaying) Icons.Default.PlayArrow else Icons.Default.Pause
                                            gestureValue = 1f
                                            gestureOverlayVisible = true
                                        }
                                        else -> Unit
                                    }
                                    controlsVisible = true
                                }
                            )
                        }
                        .pointerInput(gestureEnabled, duration) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                var totalDy = 0f
                                var dragging = false
                                var pinching = false
                                var pinchDistance = 0f
                                val rightSide = down.position.x > size.width / 2f
                                val centerZone = down.position.x in (size.width * .30f)..(size.width * .70f)
                                val playbackCardsSwipeZone =
                                    down.position.y >= size.height * .68f &&
                                    down.position.x in (size.width * .12f)..(size.width * .88f)
                                val startVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                                val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                                val startBrightness = activity?.window?.attributes?.screenBrightness?.takeIf { it >= 0f } ?: .5f
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val pressed = event.changes.filter { it.pressed }
                                    if (pressed.size >= 2) {
                                        pinching = true
                                        val previousDistance = (pressed[0].previousPosition - pressed[1].previousPosition).getDistance()
                                        val currentDistance = (pressed[0].position - pressed[1].position).getDistance()
                                        if (previousDistance > 1f) pinchDistance += currentDistance - previousDistance
                                        val steps = (pinchDistance / 32f).toInt()
                                        if (steps != 0) {
                                            pinchDistance -= steps * 32f
                                            exoPlayer.seekTo(
                                                (exoPlayer.currentPosition + steps * (seekIntervalSeconds.coerceAtLeast(5) * 500L))
                                                    .coerceIn(0L, duration.coerceAtLeast(0L))
                                            )
                                            gestureIcon = if (steps > 0) Icons.Default.FastForward else Icons.Default.FastRewind
                                            gestureValue = (exoPlayer.currentPosition.toFloat() / duration.coerceAtLeast(1L)).coerceIn(0f, 1f)
                                            gestureOverlayVisible = true
                                            controlsVisible = true
                                        }
                                        pressed.forEach { it.consume() }
                                        continue
                                    }
                                    if (pinching && pressed.isEmpty()) break
                                    if (pinching) continue
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) break
                                    val dy = change.position.y - change.previousPosition.y
                                    totalDy += dy
                                    if (!dragging && kotlin.math.abs(totalDy) > 12f) {
                                        dragging = true
                                        gestureOverlayVisible = true
                                        controlsVisible = true
                                    }
                                    if (dragging) {
                                        change.consume()
                                        val fraction = (-totalDy / size.height.toFloat()).coerceIn(-1f, 1f)
                                        if (playbackCardsSwipeZone && totalDy < -12f) {
                                            showPlaybackModeCards = true
                                            gestureOverlayVisible = false
                                            controlsVisible = true
                                        } else if (centerZone) {
                                            val action = PlaybackSurfaceGesturePolicy.verticalRelease(
                                                down.position.x, size.width.toFloat(), totalDy,
                                                size.height.toFloat(), isFullscreen, pipEnabled
                                            )
                                            gestureIcon = when (action) {
                                                PlaybackSurfaceGesture.ENTER_FULLSCREEN -> Icons.Default.Fullscreen
                                                PlaybackSurfaceGesture.EXIT_FULLSCREEN -> Icons.Default.FullscreenExit
                                                PlaybackSurfaceGesture.ENTER_PIP -> Icons.Default.PictureInPictureAlt
                                                else -> if (totalDy < 0f) Icons.Default.Fullscreen
                                                    else if (isFullscreen) Icons.Default.FullscreenExit
                                                    else Icons.Default.PictureInPictureAlt
                                            }
                                            gestureValue = (kotlin.math.abs(totalDy) / (size.height * .30f)).coerceIn(0f, 1f)
                                        } else if (rightSide) {
                                            val value = (startVolume + fraction * maxVolume).toInt().coerceIn(0, maxVolume)
                                            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, value, 0)
                                            gestureIcon = if (value == 0) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp
                                            gestureValue = value / maxVolume.toFloat()
                                        } else {
                                            val value = (startBrightness + fraction).coerceIn(.01f, 1f)
                                            activity?.window?.attributes = activity.window.attributes.apply { screenBrightness = value }
                                            gestureIcon = Icons.Default.Brightness6
                                            gestureValue = value
                                        }
                                    }
                                }
                                if (playbackCardsSwipeZone && dragging &&
                                    floatingCardsMode != "Off"
                                ) {
                                    showPlaybackModeCards = totalDy < -(size.height * .08f)
                                    controlsVisible = true
                                    gestureOverlayVisible = false
                                } else if (centerZone && dragging) {
                                    when (PlaybackSurfaceGesturePolicy.verticalRelease(
                                        down.position.x, size.width.toFloat(), totalDy,
                                        size.height.toFloat(), isFullscreen, pipEnabled
                                    )) {
                                        PlaybackSurfaceGesture.ENTER_FULLSCREEN -> {
                                            isFullscreen = true
                                            gestureIcon = Icons.Default.Fullscreen
                                            gestureValue = 1f
                                            gestureOverlayVisible = true
                                        }
                                        PlaybackSurfaceGesture.EXIT_FULLSCREEN -> {
                                            isFullscreen = false
                                            gestureIcon = Icons.Default.FullscreenExit
                                            gestureValue = 1f
                                            gestureOverlayVisible = true
                                        }
                                        PlaybackSurfaceGesture.ENTER_PIP -> {
                                            if (pipEnabled) {
                                                gestureIcon = Icons.Default.PictureInPictureAlt
                                                gestureValue = 1f
                                                gestureOverlayVisible = true
                                                onEnterPip()
                                            }
                                        }
                                        else -> gestureOverlayVisible = false
                                    }
                                } else {
                                    gestureOverlayVisible = false
                                }
                            }
                        }
                )
            }

            if (holdFastForwardActive && !inPictureInPicture) {
                Surface(
                    color = Color.Black.copy(alpha = .78f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.align(Alignment.CenterEnd)
                        .padding(end = 18.dp)
                        .zIndex(60f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.FastForward, null, tint = TubeDeckAccentCyan)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Fast forward ${playbackSpeedLabel(holdFastForwardSpeed)}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = showPlaybackModeCards && !inPictureInPicture,
                enter = if (LocalDeckVisuals.current.motion) slideInVertically(initialOffsetY = { it }) + fadeIn() else EnterTransition.None,
                exit = if (LocalDeckVisuals.current.motion) slideOutVertically(targetOffsetY = { it }) + fadeOut() else ExitTransition.None,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(
                        start = 10.dp,
                        end = 10.dp,
                        bottom = if (compactPortrait) 70.dp else 78.dp
                    )
                    .pointerInput(showPlaybackModeCards) {
                        var downwardDrag = 0f
                        detectVerticalDragGestures(
                            onDragStart = { downwardDrag = 0f },
                            onVerticalDrag = { change, dragAmount ->
                                downwardDrag = (downwardDrag + dragAmount).coerceAtLeast(0f)
                                if (downwardDrag > 24f) change.consume()
                            },
                            onDragEnd = {
                                if (downwardDrag > 72f) {
                                    showPlaybackModeCards = false
                                    cardsDismissedThisVideo = true
                                    controlsVisible = true
                                }
                                downwardDrag = 0f
                            },
                            onDragCancel = { downwardDrag = 0f }
                        )
                    }
                    .zIndex(80f)
            ) {
                val currentVideoId = YoutubeUrls.videoId(media.mediaUri).orEmpty()
                PlaybackContinuationCards(
                    episodesLoading = continuationEpisodesLoading,
                    currentVideoId = currentVideoId,
                    relatedVideos = shelfRelated,
                    creatorLinks = creatorDescriptionLinks,
                    onCreatorLink = { link ->
                        if (link.kind == CreatorLinksPolicy.Kind.VIDEO &&
                            link.videoId != null
                        ) {
                            onPlayRelated?.invoke(
                                OfflineMedia(
                                    id = "creator-link-${link.videoId}-${System.nanoTime()}",
                                    title = "Creator-linked video",
                                    videoId = link.videoId,
                                    thumbnailUrl = "https://i.ytimg.com/vi/${link.videoId}/hqdefault.jpg",
                                    mediaUri = link.url
                                )
                            )
                        } else {
                            runCatching {
                                context.startActivity(
                                    android.content.Intent(
                                        android.content.Intent.ACTION_VIEW, Uri.parse(link.url)
                                    )
                                )
                            }.onFailure {
                                Toast.makeText(context, "Could not open creator link", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    episodeShelf = continuationEpisodeShelf,
                    showRelevantShelf = showRelevantShelf,
                    showEpisodesShelf = showEpisodesShelf,
                    relatedLoading = fallbackRecommendationsLoading,
                    relatedError = fallbackRecommendationsError,
                    firstFocus = tvCardsFocus,
                    allowAnimatedPreviews = FocusAnimatedThumbs.eligible(
                        requested = animatedCardPreviews,
                        lowResourceMode = resourceLimits.constrained,
                        pictureInPicture = inPictureInPicture,
                        blackout = com.drivedeck.tubedeck.data.repository.TubeDeckRepository.get(context)
                            .screenBlackoutEnabled.collectAsState().value,
                        sdk = android.os.Build.VERSION.SDK_INT,
                        metered = !FocusAnimatedThumbs.onUnmeteredNetwork(context)
                    ),
                    onClose = {
                        showPlaybackModeCards = false
                        cardsDismissedThisVideo = true
                        tvPendingControlFocus = true
                    },
                    onRetry = {
                        fallbackRecommendationsAttempted = false
                        fallbackRecommendationsError = false
                        recommendationRetry++
                    },
                    onPlayMedia = { selected ->
                        showPlaybackModeCards = false
                        cardsDismissedThisVideo = true
                        onPlayRelated?.invoke(selected)
                    }
                )
            }

            if (continuationModeHint != null && controlsVisible && !showPlaybackModeCards) {
                continuationModeHint?.let { hint ->
                    Surface(
                        color = Color.Black.copy(alpha = .82f),
                        shape = RoundedCornerShape(10.dp),
                        tonalElevation = 4.dp,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(
                                start = 18.dp,
                                bottom = if (compactPortrait) 116.dp else 110.dp
                            )
                            .zIndex(90f)
                    ) {
                        Text(
                            hint,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            if ((isPreparing || !firstFrameRendered || isBuffering || playbackRecoveryActive) &&
                resolveError == null && !inPictureInPicture) {
                // Spinner and visible Play/Pause share the same safeDrawing
                // coordinate space, center offset and control diameter. A
                // fullscreen Box alone is not enough on asymmetric TV/landscape
                // navigation-bar insets: it would center on the raw window.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .zIndex(50f),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = .68f),
                        shape = CircleShape,
                        tonalElevation = 8.dp,
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .offset(y = centerPlayYOffset)
                            .size(centerControlDiameter)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                modifier = Modifier.fillMaxSize(),
                                strokeWidth = if (compactPortrait) 4.dp else 5.dp,
                                color = TubeDeckAccentCyan,
                                trackColor = Color.White.copy(alpha = .26f)
                            )
                        }
                    }
                }
            }

            if (gestureOverlayVisible) {
                Surface(
                    color = Color.Black.copy(alpha = .78f),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.align(Alignment.Center).width(180.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(22.dp)) {
                        Icon(gestureIcon, null, tint = TubeDeckAccentCyan, modifier = Modifier.size(52.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            when (gestureIcon) {
                                Icons.Default.Brightness6 -> "Brightness"
                                Icons.Default.FastForward -> "Forward"
                                Icons.Default.FastRewind -> "Rewind"
                                Icons.Default.PlayArrow -> "Playing"
                                Icons.Default.Pause -> "Paused"
                                Icons.Default.Fullscreen -> "Fullscreen"
                                Icons.Default.FullscreenExit -> "Mini player"
                                Icons.Default.PictureInPictureAlt -> "Picture in Picture"
                                else -> "Volume"
                            },
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { gestureValue },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
                        )
                    }
                }
            }

            FadeVisibility(visible = controlsVisible && !inPictureInPicture) {
                Box(
                    Modifier.fillMaxSize()
                        .onFocusChanged { tvControlsFocused = it.hasFocus }
                        .then(when(ThemePlayerIdentities.shell(playerTheme.name, resourceLimits.constrained || LocalDeckVisuals.current.performance == "Performance")) {
                            WatchShell.FLAT -> Modifier.background(Color.Black.copy(alpha=controlScrim * .45f))
                            WatchShell.GRADIENT -> Modifier.background(Brush.verticalGradient(listOf(Color.Black.copy(alpha=controlScrim),Color.Transparent,Color.Black.copy(alpha=(controlScrim+.24f).coerceAtMost(.85f)))))
                            WatchShell.EDGE -> Modifier.background(Brush.verticalGradient(listOf(Color.Black.copy(alpha=.8f),Color.Transparent,Color.Transparent,Color.Black.copy(alpha=.85f))))
                        })
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    Row(
                        Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                when {
                                    isFullscreen -> isFullscreen = false
                                    onNavigateBack != null -> onNavigateBack()
                                    else -> { liveDubEngine.stop(); exoPlayer.pause(); onClose() }
                                }
                            },
                            modifier = Modifier.focusRequester(tvTopBackFocus).tvInputHighlight(CircleShape)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                        }
                        Column(Modifier.weight(1f).padding(horizontal = 4.dp)) {
                            Text(media.title, color = Color.White, fontFamily=playerTheme.fontFamily, fontSize=playerIdentity.titleSp.sp, fontWeight = FontWeight.Bold, maxLines = if(compactPortrait)1 else playerIdentity.titleLines, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${if (autoQuality) "Auto • ${selectedHeight}p" else qualityLabel} • ${playbackSpeed}x • ${resizeModeLabel(resizeMode)}${if (liveDubEnabled) " • Dub ${LiveDubLanguages.label(dubTargetCode)}" else ""}",
                                color = Color.White.copy(alpha = .72f),
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(Modifier.weight(1.5f).horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = ::rotatePlayer, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Default.ScreenRotation, "Rotate portrait/landscape", tint = Color.White)
                        }
                        if (!compactPortrait) {
                            IconButton(onClick = {
                                if (pipEnabled) {
                                    isFullscreen = false
                                    activity?.let { setFullscreen(it, false) }
                                    onEnterPip()
                                } else {
                                    Toast.makeText(context, "PiP is disabled in Settings", Toast.LENGTH_SHORT).show()
                                }
                            }) { Icon(Icons.Default.PictureInPictureAlt, "Picture in picture", tint = Color.White) }
                        }
                        GoogleAccountButton(account = googleAccount, onClick = onGoogleAccountClick)
                        IconButton(onClick = { if(playerTheme.name == "NOVA") novaTools = "Actions" else showQuickActions = true }, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Default.MoreVert, "Video actions", tint = Color.White, modifier = Modifier.size(21.dp))
                        }
                        if (carHeadUnit) {
                            IconButton(onClick = ::openXyAutoEq, modifier = Modifier.size(44.dp)) {
                                Icon(Icons.Default.Equalizer, "XY AUTO sound EQ", tint = Color.White,
                                    modifier = Modifier.size(24.dp))
                            }
                            IconButton(onClick = ::chooseManualXyEq, modifier = Modifier.size(40.dp)) {
                                Icon(Icons.Default.Link, "Choose manual XY AUTO EQ shortcut",
                                    tint = Color.White, modifier = Modifier.size(21.dp))
                            }
                            IconButton(onClick = ::openXyCarSettings, modifier = Modifier.size(40.dp)) {
                                Icon(Icons.Default.DirectionsCar, "Open original XY AUTO Car Settings",
                                    tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                        }
                        IconButton(onClick = { showSettings = true }, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Default.Settings, "Player settings", tint = Color.White, modifier = Modifier.size(21.dp))
                        }
                        }
                        BlackoutEyeButton(onClick = {
                            com.drivedeck.tubedeck.data.repository.TubeDeckRepository.get(context).enableScreenBlackout()
                            controlsVisible = false
                        })
                    }

                    if (!hasCompanion && (onDownloadVideo != null || onDownloadPlaylist != null)) {
                        Box(
                            modifier = Modifier.align(Alignment.TopEnd).padding(top = 74.dp, end = 8.dp)
                        ) {
                            DownloadActionStrip(onDownloadVideo, onDownloadPlaylist)
                        }
                    }

                    if (firstFrameRendered && !dockTransport && (!isDesktopWatch || tvNavigation)) {
                        val currentVideoId = YoutubeUrls.videoId(media.mediaUri).orEmpty()
                        val suggestedNext = resolved?.relatedVideos
                            ?.firstOrNull { it.videoId.isNotBlank() && it.videoId != currentVideoId }

                        Row(
                            Modifier.align(Alignment.Center)
                                .offset(y = centerPlayYOffset),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(if (compactPortrait) 12.dp else 20.dp)
                        ) {
                            IconButton(
                                onClick = { onPreviousItem?.invoke() },
                                enabled = onPreviousItem != null,
                                modifier = Modifier.size(if (compactPortrait) 44.dp else 50.dp).tvInputHighlight(CircleShape)
                            ) {
                                Icon(
                                    Icons.Default.SkipPrevious,
                                    "Previous video",
                                    tint = if (onPreviousItem != null) Color.White else Color.White.copy(alpha = .28f),
                                    modifier = Modifier.size(if (compactPortrait) 34.dp else 40.dp)
                                )
                            }

                            Surface(
                                onClick = { if (isPlaying) exoPlayer.pause() else exoPlayer.play() },
                                shape = transportShape,
                                color = transportColor,
                                modifier = Modifier.focusRequester(tvPlayPauseFocus).size(centerControlDiameter).tvInputHighlight(transportShape)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        "Play/Pause",
                                        tint = bestReadableText(transportColor),
                                        modifier = Modifier.size(if (compactPortrait) 30.dp else 34.dp)
                                    )
                                }
                            }

                            val nextEnabled = sharedNextAction != null
                            IconButton(
                                onClick = { dispatchNextKey() },
                                enabled = nextEnabled,
                                modifier = Modifier.size(if (compactPortrait) 44.dp else 50.dp).tvInputHighlight(CircleShape)
                            ) {
                                Icon(
                                    Icons.Default.SkipNext,
                                    "Next video",
                                    tint = if (nextEnabled) Color.White else Color.White.copy(alpha = .28f),
                                    modifier = Modifier.size(if (compactPortrait) 34.dp else 40.dp)
                                )
                            }
                        }
                    }

                    Column(
                        Modifier.fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .then(if (compactPortrait || (isDesktopWatch && !isFullscreen)) Modifier else Modifier.windowInsetsPadding(WindowInsets.navigationBars))
                            .padding(horizontal = playerIdentity.dockInset.dp, vertical = 1.dp)
                            .clip(RoundedCornerShape(if(playerTheme.name=="NOVA") LocalNovaDesign.current.layout.radius.dp else playerIdentity.dockRadius.dp))
                            .background(Color.Black.copy(alpha=if(playerTheme.name=="NOVA" && LocalNovaDesign.current.layout.name=="Lite") .82f else playerIdentity.dockOpacity))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        if(playerTheme.name=="NOVA" && LocalNovaDesign.current.layout.name!="Lite") Row(Modifier.fillMaxWidth().padding(horizontal=5.dp),verticalAlignment=Alignment.CenterVertically) {
                            Text("N / TRANSPORT",color=Color.White,fontFamily=FontFamily.Monospace,fontSize=10.sp,modifier=Modifier.weight(1f))
                            TextButton(onClick={novaTools="Chapters"},contentPadding=PaddingValues(2.dp)){Text("Chapters",fontSize=11.sp,color=Color.White)}
                            TextButton(onClick={novaTools="Notes"},contentPadding=PaddingValues(2.dp)){Text("Notes",fontSize=11.sp,color=Color.White)}
                        }
                        // Keep only frequent playback controls beside the seek bar. Playback speed,
                        // dubbing and Equalizer live under the top-right Player settings gear.
                        @Composable fun SeekSection() {
                        resolved?.chapters
                            ?.lastOrNull { it.startTimeSeconds * 1_000L <= currentPosition }
                            ?.title
                            ?.takeIf { it.isNotBlank() }
                            ?.let { chapterTitle ->
                                Text(
                                    chapterTitle,
                                    color = Color.White.copy(alpha = .82f),
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                        scrubFraction?.let { fraction ->
                            SeekPreviewThumbnail(
                                fraction = fraction,
                                durationMs = duration,
                                storyboard = resolved?.previewStoryboard,
                                chapters = resolved?.chapters.orEmpty(),
                                fallbackThumbnailUrl = media.thumbnailUrl.ifBlank {
                                    YoutubeUrls.videoId(media.mediaUri)?.let { "https://i.ytimg.com/vi/$it/hqdefault.jpg" }.orEmpty()
                                }
                            )
                        }
                        CompactSeekBar(
                            bufferedProgress = if (duration > 0L) (exoPlayer.bufferedPosition.toFloat() / duration).coerceIn(0f, 1f) else 0f,
                            progress = scrubFraction
                                ?: if (duration > 0) (currentPosition.toFloat() / duration).coerceIn(0f, 1f) else 0f,
                            chapterFractions = resolved?.chapters.orEmpty()
                                .mapNotNull { chapter ->
                                    if (duration <= 0L) null
                                    else (chapter.startTimeSeconds * 1000f / duration.toFloat()).coerceIn(0f, 1f)
                                },
                            sponsorRanges = sponsorSegments.mapNotNull { segment ->
                                if (duration <= 0L) null
                                else Pair(
                                    (segment.startTime * 1000f / duration.toFloat()).coerceIn(0f, 1f),
                                    (segment.endTime * 1000f / duration.toFloat()).coerceIn(0f, 1f)
                                )
                            },
                            onScrubChange = { scrubFraction = it },
                            onSeekFinished = { fraction ->
                                exoPlayer.seekTo((fraction * duration).toLong())
                                scrubFraction = null
                            }
                        )
                        }
                        if (isDesktopWatch || playerIdentity.seekFirst) SeekSection()
                        if (!isDesktopWatch && !dockTransport) Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(formatDuration(currentPosition), color = Color.White, fontSize = 9.sp)
                            Spacer(Modifier.weight(1f))
                            Text(formatDuration(duration), color = Color.White.copy(alpha = .75f), fontSize = 9.sp)
                        }
                        if(dockTransport) Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(3.dp)) {
                            IconButton(onClick={onPreviousItem?.invoke()},enabled=onPreviousItem!=null,modifier=Modifier.size(controllerHeight)){Icon(Icons.Default.SkipPrevious,"Previous video",tint=Color.White)}
                            Surface(onClick={if(isPlaying)exoPlayer.pause() else exoPlayer.play();controlsVisible=true},shape=transportShape,color=transportColor,modifier=Modifier.focusRequester(tvPlayPauseFocus).size(controllerHeight).tvInputHighlight(transportShape)) {
                                Box(contentAlignment=Alignment.Center){Icon(if(isPlaying)Icons.Default.Pause else Icons.Default.PlayArrow,"Play/Pause",tint=bestReadableText(transportColor),modifier=Modifier.size(controllerIconSize))}
                            }
                            IconButton(onClick={dispatchNextKey()},enabled=sharedNextAction!=null,modifier=Modifier.size(controllerHeight)){Icon(Icons.Default.SkipNext,"Next video",tint=Color.White)}
                            Column(Modifier.weight(1f)) {
                                if(!compactPortrait && playerIdentity.label.isNotBlank())Text(playerIdentity.label,color=TubeDeckAccentCyan,fontSize=9.sp,maxLines=1)
                                Text("${formatDuration(currentPosition)} / ${formatDuration(duration)}",color=Color.White,fontSize=11.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                            }
                        }
                        if (isDesktopWatch && !tvNavigation) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play(); controlsVisible = true }, modifier = Modifier.size(40.dp).focusRequester(tvPlayPauseFocus)) {
                                    Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, "Play/Pause", tint = Color.White)
                                }
                                if (desktopControlWidth >= 270.dp) IconButton(onClick = { dispatchNextKey() }, enabled = sharedNextAction != null, modifier = Modifier.size(36.dp)) {
                                    Icon(Icons.Default.SkipNext, "Next video", tint = Color.White.copy(alpha = if (sharedNextAction != null) 1f else .4f))
                                }
                                Text("${formatDuration(currentPosition)} / ${formatDuration(duration)}", color = Color.White, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                if (desktopControlWidth >= 290.dp) IconButton(onClick = { captionsEnabled = !captionsEnabled; controlsVisible = true }, enabled = hasCaptions, modifier = Modifier.size(36.dp)) {
                                    Icon(Icons.Default.ClosedCaption, "Captions", tint = if (captionsEnabled) Color(0xFFFF0033) else Color.White.copy(alpha = if (hasCaptions) 1f else .4f))
                                }
                                IconButton(onClick = { showSettings = true; controlsVisible = true }, modifier = Modifier.size(36.dp)) { Icon(Icons.Default.Settings, "Player settings", tint = Color.White) }
                                IconButton(onClick = { desktopExtraControls = !desktopExtraControls; controlsVisible = true }, modifier = Modifier.size(36.dp)) { Icon(Icons.Default.MoreVert, "Additional player controls", tint = Color.White) }
                                if (canUseNativeTheater && !isFullscreen && playerWidth >= 330.dp && split) IconButton(onClick = { nativeTheater = !nativeTheater; saveWatchLayout(); controlsVisible = true }, modifier = Modifier.size(36.dp)) { Icon(Icons.Default.PlaylistPlay, "Theater view", tint = Color.White) }
                                IconButton(onClick = { isFullscreen = !isFullscreen; controlsVisible = true }, modifier = Modifier.size(40.dp)) { Icon(if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen, "Toggle fullscreen", tint = Color.White) }
                            }
                        }
                        if (!isDesktopWatch || tvNavigation || desktopExtraControls) Box(Modifier.fillMaxWidth()) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(
                                    controllerGap,
                                    Alignment.CenterHorizontally
                                )
                            ) {
                                if (isDesktopWatch && tvNavigation) {
                                    IconButton(onClick = { if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play(); controlsVisible = true }, modifier = Modifier.size(controllerHeight)) {
                                        Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, "Play/Pause", tint = Color.White, modifier = Modifier.size(controllerIconSize))
                                    }
                                    IconButton(onClick = { dispatchNextKey() }, enabled = sharedNextAction != null, modifier = Modifier.size(controllerHeight)) {
                                        Icon(Icons.Default.SkipNext, "Next video", tint = Color.White.copy(alpha = if (sharedNextAction != null) 1f else .4f), modifier = Modifier.size(controllerIconSize))
                                    }
                                    Text("${formatDuration(currentPosition)} / ${formatDuration(duration)}", color = Color.White, fontSize = 11.sp, maxLines = 1)
                                    IconButton(onClick = { showSettings = true; controlsVisible = true }, modifier = Modifier.size(controllerHeight)) {
                                        Icon(Icons.Default.Settings, "Player settings", tint = Color.White, modifier = Modifier.size(controllerIconSize))
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        val nextMode = when (playbackContinuationMode) {
                                            PlaybackContinuationMode.LOOP_CURRENT -> PlaybackContinuationMode.AUTO_NEXT
                                            PlaybackContinuationMode.AUTO_NEXT -> PlaybackContinuationMode.EPISODES
                                            PlaybackContinuationMode.EPISODES -> PlaybackContinuationMode.LOOP_CURRENT
                                        }
                                        onPlaybackContinuationModeChanged(nextMode)
                                        continuationModeHint = when (nextMode) {
                                            PlaybackContinuationMode.LOOP_CURRENT -> "Loop · repeat the current video"
                                            PlaybackContinuationMode.AUTO_NEXT -> "Auto play · play the next relevant video"
                                            PlaybackContinuationMode.EPISODES -> "Episode next · continue with the next detected episode"
                                        }
                                        controlsVisible = true
                                    },
                                    modifier = Modifier.size(controllerHeight)
                                ) {
                                    Icon(
                                        imageVector = when (playbackContinuationMode) {
                                            PlaybackContinuationMode.LOOP_CURRENT -> Icons.Default.Repeat
                                            PlaybackContinuationMode.AUTO_NEXT -> Icons.Default.SkipNext
                                            PlaybackContinuationMode.EPISODES -> Icons.Default.PlaylistPlay
                                        },
                                        contentDescription = "Playback continuation: ${playbackContinuationMode.label}. Tap to change mode.",
                                        tint = TubeDeckAccentCyan,
                                        modifier = Modifier.size(controllerIconSize)
                                    )
                                }

                                Box {
                                    TextButton(
                                        onClick = {
                                            showQualityMenu = true
                                            controlsVisible = true
                                        },
                                        modifier = Modifier.height(controllerHeight),
                                        contentPadding = PaddingValues(horizontal = (7f * controllerScale).dp, vertical = 0.dp)
                                    ) {
                                        Text(
                                            GlobalVideoQuality.label(appliedQualityPreference),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = controllerFontSize
                                        )
                                        Icon(
                                            Icons.Default.ArrowDropDown,
                                            "Video quality",
                                            tint = Color.White,
                                            modifier = Modifier.size((17f * controllerScale).dp)
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = showQualityMenu,
                                        onDismissRequest = { showQualityMenu = false }
                                    ) {
                                        GlobalVideoQuality.options.forEach { choice ->
                                            DropdownMenuItem(text = { Text(GlobalVideoQuality.display(choice)) },
                                                trailingIcon = { if (GlobalVideoQuality.height(choice) == appliedQualityPreference) Icon(Icons.Default.Check, "Selected") },
                                                onClick = { showQualityMenu = false; switchQuality(GlobalVideoQuality.height(choice)) })
                                        }
                                    }
                                }

                                Box {
                                    IconButton(
                                        onClick = {
                                            showCaptionMenu = true
                                            controlsVisible = true
                                        },
                                        enabled = hasCaptions || youtubeVideo,
                                        modifier = Modifier.size(controllerHeight)
                                    ) {
                                        Icon(
                                            Icons.Default.ClosedCaption,
                                            if (hasCaptions) "Caption language" else "Captions unavailable",
                                            tint = when {
                                                !hasCaptions -> Color.White.copy(alpha = .28f)
                                                captionsEnabled -> TubeDeckAccentCyan
                                                else -> Color.White
                                            },
                                            modifier = Modifier.size(controllerIconSize)
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = showCaptionMenu,
                                        onDismissRequest = { showCaptionMenu = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    if (!captionsEnabled) {
                                                        Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                                                        Spacer(Modifier.width(6.dp))
                                                    }
                                                    Text("Off")
                                                }
                                            },
                                            onClick = {
                                                showCaptionMenu = false
                                                captionsEnabled = false
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    if (captionsEnabled && captionLanguageTag == "auto") {
                                                        Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                                                        Spacer(Modifier.width(6.dp))
                                                    }
                                                    Text("Auto")
                                                }
                                            },
                                            onClick = {
                                                showCaptionMenu = false
                                                captionLanguageTag = "auto"
                                                captionsEnabled = true
                                            }
                                        )
                                        listOf("en" to "English", "ur" to "Urdu").forEach { (tag, label) ->
                                            val selectedTrack = resolved?.subtitles.orEmpty().firstOrNull {
                                                it.languageTag.substringBefore('-').equals(tag, ignoreCase = true)
                                            }
                                            DropdownMenuItem(
                                                text = {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        if (
                                                            captionsEnabled &&
                                                            captionLanguageTag.substringBefore('-')
                                                                .equals(tag, ignoreCase = true)
                                                        ) {
                                                            Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                                                            Spacer(Modifier.width(6.dp))
                                                        }
                                                        Text(
                                                            when {
                                                                pendingCaptionLanguage == tag && captionTrackFetchInProgress ->
                                                                    label + " • Loading…"
                                                                selectedTrack?.autoGenerated == true ->
                                                                    label + " • Auto-translated"
                                                                else -> label
                                                            }
                                                        )
                                                    }
                                                },
                                                enabled = !captionTrackFetchInProgress || pendingCaptionLanguage == tag,
                                                onClick = {
                                                    showCaptionMenu = false
                                                    selectCaptionLanguage(tag)
                                                }
                                            )
                                        }
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        resizeMode = nextResizeMode(resizeMode)
                                        controlsVisible = true
                                    },
                                    modifier = Modifier.height(controllerHeight),
                                    contentPadding = PaddingValues(horizontal = (7f * controllerScale).dp, vertical = 0.dp)
                                ) {
                                    Icon(
                                        Icons.Default.AspectRatio,
                                        "Video size",
                                        tint = Color.White,
                                        modifier = Modifier.size((17f * controllerScale).dp)
                                    )
                                    Spacer(Modifier.width(controllerGap))
                                    Text(
                                        resizeModeLabel(resizeMode),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = controllerFontSize
                                    )
                                }

                                if (floatingCardsMode != "Off") {
                                    IconButton(
                                        onClick = {
                                            showPlaybackModeCards = true
                                            controlsVisible = true
                                        },
                                        modifier = Modifier.size(controllerHeight)
                                            .tvInputHighlight(RoundedCornerShape(8.dp))
                                    ) {
                                        Icon(
                                            Icons.Default.VideoLibrary,
                                            "More video cards",
                                            tint = TubeDeckAccentCyan,
                                            modifier = Modifier.size(controllerIconSize)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { if(playerTheme.name == "NOVA") novaTools = "Notes" else showBookmarks = true; controlsVisible = true },
                                    modifier = Modifier.size(controllerHeight)
                                        .tvInputHighlight(RoundedCornerShape(8.dp))
                                ) {
                                    Icon(
                                        Icons.Default.BookmarkAdd,
                                        if(playerTheme.name == "NOVA") "NOVA watch tools and notes" else "Bookmark current video moment",
                                        tint = Color.White,
                                        modifier = Modifier.size(controllerIconSize)
                                    )
                                }

                                // Separate from fullscreen: an actual toggle with a
                                // selected state and accessible remote-control label.
                                IconToggleButton(
                                    checked = forcePortrait,
                                    onCheckedChange = {
                                        onForcePortraitChange(it)
                                        controlsVisible = true
                                    },
                                    modifier = Modifier.size(controllerHeight)
                                        .tvInputHighlight(RoundedCornerShape(8.dp))
                                ) {
                                    Icon(
                                        if (forcePortrait) Icons.Default.StayCurrentPortrait
                                            else Icons.Default.ScreenRotation,
                                        if (forcePortrait) "Force portrait enabled" else "Force portrait disabled",
                                        tint = if (forcePortrait) TubeDeckAccentCyan else Color.White,
                                        modifier = Modifier.size(controllerIconSize)
                                    )
                                }
                                if (canUseNativeTheater && !isFullscreen) {
                                    IconToggleButton(checked = nativeTheater, onCheckedChange = {
                                        nativeTheater = it; saveWatchLayout(); controlsVisible = true
                                    }, modifier = Modifier.size(controllerHeight).tvInputHighlight(RoundedCornerShape(8.dp))) {
                                        Icon(Icons.Default.PlaylistPlay, if (nativeTheater) "Standard view" else "Theater view",
                                            tint = if (nativeTheater) TubeDeckAccentCyan else Color.White,
                                            modifier = Modifier.size(controllerIconSize))
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        isFullscreen = !isFullscreen
                                        controlsVisible = true
                                    },
                                    modifier = Modifier.size(controllerHeight)
                                ) {
                                    Icon(
                                        if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                        if (isFullscreen) "Exit fullscreen" else "Enter fullscreen",
                                        tint = Color.White,
                                        modifier = Modifier.size(controllerIconSize)
                                    )
                                }
                            }
                        }
                        if (!isDesktopWatch && !playerIdentity.seekFirst) SeekSection()
                    }
                }
            }

            // The permanent bottom-right blackout eye was distracting on every
            // video and duplicated the fading eye in the lower control bar.
            // Keep the prominent top-bar eye visible only with controls. During blackout the
            // opaque PlaybackBlackoutHost owns the screen and any tap restores it.

            // OEM sound EQ remains available even when player controls auto-hide.
            // The safeDrawing parent keeps this shortcut clear of the camera cutout.
            if (carHeadUnit && !inPictureInPicture && !controlsVisible) {
                // Always show two distinct, notch-safe shortcuts. The second is
                // user-controlled manual linking, even if autodetection succeeded
                // but opened the wrong settings screen on this 8227L firmware.
                Column(
                    modifier = Modifier.align(Alignment.CenterEnd)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(end = 10.dp)
                        .zIndex(55f),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SmallFloatingActionButton(
                        onClick = ::openXyAutoEq,
                        modifier = Modifier.size(48.dp),
                        containerColor = TubeDeckSurface,
                        contentColor = TubeDeckAccentCyan
                    ) { Icon(Icons.Default.Equalizer, "Open XY AUTO sound equalizer") }
                    SmallFloatingActionButton(
                        onClick = ::chooseManualXyEq,
                        modifier = Modifier.size(48.dp),
                        containerColor = TubeDeckSurface,
                        contentColor = TubeDeckTextPrimary
                    ) { Icon(Icons.Default.Link, "Manually link XY AUTO EQ or Car Settings") }
                    SmallFloatingActionButton(
                        onClick = ::openXyCarSettings,
                        modifier = Modifier.size(48.dp),
                        containerColor = TubeDeckSurface,
                        contentColor = TubeDeckTextPrimary
                    ) { Icon(Icons.Default.DirectionsCar, "Open XY AUTO Car Settings") }
                }
            }

            if (resolveError != null) {
                val advice = PlaybackErrorAdvisor.analyze(resolveError.orEmpty())
                Surface(
                    color = Color.Black.copy(alpha = .92f),
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.ErrorOutline, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(42.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Native stream unavailable", color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text(advice.message, color = Color.White.copy(alpha = .95f), fontSize = 13.sp)
                        Spacer(Modifier.height(5.dp))
                        Text(advice.suggestion, color = Color.White.copy(alpha = .8f), fontSize = 11.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(resolveError.orEmpty().take(180), color = Color.White.copy(alpha = .55f), fontSize = 10.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = { manualRecoveryAttempts += 1 },
                                enabled = manualRecoveryAttempts < 3
                            ) { Text("Retry stream") }
                            TextButton(onClick = { showBookmarks = true }) { Text("Saved moments") }
                        }
                        Spacer(Modifier.height(12.dp))
                        if (YoutubeUrls.videoId(media.mediaUri) != null) {
                            Text("The web player may work for this video.", color = Color.White.copy(alpha = .8f), fontSize = 12.sp)
                            TextButton(onClick = onWebFallback) { Text("Open web player") }
                        }
                    }
                }
            }
        }

        if (desktopInfoBelowPlayer) {
            Column(Modifier.align(if (playlistOnLeft) Alignment.BottomEnd else Alignment.BottomStart)
                .width(playerWidth).height(desktopInfoHeight).background(if (ambientAllowed) ambientTint else TubeDeckBackground).padding(horizontal = 12.dp, vertical = 7.dp)) {
                Text(resolved?.title?.takeIf { it.isNotBlank() } ?: media.title, color = TubeDeckTextPrimary,
                    fontWeight = FontWeight.SemiBold, fontSize = 18.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val channel = resolved?.uploaderName.orEmpty()
                    if (channel.isNotBlank()) Text(channel, color = TubeDeckTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    val views = resolved?.viewCount ?: -1L
                    if (views >= 0L) Text("${DesktopLayoutPolicy.compactCount(views)} views", color = TubeDeckTextSecondary, fontSize = 12.sp)
                }
            }
        }
        if (hasCompanion) {
            val resizeTint = TubeDeckTextSecondary
            Box((if (split) Modifier.align(Alignment.TopStart)
                .offset(x = if (playlistOnLeft) companionWidth else playerWidth)
                .width(dividerSize).fillMaxHeight()
                .draggable(splitDrag, Orientation.Horizontal,
                    onDragStarted = { playerFraction = (playerWidth.value / maxWidth.value.coerceAtLeast(1f)).coerceIn(.50f, WatchPresentations.maxPlayerFraction(maxWidth.value)) },
                    onDragStopped = { saveWatchLayout() })
                else Modifier.align(Alignment.TopStart).offset(y = portraitPlayerHeight)
                    .height(dividerSize).fillMaxWidth()
                    .draggable(stackDrag, Orientation.Vertical,
                        onDragStarted = { stackedFraction = (portraitPlayerHeight.value / maxHeight.value.coerceAtLeast(1f)).coerceIn(.25f, .70f) },
                        onDragStopped = { saveWatchLayout() }))
                .background(TubeDeckSurfaceVariant).semantics { contentDescription = "Drag to resize player" },
                contentAlignment = Alignment.Center) {
                Box((if (split) Modifier.width(3.dp).height(36.dp) else Modifier.width(36.dp).height(3.dp))
                    .clip(RoundedCornerShape(4.dp)).background(resizeTint))
            }
            companionStateHolder.SaveableStateProvider("watch-panel") {
            PortraitCompanionPanel(
                media = media,
                displayTitle = resolved?.title?.takeIf { it.isNotBlank() } ?: media.title,
                showComments = showComments,
                commentsAvailable = youtubeVideo,
                onToggleComments = { showComments = !showComments },
                onEnterPip = {
                    if (pipEnabled) onEnterPip()
                    else Toast.makeText(context, "PiP is disabled in Settings", Toast.LENGTH_SHORT).show()
                },
                onDownloadVideo = onDownloadVideo,
                onDownloadPlaylist = onDownloadPlaylist,
                description = resolved?.description.orEmpty(),
                descriptionIsHtml = resolved?.descriptionIsHtml == true,
                uploaderName = resolved?.uploaderName.orEmpty(),
                viewCount = resolved?.viewCount ?: -1L,
                uploadDateText = resolved?.uploadDateText.orEmpty(),
                onNovaTools = { tab -> novaTools = tab; controlsVisible = true },
                onSeekDescriptionTimestamp = { seconds ->
                    exoPlayer.seekTo((seconds * 1_000L).coerceAtLeast(0L))
                    controlsVisible = true
                },
                relatedVideos = if (autoLoadUpNext && companionPlaybackReady) availableRelated
                    .filter { it.videoId != sourceVideoId && (!hideWatchedRecommendations || it.videoId !in playedVideoIds) }
                    .distinctBy { it.videoId } else emptyList(),
                playlistItems = playlistItems,
                playlistIndex = playlistIndex,
                onPlayPlaylistItem = onPlayPlaylistItem,
                autoLoadEpisodes = autoLoadEpisodes,
                autoLoadUpNext = autoLoadUpNext,
                sideBySideEpisodeFeeds = sideBySideEpisodeFeeds && isPortrait && !compactQueue,
                sharedEpisodeShelf = continuationEpisodeShelf,
                sharedEpisodesLoading = continuationEpisodesLoading,
                playbackReadyForCompanionLoads = companionPlaybackReady,
                onPlayRelated = onPlayRelated,
                presentation = watchPresentation,
                relatedLoading = fallbackRecommendationsLoading || desktopPageLoading,
                providerPaging = isDesktopWatch,
                providerCanLoadMore = isDesktopWatch && !desktopPageExhausted,
                providerPageError = desktopPageError,
                providerPageVersion = desktopPageVersion,
                onProviderPage = ::requestDesktopRelatedPage,
                onRetryRelated = {
                    fallbackRecommendationsAttempted = false
                    fallbackRecommendationsError = false
                    recommendationRetry++
                },
                onRetryEpisodes = { continuationEpisodesLoaded = false; episodeRetry++ },
                compactQueue = compactQueue,
                shortPanel = if (split) maxHeight < 420.dp else maxHeight - portraitPlayerHeight < 320.dp,
                sidePanel = split,
                titleShownBelowPlayer = desktopInfoBelowPlayer,
                theaterAvailable = canUseNativeTheater,
                theater = nativeTheater,
                onToggleTheater = { nativeTheater = !nativeTheater; saveWatchLayout() },
                playlistOnLeft = playlistOnLeft,
                onToggleSide = { playlistOnLeft = !playlistOnLeft; saveWatchLayout() },
                onToggleDensity = { compactQueue = !compactQueue; saveWatchLayout() },
                onResize = { fraction -> if (split) playerFraction = fraction else stackedFraction = fraction.coerceIn(.25f, .70f); saveWatchLayout() },
                onFullscreen = { isFullscreen = true; controlsVisible = true },
                ambientTint = if (ambientAllowed && ambientFrame != null) ambientTint else null,
                modifier = if (split) Modifier.align(if (playlistOnLeft) Alignment.CenterStart else Alignment.CenterEnd).width(companionWidth).fillMaxHeight()
                    else Modifier.align(Alignment.BottomCenter).fillMaxWidth().height((maxHeight - portraitPlayerHeight - dividerSize).coerceAtLeast(0.dp))
            )
            }
        }
    }

    if (showResumePrompt && savedResume != null) {
        AlertDialog(
            onDismissRequest = {
                showResumePrompt = false
                resumeStore.record(media.mediaUri, 0L)
                exoPlayer.play()
            },
            title = { Text("Resume previous video?") },
            text = {
                Text("You were watching this video at " +
                    formatDuration(savedResume.positionMs) +
                    ". Continue from this point, or start over?")
            },
            confirmButton = {
                TextButton(onClick = {
                    showResumePrompt = false
                    exoPlayer.seekTo(savedResume.positionMs)
                    exoPlayer.play()
                }) { Text("Resume") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showResumePrompt = false
                    resumeStore.record(media.mediaUri, 0L)
                    exoPlayer.seekTo(0L)
                    exoPlayer.play()
                }) { Text("Start over") }
            }
        )
    }

    if (novaTools != null && !inPictureInPicture && playerTheme.name == "NOVA") {
        val id=YoutubeUrls.videoId(media.mediaUri)
        val title=resolved?.title?.ifBlank { media.title } ?: media.title
        NovaWatchTools(videoKey=id ?: media.id, title=title, positionMs=currentPosition, chapters=resolved?.chapters.orEmpty(),
            video=id?.let { com.drivedeck.tubedeck.data.model.HomeVideo(it,title,media.mediaUri,media.thumbnailUrl,resolved?.uploaderName.orEmpty()) },
            initialTab=novaTools ?: "Notes", seek={ ms->exoPlayer.seekTo(ms.coerceIn(0L,duration.coerceAtLeast(0L))) },
            dismiss={novaTools=null},bookmarks={showBookmarks=true},download=onDownloadVideo,downloadPlaylist=onDownloadPlaylist,settings={showSettings=true},pip=if(pipEnabled) ({ onEnterPip() }) else null,audioOnly=onAudioOnly)
    }

    if (showBookmarks) {
        VideoBookmarksDialog(
            videoId = YoutubeUrls.videoId(media.mediaUri).orEmpty(),
            videoTitle = resolved?.title?.ifBlank { media.title } ?: media.title,
            currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L),
            onSeek = { ms -> exoPlayer.seekTo(ms.coerceIn(0L, duration.coerceAtLeast(0L))) },
            onDismiss = { showBookmarks = false }
        )
    }

    if (showQuickActions) {
        AlertDialog(
            onDismissRequest = { showQuickActions = false },
            title = { Text("Video actions") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(
                        onClick = {
                            showQuickActions = false
                            if (pipEnabled) onEnterPip()
                        },
                        enabled = pipEnabled,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PictureInPictureAlt, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Picture in Picture")
                    }
                    TextButton(
                        onClick = {
                            showQuickActions = false
                            onAudioOnly()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Headphones, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Audio only")
                    }
                    onDownloadVideo?.let { download ->
                        TextButton(
                            onClick = {
                                showQuickActions = false
                                download()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Download, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Download video")
                        }
                    }
                    onDownloadPlaylist?.let { downloadPlaylist ->
                        TextButton(
                            onClick = {
                                showQuickActions = false
                                downloadPlaylist()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PlaylistAdd, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Download playlist")
                        }
                    }
                    TextButton(
                        onClick = {
                            showQuickActions = false
                            showSettings = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Settings, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Player settings")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQuickActions = false }) { Text("Close") }
            }
        )
    }

    if (showXyEqSetup && !inPictureInPicture) {
        val detectedPanels = remember(showXyEqSetup, showAllEqApps) {
            XyAutoEqualizerLauncher.manualCandidates(context, showAllEqApps)
        }
        var currentLink by remember(showXyEqSetup) {
            mutableStateOf(if (setupForCarSettings)
                XyAutoEqualizerLauncher.configuredCarSettings(context)
                else XyAutoEqualizerLauncher.configuredComponent(context))
        }
        AlertDialog(
            onDismissRequest = { showXyEqSetup = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (setupForCarSettings) "Link Car Settings"
                        else "Link XY AUTO Equalizer", modifier = Modifier.weight(1f))
                    IconButton(onClick = { showXyEqSetup = false }) {
                        Icon(Icons.Default.Close, "Close manual EQ shortcut chooser")
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Choose your car's original Sound Settings screen, or " +
                        "select its Car Settings app and open Sound from there. " +
                        "Once linked, the EQ button uses the saved shortcut.")
                    if (currentLink.isNotBlank()) {
                        Text("Pinned: $currentLink", maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = TubeDeckTextSecondary)
                        OutlinedButton(onClick = {
                            if (setupForCarSettings)
                                XyAutoEqualizerLauncher.configureCarSettings(context, "")
                            else XyAutoEqualizerLauncher.configure(context, "")
                            currentLink = ""
                            Toast.makeText(context, "EQ shortcut reset. Choose a new one.",
                                Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.RestartAlt, "Clear shortcut")
                            Spacer(Modifier.width(5.dp))
                            Text("Reset saved EQ shortcut")
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Show all accessible apps", modifier = Modifier.weight(1f))
                        Switch(checked = showAllEqApps,
                            onCheckedChange = { showAllEqApps = it })
                    }
                    // Long vendor-app lists must scroll without hiding the X.
                    Column(
                        modifier = Modifier.heightIn(max = 290.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (detectedPanels.isEmpty()) {
                            Text("No exported settings launcher is visible to MyTube. " +
                                "The manufacturer may have hidden its internal sound panel.")
                        }
                        detectedPanels.forEach { panel ->
                            OutlinedButton(onClick = {
                                val opened = if (setupForCarSettings)
                                    XyAutoEqualizerLauncher.launchChosenCarSettings(context, panel.component)
                                    else XyAutoEqualizerLauncher.launchChosen(context, panel.component)
                                if (opened) {
                                    showXyEqSetup = false
                                } else {
                                    Toast.makeText(context,
                                        "This application cannot be opened by MyTube",
                                        Toast.LENGTH_LONG).show()
                                }
                            }, modifier = Modifier.fillMaxWidth()) {
                                Icon(if (panel.directSoundPanel) Icons.Default.Equalizer
                                    else Icons.Default.Settings, null)
                                Spacer(Modifier.width(6.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(panel.label, maxLines = 2,
                                        overflow = TextOverflow.Ellipsis)
                                    Text(if (panel.directSoundPanel) "Sound/EQ screen"
                                        else "Manual app shortcut", fontSize = 11.sp)
                                }
                                if (panel.component == currentLink) {
                                    Icon(Icons.Default.PushPin, "Currently pinned")
                                }
                            }
                        }
                    }
                    Text("Choose the manufacturer's original Car/Sound Settings app. " +
                        "The expanded list may also show unrelated apps, but " +
                        "MyTube never substitutes its own equalizer. A floating " +
                        "OEM window depends on XY AUTO firmware support.",
                        fontSize = 11.sp, color = TubeDeckTextSecondary)
                }
            },
            confirmButton = {
                TextButton(onClick = { showXyEqSetup = false }) { Text("Close") }
            }
        )
    }
    if (showSettings) {
        PlayerSettingsDialog(
            captionsEnabled = captionsEnabled,
            hasCaptions = hasCaptions,
            gestureEnabled = gestureEnabled,
            autoHideControls = autoHideControls,
            fullscreen = isFullscreen,
            forcePortrait = forcePortrait,
            qualityOptions = resolved?.options?.map { it.height }?.distinct()?.sortedDescending().orEmpty(),
            currentQuality = GlobalVideoQuality.label(appliedQualityPreference),
            autoQuality = appliedQualityPreference == 0,
            resizeMode = resizeMode,
            playbackSpeed = playbackSpeed,
            liveDubEnabled = liveDubEnabled,
            dubSourceCode = dubSourceCode,
            dubMethod = dubMethod,
            captionLanguageTag = captionLanguageTag,
            dubTargetCode = dubTargetCode,
            dubVoiceProfile = dubVoiceProfile,
            dubOriginalVolume = dubOriginalVolume,
            dubStatus = dubStatus,
            availableSubtitles = resolved?.subtitles.orEmpty(),
            onLiveDub = { liveDubEnabled = it },
            onDubMethod = { dubMethod = it },
            onCaptionLanguage = ::selectCaptionLanguage,
            onDubSource = { dubSourceCode = it },
            onDubTarget = { dubTargetCode = it },
            onDubVoiceProfile = { dubVoiceProfile = it; liveDubEngine.setVoiceProfile(it) },
            onDubOriginalVolume = { dubOriginalVolume = it },
            onPlaybackSpeed = { speed ->
                playbackSpeed = speed
                exoPlayer.setPlaybackSpeed(speed)
                onPlaybackPreferenceChanged(
                    speed,
                    appliedQualityPreference,
                    seekIntervalSeconds
                )
            },
            onOpenXyAutoEqualizer = {
                showSettings = false
                openXyAutoEq()
            },
            onLinkXyAutoEqualizer = {
                showSettings = false
                chooseManualXyEq()
            },
            onOpenXyCarSettings = {
                showSettings = false
                openXyCarSettings()
            },
            onCaptions = { enabled ->
                captionsEnabled = enabled
            },
            onGestures = { gestureEnabled = it },
            onAutoHide = { autoHideControls = it },
            onQuality = { height -> switchQuality(height) },
            onResizeMode = { resizeMode = it },
            onRotate = ::rotatePlayer,
            onForcePortrait = onForcePortraitChange,
            onFullscreen = { isFullscreen = it },
            onPip = {
                if (pipEnabled) {
                    isFullscreen = false
                    activity?.let { setFullscreen(it, false) }
                    onEnterPip()
                } else {
                    Toast.makeText(context, "PiP is disabled in Settings", Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { showSettings = false }
        )
    }
}

@Composable
private fun PlaybackEqualizerOverlay(
    snapshot: PlaybackEqualizerController.Snapshot,
    textScale: Float,
    onEnabled: (Boolean) -> Unit,
    onPreset: (String) -> Unit,
    onBandChanged: (Int, Float) -> Unit,
    onGraphicBandChanged: (Int, Float) -> Unit,
    onGraphicEditFinished: () -> Unit,
    onLayout: (String) -> Unit,
    onStyle: (String) -> Unit,
    onSaveUser: (String) -> Unit,
    onRecallUser: () -> Unit,
    onSurroundEnabled: (Boolean) -> Unit,
    onSurroundStrength: (Float) -> Unit,
    onDtsEnabled: (Boolean) -> Unit,
    onMinimize: () -> Unit,
    modifier: Modifier = Modifier
) {
    var userPresetName by rememberSaveable { mutableStateOf(snapshot.userPresetName) }
    val safeTextScale = textScale.coerceIn(1.0f, 1.8f)
    val eqTitleFontSize = (13f * safeTextScale).sp
    val eqBodyFontSize = (9.5f * safeTextScale).sp
    val eqSmallFontSize = (8f * safeTextScale).sp

    LaunchedEffect(snapshot.userPresetName) {
        if (userPresetName.isBlank() || userPresetName == "User") {
            userPresetName = snapshot.userPresetName
        }
    }

    Surface(
        modifier = modifier,
        color = Color.Black.copy(alpha = .92f),
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 8.dp,
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .heightIn(max = 430.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Audio Equalizer",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = eqTitleFontSize,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = snapshot.enabled,
                    onCheckedChange = onEnabled,
                    enabled = snapshot.supported,
                    modifier = Modifier.height(30.dp)
                )
                IconButton(onClick = onMinimize, modifier = Modifier.size(30.dp)) {
                    Icon(
                        Icons.Default.KeyboardArrowDown,
                        "Minimize equalizer",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("View", color = Color.White.copy(alpha = .66f), fontSize = eqBodyFontSize)
                FilterChip(
                    selected = snapshot.layoutId == "horizontal",
                    onClick = { onLayout("horizontal") },
                    label = { Text("↔ H", fontSize = eqBodyFontSize) }
                )
                FilterChip(
                    selected = snapshot.layoutId == "vertical",
                    onClick = { onLayout("vertical") },
                    label = { Text("↕ V", fontSize = eqBodyFontSize) }
                )
                Spacer(Modifier.width(4.dp))
                FilterChip(
                    selected = snapshot.styleId == "classic",
                    onClick = { onStyle("classic") },
                    label = { Text("Classic", fontSize = eqBodyFontSize) }
                )
                FilterChip(
                    selected = snapshot.styleId == "graphic",
                    onClick = { onStyle("graphic") },
                    label = { Text("Graphic", fontSize = eqBodyFontSize) }
                )
            }

            if (!snapshot.supported) {
                Text(
                    "Equalizer will become available when the playback audio session is ready.",
                    color = Color.White.copy(alpha = .72f),
                    fontSize = eqBodyFontSize
                )
            } else {
                val presets = listOf(
                    "flat" to "Flat",
                    "bass" to "Bass",
                    "voice" to "Voice",
                    "music" to "Music",
                    "treble" to "Treble"
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    presets.forEach { (id, label) ->
                        FilterChip(
                            selected = snapshot.presetId == id,
                            onClick = { onPreset(id) },
                            label = { Text(label, fontSize = eqBodyFontSize) }
                        )
                    }
                    if (snapshot.presetId == "custom") {
                        FilterChip(
                            selected = true,
                            onClick = {},
                            label = { Text("Custom", fontSize = eqBodyFontSize) }
                        )
                    }
                    if (snapshot.hasUserPreset) {
                        FilterChip(
                            selected = snapshot.presetId == "user",
                            onClick = onRecallUser,
                            label = { Text(snapshot.userPresetName, fontSize = eqBodyFontSize) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = userPresetName,
                        onValueChange = { userPresetName = it.take(24) },
                        singleLine = true,
                        label = { Text("Custom / User preset", fontSize = eqBodyFontSize) },
                        placeholder = { Text("e.g. My Speakers", fontSize = eqBodyFontSize) },
                        modifier = Modifier.weight(1f),
                        textStyle = LocalTextStyle.current.copy(fontSize = eqBodyFontSize)
                    )
                    Button(
                        onClick = { onSaveUser(userPresetName) },
                        enabled = snapshot.bands.isNotEmpty(),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier.height(42.dp)
                    ) {
                        Text("Save User", fontSize = eqBodyFontSize)
                    }
                }

                Surface(
                    color = Color.White.copy(alpha = .045f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Surround / Spatial", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = eqBodyFontSize)
                                Text(
                                    if (snapshot.surroundAvailable) "Session surround" else "Not supported on this audio route",
                                    color = Color.White.copy(alpha = .58f),
                                    fontSize = eqSmallFontSize
                                )
                            }
                            Switch(
                                checked = snapshot.surroundEnabled,
                                onCheckedChange = onSurroundEnabled,
                                enabled = snapshot.surroundAvailable,
                                modifier = Modifier.height(28.dp)
                            )
                        }
                        if (snapshot.surroundAvailable && snapshot.surroundEnabled) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Depth", color = Color.White.copy(alpha = .72f), fontSize = eqSmallFontSize, modifier = Modifier.width(46.dp))
                                Slider(
                                    value = snapshot.surroundStrength,
                                    onValueChange = onSurroundStrength,
                                    valueRange = 0f..1f,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    "${(snapshot.surroundStrength * 100).roundToInt()}%",
                                    color = Color.White.copy(alpha = .72f),
                                    fontSize = eqSmallFontSize,
                                    modifier = Modifier.width(34.dp)
                                )
                            }
                        }
                        HorizontalDivider(color = Color.White.copy(alpha = .08f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("DTS", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = eqBodyFontSize)
                                Text(
                                    when {
                                        snapshot.dtsAvailable && !snapshot.dtsEffectName.isNullOrBlank() ->
                                            snapshot.dtsEffectName
                                        snapshot.dtsAvailable -> "Device DTS effect"
                                        else -> "No DTS effect exposed by this device"
                                    },
                                    color = if (snapshot.dtsAvailable) TubeDeckAccentMint else Color.White.copy(alpha = .52f),
                                    fontSize = eqSmallFontSize,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Switch(
                                checked = snapshot.dtsEnabled,
                                onCheckedChange = onDtsEnabled,
                                enabled = snapshot.dtsAvailable,
                                modifier = Modifier.height(28.dp)
                            )
                        }
                    }
                }

                if (snapshot.styleId == "graphic") {
                    EqualizerGraphicCurve(
                        snapshot = snapshot,
                        onBandChanged = onGraphicBandChanged,
                        onEditFinished = onGraphicEditFinished
                    )
                }

                if (snapshot.layoutId == "vertical") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        snapshot.bands.forEach { band ->
                            Column(
                                modifier = Modifier.width(60.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    equalizerBandName(band.centerFrequencyHz),
                                    color = TubeDeckAccentCyan,
                                    fontSize = eqSmallFontSize,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    String.format(Locale.ROOT, "%+.1f dB", band.levelDb),
                                    color = Color.White.copy(alpha = .72f),
                                    fontSize = eqSmallFontSize
                                )
                                Box(
                                    modifier = Modifier.height(112.dp).width(50.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Slider(
                                        value = band.normalizedLevel,
                                        onValueChange = { onBandChanged(band.index, it) },
                                        valueRange = -1f..1f,
                                        modifier = Modifier.width(105.dp).rotate(-90f)
                                    )
                                }
                                Text(
                                    equalizerFrequencyLabel(band.centerFrequencyHz),
                                    color = Color.White.copy(alpha = .82f),
                                    fontSize = eqSmallFontSize
                                )
                            }
                        }
                    }
                } else {
                    snapshot.bands.forEach { band ->
                        Row(
                            modifier = Modifier.fillMaxWidth().height(38.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.width(86.dp)) {
                                Text(
                                    equalizerBandName(band.centerFrequencyHz),
                                    color = TubeDeckAccentCyan,
                                    fontSize = eqSmallFontSize,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    equalizerFrequencyLabel(band.centerFrequencyHz),
                                    color = Color.White.copy(alpha = .82f),
                                    fontSize = eqSmallFontSize
                                )
                            }
                            Slider(
                                value = band.normalizedLevel,
                                onValueChange = { onBandChanged(band.index, it) },
                                valueRange = -1f..1f,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                String.format(Locale.ROOT, "%+.1f", band.levelDb),
                                color = Color.White.copy(alpha = .78f),
                                fontSize = eqBodyFontSize,
                                modifier = Modifier.width(42.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EqualizerGraphicCurve(
    snapshot: PlaybackEqualizerController.Snapshot,
    onBandChanged: (Int, Float) -> Unit,
    onEditFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (snapshot.bands.isEmpty()) return

    val latestSnapshot by rememberUpdatedState(snapshot)
    val latestOnBandChanged by rememberUpdatedState(onBandChanged)
    val latestOnEditFinished by rememberUpdatedState(onEditFinished)
    var activeGraphBand by remember { mutableIntStateOf(-1) }

    val dbTicks = listOf(
        snapshot.maxDb,
        snapshot.maxDb / 2f,
        0f,
        snapshot.minDb / 2f,
        snapshot.minDb
    )

    Surface(
        color = Color.White.copy(alpha = .055f),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Graphic equalizer",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    when (snapshot.presetId) {
                        "user" -> snapshot.userPresetName
                        "custom" -> "Custom"
                        else -> snapshot.presetId.replaceFirstChar { it.uppercase() }
                    },
                    color = TubeDeckAccentCyan,
                    fontSize = 9.sp
                )
            }

            Row(modifier = Modifier.fillMaxWidth().height(168.dp)) {
                Column(
                    modifier = Modifier.width(34.dp).fillMaxHeight().padding(top = 2.dp, bottom = 18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    dbTicks.forEach { value ->
                        Text(
                            String.format(Locale.ROOT, "%.1f", value),
                            color = Color.White.copy(alpha = .54f),
                            fontSize = 7.sp
                        )
                    }
                }

                Spacer(Modifier.width(5.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 2.dp, vertical = 2.dp)
                            .pointerInput(snapshot.bands.size) {
                                awaitEachGesture {
                                    val initialSnapshot = latestSnapshot
                                    if (initialSnapshot.bands.isEmpty()) return@awaitEachGesture

                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    var previousBand: Int? = null
                                    var previousValue = 0f

                                    fun applyPosition(position: Offset) {
                                        val current = latestSnapshot
                                        if (current.bands.isEmpty()) return

                                        val width = size.width.toFloat().coerceAtLeast(1f)
                                        val height = size.height.toFloat().coerceAtLeast(9f)
                                        val top = 4f
                                        val bottom = (height - 4f).coerceAtLeast(top + 1f)
                                        val centerY = (top + bottom) / 2f
                                        val halfRange = ((bottom - top) / 2f).coerceAtLeast(1f)
                                        val normalized = ((centerY - position.y) / halfRange).coerceIn(-1f, 1f)

                                        val localBand = if (current.bands.size <= 1) {
                                            0
                                        } else {
                                            ((position.x.coerceIn(0f, width) / width) * current.bands.lastIndex)
                                                .roundToInt()
                                                .coerceIn(0, current.bands.lastIndex)
                                        }

                                        val previous = previousBand
                                        if (previous != null && previous != localBand) {
                                            val direction = if (localBand > previous) 1 else -1
                                            val distance = kotlin.math.abs(localBand - previous).coerceAtLeast(1)
                                            var band = previous
                                            var step = 0
                                            while (band != localBand) {
                                                band += direction
                                                step += 1
                                                val t = step.toFloat() / distance.toFloat()
                                                val interpolated = previousValue + (normalized - previousValue) * t
                                                val target = current.bands[band]
                                                latestOnBandChanged(target.index, interpolated.coerceIn(-1f, 1f))
                                            }
                                        } else {
                                            latestOnBandChanged(current.bands[localBand].index, normalized)
                                        }

                                        activeGraphBand = localBand
                                        previousBand = localBand
                                        previousValue = normalized
                                    }

                                    applyPosition(down.position)
                                    down.consume()

                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!change.pressed) break
                                        applyPosition(change.position)
                                        change.consume()
                                    }

                                    activeGraphBand = -1
                                    latestOnEditFinished()
                                }
                            }
                    ) {
                        val top = 4f
                        val bottom = size.height - 4f
                        val centerY = (top + bottom) / 2f
                        val usableHeight = bottom - top
                        val stepX = if (snapshot.bands.size <= 1) 0f else
                            size.width / (snapshot.bands.size - 1).toFloat()

                        val points = snapshot.bands.mapIndexed { index, band ->
                            val x = if (snapshot.bands.size <= 1) size.width / 2f else index * stepX
                            val y = centerY - band.normalizedLevel.coerceIn(-1f, 1f) * usableHeight / 2f
                            Offset(x, y.coerceIn(top, bottom))
                        }

                        repeat(5) { row ->
                            val y = top + (usableHeight * row / 4f)
                            drawLine(
                                color = Color.White.copy(alpha = if (row == 2) .22f else .10f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = if (row == 2) 1.5f else 1f
                            )
                        }

                        points.forEach { point ->
                            drawLine(
                                color = Color.White.copy(alpha = .065f),
                                start = Offset(point.x, top),
                                end = Offset(point.x, bottom),
                                strokeWidth = 1f
                            )
                        }

                        if (points.isNotEmpty()) {
                            val curve = Path().apply {
                                moveTo(points.first().x, points.first().y)
                                for (index in 0 until points.lastIndex) {
                                    val p1 = points[index]
                                    val p2 = points[index + 1]
                                    val midX = (p1.x + p2.x) / 2f
                                    cubicTo(midX, p1.y, midX, p2.y, p2.x, p2.y)
                                }
                            }

                            val fill = Path().apply {
                                moveTo(points.first().x, bottom)
                                lineTo(points.first().x, points.first().y)
                                for (index in 0 until points.lastIndex) {
                                    val p1 = points[index]
                                    val p2 = points[index + 1]
                                    val midX = (p1.x + p2.x) / 2f
                                    cubicTo(midX, p1.y, midX, p2.y, p2.x, p2.y)
                                }
                                lineTo(points.last().x, bottom)
                                close()
                            }

                            drawPath(
                                path = fill,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        TubeDeckAccentCyan.copy(alpha = .32f),
                                        TubeDeckAccentCyan.copy(alpha = .06f)
                                    ),
                                    startY = top,
                                    endY = bottom
                                )
                            )

                            drawPath(
                                path = curve,
                                color = TubeDeckAccentCyan,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(
                                    width = 4f,
                                    cap = StrokeCap.Round
                                )
                            )

                            points.forEachIndexed { index, point ->
                                val active = index == activeGraphBand
                                if (active) {
                                    drawCircle(
                                        color = TubeDeckAccentCyan.copy(alpha = .22f),
                                        radius = 11f,
                                        center = point
                                    )
                                }
                                drawCircle(
                                    color = if (active) TubeDeckAccentCyan else TubeDeckAccentMint,
                                    radius = if (active) 6.5f else 4.5f,
                                    center = point
                                )
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth()) {
                        val indices = when {
                            snapshot.bands.size <= 5 -> snapshot.bands.indices.toList()
                            else -> listOf(
                                0,
                                snapshot.bands.lastIndex / 4,
                                snapshot.bands.lastIndex / 2,
                                snapshot.bands.lastIndex * 3 / 4,
                                snapshot.bands.lastIndex
                            ).distinct()
                        }
                        indices.forEachIndexed { itemIndex, bandIndex ->
                            val band = snapshot.bands[bandIndex]
                            Text(
                                equalizerFrequencyCompactLabel(band.centerFrequencyHz),
                                color = Color.White.copy(alpha = .67f),
                                fontSize = 7.sp,
                                textAlign = when (itemIndex) {
                                    0 -> androidx.compose.ui.text.style.TextAlign.Start
                                    indices.lastIndex -> androidx.compose.ui.text.style.TextAlign.End
                                    else -> androidx.compose.ui.text.style.TextAlign.Center
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun equalizerFrequencyCompactLabel(hz: Int): String =
    if (hz >= 1000) {
        val khz = hz / 1000f
        if (khz >= 10f) "${khz.roundToInt()}k" else String.format(Locale.ROOT, "%.1fk", khz)
    } else {
        hz.toString()
    }

private fun equalizerBandName(hz: Int): String = when {
    hz < 45 -> "Sub Woofer"
    hz < 80 -> "Sub Bass"
    hz < 160 -> "Deep Bass"
    hz < 300 -> "Bass"
    hz < 600 -> "Low Mid"
    hz < 1_200 -> "Mid"
    hz < 2_500 -> "Upper Mid"
    hz < 5_000 -> "Presence"
    hz < 10_000 -> "Treble"
    else -> "Air / High"
}

private fun equalizerFrequencyLabel(hz: Int): String {
    return if (hz >= 1000) {
        val khz = hz / 1000f
        if (khz >= 10f) "${khz.roundToInt()} kHz" else String.format(Locale.ROOT, "%.1f kHz", khz)
    } else {
        "${hz} Hz"
    }
}

@Composable
private fun PlaybackContinuationCards(
    episodesLoading: Boolean,
    currentVideoId: String,
    relatedVideos: List<YoutubeStreamResolver.RelatedVideo>,
    creatorLinks: List<CreatorLinksPolicy.Link> = emptyList(),
    onCreatorLink: (CreatorLinksPolicy.Link) -> Unit = {},
    episodeShelf: YoutubeStreamResolver.DiscoveredPlaylist?,
    showRelevantShelf: Boolean,
    showEpisodesShelf: Boolean,
    relatedLoading: Boolean = false,
    relatedError: Boolean = false,
    firstFocus: FocusRequester? = null,
    allowAnimatedPreviews: Boolean = false,
    onClose: () -> Unit = {},
    onRetry: () -> Unit = {},
    onPlayMedia: (OfflineMedia) -> Unit
) {
    val episodeCards = remember(episodeShelf, currentVideoId) {
        val episodes = episodeShelf?.episodes.orEmpty().distinctBy { it.videoId }
        val currentIndex = episodes.indexOfFirst { it.videoId == currentVideoId }
        if (currentIndex >= 0) {
            (episodes.drop(currentIndex + 1) + episodes.take(currentIndex))
                .filterNot { it.videoId == currentVideoId }
                .take(12)
        } else {
            episodes.filterNot { it.videoId == currentVideoId }.take(12)
        }
    }
    val relatedCards = remember(relatedVideos, currentVideoId) {
        relatedVideos
            .filterNot { it.videoId == currentVideoId }
            .distinctBy { it.videoId }
            .take(12)
    }
    val screenWidthDp = LocalConfiguration.current.screenWidthDp.toFloat()
    val compactCardWidth = ((screenWidthDp - 50f) / 6f).coerceIn(88f, 132f).dp

    Surface(
        color = Color.Black.copy(alpha = .92f),
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 6.dp,
        shadowElevation = 10.dp
    ) {
        Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("More videos", color = TubeDeckTextPrimary,
                    fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(
                    onClick = onClose,
                    modifier = Modifier.then(
                        if (firstFocus != null) Modifier.focusRequester(firstFocus) else Modifier
                    ).tvInputHighlight(RoundedCornerShape(8.dp))
                ) { Text("Close", color = TubeDeckAccentCyan) }
            }
            if (!showRelevantShelf && !showEpisodesShelf) {
                Text(
                    "Relevant and Episodes rows are disabled in Settings",
                    color = TubeDeckTextSecondary,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            if (showRelevantShelf) {
                Text(
                    "Relevant",
                    color = TubeDeckTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
                if (relatedCards.isNotEmpty()) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        items(
                            items = relatedCards,
                            key = { "gesture-related-${it.videoId}" }
                        ) { related ->
                            RelatedVideoCard(
                                video = related,
                                cardWidth = compactCardWidth,
                                allowAnimatedPreview = allowAnimatedPreviews
                            ) {
                                onPlayMedia(
                                    OfflineMedia(
                                        id = "gesture-related-${related.videoId}-${System.nanoTime()}",
                                        title = related.title,
                                        videoId = related.videoId,
                                        thumbnailUrl = related.thumbnailUrl,
                                        mediaUri = related.url
                                    )
                                )
                            }
                        }
                    }
                } else if (relatedLoading) {
                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(7.dp))
                        Text("Finding related videos…", color = TubeDeckTextSecondary)
                    }
                } else if (relatedError) {
                    TextButton(onClick = onRetry) {
                        Text("Recommendations unavailable · Retry", color = TubeDeckAccentCyan)
                    }
                } else {
                    Text(
                        "No related cards on this video",
                        color = TubeDeckTextSecondary,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (showRelevantShelf && showEpisodesShelf) {
                Spacer(Modifier.height(4.dp))
                HorizontalDivider(color = TubeDeckBorder.copy(alpha = .48f))
                Spacer(Modifier.height(2.dp))
            }

            if (creatorLinks.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                HorizontalDivider(color = TubeDeckBorder.copy(alpha = .5f))
                Text(
                    "Links from this video's creator",
                    color = TubeDeckTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    items(creatorLinks, key = { "creator-${it.url}" }) { link ->
                        TextButton(
                            onClick = { onCreatorLink(link) },
                            modifier = Modifier.tvInputHighlight(RoundedCornerShape(8.dp))
                        ) {
                            Icon(
                                when (link.kind) {
                                    CreatorLinksPolicy.Kind.VIDEO -> Icons.Default.PlayCircle
                                    CreatorLinksPolicy.Kind.PLAYLIST -> Icons.Default.PlaylistPlay
                                    CreatorLinksPolicy.Kind.CHANNEL -> Icons.Default.Person
                                }, null, tint = TubeDeckAccentCyan,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(link.label, color = TubeDeckTextPrimary, fontSize = 10.sp)
                        }
                    }
                }
            }

            if (showEpisodesShelf) {
                Text(
                    "Episodes",
                    color = TubeDeckTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
                when {
                    episodesLoading -> {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(7.dp))
                            Text("Finding episode cards…", color = TubeDeckTextSecondary, fontSize = 10.sp)
                        }
                    }

                    episodeCards.isNotEmpty() -> {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            items(
                                items = episodeCards,
                                key = { "gesture-episode-${it.videoId}" }
                            ) { episode ->
                                EpisodeVideoCard(
                                    episode = episode,
                                    cardWidth = compactCardWidth
                                ) {
                                    onPlayMedia(
                                        OfflineMedia(
                                            id = "gesture-episode-${episode.videoId}-${System.nanoTime()}",
                                            title = episode.title,
                                            videoId = episode.videoId,
                                            thumbnailUrl = episode.thumbnailUrl,
                                            mediaUri = "https://www.youtube.com/watch?v=${episode.videoId}"
                                        )
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        Text(
                            "No additional episode cards found",
                            color = TubeDeckTextSecondary,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadActionStrip(
    onDownloadVideo: (() -> Unit)?,
    onDownloadPlaylist: (() -> Unit)?
) {
    Surface(
        color = Color.Black.copy(alpha = .64f),
        shape = RoundedCornerShape(22.dp),
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            onDownloadVideo?.let { action ->
                IconButton(onClick = action, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Default.Download, "Download this video", tint = TubeDeckAccentCyan, modifier = Modifier.size(21.dp))
                }
            }
            onDownloadPlaylist?.let { action ->
                IconButton(onClick = action, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Default.PlaylistAdd, "Choose playlist videos", tint = TubeDeckAccentMint, modifier = Modifier.size(21.dp))
                }
            }
        }
    }
}

@Composable
private fun PortraitCompanionPanel(
    media: OfflineMedia,
    displayTitle: String,
    showComments: Boolean,
    commentsAvailable: Boolean,
    onToggleComments: () -> Unit,
    onEnterPip: () -> Unit,
    onDownloadVideo: (() -> Unit)?,
    onDownloadPlaylist: (() -> Unit)?,
    description: String,
    descriptionIsHtml: Boolean,
    uploaderName: String,
    viewCount: Long,
    uploadDateText: String,
    onSeekDescriptionTimestamp: (Long) -> Unit,
    onNovaTools: (String) -> Unit = {},
    relatedVideos: List<YoutubeStreamResolver.RelatedVideo>,
    playlistItems: List<PlaylistItem>,
    playlistIndex: Int,
    onPlayPlaylistItem: ((Int) -> Unit)?,
    autoLoadEpisodes: Boolean,
    autoLoadUpNext: Boolean,
    sideBySideEpisodeFeeds: Boolean,
    sharedEpisodeShelf: YoutubeStreamResolver.DiscoveredPlaylist?,
    sharedEpisodesLoading: Boolean,
    playbackReadyForCompanionLoads: Boolean,
    onPlayRelated: ((OfflineMedia) -> Unit)?,
    presentation: WatchPresentation,
    relatedLoading: Boolean,
    providerPaging: Boolean,
    providerCanLoadMore: Boolean,
    providerPageError: Boolean,
    providerPageVersion: Int,
    onProviderPage: () -> Unit,
    onRetryRelated: () -> Unit,
    onRetryEpisodes: () -> Unit,
    compactQueue: Boolean,
    shortPanel: Boolean,
    sidePanel: Boolean,
    titleShownBelowPlayer: Boolean,
    theaterAvailable: Boolean,
    theater: Boolean,
    onToggleTheater: () -> Unit,
    playlistOnLeft: Boolean,
    onToggleSide: () -> Unit,
    onToggleDensity: () -> Unit,
    onResize: (Float) -> Unit,
    onFullscreen: () -> Unit,
    ambientTint: Color? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var comments by remember(media.id) { mutableStateOf<List<YoutubeStreamResolver.NativeComment>>(emptyList()) }
    var commentsLoading by remember(media.id) { mutableStateOf(false) }
    var commentsLoaded by remember(media.id) { mutableStateOf(false) }
    var commentsError by remember(media.id) { mutableStateOf<String?>(null) }
    var commentsDisabled by remember(media.id) { mutableStateOf(false) }
    var commentsHasMore by remember(media.id) { mutableStateOf(true) }
    var commentsLimit by remember(media.id) { mutableIntStateOf(20) }
    var commentsForceRefresh by remember(media.id) { mutableStateOf(false) }
    var showDescription by rememberSaveable(media.id) { mutableStateOf(false) }

    fun refreshComments() {
        if (commentsLoading) return
        comments = emptyList()
        commentsLoaded = false
        commentsError = null
        commentsDisabled = false
        commentsHasMore = true
        commentsLimit = 20
        commentsForceRefresh = true
    }

    fun loadMoreComments() {
        if (commentsLoading || !commentsHasMore || commentsLimit >= 80) return
        commentsLimit = (commentsLimit + 20).coerceAtMost(80)
        commentsLoaded = false
        commentsError = null
        commentsForceRefresh = false
    }

    BackHandler(enabled = showDescription) {
        showDescription = false
    }

    LaunchedEffect(showComments, media.mediaUri, commentsLoaded, commentsLimit) {
        if (!showComments || !commentsAvailable || commentsLoaded || commentsLoading) return@LaunchedEffect
        commentsLoading = true
        commentsError = null
        val previousCount = comments.size
        try {
            val batch = YoutubeStreamResolver.commentsBatch(
                context = context,
                url = media.mediaUri,
                limit = commentsLimit,
                forceRefresh = commentsForceRefresh
            )
            commentsForceRefresh = false
            comments = batch.items
            commentsDisabled = batch.commentsDisabled
            commentsHasMore =
                batch.hasMore &&
                batch.items.size < 80 &&
                (previousCount == 0 || batch.items.size > previousCount)
            commentsLoaded = true
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (t: Throwable) {
            commentsError = t.message ?: "Comments are temporarily unavailable"
            commentsLoaded = true
        } finally {
            commentsLoading = false
        }
    }

    val watchProfile = LocalDeckThemeProfile.current
    val baseControls = ThemeWatchPolicy.controls(watchProfile.name).copy(thumbnailRadiusDp = watchProfile.cornerRadiusDp)
    val themeControls = if (sidePanel && compactQueue) baseControls.copy(recommendations = RecommendationLayout.ROWS,
        queue = if (baseControls.queue == QueueCardLayout.ARTWORK) QueueCardLayout.NUMBERED else baseControls.queue) else baseControls
    val sections = ThemeWatchPolicy.sections(playlistItems.isNotEmpty(), autoLoadEpisodes, autoLoadUpNext)
    var requestedSection by rememberSaveable(media.id) { mutableStateOf<String?>(null) }
    val section = ThemeWatchPolicy.selected(requestedSection?.let { runCatching { WatchSection.valueOf(it) }.getOrNull() }
        ?: WatchSection.RELATED.takeIf { WatchSection.PLAYLIST !in sections && WatchSection.RELATED in sections && compactQueue }, sections)
    var queueSearch by rememberSaveable(media.id) { mutableStateOf("") }
    var searchOpen by rememberSaveable(media.id) { mutableStateOf(false) }
    var panelMenu by remember { mutableStateOf(false) }
    BackHandler(enabled = panelMenu || searchOpen) {
        if (panelMenu) panelMenu = false else { searchOpen = false; queueSearch = "" }
    }
    val filter = if (searchOpen) queueSearch else ""
    val visiblePlaylistIndices = playlistItems.indices.filter { index ->
        ThemeWatchPolicy.matches(filter, playlistItems[index].title, playlistItems[index].channel)
    }
    val currentVideoId = YoutubeUrls.videoId(media.mediaUri).orEmpty()
    val visibleRelated = relatedVideos.distinctBy { it.videoId }
        .distinctBy { ThemeWatchPolicy.recommendationKey(it.videoId, it.title, it.durationSeconds) }
        .filter { it.videoId != currentVideoId && ThemeWatchPolicy.matches(filter, it.title, it.channelTitle) }
    val episodeItems = sharedEpisodeShelf?.episodes.orEmpty()
        .filterNot { it.videoId == currentVideoId }.distinctBy { it.videoId }
    val visibleEpisodes = episodeItems.filter { ThemeWatchPolicy.matches(filter, it.title, it.uploader) }
    // Keep scroll states outside the conditional branches so layout changes do not reset lists.
    val playlistScrollState = rememberLazyListState()
    val episodeScrollState = rememberLazyListState()
    val relatedScrollState = rememberLazyListState()
    fun closeDetails() { showDescription = false; if (showComments) onToggleComments() }
    fun selectSection(destination: WatchSection) { requestedSection = destination.name; closeDetails() }
    val panelIdentity=ThemePlayerIdentities.of(watchProfile.name)
    val desktopWatch = LocalDeckThemeProfile.current.name == "YouTube Desktop"
    val novaWatch = LocalDeckThemeProfile.current.name == "NOVA"
    Column(modifier = (if (ambientTint != null) modifier.background(Brush.verticalGradient(listOf(ambientTint, TubeDeckBackground))) else if (desktopWatch) modifier.background(TubeDeckBackground) else modifier.deckBackdrop()).imePadding()) {
        if(novaWatch) Row(Modifier.fillMaxWidth().background(LocalNovaDesign.current.palette.panel).padding(horizontal=8.dp,vertical=4.dp),verticalAlignment=Alignment.CenterVertically) {
            Text("N / WATCH DESK",fontFamily=FontFamily.Monospace,fontWeight=FontWeight.Bold,fontSize=11.sp,color=TubeDeckAccentCyan,modifier=Modifier.weight(1f))
            TextButton(onClick={onNovaTools("Notes")},contentPadding=PaddingValues(2.dp)){Text("Tools",fontSize=11.sp)}
        }
        Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 2.dp, top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(if (titleShownBelowPlayer) "Watch queue" else displayTitle, color = TubeDeckTextPrimary, fontWeight = FontWeight.SemiBold,
                    fontSize = if (sidePanel || shortPanel) 14.sp else 18.sp,
                    maxLines = if (shortPanel) 1 else 2, overflow = TextOverflow.Ellipsis)
                if (!titleShownBelowPlayer && !shortPanel && uploaderName.isNotBlank()) {
                    if (desktopWatch) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(Modifier.size(24.dp).clip(RoundedCornerShape(50)).background(TubeDeckSurfaceVariant), contentAlignment = Alignment.Center) {
                            Text(uploaderName.take(1).uppercase(), color = TubeDeckTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(uploaderName, color = TubeDeckTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (viewCount >= 0) Text("${DesktopLayoutPolicy.compactCount(viewCount)} views", color = TubeDeckTextSecondary, fontSize = 10.sp)
                        }
                    } else Text(uploaderName, color = TubeDeckTextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (!shortPanel && !sidePanel) IconButton(onClick = onEnterPip, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Default.PictureInPictureAlt, "Picture in picture", tint = TubeDeckTextPrimary, modifier = Modifier.size(19.dp))
            }
            Box {
                IconButton(onClick = { panelMenu = true }, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Default.MoreVert, "Player layout and actions", tint = TubeDeckTextPrimary, modifier = Modifier.size(20.dp))
                }
                DropdownMenu(expanded = panelMenu, onDismissRequest = { panelMenu = false }) {
                    if (commentsAvailable) {
                        DropdownMenuItem(text = { Text("Comments") }, onClick = { panelMenu = false; showDescription = false; onToggleComments() })
                        DropdownMenuItem(text = { Text("Description / full title") }, onClick = { panelMenu = false; val opening = !showDescription; showDescription = opening; if (opening && showComments) onToggleComments() })
                    }
                    if (desktopWatch) DropdownMenuItem(text = { Text("Share video") }, onClick = {
                        panelMenu = false
                        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(android.content.Intent.EXTRA_TEXT, media.mediaUri) }
                        context.startActivity(android.content.Intent.createChooser(intent, "Share video"))
                    })
                    onDownloadVideo?.let { action -> DropdownMenuItem(text = { Text("Download video") }, onClick = { panelMenu = false; action() }) }
                    onDownloadPlaylist?.let { action -> DropdownMenuItem(text = { Text("Download playlist") }, onClick = { panelMenu = false; action() }) }
                    DropdownMenuItem(text = { Text("Picture in picture") }, onClick = { panelMenu = false; onEnterPip() })
                    DropdownMenuItem(text = { Text("Full screen") }, onClick = { panelMenu = false; onFullscreen() })
                    if (theaterAvailable) DropdownMenuItem(text = { Text(if (theater) "Standard view" else "Theater view") }, onClick = { panelMenu = false; onToggleTheater() })
                    if (sidePanel) DropdownMenuItem(text = { Text(if (playlistOnLeft) "Move playlist right" else "Move playlist left") }, onClick = { panelMenu = false; onToggleSide() })
                    DropdownMenuItem(text = { Text(if (compactQueue) "Comfortable list" else "Compact list") }, onClick = { panelMenu = false; onToggleDensity() })
                    HorizontalDivider()
                    (if (sidePanel) listOf(.50f, .60f, .70f, .80f) else listOf(.35f, .50f, .65f)).forEach { fraction ->
                        DropdownMenuItem(text = { Text("Player ${(fraction * 100).toInt()}%") }, onClick = { panelMenu = false; onResize(fraction) })
                    }
                }
            }
        }
        if (novaWatch && !shortPanel) {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal=6.dp,vertical=3.dp),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                DesktopWatchAction("Queue",Icons.Default.QueueMusic,!showDescription && !showComments) { closeDetails() }
                DesktopWatchAction("Details",Icons.Default.Description,showDescription) { showDescription = !showDescription; if(showDescription && showComments) onToggleComments() }
                DesktopWatchAction("Chapters",Icons.Default.List,action={onNovaTools("Chapters")})
                DesktopWatchAction("Notes",Icons.Default.Edit,action={onNovaTools("Notes")})
                if(commentsAvailable) DesktopWatchAction("Discuss",Icons.Default.Comment,showComments) { showDescription=false;onToggleComments() }
                onDownloadVideo?.let { DesktopWatchAction("Save",Icons.Default.Download,action=it) }
                onDownloadPlaylist?.let { DesktopWatchAction("Collection",Icons.Default.PlaylistAdd,action=it) }
                DesktopWatchAction("Full stage",Icons.Default.Fullscreen,action=onFullscreen)
            }
        } else if (desktopWatch && !shortPanel) {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (commentsAvailable) {
                    DesktopWatchAction("Comments", Icons.Default.Comment, showComments) { showDescription = false; onToggleComments() }
                    DesktopWatchAction("Description", Icons.Default.Description, showDescription) { showDescription = !showDescription; if (showDescription && showComments) onToggleComments() }
                }
                DesktopWatchAction("Share", Icons.Default.Share) {
                    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(android.content.Intent.EXTRA_TEXT, media.mediaUri) }
                    context.startActivity(android.content.Intent.createChooser(intent, "Share video"))
                }
                onDownloadVideo?.let { action -> DesktopWatchAction("Download", Icons.Default.Download, action = action) }
                onDownloadPlaylist?.let { action -> DesktopWatchAction("Playlist", Icons.Default.PlaylistAdd, action = action) }
                if (theaterAvailable) DesktopWatchAction(if (theater) "Default" else "Theater", Icons.Default.PlaylistPlay, theater, onToggleTheater)
                DesktopWatchAction("Full screen", Icons.Default.Fullscreen, action = onFullscreen)
            }
        } else if (!shortPanel) Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
            if (commentsAvailable) {
                TextButton(onClick = { showDescription = false; onToggleComments() }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(2.dp)) {
                    Icon(Icons.Default.Comment, null, modifier = Modifier.size(15.dp)); Spacer(Modifier.width(3.dp)); Text("Comments", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                TextButton(onClick = { showDescription = !showDescription; if (showDescription && showComments) onToggleComments() }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(2.dp)) {
                    Icon(Icons.Default.Description, null, modifier = Modifier.size(15.dp)); Spacer(Modifier.width(3.dp)); Text("Details", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            onDownloadVideo?.let { IconButton(onClick = it, modifier = Modifier.size(40.dp)) { Icon(Icons.Default.Download, "Download video", tint = TubeDeckActionText, modifier = Modifier.size(19.dp)) } }
            onDownloadPlaylist?.let { IconButton(onClick = it, modifier = Modifier.size(40.dp)) { Icon(Icons.Default.PlaylistAdd, "Download playlist", tint = TubeDeckActionText, modifier = Modifier.size(19.dp)) } }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                sections.forEach { destination ->
                    val label = when (destination) { WatchSection.PLAYLIST -> "Playlist"; WatchSection.EPISODES -> "Episodes"; WatchSection.RELATED -> if (LocalDeckThemeProfile.current.name == "YouTube Desktop") "Up next" else presentation.heading }
                    val selected = section == destination && !showComments && !showDescription
                    val tabShape=RoundedCornerShape(when(panelIdentity.tabs){WatchTabStyle.PILL->20.dp;WatchTabStyle.BLOCK->3.dp;WatchTabStyle.UNDERLINE->0.dp})
                    val tabBackground=when(panelIdentity.tabs){WatchTabStyle.PILL->if(selected)TubeDeckTextPrimary else TubeDeckSurfaceVariant;WatchTabStyle.BLOCK->if(selected)TubeDeckAccentCyan else TubeDeckSurfaceVariant;WatchTabStyle.UNDERLINE->Color.Transparent}
                    val tabText=when(panelIdentity.tabs){WatchTabStyle.UNDERLINE->if(selected)TubeDeckActionText else TubeDeckTextSecondary;else->if(selected)bestReadableText(tabBackground) else TubeDeckTextPrimary}
                    Surface(shape=tabShape,color=tabBackground,modifier=Modifier.tvInputHighlight(tabShape).clickable{selectSection(destination)}) {
                        Column(horizontalAlignment=Alignment.CenterHorizontally) {
                            Text(label,color=tabText,fontFamily=watchProfile.fontFamily,fontSize=11.sp,fontWeight=if(selected)FontWeight.Bold else FontWeight.Normal,maxLines=1,modifier=Modifier.padding(horizontal=8.dp,vertical=8.dp))
                            if(panelIdentity.tabs==WatchTabStyle.UNDERLINE && selected)Box(Modifier.width(34.dp).height(2.dp).background(TubeDeckActionText))
                        }
                    }
                }
                if (showComments || showDescription) TextButton(onClick = { closeDetails() }, contentPadding = PaddingValues(4.dp)) { Text("Back to queue", fontSize = 11.sp) }
            }
            if (sections.isNotEmpty()) IconButton(onClick = { searchOpen = !searchOpen; if (searchOpen) closeDetails() else queueSearch = "" }, modifier = Modifier.size(40.dp)) {
                Icon(if (searchOpen) Icons.Default.Close else Icons.Default.Search, if (searchOpen) "Close search" else "Filter queue", tint = TubeDeckTextPrimary, modifier = Modifier.size(19.dp))
            }
            if (showComments) IconButton(onClick = ::refreshComments, enabled = !commentsLoading, modifier = Modifier.size(40.dp)) { Icon(Icons.Default.Refresh, "Refresh comments", tint = TubeDeckTextPrimary, modifier = Modifier.size(19.dp)) }
        }
        if (searchOpen && !showComments && !showDescription) {
            BasicTextField(value = queueSearch, onValueChange = { queueSearch = it }, singleLine = true,
                textStyle = TextStyle(color = TubeDeckTextPrimary, fontSize = 12.sp), cursorBrush = SolidColor(TubeDeckActionText),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 3.dp).semantics { contentDescription = "Filter titles or channels" },
                decorationBox = { inner -> Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(TubeDeckSurfaceVariant).padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, null, tint = TubeDeckTextSecondary, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp));
                    Box(Modifier.weight(1f)) { if (queueSearch.isEmpty()) Text("Filter titles or channels", color = TubeDeckTextSecondary, fontSize = 12.sp, maxLines = 1); inner() }
                } })
        }
        HorizontalDivider(color = TubeDeckBorder)

        Box(Modifier.fillMaxWidth().weight(1f)) {
            when {
                showDescription -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            Text(
                                displayTitle,
                                color = TubeDeckTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        if (uploaderName.isNotBlank()) {
                            item {
                                Text(
                                    uploaderName,
                                    color = TubeDeckActionText,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                        item {
                            val metadata = buildString {
                                if (viewCount >= 0L) {
                                    append(String.format(Locale.US, "%,d views", viewCount))
                                }
                                if (uploadDateText.isNotBlank()) {
                                    if (isNotEmpty()) append(" • ")
                                    append(uploadDateText)
                                }
                            }
                            if (metadata.isNotBlank()) {
                                Text(metadata, color = TubeDeckTextSecondary, fontSize = 9.5.sp)
                            }
                        }
                        item { HorizontalDivider(color = TubeDeckBorder.copy(alpha = .72f)) }
                        item {
                            RichYoutubeDescription(
                                description = description.ifBlank { "No video description was provided." },
                                isHtml = descriptionIsHtml,
                                onSeekToSeconds = onSeekDescriptionTimestamp
                            )
                        }
                    }
                }

                showComments && commentsLoading && comments.isEmpty() -> {
                    Column(
                        Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(32.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("Loading comments…", color = TubeDeckTextSecondary, fontSize = 12.sp)
                    }
                }

                showComments && commentsDisabled -> {
                    Column(
                        Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Comment, null, tint = TubeDeckTextSecondary)
                        Spacer(Modifier.height(8.dp))
                        Text("Comments are disabled for this video", color = TubeDeckTextPrimary, fontWeight = FontWeight.Bold)
                    }
                }

                showComments && commentsError != null -> {
                    Column(
                        Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.ErrorOutline, null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(8.dp))
                        Text("Comments unavailable", color = TubeDeckTextPrimary, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(5.dp))
                        Text(commentsError.orEmpty(), color = TubeDeckTextSecondary, fontSize = 11.sp)
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(onClick = ::refreshComments, enabled = !commentsLoading) { Text("Retry") }
                    }
                }

                showComments -> {
                    if (comments.isEmpty()) {
                        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.TopStart) {
                            Text("No comments available", color = TubeDeckTextSecondary, fontSize = 13.sp)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(comments, key = { it.id }) { comment ->
                                NativeCommentRow(comment)
                            }

                            if (commentsLoading) {
                                item(key = "comments-loading-more") {
                                    Row(
                                        Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Loading more comments…", color = TubeDeckTextSecondary, fontSize = 11.sp)
                                    }
                                }
                            } else if (commentsHasMore && comments.size < 80) {
                                item(key = "comments-load-more") {
                                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                        OutlinedButton(onClick = ::loadMoreComments) {
                                            Text("Load more")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    if (sideBySideEpisodeFeeds && autoLoadEpisodes && autoLoadUpNext &&
                        requestedSection == null && playlistItems.isEmpty() && !searchOpen && playbackReadyForCompanionLoads) {
                        // Two independent, vertically scrollable portrait feeds with equal card widths.
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BoxWithConstraints(Modifier.weight(1f).fillMaxHeight()) {
                                val feedCardWidth = maxWidth
                                Column(Modifier.fillMaxSize()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "More episodes",
                                            color = TubeDeckTextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            Icons.Default.PlaylistPlay,
                                            contentDescription = null,
                                            tint = TubeDeckAccentMint,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                    LazyColumn(
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(bottom = 16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (sharedEpisodesLoading) {
                                            item(key = "dual-episodes-loading") {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp)
                                                    Spacer(Modifier.width(5.dp))
                                                    Text("Finding episodes…", color = TubeDeckTextSecondary, fontSize = 10.sp)
                                                }
                                            }
                                        }
                                        items(episodeItems, key = { "dual-episode-${it.videoId}" }) { episode ->
                                            EpisodeVideoCard(episode = episode, cardWidth = feedCardWidth) {
                                                onPlayRelated?.invoke(
                                                    OfflineMedia(
                                                        id = "episode-${episode.videoId}-${System.nanoTime()}",
                                                        title = episode.title,
                                                        videoId = episode.videoId,
                                                        thumbnailUrl = episode.thumbnailUrl,
                                                        mediaUri = "https://www.youtube.com/watch?v=${episode.videoId}"
                                                    )
                                                )
                                            }
                                        }
                                        if (episodeItems.isEmpty() && !sharedEpisodesLoading) {
                                            item(key = "dual-episodes-empty") {
                                                Text("No additional episodes found", color = TubeDeckTextSecondary, fontSize = 10.sp)
                                            }
                                        }
                                    }
                                }
                            }
                            VerticalDivider(
                                modifier = Modifier.fillMaxHeight(),
                                color = TubeDeckBorder.copy(alpha = .72f)
                            )
                            BoxWithConstraints(Modifier.weight(1f).fillMaxHeight()) {
                                val feedCardWidth = maxWidth
                                Column(Modifier.fillMaxSize()) {
                                    Text(
                                        "Up next",
                                        color = TubeDeckTextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                                    )
                                    LazyColumn(
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(bottom = 16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        items(relatedVideos, key = { "dual-related-${it.videoId}" }) { related ->
                                            RelatedVideoCard(video = related, cardWidth = feedCardWidth) {
                                                onPlayRelated?.invoke(
                                                    OfflineMedia(
                                                        id = "related-${related.videoId}-${System.nanoTime()}",
                                                        title = related.title,
                                                        videoId = related.videoId,
                                                        thumbnailUrl = related.thumbnailUrl,
                                                        mediaUri = related.url
                                                    )
                                                )
                                            }
                                        }
                                        if (relatedVideos.isEmpty()) {
                                            item(key = "dual-related-empty") {
                                                Text("No recommendations available yet", color = TubeDeckTextSecondary, fontSize = 10.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else when (section) {
                        WatchSection.PLAYLIST -> {
                            LaunchedEffect(playlistIndex, playlistItems.size) {
                                val visibleIndex = visiblePlaylistIndices.indexOf(playlistIndex)
                                if (visibleIndex >= 0 && filter.isBlank()) playlistScrollState.scrollToItem(visibleIndex + 1)
                            }
                            LazyColumn(state = playlistScrollState, modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(presentation.panelGapDp.dp)) {
                                item(key = "playlist-header") {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("${(playlistIndex + 1).coerceIn(0, playlistItems.size)} / ${playlistItems.size}",
                                            fontWeight = FontWeight.Bold, color = TubeDeckTextPrimary, modifier = Modifier.weight(1f))
                                        TextButton(onClick = { queueSearch = ""; searchOpen = false }) { Text("Show all") }
                                    }
                                }
                                if (visiblePlaylistIndices.isEmpty()) item { Text("No matching videos", color = TubeDeckTextSecondary) }
                                items(visiblePlaylistIndices, key = { "playlist-$it-${playlistItems[it].videoId}" }) { index ->
                                    ThemeQueueCard(playlistItems[index], index, index == playlistIndex, themeControls,
                                        onPlayPlaylistItem != null) { onPlayPlaylistItem?.invoke(index) }
                                }
                            }
                        }
                        WatchSection.EPISODES -> {
                            LazyColumn(state = episodeScrollState, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(8.dp),
                                verticalArrangement = Arrangement.spacedBy(if (compactQueue) 6.dp else presentation.panelGapDp.dp)) {
                                if (sharedEpisodesLoading || !playbackReadyForCompanionLoads) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                                if (visibleEpisodes.isEmpty() && !sharedEpisodesLoading && playbackReadyForCompanionLoads) item {
                                    Text(if (filter.isNotBlank()) "No matching episodes" else "No additional episodes found", color = TubeDeckTextSecondary)
                                    if (filter.isBlank()) TextButton(onClick = onRetryEpisodes) { Text("Retry episodes") }
                                }
                                items(visibleEpisodes, key = { "episode-${it.videoId}" }) { episode ->
                                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                                        val play = { onPlayRelated?.invoke(OfflineMedia(id = "episode-${episode.videoId}-${System.nanoTime()}",
                                            title = episode.title, videoId = episode.videoId, thumbnailUrl = episode.thumbnailUrl,
                                            mediaUri = "https://www.youtube.com/watch?v=${episode.videoId}")); Unit }
                                        if (compactQueue && !com.drivedeck.tubedeck.ui.theme.WatchSidebarPolicy.useArtwork(maxWidth.value, LocalDensity.current.fontScale)) RelatedVideoRow(YoutubeStreamResolver.RelatedVideo(episode.videoId, episode.title,
                                            "https://www.youtube.com/watch?v=${episode.videoId}", episode.thumbnailUrl, episode.uploader,
                                            episode.durationSeconds), play, com.drivedeck.tubedeck.ui.theme.WatchSidebarPolicy.thumbnailWidth(maxWidth.value, presentation.thumbnailDp.toFloat(), LocalDensity.current.fontScale).dp)
                                        else EpisodeVideoCard(episode, maxWidth, play)
                                    }
                                }
                            }
                        }
                        WatchSection.RELATED -> {
                            ThemedRecommendations(visibleRelated, presentation, themeControls,
                                relatedLoading || !playbackReadyForCompanionLoads, filter.isNotBlank(), onRetryRelated, relatedScrollState, compactQueue,
                                providerPaging, providerCanLoadMore, providerPageError, providerPageVersion, onProviderPage) { related ->
                                onPlayRelated?.invoke(OfflineMedia(id = "related-${related.videoId}-${System.nanoTime()}",
                                    title = related.title, videoId = related.videoId, thumbnailUrl = related.thumbnailUrl,
                                    mediaUri = related.url))
                            }
                        }
                        null -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeQueueCard(item: PlaylistItem, index: Int, current: Boolean, controls: ThemeWatchControls,
    enabled: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(controls.thumbnailRadiusDp.dp)
    Surface(color = if (current) TubeDeckSurfaceHighlight else TubeDeckSurfaceVariant,
        shape = shape, modifier = Modifier.fillMaxWidth().tvInputHighlight(shape)
            .clickable(enabled = enabled && !current, onClick = onClick)) {
        BoxWithConstraints(Modifier.padding(if (controls.queue == QueueCardLayout.COMPACT) 4.dp else 8.dp)) {
            val stacked = controls.queue == QueueCardLayout.ARTWORK ||
                (controls.queue != QueueCardLayout.COMPACT && com.drivedeck.tubedeck.ui.theme.WatchSidebarPolicy.useArtwork(maxWidth.value, LocalDensity.current.fontScale))
            Column(Modifier.fillMaxWidth()) {
            if (stacked) {
                Box(Modifier.fillMaxWidth().aspectRatio(deckThumbnailRatio())) {
                    AsyncImage(model = item.thumbnailUrl, contentDescription = null, contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(shape))
                    Text(if (current) "Playing" else "${index + 1}", color = Color.White,
                        modifier = Modifier.align(Alignment.BottomStart).background(Color.Black.copy(alpha = .8f)).padding(5.dp))
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (!stacked) {
                    Text(if (current) "▶" else "${index + 1}", color = if (current) TubeDeckActionText else TubeDeckTextSecondary,
                        fontSize = 11.sp, modifier = Modifier.padding(end = 6.dp))
                    if (controls.queue != QueueCardLayout.COMPACT) {
                        AsyncImage(model = item.thumbnailUrl, contentDescription = null, contentScale = ContentScale.Crop,
                            modifier = Modifier.weight(.34f).aspectRatio(deckThumbnailRatio()).clip(shape))
                        Spacer(Modifier.width(6.dp))
                    }
                }
                Column(Modifier.weight(1f)) {
                    SidebarVideoTitle(item.title, color = if (current) TubeDeckSurfaceHighlightText else TubeDeckTextPrimary, current = current)
                    val detail = listOf(item.channel, item.duration).filter { it.isNotBlank() }.joinToString(" • ")
                    if (detail.isNotBlank()) Text(detail, fontSize = 12.sp, color = if (current) TubeDeckSurfaceHighlightText else TubeDeckTextSecondary, softWrap = true)
                }
            }
            }
        }
    }
}

@Composable
private fun ThemedRecommendations(videos: List<YoutubeStreamResolver.RelatedVideo>, presentation: WatchPresentation,
    controls: ThemeWatchControls, loading: Boolean, filtered: Boolean, retry: () -> Unit,
    scrollState: androidx.compose.foundation.lazy.LazyListState, compact: Boolean,
    providerPaging: Boolean, providerCanLoadMore: Boolean, providerPageError: Boolean, providerPageVersion: Int,
    loadProviderPage: () -> Unit, play: (YoutubeStreamResolver.RelatedVideo) -> Unit) {
    var supplementaryRequested by rememberSaveable { mutableStateOf(false) }
    var requestedProviderVersion by rememberSaveable { mutableIntStateOf(-1) }
    LaunchedEffect(scrollState, videos.size, loading, filtered, providerCanLoadMore, providerPageError, providerPageVersion) {
        if (loading || filtered || videos.isEmpty()) return@LaunchedEffect
        snapshotFlow { scrollState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }.collect { last ->
            val total = scrollState.layoutInfo.totalItemsCount
            if (total > 0 && last >= (total - 4).coerceAtLeast(0)) {
                if (providerPaging) {
                    if (providerCanLoadMore && !providerPageError && requestedProviderVersion != providerPageVersion) {
                        requestedProviderVersion = providerPageVersion
                        loadProviderPage()
                    }
                } else if (!supplementaryRequested) { supplementaryRequested = true; retry() }
            }
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val columns = ThemeWatchPolicy.gridColumns(maxWidth.value.toInt(), controls.gridMinDp)
        val tileWidth = ((maxWidth - 16.dp - 6.dp * (columns - 1).toFloat()) / columns.toFloat()).coerceAtLeast(60.dp)
        LazyColumn(state = scrollState, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else presentation.panelGapDp.dp)) {
            if (loading) item(key = "loading") { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            if (videos.isEmpty() && !loading) item(key = "empty") {
                Column { Text(if (filtered) "No matching videos" else "No recommendations returned yet", color = TubeDeckTextSecondary)
                    if (!filtered) TextButton(onClick = { if (providerPaging && providerCanLoadMore) loadProviderPage() else retry() }) { Text("Retry recommendations") }
                }
            }
            when (controls.recommendations) {
                RecommendationLayout.GRID -> items(videos.chunked(columns)) { group ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        group.forEach { v -> key(v.videoId) { RelatedVideoCard(v, tileWidth) { play(v) } } }
                    }
                }
                RecommendationLayout.SHELVES -> items(videos.chunked(8)) { group ->
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(group, key = { it.videoId }) { v -> RelatedVideoCard(v, (maxWidth.coerceAtMost(180.dp) - 16.dp).coerceAtLeast(40.dp)) { play(v) } }
                    }
                }
                RecommendationLayout.SPOTLIGHT -> {
                    videos.firstOrNull()?.let { v -> item(key = "spotlight-${v.videoId}") { RelatedVideoCard(v, (maxWidth - 16.dp).coerceAtLeast(40.dp)) { play(v) } } }
                    items(videos.drop(1), key = { it.videoId }) { v -> ThemedRelatedVideo(v, presentation) { play(v) } }
                }
                RecommendationLayout.ARTWORK -> items(videos, key = { it.videoId }) { v ->
                    RelatedVideoCard(v, (maxWidth - 16.dp).coerceAtLeast(40.dp)) { play(v) }
                }
                RecommendationLayout.ROWS -> items(videos, key = { it.videoId }) { v ->
                    val desktop = LocalDeckThemeProfile.current.name == "YouTube Desktop"
                    val usable = (maxWidth - 16.dp).coerceAtLeast(0.dp)
                    if (com.drivedeck.tubedeck.ui.theme.WatchSidebarPolicy.useArtwork(usable.value, LocalDensity.current.fontScale) ||
                        (LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT && LocalDeckThemeProfile.current.name == "YouTube Classic")) {
                        RelatedVideoCard(v, usable) { play(v) }
                    } else {
                        RelatedVideoRow(v, { play(v) }, com.drivedeck.tubedeck.ui.theme.WatchSidebarPolicy.thumbnailWidth(usable.value, if (desktop) 168f else presentation.thumbnailDp.toFloat(), LocalDensity.current.fontScale).dp)
                    }
                }
            }
            if (videos.isNotEmpty() && !loading && !filtered) item(key = "more-related") {
                if (providerPaging && providerCanLoadMore) {
                    if (providerPageError) Text("More recommendations unavailable", color = TubeDeckTextSecondary, fontSize = 11.sp)
                    TextButton(onClick = loadProviderPage, modifier = Modifier.fillMaxWidth()) { Text(if (providerPageError) "Retry loading more" else "Load more recommendations") }
                } else TextButton(onClick = retry, modifier = Modifier.fillMaxWidth()) { Text("Refresh recommendations") }
            }
        }
    }
}

private fun normalizeYoutubeDescriptionMarkup(source: String): String =
    source
        .replace(
            Regex("(?i)\\bhash\\s*tag\\s*:?\\s*#?([\\p{L}\\p{N}_]+)"),
        ) { match -> "#${match.groupValues[1]}" }
        .replace(
            Regex("(?i)\\bhashtag\\s*:?\\s*#?([\\p{L}\\p{N}_]+)"),
        ) { match -> "#${match.groupValues[1]}" }

@Composable
private fun RichYoutubeDescription(
    description: String,
    isHtml: Boolean,
    onSeekToSeconds: (Long) -> Unit
) {
    val descriptionColor = TubeDeckTextPrimary.toArgb()
    val linkColor = TubeDeckActionText.toArgb()
    AndroidView(
        modifier = Modifier.fillMaxWidth(),
        factory = { ctx ->
            android.widget.TextView(ctx).apply {
                setTextColor(descriptionColor)
                setLinkTextColor(linkColor)
                textSize = 12f
                setLineSpacing(0f, 1.18f)
                setTextIsSelectable(true)
                linksClickable = true
                movementMethod = LinkMovementMethod.getInstance()
                setPadding(0, 0, 0, 0)
            }
        },
        update = { textView ->
            textView.setTextColor(descriptionColor)
            textView.setLinkTextColor(linkColor)
            val normalized = normalizeYoutubeDescriptionMarkup(description)
            val parsed = if (isHtml) {
                Html.fromHtml(normalized, Html.FROM_HTML_MODE_LEGACY)
            } else {
                normalized
            }
            val rich = SpannableStringBuilder(parsed)
            rich.getSpans(0, rich.length, android.text.style.ForegroundColorSpan::class.java).forEach { rich.removeSpan(it) }
            rich.getSpans(0, rich.length, android.text.style.BackgroundColorSpan::class.java).forEach { rich.removeSpan(it) }

            // Keep explicit URLs/email addresses actionable even when the extractor returned plain text.
            Linkify.addLinks(rich, Linkify.WEB_URLS or Linkify.EMAIL_ADDRESSES)

            // YouTube hashtags should remain real #hashtags and behave as links.
            Regex("(?<![\\p{L}\\p{N}_])#([\\p{L}\\p{N}_]+)")
                .findAll(rich.toString())
                .forEach { match ->
                    val start = match.range.first
                    val end = match.range.last + 1
                    val existing = rich.getSpans(start, end, URLSpan::class.java)
                    if (existing.isEmpty()) {
                        val tag = match.groupValues[1]
                        rich.setSpan(
                            URLSpan("https://www.youtube.com/hashtag/$tag"),
                            start,
                            end,
                            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                    }
                }

            // Make YouTube-style timestamps actionable in the native player.
            Regex("(?<!\\d)(?:(\\d{1,3}):)?([0-5]?\\d):([0-5]\\d)(?!\\d)")
                .findAll(rich.toString())
                .forEach { match ->
                    val start = match.range.first
                    val end = match.range.last + 1
                    if (rich.getSpans(start, end, URLSpan::class.java).isEmpty()) {
                        val hours = match.groupValues[1].toLongOrNull() ?: 0L
                        val minutes = match.groupValues[2].toLongOrNull() ?: 0L
                        val seconds = match.groupValues[3].toLongOrNull() ?: 0L
                        val totalSeconds = hours * 3_600L + minutes * 60L + seconds
                        rich.setSpan(
                            object : ClickableSpan() {
                                override fun onClick(widget: View) {
                                    onSeekToSeconds(totalSeconds)
                                }

                                override fun updateDrawState(ds: TextPaint) {
                                    ds.color = linkColor
                                    ds.isUnderlineText = false
                                }
                            },
                            start,
                            end,
                            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                    }
                }

            textView.text = rich
        }
    )
}

/** Visible only with controls; generous target independent of other button scaling. */
@Composable
private fun BlackoutEyeButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier.size(56.dp)
        .background(Color.Black.copy(alpha = .72f), CircleShape).tvInputHighlight(CircleShape)) {
        Icon(Icons.Default.VisibilityOff, "Black screen, continue audio", tint = Color.White,
            modifier = Modifier.size(32.dp))
    }
}

/** Use the platform sans-serif (Roboto on standard Android), not the theme's display font. */
@Composable
private fun SidebarVideoTitle(title: String, color: Color = TubeDeckTextPrimary, current: Boolean = false) {
    Text(title.ifBlank { "YouTube video" }, modifier = Modifier.fillMaxWidth(), color = color,
        fontFamily = LocalDeckThemeProfile.current.fontFamily, fontWeight = if (current) FontWeight.SemiBold else FontWeight.Medium,
        fontSize = (DeckVisualPolicy.titleSize(LocalDeckThemeProfile.current)-1).sp, lineHeight = (DeckVisualPolicy.titleSize(LocalDeckThemeProfile.current)+5).sp, letterSpacing = 0.sp, softWrap = true,
        maxLines = Int.MAX_VALUE, overflow = TextOverflow.Clip)
}

@Composable
private fun EpisodeVideoCard(
    episode: YoutubeStreamResolver.DiscoveredEpisode,
    cardWidth: Dp = 132.dp,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(cardWidth)
            .tvInputHighlight(RoundedCornerShape(8.dp))
            .clickable(enabled = true, onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(deckThumbnailRatio())) {
            AsyncImage(
                model = episode.thumbnailUrl,
                contentDescription = episode.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp))
            )
            if (episode.durationSeconds > 0L) {
                Surface(
                    color = Color.Black.copy(alpha = .82f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(3.dp)
                ) {
                    Text(
                        formatDuration(episode.durationSeconds * 1000L),
                        color = Color.White,
                        fontSize = 8.5.sp,
                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                    )
                }
            }
            episode.episodeNumber?.let { number ->
                Surface(
                    color = TubeDeckAccentMint.copy(alpha = .92f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.align(Alignment.TopStart).padding(3.dp)
                ) {
                    Text(
                        "EP ${number}",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.sp,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }
        }
        SidebarVideoTitle(episode.title)
        Text(
            episode.uploader,
            color = TubeDeckTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontSize = 9.sp
        )
    }
}

@Composable
private fun RelatedVideoCard(
    video: YoutubeStreamResolver.RelatedVideo,
    cardWidth: Dp,
    allowAnimatedPreview: Boolean = false,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    var focused by remember { mutableStateOf(false) }
    var previewReady by remember { mutableStateOf(false) }
    LaunchedEffect(focused, allowAnimatedPreview) {
        previewReady = false
        if (focused && allowAnimatedPreview) {
            delay(1_100)
            previewReady = true
        }
    }
    val animatedUrl = remember(video.videoId) { FocusAnimatedThumbs.url(video.videoId) }
    Column(
        modifier = Modifier
            .width(cardWidth)
            .onFocusChanged { focused = it.isFocused }
            .tvInputHighlight(RoundedCornerShape(LocalDeckThemeProfile.current.cornerRadiusDp.dp))
            .clickable(enabled = true, onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(deckThumbnailRatio()).clip(RoundedCornerShape(LocalDeckThemeProfile.current.cornerRadiusDp.dp)).background(TubeDeckSurfaceVariant)) {
            val imageModifier = Modifier.fillMaxSize().clip(RoundedCornerShape(LocalDeckThemeProfile.current.cornerRadiusDp.dp))
            if (previewReady && animatedUrl != null) {
                SubcomposeAsyncImage(
                    model = animatedUrl,
                    imageLoader = FocusAnimatedThumbs.imageLoader(context),
                    contentDescription = video.title,
                    contentScale = ContentScale.Crop,
                    modifier = imageModifier,
                    content = {
                        if (painter.state is AsyncImagePainter.State.Success) {
                            SubcomposeAsyncImageContent()
                        } else {
                            AsyncImage(
                                model = video.thumbnailUrl.ifBlank { "https://i.ytimg.com/vi/${video.videoId}/hqdefault.jpg" },
                                contentDescription = video.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                )
            } else {
                AsyncImage(
                    model = video.thumbnailUrl.ifBlank { "https://i.ytimg.com/vi/${video.videoId}/hqdefault.jpg" },
                    contentDescription = video.title,
                    contentScale = ContentScale.Crop,
                    modifier = imageModifier
                )
            }
            if (video.durationSeconds > 0L) {
                Surface(
                    color = Color.Black.copy(alpha = .82f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(3.dp)
                ) {
                    Text(
                        formatDuration(video.durationSeconds * 1000L),
                        color = Color.White,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                    )
                }
            }
        }
        SidebarVideoTitle(video.title)
        Text(
            video.channelTitle,
            color = TubeDeckTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontSize = 12.sp
        )
        if (video.viewCount >= 0L) Text(com.drivedeck.tubedeck.ui.theme.DesktopLayoutPolicy.compactCount(video.viewCount) + " views", color = TubeDeckTextSecondary, fontSize = 12.sp)
    }
}

@Composable
private fun ThemedRelatedVideo(video: YoutubeStreamResolver.RelatedVideo,
    presentation: WatchPresentation, onClick: () -> Unit) {
    if (presentation.cardStyle == WatchCardStyle.ARTWORK) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            RelatedVideoCard(video, maxWidth, onClick = onClick)
        }
    } else {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (com.drivedeck.tubedeck.ui.theme.WatchSidebarPolicy.useArtwork(maxWidth.value, LocalDensity.current.fontScale)) RelatedVideoCard(video, maxWidth, onClick = onClick)
            else RelatedVideoRow(video, onClick, com.drivedeck.tubedeck.ui.theme.WatchSidebarPolicy.thumbnailWidth(maxWidth.value, presentation.thumbnailDp.toFloat(), LocalDensity.current.fontScale).dp)
        }
    }
}

@Composable
private fun RelatedVideoRow(
    video: YoutubeStreamResolver.RelatedVideo,
    onClick: () -> Unit,
    thumbnailWidth: Dp = 128.dp
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tvInputHighlight(RoundedCornerShape(LocalDeckThemeProfile.current.cornerRadiusDp.dp))
            .clickable(enabled = true, onClick = onClick),
        verticalAlignment = Alignment.Top
    ) {
        Box(modifier = Modifier.width(thumbnailWidth).aspectRatio(deckThumbnailRatio()).clip(RoundedCornerShape(LocalDeckThemeProfile.current.cornerRadiusDp.dp)).background(TubeDeckSurfaceVariant)) {
            AsyncImage(
                model = video.thumbnailUrl.ifBlank { "https://i.ytimg.com/vi/${video.videoId}/hqdefault.jpg" },
                contentDescription = video.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(LocalDeckThemeProfile.current.cornerRadiusDp.dp))
            )
            if (video.durationSeconds > 0L) {
                Surface(
                    color = Color.Black.copy(alpha = .82f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(3.dp)
                ) {
                    Text(
                        formatDuration(video.durationSeconds * 1000L),
                        color = Color.White,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                    )
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            SidebarVideoTitle(video.title)
            Spacer(Modifier.height(3.dp))
            Text(
                video.channelTitle,
                color = TubeDeckTextSecondary,
                fontSize = 12.sp
            )
            if (video.viewCount >= 0L) {
                Text(
                    com.drivedeck.tubedeck.ui.theme.DesktopLayoutPolicy.compactCount(video.viewCount) + " views",
                    color = TubeDeckTextSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun NativeCommentRow(comment: YoutubeStreamResolver.NativeComment) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Surface(
            modifier = Modifier.size(36.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    comment.author.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    comment.author,
                    color = TubeDeckTextPrimary,
                    fontWeight = if (comment.channelOwner) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (comment.pinned) {
                    Spacer(Modifier.width(6.dp))
                    Text("Pinned", color = TubeDeckActionText, fontSize = 9.sp)
                }
                if (comment.publishedText.isNotBlank()) {
                    Spacer(Modifier.width(6.dp))
                    Text(comment.publishedText, color = TubeDeckTextSecondary, fontSize = 10.sp)
                }
            }
            Text(comment.text, color = TubeDeckTextPrimary, fontSize = 13.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (comment.likeText.isNotBlank()) {
                    Icon(Icons.Default.ThumbUp, null, tint = TubeDeckTextSecondary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(comment.likeText, color = TubeDeckTextSecondary, fontSize = 10.sp)
                }
                if (comment.replyCount > 0) {
                    if (comment.likeText.isNotBlank()) Spacer(Modifier.width(14.dp))
                    Icon(Icons.Default.ChatBubbleOutline, null, tint = TubeDeckTextSecondary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${comment.replyCount} replies", color = TubeDeckTextSecondary, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun PlayerSettingsDialog(
    captionsEnabled: Boolean,
    hasCaptions: Boolean,
    gestureEnabled: Boolean,
    autoHideControls: Boolean,
    fullscreen: Boolean,
    forcePortrait: Boolean,
    qualityOptions: List<Int>,
    currentQuality: String,
    autoQuality: Boolean,
    resizeMode: Int,
    playbackSpeed: Float,
    liveDubEnabled: Boolean,
    dubSourceCode: String,
    dubMethod: String,
    captionLanguageTag: String,
    dubTargetCode: String,
    dubVoiceProfile: String,
    dubOriginalVolume: Float,
    dubStatus: String,
    availableSubtitles: List<YoutubeStreamResolver.Subtitle>,
    onLiveDub: (Boolean) -> Unit,
    onDubMethod: (String) -> Unit,
    onCaptionLanguage: (String) -> Unit,
    onDubSource: (String) -> Unit,
    onDubTarget: (String) -> Unit,
    onDubVoiceProfile: (String) -> Unit,
    onDubOriginalVolume: (Float) -> Unit,
    onPlaybackSpeed: (Float) -> Unit,
    onOpenXyAutoEqualizer: () -> Unit,
    onLinkXyAutoEqualizer: () -> Unit,
    onOpenXyCarSettings: () -> Unit,
    onCaptions: (Boolean) -> Unit,
    onGestures: (Boolean) -> Unit,
    onAutoHide: (Boolean) -> Unit,
    onQuality: (Int?) -> Unit,
    onResizeMode: (Int) -> Unit,
    onRotate: () -> Unit,
    onForcePortrait: (Boolean) -> Unit,
    onFullscreen: (Boolean) -> Unit,
    onPip: () -> Unit,
    onDismiss: () -> Unit
) {
    var playbackSpeedMenuExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Player settings") },
        text = {
            Column(
                Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Gestures", Modifier.weight(1f))
                    Switch(gestureEnabled, onGestures)
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Auto-hide controls", Modifier.weight(1f))
                    Switch(autoHideControls, onAutoHide)
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (hasCaptions) "Captions" else "Captions unavailable", Modifier.weight(1f))
                    Switch(captionsEnabled, onCaptions, enabled = hasCaptions)
                }
                if (hasCaptions) {
                    var captionMenuExpanded by remember { mutableStateOf(false) }
                    Text("Caption language", fontWeight = FontWeight.SemiBold)
                    Box {
                        OutlinedButton(onClick = { captionMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                when (captionLanguageTag.substringBefore('-').lowercase(Locale.US)) {
                                    "auto" -> "Auto"
                                    "en" -> "English"
                                    "ur" -> "Urdu"
                                    else -> availableSubtitles.firstOrNull {
                                        it.languageTag == captionLanguageTag
                                    }?.displayName ?: captionLanguageTag
                                }
                            )
                            Spacer(Modifier.weight(1f))
                            Icon(Icons.Default.ArrowDropDown, null)
                        }
                        DropdownMenu(expanded = captionMenuExpanded, onDismissRequest = { captionMenuExpanded = false }) {
                            DropdownMenuItem(
                                text = { Text("Auto") },
                                onClick = { captionMenuExpanded = false; onCaptionLanguage("auto") }
                            )
                            listOf("en" to "English", "ur" to "Urdu").forEach { (tag, label) ->
                                val track = availableSubtitles.firstOrNull {
                                    it.languageTag.substringBefore('-').equals(tag, ignoreCase = true)
                                }
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            label + if (track?.autoGenerated == true) " • Auto-translated" else ""
                                        )
                                    },
                                    onClick = { captionMenuExpanded = false; onCaptionLanguage(tag) }
                                )
                            }
                        }
                    }
                }

                HorizontalDivider()
                Text("Playback speed", fontWeight = FontWeight.Bold)
                Box {
                    OutlinedButton(
                        onClick = { playbackSpeedMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (kotlin.math.abs(playbackSpeed - 1.0f) < 0.01f) {
                                "1.0x · Normal"
                            } else {
                                playbackSpeedLabel(playbackSpeed)
                            }
                        )
                        Spacer(Modifier.weight(1f))
                        Icon(
                            if (playbackSpeedMenuExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                            null
                        )
                    }
                    DropdownMenu(
                        expanded = playbackSpeedMenuExpanded,
                        onDismissRequest = { playbackSpeedMenuExpanded = false }
                    ) {
                        PLAYBACK_SPEED_OPTIONS.forEach { speed ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (kotlin.math.abs(playbackSpeed - speed) < 0.01f) {
                                            Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                        }
                                        Text(
                                            if (kotlin.math.abs(speed - 1.0f) < 0.01f) {
                                                "1.0x · Normal"
                                            } else {
                                                playbackSpeedLabel(speed)
                                            }
                                        )
                                    }
                                },
                                onClick = {
                                    playbackSpeedMenuExpanded = false
                                    onPlaybackSpeed(speed)
                                }
                            )
                        }
                    }
                }

                Text("XY AUTO system sound", fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = onOpenXyAutoEqualizer, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Equalizer, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Open XY AUTO Equalizer")
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Default.ChevronRight, null)
                }
                OutlinedButton(onClick = onLinkXyAutoEqualizer,
                    modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Link, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Manually select or change EQ shortcut")
                }
                OutlinedButton(onClick = onOpenXyCarSettings,
                    modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.DirectionsCar, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Open original Car Settings")
                }

                HorizontalDivider()
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Live Dub", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Switch(liveDubEnabled, onLiveDub)
                }

                var dubMethodMenuExpanded by remember { mutableStateOf(false) }
                Text("Dubbing method", fontWeight = FontWeight.SemiBold)
                Box {
                    val methodLabel = when (dubMethod) {
                        "audio" -> "Audio (Whisper)"
                        "captions" -> "Captions"
                        else -> "Auto • prefer captions"
                    }
                    OutlinedButton(onClick = { dubMethodMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(methodLabel)
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Default.ArrowDropDown, null)
                    }
                    DropdownMenu(expanded = dubMethodMenuExpanded, onDismissRequest = { dubMethodMenuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Auto • prefer captions") },
                            onClick = { dubMethodMenuExpanded = false; onDubMethod("auto") }
                        )
                        DropdownMenuItem(
                            text = { Text("Captions") },
                            onClick = { dubMethodMenuExpanded = false; onDubMethod("captions") }
                        )
                        DropdownMenuItem(
                            text = { Text("Audio (Whisper)") },
                            onClick = { dubMethodMenuExpanded = false; onDubMethod("audio") }
                        )
                    }
                }

                Text("Dub source", fontWeight = FontWeight.SemiBold)
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = dubSourceCode == "auto",
                        onClick = { onDubSource("auto") },
                        label = { Text("Auto") }
                    )
                    LiveDubLanguages.supported.forEach { lang ->
                        val present = availableSubtitles.any { it.languageTag.substringBefore('-').equals(lang.code, ignoreCase = true) }
                        FilterChip(
                            selected = dubSourceCode == lang.code,
                            onClick = { onDubSource(lang.code) },
                            enabled = true,
                            label = { Text(lang.label) }
                        )
                    }
                }

                Text("Dub target", fontWeight = FontWeight.SemiBold)
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LiveDubLanguages.supported.forEach { lang ->
                        FilterChip(
                            selected = dubTargetCode == lang.code,
                            onClick = { onDubTarget(lang.code) },
                            label = { Text(lang.label) }
                        )
                    }
                }

                Text("Voice profile", fontWeight = FontWeight.SemiBold)
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LiveDubVoiceProfiles.supported.forEach { voice ->
                        FilterChip(
                            selected = dubVoiceProfile == voice.id,
                            onClick = { onDubVoiceProfile(voice.id) },
                            label = { Text(voice.label) }
                        )
                    }
                }

                Text("Original audio while dubbing: ${(dubOriginalVolume * 100).toInt()}%", fontSize = 12.sp)
                Slider(
                    value = dubOriginalVolume,
                    onValueChange = onDubOriginalVolume,
                    valueRange = 0f..0.45f
                )
                HorizontalDivider()
                CompactQualityDropdown(
                    selected = if (autoQuality) "Auto" else currentQuality,
                    options = GlobalVideoQuality.options,
                    label = "App-wide video quality", display = GlobalVideoQuality::display,
                    onSelect = { onQuality(GlobalVideoQuality.height(it)) }
                )

                Text("Video size / aspect", fontWeight = FontWeight.Bold)
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        AspectRatioFrameLayout.RESIZE_MODE_FIT to "Fit",
                        AspectRatioFrameLayout.RESIZE_MODE_ZOOM to "Zoom",
                        AspectRatioFrameLayout.RESIZE_MODE_FILL to "Stretch"
                    ).forEach { (mode, label) ->
                        FilterChip(selected = resizeMode == mode, onClick = { onResizeMode(mode) }, label = { Text(label) })
                    }
                }

                OutlinedButton(onClick = onRotate, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.ScreenRotation, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Switch portrait / landscape")
                }

                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Force portrait", Modifier.weight(1f))
                    Switch(checked = forcePortrait, onCheckedChange = onForcePortrait)
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Fullscreen", Modifier.weight(1f))
                    Switch(fullscreen, onFullscreen)
                }
                Button(onClick = onPip, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.PictureInPictureAlt, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Enter Picture-in-Picture")
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}

@OptIn(UnstableApi::class)
@Composable
private fun HoldSeekButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    direction: Int,
    exoPlayer: ExoPlayer,
    duration: Long,
    seekIntervalSeconds: Int
) {
    var holding by remember { mutableStateOf(false) }
    LaunchedEffect(holding) {
        while (holding) {
            val target = exoPlayer.currentPosition + direction * 350L
            exoPlayer.seekTo(target.coerceIn(0L, duration.coerceAtLeast(0L)))
            delay(60)
        }
    }
    IconButton(
        onClick = {
            val target = exoPlayer.currentPosition + direction * seekIntervalSeconds.coerceIn(5, 60) * 1_000L
            exoPlayer.seekTo(target.coerceIn(0L, duration.coerceAtLeast(0L)))
        },
        modifier = Modifier.size(44.dp).pointerInput(direction, duration, seekIntervalSeconds) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val releasedQuickly = withTimeoutOrNull(450L) { waitForUpOrCancellation() } != null
                if (!releasedQuickly) {
                    holding = true
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                    }
                    holding = false
                }
            }
        }
    ) {
        Icon(icon, contentDescription, tint = Color.White, modifier = Modifier.size(34.dp))
    }
}

@Composable
private fun SeekPreviewThumbnail(
    fraction: Float,
    durationMs: Long,
    storyboard: YoutubeStreamResolver.PreviewStoryboard?,
    chapters: List<YoutubeStreamResolver.Chapter>,
    fallbackThumbnailUrl: String
) {
    val normalized = fraction.coerceIn(0f, 1f)
    val positionMs = (normalized * durationMs.coerceAtLeast(0L)).toLong()
    val previewWidth = 160.dp
    val storyboardHeight = storyboard?.let {
        (160f * it.frameHeight.toFloat() / it.frameWidth.coerceAtLeast(1).toFloat()).dp
    } ?: 90.dp
    val previewHeight = storyboardHeight.coerceIn(76.dp, 110.dp)
    val chapter = chapters.lastOrNull { it.startTimeSeconds * 1_000L <= positionMs }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = Color.Black.copy(alpha = .92f),
            shape = RoundedCornerShape(10.dp),
            tonalElevation = 4.dp
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(previewWidth, previewHeight)
                        .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                        .background(Color.Black)
                ) {
                    if (storyboard != null && storyboard.urls.isNotEmpty()) {
                        val frameDuration = storyboard.durationPerFrameMs.coerceAtLeast(1)
                        val frameNumber = (positionMs / frameDuration)
                            .toInt()
                            .coerceIn(0, (storyboard.totalCount - 1).coerceAtLeast(0))
                        val framesPerPage = (storyboard.framesPerPageX * storyboard.framesPerPageY).coerceAtLeast(1)
                        val page = (frameNumber / framesPerPage).coerceIn(0, storyboard.urls.lastIndex)
                        val relative = frameNumber % framesPerPage
                        val column = relative % storyboard.framesPerPageX.coerceAtLeast(1)
                        val row = relative / storyboard.framesPerPageX.coerceAtLeast(1)
                        val sheetWidth = previewWidth * storyboard.framesPerPageX.toFloat()
                        val sheetHeight = previewHeight * storyboard.framesPerPageY.toFloat()

                        AsyncImage(
                            model = storyboard.urls[page],
                            contentDescription = "Seek preview",
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier
                                .requiredSize(sheetWidth, sheetHeight)
                                .offset(
                                    x = (-previewWidth.value * column).dp,
                                    y = (-previewHeight.value * row).dp
                                )
                        )
                    } else if (fallbackThumbnailUrl.isNotBlank()) {
                        AsyncImage(
                            model = fallbackThumbnailUrl,
                            contentDescription = "Seek preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                Row(
                    modifier = Modifier.width(previewWidth).padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        formatDuration(positionMs),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                    chapter?.title?.takeIf { it.isNotBlank() }?.let { title ->
                        Spacer(Modifier.width(7.dp))
                        Text(
                            title,
                            color = Color.White.copy(alpha = .82f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 9.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(3.dp))
    }
}

@Composable
private fun CompactSeekBar(
    progress: Float,
    bufferedProgress: Float = 0f,
    chapterFractions: List<Float> = emptyList(),
    sponsorRanges: List<Pair<Float, Float>> = emptyList(),
    onScrubChange: (Float?) -> Unit,
    onSeekFinished: (Float) -> Unit
) {
    val normalized = progress.coerceIn(0f, 1f)
    val name = LocalDeckThemeProfile.current.name
    val seek = ThemePlayerIdentities.of(name)
    val desktopSeek = name == "YouTube Desktop"
    val seekColor = if (name.startsWith("YouTube")) Color(0xFFFF0033) else TubeDeckAccentCyan
    val trackCap = if(seek.roundTrack)StrokeCap.Round else StrokeCap.Butt
    Canvas(
        modifier = Modifier.fillMaxWidth()
            .height(20.dp)
            .pointerInput(chapterFractions, sponsorRanges) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var latest = 0f
                    fun update(x: Float) {
                        if (size.width > 0) {
                            latest = (x / size.width.toFloat()).coerceIn(0f, 1f)
                            onScrubChange(latest)
                        }
                    }
                    update(down.position.x)
                    down.consume()
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        update(change.position.x)
                        change.consume()
                        if (!change.pressed) break
                    }
                    onSeekFinished(latest)
                    onScrubChange(null)
                }
            }
    ) {
        val y = size.height / 2f
        val activeX = size.width * normalized
        drawLine(
            color = Color.White.copy(alpha = .32f),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = seek.trackDp.dp.toPx(),
            cap = trackCap
        )
        if (bufferedProgress > normalized) drawLine(color = Color.White.copy(alpha = .58f),
            start = Offset(0f, y), end = Offset(size.width * bufferedProgress.coerceIn(0f, 1f), y), strokeWidth = seek.trackDp.dp.toPx(), cap = trackCap)
        sponsorRanges.forEach { range ->
            val startX = size.width * range.first.coerceIn(0f, 1f)
            val endX = size.width * range.second.coerceIn(0f, 1f)
            if (endX > startX) {
                drawLine(
                    color = TubeDeckAccentMint,
                    start = Offset(startX, y),
                    end = Offset(endX, y),
                    strokeWidth = 5.dp.toPx(),
                    cap = StrokeCap.Butt
                )
            }
        }
        chapterFractions.forEach { fraction ->
            val x = size.width * fraction.coerceIn(0f, 1f)
            drawLine(
                color = Color.White.copy(alpha = .82f),
                start = Offset(x, y - 5.dp.toPx()),
                end = Offset(x, y + 5.dp.toPx()),
                strokeWidth = 1.5.dp.toPx()
            )
        }
        drawLine(
            color = seekColor,
            start = Offset(0f, y),
            end = Offset(activeX, y),
            strokeWidth = seek.trackDp.dp.toPx(),
            cap = trackCap
        )
        val radius=seek.thumbDp.dp.toPx()
        when(seek.thumb) {
            SeekThumb.CIRCLE -> drawCircle(color=seekColor,radius=radius,center=Offset(activeX,y))
            SeekThumb.BAR -> drawLine(color=seekColor,start=Offset(activeX,y-radius),end=Offset(activeX,y+radius),strokeWidth=3.dp.toPx(),cap=StrokeCap.Round)
            SeekThumb.SQUARE -> drawRect(color=seekColor,topLeft=Offset(activeX-radius,y-radius),size=androidx.compose.ui.geometry.Size(radius*2,radius*2))
        }
    }
}

@Composable
private fun FadeVisibility(
    visible: Boolean,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(visible = visible, enter = if (LocalDeckVisuals.current.motion) fadeIn() else EnterTransition.None, exit = if (LocalDeckVisuals.current.motion) fadeOut() else ExitTransition.None) {
        content()
    }
}

private fun chooseDubSourceTag(
    resolved: YoutubeStreamResolver.ResolvedMedia?,
    requestedCode: String
): String? {
    val subtitles = resolved?.subtitles.orEmpty()
    if (requestedCode != "auto") {
        return subtitles.firstOrNull {
            it.languageTag.substringBefore('-').equals(requestedCode, ignoreCase = true)
        }?.languageTag ?: requestedCode
    }
    if (subtitles.isEmpty()) return null

    // Prefer a human-created supported track, then an auto-generated supported track. English
    // is not forced, so the video's original-language captions can remain the source whenever
    // the extractor exposes them first.
    return subtitles.firstOrNull { !it.autoGenerated && LiveDubLanguages.byCode(it.languageTag) != null }?.languageTag
        ?: subtitles.firstOrNull { LiveDubLanguages.byCode(it.languageTag) != null }?.languageTag
}

private fun isPipMode(activity: Activity?): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        activity?.isInPictureInPictureMode == true
    } else {
        false
    }
}

@OptIn(UnstableApi::class)
private fun selectResolvedOption(
    resolved: YoutubeStreamResolver.ResolvedMedia,
    requestedHeight: Int,
    compatibilityMode: Boolean
): YoutubeStreamResolver.VideoOption? {
    val candidates = if (compatibilityMode) {
        resolved.progressiveOptions.filter { it.videoMimeType == "video/mp4" && it.height <= 480 }
            .ifEmpty { resolved.options.filter { it.videoMimeType == "video/mp4" } }
            .ifEmpty { resolved.options }
    } else resolved.options
    val height = PlaybackQualityPolicy.chooseHeight(candidates.map { it.height }, requestedHeight, compatibilityMode)
    return candidates.firstOrNull { it.height == height }
}

private fun buildResolvedSource(
    factory: DefaultDataSource.Factory,
    resolved: YoutubeStreamResolver.ResolvedMedia,
    option: YoutubeStreamResolver.VideoOption
): MediaSource {
    val subtitles = resolved.subtitles.map { subtitle ->
        SubtitleConfiguration.Builder(Uri.parse(subtitle.url))
            .setMimeType(subtitle.mimeType)
            .setLanguage(subtitle.languageTag)
            .setLabel(subtitle.displayName)
            .build()
    }
    val videoItem = MediaItem.Builder()
        .setUri(Uri.parse(option.videoUrl))
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(resolved.title)
                .build()
        )
        .setSubtitleConfigurations(subtitles)
        .build()
    // DefaultMediaSourceFactory is responsible for merging side-loaded subtitle sources.
    val videoSource = DefaultMediaSourceFactory(factory).createMediaSource(videoItem)
    val audioUrl = option.audioUrl
    if (audioUrl.isNullOrBlank()) return videoSource
    val audioItem = MediaItem.fromUri(Uri.parse(audioUrl))
    val audioSource = ProgressiveMediaSource.Factory(factory).createMediaSource(audioItem)
    return MergingMediaSource(videoSource, audioSource)
}

private fun isTvLikePlaybackDevice(context: Context): Boolean {
    val uiType = context.resources.configuration.uiMode and Configuration.UI_MODE_TYPE_MASK
    val leanback = runCatching {
        context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_LEANBACK)
    }.getOrDefault(false)
    val television = runCatching {
        context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_TELEVISION)
    }.getOrDefault(false)
    return uiType == Configuration.UI_MODE_TYPE_TELEVISION || leanback || television
}

private fun chooseFastStartHeight(
    resolved: YoutubeStreamResolver.ResolvedMedia,
    autoTargetHeight: Int
): Int {
    val progressiveHeights = resolved.progressiveOptions
        .map { it.height }
        .filter { it > 0 }
        .distinct()
        .sorted()

    if (progressiveHeights.isEmpty()) return autoTargetHeight

    // Prefer a single progressive audio+video representation for startup. This avoids waiting
    // for two independent adaptive sources to buffer/merge before the first frame. Higher
    // extracted resolutions remain available through the quality chooser.
    return progressiveHeights
        .filter { it <= autoTargetHeight }
        .maxOrNull()
        ?: progressiveHeights.first()
}

private fun chooseAutoHeight(context: Context, heights: List<Int>, measuredBitrate: Long): Int {
    if (heights.isEmpty()) return 720
    val available = heights.distinct().sorted()
    val connectionEstimate = runCatching {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork ?: return@runCatching 0L
        val capabilities = manager.getNetworkCapabilities(network) ?: return@runCatching 0L
        val linkEstimate = capabilities.linkDownstreamBandwidthKbps.toLong().coerceAtLeast(0L) * 1000L
        when {
            linkEstimate > 0L -> linkEstimate
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> 5_000_000L
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> 12_000_000L
            else -> 7_000_000L
        }
    }.getOrDefault(0L)

    val measured = measuredBitrate.takeIf { it in 250_000L..500_000_000L } ?: 0L
    val estimate = when {
        measured > 0L && connectionEstimate > 0L -> minOf(measured, connectionEstimate)
        measured > 0L -> measured
        connectionEstimate > 0L -> connectionEstimate
        else -> 6_000_000L
    }
    val budget = (estimate * 0.68).toLong()
    val targetHeight = when {
        budget >= 35_000_000L -> 4320
        budget >= 16_000_000L -> 2160
        budget >= 8_000_000L -> 1440
        budget >= 4_500_000L -> 1080
        budget >= 2_500_000L -> 720
        budget >= 1_200_000L -> 480
        budget >= 650_000L -> 360
        budget >= 350_000L -> 240
        else -> 144
    }
    return available.filter { it <= targetHeight }.maxOrNull() ?: available.first()
}

private fun nextResizeMode(current: Int): Int = when (current) {
    AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
    AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_FILL
    else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
}

private fun resizeModeLabel(mode: Int): String = when (mode) {
    AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> "Zoom"
    AspectRatioFrameLayout.RESIZE_MODE_FILL -> "Stretch"
    else -> "Fit"
}

private val PLAYBACK_SPEED_OPTIONS = listOf(
    1.0f,
    0.25f, 0.5f, 0.75f,
    1.25f, 1.5f, 1.75f, 2.0f,
    2.5f, 3.0f, 3.5f, 4.0f, 4.5f, 5.0f
)

private fun playbackSpeedLabel(speed: Float): String =
    if (kotlin.math.abs(speed - kotlin.math.round(speed)) < 0.01f) {
        String.format(Locale.US, "%.1fx", speed)
    } else {
        String.format(Locale.US, "%.2fx", speed).trimEnd('0').replace(".x", "x")
    }

private fun setFullscreen(activity: Activity, fullscreen: Boolean) {
    val window = activity.window
    WindowCompat.setDecorFitsSystemWindows(window, false)
    val controller = WindowCompat.getInsetsController(window, window.decorView)
    controller.systemBarsBehavior =
        androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

    // Only an explicit fullscreen player view may hide Android system bars.
    // Blackout is a separate opaque panel; linking it to immersive mode summoned
    // Android's first-use confirmation window above the blackout mask.
    if (fullscreen) {
        controller.hide(WindowInsetsCompat.Type.systemBars())
    } else {
        controller.show(WindowInsetsCompat.Type.systemBars())
    }
}

private fun formatDuration(millis: Long): String {
    val totalSeconds = (millis / 1000).coerceAtLeast(0)
    val hours = totalSeconds / 3_600
    val minutes = (totalSeconds % 3_600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}



@Composable
private fun DesktopWatchAction(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, selected: Boolean = false, action: () -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Surface(shape = shape, color = if (selected) TubeDeckTextPrimary else TubeDeckSurfaceVariant,
        modifier = Modifier.tvInputHighlight(shape).clickable(onClick = action)) {
        Row(Modifier.heightIn(min = 40.dp).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val foreground = if (selected) TubeDeckBackground else TubeDeckTextPrimary
            Icon(icon, null, tint = foreground, modifier = Modifier.size(17.dp))
            Text(label, color = foreground, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1)
        }
    }
}
