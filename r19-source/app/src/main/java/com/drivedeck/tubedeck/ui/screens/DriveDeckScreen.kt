@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.drivedeck.tubedeck.ui.screens

import androidx.activity.compose.BackHandler

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import coil.compose.AsyncImage
import com.drivedeck.tubedeck.auth.GoogleAccountProfile
import com.drivedeck.tubedeck.data.model.HomeVideo
import com.drivedeck.tubedeck.data.model.OfflineMedia
import com.drivedeck.tubedeck.data.model.PlaylistCandidate
import com.drivedeck.tubedeck.player.YoutubeSearchPolicy
import com.drivedeck.tubedeck.ui.components.GoogleAccountButton
import com.drivedeck.tubedeck.ui.components.SearchAssistField
import com.drivedeck.tubedeck.ui.components.isTvLikeNavigationDevice
import com.drivedeck.tubedeck.ui.components.tvInputHighlight
import com.drivedeck.tubedeck.ui.theme.*
import java.util.Locale

@Composable
fun DriveDeckScreen(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onExecuteSearch: (String) -> Unit,
    onOpenDownloads: () -> Unit,
    googleAccount: GoogleAccountProfile? = null,
    onGoogleAccountClick: () -> Unit = {},
    recentSearches: List<String> = emptyList(),
    onRemoveRecentSearch: (String) -> Unit = {},
    onClearRecentSearches: () -> Unit = {},
    watchHistory: List<HomeVideo> = emptyList(),
    suggestedVideos: List<HomeVideo> = emptyList(),
    trendingVideos: List<HomeVideo> = emptyList(),
    liveNowVideos: List<HomeVideo> = emptyList(),
    liveNowStatus: String = "",
    liveSearchResults: List<HomeVideo> = emptyList(),
    liveSearchQuery: String = "",
    liveSearchStatus: String = "",
    videoSearchResults: List<HomeVideo> = emptyList(),
    videoSearchQuery: String = "",
    videoSearchStatus: String = "",
    playlistMode: Boolean = false,
    playlistResults: List<PlaylistCandidate> = emptyList(),
    playlistSearchQuery: String = "",
    playlistSearchStatus: String = "",
    onOpenPlaylist: (PlaylistCandidate) -> Unit = {},
    suggestionsEnabled: Boolean = true,
    historyEnabled: Boolean = true,
    trendingEnabled: Boolean = true,
    offlineEnabled: Boolean = false,
    offlineVideos: List<OfflineMedia> = emptyList(),
    onPlayOffline: (OfflineMedia) -> Unit = {},
    countryCode: String = "US",
    trendingStatus: String = "",
    viewStateKey: String = "home",
    onRefreshFeed: () -> Unit = {},
    onLoadMoreHomeFeed: (String) -> Unit = {},
    moreFeedsLoading: Set<String> = emptySet(),
    moreFeedsExhausted: Set<String> = emptySet(),
    moreFeedsPageVersion: Map<String, Long> = emptyMap(),
    onClearLiveSearch: () -> Unit = {},
    onClearVideoSearch: () -> Unit = {},
    videoSearchCanLoadMore: Boolean = false,
    onLoadMoreVideoSearch: () -> Unit = {},
    onOpenWebSearch: (String) -> Unit = {},
    onOpenVideo: (HomeVideo) -> Unit = {},
    onClearHistory: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val deckTheme = LocalDeckThemeProfile.current
    if (deckTheme.name in listOf("AXIS","AURA") && !playlistMode) {
        IndependentWorkspace(deckTheme.name, searchQuery, onSearchQueryChange, onExecuteSearch, recentSearches,
            onRemoveRecentSearch, onClearRecentSearches, googleAccount, onGoogleAccountClick,
            if(historyEnabled) watchHistory else emptyList(), if(suggestionsEnabled) suggestedVideos else emptyList(),
            if(trendingEnabled) trendingVideos else emptyList(), liveNowVideos,
            if(liveSearchQuery.isNotBlank()) liveSearchQuery else videoSearchQuery,
            if(liveSearchQuery.isNotBlank()) liveSearchResults else videoSearchResults,
            if(liveSearchQuery.isNotBlank()) liveSearchStatus else videoSearchStatus,
            if(liveSearchQuery.isNotBlank()) onClearLiveSearch else onClearVideoSearch,
            liveSearchQuery.isBlank() && videoSearchCanLoadMore, onLoadMoreVideoSearch, onOpenWebSearch,
            if(offlineEnabled) offlineVideos else emptyList(), onPlayOffline, onOpenDownloads,
            onOpenVideo, onRefreshFeed, onClearHistory, onLoadMoreHomeFeed, moreFeedsLoading, moreFeedsExhausted,
            modifier)
        return
    }
    if (deckTheme.name == "NOVA" && !playlistMode) {
        NovaWorkspace(searchQuery, onSearchQueryChange, onExecuteSearch, recentSearches,
            onRemoveRecentSearch, onClearRecentSearches, googleAccount, onGoogleAccountClick,
            if(historyEnabled) watchHistory else emptyList(), if(suggestionsEnabled) suggestedVideos else emptyList(),
            if(trendingEnabled) trendingVideos else emptyList(), liveNowVideos,
            if(liveSearchQuery.isNotBlank()) liveSearchQuery else videoSearchQuery,
            if(liveSearchQuery.isNotBlank()) liveSearchResults else videoSearchResults,
            if(liveSearchQuery.isNotBlank()) liveSearchStatus else videoSearchStatus,
            if(liveSearchQuery.isNotBlank()) onClearLiveSearch else onClearVideoSearch,
            liveSearchQuery.isBlank() && videoSearchCanLoadMore, onLoadMoreVideoSearch, onOpenWebSearch,
            if(offlineEnabled) offlineVideos else emptyList(), onPlayOffline, onOpenDownloads,
            onOpenVideo, onRefreshFeed, onClearHistory, onLoadMoreHomeFeed, moreFeedsLoading, moreFeedsExhausted,
            modifier)
        return
    }
    val localVideos = remember(offlineVideos) {
        offlineVideos.filterNot { it.isAudioOnly }.sortedByDescending { it.downloadDate }
    }
    val homeLazyState = rememberLazyListState()
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    // Theme is a third, explicit composition. List and Tiles remain strict overrides.
    var homeViewMode by rememberSaveable("r23-list-default",viewStateKey, deckTheme.name) { mutableStateOf("List") }
    val themedHome = homeViewMode == "Theme" && !playlistMode
    val listView = homeViewMode == "List" || (homeViewMode == "Theme" &&
        (deckTheme.homeLayout == DeckHomeLayout.FEED_COLUMNS ||
            (playlistMode && deckTheme.geometry == DeckCardGeometry.COMPACT)))
    val context = LocalContext.current
    val tvNavigation = remember(context) { isTvLikeNavigationDevice(context) }
    val firstVideoFocus = remember { FocusRequester() }
    val searchResultFocus = remember { FocusRequester() }
    var selectedSearchVideoId by rememberSaveable(viewStateKey) { mutableStateOf("") }
    val activeSearchVideos = when {
        liveSearchQuery.isNotBlank() -> liveSearchResults
        videoSearchQuery.isNotBlank() -> videoSearchResults
        else -> emptyList()
    }
    val hasTvSearchResults = activeSearchVideos.isNotEmpty()
    val searchResultTargetId = selectedSearchVideoId.takeIf { id ->
        activeSearchVideos.any { it.videoId == id }
    } ?: activeSearchVideos.firstOrNull()?.videoId
    LaunchedEffect(tvNavigation, playlistMode, liveSearchQuery, videoSearchQuery, hasTvSearchResults) {
        if (tvNavigation && !playlistMode && hasTvSearchResults) {
            repeat(4) {
                delay(80)
                if (runCatching { searchResultFocus.requestFocus() }.isSuccess) return@LaunchedEffect
            }
        }
    }
    // Remember actual selection, not merely that focus was initialized. The
    // SaveableStateProvider in MainActivity restores this when returning from video.
    var selectedHomeFeed by rememberSaveable(viewStateKey) { mutableStateOf("") }
    var selectedHomeVideoId by rememberSaveable(viewStateKey) { mutableStateOf("") }
    val feeds = listOf(
        "History" to if (historyEnabled) watchHistory else emptyList(),
        "Relevant" to if (suggestionsEnabled) suggestedVideos else emptyList(),
        "Trending" to if (trendingEnabled) trendingVideos else emptyList()
    )
    val selectedIsAvailable = feeds.any { (feed, videos) ->
        feed == selectedHomeFeed && videos.any { it.videoId == selectedHomeVideoId }
    }
    val chosenFeedAndVideo = if (selectedIsAvailable) {
        selectedHomeFeed to selectedHomeVideoId
    } else {
        feeds.firstOrNull { it.second.isNotEmpty() }?.let { it.first to it.second.first().videoId }
    }
    val focusFeed = chosenFeedAndVideo?.first
    val focusVideoId = chosenFeedAndVideo?.second

    LaunchedEffect(tvNavigation, playlistMode, focusFeed != null, hasTvSearchResults, homeViewMode, deckTheme.name) {
        if (tvNavigation && !playlistMode && !hasTvSearchResults && focusFeed != null &&
            (!themedHome || deckTheme.homeLayout in setOf(DeckHomeLayout.FEED_COLUMNS, DeckHomeLayout.TV_SHELVES))) {
            // First frame may precede feed data or the LazyColumn item mount.
            repeat(4) {
                delay(80)
                if (runCatching { firstVideoFocus.requestFocus() }.isSuccess) return@LaunchedEffect
            }
        }
    }

    val searchStateHolder = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    if (!tvNavigation && !playlistMode && (videoSearchQuery.isNotBlank() || liveSearchQuery.isNotBlank()) &&
        !(themedHome && deckTheme.name in setOf("YouTube Desktop", "YouTube Classic"))) {
        val liveActive = liveSearchQuery.isNotBlank()
        searchStateHolder.SaveableStateProvider("native-search") {
            DesktopHome(searchQuery, onSearchQueryChange, onExecuteSearch, recentSearches,
                onRemoveRecentSearch, onClearRecentSearches, googleAccount, onGoogleAccountClick,
                emptyList(), emptyList(), "",
                if (liveActive) liveSearchQuery else videoSearchQuery,
                if (liveActive) liveSearchResults else videoSearchResults,
                if (liveActive) liveSearchStatus else videoSearchStatus,
                if (liveActive) onClearLiveSearch else onClearVideoSearch, onOpenWebSearch,
                !liveActive && videoSearchCanLoadMore, onLoadMoreVideoSearch,
                emptyList(), onPlayOffline, onOpenDownloads, onRefreshFeed, onClearHistory,
                onLoadMoreHomeFeed, moreFeedsLoading, moreFeedsExhausted, moreFeedsPageVersion,
                onOpenVideo, { homeViewMode = it }, modifier, mobile = true, viewMode=homeViewMode)
        }
        return
    }

    if (themedHome && (deckTheme.name == "YouTube Desktop" || (deckTheme.name == "YouTube Classic" && !tvNavigation))) {
        val desktopFeeds = feeds.filter { (name, _) -> when (name) {
            "History" -> historyEnabled; "Relevant" -> suggestionsEnabled; else -> trendingEnabled
        } }
        val liveSearchActive = liveSearchQuery.isNotBlank()
        DesktopHome(searchQuery, onSearchQueryChange, onExecuteSearch, recentSearches,
            onRemoveRecentSearch, onClearRecentSearches, googleAccount, onGoogleAccountClick,
            desktopFeeds, liveNowVideos, liveNowStatus,
            if (liveSearchActive) liveSearchQuery else videoSearchQuery,
            if (liveSearchActive) liveSearchResults else videoSearchResults,
            if (liveSearchActive) liveSearchStatus else videoSearchStatus,
            if (liveSearchActive) onClearLiveSearch else onClearVideoSearch, onOpenWebSearch,
            !liveSearchActive && videoSearchCanLoadMore, onLoadMoreVideoSearch,
            if (offlineEnabled) localVideos else emptyList(), onPlayOffline, onOpenDownloads,
            onRefreshFeed, onClearHistory, onLoadMoreHomeFeed, moreFeedsLoading, moreFeedsExhausted,
            moreFeedsPageVersion, onOpenVideo, { homeViewMode = it }, modifier, mobile = deckTheme.name == "YouTube Classic", viewMode=homeViewMode)
        return
    }

    // Shared feed rendering preserves focus and paging; the global mode controls every category.
    @Composable
    fun HomePane(
        feed: String,
        paneModifier: Modifier,
        listHeight: androidx.compose.ui.unit.Dp
    ) {
        val active = when (feed) {
            "History" -> historyEnabled
            "Relevant" -> suggestionsEnabled
            else -> trendingEnabled
        }
        val videos = when (feed) {
            "History" -> watchHistory
            "Relevant" -> suggestedVideos
            else -> trendingVideos
        }
        HomeFeedColumn(
            title = feed,
            videos = if (active) videos else emptyList(),
            onOpenVideo = onOpenVideo,
            listView = listView,
            enabled = active,
            horizontal = !listView,
            listHeight = listHeight,
            moreLoading = feed in moreFeedsLoading,
            loadMoreEnabled = feed !in moreFeedsExhausted,
            pageVersion = moreFeedsPageVersion[feed] ?: 0L,
            onLoadMore = { onLoadMoreHomeFeed(feed) },
            subtitle = if (feed == "Trending") countryCode else null,
            loading = feed == "Trending" && trendingStatus == "Loading",
            action = when (feed) {
                "History" -> if (active && watchHistory.isNotEmpty()) "Clear" else null
                else -> if (active) "Refresh" else null
            },
            onAction = if (feed == "History") onClearHistory else onRefreshFeed,
            firstItemFocus = if (focusFeed == feed && tvNavigation) firstVideoFocus else null,
            focusVideoId = if (focusFeed == feed) focusVideoId else null,
            onVideoFocused = { video ->
                selectedHomeFeed = feed
                selectedHomeVideoId = video.videoId
            },
            modifier = paneModifier
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .deckBackdrop()
    ) {
        if (landscape) {
            // A single 48dp row replaces the old two-row title/search header
            // plus a second row solely for list/tile switches.
            Surface(
                color = TubeDeckSurface,
                tonalElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .heightIn(min = deckTheme.toolbarHeightDp.dp)
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.SmartDisplay, "MyTube",
                            tint = TubeDeckAccentCyan, modifier = Modifier.size(24.dp))
                        Text("MyTube", color = TubeDeckTextPrimary,
                            fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Spacer(Modifier.weight(1f))
                        SearchAssistField(
                            query = searchQuery, onQueryChange = onSearchQueryChange,
                            onSearch = onExecuteSearch, recentSearches = recentSearches,
                            onRemoveRecentSearch = onRemoveRecentSearch, onClearRecentSearches = onClearRecentSearches,
                            placeholder = if (playlistMode) "Search playlists" else "Search YouTube",
                            iconOnly = true, modifier = Modifier.size(48.dp)
                        )
                        if (!playlistMode) IconButton(onClick = { homeViewMode = "Theme" }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Palette, "Theme view",
                                tint = if (themedHome) TubeDeckAccentCyan else TubeDeckTextSecondary,
                                modifier = Modifier.size(21.dp))
                        }
                        IconButton(onClick = { homeViewMode = "List" }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.ViewList, "List view",
                                tint = if (homeViewMode == "List") TubeDeckAccentCyan else TubeDeckTextSecondary,
                                modifier = Modifier.size(21.dp))
                        }
                        IconButton(onClick = { homeViewMode = "Tiles" }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.GridView, "Tiles view",
                                tint = if (homeViewMode == "Tiles") TubeDeckAccentCyan else TubeDeckTextSecondary,
                                modifier = Modifier.size(21.dp))
                        }
                        GoogleAccountButton(account = googleAccount,
                            onClick = onGoogleAccountClick)

                    }
                    // Search history now lives in the anchored suggestions menu.
                    
                }
            }
        } else {
            DriveDeckTopHeader(
                searchQuery = searchQuery,
                onSearchQueryChange = onSearchQueryChange,
                onSearch = onExecuteSearch,
                recentSearches = recentSearches,
                onRemoveRecentSearch = onRemoveRecentSearch,
                onClearRecentSearches = onClearRecentSearches,
                googleAccount = googleAccount,
                onGoogleAccountClick = onGoogleAccountClick,
                searchPlaceholder = if (playlistMode)
                    "Search playlists and Mixes" else "Search YouTube",
                autoFocus = false
            )
            ContentViewModeBar(
                mode = homeViewMode,
                onThemeView = if (playlistMode) null else ({ homeViewMode = "Theme" }),
                onListView = { homeViewMode = "List" },
                onCardView = { homeViewMode = "Tiles" }
            )
        }

        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val homeListHeight = (maxHeight - 108.dp).coerceIn(160.dp, 720.dp)
            LazyColumn(
                state = homeLazyState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (playlistMode) {
                    item {
                        PlaylistShelf(
                            title = if (playlistSearchQuery.isBlank()) "Playlists & Mixes" else "Results · $playlistSearchQuery",
                            playlists = playlistResults,
                            onOpenPlaylist = onOpenPlaylist,
                            listView = listView,
                            loading = playlistSearchStatus == "Loading",
                            emptyLabel = playlistSearchStatus.takeIf { it.isNotBlank() && it != "Loading" }
                        )
                    }
                } else if (liveSearchQuery.isNotBlank()) {
                    item {
                        HomeShelf(
                            "Live results · $liveSearchQuery",
                            liveSearchResults,
                            onOpenVideo,
                            listView = listView,
                            loading = liveSearchStatus == "Loading",
                            emptyLabel = liveSearchStatus.takeIf { it.isNotBlank() && it != "Loading" },
                            action = "Clear",
                            onAction = onClearLiveSearch,
                            firstResultFocus = if (tvNavigation) searchResultFocus else null,
                            focusVideoId = searchResultTargetId,
                            onVideoFocused = { selectedSearchVideoId = it.videoId }
                        )
                    }
                } else if (videoSearchQuery.isNotBlank()) {
                    item(key = "tv-native-search-results") {
                        HomeShelf(
                            "Results · $videoSearchQuery",
                            videoSearchResults,
                            onOpenVideo,
                            listView = listView,
                            loading = videoSearchStatus == "Loading",
                            emptyLabel = videoSearchStatus.takeIf { it.isNotBlank() && it != "Loading" },
                            action = "Back",
                            onAction = onClearVideoSearch,
                            firstResultFocus = if (tvNavigation) searchResultFocus else null,
                            focusVideoId = searchResultTargetId,
                            onVideoFocused = { selectedSearchVideoId = it.videoId }
                        )
                    }
                    if (videoSearchCanLoadMore) item(key = "native-more-results") {
                        TextButton(onClick = onLoadMoreVideoSearch, enabled = videoSearchStatus != "Loading",
                            modifier = Modifier.fillMaxWidth().tvInputHighlight(RoundedCornerShape(10.dp))) {
                            Text(if (videoSearchStatus == "Loading") "Loading…" else if (videoSearchStatus.isNotBlank()) "Retry search" else "Load more results")
                        }
                    }
                    item(key = "tv-web-search-fallback") {
                        TextButton(
                            onClick = { onOpenWebSearch(videoSearchQuery) },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                                .tvInputHighlight(RoundedCornerShape(10.dp))
                        ) { Text("Open web search instead") }
                    }
                }
                if (!playlistMode && liveSearchQuery.isBlank() &&
                    videoSearchQuery.isBlank()) {
                    val activeFeeds = listOfNotNull(
                        "History".takeIf { historyEnabled },
                        "Relevant".takeIf { suggestionsEnabled },
                        "Trending".takeIf { trendingEnabled },
                        "Offline".takeIf { offlineEnabled }
                    )
                    val onlineSections = feeds.filter { it.first in activeFeeds }
                    val distinctLayout = themedHome
                    if (distinctLayout) {
                        // Each layout renders its own content structure; local files remain a native shelf.
                        item(key = "theme-home-actions") {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.End) {
                                if (historyEnabled && watchHistory.isNotEmpty()) TextButton(onClick = onClearHistory) { Text("Clear history") }
                                if (suggestionsEnabled || trendingEnabled) TextButton(onClick = onRefreshFeed) { Text("Refresh") }
                            }
                        }
                        item(key = "theme-home-${deckTheme.homeLayout.name}") {
                            when (deckTheme.homeLayout) {
                                DeckHomeLayout.MOBILE_STREAM -> Column(Modifier.padding(horizontal = 8.dp)) {
                                    onlineSections.forEach { (feed, videos) ->
                                        key(feed) {
                                            Text(feed, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(vertical = 8.dp))
                                            if (videos.isEmpty()) Text("No videos yet", color = TubeDeckTextSecondary)
                                            PagedVideoRows(feed, videos, onOpenVideo, { onLoadMoreHomeFeed(feed) },
                                                moreFeedsPageVersion[feed] ?: 0L, feed in moreFeedsLoading,
                                                feed in moreFeedsExhausted, poster = true)
                                        }
                                    }
                                }
                                DeckHomeLayout.DESKTOP_GRID -> Column(Modifier.padding(horizontal = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    onlineSections.forEach { (feed, videos) -> key(feed) {
                                        DesktopGridFeed(feed, videos, onOpenVideo, { onLoadMoreHomeFeed(feed) },
                                            moreFeedsPageVersion[feed] ?: 0L, feed in moreFeedsLoading, feed in moreFeedsExhausted)
                                    } }
                                }
                                DeckHomeLayout.OLED_LIBRARY, DeckHomeLayout.EXPRESSIVE_DASHBOARD, DeckHomeLayout.AUTOMOTIVE_DASHBOARD, DeckHomeLayout.FEED_COLUMNS, DeckHomeLayout.TV_SHELVES ->
                                    PremiumHomeDashboard(deckTheme, onlineSections, onOpenVideo, onLoadMoreHomeFeed,
                                        moreFeedsPageVersion, moreFeedsLoading, moreFeedsExhausted,
                                        if (tvNavigation) firstVideoFocus else null, focusFeed, focusVideoId,
                                        { name, video -> selectedHomeFeed = name; selectedHomeVideoId = video.videoId })
                                DeckHomeLayout.HERO_BANNER -> MediaHeroLayout(onlineSections, onOpenVideo,
                                    onLoadMoreHomeFeed, moreFeedsPageVersion, moreFeedsLoading, moreFeedsExhausted)
                                DeckHomeLayout.MEDIA_LIBRARY -> MediaLibraryLayout(onlineSections, onOpenVideo,
                                    onLoadMoreHomeFeed, moreFeedsPageVersion, moreFeedsLoading, moreFeedsExhausted)
                                DeckHomeLayout.CATEGORY_SIDEBAR -> MediaCategoryLayout(onlineSections, onOpenVideo,
                                    onLoadMoreHomeFeed, moreFeedsPageVersion, moreFeedsLoading, moreFeedsExhausted)
                                DeckHomeLayout.FOCUS_SPOTLIGHT -> MediaSpotlightLayout(onlineSections, onOpenVideo,
                                    onLoadMoreHomeFeed, moreFeedsPageVersion, moreFeedsLoading, moreFeedsExhausted)
                                DeckHomeLayout.TEXT_FIRST -> MediaCompactListLayout(onlineSections, onOpenVideo,
                                    onLoadMoreHomeFeed, moreFeedsPageVersion, moreFeedsLoading, moreFeedsExhausted)
                                DeckHomeLayout.DISCOVERY_LANES -> MediaDiscoveryLayout(onlineSections, onOpenVideo,
                                    onLoadMoreHomeFeed, moreFeedsPageVersion, moreFeedsLoading, moreFeedsExhausted)
                                DeckHomeLayout.CINEMA_ROWS -> Column(Modifier.padding(horizontal = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val featured = onlineSections.firstNotNullOfOrNull { it.second.firstOrNull() }
                                    if (featured != null) {
                                        Text("NOW SHOWING", color = TubeDeckActionText, fontSize = 13.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
                                        Surface(shape = RoundedCornerShape(12.dp), color = TubeDeckSurface) {
                                            Column(Modifier.clickable { onOpenVideo(featured) }) {
                                                VideoThumbnail(featured, Modifier.fillMaxWidth().aspectRatio(2.2f))
                                                Text(featured.title, modifier = Modifier.padding(12.dp), fontFamily = deckTheme.fontFamily, color = TubeDeckTextPrimary, fontSize = 25.sp, lineHeight = 30.sp, softWrap = true)
                                            }
                                        }
                                    }
                                    onlineSections.forEach { (feed, videos) -> key(feed) {
                                        CinemaFeedSection(feed, videos, onOpenVideo, { onLoadMoreHomeFeed(feed) },
                                            moreFeedsPageVersion[feed] ?: 0L, feed in moreFeedsLoading, feed in moreFeedsExhausted)
                                    } }
                                }
                                else -> Unit // TV shelves and Glass columns use the lazy branches below.
                            }
                        }
                        if (offlineEnabled) item(key = "theme-home-offline") {
                            HomeOfflineShelf(localVideos, onPlayOffline, onOpenDownloads,
                                Modifier.fillMaxWidth().padding(horizontal = 8.dp))
                        }
                    } else if (listView) {
                        item(key = "home-list-columns") {
                            BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                                // Keep categories as independent vertical lists even on phones.
                                // Narrow displays can scroll sideways rather than squeeze text.
                                val gap = 6.dp
                                val count = activeFeeds.size.coerceAtLeast(1)
                                val width = ((maxWidth - gap * (count - 1)) / count.toFloat())
                                    .coerceAtLeast(104.dp)
                                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(gap),
                                    verticalAlignment = Alignment.Top) {
                                    activeFeeds.forEach { feed ->
                                        key(feed) {
                                            if (feed == "Offline") {
                                                HomeOfflineShelf(localVideos, onPlayOffline, onOpenDownloads,
                                                    Modifier.width(width), vertical = true, listHeight = homeListHeight)
                                            } else HomePane(feed, Modifier.width(width), homeListHeight)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Each category is its own full-width, horizontally scrollable shelf.
                        // A LazyRow measures the natural card height, including the entire title.
                        itemsIndexed(activeFeeds, key = { _, feed -> "home-tiles-$feed" }) { _, feed ->
                            val paneModifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                            if (feed == "Offline") {
                                HomeOfflineShelf(localVideos, onPlayOffline, onOpenDownloads,
                                    paneModifier, vertical = false, listHeight = homeListHeight)
                            } else HomePane(feed, paneModifier, homeListHeight)
                        }
                    }
                }
            }
        }
    }
}



/** Three independently composed premium dashboards, sharing only feed/data callbacks. */
@Composable
private fun PremiumHomeDashboard(
    profile: DeckThemeProfile,
    sections: List<Pair<String, List<HomeVideo>>>,
    onOpenVideo: (HomeVideo) -> Unit,
    onLoadMore: (String) -> Unit,
    pageVersions: Map<String, Long>,
    loading: Set<String>,
    exhausted: Set<String>,
    firstFocus: FocusRequester? = null,
    focusFeed: String? = null,
    focusVideoId: String? = null,
    onFocused: (String, HomeVideo) -> Unit = { _, _ -> }
) {
    var selectedCategory by rememberSaveable(profile.name) { mutableStateOf("Relevant") }
    val selected = sections.firstOrNull { it.first == selectedCategory } ?: sections.firstOrNull()
    val feature = selected?.second?.firstOrNull() ?: sections.firstNotNullOfOrNull { it.second.firstOrNull() }
    val gap = profile.contentGapDp.dp
    @Composable fun Categories() {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            sections.forEach { (name, _) ->
                FilterChip(selected = name == selected?.first, onClick = { selectedCategory = name },
                    label = { Text(if (name == "Relevant") "For you" else name, fontSize = if (profile.surfaceStyle == DeckSurfaceStyle.AUTOMOTIVE) 15.sp else 13.sp) })
            }
        }
    }
    @Composable fun Feature(video: HomeVideo, modifier: Modifier = Modifier) {
        val shape = RoundedCornerShape(profile.cornerRadiusDp.dp)
        Surface(modifier = modifier.clip(shape).tvInputHighlight(shape).clickable { onOpenVideo(video) },
            shape = shape, color = TubeDeckSurfaceVariant) {
            Box(Modifier.fillMaxWidth().aspectRatio(16f/9f)) {
                AsyncImage(model = video.thumbnailUrl, contentDescription = video.title, contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize())
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha=.88f)))))
                Column(Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                    Text("FEATURED", color = Color.White.copy(alpha=.82f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(video.title, color = Color.White, fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold, softWrap = true, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PlayArrow, "Play", tint = Color.White, modifier = Modifier.size(24.dp))
                        Text(video.channelTitle, color = Color.White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
    @Composable fun Lane(name: String, videos: List<HomeVideo>, width: androidx.compose.ui.unit.Dp) {
        MediaQuickLane(name, videos, onOpenVideo, { onLoadMore(name) }, tileWidth = width,
            pageVersion = pageVersions[name] ?: 0L, isLoading = name in loading, exhausted = name in exhausted,
            firstFocus = if (name == focusFeed) firstFocus else null, focusVideoId = focusVideoId,
            onFocused = { onFocused(name,it) })
    }
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = gap)) {
        val wide = maxWidth >= 600.dp
        val cardWidth = if (wide) 240.dp else 174.dp
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(gap)) {
            when (profile.homeLayout) {
                DeckHomeLayout.FEED_COLUMNS -> {
                    AuroraAtmosphere(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Aurora", color = TubeDeckTextPrimary, fontSize = 30.sp, fontWeight = FontWeight.Light, letterSpacing = 1.5.sp)
                            Text("YOUR PERSONAL VIDEO SPACE", color = TubeDeckActionText, fontSize = 10.sp, letterSpacing = 2.sp)
                            Categories()
                            feature?.let { Feature(it, Modifier.fillMaxWidth()) }
                        }
                    }
                    sections.forEach { (name,videos) -> Surface(shape=RoundedCornerShape(24.dp), color=TubeDeckSurfaceVariant.copy(alpha=.86f)) {
                        Column(Modifier.padding(12.dp)) { Lane(name,videos,if(wide) 220.dp else 160.dp) }
                    } }
                }
                DeckHomeLayout.TV_SHELVES -> {
                    Text("Watch on the big screen", color=TubeDeckTextPrimary, fontSize=28.sp, fontWeight=FontWeight.Bold)
                    sections.forEach { (name,videos) -> Lane(name,videos,if(wide) 300.dp else 228.dp) }
                }
                DeckHomeLayout.OLED_LIBRARY -> {
                    Text("Your media", color = TubeDeckTextPrimary, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
                    Categories()
                    selected?.let { (name,videos) ->
                        PagedVideoRows(name,videos,onOpenVideo,{onLoadMore(name)},pageVersions[name] ?: 0L,
                            name in loading,name in exhausted,compact = true)
                    }
                    // A single minimalist list, selected by category.
                }
                DeckHomeLayout.EXPRESSIVE_DASHBOARD -> {
                    Text("Discover something new", color = TubeDeckTextPrimary, fontSize = 27.sp, lineHeight = 33.sp, fontWeight = FontWeight.Bold)
                    Categories()
                    feature?.let { video ->
                        if (wide) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.CenterVertically) {
                            Feature(video, Modifier.weight(1.3f))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Picked for you", color = TubeDeckActionText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                Text(video.title, color = TubeDeckTextPrimary, fontSize = 18.sp, softWrap = true)
                                FilledTonalButton(onClick = {onOpenVideo(video)}) { Icon(Icons.Default.PlayArrow,null); Text("Watch now") }
                            }
                        } else Feature(video,Modifier.fillMaxWidth())
                    }
                    selected?.let { (name,videos) -> Lane(name,videos,cardWidth) }
                    sections.filter { it.first != selected?.first }.forEach { (name,videos) -> Lane(name,videos,cardWidth) }
                }
                DeckHomeLayout.AUTOMOTIVE_DASHBOARD -> {
                    // Compact, touch-friendly controls. No auto-playing previews or extra decoders.
                    Categories()
                    selected?.let { (name,videos) ->
                        Text(name, color=TubeDeckTextPrimary, fontSize=20.sp, fontWeight=FontWeight.Bold)
                        if(wide) DesktopGridFeed(name,videos,onOpenVideo,{onLoadMore(name)},pageVersions[name] ?: 0L,name in loading,name in exhausted)
                        else Lane(name,videos,220.dp)
                    }
                }
                else -> Unit
            }
        }
    }
}

