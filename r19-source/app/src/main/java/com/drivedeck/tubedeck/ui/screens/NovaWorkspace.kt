package com.drivedeck.tubedeck.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import com.drivedeck.tubedeck.data.repository.NovaLibrary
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

private val NovaInk = Color(0xFF111713)
private val NovaPanel = Color(0xFF1E2821)
private val NovaLime = Color(0xFFCBF56B)
private val NovaPaper = Color(0xFFF5F7EF)
private val NovaMuted = Color(0xFFBAC7B9)
private val NovaLine = Color(0xFF38453A)

@Composable
internal fun NovaWorkspace(
    query: String, onQuery: (String)->Unit, onSearch: (String)->Unit, recent: List<String>,
    removeRecent:(String)->Unit, clearRecent:()->Unit, account: GoogleAccountProfile?, onAccount:()->Unit,
    history: List<HomeVideo>, recommended: List<HomeVideo>, trending: List<HomeVideo>, live: List<HomeVideo>,
    resultQuery: String, results: List<HomeVideo>, resultStatus: String, clearResults:()->Unit,
    moreResults:Boolean, loadResults:()->Unit, openWeb:(String)->Unit,
    offline:List<OfflineMedia>, playOffline:(OfflineMedia)->Unit, openDownloads:()->Unit,
    play:(HomeVideo)->Unit, refresh:()->Unit, clearHistory:()->Unit, loadFeed:(String)->Unit,
    loading:Set<String>, exhausted:Set<String>, modifier:Modifier = Modifier
) {
    val context=LocalContext.current
    val store=remember(context){NovaLibrary.get(context)}
    val library by store.state.collectAsState()
    var pinEditor by rememberSaveable { mutableStateOf(false) }
    var pinDraft by rememberSaveable { mutableStateOf("") }
    var collection by rememberSaveable { mutableStateOf("Relevant") }
    val collections = listOf("Relevant" to recommended,"History" to history,"Trending" to trending,"Live" to live,"Watch later" to library.later)
    val chosen = collections.firstOrNull { it.first == collection } ?: collections.first()
    val feature = recommended.firstOrNull() ?: history.firstOrNull() ?: trending.firstOrNull() ?: live.firstOrNull()
    if(pinEditor) AlertDialog(onDismissRequest={pinEditor=false},title={Text("Pin a topic")},text={
        Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
            OutlinedTextField(value=pinDraft,onValueChange={pinDraft=it.take(80)},label={Text("Topic or search phrase")},singleLine=true)
            Text("A pinned topic opens a fresh search. Up to 24 topics are stored on this device.",fontSize=12.sp,color=NovaMuted)
        }
    },confirmButton={TextButton(onClick={store.pin(pinDraft);pinDraft="";pinEditor=false},enabled=pinDraft.isNotBlank() && library.topics.size<24){Text("Pin")}},
        dismissButton={TextButton(onClick={pinEditor=false}){Text("Cancel")}})
    BoxWithConstraints(modifier.fillMaxSize().background(NovaInk).testTag("nova_workspace")) {
        val wide = NovaPolicy.wide(maxWidth.value.toInt(),maxHeight.value.toInt())
        val columns = NovaPolicy.columns(maxWidth.value.toInt())
        LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(if(wide) 14.dp else 12.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            item("command") {
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("N O V A  /  WORKSPACE",color=NovaLime,fontFamily=FontFamily.Monospace,fontSize=10.sp,letterSpacing=1.sp)
                        Text(if(resultQuery.isNotBlank()) "Explore" else "Your orbit",color=NovaPaper,fontSize=if(wide) 25.sp else 30.sp,fontWeight=FontWeight.Bold)
                    }
                    IconButton(onClick=refresh) { Icon(Icons.Default.Refresh,"Refresh workspace",tint=NovaMuted) }
                    GoogleAccountButton(account=account,onClick=onAccount)
                }
                SearchAssistField(query=query,onQueryChange=onQuery,onSearch=onSearch,recentSearches=recent,
                    onRemoveRecentSearch=removeRecent,onClearRecentSearches=clearRecent,placeholder="Command / find a video or paste a link",
                    modifier=Modifier.fillMaxWidth().border(1.dp,NovaLine,RoundedCornerShape(5.dp)))
            }
            if(resultQuery.isNotBlank()) {
                item("result_head") {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text("SEARCH / "+resultQuery,color=NovaLime,modifier=Modifier.weight(1f),fontWeight=FontWeight.Bold)
                        TextButton(onClick={store.pin(resultQuery)}){Text("Pin topic")}
                        TextButton(onClick=clearResults){Text("Clear")}
                    }
                    if(resultStatus.isNotBlank()) Text(resultStatus,color=NovaMuted,fontSize=12.sp)
                }
                items(results.chunked(columns)) { row -> NovaTileRow(row,columns,play,library.later.map { it.videoId }.toSet(),store::toggleLater) }
                item("result_more") {
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        if(moreResults) OutlinedButton(onClick=loadResults){Text("Load more")}
                        TextButton(onClick={openWeb(resultQuery)}){Text("Open web results")}
                    }
                }
            } else {
                item("pinned") {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text("PINNED TOPICS",color=NovaLime,fontFamily=FontFamily.Monospace,fontSize=11.sp,modifier=Modifier.weight(1f))
                        TextButton(onClick={pinDraft="";pinEditor=true}){Icon(Icons.Default.Add,null);Text("Pin")}
                    }
                    if(library.topics.isEmpty()) Text("Keep your favorite searches one tap away.",color=NovaMuted,fontSize=12.sp)
                    else LazyRow(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                        items(library.topics,key={it}) { topic ->
                            Surface(shape=RoundedCornerShape(5.dp),color=NovaPanel) {
                                Row(verticalAlignment=Alignment.CenterVertically) {
                                    TextButton(onClick={onQuery(topic);onSearch(topic)}) { Text(topic,color=NovaPaper) }
                                    IconButton(onClick={store.unpin(topic)},modifier=Modifier.size(44.dp)){Icon(Icons.Default.Close,"Unpin "+topic,tint=NovaMuted)}
                                }
                            }
                        }
                    }
                }
                item("status") {
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        NovaMetric("01 / RECENT",history.size.toString(),Modifier.weight(1f)) { collection="History" }
                        NovaMetric("02 / DISCOVER",recommended.size.toString(),Modifier.weight(1f)) { collection="Relevant" }
                        NovaMetric("03 / OFFLINE",offline.size.toString(),Modifier.weight(1f),openDownloads)
                    }
                }
                item("spotlight") {
                    if(wide) Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp),verticalAlignment=Alignment.CenterVertically) {
                        NovaSpotlight(feature,play,Modifier.weight(1.65f))
                        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                            Text("RESUME / RECENT",color=NovaLime,fontFamily=FontFamily.Monospace,fontSize=11.sp)
                            history.take(2).forEach { NovaCompact(it,play) }
                            OutlinedButton(onClick=openDownloads,modifier=Modifier.fillMaxWidth()){Icon(Icons.Default.Download,null);Text(" Offline hub")}
                        }
                    } else NovaSpotlight(feature,play,Modifier.fillMaxWidth())
                }
                item("collections") {
                    Text("CONTENT INDEX",color=NovaLime,fontFamily=FontFamily.Monospace,fontSize=11.sp,letterSpacing=1.sp)
                    LazyRow(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                        items(collections) { (name,_) ->
                            val label=when(name){"Relevant"->"For you";"History"->"Recent";else->name}
                            Surface(color=if(collection==name) NovaLime else NovaPanel,shape=RoundedCornerShape(4.dp),
                                modifier=Modifier.tvInputHighlight().clickable{collection=name}) {
                                Text(label,color=if(collection==name) NovaInk else NovaPaper,fontSize=13.sp,modifier=Modifier.padding(horizontal=13.dp,vertical=12.dp))
                            }
                        }
                    }
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text(chosen.first,color=NovaPaper,fontSize=22.sp,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f))
                        if(collection=="History") TextButton(onClick=clearHistory){Text("Clear history")}
                    }
                    if(chosen.second.isEmpty()) Text(if(collection in loading) "Loading…" else "Nothing here yet. Search to discover something new.",color=NovaMuted,fontSize=13.sp)
                }
                items(chosen.second.chunked(columns)) { row -> NovaTileRow(row,columns,play,library.later.map { it.videoId }.toSet(),store::toggleLater) }
                if(collection!="Live" && collection!="Watch later" && collection !in exhausted) item("more") {
                    OutlinedButton(onClick={loadFeed(collection)},enabled=collection !in loading,modifier=Modifier.fillMaxWidth()) { Text(if(collection in loading)"Loading…" else "Load more "+collection.lowercase()) }
                }
                if(!wide && history.isNotEmpty()) item("recent") {
                    Text("RECENTLY WATCHED",color=NovaLime,fontFamily=FontFamily.Monospace,fontSize=11.sp)
                    history.take(3).forEach { NovaCompact(it,play) }
                }
                item("offline") {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text("OFFLINE HUB",color=NovaLime,fontFamily=FontFamily.Monospace,fontSize=12.sp,modifier=Modifier.weight(1f))
                        TextButton(onClick=openDownloads){Text("Open library")}
                    }
                    offline.take(4).forEach { media ->
                        Row(Modifier.fillMaxWidth().tvInputHighlight().clickable{playOffline(media)}.padding(7.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                            AsyncImage(model=media.thumbnailUrl,contentDescription=null,contentScale=ContentScale.Crop,modifier=Modifier.size(76.dp,44.dp).clip(RoundedCornerShape(4.dp)))
                            Column(Modifier.weight(1f)) { Text(media.title,color=NovaPaper,fontSize=13.sp,softWrap=true);Text(media.qualityLabel,color=NovaMuted,fontSize=11.sp) }
                            Icon(Icons.Default.PlayArrow,"Play offline",tint=NovaLime)
                        }
                    }
                    if(offline.isEmpty()) Text("Your saved media is accessible in the offline library.",color=NovaMuted,fontSize=12.sp)
                }
            }
        }
    }
}

