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
    val shape = RoundedCornerShape(profile.cornerRadiusDp.dp)
    Column(modifier.alpha(opacity), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(shape).background(TubeDeckSurfaceHighlight))
        Box(Modifier.fillMaxWidth(.9f).height(12.dp).clip(RoundedCornerShape(4.dp)).background(TubeDeckSurfaceHighlight))
        Box(Modifier.fillMaxWidth(.6f).height(10.dp).clip(RoundedCornerShape(4.dp)).background(TubeDeckSurfaceVariant))
    }
}