/** Shared adaptive horizontal lane that never occupies an entire landscape page. */
@Composable
private fun MediaQuickLane(
    label: String,
    videos: List<HomeVideo>,
    onOpenVideo: (HomeVideo) -> Unit,
    onLoadMore: () -> Unit,
    tileWidth: androidx.compose.ui.unit.Dp = 185.dp,
    square: Boolean = false,
    pageVersion: Long = 0L,
    isLoading: Boolean = false,
    exhausted: Boolean = false,
    firstFocus: FocusRequester? = null,
    focusVideoId: String? = null,
    onFocused: (HomeVideo) -> Unit = {}
) {
    val state = rememberLazyListState()
    val lastIndex by remember(state) {
        derivedStateOf { state.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }
    }
    var lastRequestedToken by remember(label) { mutableStateOf("") }
    LaunchedEffect(lastIndex, videos.size, pageVersion, isLoading, exhausted) {
        val token = "${videos.size}:$pageVersion"
        if (!isLoading && !exhausted && videos.isNotEmpty() &&
            lastIndex >= videos.lastIndex - 2 && lastRequestedToken != token
        ) {
            lastRequestedToken = token
            onLoadMore()
        }
    }
    Column(Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontWeight = FontWeight.Bold, color = TubeDeckTextPrimary,
                fontSize = 17.sp, modifier = Modifier.weight(1f))
            TextButton(onClick = onLoadMore) { Text("More") }
        }
        if (videos.isEmpty()) {
            Text("No videos available", color = TubeDeckTextSecondary)
        } else {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                state = state,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(videos, key = { i, video -> "${video.videoId}-$i" }) { index, video ->
                    val focusTarget = firstFocus != null && (video.videoId == focusVideoId || (index == 0 && videos.none { it.videoId == focusVideoId }))
                    Column(
                        modifier = Modifier.width(tileWidth).then(if (focusTarget) Modifier.focusRequester(firstFocus!!) else Modifier)
                            .onFocusChanged { if (it.isFocused) onFocused(video) }.tvInputHighlight()
                            .clickable { onOpenVideo(video) }
                    ) {
                        VideoThumbnail(
                            video,
                            Modifier.fillMaxWidth().aspectRatio(deckThumbnailRatio(if (square) 1f else 16f / 9f))
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(video.title, color = TubeDeckTextPrimary,
                            fontSize = 14.sp, lineHeight = 19.sp,
                            fontWeight = FontWeight.SemiBold, softWrap = true)
                        Text(video.channelTitle, color = TubeDeckTextSecondary,
                            fontSize = 12.sp, maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

/** Netflix-inspired hero-first navigation, separate from normal TV shelves. */
@Composable
private fun MediaHeroLayout(
    sections: List<Pair<String, List<HomeVideo>>>,
    onOpenVideo: (HomeVideo) -> Unit,
    onLoadMore: (String) -> Unit,
    pageVersions: Map<String, Long>,
    loading: Set<String>,
    exhausted: Set<String>
) {
    val featured = sections.firstOrNull { it.first == "Relevant" }?.second?.firstOrNull()
        ?: sections.firstNotNullOfOrNull { it.second.firstOrNull() }
    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (featured != null) {
            Surface(color = TubeDeckSurface,
                shape = RoundedCornerShape(LocalDeckThemeProfile.current.cornerRadiusDp.dp)) {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    if (maxWidth < 540.dp) {
                        Column {
                            VideoThumbnail(featured, Modifier.fillMaxWidth().aspectRatio(2.2f))
                            Text(featured.title, color = TubeDeckTextPrimary,
                                fontSize = 21.sp, fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(12.dp))
                            Button(onClick = { onOpenVideo(featured) },
                                modifier = Modifier.padding(horizontal = 12.dp)) {
                                Icon(Icons.Default.PlayArrow, null)
                                Text("Play feature")
                            }
                        }
                    } else {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            VideoThumbnail(featured, Modifier.weight(1.4f).aspectRatio(16f / 9f))
                            Column(Modifier.weight(1f).padding(14.dp)) {
                                Text("FEATURED", color = TubeDeckActionText, fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold)
                                Text(featured.title, color = TubeDeckTextPrimary,
                                    fontSize = 22.sp, lineHeight = 27.sp,
                                    fontWeight = FontWeight.Bold)
                                Text(featured.channelTitle, color = TubeDeckTextSecondary)
                                Button(onClick = { onOpenVideo(featured) }) {
                                    Icon(Icons.Default.PlayArrow, null)
                                    Text("Play now")
                                }
                            }
                        }
                    }
                }
            }
        }
        sections.forEach { (title, videos) ->
            MediaQuickLane(title, videos, onOpenVideo, { onLoadMore(title) },
                pageVersion = pageVersions[title] ?: 0L,
                isLoading = title in loading, exhausted = title in exhausted)
        }
    }
}

/** Plex-inspired cover-based library; independent category strips and square art. */
@Composable
private fun MediaLibraryLayout(
    sections: List<Pair<String, List<HomeVideo>>>,
    onOpenVideo: (HomeVideo) -> Unit,
    onLoadMore: (String) -> Unit,
    pageVersions: Map<String, Long>,
    loading: Set<String>,
    exhausted: Set<String>
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.VideoLibrary, null, tint = TubeDeckActionText)
            Spacer(Modifier.width(8.dp))
            Text("MY MEDIA LIBRARY", color = TubeDeckTextPrimary,
                fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        sections.forEach { (title, videos) ->
            MediaQuickLane(title, videos, onOpenVideo, { onLoadMore(title) },
                tileWidth = 147.dp, square = true,
                pageVersion = pageVersions[title] ?: 0L,
                isLoading = title in loading, exhausted = title in exhausted)
        }
    }
}

/** Kodi-inspired category navigator with a content panel. */
@Composable
private fun MediaCategoryLayout(
    sections: List<Pair<String, List<HomeVideo>>>,
    onOpenVideo: (HomeVideo) -> Unit,
    onLoadMore: (String) -> Unit,
    pageVersions: Map<String, Long>,
    loading: Set<String>,
    exhausted: Set<String>
) {
    var selectedCategory by rememberSaveable { mutableStateOf("Relevant") }
    val selected = sections.firstOrNull { it.first == selectedCategory }
        ?: sections.firstOrNull()
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
        val wide = maxWidth >= 580.dp
        if (wide) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.width(145.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    sections.forEach { (title, _) ->
                        val chosen = title == selected?.first
                        FilledTonalButton(
                            onClick = { selectedCategory = title },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = if (chosen) TubeDeckSurfaceHighlight else TubeDeckSurface
                            )
                        ) {
                            Text(title, color = TubeDeckTextPrimary, maxLines = 1)
                        }
                    }
                }
                Column(Modifier.weight(1f)) {
                    selected?.let { (title, videos) ->
                        Text(title, color = TubeDeckTextPrimary,
                            fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        PagedVideoRows(title, videos, onOpenVideo,
                            { onLoadMore(title) }, pageVersions[title] ?: 0L,
                            title in loading, title in exhausted)
                        TextButton(onClick = { onLoadMore(title) }) { Text("Load more") }
                    }
                }
            }
        } else {
            Column {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(sections) { _, pair ->
                        FilterChip(selected = pair.first == selected?.first,
                            onClick = { selectedCategory = pair.first },
                            label = { Text(pair.first) })
                    }
                }
                selected?.let { (title, videos) ->
                    PagedVideoRows(title, videos, onOpenVideo,
                        { onLoadMore(title) }, pageVersions[title] ?: 0L,
                        title in loading, title in exhausted)
                    TextButton(onClick = { onLoadMore(title) }) { Text("Load more") }
                }
            }
        }
    }
}

