package com.example.ui

import android.Manifest
import android.os.Build
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.example.ui.components.CustomBackgroundConfig
import com.example.ui.components.CustomBackgroundLayer
import com.example.ui.components.LocalCustomBackgroundConfig
import com.example.ui.components.LocalSongLaunchOriginRecorder
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.LocalPlaybackProgress
import com.example.ui.theme.NowPlayingBerryDeep
import com.example.ui.theme.rememberReducedMotion
import com.example.widget.EchoXControlsWidgetProvider
import com.example.widget.EchoXLyricsWidgetProvider
import com.example.widget.EchoXWidgetProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.SongEntity
import com.example.data.sync.DeviceMusicScanner
import com.example.player.BackgroundPlaybackHelper
import com.example.player.ObserveShakeToShuffle
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.activity.result.IntentSenderRequest
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.example.ui.components.AddToPlaylistDialog
import com.example.ui.components.BackgroundUsagePromptDialog
import com.example.ui.components.EditTrackMetadataDialog
import com.example.ui.components.FloatingPillNavBar
import com.example.ui.components.LocalSongSelectionActions
import com.example.ui.components.LocalSongSelectionScopeList
import com.example.ui.components.LocalSongSelectionState
import com.example.ui.components.SongSelectionActions
import com.example.ui.components.SongSelectionState
import com.example.ui.screens.AlbumDetailScreen
import com.example.ui.screens.ArtistDetailScreen
import com.example.ui.screens.CollectionSongsDetailScreen
import com.example.ui.screens.EchoXSettingsSheet
import com.example.ui.screens.ExteraMiniPlayerBar
import com.example.ui.screens.FirstTimeSetupScreen
import com.example.ui.screens.HomeLayoutCustomizeSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.LiveEditPreviewStage
import com.example.ui.screens.MiniPlayerBar
import com.example.ui.screens.MiuixAccordNowPlayingOverlay
import com.example.ui.screens.MiuixPlayerCustomizeSheet
import com.example.ui.screens.MiuixBottomNavigationBar
import com.example.ui.screens.MiuixMiniPlayerBar
import com.example.ui.screens.MiuixThemeSettingsPage
import com.example.ui.screens.NowPlayingCustomizationDraft
import com.example.ui.screens.NowPlayingOverlay
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.ShiftExpressiveMiniPlayerBar
import com.example.ui.screens.ShiftExpressiveQueueSheet
import com.example.ui.screens.ShiftMiniPlayerBar
import com.example.ui.screens.ShiftNavigationBar
import com.example.ui.screens.SmartCollectionType
import androidx.compose.foundation.isSystemInDarkTheme
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.EchoXMiuixTheme
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.LocalIsMiuixUi
import com.example.ui.theme.LocalMiuixBackdrop
import com.example.ui.theme.LocalMiuixHazeState
import com.example.ui.theme.MiniPlayerStyle
import com.example.ui.theme.NavigationStyle
import com.example.ui.theme.NowPlayingLook
import com.example.ui.theme.SonoraTheme
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.MiHome
import top.yukonga.miuix.kmp.icon.symbol.Music1
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon

object SonoraRoutes {
    const val ROUTE_HOME = "home"
    const val ROUTE_SEARCH = "search"
    const val ROUTE_LIBRARY = "library"
    const val ROUTE_ALBUM_DETAIL = "album/{albumKey}"
    const val ROUTE_ARTIST_DETAIL = "artist/{artistName}"
    const val ROUTE_SMART_COLLECTION = "collection/{type}"
    const val ROUTE_PLAYLIST_DETAIL = "playlist/{playlistId}"

    fun encodeArg(value: String): String =
        Base64.encodeToString(
            value.toByteArray(Charsets.UTF_8),
            Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
        )

    fun decodeArg(encoded: String): String = try {
        String(
            Base64.decode(encoded, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING),
            Charsets.UTF_8
        )
    } catch (_: Throwable) {
        encoded
    }

    fun albumDetail(albumKey: String): String = "album/${encodeArg(albumKey)}"
    fun artistDetail(artistName: String): String = "artist/${encodeArg(artistName)}"
    fun smartCollection(type: SmartCollectionType): String = "collection/${type.name}"
    fun playlistDetail(playlistId: Long): String = "playlist/$playlistId"
}

internal data class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

