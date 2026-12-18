package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lyrics")
data class LyricsEntity(
    @PrimaryKey val trackKey: String,
    val title: String,
    val artist: String,
    val plainLyrics: String,
    val syncedLrc: String?,
    val sourceName: String,
    val updatedAtMs: Long = System.currentTimeMillis(),
    val translatedLyricsJson: String? = null
)
