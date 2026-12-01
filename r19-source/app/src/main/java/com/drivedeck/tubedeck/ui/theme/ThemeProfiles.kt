package com.drivedeck.tubedeck.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.text.font.FontFamily

/**
 * Each active theme owns a DIFFERENT home composition, search style,
 * typography, navigation density and player geometry. Layouts are original
 * implementations inspired by established media UI conventions; no platform
 * logos, assets, proprietary fonts or pixel-for-pixel designs are copied.
 */
enum class DeckSurfaceStyle { PLAIN, CINEMATIC, AURORA, OLED, EXPRESSIVE, AUTOMOTIVE }
enum class DeckNavigationPlacement { BOTTOM, TOP, SIDE }
enum class DeckCardGeometry { SQUARE, COMPACT, ROUNDED, CINEMA, TERMINAL }
enum class DeckHomeLayout {
    FEED_COLUMNS, MOBILE_STREAM, TV_SHELVES, DESKTOP_GRID, CINEMA_ROWS,
    HERO_BANNER, MEDIA_LIBRARY, CATEGORY_SIDEBAR, FOCUS_SPOTLIGHT,
    TEXT_FIRST, DISCOVERY_LANES, OLED_LIBRARY, EXPRESSIVE_DASHBOARD, AUTOMOTIVE_DASHBOARD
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
    val subtitle: String = "",
    val displayName: String = name,
    val surfaceStyle: DeckSurfaceStyle = DeckSurfaceStyle.PLAIN
)

