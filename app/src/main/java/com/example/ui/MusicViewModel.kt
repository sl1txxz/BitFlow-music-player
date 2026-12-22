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
import com.example.data.model.AlbumGroup
import com.example.data.model.ArtistGroup
import com.example.data.model.RepeatMode
import com.example.data.model.SortOrder
import com.example.data.model.SyncResult
import com.example.data.model.sortSongs
import com.example.data.local.effectiveArtUri
import com.example.data.preferences.HomeSectionId
import com.example.data.preferences.NowPlayingBackdropStyle
import com.example.data.preferences.NowPlayingButtonOrder
import com.example.data.preferences.NowPlayingControlsAlignment
import com.example.data.preferences.NowPlayingControlsPlacement
import com.example.data.preferences.NowPlayingLyricsPlacement
import com.example.data.preferences.NowPlayingPlayButtonShape
import com.example.data.preferences.NowPlayingSeekBarStyle
import com.example.data.preferences.SettingsBackupCodec
import com.example.ui.components.clearPersistedCustomBackground
import com.example.ui.components.clearPersistedCustomHeaderGif
import com.example.ui.components.clearPersistedHomeCustomBanner
import com.example.ui.components.clearPersistedHomeUserAvatar
import com.example.ui.components.clearSongCustomCover
import com.example.ui.components.persistCustomBackgroundImage
import com.example.ui.components.persistCustomHeaderGif
import com.example.ui.components.persistHomeCustomBanner
import com.example.ui.components.persistHomeUserAvatar
import com.example.ui.components.persistSongCustomCover
import com.example.data.preferences.UserPreferences
import com.example.player.BackgroundPlaybackHelper
import com.example.player.EqualizerSpec
import com.example.player.PlaybackProgress
import com.example.player.PlaybackUiState
import com.example.ui.theme.AnimationIntensity
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.HapticStrength
import com.example.ui.theme.HomeStyle
import com.example.ui.theme.MiniPlayerStyle
import com.example.ui.theme.NavigationStyle
import com.example.ui.theme.NowPlayingAccentMode
import com.example.ui.theme.NowPlayingLook
import com.example.widget.EchoXLyricsWidgetProvider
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
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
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
    val historySongs: List<SongEntity> = emptyList(),
    val favoriteSongs: List<SongEntity> = emptyList(),
    val playlists: List<PlaylistSummary> = emptyList(),
    val sortOrder: SortOrder = SortOrder.DATE_MODIFIED,
    val searchQuery: String = "",
    val isSyncing: Boolean = false,
    val hasAudioPermission: Boolean = false,
    val lastSyncMs: Long = 0L,
    val lastSyncResult: SyncResult? = null,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val dynamicColor: Boolean = false,
    val albumArtTheme: Boolean = false,
    val nowPlayingLook: NowPlayingLook = NowPlayingLook.DEFAULT,
    val miniPlayerStyle: MiniPlayerStyle = MiniPlayerStyle.EXPRESSIVE,
    val navigationStyle: NavigationStyle = NavigationStyle.DEFAULT,
    val homeStyle: HomeStyle = HomeStyle.DEFAULT,
    val homeUserName: String = "",
    val homeUserAvatarUri: String? = null,
    val homeCustomBannerUri: String? = null,
    val homeBannerBlur: Boolean = false,
    val homeBannerBlurRadius: Float = 18f,
    val homeBannerDim: Float = 0.0f,
    val preferredLyricsSource: LyricsSource = LyricsSource.AUTO,
    val autoFetchLyrics: Boolean = true,
    val albumArtScale: Float = 1.0f,
    val controlsPlacement: NowPlayingControlsPlacement = NowPlayingControlsPlacement.BELOW_SEEK_BAR,
    val controlsAlignment: NowPlayingControlsAlignment = NowPlayingControlsAlignment.CENTER,
    val buttonOrder: NowPlayingButtonOrder = NowPlayingButtonOrder.PREV_PLAY_NEXT,
    val controlsAlpha: Float = 1.0f,
    val lyricsPlacement: NowPlayingLyricsPlacement = NowPlayingLyricsPlacement.BELOW_SEEK_BAR,
    val lyricsAlignment: NowPlayingControlsAlignment = NowPlayingControlsAlignment.LEFT,
    val artCornerRadiusDp: Float = 28f,
    val showArtShadow: Boolean = true,
    val titleAlignment: NowPlayingControlsAlignment = NowPlayingControlsAlignment.CENTER,
    val showLyricsPreview: Boolean = true,
    val showBottomDock: Boolean = true,
    val showSeekTimes: Boolean = true,
    val showAmbientGlow: Boolean = true,
    val seekBarStyle: NowPlayingSeekBarStyle = NowPlayingSeekBarStyle.WAVY,
    val controlScale: Float = 1.0f,
    val customBackgroundUri: String? = null,
    val customBackgroundBlur: Boolean = false,
    val customBackgroundBlurRadius: Float = 18f,
    val customBackgroundDim: Float = 0.42f,
    val customBackgroundCardOpacity: Float = 0.56f,
    val customBackgroundApplyToNowPlaying: Boolean = false,
    val animationIntensity: AnimationIntensity = AnimationIntensity.BALANCED,
    val hapticsEnabled: Boolean = true,
    val hapticStrength: HapticStrength = HapticStrength.MEDIUM,
    val cardCornerRadiusDp: Float = 22f,
    val elementSpacingDp: Float = 10f,
    val titleScale: Float = 1.0f,
    val showAlbumName: Boolean = false,
    val showTrackBadge: Boolean = false,
    val showHeaderThemeToggle: Boolean = true,
    val nowPlayingAccentMode: NowPlayingAccentMode = NowPlayingAccentMode.ALBUM_ART,
    val cardStyleFullWidthSeekBar: Boolean = true,
    val miuixUiEnabled: Boolean = false,
    val preferencesLoaded: Boolean = false,
    val backgroundUsagePromptDismissed: Boolean = false,
    val backgroundStatusLoaded: Boolean = false,
    val isIgnoringBatteryOptimizations: Boolean = false,
    val hasNotificationPermission: Boolean = true,
    val showRemainingTime: Boolean = false,
    val playButtonShape: NowPlayingPlayButtonShape = NowPlayingPlayButtonShape.ROUNDED,
    val backdropStyle: NowPlayingBackdropStyle = NowPlayingBackdropStyle.GRADIENT,
    val showArtistName: Boolean = true,
    val showFavoriteButton: Boolean = true,
    val showSecondaryControls: Boolean = true,
    val showVolumeSlider: Boolean = true,
    val lyricsTextScale: Float = 1.0f,
    val playPauseArtZoom: Boolean = true,
    val albumArtHorizontalAlign: Float = 0f,
    val albumArtVerticalAlign: Float = 0f,
    val customHeaderGifUri: String? = null,
    val eqEnabled: Boolean = false,
    val eqBandsDb: List<Float> = EqualizerSpec.FLAT_BANDS,
    val eqPreset: String = "Flat",
    val eqPreampDb: Float = 0f,
    val lyricsOffsetsMs: Map<Long, Long> = emptyMap(),
    val lyricsRomanizationEnabled: Boolean = false,
    val homeSectionOrder: List<HomeSectionId> = HomeSectionId.entries,
    val hiddenHomeSections: Set<HomeSectionId> = emptySet(),
    val shakeToShuffleEnabled: Boolean = false,
    val shakeToShuffleSensitivity: Float = 0.5f
)

