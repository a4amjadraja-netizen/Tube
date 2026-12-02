package com.drivedeck.tubedeck.ui.theme

enum class DetailHeader { INLINE, INDEX, EDITORIAL, CENTERED }
enum class LoadingComposition { POSTER, ROW, GRID, LINE, FEATURE }
enum class DetailToggle { SWITCH, CHOICES, CHECKBOX }
enum class QualityPresentation { OUTLINE, FILLED, TEXT }
enum class ExitArrangement { CLOSE_FIRST, AUDIO_FIRST, PIP_FIRST }
data class InterfaceDetail(
    val settingsTitle:String,val header:DetailHeader,val loading:LoadingComposition,
    val toggle:DetailToggle,val quality:QualityPresentation,val exit:ExitArrangement,
    val spacing:Int,val radius:Int,val progressHeight:Float,val typeScale:Float,
    val miniInset:Int,val miniHeight:Int,val motionMs:Int,val initialList:Boolean
)
object InterfaceDetails {
    val all=mapOf(
        "YouTube Classic" to InterfaceDetail("Settings",DetailHeader.INLINE,LoadingComposition.POSTER,DetailToggle.SWITCH,QualityPresentation.OUTLINE,ExitArrangement.PIP_FIRST,12,12,2f,1f,6,48,180,false),
        "YouTube Desktop" to InterfaceDetail("Settings workspace",DetailHeader.INDEX,LoadingComposition.GRID,DetailToggle.CHECKBOX,QualityPresentation.TEXT,ExitArrangement.CLOSE_FIRST,8,4,2.5f,.94f,4,44,150,false),
        "SmartTube TV" to InterfaceDetail("TV setup",DetailHeader.CENTERED,LoadingComposition.FEATURE,DetailToggle.CHOICES,QualityPresentation.FILLED,ExitArrangement.CLOSE_FIRST,14,16,5f,1.08f,8,56,280,false),
        "Netflix Spotlight" to InterfaceDetail("Your preferences",DetailHeader.EDITORIAL,LoadingComposition.POSTER,DetailToggle.SWITCH,QualityPresentation.FILLED,ExitArrangement.PIP_FIRST,14,4,3f,1.02f,10,48,320,false),
        "Plex Library" to InterfaceDetail("Server & library",DetailHeader.INDEX,LoadingComposition.GRID,DetailToggle.CHECKBOX,QualityPresentation.OUTLINE,ExitArrangement.CLOSE_FIRST,9,6,4f,.96f,5,48,210,false),
        "Kodi Media Hub" to InterfaceDetail("System",DetailHeader.INDEX,LoadingComposition.ROW,DetailToggle.CHOICES,QualityPresentation.TEXT,ExitArrangement.AUDIO_FIRST,10,2,5.5f,1.03f,4,52,220,true),
        "Apple TV Showcase" to InterfaceDetail("Preferences",DetailHeader.CENTERED,LoadingComposition.FEATURE,DetailToggle.SWITCH,QualityPresentation.FILLED,ExitArrangement.PIP_FIRST,17,28,3f,1.04f,12,52,340,false),
        "VLC Minimal" to InterfaceDetail("Tools / Preferences",DetailHeader.INLINE,LoadingComposition.LINE,DetailToggle.CHECKBOX,QualityPresentation.TEXT,ExitArrangement.CLOSE_FIRST,5,0,2f,.92f,2,44,90,true),
        "Spotify Discovery" to InterfaceDetail("Settings and privacy",DetailHeader.EDITORIAL,LoadingComposition.ROW,DetailToggle.SWITCH,QualityPresentation.FILLED,ExitArrangement.AUDIO_FIRST,13,20,3.5f,1.01f,8,50,260,true),
        "Cinema" to InterfaceDetail("Projection studio",DetailHeader.EDITORIAL,LoadingComposition.FEATURE,DetailToggle.CHOICES,QualityPresentation.TEXT,ExitArrangement.CLOSE_FIRST,18,7,1.5f,1.07f,12,48,360,false),
        "Glass Midnight" to InterfaceDetail("Aurora studio",DetailHeader.CENTERED,LoadingComposition.GRID,DetailToggle.SWITCH,QualityPresentation.OUTLINE,ExitArrangement.PIP_FIRST,16,24,4.5f,1.02f,10,52,300,false),
        "AMOLED Infinity" to InterfaceDetail("Preferences",DetailHeader.INLINE,LoadingComposition.LINE,DetailToggle.CHECKBOX,QualityPresentation.TEXT,ExitArrangement.AUDIO_FIRST,6,0,1f,.93f,2,44,120,true),
        "Material Expressive" to InterfaceDetail("Make it yours",DetailHeader.EDITORIAL,LoadingComposition.GRID,DetailToggle.SWITCH,QualityPresentation.FILLED,ExitArrangement.PIP_FIRST,16,30,7f,1.06f,10,56,320,false),
        "DriveDeck Automotive Pro" to InterfaceDetail("Vehicle media setup",DetailHeader.INDEX,LoadingComposition.ROW,DetailToggle.CHOICES,QualityPresentation.FILLED,ExitArrangement.AUDIO_FIRST,9,9,8f,1.08f,4,60,0,true),
        "NOVA" to InterfaceDetail("N / Control center",DetailHeader.INDEX,LoadingComposition.GRID,DetailToggle.CHOICES,QualityPresentation.OUTLINE,ExitArrangement.CLOSE_FIRST,11,5,3.5f,.98f,6,50,180,false),
        "AXIS" to InterfaceDetail("Command configuration",DetailHeader.INDEX,LoadingComposition.LINE,DetailToggle.CHOICES,QualityPresentation.TEXT,ExitArrangement.AUDIO_FIRST,6,2,6f,.98f,3,52,0,true),
        "AURA" to InterfaceDetail("Your experience",DetailHeader.EDITORIAL,LoadingComposition.FEATURE,DetailToggle.SWITCH,QualityPresentation.FILLED,ExitArrangement.PIP_FIRST,18,30,2.5f,1.05f,12,54,300,false)
    )
    fun of(name:String)=all[name]?:all.getValue("YouTube Classic")
    fun animation(name:String,enabled:Boolean)=if(enabled)of(name).motionMs else 0
}
