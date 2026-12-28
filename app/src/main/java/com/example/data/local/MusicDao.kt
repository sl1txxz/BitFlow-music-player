package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface MusicDao {
    @Query("SELECT * FROM songs ORDER BY title COLLATE NOCASE ASC, id ASC")
    fun observeAllSongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs")
    suspend fun getAllSongsSnapshot(): List<SongEntity>

    @Query("SELECT * FROM songs WHERE isFavorite = 1 ORDER BY title COLLATE NOCASE ASC, id ASC")
    fun observeFavoriteSongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE sourceType = :sourceType")
    suspend fun getSongsBySourceType(sourceType: String): List<SongEntity>

    @Query("SELECT * FROM songs WHERE id = :songId LIMIT 1")
    suspend fun getSongById(songId: Long): SongEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSongs(songs: List<SongEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSong(song: SongEntity)

    @Query("DELETE FROM songs WHERE id IN (:ids)")
    suspend fun deleteSongsByIds(ids: List<Long>)

    @Query("DELETE FROM songs WHERE id = :songId")
    suspend fun deleteSongById(songId: Long)

    @Transaction
    suspend fun applySyncChanges(toUpsert: List<SongEntity>, toDeleteIds: List<Long>) {
        if (toDeleteIds.isNotEmpty()) {
            deleteSongsByIds(toDeleteIds)
        }
        if (toUpsert.isNotEmpty()) {
            upsertSongs(toUpsert)
        }
    }

    @Query("UPDATE songs SET isFavorite = :favorite WHERE id = :songId")
    suspend fun setFavorite(songId: Long, favorite: Boolean)

    @Query("UPDATE songs SET playCount = playCount + 1, lastPlayedAt = :playedAtMs WHERE id = :songId")
    suspend fun recordPlay(songId: Long, playedAtMs: Long)

    @Query(
        "UPDATE songs SET title = :title, artist = :artist, album = :album, " +
            "albumArtist = :albumArtist, genre = :genre, customArtUri = :customArtUri, " +
            "metadataEdited = 1 WHERE id = :songId"
    )
    suspend fun updateTrackMetadata(
        songId: Long,
        title: String,
        artist: String,
        album: String,
        albumArtist: String,
        genre: String,
        customArtUri: String?
    )

    @Query(
        "UPDATE songs SET title = :title, artist = :artist, album = :album, " +
            "albumArtist = :albumArtist, composer = :composer, genre = :genre, " +
            "year = :year, trackNumber = :trackNumber, customArtUri = :customArtUri, " +
            "metadataEdited = 1 WHERE id = :songId"
    )
    suspend fun updateFullTrackTags(
        songId: Long,
        title: String,
        artist: String,
        album: String,
        albumArtist: String,
        composer: String,
        genre: String,
        year: Int,
        trackNumber: Int,
        customArtUri: String?
    )

    @Query(
        """
        SELECT p.id, p.name, p.createdAtMs,
               COUNT(ps.songId) AS songCount,
               (SELECT COALESCE(NULLIF(s.customArtUri, ''), s.artUri) FROM playlist_songs ps2
                INNER JOIN songs s ON s.id = ps2.songId
                WHERE ps2.playlistId = p.id
                  AND COALESCE(NULLIF(s.customArtUri, ''), s.artUri) IS NOT NULL
                  AND COALESCE(NULLIF(s.customArtUri, ''), s.artUri) != ''
                ORDER BY ps2.addedAtMs ASC LIMIT 1) AS artUri
        FROM playlists p
        LEFT JOIN playlist_songs ps ON ps.playlistId = p.id
        GROUP BY p.id
        ORDER BY p.createdAtMs DESC
        """
    )
    fun observePlaylistSummaries(): Flow<List<PlaylistSummary>>

    @Query(
        """
        SELECT s.* FROM songs s
        INNER JOIN playlist_songs ps ON ps.songId = s.id
        WHERE ps.playlistId = :playlistId
        ORDER BY ps.addedAtMs ASC, ps.songId ASC
        """
    )
    fun observeSongsInPlaylist(playlistId: Long): Flow<List<SongEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Query("UPDATE playlists SET name = :newName WHERE id = :playlistId")
    suspend fun renamePlaylist(playlistId: Long, newName: String)

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addSongToPlaylist(crossRef: PlaylistSongCrossRef)

    @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId AND songId = :songId")
    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long)

    @Query("SELECT * FROM lyrics WHERE trackKey = :trackKey LIMIT 1")
    suspend fun getLyrics(trackKey: String): LyricsEntity?

    @Query("SELECT COUNT(*) FROM lyrics")
    fun observeLyricsCount(): Flow<Int>

    @Query("SELECT * FROM lyrics ORDER BY updatedAtMs DESC, trackKey ASC")
    fun observeAllLyrics(): Flow<List<LyricsEntity>>

    @Query("SELECT * FROM lyrics ORDER BY updatedAtMs DESC, trackKey ASC")
    suspend fun getAllLyricsSnapshot(): List<LyricsEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLyrics(lyrics: LyricsEntity)

    @Query("DELETE FROM lyrics WHERE trackKey = :trackKey")
    suspend fun deleteLyrics(trackKey: String)

    @Query("DELETE FROM lyrics")
    suspend fun clearAllLyrics()

    @Query("SELECT * FROM smart_playlists ORDER BY createdAtMs DESC, id ASC")
    fun observeSmartPlaylists(): Flow<List<SmartPlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSmartPlaylist(playlist: SmartPlaylistEntity): Long

    @Query("DELETE FROM smart_playlists WHERE id = :id")
    suspend fun deleteSmartPlaylist(id: Long)

    @Query("SELECT * FROM waveforms WHERE songId = :songId LIMIT 1")
    suspend fun getWaveform(songId: Long): WaveformEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWaveform(waveform: WaveformEntity)

    @Query("DELETE FROM waveforms WHERE songId = :songId")
    suspend fun deleteWaveform(songId: Long)

    @Query("DELETE FROM waveforms")
    suspend fun clearAllWaveforms()
}
