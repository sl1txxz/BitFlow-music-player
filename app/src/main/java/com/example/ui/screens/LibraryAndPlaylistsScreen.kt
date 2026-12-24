package com.example.ui.screens

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.rounded.AutoAwesome
import coil.compose.AsyncImage
import coil.request.repeatCount
import coil.request.ImageRequest
import com.example.BuildConfig
import com.example.data.local.PlaylistSummary
import com.example.data.local.SongEntity
import com.example.data.lyrics.LyricsSource
import com.example.data.model.AlbumGroup
import com.example.data.model.ArtistGroup
import com.example.data.model.SortOrder
import com.example.data.preferences.NowPlayingButtonOrder
import com.example.data.preferences.NowPlayingBackdropStyle
import com.example.data.preferences.NowPlayingControlsAlignment
import com.example.data.preferences.NowPlayingControlsPlacement
import com.example.data.preferences.NowPlayingLookSettings
import com.example.data.preferences.NowPlayingLyricsPlacement
import com.example.data.preferences.NowPlayingPlayButtonShape
import com.example.data.preferences.NowPlayingSeekBarStyle
import com.example.player.PlaybackUiState
import com.example.ui.MusicLibraryUiState
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.ContextualSelectionTopBarHost
import com.example.ui.components.CopyPlayerSettingsDialog
import com.example.ui.components.ExpressiveConnectedButtonGroup
import com.example.ui.components.ExpressiveLoadingIndicator
import com.example.ui.components.LocalCustomBackgroundConfig
import com.example.ui.components.PlayerProfileQuickActionsRow
import com.example.ui.components.PlayerProfileSelectorRow
import com.example.ui.components.SongListItem
import com.example.ui.theme.AnimationIntensity
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.HapticStrength
import com.example.ui.theme.HomeStyle
import com.example.ui.theme.LocalEchoXExtendedColors
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.LocalIsMiuixUi
import com.example.ui.theme.MiniPlayerStyle
import com.example.ui.theme.NavigationStyle
import com.example.ui.theme.NowPlayingAccentMode
import com.example.ui.theme.NowPlayingLook
import com.example.ui.theme.miuixColorSpecFor
import com.example.ui.theme.miuixPaletteStyleFor
import com.example.ui.theme.rememberReducedMotion
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.roundToInt

enum class SmartCollectionType(val title: String) {
    FAVORITES("Favorites"),
    RECENTLY_ADDED("Recently Added"),
    MOST_PLAYED("Most Played"),
    HISTORY("History")
}

