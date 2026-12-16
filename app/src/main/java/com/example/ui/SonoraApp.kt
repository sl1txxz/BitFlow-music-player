package com.example.ui

import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ExpressiveMotion
import com.example.widget.EchoXWidgetProvider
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
import com.example.ui.components.AddToPlaylistDialog
import com.example.ui.components.EditTrackMetadataDialog
import com.example.ui.screens.AlbumDetailScreen
import com.example.ui.screens.ArtistDetailScreen
import com.example.ui.screens.CollectionSongsDetailScreen
import com.example.ui.screens.EchoXSettingsSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.MiniPlayerBar
import com.example.ui.screens.NowPlayingOverlay
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SmartCollectionType
import com.example.ui.theme.SonoraTheme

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

@Composable
fun SonoraApp(viewModel: MusicViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val lyricsState by viewModel.lyricsState.collectAsStateWithLifecycle()
    val cachedLyricsCount by viewModel.cachedLyricsCount.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val uiScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var nowPlayingExpanded by rememberSaveable { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var songToAddToPlaylist by remember { mutableStateOf<SongEntity?>(null) }
    var songToEditMetadata by remember { mutableStateOf<SongEntity?>(null) }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onPermissionResult(granted)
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
        uri?.let { viewModel.restoreSettingsFromUri(it) }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val requestAudioPermission = {
        audioPermissionLauncher.launch(DeviceMusicScanner.requiredAudioPermission())
    }
    val launchFilesPicker = {
        importFilesLauncher.launch(arrayOf("audio/*"))
    }
    val launchFolderPicker = {
        importFolderLauncher.launch(null)
    }

    SonoraTheme(
        themeMode = uiState.themeMode,
        dynamicColor = uiState.dynamicColor,
        albumArtTheme = uiState.albumArtTheme,
        activeArtUri = playbackState.currentSong?.artUri
    ) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        val hasMiniPlayer = playbackState.currentSong != null
        val miniPlayerHeightDp = if (hasMiniPlayer) 80.dp else 0.dp

        val navigateTopLevel: (String) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = miniPlayerHeightDp)
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            if (hasMiniPlayer) {
                                MiniPlayerBar(
                                    playbackState = playbackState,
                                    onExpand = { nowPlayingExpanded = true },
                                    onTogglePlayPause = viewModel::togglePlayPause,
                                    onSkipNext = viewModel::skipNext,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            SonoraBottomNavigationBar(
                                currentRoute = currentRoute,
                                onNavigate = navigateTopLevel
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            top = innerPadding.calculateTopPadding(),
                            bottom = if (useRail) 0.dp else innerPadding.calculateBottomPadding()
                        )
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .fillMaxHeight()
                                .navigationBarsPadding()
                        ) {
                            topLevelDestinations.forEach { dest ->
                                val selected = isTopLevelSelected(currentRoute, dest.route)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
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

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        val contentBottomPadding = if (useRail && hasMiniPlayer) 88.dp else 8.dp

                        NavHost(
                            navController = navController,
                            startDestination = SonoraRoutes.ROUTE_HOME,
                            modifier = Modifier.fillMaxSize()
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
                                    onShuffleAll = { viewModel.shuffleAll(uiState.allSongs) },
                                    onOpenSmartCollection = { type ->
                                        navController.navigate(SonoraRoutes.smartCollection(type))
                                    },
                                    onSongClick = viewModel::playSong,
                                    onPlayNext = viewModel::playNext,
                                    onAddToQueue = viewModel::addToQueue,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onAddToPlaylist = { songToAddToPlaylist = it },
                                    onEditTrackInfo = { songToEditMetadata = it }
                                )
                            }

                            composable(SonoraRoutes.ROUTE_SEARCH) {
                                SearchScreen(
                                    uiState = uiState,
                                    playbackState = playbackState,
                                    bottomContentPadding = contentBottomPadding,
                                    onSearchQueryChange = viewModel::setSearchQuery,
                                    onSongClick = viewModel::playSong,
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
                                    onSongClick = viewModel::playSong,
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
                                    onCreatePlaylist = { name -> viewModel.createPlaylist(name) }
                                )
                            }

                            composable(
                                route = SonoraRoutes.ROUTE_ALBUM_DETAIL,
                                arguments = listOf(navArgument("albumKey") { type = NavType.StringType })
                            ) { backStack ->
                                val albumKey = SonoraRoutes.decodeArg(
                                    backStack.arguments?.getString("albumKey").orEmpty()
                                )
                                val album = uiState.albums.firstOrNull { it.albumKey == albumKey }
                                val albumSongs = uiState.allSongs
                                    .filter { albumGroupKey(it) == albumKey }
                                    .sortedWith(
                                        compareBy<SongEntity> {
                                            if (it.trackNumber > 0) it.trackNumber else Int.MAX_VALUE
                                        }.thenBy { it.title.lowercase() }
                                    )
                                AlbumDetailScreen(
                                    albumTitle = album?.title ?: "Album",
                                    albumArtist = album?.artist ?: "Unknown Artist",
                                    artUri = album?.artUri ?: albumSongs.firstNotNullOfOrNull { it.artUri },
                                    songs = albumSongs,
                                    playbackState = playbackState,
                                    bottomContentPadding = contentBottomPadding,
                                    onBack = { navController.popBackStack() },
                                    onPlayAll = viewModel::playAll,
                                    onShuffleAll = viewModel::shuffleAll,
                                    onSongClick = viewModel::playSong,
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
                                val artistSongs = uiState.allSongs.filter {
                                    it.artist.ifBlank { "Unknown Artist" } == artistName
                                }
                                ArtistDetailScreen(
                                    artistName = artistName,
                                    songs = artistSongs,
                                    playbackState = playbackState,
                                    bottomContentPadding = contentBottomPadding,
                                    onBack = { navController.popBackStack() },
                                    onPlayAll = viewModel::playAll,
                                    onShuffleAll = viewModel::shuffleAll,
                                    onSongClick = viewModel::playSong,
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
                                }
                                CollectionSongsDetailScreen(
                                    title = type.title,
                                    songs = collectionSongs,
                                    playbackState = playbackState,
                                    bottomContentPadding = contentBottomPadding,
                                    onBack = { navController.popBackStack() },
                                    onPlayAll = viewModel::playAll,
                                    onShuffleAll = viewModel::shuffleAll,
                                    onSongClick = viewModel::playSong,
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
                                    onSongClick = viewModel::playSong,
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

                        if (useRail && hasMiniPlayer) {
                            MiniPlayerBar(
                                playbackState = playbackState,
                                onExpand = { nowPlayingExpanded = true },
                                onTogglePlayPause = viewModel::togglePlayPause,
                                onSkipNext = viewModel::skipNext,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(horizontal = 20.dp, vertical = 12.dp)
                                    .navigationBarsPadding()
                            )
                        }
                    }
                }
            }

            // Full-screen Now Playing modal overlay (with integrated Lyrics & 3-dots Speed/Pitch)
            AnimatedVisibility(
                visible = nowPlayingExpanded && playbackState.currentSong != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                val activeSong = playbackState.currentSong
                val isFavorite = activeSong?.let { s ->
                    uiState.favoriteSongs.any { it.id == s.id }
                } ?: false

                NowPlayingOverlay(
                    playbackState = playbackState,
                    favoriteSong = isFavorite,
                    lyricsState = lyricsState,
                    nowPlayingLook = uiState.nowPlayingLook,
                    onNowPlayingLookChange = viewModel::setNowPlayingLook,
                    albumArtScale = uiState.albumArtScale,
                    onAlbumArtScaleChange = viewModel::setAlbumArtScale,
                    controlsPlacement = uiState.controlsPlacement,
                    onControlsPlacementChange = viewModel::setControlsPlacement,
                    controlsAlignment = uiState.controlsAlignment,
                    onControlsAlignmentChange = viewModel::setControlsAlignment,
                    buttonOrder = uiState.buttonOrder,
                    onButtonOrderChange = viewModel::setButtonOrder,
                    controlsAlpha = uiState.controlsAlpha,
                    onControlsAlphaChange = viewModel::setControlsAlpha,
                    onResetLayoutCustomization = viewModel::resetNowPlayingCustomization,
                    onCollapse = { nowPlayingExpanded = false },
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
                    onEditTrackMetadata = viewModel::editTrackMetadata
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
                    onAlbumArtScaleChange = viewModel::setAlbumArtScale,
                    onControlsPlacementChange = viewModel::setControlsPlacement,
                    onControlsAlignmentChange = viewModel::setControlsAlignment,
                    onButtonOrderChange = viewModel::setButtonOrder,
                    onControlsAlphaChange = viewModel::setControlsAlpha,
                    onResetPlayerLayout = viewModel::resetNowPlayingCustomization,
                    onSelectPreferredLyricsSource = viewModel::setPreferredLyricsSource,
                    onToggleAutoFetchLyrics = viewModel::setAutoFetchLyrics,
                    onClearLyricsCache = viewModel::clearAllCachedLyrics,
                    onBackupSettings = { backupSettingsLauncher.launch("echox_settings_backup.json") },
                    onRestoreSettings = { restoreSettingsLauncher.launch(arrayOf("application/json", "*/*")) },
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
                                    "Long-press your home screen and choose Widgets -> EchoX"
                                )
                            }
                        }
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

            songToEditMetadata?.let { targetSong ->
                EditTrackMetadataDialog(
                    song = targetSong,
                    onSave = { title, artist, album, refetchLyrics ->
                        viewModel.editTrackMetadata(targetSong.id, title, artist, album, refetchLyrics)
                    },
                    onDismiss = { songToEditMetadata = null }
                )
            }
        }
    }
}

@Composable
internal fun SonoraBottomNavigationBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        topLevelDestinations.forEach { dest ->
            val selected = isTopLevelSelected(currentRoute, dest.route)
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(dest.route) },
                icon = {
                    Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.label
                    )
                },
                label = { Text(dest.label, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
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

private fun isTopLevelSelected(currentRoute: String?, destRoute: String): Boolean {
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