internal val topLevelDestinations = listOf(
    TopLevelDestination(
        route = SonoraRoutes.ROUTE_HOME,
        label = "Home",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    TopLevelDestination(
        route = SonoraRoutes.ROUTE_SEARCH,
        label = "Search",
        selectedIcon = Icons.Rounded.Search,
        unselectedIcon = Icons.Outlined.Search,
        testTag = "nav_search"
    ),
    TopLevelDestination(
        route = SonoraRoutes.ROUTE_LIBRARY,
        label = "Library",
        selectedIcon = Icons.Rounded.LibraryMusic,
        unselectedIcon = Icons.Outlined.LibraryMusic,
        testTag = "nav_library"
    )
)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SonoraApp(viewModel: MusicViewModel) {
    val uiStateState = viewModel.uiState.collectAsStateWithLifecycle()
    val playbackStateState = viewModel.playbackState.collectAsStateWithLifecycle()
    val lyricsStateState = viewModel.lyricsState.collectAsStateWithLifecycle()
    val cachedLyricsCountState = viewModel.cachedLyricsCount.collectAsStateWithLifecycle()
    val cachedLyricsListState = viewModel.cachedLyricsList.collectAsStateWithLifecycle()
    val customSmartPlaylistsState = viewModel.customSmartPlaylists.collectAsStateWithLifecycle()
    val lyricsBatchProgressState = viewModel.lyricsBatchProgress.collectAsStateWithLifecycle()
    val currentWaveformPeaksState = viewModel.currentWaveformPeaks.collectAsStateWithLifecycle()
    val uiState by uiStateState
    val playbackState by playbackStateState

    val context = LocalContext.current
    val uiScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var nowPlayingExpanded by rememberSaveable { mutableStateOf(false) }
    var nowPlayingLaunchOrigin by remember { mutableStateOf<Rect?>(null) }
    var expandFromSongOrigin by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showMiuixThemeSettings by rememberSaveable { mutableStateOf(false) }
    var showHomeLayoutSheet by remember { mutableStateOf(false) }
    var showMiuixCustomizeSheet by remember { mutableStateOf(false) }
    var showMiuixCopyPlayerDialog by remember { mutableStateOf(false) }
    var miuixCustomizeDraft by remember { mutableStateOf<NowPlayingCustomizationDraft?>(null) }
    var miuixInitialSnapshot by remember { mutableStateOf<NowPlayingCustomizationDraft?>(null) }
    var miuixPeekFullScreen by remember { mutableStateOf(false) }
    var showEqualizerSheet by remember { mutableStateOf(false) }
    var showMiniQueueSheet by remember { mutableStateOf(false) }
    var showFolderBrowserSheet by remember { mutableStateOf(false) }
    var showHiddenFoldersSheet by remember { mutableStateOf(false) }
    var showLyricsManagerSheet by remember { mutableStateOf(false) }
    var showSmartBuilderSheet by remember { mutableStateOf(false) }
    var editingSmartPlaylist by remember { mutableStateOf<com.example.data.smart.SmartPlaylistDefinition?>(null) }
    var activeSmartPlaylistDetail by remember { mutableStateOf<com.example.data.smart.SmartPlaylistDefinition?>(null) }
    var songToAddToPlaylist by remember { mutableStateOf<SongEntity?>(null) }
    var songsToAddToPlaylist by remember { mutableStateOf<List<SongEntity>>(emptyList()) }
    var songsPendingDelete by remember { mutableStateOf<List<SongEntity>>(emptyList()) }
    var songToEditMetadata by remember { mutableStateOf<SongEntity?>(null) }
    val songSelectionState = remember { SongSelectionState() }
    val haptics = LocalHapticFeedback.current
    var startupUiSettled by remember { mutableStateOf(false) }
    var showFirstTimeSetupSession by rememberSaveable { mutableStateOf(false) }
    var isSetupReplayMode by rememberSaveable { mutableStateOf(false) }
    var setupAutoEvaluated by rememberSaveable { mutableStateOf(false) }
    var setupBackupRestored by rememberSaveable { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshBackgroundStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(
        uiState.preferencesLoaded,
        uiState.firstTimeSetupCompleted,
        uiState.hasExistingUserFootprint
    ) {
        if (uiState.preferencesLoaded && !setupAutoEvaluated) {
            setupAutoEvaluated = true
            if (!uiState.firstTimeSetupCompleted && !uiState.hasExistingUserFootprint) {
                isSetupReplayMode = false
                setupBackupRestored = false
                showFirstTimeSetupSession = true
            }
        }
    }

    ObserveShakeToShuffle(
        enabled = uiState.shakeToShuffleEnabled && uiState.allSongsCount > 0,
        sensitivity = uiState.shakeToShuffleSensitivity,
        onShake = {
            if (uiState.hapticsEnabled) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            viewModel.triggerShakeToShuffle()
        }
    )

    LaunchedEffect(Unit) {
        withFrameNanos { }
        delay(220L)
        startupUiSettled = true
    }

    val openSongWithMotion: (SongEntity, List<SongEntity>) -> Unit = remember(viewModel) {
        { song, queue ->
            viewModel.playSong(song, queue)
            expandFromSongOrigin = true
            nowPlayingExpanded = true
        }
    }
    val expandFromMiniPlayer: () -> Unit = remember {
        {
            expandFromSongOrigin = false
            nowPlayingLaunchOrigin = null
            nowPlayingExpanded = true
        }
    }
    val collapseNowPlaying: () -> Unit = remember {
        {
            expandFromSongOrigin = false
            nowPlayingExpanded = false
        }
    }
    val recordSongOrigin: (Rect?) -> Unit = remember {
        { rect -> nowPlayingLaunchOrigin = rect }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onPermissionResult(granted)
    }

    var pendingBatteryPromptAfterNotification by remember { mutableStateOf(false) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onNotificationPermissionResult(granted)
        if (pendingBatteryPromptAfterNotification) {
            pendingBatteryPromptAfterNotification = false
            if (!BackgroundPlaybackHelper.isIgnoringBatteryOptimizations(context)) {
                BackgroundPlaybackHelper.launchBackgroundUsageRequest(context)
            }
        }
    }

    val importFilesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.importAudioFiles(uris)
        }
    }

    val importFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        treeUri?.let { viewModel.importFolder(it) }
    }

    val backupSettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let { viewModel.backupSettingsToUri(it) }
    }

    val restoreSettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            viewModel.restoreSettingsFromUri(it) {
                if (showFirstTimeSetupSession) {
                    setupBackupRestored = true
                }
            }
        }
    }

    val importM3uLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.importM3uPlaylist(it) }
    }

    val pickLrcFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        treeUri?.let { viewModel.setLrcFolderUri(it) }
    }

    val pickBackgroundLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { viewModel.setCustomBackgroundPhoto(it) }
    }

    val pickHeaderGifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { viewModel.setCustomHeaderGif(it) }
    }

    val pickHomeAvatarLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { viewModel.setHomeUserAvatar(it) }
    }

    val pickHomeBannerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { viewModel.setHomeCustomBanner(it) }
    }

    var pendingMediaStoreDeleteIds by remember { mutableStateOf<List<Long>>(emptyList()) }
    val deleteRequestLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        val ids = pendingMediaStoreDeleteIds
        pendingMediaStoreDeleteIds = emptyList()
        if (result.resultCode == Activity.RESULT_OK && ids.isNotEmpty()) {
            viewModel.deleteSongsFromDb(ids, deletedFromDevice = true)
            songSelectionState.clear()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val requestAudioPermission = remember(audioPermissionLauncher) {
        { audioPermissionLauncher.launch(DeviceMusicScanner.requiredAudioPermission()) }
    }
    val requestBackgroundUsage: () -> Unit = remember(context, notificationPermissionLauncher) {
        {
            val needsNotification = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !BackgroundPlaybackHelper.hasNotificationPermission(context)
            if (needsNotification) {
                pendingBatteryPromptAfterNotification = true
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else if (!BackgroundPlaybackHelper.isIgnoringBatteryOptimizations(context)) {
                BackgroundPlaybackHelper.launchBackgroundUsageRequest(context)
            } else {
                BackgroundPlaybackHelper.openBatterySettings(context)
            }
        }
    }
    val launchFilesPicker = remember(importFilesLauncher) {
        { importFilesLauncher.launch(arrayOf("audio/*")) }
    }
    val launchFolderPicker = remember(importFolderLauncher) {
        { importFolderLauncher.launch(null) }
    }
    val launchBackgroundPicker = remember(pickBackgroundLauncher) {
        {
            pickBackgroundLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
    }
    val launchHeaderGifPicker = remember(pickHeaderGifLauncher) {
        {
            pickHeaderGifLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.SingleMimeType("image/gif"))
            )
        }
    }
    val launchHomeAvatarPicker = remember(pickHomeAvatarLauncher) {
        {
            pickHomeAvatarLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
    }
    val launchHomeBannerPicker = remember(pickHomeBannerLauncher) {
        {
            pickHomeBannerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
    }
    val shareSongs: (List<SongEntity>) -> Unit = remember(context) {
        { songs ->
            val uris = ArrayList<Uri>(songs.mapNotNull { runCatching { Uri.parse(it.uri) }.getOrNull() })
            if (uris.isNotEmpty()) {
                val shareIntent = if (uris.size == 1) {
                    Intent(Intent.ACTION_SEND).apply {
                        type = "audio/*"
                        putExtra(Intent.EXTRA_STREAM, uris.first())
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                } else {
                    Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                        type = "audio/*"
                        putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                }
                runCatching {
                    context.startActivity(Intent.createChooser(shareIntent, "Share ${songs.size} track(s)"))
                }
            }
        }
    }
    val executeDeleteSongs: (List<SongEntity>) -> Unit = remember(context, viewModel, deleteRequestLauncher) {
        { songs ->
            val mediaStoreUris = mutableListOf<Uri>()
            val mediaStoreIds = mutableListOf<Long>()
            val otherSongs = mutableListOf<SongEntity>()
            songs.forEach { song ->
                val uri = runCatching { Uri.parse(song.uri) }.getOrNull()
                if (uri != null && uri.authority == MediaStore.AUTHORITY && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    mediaStoreUris.add(uri)
                    mediaStoreIds.add(song.id)
                } else {
                    otherSongs.add(song)
                }
            }
            if (otherSongs.isNotEmpty()) {
                val deletedIds = mutableListOf<Long>()
                otherSongs.forEach { song ->
                    val uri = runCatching { Uri.parse(song.uri) }.getOrNull()
                    if (uri != null) {
                        runCatching { DocumentsContract.deleteDocument(context.contentResolver, uri) }
                    }
                    deletedIds.add(song.id)
                }
                viewModel.deleteSongsFromDb(deletedIds, deletedFromDevice = false)
            }
            if (mediaStoreUris.isNotEmpty() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                runCatching {
                    val intentSender = MediaStore.createDeleteRequest(context.contentResolver, mediaStoreUris).intentSender
                    pendingMediaStoreDeleteIds = mediaStoreIds
                    deleteRequestLauncher.launch(IntentSenderRequest.Builder(intentSender).build())
                }.onFailure {
                    viewModel.deleteSongsFromDb(mediaStoreIds, deletedFromDevice = false)
                    songSelectionState.clear()
                }
            } else {
                songSelectionState.clear()
            }
        }
    }

    val customBgConfig = remember(
        uiState.customBackgroundUri,
        uiState.customBackgroundBlur,
        uiState.customBackgroundBlurRadius,
        uiState.customBackgroundDim,
        uiState.customBackgroundCardOpacity,
        uiState.customBackgroundApplyToNowPlaying
    ) {
        CustomBackgroundConfig(
            uri = uiState.customBackgroundUri,
            blurEnabled = uiState.customBackgroundBlur,
            blurRadiusDp = uiState.customBackgroundBlurRadius,
            dimAlpha = uiState.customBackgroundDim,
            cardOpacity = uiState.customBackgroundCardOpacity,
            applyToNowPlaying = uiState.customBackgroundApplyToNowPlaying
        )
    }

    val isDarkTheme = when (uiState.themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val onToggleThemeMode = remember(isDarkTheme) {
        {
            viewModel.setThemeMode(if (isDarkTheme) AppThemeMode.LIGHT else AppThemeMode.DARK)
        }
    }

    val customBgConfigState = rememberUpdatedState(customBgConfig)
    val isDarkThemeState = rememberUpdatedState(isDarkTheme)
    val onToggleThemeModeState = rememberUpdatedState(onToggleThemeMode)
    val requestAudioPermissionState = rememberUpdatedState(requestAudioPermission)
    val requestBackgroundUsageState = rememberUpdatedState(requestBackgroundUsage)
    val launchFilesPickerState = rememberUpdatedState(launchFilesPicker)
    val launchFolderPickerState = rememberUpdatedState(launchFolderPicker)
    val launchBackgroundPickerState = rememberUpdatedState(launchBackgroundPicker)

    val appContent = remember {
        movableContentOf {
        val uiState by uiStateState
        val playbackState by playbackStateState
        val lyricsState by lyricsStateState
        val cachedLyricsCount by cachedLyricsCountState
        val cachedLyricsList by cachedLyricsListState
        val customSmartPlaylists by customSmartPlaylistsState
        val lyricsBatchProgress by lyricsBatchProgressState
        val currentWaveformPeaks by currentWaveformPeaksState
        val customBgConfig by customBgConfigState
        androidx.compose.runtime.CompositionLocalProvider(
            com.example.ui.components.LocalWaveformPeaks provides currentWaveformPeaks
        ) {
        val isDarkTheme by isDarkThemeState
        val onToggleThemeMode by onToggleThemeModeState
        val requestAudioPermission by requestAudioPermissionState
        val requestBackgroundUsage by requestBackgroundUsageState
        val launchFilesPicker by launchFilesPickerState
        val launchFolderPicker by launchFolderPickerState
        val launchBackgroundPicker by launchBackgroundPickerState
        val echoXHaptics = LocalEchoXHaptics.current
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        val miuixHazeState = remember { HazeState() }
        val miuixBackdrop = LocalMiuixBackdrop.current

        LaunchedEffect(uiState.miuixUiEnabled) {
            if (!uiState.miuixUiEnabled && showMiuixThemeSettings) {
                showMiuixThemeSettings = false
            }
        }

        val hasMiniPlayer = playbackState.currentSong != null
        val miniPlayerHeightDp = if (hasMiniPlayer) 80.dp else 0.dp

        val navigateTopLevel: (String) -> Unit = remember(navController) {
            { route ->
                navController.navigate(route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }

        val reducedMotion = rememberReducedMotion()
        var isBottomNavVisible by remember { mutableStateOf(true) }
        val currentAutoHide by rememberUpdatedState(true)
        LaunchedEffect(currentRoute) {
            isBottomNavVisible = true
        }
        val nestedScrollConnection = remember {
            var scrollDeltaAccumulator = 0f
            val thresholdPx = 24f
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    if (!currentAutoHide) {
                        if (!isBottomNavVisible) isBottomNavVisible = true
                        return Offset.Zero
                    }
                    if (source == NestedScrollSource.UserInput && available.y != 0f) {
                        if ((available.y < 0f && scrollDeltaAccumulator > 0f) ||
                            (available.y > 0f && scrollDeltaAccumulator < 0f)
                        ) {
                            scrollDeltaAccumulator = 0f
                        }
                        scrollDeltaAccumulator += available.y
                        if (scrollDeltaAccumulator < -thresholdPx && isBottomNavVisible) {
                            isBottomNavVisible = false
                            scrollDeltaAccumulator = 0f
                        } else if (scrollDeltaAccumulator > thresholdPx && !isBottomNavVisible) {
                            isBottomNavVisible = true
                            scrollDeltaAccumulator = 0f
                        }
                    }
                    return Offset.Zero
                }
            }
        }

        CompositionLocalProvider(
            LocalPlaybackProgress provides viewModel.playbackProgress,
            LocalSongLaunchOriginRecorder provides recordSongOrigin,
            LocalCustomBackgroundConfig provides customBgConfig,
            LocalMiuixHazeState provides (if (uiState.miuixUiEnabled) miuixHazeState else null)
        ) {
        SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp
            val navBarBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            val contentBottomPadding = if (useRail) {
                navBarBottomInset + if (hasMiniPlayer) 88.dp else 14.dp
            } else {
                val navHeight = if (uiState.miuixUiEnabled) 90.dp else 82.dp
                val miniHeight = if (uiState.miuixUiEnabled) 80.dp else 78.dp
                navBarBottomInset + navHeight + if (hasMiniPlayer) miniHeight else 0.dp
            }

            Box(modifier = Modifier.fillMaxSize()) {
                if (customBgConfig.isActive) {
                    CustomBackgroundLayer(
                        config = customBgConfig,
                        scrimColor = MaterialTheme.colorScheme.background,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (uiState.miuixUiEnabled) {
                                    Modifier.hazeSource(state = miuixHazeState, zIndex = 0f)
                                } else {
                                    Modifier
                                }
                            )
                    )
                }

            Scaffold(
                containerColor = if (customBgConfig.isActive) Color.Transparent else MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                ),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = contentBottomPadding)
                    )
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            top = innerPadding.calculateTopPadding(),
                            bottom = 0.dp
                        )
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = if (customBgConfig.isActive) {
                                MaterialTheme.colorScheme.surfaceContainer.copy(
                                    alpha = customBgConfig.cardOpacity.coerceIn(0.28f, 0.90f)
                                )
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            modifier = Modifier
                                .fillMaxHeight()
                                .navigationBarsPadding()
                        ) {
                            topLevelDestinations.forEach { dest ->
                                val selected = isTopLevelSelected(currentRoute, dest.route)
                                val railIconBounce = remember { Animatable(1f) }
                                val railIconTilt = remember { Animatable(0f) }
                                LaunchedEffect(selected) {
                                    if (selected && !reducedMotion) {
                                        railIconBounce.snapTo(0.68f)
                                        railIconTilt.snapTo(-10f)
                                        launch {
                                            railIconBounce.animateTo(
                                                targetValue = 1f,
                                                animationSpec = ExpressiveMotion.pillSpatialSpring(reducedMotion = false)
                                            )
                                        }
                                        railIconTilt.animateTo(
                                            targetValue = 0f,
                                            animationSpec = ExpressiveMotion.pillSpatialSpring(reducedMotion = false)
                                        )
                                    } else {
                                        railIconBounce.snapTo(1f)
                                        railIconTilt.snapTo(0f)
                                    }
                                }
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        echoXHaptics.perform(EchoXHapticAction.TAB_SWITCH)
                                        navigateTopLevel(dest.route)
                                    },
                                    icon = {
                                        if (uiState.miuixUiEnabled) {
                                            val miuixSymbol = when (dest.route) {
                                                SonoraRoutes.ROUTE_HOME -> MiuixIcons.Symbol.MiHome
                                                SonoraRoutes.ROUTE_SEARCH -> MiuixIcons.Symbol.Search
                                                else -> MiuixIcons.Symbol.Music1
                                            }
                                            MiuixIcon(
                                                painter = rememberSymbolPainter(
                                                    symbol = miuixSymbol,
                                                    weight = if (selected) SymbolWeights.Demibold else SymbolWeights.Medium
                                                ),
                                                contentDescription = dest.label,
                                                modifier = Modifier.graphicsLayer {
                                                    scaleX = railIconBounce.value
                                                    scaleY = railIconBounce.value
                                                    rotationZ = railIconTilt.value
                                                }
                                            )
                                        } else {
                                            val railIcon = if (selected) dest.selectedIcon else dest.unselectedIcon
                                            Icon(
                                                imageVector = railIcon,
                                                contentDescription = dest.label,
                                                modifier = Modifier.graphicsLayer {
                                                    scaleX = railIconBounce.value
                                                    scaleY = railIconBounce.value
                                                    rotationZ = railIconTilt.value
                                                }
                                            )
                                        }
                                    },
                                    label = { Text(dest.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                        selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .nestedScroll(nestedScrollConnection)
                    ) {

                        BackHandler(enabled = songSelectionState.isActive && !nowPlayingExpanded) {
                            songSelectionState.clear()
                        }

                        val songSelectionActions = remember(uiState.songs) {
                            SongSelectionActions(
                                onAddToPlaylist = { songs -> songsToAddToPlaylist = songs },
                                onShare = { songs -> shareSongs(songs) },
                                onDeleteFromDevice = { songs -> songsPendingDelete = songs },
                                defaultSelectAllSongs = uiState.songs
                            )
                        }

                        CompositionLocalProvider(
                            LocalSongSelectionState provides songSelectionState,
                            LocalSongSelectionScopeList provides uiState.songs,
                            LocalSongSelectionActions provides songSelectionActions
                        ) {
                        NavHost(
                            navController = navController,
                            startDestination = SonoraRoutes.ROUTE_HOME,
                            enterTransition = {
                                val fromOrder = tabOrderForRoute(initialState.destination.route)
                                val toOrder = tabOrderForRoute(targetState.destination.route)
                                when {
                                    reducedMotion -> fadeIn(snap())
                                    fromOrder != null && toOrder != null && fromOrder != toOrder -> {
                                        val dir = if (toOrder > fromOrder) 1 else -1
                                        slideInHorizontally(
                                            animationSpec = ExpressiveMotion.pageEnterSpring(reducedMotion = false),
                                            initialOffsetX = { fullWidth -> (fullWidth * 0.30f * dir).toInt() }
                                        ) + scaleIn(
                                            initialScale = 0.90f,
                                            animationSpec = ExpressiveMotion.pageEnterSpring(reducedMotion = false)
                                        ) + fadeIn(ExpressiveMotion.effectsFloatFast(reducedMotion = false))
                                    }
                                    else -> {
                                        slideInHorizontally(
                                            animationSpec = ExpressiveMotion.pageEnterSpring(reducedMotion = false),
                                            initialOffsetX = { fullWidth -> (fullWidth * 0.36f).toInt() }
                                        ) + scaleIn(
                                            initialScale = 0.89f,
                                            animationSpec = ExpressiveMotion.pageEnterSpring(reducedMotion = false)
                                        ) + fadeIn(ExpressiveMotion.effectsFloatFast(reducedMotion = false))
                                    }
                                }
                            },
                            exitTransition = {
                                val fromOrder = tabOrderForRoute(initialState.destination.route)
                                val toOrder = tabOrderForRoute(targetState.destination.route)
                                when {
                                    reducedMotion -> fadeOut(snap())
                                    fromOrder != null && toOrder != null && fromOrder != toOrder -> {
                                        val dir = if (toOrder > fromOrder) 1 else -1
                                        slideOutHorizontally(
                                            animationSpec = ExpressiveMotion.pageEnterSpring(reducedMotion = false),
                                            targetOffsetX = { fullWidth -> (-fullWidth * 0.22f * dir).toInt() }
                                        ) + scaleOut(
                                            targetScale = 0.93f,
                                            animationSpec = ExpressiveMotion.pageEnterSpring(reducedMotion = false)
                                        ) + fadeOut(ExpressiveMotion.snappyTween(160))
                                    }
                                    else -> {
                                        slideOutHorizontally(
                                            animationSpec = ExpressiveMotion.pageEnterSpring(reducedMotion = false),
                                            targetOffsetX = { fullWidth -> (-fullWidth * 0.22f).toInt() }
                                        ) + scaleOut(
                                            targetScale = 0.92f,
                                            animationSpec = ExpressiveMotion.pageEnterSpring(reducedMotion = false)
                                        ) + fadeOut(ExpressiveMotion.snappyTween(160))
                                    }
                                }
                            },
                            popEnterTransition = {
                                if (reducedMotion) fadeIn(snap())
                                else slideInHorizontally(
                                    animationSpec = ExpressiveMotion.pageEnterSpring(reducedMotion = false),
                                    initialOffsetX = { fullWidth -> (-fullWidth * 0.24f).toInt() }
                                ) + scaleIn(
                                    initialScale = 0.91f,
                                    animationSpec = ExpressiveMotion.pageEnterSpring(reducedMotion = false)
                                ) + fadeIn(ExpressiveMotion.effectsFloatFast(reducedMotion = false))
                            },
                            popExitTransition = {
                                if (reducedMotion) fadeOut(snap())
                                else slideOutHorizontally(
                                    animationSpec = ExpressiveMotion.pageEnterSpring(reducedMotion = false),
                                    targetOffsetX = { fullWidth -> (fullWidth * 0.34f).toInt() }
                                ) + scaleOut(
                                    targetScale = 0.89f,
                                    animationSpec = ExpressiveMotion.pageEnterSpring(reducedMotion = false)
                                ) + fadeOut(ExpressiveMotion.snappyTween(160))
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .then(
                                    if (uiState.miuixUiEnabled) {
                                        Modifier
                                            .then(
                                                if (miuixBackdrop != null && !customBgConfig.isActive) {
                                                    Modifier.layerBackdrop(miuixBackdrop)
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .hazeSource(state = miuixHazeState, zIndex = 1f)
                                            .background(
                                                if (customBgConfig.isActive) Color.Transparent
                                                else MaterialTheme.colorScheme.background
                                            )
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {
                            composable(SonoraRoutes.ROUTE_HOME) {
                                HomeScreen(
                                    uiState = uiState,
                                    playbackState = playbackState,
                                    bottomContentPadding = contentBottomPadding,
                                    onSearchQueryChange = viewModel::setSearchQuery,
                                    onSyncClick = { viewModel.syncDeviceMusic() },
                                    onRequestPermissionClick = requestAudioPermission,
                                    onImportFilesClick = launchFilesPicker,
                                    onImportFolderClick = launchFolderPicker,
                                    onOpenSettings = { showSettingsSheet = true },
                                    onOpenCustomizeLayout = { showHomeLayoutSheet = true },
                                    onShuffleAll = { viewModel.shuffleAll(uiState.allSongs) },
                                    onOpenSmartCollection = { type ->
                                        navController.navigate(SonoraRoutes.smartCollection(type))
                                    },
                                    onSongClick = openSongWithMotion,
                                    onPlayNext = viewModel::playNext,
                                    onAddToQueue = viewModel::addToQueue,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onAddToPlaylist = { songToAddToPlaylist = it },
                                    onEditTrackInfo = { songToEditMetadata = it },
                                    onSaveHomeUserName = viewModel::setHomeUserName,
                                    onPickHomeAvatar = launchHomeAvatarPicker,
                                    onClearHomeAvatar = viewModel::clearHomeUserAvatar,
                                    onPickHomeBanner = launchHomeBannerPicker,
                                    onClearHomeBanner = viewModel::clearHomeCustomBanner,
                                    onHomeBannerBlurChange = viewModel::setHomeBannerBlur,
                                    onHomeBannerBlurRadiusChange = viewModel::setHomeBannerBlurRadius,
                                    onHomeBannerDimChange = viewModel::setHomeBannerDim,
                                    onAlbumClick = { album ->
                                        navController.navigate(SonoraRoutes.albumDetail(album.albumKey))
                                    },
                                    onArtistClick = { artist ->
                                        navController.navigate(SonoraRoutes.artistDetail(artist.artistName))
                                    },
                                    onPlayQueue = { songs ->
                                        if (songs.isNotEmpty()) {
                                            viewModel.playAll(songs)
                                        }
                                    }
                                )
                            }

                            composable(SonoraRoutes.ROUTE_SEARCH) {
                                SearchScreen(
                                    uiState = uiState,
                                    playbackState = playbackState,
                                    bottomContentPadding = contentBottomPadding,
                                    onSearchQueryChange = viewModel::setSearchQuery,
                                    onSongClick = openSongWithMotion,
                                    onAlbumClick = { album ->
                                        navController.navigate(SonoraRoutes.albumDetail(album.albumKey))
                                    },
                                    onArtistClick = { artist ->
                                        navController.navigate(SonoraRoutes.artistDetail(artist.artistName))
                                    },
                                    onPlayNext = viewModel::playNext,
                                    onAddToQueue = viewModel::addToQueue,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onAddToPlaylist = { songToAddToPlaylist = it },
                                    onEditTrackInfo = { songToEditMetadata = it }
                                )
                            }

                            composable(SonoraRoutes.ROUTE_LIBRARY) {
                                LibraryScreen(
                                    uiState = uiState,
                                    playbackState = playbackState,
                                    bottomContentPadding = contentBottomPadding,
                                    onSearchQueryChange = viewModel::setSearchQuery,
                                    onSelectSortOrder = viewModel::setSortOrder,
                                    onSyncClick = { viewModel.syncDeviceMusic() },
                                    onRequestPermissionClick = requestAudioPermission,
                                    onImportFilesClick = launchFilesPicker,
                                    onImportFolderClick = launchFolderPicker,
                                    onOpenSettings = { showSettingsSheet = true },
                                    onSongClick = openSongWithMotion,
                                    onShuffleAll = viewModel::shuffleAll,
                                    onPlayAll = viewModel::playAll,
                                    onPlayNext = viewModel::playNext,
                                    onAddToQueue = viewModel::addToQueue,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onAddToPlaylist = { songToAddToPlaylist = it },
                                    onEditTrackInfo = { songToEditMetadata = it },
                                    onOpenAlbum = { album ->
                                        navController.navigate(SonoraRoutes.albumDetail(album.albumKey))
                                    },
                                    onOpenArtist = { artist ->
                                        navController.navigate(SonoraRoutes.artistDetail(artist.artistName))
                                    },
                                    onOpenSmartCollection = { type ->
                                        navController.navigate(SonoraRoutes.smartCollection(type))
                                    },
                                    onOpenPlaylist = { playlist ->
                                        navController.navigate(SonoraRoutes.playlistDetail(playlist.id))
                                    },
                                    onCreatePlaylist = { name -> viewModel.createPlaylist(name) },
                                    customSmartPlaylists = customSmartPlaylists,
                                    onOpenFolderBrowser = { showFolderBrowserSheet = true },
                                    onOpenSmartPlaylist = { def -> activeSmartPlaylistDetail = def },
                                    onCreateSmartPlaylist = {
                                        editingSmartPlaylist = null
                                        showSmartBuilderSheet = true
                                    },
                                    onImportM3uPlaylist = {
                                        importM3uLauncher.launch(
                                            arrayOf(
                                                "audio/x-mpegurl",
                                                "application/vnd.apple.mpegurl",
                                                "text/plain",
                                                "*/*"
                                            )
                                        )
                                    }
                                )
                            }

                            composable(
                                route = SonoraRoutes.ROUTE_ALBUM_DETAIL,
                                arguments = listOf(navArgument("albumKey") { type = NavType.StringType })
                            ) { backStack ->
                                val albumKey = SonoraRoutes.decodeArg(
                                    backStack.arguments?.getString("albumKey").orEmpty()
                                )
                                val album = remember(uiState.albums, albumKey) {
                                    uiState.albums.firstOrNull { it.albumKey == albumKey }
                                }
                                val albumSongs = remember(uiState.allSongs, albumKey) {
                                    uiState.allSongs
                                        .filter { albumGroupKey(it) == albumKey }
                                        .sortedWith(
                                            compareBy<SongEntity> {
                                                if (it.trackNumber > 0) it.trackNumber else Int.MAX_VALUE
                                            }
                                                .thenBy { it.title.lowercase() }
                                                .thenBy { it.id }
                                        )
                                }
                                AlbumDetailScreen(
                                    albumTitle = album?.title ?: "Album",
                                    albumArtist = album?.artist ?: "Unknown Artist",
                                    artUri = album?.artUri ?: albumSongs.firstNotNullOfOrNull { it.effectiveArtUri },
                                    songs = albumSongs,
                                    playbackState = playbackState,
                                    bottomContentPadding = contentBottomPadding,
                                    onBack = { navController.popBackStack() },
                                    onPlayAll = viewModel::playAll,
                                    onShuffleAll = viewModel::shuffleAll,
                                    onSongClick = openSongWithMotion,
                                    onPlayNext = viewModel::playNext,
                                    onAddToQueue = viewModel::addToQueue,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onAddToPlaylist = { songToAddToPlaylist = it },
                                    onEditTrackInfo = { songToEditMetadata = it }
                                )
                            }

                            composable(
                                route = SonoraRoutes.ROUTE_ARTIST_DETAIL,
                                arguments = listOf(navArgument("artistName") { type = NavType.StringType })
                            ) { backStack ->
                                val artistName = SonoraRoutes.decodeArg(
                                    backStack.arguments?.getString("artistName").orEmpty()
                                )
                                val artistSongs = remember(uiState.allSongs, artistName, uiState.sortOrder) {
                                    val filtered = uiState.allSongs.filter {
                                        it.artist.ifBlank { "Unknown Artist" } == artistName
                                    }
                                    com.example.data.model.sortSongs(filtered, uiState.sortOrder)
                                }
                                ArtistDetailScreen(
                                    artistName = artistName,
                                    songs = artistSongs,
                                    playbackState = playbackState,
                                    bottomContentPadding = contentBottomPadding,
                                    onBack = { navController.popBackStack() },
                                    onPlayAll = viewModel::playAll,
                                    onShuffleAll = viewModel::shuffleAll,
                                    onSongClick = openSongWithMotion,
                                    onPlayNext = viewModel::playNext,
                                    onAddToQueue = viewModel::addToQueue,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onAddToPlaylist = { songToAddToPlaylist = it },
                                    onEditTrackInfo = { songToEditMetadata = it }
                                )
                            }

                            composable(
                                route = SonoraRoutes.ROUTE_SMART_COLLECTION,
                                arguments = listOf(navArgument("type") { type = NavType.StringType })
                            ) { backStack ->
                                val typeName = backStack.arguments?.getString("type").orEmpty()
                                val type = SmartCollectionType.entries.firstOrNull { it.name == typeName }
                                    ?: SmartCollectionType.FAVORITES
                                val collectionSongs = when (type) {
                                    SmartCollectionType.FAVORITES -> uiState.favoriteSongs
                                    SmartCollectionType.RECENTLY_ADDED -> uiState.recentSongs
                                    SmartCollectionType.MOST_PLAYED -> uiState.mostPlayedSongs
                                    SmartCollectionType.HISTORY -> uiState.historySongs
                                }
                                CollectionSongsDetailScreen(
                                    title = type.title,
                                    songs = collectionSongs,
                                    playbackState = playbackState,
                                    bottomContentPadding = contentBottomPadding,
                                    onBack = { navController.popBackStack() },
                                    onPlayAll = viewModel::playAll,
                                    onShuffleAll = viewModel::shuffleAll,
                                    onSongClick = openSongWithMotion,
                                    onPlayNext = viewModel::playNext,
                                    onAddToQueue = viewModel::addToQueue,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onAddToPlaylist = { songToAddToPlaylist = it },
                                    onEditTrackInfo = { songToEditMetadata = it }
                                )
                            }

                            composable(
                                route = SonoraRoutes.ROUTE_PLAYLIST_DETAIL,
                                arguments = listOf(navArgument("playlistId") { type = NavType.LongType })
                            ) { backStack ->
                                val playlistId = backStack.arguments?.getLong("playlistId") ?: 0L
                                val summary = uiState.playlists.firstOrNull { it.id == playlistId }
                                val playlistSongs by viewModel.observeSongsInPlaylist(playlistId)
                                    .collectAsStateWithLifecycle(initialValue = emptyList())
                                CollectionSongsDetailScreen(
                                    title = summary?.name ?: "Playlist",
                                    songs = playlistSongs,
                                    playbackState = playbackState,
                                    bottomContentPadding = contentBottomPadding,
                                    onBack = { navController.popBackStack() },
                                    onPlayAll = viewModel::playAll,
                                    onShuffleAll = viewModel::shuffleAll,
                                    onSongClick = openSongWithMotion,
                                    onPlayNext = viewModel::playNext,
                                    onAddToQueue = viewModel::addToQueue,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onAddToPlaylist = { songToAddToPlaylist = it },
                                    onEditTrackInfo = { songToEditMetadata = it },
                                    canModifyPlaylist = true,
                                    onRenamePlaylist = { newName -> viewModel.renamePlaylist(playlistId, newName) },
                                    onDeletePlaylist = {
                                        viewModel.deletePlaylist(playlistId)
                                        navController.popBackStack()
                                    },
                                    onRemoveFromPlaylist = { song ->
                                        viewModel.removeSongFromPlaylist(playlistId, song.id)
                                    }
                                )
                            }
                        }
                        }

                        if (!useRail) {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .navigationBarsPadding(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AnimatedVisibility(
                                    visible = hasMiniPlayer && !nowPlayingExpanded,
                                    enter = fadeIn(ExpressiveMotion.snappyTween(220, reducedMotion = reducedMotion)),
                                    exit = fadeOut(ExpressiveMotion.snappyTween(160, reducedMotion = reducedMotion))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp)
                                            .padding(bottom = if (isBottomNavVisible) (if (uiState.miuixUiEnabled) 8.dp else 0.dp) else 10.dp)
                                    ) {
                                        if (uiState.miuixUiEnabled && uiState.miniPlayerStyle == MiniPlayerStyle.EXPRESSIVE) {
                                            MiuixMiniPlayerBar(
                                                playbackState = playbackState,
                                                onExpand = expandFromMiniPlayer,
                                                onTogglePlayPause = viewModel::togglePlayPause,
                                                onSkipNext = viewModel::skipNext,
                                                onSkipPrevious = viewModel::skipPrevious,
                                                sharedTransitionScope = if (expandFromSongOrigin) null else this@SharedTransitionLayout,
                                                animatedVisibilityScope = if (expandFromSongOrigin) null else this@AnimatedVisibility,
                                                hazeState = miuixHazeState
                                            )
                                        } else if (uiState.miniPlayerStyle == MiniPlayerStyle.EXTERA) {
                                            ExteraMiniPlayerBar(
                                                playbackState = playbackState,
                                                onExpand = expandFromMiniPlayer,
                                                onTogglePlayPause = viewModel::togglePlayPause,
                                                onSkipNext = viewModel::skipNext,
                                                onSkipPrevious = viewModel::skipPrevious,
                                                sharedTransitionScope = if (expandFromSongOrigin) null else this@SharedTransitionLayout,
                                                animatedVisibilityScope = if (expandFromSongOrigin) null else this@AnimatedVisibility
                                            )
                                        } else if (uiState.miniPlayerStyle == MiniPlayerStyle.SHIFT) {
                                            ShiftMiniPlayerBar(
                                                playbackState = playbackState,
                                                onExpand = expandFromMiniPlayer,
                                                onTogglePlayPause = viewModel::togglePlayPause,
                                                onSkipNext = viewModel::skipNext,
                                                onSkipPrevious = viewModel::skipPrevious,
                                                sharedTransitionScope = if (expandFromSongOrigin) null else this@SharedTransitionLayout,
                                                animatedVisibilityScope = if (expandFromSongOrigin) null else this@AnimatedVisibility
                                            )
                                        } else if (uiState.miniPlayerStyle == MiniPlayerStyle.SHIFT_XPRESSIVE) {
                                            val isMiniFav = playbackState.currentSong?.let { s ->
                                                uiState.favoriteSongs.any { it.id == s.id }
                                            } ?: false
                                            ShiftExpressiveMiniPlayerBar(
                                                playbackState = playbackState,
                                                isFavorite = isMiniFav,
                                                queueOpen = showMiniQueueSheet,
                                                onExpand = expandFromMiniPlayer,
                                                onTogglePlayPause = viewModel::togglePlayPause,
                                                onSkipNext = viewModel::skipNext,
                                                onSkipPrevious = viewModel::skipPrevious,
                                                onToggleFavorite = viewModel::toggleFavorite,
                                                onOpenQueue = { showMiniQueueSheet = true },
                                                sharedTransitionScope = if (expandFromSongOrigin) null else this@SharedTransitionLayout,
                                                animatedVisibilityScope = if (expandFromSongOrigin) null else this@AnimatedVisibility
                                            )
                                        } else {
                                            MiniPlayerBar(
                                                playbackState = playbackState,
                                                onExpand = expandFromMiniPlayer,
                                                onTogglePlayPause = viewModel::togglePlayPause,
                                                onSkipNext = viewModel::skipNext,
                                                onSkipPrevious = viewModel::skipPrevious,
                                                sharedTransitionScope = if (expandFromSongOrigin) null else this@SharedTransitionLayout,
                                                animatedVisibilityScope = if (expandFromSongOrigin) null else this@AnimatedVisibility
                                            )
                                        }
                                    }
                                }

                                SonoraBottomNavigationBar(
                                    currentRoute = currentRoute,
                                    onNavigate = navigateTopLevel,
                                    visible = isBottomNavVisible,
                                    applyNavigationBarsPadding = false,
                                    navigationStyle = uiState.navigationStyle,
                                    activeArtUri = playbackState.currentSong?.effectiveArtUri,
                                    hazeState = if (uiState.miuixUiEnabled) miuixHazeState else null
                                )
                            }
                        } else {
                            androidx.compose.animation.AnimatedVisibility(
                                visible = hasMiniPlayer && !nowPlayingExpanded,
                                enter = fadeIn(ExpressiveMotion.snappyTween(220, reducedMotion = reducedMotion)),
                                exit = fadeOut(ExpressiveMotion.snappyTween(160, reducedMotion = reducedMotion)),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(horizontal = 20.dp, vertical = 10.dp)
                                    .navigationBarsPadding()
                            ) {
                                if (uiState.miuixUiEnabled && uiState.miniPlayerStyle == MiniPlayerStyle.EXPRESSIVE) {
                                    MiuixMiniPlayerBar(
                                        playbackState = playbackState,
                                        onExpand = expandFromMiniPlayer,
                                        onTogglePlayPause = viewModel::togglePlayPause,
                                        onSkipNext = viewModel::skipNext,
                                        onSkipPrevious = viewModel::skipPrevious,
                                        sharedTransitionScope = if (expandFromSongOrigin) null else this@SharedTransitionLayout,
                                        animatedVisibilityScope = if (expandFromSongOrigin) null else this@AnimatedVisibility,
                                        hazeState = miuixHazeState
                                    )
                                } else if (uiState.miniPlayerStyle == MiniPlayerStyle.EXTERA) {
                                    ExteraMiniPlayerBar(
                                        playbackState = playbackState,
                                        onExpand = expandFromMiniPlayer,
                                        onTogglePlayPause = viewModel::togglePlayPause,
                                        onSkipNext = viewModel::skipNext,
                                        onSkipPrevious = viewModel::skipPrevious,
                                        sharedTransitionScope = if (expandFromSongOrigin) null else this@SharedTransitionLayout,
                                        animatedVisibilityScope = if (expandFromSongOrigin) null else this@AnimatedVisibility
                                    )
                                } else if (uiState.miniPlayerStyle == MiniPlayerStyle.SHIFT) {
                                    ShiftMiniPlayerBar(
                                        playbackState = playbackState,
                                        onExpand = expandFromMiniPlayer,
                                        onTogglePlayPause = viewModel::togglePlayPause,
                                        onSkipNext = viewModel::skipNext,
                                        onSkipPrevious = viewModel::skipPrevious,
                                        sharedTransitionScope = if (expandFromSongOrigin) null else this@SharedTransitionLayout,
                                        animatedVisibilityScope = if (expandFromSongOrigin) null else this@AnimatedVisibility
                                    )
                                } else if (uiState.miniPlayerStyle == MiniPlayerStyle.SHIFT_XPRESSIVE) {
                                    val isMiniFav = playbackState.currentSong?.let { s ->
                                        uiState.favoriteSongs.any { it.id == s.id }
                                    } ?: false
                                    ShiftExpressiveMiniPlayerBar(
                                        playbackState = playbackState,
                                        isFavorite = isMiniFav,
                                        queueOpen = showMiniQueueSheet,
                                        onExpand = expandFromMiniPlayer,
                                        onTogglePlayPause = viewModel::togglePlayPause,
                                        onSkipNext = viewModel::skipNext,
                                        onSkipPrevious = viewModel::skipPrevious,
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onOpenQueue = { showMiniQueueSheet = true },
                                        sharedTransitionScope = if (expandFromSongOrigin) null else this@SharedTransitionLayout,
                                        animatedVisibilityScope = if (expandFromSongOrigin) null else this@AnimatedVisibility
                                    )
                                } else {
                                    MiniPlayerBar(
                                        playbackState = playbackState,
                                        onExpand = expandFromMiniPlayer,
                                        onTogglePlayPause = viewModel::togglePlayPause,
                                        onSkipNext = viewModel::skipNext,
                                        onSkipPrevious = viewModel::skipPrevious,
                                        sharedTransitionScope = if (expandFromSongOrigin) null else this@SharedTransitionLayout,
                                        animatedVisibilityScope = if (expandFromSongOrigin) null else this@AnimatedVisibility
                                    )
                                }
                            }
                        }
                    }
                }
            }
            }

            // Smooth backdrop veil synchronized with the Now Playing container morph / sheet rise
            AnimatedVisibility(
                visible = nowPlayingExpanded && playbackState.currentSong != null,
                enter = fadeIn(ExpressiveMotion.snappyTween(240, reducedMotion = reducedMotion)),
                exit = fadeOut(ExpressiveMotion.sheetCloseTween(200, reducedMotion = reducedMotion))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(NowPlayingBerryDeep.copy(alpha = 0.80f))
                )
            }

            // Full-screen Now Playing overlay:
            // - Morphs via SharedTransitionLayout directly from Mini-Player pill
            // - Or rises smoothly full-width from below with touchdown cushion bounce from a song card/row
            AnimatedVisibility(
                visible = nowPlayingExpanded && playbackState.currentSong != null,
                enter = fadeIn(ExpressiveMotion.snappyTween(210, reducedMotion = reducedMotion)),
                exit = fadeOut(ExpressiveMotion.sheetCloseTween(210, reducedMotion = reducedMotion))
            ) {
                val activeSong = playbackState.currentSong
                val isFavorite = activeSong?.let { s ->
                    uiState.favoriteSongs.any { it.id == s.id }
                } ?: false

                val committedMiuixDraft = NowPlayingCustomizationDraft(
                    nowPlayingLook = uiState.nowPlayingLook,
                    albumArtScale = uiState.albumArtScale,
                    albumArtHorizontalAlign = uiState.albumArtHorizontalAlign,
                    albumArtVerticalAlign = uiState.albumArtVerticalAlign,
                    controlsPlacement = uiState.controlsPlacement,
                    controlsAlignment = uiState.controlsAlignment,
                    buttonOrder = uiState.buttonOrder,
                    controlsAlpha = uiState.controlsAlpha,
                    lyricsPlacement = uiState.lyricsPlacement,
                    lyricsAlignment = uiState.lyricsAlignment,
                    artCornerRadiusDp = uiState.artCornerRadiusDp,
                    showArtShadow = uiState.showArtShadow,
                    titleAlignment = uiState.titleAlignment,
                    showLyricsPreview = uiState.showLyricsPreview,
                    showBottomDock = uiState.showBottomDock,
                    showSeekTimes = uiState.showSeekTimes,
                    showAmbientGlow = uiState.showAmbientGlow,
                    seekBarStyle = uiState.seekBarStyle,
                    controlScale = uiState.controlScale,
                    cardCornerRadiusDp = uiState.cardCornerRadiusDp,
                    elementSpacingDp = uiState.elementSpacingDp,
                    titleScale = uiState.titleScale,
                    showAlbumName = uiState.showAlbumName,
                    showTrackBadge = uiState.showTrackBadge,
                    showHeaderThemeToggle = uiState.showHeaderThemeToggle,
                    nowPlayingAccentMode = uiState.nowPlayingAccentMode,
                    cardStyleFullWidthSeekBar = uiState.cardStyleFullWidthSeekBar,
                    showRemainingTime = uiState.showRemainingTime,
                    playButtonShape = uiState.playButtonShape,
                    backdropStyle = uiState.backdropStyle,
                    showArtistName = uiState.showArtistName,
                    showFavoriteButton = uiState.showFavoriteButton,
                    showSecondaryControls = uiState.showSecondaryControls,
                    showVolumeSlider = uiState.showVolumeSlider,
                    lyricsTextScale = uiState.lyricsTextScale,
                    playPauseArtZoom = uiState.playPauseArtZoom
                )
                val activeMiuixDraft = if (showMiuixCustomizeSheet) {
                    miuixCustomizeDraft ?: committedMiuixDraft
                } else {
                    committedMiuixDraft
                }
                val hasPendingMiuixChanges = showMiuixCustomizeSheet &&
                    miuixInitialSnapshot != null &&
                    activeMiuixDraft.hasChangesComparedTo(miuixInitialSnapshot!!)

                val openMiuixCustomizeEditor: () -> Unit = {
                    miuixInitialSnapshot = committedMiuixDraft
                    miuixCustomizeDraft = committedMiuixDraft
                    miuixPeekFullScreen = false
                    showMiuixCustomizeSheet = true
                }
                val cancelMiuixCustomizeEditor: () -> Unit = {
                    showMiuixCustomizeSheet = false
                    miuixCustomizeDraft = null
                    miuixInitialSnapshot = null
                    miuixPeekFullScreen = false
                }
                val applyMiuixCustomizeEditor: () -> Unit = {
                    val toCommit = miuixCustomizeDraft ?: committedMiuixDraft
                    viewModel.applyNowPlayingCustomization(toCommit)
                    showMiuixCustomizeSheet = false
                    miuixCustomizeDraft = null
                    miuixInitialSnapshot = null
                    miuixPeekFullScreen = false
                }

                LaunchedEffect(nowPlayingExpanded, uiState.miuixUiEnabled) {
                    if ((!nowPlayingExpanded || !uiState.miuixUiEnabled) && showMiuixCustomizeSheet) {
                        cancelMiuixCustomizeEditor()
                    }
                }

                SongOriginMorphContainer(
                    active = expandFromSongOrigin,
                    originRect = nowPlayingLaunchOrigin,
                    reducedMotion = reducedMotion
                ) {
                if (uiState.miuixUiEnabled && uiState.nowPlayingLook == NowPlayingLook.ACCORD) {
                    LiveEditPreviewStage(
                        isLiveEditing = showMiuixCustomizeSheet,
                        peekFullScreen = miuixPeekFullScreen,
                        hasPendingChanges = hasPendingMiuixChanges,
                        accentColor = MaterialTheme.colorScheme.primary,
                        onAccentColor = MaterialTheme.colorScheme.onPrimary,
                        onTogglePeek = { miuixPeekFullScreen = !miuixPeekFullScreen },
                        onApply = applyMiuixCustomizeEditor,
                        peekButtonTestTag = "miuix_customize_peek_button",
                        resumeButtonTestTag = "miuix_customize_resume_edit_button",
                        peekApplyButtonTestTag = "miuix_customize_peek_apply_button"
                    ) {
                        MiuixAccordNowPlayingOverlay(
                            isExpanded = nowPlayingExpanded,
                            sharedTransitionScope = if (expandFromSongOrigin) null else this@SharedTransitionLayout,
                            animatedVisibilityScope = if (expandFromSongOrigin) null else this@AnimatedVisibility,
                            playbackState = playbackState,
                            favoriteSong = isFavorite,
                            lyricsState = lyricsState,
                            onCollapse = collapseNowPlaying,
                            onPrepareLyrics = viewModel::ensureLyricsLoadedForCurrentSong,
                            onSelectLyricsSource = viewModel::setLyricsSource,
                            onFetchLyrics = viewModel::fetchLyrics,
                            onSaveCustomLyrics = viewModel::saveCustomLyrics,
                            onClearLyrics = viewModel::clearCachedLyrics,
                            onTogglePlayPause = viewModel::togglePlayPause,
                            onSkipNext = viewModel::skipNext,
                            onSkipPrevious = viewModel::skipPrevious,
                            onSeekTo = viewModel::seekTo,
                            onToggleShuffle = viewModel::toggleShuffle,
                            onCycleRepeat = viewModel::cycleRepeatMode,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onSpeedChange = viewModel::setPlaybackSpeed,
                            onPitchChange = viewModel::setPlaybackPitch,
                            onResetAudioParams = viewModel::resetAudioParameters,
                            onSelectQueueIndex = viewModel::skipToQueueIndex,
                            onEditTrackMetadata = viewModel::editTrackMetadata,
                            showPlayerLookSwitcher = true,
                            onNowPlayingLookChange = viewModel::setNowPlayingLook,
                            onOpenCustomize = openMiuixCustomizeEditor,
                            backdropStyle = activeMiuixDraft.backdropStyle,
                            showAmbientGlow = activeMiuixDraft.showAmbientGlow,
                            artCornerRadiusDp = activeMiuixDraft.artCornerRadiusDp,
                            albumArtScale = activeMiuixDraft.albumArtScale,
                            onAlbumArtScaleChange = { scale ->
                                if (showMiuixCustomizeSheet) {
                                    miuixCustomizeDraft = (miuixCustomizeDraft ?: committedMiuixDraft).copy(albumArtScale = scale)
                                } else {
                                    viewModel.setAlbumArtScale(scale)
                                }
                            },
                            albumArtHorizontalAlign = activeMiuixDraft.albumArtHorizontalAlign,
                            albumArtVerticalAlign = activeMiuixDraft.albumArtVerticalAlign,
                            showArtShadow = activeMiuixDraft.showArtShadow,
                            titleScale = activeMiuixDraft.titleScale,
                            showArtistName = activeMiuixDraft.showArtistName,
                            showAlbumName = activeMiuixDraft.showAlbumName,
                            showFavoriteButton = activeMiuixDraft.showFavoriteButton,
                            showSeekTimes = activeMiuixDraft.showSeekTimes,
                            showRemainingTime = activeMiuixDraft.showRemainingTime,
                            showVolumeSlider = activeMiuixDraft.showVolumeSlider,
                            showBottomDock = activeMiuixDraft.showBottomDock,
                            lyricsTextScale = activeMiuixDraft.lyricsTextScale,
                            playPauseArtZoom = activeMiuixDraft.playPauseArtZoom,
                            showLyricsPreview = activeMiuixDraft.showLyricsPreview,
                            lyricsAlignment = activeMiuixDraft.lyricsAlignment
                        )
                    }
                } else {
                    NowPlayingOverlay(
                        isExpanded = nowPlayingExpanded,
                        sharedTransitionScope = if (expandFromSongOrigin) null else this@SharedTransitionLayout,
                        animatedVisibilityScope = if (expandFromSongOrigin) null else this@AnimatedVisibility,
                        playbackState = playbackState,
                        favoriteSong = isFavorite,
                        lyricsState = lyricsState,
                        nowPlayingLook = uiState.nowPlayingLook,
                        onNowPlayingLookChange = viewModel::setNowPlayingLook,
                        albumArtScale = uiState.albumArtScale,
                        onAlbumArtScaleChange = viewModel::setAlbumArtScale,
                        albumArtHorizontalAlign = uiState.albumArtHorizontalAlign,
                        onAlbumArtHorizontalAlignChange = viewModel::setAlbumArtHorizontalAlign,
                        albumArtVerticalAlign = uiState.albumArtVerticalAlign,
                        onAlbumArtVerticalAlignChange = viewModel::setAlbumArtVerticalAlign,
                        controlsPlacement = uiState.controlsPlacement,
                        onControlsPlacementChange = viewModel::setControlsPlacement,
                        controlsAlignment = uiState.controlsAlignment,
                        onControlsAlignmentChange = viewModel::setControlsAlignment,
                        buttonOrder = uiState.buttonOrder,
                        onButtonOrderChange = viewModel::setButtonOrder,
                        controlsAlpha = uiState.controlsAlpha,
                        onControlsAlphaChange = viewModel::setControlsAlpha,
                        lyricsPlacement = uiState.lyricsPlacement,
                        onLyricsPlacementChange = viewModel::setLyricsPlacement,
                        lyricsAlignment = uiState.lyricsAlignment,
                        onLyricsAlignmentChange = viewModel::setLyricsAlignment,
                        artCornerRadiusDp = uiState.artCornerRadiusDp,
                        onArtCornerRadiusDpChange = viewModel::setArtCornerRadiusDp,
                        showArtShadow = uiState.showArtShadow,
                        onShowArtShadowChange = viewModel::setShowArtShadow,
                        titleAlignment = uiState.titleAlignment,
                        onTitleAlignmentChange = viewModel::setTitleAlignment,
                        showLyricsPreview = uiState.showLyricsPreview,
                        onShowLyricsPreviewChange = viewModel::setShowLyricsPreview,
                        showBottomDock = uiState.showBottomDock,
                        onShowBottomDockChange = viewModel::setShowBottomDock,
                        showSeekTimes = uiState.showSeekTimes,
                        onShowSeekTimesChange = viewModel::setShowSeekTimes,
                        showAmbientGlow = uiState.showAmbientGlow,
                        onShowAmbientGlowChange = viewModel::setShowAmbientGlow,
                        seekBarStyle = uiState.seekBarStyle,
                        onSeekBarStyleChange = viewModel::setSeekBarStyle,
                        controlScale = uiState.controlScale,
                        onControlScaleChange = viewModel::setControlScale,
                        cardCornerRadiusDp = uiState.cardCornerRadiusDp,
                        onCardCornerRadiusDpChange = viewModel::setCardCornerRadiusDp,
                        elementSpacingDp = uiState.elementSpacingDp,
                        onElementSpacingDpChange = viewModel::setElementSpacingDp,
                        titleScale = uiState.titleScale,
                        onTitleScaleChange = viewModel::setTitleScale,
                        showAlbumName = uiState.showAlbumName,
                        onShowAlbumNameChange = viewModel::setShowAlbumName,
                        showTrackBadge = uiState.showTrackBadge,
                        onShowTrackBadgeChange = viewModel::setShowTrackBadge,
                        showHeaderThemeToggle = uiState.showHeaderThemeToggle,
                        onShowHeaderThemeToggleChange = viewModel::setShowHeaderThemeToggle,
                        nowPlayingAccentMode = uiState.nowPlayingAccentMode,
                        onNowPlayingAccentModeChange = viewModel::setNowPlayingAccentMode,
                        cardStyleFullWidthSeekBar = uiState.cardStyleFullWidthSeekBar,
                        onCardStyleFullWidthSeekBarChange = viewModel::setCardStyleFullWidthSeekBar,
                        showRemainingTime = uiState.showRemainingTime,
                        onShowRemainingTimeChange = viewModel::setShowRemainingTime,
                        playButtonShape = uiState.playButtonShape,
                        onPlayButtonShapeChange = viewModel::setPlayButtonShape,
                        backdropStyle = uiState.backdropStyle,
                        onBackdropStyleChange = viewModel::setBackdropStyle,
                        showArtistName = uiState.showArtistName,
                        onShowArtistNameChange = viewModel::setShowArtistName,
                        showFavoriteButton = uiState.showFavoriteButton,
                        onShowFavoriteButtonChange = viewModel::setShowFavoriteButton,
                        showSecondaryControls = uiState.showSecondaryControls,
                        onShowSecondaryControlsChange = viewModel::setShowSecondaryControls,
                        showVolumeSlider = uiState.showVolumeSlider,
                        onShowVolumeSliderChange = viewModel::setShowVolumeSlider,
                        lyricsTextScale = uiState.lyricsTextScale,
                        onLyricsTextScaleChange = viewModel::setLyricsTextScale,
                        playPauseArtZoom = uiState.playPauseArtZoom,
                        onPlayPauseArtZoomChange = viewModel::setPlayPauseArtZoom,
                        isDarkTheme = isDarkTheme,
                        onToggleThemeMode = onToggleThemeMode,
                        onResetLayoutCustomization = viewModel::resetNowPlayingCustomization,
                        onApplyLayoutCustomization = viewModel::applyNowPlayingCustomization,
                        perPlayerSettings = uiState.perPlayerSettings,
                        onApplyAllPlayerCustomizations = viewModel::applyNowPlayingCustomizations,
                        onNotifyMessage = viewModel::emitUiMessage,
                        onCollapse = collapseNowPlaying,
                        onPrepareLyrics = viewModel::ensureLyricsLoadedForCurrentSong,
                        onLyricsQueryTitleChange = viewModel::setLyricsQueryTitle,
                        onLyricsQueryArtistChange = viewModel::setLyricsQueryArtist,
                        onSelectLyricsSource = viewModel::setLyricsSource,
                        onFetchLyrics = viewModel::fetchLyrics,
                        onUseCurrentTrackForLyrics = viewModel::useCurrentTrackForLyrics,
                        onSaveCustomLyrics = viewModel::saveCustomLyrics,
                        onClearLyrics = viewModel::clearCachedLyrics,
                        onTogglePlayPause = viewModel::togglePlayPause,
                        onSkipNext = viewModel::skipNext,
                        onSkipPrevious = viewModel::skipPrevious,
                        onSeekTo = viewModel::seekTo,
                        onToggleShuffle = viewModel::toggleShuffle,
                        onCycleRepeat = viewModel::cycleRepeatMode,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onSpeedChange = viewModel::setPlaybackSpeed,
                        onPitchChange = viewModel::setPlaybackPitch,
                        onResetAudioParams = viewModel::resetAudioParameters,
                        onSelectQueueIndex = viewModel::skipToQueueIndex,
                        onEditTrackMetadata = viewModel::editTrackMetadata,
                        lyricsOffsetMs = playbackState.currentSong?.id?.let { uiState.lyricsOffsetsMs[it] } ?: 0L,
                        onAdjustLyricsOffset = { delta ->
                            playbackState.currentSong?.id?.let { id ->
                                viewModel.adjustLyricsOffset(id, delta)
                            }
                        },
                        onResetLyricsOffset = {
                            playbackState.currentSong?.id?.let { id ->
                                viewModel.resetLyricsOffset(id)
                            }
                        },
                        lyricsRomanizationEnabled = uiState.lyricsRomanizationEnabled,
                        onToggleLyricsRomanization = viewModel::setLyricsRomanizationEnabled,
                        onOpenEqualizer = { showEqualizerSheet = true }
                    )
                }
                }
            }

            if (showMiuixCustomizeSheet && uiState.miuixUiEnabled && uiState.nowPlayingLook == NowPlayingLook.ACCORD && !miuixPeekFullScreen) {
                val draftMiuix = miuixCustomizeDraft ?: NowPlayingCustomizationDraft(
                    nowPlayingLook = uiState.nowPlayingLook,
                    albumArtScale = uiState.albumArtScale,
                    albumArtHorizontalAlign = uiState.albumArtHorizontalAlign,
                    albumArtVerticalAlign = uiState.albumArtVerticalAlign,
                    controlsPlacement = uiState.controlsPlacement,
                    controlsAlignment = uiState.controlsAlignment,
                    buttonOrder = uiState.buttonOrder,
                    controlsAlpha = uiState.controlsAlpha,
                    lyricsPlacement = uiState.lyricsPlacement,
                    lyricsAlignment = uiState.lyricsAlignment,
                    artCornerRadiusDp = uiState.artCornerRadiusDp,
                    showArtShadow = uiState.showArtShadow,
                    titleAlignment = uiState.titleAlignment,
                    showLyricsPreview = uiState.showLyricsPreview,
                    showBottomDock = uiState.showBottomDock,
                    showSeekTimes = uiState.showSeekTimes,
                    showAmbientGlow = uiState.showAmbientGlow,
                    seekBarStyle = uiState.seekBarStyle,
                    controlScale = uiState.controlScale,
                    cardCornerRadiusDp = uiState.cardCornerRadiusDp,
                    elementSpacingDp = uiState.elementSpacingDp,
                    titleScale = uiState.titleScale,
                    showAlbumName = uiState.showAlbumName,
                    showTrackBadge = uiState.showTrackBadge,
                    showHeaderThemeToggle = uiState.showHeaderThemeToggle,
                    nowPlayingAccentMode = uiState.nowPlayingAccentMode,
                    cardStyleFullWidthSeekBar = uiState.cardStyleFullWidthSeekBar,
                    showRemainingTime = uiState.showRemainingTime,
                    playButtonShape = uiState.playButtonShape,
                    backdropStyle = uiState.backdropStyle,
                    showArtistName = uiState.showArtistName,
                    showFavoriteButton = uiState.showFavoriteButton,
                    showSecondaryControls = uiState.showSecondaryControls,
                    showVolumeSlider = uiState.showVolumeSlider,
                    lyricsTextScale = uiState.lyricsTextScale,
                    playPauseArtZoom = uiState.playPauseArtZoom
                )
                val updateMiuixDraft: ((NowPlayingCustomizationDraft) -> NowPlayingCustomizationDraft) -> Unit = { transform ->
                    miuixCustomizeDraft = transform(draftMiuix)
                }
                val miuixHasPending = miuixInitialSnapshot != null &&
                    draftMiuix.hasChangesComparedTo(miuixInitialSnapshot!!)
                MiuixPlayerCustomizeSheet(
                    backdropStyle = draftMiuix.backdropStyle,
                    onBackdropStyleChange = { bs -> updateMiuixDraft { it.copy(backdropStyle = bs) } },
                    albumArtScale = draftMiuix.albumArtScale,
                    onAlbumArtScaleChange = { s -> updateMiuixDraft { it.copy(albumArtScale = s) } },
                    albumArtHorizontalAlign = draftMiuix.albumArtHorizontalAlign,
                    onAlbumArtHorizontalAlignChange = { a -> updateMiuixDraft { it.copy(albumArtHorizontalAlign = a) } },
                    albumArtVerticalAlign = draftMiuix.albumArtVerticalAlign,
                    onAlbumArtVerticalAlignChange = { a -> updateMiuixDraft { it.copy(albumArtVerticalAlign = a) } },
                    artCornerRadiusDp = draftMiuix.artCornerRadiusDp,
                    onArtCornerRadiusDpChange = { r -> updateMiuixDraft { it.copy(artCornerRadiusDp = r) } },
                    titleScale = draftMiuix.titleScale,
                    onTitleScaleChange = { s -> updateMiuixDraft { it.copy(titleScale = s) } },
                    lyricsTextScale = draftMiuix.lyricsTextScale,
                    onLyricsTextScaleChange = { s -> updateMiuixDraft { it.copy(lyricsTextScale = s) } },
                    showAmbientGlow = draftMiuix.showAmbientGlow,
                    onShowAmbientGlowChange = { v -> updateMiuixDraft { it.copy(showAmbientGlow = v) } },
                    showArtShadow = draftMiuix.showArtShadow,
                    onShowArtShadowChange = { v -> updateMiuixDraft { it.copy(showArtShadow = v) } },
                    playPauseArtZoom = draftMiuix.playPauseArtZoom,
                    onPlayPauseArtZoomChange = { v -> updateMiuixDraft { it.copy(playPauseArtZoom = v) } },
                    showArtistName = draftMiuix.showArtistName,
                    onShowArtistNameChange = { v -> updateMiuixDraft { it.copy(showArtistName = v) } },
                    showAlbumName = draftMiuix.showAlbumName,
                    onShowAlbumNameChange = { v -> updateMiuixDraft { it.copy(showAlbumName = v) } },
                    showFavoriteButton = draftMiuix.showFavoriteButton,
                    onShowFavoriteButtonChange = { v -> updateMiuixDraft { it.copy(showFavoriteButton = v) } },
                    showSeekTimes = draftMiuix.showSeekTimes,
                    onShowSeekTimesChange = { v -> updateMiuixDraft { it.copy(showSeekTimes = v) } },
                    showRemainingTime = draftMiuix.showRemainingTime,
                    onShowRemainingTimeChange = { v -> updateMiuixDraft { it.copy(showRemainingTime = v) } },
                    showVolumeSlider = draftMiuix.showVolumeSlider,
                    onShowVolumeSliderChange = { v -> updateMiuixDraft { it.copy(showVolumeSlider = v) } },
                    showBottomDock = draftMiuix.showBottomDock,
                    onShowBottomDockChange = { v -> updateMiuixDraft { it.copy(showBottomDock = v) } },
                    showLyricsPreview = draftMiuix.showLyricsPreview,
                    onShowLyricsPreviewChange = { v -> updateMiuixDraft { it.copy(showLyricsPreview = v) } },
                    hasPendingChanges = miuixHasPending,
                    editingLook = draftMiuix.nowPlayingLook,
                    activeLook = uiState.nowPlayingLook,
                    onSelectEditingLook = { look ->
                        val saved = uiState.settingsFor(look)
                        val updated = saved.toDraft(look)
                        miuixCustomizeDraft = updated
                        miuixInitialSnapshot = updated
                    },
                    onCopyToClick = { showMiuixCopyPlayerDialog = true },
                    onApply = {
                        viewModel.applyNowPlayingCustomizations(
                            mapOf(draftMiuix.nowPlayingLook to com.example.data.preferences.NowPlayingLookSettings.fromDraft(draftMiuix))
                        )
                        viewModel.emitUiMessage("Saved ${draftMiuix.nowPlayingLook.label} settings")
                        showMiuixCustomizeSheet = false
                        miuixCustomizeDraft = null
                        miuixInitialSnapshot = null
                        miuixPeekFullScreen = false
                    },
                    onReset = {
                        updateMiuixDraft { NowPlayingCustomizationDraft.resetKeepingLook(it.nowPlayingLook) }
                    },
                    onDismiss = {
                        showMiuixCustomizeSheet = false
                        miuixCustomizeDraft = null
                        miuixInitialSnapshot = null
                        miuixPeekFullScreen = false
                    }
                )
                if (showMiuixCopyPlayerDialog) {
                    com.example.ui.components.CopyPlayerSettingsDialog(
                        sourceLook = draftMiuix.nowPlayingLook,
                        activeLook = uiState.nowPlayingLook,
                        onSelectTarget = { targetLook ->
                            viewModel.copyPlayerSettings(
                                fromLook = draftMiuix.nowPlayingLook,
                                toLook = targetLook,
                                overrideSource = com.example.data.preferences.NowPlayingLookSettings.fromDraft(draftMiuix)
                            )
                            showMiuixCopyPlayerDialog = false
                        },
                        onDismiss = { showMiuixCopyPlayerDialog = false }
                    )
                }
            }
            if (showMiuixCustomizeSheet && uiState.miuixUiEnabled && miuixPeekFullScreen) {
                BackHandler {
                    miuixPeekFullScreen = false
                }
            }

            if (showEqualizerSheet) {
                com.example.ui.screens.EqualizerSheet(
                    eqEnabled = uiState.eqEnabled,
                    eqBandsDb = uiState.eqBandsDb,
                    eqPreset = uiState.eqPreset,
                    eqPreampDb = uiState.eqPreampDb,
                    onToggleEnabled = viewModel::setEqEnabled,
                    onSelectPreset = viewModel::selectEqPreset,
                    onBandChange = viewModel::setEqBandDb,
                    onPreampChange = viewModel::setEqPreampDb,
                    onReset = viewModel::resetEqualizer,
                    onDismiss = { showEqualizerSheet = false }
                )
            }

            if (showMiniQueueSheet && playbackState.currentSong != null && !nowPlayingExpanded) {
                ShiftExpressiveQueueSheet(
                    playbackState = playbackState,
                    onSelectQueueIndex = viewModel::skipToQueueIndex,
                    onDismiss = { showMiniQueueSheet = false }
                )
            }

            if (showSettingsSheet) {
                EchoXSettingsSheet(
                    uiState = uiState,
                    cachedLyricsCount = cachedLyricsCount,
                    onDismiss = { showSettingsSheet = false },
                    onSyncMusic = { viewModel.syncDeviceMusic() },
                    onRequestPermission = requestAudioPermission,
                    onImportFiles = launchFilesPicker,
                    onImportFolder = launchFolderPicker,
                    onThemeModeChange = viewModel::setThemeMode,
                    onDynamicColorChange = viewModel::setDynamicColor,
                    onAlbumArtThemeChange = viewModel::setAlbumArtTheme,
                    onNowPlayingLookChange = viewModel::setNowPlayingLook,
                    onMiniPlayerStyleChange = viewModel::setMiniPlayerStyle,
                    onNavigationStyleChange = viewModel::setNavigationStyle,
                    onHomeStyleChange = viewModel::setHomeStyle,
                    onSaveHomeUserName = viewModel::setHomeUserName,
                    onPickHomeAvatar = launchHomeAvatarPicker,
                    onClearHomeAvatar = viewModel::clearHomeUserAvatar,
                    onPickHomeBanner = launchHomeBannerPicker,
                    onClearHomeBanner = viewModel::clearHomeCustomBanner,
                    onHomeBannerBlurChange = viewModel::setHomeBannerBlur,
                    onHomeBannerBlurRadiusChange = viewModel::setHomeBannerBlurRadius,
                    onHomeBannerDimChange = viewModel::setHomeBannerDim,
                    onAlbumArtScaleChange = viewModel::setAlbumArtScale,
                    onControlsPlacementChange = viewModel::setControlsPlacement,
                    onControlsAlignmentChange = viewModel::setControlsAlignment,
                    onButtonOrderChange = viewModel::setButtonOrder,
                    onControlsAlphaChange = viewModel::setControlsAlpha,
                    onLyricsPlacementChange = viewModel::setLyricsPlacement,
                    onLyricsAlignmentChange = viewModel::setLyricsAlignment,
                    onArtCornerRadiusDpChange = viewModel::setArtCornerRadiusDp,
                    onShowArtShadowChange = viewModel::setShowArtShadow,
                    onTitleAlignmentChange = viewModel::setTitleAlignment,
                    onShowLyricsPreviewChange = viewModel::setShowLyricsPreview,
                    onShowBottomDockChange = viewModel::setShowBottomDock,
                    onShowSeekTimesChange = viewModel::setShowSeekTimes,
                    onShowAmbientGlowChange = viewModel::setShowAmbientGlow,
                    onAnimationIntensityChange = viewModel::setAnimationIntensity,
                    onHapticsEnabledChange = viewModel::setHapticsEnabled,
                    onHapticStrengthChange = viewModel::setHapticStrength,
                    onSeekBarStyleChange = viewModel::setSeekBarStyle,
                    onControlScaleChange = viewModel::setControlScale,
                    onCardCornerRadiusDpChange = viewModel::setCardCornerRadiusDp,
                    onElementSpacingDpChange = viewModel::setElementSpacingDp,
                    onTitleScaleChange = viewModel::setTitleScale,
                    onShowAlbumNameChange = viewModel::setShowAlbumName,
                    onShowTrackBadgeChange = viewModel::setShowTrackBadge,
                    onShowHeaderThemeToggleChange = viewModel::setShowHeaderThemeToggle,
                    onNowPlayingAccentModeChange = viewModel::setNowPlayingAccentMode,
                    onCardStyleFullWidthSeekBarChange = viewModel::setCardStyleFullWidthSeekBar,
                    onShowRemainingTimeChange = viewModel::setShowRemainingTime,
                    onPlayButtonShapeChange = viewModel::setPlayButtonShape,
                    onBackdropStyleChange = viewModel::setBackdropStyle,
                    onShowArtistNameChange = viewModel::setShowArtistName,
                    onShowFavoriteButtonChange = viewModel::setShowFavoriteButton,
                    onShowSecondaryControlsChange = viewModel::setShowSecondaryControls,
                    onShowVolumeSliderChange = viewModel::setShowVolumeSlider,
                    onLyricsTextScaleChange = viewModel::setLyricsTextScale,
                    onPlayPauseArtZoomChange = viewModel::setPlayPauseArtZoom,
                    onPickCustomBackground = launchBackgroundPicker,
                    onClearCustomBackground = viewModel::clearCustomBackground,
                    onPickCustomHeaderGif = launchHeaderGifPicker,
                    onClearCustomHeaderGif = viewModel::clearCustomHeaderGif,
                    onAlbumArtHorizontalAlignChange = viewModel::setAlbumArtHorizontalAlign,
                    onAlbumArtVerticalAlignChange = viewModel::setAlbumArtVerticalAlign,
                    onCustomBackgroundBlurChange = viewModel::setCustomBackgroundBlur,
                    onCustomBackgroundBlurRadiusChange = viewModel::setCustomBackgroundBlurRadius,
                    onCustomBackgroundDimChange = viewModel::setCustomBackgroundDim,
                    onCustomBackgroundCardOpacityChange = viewModel::setCustomBackgroundCardOpacity,
                    onCustomBackgroundApplyToNowPlayingChange = viewModel::setCustomBackgroundApplyToNowPlaying,
                    onResetPlayerLayout = viewModel::resetNowPlayingCustomization,
                    onRequestBackgroundUsage = requestBackgroundUsage,
                    onOpenBatterySettings = { BackgroundPlaybackHelper.openBatterySettings(context) },
                    onSelectPreferredLyricsSource = viewModel::setPreferredLyricsSource,
                    onToggleAutoFetchLyrics = viewModel::setAutoFetchLyrics,
                    onClearLyricsCache = viewModel::clearAllCachedLyrics,
                    onBackupSettings = { backupSettingsLauncher.launch("bitflow_settings_backup.json") },
                    onRestoreSettings = { restoreSettingsLauncher.launch(arrayOf("application/json", "*/*")) },
                    onOpenEqualizer = { showEqualizerSheet = true },
                    onOpenHomeLayout = {
                        showSettingsSheet = false
                        showHomeLayoutSheet = true
                    },
                    onShakeToShuffleEnabledChange = viewModel::setShakeToShuffleEnabled,
                    onShakeToShuffleSensitivityChange = viewModel::setShakeToShuffleSensitivity,
                    onUpdatePlayerSettings = viewModel::updatePlayerSettings,
                    onResetPlayerSettings = viewModel::resetPlayerSettings,
                    onCopyPlayerSettings = { fromLook, toLook ->
                        viewModel.copyPlayerSettings(fromLook, toLook)
                    },
                    onOpenHiddenFolders = {
                        showHiddenFoldersSheet = true
                    },
                    onOpenLyricsManager = {
                        showLyricsManagerSheet = true
                    },
                    onTogglePreferLocalLyrics = viewModel::setPreferLocalLyrics,
                    onImportM3uPlaylist = {
                        importM3uLauncher.launch(
                            arrayOf(
                                "audio/x-mpegurl",
                                "application/vnd.apple.mpegurl",
                                "text/plain",
                                "*/*"
                            )
                        )
                    },
                    onReplayFirstTimeSetup = {
                        showSettingsSheet = false
                        isSetupReplayMode = true
                        setupBackupRestored = false
                        showFirstTimeSetupSession = true
                    },
                    onPinHomeWidget = {
                        val launched = EchoXWidgetProvider.requestPinWidget(context)
                        EchoXWidgetProvider.updateAllWidgets(
                            context = context,
                            song = playbackState.currentSong,
                            isPlaying = playbackState.isPlaying
                        )
                        if (!launched) {
                            showSettingsSheet = false
                            uiScope.launch {
                                snackbarHostState.showSnackbar(
                                    "Long-press your home screen and choose Widgets -> BitFlow"
                                )
                            }
                        }
                    },
                    onPinControlsWidget = {
                        val launched = EchoXControlsWidgetProvider.requestPinWidget(context)
                        EchoXControlsWidgetProvider.updateAllWidgets(
                            context = context,
                            song = playbackState.currentSong,
                            isPlaying = playbackState.isPlaying
                        )
                        if (!launched) {
                            showSettingsSheet = false
                            uiScope.launch {
                                snackbarHostState.showSnackbar(
                                    "Long-press your home screen and choose Widgets -> BitFlow Controls"
                                )
                            }
                        }
                    },
                    onPinLyricsWidget = {
                        val launched = EchoXLyricsWidgetProvider.requestPinWidget(context)
                        EchoXLyricsWidgetProvider.updateAllWidgets(
                            context = context,
                            song = playbackState.currentSong,
                            isPlaying = playbackState.isPlaying,
                            positionMs = viewModel.playbackProgress.value.positionMs
                        )
                        if (!launched) {
                            showSettingsSheet = false
                            uiScope.launch {
                                snackbarHostState.showSnackbar(
                                    "Long-press your home screen and choose Widgets -> BitFlow Lyrics"
                                )
                            }
                        }
                    },
                    onMiuixUiEnabledChange = viewModel::setMiuixUiEnabled,
                    onOpenMiuixThemeSettings = {
                        showSettingsSheet = false
                        showMiuixThemeSettings = true
                    }
                )
            }

            if (showMiuixThemeSettings && uiState.miuixUiEnabled) {
                MiuixThemeSettingsPage(
                    uiState = uiState,
                    onBack = {
                        showMiuixThemeSettings = false
                        showSettingsSheet = true
                    },
                    onThemeModeChange = viewModel::setThemeMode,
                    onDynamicColorChange = viewModel::setDynamicColor,
                    onKeyColorIndexChange = viewModel::setMiuixKeyColorIndex,
                    onPaletteStyleChange = viewModel::setMiuixPaletteStyle,
                    onColorSpecChange = viewModel::setMiuixColorSpec,
                    onTopBarStyleChange = viewModel::setMiuixTopBarStyle,
                    onNavBarStyleChange = viewModel::setMiuixNavBarStyle,
                    onEnableSquircleChange = viewModel::setMiuixEnableSquircle,
                    onEnableBlurChange = viewModel::setMiuixEnableBlur,
                    onScrollEndHapticChange = viewModel::setMiuixScrollEndHapticEnabled,
                    onAnimationIntensityChange = viewModel::setAnimationIntensity
                )
            }

            if (!showFirstTimeSetupSession &&
                startupUiSettled &&
                uiState.preferencesLoaded &&
                uiState.backgroundStatusLoaded &&
                !uiState.backgroundUsagePromptDismissed &&
                (!uiState.isIgnoringBatteryOptimizations || !uiState.hasNotificationPermission)
            ) {
                BackgroundUsagePromptDialog(
                    isIgnoringBatteryOptimizations = uiState.isIgnoringBatteryOptimizations,
                    hasNotificationPermission = uiState.hasNotificationPermission,
                    onAllow = {
                        viewModel.setBackgroundUsagePromptDismissed(true)
                        requestBackgroundUsage()
                    },
                    onDismiss = {
                        viewModel.setBackgroundUsagePromptDismissed(true)
                    }
                )
            }

            songToAddToPlaylist?.let { targetSong ->
                AddToPlaylistDialog(
                    song = targetSong,
                    playlists = uiState.playlists,
                    onSelectPlaylist = { playlist ->
                        viewModel.addSongToPlaylist(playlist.id, playlist.name, targetSong)
                    },
                    onCreateNewPlaylist = { name ->
                        viewModel.createPlaylist(name, initialSongId = targetSong.id)
                    },
                    onDismiss = { songToAddToPlaylist = null }
                )
            }

            if (songsToAddToPlaylist.isNotEmpty()) {
                val batch = songsToAddToPlaylist
                AddToPlaylistDialog(
                    songs = batch,
                    playlists = uiState.playlists,
                    onSelectPlaylist = { playlist ->
                        viewModel.addSongsToPlaylist(playlist.id, playlist.name, batch.map { it.id })
                        songSelectionState.clear()
                    },
                    onCreateNewPlaylist = { name ->
                        viewModel.createPlaylistAndAddSongs(name, batch.map { it.id })
                        songSelectionState.clear()
                    },
                    onDismiss = { songsToAddToPlaylist = emptyList() }
                )
            }

            if (songsPendingDelete.isNotEmpty()) {
                val toDelete = songsPendingDelete
                AlertDialog(
                    onDismissRequest = { songsPendingDelete = emptyList() },
                    title = { Text("Delete from device?") },
                    text = {
                        Text(
                            if (toDelete.size == 1) {
                                "Delete \"${toDelete.first().title}\" from your device? This action cannot be undone."
                            } else {
                                "Delete ${toDelete.size} selected songs from your device? This action cannot be undone."
                            }
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                songsPendingDelete = emptyList()
                                executeDeleteSongs(toDelete)
                            },
                            modifier = Modifier.testTag("confirm_delete_songs_button")
                        ) {
                            Text("Delete")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { songsPendingDelete = emptyList() }) {
                            Text("Cancel")
                        }
                    }
                )
            }

            if (showHomeLayoutSheet) {
                HomeLayoutCustomizeSheet(
                    sectionOrder = uiState.homeSectionOrder,
                    hiddenSections = uiState.hiddenHomeSections,
                    onMoveSection = viewModel::moveHomeSection,
                    onToggleSection = viewModel::setHomeSectionVisible,
                    onResetLayout = viewModel::resetHomeLayout,
                    onDismiss = { showHomeLayoutSheet = false }
                )
            }

            songToEditMetadata?.let { targetSong ->
                EditTrackMetadataDialog(
                    song = targetSong,
                    onSave = { title, artist, album, albumArtist, genre, newCoverUri, resetCustomCover, refetchLyrics ->
                        viewModel.editTrackMetadata(
                            songId = targetSong.id,
                            title = title,
                            artist = artist,
                            album = album,
                            albumArtist = albumArtist,
                            genre = genre,
                            newCoverUri = newCoverUri,
                            resetCustomCover = resetCustomCover,
                            refetchLyrics = refetchLyrics
                        )
                    },
                    onDismiss = { songToEditMetadata = null }
                )
            }

            if (showFolderBrowserSheet) {
                com.example.ui.screens.FolderBrowserSheet(
                    songs = uiState.allSongs,
                    onDismiss = { showFolderBrowserSheet = false },
                    onSongClick = { song, queue ->
                        showFolderBrowserSheet = false
                        openSongWithMotion(song, queue)
                    },
                    onPlayAll = { tracks ->
                        showFolderBrowserSheet = false
                        viewModel.playAll(tracks)
                    },
                    onShuffleAll = { tracks ->
                        showFolderBrowserSheet = false
                        viewModel.shuffleAll(tracks)
                    },
                    onHideFolder = { folder ->
                        viewModel.setFolderBlacklisted(folder, true)
                    },
                    onBatchFetchLyrics = { tracks ->
                        showFolderBrowserSheet = false
                        showLyricsManagerSheet = true
                        viewModel.startBatchFetchLyrics(tracks, upgradePlainToSynced = false)
                    },
                    onOpenBlacklistSettings = {
                        showFolderBrowserSheet = false
                        showHiddenFoldersSheet = true
                    }
                )
            }

            if (showHiddenFoldersSheet) {
                com.example.ui.screens.HiddenFoldersSheet(
                    allSongsUnfiltered = uiState.allSongsUnfiltered,
                    blacklistedFolders = uiState.blacklistedFolders,
                    onDismiss = { showHiddenFoldersSheet = false },
                    onToggleFolderBlacklisted = { folder, blacklisted ->
                        viewModel.setFolderBlacklisted(folder, blacklisted)
                    }
                )
            }

            if (showLyricsManagerSheet) {
                com.example.ui.screens.LyricsCacheManagerSheet(
                    cachedLyrics = cachedLyricsList,
                    lrcFolderUri = uiState.lrcFolderUri,
                    preferLocalLyrics = uiState.preferLocalLyrics,
                    batchProgress = lyricsBatchProgress,
                    onDismiss = { showLyricsManagerSheet = false },
                    onTogglePreferLocalLyrics = viewModel::setPreferLocalLyrics,
                    onPickLrcFolder = { pickLrcFolderLauncher.launch(null) },
                    onClearLrcFolder = { viewModel.setLrcFolderUri(null) },
                    onStartBatchFetchAll = { upgradePlain ->
                        viewModel.startBatchFetchLyrics(
                            songs = uiState.allSongs,
                            upgradePlainToSynced = upgradePlain
                        )
                    },
                    onCancelBatchFetch = viewModel::cancelBatchFetchLyrics,
                    onExportAllSyncedLrc = viewModel::exportAllSyncedLrcToFolder,
                    onDeleteCachedEntry = viewModel::deleteCachedLyricsEntry,
                    onClearAllCachedLyrics = viewModel::clearAllCachedLyrics
                )
            }

            if (showSmartBuilderSheet) {
                com.example.ui.screens.SmartPlaylistRuleBuilderSheet(
                    allSongs = uiState.allSongs,
                    initial = editingSmartPlaylist,
                    onDismiss = {
                        showSmartBuilderSheet = false
                        editingSmartPlaylist = null
                    },
                    onSave = { saved ->
                        viewModel.saveSmartPlaylist(saved)
                        showSmartBuilderSheet = false
                        editingSmartPlaylist = null
                    }
                )
            }

            activeSmartPlaylistDetail?.let { def ->
                val resolvedDef = customSmartPlaylists.firstOrNull { it.id == def.id } ?: def
                val evaluatedSongs = remember(uiState.allSongs, resolvedDef) {
                    com.example.data.smart.SmartPlaylistEvaluator.evaluate(resolvedDef, uiState.allSongs)
                }
                com.example.ui.screens.SmartPlaylistDetailSheet(
                    definition = resolvedDef,
                    songs = evaluatedSongs,
                    onDismiss = { activeSmartPlaylistDetail = null },
                    onPlayAll = { tracks ->
                        activeSmartPlaylistDetail = null
                        viewModel.playAll(tracks)
                    },
                    onShuffleAll = { tracks ->
                        activeSmartPlaylistDetail = null
                        viewModel.shuffleAll(tracks)
                    },
                    onSongClick = { song, queue ->
                        activeSmartPlaylistDetail = null
                        openSongWithMotion(song, queue)
                    },
                    onBatchFetchLyrics = { tracks ->
                        activeSmartPlaylistDetail = null
                        showLyricsManagerSheet = true
                        viewModel.startBatchFetchLyrics(tracks, upgradePlainToSynced = false)
                    },
                    onEdit = if (!resolvedDef.isBuiltIn) {
                        {
                            editingSmartPlaylist = resolvedDef
                            activeSmartPlaylistDetail = null
                            showSmartBuilderSheet = true
                        }
                    } else null,
                    onDelete = if (!resolvedDef.isBuiltIn) {
                        {
                            viewModel.deleteSmartPlaylist(resolvedDef)
                            activeSmartPlaylistDetail = null
                        }
                    } else null
                )
            }

            if (showFirstTimeSetupSession) {
                Box(modifier = Modifier.fillMaxSize()) {
                    FirstTimeSetupScreen(
                        uiState = uiState,
                        backupRestoredInSetup = setupBackupRestored,
                        isReplayMode = isSetupReplayMode,
                        onRestoreBackup = {
                            restoreSettingsLauncher.launch(arrayOf("application/json", "*/*"))
                        },
                        onRequestAudioPermission = requestAudioPermission,
                        onRescanMusic = { viewModel.syncDeviceMusic() },
                        onImportFolder = launchFolderPicker,
                        onImportFiles = launchFilesPicker,
                        onImportM3u = {
                            importM3uLauncher.launch(
                                arrayOf(
                                    "audio/x-mpegurl",
                                    "application/vnd.apple.mpegurl",
                                    "text/plain",
                                    "*/*"
                                )
                            )
                        },
                        onToggleFolderBlacklist = viewModel::setFolderBlacklisted,
                        onThemeModeChange = viewModel::setThemeMode,
                        onDynamicColorChange = viewModel::setDynamicColor,
                        onAlbumArtThemeChange = viewModel::setAlbumArtTheme,
                        onMiuixUiEnabledChange = viewModel::setMiuixUiEnabled,
                        onSeekBarStyleChange = viewModel::setSeekBarStyle,
                        onMiniPlayerStyleChange = viewModel::setMiniPlayerStyle,
                        onHomeUserNameChange = viewModel::setHomeUserName,
                        onPickAvatar = launchHomeAvatarPicker,
                        onClearAvatar = viewModel::clearHomeUserAvatar,
                        onHomeStyleChange = viewModel::setHomeStyle,
                        onAutoFetchLyricsChange = viewModel::setAutoFetchLyrics,
                        onSelectLyricsSource = viewModel::setPreferredLyricsSource,
                        onPreferLocalLyricsChange = viewModel::setPreferLocalLyrics,
                        onPickLrcFolder = { pickLrcFolderLauncher.launch(null) },
                        onClearLrcFolder = { viewModel.setLrcFolderUri(null) },
                        onLyricsRomanizationChange = viewModel::setLyricsRomanizationEnabled,
                        onApplyEqPreset = viewModel::applySetupEqPreset,
                        onShakeToShuffleChange = viewModel::setShakeToShuffleEnabled,
                        onHapticsEnabledChange = viewModel::setHapticsEnabled,
                        onRequestBackgroundReadiness = requestBackgroundUsage,
                        onOpenBatterySettings = { BackgroundPlaybackHelper.openBatterySettings(context) },
                        onFinish = {
                            viewModel.completeFirstTimeSetup()
                            showFirstTimeSetupSession = false
                            setupBackupRestored = false
                        },
                        onSkip = {
                            viewModel.completeFirstTimeSetup()
                            showFirstTimeSetupSession = false
                            setupBackupRestored = false
                        }
                    )
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 84.dp)
                    )
                }
            }
            }
        }
        }
        }
        }
    }

    if (uiState.miuixUiEnabled) {
        EchoXMiuixTheme(
            themeMode = uiState.themeMode,
            dynamicColor = uiState.dynamicColor,
            miuixKeyColorIndex = uiState.miuixKeyColorIndex,
            miuixPaletteStyle = uiState.miuixPaletteStyle,
            miuixColorSpec = uiState.miuixColorSpec,
            miuixEnableSquircle = uiState.miuixEnableSquircle,
            miuixEnableBlur = uiState.miuixEnableBlur,
            miuixScrollEndHapticEnabled = uiState.miuixScrollEndHapticEnabled,
            miuixTopBarStyle = uiState.miuixTopBarStyle,
            miuixNavBarStyle = uiState.miuixNavBarStyle,
            customBackgroundActive = customBgConfig.isActive,
            customBackgroundCardOpacity = customBgConfig.cardOpacity,
            animationIntensity = uiState.animationIntensity,
            hapticsEnabled = uiState.hapticsEnabled,
            hapticStrength = uiState.hapticStrength,
            content = appContent
        )
    } else {
        SonoraTheme(
            themeMode = uiState.themeMode,
            dynamicColor = uiState.dynamicColor,
            albumArtTheme = uiState.albumArtTheme,
            activeArtUri = playbackState.currentSong?.effectiveArtUri,
            customBackgroundActive = customBgConfig.isActive,
            customBackgroundCardOpacity = customBgConfig.cardOpacity,
            animationIntensity = uiState.animationIntensity,
            hapticsEnabled = uiState.hapticsEnabled,
            hapticStrength = uiState.hapticStrength,
            content = appContent
        )
    }
}

