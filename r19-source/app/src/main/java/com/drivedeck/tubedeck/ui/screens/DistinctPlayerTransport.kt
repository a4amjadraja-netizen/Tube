package com.drivedeck.tubedeck.ui.screens

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivedeck.tubedeck.ui.components.tvInputHighlight
import com.drivedeck.tubedeck.ui.theme.*

/** Seventeen individually composed control surfaces. No second decoder or player is created. */
@Composable internal fun DistinctPlayerTransport(
    name:String, playing:Boolean, canPrevious:Boolean, canNext:Boolean, compact:Boolean,
    elapsed:String, total:String, toggle:()->Unit, previous:()->Unit, next:()->Unit,
    backTen:()->Unit, forwardTen:()->Unit, focus:FocusRequester, modifier:Modifier=Modifier
) {
    val accent=TubeDeckAccentCyan
    val view=LocalView.current
    val hapticsEnabled=LocalDeckVisuals.current.haptics
    fun tap(action:()->Unit) {
        if (hapticsEnabled) {
            val feedback = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1)
                HapticFeedbackConstants.KEYBOARD_TAP else HapticFeedbackConstants.VIRTUAL_KEY
            view.performHapticFeedback(feedback)
        }
        action()
    }
    val size=if(compact)44.dp else 52.dp
    val playSize=if(compact)48.dp else 64.dp
    val playIcon=if(playing)Icons.Default.Pause else Icons.Default.PlayArrow
    @Composable fun Skip(before:Boolean, text:Boolean=false) {
        val enabled=if(before)canPrevious else canNext
        val action=if(before)previous else next
        val label=if(before)"Previous video" else "Next video"
        if(text)TextButton(onClick={tap(action)},enabled=enabled,contentPadding=PaddingValues(horizontal=7.dp)){Text(if(before)"PREV" else "NEXT",color=Color.White.copy(alpha=if(enabled)1f else .35f),fontSize=11.sp)}
        else IconButton(onClick={tap(action)},enabled=enabled,modifier=Modifier.size(size)){Icon(if(before)Icons.Default.SkipPrevious else Icons.Default.SkipNext,label,tint=Color.White.copy(alpha=if(enabled)1f else .35f))}
    }
    @Composable fun Jump(before:Boolean) {
        IconButton(onClick={tap(if(before)backTen else forwardTen)},modifier=Modifier.size(size)) {
            Icon(if(before)Icons.Default.Replay10 else Icons.Default.Forward10,if(before)"Back 10 seconds" else "Forward 10 seconds",tint=Color.White)
        }
    }
    @Composable fun Play(radius:Int=50,outline:Boolean=false,ghost:Boolean=false,text:Boolean=false,white:Boolean=false) {
        val shape=if(radius==50)CircleShape else RoundedCornerShape(radius.dp)
        val bg=if(outline || ghost)Color.Black.copy(alpha=if(ghost).28f else .55f) else if(white)Color.White else accent
        val fg=if(outline || ghost)Color.White else bestReadableText(bg)
        Surface(onClick={tap(toggle)},shape=shape,color=bg,modifier=Modifier.focusRequester(focus).size(if(text)playSize+18.dp else playSize,playSize)
            .then(if(outline)Modifier.border(2.dp,Color.White,shape) else Modifier).tvInputHighlight(shape)) {
            Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
                Icon(playIcon,"Play/Pause",tint=fg,modifier=Modifier.size(if(text)22.dp else 31.dp))
                if(text)Text(if(playing)"PAUSE" else "PLAY",color=fg,fontSize=9.sp,fontWeight=FontWeight.Bold)
            }
        }
    }
    @Composable fun Clock(remaining:Boolean=false,mono:Boolean=false) {
        Text(if(remaining)"−"+total else "$elapsed / $total",color=Color.White,fontSize=if(compact)9.sp else 11.sp,fontFamily=if(mono)FontFamily.Monospace else FontFamily.SansSerif,maxLines=1)
    }
    @Composable fun Label(value:String) {Text(value,color=accent,fontSize=9.sp,fontWeight=FontWeight.Bold,maxLines=1)}
    BoxWithConstraints(modifier.testTag("watch_transport_"+name.lowercase(java.util.Locale.ROOT).replace(' ','_')),contentAlignment=Alignment.Center) {
        val wide=maxWidth>=320.dp && !compact
        when(name) {
            "YouTube Classic" -> Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){Skip(true);Play(50,ghost=true);Skip(false)}
            "YouTube Desktop" -> Row(verticalAlignment=Alignment.CenterVertically){Play(0,ghost=true);Skip(false);Clock()}
            "SmartTube TV" -> Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){Skip(true);if(wide)Jump(true);Play(12,text=true,white=true);if(wide)Jump(false);Skip(false)}
            "Netflix Spotlight" -> Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){Jump(true);Play(0,ghost=true);Jump(false)}
            "Plex Library" -> Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Label("PLAY QUEUE");Clock()};Skip(true);Play(6);Skip(false)}
            "Kodi Media Hub" -> Row(Modifier.fillMaxWidth().border(1.dp,accent).padding(3.dp),verticalAlignment=Alignment.CenterVertically){Skip(true);Play(2,text=true);Skip(false);Column(Modifier.weight(1f)){Label("OSD");Clock(mono=true)}}
            "Apple TV Showcase" -> Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(13.dp)){Jump(true);Play(50,white=true);Jump(false)}
            "VLC Minimal" -> Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Play(0,ghost=true);Skip(true);Skip(false);Spacer(Modifier.weight(1f));Clock(mono=true)}
            "Spotify Discovery" -> Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.Center){Skip(true);Play(50,white=true);Skip(false);if(wide)Clock()}
            "Cinema" -> Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(15.dp)){Skip(true,text=true);Play(50,outline=true);Skip(false,text=true)}
            "Glass Midnight" -> Row(Modifier.background(Color.White.copy(alpha=.10f),RoundedCornerShape(30.dp)).padding(horizontal=8.dp),verticalAlignment=Alignment.CenterVertically){Jump(true);Play(24,outline=true);Jump(false)}
            "AMOLED Infinity" -> Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Clock(mono=true);Spacer(Modifier.weight(1f));Play(0,ghost=true);Skip(false)}
            "Material Expressive" -> Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)){Skip(true);Play(24,text=true);Skip(false)}
            "DriveDeck Automotive Pro" -> Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceEvenly){Skip(true,text=true);Play(8,text=true);Skip(false,text=true);if(wide)Clock()}
            "NOVA" -> Row(Modifier.border(1.dp,accent,RoundedCornerShape(5.dp)).padding(5.dp),verticalAlignment=Alignment.CenterVertically){Column{Label("N / PLAY");if(wide)Clock(mono=true)};Play(5,text=true);Skip(false)}
            "AXIS" -> Row(Modifier.fillMaxWidth().background(Color.Black).padding(3.dp),verticalAlignment=Alignment.CenterVertically){Play(2,text=true);if(wide)Jump(true);if(wide)Jump(false);Skip(false);Column(Modifier.weight(1f)){Label("SESSION");Clock(mono=true)}}
            "AURA" -> Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(18.dp)){Jump(true);Play(50,outline=true);Skip(false)}
            else -> Row(verticalAlignment=Alignment.CenterVertically){Skip(true);Play();Skip(false)}
        }
    }
}
