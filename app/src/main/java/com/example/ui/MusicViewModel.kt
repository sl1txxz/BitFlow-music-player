package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.SonoraApplication
import com.example.data.local.PlaylistSummary
import com.example.data.local.SongEntity
import com.example.data.model.AlbumGroup
import com.example.data.model.ArtistGroup
import com.example.data.model.RepeatMode
import com.example.data.model.SortOrder
import com.example.data.model.SyncResult
import com.example.data.model.sortSongs
import com.example.data.preferences.UserPreferences
import com.example.player.PlaybackUiState
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MusicLibraryUiState(
    val songs: List<SongEntity> = emptyList(),
    val allSongsCount: Int = 0,
    val recentSongs: List<SongEntity> = emptyList(),
    val mostPlayedSongs: List<SongEntity> = emptyList(),
    val albums: List<AlbumGroup> = emptyList(),
    val artists: List<ArtistGroup> = emptyList(),
    val favoriteSongs: List<SongEntity> = emptyList(),
    val playlists: List<PlaylistSummary> = emptyList(),
    val sortOrder: SortOrder = SortOrder.DATE_MODIFIED,
    val searchQuery: String = "",
    val isSyncing: Boolean = false,
    val hasAudioPermission: Boolean = false,
    val lastSyncMs: Long = 0L,
    val lastSyncResult: SyncResult? = null,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val dynamicColor: Boolean = false
)

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as SonoraApplication
    private val repository = app.musicRepository
    private val prefsRepository = app.preferencesRepository
    private val playbackController = app.playbackController

    private val _searchQuery = MutableStateFlow("")
    private val _isSyncing = MutableStateFlow(false)
    private val _hasPermission = MutableStateFlow(repository.hasAudioPermission())
    private val _lastSyncResult = MutableStateFlow<SyncResult?>(null)

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    val playbackState: StateFlow<PlaybackUiState> = playbackController.state

    private val baseLibraryFlow = combine(
        repository.allSongs,
        repository.favoriteSongs,
        repository.playlistSummaries,
        prefsRepository.preferencesFlow,
        _searchQuery
    ) { songs, favorites, playlists, prefs, query ->
        LibraryIntermediate(songs, favorites, playlists, prefs, query)
    }

    val uiState: StateFlow<MusicLibraryUiState> = combine(
        baseLibraryFlow,
        _isSyncing,
        _hasPermission,
        _lastSyncResult
    ) { inter, isSyncing, hasPermission, syncResult ->
        val filtered = filterSongs(inter.songs, inter.query)
        val sorted = sortSongs(filtered, inter.prefs.sortOrder)
        val albums = buildAlbums(inter.songs)
        val artists = buildArtists(inter.songs)
        val thirtyDaysAgoSec = (System.currentTimeMillis() / 1000L) - (30L * 24L * 3600L)
        val recentOrdered = inter.songs.sortedByDescending { it.dateAddedSec }
        val recentInWindow = recentOrdered.filter { it.dateAddedSec >= thirtyDaysAgoSec }
        val recentSongs = if (recentInWindow.isNotEmpty()) recentInWindow else recentOrdered
        val mostPlayedSongs = inter.songs.filter { it.playCount > 0 }.sortedByDescending { it.playCount }

        MusicLibraryUiState(
            songs = sorted,
            allSongsCount = inter.songs.size,
            recentSongs = recentSongs,
            mostPlayedSongs = mostPlayedSongs,
            albums = albums,
            artists = artists,
            favoriteSongs = inter.favorites,
            playlists = inter.playlists,
            sortOrder = inter.prefs.sortOrder,
            searchQuery = inter.query,
            isSyncing = isSyncing,
            hasAudioPermission = hasPermission,
            lastSyncMs = inter.prefs.lastSyncMs,
            lastSyncResult = syncResult,
            themeMode = inter.prefs.themeMode,
            dynamicColor = inter.prefs.dynamicColor
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MusicLibraryUiState(hasAudioPermission = repository.hasAudioPermission())
    )

    init {
        playbackController.connect()
        viewModelScope.launch {
            prefsRepository.preferencesFlow.collect { prefs ->
                playbackController.applyInitialModes(prefs.shuffleEnabled, prefs.repeatMode)
            }
        }
        if (repository.hasAudioPermission()) {
            syncDeviceMusic(runMediaScanner = false, silentIfNoChanges = true)
        }
    }

    fun refreshPermissionState() {
        val granted = repository.hasAudioPermission()
        _hasPermission.value = granted
        if (granted) {
            syncDeviceMusic(runMediaScanner = false, silentIfNoChanges = true)
        }
    }

    fun onPermissionResult(granted: Boolean) {
        _hasPermission.value = granted
        if (granted) {
            syncDeviceMusic(runMediaScanner = true, silentIfNoChanges = false)
        } else {
            viewModelScope.launch {
                _events.emit("Audio permission denied. You can still import music files manually.")
            }
        }
    }

    fun syncDeviceMusic(runMediaScanner: Boolean = true, silentIfNoChanges: Boolean = false) {
        if (_isSyncing.value) return
        viewModelScope.launch {
            _isSyncing.value = true
            try {
                _hasPermission.value = repository.hasAudioPermission()
                val result = repository.syncDeviceLibrary(runMediaScanner = runMediaScanner)
                _lastSyncResult.value = result
                val hasChanges = result.addedCount > 0 || result.updatedCount > 0 || result.removedCount > 0
                if (!silentIfNoChanges || hasChanges) {
                    _events.emit(result.summaryMessage())
                }
            } catch (e: Exception) {
                _events.emit("Sync failed: ${e.localizedMessage ?: "Unknown error"}")
            } finally {
                _isSyncing.value = false
            }
        }
    }

    fun importAudioFiles(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _isSyncing.value = true
            try {
                val result = repository.importAudioFiles(uris)
                _lastSyncResult.value = result
                _events.emit(result.summaryMessage())
            } catch (e: Exception) {
                _events.emit("Import failed: ${e.localizedMessage ?: "Unknown error"}")
            } finally {
                _isSyncing.value = false
            }
        }
    }

    fun importFolder(treeUri: Uri) {
        viewModelScope.launch {
            _isSyncing.value = true
            try {
                val result = repository.importFolder(treeUri)
                _lastSyncResult.value = result
                _events.emit(result.summaryMessage())
            } catch (e: Exception) {
                _events.emit("Folder import failed: ${e.localizedMessage ?: "Unknown error"}")
            } finally {
                _isSyncing.value = false
            }
        }
    }

    fun setSortOrder(sortOrder: SortOrder) {
        viewModelScope.launch {
            prefsRepository.setSortOrder(sortOrder)
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun playSong(song: SongEntity, queue: List<SongEntity> = uiState.value.songs) {
        val list = queue.ifEmpty { listOf(song) }
        val index = list.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
        playbackController.playQueue(list, index)
    }

    fun playAll(songs: List<SongEntity> = uiState.value.songs) {
        if (songs.isEmpty()) return
        playbackController.playQueue(songs, 0, shuffle = false)
        viewModelScope.launch { prefsRepository.setShuffleEnabled(false) }
    }

    fun shuffleAll(songs: List<SongEntity> = uiState.value.songs) {
        if (songs.isEmpty()) return
        val shuffled = songs.shuffled()
        playbackController.playQueue(shuffled, 0, shuffle = true)
        viewModelScope.launch { prefsRepository.setShuffleEnabled(true) }
    }

    fun playNext(song: SongEntity) {
        playbackController.playNext(song)
        viewModelScope.launch { _events.emit("Playing \"${song.title}\" next") }
    }

    fun addToQueue(song: SongEntity) {
        playbackController.addToQueue(song)
        viewModelScope.launch { _events.emit("Added \"${song.title}\" to queue") }
    }

    fun togglePlayPause() = playbackController.togglePlayPause()
    fun skipNext() = playbackController.skipNext()
    fun skipPrevious() = playbackController.skipPrevious()
    fun seekTo(positionMs: Long) = playbackController.seekTo(positionMs)
    fun skipToQueueIndex(index: Int) = playbackController.skipToQueueIndex(index)

    fun toggleShuffle() {
        val enabled = playbackController.toggleShuffle()
        viewModelScope.launch { prefsRepository.setShuffleEnabled(enabled) }
    }

    fun cycleRepeatMode() {
        val mode: RepeatMode = playbackController.cycleRepeatMode()
        viewModelScope.launch { prefsRepository.setRepeatMode(mode) }
    }

    fun toggleFavorite(song: SongEntity) {
        viewModelScope.launch {
            repository.setFavorite(song.id, !song.isFavorite)
        }
    }

    fun observeSongsInPlaylist(playlistId: Long): Flow<List<SongEntity>> =
        repository.observeSongsInPlaylist(playlistId)

    fun createPlaylist(name: String, initialSongId: Long? = null) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val playlistId = repository.createPlaylist(name)
            if (initialSongId != null) {
                repository.addSongToPlaylist(playlistId, initialSongId)
            }
            _events.emit("Created playlist \"$name\"")
        }
    }

    fun renamePlaylist(playlistId: Long, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            repository.renamePlaylist(playlistId, newName)
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            repository.deletePlaylist(playlistId)
            _events.emit("Playlist deleted")
        }
    }

    fun addSongToPlaylist(playlistId: Long, playlistName: String, song: SongEntity) {
        viewModelScope.launch {
            repository.addSongToPlaylist(playlistId, song.id)
            _events.emit("Added \"${song.title}\" to $playlistName")
        }
    }

    fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch {
            repository.removeSongFromPlaylist(playlistId, songId)
        }
    }

    fun setThemeMode(themeMode: AppThemeMode) {
        viewModelScope.launch { prefsRepository.setThemeMode(themeMode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setDynamicColor(enabled) }
    }

    private fun filterSongs(songs: List<SongEntity>, query: String): List<SongEntity> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return songs
        return songs.filter { song ->
            song.title.contains(trimmed, ignoreCase = true) ||
                song.artist.contains(trimmed, ignoreCase = true) ||
                song.album.contains(trimmed, ignoreCase = true) ||
                song.albumArtist.contains(trimmed, ignoreCase = true) ||
                song.composer.contains(trimmed, ignoreCase = true) ||
                song.folderName.contains(trimmed, ignoreCase = true)
        }
    }

    private fun buildAlbums(songs: List<SongEntity>): List<AlbumGroup> {
        return songs.groupBy { "${it.album}__${it.albumId}" }
            .map { (key, albumSongs) ->
                val first = albumSongs.first()
                AlbumGroup(
                    albumKey = key,
                    albumId = first.albumId,
                    title = first.album,
                    artist = first.albumArtist.ifBlank { first.artist },
                    year = albumSongs.maxOfOrNull { it.year } ?: 0,
                    artUri = albumSongs.firstNotNullOfOrNull { it.artUri },
                    songCount = albumSongs.size,
                    totalDurationMs = albumSongs.sumOf { it.durationMs }
                )
            }
            .sortedBy { it.title.lowercase() }
    }

    private fun buildArtists(songs: List<SongEntity>): List<ArtistGroup> {
        return songs.groupBy { it.artist }
            .map { (artistName, artistSongs) ->
                ArtistGroup(
                    artistName = artistName,
                    songCount = artistSongs.size,
                    albumCount = artistSongs.map { it.album }.distinct().size,
                    artUri = artistSongs.firstNotNullOfOrNull { it.artUri }
                )
            }
            .sortedBy { it.artistName.lowercase() }
    }

    private data class LibraryIntermediate(
        val songs: List<SongEntity>,
        val favorites: List<SongEntity>,
        val playlists: List<PlaylistSummary>,
        val prefs: UserPreferences,
        val query: String
    )
}
