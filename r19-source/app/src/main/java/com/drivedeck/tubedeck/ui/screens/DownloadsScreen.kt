package com.drivedeck.tubedeck.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.snap

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.drivedeck.tubedeck.data.model.*
import com.drivedeck.tubedeck.data.repository.DownloadQueuePolicy
import com.drivedeck.tubedeck.ui.components.tvInputHighlight
import com.drivedeck.tubedeck.ui.theme.*
import java.text.DateFormat
import java.util.Date

@Composable
fun DownloadsScreen(
    downloadQueue: List<DownloadTask>,
    offlineMediaList: List<OfflineMedia>,
    downloadHistory: List<DownloadTask>,
    initialTab: Int = 0,
    onPauseTask: (String) -> Unit,
    onResumeTask: (String) -> Unit,
    onCancelTask: (String) -> Unit,
    onRetryTask: (String) -> Unit,
    onPauseTasks: (Set<String>) -> Unit,
    onResumeOrRetryTasks: (Set<String>) -> Unit,
    onDeleteTasks: (Set<String>) -> Unit,
    onPauseAllTasks: () -> Unit,
    onResumeOrRetryAllTasks: () -> Unit,
    onDeleteAllTasks: () -> Unit,
    onClearFinished: () -> Unit,
    onClearHistory: () -> Unit,
    clipboardCount: Int,
    fileOperationBusy: Boolean,
    onCopyFiles: (Set<String>, Boolean) -> Unit,
    onPasteFiles: () -> Unit,
    onMoveFiles: (Set<String>) -> Unit,
    onDeleteFiles: (Set<String>) -> Unit,
    onPlayMedia: (OfflineMedia) -> Unit,
    onCustomDownload: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile=LocalDeckThemeProfile.current
    val nova = profile.name == "NOVA"
    val identity=StandardIdentities.of(profile.name)
    var selectedTab by rememberSaveable { mutableIntStateOf(initialTab) }
    var customUrl by rememberSaveable { mutableStateOf("") }
    var filterType by rememberSaveable { mutableStateOf("All") }
    var selectedTaskIds by remember { mutableStateOf(setOf<String>()) }
    var confirmDeleteSelected by rememberSaveable { mutableStateOf(false) }
    var confirmDeleteAll by rememberSaveable { mutableStateOf(false) }
    var selectedFileIds by remember { mutableStateOf(setOf<String>()) }
    var confirmDeleteFiles by remember { mutableStateOf(setOf<String>()) }
    var vaultListView by rememberSaveable(profile.name) { mutableStateOf(profile.name == "AXIS") }
    val landscapeVault = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    var librarySearch by rememberSaveable { mutableStateOf("") }
    var librarySort by rememberSaveable { mutableStateOf("Newest") }
    var librarySortOpen by remember { mutableStateOf(false) }
    var librarySearchOpen by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(initialTab) { selectedTab = initialTab.coerceIn(0, 2) }
    BackHandler(enabled = librarySortOpen || librarySearchOpen || selectedFileIds.isNotEmpty() || selectedTaskIds.isNotEmpty()) {
        when {
            librarySortOpen -> librarySortOpen = false
            librarySearchOpen -> { librarySearchOpen = false; librarySearch = "" }
            selectedFileIds.isNotEmpty() -> selectedFileIds = emptySet()
            else -> selectedTaskIds = emptySet()
        }
    }
    var queueListView by rememberSaveable { mutableStateOf(false) }
    var finishedActionsOpen by rememberSaveable { mutableStateOf(false) }
    var showNewDownload by rememberSaveable { mutableStateOf(false) }
    var confirmClearHistory by rememberSaveable { mutableStateOf(false) }
    val pendingQueue = remember(downloadQueue) { DownloadQueuePolicy.pendingTasks(downloadQueue) }
    LaunchedEffect(offlineMediaList) {
        selectedFileIds = selectedFileIds.intersect(offlineMediaList.mapTo(mutableSetOf()) { it.id })
    }

    LaunchedEffect(pendingQueue) {
        val validIds = pendingQueue.mapTo(mutableSetOf()) { it.id }
        selectedTaskIds = selectedTaskIds.intersect(validIds)
    }

    val tabs = listOf(
        "Library (${offlineMediaList.size})",
        "Queue (${pendingQueue.size})",
        "Activity (${downloadHistory.size})"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .deckBackdrop()
            .statusBarsPadding() // FIX: Status Bar overlap
            .navigationBarsPadding() // FIX: Bottom Nav overlap
    ) {
        // Drawer Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = TubeDeckSurface,
            tonalElevation = 8.dp
        ) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = if (landscapeVault) 2.dp else 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.DownloadForOffline, contentDescription = null, tint = TubeDeckAccentCyan)
                        Text(
                            if(nova) "N / Transfer studio" else identity.library,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TubeDeckTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { showNewDownload = !showNewDownload }) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text("New download", fontSize = 11.sp)
                        }
                        IconButton(onClick = onClose) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = TubeDeckTextSecondary)
                        }
                    }
                }

                if(nova && !landscapeVault) {
                    Row(Modifier.fillMaxWidth().padding(vertical=5.dp),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                        listOf("LIBRARY" to offlineMediaList.size,"QUEUE" to pendingQueue.size,"ACTIVITY" to downloadHistory.size).forEachIndexed { index,(label,count) ->
                            Column(Modifier.weight(1f).background(TubeDeckSurfaceVariant,RoundedCornerShape(4.dp)).clickable { selectedTab=index; selectedFileIds=emptySet(); selectedTaskIds=emptySet() }.padding(7.dp)) {
                                Text(label,fontFamily=androidx.compose.ui.text.font.FontFamily.Monospace,color=TubeDeckTextSecondary,fontSize=10.sp)
                                Text(count.toString(),fontSize=22.sp,fontWeight=FontWeight.Bold,color=TubeDeckAccentCyan)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(if (landscapeVault) 0.dp else 4.dp))

                if(!nova && identity.nav !in setOf(StandardNav.MOBILE,StandardNav.DESKTOP)) {
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(if(identity.nav in setOf(StandardNav.MONO,StandardNav.TEXT_MENU))0.dp else 5.dp)) {
                        tabs.forEachIndexed { index,title ->
                            val selected=selectedTab==index
                            val filled=identity.nav in setOf(StandardNav.TV,StandardNav.EXPRESSIVE,StandardNav.COCKPIT,StandardNav.CATALOG,StandardNav.DISCOVERY)
                            val bg=if(selected && filled)TubeDeckAccentCyan else if(selected)TubeDeckSurfaceHighlight else TubeDeckSurface
                            Column(Modifier.weight(1f).clip(RoundedCornerShape(identity.radius.coerceIn(0,24).dp)).background(bg).clickable{selectedTab=index;selectedFileIds=emptySet();selectedTaskIds=emptySet()}.heightIn(min=44.dp).padding(5.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
                                val fg=if(selected&&filled)bestReadableText(bg) else if(selected)TubeDeckActionText else TubeDeckTextPrimary
                                if(!landscapeVault && identity.nav in setOf(StandardNav.CATALOG,StandardNav.EDITORIAL,StandardNav.TV,StandardNav.COCKPIT))Text(listOf(offlineMediaList.size,pendingQueue.size,downloadHistory.size)[index].toString(),color=fg,fontSize=20.sp,fontWeight=FontWeight.Bold)
                                Text(title,color=fg,fontFamily=profile.fontFamily,fontSize=11.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                                if(selected&&!filled)Box(Modifier.fillMaxWidth().height(2.dp).background(TubeDeckActionText))
                            }
                        }
                    }
                } else ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = TubeDeckSurface,
                    contentColor = TubeDeckAccentCyan,
                    edgePadding = 4.dp,
                    divider = {}
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index; selectedFileIds = emptySet(); selectedTaskIds = emptySet() },
                            text = {
                                Text(
                                    title,
                                    fontSize = 10.5.sp,
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedTab == index) TubeDeckAccentCyan else TubeDeckTextSecondary
                                )
                            }
                        )
                    }
                }
            }
            }
        }

        Box(modifier = Modifier.fillMaxSize().padding(if (landscapeVault) 6.dp else 12.dp)) {
            when (selectedTab) {
                0 -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf("All", "Videos", "Audio", "Auto-saved").forEach { filter ->
                                    val isSelected = filterType == filter
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .tvInputHighlight(RoundedCornerShape(8.dp))
                                            .clickable { filterType = filter; selectedFileIds = emptySet() }
                                            .border(1.dp, if (isSelected) TubeDeckAccentMint else TubeDeckBorder, RoundedCornerShape(8.dp)),
                                        color = if (isSelected) TubeDeckAccentMint.copy(alpha = 0.2f) else TubeDeckSurfaceVariant
                                    ) {
                                        Text(
                                            filter,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            fontSize = 11.sp,
                                            color = if (isSelected) TubeDeckAccentMint else TubeDeckTextSecondary
                                        )
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                TextButton(
                                    onClick = { vaultListView = false },
                                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 0.dp)
                                ) {
                                    Icon(
                                        Icons.Default.GridView,
                                        contentDescription = "Tile view",
                                        modifier = Modifier.size(17.dp),
                                        tint = if (!vaultListView) TubeDeckAccentCyan else TubeDeckTextSecondary
                                    )

                                }
                                TextButton(
                                    onClick = { vaultListView = true },
                                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 0.dp)
                                ) {
                                    Icon(
                                        Icons.Default.ViewList,
                                        contentDescription = "List view",
                                        modifier = Modifier.size(17.dp),
                                        tint = if (vaultListView) TubeDeckAccentCyan else TubeDeckTextSecondary
                                    )

                                }
                            }
                        }
                        val filteredList = remember(offlineMediaList, filterType, librarySearch, librarySort) {
                            OfflineLibraryPolicy.select(offlineMediaList, filterType, librarySearch, librarySort)
                        }
                        LaunchedEffect(filteredList) {
                            selectedFileIds = selectedFileIds.intersect(filteredList.mapTo(mutableSetOf()) { it.id })
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(if (selectedFileIds.isEmpty()) "${filteredList.size} files" else "${selectedFileIds.size} selected",
                                Modifier.weight(1f), fontSize = 12.sp, color = TubeDeckTextSecondary)
                            IconButton(onClick = { librarySearchOpen = !librarySearchOpen; if (!librarySearchOpen) librarySearch = "" }) {
                                Icon(Icons.Default.Search, "Search library")
                            }
                            Box {
                                TextButton(onClick = { librarySortOpen = true }) { Text(librarySort) }
                                DropdownMenu(expanded = librarySortOpen, onDismissRequest = { librarySortOpen = false }) {
                                    listOf("Newest", "Oldest", "Title", "Largest").forEach { order ->
                                        DropdownMenuItem(text = { Text(order) }, onClick = { librarySort = order; librarySortOpen = false })
                                    }
                                }
                            }
                        }
                        if (librarySearchOpen) OutlinedTextField(value = librarySearch, onValueChange = { librarySearch = it; selectedFileIds = emptySet() },
                            modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("Search downloaded media") })
                        Spacer(Modifier.height(if (landscapeVault) 0.dp else 5.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    selectedFileIds = if (selectedFileIds.containsAll(filteredList.map { it.id })) {
                                        emptySet()
                                    } else {
                                        filteredList.mapTo(mutableSetOf()) { it.id }
                                    }
                                },
                                enabled = !fileOperationBusy && filteredList.isNotEmpty(),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Icon(Icons.Default.SelectAll, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (selectedFileIds.containsAll(filteredList.map { it.id }) && filteredList.isNotEmpty()) "None" else "Select", fontSize = 10.sp)
                            }
                            if (clipboardCount > 0) OutlinedButton(
                                onClick = onPasteFiles,
                                enabled = !fileOperationBusy && clipboardCount > 0,
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Icon(Icons.Default.ContentPaste, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Paste ($clipboardCount)", fontSize = 10.sp, maxLines = 1)
                            }
                            if (selectedFileIds.isNotEmpty()) Box(modifier = Modifier.weight(1f)) {
                                OutlinedButton(
                                    onClick = { finishedActionsOpen = true },
                                    enabled = !fileOperationBusy && selectedFileIds.isNotEmpty(),
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                ) {
                                    Icon(Icons.Default.MoreVert, null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Manage", fontSize = 10.sp)
                                }
                                DropdownMenu(
                                    expanded = finishedActionsOpen,
                                    onDismissRequest = { finishedActionsOpen = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Copy") },
                                        leadingIcon = { Icon(Icons.Default.ContentCopy, null) },
                                        onClick = { finishedActionsOpen = false; onCopyFiles(selectedFileIds, false) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Move") },
                                        leadingIcon = { Icon(Icons.Default.DriveFileMove, null) },
                                        onClick = { finishedActionsOpen = false; onMoveFiles(selectedFileIds) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Delete", color = TubeDeckError) },
                                        leadingIcon = { Icon(Icons.Default.DeleteOutline, null, tint = TubeDeckError) },
                                        onClick = { finishedActionsOpen = false; confirmDeleteFiles = selectedFileIds }
                                    )
                                }
                            }
                        }
                        if (fileOperationBusy) LinearProgressIndicator(Modifier.fillMaxWidth())
                        if (filteredList.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(if (offlineMediaList.isEmpty()) "No downloaded media yet. Use New download to get started." else "No matching media", color = TubeDeckTextSecondary)
                            }
                        } else if (vaultListView) {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(filteredList, key = { it.id }) { media ->
                                    OfflineMediaListRow(
                                        media = media,
                                        selected = media.id in selectedFileIds,
                                        enabled = !fileOperationBusy,
                                        onSelectedChange = {
                                            selectedFileIds = if (it) selectedFileIds + media.id else selectedFileIds - media.id
                                        },
                                        onPlay = { onPlayMedia(media) },
                                        onCopy = { onCopyFiles(setOf(media.id), false) },
                                        onCut = { onCopyFiles(setOf(media.id), true) },
                                        onMove = { onMoveFiles(setOf(media.id)) },
                                        onDelete = { confirmDeleteFiles = setOf(media.id) }
                                    )
                                }
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 170.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(filteredList, key = { it.id }) { media ->
                                    OfflineMediaCard(
                                        media = media, selected = media.id in selectedFileIds, enabled = !fileOperationBusy,
                                        onSelectedChange = { selectedFileIds = if (it) selectedFileIds + media.id else selectedFileIds - media.id },
                                        onPlay = { onPlayMedia(media) },
                                        onCopy = { onCopyFiles(setOf(media.id), false) },
                                        onCut = { onCopyFiles(setOf(media.id), true) },
                                        onMove = { onMoveFiles(setOf(media.id)) },
                                        onDelete = { confirmDeleteFiles = setOf(media.id) }
                                    )
                                }
                            }
                        }
                    }
                }
                1 -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        val allSelected = pendingQueue.isNotEmpty() &&
                            selectedTaskIds.size == pendingQueue.size
                        val selectedCount = selectedTaskIds.size

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    "Pending downloads",
                                    fontSize = 13.sp,
                                    color = TubeDeckTextSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    if (selectedCount > 0) "$selectedCount selected"
                                    else "${pendingQueue.size} tasks",
                                    fontSize = 10.sp,
                                    color = if (selectedCount > 0) TubeDeckAccentCyan else TubeDeckTextSecondary
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(
                                    onClick = { queueListView = false },
                                    contentPadding = PaddingValues(horizontal = 5.dp, vertical = 0.dp)
                                ) {
                                    Icon(
                                        Icons.Default.GridView,
                                        contentDescription = "Queue tile view",
                                        modifier = Modifier.size(16.dp),
                                        tint = if (!queueListView) TubeDeckAccentCyan else TubeDeckTextSecondary
                                    )
                                }
                                TextButton(
                                    onClick = { queueListView = true },
                                    contentPadding = PaddingValues(horizontal = 5.dp, vertical = 0.dp)
                                ) {
                                    Icon(
                                        Icons.Default.ViewList,
                                        contentDescription = "Queue list view",
                                        modifier = Modifier.size(16.dp),
                                        tint = if (queueListView) TubeDeckAccentCyan else TubeDeckTextSecondary
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    selectedTaskIds = if (allSelected) {
                                        emptySet()
                                    } else {
                                        pendingQueue.mapTo(mutableSetOf()) { it.id }
                                    }
                                },
                                enabled = pendingQueue.isNotEmpty(),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                            ) {
                                Icon(Icons.Default.SelectAll, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (allSelected) "Clear selection" else "Select all", fontSize = 10.sp)
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (selectedCount > 0) "$selectedCount selected" else "Batch actions",
                                fontSize = 10.sp,
                                color = if (selectedCount > 0) TubeDeckAccentCyan else TubeDeckTextSecondary
                            )
                        }

                        Spacer(Modifier.height(5.dp))

                        val scopedTasks = if (selectedTaskIds.isEmpty()) pendingQueue else pendingQueue.filter { it.id in selectedTaskIds }
                        val selectedScope = selectedTaskIds.isNotEmpty()
                        val scopeLabel = if (selectedScope) "selected" else "all"
                        QueueBatchControls(actions = listOf(
                            QueueBatchAction("Pause $scopeLabel", Icons.Default.Pause,
                                scopedTasks.any { it.status == TaskStatus.DOWNLOADING || it.status == TaskStatus.QUEUED },
                                onClick = { if (selectedScope) onPauseTasks(selectedTaskIds) else onPauseAllTasks() }),
                            QueueBatchAction("Resume / retry $scopeLabel", Icons.Default.Refresh,
                                scopedTasks.any { it.status == TaskStatus.PAUSED || it.status == TaskStatus.FAILED },
                                onClick = { if (selectedScope) onResumeOrRetryTasks(selectedTaskIds) else onResumeOrRetryAllTasks() }),
                            QueueBatchAction("Delete $scopeLabel", Icons.Default.DeleteOutline, scopedTasks.isNotEmpty(),
                                destructive = true, onClick = { if (selectedScope) confirmDeleteSelected = true else confirmDeleteAll = true })
                        ))

                        Spacer(Modifier.height(8.dp))

                        if (pendingQueue.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No pending downloads", color = TubeDeckTextSecondary)
                            }
                        } else if (queueListView) {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(pendingQueue, key = { it.id }) { task ->
                                    QueueTaskCard(
                                        task = task,
                                        selected = task.id in selectedTaskIds,
                                        onSelectedChange = { selected ->
                                            selectedTaskIds = if (selected) {
                                                selectedTaskIds + task.id
                                            } else {
                                                selectedTaskIds - task.id
                                            }
                                        },
                                        onPause = { onPauseTask(task.id) },
                                        onResume = { onResumeTask(task.id) },
                                        onCancel = { onCancelTask(task.id) },
                                        onRetry = { onRetryTask(task.id) }
                                    )
                                }
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 220.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(pendingQueue, key = { it.id }) { task ->
                                    QueueTaskCard(
                                        task = task,
                                        selected = task.id in selectedTaskIds,
                                        onSelectedChange = { selected ->
                                            selectedTaskIds = if (selected) {
                                                selectedTaskIds + task.id
                                            } else {
                                                selectedTaskIds - task.id
                                            }
                                        },
                                        onPause = { onPauseTask(task.id) },
                                        onResume = { onResumeTask(task.id) },
                                        onCancel = { onCancelTask(task.id) },
                                        onRetry = { onRetryTask(task.id) }
                                    )
                                }
                            }
                        }
                    }
                }
                2 -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Download activity", fontSize = 13.sp, color = TubeDeckTextSecondary, fontWeight = FontWeight.SemiBold)
                            TextButton(onClick = { confirmClearHistory = true }, enabled = downloadHistory.isNotEmpty()) {
                                Text("Clear history", fontSize = 12.sp, color = TubeDeckError)
                            }
                        }
                        if (downloadHistory.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("No download activity yet", color = TubeDeckTextSecondary)
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(downloadHistory.sortedByDescending { it.eventAt }) { item -> HistoryItemCard(item = item) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewDownload) {
        AlertDialog(onDismissRequest = { showNewDownload = false },
            title = { Text("New download") },
            text = { OutlinedTextField(value = customUrl, onValueChange = { customUrl = it },
                singleLine = true, modifier = Modifier.fillMaxWidth(), label = { Text("YouTube URL") }) },
            confirmButton = { Button(enabled = customUrl.isNotBlank(), onClick = {
                val url = customUrl.trim(); customUrl = ""; showNewDownload = false; onCustomDownload(url)
            }) { Text("Continue") } },
            dismissButton = { TextButton(onClick = { showNewDownload = false }) { Text("Cancel") } })
    }
    if (confirmClearHistory) {
        AlertDialog(onDismissRequest = { confirmClearHistory = false }, title = { Text("Clear download activity?") },
            text = { Text("This removes activity records, not your saved media.") },
            confirmButton = { TextButton(onClick = { confirmClearHistory = false; onClearHistory() }) { Text("Clear") } },
            dismissButton = { TextButton(onClick = { confirmClearHistory = false }) { Text("Cancel") } })
    }

    if (confirmDeleteSelected) {
        AlertDialog(
            onDismissRequest = { confirmDeleteSelected = false },
            title = { Text("Delete selected queue items?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteTasks(selectedTaskIds)
                        selectedTaskIds = emptySet()
                        confirmDeleteSelected = false
                    }
                ) { Text("Delete", color = TubeDeckError) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteSelected = false }) { Text("Cancel") }
            }
        )
    }

    if (confirmDeleteFiles.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { confirmDeleteFiles = emptySet() },
            title = { Text("Delete ${confirmDeleteFiles.size} files?") },
            confirmButton = { TextButton(onClick = {
                onDeleteFiles(confirmDeleteFiles)
                confirmDeleteFiles = emptySet()
            }) { Text("Delete", color = TubeDeckError) } },
            dismissButton = { TextButton(onClick = { confirmDeleteFiles = emptySet() }) { Text("Cancel") } }
        )
    }
    if (confirmDeleteAll) {
        AlertDialog(
            onDismissRequest = { confirmDeleteAll = false },
            title = { Text("Delete the entire queue?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteAllTasks()
                        selectedTaskIds = emptySet()
                        confirmDeleteAll = false
                    }
                ) { Text("Delete all", color = TubeDeckError) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteAll = false }) { Text("Cancel") }
            }
        )
    }
}
@Composable
fun OfflineMediaCard(media: OfflineMedia, selected: Boolean, enabled: Boolean, onSelectedChange: (Boolean) -> Unit,
                     onPlay: () -> Unit, onCopy: () -> Unit, onCut: () -> Unit, onMove: () -> Unit, onDelete: () -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }
    val profile = LocalDeckThemeProfile.current
    val cardShape = RoundedCornerShape(profile.cornerRadiusDp.dp)
    Surface(
        modifier = Modifier.fillMaxWidth().clip(cardShape).border(1.dp, TubeDeckBorder, cardShape).tvInputHighlight().clickable(enabled = enabled, onClick = onPlay),
        color = TubeDeckSurfaceVariant
    ) {
        Column(modifier = Modifier.padding(profile.contentGapDp.dp)) {
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(deckThumbnailRatio()).clip(cardShape)) {
                OfflineThumbnail(media = media, modifier = Modifier.fillMaxSize())
                if (media.durationSeconds > 0) {
                    val seconds = media.durationSeconds
                    val duration = if (seconds >= 3600) "%d:%02d:%02d".format(seconds / 3600, (seconds / 60) % 60, seconds % 60) else "%d:%02d".format(seconds / 60, seconds % 60)
                    Text(duration, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium,
                        modifier = Modifier.align(Alignment.BottomEnd).padding(5.dp).clip(RoundedCornerShape(4.dp)).background(Color.Black.copy(alpha = .82f)).padding(horizontal = 4.dp, vertical = 2.dp))
                }
                Box(modifier = Modifier.size(32.dp).align(Alignment.Center).clip(CircleShape).background(Color.Black.copy(alpha = 0.6f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.PlayArrow, null, tint = TubeDeckAccentMint)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(media.title, fontFamily = profile.fontFamily, fontSize = DeckVisualPolicy.titleSize(profile).sp, lineHeight = (DeckVisualPolicy.titleSize(profile)+6).sp, fontWeight = FontWeight.Medium, color = TubeDeckTextPrimary, softWrap = true)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (media.autoSaved) "Auto-saved · ${media.qualityLabel}" else media.qualityLabel, modifier = Modifier.weight(1f), fontSize = 12.sp, lineHeight = 16.sp, color = TubeDeckTextSecondary)
                Checkbox(checked = selected, onCheckedChange = onSelectedChange, enabled = enabled, modifier = Modifier.size(32.dp))
                Box {
                    IconButton(onClick = { menuOpen = true }, enabled = enabled, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.MoreVert, "File actions", tint = TubeDeckTextSecondary) }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(text = { Text("Copy") }, onClick = { menuOpen = false; onCopy() })
                        
                        DropdownMenuItem(text = { Text("Move") }, onClick = { menuOpen = false; onMove() })
                        DropdownMenuItem(text = { Text("Delete") }, onClick = { menuOpen = false; onDelete() })
                    }
                }
            }
        }
    }
}

