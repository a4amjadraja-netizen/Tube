package com.drivedeck.tubedeck.ui.screens

import android.content.Intent
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivedeck.tubedeck.auth.GoogleAccountProfile
import com.drivedeck.tubedeck.auth.GoogleAccountSession
import com.drivedeck.tubedeck.auth.YoutubeAuthorizationState
import com.drivedeck.tubedeck.data.model.DownloadMode
import com.drivedeck.tubedeck.data.model.PlayerMode
import com.drivedeck.tubedeck.data.model.TubeDeckSettings
import com.drivedeck.tubedeck.player.YtDlpUpdateManager
import com.drivedeck.tubedeck.player.PlaybackDiagnostics
import com.drivedeck.tubedeck.ui.components.CompactQualityDropdown
import com.drivedeck.tubedeck.ui.components.InterfaceSectionHeader
import com.drivedeck.tubedeck.ui.components.InterfaceToggle
import com.drivedeck.tubedeck.ui.components.tvInputHighlight
import com.drivedeck.tubedeck.ui.components.RemoteInputTrainingDialog
import com.drivedeck.tubedeck.data.repository.TubeDeckRepository
import com.drivedeck.tubedeck.data.model.GlobalVideoQuality
import com.drivedeck.tubedeck.ui.theme.*
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun SettingsScreen(
    currentSettings: TubeDeckSettings,
    blockedAdsCount: Int,
    googleAccount: GoogleAccountProfile? = null,
    onGoogleAccountClick: () -> Unit = {},
    onPreviewSettings: (TubeDeckSettings) -> Unit,
    onSaveSettings: (TubeDeckSettings) -> Unit,
    onResetAdBlockStats: () -> Unit,
    onClearWatchHistory: () -> Unit = {},
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val updateScope = rememberCoroutineScope()
    val ytDlpState by YtDlpUpdateManager.state.collectAsState()
    val googleAccountSession = remember { GoogleAccountSession.get(context) }
    val youtubeAuthStatus by googleAccountSession.status.collectAsState()
    LaunchedEffect(Unit) {
        YtDlpUpdateManager.scheduleWeekly(context)
        YtDlpUpdateManager.refreshState(context)
        YtDlpUpdateManager.refreshLatestVersion(context)
    }
    var downloadDir by remember { mutableStateOf(currentSettings.downloadDir) }
    var downloadTreeUri by remember { mutableStateOf(currentSettings.downloadTreeUri) }
    var folderError by remember { mutableStateOf<String?>(null) }
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
                require(DocumentFile.fromTreeUri(context, uri)?.canWrite() == true) { "This folder is not writable" }
                downloadTreeUri = uri.toString()
                folderError = null
            }.onFailure { folderError = it.message ?: "Could not access selected folder" }
        }
    }
    val chosenFolderName = remember(downloadTreeUri) {
        downloadTreeUri?.let { value ->
            runCatching { DocumentFile.fromTreeUri(context, Uri.parse(value))?.name }.getOrNull()
        }
    }
    
    var autoSaveCompletedVideos by remember { mutableStateOf(currentSettings.autoSaveCompletedVideos) }
    var excludeNewsFromAutoSave by remember { mutableStateOf(currentSettings.excludeNewsFromAutoSave) }
    var playbackBackMode by remember { mutableStateOf(currentSettings.playbackBackMode) }

    var instantMode by remember { mutableStateOf(currentSettings.instantMode) }
    
    var customMode by remember { mutableStateOf(currentSettings.customMode) }
    
    var playlistMode by remember { mutableStateOf(currentSettings.playlistMode) }
    
    var homeSuggestionsEnabled by remember { mutableStateOf(currentSettings.homeSuggestionsEnabled) }
    var homeHistoryEnabled by remember { mutableStateOf(currentSettings.homeHistoryEnabled) }
    var homeTrendingEnabled by remember { mutableStateOf(currentSettings.homeTrendingEnabled) }
    var homeOfflineEnabled by remember { mutableStateOf(currentSettings.homeOfflineEnabled) }
    var autoRotatePlayback by remember { mutableStateOf(currentSettings.autoRotatePlayback) }
    var playerMode by remember { mutableStateOf(currentSettings.playerMode) }
    var xyAutoCompatibilityMode by remember { mutableStateOf(currentSettings.xyAutoCompatibilityMode) }
    var forceTvNavigation by remember { mutableStateOf(currentSettings.forceTvNavigation) }
    var preferredPlaybackQualityHeight by remember { mutableIntStateOf(currentSettings.preferredPlaybackQualityHeight) }
    var playbackOverride by remember { mutableStateOf(currentSettings.playbackQualityOverride) }
    var instantOverride by remember { mutableStateOf(currentSettings.instantQualityOverride) }
    var customOverride by remember { mutableStateOf(currentSettings.customQualityOverride) }
    var playlistOverride by remember { mutableStateOf(currentSettings.playlistQualityOverride) }
    var autoSaveOverride by remember { mutableStateOf(currentSettings.autoSaveQualityOverride) }
    var preferredPlaybackSpeed by remember { mutableFloatStateOf(currentSettings.preferredPlaybackSpeed.coerceIn(0.25f, 5.0f)) }
    var seekIntervalSeconds by remember { mutableIntStateOf(currentSettings.seekIntervalSeconds.coerceIn(5, 60)) }
    
    var showProtectionControls by remember { mutableStateOf(false) }
    var adBlockEnabled by remember { mutableStateOf(currentSettings.adBlockEnabled) }
    var blockVideoAds by remember { mutableStateOf(currentSettings.blockVideoAds) }
    var blockBannerAds by remember { mutableStateOf(currentSettings.blockBannerAds) }
    var blockTrackers by remember { mutableStateOf(currentSettings.blockTrackers) }
    var sponsorBlockEnabled by remember { mutableStateOf(currentSettings.sponsorBlockEnabled) }
    var blockShortsEnabled by remember { mutableStateOf(currentSettings.blockShortsEnabled) }
    var pipEnabled by remember { mutableStateOf(currentSettings.pipEnabled) }
    var autoLoadEpisodes by remember { mutableStateOf(currentSettings.autoLoadEpisodes) }
    var autoLoadUpNext by remember { mutableStateOf(currentSettings.autoLoadUpNext) }
    var sideBySideEpisodeFeeds by remember { mutableStateOf(currentSettings.sideBySideEpisodeFeeds) }
    var desktopYoutubeUiEnabled by remember { mutableStateOf(currentSettings.desktopYoutubeUiEnabled) }
    var playerControllerScale by remember {
        mutableFloatStateOf(currentSettings.playerControllerScale.coerceIn(0.85f, 1.65f))
    }
    var equalizerTextScale by remember {
        mutableFloatStateOf(currentSettings.equalizerTextScale.coerceIn(1.0f, 1.8f))
    }
    var showRelevantShelf by remember { mutableStateOf(currentSettings.showRelevantShelf) }
    var showEpisodesShelf by remember { mutableStateOf(currentSettings.showEpisodesShelf) }
    var floatingCardsMode by remember { mutableStateOf(currentSettings.floatingCardsMode) }
    var animatedCardPreviews by remember { mutableStateOf(currentSettings.animatedCardPreviews) }
    var hideWatchedRecommendations by remember { mutableStateOf(currentSettings.hideWatchedRecommendations) }
    var lowResourceMode by remember { mutableStateOf(currentSettings.lowResourceMode) }
    var resumeAfterInterruptions by remember { mutableStateOf(currentSettings.resumeAfterInterruptions) }
    var subtitleTextScale by remember { mutableFloatStateOf(currentSettings.subtitleTextScale.coerceIn(.8f, 1.8f)) }
    var subtitleBottomInsetDp by remember { mutableIntStateOf(currentSettings.subtitleBottomInsetDp.coerceIn(0, 120)) }
    var remoteNextKeyCode by remember { mutableIntStateOf(currentSettings.remoteNextKeyCode) }
    var remotePreviousKeyCode by remember { mutableIntStateOf(currentSettings.remotePreviousKeyCode) }
    var showRemoteTraining by remember { mutableStateOf(false) }
    val repository = remember(context) { TubeDeckRepository.get(context) }
    val privateSession by repository.privateSession.collectAsState()

    var toolbarPlacement by remember { mutableStateOf(currentSettings.toolbarPlacement) }
    LaunchedEffect(currentSettings.toolbarPlacement) {
        if (toolbarPlacement != currentSettings.toolbarPlacement) {
            toolbarPlacement = currentSettings.toolbarPlacement
        }
    }
    var interfaceMode by remember { mutableStateOf(currentSettings.interfaceMode) }
    var novaIntensity by remember { mutableStateOf(currentSettings.novaIntensity) }
    var novaAccentArgb by remember { mutableLongStateOf(currentSettings.novaAccentArgb) }
    var novaBackgroundArgb by remember { mutableLongStateOf(currentSettings.novaBackgroundArgb) }
    var axisIntensity by remember { mutableStateOf(currentSettings.axisIntensity) }
    var axisAccentArgb by remember { mutableLongStateOf(currentSettings.axisAccentArgb) }
    var axisBackgroundArgb by remember { mutableLongStateOf(currentSettings.axisBackgroundArgb) }
    var auraIntensity by remember { mutableStateOf(currentSettings.auraIntensity) }
    var auraAccentArgb by remember { mutableLongStateOf(currentSettings.auraAccentArgb) }
    var auraBackgroundArgb by remember { mutableLongStateOf(currentSettings.auraBackgroundArgb) }
    var appearancePreset by remember { mutableStateOf(currentSettings.appearancePreset) }
    var fontScale by remember { mutableFloatStateOf(currentSettings.fontScale.coerceIn(0.95f, 1.45f)) }
    var themeAccentArgb by remember { mutableLongStateOf(currentSettings.themeAccentArgb) }
    var themeBackgroundArgb by remember { mutableLongStateOf(currentSettings.themeBackgroundArgb) }
    var themeTextArgb by remember { mutableLongStateOf(currentSettings.themeTextArgb) }
    var themeAppearanceMode by remember { mutableStateOf(currentSettings.themeAppearanceMode) }
    var themeDensity by remember { mutableStateOf(currentSettings.themeDensity) }
    var themeRadiusDp by remember { mutableIntStateOf(currentSettings.themeRadiusDp) }
    var themePerformance by remember { mutableStateOf(currentSettings.themePerformance) }
    var themeMotionEnabled by remember { mutableStateOf(currentSettings.themeMotionEnabled) }
    var themeAmbientEnabled by remember { mutableStateOf(currentSettings.themeAmbientEnabled) }
    var themeThumbnailRatio by remember { mutableStateOf(currentSettings.themeThumbnailRatio) }
    var themeSidebar by remember { mutableStateOf(currentSettings.themeSidebar) }
    var themeHaptics by remember { mutableStateOf(currentSettings.themeHaptics) }
    var showClearWatchHistoryConfirm by remember { mutableStateOf(false) }

    // Persist each toggle, selection, theme and slider immediately. Preserve
    // fields changed by other app controls via the latest repository snapshot.
    val latestSettings by rememberUpdatedState(currentSettings)
    val latestSave by rememberUpdatedState(onSaveSettings)
    fun draftSettings(): TubeDeckSettings = latestSettings.copy(

                            downloadDir = downloadDir,
                            downloadTreeUri = downloadTreeUri,
                            autoSaveCompletedVideos = autoSaveCompletedVideos,
                            excludeNewsFromAutoSave = excludeNewsFromAutoSave,
                            playbackBackMode = playbackBackMode,
                            instantMode = instantMode,
                            customMode = customMode,
                            playlistMode = playlistMode,
                            playerMode = playerMode,
                            xyAutoCompatibilityMode = xyAutoCompatibilityMode,
                            forceTvNavigation = forceTvNavigation,
                            preferredPlaybackQualityHeight = preferredPlaybackQualityHeight,
                            playbackQualityOverride=playbackOverride, instantQualityOverride=instantOverride,
                            customQualityOverride=customOverride, playlistQualityOverride=playlistOverride,autoSaveQualityOverride=autoSaveOverride,
                            preferredPlaybackSpeed = preferredPlaybackSpeed,
                            seekIntervalSeconds = seekIntervalSeconds,
                            autoRotatePlayback = autoRotatePlayback,
                            homeSuggestionsEnabled = homeSuggestionsEnabled,
                            homeHistoryEnabled = homeHistoryEnabled,
                            homeTrendingEnabled = homeTrendingEnabled,
                            homeOfflineEnabled = homeOfflineEnabled,
                            adBlockEnabled = adBlockEnabled,
                            blockVideoAds = blockVideoAds,
                            blockBannerAds = blockBannerAds,
                            blockTrackers = blockTrackers,
                            blockShortsEnabled = blockShortsEnabled,
                            sponsorBlockEnabled = sponsorBlockEnabled,
                            pipEnabled = pipEnabled,
                            autoLoadEpisodes = autoLoadEpisodes,
                            autoLoadUpNext = autoLoadUpNext,
                            sideBySideEpisodeFeeds = sideBySideEpisodeFeeds,
                            desktopYoutubeUiEnabled = desktopYoutubeUiEnabled,
                            playerControllerScale = playerControllerScale.coerceIn(0.85f, 1.65f),
                            equalizerTextScale = equalizerTextScale.coerceIn(1.0f, 1.8f),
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
                            toolbarPlacement = toolbarPlacement,
                            interfaceMode = interfaceMode,
                            novaIntensity = novaIntensity,
                            novaAccentArgb = novaAccentArgb,
                            novaBackgroundArgb = novaBackgroundArgb,
                            axisIntensity = axisIntensity, axisAccentArgb = axisAccentArgb, axisBackgroundArgb = axisBackgroundArgb,
                            auraIntensity = auraIntensity, auraAccentArgb = auraAccentArgb, auraBackgroundArgb = auraBackgroundArgb,
                            appearancePreset = appearancePreset,
                            fontScale = fontScale.coerceIn(0.95f, 1.45f),
                            themeAccentArgb = themeAccentArgb,
                            themeBackgroundArgb = themeBackgroundArgb,
                            themeTextArgb = themeTextArgb,
                            themeAppearanceMode = themeAppearanceMode,
                            themeDensity = themeDensity,
                            themeRadiusDp = themeRadiusDp,
                            themePerformance = themePerformance,
                            themeMotionEnabled = themeMotionEnabled,
                            themeAmbientEnabled = themeAmbientEnabled,
                            themeThumbnailRatio = themeThumbnailRatio,
                            themeSidebar = themeSidebar,
                            themeHaptics = themeHaptics
    )
    LaunchedEffect(Unit) {
        snapshotFlow { draftSettings() }
            .distinctUntilChanged()
            .collect { candidate ->
                if (candidate != latestSettings) latestSave(candidate)
            }
    }
    // A quick Back/Close immediately after tapping a toggle must not discard
    // the last frame's change before snapshotFlow resumes on the main thread.
    DisposableEffect(Unit) {
        onDispose {
            val finalDraft = draftSettings()
            if (finalDraft != latestSettings) latestSave(finalDraft)
        }
    }

    val qualities = GlobalVideoQuality.options
    LaunchedEffect(currentSettings.preferredPlaybackQualityHeight) { preferredPlaybackQualityHeight = currentSettings.preferredPlaybackQualityHeight }
    fun resetQualityOverrides() { playbackOverride=GlobalVideoQuality.INHERIT;instantOverride=GlobalVideoQuality.INHERIT;customOverride=GlobalVideoQuality.INHERIT;playlistOverride=GlobalVideoQuality.INHERIT;autoSaveOverride=GlobalVideoQuality.INHERIT }

    if (showClearWatchHistoryConfirm) {
        AlertDialog(
            onDismissRequest = { showClearWatchHistoryConfirm = false },
            icon = {
                Icon(
                    Icons.Default.DeleteSweep,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Clear watch history?") },
            text = {
                Text(
                    "This clears MyTube's local watch history and resets the Relevant feed. " +
                        "Downloads, saved files, searches and your Google/YouTube account stay intact."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearWatchHistoryConfirm = false
                        onClearWatchHistory()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Clear & refresh")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearWatchHistoryConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showRemoteTraining) {
        RemoteInputTrainingDialog(
            nextCode = remoteNextKeyCode,
            previousCode = remotePreviousKeyCode,
            onNextCode = { remoteNextKeyCode = it },
            onPreviousCode = { remotePreviousKeyCode = it },
            onDismiss = { showRemoteTraining = false }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .deckBackdrop()
            .statusBarsPadding()
    ) {
        val detail=InterfaceDetails.of(LocalDeckThemeProfile.current.name)
        InterfaceSectionHeader(detail.settingsTitle,Icons.Default.Settings,onClose)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(detail.spacing.dp),
            verticalArrangement = Arrangement.spacedBy(detail.spacing.dp)
        ) {
            if(interfaceMode == "NOVA") {
                Text("N / CONTROL CENTER",fontFamily=androidx.compose.ui.text.font.FontFamily.Monospace,fontSize=12.sp,letterSpacing=2.sp,color=TubeDeckAccentCyan)
                Text("Configure your workspace",fontSize=25.sp,fontWeight=FontWeight.Bold,color=TubeDeckTextPrimary)
            }
            SettingsCard(title = "Interface mode") {
                Text("Choose a complete experience, not a color theme.", color = TubeDeckTextSecondary)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = interfaceMode == "Standard", onClick = { interfaceMode = "Standard" }, label = { Text("Standard themes (14)") })
                    FilterChip(selected = interfaceMode == "NOVA", onClick = { interfaceMode = "NOVA"; desktopYoutubeUiEnabled = false }, label = { Text("NOVA") })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = interfaceMode == "AXIS", onClick = { interfaceMode = "AXIS"; desktopYoutubeUiEnabled = false }, label = { Text("AXIS") })
                    FilterChip(selected = interfaceMode == "AURA", onClick = { interfaceMode = "AURA"; desktopYoutubeUiEnabled = false }, label = { Text("AURA") })
                }
                if (interfaceMode == "AXIS" || interfaceMode == "AURA") {
                    val axis = interfaceMode == "AXIS"
                    val level = if(axis)axisIntensity else auraIntensity
                    Text(if(axis)"Precision cockpit · fast command rail and split source index" else "Immersive discovery · editorial artwork and floating dock",color=TubeDeckTextSecondary)
                    Text("$interfaceMode intensity",fontWeight=FontWeight.SemiBold)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                        listOf("Lite","Balanced","Premium").forEach { option ->
                            FilterChip(selected=level==option,onClick={if(axis)axisIntensity=option else auraIntensity=option},label={Text(option)})
                        }
                    }
                    if(axis) NovaPaletteEditor(axisAccentArgb,axisBackgroundArgb,{axisAccentArgb=it},{axisBackgroundArgb=it})
                    else NovaPaletteEditor(auraAccentArgb,auraBackgroundArgb,{auraAccentArgb=it},{auraBackgroundArgb=it})
                    Text("Appearance settings are saved separately for each interface. Low-end hardware always uses lighter effects.",color=TubeDeckTextSecondary,fontSize=12.sp)
                }
                if (interfaceMode == "NOVA") {
                    NovaSettingsPreview(novaAccentArgb,novaBackgroundArgb,novaIntensity)
                    Text("NOVA intensity", fontWeight = FontWeight.SemiBold)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Lite","Balanced","Premium").forEach { level ->
                            FilterChip(selected = novaIntensity == level, onClick = { novaIntensity = level }, label = { Text(level) })
                        }
                    }
                    Text("Lite: compact flat command strip and smaller spotlight. Balanced: structured workspace. Premium: larger editorial modules, richer panel depth and expanded dock. On low-resource/car devices, effects are reduced without changing your selected layout.", color = TubeDeckTextSecondary, fontSize = 12.sp)
                    NovaPaletteEditor(novaAccentArgb,novaBackgroundArgb,{novaAccentArgb=it},{novaBackgroundArgb=it})
                    Text("Standard theme preferences are retained. The same media, downloads, history and quality settings are used in both modes.", color = TubeDeckTextSecondary, fontSize = 12.sp)
                }
            }
            SettingsCard(title = "Home layout") {
                ToggleRow("Relevant", homeSuggestionsEnabled) { homeSuggestionsEnabled = it }
                ToggleRow("History", homeHistoryEnabled) { homeHistoryEnabled = it }
                ToggleRow("Trending", homeTrendingEnabled) { homeTrendingEnabled = it }
                ToggleRow("Offline / downloaded videos", homeOfflineEnabled) { homeOfflineEnabled = it }
                Text("Show locally saved videos on the MyTube home screen in portrait and landscape.",
                    color = TubeDeckTextSecondary, fontSize = 11.sp)
                HorizontalDivider()
                Text(
                    "Reset the local viewing profile used by MyTube to shape Relevant videos.",
                    color = TubeDeckTextSecondary,
                    fontSize = 11.sp
                )
                Spacer(Modifier.height(4.dp))
                OutlinedButton(
                    onClick = { showClearWatchHistoryConfirm = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(7.dp))
                    Text("Clear watch history & reset Relevant")
                }
            }

            if (interfaceMode == "Standard") SettingsCard(title = "Theme Studio · Appearance") {
                Text("All 14 standard themes are shown below. Choose any theme directly; changes apply immediately.", color = TubeDeckTextSecondary, fontSize = 13.sp)
                Text(
                    DeckThemeCatalog.get(appearancePreset).displayName,
                    color = TubeDeckTextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                val studioProfile = DeckVisualPolicy.profile(DeckThemeCatalog.get(appearancePreset), themeDensity, themeRadiusDp)
                Surface(shape = RoundedCornerShape(16.dp), color = TubeDeckSurfaceVariant) {
                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                        Text("LIVE PREVIEW", color = TubeDeckActionText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(studioProfile.displayName, color = TubeDeckTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                        val preview = studioProfile.copy(accentArgb = themeAccentArgb, backgroundArgb = TubeDeckBackground.toArgb().toLong() and 0xFFFFFFFFL, textArgb = TubeDeckTextPrimary.toArgb().toLong() and 0xFFFFFFFFL)
                        StudioSampleCard(preview, themeThumbnailRatio)
                        Spacer(Modifier.height(8.dp))
                        if (studioProfile.surfaceStyle == DeckSurfaceStyle.AURORA) {
                            AuroraAtmosphere(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).padding(6.dp)) { ThemeLayoutPreview(preview, expanded = true) }
                        } else ThemeLayoutPreview(preview, expanded = true)
                    }
                }
                Text("All ${DeckThemeCatalog.presets.size} themes", color = TubeDeckTextPrimary, fontWeight = FontWeight.SemiBold)
                DeckThemeCatalog.presets.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { preset ->
                            val selected = DeckThemeCatalog.get(appearancePreset).name == preset.name
                            val rawText = Color(preset.textArgb.toInt())
                            val presetBg = Color(preset.backgroundArgb.toInt())
                            val previewText = if (contrastRatio(rawText, presetBg) >= 7f)
                                rawText else bestReadableText(presetBg)
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(178.dp)
                                    .clip(RoundedCornerShape(preset.cornerRadiusDp.dp))
                                    .tvInputHighlight(RoundedCornerShape(10.dp))
                                    .clickable {
                                        appearancePreset = preset.name
                                        desktopYoutubeUiEnabled = false
                                        if (preset.name == "YouTube Desktop") {
                                            playerMode = PlayerMode.NATIVE
                                            autoLoadUpNext = true
                                        }
                                        fontScale = preset.fontScale.coerceIn(0.95f, 1.45f)
                                        themeAppearanceMode = "Preset"
                                        themeRadiusDp = -1
                                        themeDensity = "Theme"
                                        themeAccentArgb = preset.accentArgb
                                        themeBackgroundArgb = preset.backgroundArgb
                                        themeTextArgb = preset.textArgb
                                    }
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) Color(preset.accentArgb.toInt()) else TubeDeckBorder,
                                        shape = RoundedCornerShape(preset.cornerRadiusDp.dp)
                                    ),
                                color = Color(preset.backgroundArgb.toInt())
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        preset.displayName,
                                        color = previewText,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = preset.fontFamily
                                    )
                                    ThemeLayoutPreview(preset)
                                    Text(
                                        preset.subtitle,
                                        color = previewText,
                                        fontFamily = preset.fontFamily,
                                        fontSize = 11.sp,
                                        lineHeight = 14.sp,
                                        maxLines = 3,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            Modifier.size(width = 28.dp, height = 5.dp)
                                                .clip(RoundedCornerShape(preset.cornerRadiusDp.dp))
                                                .background(Color(preset.accentArgb.toInt()))
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            preset.navigationPlacement.name.lowercase().replaceFirstChar { it.uppercase() },
                                            color = previewText,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }

                Text("Day / night", color = TubeDeckTextPrimary, fontWeight = FontWeight.SemiBold)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Preset", "System", "Light", "Dark").forEach { mode ->
                        FilterChip(selected = themeAppearanceMode == mode, onClick = { themeAppearanceMode = mode }, label = { Text(mode) })
                    }
                }
                Text("Accent colour", color = TubeDeckTextPrimary, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(studioProfile.accentArgb, 0xFFFF0033L, 0xFF8B83F6L, 0xFF00A5E5L, 0xFF00B58CL, 0xFFE49B28L, 0xFFCF589BL).distinct().forEach { argb ->
                        val shape = RoundedCornerShape(50)
                        Box(Modifier.size(46.dp).clip(shape).background(Color(argb.toInt()))
                            .border(if (themeAccentArgb == argb) 3.dp else 1.dp, TubeDeckTextPrimary, shape)
                            .tvInputHighlight(shape).clickable { themeAccentArgb = argb }, contentAlignment = Alignment.Center) {
                            if (themeAccentArgb == argb) Icon(Icons.Default.Check, "Selected accent", tint = bestReadableText(Color(argb.toInt())))
                        }
                    }
                }
                Text("Layout density", color = TubeDeckTextPrimary, fontWeight = FontWeight.SemiBold)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Theme", "Compact", "Spacious").forEach { density ->
                        FilterChip(selected = themeDensity == density, onClick = { themeDensity = density }, label = { Text(density) })
                    }
                }
                Text("Card corners · " + if (themeRadiusDp < 0) "Theme default" else "$themeRadiusDp dp", color = TubeDeckTextPrimary, fontWeight = FontWeight.SemiBold)
                Slider(value = (if (themeRadiusDp < 0) studioProfile.cornerRadiusDp else themeRadiusDp).toFloat(),
                    onValueChange = { themeRadiusDp = it.toInt() }, valueRange = 0f..24f, steps = 11)
                TextButton(onClick = { themeRadiusDp = -1 }) { Text("Use theme corners") }
                Text("Thumbnail proportions", color = TubeDeckTextPrimary, fontWeight = FontWeight.SemiBold)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Theme", "16:9", "4:3", "Square", "Wide").forEach { ratio ->
                        FilterChip(selected = themeThumbnailRatio == ratio, onClick = { themeThumbnailRatio = ratio }, label = { Text(ratio) })
                    }
                }
                Text("Watch sidebar", color = TubeDeckTextPrimary, fontWeight = FontWeight.SemiBold)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Remember", "Left", "Right").forEach { side ->
                        FilterChip(selected = themeSidebar == side, onClick = { themeSidebar = side }, label = { Text(side) })
                    }
                }
                Text("Navigation position", color = TubeDeckTextPrimary, fontWeight = FontWeight.SemiBold)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Auto", "Top", "Bottom", "Left", "Right").forEach { position ->
                        FilterChip(selected = toolbarPlacement == position, onClick = { toolbarPlacement = position }, label = { Text(position) })
                    }
                }
                ToggleRow("Tactile feedback", themeHaptics) { themeHaptics = it }
                Text("Visual performance", color = TubeDeckTextPrimary, fontWeight = FontWeight.SemiBold)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Auto", "Performance", "Balanced", "Premium").forEach { mode ->
                        FilterChip(selected = themePerformance == mode, onClick = { themePerformance = mode }, label = { Text(mode) })
                    }
                }
                Text("Low-RAM and car hardware automatically use lighter effects without changing the selected theme or manual video quality.", color = TubeDeckTextSecondary, fontSize = 12.sp)
                ToggleRow("Interface motion", themeMotionEnabled) { themeMotionEnabled = it }
                ToggleRow("Ambient tonal backgrounds", themeAmbientEnabled) { themeAmbientEnabled = it }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Each preset changes screen composition (TV shelves, desktop grids, feed columns or cinema rows), search behavior, navigation density, cards, typography and player controls. The miniature preview shows the actual layout family. Choose any preset: it is applied and saved immediately.",
                    color = TubeDeckTextSecondary,
                    fontSize = 11.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Text size · ${(fontScale * 100).toInt()}%",
                    color = TubeDeckTextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Slider(
                    value = fontScale,
                    onValueChange = {
                        fontScale = it.coerceIn(0.95f, 1.45f)
                        // Keep the selected layout/font preset when the user fine-tunes text size.
                    },
                    valueRange = 0.95f..1.45f,
                    steps = 10
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Smaller", color = TubeDeckTextSecondary, fontSize = 10.sp)
                    Text("Normal", color = TubeDeckTextSecondary, fontSize = 10.sp)
                    Text("Larger", color = TubeDeckTextSecondary, fontSize = 10.sp)
                }

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            appearancePreset = "Glass Midnight"
                            desktopYoutubeUiEnabled = false
                            fontScale = 1.10f
                            themeAccentArgb = DeckThemeCatalog.get("Glass Midnight").accentArgb
                            themeBackgroundArgb = DeckThemeCatalog.get("Glass Midnight").backgroundArgb
                            themeAppearanceMode = "Preset"
                            themeDensity = "Theme"
                            themeRadiusDp = -1
                            themePerformance = "Auto"
                            themeMotionEnabled = true
                            themeAmbientEnabled = true
                            themeThumbnailRatio = "Theme"
                            themeSidebar = "Remember"
                            themeHaptics = true
                            themeTextArgb = 0xFFFFFFFFL
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reset appearance")
                    }
                    Text(
                        "Live preview · auto-saved",
                        fontSize = 11.sp, color = TubeDeckTextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            SettingsCard(title = "App interface") {
                Text("Move toolbar anywhere", fontSize = 16.sp,
                    fontWeight = FontWeight.Bold, color = TubeDeckTextPrimary)
                Text("Choose any edge, independently of the active theme. Auto follows the theme. " +
                    "The toolbar also has a move button for changing position instantly.",
                    color = TubeDeckTextSecondary, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Auto", "Top", "Bottom", "Left", "Right").forEach { position ->
                        FilterChip(
                            selected = toolbarPlacement == position,
                            onClick = { toolbarPlacement = position },
                            label = { Text(position, fontSize = 13.sp) }
                        )
                    }
                }
                HorizontalDivider()
                ToggleRow("Private session · don't save new watches or searches", privateSession) {
                    repository.setPrivateSession(it)
                }
                Text(
                    "Private session lasts until the application process closes. Existing history isn't deleted, and downloads and account activity are not anonymized.",
                    color = TubeDeckTextSecondary, fontSize = 11.sp
                )
                HorizontalDivider()
                ToggleRow("Force Android TV remote / air-mouse mode", forceTvNavigation) {
                    forceTvNavigation = it
                }
                Text(
                    "Enable on generic TV boxes if MyTube does not recognize the remote, air mouse, or physical keyboard. Supports native TV search and focus navigation without changing phone/car defaults.",
                    color = TubeDeckTextSecondary,
                    fontSize = 11.sp
                )
                TextButton(onClick = { showRemoteTraining = true }) {
                    Icon(Icons.Default.Keyboard, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Learn TV remote buttons and keyboard keys")
                }
                Text(
                    "The mapping applies immediately. System Home, Back, volume and D-pad direction keys are protected from remapping.",
                    color = TubeDeckTextSecondary, fontSize = 11.sp
                )
                ToggleRow("Optional: use actual YouTube desktop website", desktopYoutubeUiEnabled) { desktopYoutubeUiEnabled = it }
                Text(
                    "Off uses MyTube's independent native interface. On opens the website instead; its availability, layout and sign-in depend on YouTube.",
                    color = TubeDeckTextSecondary,
                    fontSize = 11.sp
                )
            }

            // Player Mode
            SettingsCard(title = "Default Media Player") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PlayerMode.values().forEach { mode ->
                        val isSelected = playerMode == mode
                        Surface(
                            modifier = Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(10.dp))
                                .tvInputHighlight(RoundedCornerShape(10.dp))
                                .clickable { playerMode = mode }
                                .border(1.2.dp, if (isSelected) TubeDeckAccentCyan else TubeDeckBorder, RoundedCornerShape(10.dp)),
                            color = if (isSelected) TubeDeckAccentCyan.copy(alpha = 0.15f) else Color.Transparent
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(mode.label, fontSize = 12.sp, color = if (isSelected) TubeDeckAccentCyan else Color.Gray, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                }
            }

            SettingsCard(title = "XY AUTO car player") {
                ToggleRow("XY AUTO compatibility", xyAutoCompatibilityMode) { xyAutoCompatibilityMode = it }
                Text(
                    "Use if native playback returns to search on your car unit. Prefers software decoding and lower video quality. The setting applies immediately.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("MyTube playback report", PlaybackDiagnostics.report(context)))
                    Toast.makeText(context, "Playback report copied", Toast.LENGTH_SHORT).show()
                }) { Text("Copy playback report") }
            }

            SettingsCard(title = "Google / YouTube") {
                val statusLabel = when (youtubeAuthStatus.state) {
                    YoutubeAuthorizationState.SIGNED_OUT -> "Signed out"
                    YoutubeAuthorizationState.CONNECTING -> "Connecting…"
                    YoutubeAuthorizationState.CONNECTED -> when {
                        youtubeAuthStatus.youtubeAuthorized ->
                            googleAccount?.displayName?.ifBlank { "Google + YouTube connected" }
                                ?: "Google + YouTube connected"
                        else ->
                            googleAccount?.displayName?.ifBlank { "Google signed in" }
                                ?: "Google signed in"
                    }
                    YoutubeAuthorizationState.CONFIGURATION_REQUIRED -> "Setup required"
                    YoutubeAuthorizationState.ERROR -> "Error"
                }
                Text(
                    statusLabel,
                    color = if (youtubeAuthStatus.state == YoutubeAuthorizationState.CONNECTED) {
                        TubeDeckAccentMint
                    } else if (
                        youtubeAuthStatus.state == YoutubeAuthorizationState.CONFIGURATION_REQUIRED ||
                        youtubeAuthStatus.state == YoutubeAuthorizationState.ERROR
                    ) {
                        MaterialTheme.colorScheme.error
                    } else {
                        TubeDeckTextPrimary
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp
                )
                youtubeAuthStatus.message.takeIf { it.isNotBlank() }?.let { message ->
                    Spacer(Modifier.height(3.dp))
                    Text(
                        message,
                        color = if (youtubeAuthStatus.state == YoutubeAuthorizationState.CONNECTED) {
                            TubeDeckTextPrimary.copy(alpha = .72f)
                        } else {
                            MaterialTheme.colorScheme.error
                        },
                        fontSize = 10.5.sp
                    )
                }
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = onGoogleAccountClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TubeDeckAccentCyan,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AccountCircle, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(when {
                        youtubeAuthStatus.state == YoutubeAuthorizationState.CONNECTING -> "Cancel sign-in"
                        youtubeAuthStatus.state == YoutubeAuthorizationState.ERROR ||
                            youtubeAuthStatus.state == YoutubeAuthorizationState.CONFIGURATION_REQUIRED -> "Retry sign-in"
                        googleAccount == null -> "Sign in with Google"
                        !youtubeAuthStatus.youtubeAuthorized -> "Connect YouTube"
                        else -> "Google account"
                    })
                }
                if (googleAccountSession.isDeviceCodeConfigured() && !youtubeAuthStatus.youtubeAuthorized) {
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { googleAccountSession.startDeviceCodeAuthorization() },
                        enabled = youtubeAuthStatus.state != YoutubeAuthorizationState.CONNECTING,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Sign in with code")
                    }
                }
            }

            SettingsCard(title = "Download Engine") {
                val installedVersion = ytDlpState.version ?: "—"
                val latestVersion = ytDlpState.latestVersion ?: "Checking…"
                Text(
                    "Installed: $installedVersion   Latest: $latestVersion",
                    color = TubeDeckTextSecondary,
                    fontSize = 11.sp
                )
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = {
                        updateScope.launch {
                            YtDlpUpdateManager.updateNow(context)
                        }
                    },
                    enabled = !ytDlpState.updating,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TubeDeckAccentCyan,
                        contentColor = Color.Black
                    )
                ) {
                    if (ytDlpState.updating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color.Black
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Updating…")
                    } else {
                        Icon(Icons.Default.SystemUpdate, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Update")
                    }
                }
                if (ytDlpState.lastCheckedAt > 0L) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Checked: ${ytDlpState.lastCheckedLabel}",
                        color = TubeDeckTextSecondary,
                        fontSize = 10.sp
                    )
                }
            }

            SettingsCard(title = "Download folder") {
                Text(
                    "Selected: ${chosenFolderName ?: if (downloadTreeUri != null) "Selected folder" else "App offline storage (default)"}",
                    color = Color.White,
                    fontSize = 12.sp
                )
                OutlinedButton(onClick = { folderPicker.launch(null) }) {
                    Text(if (downloadTreeUri == null) "Choose folder" else "Change folder")
                }
                folderError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
            }

            SettingsCard(title = "Automatic offline saving") {
                ToggleRow("Save videos played uninterrupted from start to finish", autoSaveCompletedVideos) {
                    autoSaveCompletedVideos = it
                }
                HorizontalDivider()
                ToggleRow("Exclude news and news headlines from automatic saves", excludeNewsFromAutoSave) {
                    excludeNewsFromAutoSave = it
                }
                Text(
                    "Automatic saving follows its individual quality setting or the app-wide default. Existing downloads and audio-only files are unaffected.",
                    color = TubeDeckTextSecondary,
                    fontSize = 11.sp
                )
            }

            SettingsCard(title = "Video Quality · App-wide") {
                CompactQualityDropdown(selected = GlobalVideoQuality.label(preferredPlaybackQualityHeight),
                    onSelect = { preferredPlaybackQualityHeight = GlobalVideoQuality.height(it); resetQualityOverrides() }, options = qualities,
                    label = "All video quality", display = GlobalVideoQuality::display)
                Text("Selecting an app-wide quality resets all individual overrides. Auto adapts playback to bandwidth and downloads to 1080p on unmetered networks or 360p on metered networks. Fixed quality is a requested maximum; availability and hardware safety still apply.", color = TubeDeckTextSecondary, fontSize = 12.sp)
                TextButton(onClick={resetQualityOverrides()}) { Text("Apply app-wide quality to all") }
                Text("Audio-only and existing offline files are unchanged. Web video providers may ignore quality requests.", color = TubeDeckTextSecondary, fontSize = 12.sp)
            }
            SettingsCard(title = "Individual video quality") {
                Text("Choose a separate preference for each activity, or follow the app-wide setting.",color=TubeDeckTextSecondary,fontSize=12.sp)
                val overrides=GlobalVideoQuality.overrideOptions()
                CompactQualityDropdown(selected=playbackOverride,options=overrides,onSelect={playbackOverride=it},label="Video playback",display=GlobalVideoQuality::display)
                CompactQualityDropdown(selected=instantOverride,options=overrides,onSelect={instantOverride=it},label="Instant download",display=GlobalVideoQuality::display)
                CompactQualityDropdown(selected=customOverride,options=overrides,onSelect={customOverride=it},label="Custom download",display=GlobalVideoQuality::display)
                CompactQualityDropdown(selected=playlistOverride,options=overrides,onSelect={playlistOverride=it},label="Playlist / Mix",display=GlobalVideoQuality::display)
                CompactQualityDropdown(selected=autoSaveOverride,options=overrides,onSelect={autoSaveOverride=it},label="Automatic offline saving",display=GlobalVideoQuality::display)
            }
            SettingsCard(title = "Download modes") {
                Text("Instant download", fontWeight = FontWeight.SemiBold)
                ModeSelector(selectedMode = instantMode, onSelect = { instantMode = it })
                Text("Custom download", fontWeight = FontWeight.SemiBold)
                ModeSelector(selectedMode = customMode, onSelect = { customMode = it })
                Text("Playlist / Mix", fontWeight = FontWeight.SemiBold)
                ModeSelector(selectedMode = playlistMode, onSelect = { playlistMode = it })
            }

            SettingsCard(title = "Playback") {
                ToggleRow("Background PiP Mode", pipEnabled) { pipEnabled = it }
                Text("Back button behavior", color = TubeDeckTextPrimary, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Standard", "Close", "Ask").forEach { mode ->
                        FilterChip(selected = playbackBackMode == mode, onClick = { playbackBackMode = mode }, label = { Text(mode, fontSize = 11.sp) })
                    }
                }
                Text("Standard minimizes ordinary videos in the app; dedicated playlist/TV/car and web players use their own compatible navigation. Close stops video; Ask opens playback choices.", color = TubeDeckTextSecondary, fontSize = 11.sp)
                HorizontalDivider()
                ToggleRow("Auto-rotate video playback", autoRotatePlayback) { autoRotatePlayback = it }
                HorizontalDivider()
                ToggleRow("Auto-load Episodes", autoLoadEpisodes) { autoLoadEpisodes = it }
                ToggleRow("Auto-load Up Next", autoLoadUpNext) { autoLoadUpNext = it }
                ToggleRow("Portrait feeds · Side by side", sideBySideEpisodeFeeds) { sideBySideEpisodeFeeds = it }
                HorizontalDivider()

                ToggleRow("Swipe shelf · Relevant row", showRelevantShelf) { showRelevantShelf = it }
                ToggleRow("Swipe shelf · Episodes row", showEpisodesShelf) { showEpisodesShelf = it }
                ToggleRow("Hide played videos from recommendation cards", hideWatchedRecommendations) {
                    hideWatchedRecommendations = it
                }
                Text("Floating recommendations", color = TubeDeckTextPrimary, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("Off", "Manual", "Last 15 seconds").forEach { mode ->
                        FilterChip(
                            selected = floatingCardsMode == mode,
                            onClick = { floatingCardsMode = mode },
                            label = { Text(mode, fontSize = 10.sp) }
                        )
                    }
                }
                Text(
                    "Manual keeps the screen uncluttered. The 15-second mode opens suggestions only near the end; dismissing them keeps them hidden for that video.",
                    color = TubeDeckTextSecondary, fontSize = 11.sp
                )
                ToggleRow(
                    "Animated thumbnail previews when a related card stays focused",
                    animatedCardPreviews
                ) { animatedCardPreviews = it }
                Text(
                    "Optional: tries YouTube's short animated WebP thumbnail after 1.1 seconds of focus. Uses no second video player; falls back to the static image. Disabled in Low Resource Mode or on older Android.",
                    color = TubeDeckTextSecondary, fontSize = 11.sp
                )
                ToggleRow("Ask to resume saved position after a restart or interruption", resumeAfterInterruptions) {
                    resumeAfterInterruptions = it
                }
                ToggleRow("Low Resource Mode · limit buffers and card prefetch", lowResourceMode) {
                    lowResourceMode = it
                }
                Text(
                    "Useful on low-RAM Android TV boxes and car units; manually selected quality remains available.",
                    color = TubeDeckTextSecondary, fontSize = 11.sp
                )
                HorizontalDivider()
                Text("Subtitle size · ${(subtitleTextScale * 100).toInt()}%", color = TubeDeckTextPrimary)
                Slider(
                    value = subtitleTextScale, onValueChange = { subtitleTextScale = it },
                    valueRange = .8f..1.8f, steps = 9
                )
                Text("Subtitle bottom clearance · ${subtitleBottomInsetDp} dp", color = TubeDeckTextPrimary)
                Slider(
                    value = subtitleBottomInsetDp.toFloat(),
                    onValueChange = { subtitleBottomInsetDp = it.toInt() },
                    valueRange = 0f..120f, steps = 11
                )
                HorizontalDivider()

                Text(
                    "Controller size · ${(playerControllerScale * 100).toInt()}%",
                    color = TubeDeckTextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Slider(
                    value = playerControllerScale,
                    onValueChange = { playerControllerScale = it.coerceIn(0.85f, 1.65f) },
                    valueRange = 0.85f..1.65f,
                    steps = 12
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Compact", color = TubeDeckTextSecondary, fontSize = 10.sp)
                    Text("Default", color = TubeDeckTextSecondary, fontSize = 10.sp)
                    Text("Large", color = TubeDeckTextSecondary, fontSize = 10.sp)
                }
                HorizontalDivider()

                // Embedded EQ sliders removed: car DSP is controlled exclusively
                // by the manufacturer's XY AUTO Sound Settings application.
                Text("Car sound: use the XY AUTO EQ button in the video player.",
                    color = TubeDeckTextSecondary, fontSize = 12.sp)
                HorizontalDivider()

                Text("Remembered playback speed", color = TubeDeckTextPrimary, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(0.25f, 0.5f, 0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f, 2.5f, 3f, 3.5f, 4f, 4.5f, 5f).forEach { speed ->
                        FilterChip(
                            selected = kotlin.math.abs(preferredPlaybackSpeed - speed) < 0.01f,
                            onClick = { preferredPlaybackSpeed = speed },
                            label = { Text("${speed}x") }
                        )
                    }
                }

                Text("Seek interval", color = TubeDeckTextPrimary, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(5, 10, 15, 30, 60).forEach { seconds ->
                        FilterChip(
                            selected = seekIntervalSeconds == seconds,
                            onClick = { seekIntervalSeconds = seconds },
                            label = { Text("${seconds}s") }
                        )
                    }
                }
            }

            Text(
                "Changes apply immediately and are saved automatically.",
                color = TubeDeckTextSecondary, fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )
            // Visibility only: never change saved protection settings when collapsing.
            SettingsCard(title = "Protection & Blocking") {
                OutlinedButton(
                    onClick = { showProtectionControls = !showProtectionControls },
                    modifier = Modifier.fillMaxWidth().tvInputHighlight().testTag("protection_controls_expand")
                ) {
                    Text(if (showProtectionControls) "Hide advanced controls" else "Show advanced controls", modifier = Modifier.weight(1f))
                    Icon(if (showProtectionControls) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                }
                if (showProtectionControls) {
                    ToggleRow("Request filtering", adBlockEnabled) { adBlockEnabled = it }
                    ToggleRow("Try to skip video ads", blockVideoAds) { blockVideoAds = it }
                    ToggleRow("SponsorBlock (Skip segments)", sponsorBlockEnabled) { sponsorBlockEnabled = it }
                    ToggleRow("Block Banner/Side Ads", blockBannerAds) { blockBannerAds = it }
                    ToggleRow("Block known tracking requests", blockTrackers) { blockTrackers = it }
                    ToggleRow("Hide Shorts shelves", blockShortsEnabled) { blockShortsEnabled = it }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}


/** Original miniature layout previews; no third-party app artwork copied. */
@Composable
private fun StudioSampleCard(profile: DeckThemeProfile, ratio: String) {
    val bg = Color(profile.backgroundArgb.toInt())
    val accent = Color(profile.accentArgb.toInt())
    val text = bestReadableText(bg)
    val shape = RoundedCornerShape(profile.cornerRadiusDp.dp)
    Surface(shape = shape, color = bg) {
        Column(Modifier.fillMaxWidth().padding(profile.contentGapDp.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SmartDisplay, null, tint = accent, modifier = Modifier.size(22.dp))
                Text(" MyTube", color = text, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Icon(Icons.Default.Search, "Example search", tint = text, modifier = Modifier.size(20.dp))
            }
            Box(Modifier.fillMaxWidth().heightIn(max = 180.dp).aspectRatio(DeckVisualPolicy.thumbnailRatio(ratio)).clip(shape)
                .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(accent.copy(alpha=.85f), Color(0xFF243C58), Color(0xFF14232E)))),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Default.PlayArrow, null, tint = Color.White, modifier = Modifier.size(38.dp))
                Text("12:34", color = Color.White, fontSize = 11.sp, modifier = Modifier.align(Alignment.BottomEnd)
                    .padding(6.dp).background(Color.Black.copy(alpha=.8f),RoundedCornerShape(4.dp)).padding(4.dp))
            }
            Text("Discover a new perspective", color = text, fontFamily = profile.fontFamily,
                fontSize = DeckVisualPolicy.titleSize(profile).sp, fontWeight = FontWeight.SemiBold, softWrap = true)
            Text("Sample video · Preview only", color = text.copy(alpha=.75f), fontSize = 12.sp)
            Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.SpaceEvenly) {
                Icon(Icons.Default.Home,null,tint=accent)
                Icon(Icons.Default.FileDownload,null,tint=text)
                Icon(Icons.Default.Settings,null,tint=text)
            }
        }
    }
}