/** Apple-TV-inspired focus stage; navigation changes the staged video. */
@Composable
private fun MediaSpotlightLayout(
    sections: List<Pair<String, List<HomeVideo>>>,
    onOpenVideo: (HomeVideo) -> Unit,
    onLoadMore: (String) -> Unit,
    pageVersions: Map<String, Long>,
    loading: Set<String>,
    exhausted: Set<String>
) {
    val items = sections.flatMap { it.second }.distinctBy { it.videoId }
    val scrollState = rememberLazyListState()
    val loadFeed = if (sections.any { it.first == "Relevant" }) "Relevant"
        else sections.firstOrNull()?.first.orEmpty()
    val lastVisible by remember(scrollState) {
        derivedStateOf { scrollState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }
    }
    var lastRequestedToken by remember(loadFeed) { mutableStateOf("") }
    LaunchedEffect(lastVisible, items.size, pageVersions, loading, exhausted) {
        val token = "${items.size}:${pageVersions[loadFeed] ?: 0L}"
        if (items.isNotEmpty() && loadFeed !in loading && loadFeed !in exhausted &&
            lastVisible >= items.lastIndex - 2 && lastRequestedToken != token) {
            lastRequestedToken = token
            onLoadMore(loadFeed)
        }
    }
    var selectedId by rememberSaveable { mutableStateOf("") }
    val featured = items.firstOrNull { it.videoId == selectedId } ?: items.firstOrNull()
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Featured for you", color = TubeDeckTextPrimary,
            fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        if (featured != null) {
            Surface(shape = RoundedCornerShape(22.dp), color = TubeDeckSurface) {
                Column {
                    VideoThumbnail(featured, Modifier.fillMaxWidth().aspectRatio(2.5f))
                    Row(Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(featured.title, color = TubeDeckTextPrimary,
                                fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text(featured.channelTitle, color = TubeDeckTextSecondary)
                        }
                        FilledTonalIconButton(onClick = { onOpenVideo(featured) }) {
                            Icon(Icons.Default.PlayArrow, "Play selected video")
                        }
                    }
                }
            }
            LazyRow(
                state = scrollState,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(items) { _, video ->
                    Surface(
                        onClick = { selectedId = video.videoId },
                        color = if (featured.videoId == video.videoId)
                            TubeDeckSurfaceHighlight else TubeDeckSurface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.width(158.dp)
                    ) {
                        Column(Modifier.padding(5.dp)) {
                            VideoThumbnail(video, Modifier.fillMaxWidth().aspectRatio(16f/9f))
                            Text(video.title, color = TubeDeckTextPrimary,
                                fontSize = 12.sp, softWrap = true)
                        }
                    }
                }
            }
        }
        sections.forEach { (title, _) ->
            TextButton(onClick = { onLoadMore(title) }) { Text("Discover more $title") }
        }
    }
}

