package com.drivedeck.tubedeck.data.model

/** One persisted preference, shared by all new video playback and downloads. */
object GlobalVideoQuality {
    const val BEST = Int.MAX_VALUE
    val options = listOf("Auto","Best","4320p","2160p","1440p","1080p","720p","480p","360p","240p","144p")
    private val heights = listOf(144,240,360,480,720,1080,1440,2160,4320)
    fun normalize(height: Int): Int = if (height == BEST) BEST else if (height <= 0) 0 else heights.filter { it <= height }.maxOrNull() ?: 144
    fun label(height: Int): String = when(val value = normalize(height)) { 0 -> "Auto"; BEST -> "Best"; else -> "${value}p" }
    fun height(label: String): Int = when(label) { "Auto" -> 0; "Best" -> BEST; else -> normalize(label.removeSuffix("p").toIntOrNull() ?: 0) }
    fun download(height: Int, unmetered: Boolean?): String = when(normalize(height)) {
        0 -> if (unmetered == false) "360p" else "1080p"
        BEST -> "Best"
        else -> label(height)
    }
    fun display(label: String): String = when(label) { "Auto" -> "Auto · adaptive"; "Best" -> "Best available"; else -> label }
}