@Composable
internal fun SonoraBottomNavigationBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    applyNavigationBarsPadding: Boolean = true,
    navigationStyle: NavigationStyle = NavigationStyle.DEFAULT,
    activeArtUri: String? = null,
    hazeState: HazeState? = null
) {
    if (LocalIsMiuixUi.current) {
        MiuixBottomNavigationBar(
            tabs = topLevelDestinations,
            currentRoute = currentRoute,
            visible = visible,
            onSelectRoute = onNavigate,
            modifier = modifier,
            applyNavigationBarsPadding = applyNavigationBarsPadding,
            hazeState = hazeState
        )
    } else if (navigationStyle == NavigationStyle.SHIFT) {
        ShiftNavigationBar(
            tabs = topLevelDestinations,
            currentRoute = currentRoute,
            visible = visible,
            onSelectRoute = onNavigate,
            modifier = modifier,
            activeArtUri = activeArtUri,
            applyNavigationBarsPadding = applyNavigationBarsPadding
        )
    } else {
        FloatingPillNavBar(
            tabs = topLevelDestinations,
            currentRoute = currentRoute,
            visible = visible,
            onSelectRoute = onNavigate,
            modifier = modifier,
            applyNavigationBarsPadding = applyNavigationBarsPadding
        )
    }
}