@Composable private fun NovaMetric(label:String,value:String,modifier:Modifier,action:()->Unit) {
    Column(modifier.background(NovaPanel,RoundedCornerShape(4.dp)).border(1.dp,NovaLine,RoundedCornerShape(4.dp)).tvInputHighlight().clickable(onClick=action).padding(8.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
        Text(label,color=NovaMuted,fontFamily=FontFamily.Monospace,fontSize=9.sp)
        Text(value,color=NovaLime,fontFamily=FontFamily.Monospace,fontWeight=FontWeight.Bold,fontSize=23.sp)
    }
}
@Composable private fun NovaSpotlight(video:HomeVideo?,play:(HomeVideo)->Unit,modifier:Modifier) {
    Column(modifier.background(NovaPanel,RoundedCornerShape(5.dp)).border(1.dp,NovaLine,RoundedCornerShape(5.dp))) {
        Box(Modifier.fillMaxWidth().aspectRatio(2.15f).background(NovaInk).then(if(video!=null) Modifier.deckArtworkSource(video.thumbnailUrl).tvInputHighlight().clickable{play(video)} else Modifier)) {
            if(video!=null) AsyncImage(model=video.thumbnailUrl,contentDescription=video.title,contentScale=ContentScale.Crop,modifier=Modifier.fillMaxSize())
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent,Color.Black.copy(alpha=.68f)))))
            Text("01   /   SPOTLIGHT",color=NovaPaper,fontFamily=FontFamily.Monospace,fontSize=11.sp,modifier=Modifier.align(Alignment.TopStart).padding(10.dp).background(NovaInk).padding(5.dp))
            if(video!=null) Icon(Icons.Default.PlayCircle,"Play spotlight",tint=NovaLime,modifier=Modifier.align(Alignment.BottomEnd).padding(10.dp).size(36.dp))
        }
        Text(video?.title ?: "Discover your next great watch",color=NovaPaper,fontSize=21.sp,fontWeight=FontWeight.SemiBold,softWrap=true,modifier=Modifier.padding(12.dp))
        if(video!=null) Text(video.channelTitle,color=NovaMuted,fontSize=12.sp,modifier=Modifier.padding(start=12.dp,bottom=12.dp))
    }
}
@Composable private fun NovaTileRow(row:List<HomeVideo>,columns:Int,play:(HomeVideo)->Unit,saved:Set<String>,toggle:(HomeVideo)->Unit) {
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.Top) {
        row.forEach { video ->
            Column(Modifier.weight(1f).background(NovaPanel,RoundedCornerShape(4.dp)).border(1.dp,NovaLine,RoundedCornerShape(4.dp)).tvInputHighlight().clickable{play(video)}) {
                Box(Modifier.fillMaxWidth().aspectRatio(16f/10f).deckArtworkSource(video.thumbnailUrl)) {
                    AsyncImage(model=video.thumbnailUrl,contentDescription=null,contentScale=ContentScale.Crop,modifier=Modifier.fillMaxSize())
                    if(video.durationText.isNotBlank()) Text(video.durationText,color=NovaPaper,fontFamily=FontFamily.Monospace,fontSize=10.sp,modifier=Modifier.align(Alignment.BottomEnd).background(NovaInk).padding(4.dp))
                }
                Column(Modifier.padding(8.dp)) {
                    Text(video.title,color=NovaPaper,fontWeight=FontWeight.Medium,fontSize=14.sp,lineHeight=19.sp,softWrap=true)
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text(video.channelTitle,color=NovaMuted,fontSize=11.sp,softWrap=true,modifier=Modifier.weight(1f))
                        IconButton(onClick={toggle(video)},modifier=Modifier.size(44.dp)){Icon(if(video.videoId in saved) Icons.Default.Check else Icons.Default.BookmarkAdd,if(video.videoId in saved) "Remove from Watch later" else "Watch later",tint=NovaLime)}
                    }
                }
            }
        }
        repeat(columns-row.size){Spacer(Modifier.weight(1f))}
    }
}
@Composable private fun NovaCompact(video:HomeVideo,play:(HomeVideo)->Unit) {
    Row(Modifier.fillMaxWidth().tvInputHighlight().clickable{play(video)}.padding(vertical=5.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        AsyncImage(model=video.thumbnailUrl,contentDescription=null,contentScale=ContentScale.Crop,modifier=Modifier.size(76.dp,45.dp).deckArtworkSource(video.thumbnailUrl))
        Text(video.title,color=NovaPaper,fontSize=13.sp,softWrap=true,modifier=Modifier.weight(1f))
        Icon(Icons.Default.PlayArrow,"Open video",tint=NovaLime)
    }
}

@Composable internal fun NovaSettingsPreview() {
    Column(Modifier.fillMaxWidth().background(NovaInk,RoundedCornerShape(5.dp)).padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text("N O V A   /   SIGNATURE",color=NovaLime,fontFamily=FontFamily.Monospace,fontSize=12.sp)
        Text("Your orbit. Your rules.",color=NovaPaper,fontWeight=FontWeight.Bold,fontSize=21.sp)
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1.6f).height(62.dp).background(Brush.linearGradient(listOf(NovaPanel,NovaLine))),contentAlignment=Alignment.Center){Icon(Icons.Default.PlayArrow,null,tint=NovaLime)}
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)){repeat(2){Box(Modifier.fillMaxWidth().height(28.dp).background(NovaPanel))}}
        }
        Text("Command workspace • Independent dock • Context panels",color=NovaMuted,fontSize=11.sp)
    }
}
