package com.drivedeck.tubedeck.data.repository

import android.content.Context
import com.drivedeck.tubedeck.data.model.HomeVideo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class NovaNote(val id: String, val videoKey: String, val title: String, val positionMs: Long, val text: String)
data class NovaLibraryState(val topics: List<String> = emptyList(), val later: List<HomeVideo> = emptyList(), val notes: List<NovaNote> = emptyList())

object NovaLibraryPolicy {
    fun topic(value: String) = value.trim().replace(Regex("\\s+"), " ").take(80)
    fun addTopic(existing: List<String>, raw: String): List<String> {
        val name = topic(raw)
        if (name.isBlank() || existing.any { it.equals(name,ignoreCase=true) }) return existing
        return (existing + name).take(24)
    }
    fun toggleLater(existing: List<HomeVideo>, video: HomeVideo): List<HomeVideo> {
        if(video.videoId.isBlank() || !video.url.startsWith("https://")) return existing
        return if(existing.any { it.videoId == video.videoId }) existing.filterNot { it.videoId == video.videoId }
        else (listOf(video) + existing).take(500)
    }
}

/** Local private storage, separate from theme settings, with no network upload. */
class NovaLibrary private constructor(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("nova_personal_workspace",Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(read())
    val state = _state.asStateFlow()
    private fun read(): NovaLibraryState {
        fun array(name:String):List<JSONObject> = runCatching {
            val a=JSONArray(prefs.getString(name,"[]") ?: "[]")
            (0 until a.length()).mapNotNull { a.optJSONObject(it) }
        }.getOrDefault(emptyList())
        return NovaLibraryState(
            topics=array("topics").map { it.optString("name") }.filter { it.isNotBlank() }.take(24),
            later=array("later").mapNotNull { j ->
                val id=j.optString("id"); val url=j.optString("url")
                if(id.isBlank() || !url.startsWith("https://")) null else HomeVideo(id,j.optString("title"),url,j.optString("thumb"),j.optString("channel"),j.optString("duration"))
            }.take(500),
            notes=array("notes").mapNotNull { j ->
                val id=j.optString("id");val key=j.optString("key")
                if(id.isBlank() || key.isBlank()) null else NovaNote(id,key,j.optString("title"),j.optLong("ms").coerceAtLeast(0L),j.optString("text"))
            }.take(1000))
    }
    @Synchronized private fun update(transform:(NovaLibraryState)->NovaLibraryState) {
        val next=transform(_state.value)
        val topics=JSONArray();next.topics.forEach { topics.put(JSONObject().put("name",it)) }
        val later=JSONArray();next.later.forEach { later.put(JSONObject().put("id",it.videoId).put("title",it.title).put("url",it.url).put("thumb",it.thumbnailUrl).put("channel",it.channelTitle).put("duration",it.durationText)) }
        val notes=JSONArray();next.notes.forEach { notes.put(JSONObject().put("id",it.id).put("key",it.videoKey).put("title",it.title).put("ms",it.positionMs).put("text",it.text)) }
        prefs.edit().putString("topics",topics.toString()).putString("later",later.toString()).putString("notes",notes.toString()).apply()
        _state.value=next
    }
    fun pin(raw:String)=update { it.copy(topics=NovaLibraryPolicy.addTopic(it.topics,raw)) }
    fun unpin(topic:String)=update { it.copy(topics=it.topics.filterNot { x->x==topic }) }
    fun toggleLater(video:HomeVideo)=update { it.copy(later=NovaLibraryPolicy.toggleLater(it.later,video)) }
    fun saveNote(id:String?,key:String,title:String,position:Long,text:String) {
        val clean=text.trim().take(4000)
        if(key.isBlank() || clean.isBlank()) return
        update { old ->
            val note=NovaNote(id ?: UUID.randomUUID().toString(),key,title.take(300),position.coerceAtLeast(0L),clean)
            old.copy(notes=(listOf(note)+old.notes.filterNot { it.id==note.id }).take(1000))
        }
    }
    fun deleteNote(id:String)=update { it.copy(notes=it.notes.filterNot { n->n.id==id }) }
    companion object {
        @Volatile private var instance:NovaLibrary?=null
        fun get(context:Context):NovaLibrary=instance ?: synchronized(this) { instance ?: NovaLibrary(context).also { instance=it } }
    }
}
