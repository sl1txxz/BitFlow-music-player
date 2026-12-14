package com.example.ui

import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Lyrics
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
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
import com.example.ui.screens.AlbumDetailScreen
import com.example.ui.screens.ArtistDetailScreen
import com.example.ui.screens.BrowseScreen
import com.example.ui.screens.CollectionSongsDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryAndPlaylistsScreen
import com.example.ui.screens.LyricsScreen
import com.example.ui.screens.MiniPlayerBar
import com.example.ui.screens.NowPlayingOverlay
import com.example.ui.screens.SmartCollectionType
import com.example.ui.screens.SongsScreen
import com.example.ui.theme.SonoraTheme

object SonoraRoutes {
    const val ROUTE_HOME = "home"
    const val ROUTE_SONGS = "songs"
    const val ROUTE_BROWSE = "browse"
    const val ROUTE_LYRICS = "lyrics"
    const val ROUTE_LIBRARY = "library"
    const val ROUTE_ALBUM_DETAIL = "album/{albumKey}"
    const val ROUTE_ARTIST_DETAIL = "artist/{artistName}"
    const val ROUTE_SMART_COLLECTION = "collection/{type}"
    const val ROUTE_PLAYLIST_DETAIL = "playlist/{playlistId}"

    fun encodeArg(value: String): String =
        Base64.encodeToString(value.toByteArray(Charsets.UTF_8), Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)

    fun decodeArg(encoded: String): String = try {
        String(Base64.decode(encoded, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING), Charsets.UTF_8)
    } catch (_: Throwable) {
        encoded
    }

    fun albumDetail(albumKey: String): String = "album/${encodeArg(albumKey)}"
    fun artistDetail(artistName: String): String = "artist/${encodeArg(artistName)}"
    fun smartCollection(type: SmartCollectionType): String = "collection/${type.name}"
    fun playlistDetail(playlistId: Long): String = "playlist/$playlistId"
}

