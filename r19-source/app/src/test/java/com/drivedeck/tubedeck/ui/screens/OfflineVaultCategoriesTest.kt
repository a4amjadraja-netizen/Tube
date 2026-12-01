package com.drivedeck.tubedeck.ui.screens

import com.drivedeck.tubedeck.data.model.OfflineMedia
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineVaultCategoriesTest {
    private fun media(id: String, audio: Boolean = false, automatic: Boolean = false) =
        OfflineMedia(id, id, "", "", "file:///$id", isAudioOnly = audio, autoSaved = automatic)

    @Test fun emptyVaultKeepsAllThreeCategories() {
        val groups = OfflineVaultCategories.group(emptyList())
        assertEquals(listOf("Auto-saved Videos", "Downloaded Videos", "Audio Downloads"), groups.map { it.first })
        assertTrue(groups.all { it.second.isEmpty() })
    }

    @Test fun everyMediaEntryIsInExactlyOneCategory() {
        val source = listOf(media("automatic", automatic = true), media("manual"),
            media("audio", audio = true), media("autoAudio", audio = true, automatic = true))
        val groups = OfflineVaultCategories.group(source)
        assertEquals(listOf(listOf("automatic"), listOf("manual"), listOf("audio", "autoAudio")),
            groups.map { it.second.map { item -> item.id } })
        assertEquals(source.size, groups.sumOf { it.second.size })
        assertEquals(source.toSet(), groups.flatMap { it.second }.toSet())
    }
}
