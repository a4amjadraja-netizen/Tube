package com.drivedeck.tubedeck.data.repository

/** Resolution preference is independent of manual and playback defaults. */
internal object AutoSaveQualityPolicy {
    val choices = listOf("Best", "4320p", "2160p", "1440p", "1080p", "720p", "480p", "360p", "240p", "144p")
    fun normalize(value: String?): String = value?.takeIf { it in choices } ?: "1080p"
    fun choose(default: String, separate: Boolean, wifi: String, mobile: String, unmetered: Boolean?): String =
        normalize(if (!separate || unmetered == null) default else if (unmetered) wifi else mobile)
    fun ceiling(value: String): Int = when (value) {
        "Best" -> Int.MAX_VALUE
        "8K" -> 4320
        "4K" -> 2160
        else -> value.removeSuffix("p").toIntOrNull()?.takeIf { it > 0 } ?: Int.MAX_VALUE
    }
    fun permits(height: Int, ceiling: Int): Boolean = height > 0 && height <= ceiling
}
