package com.drivedeck.tubedeck.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.snap
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivedeck.tubedeck.ActiveScreen
import com.drivedeck.tubedeck.ui.theme.*

@Composable
fun TubeDeckBottomBar(
    currentScreen: ActiveScreen,
    activeDownloadCount: Int,
    blockedAdsCount: Int,
    onNavigate: (ActiveScreen) -> Unit,
    toolbarPlacement: String = "Auto",
    placement: DeckNavigationPlacement = DeckNavigationPlacement.BOTTOM,
    onToolbarPlacementChange: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val profile = LocalDeckThemeProfile.current
    if(profile.name in listOf("AXIS","AURA")) {
        IndependentDock(profile.name,currentScreen,activeDownloadCount,onNavigate,false,modifier)
        return
    }
    if(profile.name == "NOVA") {
        NovaCommandDock(currentScreen,activeDownloadCount,onNavigate, false,toolbarPlacement,onToolbarPlacementChange, modifier)
        return
    }
    if(profile.name != "YouTube Classic") {
        StandardCommandBar(currentScreen,activeDownloadCount,onNavigate,false,placement,toolbarPlacement,onToolbarPlacementChange,modifier)
        return
    }
    val floating = profile.surfaceStyle == DeckSurfaceStyle.AURORA && placement == DeckNavigationPlacement.BOTTOM && LocalDeckVisuals.current.performance != "Performance"
    val dockShape = if (floating) RoundedCornerShape(24.dp) else RoundedCornerShape(0.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .then(if (floating) Modifier.padding(horizontal = 10.dp, vertical = 4.dp).clip(dockShape) else Modifier)
            .border(width = 1.dp, color = TubeDeckBorder, shape = dockShape)
            .then(if (placement == DeckNavigationPlacement.BOTTOM)
                Modifier.navigationBarsPadding() else Modifier),
        color = if (floating) TubeDeckSurfaceVariant.copy(alpha=.94f) else TubeDeckSurface,
        shape = dockShape,
        tonalElevation = if (profile.surfaceStyle == DeckSurfaceStyle.OLED || LocalDeckVisuals.current.performance == "Performance") 0.dp else 3.dp
    ) {
        @Composable fun DockContent() {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = profile.contentGapDp.dp / 2,
                    vertical = if (placement == DeckNavigationPlacement.TOP) 2.dp
                        else (profile.navigationHeightDp - 48).coerceAtLeast(3).dp / 2
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. HOME (Renamed from Deck)
            DeckNavItem(
                icon = Icons.Default.Home,
                label = "Home",
                isSelected = currentScreen == ActiveScreen.HOME,
                onClick = { onNavigate(ActiveScreen.HOME) },
                testTag = "nav_home_tab",
                inline = placement == DeckNavigationPlacement.TOP,
                modifier = Modifier.weight(1f)
            )

            // 2. MIXES/PLAYLIST (Renamed from Mixes)
            DeckNavItem(
                icon = Icons.Default.QueueMusic,
                label = "Mixes/Playlist",
                isSelected = currentScreen == ActiveScreen.MIXES,
                onClick = { onNavigate(ActiveScreen.MIXES) },
                testTag = "nav_mixes_tab",
                inline = placement == DeckNavigationPlacement.TOP,
                modifier = Modifier.weight(1.2f)
            )

            // 3. CENTER: DOWNLOADS
            if (placement == DeckNavigationPlacement.TOP || profile.name in setOf("YouTube Classic", "YouTube Desktop")) {
                DeckNavItem(icon = Icons.Default.Download,
                    label = if (activeDownloadCount > 0) "Downloads ($activeDownloadCount)" else "Downloads",
                    isSelected = currentScreen == ActiveScreen.DOWNLOADS || currentScreen == ActiveScreen.OFFLINE_VAULT,
                    testTag = "nav_downloads_center_btn", onClick = { onNavigate(ActiveScreen.DOWNLOADS) },
                    modifier = Modifier.weight(1f), inline = placement == DeckNavigationPlacement.TOP)
            } else CenterDownloadsButton(
                isSelected = currentScreen == ActiveScreen.DOWNLOADS || currentScreen == ActiveScreen.OFFLINE_VAULT,
                badgeCount = activeDownloadCount,
                onClick = { onNavigate(ActiveScreen.DOWNLOADS) },
                modifier = Modifier.padding(horizontal = 2.dp)
            )

            // 5. SETTINGS
            DeckNavItem(
                icon = Icons.Default.Settings,
                label = "Settings",
                isSelected = currentScreen == ActiveScreen.SETTINGS,
                onClick = { onNavigate(ActiveScreen.SETTINGS) },
                testTag = "nav_settings_tab",
                inline = placement == DeckNavigationPlacement.TOP,
                modifier = Modifier.weight(1f)
            )
            ToolbarPlacementChooser(
                selected = toolbarPlacement,
                onSelected = onToolbarPlacementChange,
                modifier = Modifier.size(48.dp)
            )
        }
        }
        if (floating) AuroraAtmosphere(Modifier.fillMaxWidth()) { DockContent() } else DockContent()
    }
}

