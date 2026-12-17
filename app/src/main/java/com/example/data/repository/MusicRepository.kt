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
import com.example.data.sync.computeSyncDiff
import kotlinx.coroutines.flow.Flow

class MusicRepository(
    private val dao: MusicDao,
    private val scanner: DeviceMusicScanner,
    private val prefsRepository: UserPreferencesRepository
) {
    val allSongs: Flow<List<SongEntity>> = dao.observeAllSongs()
    val favoriteSongs: Flow<List<SongEntity>> = dao.observeFavoriteSongs()
    val playlistSummaries: Flow<List<PlaylistSummary>> = dao.observePlaylistSummaries()

    suspend fun getAllSongsSnapshot(): List<SongEntity> = dao.getAllSongsSnapshot()

    fun observeSongsInPlaylist(playlistId: Long): Flow<List<SongEntity>> =
        dao.observeSongsInPlaylist(playlistId)

    fun hasAudioPermission(): Boolean = scanner.hasAudioPermission()

    suspend fun syncDeviceLibrary(runMediaScanner: Boolean = true): SyncResult {
        if (runMediaScanner && scanner.hasAudioPermission()) {
            scanner.triggerMediaScanAndWait()
        }
        val scanned = scanner.scanMediaStoreAudio()
        val existing = dao.getSongsBySourceType(DeviceMusicScanner.SOURCE_MEDIA_STORE)
        val diff = computeSyncDiff(existingSongs = existing, scannedSongs = scanned)

        dao.applySyncChanges(
            toUpsert = diff.toUpsert,
            toDeleteIds = diff.toDeleteIds
        )

        val now = System.currentTimeMillis()
        prefsRepository.setLastSyncMs(now)

        val total = existing.size - diff.removedCount + diff.addedCount
        return SyncResult(
            addedCount = diff.addedCount,
            updatedCount = diff.updatedCount,
            removedCount = diff.removedCount,
            totalCount = total.coerceAtLeast(0),
            syncedAtMs = now
        )
    }

    suspend fun importAudioFiles(uris: List<Uri>): SyncResult {
        val scanned = scanner.extractSongsFromSafUris(uris)
        val existingSaf = dao.getSongsBySourceType(DeviceMusicScanner.SOURCE_SAF)
        val existingById = existingSaf.associateBy { it.id }

        val toUpsert = mutableListOf<SongEntity>()
        var added = 0
        var updated = 0
        for (item in scanned) {
            val prev = existingById[item.id]
            if (prev == null) {
                toUpsert.add(item)
                added++
            } else if (prev.hasMetadataChanged(item)) {
                toUpsert.add(
                    item.copy(
                        isFavorite = prev.isFavorite,
                        playCount = prev.playCount,
                        lastPlayedAt = prev.lastPlayedAt
                    )
                )
                updated++
            }
        }
        if (toUpsert.isNotEmpty()) {
            dao.upsertSongs(toUpsert)
        }
        val now = System.currentTimeMillis()
        prefsRepository.setLastSyncMs(now)
        return SyncResult(
            addedCount = added,
            updatedCount = updated,
            removedCount = 0,
            totalCount = scanned.size,
            syncedAtMs = now
        )
    }

    suspend fun importFolder(treeUri: Uri): SyncResult {
        val scanned = scanner.extractSongsFromSafTree(treeUri)
        val existingSaf = dao.getSongsBySourceType(DeviceMusicScanner.SOURCE_SAF)
        val existingById = existingSaf.associateBy { it.id }

        val toUpsert = mutableListOf<SongEntity>()
        var added = 0
        var updated = 0
        for (item in scanned) {
            val prev = existingById[item.id]
            if (prev == null) {
                toUpsert.add(item)
                added++
            } else if (prev.hasMetadataChanged(item)) {
                toUpsert.add(
                    item.copy(
                        isFavorite = prev.isFavorite,
                        playCount = prev.playCount,
                        lastPlayedAt = prev.lastPlayedAt
                    )
                )
                updated++
            }
        }
        if (toUpsert.isNotEmpty()) {
            dao.upsertSongs(toUpsert)
        }
        val now = System.currentTimeMillis()
        prefsRepository.setLastSyncMs(now)
        return SyncResult(
            addedCount = added,
            updatedCount = updated,
            removedCount = 0,
            totalCount = scanned.size,
            syncedAtMs = now
        )
    }

    suspend fun setFavorite(songId: Long, favorite: Boolean) {
        dao.setFavorite(songId, favorite)
    }

    suspend fun toggleFavorite(songId: Long): Boolean? {
        val current = dao.getSongById(songId)?.isFavorite ?: return null
        val next = !current
        dao.setFavorite(songId, next)
        return next
    }

    suspend fun recordPlay(songId: Long) {
        dao.recordPlay(songId, System.currentTimeMillis())
    }

    suspend fun createPlaylist(name: String): Long {
        return dao.insertPlaylist(PlaylistEntity(name = name.trim()))
    }

    suspend fun renamePlaylist(playlistId: Long, newName: String) {
        dao.renamePlaylist(playlistId, newName.trim())
    }

    suspend fun deletePlaylist(playlistId: Long) {
        dao.deletePlaylist(playlistId)
    }

    suspend fun addSongToPlaylist(playlistId: Long, songId: Long) {
        dao.addSongToPlaylist(PlaylistSongCrossRef(playlistId = playlistId, songId = songId))
    }

    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        dao.removeSongFromPlaylist(playlistId = playlistId, songId = songId)
    }

    suspend fun updateTrackMetadata(songId: Long, title: String, artist: String, album: String) {
        val cleanTitle = title.trim()
        val cleanArtist = artist.trim().ifBlank { "Unknown Artist" }
        val cleanAlbum = album.trim().ifBlank { "Unknown Album" }
        if (cleanTitle.isNotBlank()) {
            dao.updateTrackMetadata(songId, cleanTitle, cleanArtist, cleanAlbum)
        }
    }

    fun observeLyricsCount(): Flow<Int> = dao.observeLyricsCount()

    suspend fun clearAllLyrics() {
        dao.clearAllLyrics()
    }
}
