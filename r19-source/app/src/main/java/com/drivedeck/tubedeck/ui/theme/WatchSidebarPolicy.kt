package com.drivedeck.tubedeck.ui.theme

/** Reserve usable title space; stack artwork when the panel or system font requires it. */
object WatchSidebarPolicy {
    private fun textReserve(fontScale: Float): Float = 144f * fontScale.coerceAtLeast(1f) + 8f
    fun useArtwork(widthDp: Float, fontScale: Float = 1f): Boolean =
        widthDp < maxOf(260f, textReserve(fontScale) + 100f)
    fun thumbnailWidth(widthDp: Float, preferredDp: Float, fontScale: Float = 1f): Float {
        val safe = widthDp.coerceAtLeast(0f)
        return minOf(preferredDp.coerceAtLeast(0f), 168f, safe * .43f, (safe - textReserve(fontScale)).coerceAtLeast(0f))
    }
}
