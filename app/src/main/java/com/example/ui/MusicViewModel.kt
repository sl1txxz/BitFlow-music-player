package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.SonoraApplication
import com.example.data.local.PlaylistSummary
import com.example.data.local.SongEntity
import com.example.data.lyrics.LyricsContent
import com.example.data.lyrics.LyricsSource
import com.example.data.lyrics.cleanArtistName
import com.example.data.lyrics.cleanTrackTitle
import com.example.data.lyrics.extractTranslatableLyricLines
import com.example.data.model.AlbumGroup
import com.example.data.model.ArtistGroup
import com.example.data.model.RepeatMode
import com.example.data.model.SortOrder
import com.example.data.model.SyncResult
import com.example.data.model.sortSongs
import com.example.data.preferences.NowPlayingButtonOrder
import com.example.data.preferences.NowPlayingControlsAlignment
import com.example.data.preferences.NowPlayingControlsPlacement
import com.example.data.preferences.NowPlayingLyricsPlacement
import com.example.data.preferences.SettingsBackupCodec
import com.example.data.preferences.UserPreferences
import com.example.player.PlaybackUiState
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.NowPlayingLook
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class MusicLibraryUiState(
    val songs: List<SongEntity> = emptyList(),
    val allSongs: List<SongEntity> = emptyList(),
    val allSongsCount: Int = 0,
    val albums: List<AlbumGroup> = emptyList(),
    val artists: List<ArtistGroup> = emptyList(),
    val recentSongs: List<SongEntity> = emptyList(),
    val mostPlayedSongs: List<SongEntity> = emptyList(),
    val favoriteSongs: List<SongEntity> = emptyList(),
    val playlists: List<PlaylistSummary> = emptyList(),
    val sortOrder: SortOrder = SortOrder.DATE_MODIFIED,
    val searchQuery: String = "",
    val isSyncing: Boolean = false,
    val hasAudioPermission: Boolean = false,
    val lastSyncMs: Long = 0L,
    val lastSyncResult: SyncResult? = null,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val dynamicColor: Boolean = true,
    val albumArtTheme: Boolean = false,
    val nowPlayingLook: NowPlayingLook = NowPlayingLook.DEFAULT,
    val preferredLyricsSource: LyricsSource = LyricsSource.AUTO,
    val autoFetchLyrics: Boolean = true,
    val albumArtScale: Float = 1.0f,
    val controlsPlacement: NowPlayingControlsPlacement = NowPlayingControlsPlacement.BELOW_SEEK_BAR,
    val controlsAlignment: NowPlayingControlsAlignment = NowPlayingControlsAlignment.CENTER,
    val buttonOrder: NowPlayingButtonOrder = NowPlayingButtonOrder.PREV_PLAY_NEXT,
    val controlsAlpha: Float = 1.0f,
    val lyricsPlacement: NowPlayingLyricsPlacement = NowPlayingLyricsPlacement.BELOW_SEEK_BAR,
    val lyricsAlignment: NowPlayingControlsAlignment = NowPlayingControlsAlignment.LEFT
)