@Composable
private fun OfflineMediaListRow(
    media: OfflineMedia,
    selected: Boolean,
    enabled: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    onPlay: () -> Unit,
    onCopy: () -> Unit,
    onCut: () -> Unit,
    onMove: () -> Unit,
    onDelete: () -> Unit,
    compact: Boolean = false
) {
    var menuOpen by remember { mutableStateOf(false) }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, if (selected) TubeDeckAccentCyan else TubeDeckBorder, RoundedCornerShape(10.dp))
            .tvInputHighlight(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onPlay),
        color = if (selected) TubeDeckAccentCyan.copy(alpha = 0.07f) else TubeDeckSurfaceVariant
    ) {
        if (compact) {
            Column(Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OfflineThumbnail(media, Modifier.size(64.dp, 40.dp).clip(RoundedCornerShape(5.dp)))
                    Text(media.title, Modifier.weight(1f), color = TubeDeckTextPrimary,
                        fontSize = 12.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = selected, onCheckedChange = onSelectedChange, enabled = enabled,
                        modifier = Modifier.size(32.dp))
                    Text(media.qualityLabel, Modifier.weight(1f), color = TubeDeckTextSecondary,
                        fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    IconButton(onClick = { menuOpen = true }, enabled = enabled, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.MoreVert, "File actions", tint = TubeDeckTextSecondary)
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(text = { Text("Copy to…") }, onClick = { menuOpen = false; onCopy() })
                        
                        DropdownMenuItem(text = { Text("Move to…") }, onClick = { menuOpen = false; onMove() })
                        DropdownMenuItem(text = { Text("Delete") }, onClick = { menuOpen = false; onDelete() })
                    }
                }
            }
        } else Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Checkbox(
                checked = selected,
                onCheckedChange = onSelectedChange,
                enabled = enabled,
                modifier = Modifier.size(28.dp)
            )
            OfflineThumbnail(
                media = media,
                modifier = Modifier.size(92.dp, 54.dp).clip(RoundedCornerShape(6.dp))
            )
            Column(Modifier.weight(1f)) {
                Text(
                    media.title,
                    color = TubeDeckTextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    listOf(media.qualityLabel, media.format)
                        .filter { it.isNotBlank() }
                        .joinToString(" · "),
                    color = TubeDeckTextSecondary,
                    fontSize = 10.sp
                )
            }
            IconButton(onClick = onPlay, enabled = enabled, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = TubeDeckAccentMint)
            }
            Box {
                IconButton(onClick = { menuOpen = true }, enabled = enabled, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.MoreVert, contentDescription = "File actions", tint = TubeDeckTextSecondary)
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(text = { Text("Copy to…") }, onClick = { menuOpen = false; onCopy() })
                    
                    DropdownMenuItem(text = { Text("Move to…") }, onClick = { menuOpen = false; onMove() })
                    DropdownMenuItem(text = { Text("Delete") }, onClick = { menuOpen = false; onDelete() })
                }
            }
        }
    }
}

