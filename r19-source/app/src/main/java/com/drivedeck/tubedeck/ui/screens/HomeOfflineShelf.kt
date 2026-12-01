package com.drivedeck.tubedeck.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DownloadForOffline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivedeck.tubedeck.data.model.OfflineMedia
import com.drivedeck.tubedeck.ui.components.tvInputHighlight
import com.drivedeck.tubedeck.ui.theme.*

@Composable
internal fun HomeOfflineShelf(videos: List<OfflineMedia>, onPlay: (OfflineMedia) -> Unit,
    onOpenLibrary: () -> Unit, modifier: Modifier = Modifier, vertical: Boolean = false, listHeight: Dp = 520.dp) {
    val profile = LocalDeckThemeProfile.current
    Surface(modifier.testTag("home_offline_category"), shape = RoundedCornerShape(profile.cornerRadiusDp.dp), color = TubeDeckSurface) {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (vertical) {
                Text("Offline / Downloads", fontWeight = FontWeight.Bold,
                    fontSize = 13.sp, color = TubeDeckTextPrimary, softWrap = true)
                TextButton(onClick = onOpenLibrary, contentPadding = PaddingValues(horizontal = 4.dp)) {
                    Text("All (${videos.size})", fontSize = 11.sp)
                }
            } else Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DownloadForOffline, null, tint = TubeDeckAccentCyan, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(5.dp))
                Text("Offline / Downloads", Modifier.weight(1f), fontWeight = FontWeight.Bold,
                    fontSize = 13.sp, color = TubeDeckTextPrimary, softWrap = true)
                TextButton(onClick = onOpenLibrary, contentPadding = PaddingValues(horizontal = 4.dp)) { Text("All (${videos.size})", fontSize = 11.sp) }
            }
            if (videos.isEmpty()) Text("No offline videos yet", fontSize = 12.sp, color = TubeDeckTextSecondary)
            else if (vertical) {
                LazyColumn(Modifier.fillMaxWidth().height(listHeight), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(videos, key = { it.id }) { media -> OfflineHomeTile(media, { onPlay(media) }, Modifier.fillMaxWidth()) }
                }
            } else LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(videos, key = { it.id }) { media -> OfflineHomeTile(media, { onPlay(media) }, Modifier.width(if (profile.geometry == DeckCardGeometry.CINEMA) 263.dp else if (profile.geometry == DeckCardGeometry.COMPACT) 185.dp else 230.dp)) }
            }
        }
    }
}

@Composable
private fun OfflineHomeTile(media: OfflineMedia, onPlay: () -> Unit, modifier: Modifier) {
    val profile = LocalDeckThemeProfile.current
    val shape = RoundedCornerShape(profile.cornerRadiusDp.dp)
    Surface(modifier.clip(shape).tvInputHighlight(shape).clickable(onClick = onPlay), shape = shape, color = TubeDeckSurfaceVariant) {
        Column(Modifier.padding(5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            OfflineThumbnail(media, Modifier.fillMaxWidth().aspectRatio(deckThumbnailRatio()).clip(shape))
            Text(media.title, fontWeight = FontWeight.Medium, fontSize = DeckVisualPolicy.titleSize(profile).sp, lineHeight = (DeckVisualPolicy.titleSize(profile)+6).sp, color = TubeDeckTextPrimary,
                softWrap = true)
            Text(if (media.autoSaved) "Auto-saved" else "Downloaded", fontSize = 12.sp, color = TubeDeckTextSecondary)
        }
    }
}
