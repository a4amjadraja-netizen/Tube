package com.drivedeck.tubedeck.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import android.content.res.Configuration
import android.net.Uri
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivedeck.tubedeck.ui.theme.*
import com.drivedeck.tubedeck.auth.GoogleAccountProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopNavBar(
    currentUrl: String,
    canGoBack: Boolean,
    canGoForward: Boolean,
    activeDownloadCount: Int,
    blockedAdsCount: Int,
    isAdBlockActive: Boolean,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onHome: () -> Unit,
    onReload: () -> Unit,
    onNavigate: (String) -> Unit,
    onOpenShield: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenOffline: () -> Unit,
    googleAccount: GoogleAccountProfile? = null,
    onGoogleAccountClick: () -> Unit = {},
    recentSearches: List<String> = emptyList(),
    onRemoveRecentSearch: (String) -> Unit = {},
    onClearRecentSearches: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val displayedQuery = remember(currentUrl) {
        runCatching {
            val uri = Uri.parse(currentUrl)
            if (uri.scheme == "https" || uri.scheme == "http") {
                uri.getQueryParameter("search_query")
                    ?: uri.getQueryParameter("q")
                    ?: ""
            } else currentUrl
        }.getOrDefault("")
    }
    var queryText by remember(currentUrl) { mutableStateOf(displayedQuery) }
    val profile = LocalDeckThemeProfile.current
    if(profile.name=="NOVA") {
        val palette=LocalNovaDesign.current.palette
        Row(modifier.fillMaxWidth().background(palette.panel).border(1.dp,palette.line).padding(horizontal=4.dp),verticalAlignment=Alignment.CenterVertically) {
            IconButton(onClick=onBack,enabled=canGoBack){Icon(Icons.AutoMirrored.Filled.ArrowBack,"Back",tint=palette.text)}
            SearchAssistField(queryText,{queryText=it},onNavigate,recentSearches,onRemoveRecentSearch,onClearRecentSearches,placeholder="N / Command search",modifier=Modifier.weight(1f))
            IconButton(onClick=onReload){Icon(Icons.Default.Refresh,"Reload",tint=palette.action)}
            Box {
                var more by remember { mutableStateOf(false) }
                IconButton(onClick={more=true}){Icon(Icons.Default.MoreVert,"Browser commands",tint=palette.action)}
                DropdownMenu(expanded=more,onDismissRequest={more=false}) {
                    listOf("Home" to onHome,"Forward" to onForward,"Downloads" to onOpenDownloads,"Offline" to onOpenOffline,"Settings" to onOpenSettings,"Protection" to onOpenShield).forEach { (label,action)->DropdownMenuItem(text={Text(label)},enabled=label!="Forward" || canGoForward,onClick={more=false;action()}) }
                    DropdownMenuItem(text={Text("Account")},onClick={more=false;onGoogleAccountClick()})
                }
            }
        }
        return
    }
    Surface(modifier = modifier.fillMaxWidth(), color = TubeDeckSurface, tonalElevation = if (LocalDeckVisuals.current.performance == "Performance" || profile.surfaceStyle == DeckSurfaceStyle.OLED) 0.dp else 2.dp) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp)) {
            val inline = landscape && maxWidth >= 720.dp
            Row(Modifier.fillMaxWidth().heightIn(min = profile.toolbarHeightDp.coerceIn(44,56).dp), verticalAlignment = Alignment.CenterVertically) {
                if (landscape) IconButton(onClick = onHome) { Icon(Icons.Default.Home, "Home", tint = TubeDeckTextPrimary) }
                IconButton(onClick = onBack, enabled = canGoBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = TubeDeckTextPrimary) }
                if (!landscape || inline) IconButton(onClick = onForward, enabled = canGoForward) { Icon(Icons.AutoMirrored.Filled.ArrowForward, "Forward", tint = TubeDeckTextPrimary) }
                if (!inline) Spacer(Modifier.weight(1f))
                SearchAssistField(queryText, { queryText = it }, onNavigate, recentSearches,
                    onRemoveRecentSearch, onClearRecentSearches, placeholder = "Search YouTube or enter URL",
                    iconOnly = !inline, modifier = if (inline) Modifier.weight(1f) else Modifier.size(48.dp))
                IconButton(onClick = onReload) { Icon(Icons.Default.Refresh, "Reload", tint = TubeDeckTextPrimary) }
                if (landscape) IconButton(onClick = onOpenSettings) { Icon(Icons.Default.Tune, "Settings", tint = TubeDeckTextPrimary) }
                else GoogleAccountButton(account = googleAccount, onClick = onGoogleAccountClick, showLabelWhenSignedOut = false)
            }
        }
    }
}
