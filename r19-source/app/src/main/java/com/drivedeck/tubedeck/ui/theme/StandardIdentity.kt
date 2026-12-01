package com.drivedeck.tubedeck.ui.theme

enum class StandardNav { MOBILE, DESKTOP, TV, MARQUEE, CATALOG, DIRECTORY, SHOWCASE, TEXT_MENU, DISCOVERY, EDITORIAL, GLASS, MONO, EXPRESSIVE, COCKPIT }
enum class StandardMotion { FADE, SLIDE, FOCUS, ZOOM, SHELF, WIPE, FLOAT, SNAP, SWEEP, PAGE, DRIFT, DIM, SPRING, INSTANT }
data class StandardIdentity(val nav:StandardNav,val motion:StandardMotion,val title:String,val search:String,val library:String,
    val labels:List<String>,val duration:Int,val radius:Int,val scale:Float,val gap:Float,val scrim:Float)
object StandardIdentities {
    fun of(name:String):StandardIdentity=when(name) {
        "AXIS" -> StandardIdentity(StandardNav.COCKPIT,StandardMotion.INSTANT,"Command","Find media","Local storage",listOf("Media","Queue","Files","Setup"),0,3,1.30f,4f,.68f)
        "AURA" -> StandardIdentity(StandardNav.SHOWCASE,StandardMotion.FLOAT,"Discover","Find a story","Private collection",listOf("Explore","Mixes","Library","Profile"),300,24,1.07f,8f,.46f)
        "YouTube Classic" -> StandardIdentity(StandardNav.MOBILE,StandardMotion.FADE,"Home","Search YouTube","Downloads",listOf("Home","Playlists","Downloads","Settings"),180,24,1f,4f,.35f)
        "YouTube Desktop" -> StandardIdentity(StandardNav.DESKTOP,StandardMotion.SLIDE,"Workspace","Search videos","Downloads",listOf("Home","Mixes","Downloads","Settings"),150,4,.86f,2f,.22f)
        "SmartTube TV" -> StandardIdentity(StandardNav.TV,StandardMotion.FOCUS,"Living room","Find on TV","Saved for TV",listOf("Browse","Channels","Saved","Setup"),280,20,1.30f,9f,.52f)
        "Netflix Spotlight" -> StandardIdentity(StandardNav.MARQUEE,StandardMotion.ZOOM,"Spotlight","Find a title","My downloads",listOf("Discover","Collections","My list","Profile"),320,5,1.12f,6f,.62f)
        "Plex Library" -> StandardIdentity(StandardNav.CATALOG,StandardMotion.SHELF,"Media library","Search catalog","Media vault",listOf("Catalog","Sets","Vault","Manage"),210,7,.94f,3f,.40f)
        "Kodi Media Hub" -> StandardIdentity(StandardNav.DIRECTORY,StandardMotion.WIPE,"Media hub","Locate media","Local files",listOf("Videos","Sources","Files","System"),220,2,1.19f,8f,.50f)
        "Apple TV Showcase" -> StandardIdentity(StandardNav.SHOWCASE,StandardMotion.FLOAT,"Showcase","Find something to watch","Your collection",listOf("Watch","Browse","Library","Account"),340,32,1.10f,7f,.48f)
        "VLC Minimal" -> StandardIdentity(StandardNav.TEXT_MENU,StandardMotion.SNAP,"Media","Find file or video","Transfers",listOf("Media","Lists","Transfers","Tools"),90,0,.84f,1f,.24f)
        "Spotify Discovery" -> StandardIdentity(StandardNav.DISCOVERY,StandardMotion.SWEEP,"Discovery","What do you want to watch?","Your library",listOf("Explore","Mixes","Library","Preferences"),260,18,1.06f,5f,.42f)
        "Cinema" -> StandardIdentity(StandardNav.EDITORIAL,StandardMotion.PAGE,"The cinema","Find a film","Film archive",listOf("Now showing","Program","Archive","Studio"),360,8,1.14f,8f,.60f)
        "Glass Midnight" -> StandardIdentity(StandardNav.GLASS,StandardMotion.DRIFT,"Aurora","Search your space","Offline space",listOf("Space","Collections","Offline","Studio"),300,26,1.05f,6f,.39f)
        "AMOLED Infinity" -> StandardIdentity(StandardNav.MONO,StandardMotion.DIM,"Infinity","Find media","Offline",listOf("Home","Lists","Offline","Setup"),120,0,.88f,2f,.18f)
        "Material Expressive" -> StandardIdentity(StandardNav.EXPRESSIVE,StandardMotion.SPRING,"Discover","Find your next watch","Saved videos",listOf("Discover","Mixes","Saved","Settings"),320,28,1.17f,7f,.32f)
        "DriveDeck Automotive Pro" -> StandardIdentity(StandardNav.COCKPIT,StandardMotion.INSTANT,"DriveDeck","Search media","Local media",listOf("Media","Mixes","Offline","Setup"),0,12,1.35f,9f,.70f)
        else -> StandardIdentity(StandardNav.DESKTOP,StandardMotion.FADE,"Media","Search","Downloads",listOf("Home","Mixes","Downloads","Settings"),180,4,1.09f,5f,.46f)
    }
}
