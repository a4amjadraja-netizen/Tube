package com.drivedeck.tubedeck.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivedeck.tubedeck.ActiveScreen
import com.drivedeck.tubedeck.ui.theme.*

@Composable internal fun IndependentDock(mode:String,current:ActiveScreen,count:Int,navigate:(ActiveScreen)->Unit,vertical:Boolean,modifier:Modifier=Modifier) {
    val axis=mode=="AXIS"
    val profile=LocalDeckThemeProfile.current
    val destinations=listOf(ActiveScreen.HOME,ActiveScreen.MIXES,ActiveScreen.DOWNLOADS,ActiveScreen.SETTINGS)
    val labels=if(axis)listOf("Media","Queue","Files","Setup") else listOf("Explore","Mixes","Library","Profile")
    val icons=listOf(Icons.Default.Home,Icons.Default.QueueMusic,Icons.Default.Download,Icons.Default.Settings)
    @Composable fun Destination(i:Int,m:Modifier) {
        val selected=current==destinations[i] || (i==2 && current==ActiveScreen.OFFLINE_VAULT)
        val shape=RoundedCornerShape(if(axis)2.dp else 22.dp)
        val bg=if(selected)TubeDeckAccentCyan else TubeDeckSurface
        val fg=if(selected)bestReadableText(bg) else TubeDeckTextPrimary
        Column(m.clip(shape).background(bg).tvInputHighlight().clickable{navigate(destinations[i])}.semantics { contentDescription="Navigate to "+destinations[i].name.lowercase(java.util.Locale.ROOT) }.heightIn(min=48.dp).padding(5.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
            Icon(icons[i],labels[i],tint=fg,modifier=Modifier.size(if(axis)25.dp else 21.dp))
            Text(labels[i]+if(i==2 && count>0)" "+count else "",color=fg,fontWeight=if(selected)FontWeight.Bold else FontWeight.Normal,fontSize=10.sp,maxLines=1)
        }
    }
    if(vertical) Column(modifier.width(profile.navigationRailWidthDp.dp).fillMaxHeight().background(TubeDeckBackground).border(1.dp,TubeDeckBorder).verticalScroll(rememberScrollState()).padding(4.dp).testTag(if(axis)"axis_command_rail" else "aura_side_dock"),verticalArrangement=Arrangement.spacedBy(5.dp),horizontalAlignment=Alignment.CenterHorizontally) {
        Text(mode,fontWeight=FontWeight.Bold,color=TubeDeckActionText,fontSize=12.sp)
        destinations.indices.forEach{Destination(it,Modifier.fillMaxWidth())}
    } else Box(modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal=if(axis)3.dp else 12.dp,vertical=4.dp).testTag(if(axis)"axis_command_strip" else "aura_floating_dock")) {
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(if(axis)2.dp else 30.dp)).background(TubeDeckSurface).border(1.dp,TubeDeckBorder,RoundedCornerShape(if(axis)2.dp else 30.dp)).padding(4.dp),horizontalArrangement=Arrangement.spacedBy(4.dp)) {
            destinations.indices.forEach { Destination(it,Modifier.weight(if(!axis && current==destinations[it])1.25f else 1f)) }
        }
    }
}
