package com.drivedeck.tubedeck.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

data class NovaPalette(val background:Color,val accent:Color,val panel:Color,val raised:Color,val text:Color,val muted:Color,val line:Color,val onAccent:Color,val action:Color)
fun novaPalette(accentArgb:Long,backgroundArgb:Long):NovaPalette {
    val bg=Color((backgroundArgb or 0xFF000000L).toInt())
    val accent=Color((accentArgb or 0xFF000000L).toInt())
    val neutral=if(bg.luminance()<.42f) Color.White else Color.Black
    val panel=lerp(bg,neutral,.065f)
    val raised=lerp(panel,accent,.09f)
    val text=bestReadableText(panel)
    val mutedCandidate=lerp(text,panel,.28f)
    val muted=if(contrastRatio(mutedCandidate,panel)>=4.5f)mutedCandidate else text
    val action=if(contrastRatio(accent,panel)>=4.5f && contrastRatio(accent,bg)>=4.5f)accent else text
    return NovaPalette(bg,accent,panel,raised,text,muted,lerp(bg,neutral,.22f),bestReadableText(accent),action)
}
data class NovaDesign(val palette:NovaPalette,val layout:NovaLayout,val effects:String)
val LocalNovaDesign=compositionLocalOf { NovaDesign(novaPalette(0xFFCBF56BL,0xFF111713L),NovaPolicy.layout("Balanced"),"Balanced") }
