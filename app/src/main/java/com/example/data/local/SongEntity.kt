package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey val id: Long,
    val uri: String,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val albumArtist: String,
    val composer: String,
    val year: Int,
    val trackNumber: Int,
    val durationMs: Long,
    val dateAddedSec: Long,
    val dateModifiedSec: Long,
    val sizeBytes: Long,
    val mimeType: String,
    val displayName: String,
    val folderName: String,
    val sourceType: String, // "MEDIA_STORE" or "SAF"
    val artUri: String?,
    val isFavorite: Boolean = false,
    val playCount: Int = 0,
    val lastPlayedAt: Long = 0L
) {
    fun hasMetadataChanged(other: SongEntity): Boolean {
        return uri != other.uri ||
            title != other.title ||
            artist != other.artist ||
            album != other.album ||
            albumId != other.albumId ||
            albumArtist != other.albumArtist ||
            composer != other.composer ||
            year != other.year ||
            trackNumber != other.trackNumber ||
            durationMs != other.durationMs ||
            dateModifiedSec != other.dateModifiedSec ||
            sizeBytes != other.sizeBytes ||
            artUri != other.artUri ||
            folderName != other.folderName
    }
}
