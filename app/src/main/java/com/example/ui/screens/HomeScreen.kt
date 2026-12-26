package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.repeatCount
import com.example.R
import com.example.data.local.SongEntity
import com.example.data.model.AlbumGroup
import com.example.data.model.ArtistGroup
import com.example.player.PlaybackUiState
import com.example.ui.MusicLibraryUiState
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.ExpressiveLoadingIndicator
import com.example.ui.components.LocalSongLaunchOriginRecorder
import com.example.ui.components.LocalSongSelectionActions
import com.example.ui.components.LocalSongSelectionState
import com.example.ui.components.SongListItem
import com.example.ui.components.SongSelectionBar
import androidx.compose.material.icons.rounded.MoreHoriz
import com.example.ui.glass.GlassMorphStackAction
import com.example.ui.glass.LiquidGlassMorphingStackMenu
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.glass.LiquidGlassTopBar
import com.example.ui.glass.LiquidGlassVariant
import com.example.ui.glass.LocalLiquidGlassAppearance
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.GoogleSansRoundedWideFontFamily
import com.example.ui.theme.HomeStyle
import com.example.ui.theme.LocalEchoXExtendedColors
import com.example.ui.theme.rememberReducedMotion
import kotlinx.coroutines.delay
import java.util.Calendar

private val HOME_CATCHY_QUOTES = listOf(
    "Where words fail, music speaks.",
    "One good song can change the whole mood.",
    "Turn the volume up and let the world fade out.",
    "Every beat tells a story worth replaying.",
    "Lost in the melody, found in the rhythm.",
    "Music is the soundtrack to every unforgettable day.",
    "Press play and let your mind travel.",
    "Life feels better with your favorite chorus on loop.",
    "Good vibes only, curated straight from your tracks.",
    "Pure sound, zero noise — enjoy the moment."
)

