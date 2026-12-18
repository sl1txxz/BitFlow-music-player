package com.example.data.model

import com.example.data.local.SongEntity

enum class RepeatMode {
    OFF,
    ALL,
    ONE
}

enum class SortOrder(val label: String) {
    TITLE("Title"),
    ARTIST("Artist"),
    ALBUM("Album"),
    YEAR("Year"),
    DURATION("Duration"),
    DATE_ADDED("Date added"),
    DATE_MODIFIED("Date modified")
}

data class AlbumGroup(
    val albumKey: String,
    val albumId: Long,
    val title: String,
    val artist: String,
    val year: Int,
    val artUri: String?,
    val songCount: Int,
    val totalDurationMs: Long
)

data class ArtistGroup(
    val artistName: String,
    val songCount: Int,
    val albumCount: Int,
    val artUri: String?
)

data class SyncResult(
    val addedCount: Int = 0,
    val updatedCount: Int = 0,
    val removedCount: Int = 0,
    val totalCount: Int = 0,
    val permissionMissing: Boolean = false
) {
    fun summaryMessage(): String {
        if (permissionMissing) {
            return "Audio permission required to scan device music."
        }
        val changes = buildList {
            if (addedCount > 0) add("$addedCount added")
            if (updatedCount > 0) add("$updatedCount updated")
            if (removedCount > 0) add("$removedCount removed")
        }
        return if (changes.isEmpty()) {
            "Library is up to date ($totalCount tracks)"
        } else {
            "Synced: ${changes.joinToString(", ")}"
        }
    }
}

fun sortSongs(songs: List<SongEntity>, sortOrder: SortOrder): List<SongEntity> {
    return when (sortOrder) {
        SortOrder.TITLE -> songs.sortedBy { it.title.lowercase() }
        SortOrder.ARTIST -> songs.sortedWith(compareBy({ it.artist.lowercase() }, { it.title.lowercase() }))
        SortOrder.ALBUM -> songs.sortedWith(compareBy({ it.album.lowercase() }, { if (it.trackNumber > 0) it.trackNumber else Int.MAX_VALUE }, { it.title.lowercase() }))
        SortOrder.YEAR -> songs.sortedWith(compareByDescending<SongEntity> { it.year }.thenBy { it.title.lowercase() })
        SortOrder.DURATION -> songs.sortedByDescending { it.durationMs }
        SortOrder.DATE_ADDED -> songs.sortedByDescending { it.dateAddedSec }
        SortOrder.DATE_MODIFIED -> songs.sortedByDescending { it.dateModifiedSec }
    }
}
