package com.example.data.repository

import android.net.Uri
import com.example.data.local.MusicDao
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistSongCrossRef
import com.example.data.local.PlaylistSummary
import com.example.data.local.SongEntity
import com.example.data.model.SyncResult
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.sync.DeviceMusicScanner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class MusicRepository(
    private val dao: MusicDao,
    private val scanner: DeviceMusicScanner,
    private val preferencesRepository: UserPreferencesRepository
) {
    val allSongs: Flow<List<SongEntity>> = dao.observeAllSongs()
    val favoriteSongs: Flow<List<SongEntity>> = dao.observeFavoriteSongs()
    val playlistSummaries: Flow<List<PlaylistSummary>> = dao.observePlaylistSummaries()

    fun hasAudioPermission(): Boolean = scanner.hasAudioPermission()

    fun observeLyricsCount(): Flow<Int> = dao.observeLyricsCount()

    fun observeSongsInPlaylist(playlistId: Long): Flow<List<SongEntity>> =
        dao.observeSongsInPlaylist(playlistId)

    suspend fun getAllSongsSnapshot(): List<SongEntity> = withContext(Dispatchers.IO) {
        dao.getAllSongsSnapshot()
    }

    suspend fun syncDeviceLibrary(runMediaScanner: Boolean = true): SyncResult =
        withContext(Dispatchers.IO) {
            if (!scanner.hasAudioPermission()) {
                return@withContext SyncResult(permissionMissing = true)
            }
            if (runMediaScanner) {
                scanner.triggerMediaScanAndWait()
            }
            val scanned = scanner.scanMediaStoreAudio()
            val existingMediaStore = dao.getSongsBySourceType(DeviceMusicScanner.SOURCE_MEDIA_STORE)
            val existingById = existingMediaStore.associateBy { it.id }

            val toUpsert = mutableListOf<SongEntity>()
            var addedCount = 0
            var updatedCount = 0

            val scannedIds = HashSet<Long>(scanned.size)
            for (fresh in scanned) {
                scannedIds.add(fresh.id)
                val existing = existingById[fresh.id]
                if (existing == null) {
                    addedCount++
                    toUpsert.add(fresh)
                } else {
                    val merged = fresh.copy(
                        title = if (existing.metadataEdited) existing.title else fresh.title,
                        artist = if (existing.metadataEdited) existing.artist else fresh.artist,
                        album = if (existing.metadataEdited) existing.album else fresh.album,
                        albumArtist = if (existing.metadataEdited) existing.albumArtist else fresh.albumArtist,
                        genre = if (existing.metadataEdited) existing.genre else fresh.genre,
                        isFavorite = existing.isFavorite,
                        playCount = existing.playCount,
                        lastPlayedAt = existing.lastPlayedAt,
                        artUri = fresh.artUri ?: existing.artUri,
                        customArtUri = existing.customArtUri,
                        metadataEdited = existing.metadataEdited
                    )
                    if (merged != existing) {
                        updatedCount++
                        toUpsert.add(merged)
                    }
                }
            }

            val toDeleteIds = existingMediaStore
                .filter { it.id !in scannedIds }
                .map { it.id }

            dao.applySyncChanges(toUpsert = toUpsert, toDeleteIds = toDeleteIds)
            preferencesRepository.setLastSyncMs(System.currentTimeMillis())

            val total = dao.getAllSongsSnapshot().size
            SyncResult(
                addedCount = addedCount,
                updatedCount = updatedCount,
                removedCount = toDeleteIds.size,
                totalCount = total
            )
        }

    suspend fun importAudioFiles(uris: List<Uri>): SyncResult = withContext(Dispatchers.IO) {
        val extracted = scanner.extractSongsFromSafUris(uris)
        upsertSafSongs(extracted)
    }

    suspend fun importFolder(treeUri: Uri): SyncResult = withContext(Dispatchers.IO) {
        val extracted = scanner.extractSongsFromSafTree(treeUri)
        upsertSafSongs(extracted)
    }

    private suspend fun upsertSafSongs(songs: List<SongEntity>): SyncResult {
        if (songs.isEmpty()) {
            return SyncResult(totalCount = dao.getAllSongsSnapshot().size)
        }
        val existingById = dao.getAllSongsSnapshot().associateBy { it.id }
        var added = 0
        var updated = 0
        val mergedList = songs.map { fresh ->
            val existing = existingById[fresh.id]
            if (existing == null) {
                added++
                fresh
            } else {
                updated++
                fresh.copy(
                    title = if (existing.metadataEdited) existing.title else fresh.title,
                    artist = if (existing.metadataEdited) existing.artist else fresh.artist,
                    album = if (existing.metadataEdited) existing.album else fresh.album,
                    albumArtist = if (existing.metadataEdited) existing.albumArtist else fresh.albumArtist,
                    genre = if (existing.metadataEdited) existing.genre else fresh.genre,
                    isFavorite = existing.isFavorite,
                    playCount = existing.playCount,
                    lastPlayedAt = existing.lastPlayedAt,
                    artUri = fresh.artUri ?: existing.artUri,
                    customArtUri = existing.customArtUri,
                    metadataEdited = existing.metadataEdited
                )
            }
        }
        dao.upsertSongs(mergedList)
        return SyncResult(
            addedCount = added,
            updatedCount = updated,
            totalCount = dao.getAllSongsSnapshot().size
        )
    }

    suspend fun toggleFavorite(songId: Long): Boolean? = withContext(Dispatchers.IO) {
        val song = dao.getSongById(songId) ?: return@withContext null
        val next = !song.isFavorite
        dao.setFavorite(songId, next)
        next
    }

    suspend fun setFavorite(songId: Long, favorite: Boolean) = withContext(Dispatchers.IO) {
        dao.setFavorite(songId, favorite)
    }

    suspend fun recordPlay(songId: Long) = withContext(Dispatchers.IO) {
        dao.recordPlay(songId, System.currentTimeMillis())
    }

    suspend fun updateTrackMetadata(
        songId: Long,
        title: String,
        artist: String,
        album: String,
        albumArtist: String,
        genre: String,
        customArtUri: String?
    ) = withContext(Dispatchers.IO) {
        dao.updateTrackMetadata(songId, title, artist, album, albumArtist, genre, customArtUri)
    }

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
    ) = withContext(Dispatchers.IO) {
        dao.updateFullTrackTags(
            songId = songId,
            title = title,
            artist = artist,
            album = album,
            albumArtist = albumArtist,
            composer = composer,
            genre = genre,
            year = year,
            trackNumber = trackNumber,
            customArtUri = customArtUri
        )
    }

    suspend fun createPlaylist(name: String): Long = withContext(Dispatchers.IO) {
        dao.insertPlaylist(PlaylistEntity(name = name.trim()))
    }

    suspend fun renamePlaylist(playlistId: Long, newName: String) = withContext(Dispatchers.IO) {
        dao.renamePlaylist(playlistId, newName.trim())
    }

    suspend fun deletePlaylist(playlistId: Long) = withContext(Dispatchers.IO) {
        dao.deletePlaylist(playlistId)
    }

    suspend fun addSongToPlaylist(playlistId: Long, songId: Long) = withContext(Dispatchers.IO) {
        dao.addSongToPlaylist(PlaylistSongCrossRef(playlistId = playlistId, songId = songId))
    }

    suspend fun addSongsToPlaylist(playlistId: Long, songIds: List<Long>) = withContext(Dispatchers.IO) {
        songIds.distinct().forEach { songId ->
            dao.addSongToPlaylist(PlaylistSongCrossRef(playlistId = playlistId, songId = songId))
        }
    }

    suspend fun deleteSongsByIds(songIds: List<Long>) = withContext(Dispatchers.IO) {
        if (songIds.isNotEmpty()) {
            dao.deleteSongsByIds(songIds)
        }
    }

    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) = withContext(Dispatchers.IO) {
        dao.removeSongFromPlaylist(playlistId, songId)
    }

    suspend fun clearAllLyrics() = withContext(Dispatchers.IO) {
        dao.clearAllLyrics()
    }

    fun observeSmartPlaylists(): Flow<List<com.example.data.local.SmartPlaylistEntity>> =
        dao.observeSmartPlaylists()

    suspend fun upsertSmartPlaylist(playlist: com.example.data.local.SmartPlaylistEntity): Long =
        withContext(Dispatchers.IO) {
            dao.upsertSmartPlaylist(playlist)
        }

    suspend fun deleteSmartPlaylist(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteSmartPlaylist(id)
    }
}
