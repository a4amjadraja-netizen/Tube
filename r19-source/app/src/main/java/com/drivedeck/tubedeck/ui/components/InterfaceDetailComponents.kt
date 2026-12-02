package com.drivedeck.tubedeck.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivedeck.tubedeck.ui.theme.*

@Composable fun InterfaceSectionHeader(title:String,icon:ImageVector,onClose:()->Unit,modifier:Modifier=Modifier,action:(@Composable ()->Unit)?=null) {
    val profile=LocalDeckThemeProfile.current
    val detail=InterfaceDetails.of(profile.name)
    val gap=detail.spacing.dp
    val shape=RoundedCornerShape(detail.radius.dp)
    @Composable fun Close(){IconButton(onClick=onClose,modifier=Modifier.size(48.dp)){Icon(Icons.Default.Close,"Close",tint=TubeDeckTextPrimary)}}
    @Composable fun Heading(m:Modifier=Modifier){Text(title,modifier=m,fontFamily=profile.fontFamily,fontSize=(if(detail.header==DetailHeader.EDITORIAL)22 else 17).sp,fontWeight=FontWeight.Bold,color=TubeDeckTextPrimary,maxLines=2,overflow=TextOverflow.Ellipsis)}
    Surface(modifier.fillMaxWidth().semantics { contentDescription="Screen: "+title },color=TubeDeckSurface,shape=shape) {
        when(detail.header) {
            DetailHeader.INLINE -> Row(Modifier.padding(horizontal=gap),verticalAlignment=Alignment.CenterVertically){Icon(icon,null,tint=TubeDeckActionText);Spacer(Modifier.width(6.dp));Heading(Modifier.weight(1f));action?.invoke();Close()}
            DetailHeader.INDEX -> Row(Modifier.padding(horizontal=gap),verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(4.dp,32.dp).background(TubeDeckActionText));Spacer(Modifier.width(8.dp));Column(Modifier.weight(1f)){Text(profile.name.uppercase(),fontSize=9.sp,color=TubeDeckActionText,maxLines=1);Heading()};action?.invoke();Close()}
            DetailHeader.EDITORIAL -> Row(Modifier.padding(horizontal=gap),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Heading();Box(Modifier.width(38.dp).height(2.dp).background(TubeDeckActionText))};action?.invoke();Close()}
            DetailHeader.CENTERED -> Row(Modifier.padding(horizontal=gap),verticalAlignment=Alignment.CenterVertically){Icon(icon,null,tint=TubeDeckActionText,modifier=Modifier.size(28.dp));Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally){Heading()};action?.invoke();Close()}
        }
    }
}
@Composable fun InterfaceToggle(label:String,checked:Boolean,onCheckedChange:(Boolean)->Unit) {
    val profile=LocalDeckThemeProfile.current
    val detail=InterfaceDetails.of(profile.name)
    Row(Modifier.fillMaxWidth().heightIn(min=48.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)) {
        Text(label,modifier=Modifier.weight(1f),fontFamily=profile.fontFamily,fontSize=(14f*detail.typeScale).sp,color=TubeDeckTextPrimary)
        when(detail.toggle) {
            DetailToggle.SWITCH -> Switch(checked,onCheckedChange,colors=SwitchDefaults.colors(checkedTrackColor=TubeDeckAccentCyan))
            DetailToggle.CHECKBOX -> Checkbox(checked,onCheckedChange)
            DetailToggle.CHOICES -> Row(horizontalArrangement=Arrangement.spacedBy(3.dp)) {
                listOf(false,true).forEach { value -> FilterChip(selected=checked==value,onClick={onCheckedChange(value)},label={Text(if(value)"On" else "Off")}) }
            }
        }
    }
}
@Composable fun InterfaceEmptyState(message:String,modifier:Modifier=Modifier,action:(@Composable ()->Unit)?=null) {
    val detail=InterfaceDetails.of(LocalDeckThemeProfile.current.name)
    val shape=RoundedCornerShape(detail.radius.dp)
    Column(modifier.fillMaxWidth().padding(detail.spacing.dp).then(if(detail.header==DetailHeader.INDEX)Modifier.border(1.dp,TubeDeckBorder,shape) else Modifier).padding(detail.spacing.dp),
        horizontalAlignment=if(detail.header==DetailHeader.EDITORIAL || detail.header==DetailHeader.INDEX)Alignment.Start else Alignment.CenterHorizontally,
        verticalArrangement=Arrangement.spacedBy(8.dp)) {
        if(detail.loading!=LoadingComposition.LINE)Box(Modifier.width(if(detail.loading==LoadingComposition.ROW)64.dp else 32.dp).height(4.dp).background(TubeDeckActionText,shape))
        Text(message,color=TubeDeckTextSecondary,fontSize=(14f*detail.typeScale).sp,fontFamily=LocalDeckThemeProfile.current.fontFamily)
        action?.invoke()
    }
}
