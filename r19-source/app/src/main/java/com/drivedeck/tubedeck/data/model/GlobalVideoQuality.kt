package com.drivedeck.tubedeck.data.model

/** App-wide default plus independently selectable playback and download overrides. */
object GlobalVideoQuality {
    const val BEST = Int.MAX_VALUE
    const val INHERIT = "App-wide default"
    fun overrideOptions(): List<String> = listOf(INHERIT) + options
    fun normalizeOverride(label: String?): String = label?.takeIf { it in options } ?: INHERIT
    fun effectiveHeight(global: Int, override: String?): Int = if(normalizeOverride(override)==INHERIT)normalize(global) else height(override!!)
    fun downloadOverride(global: Int, override: String?, unmetered: Boolean?): String = download(effectiveHeight(global,override),unmetered)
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
    // A WebView provider may ignore requests; these are hints, never a guarantee.
    fun webLevel(height: Int): String = when(normalize(height)) {
        0 -> "default"; BEST,4320,2160 -> "highres"; 1440 -> "hd1440"; 1080 -> "hd1080"; 720 -> "hd720"; 480 -> "large"; 360 -> "medium"; 240 -> "small"; else -> "tiny"
    }
    fun webScript(height: Int): String = """
        (function(){
          var q='${webLevel(height)}';
          var p=document.getElementById('movie_player');
          if(!p)return;
          try {
            if(typeof p.setPlaybackQualityRange==='function')p.setPlaybackQualityRange(q,q);
            if(typeof p.setPlaybackQuality==='function')p.setPlaybackQuality(q);
          } catch(e){}
        })();
    """.trimIndent()
    fun display(label: String): String = when(label) { "Auto" -> "Auto · adaptive"; "Best" -> "Best available"; else -> label }
}