private fun tabOrderForRoute(route: String?): Int? {
    return when (route) {
        SonoraRoutes.ROUTE_HOME -> 0
        SonoraRoutes.ROUTE_SEARCH -> 1
        SonoraRoutes.ROUTE_LIBRARY -> 2
        else -> null
    }
}

internal fun isTopLevelSelected(currentRoute: String?, destRoute: String): Boolean {
    return when (destRoute) {
        SonoraRoutes.ROUTE_HOME -> currentRoute == SonoraRoutes.ROUTE_HOME
        SonoraRoutes.ROUTE_SEARCH -> currentRoute == SonoraRoutes.ROUTE_SEARCH
        SonoraRoutes.ROUTE_LIBRARY -> currentRoute == SonoraRoutes.ROUTE_LIBRARY ||
            currentRoute == SonoraRoutes.ROUTE_ALBUM_DETAIL ||
            currentRoute == SonoraRoutes.ROUTE_ARTIST_DETAIL ||
            currentRoute == SonoraRoutes.ROUTE_SMART_COLLECTION ||
            currentRoute == SonoraRoutes.ROUTE_PLAYLIST_DETAIL
        else -> false
    }
}

@Composable
private fun SongOriginMorphContainer(
    active: Boolean,
    originRect: Rect?,
    reducedMotion: Boolean,
    content: @Composable () -> Unit
) {
    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    val progress = remember { Animatable(if (active && !reducedMotion) 0f else 1f) }

    LaunchedEffect(active, originRect, reducedMotion) {
        if (active && !reducedMotion) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = ExpressiveMotion.sheetRiseSpring(reducedMotion = false)
            )
        } else {
            progress.snapTo(1f)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { containerSize = it }
            .graphicsLayer {
                if (!active || reducedMotion) {
                    scaleX = 1f
                    scaleY = 1f
                    translationX = 0f
                    translationY = 0f
                    alpha = 1f
                    clip = false
                    return@graphicsLayer
                }
                val t = progress.value
                val clampedT = t.coerceIn(0f, 1f)
                val h = containerSize.height.toFloat().coerceAtLeast(1f)
                // Full-width upward slide-and-rise sheet with subtle touchdown cushion bounce
                val riseStartOffset = if (originRect != null && h > 1f) {
                    ((originRect.center.y - h * 0.16f).coerceIn(h * 0.18f, h * 0.88f))
                } else {
                    h * 0.48f
                }
                val overshoot = (t - 1f).coerceIn(0f, 0.14f)
                translationX = 0f
                translationY = lerp(riseStartOffset, 0f, clampedT) - (overshoot * 36f * density)
                val cushionScale = lerp(0.90f, 1f, clampedT) + (overshoot * 0.16f)
                scaleX = cushionScale
                scaleY = cushionScale
                transformOrigin = TransformOrigin(0.5f, 0.88f)
                shape = RoundedCornerShape(lerp(36f, 0f, clampedT).dp)
                clip = clampedT < 0.999f
                alpha = (clampedT * 2.2f).coerceIn(0f, 1f)
            }
    ) {
        content()
    }
}
