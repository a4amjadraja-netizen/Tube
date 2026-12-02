package com.drivedeck.tubedeck.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.snap
import androidx.compose.runtime.getValue
import com.drivedeck.tubedeck.ui.theme.LocalDeckVisuals
import com.drivedeck.tubedeck.ui.theme.LocalDeckThemeProfile
import com.drivedeck.tubedeck.ui.theme.DeckSurfaceStyle
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.drivedeck.tubedeck.ui.theme.TubeDeckAccentAmber
import com.drivedeck.tubedeck.ui.theme.TubeDeckAccentCyan
import com.drivedeck.tubedeck.ui.theme.TubeDeckAccentMint

@Composable
fun GlobalProgressBar(
    isVisible: Boolean,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val motion = LocalDeckVisuals.current.motion
    val profile = LocalDeckThemeProfile.current
    val detail=com.drivedeck.tubedeck.ui.theme.InterfaceDetails.of(profile.name)
    val animated by animateFloatAsState(progress.coerceIn(0f,1f), animationSpec = if(motion) tween(240) else snap(), label = "global progress")
    AnimatedVisibility(
        visible = isVisible,
        enter = if(motion) fadeIn() else EnterTransition.None,
        exit = if(motion) fadeOut() else ExitTransition.None
    ) {
        val gradient = Brush.horizontalGradient(
            colors = if (profile.surfaceStyle == DeckSurfaceStyle.PLAIN || profile.surfaceStyle == DeckSurfaceStyle.OLED || !motion) listOf(TubeDeckAccentCyan, TubeDeckAccentCyan) else listOf(
                TubeDeckAccentCyan,
                TubeDeckAccentMint,
                TubeDeckAccentAmber,
                TubeDeckAccentCyan
            )
        )
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(detail.progressHeight.dp)
                .background(TubeDeckAccentCyan.copy(alpha = 0.2f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = animated.coerceIn(0.05f, 1f))
                    .height(detail.progressHeight.dp)
                    .background(gradient)
            )
        }
    }
}
