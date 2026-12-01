package com.drivedeck.tubedeck.ui.theme

/** Available width after system insets and surrounding toolbar actions, in dp. */
object SearchLayoutPolicy {
    fun inlineDesktopSearch(widthDp: Int): Boolean = widthDp >= 720
    fun horizontalResults(widthDp: Int): Boolean = widthDp >= 560
    fun showVoice(fieldWidthDp: Int): Boolean = fieldWidthDp >= 240
    fun showHeaderField(widthDp: Int): Boolean = widthDp >= 180
    fun showWorkspaceVoice(widthDp: Int): Boolean = widthDp >= 360
    fun showWorkspaceClear(widthDp: Int): Boolean = widthDp >= 264
    fun textSizeSp(tv: Boolean): Int = if (tv) 18 else 16
    // Conservative budget: page padding 8, back + submit 96, optional 48dp actions.
    fun availableInputWidthDp(widthDp: Int): Int = (widthDp - 104 -
        (if (showWorkspaceVoice(widthDp)) 48 else 0) -
        (if (showWorkspaceClear(widthDp)) 48 else 0) - 12).coerceAtLeast(0)
}
