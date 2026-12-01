package com.drivedeck.tubedeck.ui.theme

object NovaPolicy {
    fun performance(intensity: String, constrained: Boolean): String =
        if (constrained || intensity == "Lite") "Performance" else if (intensity == "Premium") "Premium" else "Balanced"
    fun wide(widthDp: Int, heightDp: Int): Boolean = widthDp >= 620 && heightDp >= 280
    fun columns(widthDp: Int): Int = when { widthDp >= 1000 -> 4; widthDp >= 660 -> 3; else -> 2 }
}
