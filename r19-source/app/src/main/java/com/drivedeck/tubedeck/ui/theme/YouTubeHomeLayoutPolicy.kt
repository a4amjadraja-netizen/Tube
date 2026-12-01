package com.drivedeck.tubedeck.ui.theme

/** Width of the actual content pane, excluding system insets and navigation. */
object YouTubeHomeLayoutPolicy {
    fun mobileColumns(widthDp: Int): Int = when {
        widthDp >= 1200 -> 4
        widthDp >= 900 -> 3
        widthDp >= 600 -> 2
        else -> 1
    }
}
