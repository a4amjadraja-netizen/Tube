package com.drivedeck.tubedeck.ui.screens

import com.drivedeck.tubedeck.data.model.OfflineMedia

/** Each media entry belongs to exactly one stable group; even empty groups are displayed. */
internal object OfflineVaultCategories {
    fun group(items: List<OfflineMedia>): List<Pair<String, List<OfflineMedia>>> = listOf(
        "Auto-saved Videos" to items.filter { !it.isAudioOnly && it.autoSaved },
        "Downloaded Videos" to items.filter { !it.isAudioOnly && !it.autoSaved },
        "Audio Downloads" to items.filter { it.isAudioOnly }
    )
}