@Composable
private fun ThemeLayoutPreview(preset: DeckThemeProfile, expanded: Boolean = false) {
    val accent = Color(preset.accentArgb.toInt())
    val text = Color(preset.textArgb.toInt())
    val muted = text.copy(alpha = 0.20f)
    Row(
        modifier = Modifier.fillMaxWidth().height(if (expanded) 70.dp else 41.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(text.copy(alpha = 0.06f))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        if (preset.navigationPlacement == DeckNavigationPlacement.SIDE) {
            Column(Modifier.width(8.dp).fillMaxHeight()
                .background(accent.copy(alpha = 0.24f)),
                verticalArrangement = Arrangement.SpaceEvenly) {
                repeat(4) {
                    Box(Modifier.fillMaxWidth().padding(horizontal = 2.dp)
                        .height(3.dp).background(text.copy(alpha = 0.45f)))
                }
            }
        }
        Column(Modifier.weight(1f)) {
            Row(Modifier.fillMaxWidth().height(6.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Box(Modifier.width(25.dp).fillMaxHeight().background(accent))
                Box(Modifier.weight(1f).fillMaxHeight().background(muted))
            }
            Spacer(Modifier.height(3.dp))
            when (preset.homeLayout) {
                DeckHomeLayout.MOBILE_STREAM -> {
                    Column(Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        repeat(2) {
                            Row(Modifier.fillMaxWidth().height(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(Modifier.width(24.dp).fillMaxHeight()
                                    .background(if (it == 0) accent.copy(alpha = .65f) else muted))
                                Column(Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    repeat(2) {
                                        Box(Modifier.fillMaxWidth().weight(1f)
                                            .background(muted))
                                    }
                                }
                            }
                        }
                    }
                }
                DeckHomeLayout.TV_SHELVES -> {
                    repeat(2) {
                        Row(Modifier.fillMaxWidth().height(12.dp).padding(bottom = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            repeat(4) {
                                Box(Modifier.weight(1f).fillMaxHeight()
                                    .background(if (it == 0) accent.copy(alpha = .56f) else muted))
                            }
                        }
                    }
                }
                DeckHomeLayout.DESKTOP_GRID -> {
                    repeat(2) {
                        Row(Modifier.fillMaxWidth().height(12.dp).padding(bottom = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            repeat(5) {
                                Box(Modifier.weight(1f).fillMaxHeight()
                                    .background(if (it == 0) accent.copy(alpha = .56f) else muted))
                            }
                        }
                    }
                }
                DeckHomeLayout.CINEMA_ROWS -> {
                    Row(Modifier.fillMaxWidth().height(26.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.weight(1.5f).fillMaxHeight()
                            .background(accent.copy(alpha = .7f)))
                        Column(Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            repeat(2) {
                                Box(Modifier.fillMaxWidth().weight(1f).background(muted))
                            }
                        }
                    }
                }
                DeckHomeLayout.HERO_BANNER -> {
                    Box(Modifier.fillMaxWidth().height(16.dp).background(accent))
                    Spacer(Modifier.height(3.dp))
                    Row(Modifier.fillMaxWidth().height(7.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        repeat(5) { Box(Modifier.weight(1f).fillMaxHeight().background(muted)) }
                    }
                }
                DeckHomeLayout.MEDIA_LIBRARY -> {
                    Row(Modifier.fillMaxWidth().height(24.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        repeat(6) {
                            Column(Modifier.weight(1f)) {
                                Box(Modifier.fillMaxWidth().height(17.dp).background(if (it == 0) accent else muted))
                                Spacer(Modifier.height(3.dp))
                                Box(Modifier.fillMaxWidth().height(3.dp).background(muted))
                            }
                        }
                    }
                }
                DeckHomeLayout.CATEGORY_SIDEBAR -> {
                    Row(Modifier.fillMaxWidth().height(26.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Column(Modifier.width(25.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            repeat(4) { Box(Modifier.fillMaxWidth().height(4.dp).background(if (it == 1) accent else muted)) }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            repeat(3) { Box(Modifier.fillMaxWidth().height(6.dp).background(muted)) }
                        }
                    }
                }
                DeckHomeLayout.FOCUS_SPOTLIGHT -> {
                    Box(Modifier.fillMaxWidth().height(18.dp).background(accent.copy(alpha = .72f)))
                    Spacer(Modifier.height(3.dp))
                    Row(Modifier.fillMaxWidth().height(5.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        repeat(4) { Box(Modifier.weight(1f).fillMaxHeight().background(muted)) }
                    }
                }
                DeckHomeLayout.TEXT_FIRST -> {
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(4) { index ->
                            Row(Modifier.fillMaxWidth().height(5.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Box(Modifier.width(9.dp).fillMaxHeight().background(if (index == 0) accent else muted))
                                Box(Modifier.weight(1f).fillMaxHeight().background(muted))
                            }
                        }
                    }
                }
                DeckHomeLayout.DISCOVERY_LANES -> {
                    Row(Modifier.fillMaxWidth().height(24.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Box(Modifier.weight(1.5f).fillMaxHeight().background(accent))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            repeat(3) { Box(Modifier.fillMaxWidth().weight(1f).background(muted)) }
                        }
                    }
                }
                DeckHomeLayout.OLED_LIBRARY, DeckHomeLayout.AUTOMOTIVE_DASHBOARD -> {
                    repeat(3) { index ->
                        Row(Modifier.fillMaxWidth().height(8.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Box(Modifier.width(18.dp).fillMaxHeight().background(if (index == 0) accent else muted))
                            Box(Modifier.weight(1f).fillMaxHeight().background(muted))
                        }
                    }
                }
                DeckHomeLayout.EXPRESSIVE_DASHBOARD -> {
                    Box(Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(5.dp)).background(accent.copy(alpha=.8f)))
                    Row(Modifier.fillMaxWidth().height(10.dp).padding(top=2.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        repeat(3) { Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(muted)) }
                    }
                }
                DeckHomeLayout.FEED_COLUMNS -> {
                    Row(Modifier.fillMaxWidth().height(26.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        repeat(3) {
                            Column(Modifier.weight(1f).fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                repeat(2) {
                                    Box(Modifier.fillMaxWidth().weight(1f)
                                        .background(if (it == 0) accent.copy(alpha = .5f) else muted))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private val appearancePresets = DeckThemeCatalog.presets

@Composable
private fun ModeSelector(selectedMode: DownloadMode, onSelect: (DownloadMode) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DownloadMode.values().forEach { mode ->
            val isSelected = selectedMode == mode
            Surface(
                modifier = Modifier.weight(1f).height(36.dp).clip(RoundedCornerShape(8.dp))
                    .tvInputHighlight(RoundedCornerShape(8.dp))
                    .clickable { onSelect(mode) }
                    .border(1.dp, if (isSelected) TubeDeckAccentCyan else TubeDeckBorder, RoundedCornerShape(8.dp)),
                color = if (isSelected) TubeDeckAccentCyan.copy(alpha = 0.1f) else Color.Transparent
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(mode.label, fontSize = 11.sp, color = if (isSelected) TubeDeckAccentCyan else Color.Gray)
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    InterfaceToggle(label,checked,onCheckedChange)
}

@Composable
private fun SettingsCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    val profile = LocalDeckThemeProfile.current
    val identity=StandardIdentities.of(profile.name)
    val shape = RoundedCornerShape(profile.cornerRadiusDp.dp)
    var expanded by rememberSaveable(title) { mutableStateOf(title == "Theme Studio · Appearance" || title == "Home layout" || title == "Video Quality · App-wide" || title == "Individual video quality" || title == "Interface mode") }
    val motion = LocalDeckVisuals.current.motion
    val surface = when (profile.homeLayout) {
        DeckHomeLayout.TV_SHELVES -> TubeDeckSurface
        DeckHomeLayout.MOBILE_STREAM -> TubeDeckSurfaceVariant
        DeckHomeLayout.DESKTOP_GRID -> TubeDeckSurfaceVariant
        DeckHomeLayout.CINEMA_ROWS -> TubeDeckSurface.copy(alpha = .82f)
        DeckHomeLayout.FEED_COLUMNS -> TubeDeckSurfaceVariant
        else -> TubeDeckSurface
    }
    Surface(
        modifier = Modifier.fillMaxWidth()
            .clip(shape)
            .border(
                if (profile.homeLayout == DeckHomeLayout.DESKTOP_GRID) 0.5.dp else 1.dp,
                TubeDeckBorder, shape
            ),
        color = surface,
        tonalElevation = if (profile.homeLayout == DeckHomeLayout.TV_SHELVES) 4.dp else 0.dp
    ) {
        Column(modifier = Modifier.padding(profile.contentGapDp.coerceIn(6, 18).dp)) {
            Row(Modifier.fillMaxWidth().heightIn(min=48.dp).clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically) {
                if(profile.name!="NOVA" && identity.nav in setOf(StandardNav.CATALOG,StandardNav.DIRECTORY,StandardNav.EDITORIAL,StandardNav.COCKPIT))Box(Modifier.padding(end=8.dp).size(3.dp,24.dp).background(TubeDeckActionText))
                Text(title, fontSize = when(identity.nav){StandardNav.TV,StandardNav.COCKPIT->18.sp;StandardNav.TEXT_MENU,StandardNav.MONO->14.sp;else->16.sp},fontFamily=profile.fontFamily,fontWeight=FontWeight.SemiBold,color=TubeDeckTextPrimary,modifier=Modifier.weight(1f))
                Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    if (expanded) "Collapse $title" else "Expand $title", tint = TubeDeckActionText)
            }
            AnimatedVisibility(visible = expanded, enter = if (motion) expandVertically() else EnterTransition.None,
                exit = if (motion) shrinkVertically() else ExitTransition.None) {
                Column {
                    Spacer(Modifier.height((profile.contentGapDp + 2).dp))
                    content()
                }
            }
        }
    }
}