@Composable
private fun CenterDownloadsButton(
    isSelected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .tvInputHighlight(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag("nav_downloads_center_btn").semantics { contentDescription="Navigate to downloads" }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                TubeDeckAccentCyan.copy(alpha = if (isSelected) 0.95f else 0.25f),
                                TubeDeckAccentCyan.copy(alpha = if (isSelected) 0.65f else 0.10f)
                            )
                        )
                    )
                    .border(
                        1.5.dp,
                        if (isSelected) TubeDeckAccentCyanGlow else TubeDeckAccentCyan.copy(alpha = 0.5f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Download,
                    contentDescription = "Downloads",
                    tint = if (isSelected) TubeDeckBackground else TubeDeckAccentCyan,
                    modifier = Modifier.size(25.dp)
                )
            }

            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(TubeDeckAccentAmber),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (badgeCount > 9) "9+" else "$badgeCount",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TubeDeckBackground
                    )
                }
            }
        }

        Text(
            text = "Downloads",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) TubeDeckAccentCyan else TubeDeckTextPrimary
        )
    }
}

@Composable
private fun DeckNavItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    inline: Boolean = false
) {
    val profile = LocalDeckThemeProfile.current
    val shape = RoundedCornerShape(if (profile.surfaceStyle == DeckSurfaceStyle.EXPRESSIVE) 24.dp else profile.cornerRadiusDp.dp)
    val haptic = LocalHapticFeedback.current
    val feedback = LocalDeckVisuals.current.haptics
    Box(
        modifier = modifier
            .clip(shape)
            .tvInputHighlight(shape)
            .background(if (isSelected && profile.name != "YouTube Classic") TubeDeckAccentCyan.copy(alpha = when(profile.surfaceStyle) { DeckSurfaceStyle.EXPRESSIVE -> .22f; DeckSurfaceStyle.AUTOMOTIVE -> .24f; DeckSurfaceStyle.AURORA -> .18f; DeckSurfaceStyle.OLED -> .05f; else -> .12f }) else Color.Transparent)
            .clickable { if(feedback && !isSelected) haptic.performHapticFeedback(HapticFeedbackType.LongPress); onClick() }
            .heightIn(min = if (inline) 44.dp else 54.dp)
            .padding(vertical = 5.dp)
            .testTag(testTag).semantics { contentDescription = when(testTag) { "nav_home_tab" -> "Navigate to home"; "nav_settings_tab" -> "Navigate to settings"; "nav_downloads_center_btn" -> "Navigate to downloads"; else -> "Navigate to playlists" } },
        contentAlignment = Alignment.Center
    ) {
        if (inline) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = 3.dp)) {
                Icon(icon, contentDescription = label,
                    tint = if (isSelected) TubeDeckAccentCyan else TubeDeckTextSecondary,
                    modifier = Modifier.size(18.dp))
                Text(label, fontSize = 10.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) TubeDeckAccentCyan else TubeDeckTextSecondary, softWrap = true)
            }
        } else Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (isSelected) TubeDeckAccentCyan else TubeDeckTextSecondary,
                modifier = Modifier.size(24.dp)
            )

            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) TubeDeckAccentCyan else TubeDeckTextSecondary,
                maxLines = 2,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Optional TV-first vertical navigation. This is a real navigation placement,
 * not an overlay drawn across the playing video.
 */