private enum class LibraryTab(val label: String) {
    SONGS("SONGS"),
    ALBUMS("ALBUMS"),
    ARTIST("ARTIST"),
    PLAYLISTS("PLAYLISTS")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LibraryScreen(
    uiState: MusicLibraryUiState,
    playbackState: PlaybackUiState,
    bottomContentPadding: Dp,
    onSearchQueryChange: (String) -> Unit,
    onSelectSortOrder: (SortOrder) -> Unit,
    onSyncClick: () -> Unit,
    onRequestPermissionClick: () -> Unit,
    onImportFilesClick: () -> Unit,
    onImportFolderClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onSongClick: (SongEntity, List<SongEntity>) -> Unit,
    onShuffleAll: (List<SongEntity>) -> Unit,
    onPlayAll: (List<SongEntity>) -> Unit,
    onPlayNext: (SongEntity) -> Unit,
    onAddToQueue: (SongEntity) -> Unit,
    onToggleFavorite: (SongEntity) -> Unit,
    onAddToPlaylist: (SongEntity) -> Unit,
    onEditTrackInfo: (SongEntity) -> Unit,
    onOpenAlbum: (AlbumGroup) -> Unit,
    onOpenArtist: (ArtistGroup) -> Unit,
    onOpenSmartCollection: (SmartCollectionType) -> Unit,
    onOpenPlaylist: (PlaylistSummary) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    customSmartPlaylists: List<com.example.data.smart.SmartPlaylistDefinition> = emptyList(),
    onOpenFolderBrowser: () -> Unit = {},
    onOpenSmartPlaylist: (com.example.data.smart.SmartPlaylistDefinition) -> Unit = {},
    onCreateSmartPlaylist: () -> Unit = {},
    onImportM3uPlaylist: () -> Unit = {}
) {
    val extendedColors = LocalEchoXExtendedColors.current
    val isMiuix = LocalIsMiuixUi.current
    var selectedTab by rememberSaveable { mutableStateOf(LibraryTab.SONGS) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    val songsListState = rememberLazyListState()
    val albumsGridState = rememberLazyGridState()
    val artistsListState = rememberLazyListState()
    val playlistsListState = rememberLazyListState()

    val libraryBgTop = extendedColors.libraryBgTop
    val libraryBgBottom = extendedColors.libraryBgBottom
    val bgBrush = remember(libraryBgTop, libraryBgBottom) {
        Brush.verticalGradient(colors = listOf(libraryBgTop, libraryBgBottom))
    }

    val customBgActive = LocalCustomBackgroundConfig.current.isActive
    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(
                when {
                    customBgActive -> Modifier
                    isMiuix -> Modifier.background(MiuixTheme.colorScheme.background)
                    else -> Modifier.background(bgBrush)
                }
            )
            .testTag("library_screen")
    ) {
        ContextualSelectionTopBarHost(scopeSongs = uiState.songs) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .miuixTopBarChrome()
                    .padding(start = 16.dp, end = 10.dp, top = 10.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Library",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${uiState.allSongsCount} tracks • ${uiState.albums.size} albums",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenFolderBrowser,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("library_folders_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FolderOpen,
                            contentDescription = "Browse folders",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(
                        onClick = {
                            if (uiState.hasAudioPermission) onSyncClick() else onRequestPermissionClick()
                        },
                        enabled = !uiState.isSyncing,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("library_sync_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sync,
                            contentDescription = "Sync device music",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("library_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        if (uiState.isSyncing) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExpressiveLoadingIndicator(size = 42.dp)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Refreshing music...",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(if (isMiuix) 14.dp else 24.dp),
            color = if (isMiuix) MiuixTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
            border = if (isMiuix) BorderStroke(0.5.dp, MiuixTheme.colorScheme.dividerLine.copy(alpha = 0.6f)) else null,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp)
                .height(48.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (uiState.searchQuery.isEmpty()) {
                        Text(
                            text = "Search songs, artists, albums...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("library_search_input")
                    )
                }
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        ExpressiveConnectedButtonGroup(
            items = LibraryTab.entries,
            selectedItem = selectedTab,
            labelProvider = { it.label },
            onSelect = { selectedTab = it },
            testTagProvider = { tab -> "library_tab_${tab.name.lowercase()}" },
            unselectedContainerColor = extendedColors.pillTabInactiveBg,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        )

        val libraryPullState = rememberPullToRefreshState()
        PullToRefreshBox(
            isRefreshing = uiState.isSyncing,
            onRefresh = {
                if (uiState.hasAudioPermission) onSyncClick() else onRequestPermissionClick()
            },
            state = libraryPullState,
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    state = libraryPullState,
                    isRefreshing = uiState.isSyncing,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            },
            modifier = Modifier.weight(1f)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedTab) {
                    LibraryTab.SONGS -> {
                        SongsListContent(
                            uiState = uiState,
                            playbackState = playbackState,
                            bottomContentPadding = bottomContentPadding,
                            onSelectSortOrder = onSelectSortOrder,
                            onSyncClick = onSyncClick,
                            onRequestPermissionClick = onRequestPermissionClick,
                            onImportFilesClick = onImportFilesClick,
                            onImportFolderClick = onImportFolderClick,
                            onSongClick = onSongClick,
                            onShuffleAll = onShuffleAll,
                            onPlayAll = onPlayAll,
                            onPlayNext = onPlayNext,
                            onAddToQueue = onAddToQueue,
                            onToggleFavorite = onToggleFavorite,
                            onAddToPlaylist = onAddToPlaylist,
                            onEditTrackInfo = onEditTrackInfo,
                            listState = songsListState
                        )
                    }

                    LibraryTab.ALBUMS -> {
                        val filteredAlbums = remember(uiState.albums, uiState.searchQuery) {
                            val q = uiState.searchQuery.trim()
                            if (q.isEmpty()) uiState.albums
                            else uiState.albums.filter {
                                it.title.contains(q, ignoreCase = true) ||
                                    it.artist.contains(q, ignoreCase = true)
                            }
                        }
                        AlbumsGridContent(
                            albums = filteredAlbums,
                            bottomContentPadding = bottomContentPadding,
                            onAlbumClick = onOpenAlbum,
                            gridState = albumsGridState
                        )
                    }

                    LibraryTab.ARTIST -> {
                        val filteredArtists = remember(uiState.artists, uiState.searchQuery) {
                            val q = uiState.searchQuery.trim()
                            if (q.isEmpty()) uiState.artists
                            else uiState.artists.filter {
                                it.artistName.contains(q, ignoreCase = true)
                            }
                        }
                        ArtistsListContent(
                            artists = filteredArtists,
                            bottomContentPadding = bottomContentPadding,
                            onArtistClick = onOpenArtist,
                            listState = artistsListState
                        )
                    }

                    LibraryTab.PLAYLISTS -> {
                        PlaylistsTabPanel(
                            uiState = uiState,
                            customSmartPlaylists = customSmartPlaylists,
                            bottomContentPadding = bottomContentPadding,
                            onCreatePlaylistClick = { showCreatePlaylistDialog = true },
                            onCreateSmartPlaylistClick = onCreateSmartPlaylist,
                            onImportM3uClick = onImportM3uPlaylist,
                            onOpenSmartCollection = onOpenSmartCollection,
                            onOpenSmartPlaylist = onOpenSmartPlaylist,
                            onOpenPlaylist = onOpenPlaylist,
                            listState = playlistsListState
                        )
                    }
                }
            }
        }
    }

    if (showCreatePlaylistDialog) {
        PlaylistNameDialog(
            title = "New playlist",
            initialValue = "",
            confirmLabel = "Create",
            onConfirm = { name ->
                onCreatePlaylist(name)
                showCreatePlaylistDialog = false
            },
            onDismiss = { showCreatePlaylistDialog = false }
        )
    }
}

@Composable
private fun PlaylistsTabPanel(
    uiState: MusicLibraryUiState,
    customSmartPlaylists: List<com.example.data.smart.SmartPlaylistDefinition>,
    bottomContentPadding: Dp,
    onCreatePlaylistClick: () -> Unit,
    onCreateSmartPlaylistClick: () -> Unit,
    onImportM3uClick: () -> Unit,
    onOpenSmartCollection: (SmartCollectionType) -> Unit,
    onOpenSmartPlaylist: (com.example.data.smart.SmartPlaylistDefinition) -> Unit,
    onOpenPlaylist: (PlaylistSummary) -> Unit,
    listState: LazyListState = rememberLazyListState()
) {
    val allSmartPlaylists = remember(customSmartPlaylists) {
        com.example.data.smart.SmartPlaylistDefinition.BUILT_IN_PRESETS + customSmartPlaylists
    }
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .miuixScrollEndHaptic()
            .testTag("playlists_panel"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 10.dp,
            bottom = bottomContentPadding + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "smart_collections") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Collections", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SmartCollectionTile(
                        title = "Favorites",
                        subtitle = "${uiState.favoriteSongs.size}",
                        icon = Icons.Rounded.Favorite,
                        onClick = { onOpenSmartCollection(SmartCollectionType.FAVORITES) },
                        modifier = Modifier.weight(1f)
                    )
                    SmartCollectionTile(
                        title = "Recent",
                        subtitle = "Added",
                        icon = Icons.Rounded.Schedule,
                        onClick = { onOpenSmartCollection(SmartCollectionType.RECENTLY_ADDED) },
                        modifier = Modifier.weight(1f)
                    )
                    SmartCollectionTile(
                        title = "Top Plays",
                        subtitle = "History",
                        icon = Icons.Rounded.History,
                        onClick = { onOpenSmartCollection(SmartCollectionType.MOST_PLAYED) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item(key = "smart_dynamic_playlists") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Smart", style = MaterialTheme.typography.titleMedium)
                    TextButton(
                        onClick = onCreateSmartPlaylistClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("create_smart_playlist_button")
                    ) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("New Smart")
                    }
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("smart_playlists_row")
                ) {
                    items(
                        items = allSmartPlaylists,
                        key = { "smart_${it.id}_${it.name}" }
                    ) { def ->
                        val count = remember(uiState.allSongs, def) {
                            com.example.data.smart.SmartPlaylistEvaluator.evaluate(def, uiState.allSongs).size
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                            modifier = Modifier
                                .widthIn(min = 140.dp, max = 180.dp)
                                .clickable { onOpenSmartPlaylist(def) }
                                .testTag("smart_playlist_card_${def.name.lowercase().replace(' ', '_')}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = def.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "$count track${if (count == 1) "" else "s"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "playlists_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Playlists", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onImportM3uClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("import_m3u_button")
                    ) {
                        Text("Import .m3u")
                    }
                    FilledTonalButton(
                        onClick = onCreatePlaylistClick,
                        modifier = Modifier.testTag("create_playlist_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("New")
                    }
                }
            }
        }

        if (uiState.playlists.isEmpty()) {
            item(key = "empty_playlists") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No custom playlists yet. Create one to group your favorite tracks.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(
                items = uiState.playlists,
                key = { "playlist_${it.id}" },
                contentType = { "playlist_row" }
            ) { playlist ->
                val isMiuix = LocalIsMiuixUi.current
                val cardShape = RoundedCornerShape(if (isMiuix) 14.dp else 18.dp)
                Surface(
                    shape = cardShape,
                    color = if (isMiuix) MiuixTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = if (isMiuix) BorderStroke(0.5.dp, MiuixTheme.colorScheme.dividerLine.copy(alpha = 0.55f)) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .clickable { onOpenPlaylist(playlist) }
                        .minimumInteractiveComponentSize()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AlbumArtwork(
                            artUri = playlist.artUri,
                            contentDescription = playlist.name,
                            shape = RoundedCornerShape(12.dp),
                            iconSize = 24.dp,
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(playlist.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${playlist.songCount} ${if (playlist.songCount == 1) "track" else "tracks"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Rounded.QueueMusic,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartCollectionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val isMiuix = LocalIsMiuixUi.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = when {
            isMiuix -> 14.dp
            pressed -> 26.dp
            else -> 20.dp
        },
        animationSpec = ExpressiveMotion.snappySpatialSpec(reducedMotion),
        label = "collectionTileCorner"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = ExpressiveMotion.snappySpatialSpec(reducedMotion),
        label = "collectionTileScale"
    )
    val shape = RoundedCornerShape(corner)

    Surface(
        shape = shape,
        color = if (isMiuix) MiuixTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = if (isMiuix) BorderStroke(0.5.dp, MiuixTheme.colorScheme.dividerLine.copy(alpha = 0.55f)) else null,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .minimumInteractiveComponentSize()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun CollectionSongsDetailScreen(
    title: String,
    songs: List<SongEntity>,
    playbackState: PlaybackUiState,
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onPlayAll: (List<SongEntity>) -> Unit,
    onShuffleAll: (List<SongEntity>) -> Unit,
    onSongClick: (SongEntity, List<SongEntity>) -> Unit,
    onPlayNext: (SongEntity) -> Unit,
    onAddToQueue: (SongEntity) -> Unit,
    onToggleFavorite: (SongEntity) -> Unit,
    onAddToPlaylist: (SongEntity) -> Unit,
    onEditTrackInfo: ((SongEntity) -> Unit)? = null,
    canModifyPlaylist: Boolean = false,
    onRenamePlaylist: ((String) -> Unit)? = null,
    onDeletePlaylist: (() -> Unit)? = null,
    onRemoveFromPlaylist: ((SongEntity) -> Unit)? = null
) {
    var showRenameDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        ContextualSelectionTopBarHost(scopeSongs = songs) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (canModifyPlaylist && onRenamePlaylist != null) {
                    IconButton(onClick = { showRenameDialog = true }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Rename playlist")
                    }
                }
                if (canModifyPlaylist && onDeletePlaylist != null) {
                    IconButton(onClick = onDeletePlaylist) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete playlist")
                    }
                }
            }
        }

        if (songs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = bottomContentPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No tracks in $title yet",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            val collectionListState = rememberLazyListState()
            LazyColumn(
                state = collectionListState,
                modifier = Modifier
                    .fillMaxSize()
                    .miuixScrollEndHaptic(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = bottomContentPadding + 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "collection_actions") {
                    val isMiuix = LocalIsMiuixUi.current
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(if (isMiuix) 8.dp else 6.dp)
                    ) {
                        Button(
                            onClick = { onShuffleAll(songs) },
                            shape = if (isMiuix) {
                                RoundedCornerShape(14.dp)
                            } else {
                                RoundedCornerShape(
                                    topStart = 24.dp,
                                    bottomStart = 24.dp,
                                    topEnd = 8.dp,
                                    bottomEnd = 8.dp
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Shuffle")
                        }
                        FilledTonalButton(
                            onClick = { onPlayAll(songs) },
                            shape = if (isMiuix) {
                                RoundedCornerShape(14.dp)
                            } else {
                                RoundedCornerShape(
                                    topStart = 8.dp,
                                    bottomStart = 8.dp,
                                    topEnd = 24.dp,
                                    bottomEnd = 24.dp
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Play all")
                        }
                    }
                }

                items(
                    items = songs,
                    key = { it.id },
                    contentType = { "song" }
                ) { song ->
                    val isCurrent = playbackState.currentSong?.id == song.id
                    SongListItem(
                        song = song,
                        isPlayingCurrent = isCurrent,
                        isActivelyPlaying = isCurrent && playbackState.isPlaying,
                        onClick = { onSongClick(song, songs) },
                        onPlayNext = { onPlayNext(song) },
                        onAddToQueue = { onAddToQueue(song) },
                        onToggleFavorite = { onToggleFavorite(song) },
                        onAddToPlaylist = { onAddToPlaylist(song) },
                        extraMenuActionLabel = if (onRemoveFromPlaylist != null) "Remove from playlist" else null,
                        onExtraMenuAction = onRemoveFromPlaylist?.let { fn -> { fn(song) } },
                        onEditTrackInfo = onEditTrackInfo
                    )
                }
            }
        }
    }

    if (showRenameDialog && onRenamePlaylist != null) {
        PlaylistNameDialog(
            title = "Rename playlist",
            initialValue = title,
            confirmLabel = "Save",
            onConfirm = { newName ->
                onRenamePlaylist(newName)
                showRenameDialog = false
            },
            onDismiss = { showRenameDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EchoXSettingsSheet(
    uiState: MusicLibraryUiState,
    cachedLyricsCount: Int,
    onDismiss: () -> Unit,
    onSyncMusic: () -> Unit,
    onRequestPermission: () -> Unit,
    onImportFiles: () -> Unit,
    onImportFolder: () -> Unit,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onAlbumArtThemeChange: (Boolean) -> Unit = {},
    onNowPlayingLookChange: (NowPlayingLook) -> Unit = {},
    onMiniPlayerStyleChange: (MiniPlayerStyle) -> Unit = {},
    onNavigationStyleChange: (NavigationStyle) -> Unit = {},
    onHomeStyleChange: (HomeStyle) -> Unit = {},
    onSaveHomeUserName: (String) -> Unit = {},
    onPickHomeAvatar: () -> Unit = {},
    onClearHomeAvatar: () -> Unit = {},
    onPickHomeBanner: () -> Unit = {},
    onClearHomeBanner: () -> Unit = {},
    onHomeBannerBlurChange: (Boolean) -> Unit = {},
    onHomeBannerBlurRadiusChange: (Float) -> Unit = {},
    onHomeBannerDimChange: (Float) -> Unit = {},
    onAlbumArtScaleChange: (Float) -> Unit = {},
    onControlsPlacementChange: (NowPlayingControlsPlacement) -> Unit = {},
    onControlsAlignmentChange: (NowPlayingControlsAlignment) -> Unit = {},
    onButtonOrderChange: (NowPlayingButtonOrder) -> Unit = {},
    onControlsAlphaChange: (Float) -> Unit = {},
    onLyricsPlacementChange: (NowPlayingLyricsPlacement) -> Unit = {},
    onLyricsAlignmentChange: (NowPlayingControlsAlignment) -> Unit = {},
    onArtCornerRadiusDpChange: (Float) -> Unit = {},
    onShowArtShadowChange: (Boolean) -> Unit = {},
    onTitleAlignmentChange: (NowPlayingControlsAlignment) -> Unit = {},
    onShowLyricsPreviewChange: (Boolean) -> Unit = {},
    onShowBottomDockChange: (Boolean) -> Unit = {},
    onShowSeekTimesChange: (Boolean) -> Unit = {},
    onShowAmbientGlowChange: (Boolean) -> Unit = {},
    onAnimationIntensityChange: (AnimationIntensity) -> Unit = {},
    onHapticsEnabledChange: (Boolean) -> Unit = {},
    onHapticStrengthChange: (HapticStrength) -> Unit = {},
    onSeekBarStyleChange: (NowPlayingSeekBarStyle) -> Unit = {},
    onControlScaleChange: (Float) -> Unit = {},
    onCardCornerRadiusDpChange: (Float) -> Unit = {},
    onElementSpacingDpChange: (Float) -> Unit = {},
    onTitleScaleChange: (Float) -> Unit = {},
    onShowAlbumNameChange: (Boolean) -> Unit = {},
    onShowTrackBadgeChange: (Boolean) -> Unit = {},
    onShowHeaderThemeToggleChange: (Boolean) -> Unit = {},
    onNowPlayingAccentModeChange: (NowPlayingAccentMode) -> Unit = {},
    onCardStyleFullWidthSeekBarChange: (Boolean) -> Unit = {},
    onShowRemainingTimeChange: (Boolean) -> Unit = {},
    onPlayButtonShapeChange: (NowPlayingPlayButtonShape) -> Unit = {},
    onBackdropStyleChange: (NowPlayingBackdropStyle) -> Unit = {},
    onShowArtistNameChange: (Boolean) -> Unit = {},
    onShowFavoriteButtonChange: (Boolean) -> Unit = {},
    onShowSecondaryControlsChange: (Boolean) -> Unit = {},
    onShowVolumeSliderChange: (Boolean) -> Unit = {},
    onLyricsTextScaleChange: (Float) -> Unit = {},
    onPlayPauseArtZoomChange: (Boolean) -> Unit = {},
    onPickCustomBackground: () -> Unit = {},
    onClearCustomBackground: () -> Unit = {},
    onPickCustomHeaderGif: () -> Unit = {},
    onClearCustomHeaderGif: () -> Unit = {},
    onAlbumArtHorizontalAlignChange: (Float) -> Unit = {},
    onAlbumArtVerticalAlignChange: (Float) -> Unit = {},
    onCustomBackgroundBlurChange: (Boolean) -> Unit = {},
    onCustomBackgroundBlurRadiusChange: (Float) -> Unit = {},
    onCustomBackgroundDimChange: (Float) -> Unit = {},
    onCustomBackgroundCardOpacityChange: (Float) -> Unit = {},
    onCustomBackgroundApplyToNowPlayingChange: (Boolean) -> Unit = {},
    onResetPlayerLayout: () -> Unit = {},
    onRequestBackgroundUsage: () -> Unit = {},
    onOpenBatterySettings: () -> Unit = {},
    onSelectPreferredLyricsSource: (LyricsSource) -> Unit,
    onToggleAutoFetchLyrics: (Boolean) -> Unit,
    onClearLyricsCache: () -> Unit,
    onBackupSettings: () -> Unit = {},
    onRestoreSettings: () -> Unit = {},
    onPinHomeWidget: () -> Unit = {},
    onPinControlsWidget: () -> Unit = {},
    onPinLyricsWidget: () -> Unit = {},
    onMiuixUiEnabledChange: (Boolean) -> Unit = {},
    onOpenEqualizer: () -> Unit = {},
    onOpenHomeLayout: () -> Unit = {},
    onShakeToShuffleEnabledChange: (Boolean) -> Unit = {},
    onShakeToShuffleSensitivityChange: (Float) -> Unit = {},
    onUpdatePlayerSettings: ((NowPlayingLook, (NowPlayingLookSettings) -> NowPlayingLookSettings) -> Unit)? = null,
    onResetPlayerSettings: ((NowPlayingLook) -> Unit)? = null,
    onCopyPlayerSettings: ((NowPlayingLook, NowPlayingLook) -> Unit)? = null,
    onOpenHiddenFolders: () -> Unit = {},
    onOpenLyricsManager: () -> Unit = {},
    onTogglePreferLocalLyrics: (Boolean) -> Unit = {},
    onImportM3uPlaylist: () -> Unit = {},
    onReplayFirstTimeSetup: () -> Unit = {},
    onOpenMiuixThemeSettings: () -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val echoXHaptics = LocalEchoXHaptics.current
    val previewContextView = androidx.compose.ui.platform.LocalView.current
    val isMiuix = LocalIsMiuixUi.current
    val albumArtThemeAllowed = !uiState.miuixUiEnabled
    val navStyleAllowed = !uiState.miuixUiEnabled
    var showLayoutPickerDialog by remember { mutableStateOf(false) }
    var showHomeProfileDialog by remember { mutableStateOf(false) }
    var showCopyPlayerDialog by remember { mutableStateOf(false) }
    var editingPlayerLook by rememberSaveable { mutableStateOf(uiState.nowPlayingLook) }
    LaunchedEffect(uiState.nowPlayingLook) {
        editingPlayerLook = uiState.nowPlayingLook
    }
    val editingSettings = uiState.settingsFor(editingPlayerLook)
    val updateEditingPlayer: ((NowPlayingLookSettings) -> NowPlayingLookSettings) -> Unit = { transform ->
        if (onUpdatePlayerSettings != null) {
            onUpdatePlayerSettings(editingPlayerLook, transform)
        } else {
            val current = editingSettings
            val updated = transform(current)
            if (updated.albumArtScale != current.albumArtScale) onAlbumArtScaleChange(updated.albumArtScale)
            if (updated.albumArtHorizontalAlign != current.albumArtHorizontalAlign) onAlbumArtHorizontalAlignChange(updated.albumArtHorizontalAlign)
            if (updated.albumArtVerticalAlign != current.albumArtVerticalAlign) onAlbumArtVerticalAlignChange(updated.albumArtVerticalAlign)
            if (updated.controlsPlacement != current.controlsPlacement) onControlsPlacementChange(updated.controlsPlacement)
            if (updated.controlsAlignment != current.controlsAlignment) onControlsAlignmentChange(updated.controlsAlignment)
            if (updated.buttonOrder != current.buttonOrder) onButtonOrderChange(updated.buttonOrder)
            if (updated.controlsAlpha != current.controlsAlpha) onControlsAlphaChange(updated.controlsAlpha)
            if (updated.lyricsPlacement != current.lyricsPlacement) onLyricsPlacementChange(updated.lyricsPlacement)
            if (updated.lyricsAlignment != current.lyricsAlignment) onLyricsAlignmentChange(updated.lyricsAlignment)
            if (updated.artCornerRadiusDp != current.artCornerRadiusDp) onArtCornerRadiusDpChange(updated.artCornerRadiusDp)
            if (updated.showArtShadow != current.showArtShadow) onShowArtShadowChange(updated.showArtShadow)
            if (updated.titleAlignment != current.titleAlignment) onTitleAlignmentChange(updated.titleAlignment)
            if (updated.showLyricsPreview != current.showLyricsPreview) onShowLyricsPreviewChange(updated.showLyricsPreview)
            if (updated.showBottomDock != current.showBottomDock) onShowBottomDockChange(updated.showBottomDock)
            if (updated.showSeekTimes != current.showSeekTimes) onShowSeekTimesChange(updated.showSeekTimes)
            if (updated.showAmbientGlow != current.showAmbientGlow) onShowAmbientGlowChange(updated.showAmbientGlow)
            if (updated.seekBarStyle != current.seekBarStyle) onSeekBarStyleChange(updated.seekBarStyle)
            if (updated.controlScale != current.controlScale) onControlScaleChange(updated.controlScale)
            if (updated.cardCornerRadiusDp != current.cardCornerRadiusDp) onCardCornerRadiusDpChange(updated.cardCornerRadiusDp)
            if (updated.elementSpacingDp != current.elementSpacingDp) onElementSpacingDpChange(updated.elementSpacingDp)
            if (updated.titleScale != current.titleScale) onTitleScaleChange(updated.titleScale)
            if (updated.showAlbumName != current.showAlbumName) onShowAlbumNameChange(updated.showAlbumName)
            if (updated.showTrackBadge != current.showTrackBadge) onShowTrackBadgeChange(updated.showTrackBadge)
            if (updated.showHeaderThemeToggle != current.showHeaderThemeToggle) onShowHeaderThemeToggleChange(updated.showHeaderThemeToggle)
            if (updated.nowPlayingAccentMode != current.nowPlayingAccentMode) onNowPlayingAccentModeChange(updated.nowPlayingAccentMode)
            if (updated.cardStyleFullWidthSeekBar != current.cardStyleFullWidthSeekBar) onCardStyleFullWidthSeekBarChange(updated.cardStyleFullWidthSeekBar)
            if (updated.showRemainingTime != current.showRemainingTime) onShowRemainingTimeChange(updated.showRemainingTime)
            if (updated.playButtonShape != current.playButtonShape) onPlayButtonShapeChange(updated.playButtonShape)
            if (updated.backdropStyle != current.backdropStyle) onBackdropStyleChange(updated.backdropStyle)
            if (updated.showArtistName != current.showArtistName) onShowArtistNameChange(updated.showArtistName)
            if (updated.showFavoriteButton != current.showFavoriteButton) onShowFavoriteButtonChange(updated.showFavoriteButton)
            if (updated.showSecondaryControls != current.showSecondaryControls) onShowSecondaryControlsChange(updated.showSecondaryControls)
            if (updated.showVolumeSlider != current.showVolumeSlider) onShowVolumeSliderChange(updated.showVolumeSlider)
            if (updated.lyricsTextScale != current.lyricsTextScale) onLyricsTextScaleChange(updated.lyricsTextScale)
            if (updated.playPauseArtZoom != current.playPauseArtZoom) onPlayPauseArtZoomChange(updated.playPauseArtZoom)
        }
    }
    val resetEditingPlayer: () -> Unit = {
        if (onResetPlayerSettings != null) {
            onResetPlayerSettings(editingPlayerLook)
        } else {
            onResetPlayerLayout()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (isMiuix) MiuixTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .miuixScrollEndHaptic()
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp)
                .testTag("echox_settings_sheet"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "BitFlow Settings",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            if (uiState.miuixUiEnabled) {
                val paletteLabel = miuixPaletteStyleFor(uiState.miuixPaletteStyle).name
                val barSummary = "${uiState.miuixTopBarStyle.label} TopBar • ${uiState.miuixNavBarStyle.label} NavBar"
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    onClick = onOpenMiuixThemeSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .miuixCardChrome(cornerRadius = 18.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("settings_open_miuix_theme_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Theme Settings",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$paletteLabel • $barSummary",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Open Miuix Theme Settings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Appearance, Theme, Album Art Theme, Now Playing Look & Miuix UI Switch
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Appearance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }

                ExpressiveConnectedButtonGroup(
                    items = AppThemeMode.entries,
                    selectedItem = uiState.themeMode,
                    labelProvider = { it.label },
                    onSelect = onThemeModeChange,
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurface
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Dynamic Color", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "Adapt palette from wallpaper (off uses default colors)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = uiState.dynamicColor,
                            onCheckedChange = onDynamicColorChange,
                            modifier = Modifier.testTag("settings_dynamic_color_switch")
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { alpha = if (albumArtThemeAllowed) 1f else 0.45f },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Album Art Theme", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            if (albumArtThemeAllowed) {
                                "Tint app theme from playing song's album art"
                            } else {
                                "Managed by Monet palettes while Miuix UI is active"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = uiState.albumArtTheme,
                        enabled = albumArtThemeAllowed,
                        onCheckedChange = onAlbumArtThemeChange,
                        modifier = Modifier.testTag("settings_album_art_theme_switch")
                    )
                }

                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Now Playing Look",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (uiState.miuixUiEnabled) {
                        Text(
                            text = "Expressive looks unlocked",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                ExpressiveLookSelectorGrid(
                    selectedLook = uiState.nowPlayingLook,
                    onSelect = onNowPlayingLookChange,
                    enabled = true,
                    testTagProvider = { look -> "settings_np_look_${look.name.lowercase()}" },
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurface
                )
                FilledTonalButton(
                    onClick = {
                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                        showLayoutPickerDialog = true
                    },
                    enabled = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_open_layout_picker")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ViewCarousel,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Preview all ${NowPlayingLook.entries.size} player looks",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mini Player Style",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MiniPlayerStyle.entries.chunked(2).forEach { rowItems ->
                        ExpressiveConnectedButtonGroup(
                            items = rowItems,
                            selectedItem = uiState.miniPlayerStyle,
                            labelProvider = { it.label },
                            onSelect = onMiniPlayerStyleChange,
                            enabled = true,
                            testTagProvider = { style -> "settings_mini_player_style_${style.name.lowercase()}" },
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                            unselectedContentColor = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Navigation Style",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface.copy(
                            alpha = if (navStyleAllowed) 1f else 0.45f
                        )
                    )
                    if (!navStyleAllowed) {
                        Text(
                            text = "Using Miuix Floating Pill",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                ExpressiveConnectedButtonGroup(
                    items = NavigationStyle.entries,
                    selectedItem = uiState.navigationStyle,
                    labelProvider = { it.label },
                    onSelect = onNavigationStyleChange,
                    enabled = navStyleAllowed,
                    testTagProvider = { style -> "settings_navigation_style_${style.name.lowercase()}" },
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurface
                )

                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Home Style",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                ExpressiveConnectedButtonGroup(
                    items = HomeStyle.entries,
                    selectedItem = uiState.homeStyle,
                    labelProvider = { it.label },
                    onSelect = onHomeStyleChange,
                    enabled = true,
                    testTagProvider = { style -> "settings_home_style_${style.name.lowercase()}" },
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurface
                )

                Surface(
                    shape = RoundedCornerShape(if (isMiuix) 16.dp else 18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        width = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    ),
                    onClick = onOpenHomeLayout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_home_layout_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DashboardCustomize,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Home Layout & Sections",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Reorder, show, or hide sections on Home",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Quick action: 12-Band Equalizer
                Surface(
                    shape = RoundedCornerShape(if (isMiuix) 16.dp else 18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    onClick = onOpenEqualizer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_open_eq_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Equalizer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "12-Band Equalizer",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = if (uiState.eqEnabled) uiState.eqPreset else "Bypassed",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                            )
                        }
                    }
                }

                // Hybrid Miuix UI (HyperOS) toggle
                Surface(
                    shape = RoundedCornerShape(if (isMiuix) 16.dp else 18.dp),
                    color = if (isMiuix) MiuixTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        width = if (uiState.miuixUiEnabled) 1.dp else 0.5.dp,
                        color = if (uiState.miuixUiEnabled) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .miuixCardChrome(cornerRadius = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = "Miuix UI (HyperOS)",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Hybrid HyperOS glass chrome, squircles & Monet palettes with all Expressive player looks",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = uiState.miuixUiEnabled,
                            onCheckedChange = onMiuixUiEnabledChange,
                            modifier = Modifier.testTag("settings_miuix_ui_switch")
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Custom Background Photo (Full-bleed behind app UI with Sharp / Blur settings)
            val context = LocalContext.current
            val hasCustomBg = !uiState.customBackgroundUri.isNullOrBlank()
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Custom Background", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                Text(
                    text = "Set your own photo behind the app with frosted glass cards. Uses Android Photo Picker with no storage permission.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (hasCustomBg) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .testTag("settings_custom_bg_preview")
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            val blurMod = if (uiState.customBackgroundBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                Modifier.blur(
                                    radius = (uiState.customBackgroundBlurRadius * 0.5f).coerceIn(2f, 16f).dp,
                                    edgeTreatment = BlurredEdgeTreatment.Rectangle
                                )
                            } else Modifier
                            AsyncImage(
                                model = remember(context, uiState.customBackgroundUri) {
                                    ImageRequest.Builder(context)
                                        .data(uiState.customBackgroundUri)
                                        .crossfade(180)
                                        .build()
                                },
                                contentDescription = "Selected custom background preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().then(blurMod)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = uiState.customBackgroundDim.coerceIn(0f, 0.85f) * 0.65f))
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.56f),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = if (uiState.customBackgroundBlur) "Blurred" else "Original (Sharp)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onPickCustomBackground,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("settings_pick_background_button")
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (hasCustomBg) "Change Photo" else "Choose Photo")
                    }
                    if (hasCustomBg) {
                        OutlinedButton(
                            onClick = onClearCustomBackground,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("settings_clear_background_button")
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Remove")
                        }
                    }
                }

                // Separate setting 1: Blur the chosen photo
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Blur background photo", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Softly blur the chosen photo for calmer readability",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = uiState.customBackgroundBlur,
                        onCheckedChange = { enabled -> onCustomBackgroundBlurChange(enabled) },
                        modifier = Modifier.testTag("settings_bg_blur_switch")
                    )
                }

                // Separate setting 2: Keep the chosen photo as it is (sharp / original)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Keep photo as it is (sharp)", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Display the selected photo unblurred with full crispness",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = !uiState.customBackgroundBlur,
                        onCheckedChange = { keepOriginal -> onCustomBackgroundBlurChange(!keepOriginal) },
                        modifier = Modifier.testTag("settings_bg_original_switch")
                    )
                }

                if (uiState.customBackgroundBlur) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Blur Strength", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "${uiState.customBackgroundBlurRadius.roundToInt()} dp",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = uiState.customBackgroundBlurRadius.coerceIn(4f, 32f),
                            onValueChange = { raw ->
                                val snapped = (raw / 2f).roundToInt() * 2f
                                onCustomBackgroundBlurRadiusChange(snapped.coerceIn(4f, 32f))
                            },
                            valueRange = 4f..32f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_bg_blur_radius_slider")
                        )
                    }
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Background Dim", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "${(uiState.customBackgroundDim.coerceIn(0f, 0.85f) * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = uiState.customBackgroundDim.coerceIn(0f, 0.85f),
                        onValueChange = { raw ->
                            val stepped = ((raw * 20f).roundToInt() / 20f).coerceIn(0f, 0.85f)
                            onCustomBackgroundDimChange(stepped)
                        },
                        valueRange = 0f..0.85f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_bg_dim_slider")
                    )
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Glass Card Opacity", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "${(uiState.customBackgroundCardOpacity.coerceIn(0.15f, 0.95f) * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = uiState.customBackgroundCardOpacity.coerceIn(0.15f, 0.95f),
                        onValueChange = { raw ->
                            val stepped = ((raw * 20f).roundToInt() / 20f).coerceIn(0.15f, 0.95f)
                            onCustomBackgroundCardOpacityChange(stepped)
                        },
                        valueRange = 0.15f..0.95f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_bg_card_opacity_slider")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Apply to Now Playing", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Show the custom background behind the player screen too",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = uiState.customBackgroundApplyToNowPlaying,
                        onCheckedChange = onCustomBackgroundApplyToNowPlayingChange,
                        modifier = Modifier.testTag("settings_bg_apply_np_switch")
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                val hasCustomHeaderGif = !uiState.customHeaderGifUri.isNullOrBlank()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Custom Header GIF", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        text = "Replace the animated mascot GIF on the Home header with your own GIF using Android Photo Picker.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (hasCustomHeaderGif) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .size(width = 88.dp, height = 64.dp)
                                .testTag("settings_header_gif_preview")
                        ) {
                            AsyncImage(
                                model = remember(context, uiState.customHeaderGifUri) {
                                    ImageRequest.Builder(context)
                                        .data(uiState.customHeaderGifUri)
                                        .apply {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                                decoderFactory(coil.decode.ImageDecoderDecoder.Factory())
                                            } else {
                                                decoderFactory(coil.decode.GifDecoder.Factory())
                                            }
                                            repeatCount(-1)
                                        }
                                        .build()
                                },
                                contentDescription = "Selected custom header GIF",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onPickCustomHeaderGif,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("settings_pick_header_gif_button")
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (hasCustomHeaderGif) "Change GIF" else "Choose GIF")
                        }
                        if (hasCustomHeaderGif) {
                            OutlinedButton(
                                onClick = onClearCustomHeaderGif,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("settings_clear_header_gif_button")
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Default")
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                val hasCustomHomeBanner = !uiState.homeCustomBannerUri.isNullOrBlank()
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Home Banner & Profile", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        text = "Personalize the welcome name (${uiState.homeUserName.ifBlank { "Username" }}), circular avatar, and welcome banner blur & dim.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HomeBannerAppearanceControls(
                        customBannerUri = uiState.homeCustomBannerUri,
                        bannerBlur = uiState.homeBannerBlur,
                        bannerBlurRadius = uiState.homeBannerBlurRadius,
                        bannerDim = uiState.homeBannerDim,
                        onBannerBlurChange = onHomeBannerBlurChange,
                        onBannerBlurRadiusChange = onHomeBannerBlurRadiusChange,
                        onBannerDimChange = onHomeBannerDimChange,
                        tagPrefix = "settings_home_banner",
                        showPreview = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onPickHomeBanner,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("settings_pick_home_banner_button")
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (hasCustomHomeBanner) "Change Banner" else "Custom Banner")
                        }
                        if (hasCustomHomeBanner) {
                            OutlinedButton(
                                onClick = onClearHomeBanner,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("settings_clear_home_banner_button")
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Default")
                            }
                        }
                    }

                    FilledTonalButton(
                        onClick = { showHomeProfileDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("settings_edit_home_profile_button")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Edit Display Name & Avatar")
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Player Layout & Controls (works across Miuix Hybrid and M3 Expressive themes)
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("Now Playing Layout", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            val editingStatus = if (editingPlayerLook == uiState.nowPlayingLook) {
                                "Editing ${editingPlayerLook.label} (Active)"
                            } else {
                                "Editing ${editingPlayerLook.label}"
                            }
                            Text(
                                text = editingStatus,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("settings_editing_player_status")
                            )
                        }
                    }
                    PlayerProfileQuickActionsRow(
                        onCopyToClick = { showCopyPlayerDialog = true },
                        onResetClick = resetEditingPlayer,
                        enabled = true
                    )
                }

                PlayerProfileSelectorRow(
                    selectedLook = editingPlayerLook,
                    activeLook = uiState.nowPlayingLook,
                    onSelectLook = { editingPlayerLook = it },
                    enabled = true,
                    testTagPrefix = "settings"
                )

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Album Art Size", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "${(editingSettings.albumArtScale.coerceIn(0.55f, 1.50f) * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = editingSettings.albumArtScale.coerceIn(0.55f, 1.50f),
                        enabled = true,
                        onValueChange = { raw ->
                            val stepped = ((raw * 20f).roundToInt() / 20f).coerceIn(0.55f, 1.50f)
                            updateEditingPlayer { it.copy(albumArtScale = stepped) }
                        },
                        valueRange = 0.55f..1.50f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_art_size_slider")
                    )
                }

                Text("Controls Position", style = MaterialTheme.typography.bodyMedium)
                ExpressiveConnectedButtonGroup(
                    items = NowPlayingControlsPlacement.entries,
                    selectedItem = editingSettings.controlsPlacement,
                    labelProvider = { it.label },
                    onSelect = { v -> updateEditingPlayer { it.copy(controlsPlacement = v) } },
                    enabled = true,
                    testTagProvider = { "settings_placement_${it.name.lowercase()}" },
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurface
                )

                Text("Controls Alignment", style = MaterialTheme.typography.bodyMedium)
                ExpressiveConnectedButtonGroup(
                    items = NowPlayingControlsAlignment.entries,
                    selectedItem = editingSettings.controlsAlignment,
                    labelProvider = { it.label },
                    onSelect = { v -> updateEditingPlayer { it.copy(controlsAlignment = v) } },
                    enabled = true,
                    testTagProvider = { "settings_align_${it.name.lowercase()}" },
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurface
                )

                Text("Button Order", style = MaterialTheme.typography.bodyMedium)
                ExpressiveConnectedButtonGroup(
                    items = NowPlayingButtonOrder.entries,
                    selectedItem = editingSettings.buttonOrder,
                    labelProvider = {
                        when (it) {
                            NowPlayingButtonOrder.PREV_PLAY_NEXT -> "Prev | Play | Next"
                            NowPlayingButtonOrder.PLAY_PREV_NEXT -> "Play | Prev | Next"
                            NowPlayingButtonOrder.NEXT_PLAY_PREV -> "Next | Play | Prev"
                        }
                    },
                    onSelect = { v -> updateEditingPlayer { it.copy(buttonOrder = v) } },
                    enabled = true,
                    testTagProvider = { "settings_order_${it.name.lowercase()}" },
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurface
                )

                Text("Lyrics Preview Position", style = MaterialTheme.typography.bodyMedium)
                ExpressiveConnectedButtonGroup(
                    items = NowPlayingLyricsPlacement.entries,
                    selectedItem = editingSettings.lyricsPlacement,
                    labelProvider = { it.label },
                    onSelect = { v -> updateEditingPlayer { it.copy(lyricsPlacement = v) } },
                    enabled = true,
                    testTagProvider = { "settings_lyrics_placement_${it.name.lowercase()}" },
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurface
                )

                Text("Lyrics Preview Alignment", style = MaterialTheme.typography.bodyMedium)
                ExpressiveConnectedButtonGroup(
                    items = NowPlayingControlsAlignment.entries,
                    selectedItem = editingSettings.lyricsAlignment,
                    labelProvider = { it.label },
                    onSelect = { v -> updateEditingPlayer { it.copy(lyricsAlignment = v) } },
                    enabled = true,
                    testTagProvider = { "settings_lyrics_align_${it.name.lowercase()}" },
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurface
                )

                val transparencyPct = ((1f - editingSettings.controlsAlpha.coerceIn(0.15f, 1.0f)) * 100f).roundToInt()
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Button Transparency", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "$transparencyPct%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = 1f - editingSettings.controlsAlpha.coerceIn(0.15f, 1.0f),
                        enabled = true,
                        onValueChange = { transparency ->
                            val alpha = (1f - transparency).coerceIn(0.15f, 1.0f)
                            val stepped = ((alpha * 20f).roundToInt() / 20f).coerceIn(0.15f, 1.0f)
                            updateEditingPlayer { it.copy(controlsAlpha = stepped) }
                        },
                        valueRange = 0f..0.85f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_controls_alpha_slider")
                    )
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Control Button Size", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "${(editingSettings.controlScale.coerceIn(0.85f, 1.15f) * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = editingSettings.controlScale.coerceIn(0.85f, 1.15f),
                        enabled = true,
                        onValueChange = { raw ->
                            val stepped = ((raw * 20f).roundToInt() / 20f).coerceIn(0.85f, 1.15f)
                            updateEditingPlayer { it.copy(controlScale = stepped) }
                        },
                        valueRange = 0.85f..1.15f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_control_scale_slider")
                    )
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Artwork Corner Radius", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "${editingSettings.artCornerRadiusDp.roundToInt()} dp",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = editingSettings.artCornerRadiusDp.coerceIn(0f, 48f),
                        enabled = true,
                        onValueChange = { raw ->
                            val snapped = ((raw / 2f).roundToInt() * 2f).coerceIn(0f, 48f)
                            updateEditingPlayer { it.copy(artCornerRadiusDp = snapped) }
                        },
                        valueRange = 0f..48f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_corner_radius_slider")
                    )
                }

                Text("Title Alignment", style = MaterialTheme.typography.bodyMedium)
                ExpressiveConnectedButtonGroup(
                    items = NowPlayingControlsAlignment.entries,
                    selectedItem = editingSettings.titleAlignment,
                    labelProvider = { it.label },
                    onSelect = { v -> updateEditingPlayer { it.copy(titleAlignment = v) } },
                    enabled = true,
                    testTagProvider = { "settings_title_align_${it.name.lowercase()}" },
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurface
                )

                Text("Seek Bar Style", style = MaterialTheme.typography.bodyMedium)
                ExpressiveConnectedButtonGroup(
                    items = NowPlayingSeekBarStyle.entries,
                    selectedItem = editingSettings.seekBarStyle,
                    labelProvider = { it.label },
                    onSelect = { v -> updateEditingPlayer { it.copy(seekBarStyle = v) } },
                    enabled = true,
                    testTagProvider = { "settings_seek_style_${it.name.lowercase()}" },
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurface
                )

                Text("Color Accent Palette", style = MaterialTheme.typography.bodyMedium)
                ExpressiveConnectedButtonGroup(
                    items = NowPlayingAccentMode.entries,
                    selectedItem = editingSettings.nowPlayingAccentMode,
                    labelProvider = { it.label },
                    onSelect = { v -> updateEditingPlayer { it.copy(nowPlayingAccentMode = v) } },
                    enabled = true,
                    testTagProvider = { "settings_accent_mode_${it.name.lowercase()}" },
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurface
                )

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Card Corner Radius", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "${editingSettings.cardCornerRadiusDp.roundToInt()} dp",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = editingSettings.cardCornerRadiusDp.coerceIn(8f, 32f),
                        enabled = true,
                        onValueChange = { raw ->
                            val snapped = ((raw / 2f).roundToInt() * 2f).coerceIn(8f, 32f)
                            updateEditingPlayer { it.copy(cardCornerRadiusDp = snapped) }
                        },
                        valueRange = 8f..32f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_card_radius_slider")
                    )
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Element Spacing", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "${editingSettings.elementSpacingDp.roundToInt()} dp",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = editingSettings.elementSpacingDp.coerceIn(4f, 22f),
                        enabled = true,
                        onValueChange = { raw ->
                            val snapped = ((raw / 2f).roundToInt() * 2f).coerceIn(4f, 22f)
                            updateEditingPlayer { it.copy(elementSpacingDp = snapped) }
                        },
                        valueRange = 4f..22f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_spacing_slider")
                    )
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Title Size", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "${(editingSettings.titleScale.coerceIn(0.85f, 1.25f) * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = editingSettings.titleScale.coerceIn(0.85f, 1.25f),
                        enabled = true,
                        onValueChange = { raw ->
                            val stepped = ((raw * 20f).roundToInt() / 20f).coerceIn(0.85f, 1.25f)
                            updateEditingPlayer { it.copy(titleScale = stepped) }
                        },
                        valueRange = 0.85f..1.25f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_title_scale_slider")
                    )
                }

                SettingsSwitchRow(
                    label = "Chunky Card Progress Bar",
                    checked = editingSettings.cardStyleFullWidthSeekBar,
                    enabled = true,
                    testTag = "settings_np_card_seek_bar_switch",
                    onCheckedChange = { v -> updateEditingPlayer { it.copy(cardStyleFullWidthSeekBar = v) } }
                )
                SettingsSwitchRow(
                    label = "Show Album Name",
                    checked = editingSettings.showAlbumName,
                    enabled = true,
                    testTag = "settings_np_album_name_switch",
                    onCheckedChange = { v -> updateEditingPlayer { it.copy(showAlbumName = v) } }
                )
                SettingsSwitchRow(
                    label = "Show Format & Size Badge",
                    checked = editingSettings.showTrackBadge,
                    enabled = true,
                    testTag = "settings_np_track_badge_switch",
                    onCheckedChange = { v -> updateEditingPlayer { it.copy(showTrackBadge = v) } }
                )
                SettingsSwitchRow(
                    label = "Show Header Theme Toggle",
                    checked = editingSettings.showHeaderThemeToggle,
                    enabled = true,
                    testTag = "settings_np_header_theme_switch",
                    onCheckedChange = { v -> updateEditingPlayer { it.copy(showHeaderThemeToggle = v) } }
                )
                SettingsSwitchRow(
                    label = "Artwork Shadow",
                    checked = editingSettings.showArtShadow,
                    enabled = true,
                    testTag = "settings_np_art_shadow_switch",
                    onCheckedChange = { v -> updateEditingPlayer { it.copy(showArtShadow = v) } }
                )
                SettingsSwitchRow(
                    label = "Show Seek Timestamps",
                    checked = editingSettings.showSeekTimes,
                    enabled = true,
                    testTag = "settings_np_seek_times_switch",
                    onCheckedChange = { v -> updateEditingPlayer { it.copy(showSeekTimes = v) } }
                )
                SettingsSwitchRow(
                    label = "Show Lyrics Preview",
                    checked = editingSettings.showLyricsPreview,
                    enabled = true,
                    testTag = "settings_np_lyrics_preview_switch",
                    onCheckedChange = { v -> updateEditingPlayer { it.copy(showLyricsPreview = v) } }
                )
                SettingsSwitchRow(
                    label = "Show Bottom Action Dock",
                    checked = editingSettings.showBottomDock,
                    enabled = true,
                    testTag = "settings_np_bottom_dock_switch",
                    onCheckedChange = { v -> updateEditingPlayer { it.copy(showBottomDock = v) } }
                )
                SettingsSwitchRow(
                    label = "Show Ambient Glow",
                    checked = editingSettings.showAmbientGlow,
                    enabled = true,
                    testTag = "settings_np_ambient_glow_switch",
                    onCheckedChange = { v -> updateEditingPlayer { it.copy(showAmbientGlow = v) } }
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Per-player extended customizations (works for Miuix UI Accord & M3 Expressive themes)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Player & Accord Customizations",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Currently editing ${editingPlayerLook.label} profile",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    PlayerProfileQuickActionsRow(
                        onCopyToClick = { showCopyPlayerDialog = true },
                        onResetClick = resetEditingPlayer,
                        copyTestTag = "settings_accord_copy_player_button",
                        resetTestTag = "settings_accord_reset_player_button"
                    )
                }

                Text("Backdrop Style", style = MaterialTheme.typography.bodyMedium)
                ExpressiveConnectedButtonGroup(
                    items = NowPlayingBackdropStyle.entries,
                    selectedItem = editingSettings.backdropStyle,
                    labelProvider = { it.label },
                    onSelect = { v -> updateEditingPlayer { it.copy(backdropStyle = v) } },
                    testTagProvider = { "settings_backdrop_${it.name.lowercase()}" },
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurface
                )

                Text("Play Button Shape", style = MaterialTheme.typography.bodyMedium)
                ExpressiveConnectedButtonGroup(
                    items = NowPlayingPlayButtonShape.entries,
                    selectedItem = editingSettings.playButtonShape,
                    labelProvider = { it.label },
                    onSelect = { v -> updateEditingPlayer { it.copy(playButtonShape = v) } },
                    testTagProvider = { "settings_play_shape_${it.name.lowercase()}" },
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurface
                )

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Lyrics Text Size", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "${(editingSettings.lyricsTextScale.coerceIn(0.85f, 1.35f) * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = editingSettings.lyricsTextScale.coerceIn(0.85f, 1.35f),
                        onValueChange = { raw ->
                            val stepped = ((raw * 20f).roundToInt() / 20f).coerceIn(0.85f, 1.35f)
                            updateEditingPlayer { it.copy(lyricsTextScale = stepped) }
                        },
                        valueRange = 0.85f..1.35f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_lyrics_scale_slider")
                    )
                }

                SettingsSwitchRow(
                    label = "Show Remaining Time (-m:ss)",
                    checked = editingSettings.showRemainingTime,
                    testTag = "settings_np_remaining_time_switch",
                    onCheckedChange = { v -> updateEditingPlayer { it.copy(showRemainingTime = v) } }
                )
                SettingsSwitchRow(
                    label = "Show Artist Name",
                    checked = editingSettings.showArtistName,
                    testTag = "settings_np_artist_name_switch",
                    onCheckedChange = { v -> updateEditingPlayer { it.copy(showArtistName = v) } }
                )
                SettingsSwitchRow(
                    label = "Show Favorite Button",
                    checked = editingSettings.showFavoriteButton,
                    testTag = "settings_np_favorite_button_switch",
                    onCheckedChange = { v -> updateEditingPlayer { it.copy(showFavoriteButton = v) } }
                )
                SettingsSwitchRow(
                    label = "Show Shuffle & Repeat",
                    checked = editingSettings.showSecondaryControls,
                    testTag = "settings_np_secondary_controls_switch",
                    onCheckedChange = { v -> updateEditingPlayer { it.copy(showSecondaryControls = v) } }
                )
                SettingsSwitchRow(
                    label = "Show Accord Volume Slider",
                    checked = editingSettings.showVolumeSlider,
                    testTag = "settings_np_volume_slider_switch",
                    onCheckedChange = { v -> updateEditingPlayer { it.copy(showVolumeSlider = v) } }
                )
                SettingsSwitchRow(
                    label = "Play/Pause Artwork Zoom",
                    checked = editingSettings.playPauseArtZoom,
                    testTag = "settings_np_art_zoom_switch",
                    onCheckedChange = { v -> updateEditingPlayer { it.copy(playPauseArtZoom = v) } }
                )

                if (uiState.miuixUiEnabled) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Accord Album Art Size", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "${(editingSettings.albumArtScale.coerceIn(0.55f, 1.50f) * 100f).roundToInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = editingSettings.albumArtScale.coerceIn(0.55f, 1.50f),
                            onValueChange = { raw ->
                                val stepped = ((raw * 20f).roundToInt() / 20f).coerceIn(0.55f, 1.50f)
                                updateEditingPlayer { it.copy(albumArtScale = stepped) }
                            },
                            valueRange = 0.55f..1.50f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_miuix_art_size_slider")
                        )
                    }
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Album Art Horizontal Alignment", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = formatArtAlignLabel(editingSettings.albumArtHorizontalAlign, "Left", "Right"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = editingSettings.albumArtHorizontalAlign.coerceIn(-1f, 1f),
                            onValueChange = { raw ->
                                val stepped = ((raw * 20f).roundToInt() / 20f).coerceIn(-1f, 1f)
                                updateEditingPlayer { it.copy(albumArtHorizontalAlign = stepped) }
                            },
                            valueRange = -1f..1f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_art_h_align_slider")
                        )
                    }
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Album Art Vertical Alignment", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = formatArtAlignLabel(editingSettings.albumArtVerticalAlign, "Top", "Bottom"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = editingSettings.albumArtVerticalAlign.coerceIn(-1f, 1f),
                            onValueChange = { raw ->
                                val stepped = ((raw * 20f).roundToInt() / 20f).coerceIn(-1f, 1f)
                                updateEditingPlayer { it.copy(albumArtVerticalAlign = stepped) }
                            },
                            valueRange = -1f..1f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_art_v_align_slider")
                        )
                    }
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Accord Artwork Corner Radius", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "${editingSettings.artCornerRadiusDp.roundToInt()} dp",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = editingSettings.artCornerRadiusDp.coerceIn(0f, 48f),
                            onValueChange = { raw ->
                                val snapped = ((raw / 2f).roundToInt() * 2f).coerceIn(0f, 48f)
                                updateEditingPlayer { it.copy(artCornerRadiusDp = snapped) }
                            },
                            valueRange = 0f..48f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_miuix_art_radius_slider")
                        )
                    }
                    SettingsSwitchRow(
                        label = "Show Album Name",
                        checked = editingSettings.showAlbumName,
                        testTag = "settings_miuix_album_name_switch",
                        onCheckedChange = { v -> updateEditingPlayer { it.copy(showAlbumName = v) } }
                    )
                    SettingsSwitchRow(
                        label = "Artwork Shadow",
                        checked = editingSettings.showArtShadow,
                        testTag = "settings_miuix_art_shadow_switch",
                        onCheckedChange = { v -> updateEditingPlayer { it.copy(showArtShadow = v) } }
                    )
                    SettingsSwitchRow(
                        label = "Show Seek Timestamps",
                        checked = editingSettings.showSeekTimes,
                        testTag = "settings_miuix_seek_times_switch",
                        onCheckedChange = { v -> updateEditingPlayer { it.copy(showSeekTimes = v) } }
                    )
                    SettingsSwitchRow(
                        label = "Show Bottom Action Dock",
                        checked = editingSettings.showBottomDock,
                        testTag = "settings_miuix_bottom_dock_switch",
                        onCheckedChange = { v -> updateEditingPlayer { it.copy(showBottomDock = v) } }
                    )
                    SettingsSwitchRow(
                        label = "Show Ambient Glow",
                        checked = editingSettings.showAmbientGlow,
                        testTag = "settings_miuix_ambient_glow_switch",
                        onCheckedChange = { v -> updateEditingPlayer { it.copy(showAmbientGlow = v) } }
                    )
                    SettingsSwitchRow(
                        label = "Show Lyrics Preview",
                        checked = editingSettings.showLyricsPreview,
                        testTag = "settings_miuix_lyrics_preview_switch",
                        onCheckedChange = { v -> updateEditingPlayer { it.copy(showLyricsPreview = v) } }
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Motion & Feel (Material 3 Expressive springs, floating artwork & haptics)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Vibration,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Motion & Feel",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Animation Intensity",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Tunes how snappy or bouncy UI and player animations feel.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ExpressiveConnectedButtonGroup(
                        items = AnimationIntensity.entries,
                        selectedItem = uiState.animationIntensity,
                        labelProvider = { it.label },
                        enabled = true,
                        onSelect = { selected ->
                            echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onAnimationIntensityChange(selected)
                        },
                        testTagProvider = { "settings_animation_intensity_${it.name}" }
                    )
                }

                SettingsSwitchRow(
                    label = "Haptic Feedback",
                    checked = uiState.hapticsEnabled,
                    testTag = "settings_haptics_enabled_switch",
                    onCheckedChange = { enabled ->
                        onHapticsEnabledChange(enabled)
                        if (enabled) {
                            com.example.ui.theme.EchoXHaptics(
                                enabled = true,
                                strength = uiState.hapticStrength,
                                view = previewContextView
                            ).perform(EchoXHapticAction.PREVIEW)
                        }
                    }
                )

                if (uiState.hapticsEnabled) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Haptic Strength",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        ExpressiveConnectedButtonGroup(
                            items = HapticStrength.entries,
                            selectedItem = uiState.hapticStrength,
                            labelProvider = { it.label },
                            onSelect = { strength ->
                                onHapticStrengthChange(strength)
                                com.example.ui.theme.EchoXHaptics(
                                    enabled = true,
                                    strength = strength,
                                    view = previewContextView
                                ).perform(EchoXHapticAction.PREVIEW)
                            },
                            testTagProvider = { "settings_haptic_strength_${it.name}" }
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(if (isMiuix) 16.dp else 18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f).padding(end = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "Shake to Shuffle",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Shake your device while BitFlow is open to shuffle",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = uiState.shakeToShuffleEnabled,
                                onCheckedChange = onShakeToShuffleEnabledChange,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("settings_shake_to_shuffle_switch")
                            )
                        }
                        if (uiState.shakeToShuffleEnabled) {
                            val sensPct = (uiState.shakeToShuffleSensitivity * 100f).roundToInt()
                            val sensLabel = when {
                                uiState.shakeToShuffleSensitivity >= 0.72f -> "Gentle"
                                uiState.shakeToShuffleSensitivity <= 0.28f -> "Firm"
                                else -> "Balanced"
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Sensitivity",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "$sensLabel ($sensPct%)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Slider(
                                value = uiState.shakeToShuffleSensitivity.coerceIn(0f, 1f),
                                onValueChange = onShakeToShuffleSensitivityChange,
                                valueRange = 0f..1f,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_shake_sensitivity_slider")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Firm",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Gentle",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Library Sync & Import
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Sync, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Music Library", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = { if (uiState.hasAudioPermission) onSyncMusic() else onRequestPermission() },
                    enabled = !uiState.isSyncing,
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (uiState.isSyncing) "Syncing..." else "Sync Device Music")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onImportFolder,
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Import folder")
                    }
                    OutlinedButton(
                        onClick = onImportFiles,
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Import files")
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = onOpenHiddenFolders,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("settings_hidden_folders_button")
                    ) {
                        val hiddenCount = uiState.blacklistedFolders.size
                        Text(if (hiddenCount > 0) "Hidden Folders ($hiddenCount)" else "Hidden Folders")
                    }
                    OutlinedButton(
                        onClick = onImportM3uPlaylist,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("settings_import_m3u_button")
                    ) {
                        Text("Import .m3u")
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Background Playback & Battery
            Column(
                modifier = Modifier.testTag("settings_background_playback_section"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BatteryChargingFull,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Background Playback",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "Keep music playing smoothly with the screen off or when BitFlow is in the background.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Unrestricted Battery",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (uiState.isIgnoringBatteryOptimizations) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = if (uiState.isIgnoringBatteryOptimizations) "Allowed" else "Restricted",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (uiState.isIgnoringBatteryOptimizations) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.error
                                    }
                                )
                            }
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Playback Notifications",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = if (uiState.hasNotificationPermission) "Allowed" else "Off",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (uiState.hasNotificationPermission) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.error
                                    }
                                )
                            }
                        }
                    }
                }
                if (!uiState.isIgnoringBatteryOptimizations || !uiState.hasNotificationPermission) {
                    Button(
                        onClick = onRequestBackgroundUsage,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("settings_allow_background_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BatteryChargingFull,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Allow Background Usage")
                    }
                }
                OutlinedButton(
                    onClick = onOpenBatterySettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_open_battery_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("App Battery Settings")
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Lyrics preferences
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Lyrics, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Lyrics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Auto-fetch lyrics on playback", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Caches synced LRC and static lyrics offline",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = uiState.autoFetchLyrics,
                        onCheckedChange = onToggleAutoFetchLyrics,
                        modifier = Modifier.testTag("settings_auto_lyrics_switch")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Prefer local & embedded lyrics", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Check .lrc files and audio tags before online lookup",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = uiState.preferLocalLyrics,
                        onCheckedChange = onTogglePreferLocalLyrics,
                        modifier = Modifier.testTag("settings_prefer_local_lyrics_switch")
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LyricsSource.entries.forEach { src ->
                        FilterChip(
                            selected = uiState.preferredLyricsSource == src,
                            onClick = { onSelectPreferredLyricsSource(src) },
                            label = { Text(src.label) },
                            modifier = Modifier.testTag("settings_lyrics_${src.name.lowercase()}")
                        )
                    }
                }
                FilledTonalButton(
                    onClick = onOpenLyricsManager,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_open_lyrics_manager_button")
                ) {
                    Icon(Icons.Rounded.Lyrics, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Batch Fetch, Export .lrc & Cache Manager")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$cachedLyricsCount cached lyrics",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = onClearLyricsCache,
                        enabled = cachedLyricsCount > 0,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text("Clear lyrics cache")
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Home Screen Widget
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Widgets, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Home Screen Widget", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                Text(
                    text = "Add BitFlow home screen widgets (2×2 circular, 4×1 controls bar, or 4×1 live lyrics pill) with live album art & Monet theming.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FilledTonalButton(
                    onClick = onPinHomeWidget,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_pin_widget_button")
                ) {
                    Icon(Icons.Rounded.Widgets, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Add Circular Widget (2×2)")
                }
                OutlinedButton(
                    onClick = onPinControlsWidget,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_pin_controls_widget_button")
                ) {
                    Icon(Icons.Rounded.Widgets, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Add BitFlow Controls Bar (4×1)")
                }
                OutlinedButton(
                    onClick = onPinLyricsWidget,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_pin_lyrics_widget_button")
                ) {
                    Icon(Icons.Rounded.Widgets, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Add BitFlow Lyrics Pill (4×1)")
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Backup & Restore Settings
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Backup, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Backup & Restore", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                Text(
                    text = "Export your theme, Now Playing look, art size, button layout, audio speed/pitch, and lyrics preferences to a JSON file.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = onBackupSettings,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("settings_backup_button")
                    ) {
                        Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Backup")
                    }
                    OutlinedButton(
                        onClick = onRestoreSettings,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("settings_restore_button")
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Restore")
                    }
                }
                OutlinedButton(
                    onClick = onReplayFirstTimeSetup,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_replay_setup_button")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Re-run First-Time Setup")
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            val uriHandler = LocalUriHandler.current
            var creditsExpanded by rememberSaveable { mutableStateOf(false) }
            val reducedMotionForCredits = rememberReducedMotion()
            val creditsChevronRotation by animateFloatAsState(
                targetValue = if (creditsExpanded) 180f else 0f,
                animationSpec = if (reducedMotionForCredits) snap() else ExpressiveMotion.snappyTween(200),
                label = "creditsChevronRotation"
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_credits_info_section")
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    onClick = {
                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                        creditsExpanded = !creditsExpanded
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .miuixCardChrome(cornerRadius = 18.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("settings_credits_info_toggle")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Credits & Info",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "My info, license & open source credits",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = if (creditsExpanded) "Collapse credits and info" else "Expand credits and info",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.graphicsLayer {
                                rotationZ = creditsChevronRotation
                            }
                        )
                    }
                }

                AnimatedVisibility(
                    visible = creditsExpanded,
                    enter = expandVertically(
                        animationSpec = if (reducedMotionForCredits) snap() else ExpressiveMotion.snappyTween(220)
                    ) + fadeIn(
                        animationSpec = if (reducedMotionForCredits) snap() else ExpressiveMotion.snappyTween(180)
                    ),
                    exit = shrinkVertically(
                        animationSpec = if (reducedMotionForCredits) snap() else ExpressiveMotion.snappyTween(180)
                    ) + fadeOut(
                        animationSpec = if (reducedMotionForCredits) snap() else ExpressiveMotion.snappyTween(140)
                    )
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // My Info & Community
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.testTag("settings_my_info_section")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "My Info",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .miuixCardChrome(cornerRadius = 16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "BitFlow",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "v${BuildConfig.VERSION_NAME}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = "Created by @undyingterminal • Build ${BuildConfig.VERSION_CODE}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    runCatching {
                                        uriHandler.openUri("https://t.me/undyingterminal")
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("settings_telegram_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Join on Telegram (@undyingterminal)",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                onClick = {
                                    runCatching {
                                        uriHandler.openUri("https://www.gnu.org/licenses/gpl-3.0.html")
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .miuixCardChrome(cornerRadius = 16.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("settings_license_card")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "License",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "GNU General Public License v3.0 or later (GPL-3.0-or-later)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.OpenInNew,
                                        contentDescription = "Open GPL v3 license",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // Open Source Credits
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.testTag("settings_open_source_credits")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Code,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Open Source Credits",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Surface(
                                onClick = {
                                    runCatching {
                                        uriHandler.openUri("https://github.com/RetroMusicPlayer/RetroMusicPlayer")
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .miuixCardChrome(cornerRadius = 16.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("credits_retro_music_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Retro Music Player",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "GPL-3.0",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = "Default Home screen layout, quick action pills, welcome banner, and Suggestions collage inspired by and adapted from Retro Music Player for Android.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(top = 2.dp)
                                    ) {
                                        Text(
                                            text = "github.com/RetroMusicPlayer/RetroMusicPlayer",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.OpenInNew,
                                            contentDescription = "Open Retro Music Player on GitHub",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                            Surface(
                                onClick = {
                                    runCatching {
                                        uriHandler.openUri("https://github.com/exteraSquad/exteraGram")
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .miuixCardChrome(cornerRadius = 16.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("credits_exteragram_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "exteraGram (@exteraSquad)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "GPL v3+",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = "Extera player look, wavy seekbar physics, CIELAB cover palette & rhythm ambient glow adapted from exteraGram for Android (Copyright @exteraGram, 2022-2026).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                onClick = {
                                    runCatching {
                                        uriHandler.openUri("https://github.com/Ivorisnoob/Koda")
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .miuixCardChrome(cornerRadius = 16.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("credits_koda_ivor_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Koda (Ivor / @Ivorisnoob)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "GPL-3.0",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = "Editorial two-tone magazine player look, morphing die-cut polygon artwork, italic serif headline & asymmetric PLAY/PAUSE word-pill layout inspired by and adapted from Koda by Ivor (com.ivor.ivormusic).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    runCatching {
                                                        uriHandler.openUri("https://github.com/Ivorisnoob/Koda")
                                                    }
                                                }
                                                .padding(horizontal = 4.dp, vertical = 6.dp)
                                                .testTag("credits_koda_github_link")
                                        ) {
                                            Text(
                                                text = "github.com/Ivorisnoob/Koda",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                                contentDescription = "Open Koda on GitHub",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    runCatching {
                                                        uriHandler.openUri("https://github.com/Ivorisnoob")
                                                    }
                                                }
                                                .padding(horizontal = 4.dp, vertical = 6.dp)
                                                .testTag("credits_koda_profile_link")
                                        ) {
                                            Text(
                                                text = "@Ivorisnoob",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                                contentDescription = "Open Ivor's GitHub profile",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    runCatching {
                                                        uriHandler.openUri("https://ivorisnoob.lol")
                                                    }
                                                }
                                                .padding(horizontal = 4.dp, vertical = 6.dp)
                                                .testTag("credits_koda_website_link")
                                        ) {
                                            Text(
                                                text = "ivorisnoob.lol",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                                contentDescription = "Open Ivor's website",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                onClick = {
                                    runCatching {
                                        uriHandler.openUri("https://github.com/isaiahscape/shift")
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .miuixCardChrome(cornerRadius = 16.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("credits_shift_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Shift (isaiahscape)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "GPL-3.0",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = "Apple Music-style Shift player, Poster layout, swept word-by-word lyrics, and swipeable visual layout picker adapted from Shift. Upstream inspirations noted by Shift: ReChord (@dabestakoh) and BitChord (Kushagra Singh & contributors).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                onClick = {
                                    runCatching {
                                        uriHandler.openUri("https://github.com/realidkroo/Mochy-Music")
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .miuixCardChrome(cornerRadius = 16.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("credits_mochy_music_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Mochy Music (@realidkroo)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "GPL-3.0",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = "Poster skin concept featuring the curved bottom rim artwork mask and curved seek arc with tangent-rotated timestamps.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .miuixCardChrome(cornerRadius = 16.dp)
                                    .testTag("credits_auris_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Auris (OreoMuncher45)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Credits",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = "Lyrics loading shimmer skeleton placeholder concept used while fetching synced lyrics.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = "Built with AndroidX Media3, Jetpack Compose, Material 3, Room, Coil, Miuix, and Haze.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Text(
                text = "BitFlow v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 2.dp)
                    .testTag("settings_app_version")
            )
        }
    }

    if (showLayoutPickerDialog) {
        NowPlayingLayoutPickerDialog(
            selectedLook = uiState.nowPlayingLook,
            onApply = onNowPlayingLookChange,
            onDismiss = { showLayoutPickerDialog = false }
        )
    }

    if (showHomeProfileDialog) {
        HomeProfileEditDialog(
            currentName = uiState.homeUserName,
            currentAvatarUri = uiState.homeUserAvatarUri,
            currentBannerUri = uiState.homeCustomBannerUri,
            bannerBlur = uiState.homeBannerBlur,
            bannerBlurRadius = uiState.homeBannerBlurRadius,
            bannerDim = uiState.homeBannerDim,
            onSaveName = onSaveHomeUserName,
            onPickAvatar = onPickHomeAvatar,
            onClearAvatar = onClearHomeAvatar,
            onPickBanner = onPickHomeBanner,
            onClearBanner = onClearHomeBanner,
            onBannerBlurChange = onHomeBannerBlurChange,
            onBannerBlurRadiusChange = onHomeBannerBlurRadiusChange,
            onBannerDimChange = onHomeBannerDimChange,
            onDismiss = { showHomeProfileDialog = false }
        )
    }

    if (showCopyPlayerDialog) {
        CopyPlayerSettingsDialog(
            sourceLook = editingPlayerLook,
            activeLook = uiState.nowPlayingLook,
            onSelectTarget = { targetLook ->
                onCopyPlayerSettings?.invoke(editingPlayerLook, targetLook)
                showCopyPlayerDialog = false
            },
            onDismiss = { showCopyPlayerDialog = false }
        )
    }
}

@Composable
private fun PlaylistNameDialog(
    title: String,
    initialValue: String,
    confirmLabel: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initialValue) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Playlist name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = { onConfirm(name.trim()) }
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun SettingsSwitchRow(
    label: String,
    checked: Boolean,
    testTag: String,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.5f),
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
