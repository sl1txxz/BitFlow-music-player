package com.example.ui

import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.NowPlayingBerryDeep
import com.example.ui.theme.rememberReducedMotion
import com.example.widget.EchoXWidgetProvider
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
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

@OptIn(ExperimentalSharedTransitionApi::class)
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

        val reducedMotion = rememberReducedMotion()

        SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp
            val navBarBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            val contentBottomPadding = if (useRail) {
                navBarBottomInset + if (hasMiniPlayer) 96.dp else 16.dp
            } else {
                navBarBottomInset + 92.dp + if (hasMiniPlayer) 84.dp else 0.dp
            }

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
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
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .fillMaxHeight()
                                .navigationBarsPadding()
                        ) {
                            topLevelDestinations.forEach { dest ->
                                val selected = isTopLevelSelected(currentRoute, dest.route)
                                val railIconBounce = remember { Animatable(1f) }
                                LaunchedEffect(selected) {
                                    if (selected && !reducedMotion) {
                                        railIconBounce.snapTo(0.88f)
                                        railIconBounce.animateTo(
                                            targetValue = 1f,
                                            animationSpec = ExpressiveMotion.miniBounceSpring(
                                                reducedMotion = false,
                                                stiffness = 560f,
                                                dampingRatio = 0.68f
                                            )
                                        )
                                    } else {
                                        railIconBounce.snapTo(1f)
                                    }
                                }
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label,
                                            modifier = Modifier.graphicsLayer {
                                                scaleX = railIconBounce.value
                                                scaleY = railIconBounce.value
                                            }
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
                                            animationSpec = ExpressiveMotion.miniBounceSpring(
                                                reducedMotion = false,
                                                stiffness = 500f,
                                                dampingRatio = 0.80f
                                            ),
                                            initialOffsetX = { fullWidth -> (fullWidth * 0.08f * dir).toInt() }
                                        ) + scaleIn(
                                            initialScale = 0.97f,
                                            animationSpec = ExpressiveMotion.miniBounceSpring(
                                                reducedMotion = false,
                                                stiffness = 520f,
                                                dampingRatio = 0.80f
                                            )
                                        ) + fadeIn(ExpressiveMotion.snappyTween(180))
                                    }
                                    else -> {
                                        slideInHorizontally(
                                            animationSpec = ExpressiveMotion.miniBounceSpring(
                                                reducedMotion = false,
                                                stiffness = 460f,
                                                dampingRatio = 0.82f
                                            ),
                                            initialOffsetX = { fullWidth -> (fullWidth * 0.14f).toInt() }
                                        ) + fadeIn(ExpressiveMotion.snappyTween(200))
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
                                            animationSpec = ExpressiveMotion.snappyTween(170),
                                            targetOffsetX = { fullWidth -> (-fullWidth * 0.06f * dir).toInt() }
                                        ) + scaleOut(
                                            targetScale = 0.98f,
                                            animationSpec = ExpressiveMotion.snappyTween(170)
                                        ) + fadeOut(ExpressiveMotion.snappyTween(140))
                                    }
                                    else -> {
                                        slideOutHorizontally(
                                            animationSpec = ExpressiveMotion.snappyTween(180),
                                            targetOffsetX = { fullWidth -> (-fullWidth * 0.08f).toInt() }
                                        ) + fadeOut(ExpressiveMotion.snappyTween(150))
                                    }
                                }
                            },
                            popEnterTransition = {
                                if (reducedMotion) fadeIn(snap())
                                else slideInHorizontally(
                                    animationSpec = ExpressiveMotion.miniBounceSpring(
                                        reducedMotion = false,
                                        stiffness = 460f,
                                        dampingRatio = 0.82f
                                    ),
                                    initialOffsetX = { fullWidth -> (-fullWidth * 0.08f).toInt() }
                                ) + fadeIn(ExpressiveMotion.snappyTween(190))
                            },
                            popExitTransition = {
                                if (reducedMotion) fadeOut(snap())
                                else slideOutHorizontally(
                                    animationSpec = ExpressiveMotion.snappyTween(180),
                                    targetOffsetX = { fullWidth -> (fullWidth * 0.12f).toInt() }
                                ) + scaleOut(
                                    targetScale = 0.97f,
                                    animationSpec = ExpressiveMotion.snappyTween(160)
                                ) + fadeOut(ExpressiveMotion.snappyTween(150))
                            },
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

                        if (!useRail) {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .navigationBarsPadding()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AnimatedVisibility(
                                    visible = hasMiniPlayer,
                                    enter = fadeIn(ExpressiveMotion.snappyTween(200, reducedMotion = reducedMotion)) +
                                        expandVertically(
                                            expandFrom = Alignment.Bottom,
                                            animationSpec = ExpressiveMotion.miniBounceSpring(
                                                reducedMotion = reducedMotion,
                                                stiffness = 460f,
                                                dampingRatio = 0.82f
                                            )
                                        ),
                                    exit = fadeOut(ExpressiveMotion.snappyTween(160, reducedMotion = reducedMotion)) +
                                        shrinkVertically(
                                            shrinkTowards = Alignment.Bottom,
                                            animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion)
                                        )
                                ) {
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        androidx.compose.animation.AnimatedVisibility(
                                            visible = !nowPlayingExpanded,
                                            enter = fadeIn(ExpressiveMotion.snappyTween(200, reducedMotion = reducedMotion)),
                                            exit = fadeOut(ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion))
                                        ) {
                                            MiniPlayerBar(
                                                playbackState = playbackState,
                                                onExpand = { nowPlayingExpanded = true },
                                                onTogglePlayPause = viewModel::togglePlayPause,
                                                onSkipNext = viewModel::skipNext,
                                                sharedTransitionScope = this@SharedTransitionLayout,
                                                animatedVisibilityScope = this@AnimatedVisibility
                                            )
                                        }
                                    }
                                }

                                SonoraBottomNavigationBar(
                                    currentRoute = currentRoute,
                                    onNavigate = navigateTopLevel
                                )
                            }
                        } else {
                            androidx.compose.animation.AnimatedVisibility(
                                visible = hasMiniPlayer && !nowPlayingExpanded,
                                enter = fadeIn(ExpressiveMotion.snappyTween(200, reducedMotion = reducedMotion)),
                                exit = fadeOut(ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion)),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(horizontal = 20.dp, vertical = 12.dp)
                                    .navigationBarsPadding()
                            ) {
                                MiniPlayerBar(
                                    playbackState = playbackState,
                                    onExpand = { nowPlayingExpanded = true },
                                    onTogglePlayPause = viewModel::togglePlayPause,
                                    onSkipNext = viewModel::skipNext,
                                    sharedTransitionScope = this@SharedTransitionLayout,
                                    animatedVisibilityScope = this@AnimatedVisibility
                                )
                            }
                        }
                    }
                }
            }

            // Smooth dark gradient backdrop veil blending transition from Mini-Player into Now Playing
            AnimatedVisibility(
                visible = nowPlayingExpanded && playbackState.currentSong != null,
                enter = fadeIn(ExpressiveMotion.snappyTween(220, reducedMotion = reducedMotion)),
                exit = fadeOut(ExpressiveMotion.snappyTween(200, reducedMotion = reducedMotion))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(NowPlayingBerryDeep.copy(alpha = 0.72f))
                )
            }

            // Full-screen Now Playing modal overlay expanding directly from Mini-Player via SharedTransitionLayout
            AnimatedVisibility(
                visible = nowPlayingExpanded && playbackState.currentSong != null,
                enter = fadeIn(ExpressiveMotion.snappyTween(200, reducedMotion = reducedMotion)),
                exit = fadeOut(ExpressiveMotion.snappyTween(170, reducedMotion = reducedMotion))
            ) {
                val activeSong = playbackState.currentSong
                val isFavorite = activeSong?.let { s ->
                    uiState.favoriteSongs.any { it.id == s.id }
                } ?: false

                NowPlayingOverlay(
                    isExpanded = nowPlayingExpanded,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@AnimatedVisibility,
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
                    lyricsPlacement = uiState.lyricsPlacement,
                    onLyricsPlacementChange = viewModel::setLyricsPlacement,
                    lyricsAlignment = uiState.lyricsAlignment,
                    onLyricsAlignmentChange = viewModel::setLyricsAlignment,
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
                    onLyricsPlacementChange = viewModel::setLyricsPlacement,
                    onLyricsAlignmentChange = viewModel::setLyricsAlignment,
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
}

@Composable
internal fun SonoraBottomNavigationBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val scrollState = rememberScrollState()
    val density = LocalDensity.current

    val selectedIndex = topLevelDestinations.indexOfFirst {
        isTopLevelSelected(currentRoute, it.route)
    }.coerceAtLeast(0)

    val itemBounds = remember { mutableStateMapOf<Int, Pair<Float, Float>>() }
    val targetBounds = itemBounds[selectedIndex]
    var hasMeasuredOnce by remember { mutableStateOf(false) }

    LaunchedEffect(targetBounds != null) {
        if (targetBounds != null && !hasMeasuredOnce) {
            hasMeasuredOnce = true
        }
    }

    val indicatorSpec = if (!hasMeasuredOnce || reducedMotion) {
        snap<Float>()
    } else {
        spring(
            dampingRatio = 0.78f,
            stiffness = 460f
        )
    }

    val indicatorOffsetX by animateFloatAsState(
        targetValue = targetBounds?.first ?: 0f,
        animationSpec = indicatorSpec,
        label = "floatingNavIndicatorX"
    )
    val indicatorWidthPx by animateFloatAsState(
        targetValue = targetBounds?.second ?: 0f,
        animationSpec = indicatorSpec,
        label = "floatingNavIndicatorW"
    )

    LaunchedEffect(selectedIndex, targetBounds) {
        if (targetBounds != null && scrollState.maxValue > 0) {
            val targetCenter = targetBounds.first + targetBounds.second / 2f
            val viewportWidth = scrollState.viewportSize.toFloat()
            if (viewportWidth > 0f) {
                val desiredScroll = (targetCenter - viewportWidth / 2f)
                    .roundToInt()
                    .coerceIn(0, scrollState.maxValue)
                if (reducedMotion) scrollState.scrollTo(desiredScroll)
                else scrollState.animateScrollTo(desiredScroll)
            }
        }
    }

    val capsuleBg = MaterialTheme.colorScheme.surfaceContainerHigh
    val activePillColor = MaterialTheme.colorScheme.secondaryContainer
    val activeContentColor = MaterialTheme.colorScheme.onSecondaryContainer
    val inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    Surface(
        shape = CircleShape,
        color = capsuleBg,
        shadowElevation = 12.dp,
        tonalElevation = 4.dp,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .height(64.dp)
            .testTag("floating_bottom_nav")
    ) {
        Box(
            modifier = Modifier
                .horizontalScroll(scrollState)
                .padding(6.dp)
                .testTag("floating_bottom_nav_scroller"),
            contentAlignment = Alignment.CenterStart
        ) {
            if (targetBounds != null && indicatorWidthPx > 0f) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(indicatorOffsetX.roundToInt(), 0) }
                        .width(with(density) { indicatorWidthPx.toDp() })
                        .height(52.dp)
                        .clip(CircleShape)
                        .background(activePillColor)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                topLevelDestinations.forEachIndexed { index, dest ->
                    val selected = index == selectedIndex
                    val interactionSource = remember { MutableInteractionSource() }
                    val pressed by interactionSource.collectIsPressedAsState()
                    val pressScale by animateFloatAsState(
                        targetValue = if (pressed) 0.94f else 1f,
                        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
                        label = "floatingNavItemScale"
                    )
                    val iconBounce = remember { Animatable(1f) }
                    LaunchedEffect(selected) {
                        if (selected && !reducedMotion) {
                            iconBounce.snapTo(0.88f)
                            iconBounce.animateTo(
                                targetValue = 1f,
                                animationSpec = ExpressiveMotion.miniBounceSpring(
                                    reducedMotion = false,
                                    stiffness = 560f,
                                    dampingRatio = 0.68f
                                )
                            )
                        } else {
                            iconBounce.snapTo(1f)
                        }
                    }
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) activeContentColor else inactiveContentColor,
                        animationSpec = ExpressiveMotion.snappyTween(210, reducedMotion = reducedMotion),
                        label = "floatingNavItemColor"
                    )
                    val horizontalPad by animateDpAsState(
                        targetValue = if (selected) 20.dp else 18.dp,
                        animationSpec = ExpressiveMotion.miniBounceSpring(
                            reducedMotion = reducedMotion,
                            stiffness = 520f,
                            dampingRatio = 0.82f
                        ),
                        label = "floatingNavItemPad"
                    )

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .height(52.dp)
                            .onGloballyPositioned { coords ->
                                itemBounds[index] = coords.positionInParent().x to coords.size.width.toFloat()
                            }
                            .graphicsLayer {
                                scaleX = pressScale
                                scaleY = pressScale
                            }
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = androidx.compose.material3.ripple(),
                                onClick = { onNavigate(dest.route) }
                            )
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = horizontalPad)
                            .testTag(dest.testTag)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = dest.label,
                                tint = contentColor,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer {
                                        scaleX = iconBounce.value
                                        scaleY = iconBounce.value
                                    }
                            )
                            AnimatedVisibility(
                                visible = selected,
                                enter = expandHorizontally(
                                    expandFrom = Alignment.Start,
                                    animationSpec = ExpressiveMotion.miniBounceSpring(
                                        reducedMotion = reducedMotion,
                                        stiffness = 520f,
                                        dampingRatio = 0.82f
                                    )
                                ) + fadeIn(
                                    ExpressiveMotion.snappyTween(190, delayMs = 40, reducedMotion = reducedMotion)
                                ),
                                exit = shrinkHorizontally(
                                    shrinkTowards = Alignment.Start,
                                    animationSpec = ExpressiveMotion.snappyTween(200, reducedMotion = reducedMotion)
                                ) + fadeOut(
                                    ExpressiveMotion.snappyTween(120, reducedMotion = reducedMotion)
                                )
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = contentColor,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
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
