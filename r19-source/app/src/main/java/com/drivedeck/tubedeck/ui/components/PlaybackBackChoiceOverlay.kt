package com.drivedeck.tubedeck.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.snap
import com.drivedeck.tubedeck.ui.theme.LocalDeckVisuals
import com.drivedeck.tubedeck.ui.theme.LocalDeckThemeProfile
import com.drivedeck.tubedeck.ui.theme.TubeDeckSurface
import com.drivedeck.tubedeck.ui.theme.TubeDeckTextPrimary
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivedeck.tubedeck.ui.theme.TubeDeckAccentCyan
import com.drivedeck.tubedeck.ui.theme.TubeDeckAccentMint
import com.drivedeck.tubedeck.ui.theme.TubeDeckError
import kotlinx.coroutines.delay

@Composable
fun PlaybackBackChoiceOverlay(
    onCloseVideo: () -> Unit,
    onAudioOnly: () -> Unit,
    onPictureInPicture: () -> Unit,
    onTimeout: () -> Unit,
    pipLabel: String = "PiP",
    modifier: Modifier = Modifier
) {
    val detail=com.drivedeck.tubedeck.ui.theme.InterfaceDetails.of(LocalDeckThemeProfile.current.name)
    val tvNavigation = isTvLikeNavigationDevice(LocalContext.current)
    val closeFocusRequester = remember { FocusRequester() }
    var visible by remember { mutableStateOf(true) }
    LaunchedEffect(tvNavigation) {
        if (tvNavigation) {
            delay(120)
            runCatching { closeFocusRequester.requestFocus() }
        }
    }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (LocalDeckVisuals.current.motion) tween(durationMillis = detail.motionMs) else snap(),
        label = "playback_choice_alpha"
    )

    LaunchedEffect(tvNavigation) {
        // Never dismiss the TV exit menu before a remote user can choose an action.
        if (!tvNavigation) {
            delay(4_500L)
            visible = false
            delay(300L)
            onTimeout()
        }
    }

    Surface(
        modifier = modifier
            .alpha(alpha)
            .navigationBarsPadding()
            .imePadding()
            .padding(start = 10.dp, end = 10.dp, bottom = 12.dp),
        shape = RoundedCornerShape(detail.radius.dp),
        color = TubeDeckSurface,
        contentColor = TubeDeckTextPrimary,
        tonalElevation = 6.dp
    ) {
        Row(
            modifier = Modifier.background(Color.Transparent).padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            @Composable fun CloseAction() {
            OutlinedButton(
                onClick = onCloseVideo,
                modifier = Modifier.focusRequester(closeFocusRequester).tvInputHighlight(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TubeDeckError)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close")
                Spacer(Modifier.width(3.dp))
                Text("Close", fontSize = 10.5.sp)
            }
            }
            @Composable fun AudioAction() {
            OutlinedButton(
                onClick = onAudioOnly,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TubeDeckAccentCyan)
            ) {
                Icon(Icons.Default.Headphones, contentDescription = "Audio")
                Spacer(Modifier.width(3.dp))
                Text("Audio", fontSize = 10.5.sp)
            }
            }
            @Composable fun PipAction() {
            OutlinedButton(
                onClick = onPictureInPicture,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TubeDeckAccentMint)
            ) {
                Icon(Icons.Default.PictureInPictureAlt, contentDescription = pipLabel)
                Spacer(Modifier.width(3.dp))
                Text(pipLabel, fontSize = 10.5.sp)
            }
            }
            when(detail.exit) {
                com.drivedeck.tubedeck.ui.theme.ExitArrangement.CLOSE_FIRST -> {CloseAction();AudioAction();PipAction()}
                com.drivedeck.tubedeck.ui.theme.ExitArrangement.AUDIO_FIRST -> {AudioAction();CloseAction();PipAction()}
                com.drivedeck.tubedeck.ui.theme.ExitArrangement.PIP_FIRST -> {PipAction();CloseAction();AudioAction()}
            }
        }
    }
}
