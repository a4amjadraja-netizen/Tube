package com.drivedeck.tubedeck.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.text.font.FontFamily

/**
 * Each active theme owns a DIFFERENT home composition, search style,
 * typography, navigation density and player geometry. Layouts are original
 * implementations inspired by established media UI conventions; no platform
 * logos, assets, proprietary fonts or pixel-for-pixel designs are copied.
 */
enum class DeckNavigationPlacement { BOTTOM, TOP, SIDE }
enum class DeckCardGeometry { SQUARE, COMPACT, ROUNDED, CINEMA, TERMINAL }
enum class DeckHomeLayout {
    FEED_COLUMNS, MOBILE_STREAM, TV_SHELVES, DESKTOP_GRID, CINEMA_ROWS,
    HERO_BANNER, MEDIA_LIBRARY, CATEGORY_SIDEBAR, FOCUS_SPOTLIGHT,
    TEXT_FIRST, DISCOVERY_LANES
}
enum class DeckSearchStyle { INLINE, COLLAPSIBLE, COMPACT }
enum class DeckPlayerChrome { CLASSIC, LIVING_ROOM, DESKTOP, CINEMA }

data class DeckThemeProfile(
    val name: String,
    val accentArgb: Long,
    val backgroundArgb: Long,
    val textArgb: Long = 0xFFFFFFFFL,
    val fontScale: Float = 1f,
    val fontFamily: FontFamily = FontFamily.SansSerif,
    val cornerRadiusDp: Int = 12,
    val contentGapDp: Int = 8,
    val navigationPlacement: DeckNavigationPlacement = DeckNavigationPlacement.BOTTOM,
    val navigationHeightDp: Int = 68,
    val geometry: DeckCardGeometry = DeckCardGeometry.ROUNDED,
    val homeLayout: DeckHomeLayout = DeckHomeLayout.FEED_COLUMNS,
    val searchStyle: DeckSearchStyle = DeckSearchStyle.COLLAPSIBLE,
    val playerChrome: DeckPlayerChrome = DeckPlayerChrome.CLASSIC,
    val navigationRailWidthDp: Int = 74,
    val showNavigationLabels: Boolean = true,
    val toolbarHeightDp: Int = 48,
    val subtitle: String = ""
)