data class LyricsUiState(
    val songId: Long? = null,
    val queryTitle: String = "",
    val queryArtist: String = "",
    val selectedSource: LyricsSource = LyricsSource.AUTO,
    val lyricsContent: LyricsContent? = null,
    val isFetching: Boolean = false,
    val errorMessage: String? = null
)

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as SonoraApplication
    private val repository = app.musicRepository
    private val lyricsRepository = app.lyricsRepository
    private val prefsRepository = app.preferencesRepository
    private val playbackController = app.playbackController

    private val _searchQuery = MutableStateFlow("")
    private val _isSyncing = MutableStateFlow(false)
    private val _hasPermission = MutableStateFlow(repository.hasAudioPermission())
    private val _backgroundStatus = MutableStateFlow(
        BackgroundStatusSnapshot(
            isIgnoringBatteryOptimizations = false,
            hasNotificationPermission = BackgroundPlaybackHelper.hasNotificationPermission(app),
            backgroundStatusLoaded = false
        )
    )
    private val _lastSyncResult = MutableStateFlow<SyncResult?>(null)

    private val _lyricsState = MutableStateFlow(LyricsUiState())
    val lyricsState: StateFlow<LyricsUiState> = _lyricsState.asStateFlow()
    private var lyricsFetchJob: Job? = null
    private var lyricsRequestToken: Long = 0L
    private var activeTrackEpoch: Long = 0L

    val cachedLyricsCount: StateFlow<Int> = repository.observeLyricsCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    val playbackState: StateFlow<PlaybackUiState> = playbackController.state
    val playbackProgress: StateFlow<PlaybackProgress> = playbackController.progressState

    private val libraryGroupsFlow = repository.allSongs
        .distinctUntilChanged()
        .map { songs ->
            val thirtyDaysAgoSec = (System.currentTimeMillis() / 1000L) - (30L * 24L * 3600L)
            val recentOrdered = songs.sortedByDescending { it.dateAddedSec }
            val recentInWindow = recentOrdered.filter { it.dateAddedSec >= thirtyDaysAgoSec }
            GroupedLibrarySnapshot(
                songs = songs,
                albums = buildAlbums(songs),
                artists = buildArtists(songs),
                recentSongs = if (recentInWindow.isNotEmpty()) recentInWindow else recentOrdered,
                mostPlayedSongs = songs.filter { it.playCount > 0 }.sortedByDescending { it.playCount },
                historySongs = songs.filter { it.lastPlayedAt > 0L }.sortedByDescending { it.lastPlayedAt }
            )
        }
        .flowOn(Dispatchers.Default)

    private val baseLibraryFlow = combine(
        libraryGroupsFlow,
        repository.favoriteSongs,
        repository.playlistSummaries,
        prefsRepository.preferencesFlow,
        _searchQuery
    ) { grouped, favorites, playlists, prefs, query ->
        LibraryIntermediate(grouped, favorites, playlists, prefs, query)
    }

    val uiState: StateFlow<MusicLibraryUiState> = combine(
        baseLibraryFlow,
        _isSyncing,
        _hasPermission,
        _backgroundStatus,
        _lastSyncResult
    ) { inter, isSyncing, hasPermission, bgStatus, syncResult ->
        val grouped = inter.grouped
        val filtered = filterSongs(grouped.songs, inter.query)
        val sorted = sortSongs(filtered, inter.prefs.sortOrder)

        MusicLibraryUiState(
            songs = sorted,
            allSongs = grouped.songs,
            allSongsCount = grouped.songs.size,
            albums = grouped.albums,
            artists = grouped.artists,
            recentSongs = grouped.recentSongs,
            mostPlayedSongs = grouped.mostPlayedSongs,
            historySongs = grouped.historySongs,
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
            miniPlayerStyle = inter.prefs.miniPlayerStyle,
            navigationStyle = inter.prefs.navigationStyle,
            homeStyle = inter.prefs.homeStyle,
            homeUserName = inter.prefs.homeUserName,
            homeUserAvatarUri = inter.prefs.homeUserAvatarUri,
            homeCustomBannerUri = inter.prefs.homeCustomBannerUri,
            homeBannerBlur = inter.prefs.homeBannerBlur,
            homeBannerBlurRadius = inter.prefs.homeBannerBlurRadius,
            homeBannerDim = inter.prefs.homeBannerDim,
            preferredLyricsSource = inter.prefs.preferredLyricsSource,
            autoFetchLyrics = inter.prefs.autoFetchLyrics,
            albumArtScale = inter.prefs.albumArtScale,
            controlsPlacement = inter.prefs.controlsPlacement,
            controlsAlignment = inter.prefs.controlsAlignment,
            buttonOrder = inter.prefs.buttonOrder,
            controlsAlpha = inter.prefs.controlsAlpha,
            lyricsPlacement = inter.prefs.lyricsPlacement,
            lyricsAlignment = inter.prefs.lyricsAlignment,
            artCornerRadiusDp = inter.prefs.artCornerRadiusDp,
            showArtShadow = inter.prefs.showArtShadow,
            titleAlignment = inter.prefs.titleAlignment,
            showLyricsPreview = inter.prefs.showLyricsPreview,
            showBottomDock = inter.prefs.showBottomDock,
            showSeekTimes = inter.prefs.showSeekTimes,
            showAmbientGlow = inter.prefs.showAmbientGlow,
            seekBarStyle = inter.prefs.seekBarStyle,
            controlScale = inter.prefs.controlScale,
            customBackgroundUri = inter.prefs.customBackgroundUri,
            customBackgroundBlur = inter.prefs.customBackgroundBlur,
            customBackgroundBlurRadius = inter.prefs.customBackgroundBlurRadius,
            customBackgroundDim = inter.prefs.customBackgroundDim,
            customBackgroundCardOpacity = inter.prefs.customBackgroundCardOpacity,
            customBackgroundApplyToNowPlaying = inter.prefs.customBackgroundApplyToNowPlaying,
            animationIntensity = inter.prefs.animationIntensity,
            hapticsEnabled = inter.prefs.hapticsEnabled,
            hapticStrength = inter.prefs.hapticStrength,
            cardCornerRadiusDp = inter.prefs.cardCornerRadiusDp,
            elementSpacingDp = inter.prefs.elementSpacingDp,
            titleScale = inter.prefs.titleScale,
            showAlbumName = inter.prefs.showAlbumName,
            showTrackBadge = inter.prefs.showTrackBadge,
            showHeaderThemeToggle = inter.prefs.showHeaderThemeToggle,
            nowPlayingAccentMode = inter.prefs.nowPlayingAccentMode,
            cardStyleFullWidthSeekBar = inter.prefs.cardStyleFullWidthSeekBar,
            miuixUiEnabled = inter.prefs.miuixUiEnabled,
            preferencesLoaded = true,
            backgroundUsagePromptDismissed = inter.prefs.backgroundUsagePromptDismissed,
            backgroundStatusLoaded = bgStatus.backgroundStatusLoaded,
            isIgnoringBatteryOptimizations = bgStatus.isIgnoringBatteryOptimizations,
            hasNotificationPermission = bgStatus.hasNotificationPermission,
            showRemainingTime = inter.prefs.showRemainingTime,
            playButtonShape = inter.prefs.playButtonShape,
            backdropStyle = inter.prefs.backdropStyle,
            showArtistName = inter.prefs.showArtistName,
            showFavoriteButton = inter.prefs.showFavoriteButton,
            showSecondaryControls = inter.prefs.showSecondaryControls,
            showVolumeSlider = inter.prefs.showVolumeSlider,
            lyricsTextScale = inter.prefs.lyricsTextScale,
            playPauseArtZoom = inter.prefs.playPauseArtZoom,
            albumArtHorizontalAlign = inter.prefs.albumArtHorizontalAlign,
            albumArtVerticalAlign = inter.prefs.albumArtVerticalAlign,
            customHeaderGifUri = inter.prefs.customHeaderGifUri,
            eqEnabled = inter.prefs.eqEnabled,
            eqBandsDb = inter.prefs.eqBandsDb,
            eqPreset = inter.prefs.eqPreset,
            eqPreampDb = inter.prefs.eqPreampDb,
            lyricsOffsetsMs = inter.prefs.lyricsOffsetsMs,
            lyricsRomanizationEnabled = inter.prefs.lyricsRomanizationEnabled,
            homeSectionOrder = inter.prefs.homeSectionOrder,
            hiddenHomeSections = inter.prefs.hiddenHomeSections,
            shakeToShuffleEnabled = inter.prefs.shakeToShuffleEnabled,
            shakeToShuffleSensitivity = inter.prefs.shakeToShuffleSensitivity
        )
    }.flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MusicLibraryUiState(
                hasAudioPermission = repository.hasAudioPermission(),
                hasNotificationPermission = BackgroundPlaybackHelper.hasNotificationPermission(app)
            )
        )

    init {
        refreshBackgroundStatusAsync()
        viewModelScope.launch {
            delay(150L)
            playbackController.connect()
        }
        viewModelScope.launch(Dispatchers.IO) {
            app.database.musicDao().deleteSongById(-1001L)
        }
        data class PlaybackPrefSnapshot(
            val shuffleEnabled: Boolean,
            val repeatMode: RepeatMode,
            val speed: Float,
            val pitch: Float
        )
        viewModelScope.launch {
            prefsRepository.preferencesFlow
                .map { prefs ->
                    PlaybackPrefSnapshot(
                        shuffleEnabled = prefs.shuffleEnabled,
                        repeatMode = prefs.repeatMode,
                        speed = prefs.playbackSpeed,
                        pitch = prefs.playbackPitch
                    )
                }
                .distinctUntilChanged()
                .collect { snap ->
                    playbackController.applyInitialPreferences(
                        shuffleEnabled = snap.shuffleEnabled,
                        repeatMode = snap.repeatMode,
                        speed = snap.speed,
                        pitch = snap.pitch
                    )
                }
        }
        viewModelScope.launch {
            prefsRepository.preferencesFlow
                .map { it.preferredLyricsSource }
                .distinctUntilChanged()
                .collect { source ->
                    _lyricsState.update { it.copy(selectedSource = source) }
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
                .collectLatest { song ->
                    activeTrackEpoch++
                    lyricsRequestToken++
                    lyricsFetchJob?.cancel()
                    if (song != null) {
                        loadCachedAndAutoFetchLyrics(song)
                    } else {
                        _lyricsState.update {
                            LyricsUiState(selectedSource = it.selectedSource)
                        }
                    }
                }
        }
        if (repository.hasAudioPermission()) {
            syncDeviceMusic(runMediaScanner = false, silentIfNoChanges = true)
        }
    }

    // Device Library Sync & Permissions
    fun refreshPermissionState() {
        refreshBackgroundStatusAsync()
        val granted = repository.hasAudioPermission()
        if (_hasPermission.value != granted) {
            _hasPermission.value = granted
        }
        if (granted) {
            syncDeviceMusic(runMediaScanner = false, silentIfNoChanges = true)
        }
    }

    fun onNotificationPermissionResult(granted: Boolean) {
        refreshBackgroundStatusAsync()
        if (!granted) {
            viewModelScope.launch {
                _events.emit("Notifications blocked. Enable them in Settings to keep media controls visible.")
            }
        }
    }

    fun setBackgroundUsagePromptDismissed(dismissed: Boolean) {
        viewModelScope.launch { prefsRepository.setBackgroundUsagePromptDismissed(dismissed) }
    }

    private fun refreshBackgroundStatusAsync() {
        viewModelScope.launch(Dispatchers.IO) {
            val latest = readBackgroundStatus()
            if (latest != _backgroundStatus.value) {
                _backgroundStatus.value = latest
            }
        }
    }

    private fun readBackgroundStatus(): BackgroundStatusSnapshot {
        return BackgroundStatusSnapshot(
            isIgnoringBatteryOptimizations = BackgroundPlaybackHelper.isIgnoringBatteryOptimizations(app),
            hasNotificationPermission = BackgroundPlaybackHelper.hasNotificationPermission(app),
            backgroundStatusLoaded = true
        )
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
        albumArtist: String = "",
        genre: String = "",
        refetchLyrics: Boolean = true
    ) {
        val cleanTitle = title.trim()
        val cleanArtist = artist.trim().ifBlank { "Unknown Artist" }
        val cleanAlbum = album.trim().ifBlank { "Unknown Album" }
        val cleanAlbumArtist = albumArtist.trim()
        val cleanGenre = genre.trim()
        if (cleanTitle.isBlank()) return

        viewModelScope.launch {
            repository.updateTrackMetadata(
                songId = songId,
                title = cleanTitle,
                artist = cleanArtist,
                album = cleanAlbum,
                albumArtist = cleanAlbumArtist,
                genre = cleanGenre
            )
            playbackController.updateCurrentSongMetadata(
                songId = songId,
                title = cleanTitle,
                artist = cleanArtist,
                album = cleanAlbum,
                albumArtist = cleanAlbumArtist,
                genre = cleanGenre
            )
            _lyricsState.update {
                it.copy(
                    songId = songId,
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

    fun setSongCustomCover(songId: Long, sourceUri: Uri) {
        viewModelScope.launch {
            val savedUri = persistSongCustomCover(app, songId, sourceUri)
            if (savedUri != null) {
                repository.updateCustomArtUri(songId, savedUri)
                playbackController.updateSongCustomArt(songId, savedUri)
                _events.emit("Custom song cover applied")
            } else {
                _events.emit("Unable to load selected cover")
            }
        }
    }

    fun clearSongCustomCover(songId: Long) {
        viewModelScope.launch {
            clearSongCustomCover(app, songId)
            repository.updateCustomArtUri(songId, null)
            playbackController.updateSongCustomArt(songId, null)
            _events.emit("Restored original album art")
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
        activeTrackEpoch++
        lyricsRequestToken++
        lyricsFetchJob?.cancel()
        viewModelScope.launch {
            loadCachedAndAutoFetchLyrics(song)
        }
    }

    fun ensureLyricsLoadedForCurrentSong() {
        val song = playbackState.value.currentSong ?: return
        viewModelScope.launch {
            val cleanedArtist = cleanArtistName(song.artist)
            val current = _lyricsState.value
            val sameSongId = current.songId == null || current.songId == song.id
            val sameTrack = sameSongId &&
                current.queryTitle.trim().equals(song.title.trim(), ignoreCase = true) &&
                current.queryArtist.trim().equals(cleanedArtist, ignoreCase = true)

            if (!sameTrack) {
                activeTrackEpoch++
                lyricsRequestToken++
                lyricsFetchJob?.cancel()
                loadCachedAndAutoFetchLyrics(song)
            } else if (current.lyricsContent == null && !current.isFetching && current.queryTitle.isNotBlank()) {
                fetchLyricsInternal(expectedSongId = song.id, expectedEpoch = activeTrackEpoch)
            }
        }
    }

    fun fetchLyrics() {
        fetchLyricsInternal(
            expectedSongId = _lyricsState.value.songId ?: playbackState.value.currentSong?.id,
            expectedEpoch = activeTrackEpoch
        )
    }

    private fun fetchLyricsInternal(expectedSongId: Long?, expectedEpoch: Long) {
        val state = _lyricsState.value
        val title = state.queryTitle.trim()
        val artist = state.queryArtist.trim()
        if (title.isBlank()) return

        val activeSong = playbackState.value.currentSong
        val matchesActiveSong = activeSong != null &&
            (expectedSongId == null || activeSong.id == expectedSongId) && (
            activeSong.title.equals(title, ignoreCase = true) ||
                cleanTrackTitle(activeSong.title).equals(cleanTrackTitle(title), ignoreCase = true)
            )
        val album = if (activeSong != null && matchesActiveSong) activeSong.album else ""
        val durationSec = if (activeSong != null && matchesActiveSong) activeSong.durationMs / 1000L else 0L

        val requestToken = ++lyricsRequestToken
        lyricsFetchJob?.cancel()
        lyricsFetchJob = viewModelScope.launch {
            if (requestToken != lyricsRequestToken || expectedEpoch != activeTrackEpoch) return@launch
            _lyricsState.update {
                it.copy(
                    isFetching = true,
                    errorMessage = null
                )
            }
            val result = lyricsRepository.fetchLyrics(
                title = title,
                artist = artist,
                album = album,
                durationSec = durationSec,
                source = state.selectedSource
            )
            if (requestToken != lyricsRequestToken || expectedEpoch != activeTrackEpoch) {
                return@launch
            }
            result.fold(
                onSuccess = { content ->
                    _lyricsState.update {
                        it.copy(
                            lyricsContent = content,
                            isFetching = false,
                            errorMessage = null
                        )
                    }
                    if (matchesActiveSong && activeSong != null) {
                        EchoXLyricsWidgetProvider.onLyricsUpdated(
                            context = getApplication(),
                            song = activeSong,
                            lyricsContent = content,
                            isPlaying = playbackState.value.isPlaying,
                            positionMs = playbackProgress.value.positionMs
                        )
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

    fun saveCustomLyrics(rawText: String) {
        val state = _lyricsState.value
        if (state.queryTitle.isBlank()) return
        val expectedSongId = state.songId
        viewModelScope.launch {
            val saved = lyricsRepository.saveCustomLyrics(
                title = state.queryTitle,
                artist = state.queryArtist,
                rawText = rawText
            )
            if (_lyricsState.value.songId == expectedSongId) {
                _lyricsState.update {
                    it.copy(
                        lyricsContent = saved,
                        errorMessage = null
                    )
                }
                playbackState.value.currentSong?.takeIf { it.id == expectedSongId }?.let { song ->
                    EchoXLyricsWidgetProvider.onLyricsUpdated(
                        context = getApplication(),
                        song = song,
                        lyricsContent = saved,
                        isPlaying = playbackState.value.isPlaying,
                        positionMs = playbackProgress.value.positionMs
                    )
                }
            }
            _events.emit("Saved lyrics for \"${saved.title}\"")
        }
    }

    fun clearCachedLyrics() {
        val state = _lyricsState.value
        if (state.queryTitle.isBlank()) return
        val expectedSongId = state.songId
        viewModelScope.launch {
            lyricsRepository.clearCachedLyrics(state.queryTitle, state.queryArtist)
            if (_lyricsState.value.songId == expectedSongId) {
                _lyricsState.update {
                    it.copy(
                        lyricsContent = null,
                        errorMessage = null
                    )
                }
                playbackState.value.currentSong?.takeIf { it.id == expectedSongId }?.let { song ->
                    EchoXLyricsWidgetProvider.onLyricsUpdated(
                        context = getApplication(),
                        song = song,
                        lyricsContent = null,
                        isPlaying = playbackState.value.isPlaying,
                        positionMs = playbackProgress.value.positionMs
                    )
                }
            }
        }
    }

    private suspend fun loadCachedAndAutoFetchLyrics(song: SongEntity) {
        val epochAtStart = activeTrackEpoch
        lyricsFetchJob?.cancel()
        val cleanArtist = cleanArtistName(song.artist)
        // Clear any stale lyrics from the previous track immediately before async Room/network I/O
        _lyricsState.update {
            it.copy(
                songId = song.id,
                queryTitle = song.title,
                queryArtist = cleanArtist,
                lyricsContent = null,
                isFetching = false,
                errorMessage = null
            )
        }
        val cached = lyricsRepository.getCachedLyrics(song.title, cleanArtist)
        if (epochAtStart != activeTrackEpoch) return
        val latestSong = playbackState.value.currentSong
        if (latestSong != null && latestSong.id != song.id) return

        _lyricsState.update {
            it.copy(
                songId = song.id,
                queryTitle = song.title,
                queryArtist = cleanArtist,
                lyricsContent = cached,
                isFetching = false,
                errorMessage = null
            )
        }
        EchoXLyricsWidgetProvider.onLyricsUpdated(
            context = getApplication(),
            song = song,
            lyricsContent = cached,
            isPlaying = playbackState.value.isPlaying,
            positionMs = playbackProgress.value.positionMs
        )
        if (cached == null && uiState.value.autoFetchLyrics && song.title.isNotBlank()) {
            fetchLyricsInternal(expectedSongId = song.id, expectedEpoch = epochAtStart)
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

    fun addSongsToPlaylist(playlistId: Long, playlistName: String, songIds: List<Long>) {
        if (songIds.isEmpty()) return
        viewModelScope.launch {
            repository.addSongsToPlaylist(playlistId, songIds)
            val label = if (songIds.size == 1) "1 song" else "${songIds.size} songs"
            _events.emit("Added $label to $playlistName")
        }
    }

    fun createPlaylistAndAddSongs(name: String, songIds: List<Long>) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val playlistId = repository.createPlaylist(name)
            if (songIds.isNotEmpty()) {
                repository.addSongsToPlaylist(playlistId, songIds)
            }
            _events.emit("Created playlist \"$name\"")
        }
    }

    fun deleteSongsFromDb(songIds: List<Long>, deletedFromDevice: Boolean = true) {
        if (songIds.isEmpty()) return
        viewModelScope.launch {
            repository.deleteSongsByIds(songIds)
            val label = if (songIds.size == 1) "1 song" else "${songIds.size} songs"
            val msg = if (deletedFromDevice) "Deleted $label" else "Removed $label from library"
            _events.emit(msg)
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

    fun setMiuixUiEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setMiuixUiEnabled(enabled) }
    }

    fun setNowPlayingLook(look: NowPlayingLook) {
        viewModelScope.launch { prefsRepository.setNowPlayingLook(look) }
    }

    fun setMiniPlayerStyle(style: MiniPlayerStyle) {
        viewModelScope.launch { prefsRepository.setMiniPlayerStyle(style) }
    }

    fun setNavigationStyle(style: NavigationStyle) {
        viewModelScope.launch { prefsRepository.setNavigationStyle(style) }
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

    fun setArtCornerRadiusDp(radiusDp: Float) {
        viewModelScope.launch { prefsRepository.setArtCornerRadiusDp(radiusDp) }
    }

    fun setShowArtShadow(show: Boolean) {
        viewModelScope.launch { prefsRepository.setShowArtShadow(show) }
    }

    fun setTitleAlignment(alignment: NowPlayingControlsAlignment) {
        viewModelScope.launch { prefsRepository.setTitleAlignment(alignment) }
    }

    fun setShowLyricsPreview(show: Boolean) {
        viewModelScope.launch { prefsRepository.setShowLyricsPreview(show) }
    }

    fun setShowBottomDock(show: Boolean) {
        viewModelScope.launch { prefsRepository.setShowBottomDock(show) }
    }

    fun setShowSeekTimes(show: Boolean) {
        viewModelScope.launch { prefsRepository.setShowSeekTimes(show) }
    }

    fun setShowAmbientGlow(show: Boolean) {
        viewModelScope.launch { prefsRepository.setShowAmbientGlow(show) }
    }

    fun setSeekBarStyle(style: NowPlayingSeekBarStyle) {
        viewModelScope.launch { prefsRepository.setSeekBarStyle(style) }
    }

    fun setControlScale(scale: Float) {
        viewModelScope.launch { prefsRepository.setControlScale(scale) }
    }

    fun setCustomBackgroundPhoto(sourceUri: Uri) {
        viewModelScope.launch {
            val savedUri = persistCustomBackgroundImage(app, sourceUri)
            if (savedUri != null) {
                prefsRepository.setCustomBackgroundUri(savedUri)
                _events.emit("Custom background applied")
            } else {
                _events.emit("Unable to load selected photo")
            }
        }
    }

    fun clearCustomBackground() {
        viewModelScope.launch {
            clearPersistedCustomBackground(app)
            prefsRepository.setCustomBackgroundUri(null)
            _events.emit("Custom background removed")
        }
    }

    fun setCustomBackgroundBlur(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setCustomBackgroundBlur(enabled) }
    }

    fun setCustomBackgroundBlurRadius(radiusDp: Float) {
        viewModelScope.launch { prefsRepository.setCustomBackgroundBlurRadius(radiusDp) }
    }

    fun setCustomBackgroundDim(dim: Float) {
        viewModelScope.launch { prefsRepository.setCustomBackgroundDim(dim) }
    }

    fun setCustomBackgroundCardOpacity(opacity: Float) {
        viewModelScope.launch { prefsRepository.setCustomBackgroundCardOpacity(opacity) }
    }

    fun setCustomBackgroundApplyToNowPlaying(apply: Boolean) {
        viewModelScope.launch { prefsRepository.setCustomBackgroundApplyToNowPlaying(apply) }
    }

    fun setAnimationIntensity(intensity: AnimationIntensity) {
        viewModelScope.launch { prefsRepository.setAnimationIntensity(intensity) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setHapticsEnabled(enabled) }
    }

    fun setHapticStrength(strength: HapticStrength) {
        viewModelScope.launch { prefsRepository.setHapticStrength(strength) }
    }

    fun setCardCornerRadiusDp(radiusDp: Float) {
        viewModelScope.launch { prefsRepository.setCardCornerRadiusDp(radiusDp) }
    }

    fun setElementSpacingDp(spacingDp: Float) {
        viewModelScope.launch { prefsRepository.setElementSpacingDp(spacingDp) }
    }

    fun setTitleScale(scale: Float) {
        viewModelScope.launch { prefsRepository.setTitleScale(scale) }
    }

    fun setShowAlbumName(show: Boolean) {
        viewModelScope.launch { prefsRepository.setShowAlbumName(show) }
    }

    fun setShowTrackBadge(show: Boolean) {
        viewModelScope.launch { prefsRepository.setShowTrackBadge(show) }
    }

    fun setShowHeaderThemeToggle(show: Boolean) {
        viewModelScope.launch { prefsRepository.setShowHeaderThemeToggle(show) }
    }

    fun setNowPlayingAccentMode(mode: NowPlayingAccentMode) {
        viewModelScope.launch { prefsRepository.setNowPlayingAccentMode(mode) }
    }

    fun setCardStyleFullWidthSeekBar(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setCardStyleFullWidthSeekBar(enabled) }
    }

    fun setShowRemainingTime(show: Boolean) {
        viewModelScope.launch { prefsRepository.setShowRemainingTime(show) }
    }

    fun setPlayButtonShape(shape: NowPlayingPlayButtonShape) {
        viewModelScope.launch { prefsRepository.setPlayButtonShape(shape) }
    }

    fun setBackdropStyle(style: NowPlayingBackdropStyle) {
        viewModelScope.launch { prefsRepository.setBackdropStyle(style) }
    }

    fun setShowArtistName(show: Boolean) {
        viewModelScope.launch { prefsRepository.setShowArtistName(show) }
    }

    fun setShowFavoriteButton(show: Boolean) {
        viewModelScope.launch { prefsRepository.setShowFavoriteButton(show) }
    }

    fun setShowSecondaryControls(show: Boolean) {
        viewModelScope.launch { prefsRepository.setShowSecondaryControls(show) }
    }

    fun setShowVolumeSlider(show: Boolean) {
        viewModelScope.launch { prefsRepository.setShowVolumeSlider(show) }
    }

    fun setLyricsTextScale(scale: Float) {
        viewModelScope.launch { prefsRepository.setLyricsTextScale(scale) }
    }

    fun setPlayPauseArtZoom(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setPlayPauseArtZoom(enabled) }
    }

    fun setAlbumArtHorizontalAlign(align: Float) {
        viewModelScope.launch { prefsRepository.setAlbumArtHorizontalAlign(align) }
    }

    fun setAlbumArtVerticalAlign(align: Float) {
        viewModelScope.launch { prefsRepository.setAlbumArtVerticalAlign(align) }
    }

    fun setCustomHeaderGif(sourceUri: Uri) {
        viewModelScope.launch {
            val savedUri = persistCustomHeaderGif(app, sourceUri)
            if (savedUri != null) {
                prefsRepository.setCustomHeaderGifUri(savedUri)
                _events.emit("Custom header GIF applied")
            } else {
                _events.emit("Unable to load selected GIF")
            }
        }
    }

    fun clearCustomHeaderGif() {
        viewModelScope.launch {
            clearPersistedCustomHeaderGif(app)
            prefsRepository.setCustomHeaderGifUri(null)
            _events.emit("Default header GIF restored")
        }
    }

    fun setHomeStyle(style: HomeStyle) {
        viewModelScope.launch { prefsRepository.setHomeStyle(style) }
    }

    fun setHomeUserName(name: String) {
        viewModelScope.launch { prefsRepository.setHomeUserName(name) }
    }

    fun setHomeUserAvatar(sourceUri: Uri) {
        viewModelScope.launch {
            val savedUri = persistHomeUserAvatar(app, sourceUri)
            if (savedUri != null) {
                prefsRepository.setHomeUserAvatarUri(savedUri)
                _events.emit("Profile photo updated")
            } else {
                _events.emit("Unable to load selected photo")
            }
        }
    }

    fun clearHomeUserAvatar() {
        viewModelScope.launch {
            clearPersistedHomeUserAvatar(app)
            prefsRepository.setHomeUserAvatarUri(null)
            _events.emit("Default avatar restored")
        }
    }

    fun setHomeCustomBanner(sourceUri: Uri) {
        viewModelScope.launch {
            val savedUri = persistHomeCustomBanner(app, sourceUri)
            if (savedUri != null) {
                prefsRepository.setHomeCustomBannerUri(savedUri)
                _events.emit("Custom home banner applied")
            } else {
                _events.emit("Unable to load selected banner")
            }
        }
    }

    fun clearHomeCustomBanner() {
        viewModelScope.launch {
            clearPersistedHomeCustomBanner(app)
            prefsRepository.setHomeCustomBannerUri(null)
            _events.emit("Default banner restored")
        }
    }

    fun setHomeBannerBlur(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setHomeBannerBlur(enabled) }
    }

    fun setHomeBannerBlurRadius(radiusDp: Float) {
        viewModelScope.launch { prefsRepository.setHomeBannerBlurRadius(radiusDp) }
    }

    fun setHomeBannerDim(dim: Float) {
        viewModelScope.launch { prefsRepository.setHomeBannerDim(dim) }
    }

    fun moveHomeSection(section: HomeSectionId, delta: Int) {
        viewModelScope.launch {
            val current = SettingsBackupCodec.normalizeHomeSectionOrder(uiState.value.homeSectionOrder).toMutableList()
            val idx = current.indexOf(section)
            if (idx < 0) return@launch
            val targetIdx = (idx + delta).coerceIn(0, current.lastIndex)
            if (targetIdx == idx) return@launch
            val item = current.removeAt(idx)
            current.add(targetIdx, item)
            prefsRepository.setHomeSectionOrder(current)
        }
    }

    fun setHomeSectionOrder(order: List<HomeSectionId>) {
        viewModelScope.launch { prefsRepository.setHomeSectionOrder(order) }
    }

    fun toggleHomeSectionVisibility(section: HomeSectionId, visible: Boolean) {
        viewModelScope.launch {
            val updated = uiState.value.hiddenHomeSections.toMutableSet()
            if (visible) {
                updated.remove(section)
            } else {
                updated.add(section)
            }
            prefsRepository.setHiddenHomeSections(updated)
        }
    }

    fun resetHomeLayout() {
        viewModelScope.launch {
            prefsRepository.setHomeSectionOrder(HomeSectionId.entries)
            prefsRepository.setHiddenHomeSections(emptySet())
            _events.emit("Home layout restored")
        }
    }

    fun setShakeToShuffleEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setShakeToShuffleEnabled(enabled) }
    }

    fun setShakeToShuffleSensitivity(sensitivity: Float) {
        viewModelScope.launch { prefsRepository.setShakeToShuffleSensitivity(sensitivity) }
    }

    fun triggerShakeShuffle() {
        val pool = uiState.value.allSongs.ifEmpty { uiState.value.songs }
        if (pool.isEmpty()) return
        val shuffled = pool.shuffled()
        playbackController.playQueue(shuffled, 0, shuffle = true)
        viewModelScope.launch {
            prefsRepository.setShuffleEnabled(true)
            _events.emit("Shuffled ${shuffled.size} tracks")
        }
    }

    fun setEqEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setEqEnabled(enabled) }
    }

    fun setEqBandDb(index: Int, valueDb: Float) {
        if (index !in 0 until EqualizerSpec.BAND_COUNT) return
        viewModelScope.launch {
            val current = uiState.value.eqBandsDb.toMutableList()
            val normalized = if (current.size == EqualizerSpec.BAND_COUNT) current else EqualizerSpec.FLAT_BANDS.toMutableList()
            normalized[index] = valueDb.coerceIn(EqualizerSpec.MIN_DB, EqualizerSpec.MAX_DB)
            prefsRepository.setEqBands(normalized, presetName = "Custom")
        }
    }

    fun selectEqPreset(preset: EqualizerSpec.Preset) {
        viewModelScope.launch {
            prefsRepository.setEqEnabled(true)
            prefsRepository.setEqPreset(preset)
        }
    }

    fun setEqPreampDb(preampDb: Float) {
        viewModelScope.launch { prefsRepository.setEqPreampDb(preampDb) }
    }

    fun resetEqualizer() {
        viewModelScope.launch {
            prefsRepository.setEqPreset(EqualizerSpec.PRESETS.first())
        }
    }

    fun adjustLyricsOffset(songId: Long, deltaMs: Long) {
        viewModelScope.launch {
            val current = uiState.value.lyricsOffsetsMs[songId] ?: 0L
            prefsRepository.setLyricsOffsetForSong(songId, (current + deltaMs).coerceIn(-15_000L, 15_000L))
        }
    }

    fun resetLyricsOffset(songId: Long) {
        viewModelScope.launch {
            prefsRepository.setLyricsOffsetForSong(songId, 0L)
        }
    }

    fun setLyricsRomanizationEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setLyricsRomanizationEnabled(enabled) }
    }

    fun resetNowPlayingCustomization() {
        viewModelScope.launch {
            prefsRepository.setAlbumArtScale(1.0f)
            prefsRepository.setAlbumArtHorizontalAlign(0f)
            prefsRepository.setAlbumArtVerticalAlign(0f)
            prefsRepository.setControlsPlacement(NowPlayingControlsPlacement.BELOW_SEEK_BAR)
            prefsRepository.setControlsAlignment(NowPlayingControlsAlignment.CENTER)
            prefsRepository.setButtonOrder(NowPlayingButtonOrder.PREV_PLAY_NEXT)
            prefsRepository.setControlsAlpha(1.0f)
            prefsRepository.setLyricsPlacement(NowPlayingLyricsPlacement.BELOW_SEEK_BAR)
            prefsRepository.setLyricsAlignment(NowPlayingControlsAlignment.LEFT)
            prefsRepository.setArtCornerRadiusDp(28f)
            prefsRepository.setShowArtShadow(true)
            prefsRepository.setTitleAlignment(NowPlayingControlsAlignment.CENTER)
            prefsRepository.setShowLyricsPreview(true)
            prefsRepository.setShowBottomDock(true)
            prefsRepository.setShowSeekTimes(true)
            prefsRepository.setShowAmbientGlow(true)
            prefsRepository.setSeekBarStyle(NowPlayingSeekBarStyle.WAVY)
            prefsRepository.setControlScale(1.0f)
            prefsRepository.setCardCornerRadiusDp(22f)
            prefsRepository.setElementSpacingDp(10f)
            prefsRepository.setTitleScale(1.0f)
            prefsRepository.setShowAlbumName(false)
            prefsRepository.setShowTrackBadge(false)
            prefsRepository.setShowHeaderThemeToggle(true)
            prefsRepository.setNowPlayingAccentMode(NowPlayingAccentMode.ALBUM_ART)
            prefsRepository.setCardStyleFullWidthSeekBar(true)
            prefsRepository.setShowRemainingTime(false)
            prefsRepository.setPlayButtonShape(NowPlayingPlayButtonShape.ROUNDED)
            prefsRepository.setBackdropStyle(NowPlayingBackdropStyle.GRADIENT)
            prefsRepository.setShowArtistName(true)
            prefsRepository.setShowFavoriteButton(true)
            prefsRepository.setShowSecondaryControls(true)
            prefsRepository.setShowVolumeSlider(true)
            prefsRepository.setLyricsTextScale(1.0f)
            prefsRepository.setPlayPauseArtZoom(true)
        }
    }

    fun applyNowPlayingCustomization(draft: com.example.ui.screens.NowPlayingCustomizationDraft) {
        viewModelScope.launch {
            prefsRepository.applyNowPlayingCustomization(draft)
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
                song.albumArtist.contains(trimmed, ignoreCase = true) ||
                song.album.contains(trimmed, ignoreCase = true) ||
                song.genre.contains(trimmed, ignoreCase = true) ||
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
                    artUri = list.firstNotNullOfOrNull { it.effectiveArtUri() },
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
                    artUri = list.firstNotNullOfOrNull { it.effectiveArtUri() }
                )
            }
            .sortedBy { it.artistName.lowercase() }
    }

    private data class GroupedLibrarySnapshot(
        val songs: List<SongEntity>,
        val albums: List<AlbumGroup>,
        val artists: List<ArtistGroup>,
        val recentSongs: List<SongEntity>,
        val mostPlayedSongs: List<SongEntity>,
        val historySongs: List<SongEntity>
    )

    private data class BackgroundStatusSnapshot(
        val isIgnoringBatteryOptimizations: Boolean,
        val hasNotificationPermission: Boolean,
        val backgroundStatusLoaded: Boolean = false
    )

    private data class LibraryIntermediate(
        val grouped: GroupedLibrarySnapshot,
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
