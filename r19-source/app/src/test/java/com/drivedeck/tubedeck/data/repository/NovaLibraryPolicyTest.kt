package com.drivedeck.tubedeck.data.repository
import com.drivedeck.tubedeck.data.model.HomeVideo
import org.junit.Assert.*
import org.junit.Test
class NovaLibraryPolicyTest {
    @Test fun normalizeAndDeduplicateTopics() {
        assertEquals(listOf("Space travel"),NovaLibraryPolicy.addTopic(emptyList(),"  Space   travel  "))
        assertEquals(listOf("Space travel"),NovaLibraryPolicy.addTopic(listOf("Space travel"),"space TRAVEL"))
        assertEquals(emptyList<String>(),NovaLibraryPolicy.addTopic(emptyList()," "))
        assertEquals(24,NovaLibraryPolicy.addTopic((1..24).map{it.toString()},"extra").size)
    }
    @Test fun watchLaterToggle() {
        val video=HomeVideo("abcdefghijk","Example","https://www.youtube.com/watch?v=abcdefghijk","")
        assertEquals(listOf(video),NovaLibraryPolicy.toggleLater(emptyList(),video))
        assertTrue(NovaLibraryPolicy.toggleLater(listOf(video),video).isEmpty())
        assertTrue(NovaLibraryPolicy.toggleLater(emptyList(),video.copy(url="file:///test")).isEmpty())
    }
}