/** VLC-inspired utility library: actual compact rows and no giant artwork. */
@Composable
private fun MediaCompactListLayout(
    sections: List<Pair<String, List<HomeVideo>>>,
    onOpenVideo: (HomeVideo) -> Unit,
    onLoadMore: (String) -> Unit,
    pageVersions: Map<String, Long>,
    loading: Set<String>,
    exhausted: Set<String>
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)) {
        sections.forEach { (title, videos) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = TubeDeckTextPrimary,
                    fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f))
                TextButton(onClick = { onLoadMore(title) }) { Text("More") }
            }
            PagedVideoRows(title, videos, onOpenVideo,
                { onLoadMore(title) }, pageVersions[title] ?: 0L,
                title in loading, title in exhausted,
                compact = true)
        }
    }
}

/** Spotify-inspired asymmetric discovery board; not another shelf clone. */
@Composable
private fun MediaDiscoveryLayout(
    sections: List<Pair<String, List<HomeVideo>>>,
    onOpenVideo: (HomeVideo) -> Unit,
    onLoadMore: (String) -> Unit,
    pageVersions: Map<String, Long>,
    loading: Set<String>,
    exhausted: Set<String>
) {
    val relevant = sections.firstOrNull { it.first == "Relevant" }?.second.orEmpty()
    val featured = relevant.firstOrNull() ?: sections.firstNotNullOfOrNull { it.second.firstOrNull() }
    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Discover", color = TubeDeckTextPrimary,
            fontSize = 26.sp, fontWeight = FontWeight.Bold)
        if (featured != null) {
            BoxWithConstraints {
                if (maxWidth < 550.dp) {
                    VideoTileCard(featured, { onOpenVideo(featured) },
                        modifier = Modifier.fillMaxWidth())
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            color = TubeDeckSurfaceHighlight,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.weight(1.4f)
                        ) {
                            Column(Modifier.padding(10.dp)) {
                                Text("TOP PICK", color = TubeDeckActionText,
                                    fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                VideoTileCard(featured, { onOpenVideo(featured) },
                                    modifier = Modifier.fillMaxWidth())
                            }
                        }
                        Column(Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            relevant.drop(1).take(3).forEach { video ->
                                VideoListRow(video, onClick = { onOpenVideo(video) })
                            }
                        }
                    }
                }
            }
        }
        sections.forEach { (title, videos) ->
            MediaQuickLane(title, videos, onOpenVideo,
                { onLoadMore(title) }, tileWidth = 210.dp,
                pageVersion = pageVersions[title] ?: 0L,
                isLoading = title in loading, exhausted = title in exhausted)
        }
    }
}

