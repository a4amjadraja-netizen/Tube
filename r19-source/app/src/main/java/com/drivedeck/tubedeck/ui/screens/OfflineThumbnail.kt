package com.drivedeck.tubedeck.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.SubcomposeAsyncImage
import com.drivedeck.tubedeck.data.model.OfflineMedia
import com.drivedeck.tubedeck.data.repository.OfflineThumbnailStore
import com.drivedeck.tubedeck.ui.theme.TubeDeckSurfaceHighlight
import com.drivedeck.tubedeck.ui.theme.TubeDeckTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
internal fun OfflineThumbnail(media: OfflineMedia, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val result by produceState<Pair<Boolean, File?>>(false to null, media.id, media.mediaUri, media.fileSizeBytes, media.downloadDate) {
        value = false to null
        value = true to withContext(Dispatchers.IO) {
            OfflineThumbnailStore.preview(context, media)
        }
    }
    Box(modifier = modifier.background(TubeDeckSurfaceHighlight),
        contentAlignment = Alignment.Center) {
        val fallback: @Composable () -> Unit = {
            Icon(if (media.isAudioOnly) Icons.Default.MusicNote else Icons.Default.PlayCircleOutline,
                contentDescription = if (media.isAudioOnly) "Audio download" else "Video preview",
                tint = TubeDeckTextSecondary,
                modifier = Modifier.fillMaxSize(0.42f))
        }
        if (!result.first || media.isAudioOnly) {
            fallback()
        } else {
            SubcomposeAsyncImage(
                model = result.second ?: media.thumbnailUrl.takeIf { it.isNotBlank() },
                contentDescription = "Thumbnail for ${media.title}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = { fallback() },
                error = { fallback() }
            )
        }
    }
}
