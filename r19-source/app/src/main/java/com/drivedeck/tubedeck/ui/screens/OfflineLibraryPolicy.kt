package com.drivedeck.tubedeck.ui.screens
import com.drivedeck.tubedeck.data.model.OfflineMedia
internal object OfflineLibraryPolicy {
    fun select(items: List<OfflineMedia>, filter: String, query: String, sort: String): List<OfflineMedia> {
        val matches = items.filter { item ->
            (when (filter) { "Videos" -> !item.isAudioOnly; "Audio" -> item.isAudioOnly; "Auto-saved" -> item.autoSaved && !item.isAudioOnly; else -> true }) &&
                item.title.contains(query.trim(), ignoreCase = true)
        }
        return when (sort) {
            "Oldest" -> matches.sortedBy { it.downloadDate }
            "Title" -> matches.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title })
            "Largest" -> matches.sortedByDescending { it.fileSizeBytes }
            else -> matches.sortedByDescending { it.downloadDate }
        }
    }
}
