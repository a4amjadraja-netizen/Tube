package com.drivedeck.tubedeck.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.drivedeck.tubedeck.ui.theme.*

/** Only shown while the initial feed is loading. No network or decoder work. */
@Composable
fun DeckLoadingCard(modifier: Modifier = Modifier) {
    val profile = LocalDeckThemeProfile.current
    val motion = LocalDeckVisuals.current.motion
    val opacity = if (motion) {
        val transition = rememberInfiniteTransition(label = "loading")
        val value by transition.animateFloat(
            initialValue = .48f, targetValue = .92f,
            animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "loading opacity")
        value
    } else .75f
    val detail=InterfaceDetails.of(profile.name)
    val shape = RoundedCornerShape(detail.radius.dp)
    @Composable fun Line(f:Float=1f,h:Int=10) { Box(Modifier.fillMaxWidth(f).height(h.dp).clip(shape).background(TubeDeckSurfaceHighlight)) }
    @Composable fun Poster(m:Modifier=Modifier) {Box(m.aspectRatio(16f/9f).clip(shape).background(TubeDeckSurfaceHighlight))}
    Column(modifier.alpha(opacity),verticalArrangement=Arrangement.spacedBy(detail.spacing.coerceIn(4,12).dp)) {
        when(detail.loading) {
            LoadingComposition.POSTER -> {Poster(Modifier.fillMaxWidth());Line(.9f,12);Line(.6f)}
            LoadingComposition.ROW -> Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){Poster(Modifier.width(92.dp));Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(6.dp)){Line(.95f,12);Line(.7f);Line(.4f)}}
            LoadingComposition.GRID -> {Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){repeat(2){Poster(Modifier.weight(1f))}};Line(.72f,12)}
            LoadingComposition.LINE -> {repeat(3){Line(if(it==2).56f else .94f,if(it==0)14 else 8)}}
            LoadingComposition.FEATURE -> {Poster(Modifier.fillMaxWidth(.85f));Line(.42f,16);Line(.75f)}
        }
    }
}