private class HomeLayoutCoordsRef(var value: LayoutCoordinates? = null)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeScreen(
    uiState: MusicLibraryUiState,
    playbackState: PlaybackUiState,
    bottomContentPadding: Dp,
    onSearchQueryChange: (String) -> Unit,
    onSyncClick: () -> Unit,
    onRequestPermissionClick: () -> Unit,
    onImportFilesClick: () -> Unit,
    onImportFolderClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCustomizeLayout: () -> Unit = {},
    onShuffleAll: () -> Unit,
    onOpenSmartCollection: (SmartCollectionType) -> Unit,
    onSongClick: (SongEntity, List<SongEntity>) -> Unit,
    onPlayNext: (SongEntity) -> Unit,
    onAddToQueue: (SongEntity) -> Unit,
    onToggleFavorite: (SongEntity) -> Unit,
    onAddToPlaylist: (SongEntity) -> Unit,
    onEditTrackInfo: (SongEntity) -> Unit,
    onSaveHomeUserName: (String) -> Unit = {},
    onPickHomeAvatar: () -> Unit = {},
    onClearHomeAvatar: () -> Unit = {},
    onPickHomeBanner: () -> Unit = {},
    onClearHomeBanner: () -> Unit = {},
    onHomeBannerBlurChange: (Boolean) -> Unit = {},
    onHomeBannerBlurRadiusChange: (Float) -> Unit = {},
    onHomeBannerDimChange: (Float) -> Unit = {},
    onAlbumClick: (AlbumGroup) -> Unit = {},
    onArtistClick: (ArtistGroup) -> Unit = {},
    onPlayQueue: (List<SongEntity>) -> Unit = { list -> list.firstOrNull()?.let { onSongClick(it, list) } }
) {
    val extendedColors = LocalEchoXExtendedColors.current
    val glassAppearance = LocalLiquidGlassAppearance.current
    val reducedMotion = rememberReducedMotion()
    var addMenuExpanded by remember { mutableStateOf(false) }
    var homeStackExpanded by remember { mutableStateOf(false) }
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    var showProfileEditDialog by rememberSaveable { mutableStateOf(false) }
    var entranceReady by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        entranceReady = true
    }
    val pullState = rememberPullToRefreshState()
    val recentCarousel = remember(uiState.recentSongs) { uiState.recentSongs.take(10) }
    val visibleTracks = remember(uiState.songs, uiState.searchQuery) {
        if (uiState.searchQuery.isBlank()) uiState.songs.take(25) else uiState.songs
    }
    val selectionState = LocalSongSelectionState.current
    val selectionActions = LocalSongSelectionActions.current
    val isSelectionActive = selectionState?.isActive == true && selectionActions != null

    Column(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = isSelectionActive,
            enter = expandVertically(ExpressiveMotion.snappyTween(160, reducedMotion = reducedMotion)) +
                fadeIn(ExpressiveMotion.snappyTween(150, reducedMotion = reducedMotion)),
            exit = shrinkVertically(ExpressiveMotion.snappyTween(130, reducedMotion = reducedMotion)) +
                fadeOut(ExpressiveMotion.snappyTween(120, reducedMotion = reducedMotion))
        ) {
            if (selectionState != null && selectionActions != null) {
                SongSelectionBar(
                    selectedCount = selectionState.count,
                    onClose = { selectionState.clear() },
                    onAddToPlaylist = { selectionActions.onAddToPlaylist(selectionState.selectedList) },
                    onShare = { selectionActions.onShare(selectionState.selectedList) },
                    onDeleteFromDevice = { selectionActions.onDeleteFromDevice(selectionState.selectedList) },
                    onSelectAll = { selectionState.selectAll(uiState.songs) }
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
        PullToRefreshBox(
            isRefreshing = uiState.isSyncing,
            onRefresh = {
                if (uiState.hasAudioPermission) onSyncClick() else onRequestPermissionClick()
            },
            state = pullState,
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    state = pullState,
                    isRefreshing = uiState.isSyncing,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = if (glassAppearance.enabled) 72.dp else 0.dp)
                        .testTag("pull_to_refresh_loading_indicator")
                )
            },
            modifier = Modifier.fillMaxSize()
        ) {
            val homeListState = rememberLazyListState()
            LazyColumn(
                state = homeListState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("home_screen"),
                contentPadding = PaddingValues(
                    start = 14.dp,
                    end = 14.dp,
                    top = if (glassAppearance.enabled) 82.dp else 10.dp,
                    bottom = bottomContentPadding + 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(if (uiState.homeStyle == HomeStyle.DEFAULT) 14.dp else 10.dp)
            ) {
                if (uiState.homeStyle == HomeStyle.DEFAULT) {
                    retroDefaultHomeItems(
                        uiState = uiState,
                        playbackState = playbackState,
                        isSelectionActive = isSelectionActive,
                        reducedMotion = reducedMotion,
                        searchExpanded = searchExpanded,
                        onToggleSearch = {
                            if (searchExpanded && uiState.searchQuery.isNotBlank()) {
                                onSearchQueryChange("")
                            }
                            searchExpanded = !searchExpanded
                        },
                        onSearchQueryChange = onSearchQueryChange,
                        onSyncClick = onSyncClick,
                        onRequestPermissionClick = onRequestPermissionClick,
                        onImportFilesClick = onImportFilesClick,
                        onImportFolderClick = onImportFolderClick,
                        onOpenSettings = onOpenSettings,
                        onOpenCustomizeLayout = onOpenCustomizeLayout,
                        onOpenProfileEditor = { showProfileEditDialog = true },
                        onShuffleAll = onShuffleAll,
                        onOpenSmartCollection = onOpenSmartCollection,
                        onSongClick = onSongClick,
                        onPlayQueue = onPlayQueue,
                        onAlbumClick = onAlbumClick,
                        onArtistClick = onArtistClick,
                        onPlayNext = onPlayNext,
                        onAddToQueue = onAddToQueue,
                        onToggleFavorite = onToggleFavorite,
                        onAddToPlaylist = onAddToPlaylist,
                        onEditTrackInfo = onEditTrackInfo,
                        showInlineHeader = !glassAppearance.enabled
                    )
                } else {
                if (!isSelectionActive && !glassAppearance.enabled) {
                item(key = "home_header") {
                val greeting = remember {
                    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                    when (hour) {
                        in 5..11 -> "Hello! Good Morning"
                        in 12..16 -> "Hello! Good Afternoon"
                        in 17..21 -> "Hello! Good Evening"
                        else -> "Hello! Good Morning"
                    }
                }
                HomeEntranceReveal(
                    entered = entranceReady,
                    reducedMotion = reducedMotion,
                    delayMs = 0,
                    durationMs = 190,
                    slideDp = 10.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.testTag("home_greeting")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = greeting,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "BITFLOW",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = "${uiState.allSongsCount} tracks • ${uiState.albums.size} albums",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = extendedColors.settingsButtonBg,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onOpenCustomizeLayout)
                                    .testTag("home_customize_layout_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.DashboardCustomize,
                                        contentDescription = "Customize Home Layout",
                                        tint = extendedColors.settingsButtonIcon,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                            val context = LocalContext.current
                            val customGif = uiState.customHeaderGifUri?.takeIf { it.isNotBlank() }
                            val gifModel: Any = customGif ?: R.raw.home_mascot
                            val gifRequest = remember(context, gifModel) {
                                ImageRequest.Builder(context)
                                    .data(gifModel)
                                    .size(192, 144)
                                    .crossfade(false)
                                    .apply {
                                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                                            decoderFactory(coil.decode.ImageDecoderDecoder.Factory())
                                        } else {
                                            decoderFactory(coil.decode.GifDecoder.Factory())
                                        }
                                        repeatCount(-1)
                                    }
                                    .build()
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(
                                    width = 1.5.dp,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                ),
                                tonalElevation = 2.dp,
                                modifier = Modifier
                                    .size(width = 64.dp, height = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .testTag("home_header_gif")
                            ) {
                                AsyncImage(
                                    model = gifRequest,
                                    contentDescription = "BitFlow animated mascot",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = extendedColors.settingsButtonBg,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onOpenSettings)
                                    .testTag("home_settings_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = "Appearance & Settings",
                                        tint = extendedColors.settingsButtonIcon,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
                }

            val echoXOrderedSections = HomeSectionId.normalizeOrder(uiState.homeSectionOrder)
                .filterNot { it in uiState.hiddenHomeSections }

            if (uiState.isSyncing) {
                item(key = "home_sync_progress") {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ExpressiveLoadingIndicator(
                                size = 44.dp,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("expressive_loading_indicator")
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "Refreshing your library...",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            if (uiState.searchQuery.isNotBlank() && HomeSectionId.ACTION_BAR !in echoXOrderedSections) {
                item(key = "home_search_bar_fallback") {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.width(10.dp))
                            Box(modifier = Modifier.weight(1f)) {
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
                                        .testTag("home_search_input")
                                )
                            }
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
            }

            echoXOrderedSections.forEach { section ->
                when (section) {
                    HomeSectionId.BANNER -> {
                        item(key = "home_quotes_under_echox") {
                            HomeEntranceReveal(
                                entered = entranceReady,
                                reducedMotion = reducedMotion,
                                delayMs = 20,
                                durationMs = 185,
                                slideDp = 10.dp
                            ) {
                                HomeQuotesBanner(reducedMotion = reducedMotion)
                            }
                        }
                    }
                    HomeSectionId.ACTION_BAR -> {
                        item(key = "home_search_bar") {
                            HomeEntranceReveal(
                                entered = entranceReady,
                                reducedMotion = reducedMotion,
                                delayMs = 35,
                                durationMs = 185,
                                slideDp = 12.dp
                            ) {
                                val searchRowContent: @Composable () -> Unit = {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = null,
                                            tint = if (glassAppearance.enabled) glassAppearance.onSmokedContent.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Box(modifier = Modifier.weight(1f)) {
                                            if (uiState.searchQuery.isEmpty()) {
                                                Text(
                                                    text = "Filter songs, artists, albums...",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = if (glassAppearance.enabled) glassAppearance.onSmokedContent.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            BasicTextField(
                                                value = uiState.searchQuery,
                                                onValueChange = onSearchQueryChange,
                                                singleLine = true,
                                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                    color = if (glassAppearance.enabled) glassAppearance.onSmokedContent else MaterialTheme.colorScheme.onSurface
                                                ),
                                                cursorBrush = SolidColor(
                                                    if (glassAppearance.enabled) glassAppearance.pastelPillSurface else MaterialTheme.colorScheme.primary
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("home_search_input")
                                            )
                                        }
                                        if (uiState.searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { onSearchQueryChange("") }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Clear search",
                                                    tint = if (glassAppearance.enabled) glassAppearance.onSmokedContent else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                                if (glassAppearance.enabled) {
                                    LiquidGlassSurface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp),
                                        variant = LiquidGlassVariant.SMOKED,
                                        cornerRadius = 25.dp,
                                        sampleBackdrop = false
                                    ) {
                                        searchRowContent()
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(24.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                    ) {
                                        searchRowContent()
                                    }
                                }
                            }
                        }

                        item(key = "home_sync_add_row") {
                            val syncBtnShape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp, topEnd = 10.dp, bottomEnd = 10.dp)
                            val addBtnShape = RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp, topEnd = 24.dp, bottomEnd = 24.dp)
                            HomeEntranceReveal(
                                entered = entranceReady,
                                reducedMotion = reducedMotion,
                                delayMs = 45,
                                durationMs = 185,
                                slideDp = 12.dp
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = syncBtnShape,
                                        color = extendedColors.syncActionBg,
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .height(46.dp)
                                            .clip(syncBtnShape)
                                            .clickable(enabled = !uiState.isSyncing) {
                                                if (uiState.hasAudioPermission) onSyncClick() else onRequestPermissionClick()
                                            }
                                            .testTag("home_sync_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Sync,
                                                contentDescription = null,
                                                tint = extendedColors.syncActionContent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = when {
                                                    uiState.isSyncing -> "Syncing..."
                                                    uiState.hasAudioPermission -> "Sync Music"
                                                    else -> "Grant Audio"
                                                },
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = extendedColors.syncActionContent
                                            )
                                        }
                                    }

                                    Box(modifier = Modifier.weight(1f)) {
                                        Surface(
                                            shape = addBtnShape,
                                            color = extendedColors.addActionBg,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                                .height(46.dp)
                                                .clip(addBtnShape)
                                                .clickable { addMenuExpanded = true }
                                                .testTag("home_add_button")
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxSize(),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Add,
                                                    contentDescription = null,
                                                    tint = extendedColors.addActionContent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = "Import",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = extendedColors.addActionContent
                                                )
                                            }
                                        }

                                        DropdownMenu(
                                            expanded = addMenuExpanded,
                                            onDismissRequest = { addMenuExpanded = false },
                                            shape = RoundedCornerShape(20.dp),
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text("Import folder") },
                                                leadingIcon = { Icon(Icons.Rounded.FolderOpen, contentDescription = null) },
                                                onClick = {
                                                    addMenuExpanded = false
                                                    onImportFolderClick()
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Import audio files") },
                                                leadingIcon = { Icon(Icons.Rounded.AudioFile, contentDescription = null) },
                                                onClick = {
                                                    addMenuExpanded = false
                                                    onImportFilesClick()
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    HomeSectionId.QUICK_PILLS -> {
                        item(key = "home_stats_grid") {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                HomeEntranceReveal(
                                    entered = entranceReady,
                                    reducedMotion = reducedMotion,
                                    delayMs = 60,
                                    durationMs = 190,
                                    slideDp = 14.dp
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        ExpressiveStatCard(
                                            title = "Shuffle All",
                                            subtitle = "${uiState.allSongsCount} tracks",
                                            icon = Icons.Rounded.Shuffle,
                                            containerColor = extendedColors.shuffleCard,
                                            contentColor = extendedColors.shuffleCardContent,
                                            reducedMotion = reducedMotion,
                                            onClick = onShuffleAll,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("home_shuffle_card")
                                        )
                                        ExpressiveStatCard(
                                            title = "Recently Added",
                                            subtitle = "${uiState.recentSongs.size} tracks",
                                            icon = Icons.Rounded.Schedule,
                                            containerColor = extendedColors.recentCard,
                                            contentColor = extendedColors.recentCardContent,
                                            reducedMotion = reducedMotion,
                                            onClick = { onOpenSmartCollection(SmartCollectionType.RECENTLY_ADDED) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("home_recent_card")
                                        )
                                    }
                                }
                                HomeEntranceReveal(
                                    entered = entranceReady,
                                    reducedMotion = reducedMotion,
                                    delayMs = 80,
                                    durationMs = 190,
                                    slideDp = 14.dp
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        ExpressiveStatCard(
                                            title = "Favorites",
                                            subtitle = "${uiState.favoriteSongs.size} loved",
                                            icon = Icons.Rounded.Favorite,
                                            containerColor = extendedColors.favoritesCard,
                                            contentColor = extendedColors.favoritesCardContent,
                                            reducedMotion = reducedMotion,
                                            onClick = { onOpenSmartCollection(SmartCollectionType.FAVORITES) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("home_favorites_card")
                                        )
                                        ExpressiveStatCard(
                                            title = "Most Played",
                                            subtitle = "${uiState.mostPlayedSongs.size} plays",
                                            icon = Icons.Rounded.History,
                                            containerColor = extendedColors.mostPlayedCard,
                                            contentColor = extendedColors.mostPlayedCardContent,
                                            reducedMotion = reducedMotion,
                                            onClick = { onOpenSmartCollection(SmartCollectionType.MOST_PLAYED) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("home_most_played_card")
                                        )
                                    }
                                }
                            }
                        }
                    }
                    HomeSectionId.RECENTLY_PLAYED -> {
                        if (uiState.allSongsCount > 0 && recentCarousel.isNotEmpty() && uiState.searchQuery.isBlank()) {
                            item(key = "home_recent_carousel_header") {
                                HomeEntranceReveal(
                                    entered = entranceReady,
                                    reducedMotion = reducedMotion,
                                    delayMs = 100,
                                    durationMs = 180,
                                    slideDp = 14.dp
                                ) {
                                    Text(
                                        text = "Most Recent Music",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            item(key = "home_recent_carousel") {
                                HomeEntranceReveal(
                                    entered = entranceReady,
                                    reducedMotion = reducedMotion,
                                    delayMs = 100,
                                    durationMs = 180,
                                    slideDp = 14.dp
                                ) {
                                    key(recentCarousel.size) {
                                        val carouselState = rememberCarouselState { recentCarousel.size }
                                        val originRecorder = LocalSongLaunchOriginRecorder.current
                                        HorizontalMultiBrowseCarousel(
                                            state = carouselState,
                                            preferredItemWidth = 158.dp,
                                            itemSpacing = 8.dp,
                                            contentPadding = PaddingValues(horizontal = 2.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(164.dp)
                                                .testTag("home_recent_carousel")
                                        ) { index ->
                                            val song = recentCarousel[index]
                                            val isCurrent = playbackState.currentSong?.id == song.id
                                            val cardCoordsRef = remember(song.id) { HomeLayoutCoordsRef() }
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .onGloballyPositioned { cardCoordsRef.value = it }
                                                    .maskClip(MaterialTheme.shapes.extraLarge)
                                                    .clickable(
                                                        onClick = {
                                                            val coords = cardCoordsRef.value
                                                            originRecorder?.invoke(
                                                                if (coords != null && coords.isAttached) coords.boundsInRoot() else null
                                                            )
                                                            onSongClick(song, uiState.recentSongs)
                                                        }
                                                    )
                                                    .testTag("home_carousel_item_${song.id}")
                                            ) {
                                                AlbumArtwork(
                                                    artUri = song.effectiveArtUri,
                                                    contentDescription = song.title,
                                                    shape = RoundedCornerShape(0.dp),
                                                    iconSize = 44.dp,
                                                    decodeSizePx = 420,
                                                    allowAnimation = true,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(
                                                            Brush.verticalGradient(
                                                                colors = listOf(
                                                                    Color.Transparent,
                                                                    Color.Black.copy(alpha = 0.12f),
                                                                    Color.Black.copy(alpha = 0.78f)
                                                                )
                                                            )
                                                        )
                                                )
                                                if (isCurrent) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = MaterialTheme.colorScheme.primaryContainer,
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .padding(10.dp)
                                                    ) {
                                                        Text(
                                                            text = if (playbackState.isPlaying) "Playing" else "Paused",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }
                                                Column(
                                                    modifier = Modifier
                                                        .align(Alignment.BottomStart)
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                                ) {
                                                    Text(
                                                        text = song.title,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = song.artist,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = Color.White.copy(alpha = 0.82f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    HomeSectionId.ALL_SONGS -> {
                        if (uiState.allSongsCount > 0) {
                            item(key = "home_latest_header") {
                                HomeEntranceReveal(
                                    entered = entranceReady,
                                    reducedMotion = reducedMotion,
                                    delayMs = 110,
                                    durationMs = 170,
                                    slideDp = 12.dp
                                ) {
                                    Text(
                                        text = if (uiState.searchQuery.isBlank()) "Latest Tracks" else "Search Results (${uiState.songs.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            if (visibleTracks.isEmpty()) {
                                item(key = "home_no_matches") {
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "No songs matching \"${uiState.searchQuery}\"",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(18.dp)
                                        )
                                    }
                                }
                            } else {
                                item(key = "home_songs_group") {
                                    val previewSongs = if (visibleTracks.size > 30 && uiState.searchQuery.isBlank()) visibleTracks.take(30) else visibleTracks
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        previewSongs.forEach { song ->
                                            val isCurrent = playbackState.currentSong?.id == song.id
                                            SongListItem(
                                                song = song,
                                                isPlayingCurrent = isCurrent,
                                                isActivelyPlaying = isCurrent && playbackState.isPlaying,
                                                onClick = { onSongClick(song, visibleTracks) },
                                                onPlayNext = { onPlayNext(song) },
                                                onAddToQueue = { onAddToQueue(song) },
                                                onToggleFavorite = { onToggleFavorite(song) },
                                                onAddToPlaylist = { onAddToPlaylist(song) },
                                                onEditTrackInfo = onEditTrackInfo
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> Unit
                }
            }

            if (uiState.allSongsCount == 0) {
                item(key = "home_empty_state") {
                    EmptyLibraryState(
                        hasAudioPermission = uiState.hasAudioPermission,
                        isSyncing = uiState.isSyncing,
                        onRequestPermission = onRequestPermissionClick,
                        onSyncClick = onSyncClick,
                        onImportFilesClick = onImportFilesClick,
                        onImportFolderClick = onImportFolderClick
                    )
                }
            }
            if (uiState.allSongsCount > 0 && uiState.searchQuery.isNotBlank() && HomeSectionId.ALL_SONGS !in echoXOrderedSections) {
                item(key = "home_search_results_header_fallback") {
                    Text(
                        text = "Search Results (${uiState.songs.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                itemsIndexed(
                    items = visibleTracks,
                    key = { _, song -> "home_song_${song.id}" },
                    contentType = { _, _ -> "home_song" }
                ) { _, song ->
                    val isCurrent = playbackState.currentSong?.id == song.id
                    SongListItem(
                        song = song,
                        isPlayingCurrent = isCurrent,
                        isActivelyPlaying = isCurrent && playbackState.isPlaying,
                        onClick = { onSongClick(song, visibleTracks) },
                        onPlayNext = { onPlayNext(song) },
                        onAddToQueue = { onAddToQueue(song) },
                        onToggleFavorite = { onToggleFavorite(song) },
                        onAddToPlaylist = { onAddToPlaylist(song) },
                        onEditTrackInfo = onEditTrackInfo
                    )
                }
            }
        }
        }
        }

        if (glassAppearance.enabled && !isSelectionActive) {
            val subtitleTracks = if (uiState.allSongsCount > 0) "${uiState.allSongsCount} tracks" else null
            LiquidGlassTopBar(
                title = "BitFlow",
                subtitle = subtitleTracks,
                leadingIcon = Icons.Rounded.DashboardCustomize,
                leadingContentDescription = "Customize Home Layout",
                onLeadingClick = onOpenCustomizeLayout,
                trailingIcon = Icons.Rounded.Settings,
                trailingContentDescription = "Open Settings",
                onTrailingClick = onOpenSettings,
                leadingTestTag = "home_customize_layout_button",
                trailingTestTag = "home_settings_button",
                secondaryActionIcon = if (uiState.hasAudioPermission) Icons.Rounded.Sync else null,
                secondaryActionContentDescription = if (uiState.hasAudioPermission) "Rescan library" else null,
                onSecondaryActionClick = if (uiState.hasAudioPermission) onSyncClick else null,
                modifier = Modifier.align(Alignment.TopCenter)
            )

            val homeActions = remember(uiState.allSongsCount, uiState.hasAudioPermission) {
                listOf(
                    GlassMorphStackAction(
                        id = "sync",
                        label = if (uiState.hasAudioPermission) "Rescan" else "Grant Access",
                        icon = Icons.Rounded.Sync,
                        onClick = { if (uiState.hasAudioPermission) onSyncClick() else onRequestPermissionClick() }
                    ),
                    GlassMorphStackAction(
                        id = "import_folder",
                        label = "Import Folder",
                        icon = Icons.Rounded.FolderOpen,
                        onClick = onImportFolderClick
                    ),
                    GlassMorphStackAction(
                        id = "import_files",
                        label = "Import Files",
                        icon = Icons.Rounded.AudioFile,
                        onClick = onImportFilesClick
                    ),
                    GlassMorphStackAction(
                        id = "shuffle_all",
                        label = "Shuffle All",
                        icon = Icons.Rounded.Shuffle,
                        onClick = onShuffleAll
                    )
                )
            }
            LiquidGlassMorphingStackMenu(
                actions = homeActions,
                expanded = homeStackExpanded,
                onExpandedChange = { homeStackExpanded = it },
                collapsedTestTag = "home_glass_morph_fab",
                sampleBackdrop = false,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = bottomContentPadding + 14.dp)
            )
        }
        }
    }

    if (showProfileEditDialog) {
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
            onDismiss = { showProfileEditDialog = false }
        )
    }
}

@Composable
private fun HomeEntranceReveal(
    entered: Boolean,
    reducedMotion: Boolean,
    delayMs: Int,
    durationMs: Int = 185,
    slideDp: Dp = 14.dp,
    content: @Composable () -> Unit
) {
    if (reducedMotion) {
        content()
        return
    }
    val slidePx = with(LocalDensity.current) { slideDp.toPx() }
    val alpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = ExpressiveMotion.snappyTween(durationMs = durationMs, delayMs = delayMs),
        label = "homeEntranceAlpha"
    )
    val offsetY by animateFloatAsState(
        targetValue = if (entered) 0f else slidePx,
        animationSpec = ExpressiveMotion.snappyTween(durationMs = durationMs, delayMs = delayMs),
        label = "homeEntranceSlide"
    )
    Box(
        modifier = Modifier.graphicsLayer {
            this.alpha = alpha
            this.translationY = offsetY
        }
    ) {
        content()
    }
}

@Composable
private fun HomeQuotesBanner(
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = false
) {
    var quoteIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(4500L)
            quoteIndex = (quoteIndex + 1) % HOME_CATCHY_QUOTES.size
        }
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_quotes_banner")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            AnimatedContent(
                targetState = quoteIndex,
                transitionSpec = {
                    val dur = if (reducedMotion) 0 else 240
                    (fadeIn(ExpressiveMotion.snappyTween(dur)) +
                        slideInVertically(ExpressiveMotion.snappyTween(dur)) { it / 3 }) togetherWith
                        (fadeOut(ExpressiveMotion.snappyTween(dur)) +
                            slideOutVertically(ExpressiveMotion.snappyTween(dur)) { -it / 3 })
                },
                label = "homeCatchyQuote"
            ) { idx ->
                Text(
                    text = "“${HOME_CATCHY_QUOTES[idx]}”",
                    fontFamily = GoogleSansRoundedWideFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    letterSpacing = 0.65.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("home_rotating_quote")
                )
            }
        }
    }
}

@Composable
private fun ExpressiveStatCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = if (pressed) 28.dp else 22.dp,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "statCardCorner"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "statCardScale"
    )
    val pressAlpha by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion),
        label = "statCardAlpha"
    )
    val shape = RoundedCornerShape(corner)

    Surface(
        shape = shape,
        color = containerColor,
        border = null,
        modifier = modifier
            .height(80.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = pressAlpha
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .minimumInteractiveComponentSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.78f),
                    maxLines = 1
                )
            }
        }
    }
}
