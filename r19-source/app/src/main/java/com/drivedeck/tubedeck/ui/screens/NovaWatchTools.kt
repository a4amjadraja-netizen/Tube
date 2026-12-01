package com.drivedeck.tubedeck.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.drivedeck.tubedeck.data.model.HomeVideo
import com.drivedeck.tubedeck.data.repository.NovaLibrary
import com.drivedeck.tubedeck.player.YoutubeStreamResolver
import com.drivedeck.tubedeck.ui.theme.*
import java.util.Locale

private fun novaTime(ms:Long):String {
    val s=ms.coerceAtLeast(0L)/1000
    return if(s>=3600) String.format(Locale.ROOT,"%d:%02d:%02d",s/3600,s/60%60,s%60)
    else String.format(Locale.ROOT,"%02d:%02d",s/60,s%60)
}

@Composable
internal fun NovaWatchTools(videoKey:String,title:String,positionMs:Long,chapters:List<YoutubeStreamResolver.Chapter>,
    video:HomeVideo?, initialTab:String, seek:(Long)->Unit, dismiss:()->Unit, bookmarks:()->Unit,
    download:(()->Unit)?, downloadPlaylist:(()->Unit)?, settings:()->Unit, pip:(()->Unit)?, audioOnly:()->Unit) {
    val context=LocalContext.current
    val store=remember(context) { NovaLibrary.get(context) }
    val library by store.state.collectAsState()
    var tab by rememberSaveable(videoKey,initialTab) { mutableStateOf(initialTab) }
    var draft by rememberSaveable(videoKey) { mutableStateOf("") }
    var editId by rememberSaveable(videoKey) { mutableStateOf<String?>(null) }
    var stamp by rememberSaveable(videoKey) { mutableLongStateOf(positionMs.coerceAtLeast(0L)) }
    var deleteId by remember { mutableStateOf<String?>(null) }
    val saved=video!=null && library.later.any { it.videoId==video.videoId }
    Dialog(onDismissRequest=dismiss,properties=DialogProperties(usePlatformDefaultWidth=false)) {
        Surface(modifier=Modifier.fillMaxWidth(.96f).widthIn(max=740.dp).heightIn(max=650.dp).padding(6.dp).testTag("nova_watch_tools"),
            shape=RoundedCornerShape(8.dp),color=TubeDeckSurface,contentColor=TubeDeckTextPrimary) {
            Column(Modifier.padding(12.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("N / STAGE CONSOLE",color=TubeDeckAccentCyan,fontFamily=FontFamily.Monospace,fontSize=11.sp)
                        Text(title,fontWeight=FontWeight.Bold,fontSize=17.sp,maxLines=2)
                    }
                    IconButton(onClick=dismiss){Icon(Icons.Default.Close,"Close watch tools")}
                }
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                    listOf("Notes","Chapters","Actions").forEach { name->FilterChip(selected=tab==name,onClick={tab=name},label={Text(name)}) }
                }
                BoxWithConstraints(Modifier.fillMaxWidth().weight(1f,fill=false)) {
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max=maxHeight.coerceAtMost(480.dp)),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        when(tab) {
                            "Notes" -> {
                                item {
                                    Text("Private notes • stored on this device",color=TubeDeckTextSecondary,fontSize=12.sp)
                                    Row(verticalAlignment=Alignment.CenterVertically) {
                                        Text("At "+novaTime(stamp),fontFamily=FontFamily.Monospace,modifier=Modifier.weight(1f))
                                        TextButton(onClick={stamp=positionMs.coerceAtLeast(0L)}){Text("Use current time")}
                                    }
                                    OutlinedTextField(value=draft,onValueChange={draft=it.take(4000)},label={Text("Your note")},minLines=2,maxLines=5,modifier=Modifier.fillMaxWidth().testTag("nova_note_input"))
                                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                        Button(onClick={store.saveNote(editId,videoKey,title,stamp,draft);draft="";editId=null;stamp=positionMs},enabled=draft.isNotBlank()){Text(if(editId==null)"Save note" else "Update note")}
                                        if(editId!=null) TextButton(onClick={editId=null;draft="";stamp=positionMs}){Text("Cancel edit")}
                                    }
                                }
                                items(library.notes.filter { it.videoKey==videoKey }.sortedBy { it.positionMs },key={it.id}) { note ->
                                    Surface(color=TubeDeckSurfaceVariant,shape=RoundedCornerShape(5.dp)) {
                                        Column(Modifier.fillMaxWidth().padding(10.dp)) {
                                            Row(verticalAlignment=Alignment.CenterVertically) {
                                                TextButton(onClick={seek(note.positionMs);dismiss()}) { Icon(Icons.Default.PlayArrow,null);Text(novaTime(note.positionMs)) }
                                                Spacer(Modifier.weight(1f))
                                                IconButton(onClick={editId=note.id;draft=note.text;stamp=note.positionMs}){Icon(Icons.Default.Edit,"Edit note")}
                                                IconButton(onClick={deleteId=note.id}){Icon(Icons.Default.Delete,"Delete note")}
                                            }
                                            Text(note.text,softWrap=true)
                                        }
                                    }
                                }
                            }
                            "Chapters" -> {
                                item { Text("Jump to a chapter",fontWeight=FontWeight.SemiBold); if(chapters.isEmpty()) Text("No chapter metadata is available. Use the seek bar or create timestamped notes.",color=TubeDeckTextSecondary,fontSize=13.sp) }
                                items(chapters.sortedBy { it.startTimeSeconds }) { chapter ->
                                    TextButton(onClick={seek(chapter.startTimeSeconds*1000L);dismiss()},modifier=Modifier.fillMaxWidth()) {
                                        Text(novaTime(chapter.startTimeSeconds*1000L),fontFamily=FontFamily.Monospace,color=TubeDeckAccentCyan)
                                        Spacer(Modifier.width(10.dp));Text(chapter.title,modifier=Modifier.weight(1f),softWrap=true)
                                    }
                                }
                            }
                            else -> item {
                                Column(verticalArrangement=Arrangement.spacedBy(5.dp)) {
                                    video?.let { v -> OutlinedButton(onClick={store.toggleLater(v)},modifier=Modifier.fillMaxWidth()){Icon(if(saved)Icons.Default.Check else Icons.Default.BookmarkAdd,null);Text(if(saved)" Remove from Watch later" else " Add to Watch later")} }
                                    OutlinedButton(onClick={dismiss();bookmarks()},modifier=Modifier.fillMaxWidth()){Text("Saved moments")}
                                    download?.let { action->OutlinedButton(onClick={dismiss();action()},modifier=Modifier.fillMaxWidth()){Text("Download video")} }
                                    downloadPlaylist?.let { action->OutlinedButton(onClick={dismiss();action()},modifier=Modifier.fillMaxWidth()){Text("Download collection")} }
                                    pip?.let { action->OutlinedButton(onClick={dismiss();action()},modifier=Modifier.fillMaxWidth()){Text("Picture in picture")} }
                                    OutlinedButton(onClick={dismiss();audioOnly()},modifier=Modifier.fillMaxWidth()){Text("Audio only")}
                                    OutlinedButton(onClick={dismiss();settings()},modifier=Modifier.fillMaxWidth()){Text("Playback and global quality settings")}
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    deleteId?.let { id->AlertDialog(onDismissRequest={deleteId=null},title={Text("Delete note?")},text={Text("This permanently removes the selected local note.")},
        confirmButton={TextButton(onClick={store.deleteNote(id);if(editId==id){editId=null;draft=""};deleteId=null}){Text("Delete")}},
        dismissButton={TextButton(onClick={deleteId=null}){Text("Cancel")}}) }
}
