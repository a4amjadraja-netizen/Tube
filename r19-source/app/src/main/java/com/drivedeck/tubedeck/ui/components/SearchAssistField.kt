package com.drivedeck.tubedeck.ui.components

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.view.KeyEvent as AndroidKeyEvent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.semantics.Role
import com.drivedeck.tubedeck.data.repository.SearchAssistPolicy
import com.drivedeck.tubedeck.data.repository.YoutubeSearchSuggestions
import com.drivedeck.tubedeck.ui.theme.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive

/** A non-editable header entry opens an isolated, inset-aware search page.
 *  Drafts never mutate the previous screen until explicitly submitted. */
@Composable
fun SearchAssistField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    recentSearches: List<String>,
    onRemoveRecentSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    placeholder: String = "Search YouTube",
    autoFocus: Boolean = false,
    modifier: Modifier = Modifier,
    onCancel: () -> Unit = {},
    iconOnly: Boolean = false
) {
    var open by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf(query) }
    fun begin() { draft = query; open = true }
    LaunchedEffect(autoFocus) { if (autoFocus && !open) begin() }
    val context = LocalContext.current
    val tvMode = remember(context) { isTvLikeNavigationDevice(context) }
    val profile = LocalDeckThemeProfile.current
    val identity=StandardIdentities.of(profile.name)
    val effectivePlaceholder=if(profile.name=="NOVA" || profile.name=="YouTube Classic" || query.isNotBlank())placeholder else identity.search
    val textSize = (SearchLayoutPolicy.textSizeSp(tvMode || profile.surfaceStyle == DeckSurfaceStyle.AUTOMOTIVE) * when(identity.nav){ StandardNav.TEXT_MENU,StandardNav.MONO -> .90f; StandardNav.TV,StandardNav.COCKPIT -> 1.08f; else -> 1f }).sp
    val searchStyle = TextStyle(fontFamily = profile.fontFamily,
        fontWeight = if(identity.nav in setOf(StandardNav.TV,StandardNav.COCKPIT,StandardNav.EXPRESSIVE)) FontWeight.Medium else FontWeight.Normal, fontSize = textSize, lineHeight = (if (tvMode) 24 else 22).sp,
        letterSpacing = 0.sp)
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        if (iconOnly || !SearchLayoutPolicy.showHeaderField(maxWidth.value.toInt())) {
            IconButton(onClick = { begin() }, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Default.Search, "Open search", tint = TubeDeckTextPrimary, modifier = Modifier.size(24.dp))
            }
        } else {
            val shape = RoundedCornerShape(when(identity.nav){StandardNav.MARQUEE,StandardNav.DIRECTORY,StandardNav.TEXT_MENU,StandardNav.MONO->0.dp;StandardNav.SHOWCASE,StandardNav.GLASS->28.dp;else->DeckVisualPolicy.searchRadius(profile).dp})
            Box(Modifier.widthIn(max = 640.dp).fillMaxWidth().heightIn(min = 48.dp)
                .clickable(role = Role.Button, onClick = { begin() }), contentAlignment = Alignment.Center) {
                Row(Modifier.fillMaxWidth().heightIn(min = 40.dp).background(TubeDeckSurfaceVariant, shape)
                    .border(1.dp, if(identity.nav in setOf(StandardNav.COCKPIT,StandardNav.DIRECTORY,StandardNav.CATALOG)) TubeDeckActionText.copy(alpha=.65f) else TubeDeckSurfaceVariant, shape).padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    if(identity.nav in setOf(StandardNav.DESKTOP,StandardNav.CATALOG,StandardNav.COCKPIT,StandardNav.DIRECTORY)) { Icon(Icons.Default.Search,"Search",tint=TubeDeckActionText,modifier=Modifier.size(20.dp));Spacer(Modifier.width(8.dp)) }
                    Text(query.ifBlank { effectivePlaceholder }, style = searchStyle,
                        color = if (query.isBlank()) TubeDeckTextSecondary else TubeDeckTextPrimary,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Default.Search, "Open search", tint = TubeDeckTextPrimary, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
    if (open) {
        Dialog(onDismissRequest = { open = false; onCancel() }, properties = DialogProperties(
            usePlatformDefaultWidth = false, decorFitsSystemWindows = false,
            dismissOnBackPress = true, dismissOnClickOutside = false
        )) {
            SearchWorkspace(draft, { draft = it }, { value ->
                open = false
                onQueryChange(value)
                onSearch(value)
            }, { open = false; onCancel() }, recentSearches, onRemoveRecentSearch,
                onClearRecentSearches, effectivePlaceholder, tvMode, searchStyle)
        }
    }
}

@Composable
private fun SearchWorkspace(
    query: String, onQueryChange: (String) -> Unit, onSearch: (String) -> Unit,
    onCancel: () -> Unit, recentSearches: List<String>, onRemoveRecentSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit, placeholder: String, tvMode: Boolean, searchStyle: TextStyle
) {
    val context = LocalContext.current
    val profile = LocalDeckThemeProfile.current
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val viewport = DeckVisualPolicy.viewport(configuration.screenWidthDp, configuration.screenHeightDp, tvMode, profile.surfaceStyle == DeckSurfaceStyle.AUTOMOTIVE)
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val requester = remember { FocusRequester() }
    var activeIndex by remember { mutableIntStateOf(-1) }
    val clean = SearchAssistPolicy.clean(query)
    var remote by remember { mutableStateOf(emptyList<String>()) }
    var remoteQuery by remember { mutableStateOf("") }
    val choices = SearchAssistPolicy.merge(clean, recentSearches, if (remoteQuery == clean) remote else emptyList())
    val listState = rememberLazyListState()
    fun submit(term: String) {
        val value = SearchAssistPolicy.clean(term)
        if (value.isBlank()) return
        keyboard?.hide()
        focusManager.clearFocus(force = true)
        onSearch(value)
    }
    fun refine(term: String) {
        onQueryChange(term)
        activeIndex = -1
        requester.requestFocus()
        if (!tvMode) keyboard?.show()
    }
    val latestSubmit by rememberUpdatedState<(String) -> Unit>({ submit(it) })
    val voice = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.let(latestSubmit)
        }
    }
    fun startVoice() {
        keyboard?.hide()
        try {
            voice.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Search YouTube")
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            })
        } catch (_: Exception) {
            Toast.makeText(context, "Voice search is unavailable on this device", Toast.LENGTH_SHORT).show()
        }
    }
    LaunchedEffect(Unit) {
        // Wait for the separate window to become focusable before requesting the IME.
        withFrameNanos { }
        requester.requestFocus()
        if (!tvMode) keyboard?.show()
    }
    LaunchedEffect(clean) {
        activeIndex = -1
        remote = emptyList(); remoteQuery = ""
        if (clean.isNotBlank() && !SearchAssistPolicy.isUrl(clean)) {
            delay(250L)
            try {
                val fetched = YoutubeSearchSuggestions.fetch(clean)
                ensureActive()
                remoteQuery = clean; remote = fetched
            } catch (cancel: CancellationException) { throw cancel }
            catch (_: Exception) { /* Local history remains available. */ }
        }
    }
    LaunchedEffect(activeIndex, choices) {
        if (activeIndex in choices.indices) listState.scrollToItem(activeIndex)
        else if (activeIndex == -1 && choices.isNotEmpty()) listState.scrollToItem(0)
    }
    Surface(Modifier.fillMaxSize(), color = TubeDeckBackground) {
        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).imePadding(),
            contentAlignment = Alignment.TopCenter) {
            BoxWithConstraints(Modifier.widthIn(max = DeckVisualPolicy.searchWidth(viewport).dp).fillMaxWidth().fillMaxHeight()) {
              val wide = SearchLayoutPolicy.showWorkspaceVoice(maxWidth.value.toInt())
              val showClear = SearchLayoutPolicy.showWorkspaceClear(maxWidth.value.toInt())
              Column(Modifier.fillMaxSize()) {
                if(profile.name !in setOf("YouTube Classic","YouTube Desktop","NOVA") && configuration.screenHeightDp>=480) Text(StandardIdentities.of(profile.name).title.uppercase(),fontFamily=profile.fontFamily,fontSize=12.sp,letterSpacing=1.sp,color=TubeDeckActionText,modifier=Modifier.padding(horizontal=16.dp,vertical=7.dp))
                Box(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { keyboard?.hide(); onCancel() }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Default.ArrowBack, "Back from search", tint = TubeDeckTextPrimary, modifier = Modifier.size(24.dp))
                        }
                        val shape = RoundedCornerShape(DeckVisualPolicy.searchRadius(LocalDeckThemeProfile.current).dp)
                        Row(Modifier.weight(1f).heightIn(min = 48.dp).background(TubeDeckSurfaceVariant, shape),
                            verticalAlignment = Alignment.CenterVertically) {
                            BasicTextField(value = query, onValueChange = { onQueryChange(it); activeIndex = -1 },
                                singleLine = true, textStyle = searchStyle.copy(color = TubeDeckTextPrimary),
                                cursorBrush = SolidColor(TubeDeckTextPrimary),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { submit(query) }),
                                modifier = Modifier.weight(1f).padding(start = 12.dp, top = 8.dp, bottom = 8.dp).focusRequester(requester)
                                    .onPreviewKeyEvent { event ->
                                        if (event.type != KeyEventType.KeyDown) false
                                        else when (event.nativeKeyEvent.keyCode) {
                                            AndroidKeyEvent.KEYCODE_DPAD_DOWN -> if (choices.isNotEmpty()) { activeIndex = (activeIndex + 1).coerceAtMost(choices.lastIndex); true } else false
                                            AndroidKeyEvent.KEYCODE_DPAD_UP -> if (activeIndex >= 0) { activeIndex--; true } else false
                                            AndroidKeyEvent.KEYCODE_ENTER, AndroidKeyEvent.KEYCODE_DPAD_CENTER -> if (activeIndex in choices.indices) { submit(choices[activeIndex]); true }
                                                else if (event.nativeKeyEvent.keyCode == AndroidKeyEvent.KEYCODE_ENTER && query.isNotBlank()) { submit(query); true } else false
                                            else -> false
                                        }
                                    },
                                decorationBox = { inner -> Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                                    if (query.isEmpty()) Text(placeholder, style = searchStyle, color = TubeDeckTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    inner()
                                } })
                            if (showClear && query.isNotEmpty()) IconButton(onClick = { refine("") }, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Default.Close, "Clear search text", tint = TubeDeckTextPrimary, modifier = Modifier.size(22.dp))
                            }
                            IconButton(onClick = { submit(query) }, enabled = clean.isNotBlank(), modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Default.Search, "Search", tint = TubeDeckTextPrimary, modifier = Modifier.size(24.dp))
                            }
                        }
                        if (wide) IconButton(onClick = { startVoice() }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Default.Mic, "Voice search", tint = TubeDeckTextPrimary, modifier = Modifier.size(24.dp))
                        }
                    }
                }
                // Normal layout below the header, not a popup obscuring content or controls.
                LazyColumn(state = listState, modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 4.dp)) {
                    itemsIndexed(choices, key = { _, term -> term }) { index, term ->
                        val recent = recentSearches.any { it.equals(term, ignoreCase = true) }
                        Row(Modifier.fillMaxWidth().background(if (index == activeIndex) TubeDeckSurfaceVariant else TubeDeckBackground)
                            .heightIn(min = 52.dp).clickable { submit(term) }.padding(start = 16.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Icon(if (recent) Icons.Default.History else Icons.Default.Search, null, tint = TubeDeckTextSecondary, modifier = Modifier.size(22.dp))
                            Text(term, style = searchStyle, color = TubeDeckTextPrimary, modifier = Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 8.dp))
                            IconButton(onClick = { if (recent) onRemoveRecentSearch(term) else refine(term) }, modifier = Modifier.size(48.dp)) {
                                Icon(if (recent) Icons.Default.Close else Icons.Default.ArrowUpward, if (recent) "Remove recent search: $term" else "Edit suggestion: $term", tint = TubeDeckTextSecondary, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                    if (recentSearches.isNotEmpty()) item {
                        TextButton(onClick = onClearRecentSearches, modifier = Modifier.padding(horizontal = 16.dp)) {
                            Text("Clear search history", style = searchStyle.copy(fontSize = 14.sp, lineHeight = 20.sp))
                        }
                    }
                    if (!wide) item {
                        TextButton(onClick = { startVoice() }, modifier = Modifier.padding(horizontal = 16.dp)) { Text("Voice search", style = searchStyle) }
                    }
                    if (!showClear && query.isNotEmpty()) item {
                        TextButton(onClick = { refine("") }, modifier = Modifier.padding(horizontal = 16.dp)) { Text("Clear search text", style = searchStyle) }
                    }
                }
              }
            }
        }
    }
}
