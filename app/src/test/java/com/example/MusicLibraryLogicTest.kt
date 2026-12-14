package com.example

import com.example.data.local.SongEntity
import com.example.data.lyrics.buildLyricsTrackKey
import com.example.data.lyrics.parseLrc
import com.example.data.model.SortOrder
import com.example.data.model.sortSongs
import com.example.data.sync.computeSyncDiff
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicLibraryLogicTest {

    private fun song(
        id: Long,
        title: String,
        artist: String = "Artist",
        album: String = "Album",
        albumArtist: String = "",
        composer: String = "",
        year: Int = 2020,
        track: Int = 1,
        dateAdded: Long = 100L,
        dateModified: Long = 100L
    ) = SongEntity(
        id = id,
        uri = "content://media/$id",
        title = title,
        artist = artist,
        album = album,
        albumId = id,
        albumArtist = albumArtist,
        composer = composer,
        year = year,
        trackNumber = track,
        durationMs = 180_000L,
        dateAddedSec = dateAdded,
        dateModifiedSec = dateModified,
        sizeBytes = 3_000_000L,
        mimeType = "audio/mpeg",
        displayName = "$title.mp3",
        folderName = "Music",
        sourceType = "MEDIA_STORE",
        artUri = null
    )

    @Test
    fun `sortSongs handles all ten sort orders accurately`() {
        val a = song(1, "Alpha", artist = "Zeta", album = "Beta", albumArtist = "Zeta", composer = "Mozart", year = 2018, track = 2, dateAdded = 10, dateModified = 50)
        val b = song(2, "Charlie", artist = "Alpha", album = "Alpha", albumArtist = "Beta", composer = "Bach", year = 2024, track = 1, dateAdded = 30, dateModified = 20)
        val c = song(3, "Bravo", artist = "Beta", album = "Gamma", albumArtist = "Alpha", composer = "", year = 2021, track = 3, dateAdded = 20, dateModified = 90)
        val list = listOf(a, b, c)

        assertEquals(listOf(1L, 3L, 2L), sortSongs(list, SortOrder.ASCENDING).map { it.id })
        assertEquals(listOf(2L, 3L, 1L), sortSongs(list, SortOrder.DESCENDING).map { it.id })
        assertEquals(listOf(2L, 3L, 1L), sortSongs(list, SortOrder.ARTIST).map { it.id })
        assertEquals(listOf(2L, 1L, 3L), sortSongs(list, SortOrder.ALBUM).map { it.id })
        assertEquals(listOf(2L, 3L, 1L), sortSongs(list, SortOrder.YEAR).map { it.id })
        assertEquals(listOf(2L, 3L, 1L), sortSongs(list, SortOrder.DATE_ADDED).map { it.id })
        assertEquals(listOf(3L, 1L, 2L), sortSongs(list, SortOrder.DATE_MODIFIED).map { it.id })
        assertEquals(listOf(2L, 1L, 3L), sortSongs(list, SortOrder.COMPOSER).map { it.id })
        assertEquals(listOf(3L, 2L, 1L), sortSongs(list, SortOrder.ALBUM_ARTIST).map { it.id })
        assertEquals(listOf(2L, 1L, 3L), sortSongs(list, SortOrder.DEFAULT).map { it.id })
    }

    @Test
    fun `computeSyncDiff detects added updated and removed songs while preserving user state`() {
        val existing = listOf(
            song(1, "Unchanged", dateModified = 100L).copy(isFavorite = true, playCount = 5),
            song(2, "Old Title", dateModified = 100L).copy(isFavorite = true, playCount = 9, lastPlayedAt = 999L),
            song(3, "Deleted Track", dateModified = 100L)
        )
        val scanned = listOf(
            song(1, "Unchanged", dateModified = 100L),
            song(2, "Updated Title", dateModified = 200L),
            song(4, "Brand New", dateModified = 300L)
        )

        val diff = computeSyncDiff(existing, scanned)

        assertEquals(1, diff.addedCount)
        assertEquals(1, diff.updatedCount)
        assertEquals(1, diff.removedCount)
        assertEquals(listOf(3L), diff.toDeleteIds)
        assertEquals(2, diff.toUpsert.size)

        val updated = diff.toUpsert.first { it.id == 2L }
        assertEquals("Updated Title", updated.title)
        assertTrue(updated.isFavorite)
        assertEquals(9, updated.playCount)
        assertEquals(999L, updated.lastPlayedAt)
    }

    @Test
    fun `parseLrc parses synced timestamps in ascending order and normalizes track key`() {
        val raw = """
            [00:45.50]Second line
            [00:12.25]First line
            [01:21.000]Third line
        """.trimIndent()

        val parsed = parseLrc(raw)
        assertEquals(3, parsed.size)
        assertEquals(12_250L, parsed[0].timeMs)
        assertEquals("First line", parsed[0].text)
        assertEquals(45_500L, parsed[1].timeMs)
        assertEquals(81_000L, parsed[2].timeMs)

        assertEquals(
            "the emptiness machine::linkin park",
            buildLyricsTrackKey(" The Emptiness Machine ", " Linkin Park ")
        )
    }
}
