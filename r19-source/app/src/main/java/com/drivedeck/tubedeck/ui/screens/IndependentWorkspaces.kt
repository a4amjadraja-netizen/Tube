package com.drivedeck.tubedeck.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.drivedeck.tubedeck.auth.GoogleAccountProfile
import com.drivedeck.tubedeck.data.model.HomeVideo
import com.drivedeck.tubedeck.data.model.OfflineMedia
import com.drivedeck.tubedeck.ui.components.GoogleAccountButton
import com.drivedeck.tubedeck.ui.components.SearchAssistField
import com.drivedeck.tubedeck.ui.components.tvInputHighlight
import com.drivedeck.tubedeck.ui.theme.*

/** Two separate home compositions. All actions use the existing repository and playback host. */
@Composable
internal fun IndependentWorkspace(
    mode: String, query: String, onQuery: (String)->Unit, onSearch: (String)->Unit, recent: List<String>,
    removeRecent:(String)->Unit, clearRecent:()->Unit, account: GoogleAccountProfile?, onAccount:()->Unit,
    history: List<HomeVideo>, recommended: List<HomeVideo>, trending: List<HomeVideo>, live: List<HomeVideo>,
    resultQuery: String, results: List<HomeVideo>, resultStatus: String, clearResults:()->Unit,
    moreResults:Boolean, loadResults:()->Unit, openWeb:(String)->Unit,
    offline:List<OfflineMedia>, playOffline:(OfflineMedia)->Unit, openDownloads:()->Unit,
    play:(HomeVideo)->Unit, refresh:()->Unit, clearHistory:()->Unit, loadFeed:(String)->Unit,
    loading:Set<String>, exhausted:Set<String>, modifier:Modifier = Modifier
) {
    val axis = mode == "AXIS"
    val intensity = LocalIndependentIntensity.current
    val profile = LocalDeckThemeProfile.current
    val gap = profile.contentGapDp.dp
    val shape = RoundedCornerShape(profile.cornerRadiusDp.dp)
    val feeds = remember(history,recommended,trending,live) {
        listOf("Relevant" to recommended,"History" to history,"Trending" to trending,"Live" to live)
    }
    var listView by rememberSaveable("r23-list-default",mode) { mutableStateOf(true) }
    var selected by rememberSaveable(mode) { mutableStateOf("Relevant") }
    var searchOpen by rememberSaveable(mode) { mutableStateOf(false) }
    val searching = resultQuery.isNotBlank()
    val videos = if(searching) results else feeds.firstOrNull { it.first == selected }?.second.orEmpty()
    val spotlight = remember(recommended,history,trending,live) {
        recommended.firstOrNull() ?: history.firstOrNull() ?: trending.firstOrNull() ?: live.firstOrNull()
    }
    @Composable fun ViewToggle() { IconButton(onClick={listView=!listView}) { Icon(if(listView)Icons.Default.GridView else Icons.Default.ViewList,if(listView)"Switch to tiles" else "Switch to list") } }
    @Composable fun Search() {
        SearchAssistField(query=query,onQueryChange=onQuery,onSearch=onSearch,recentSearches=recent,
            onRemoveRecentSearch=removeRecent,onClearRecentSearches=clearRecent,
            placeholder=if(axis)"Find video / paste link" else "Find your next story",
            modifier=Modifier.fillMaxWidth())
    }
    @Composable fun FeedButtons(vertical:Boolean) {
        if(vertical) Column(verticalArrangement=Arrangement.spacedBy(4.dp)) {
            feeds.forEach { (name,items) ->
                TextButton(onClick={selected=name; if(searching)clearResults()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)) {
                    Text(name.uppercase()+"  "+items.size,color=if(selected==name)TubeDeckActionText else TubeDeckTextPrimary)
                }
            }
        } else Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
            feeds.forEach { (name,_) -> FilterChip(selected=selected==name && !searching,onClick={selected=name;if(searching)clearResults()},label={Text(name)}) }
        }
    }
    @Composable fun Footer() {
        if(searching) {
            if(moreResults) OutlinedButton(onClick=loadResults,modifier=Modifier.fillMaxWidth()){Text("More results")}
            TextButton(onClick={openWeb(resultQuery)}){Text("Open web results")}
        } else if(selected!="Live" && selected !in exhausted) {
            OutlinedButton(onClick={loadFeed(selected)},enabled=selected !in loading,modifier=Modifier.fillMaxWidth()){Text(if(selected in loading)"Loading…" else "Load more "+selected.lowercase())}
        }
    }
    @Composable fun OfflineShelf() {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Text(if(axis)"LOCAL STORAGE" else "Your private collection",modifier=Modifier.weight(1f),fontWeight=FontWeight.Bold)
            TextButton(onClick=openDownloads){Text("Open library")}
        }
        LazyRow(horizontalArrangement=Arrangement.spacedBy(gap)) {
            items(offline.take(12),key={it.id}) { media ->
                Column(Modifier.width(if(axis)112.dp else 156.dp).tvInputHighlight().clickable{playOffline(media)}.padding(4.dp)) {
                    AsyncImage(model=media.thumbnailUrl,contentDescription=null,contentScale=ContentScale.Crop,modifier=Modifier.fillMaxWidth().aspectRatio(16f/9f).clip(shape))
                    Text(media.title,fontSize=12.sp,softWrap=true)
                }
            }
        }
    }
    BoxWithConstraints(modifier.fillMaxSize().background(TubeDeckBackground).testTag(if(axis)"axis_workspace" else "aura_workspace")) {
        val wide = maxWidth >= 650.dp
        if(axis) {
            Column(Modifier.fillMaxSize().padding(gap),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Text("AXIS",fontFamily=FontFamily.Monospace,fontWeight=FontWeight.Bold,fontSize=20.sp,color=TubeDeckActionText)
                    Spacer(Modifier.weight(1f))
                    ViewToggle()
                    IconButton(onClick=refresh){Icon(Icons.Default.Refresh,"Refresh")}
                    GoogleAccountButton(account=account,onClick=onAccount)
                }
                Search()
                if(!wide) FeedButtons(false)
                Row(Modifier.weight(1f).fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(gap)) {
                    if(wide) Column(Modifier.width(if(intensity=="Premium")174.dp else 142.dp).fillMaxHeight().background(TubeDeckSurface).padding(5.dp)) {
                        Text("SOURCE INDEX",fontSize=10.sp,color=TubeDeckTextSecondary,fontFamily=FontFamily.Monospace)
                        FeedButtons(true)
                        HorizontalDivider()
                        TextButton(onClick=openDownloads){Text("Offline ("+offline.size+")")}
                        if(selected=="History")TextButton(onClick=clearHistory){Text("Clear history")}
                    }
                    LazyColumn(Modifier.weight(1f).fillMaxHeight().testTag("axis_media_list"),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                        item("header") {
                            Row(verticalAlignment=Alignment.CenterVertically) {
                                Text(if(searching)resultQuery else selected.uppercase(),modifier=Modifier.weight(1f),fontWeight=FontWeight.Bold)
                                if(searching)TextButton(onClick=clearResults){Text("Clear")}
                                else if(selected=="History" && !wide)TextButton(onClick=clearHistory){Text("Clear")}
                            }
                            if(searching && resultStatus.isNotBlank())Text(resultStatus,color=TubeDeckTextSecondary,fontSize=12.sp)
                            if(videos.isEmpty())Text(if(selected in loading)"Loading…" else "No videos yet",color=TubeDeckTextSecondary)
                        }
                        if(listView) items(videos,key={it.videoId}) { video -> AxisVideoRow(video,play,intensity) }
                        else items(videos.chunked(if(wide)3 else 2)) { group -> Row(horizontalArrangement=Arrangement.spacedBy(gap)){ group.forEach { video -> Column(Modifier.weight(1f).clickable{play(video)}.background(TubeDeckSurface).padding(5.dp)){AsyncImage(model=video.thumbnailUrl,contentDescription=null,contentScale=ContentScale.Crop,modifier=Modifier.fillMaxWidth().aspectRatio(16f/9f));Text(video.title,softWrap=true)} };repeat((if(wide)3 else 2)-group.size){Spacer(Modifier.weight(1f))} } }
                        item("footer"){Footer()}
                        if(!searching && offline.isNotEmpty())item("offline"){OfflineShelf()}
                    }
                }
            }
        } else {
            val rows = remember(videos,wide,intensity) { videos.chunked(if(wide && intensity!="Lite")3 else 2) }
            LazyColumn(Modifier.fillMaxSize().testTag("aura_discovery_canvas"),contentPadding=PaddingValues(gap),verticalArrangement=Arrangement.spacedBy(gap)) {
                item("masthead") {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("A U R A",fontSize=12.sp,letterSpacing=3.sp,color=TubeDeckActionText)
                            Text(if(searching)"Discover" else "The art of watching",fontFamily=FontFamily.Serif,fontSize=if(intensity=="Premium")30.sp else 23.sp,fontWeight=FontWeight.Bold)
                        }
                        IconButton(onClick={searchOpen=!searchOpen}){Icon(Icons.Default.Search,"Discover search")}
                        ViewToggle()
                        IconButton(onClick=refresh){Icon(Icons.Default.Refresh,"Refresh")}
                        GoogleAccountButton(account=account,onClick=onAccount)
                    }
                    if(searchOpen || searching || query.isNotBlank()) Search()
                }
                if(!listView && !searching && spotlight!=null) item("cover") { AuraCover(spotlight,play,intensity) }
                item("section") {
                    if(!searching)FeedButtons(false)
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text(if(searching)resultQuery else selected,modifier=Modifier.weight(1f),fontFamily=FontFamily.Serif,fontSize=22.sp)
                        if(searching)TextButton(onClick=clearResults){Text("Clear")}
                        else if(selected=="History")TextButton(onClick=clearHistory){Text("Clear history")}
                    }
                    if(searching && resultStatus.isNotBlank())Text(resultStatus,color=TubeDeckTextSecondary)
                    if(videos.isEmpty())Text(if(selected in loading)"Loading…" else "Nothing here yet",color=TubeDeckTextSecondary)
                }
                if(listView) items(videos,key={it.videoId}) { video ->
                    Row(Modifier.fillMaxWidth().clip(shape).background(TubeDeckSurface).clickable{play(video)}.padding(9.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) { AsyncImage(model=video.thumbnailUrl,contentDescription=null,contentScale=ContentScale.Crop,modifier=Modifier.size(112.dp,64.dp).clip(shape));Column(Modifier.weight(1f)){Text(video.title,fontFamily=FontFamily.Serif,fontSize=17.sp,softWrap=true);Text(video.channelTitle,color=TubeDeckTextSecondary,fontSize=11.sp)};Icon(Icons.Default.PlayCircle,"Play",tint=TubeDeckActionText) }
                } else items(rows.size) { index ->
                    val row=rows[index]
                    if(index%3==2 && intensity!="Lite") {
                        Column(verticalArrangement=Arrangement.spacedBy(gap)) { row.forEach { AxisVideoRow(it,play,"Balanced") } }
                    } else Row(horizontalArrangement=Arrangement.spacedBy(gap),verticalAlignment=Alignment.Top) {
                        row.forEachIndexed { col,video ->
                            Column(Modifier.weight(if(col==0 && index%2==0 && intensity!="Lite")1.35f else 1f).clip(shape).background(TubeDeckSurface).tvInputHighlight().clickable{play(video)}) {
                                AsyncImage(model=video.thumbnailUrl,contentDescription=null,contentScale=ContentScale.Crop,modifier=Modifier.fillMaxWidth().aspectRatio(if(col==0 && index%2==0 && intensity!="Lite")1.25f else 16f/9f))
                                Text(video.title,fontSize=14.sp,fontWeight=FontWeight.Medium,softWrap=true,modifier=Modifier.padding(7.dp))
                                Text(video.channelTitle,fontSize=11.sp,color=TubeDeckTextSecondary,modifier=Modifier.padding(start=7.dp,bottom=7.dp))
                            }
                        }
                        repeat((if(wide && intensity!="Lite")3 else 2)-row.size){Spacer(Modifier.weight(1f))}
                    }
                }
                item("footer"){Footer()}
                if(!searching && offline.isNotEmpty())item("offline"){OfflineShelf()}
            }
        }
    }
}