/** Virtualized inner list: callers may paginate without a 12-video cap. */
@Composable
private fun PagedVideoRows(
    title: String,
    videos: List<HomeVideo>,
    onOpenVideo: (HomeVideo) -> Unit,
    onLoadMore: () -> Unit,
    pageVersion: Long,
    moreLoading: Boolean,
    exhausted: Boolean,
    compact: Boolean = false,
    poster: Boolean = false
) {
    val state = rememberLazyListState()
    val lastVisible by remember(state) {
        derivedStateOf { state.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }
    }
    var lastRequestedToken by remember(title) { mutableStateOf("") }
    LaunchedEffect(lastVisible, videos.size, pageVersion, moreLoading, exhausted) {
        val token = "${videos.size}:$pageVersion"
        if (videos.isNotEmpty() && !moreLoading && !exhausted &&
            lastVisible >= videos.lastIndex - 2 && lastRequestedToken != token) {
            lastRequestedToken = token
            onLoadMore()
        }
    }
    LazyColumn(
        modifier = Modifier.fillMaxWidth().height(if (compact) 430.dp else 490.dp),
        state = state,
        verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 8.dp)
    ) {
        itemsIndexed(videos, key = { index, item -> "${item.videoId}-$index" }) { _, video ->
            if (poster) {
                VideoTileCard(video, { onOpenVideo(video) }, Modifier.widthIn(max = 560.dp).fillMaxWidth())
            } else if (compact) {
                Row(Modifier.fillMaxWidth()
                    .tvInputHighlight(RoundedCornerShape(4.dp))
                    .clickable { onOpenVideo(video) }
                    .padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    VideoThumbnail(video, Modifier.width(76.dp).aspectRatio(16f / 9f))
                    Column(Modifier.weight(1f).padding(horizontal = 9.dp)) {
                        Text(video.title, color = TubeDeckTextPrimary,
                            softWrap = true,
                            fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text(video.channelTitle, color = TubeDeckTextSecondary,
                            fontSize = 11.sp, maxLines = 1)
                    }
                    Icon(Icons.Default.PlayArrow, "Play video", tint = TubeDeckActionText)
                }
                HorizontalDivider(color = TubeDeckBorder, thickness = 0.5.dp)
            } else {
                VideoListRow(video, onClick = { onOpenVideo(video) })
            }
        }
        if (moreLoading) item { CircularProgressIndicator(Modifier.size(18.dp)) }
        if (!moreLoading && !exhausted) item {
            TextButton(onClick = onLoadMore) { Text("Load more $title") }
        }
    }
}