/**
 * Slim responsive navigation; short landscape phones show icons first and
 * scroll rather than clipping the Settings entry below the display.
 * A spacious TV rail keeps visible text labels and remote-sized targets.
 */
@Composable
fun TubeDeckSideRail(
    currentScreen: ActiveScreen,
    activeDownloadCount: Int,
    onNavigate: (ActiveScreen) -> Unit,
    toolbarPlacement: String = "Auto",
    onToolbarPlacementChange: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val profile = LocalDeckThemeProfile.current
    if(profile.name in listOf("AXIS","AURA")) {
        IndependentDock(profile.name,currentScreen,activeDownloadCount,onNavigate,true,modifier)
        return
    }
    if(profile.name == "NOVA") {
        NovaCommandDock(currentScreen,activeDownloadCount,onNavigate, true,toolbarPlacement,onToolbarPlacementChange,modifier)
        return
    }
    if(profile.name != "YouTube Desktop") {
        StandardCommandBar(currentScreen,activeDownloadCount,onNavigate,true,DeckNavigationPlacement.SIDE,toolbarPlacement,onToolbarPlacementChange,modifier)
        return
    }
    val destinations = listOf(
        Triple(ActiveScreen.HOME, "Home", Icons.Default.Home),
        Triple(ActiveScreen.MIXES, "Mixes", Icons.Default.Subscriptions),
        Triple(ActiveScreen.DOWNLOADS, "Downloads", Icons.Default.FileDownload),
        Triple(ActiveScreen.SETTINGS, "Settings", Icons.Default.Tune)
    )
    if (profile.name == "YouTube Desktop") {
        DesktopNavigationRail(currentScreen, activeDownloadCount, onNavigate, toolbarPlacement, onToolbarPlacementChange, modifier)
        return
    }
    BoxWithConstraints(
        modifier = modifier.width(profile.navigationRailWidthDp.coerceIn(64, 118).dp)
            .fillMaxHeight()
            .background(TubeDeckSurface)
            .border(1.dp, TubeDeckBorder)
    ) {
        val compact = maxHeight < 500.dp || profile.navigationRailWidthDp < 70 ||
            !profile.showNavigationLabels
        Column(
            modifier = Modifier.fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(vertical = if (compact) 4.dp else 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 9.dp)
        ) {
            Icon(
                Icons.Default.SmartDisplay,
                contentDescription = "MyTube",
                modifier = Modifier.padding(bottom = if (compact) 2.dp else 10.dp)
                    .size(if (compact) 23.dp else 28.dp),
                tint = TubeDeckAccentCyan
            )
            ToolbarPlacementChooser(
                selected = toolbarPlacement,
                onSelected = onToolbarPlacementChange,
                modifier = Modifier.size(46.dp)
            )
            destinations.forEach { (screen, label, icon) ->
                val selected = currentScreen == screen || (screen == ActiveScreen.DOWNLOADS && currentScreen == ActiveScreen.OFFLINE_VAULT)
                val itemShape = RoundedCornerShape(profile.cornerRadiusDp.dp)
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 5.dp)
                        .clip(itemShape)
                        .tvInputHighlight(itemShape)
                        .background(
                            if (selected) TubeDeckAccentCyan.copy(alpha = 0.17f)
                            else Color.Transparent
                        )
                        .clickable { onNavigate(screen) }
                        .padding(vertical = if (compact) 8.dp else 9.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    BadgedBox(badge = {
                        if (screen == ActiveScreen.DOWNLOADS && activeDownloadCount > 0) {
                            Badge { Text(activeDownloadCount.coerceAtMost(99).toString()) }
                        }
                    }) {
                        Icon(icon, contentDescription = label,
                            tint = if (selected) TubeDeckAccentCyan else TubeDeckTextSecondary,
                            modifier = Modifier.size(if (compact) 25.dp else 28.dp))
                    }
                    if (!compact) {
                        Text(
                            label,
                            color = if (selected) TubeDeckAccentCyan else TubeDeckTextSecondary,
                            fontSize = if (profile.navigationRailWidthDp >= 90) 12.sp else 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            lineHeight = 12.sp,
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}

/** Available in every theme regardless of which edge currently holds navigation. */
@Composable
private fun ToolbarPlacementChooser(
    selected: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        IconButton(onClick = { expanded = true }, modifier = Modifier.fillMaxSize()) {
            Icon(Icons.Default.OpenWith, contentDescription = "Move toolbar",
                tint = TubeDeckActionText, modifier = Modifier.size(24.dp))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            listOf("Auto", "Top", "Bottom", "Left", "Right").forEach { item ->
                DropdownMenuItem(
                    text = { Text(item, fontSize = 14.sp,
                        color = if (selected == item) TubeDeckActionText else TubeDeckTextPrimary) },
                    onClick = {
                        expanded = false
                        onSelected(item)
                    },
                    leadingIcon = {
                        Icon(if (selected == item) Icons.Default.Check else Icons.Default.OpenWith,
                            contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                )
            }
        }
    }
}

@Composable
private fun DesktopNavigationRail(current: ActiveScreen, downloads: Int, navigate: (ActiveScreen) -> Unit,
    placement: String, move: (String) -> Unit, modifier: Modifier) {
    val config = androidx.compose.ui.platform.LocalConfiguration.current
    var expanded by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    val wide = DesktopLayoutPolicy.expandedRail(config.screenWidthDp, config.screenHeightDp, expanded)
    val canExpand = DesktopLayoutPolicy.expandedRail(config.screenWidthDp, config.screenHeightDp, true)
    val items = listOf(Triple(ActiveScreen.HOME, "Home", Icons.Default.Home),
        Triple(ActiveScreen.MIXES, "Mixes", Icons.Default.Subscriptions),
        Triple(ActiveScreen.DOWNLOADS, "Downloads", Icons.Default.FileDownload),
        Triple(ActiveScreen.SETTINGS, "Settings", Icons.Default.Tune))
    Column(modifier.width(if (wide) 188.dp else 66.dp).fillMaxHeight().background(TubeDeckBackground)
        .verticalScroll(rememberScrollState()).padding(horizontal = 5.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        if (canExpand) IconButton(onClick = { expanded = !expanded }) { Icon(Icons.Default.Menu, if (wide) "Collapse navigation" else "Expand navigation", tint = TubeDeckTextPrimary) }
        ToolbarPlacementChooser(placement, move, Modifier.size(44.dp))
        items.forEach { (screen, label, icon) ->
            val selected = current == screen || (screen == ActiveScreen.DOWNLOADS && current == ActiveScreen.OFFLINE_VAULT)
            val shape = RoundedCornerShape(10.dp)
            val item = Modifier.fillMaxWidth().clip(shape).tvInputHighlight(shape).background(if (selected) TubeDeckSurfaceVariant else Color.Transparent).clickable { navigate(screen) }.semantics { contentDescription="Navigate to "+screen.name.lowercase(java.util.Locale.ROOT) }.padding(vertical = 8.dp, horizontal = 4.dp)
            @Composable fun NavIcon() { BadgedBox(badge = { if (screen == ActiveScreen.DOWNLOADS && downloads > 0) Badge { Text(downloads.coerceAtMost(99).toString()) } }) { Icon(icon, label, tint = TubeDeckTextPrimary, modifier = Modifier.size(23.dp)) } }
            @Composable fun Label() { Text(label, color = TubeDeckTextPrimary, fontSize = if (wide) 14.sp else 10.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1) }
            if (wide) Row(item, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) { NavIcon(); Label() }
            else Column(item, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) { NavIcon(); Label() }
        }
    }
}


/** NOVA is a text-first command index, not the standard icon tab bar. */
@Composable
private fun NovaCommandDock(current: ActiveScreen, downloads: Int, navigate: (ActiveScreen)->Unit,
    vertical: Boolean, placement: String, changePlacement: (String)->Unit, modifier: Modifier) {
    val design=LocalNovaDesign.current
    val palette=design.palette
    val layout=design.layout
    val motion=LocalDeckVisuals.current.motion
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit){entered=true}
    val reveal by animateFloatAsState(if(entered || !motion)1f else 0f,if(motion)tween(240) else snap(),label="NOVA dock reveal")
    var expanded by rememberSaveable { mutableStateOf(true) }
    val railWidth by animateDpAsState(if(expanded)layout.railWidth.dp else 52.dp,if(motion)tween(220) else snap(),label="NOVA rail width")
    val commands=listOf(ActiveScreen.HOME to "Orbit",ActiveScreen.MIXES to "Collect",ActiveScreen.DOWNLOADS to "Files",ActiveScreen.SETTINGS to "Control")
    @Composable fun Command(index:Int,screen:ActiveScreen,label:String,m:Modifier) {
        val active=current==screen || (screen==ActiveScreen.DOWNLOADS && current==ActiveScreen.OFFLINE_VAULT)
        val bg by animateColorAsState(if(active)palette.accent else palette.panel,if(motion)tween(180) else snap(),label="NOVA index")
        val fg=if(active)palette.onAccent else palette.text
        Column(m.clip(RoundedCornerShape(layout.radius.dp)).background(bg).tvInputHighlight().clickable{navigate(screen)}.semantics { contentDescription="Navigate to "+screen.name.lowercase(java.util.Locale.ROOT) }
            .heightIn(min=48.dp).padding(horizontal=5.dp,vertical=if(layout.name=="Lite")4.dp else 7.dp),
            verticalArrangement=Arrangement.Center,horizontalAlignment=if(vertical)Alignment.CenterHorizontally else Alignment.Start) {
            Text("0"+(index+1),color=fg,fontFamily=androidx.compose.ui.text.font.FontFamily.Monospace,fontSize=if(layout.name=="Premium")18.sp else 11.sp,fontWeight=FontWeight.Bold)
            if(!vertical || expanded)Text(if(screen==ActiveScreen.DOWNLOADS && downloads>0) "$label $downloads" else label,color=fg,fontSize=if(layout.name=="Premium")13.sp else 11.sp,fontWeight=FontWeight.Medium,maxLines=1)
            if(active && layout.name!="Lite")Box(Modifier.fillMaxWidth().padding(top=3.dp).height(2.dp).background(fg.copy(alpha=.65f)))
        }
    }
    val base=modifier.testTag("nova_command_index").graphicsLayer { alpha=reveal }
    if(vertical) {
        Column(base.width(railWidth).fillMaxHeight().background(palette.background).border(1.dp,palette.line)
            .verticalScroll(rememberScrollState()).padding(5.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)) {
            Text("N /",fontFamily=androidx.compose.ui.text.font.FontFamily.Monospace,fontSize=22.sp,fontWeight=FontWeight.Bold,color=palette.action)
            if(expanded && layout.name!="Lite")Text(layout.name.uppercase(),fontSize=9.sp,color=palette.muted)
            commands.forEachIndexed { i,(screen,label)->Command(i,screen,label,Modifier.fillMaxWidth()) }
            IconButton(onClick={expanded=!expanded},modifier=Modifier.size(44.dp)){Icon(if(expanded)Icons.Default.ChevronLeft else Icons.Default.ChevronRight,if(expanded)"Compact command index" else "Expand command index",tint=palette.action)}
            ToolbarPlacementChooser(placement,changePlacement,Modifier.size(44.dp))
        }
    } else {
        Column(base.fillMaxWidth().navigationBarsPadding().background(palette.background).border(1.dp,palette.line).padding(horizontal=6.dp,vertical=3.dp)) {
            if(layout.name!="Lite")Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                Text("N / COMMAND INDEX",fontFamily=androidx.compose.ui.text.font.FontFamily.Monospace,fontSize=10.sp,fontWeight=FontWeight.Bold,color=palette.action,modifier=Modifier.weight(1f))
                Text(layout.name.uppercase(),fontSize=9.sp,color=palette.muted)
            }
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp),verticalAlignment=Alignment.CenterVertically) {
                commands.forEachIndexed { i,(screen,label)->Command(i,screen,label,Modifier.weight(if(screen==current && layout.name=="Premium")1.35f else 1f)) }
                ToolbarPlacementChooser(placement,changePlacement,Modifier.size(40.dp))
            }
        }
    }
}

// Independent command geometries: every preset owns a navigation identity.
// The destination semantics remain identical, including the single offline/downloads controller.
@Composable private fun StandardCommandBar(current:ActiveScreen,count:Int,navigate:(ActiveScreen)->Unit,vertical:Boolean,
    placement:DeckNavigationPlacement,toolbarPlacement:String,changePlacement:(String)->Unit,modifier:Modifier) {
    val profile=LocalDeckThemeProfile.current
    val identity=StandardIdentities.of(profile.name)
    val motion=LocalDeckVisuals.current.motion && identity.duration>0
    val nav=identity.nav
    val destinations=listOf(ActiveScreen.HOME,ActiveScreen.MIXES,ActiveScreen.DOWNLOADS,ActiveScreen.SETTINGS)
    val icons=listOf(Icons.Default.Home,Icons.Default.QueueMusic,Icons.Default.Download,Icons.Default.Settings)
    val tags=listOf("nav_home_tab","nav_mixes_tab","nav_downloads_center_btn","nav_settings_tab")
    val accent=TubeDeckAccentCyan
    val activeIndex=destinations.indexOf(if(current==ActiveScreen.OFFLINE_VAULT)ActiveScreen.DOWNLOADS else current)
    val haptic=LocalHapticFeedback.current
    val feedback=LocalDeckVisuals.current.haptics
    val gap=when(nav){StandardNav.MONO,StandardNav.TEXT_MENU,StandardNav.DESKTOP->0.dp;StandardNav.COCKPIT,StandardNav.TV->6.dp;else->4.dp}
    val shellShape=when(nav){StandardNav.GLASS,StandardNav.SHOWCASE->RoundedCornerShape(28.dp);StandardNav.EXPRESSIVE->RoundedCornerShape(22.dp);else->RoundedCornerShape(0.dp)}
    @Composable fun Item(i:Int,m:Modifier) {
        val active=i==activeIndex
        val title=identity.labels[i]+if(i==2 && count>0)" $count" else ""
        val filled=nav in setOf(StandardNav.TV,StandardNav.COCKPIT,StandardNav.EXPRESSIVE,StandardNav.CATALOG,StandardNav.DISCOVERY)
        val textOnly=nav in setOf(StandardNav.TEXT_MENU,StandardNav.EDITORIAL,StandardNav.DIRECTORY)
        val horizontal=!vertical && nav in setOf(StandardNav.DESKTOP,StandardNav.DIRECTORY,StandardNav.EDITORIAL)
        val fg=if(active && filled)bestReadableText(accent) else if(active)TubeDeckActionText else TubeDeckTextPrimary
        val bg by animateColorAsState(if(active && filled)accent else if(active && nav !in setOf(StandardNav.MONO,StandardNav.TEXT_MENU,StandardNav.EDITORIAL))TubeDeckSurfaceHighlight else Color.Transparent,
            if(motion)tween(identity.duration.coerceAtLeast(100)) else snap(),label="standard nav selection")
        val shape=RoundedCornerShape(when(nav){StandardNav.EXPRESSIVE->28.dp;StandardNav.SHOWCASE,StandardNav.GLASS->50.dp;StandardNav.COCKPIT->10.dp;StandardNav.TV->14.dp;else->identity.radius.coerceIn(0,16).dp})
        val itemModifier=m.heightIn(min=48.dp).clip(shape).background(bg).tvInputHighlight(shape).clickable{
            if(feedback && !active)haptic.performHapticFeedback(HapticFeedbackType.LongPress);navigate(destinations[i])
        }.testTag(tags[i]).semantics { contentDescription="Navigate to "+destinations[i].name.lowercase(java.util.Locale.ROOT) }.padding(horizontal=3.dp,vertical=if(nav==StandardNav.TV || nav==StandardNav.COCKPIT)8.dp else 4.dp)
        @Composable fun Label(){Text(title,color=fg,fontFamily=profile.fontFamily,fontSize=when(nav){StandardNav.TV,StandardNav.COCKPIT->13.sp;StandardNav.TEXT_MENU->10.sp;StandardNav.EDITORIAL->12.sp;else->11.sp},maxLines=1,overflow=androidx.compose.ui.text.style.TextOverflow.Ellipsis,fontWeight=if(active)FontWeight.Bold else FontWeight.Medium)}
        @Composable fun Glyph(){Icon(icons[i],title,tint=fg,modifier=Modifier.size(when(nav){StandardNav.TV,StandardNav.COCKPIT->27.dp;StandardNav.DESKTOP,StandardNav.MONO->19.dp;StandardNav.SHOWCASE,StandardNav.EXPRESSIVE->25.dp;else->22.dp}))}
        if(horizontal) Row(itemModifier,verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)){
            if(!textOnly)Glyph() else if(active)Box(Modifier.size(3.dp,20.dp).background(accent))
            Label()
        } else Column(itemModifier,horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
            when(nav){
                StandardNav.EDITORIAL -> { Text(("0"+(i+1)),color=fg,fontFamily=androidx.compose.ui.text.font.FontFamily.Serif,fontSize=18.sp);Label() }
                StandardNav.TEXT_MENU -> { Label();if(active)Box(Modifier.fillMaxWidth().height(2.dp).background(accent)) }
                StandardNav.DIRECTORY -> {Text(if(active)"›" else "·",color=fg,fontSize=17.sp);Label()}
                StandardNav.MONO -> {Glyph();if(active)Box(Modifier.size(16.dp,2.dp).background(accent))}
                StandardNav.MARQUEE -> {Glyph();if(active)Label()}
                StandardNav.SHOWCASE -> {if(active)Label() else Glyph()}
                StandardNav.CATALOG -> {Text("0"+(i+1),color=fg,fontSize=10.sp);Glyph();Label()}
                StandardNav.DISCOVERY -> {Glyph();Label();if(active)Box(Modifier.size(5.dp).clip(CircleShape).background(fg))}
                else -> {Glyph();Label()}
            }
        }
    }
    if(vertical) {
        Column(modifier.width(profile.navigationRailWidthDp.coerceIn(64,116).dp).fillMaxHeight()
            .background(if(nav==StandardNav.MONO)TubeDeckBackground else TubeDeckSurface).verticalScroll(rememberScrollState()).padding(4.dp),
            horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(gap)) {
            if(nav !in setOf(StandardNav.MONO,StandardNav.TEXT_MENU))Text(identity.title,color=TubeDeckActionText,fontSize=10.sp,fontFamily=profile.fontFamily,fontWeight=FontWeight.Bold,maxLines=2,textAlign=TextAlign.Center)
            destinations.indices.forEach { Item(it,Modifier.fillMaxWidth()) }
            ToolbarPlacementChooser(toolbarPlacement,changePlacement,Modifier.size(44.dp))
        }
    } else {
        val floating=nav in setOf(StandardNav.GLASS,StandardNav.SHOWCASE,StandardNav.EXPRESSIVE)
        Column(modifier.fillMaxWidth().then(if(placement==DeckNavigationPlacement.BOTTOM)Modifier.navigationBarsPadding() else Modifier)
            .then(if(floating)Modifier.padding(horizontal=8.dp,vertical=3.dp) else Modifier)
            .clip(shellShape).background(if(nav==StandardNav.MONO)TubeDeckBackground else TubeDeckSurface)
            .then(if(nav in setOf(StandardNav.GLASS,StandardNav.COCKPIT,StandardNav.CATALOG))Modifier.border(1.dp,TubeDeckBorder,shellShape) else Modifier).padding(4.dp)) {
            if(nav in setOf(StandardNav.EDITORIAL,StandardNav.CATALOG,StandardNav.DIRECTORY) && placement!=DeckNavigationPlacement.TOP)Text(identity.title,color=TubeDeckActionText,fontFamily=profile.fontFamily,fontSize=10.sp,modifier=Modifier.padding(start=6.dp))
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(gap),verticalAlignment=Alignment.CenterVertically) {
                destinations.indices.forEach { i ->Item(i,Modifier.weight(if(i==activeIndex && nav in setOf(StandardNav.SHOWCASE,StandardNav.EXPRESSIVE,StandardNav.MARQUEE))1.35f else 1f)) }
                ToolbarPlacementChooser(toolbarPlacement,changePlacement,Modifier.size(40.dp))
            }
        }
    }
}
