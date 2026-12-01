package com.drivedeck.tubedeck.ui.theme

data class NovaLayout(val name:String,val gap:Int,val radius:Int,val spotlightRatio:Float,val dockHeight:Int,val railWidth:Int,val metricSize:Int)
object NovaPolicy {
    fun layout(intensity:String):NovaLayout = when(intensity) {
        "Lite" -> NovaLayout("Lite",6,2,3.0f,48,68,17)
        "Premium" -> NovaLayout("Premium",16,18,1.65f,82,116,30)
        else -> NovaLayout("Balanced",10,8,2.15f,64,88,23)
    }
    fun parseHex(raw:String):Long? {
        val value=raw.trim().removePrefix("#")
        if(value.length!=6 || !value.all { it in '0'..'9' || it.lowercaseChar() in 'a'..'f' }) return null
        return value.toLongOrNull(16)?.let { 0xFF000000L or it }
    }
    fun hex(argb:Long):String = "#"+(argb and 0xFFFFFFL).toString(16).uppercase().padStart(6,'0')

    fun performance(intensity: String, constrained: Boolean): String =
        if (constrained || intensity == "Lite") "Performance" else if (intensity == "Premium") "Premium" else "Balanced"
    fun wide(widthDp: Int, heightDp: Int): Boolean = widthDp >= 620 && heightDp >= 280
    fun columns(widthDp: Int): Int = when { widthDp >= 1000 -> 4; widthDp >= 660 -> 3; else -> 2 }
}