@Composable
fun QueueTaskCard(
    task: DownloadTask,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onCancel: () -> Unit,
    onRetry: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(
                1.dp,
                if (selected) TubeDeckAccentCyan else TubeDeckBorder,
                RoundedCornerShape(12.dp)
            )
            .tvInputHighlight(RoundedCornerShape(12.dp))
            .clickable { onSelectedChange(!selected) },
        color = if (selected) TubeDeckAccentCyan.copy(alpha = 0.08f) else TubeDeckSurfaceVariant
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Checkbox(
                    checked = selected,
                    onCheckedChange = onSelectedChange,
                    modifier = Modifier.size(28.dp),
                    colors = CheckboxDefaults.colors(checkedColor = TubeDeckAccentCyan)
                )
                AsyncImage(model = task.thumbnailUrl, contentDescription = null, modifier = Modifier.size(60.dp, 36.dp).clip(RoundedCornerShape(4.dp)), contentScale = ContentScale.Crop)
                Column(modifier = Modifier.weight(1f)) {
                    Text(task.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TubeDeckTextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${task.quality} · ${task.speed}", fontSize = 10.sp, color = TubeDeckAccentCyan)
                }
                when (task.status) {
                    TaskStatus.DOWNLOADING, TaskStatus.QUEUED ->
                        IconButton(onClick = onPause, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Pause, "Pause", tint = TubeDeckTextPrimary)
                        }
                    TaskStatus.PAUSED ->
                        IconButton(onClick = onResume, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.PlayArrow, "Resume", tint = TubeDeckTextPrimary)
                        }
                    TaskStatus.FAILED ->
                        IconButton(onClick = onRetry, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Refresh, "Retry", tint = TubeDeckTextPrimary)
                        }
                    TaskStatus.COMPLETED, TaskStatus.CANCELLED, TaskStatus.RETRIED -> Unit
                }
                IconButton(onClick = onCancel, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.Close, null, tint = TubeDeckTextSecondary) }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "${task.status.name.lowercase().replaceFirstChar { it.uppercase() }} · ${task.downloadedBytes / 1_048_576} MB" +
                    if (task.totalBytes > 0) " / ${task.totalBytes / 1_048_576} MB" else "",
                fontSize = 10.sp, color = TubeDeckTextSecondary
            )
            task.errorMessage?.let { Text(it, fontSize = 11.sp, color = TubeDeckError) }
            if (task.totalBytes > 0) {
                val motion = LocalDeckVisuals.current.motion
                val animatedProgress by animateFloatAsState(task.progress.coerceIn(0f,1f), animationSpec = if (motion) tween(300) else snap(), label = "download progress")
                LinearProgressIndicator(progress = { animatedProgress }, modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape), color = TubeDeckAccentCyan, trackColor = TubeDeckBackground)
            } else if (task.status == TaskStatus.DOWNLOADING) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(4.dp))
            }
        }
    }
}