object DeckThemeCatalog {
    // NOVA is an independent interface, intentionally excluded from standard themes.
    val nova = DeckThemeProfile("NOVA", 0xFFCBF56BL, 0xFF111713L, textArgb = 0xFFF5F7EFL,
        cornerRadiusDp = 5, contentGapDp = 10, navigationPlacement = DeckNavigationPlacement.SIDE,
        navigationHeightDp = 58, navigationRailWidthDp = 82, toolbarHeightDp = 46,
        geometry = DeckCardGeometry.COMPACT, homeLayout = DeckHomeLayout.EXPRESSIVE_DASHBOARD,
        searchStyle = DeckSearchStyle.COMPACT, playerChrome = DeckPlayerChrome.DESKTOP,
        surfaceStyle = DeckSurfaceStyle.PLAIN, subtitle = "Independent editorial media workspace")
    val presets: List<DeckThemeProfile> = listOf(
        DeckThemeProfile("SmartTube TV", 0xFF5B9CFFL, 0xFF10151DL, fontScale = 1.12f,
            cornerRadiusDp = 17, contentGapDp = 13,
            navigationPlacement = DeckNavigationPlacement.SIDE,
            navigationRailWidthDp = 96, navigationHeightDp = 72,
            geometry = DeckCardGeometry.CINEMA, homeLayout = DeckHomeLayout.TV_SHELVES,
            searchStyle = DeckSearchStyle.COLLAPSIBLE, playerChrome = DeckPlayerChrome.LIVING_ROOM,
            subtitle = "Living-room shelves · strong remote focus · wide cards", displayName = "Smart TV Pro", surfaceStyle = DeckSurfaceStyle.CINEMATIC),
        DeckThemeProfile("YouTube Classic", 0xFFFF0033L, 0xFFFFFFFFL,
            textArgb = 0xFF141414L, cornerRadiusDp = 12, contentGapDp = 10,
            navigationPlacement = DeckNavigationPlacement.BOTTOM,
            geometry = DeckCardGeometry.ROUNDED, homeLayout = DeckHomeLayout.MOBILE_STREAM,
            searchStyle = DeckSearchStyle.INLINE, playerChrome = DeckPlayerChrome.CLASSIC,
            subtitle = "Single-column videos · browse chips · familiar mobile controls"),
        DeckThemeProfile("YouTube Desktop", 0xFFFF0033L, 0xFF0F0F0FL,
            textArgb = 0xFFF1F1F1L, cornerRadiusDp = 12, contentGapDp = 8,
            navigationPlacement = DeckNavigationPlacement.SIDE, navigationHeightDp = 48,
            navigationRailWidthDp = 72, toolbarHeightDp = 52, geometry = DeckCardGeometry.COMPACT,
            homeLayout = DeckHomeLayout.DESKTOP_GRID, searchStyle = DeckSearchStyle.COMPACT,
            playerChrome = DeckPlayerChrome.DESKTOP,
            subtitle = "Native desktop grid · responsive navigation · adjustable watch workspace", displayName = "YouTube Desktop Pro", surfaceStyle = DeckSurfaceStyle.PLAIN),
        DeckThemeProfile("Netflix Spotlight", 0xFFE52533L, 0xFF181013L,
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
        DeckThemeProfile("Cinema", 0xFFE4BF83L, 0xFF090B10L,
            cornerRadiusDp = 8, contentGapDp = 15, fontScale = 1.14f,
            fontFamily = FontFamily.Serif, navigationHeightDp = 78, navigationPlacement = DeckNavigationPlacement.TOP,
            geometry = DeckCardGeometry.CINEMA, homeLayout = DeckHomeLayout.CINEMA_ROWS,
            searchStyle = DeckSearchStyle.COLLAPSIBLE, playerChrome = DeckPlayerChrome.CINEMA,
            subtitle = "Editorial serif · rich featured rows · film-first navigation", displayName = "Cinema Premium", surfaceStyle = DeckSurfaceStyle.CINEMATIC),
        DeckThemeProfile("Glass Midnight", 0xFF9C94FFL, 0xFF10172DL,
            cornerRadiusDp = 18, contentGapDp = 12, navigationHeightDp = 76,
            geometry = DeckCardGeometry.ROUNDED, homeLayout = DeckHomeLayout.FEED_COLUMNS,
            searchStyle = DeckSearchStyle.COLLAPSIBLE, playerChrome = DeckPlayerChrome.CLASSIC,
            subtitle = "Layered violet-blue surfaces · independent feed columns", displayName = "Aurora Glass", surfaceStyle = DeckSurfaceStyle.AURORA),
        DeckThemeProfile("AMOLED Infinity", 0xFF00D9A6L, 0xFF000000L,
            cornerRadiusDp = 0, contentGapDp = 5, navigationHeightDp = 50, navigationPlacement = DeckNavigationPlacement.TOP,
            geometry = DeckCardGeometry.COMPACT, homeLayout = DeckHomeLayout.OLED_LIBRARY,
            searchStyle = DeckSearchStyle.COMPACT, playerChrome = DeckPlayerChrome.DESKTOP,
            surfaceStyle = DeckSurfaceStyle.OLED, subtitle = "True black · compact library · crisp artwork"),
        DeckThemeProfile("Material Expressive", 0xFF6554A6L, 0xFFF5F0FFL, textArgb = 0xFF211A33L,
            cornerRadiusDp = 24, contentGapDp = 14, navigationHeightDp = 74,
            geometry = DeckCardGeometry.ROUNDED, homeLayout = DeckHomeLayout.EXPRESSIVE_DASHBOARD,
            searchStyle = DeckSearchStyle.INLINE, playerChrome = DeckPlayerChrome.CLASSIC,
            surfaceStyle = DeckSurfaceStyle.EXPRESSIVE, subtitle = "Rounded expressive shapes · lavender tonal surfaces · discovery lanes"),
        DeckThemeProfile("DriveDeck Automotive Pro", 0xFFFFC447L, 0xFF0B1018L,
            fontScale = 1.15f, cornerRadiusDp = 12, contentGapDp = 8, navigationHeightDp = 62,
            navigationPlacement = DeckNavigationPlacement.SIDE, navigationRailWidthDp = 80,
            toolbarHeightDp = 44, geometry = DeckCardGeometry.ROUNDED,
            homeLayout = DeckHomeLayout.AUTOMOTIVE_DASHBOARD, searchStyle = DeckSearchStyle.COMPACT,
            playerChrome = DeckPlayerChrome.LIVING_ROOM, surfaceStyle = DeckSurfaceStyle.AUTOMOTIVE,
            subtitle = "Large controls · compact landscape navigation · low-cost effects")
    )

    // Legacy presets are mapped to a supported distinct layout. Existing saved
    // preferences never produce a blank/missing theme after an upgrade.
    val featuredNames = listOf("YouTube Classic", "YouTube Desktop", "SmartTube TV", "Cinema", "Glass Midnight", "AMOLED Infinity", "Material Expressive", "DriveDeck Automotive Pro")
    val featuredPresets get() = featuredNames.map(::get)
    val otherPresets get() = presets.filterNot { it.name in featuredNames }
    private val legacyNames = mapOf(
        "YouTube Desktop Pro" to "YouTube Desktop", "Smart TV Pro" to "SmartTube TV",
        "Cinema Premium" to "Cinema", "Aurora Glass" to "Glass Midnight",
        "YouTube Dark" to "Netflix Spotlight",
        "ATV" to "SmartTube TV",
        "Xtreamity" to "Plex Library",
        "Android" to "YouTube Classic",
        "Linux Desktop" to "YouTube Desktop",
        "Digital HUD" to "Kodi Media Hub",
        "AMOLED Black" to "AMOLED Infinity",
        "Retro Neon" to "Spotify Discovery",
        "Focus Minimal" to "VLC Minimal",
        "Custom" to "Glass Midnight"
    )

    fun get(name: String): DeckThemeProfile =
        if (name == "NOVA") nova else presets.firstOrNull { it.name == (legacyNames[name] ?: name) }
            ?: presets.last { it.name == "Glass Midnight" }
}

val LocalDeckThemeProfile = compositionLocalOf { DeckThemeCatalog.get("Glass Midnight") }