/** A real adaptive desktop grid, not three skinny phone-sized feed panels. */
@Composable
private fun DesktopGridFeed(
    title: String,
    videos: List<HomeVideo>,
    onOpenVideo: (HomeVideo) -> Unit,
    onLoadMore: () -> Unit,
    pageVersion: Long = 0L,
    moreLoading: Boolean = false,
    exhausted: Boolean = false
) {
    val profile = LocalDeckThemeProfile.current
    Surface(
        color = TubeDeckSurface,
        shape = RoundedCornerShape(profile.cornerRadiusDp.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(profile.contentGapDp.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title.uppercase(), color = TubeDeckTextPrimary,
                    fontSize = 14.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f))
                TextButton(onClick = onLoadMore) { Text("More", fontSize = 11.sp) }
            }
            if (videos.isEmpty()) {
                Text("No videos yet", color = TubeDeckTextSecondary,
                    modifier = Modifier.padding(10.dp), fontSize = 11.sp)
            } else {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val columns = when {
                        maxWidth >= 1120.dp -> 5
                        maxWidth >= 840.dp -> 4
                        maxWidth >= 540.dp -> 3
                        else -> 2
                    }
                    val rows = videos.chunked(columns)
                    val gridScrollState = rememberLazyListState()
                    val lastVisible by remember(gridScrollState) {
                        derivedStateOf {
                            gridScrollState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                        }
                    }
                    var lastRequestedToken by remember(title) { mutableStateOf("") }
                    LaunchedEffect(lastVisible, videos.size, pageVersion, moreLoading, exhausted) {
                        val token = "${videos.size}:$pageVersion"
                        if (!moreLoading && !exhausted && rows.isNotEmpty() &&
                            lastVisible >= rows.lastIndex - 1 && lastRequestedToken != token) {
                            lastRequestedToken = token
                            onLoadMore()
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().height(520.dp),
                        state = gridScrollState,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(rows) { _, group ->
                            Row(Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top) {
                                group.forEach { video ->
                                    VideoTileCard(video, { onOpenVideo(video) },
                                        modifier = Modifier.weight(1f))
                                }
                                repeat(columns - group.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Editorial featured-video layout; deliberately distinct from the TV shelves. */
@Composable
private fun CinemaFeedSection(
    title: String,
    videos: List<HomeVideo>,
    onOpenVideo: (HomeVideo) -> Unit,
    onLoadMore: () -> Unit,
    pageVersion: Long = 0L,
    moreLoading: Boolean = false,
    exhausted: Boolean = false
) {
    val profile = LocalDeckThemeProfile.current
    Surface(
        color = TubeDeckSurface,
        shape = RoundedCornerShape(profile.cornerRadiusDp.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(profile.contentGapDp.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = TubeDeckTextPrimary, fontSize = 20.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = onLoadMore) { Text("Browse all") }
            }
            if (videos.isEmpty()) {
                Text("No videos yet", color = TubeDeckTextSecondary)
            } else {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    if (maxWidth < 520.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            VideoTileCard(videos.first(), { onOpenVideo(videos.first()) },
                                modifier = Modifier.fillMaxWidth())
                            PagedVideoRows(title, videos.drop(1), onOpenVideo,
                                onLoadMore, pageVersion, moreLoading, exhausted)
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            VideoTileCard(videos.first(), { onOpenVideo(videos.first()) },
                                modifier = Modifier.weight(1.25f))
                            Column(Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                PagedVideoRows(title, videos.drop(1), onOpenVideo,
                                    onLoadMore, pageVersion, moreLoading, exhausted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContentViewModeBar(
    mode: String,
    onThemeView: (() -> Unit)?,
    onListView: () -> Unit,
    onCardView: () -> Unit
) {
    Surface(color = TubeDeckSurface, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "View",
                color = TubeDeckTextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            if (onThemeView != null) {
                FilledTonalIconButton(onClick = onThemeView, modifier = Modifier.size(38.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = if (mode == "Theme") TubeDeckAccentCyan.copy(alpha = .20f) else TubeDeckSurfaceVariant,
                        contentColor = if (mode == "Theme") TubeDeckAccentCyan else TubeDeckTextSecondary)) {
                    Icon(Icons.Default.Palette, "Theme view", modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(7.dp))
            }
            FilledTonalIconButton(
                onClick = onListView,
                modifier = Modifier.size(38.dp),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = if (mode == "List") TubeDeckAccentCyan.copy(alpha = .20f) else TubeDeckSurfaceVariant,
                    contentColor = if (mode == "List") TubeDeckAccentCyan else TubeDeckTextSecondary
                )
            ) {
                Icon(Icons.Default.ViewList, "List view", modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(7.dp))
            FilledTonalIconButton(
                onClick = onCardView,
                modifier = Modifier.size(38.dp),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = if (mode == "Tiles") TubeDeckAccentCyan.copy(alpha = .20f) else TubeDeckSurfaceVariant,
                    contentColor = if (mode == "Tiles") TubeDeckAccentCyan else TubeDeckTextSecondary
                )
            ) {
                Icon(Icons.Default.GridView, "Tiles view", modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun PlaylistShelf(
    title: String,
    playlists: List<PlaylistCandidate>,
    onOpenPlaylist: (PlaylistCandidate) -> Unit,
    listView: Boolean,
    loading: Boolean = false,
    emptyLabel: String? = null
) {
    Surface(
        color = TubeDeckSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Column(Modifier.padding(bottom = 12.dp)) {
            SectionHeader(title)
            when {
                playlists.isNotEmpty() && listView -> Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    playlists.forEach { playlist ->
                        PlaylistListRow(playlist) { onOpenPlaylist(playlist) }
                    }
                }
                playlists.isNotEmpty() -> Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    playlists.chunked(2).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            row.forEach { playlist ->
                                PlaylistTileCard(
                                    playlist = playlist,
                                    onClick = { onOpenPlaylist(playlist) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
                else -> Box(
                    Modifier.fillMaxWidth().height(64.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (loading) {
                        CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                    } else {
                        Text(emptyLabel ?: "Search for a playlist or Mix", color = TubeDeckTextSecondary, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistListRow(playlist: PlaylistCandidate, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .tvInputHighlight(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(4.dp),
        verticalAlignment = Alignment.Top
    ) {
        PlaylistThumbnail(playlist, Modifier.width(138.dp).aspectRatio(16f / 9f))
        Column(Modifier.weight(1f).padding(start = 10.dp, top = 1.dp, end = 3.dp)) {
            Text(
                playlist.title,
                color = TubeDeckTextPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                playlist.channel,
                color = TubeDeckTextSecondary,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val count = playlist.itemCount.takeIf { it > 0L }?.let { String.format(Locale.US, "%,d videos", it) }
            Text(
                listOfNotNull(playlist.kind.takeIf { it.isNotBlank() }, count).joinToString(" • "),
                color = TubeDeckAccentCyan,
                fontSize = 10.5.sp
            )
        }
    }
}

@Composable
private fun PlaylistTileCard(
    playlist: PlaylistCandidate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.tvInputHighlight().clickable(onClick = onClick)) {
        PlaylistThumbnail(playlist, Modifier.fillMaxWidth().aspectRatio(16f / 9f))
        Spacer(Modifier.height(7.dp))
        Text(
            playlist.title,
            color = TubeDeckTextPrimary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            playlist.channel,
            color = TubeDeckTextSecondary,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (playlist.itemCount > 0L) {
            Text(
                String.format(Locale.US, "%,d videos", playlist.itemCount),
                color = TubeDeckAccentCyan,
                fontSize = 10.5.sp
            )
        }
    }
}

@Composable
private fun PlaylistThumbnail(playlist: PlaylistCandidate, modifier: Modifier) {
    Box(modifier) {
        AsyncImage(
            model = playlist.thumbnailUrl,
            contentDescription = playlist.title,
            modifier = Modifier.fillMaxSize()
                .clip(RoundedCornerShape(LocalDeckThemeProfile.current.cornerRadiusDp.dp)),
            contentScale = ContentScale.Crop
        )
        Surface(
            color = Color.Black.copy(alpha = .78f),
            shape = RoundedCornerShape(5.dp),
            modifier = Modifier.align(Alignment.BottomEnd).padding(5.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.PlaylistPlay, null, tint = Color.White, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(3.dp))
                Text(playlist.kind.ifBlank { "Playlist" }, color = Color.White, fontSize = 9.5.sp)
            }
        }
    }
}

/**
 * Three permanent Home feeds; each independently supports a vertical list or
 * horizontal carousel. The layouts are deliberately different:
 * List = compact thumbnail to the left, full wrapped title on the right;
 * Tile = large thumbnail above the full wrapped title.
 *
 * Lazy composition keeps only the visible cards resident. More items are
 * requested on demand at the trailing edge rather than retaining infinite
 * thumbnails or decoding a video preview in the Home page.
 */
@Composable
private fun HomeFeedColumn(
    title: String,
    videos: List<HomeVideo>,
    onOpenVideo: (HomeVideo) -> Unit,
    listView: Boolean,
    enabled: Boolean,
    horizontal: Boolean,
    listHeight: androidx.compose.ui.unit.Dp,
    loadMoreEnabled: Boolean,
    moreLoading: Boolean,
    pageVersion: Long = 0L,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    loading: Boolean = false,
    action: String? = null,
    onAction: () -> Unit = {},
    firstItemFocus: FocusRequester? = null,
    focusVideoId: String? = null,
    onVideoFocused: (HomeVideo) -> Unit = {}
) {
    val state = rememberLazyListState()
    val profile = LocalDeckThemeProfile.current
    val cardShape = RoundedCornerShape(profile.cornerRadiusDp.dp)
    val imageRatio = deckThumbnailRatio(when(profile.geometry) {
        DeckCardGeometry.CINEMA -> 16f / 9f
        DeckCardGeometry.TERMINAL -> 1.6f
        else -> 16f / 9f
    })
    val focusIndex = videos.indexOfFirst { it.videoId == focusVideoId }
    LaunchedEffect(horizontal, focusIndex) {
        if (focusIndex >= 0) state.scrollToItem(focusIndex)
    }
    val lastIndex by remember(state) {
        derivedStateOf { state.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }
    }
    // Prevent repeated requests when the list is still at its previous end.
    var lastRequestedToken by remember(title) { mutableStateOf("") }
    LaunchedEffect(lastIndex, videos.size, horizontal, moreLoading, enabled,
        loadMoreEnabled, pageVersion) {
        val currentToken = "${videos.size}:$pageVersion"
        if (enabled && loadMoreEnabled && !moreLoading && videos.isNotEmpty() &&
            lastIndex >= videos.lastIndex - 2 && lastRequestedToken != currentToken
        ) {
            lastRequestedToken = currentToken
            onLoadMore()
        }
    }
    Surface(color = TubeDeckSurface, shape = cardShape, modifier = modifier) {
        Column(
            modifier = Modifier.padding(
                horizontal = (profile.contentGapDp / 2).dp,
                vertical = profile.contentGapDp.dp
            ),
            verticalArrangement = Arrangement.spacedBy((profile.contentGapDp / 2).dp)
        ) {
            Row(Modifier.fillMaxWidth().heightIn(min = 38.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(title, color = TubeDeckTextPrimary, fontSize = (DeckVisualPolicy.titleSize(profile) + 2).sp, fontWeight = FontWeight.Bold)
                    if (!subtitle.isNullOrBlank()) Text(subtitle, color = TubeDeckTextSecondary, fontSize = 10.sp)
                }
                if (action != null) {
                    IconButton(onClick = onAction, modifier = Modifier.size(30.dp)) {
                        Icon(
                            if (action == "Clear") Icons.Default.DeleteSweep else Icons.Default.Refresh,
                            "$action $title", tint = TubeDeckAccentCyan, modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            if (!enabled) {
                Text("Off in Settings", color = TubeDeckTextSecondary, fontSize = 10.sp)
            } else if (videos.isEmpty()) {
                Box(Modifier.fillMaxWidth().height(64.dp), contentAlignment = Alignment.Center) {
                    if (loading || moreLoading) CircularProgressIndicator(Modifier.size(21.dp), strokeWidth = 2.dp)
                    else Text("No videos yet", color = TubeDeckTextSecondary, fontSize = 10.sp)
                }
            } else {
                @Composable
                fun HomeCard(video: HomeVideo, width: Modifier) {
                    val focused = video.videoId == focusVideoId
                    val itemModifier = width
                        .then(if (focused && firstItemFocus != null) Modifier.focusRequester(firstItemFocus) else Modifier)
                        .onFocusChanged { if (it.isFocused) onVideoFocused(video) }
                        .clip(cardShape)
                        .tvInputHighlight(cardShape)
                        .clickable {
                            onVideoFocused(video)
                            onOpenVideo(video)
                        }
                        .padding(3.dp)
                    if (listView) {
                        BoxWithConstraints(width) {
                            val narrow = maxWidth < 190.dp
                            @Composable fun Details(modifier: Modifier) {
                                Column(modifier) {
                                    Text(video.title, color = TubeDeckTextPrimary, fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp, lineHeight = 20.sp, softWrap = true)
                                    Text(video.channelTitle, color = TubeDeckTextSecondary, fontSize = 11.sp, softWrap = true)
                                }
                            }
                            if (narrow) {
                                Column(itemModifier.fillMaxWidth()) {
                                    VideoThumbnail(video, Modifier.fillMaxWidth().aspectRatio(imageRatio))
                                    Spacer(Modifier.height(4.dp))
                                    Details(Modifier.fillMaxWidth())
                                }
                            } else {
                                Row(itemModifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                                    VideoThumbnail(video, Modifier.width((this@BoxWithConstraints.maxWidth * .42f).coerceIn(76.dp, 168.dp)).aspectRatio(imageRatio))
                                    Details(Modifier.weight(1f).padding(start = 6.dp))
                                }
                            }
                        }
                    } else {
                        Column(itemModifier) {
                            VideoThumbnail(video, Modifier.fillMaxWidth().aspectRatio(imageRatio))
                            Spacer(Modifier.height(5.dp))
                            Text(video.title, color = TubeDeckTextPrimary, fontWeight = FontWeight.SemiBold,
                                fontSize = DeckVisualPolicy.titleSize(profile).sp, lineHeight = (DeckVisualPolicy.titleSize(profile)+6).sp, softWrap = true)
                            Spacer(Modifier.height(3.dp))
                            Text(video.channelTitle, color = TubeDeckTextSecondary, fontSize = 12.sp, lineHeight = 17.sp, softWrap = true)
                            VideoViews(video.viewCount)
                        }
                    }
                }
                if (horizontal) {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val preferredCardWidth =
                            if (listView) 235.dp
                            else if (profile.geometry == DeckCardGeometry.CINEMA) 263.dp
                            else 280.dp
                        // Swiping may reveal later videos but the *first* card
                        // must be entirely visible within the current column.
                        val fittedCardWidth = minOf(
                            preferredCardWidth,
                            (maxWidth - 8.dp).coerceAtLeast(64.dp)
                        )
                        LazyRow(
                            state = state,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(end = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(videos, key = { index, item -> "${item.videoId}-$index" }) { _, video ->
                                HomeCard(video, Modifier.width(fittedCardWidth))
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        state = state,
                        modifier = Modifier.fillMaxWidth().height(listHeight),
                        verticalArrangement = Arrangement.spacedBy(if (listView) 6.dp else 14.dp)
                    ) {
                        itemsIndexed(videos, key = { index, item -> "${item.videoId}-$index" }) { _, video ->
                            HomeCard(video, Modifier.fillMaxWidth())
                        }
                    }
                }
                if (moreLoading) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    }
                } else if (loadMoreEnabled) {
                    TextButton(onClick = {
                        lastRequestedToken = "${videos.size}:$pageVersion"
                        onLoadMore()
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("Load more $title", fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeShelf(
    title: String,
    videos: List<HomeVideo>,
    onOpenVideo: (HomeVideo) -> Unit,
    listView: Boolean,
    enabled: Boolean = true,
    loading: Boolean = false,
    emptyLabel: String? = null,
    action: String? = null,
    onAction: () -> Unit = {},
    firstResultFocus: FocusRequester? = null,
    focusVideoId: String? = null,
    onVideoFocused: (HomeVideo) -> Unit = {}
) {
    val focusScrollScope = rememberCoroutineScope()
    Surface(
        color = TubeDeckSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Column(Modifier.padding(bottom = 12.dp)) {
            SectionHeader(title, action, onAction)
            if (videos.isNotEmpty()) {
                if (listView) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        videos.forEach { video ->
                            val bring = remember(video.videoId) { BringIntoViewRequester() }
                            VideoListRow(
                                video,
                                onClick = {
                                    onVideoFocused(video)
                                    onOpenVideo(video)
                                },
                                modifier = Modifier
                                    .then(if (firstResultFocus != null && video.videoId == focusVideoId) Modifier.focusRequester(firstResultFocus) else Modifier)
                                    .bringIntoViewRequester(bring)
                                    .onFocusChanged {
                                        if (it.isFocused) {
                                            onVideoFocused(video)
                                            focusScrollScope.launch { runCatching { bring.bringIntoView() } }
                                        }
                                    }
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        videos.chunked(2).forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                row.forEach { video ->
                                    val bring = remember(video.videoId) { BringIntoViewRequester() }
                                    VideoTileCard(
                                        video,
                                        onClick = {
                                            onVideoFocused(video)
                                            onOpenVideo(video)
                                        },
                                        modifier = Modifier.weight(1f)
                                            .then(if (firstResultFocus != null && video.videoId == focusVideoId) Modifier.focusRequester(firstResultFocus) else Modifier)
                                            .bringIntoViewRequester(bring)
                                            .onFocusChanged {
                                                if (it.isFocused) {
                                                    onVideoFocused(video)
                                                    focusScrollScope.launch { runCatching { bring.bringIntoView() } }
                                                }
                                            }
                                    )
                                }
                                if (row.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else {
                Box(Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
                    if (loading && enabled) {
                        CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                    } else {
                        Text(
                            emptyLabel ?: if (enabled) "—" else "Off",
                            color = TubeDeckTextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    action: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            color = TubeDeckTextPrimary,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        if (action != null && onAction != null) {
            TextButton(onClick = onAction) { Text(action) }
        }
    }
}

@Composable
private fun VideoListRow(
    video: HomeVideo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .tvInputHighlight(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(4.dp),
        verticalAlignment = Alignment.Top
    ) {
        VideoThumbnail(
            video = video,
            modifier = Modifier.width(138.dp).aspectRatio(16f / 9f)
        )
        Column(
            modifier = Modifier.weight(1f).padding(start = 10.dp, top = 1.dp, end = 3.dp)
        ) {
            Text(
                video.title,
                color = TubeDeckTextPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                lineHeight = 21.sp,
                softWrap = true
            )
            Spacer(Modifier.height(4.dp))
            Text(
                video.channelTitle,
                color = TubeDeckTextSecondary,
                fontSize = 12.sp
            )
            VideoViews(video.viewCount)
        }
    }
}

@Composable
private fun VideoTileCard(
    video: HomeVideo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = LocalDeckThemeProfile.current
    val haptic = LocalHapticFeedback.current
    val feedback = LocalDeckVisuals.current.haptics
    Column(modifier = modifier.tvInputHighlight(RoundedCornerShape(profile.cornerRadiusDp.dp)).clickable { if (feedback) haptic.performHapticFeedback(HapticFeedbackType.LongPress); onClick() }) {
        VideoThumbnail(
            video = video,
            modifier = Modifier.fillMaxWidth().aspectRatio(deckThumbnailRatio())
        )
        Spacer(Modifier.height(7.dp))
        Text(
            video.title,
            color = TubeDeckTextPrimary,
            fontWeight = FontWeight.SemiBold,
            fontSize = DeckVisualPolicy.titleSize(profile).sp,
            lineHeight = (DeckVisualPolicy.titleSize(profile) + 6).sp,
            softWrap = true
        )
        Spacer(Modifier.height(3.dp))
        Text(
            video.channelTitle,
            color = TubeDeckTextSecondary,
            fontSize = 12.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        VideoViews(video.viewCount)
    }
}

@Composable
private fun VideoThumbnail(video: HomeVideo, modifier: Modifier) {
    Box(modifier.deckArtworkSource(video.thumbnailUrl)) {
        AsyncImage(
            model = video.thumbnailUrl,
            contentDescription = video.title,
            modifier = Modifier.fillMaxSize()
                .clip(RoundedCornerShape(LocalDeckThemeProfile.current.cornerRadiusDp.dp)),
            contentScale = ContentScale.Crop
        )
        if (video.durationText.isNotBlank()) {
            Surface(
                color = if (video.durationText == "LIVE") Color.Red else Color.Black.copy(alpha = .82f),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.align(Alignment.BottomEnd).padding(5.dp)
            ) {
                Text(
                    video.durationText,
                    color = Color.White,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun VideoViews(viewCount: Long) {
    if (viewCount >= 0L) {
        Text(
            String.format(Locale.US, "%,d views", viewCount),
            color = TubeDeckTextSecondary,
            fontSize = 10.5.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriveDeckTopHeader(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    recentSearches: List<String>,
    onRemoveRecentSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    googleAccount: GoogleAccountProfile? = null,
    onGoogleAccountClick: () -> Unit = {},
    searchPlaceholder: String = "Search YouTube",
    autoFocus: Boolean = false,
    modifier: Modifier = Modifier
) {
    val profile = LocalDeckThemeProfile.current
    Surface(modifier = modifier.fillMaxWidth(), color = TubeDeckSurface, tonalElevation = 4.dp) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp)) {
            val inline = profile.searchStyle != DeckSearchStyle.COLLAPSIBLE && maxWidth >= 520.dp
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SmartDisplay, "MyTube", tint = TubeDeckAccentCyan, modifier = Modifier.size(26.dp))
                if (!inline) Text("MyTube", color = TubeDeckTextPrimary, fontSize = 18.sp,
                    fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.weight(1f))
                SearchAssistField(query = searchQuery, onQueryChange = onSearchQueryChange, onSearch = onSearch,
                    recentSearches = recentSearches, onRemoveRecentSearch = onRemoveRecentSearch,
                    onClearRecentSearches = onClearRecentSearches, placeholder = searchPlaceholder,
                    autoFocus = autoFocus, iconOnly = !inline,
                    modifier = if (inline) Modifier.weight(1f) else Modifier.size(48.dp))
                GoogleAccountButton(account = googleAccount, onClick = onGoogleAccountClick)
            }
        }
    }
}
