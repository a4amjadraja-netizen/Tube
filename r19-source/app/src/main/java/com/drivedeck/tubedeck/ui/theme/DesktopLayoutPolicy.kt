package com.drivedeck.tubedeck.ui.theme

/** Width is the available content width after insets and navigation, not physical display width. */
object DesktopLayoutPolicy {
    fun columns(widthDp: Int): Int = when {
        widthDp >= 1440 -> 5
        widthDp >= 1100 -> 4
        widthDp >= 780 -> 3
        widthDp >= 520 -> 2
        else -> 1
    }
    fun expandedRail(widthDp: Int, heightDp: Int, requested: Boolean): Boolean =
        requested && widthDp >= 960 && heightDp >= 360
    fun showRail(widthDp: Int, heightDp: Int): Boolean = widthDp >= 600 && heightDp >= 220
    fun inlineSearch(widthDp: Int): Boolean = widthDp >= 520
    fun compactCount(value: Long): String {
        if (value < 0) return ""
        if (value < 1000) return value.toString()
        val (divisor, suffix) = when {
            value >= 1_000_000_000 -> 1_000_000_000L to "B"
            value >= 1_000_000 -> 1_000_000L to "M"
            else -> 1_000L to "K"
        }
        val tenths = value / (divisor / 10)
        return if (tenths % 10 == 0L || tenths >= 1000) "${tenths / 10}$suffix"
        else "${tenths / 10}.${tenths % 10}$suffix"
    }
}