data class LyricsUiState(
    val queryTitle: String = "",
    val queryArtist: String = "",
    val selectedSource: LyricsSource = LyricsSource.AUTO,
    val lyricsContent: LyricsContent? = null,
    val isFetching: Boolean = false,
    val errorMessage: String? = null,
    val showEnglishTranslation: Boolean = false,
    val isTranslating: Boolean = false,
    val translationError: String? = null,
    val translationNote: String? = null
)

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as SonoraApplication
    private val repository = app.musicRepository
    private val lyricsRepository = app.lyricsRepository
    private val lyricsTranslator = app.lyricsTranslator
    private val prefsRepository = app.preferencesRepository
    private val playbackController = app.playbackController

    private val _searchQuery = MutableStateFlow("")
    private val _isSyncing = MutableStateFlow(false)
    private val _hasPermission = MutableStateFlow(repository.hasAudioPermission())
    private val _lastSyncResult = MutableStateFlow<SyncResult?>(null)

    private val _lyricsState = MutableStateFlow(LyricsUiState())
    val lyricsState: StateFlow<LyricsUiState> = _lyricsState.asStateFlow()
    private var lyricsFetchJob: Job? = null
    private var lyricsTranslationJob: Job? = null

    val cachedLyricsCount: StateFlow<Int> = repository.observeLyricsCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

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
            allSongs = inter.songs,
            allSongsCount = inter.songs.size,
            albums = albums,
            artists = artists,
            recentSongs = recentSongs,
            mostPlayedSongs = mostPlayedSongs,
            favoriteSongs = inter.favorites,
            playlists = inter.playlists,
            sortOrder = inter.prefs.sortOrder,
            searchQuery = inter.query,
            isSyncing = isSyncing,
            hasAudioPermission = hasPermission,
            lastSyncMs = inter.prefs.lastSyncMs,
            lastSyncResult = syncResult,
            themeMode = inter.prefs.themeMode,
            dynamicColor = inter.prefs.dynamicColor,
            albumArtTheme = inter.prefs.albumArtTheme,
            nowPlayingLook = inter.prefs.nowPlayingLook,
            preferredLyricsSource = inter.prefs.preferredLyricsSource,
            autoFetchLyrics = inter.prefs.autoFetchLyrics,
            albumArtScale = inter.prefs.albumArtScale,
            controlsPlacement = inter.prefs.controlsPlacement,
            controlsAlignment = inter.prefs.controlsAlignment,
            buttonOrder = inter.prefs.buttonOrder,
            controlsAlpha = inter.prefs.controlsAlpha,
            lyricsPlacement = inter.prefs.lyricsPlacement,
            lyricsAlignment = inter.prefs.lyricsAlignment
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
                playbackController.applyInitialPreferences(
                    shuffleEnabled = prefs.shuffleEnabled,
                    repeatMode = prefs.repeatMode,
                    speed = prefs.playbackSpeed,
                    pitch = prefs.playbackPitch
                )
                _lyricsState.update { it.copy(selectedSource = prefs.preferredLyricsSource) }
            }
        }
        viewModelScope.launch {
            playbackController.playbackErrors.collect { err ->
                _events.emit(err)
            }
        }
        viewModelScope.launch {
            playbackController.state
                .map { it.currentSong }
                .distinctUntilChanged { a, b ->
                    a?.id == b?.id && a?.title == b?.title && a?.artist == b?.artist
                }
                .collect { song ->
                    if (song != null) {
                        loadCachedAndAutoFetchLyrics(song)
                    }
                }
        }
        if (repository.hasAudioPermission()) {
            syncDeviceMusic(runMediaScanner = false, silentIfNoChanges = true)
        }
    }

    // Device Library Sync & Permissions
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
            val startMs = System.currentTimeMillis()
            try {
                _hasPermission.value = repository.hasAudioPermission()
                val result = repository.syncDeviceLibrary(runMediaScanner = runMediaScanner)
                if (!silentIfNoChanges) {
                    val elapsed = System.currentTimeMillis() - startMs
                    if (elapsed < 750L) {
                        delay(750L - elapsed)
                    }
                }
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

    fun editTrackMetadata(
        songId: Long,
        title: String,
        artist: String,
        album: String,
        refetchLyrics: Boolean = true
    ) {
        val cleanTitle = title.trim()
        val cleanArtist = artist.trim().ifBlank { "Unknown Artist" }
        val cleanAlbum = album.trim().ifBlank { "Unknown Album" }
        if (cleanTitle.isBlank()) return

        viewModelScope.launch {
            repository.updateTrackMetadata(songId, cleanTitle, cleanArtist, cleanAlbum)
            playbackController.updateCurrentSongMetadata(songId, cleanTitle, cleanArtist, cleanAlbum)
            _lyricsState.update {
                it.copy(
                    queryTitle = cleanTitle,
                    queryArtist = cleanArtistName(cleanArtist),
                    lyricsContent = null,
                    errorMessage = null
                )
            }
            if (refetchLyrics) {
                fetchLyrics()
            }
            _events.emit("Updated track info: \"$cleanTitle\"")
        }
    }

    fun setSortOrder(sortOrder: SortOrder) {
        viewModelScope.launch { prefsRepository.setSortOrder(sortOrder) }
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

    fun cycleRepeatMode(): RepeatMode {
        val mode = playbackController.cycleRepeatMode()
        viewModelScope.launch { prefsRepository.setRepeatMode(mode) }
        return mode
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = playbackController.setPlaybackSpeed(speed)
        viewModelScope.launch { prefsRepository.setPlaybackSpeed(clamped) }
    }

    fun setPlaybackPitch(pitch: Float) {
        val clamped = playbackController.setPlaybackPitch(pitch)
        viewModelScope.launch { prefsRepository.setPlaybackPitch(clamped) }
    }

    fun resetAudioParameters() {
        playbackController.resetPlaybackParameters()
        viewModelScope.launch {
            prefsRepository.setPlaybackSpeed(1.0f)
            prefsRepository.setPlaybackPitch(1.0f)
        }
    }

    fun toggleFavorite(song: SongEntity) {
        viewModelScope.launch {
            val nextFavorite = repository.toggleFavorite(song.id) ?: run {
                val currentlyFavorite = uiState.value.favoriteSongs.any { it.id == song.id } ||
                    (playbackController.state.value.currentSong?.takeIf { it.id == song.id }?.isFavorite
                        ?: song.isFavorite)
                val fallbackNext = !currentlyFavorite
                repository.setFavorite(song.id, fallbackNext)
                fallbackNext
            }
            playbackController.updateSongFavorite(song.id, nextFavorite)
        }
    }

    // Lyrics actions
    fun setLyricsQueryTitle(title: String) {
        _lyricsState.update { it.copy(queryTitle = title, errorMessage = null) }
    }

    fun setLyricsQueryArtist(artist: String) {
        _lyricsState.update { it.copy(queryArtist = artist, errorMessage = null) }
    }

    fun setLyricsSource(source: LyricsSource) {
        _lyricsState.update { it.copy(selectedSource = source) }
    }

    fun setPreferredLyricsSource(source: LyricsSource) {
        viewModelScope.launch { prefsRepository.setPreferredLyricsSource(source) }
        _lyricsState.update { it.copy(selectedSource = source) }
    }

    fun setAutoFetchLyrics(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setAutoFetchLyrics(enabled) }
    }

    fun clearAllCachedLyrics() {
        viewModelScope.launch {
            repository.clearAllLyrics()
            _lyricsState.update { it.copy(lyricsContent = null, errorMessage = null) }
            _events.emit("Cleared cached offline lyrics")
        }
    }

    fun useCurrentTrackForLyrics() {
        val song = playbackState.value.currentSong ?: return
        viewModelScope.launch {
            loadCachedAndAutoFetchLyrics(song)
        }
    }

    fun ensureLyricsLoadedForCurrentSong() {
        val song = playbackState.value.currentSong ?: return
        viewModelScope.launch {
            val cleanedArtist = cleanArtistName(song.artist)
            val current = _lyricsState.value
            val sameTrack = current.queryTitle.trim().equals(song.title.trim(), ignoreCase = true) &&
                current.queryArtist.trim().equals(cleanedArtist, ignoreCase = true)

            if (!sameTrack) {
                loadCachedAndAutoFetchLyrics(song)
            } else if (current.lyricsContent == null && !current.isFetching && current.queryTitle.isNotBlank()) {
                fetchLyrics()
            }
        }
    }

    fun fetchLyrics() {
        val state = _lyricsState.value
        val title = state.queryTitle.trim()
        val artist = state.queryArtist.trim()
        if (title.isBlank()) return

        val activeSong = playbackState.value.currentSong
        val matchesActiveSong = activeSong != null && (
            activeSong.title.equals(title, ignoreCase = true) ||
                cleanTrackTitle(activeSong.title).equals(cleanTrackTitle(title), ignoreCase = true)
            )
        val album = if (activeSong != null && matchesActiveSong) activeSong.album else ""
        val durationSec = if (activeSong != null && matchesActiveSong) activeSong.durationMs / 1000L else 0L

        lyricsFetchJob?.cancel()
        lyricsTranslationJob?.cancel()
        lyricsFetchJob = viewModelScope.launch {
            _lyricsState.update {
                it.copy(
                    isFetching = true,
                    errorMessage = null,
                    isTranslating = false,
                    translationError = null,
                    translationNote = null
                )
            }
            val result = lyricsRepository.fetchLyrics(
                title = title,
                artist = artist,
                album = album,
                durationSec = durationSec,
                source = state.selectedSource
            )
            result.fold(
                onSuccess = { content ->
                    _lyricsState.update {
                        it.copy(
                            lyricsContent = content,
                            isFetching = false,
                            errorMessage = null
                        )
                    }
                    if (_lyricsState.value.showEnglishTranslation && !content.hasEnglishTranslations) {
                        translateCurrentLyricsToEnglish()
                    }
                },
                onFailure = { error ->
                    _lyricsState.update {
                        it.copy(
                            isFetching = false,
                            errorMessage = error.message ?: "Unable to fetch lyrics."
                        )
                    }
                }
            )
        }
    }

    fun toggleEnglishTranslation() {
        val current = _lyricsState.value
        val nextShow = !current.showEnglishTranslation
        _lyricsState.update {
            it.copy(
                showEnglishTranslation = nextShow,
                translationError = null,
                translationNote = null
            )
        }
        val content = current.lyricsContent
        if (nextShow && content != null && !content.hasEnglishTranslations && !current.isTranslating) {
            translateCurrentLyricsToEnglish()
        }
    }

    fun translateCurrentLyricsToEnglish() {
        val content = _lyricsState.value.lyricsContent ?: return
        val lines = extractTranslatableLyricLines(content)
        if (lines.isEmpty()) return
        val targetTrackKey = content.trackKey

        lyricsTranslationJob?.cancel()
        lyricsTranslationJob = viewModelScope.launch {
            _lyricsState.update {
                it.copy(
                    showEnglishTranslation = true,
                    isTranslating = true,
                    translationError = null,
                    translationNote = null
                )
            }
            val result = lyricsTranslator.translateLinesToEnglish(lines)
            result.fold(
                onSuccess = { translations ->
                    if (translations.isNotEmpty()) {
                        lyricsRepository.saveEnglishTranslations(
                            title = content.title,
                            artist = content.artist,
                            translations = translations
                        )
                    }
                    _lyricsState.update { latest ->
                        val activeContent = latest.lyricsContent
                        if (activeContent?.trackKey == targetTrackKey) {
                            latest.copy(
                                lyricsContent = activeContent.copy(englishTranslations = translations),
                                isTranslating = false,
                                translationError = null,
                                translationNote = if (translations.isEmpty()) "Lyrics are already in English." else null
                            )
                        } else {
                            latest.copy(isTranslating = false)
                        }
                    }
                },
                onFailure = { error ->
                    _lyricsState.update {
                        it.copy(
                            isTranslating = false,
                            translationError = error.message ?: "Unable to translate lyrics to English.",
                            translationNote = null
                        )
                    }
                }
            )
        }
    }

    fun saveCustomLyrics(rawText: String) {
        val state = _lyricsState.value
        if (state.queryTitle.isBlank()) return
        viewModelScope.launch {
            val saved = lyricsRepository.saveCustomLyrics(
                title = state.queryTitle,
                artist = state.queryArtist,
                rawText = rawText
            )
            _lyricsState.update {
                it.copy(
                    lyricsContent = saved,
                    errorMessage = null,
                    translationError = null,
                    translationNote = null
                )
            }
            if (_lyricsState.value.showEnglishTranslation) {
                translateCurrentLyricsToEnglish()
            }
            _events.emit("Saved lyrics for \"${saved.title}\"")
        }
    }

    fun clearCachedLyrics() {
        val state = _lyricsState.value
        if (state.queryTitle.isBlank()) return
        lyricsTranslationJob?.cancel()
        viewModelScope.launch {
            lyricsRepository.clearCachedLyrics(state.queryTitle, state.queryArtist)
            _lyricsState.update {
                it.copy(
                    lyricsContent = null,
                    errorMessage = null,
                    isTranslating = false,
                    translationError = null,
                    translationNote = null
                )
            }
        }
    }

    private suspend fun loadCachedAndAutoFetchLyrics(song: SongEntity) {
        lyricsFetchJob?.cancel()
        lyricsTranslationJob?.cancel()
        val cleanArtist = cleanArtistName(song.artist)
        val cached = lyricsRepository.getCachedLyrics(song.title, cleanArtist)
        _lyricsState.update {
            it.copy(
                queryTitle = song.title,
                queryArtist = cleanArtist,
                lyricsContent = cached,
                isFetching = false,
                errorMessage = null,
                isTranslating = false,
                translationError = null,
                translationNote = null
            )
        }
        if (cached == null && uiState.value.autoFetchLyrics && song.title.isNotBlank()) {
            fetchLyrics()
        } else if (cached != null && _lyricsState.value.showEnglishTranslation && !cached.hasEnglishTranslations) {
            translateCurrentLyricsToEnglish()
        }
    }

    // Playlists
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
        viewModelScope.launch { repository.renamePlaylist(playlistId, newName) }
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
        viewModelScope.launch { repository.removeSongFromPlaylist(playlistId, songId) }
    }

    fun setThemeMode(themeMode: AppThemeMode) {
        viewModelScope.launch { prefsRepository.setThemeMode(themeMode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setDynamicColor(enabled) }
    }

    fun setAlbumArtTheme(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setAlbumArtTheme(enabled) }
    }

    fun setNowPlayingLook(look: NowPlayingLook) {
        viewModelScope.launch { prefsRepository.setNowPlayingLook(look) }
    }

    fun setAlbumArtScale(scale: Float) {
        viewModelScope.launch { prefsRepository.setAlbumArtScale(scale) }
    }

    fun setControlsPlacement(placement: NowPlayingControlsPlacement) {
        viewModelScope.launch { prefsRepository.setControlsPlacement(placement) }
    }

    fun setControlsAlignment(alignment: NowPlayingControlsAlignment) {
        viewModelScope.launch { prefsRepository.setControlsAlignment(alignment) }
    }

    fun setButtonOrder(order: NowPlayingButtonOrder) {
        viewModelScope.launch { prefsRepository.setButtonOrder(order) }
    }

    fun setControlsAlpha(alpha: Float) {
        viewModelScope.launch { prefsRepository.setControlsAlpha(alpha) }
    }

    fun setLyricsPlacement(placement: NowPlayingLyricsPlacement) {
        viewModelScope.launch { prefsRepository.setLyricsPlacement(placement) }
    }

    fun setLyricsAlignment(alignment: NowPlayingControlsAlignment) {
        viewModelScope.launch { prefsRepository.setLyricsAlignment(alignment) }
    }

    fun resetNowPlayingCustomization() {
        viewModelScope.launch {
            prefsRepository.setAlbumArtScale(1.0f)
            prefsRepository.setControlsPlacement(NowPlayingControlsPlacement.BELOW_SEEK_BAR)
            prefsRepository.setControlsAlignment(NowPlayingControlsAlignment.CENTER)
            prefsRepository.setButtonOrder(NowPlayingButtonOrder.PREV_PLAY_NEXT)
            prefsRepository.setControlsAlpha(1.0f)
            prefsRepository.setLyricsPlacement(NowPlayingLyricsPlacement.BELOW_SEEK_BAR)
            prefsRepository.setLyricsAlignment(NowPlayingControlsAlignment.LEFT)
        }
    }

    fun backupSettingsToUri(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val snapshot = prefsRepository.getSnapshot()
                val json = SettingsBackupCodec.exportToJson(snapshot)
                withContext(Dispatchers.IO) {
                    app.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                        out.flush()
                    } ?: error("Unable to open backup destination")
                }
            }.onSuccess {
                _events.emit("Settings backup saved successfully")
            }.onFailure { err ->
                _events.emit("Backup failed: ${err.localizedMessage ?: "Unable to write file"}")
            }
        }
    }

    fun restoreSettingsFromUri(uri: Uri) {
        viewModelScope.launch {
            val readResult = runCatching {
                withContext(Dispatchers.IO) {
                    app.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText()
                    } ?: error("Unable to read selected backup file")
                }
            }
            readResult.fold(
                onSuccess = { json -> restoreSettingsFromJson(json) },
                onFailure = { err ->
                    _events.emit("Restore failed: ${err.localizedMessage ?: "Unable to read file"}")
                }
            )
        }
    }

    suspend fun restoreSettingsFromJson(rawJson: String): Boolean {
        val parsed = SettingsBackupCodec.importFromJson(rawJson)
        return parsed.fold(
            onSuccess = { restored ->
                prefsRepository.restorePreferences(restored)
                _events.emit("Settings restored from backup")
                true
            },
            onFailure = { err ->
                _events.emit("Invalid backup file: ${err.localizedMessage ?: "Parse error"}")
                false
            }
        )
    }

    private fun filterSongs(songs: List<SongEntity>, query: String): List<SongEntity> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return songs
        return songs.filter { song ->
            song.title.contains(trimmed, ignoreCase = true) ||
                song.artist.contains(trimmed, ignoreCase = true) ||
                song.album.contains(trimmed, ignoreCase = true) ||
                song.composer.contains(trimmed, ignoreCase = true) ||
                song.folderName.contains(trimmed, ignoreCase = true)
        }
    }

    private fun buildAlbums(songs: List<SongEntity>): List<AlbumGroup> {
        return songs.groupBy { albumGroupKey(it) }
            .map { (key, list) ->
                val rep = list.first()
                AlbumGroup(
                    albumKey = key,
                    albumId = rep.albumId,
                    title = rep.album.ifBlank { "Unknown Album" },
                    artist = rep.albumArtist.ifBlank { rep.artist },
                    year = list.maxOfOrNull { it.year } ?: 0,
                    artUri = list.firstNotNullOfOrNull { it.artUri },
                    songCount = list.size,
                    totalDurationMs = list.sumOf { it.durationMs }
                )
            }
            .sortedBy { it.title.lowercase() }
    }

    private fun buildArtists(songs: List<SongEntity>): List<ArtistGroup> {
        return songs.groupBy { it.artist.ifBlank { "Unknown Artist" } }
            .map { (artistName, list) ->
                ArtistGroup(
                    artistName = artistName,
                    songCount = list.size,
                    albumCount = list.map { albumGroupKey(it) }.distinct().size,
                    artUri = list.firstNotNullOfOrNull { it.artUri }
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

fun albumGroupKey(song: SongEntity): String {
    return if (song.albumId > 0L) {
        "id_${song.albumId}"
    } else {
        "name_${song.album.trim().lowercase()}_${song.artist.trim().lowercase()}"
    }
}