private data class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = SonoraRoutes.ROUTE_HOME,
        label = "Home",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    TopLevelDestination(
        route = SonoraRoutes.ROUTE_SONGS,
        label = "Songs",
        selectedIcon = Icons.Rounded.MusicNote,
        unselectedIcon = Icons.Outlined.MusicNote,
        testTag = "nav_songs"
    ),
    TopLevelDestination(
        route = SonoraRoutes.ROUTE_BROWSE,
        label = "Browse",
        selectedIcon = Icons.Rounded.Album,
        unselectedIcon = Icons.Outlined.Album,
        testTag = "nav_browse"
    ),
    TopLevelDestination(
        route = SonoraRoutes.ROUTE_LYRICS,
        label = "Lyrics",
        selectedIcon = Icons.Rounded.Lyrics,
        unselectedIcon = Icons.Outlined.Lyrics,
        testTag = "nav_lyrics"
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

    val snackbarHostState = remember { SnackbarHostState() }
    var nowPlayingExpanded by rememberSaveable { mutableStateOf(false) }
    var songToAddToPlaylist by remember { mutableStateOf<SongEntity?>(null) }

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
        dynamicColor = uiState.dynamicColor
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
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                topLevelDestinations.forEach { dest ->
                                    val selected = isTopLevelSelected(currentRoute, dest.route)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = { Text(dest.label, maxLines = 1) },
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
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
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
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
                                    onCreatePlaylist = { name -> viewModel.createPlaylist(name) },
                                    onOpenSettingsClick = { navigateTopLevel(SonoraRoutes.ROUTE_LIBRARY) },
                                    onShuffleAllClick = { viewModel.shuffleAll(uiState.songs) },
                                    onOpenSmartCollection = { type ->
                                        navController.navigate(SonoraRoutes.smartCollection(type))
                                    },
                                    onSongClick = viewModel::playSong,
                                    onPlayNext = viewModel::playNext,
                                    onAddToQueue = viewModel::addToQueue,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onAddToPlaylist = { songToAddToPlaylist = it }
                                )
                            }

                            composable(SonoraRoutes.ROUTE_SONGS) {
                                SongsScreen(
                                    uiState = uiState,
                                    playbackState = playbackState,
                                    bottomContentPadding = contentBottomPadding,
                                    onSearchQueryChange = viewModel::setSearchQuery,
                                    onSelectSortOrder = viewModel::setSortOrder,
                                    onSyncClick = { viewModel.syncDeviceMusic() },
                                    onRequestPermissionClick = requestAudioPermission,
                                    onImportFilesClick = launchFilesPicker,
                                    onImportFolderClick = launchFolderPicker,
                                    onSongClick = { song -> viewModel.playSong(song, uiState.songs) },
                                    onShuffleAll = { viewModel.shuffleAll(uiState.songs) },
                                    onPlayAll = { viewModel.playAll(uiState.songs) },
                                    onPlayNext = viewModel::playNext,
                                    onAddToQueue = viewModel::addToQueue,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onAddToPlaylist = { songToAddToPlaylist = it }
                                )
                            }

                            composable(SonoraRoutes.ROUTE_BROWSE) {
                                BrowseScreen(
                                    albums = uiState.albums,
                                    artists = uiState.artists,
                                    bottomContentPadding = contentBottomPadding,
                                    onAlbumClick = { album ->
                                        navController.navigate(SonoraRoutes.albumDetail(album.albumKey))
                                    },
                                    onArtistClick = { artist ->
                                        navController.navigate(SonoraRoutes.artistDetail(artist.artistName))
                                    }
                                )
                            }

                            composable(SonoraRoutes.ROUTE_LYRICS) {
                                LyricsScreen(
                                    playbackState = playbackState,
                                    lyricsContent = lyricsState.lyricsContent,
                                    isFetching = lyricsState.isFetching,
                                    errorMessage = lyricsState.errorMessage,
                                    selectedSource = lyricsState.selectedSource,
                                    queryTitle = lyricsState.queryTitle,
                                    queryArtist = lyricsState.queryArtist,
                                    bottomContentPadding = contentBottomPadding,
                                    onQueryTitleChange = viewModel::setLyricsQueryTitle,
                                    onQueryArtistChange = viewModel::setLyricsQueryArtist,
                                    onSelectSource = viewModel::setLyricsSource,
                                    onFetchLyrics = viewModel::fetchLyrics,
                                    onUseCurrentTrack = viewModel::useCurrentTrackForLyrics,
                                    onSeekToMs = viewModel::seekTo,
                                    onSaveCustomLyrics = viewModel::saveCustomLyrics,
                                    onClearLyrics = viewModel::clearCachedLyrics
                                )
                            }

                            composable(
                                route = SonoraRoutes.ROUTE_ALBUM_DETAIL,
                                arguments = listOf(navArgument("albumKey") { type = NavType.StringType })
                            ) { backStack ->
                                val encoded = backStack.arguments?.getString("albumKey").orEmpty()
                                val albumKey = SonoraRoutes.decodeArg(encoded)
                                val album = uiState.albums.firstOrNull { it.albumKey == albumKey }
                                val albumSongs = uiState.songs.filter { "${it.album}__${it.albumId}" == albumKey }
                                AlbumDetailScreen(
                                    album = album,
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
                                    onAddToPlaylist = { songToAddToPlaylist = it }
                                )
                            }

                            composable(
                                route = SonoraRoutes.ROUTE_ARTIST_DETAIL,
                                arguments = listOf(navArgument("artistName") { type = NavType.StringType })
                            ) { backStack ->
                                val artistName = SonoraRoutes.decodeArg(
                                    backStack.arguments?.getString("artistName").orEmpty()
                                )
                                val artistSongs = uiState.songs.filter { it.artist == artistName }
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
                                    onAddToPlaylist = { songToAddToPlaylist = it }
                                )
                            }

                            composable(SonoraRoutes.ROUTE_LIBRARY) {
                                LibraryAndPlaylistsScreen(
                                    uiState = uiState,
                                    bottomContentPadding = contentBottomPadding,
                                    onSyncClick = { viewModel.syncDeviceMusic() },
                                    onRequestPermissionClick = requestAudioPermission,
                                    onImportFilesClick = launchFilesPicker,
                                    onImportFolderClick = launchFolderPicker,
                                    onOpenSmartCollection = { type ->
                                        navController.navigate(SonoraRoutes.smartCollection(type))
                                    },
                                    onOpenPlaylist = { playlist ->
                                        navController.navigate(SonoraRoutes.playlistDetail(playlist.id))
                                    },
                                    onCreatePlaylist = { name -> viewModel.createPlaylist(name) },
                                    onThemeModeChange = viewModel::setThemeMode,
                                    onDynamicColorChange = viewModel::setDynamicColor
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
                                    onAddToPlaylist = { songToAddToPlaylist = it }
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

            // Full-screen Now Playing modal overlay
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
                    onCollapse = { nowPlayingExpanded = false },
                    onOpenLyrics = {
                        nowPlayingExpanded = false
                        viewModel.useCurrentTrackForLyrics()
                        navigateTopLevel(SonoraRoutes.ROUTE_LYRICS)
                    },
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
                    onSelectQueueIndex = viewModel::skipToQueueIndex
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
        }
    }
}

private fun isTopLevelSelected(currentRoute: String?, destRoute: String): Boolean {
    return when (destRoute) {
        SonoraRoutes.ROUTE_HOME -> currentRoute == SonoraRoutes.ROUTE_HOME
        SonoraRoutes.ROUTE_SONGS -> currentRoute == SonoraRoutes.ROUTE_SONGS
        SonoraRoutes.ROUTE_BROWSE -> currentRoute == SonoraRoutes.ROUTE_BROWSE ||
            currentRoute == SonoraRoutes.ROUTE_ALBUM_DETAIL ||
            currentRoute == SonoraRoutes.ROUTE_ARTIST_DETAIL
        SonoraRoutes.ROUTE_LYRICS -> currentRoute == SonoraRoutes.ROUTE_LYRICS
        SonoraRoutes.ROUTE_LIBRARY -> currentRoute == SonoraRoutes.ROUTE_LIBRARY ||
            currentRoute == SonoraRoutes.ROUTE_SMART_COLLECTION ||
            currentRoute == SonoraRoutes.ROUTE_PLAYLIST_DETAIL
        else -> false
    }
}
