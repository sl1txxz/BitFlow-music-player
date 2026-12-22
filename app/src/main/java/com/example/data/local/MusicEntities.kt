package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey val id: Long,
    val uri: String,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long = 0L,
    val albumArtist: String = "",
    val genre: String = "",
    val composer: String = "",
    val year: Int = 0,
    val trackNumber: Int = 0,
    val durationMs: Long = 0L,
    val dateAddedSec: Long = 0L,
    val dateModifiedSec: Long = 0L,
    val sizeBytes: Long = 0L,
    val mimeType: String = "audio/*",
    val displayName: String = "",
    val folderName: String = "Device Music",
    val sourceType: String = "MEDIA_STORE",
    val artUri: String? = null,
    val customArtUri: String? = null,
    val metadataEdited: Boolean = false,
    val isFavorite: Boolean = false,
    val playCount: Int = 0,
    val lastPlayedAt: Long = 0L
)

fun SongEntity.effectiveArtUri(): String? =
    customArtUri?.takeIf { it.isNotBlank() } ?: artUri

fun isAnimatedCoverUri(uri: String?): Boolean {
    if (uri.isNullOrBlank()) return false
    val lower = uri.lowercase()
    return lower.endsWith(".gif") ||
        lower.contains(".gif?") ||
        lower.endsWith(".webp") ||
        lower.contains(".webp?") ||
        lower.contains("image/gif")
}

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "playlist_songs",
    primaryKeys = ["playlistId", "songId"],
    foreignKeys = [
        ForeignKey(
            entity = PlaylistEntity::class,
            parentColumns = ["id"],
            childColumns = ["playlistId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SongEntity::class,
            parentColumns = ["id"],
            childColumns = ["songId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["songId"])]
)
data class PlaylistSongCrossRef(
    val playlistId: Long,
    val songId: Long,
    val addedAtMs: Long = System.currentTimeMillis()
)

data class PlaylistSummary(
    val id: Long,
    val name: String,
    val createdAtMs: Long,
    val songCount: Int,
    val artUri: String?
)

@Entity(tableName = "lyrics")
data class LyricsEntity(
    @PrimaryKey val trackKey: String,
    val title: String,
    val artist: String,
    val plainLyrics: String,
    val syncedLrc: String?,
    val sourceName: String,
    val updatedAtMs: Long = System.currentTimeMillis()
)
