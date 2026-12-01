package com.drivedeck.tubedeck.ui.theme

enum class TransportPlacement { CENTER, DOCK }
enum class SeekThumb { CIRCLE, BAR, SQUARE }
enum class WatchTabStyle { PILL, UNDERLINE, BLOCK }
enum class WatchShell { FLAT, GRADIENT, EDGE }
data class ThemePlayerIdentity(
    val label:String, val placement:TransportPlacement, val seekFirst:Boolean,
    val trackDp:Float, val thumbDp:Float, val thumb:SeekThumb, val roundTrack:Boolean,
    val dockRadius:Int, val dockInset:Int, val dockOpacity:Float,
    val titleSp:Int, val titleLines:Int, val tabs:WatchTabStyle, val shell:WatchShell,
    val compactQueue:Boolean, val theater:Boolean, val leftQueue:Boolean = false
)
object ThemePlayerIdentities {
    val all = mapOf(
        "YouTube Classic" to ThemePlayerIdentity("",TransportPlacement.CENTER,false,3f,5f,SeekThumb.CIRCLE,true,0,8,.12f,14,1,WatchTabStyle.PILL,WatchShell.GRADIENT,false,false),
        "YouTube Desktop" to ThemePlayerIdentity("",TransportPlacement.DOCK,true,3f,6f,SeekThumb.CIRCLE,true,0,4,.72f,13,1,WatchTabStyle.PILL,WatchShell.GRADIENT,false,false),
        "SmartTube TV" to ThemePlayerIdentity("NOW PLAYING",TransportPlacement.CENTER,true,6f,8f,SeekThumb.CIRCLE,true,14,12,.84f,18,2,WatchTabStyle.BLOCK,WatchShell.EDGE,false,false),
        "Netflix Spotlight" to ThemePlayerIdentity("PLAYING",TransportPlacement.CENTER,true,4f,5f,SeekThumb.BAR,false,0,16,.45f,17,2,WatchTabStyle.UNDERLINE,WatchShell.GRADIENT,false,true),
        "Plex Library" to ThemePlayerIdentity("MEDIA SESSION",TransportPlacement.DOCK,true,4f,5f,SeekThumb.SQUARE,false,6,8,.88f,14,2,WatchTabStyle.BLOCK,WatchShell.FLAT,false,false),
        "Kodi Media Hub" to ThemePlayerIdentity("VIDEO / OSD",TransportPlacement.DOCK,false,6f,6f,SeekThumb.SQUARE,false,2,4,.92f,16,2,WatchTabStyle.BLOCK,WatchShell.EDGE,false,false,true),
        "Apple TV Showcase" to ThemePlayerIdentity("WATCHING",TransportPlacement.CENTER,true,4f,6f,SeekThumb.CIRCLE,true,28,18,.62f,17,1,WatchTabStyle.PILL,WatchShell.GRADIENT,false,true),
        "VLC Minimal" to ThemePlayerIdentity("MEDIA",TransportPlacement.DOCK,false,2f,4f,SeekThumb.BAR,false,0,2,.90f,12,1,WatchTabStyle.UNDERLINE,WatchShell.FLAT,true,false),
        "Spotify Discovery" to ThemePlayerIdentity("NOW PLAYING",TransportPlacement.DOCK,true,4f,5f,SeekThumb.CIRCLE,true,20,12,.82f,16,2,WatchTabStyle.PILL,WatchShell.FLAT,true,false),
        "Cinema" to ThemePlayerIdentity("NOW SHOWING",TransportPlacement.CENTER,true,2f,4f,SeekThumb.BAR,false,3,20,.48f,19,2,WatchTabStyle.UNDERLINE,WatchShell.GRADIENT,false,true),
        "Glass Midnight" to ThemePlayerIdentity("AURORA / WATCH",TransportPlacement.CENTER,false,5f,6f,SeekThumb.CIRCLE,true,24,14,.65f,15,2,WatchTabStyle.PILL,WatchShell.EDGE,false,false),
        "AMOLED Infinity" to ThemePlayerIdentity("",TransportPlacement.DOCK,true,1.5f,3.5f,SeekThumb.SQUARE,false,0,2,1f,12,1,WatchTabStyle.UNDERLINE,WatchShell.FLAT,true,false),
        "Material Expressive" to ThemePlayerIdentity("PLAYBACK",TransportPlacement.CENTER,false,7f,8f,SeekThumb.CIRCLE,true,28,10,.85f,17,2,WatchTabStyle.PILL,WatchShell.EDGE,false,false),
        "DriveDeck Automotive Pro" to ThemePlayerIdentity("DRIVE MEDIA",TransportPlacement.DOCK,true,8f,8f,SeekThumb.SQUARE,true,8,5,.95f,17,1,WatchTabStyle.BLOCK,WatchShell.FLAT,true,false),
        "NOVA" to ThemePlayerIdentity("N / TRANSPORT",TransportPlacement.CENTER,false,3.5f,5f,SeekThumb.BAR,false,5,10,.90f,14,2,WatchTabStyle.BLOCK,WatchShell.FLAT,false,false),
        "AXIS" to ThemePlayerIdentity("AXIS / COMMAND",TransportPlacement.DOCK,true,6f,7f,SeekThumb.SQUARE,false,2,4,.98f,15,1,WatchTabStyle.BLOCK,WatchShell.FLAT,true,false,true),
        "AURA" to ThemePlayerIdentity("CONTINUE THE STORY",TransportPlacement.CENTER,true,2.5f,5.5f,SeekThumb.CIRCLE,true,30,18,.58f,19,2,WatchTabStyle.UNDERLINE,WatchShell.GRADIENT,false,true)
    )
    fun of(name:String) = all[name] ?: all.getValue("YouTube Classic")
    fun hideDelayMs(name:String):Long = when(name) {
        "SmartTube TV","Kodi Media Hub","AXIS","DriveDeck Automotive Pro" -> 6500L
        "Netflix Spotlight","Cinema","AURA","Apple TV Showcase" -> 3000L
        "VLC Minimal","AMOLED Infinity" -> 5000L
        else -> 4200L
    }
    // Constrained devices keep each control geometry but skip full-frame gradients.
    fun shell(name:String, constrained:Boolean):WatchShell = if(constrained)WatchShell.FLAT else of(name).shell
}
