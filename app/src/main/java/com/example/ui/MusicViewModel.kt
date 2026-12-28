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
import com.example.data.preferences.NowPlayingBackdropStyle
import com.example.data.preferences.NowPlayingButtonOrder
import com.example.data.preferences.NowPlayingControlsAlignment
import com.example.data.preferences.NowPlayingControlsPlacement
import com.example.data.preferences.NowPlayingLookSettings
import com.example.data.preferences.NowPlayingLyricsPlacement
import com.example.data.preferences.NowPlayingPlayButtonShape
import com.example.data.preferences.NowPlayingSeekBarStyle
import com.example.data.preferences.SettingsBackupCodec
import com.example.ui.components.clearPersistedCustomBackground
import com.example.ui.components.clearPersistedCustomHeaderGif
import com.example.ui.components.clearPersistedCustomSongCover
import com.example.ui.components.clearPersistedHomeCustomBanner
import com.example.ui.components.clearPersistedHomeUserAvatar
import com.example.ui.components.persistCustomBackgroundImage
import com.example.ui.components.persistCustomHeaderGif
import com.example.ui.components.persistCustomSongCover
import com.example.ui.components.persistHomeCustomBanner
import com.example.ui.components.persistHomeUserAvatar
import com.example.data.preferences.UserPreferences
import com.example.data.tags.EditableAudioTags
import com.example.data.tags.TagWriteOutcome
import com.example.data.tags.TagWriter
import com.example.player.BackgroundPlaybackHelper
import com.example.player.DEFAULT_SHAKE_SENSITIVITY
import com.example.player.EqualizerSpec
import com.example.player.PlaybackProgress
import com.example.player.PlaybackUiState
import com.example.ui.screens.HomeSectionId
import com.example.ui.theme.AnimationIntensity
import com.example.ui.theme.AppFontPreset
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.HapticStrength
import com.example.ui.theme.HomeHeaderFontOption
import com.example.ui.theme.HomeStyle
import com.example.ui.theme.MiniPlayerStyle
import com.example.ui.theme.CustomFontManager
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
import kotlinx.coroutines.flow.first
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

    val springPhysicsEnabled: Boolean = true,
    val customFontPath: String? = null,
    val customFontName: String? = null,
    val customFontError: String? = null,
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
    val homeSectionOrder: List<HomeSectionId> = HomeSectionId.defaultOrder,
    val hiddenHomeSections: Set<HomeSectionId> = emptySet(),
    val shakeToShuffleEnabled: Boolean = false,
    val shakeToShuffleSensitivity: Float = DEFAULT_SHAKE_SENSITIVITY,
    val perPlayerSettings: Map<NowPlayingLook, NowPlayingLookSettings> = emptyMap(),
    val allSongsUnfiltered: List<SongEntity> = emptyList(),
    val blacklistedFolders: Set<String> = emptySet(),
    val lrcFolderUri: String? = null,
    val preferLocalLyrics: Boolean = false,
    val firstTimeSetupCompleted: Boolean = false,
    val hasExistingUserFootprint: Boolean = false,
    val appFontPreset: AppFontPreset = AppFontPreset.GOOGLE_SANS_ROUNDED,
    val fontFlexWidth: Float = 100f,
    val fontFlexRoundness: Float = 100f,
    val homeHeaderFont: HomeHeaderFontOption = HomeHeaderFontOption.MATCH_APP
) {
    /** Returns the saved customization profile for [look], falling back to flat active fields. */
    fun settingsFor(look: NowPlayingLook): NowPlayingLookSettings =
        perPlayerSettings[look] ?: NowPlayingLookSettings(
            albumArtScale = albumArtScale,
            albumArtHorizontalAlign = albumArtHorizontalAlign,
            albumArtVerticalAlign = albumArtVerticalAlign,
            controlsPlacement = controlsPlacement,
            controlsAlignment = controlsAlignment,
            buttonOrder = buttonOrder,
            controlsAlpha = controlsAlpha,
            lyricsPlacement = lyricsPlacement,
            lyricsAlignment = lyricsAlignment,
            artCornerRadiusDp = artCornerRadiusDp,
            showArtShadow = showArtShadow,
            titleAlignment = titleAlignment,
            showLyricsPreview = showLyricsPreview,
            showBottomDock = showBottomDock,
            showSeekTimes = showSeekTimes,
            showAmbientGlow = showAmbientGlow,
            seekBarStyle = seekBarStyle,
            controlScale = controlScale,
            cardCornerRadiusDp = cardCornerRadiusDp,
            elementSpacingDp = elementSpacingDp,
            titleScale = titleScale,
            showAlbumName = showAlbumName,
            showTrackBadge = showTrackBadge,
            showHeaderThemeToggle = showHeaderThemeToggle,
            nowPlayingAccentMode = nowPlayingAccentMode,
            cardStyleFullWidthSeekBar = cardStyleFullWidthSeekBar,
            showRemainingTime = showRemainingTime,
            playButtonShape = playButtonShape,
            backdropStyle = backdropStyle,
            showArtistName = showArtistName,
            showFavoriteButton = showFavoriteButton,
            showSecondaryControls = showSecondaryControls,
            showVolumeSlider = showVolumeSlider,
            lyricsTextScale = lyricsTextScale,
            playPauseArtZoom = playPauseArtZoom
        ).clamped()
}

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
    private val waveformRepository = app.waveformRepository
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
    private val _customFontError = MutableStateFlow<String?>(null)

    private val _lyricsState = MutableStateFlow(LyricsUiState())
    val lyricsState: StateFlow<LyricsUiState> = _lyricsState.asStateFlow()
    private var lyricsFetchJob: Job? = null
    private var lyricsRequestToken: Long = 0L
    private var activeTrackEpoch: Long = 0L

    private val _lyricsBatchProgress = MutableStateFlow(com.example.ui.screens.LyricsBatchProgress())
    val lyricsBatchProgress: StateFlow<com.example.ui.screens.LyricsBatchProgress> = _lyricsBatchProgress.asStateFlow()
    private var batchLyricsJob: Job? = null

    private val _currentWaveformPeaks = MutableStateFlow(
        com.example.data.audio.WaveformRepository.placeholderWaveform(1L)
    )
    val currentWaveformPeaks: StateFlow<List<Float>> = _currentWaveformPeaks.asStateFlow()

    val cachedLyricsCount: StateFlow<Int> = repository.observeLyricsCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val cachedLyricsList: StateFlow<List<com.example.data.local.LyricsEntity>> =
        lyricsRepository.observeAllCachedLyrics()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val customSmartPlaylists: StateFlow<List<com.example.data.smart.SmartPlaylistDefinition>> =
        repository.observeSmartPlaylists()
            .map { entities -> entities.map { com.example.data.smart.SmartPlaylistDefinition.fromEntity(it) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    val playbackState: StateFlow<PlaybackUiState> = playbackController.state
    val playbackProgress: StateFlow<PlaybackProgress> = playbackController.progressState

    private val blacklistedFoldersFlow = prefsRepository.preferencesFlow
        .map { it.blacklistedFolders.map { f -> f.trim().lowercase() }.toSet() }
        .distinctUntilChanged()

    private val libraryGroupsFlow = combine(
        repository.allSongs.distinctUntilChanged(),
        blacklistedFoldersFlow
    ) { rawSongs, hiddenSet ->
        val songs = if (hiddenSet.isEmpty()) {
            rawSongs
        } else {
            rawSongs.filter { it.folderName.trim().lowercase() !in hiddenSet }
        }
        val thirtyDaysAgoSec = (System.currentTimeMillis() / 1000L) - (30L * 24L * 3600L)
        val recentOrdered = songs.sortedWith(
            compareByDescending<SongEntity> { it.dateAddedSec }
                .thenBy { it.title.lowercase() }
                .thenBy { it.id }
        )
        val recentInWindow = recentOrdered.filter { it.dateAddedSec >= thirtyDaysAgoSec }
        GroupedLibrarySnapshot(
            songs = songs,
            albums = buildAlbums(songs),
            artists = buildArtists(songs),
            recentSongs = if (recentInWindow.isNotEmpty()) recentInWindow else recentOrdered,
            mostPlayedSongs = songs.filter { it.playCount > 0 }.sortedWith(
                compareByDescending<SongEntity> { it.playCount }
                    .thenBy { it.title.lowercase() }
                    .thenBy { it.id }
            ),
            historySongs = songs.filter { it.lastPlayedAt > 0L }.sortedWith(
                compareByDescending<SongEntity> { it.lastPlayedAt }
                    .thenBy { it.title.lowercase() }
                    .thenBy { it.id }
            )
        )
    }.flowOn(Dispatchers.Default)

    private val baseLibraryFlow = combine(
        libraryGroupsFlow,
        repository.allSongs.distinctUntilChanged(),
        repository.favoriteSongs,
        repository.playlistSummaries,
        prefsRepository.preferencesFlow
    ) { grouped, unfiltered, favorites, playlists, prefs ->
        Pair(LibraryIntermediate(grouped, favorites, playlists, prefs, ""), unfiltered)
    }.combine(_searchQuery) { (inter, unfiltered), query ->
        Triple(inter.copy(query = query), unfiltered, query)
    }

    val uiState: StateFlow<MusicLibraryUiState> = combine(
        baseLibraryFlow,
        _isSyncing,
        _hasPermission,
        _backgroundStatus,
        _lastSyncResult
    ) { triple, isSyncing, hasPermission, bgStatus, syncResult ->
        val (inter, unfiltered, _) = triple
        val grouped = inter.grouped
        val hiddenSet = inter.prefs.blacklistedFolders.map { it.trim().lowercase() }.toSet()
        val visibleFavorites = if (hiddenSet.isEmpty()) {
            inter.favorites
        } else {
            inter.favorites.filter { it.folderName.trim().lowercase() !in hiddenSet }
        }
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
            favoriteSongs = visibleFavorites,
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

            springPhysicsEnabled = inter.prefs.springPhysicsEnabled,
            customFontPath = inter.prefs.customFontPath,
            customFontName = inter.prefs.customFontName,
            customFontError = _customFontError.value,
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
            shakeToShuffleSensitivity = inter.prefs.shakeToShuffleSensitivity,
            perPlayerSettings = inter.prefs.perPlayerSettings,
            allSongsUnfiltered = unfiltered,
            blacklistedFolders = inter.prefs.blacklistedFolders,
            lrcFolderUri = inter.prefs.lrcFolderUri,
            preferLocalLyrics = inter.prefs.preferLocalLyrics,
            firstTimeSetupCompleted = inter.prefs.firstTimeSetupCompleted,
            hasExistingUserFootprint = inter.prefs.hasPersistedPreferences || unfiltered.isNotEmpty(),
            appFontPreset = inter.prefs.appFontPreset,
            fontFlexWidth = inter.prefs.fontFlexWidth,
            fontFlexRoundness = inter.prefs.fontFlexRoundness,
            homeHeaderFont = inter.prefs.homeHeaderFont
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
        viewModelScope.launch {
            val initialSnapshot = combine(
                prefsRepository.preferencesFlow,
                repository.allSongs
            ) { prefs, songs -> prefs to songs }.first()
            val (initialPrefs, initialSongs) = initialSnapshot
            val hasFootprint = initialPrefs.hasPersistedPreferences || initialSongs.isNotEmpty()
            if (!initialPrefs.firstTimeSetupCompleted && hasFootprint) {
                prefsRepository.setFirstTimeSetupCompleted(true)
            }
        }
        viewModelScope.launch {
            playbackState
                .map { it.currentSong }
                .distinctUntilChanged { a, b ->
                    a?.id == b?.id && a?.dateModifiedSec == b?.dateModifiedSec && a?.sizeBytes == b?.sizeBytes
                }
                .collectLatest { song ->
                    if (song == null) {
                        _currentWaveformPeaks.value = com.example.data.audio.WaveformRepository.placeholderWaveform(1L)
                    } else {
                        val cached = waveformRepository.getCachedWaveform(song)
                        if (cached != null) {
                            _currentWaveformPeaks.value = cached
                        } else {
                            _currentWaveformPeaks.value = com.example.data.audio.WaveformRepository.placeholderWaveform(song.id)
                            // Give ExoPlayer time to acquire its playback decoder before opening a second MediaCodec.
                            delay(450L)
                            val decoded = waveformRepository.getOrComputeWaveform(song)
                            if (playbackState.value.currentSong?.id == song.id) {
                                _currentWaveformPeaks.value = decoded
                            }
                        }
                    }
                }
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

    fun refreshBackgroundStatus() {
        refreshBackgroundStatusAsync()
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
        newCoverUri: Uri? = null,
        resetCustomCover: Boolean = false,
        refetchLyrics: Boolean = true
    ) {
        val cleanTitle = title.trim()
        val cleanArtist = artist.trim().ifBlank { "Unknown Artist" }
        val cleanAlbum = album.trim().ifBlank { "Unknown Album" }
        val cleanAlbumArtist = albumArtist.trim()
        val cleanGenre = genre.trim()
        if (cleanTitle.isBlank()) return

        viewModelScope.launch {
            val existingSong = withContext(Dispatchers.IO) {
                app.database.musicDao().getSongById(songId)
            }
            val resolvedCustomArtUri = when {
                newCoverUri != null -> {
                    val saved = persistCustomSongCover(app, songId, newCoverUri)
                    saved ?: existingSong?.customArtUri
                }
                resetCustomCover -> {
                    clearPersistedCustomSongCover(app, songId, existingSong?.customArtUri)
                    null
                }
                else -> existingSong?.customArtUri
            }

            repository.updateTrackMetadata(
                songId = songId,
                title = cleanTitle,
                artist = cleanArtist,
                album = cleanAlbum,
                albumArtist = cleanAlbumArtist,
                genre = cleanGenre,
                customArtUri = resolvedCustomArtUri
            )
            playbackController.updateCurrentSongMetadata(
                songId = songId,
                title = cleanTitle,
                artist = cleanArtist,
                album = cleanAlbum,
                albumArtist = cleanAlbumArtist,
                genre = cleanGenre,
                customArtUri = resolvedCustomArtUri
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

    fun editTrackTags(
        songId: Long,
        tags: EditableAudioTags,
        newCoverUri: Uri? = null,
        deleteArtwork: Boolean = false,
        writeToFile: Boolean = true,
        refetchLyrics: Boolean = true,
        onResult: (TagWriteOutcome) -> Unit = {}
    ) {
        val cleanTitle = tags.title.trim()
        val cleanArtist = tags.artist.trim().ifBlank { "Unknown Artist" }
        val cleanAlbum = tags.album.trim().ifBlank { "Unknown Album" }
        val cleanAlbumArtist = tags.albumArtist.trim()
        val cleanComposer = tags.composer.trim()
        val cleanGenre = tags.genre.trim()
        val parsedYear = tags.year.trim().take(4).toIntOrNull()?.takeIf { it in 1000..2100 } ?: 0
        val parsedTrack = tags.trackNumber.trim().substringBefore('/').toIntOrNull()?.coerceAtLeast(0) ?: 0
        if (cleanTitle.isBlank()) {
            onResult(TagWriteOutcome.Failure("Title cannot be empty."))
            return
        }

        viewModelScope.launch {
            val existingSong = withContext(Dispatchers.IO) {
                app.database.musicDao().getSongById(songId)
            }
            if (existingSong == null) {
                onResult(TagWriteOutcome.Failure("Track not found in library."))
                return@launch
            }

            val resolvedCustomArtUri = when {
                newCoverUri != null -> {
                    val saved = persistCustomSongCover(app, songId, newCoverUri)
                    saved ?: existingSong.customArtUri
                }
                deleteArtwork -> {
                    clearPersistedCustomSongCover(app, songId, existingSong.customArtUri)
                    null
                }
                else -> existingSong.customArtUri
            }

            var fileOutcome: TagWriteOutcome = TagWriteOutcome.Success(
                wroteEmbeddedFile = false,
                message = "Saved tags in BitFlow library"
            )

            if (writeToFile) {
                fileOutcome = TagWriter.writeTagsForSong(
                    context = app,
                    song = existingSong,
                    tags = tags.copy(
                        title = cleanTitle,
                        artist = cleanArtist,
                        album = cleanAlbum,
                        albumArtist = cleanAlbumArtist,
                        composer = cleanComposer,
                        genre = cleanGenre
                    ),
                    newCoverUri = newCoverUri,
                    deleteEmbeddedArtwork = deleteArtwork
                )
            }

            // If Android 11+ scoped storage permission is required, defer final toast until approval
            if (fileOutcome is TagWriteOutcome.RequiresWritePermission) {
                persistFullTagsToLibrary(
                    songId = songId,
                    title = cleanTitle,
                    artist = cleanArtist,
                    album = cleanAlbum,
                    albumArtist = cleanAlbumArtist,
                    composer = cleanComposer,
                    genre = cleanGenre,
                    year = parsedYear,
                    trackNumber = parsedTrack,
                    customArtUri = resolvedCustomArtUri,
                    refetchLyrics = refetchLyrics
                )
                onResult(fileOutcome)
                return@launch
            }

            persistFullTagsToLibrary(
                songId = songId,
                title = cleanTitle,
                artist = cleanArtist,
                album = cleanAlbum,
                albumArtist = cleanAlbumArtist,
                composer = cleanComposer,
                genre = cleanGenre,
                year = parsedYear,
                trackNumber = parsedTrack,
                customArtUri = resolvedCustomArtUri,
                refetchLyrics = refetchLyrics
            )

            when (fileOutcome) {
                is TagWriteOutcome.Success -> {
                    val suffix = if (fileOutcome.wroteEmbeddedFile) " (written to file)" else ""
                    _events.emit("Saved tags for \"$cleanTitle\"$suffix")
                }
                is TagWriteOutcome.Failure -> {
                    _events.emit("Saved in library · ${fileOutcome.message}")
                }
                else -> Unit
            }
            onResult(fileOutcome)
        }
    }

    fun commitPendingTagWrite(
        pending: TagWriteOutcome.RequiresWritePermission,
        songId: Long,
        tags: EditableAudioTags,
        newCoverUri: Uri?,
        deleteArtwork: Boolean,
        refetchLyrics: Boolean
    ) {
        viewModelScope.launch {
            val outcome = TagWriter.commitStagedWrite(app, pending)
            when (outcome) {
                is TagWriteOutcome.Success -> _events.emit("Saved tags to \"${tags.title.ifBlank { "audio file" }}\"")
                is TagWriteOutcome.Failure -> _events.emit(outcome.message)
                else -> Unit
            }
        }
    }

    private suspend fun persistFullTagsToLibrary(
        songId: Long,
        title: String,
        artist: String,
        album: String,
        albumArtist: String,
        composer: String,
        genre: String,
        year: Int,
        trackNumber: Int,
        customArtUri: String?,
        refetchLyrics: Boolean
    ) {
        repository.updateFullTrackTags(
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
        playbackController.updateCurrentSongMetadata(
            songId = songId,
            title = title,
            artist = artist,
            album = album,
            albumArtist = albumArtist,
            genre = genre,
            customArtUri = customArtUri,
            composer = composer,
            year = year,
            trackNumber = trackNumber
        )
        _lyricsState.update {
            it.copy(
                songId = songId,
                queryTitle = title,
                queryArtist = cleanArtistName(artist),
                lyricsContent = null,
                errorMessage = null
            )
        }
        if (refetchLyrics) {
            fetchLyrics()
        }
    }

    fun moveHomeSection(section: HomeSectionId, delta: Int) {
        val current = HomeSectionId.normalizeOrder(uiState.value.homeSectionOrder).toMutableList()
        val fromIndex = current.indexOf(section)
        if (fromIndex < 0) return
        val toIndex = (fromIndex + delta).coerceIn(0, current.lastIndex)
        if (fromIndex == toIndex) return
        val item = current.removeAt(fromIndex)
        current.add(toIndex, item)
        viewModelScope.launch { prefsRepository.setHomeSectionOrder(current) }
    }

    fun setHomeSectionVisible(section: HomeSectionId, visible: Boolean) {
        val currentHidden = uiState.value.hiddenHomeSections.toMutableSet()
        if (visible) {
            currentHidden.remove(section)
        } else {
            currentHidden.add(section)
        }
        viewModelScope.launch { prefsRepository.setHiddenHomeSections(currentHidden) }
    }

    fun resetHomeLayout() {
        viewModelScope.launch {
            prefsRepository.resetHomeLayout()
            _events.emit("Home layout reset to default")
        }
    }

    fun setShakeToShuffleEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setShakeToShuffleEnabled(enabled) }
    }

    fun setShakeToShuffleSensitivity(sensitivity: Float) {
        viewModelScope.launch {
            prefsRepository.setShakeToShuffleSensitivity(sensitivity.coerceIn(0f, 1f))
        }
    }

    fun triggerShakeToShuffle() {
        val pool = uiState.value.allSongs.ifEmpty { uiState.value.songs }
        if (pool.isEmpty()) return
        val currentId = playbackState.value.currentSong?.id
        val shuffled = pool.shuffled().let { list ->
            if (list.size > 1 && list.first().id == currentId) {
                list.drop(1) + list.first()
            } else {
                list
            }
        }
        playbackController.playQueue(shuffled, 0, shuffle = true)
        viewModelScope.launch {
            prefsRepository.setShuffleEnabled(true)
            _events.emit("Shuffled: ${shuffled.first().title}")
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
                    if (matchesActiveSong) {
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
        val preferLocal = uiState.value.preferLocalLyrics
        val lrcFolder = uiState.value.lrcFolderUri
        val localFound = if (preferLocal) {
            com.example.data.lyrics.LocalLyricsReader.findLocalLyricsForSong(app, song, lrcFolder)
        } else {
            null
        }
        val cached = if (localFound != null) {
            lyricsRepository.saveLocalLyricsResult(song.title, cleanArtist, localFound)
        } else {
            lyricsRepository.getCachedLyrics(song.title, cleanArtist)
        }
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



    fun setSpringPhysicsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setSpringPhysicsEnabled(enabled) }
    }

    fun setAppFontPreset(preset: AppFontPreset) {
        viewModelScope.launch { prefsRepository.setAppFontPreset(preset) }
    }

    fun setFontFlexWidth(width: Float) {
        viewModelScope.launch { prefsRepository.setFontFlexWidth(width) }
    }

    fun setFontFlexRoundness(roundness: Float) {
        viewModelScope.launch { prefsRepository.setFontFlexRoundness(roundness) }
    }

    fun setHomeHeaderFont(option: HomeHeaderFontOption) {
        viewModelScope.launch { prefsRepository.setHomeHeaderFont(option) }
    }

    fun resetFontStudio() {
        viewModelScope.launch {
            _customFontError.value = null
            val currentPath = uiState.value.customFontPath
            if (!currentPath.isNullOrBlank()) {
                CustomFontManager.clearCustomFont(app, currentPath)
                prefsRepository.setCustomFont(null, null)
            }
            prefsRepository.resetFontStudio()
            _events.emit("Restored default Google Sans Rounded font")
        }
    }

    fun importCustomFont(uri: android.net.Uri) {
        viewModelScope.launch {
            _customFontError.value = null
            val result = CustomFontManager.importFontFromUri(app, uri)
            result.onSuccess { imported ->
                prefsRepository.setCustomFont(imported.internalPath, imported.displayName)
                _events.emit("Applied font: ${imported.displayName}")
            }.onFailure { err ->
                val message = err.message ?: "Failed to load font file."
                _customFontError.value = message
                _events.emit(message)
            }
        }
    }

    fun resetCustomFont() {
        viewModelScope.launch {
            _customFontError.value = null
            val currentPath = uiState.value.customFontPath
            CustomFontManager.clearCustomFont(app, currentPath)
            prefsRepository.setCustomFont(null, null)
            _events.emit("Restored Google Sans Rounded font")
        }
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

    fun applySetupEqPreset(preset: EqualizerSpec.Preset) {
        viewModelScope.launch {
            if (preset.name.equals("Flat", ignoreCase = true)) {
                prefsRepository.setEqPreset(preset)
                prefsRepository.setEqEnabled(false)
            } else {
                prefsRepository.setEqEnabled(true)
                prefsRepository.setEqPreset(preset)
            }
        }
    }

    fun completeFirstTimeSetup() {
        viewModelScope.launch {
            prefsRepository.setFirstTimeSetupCompleted(true)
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
        val activeLook = uiState.value.nowPlayingLook
        resetPlayerSettings(activeLook)
    }

    fun updatePlayerSettings(
        targetLook: NowPlayingLook,
        transform: (NowPlayingLookSettings) -> NowPlayingLookSettings
    ) {
        viewModelScope.launch {
            prefsRepository.updatePlayerSettings(targetLook, transform)
        }
    }

    fun resetPlayerSettings(targetLook: NowPlayingLook) {
        viewModelScope.launch {
            prefsRepository.resetPlayerSettings(targetLook)
            _events.emit("Reset ${targetLook.label} settings to default")
        }
    }

    fun copyPlayerSettings(
        fromLook: NowPlayingLook,
        toLook: NowPlayingLook,
        overrideSource: NowPlayingLookSettings? = null
    ) {
        viewModelScope.launch {
            prefsRepository.copyPlayerSettings(fromLook, toLook, overrideSource)
            _events.emit("Copied ${fromLook.label} settings to ${toLook.label}")
        }
    }

    fun applyNowPlayingCustomizations(updates: Map<NowPlayingLook, NowPlayingLookSettings>) {
        viewModelScope.launch {
            prefsRepository.applyMultiplePlayerSettings(updates)
        }
    }

    fun applyNowPlayingCustomization(draft: com.example.ui.screens.NowPlayingCustomizationDraft) {
        viewModelScope.launch {
            prefsRepository.applyNowPlayingCustomization(draft)
        }
    }

    fun emitUiMessage(message: String) {
        viewModelScope.launch {
            _events.emit(message)
        }
    }

    // Smart Playlists
    fun saveSmartPlaylist(definition: com.example.data.smart.SmartPlaylistDefinition) {
        viewModelScope.launch {
            val isUpdate = !definition.isBuiltIn && definition.id > 0L
            repository.upsertSmartPlaylist(definition.toEntity())
            _events.emit(if (isUpdate) "Updated \"${definition.name}\"" else "Created smart playlist \"${definition.name}\"")
        }
    }

    fun deleteSmartPlaylist(definition: com.example.data.smart.SmartPlaylistDefinition) {
        if (definition.isBuiltIn || definition.id <= 0L) return
        viewModelScope.launch {
            repository.deleteSmartPlaylist(definition.id)
            _events.emit("Deleted \"${definition.name}\"")
        }
    }

    // M3U / M3U8 Playlist Import
    fun importM3uPlaylist(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val (rawText, fileName) = withContext(Dispatchers.IO) {
                    val name = runCatching {
                        androidx.documentfile.provider.DocumentFile.fromSingleUri(app, uri)?.name
                    }.getOrNull() ?: uri.lastPathSegment
                    val text = app.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText()
                    } ?: error("Unable to read playlist file")
                    text to name
                }
                val parsed = com.example.data.smart.M3uPlaylistParser.parse(rawText, fileName)
                if (parsed.entries.isEmpty()) {
                    _events.emit("No tracks found in playlist file")
                    return@launch
                }
                val library = repository.getAllSongsSnapshot()
                val matched = com.example.data.smart.M3uPlaylistParser.matchAgainstLibrary(parsed, library)
                if (matched.matchedSongs.isEmpty()) {
                    _events.emit("0 of ${matched.totalEntries} tracks matched your library")
                    return@launch
                }
                val playlistId = repository.createPlaylist(matched.playlistName)
                repository.addSongsToPlaylist(playlistId, matched.matchedSongs.map { it.id })
                val msg = if (matched.unmatchedCount > 0) {
                    "Imported \"${matched.playlistName}\" (${matched.matchedSongs.size} matched, ${matched.unmatchedCount} skipped)"
                } else {
                    "Imported \"${matched.playlistName}\" (${matched.matchedSongs.size} tracks)"
                }
                _events.emit(msg)
            }.onFailure { err ->
                _events.emit("Playlist import failed: ${err.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    // Folder Blacklist
    fun setFolderBlacklisted(folderName: String, blacklisted: Boolean) {
        viewModelScope.launch {
            prefsRepository.setFolderBlacklisted(folderName, blacklisted)
            val action = if (blacklisted) "Hidden" else "Restored"
            _events.emit("$action folder \"$folderName\"")
        }
    }

    // Local/Embedded Lyrics & SAF .lrc Export Folder
    fun setPreferLocalLyrics(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setPreferLocalLyrics(enabled)
            _events.emit(
                if (enabled) "Preferring local .lrc & embedded lyrics"
                else "Using cached & online lyrics first"
            )
        }
    }

    fun setLrcFolderUri(treeUri: Uri?) {
        viewModelScope.launch {
            if (treeUri != null) {
                runCatching {
                    val flags = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or
                        android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    app.contentResolver.takePersistableUriPermission(treeUri, flags)
                }
            }
            prefsRepository.setLrcFolderUri(treeUri?.toString())
            _events.emit(
                if (treeUri != null) "Saved .lrc folder"
                else "Cleared saved .lrc folder"
            )
        }
    }

    fun deleteCachedLyricsEntry(trackKey: String) {
        viewModelScope.launch {
            lyricsRepository.deleteCachedLyricsByKey(trackKey)
        }
    }

    fun startBatchFetchLyrics(
        songs: List<SongEntity>,
        upgradePlainToSynced: Boolean = false
    ) {
        if (songs.isEmpty()) {
            emitUiMessage("No songs to fetch lyrics for")
            return
        }
        batchLyricsJob?.cancel()
        batchLyricsJob = viewModelScope.launch {
            val source = uiState.value.preferredLyricsSource
            val preferLocal = uiState.value.preferLocalLyrics
            val lrcFolder = uiState.value.lrcFolderUri
            var processed = 0
            var fetched = 0
            var skipped = 0
            var failed = 0

            _lyricsBatchProgress.value = com.example.ui.screens.LyricsBatchProgress(
                isRunning = true,
                total = songs.size,
                processed = 0
            )

            try {
                for (song in songs) {
                    val cleanArtist = cleanArtistName(song.artist)
                    _lyricsBatchProgress.value = _lyricsBatchProgress.value.copy(
                        currentTrackTitle = song.title
                    )
                    val existing = lyricsRepository.getCachedLyrics(song.title, cleanArtist)
                    val needsFetch = existing == null || (upgradePlainToSynced && !existing.isSynced)
                    if (!needsFetch) {
                        skipped++
                    } else {
                        val local = if (preferLocal) {
                            com.example.data.lyrics.LocalLyricsReader.findLocalLyricsForSong(app, song, lrcFolder)
                        } else {
                            null
                        }
                        if (local != null) {
                            lyricsRepository.saveLocalLyricsResult(song.title, cleanArtist, local)
                            fetched++
                        } else {
                            val result = lyricsRepository.fetchLyrics(
                                title = song.title,
                                artist = cleanArtist,
                                album = song.album,
                                durationSec = song.durationMs / 1000L,
                                source = source
                            )
                            if (result.isSuccess) fetched++ else failed++
                            delay(250L)
                        }
                    }
                    processed++
                    _lyricsBatchProgress.value = _lyricsBatchProgress.value.copy(
                        processed = processed,
                        fetched = fetched,
                        skipped = skipped,
                        failed = failed
                    )
                }
                val summary = "Done: saved $fetched • skipped $skipped • missed $failed"
                _lyricsBatchProgress.value = _lyricsBatchProgress.value.copy(
                    isRunning = false,
                    currentTrackTitle = "",
                    statusMessage = summary
                )
                _events.emit(summary)
            } catch (ce: kotlinx.coroutines.CancellationException) {
                val summary = "Stopped after $processed/${songs.size} (saved $fetched)"
                _lyricsBatchProgress.value = _lyricsBatchProgress.value.copy(
                    isRunning = false,
                    currentTrackTitle = "",
                    statusMessage = summary
                )
                throw ce
            }
        }
    }

    fun cancelBatchFetchLyrics() {
        batchLyricsJob?.cancel()
    }

    fun exportAllSyncedLrcToFolder() {
        val folderUri = uiState.value.lrcFolderUri
        if (folderUri.isNullOrBlank()) {
            emitUiMessage("Pick a .lrc export folder first")
            return
        }
        viewModelScope.launch {
            val all = lyricsRepository.getAllCachedLyricsSnapshot()
            val summary = com.example.data.lyrics.LocalLyricsReader.exportLyricsToFolder(
                context = app,
                treeUriString = folderUri,
                entities = all
            )
            val msg = "Exported ${summary.exported} .lrc files" +
                if (summary.skippedNoSynced > 0) " (${summary.skippedNoSynced} plain skipped)" else "" +
                if (summary.failed > 0) " (${summary.failed} failed)" else ""
            _events.emit(msg)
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

    fun restoreSettingsFromUri(uri: Uri, onRestored: (() -> Unit)? = null) {
        viewModelScope.launch {
            val readResult = runCatching {
                withContext(Dispatchers.IO) {
                    app.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText()
                    } ?: error("Unable to read selected backup file")
                }
            }
            readResult.fold(
                onSuccess = { json ->
                    val ok = restoreSettingsFromJson(json)
                    if (ok) onRestored?.invoke()
                },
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
                val ordered = list.sortedWith(
                    compareBy<SongEntity> { if (it.trackNumber > 0) it.trackNumber else Int.MAX_VALUE }
                        .thenBy { it.title.lowercase() }
                        .thenBy { it.id }
                )
                val rep = ordered.first()
                AlbumGroup(
                    albumKey = key,
                    albumId = rep.albumId,
                    title = rep.album.ifBlank { "Unknown Album" },
                    artist = rep.albumArtist.ifBlank { rep.artist },
                    year = ordered.maxOfOrNull { it.year } ?: 0,
                    artUri = ordered.firstNotNullOfOrNull { it.effectiveArtUri },
                    songCount = ordered.size,
                    totalDurationMs = ordered.sumOf { it.durationMs }
                )
            }
            .sortedWith(compareBy<AlbumGroup> { it.title.lowercase() }.thenBy { it.albumKey })
    }

    private fun buildArtists(songs: List<SongEntity>): List<ArtistGroup> {
        return songs.groupBy { it.artist.ifBlank { "Unknown Artist" } }
            .map { (artistName, list) ->
                val ordered = list.sortedWith(compareBy<SongEntity> { it.title.lowercase() }.thenBy { it.id })
                ArtistGroup(
                    artistName = artistName,
                    songCount = ordered.size,
                    albumCount = ordered.map { albumGroupKey(it) }.distinct().size,
                    artUri = ordered.firstNotNullOfOrNull { it.effectiveArtUri }
                )
            }
            .sortedWith(compareBy<ArtistGroup> { it.artistName.lowercase() }.thenBy { it.artistName })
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