private data class QueueBatchAction(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val enabled: Boolean,
    val destructive: Boolean = false,
    val onClick: () -> Unit
)

@Composable
private fun QueueBatchControls(actions: List<QueueBatchAction>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        actions.forEach { action ->
            OutlinedButton(
                onClick = action.onClick,
                enabled = action.enabled,
                modifier = Modifier.height(34.dp),
                contentPadding = PaddingValues(horizontal = 9.dp, vertical = 0.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (action.destructive) TubeDeckError else TubeDeckAccentCyan
                )
            ) {
                Icon(action.icon, null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text(action.label, fontSize = 10.sp, maxLines = 1)
            }
        }
    }
}


@Composable
fun HistoryItemCard(item: DownloadTask) {
    val statusLabel = when (item.status) {
        TaskStatus.COMPLETED -> "Completed"
        TaskStatus.FAILED -> "Failed"
        TaskStatus.CANCELLED -> "Cancelled"
        TaskStatus.RETRIED -> "Retried"
        TaskStatus.PAUSED -> "Paused"
        TaskStatus.DOWNLOADING -> "Downloading"
        TaskStatus.QUEUED -> "Queued"
    }
    val statusColor = when (item.status) {
        TaskStatus.COMPLETED -> TubeDeckSuccess
        TaskStatus.FAILED, TaskStatus.CANCELLED -> TubeDeckError
        TaskStatus.RETRIED -> TubeDeckAccentCyan
        else -> TubeDeckTextSecondary
    }
    val eventText = remember(item.eventAt) {
        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(item.eventAt))
    }

    Surface(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, TubeDeckBorder, RoundedCornerShape(10.dp)),
        color = TubeDeckSurfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AsyncImage(
                model = item.thumbnailUrl,
                contentDescription = null,
                modifier = Modifier.size(60.dp, 36.dp).clip(RoundedCornerShape(4.dp)),
                contentScale = ContentScale.Crop
            )
            Column(Modifier.weight(1f)) {
                Text(
                    item.title,
                    fontSize = 12.sp,
                    color = TubeDeckTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    buildString {
                        append(eventText)
                        if (item.retryCount > 0) append(" · retries ").append(item.retryCount)
                    },
                    fontSize = 9.5.sp,
                    color = TubeDeckTextSecondary,
                    maxLines = 1
                )
                item.errorMessage?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        it,
                        fontSize = 9.5.sp,
                        color = TubeDeckTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(statusLabel, fontSize = 10.sp, color = statusColor, fontWeight = FontWeight.Bold)
        }
    }
}
