package com.example.data.model

import com.example.data.local.SongEntity

enum class SortOrder(val label: String) {
    DEFAULT("Default"),
    ASCENDING("Ascending"),
    DESCENDING("Descending"),
    ARTIST("Artist"),
    ALBUM("Album"),
    YEAR("Year"),
    DATE_ADDED("Date added"),
    DATE_MODIFIED("Date modified"),
    COMPOSER("Composer"),
    ALBUM_ARTIST("Album artist");

    companion object {
        fun fromName(name: String?): SortOrder {
            return entries.firstOrNull { it.name == name } ?: DATE_MODIFIED
        }
    }
}

enum class RepeatMode {
    OFF,
    ALL,
    ONE
}

data class SyncResult(
    val addedCount: Int,
    val updatedCount: Int,
    val removedCount: Int,
    val totalCount: Int,
    val syncedAtMs: Long
) {
    fun summaryMessage(): String {
        return if (addedCount == 0 && updatedCount == 0 && removedCount == 0) {
            "Library up to date ($totalCount tracks)"
        } else {
            val parts = buildList {
                if (addedCount > 0) add("$addedCount added")
                if (updatedCount > 0) add("$updatedCount updated")
                if (removedCount > 0) add("$removedCount removed")
            }
            "Synced $totalCount tracks (${parts.joinToString(", ")})"
        }
    }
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

fun sortSongs(songs: List<SongEntity>, sortOrder: SortOrder): List<SongEntity> {
    return when (sortOrder) {
        SortOrder.DEFAULT -> songs.sortedWith(
            compareBy<SongEntity> { it.album.lowercase() }
                .thenBy { if (it.trackNumber > 0) it.trackNumber else Int.MAX_VALUE }
                .thenBy { it.title.lowercase() }
        )
        SortOrder.ASCENDING -> songs.sortedWith(
            compareBy<SongEntity> { it.title.lowercase() }
                .thenBy { it.artist.lowercase() }
        )
        SortOrder.DESCENDING -> songs.sortedWith(
            compareByDescending<SongEntity> { it.title.lowercase() }
                .thenBy { it.artist.lowercase() }
        )
        SortOrder.ARTIST -> songs.sortedWith(
            compareBy<SongEntity> { it.artist.lowercase() }
                .thenBy { it.album.lowercase() }
                .thenBy { if (it.trackNumber > 0) it.trackNumber else Int.MAX_VALUE }
                .thenBy { it.title.lowercase() }
        )
        SortOrder.ALBUM -> songs.sortedWith(
            compareBy<SongEntity> { it.album.lowercase() }
                .thenBy { if (it.trackNumber > 0) it.trackNumber else Int.MAX_VALUE }
                .thenBy { it.title.lowercase() }
        )
        SortOrder.YEAR -> songs.sortedWith(
            compareByDescending<SongEntity> { if (it.year > 0) it.year else -1 }
                .thenBy { it.title.lowercase() }
        )
        SortOrder.DATE_ADDED -> songs.sortedWith(
            compareByDescending<SongEntity> { it.dateAddedSec }
                .thenBy { it.title.lowercase() }
        )
        SortOrder.DATE_MODIFIED -> songs.sortedWith(
            compareByDescending<SongEntity> { it.dateModifiedSec }
                .thenBy { it.title.lowercase() }
        )
        SortOrder.COMPOSER -> songs.sortedWith(
            compareBy<SongEntity> { if (it.composer.isBlank()) "\uFFFF" else it.composer.lowercase() }
                .thenBy { it.title.lowercase() }
        )
        SortOrder.ALBUM_ARTIST -> songs.sortedWith(
            compareBy<SongEntity> {
                val effective = it.albumArtist.ifBlank { it.artist }
                effective.lowercase()
            }
                .thenBy { it.album.lowercase() }
                .thenBy { if (it.trackNumber > 0) it.trackNumber else Int.MAX_VALUE }
                .thenBy { it.title.lowercase() }
        )
    }
}