object DeckThemeCatalog {
    val presets: List<DeckThemeProfile> = listOf(
        DeckThemeProfile("SmartTube TV", 0xFF46BED4L, 0xFF0B1524L, fontScale = 1.12f,
            cornerRadiusDp = 17, contentGapDp = 13,
            navigationPlacement = DeckNavigationPlacement.SIDE,
            navigationRailWidthDp = 96, navigationHeightDp = 72,
            geometry = DeckCardGeometry.CINEMA, homeLayout = DeckHomeLayout.TV_SHELVES,
            searchStyle = DeckSearchStyle.COLLAPSIBLE, playerChrome = DeckPlayerChrome.LIVING_ROOM,
            subtitle = "Living-room shelves · strong remote focus · wide cards"),
        DeckThemeProfile("YouTube Classic", 0xFFD41132L, 0xFFF8F8F8L,
            textArgb = 0xFF141414L, cornerRadiusDp = 12, contentGapDp = 10,
            navigationPlacement = DeckNavigationPlacement.BOTTOM,
            geometry = DeckCardGeometry.ROUNDED, homeLayout = DeckHomeLayout.MOBILE_STREAM,
            searchStyle = DeckSearchStyle.INLINE, playerChrome = DeckPlayerChrome.CLASSIC,
            subtitle = "Single-column videos · browse chips · familiar mobile controls"),
        DeckThemeProfile("YouTube Desktop", 0xFFFF0033L, 0xFFFFFFFFL,
            textArgb = 0xFF0F0F0FL, cornerRadiusDp = 12, contentGapDp = 8,
            navigationPlacement = DeckNavigationPlacement.SIDE, navigationHeightDp = 48,
            navigationRailWidthDp = 72, toolbarHeightDp = 52, geometry = DeckCardGeometry.COMPACT,
            homeLayout = DeckHomeLayout.DESKTOP_GRID, searchStyle = DeckSearchStyle.COMPACT,
            playerChrome = DeckPlayerChrome.DESKTOP,
            subtitle = "Native desktop grid · responsive navigation · adjustable watch workspace"),
        DeckThemeProfile("Netflix Spotlight", 0xFFE52533L, 0xFF101010L,
            fontScale = 1.04f, cornerRadiusDp = 4, contentGapDp = 12,
            navigationPlacement = DeckNavigationPlacement.BOTTOM,
            geometry = DeckCardGeometry.CINEMA, homeLayout = DeckHomeLayout.HERO_BANNER,
            searchStyle = DeckSearchStyle.COLLAPSIBLE, playerChrome = DeckPlayerChrome.CINEMA,
            subtitle = "Hero feature · cinematic artwork · browsable collections"),
        DeckThemeProfile("Plex Library", 0xFFFFB820L, 0xFF17191BL,
            cornerRadiusDp = 7, contentGapDp = 11,
            navigationPlacement = DeckNavigationPlacement.SIDE, navigationRailWidthDp = 68,
            geometry = DeckCardGeometry.SQUARE, homeLayout = DeckHomeLayout.MEDIA_LIBRARY,
            searchStyle = DeckSearchStyle.COMPACT, playerChrome = DeckPlayerChrome.DESKTOP,
            subtitle = "Cover-art library · compact metadata · collection shelves"),
        DeckThemeProfile("Kodi Media Hub", 0xFF59ABEDL, 0xFF0F2334L,
            cornerRadiusDp = 6, contentGapDp = 12, fontScale = 1.07f,
            navigationPlacement = DeckNavigationPlacement.SIDE, navigationRailWidthDp = 84,
            geometry = DeckCardGeometry.SQUARE, homeLayout = DeckHomeLayout.CATEGORY_SIDEBAR,
            searchStyle = DeckSearchStyle.COLLAPSIBLE, playerChrome = DeckPlayerChrome.LIVING_ROOM,
            subtitle = "Category navigator · grouped content · TV-ready controls"),
        DeckThemeProfile("Apple TV Showcase", 0xFFDEDEDEL, 0xFF08090DL,
            cornerRadiusDp = 22, contentGapDp = 15, fontScale = 1.08f,
            navigationPlacement = DeckNavigationPlacement.TOP,
            geometry = DeckCardGeometry.CINEMA, homeLayout = DeckHomeLayout.FOCUS_SPOTLIGHT,
            searchStyle = DeckSearchStyle.COLLAPSIBLE, playerChrome = DeckPlayerChrome.CINEMA,
            subtitle = "Immersive featured picks · clean spotlight · refined spacing"),
        DeckThemeProfile("VLC Minimal", 0xFFC35C13L, 0xFFF9F7F2L,
            textArgb = 0xFF26211BL, cornerRadiusDp = 3, contentGapDp = 6,
            navigationPlacement = DeckNavigationPlacement.TOP, navigationHeightDp = 47,
            geometry = DeckCardGeometry.COMPACT, homeLayout = DeckHomeLayout.TEXT_FIRST,
            searchStyle = DeckSearchStyle.COMPACT, playerChrome = DeckPlayerChrome.DESKTOP,
            subtitle = "Utilitarian compact media list · no oversized thumbnails"),
        DeckThemeProfile("Spotify Discovery", 0xFF38CC72L, 0xFF0C1711L,
            cornerRadiusDp = 16, contentGapDp = 12, fontScale = 1.07f,
            navigationPlacement = DeckNavigationPlacement.BOTTOM,
            geometry = DeckCardGeometry.ROUNDED, homeLayout = DeckHomeLayout.DISCOVERY_LANES,
            searchStyle = DeckSearchStyle.COLLAPSIBLE, playerChrome = DeckPlayerChrome.CLASSIC,
            subtitle = "Discovery collections · asymmetric feature cards · quick picks"),
        DeckThemeProfile("Cinema", 0xFFEAC17EL, 0xFF0C0B0BL,
            cornerRadiusDp = 8, contentGapDp = 15, fontScale = 1.14f,
            fontFamily = FontFamily.Serif, navigationHeightDp = 78,
            geometry = DeckCardGeometry.CINEMA, homeLayout = DeckHomeLayout.CINEMA_ROWS,
            searchStyle = DeckSearchStyle.COLLAPSIBLE, playerChrome = DeckPlayerChrome.CINEMA,
            subtitle = "Editorial serif · rich featured rows · film-first navigation"),
        DeckThemeProfile("Glass Midnight", 0xFF00C9EBL, 0xFF080C13L,
            cornerRadiusDp = 18, contentGapDp = 12, navigationHeightDp = 76,
            geometry = DeckCardGeometry.ROUNDED, homeLayout = DeckHomeLayout.FEED_COLUMNS,
            searchStyle = DeckSearchStyle.COLLAPSIBLE, playerChrome = DeckPlayerChrome.CLASSIC,
            subtitle = "Three independent feed columns · clean glass-inspired surfaces")
    )

    // Legacy presets are mapped to a supported distinct layout. Existing saved
    // preferences never produce a blank/missing theme after an upgrade.
    private val legacyNames = mapOf(
        "YouTube Dark" to "Netflix Spotlight",
        "ATV" to "SmartTube TV",
        "Xtreamity" to "Plex Library",
        "Android" to "YouTube Classic",
        "Linux Desktop" to "YouTube Desktop",
        "Digital HUD" to "Kodi Media Hub",
        "AMOLED Black" to "Plex Library",
        "Retro Neon" to "Spotify Discovery",
        "Focus Minimal" to "VLC Minimal",
        "Custom" to "Glass Midnight"
    )

    fun get(name: String): DeckThemeProfile =
        presets.firstOrNull { it.name == (legacyNames[name] ?: name) }
            ?: presets.last { it.name == "Glass Midnight" }
}

val LocalDeckThemeProfile = compositionLocalOf { DeckThemeCatalog.get("Glass Midnight") }