@Composable private fun AxisVideoRow(video:HomeVideo,play:(HomeVideo)->Unit,intensity:String) {
    Row(Modifier.fillMaxWidth().background(TubeDeckSurface).border(1.dp,TubeDeckBorder).tvInputHighlight().clickable{play(video)}.padding(6.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)) {
        AsyncImage(model=video.thumbnailUrl,contentDescription=null,contentScale=ContentScale.Crop,modifier=Modifier.size(if(intensity=="Lite")88.dp else 120.dp,if(intensity=="Lite")50.dp else 68.dp))
        Column(Modifier.weight(1f)) {
            Text(video.title,fontSize=if(intensity=="Premium")17.sp else 14.sp,fontWeight=FontWeight.Medium,softWrap=true)
            Text(video.channelTitle+"  "+video.durationText,fontSize=11.sp,color=TubeDeckTextSecondary,softWrap=true)
        }
        Icon(Icons.Default.PlayArrow,"Play",tint=TubeDeckActionText,modifier=Modifier.size(28.dp))
    }
}
@Composable private fun AuraCover(video:HomeVideo,play:(HomeVideo)->Unit,intensity:String) {
    val shape=RoundedCornerShape(LocalDeckThemeProfile.current.cornerRadiusDp.dp)
    Column(Modifier.fillMaxWidth().clip(shape).background(TubeDeckSurface).tvInputHighlight().clickable{play(video)}) {
        Box(Modifier.fillMaxWidth().aspectRatio(if(intensity=="Lite")2.5f else if(intensity=="Premium")1.8f else 2.1f)) {
            AsyncImage(model=video.thumbnailUrl,contentDescription=video.title,contentScale=ContentScale.Crop,modifier=Modifier.fillMaxSize())
            Text("EDITOR'S PICK",color=Color.White,fontSize=11.sp,modifier=Modifier.align(Alignment.TopStart).padding(10.dp).background(Color.Black.copy(alpha=.8f)).padding(5.dp))
            Icon(Icons.Default.PlayCircle,"Play feature",tint=Color.White,modifier=Modifier.align(Alignment.BottomEnd).padding(12.dp).size(48.dp))
        }
        Text(video.title,fontFamily=FontFamily.Serif,fontSize=if(intensity=="Premium")26.sp else 19.sp,softWrap=true,modifier=Modifier.padding(12.dp))
    }
}
