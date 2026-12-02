package com.drivedeck.tubedeck.ui.theme

/** Width of the actual content pane, excluding system insets and navigation. */
object YouTubeHomeLayoutPolicy {
    const val DEFAULT_VIEW_MODE = "List"

    /** The selected List/Theme mode uses each theme's composition; Tiles remains the shared grid mode. */
    fun usesThemeComposition(viewMode: String, playlistMode: Boolean): Boolean =
        !playlistMode && viewMode != "Tiles"

    fun mobileColumns(widthDp: Int): Int = when {
        widthDp >= 1200 -> 4
        widthDp >= 900 -> 3
        widthDp >= 600 -> 2
        else -> 1
    }
}
