package com.drivedeck.tubedeck.ui.screens

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.collect
import coil.compose.AsyncImage
import com.drivedeck.tubedeck.auth.GoogleAccountProfile
import com.drivedeck.tubedeck.data.model.HomeVideo
import com.drivedeck.tubedeck.data.model.OfflineMedia
import com.drivedeck.tubedeck.ui.components.GoogleAccountButton
import com.drivedeck.tubedeck.ui.components.DeckLoadingCard
import com.drivedeck.tubedeck.ui.components.SearchAssistField
import com.drivedeck.tubedeck.ui.components.tvInputHighlight
import com.drivedeck.tubedeck.ui.theme.*

@Composable
internal fun DesktopHome(
    query: String, changeQuery: (String) -> Unit, execute: (String) -> Unit,
    recent: List<String>, removeRecent: (String) -> Unit, clearRecent: () -> Unit,
    account: GoogleAccountProfile?, accountClick: () -> Unit,
    feeds: List<Pair<String, List<HomeVideo>>>, live: List<HomeVideo>,
    liveStatus: String, searchQuery: String, searchResults: List<HomeVideo>, searchStatus: String,
    clearSearch: () -> Unit, webSearch: (String) -> Unit,
    searchCanLoadMore: Boolean, loadMoreSearch: () -> Unit,
    offline: List<OfflineMedia>, playOffline: (OfflineMedia) -> Unit, downloads: () -> Unit,
    refresh: () -> Unit, clearHistory: () -> Unit, loadMore: (String) -> Unit,
    loading: Set<String>, exhausted: Set<String>, versions: Map<String, Long>,
    open: (HomeVideo) -> Unit, onOtherView: (String) -> Unit,
    modifier: Modifier = Modifier, mobile: Boolean = false, viewMode:String="List"
) {
    var category by rememberSaveable { mutableStateOf("All") }
    var menu by remember { mutableStateOf(false) }
    val categories = listOf("All") + feeds.map { it.first } + "Live" + if (offline.isNotEmpty()) listOf("Offline") else emptyList()
    val active = category.takeIf { it in categories } ?: "All"
    val searching = searchQuery.isNotBlank()
    BackHandler(enabled = menu || searching) {
        if (menu) menu = false else clearSearch()
    }
    val sourceFeeds = when (active) { "All" -> feeds.sortedBy { when (it.first) { "Relevant" -> 0; "Trending" -> 1; else -> 2 } }; else -> feeds.filter { it.first == active } }
    val videos = remember(searching, searchResults, sourceFeeds, live, active) {
        when {
            searching -> searchResults
            active == "Live" -> live
            active == "Offline" -> emptyList()
            else -> sourceFeeds.flatMap { it.second }
        }.filter { it.videoId.isNotBlank() }.distinctBy { it.videoId }
    }
    val currentVideos by rememberUpdatedState(videos)
    val homeGridState = rememberLazyGridState()
    val resultGridState = rememberLazyGridState()
    val gridState = if (searching) resultGridState else homeGridState
    var homeScrollKey by rememberSaveable { mutableStateOf(active) }
    var resultScrollKey by rememberSaveable { mutableStateOf(searchQuery) }
    var resultPositions by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    LaunchedEffect(active) {
        if (homeScrollKey != active) { homeScrollKey = active; homeGridState.scrollToItem(0) }
    }
    LaunchedEffect(searchQuery) {
        if (searchQuery.isNotBlank() && resultScrollKey != searchQuery) {
            val position = resultPositions.chunked(3).firstOrNull { it.size == 3 && it[0] == searchQuery }
            resultScrollKey = searchQuery
            val index = position?.get(1)?.toIntOrNull() ?: 0
            val offset = position?.get(2)?.toIntOrNull() ?: 0
            resultGridState.scrollToItem(index.coerceIn(0, (videos.size - 1).coerceAtLeast(0)), offset.coerceAtLeast(0))
        }
        if (searchQuery.isNotBlank()) snapshotFlow {
            resultGridState.firstVisibleItemIndex to resultGridState.firstVisibleItemScrollOffset
        }.collect { (index, offset) ->
            if (resultGridState.layoutInfo.totalItemsCount > 0 && currentVideos.isNotEmpty()) {
                val others = resultPositions.chunked(3).filter { it.size == 3 && it[0] != searchQuery }.take(5).flatten()
                resultPositions = ArrayList(listOf(searchQuery, index.toString(), offset.toString()) + others)
            }
        }
    }
    val last by remember(gridState) { derivedStateOf { gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 } }
    val requested = remember(active, searchQuery) { mutableMapOf<String, String>() }
    var lastSearchRequest by remember(searchQuery) { mutableIntStateOf(-1) }
    LaunchedEffect(last, videos.size, searchCanLoadMore, searchStatus, searching) {
        if (searching && searchCanLoadMore && searchStatus.isBlank() && videos.isNotEmpty() && last >= videos.lastIndex - 4 && lastSearchRequest != videos.size) {
            lastSearchRequest = videos.size
            loadMoreSearch()
        }
    }
    LaunchedEffect(last, videos.size, loading, exhausted, versions, active, searching) {
        if (!searching && videos.isNotEmpty() && last >= videos.lastIndex - 5) {
            sourceFeeds.filter { it.first !in loading && it.first !in exhausted }.forEach { (name, items) ->
                val token = "${items.size}:${versions[name] ?: 0L}"
                if (requested[name] != token) { requested[name] = token; loadMore(name) }
            }
        }
    }
    BoxWithConstraints(modifier.fillMaxSize().deckBackdrop()) {
        val viewportWidth = maxWidth
        val deckProfile = LocalDeckThemeProfile.current
        val viewport = DeckVisualPolicy.viewport(maxWidth.value.toInt(), maxHeight.value.toInt(), false, deckProfile.surfaceStyle == DeckSurfaceStyle.AUTOMOTIVE)
        val gap = DeckVisualPolicy.cardGap(deckProfile, viewport).dp
        val motion = LocalDeckVisuals.current.motion
        val compactHeader by remember(gridState, searching) { derivedStateOf { !searching && (gridState.firstVisibleItemIndex > 0 || gridState.firstVisibleItemScrollOffset > 120) } }
        val inline = !mobile && !compactHeader && SearchLayoutPolicy.inlineDesktopSearch(viewportWidth.value.toInt())
        val columns = if (mobile) YouTubeHomeLayoutPolicy.mobileColumns(viewportWidth.value.toInt()) else DesktopLayoutPolicy.columns(viewportWidth.value.toInt())
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                if (!inline && searching) {
                    IconButton(onClick = clearSearch) { Icon(Icons.Default.ArrowBack, "Back from search") }
                }
                if (!searching || inline) {
                    Icon(Icons.Default.SmartDisplay, "MyTube", tint = TubeDeckAccentCyan, modifier = Modifier.size(27.dp))
                    if (viewportWidth >= 330.dp) Text("MyTube", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TubeDeckTextPrimary, modifier = Modifier.padding(start = 4.dp, end = 10.dp))
                }
                val showField = inline || searching
                if (!showField) Spacer(Modifier.weight(1f))
                SearchAssistField(query, changeQuery, execute, recent, removeRecent, clearRecent,
                    iconOnly = !showField, modifier = if (showField) Modifier.weight(1f) else Modifier.size(48.dp))
                if (!searching || inline || viewMode!="Theme") {
                    Box {
                        IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, "Feed options") }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(text = { Text("Refresh feed") }, onClick = { menu = false; refresh() })
                            DropdownMenuItem(text = { Text("List view") }, onClick = { menu = false; onOtherView("List") })
                            DropdownMenuItem(text = { Text("Tiles view") }, onClick = { menu = false; onOtherView("Tiles") })
                            if (active == "History") DropdownMenuItem(text = { Text("Clear history") }, onClick = { menu = false; clearHistory() })
                        }
                    }
                    GoogleAccountButton(account = account, onClick = accountClick)
                }
            }
            if (searching) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Results for $searchQuery", fontSize = 14.sp, color = TubeDeckTextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    TextButton(onClick = { webSearch(searchQuery) }) {
                        Icon(Icons.Default.Tune, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("All results & filters", fontSize = 12.sp)
                    }
                }
            } else AnimatedVisibility(visible = !compactHeader, enter = if (motion) expandVertically() else EnterTransition.None, exit = if (motion) shrinkVertically() else ExitTransition.None) {
              Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                categories.forEach { name ->
                    val selected = name == active
                    Surface(color = if (selected) TubeDeckTextPrimary else TubeDeckSurfaceVariant, shape = RoundedCornerShape(8.dp), modifier = Modifier.tvInputHighlight(RoundedCornerShape(8.dp)).clickable { category = name }) {
                        Text(if (name == "Relevant") "Recommended" else name, color = if (selected) TubeDeckBackground else TubeDeckTextPrimary, fontWeight = FontWeight.Medium, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp))
                    }
                }
            }
            }
            if (!searching && active == "Offline") {
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                    HomeOfflineShelf(offline, playOffline, downloads, Modifier.fillMaxWidth(), vertical = true, listHeight = (maxHeight - 92.dp).coerceAtLeast(40.dp))
                }
            } else {
                val waiting = if (searching) searchStatus == "Loading" else if (active == "Live") liveStatus == "Loading" else sourceFeeds.any { it.first in loading }
                LazyVerticalGrid(columns = GridCells.Fixed(if (viewMode=="List" || (searching && viewMode=="Theme")) 1 else columns), state = gridState, modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(start = if (mobile && (if (searching) viewportWidth < 560.dp else columns == 1)) 0.dp else 12.dp, end = if (mobile && (if (searching) viewportWidth < 560.dp else columns == 1)) 0.dp else 12.dp, top = 8.dp, bottom = 18.dp), horizontalArrangement = Arrangement.spacedBy(if (deckProfile.name.startsWith("YouTube")) 16.dp else gap), verticalArrangement = Arrangement.spacedBy(if (deckProfile.name.startsWith("YouTube")) (if (mobile) 24.dp else 22.dp) else gap + 6.dp)) {
                    items(videos, key = { it.videoId }) { video -> DesktopVideoCard(video, viewMode=="List" || (viewMode=="Theme" && searching && SearchLayoutPolicy.horizontalResults(viewportWidth.value.toInt())), mobile && (if (searching) viewportWidth < 560.dp else columns == 1), searchResult = searching) { open(video) } }
                    if (waiting && videos.isEmpty()) items(if (searching) 2 else columns * 2) { DeckLoadingCard() }
                    else if (waiting) item(span = { GridItemSpan(maxLineSpan) }) { LinearProgressIndicator(Modifier.fillMaxWidth()) }
                    if (searching && searchCanLoadMore && !waiting) item(span = { GridItemSpan(maxLineSpan) }) {
                        Column {
                            if (searchStatus.isNotBlank() && videos.isNotEmpty()) Text(searchStatus, color = TubeDeckTextSecondary, fontSize = 12.sp)
                            TextButton(onClick = loadMoreSearch, modifier = Modifier.fillMaxWidth()) { Text(if (searchStatus.isNotBlank()) "Retry search" else "Load more results") }
                        }
                    }
                    if (videos.isEmpty() && !waiting) item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(Modifier.padding(16.dp)) {
                            Text(if (searching) searchStatus.ifBlank { "No matching videos" } else if (active == "Live") liveStatus.ifBlank { "No live videos returned" } else "No videos available", color = TubeDeckTextSecondary)
                            if (!searching) TextButton(onClick = refresh) { Text("Refresh") }
                        }
                    }
                    if (!searching && videos.isNotEmpty() && !waiting && sourceFeeds.any { it.first !in exhausted }) item(span = { GridItemSpan(maxLineSpan) }) {
                        TextButton(onClick = { sourceFeeds.filter { it.first !in exhausted && it.first !in loading }.forEach { loadMore(it.first) } }, modifier = Modifier.fillMaxWidth()) { Text("Load more") }
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopVideoCard(video: HomeVideo, horizontal: Boolean, edgeToEdge: Boolean, searchResult: Boolean = false, open: () -> Unit) {
    val profile = LocalDeckThemeProfile.current
    val shape = RoundedCornerShape(if (edgeToEdge) 0.dp else profile.cornerRadiusDp.dp)
    var actionsExpanded by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    @Composable fun Thumbnail(modifier: Modifier) {
        Box(modifier.aspectRatio(deckThumbnailRatio()).clip(shape).background(TubeDeckSurfaceVariant).deckArtworkSource(video.thumbnailUrl)) {
            AsyncImage(model = video.thumbnailUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            if (video.durationText.isNotBlank()) Text(video.durationText, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.align(Alignment.BottomEnd).padding(5.dp).clip(RoundedCornerShape(4.dp)).background(Color.Black.copy(alpha = .8f)).padding(horizontal = 4.dp, vertical = 2.dp))
        }
    }
    @Composable fun Metadata(modifier: Modifier) {
        Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
            if (!searchResult) Box(Modifier.size(36.dp).clip(CircleShape).background(TubeDeckSurfaceVariant), contentAlignment = Alignment.Center) {
                Text(video.channelTitle.trim().take(1).uppercase().ifBlank { "Y" }, color = TubeDeckTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
            Column(Modifier.weight(1f)) {
                Text(video.title, color = TubeDeckTextPrimary, fontFamily = LocalDeckThemeProfile.current.fontFamily, fontWeight = FontWeight.Medium, fontSize = if (horizontal && searchResult) 18.sp else 16.sp, lineHeight = if (horizontal && searchResult) 24.sp else 22.sp, softWrap = true)
                Spacer(Modifier.height(4.dp))
                Text(listOfNotNull(video.channelTitle.takeIf { it.isNotBlank() },
                    if (video.viewCount >= 0) "${DesktopLayoutPolicy.compactCount(video.viewCount)} views" else null).joinToString(" · "),
                    color = TubeDeckTextSecondary, fontFamily = LocalDeckThemeProfile.current.fontFamily, fontSize = 13.sp, lineHeight = 18.sp, softWrap = true)
            }
            if (searchResult) Box {
                IconButton(onClick = { actionsExpanded = true }, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Default.MoreVert, "Video options", modifier = Modifier.size(22.dp))
                }
                DropdownMenu(expanded = actionsExpanded, onDismissRequest = { actionsExpanded = false }) {
                    DropdownMenuItem(text = { Text("Play video") }, onClick = { actionsExpanded = false; open() })
                    DropdownMenuItem(text = { Text("Copy link") }, onClick = {
                        actionsExpanded = false
                        clipboard.setText(androidx.compose.ui.text.AnnotatedString(video.url))
                    })
                    DropdownMenuItem(text = { Text("Share") }, onClick = {
                        actionsExpanded = false
                        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(android.content.Intent.EXTRA_TEXT, video.url)
                        }
                        runCatching { context.startActivity(android.content.Intent.createChooser(intent, "Share video")) }
                    })
                }
            }
        }
    }
    val click = Modifier.fillMaxWidth().tvInputHighlight(shape).clickable(onClick = open)
    if (horizontal) Row(Modifier.widthIn(max = 1100.dp).then(click), horizontalArrangement = Arrangement.spacedBy(16.dp)) { Thumbnail(Modifier.weight(.42f, fill = false).widthIn(max = 360.dp)); Metadata(Modifier.weight(.58f)) }
    else Column(click) { Thumbnail(Modifier.fillMaxWidth()); Spacer(Modifier.height(8.dp)); Metadata(Modifier.fillMaxWidth().padding(horizontal = if (edgeToEdge) 12.dp else 0.dp)) }
}
