package com.example.ui.screens

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LibraryAdd
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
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
import com.example.ui.components.LocalCustomBackgroundConfig
import com.example.ui.components.LocalSongLaunchOriginRecorder
import com.example.ui.components.SongListItem
import com.example.ui.components.loadFallbackBlurredBannerBitmap
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.GoogleSansFlexFontFamily
import com.example.ui.theme.GoogleSansRoundedBoldFontFamily
import com.example.ui.theme.LocalEchoXExtendedColors
import com.example.ui.theme.LocalHomeHeaderFontFamily
import kotlin.math.roundToInt
import kotlin.random.Random

private class RetroLayoutCoordsRef(var value: LayoutCoordinates? = null)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun LazyListScope.retroDefaultHomeItems(
    uiState: MusicLibraryUiState,
    playbackState: PlaybackUiState,
    isSelectionActive: Boolean,
    reducedMotion: Boolean,
    searchExpanded: Boolean,
    onToggleSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSyncClick: () -> Unit,
    onRequestPermissionClick: () -> Unit,
    onImportFilesClick: () -> Unit,
    onImportFolderClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCustomizeLayout: () -> Unit = {},
    onOpenProfileEditor: () -> Unit,
    onShuffleAll: () -> Unit,
    onOpenSmartCollection: (SmartCollectionType) -> Unit,
    onSongClick: (SongEntity, List<SongEntity>) -> Unit,
    onPlayQueue: (List<SongEntity>) -> Unit,
    onAlbumClick: (AlbumGroup) -> Unit,
    onArtistClick: (ArtistGroup) -> Unit,
    onPlayNext: (SongEntity) -> Unit,
    onAddToQueue: (SongEntity) -> Unit,
    onToggleFavorite: (SongEntity) -> Unit,
    onAddToPlaylist: (SongEntity) -> Unit,
    onEditTrackInfo: (SongEntity) -> Unit,
    showInlineHeader: Boolean = true
) {
    val orderedSections = HomeSectionId.normalizeOrder(uiState.homeSectionOrder)
        .filterNot { it in uiState.hiddenHomeSections }
    val searchActive = searchExpanded || uiState.searchQuery.isNotBlank()

    if (!isSelectionActive && showInlineHeader) {
        item(key = "retro_home_header") {
            RetroDefaultHomeTopBar(
                customHeaderGifUri = uiState.customHeaderGifUri,
                onOpenCustomizeLayout = onOpenCustomizeLayout,
                onOpenSettings = onOpenSettings
            )
        }
    }

    if (uiState.isSyncing) {
        item(key = "home_sync_progress") {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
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
                        fontFamily = GoogleSansFlexFontFamily,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
    }

    if (uiState.searchQuery.isNotBlank() && !isSelectionActive) {
        item(key = "retro_home_search_field") {
            RetroHomeSearchBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange
            )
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
    } else if (uiState.searchQuery.isNotBlank()) {
        item(key = "retro_search_results_header") {
            Text(
                text = "Search Results (${uiState.songs.size})",
                fontFamily = GoogleSansFlexFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        if (uiState.songs.isEmpty()) {
            item(key = "home_no_matches") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No songs matching \"${uiState.searchQuery}\"",
                        fontFamily = GoogleSansFlexFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            item(key = "retro_home_search_group") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    uiState.songs.forEach { song ->
                        val isCurrent = playbackState.currentSong?.id == song.id
                        SongListItem(
                            song = song,
                            isPlayingCurrent = isCurrent,
                            isActivelyPlaying = isCurrent && playbackState.isPlaying,
                            onClick = { onSongClick(song, uiState.songs) },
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
    } else {
        orderedSections.forEach { section ->
            when (section) {
                HomeSectionId.BANNER -> if (!isSelectionActive) {
                    item(key = "retro_home_banner") {
                        ScenicWelcomeBannerCard(
                            userName = uiState.homeUserName,
                            userAvatarUri = uiState.homeUserAvatarUri,
                            customBannerUri = uiState.homeCustomBannerUri,
                            bannerBlur = uiState.homeBannerBlur,
                            bannerBlurRadius = uiState.homeBannerBlurRadius,
                            bannerDim = uiState.homeBannerDim,
                            reducedMotion = reducedMotion,
                            onClick = onOpenProfileEditor
                        )
                    }
                }
                HomeSectionId.ACTION_BAR -> if (!isSelectionActive) {
                    item(key = "retro_home_expressive_actions") {
                        ExpressiveHomeActionsBar(
                            uiState = uiState,
                            searchExpanded = searchActive,
                            reducedMotion = reducedMotion,
                            onToggleSearch = onToggleSearch,
                            onSyncClick = onSyncClick,
                            onRequestPermissionClick = onRequestPermissionClick,
                            onImportFilesClick = onImportFilesClick,
                            onImportFolderClick = onImportFolderClick
                        )
                    }
                    item(key = "retro_home_search_field_inline") {
                        AnimatedVisibility(
                            visible = searchExpanded && uiState.searchQuery.isBlank(),
                            enter = expandVertically(ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion)) +
                                fadeIn(ExpressiveMotion.snappyTween(160, reducedMotion = reducedMotion)),
                            exit = shrinkVertically(ExpressiveMotion.snappyTween(150, reducedMotion = reducedMotion)) +
                                fadeOut(ExpressiveMotion.snappyTween(130, reducedMotion = reducedMotion))
                        ) {
                            RetroHomeSearchBar(
                                query = uiState.searchQuery,
                                onQueryChange = onSearchQueryChange
                            )
                        }
                    }
                }
                HomeSectionId.QUICK_PILLS -> {
                    item(key = "retro_home_quick_pills") {
                        QuickActionPillsGrid(
                            reducedMotion = reducedMotion,
                            onHistoryClick = { onOpenSmartCollection(SmartCollectionType.HISTORY) },
                            onLastAddedClick = { onOpenSmartCollection(SmartCollectionType.RECENTLY_ADDED) },
                            onMostPlayedClick = { onOpenSmartCollection(SmartCollectionType.MOST_PLAYED) },
                            onShuffleClick = onShuffleAll
                        )
                    }
                }
                HomeSectionId.SUGGESTIONS -> {
                    item(key = "retro_home_suggestions") {
                        SuggestionsCollageSection(
                            allSongs = uiState.allSongs,
                            recentSongs = uiState.recentSongs,
                            reducedMotion = reducedMotion,
                            onPlayMix = onPlayQueue,
                            onSongClick = onSongClick
                        )
                    }
                }
                HomeSectionId.TOP_ALBUMS -> {
                    if (uiState.albums.isNotEmpty()) {
                        item(key = "retro_home_recent_albums") {
                            HomeAlbumsRowSection(
                                title = "Recent Albums",
                                albums = remember(uiState.albums) { uiState.albums.take(12) },
                                onAlbumClick = onAlbumClick
                            )
                        }
                    }
                }
                HomeSectionId.TOP_ARTISTS -> {
                    if (uiState.artists.isNotEmpty()) {
                        item(key = "retro_home_top_artists") {
                            HomeArtistsRowSection(
                                title = "Top Artists",
                                artists = remember(uiState.artists) { uiState.artists.take(12) },
                                onArtistClick = onArtistClick
                            )
                        }
                    }
                }
                HomeSectionId.RECENTLY_PLAYED -> {
                    val highlightTracks = when {
                        uiState.historySongs.isNotEmpty() -> uiState.historySongs
                        uiState.favoriteSongs.isNotEmpty() -> uiState.favoriteSongs
                        else -> uiState.recentSongs
                    }
                    val highlightTitle = when {
                        uiState.historySongs.isNotEmpty() -> "Recently Played"
                        uiState.favoriteSongs.isNotEmpty() -> "Favorites"
                        else -> "Recently Added"
                    }
                    if (highlightTracks.isNotEmpty()) {
                        item(key = "retro_home_favorites_row") {
                            HomeTracksRowSection(
                                title = highlightTitle,
                                songs = remember(highlightTracks) { highlightTracks.take(14) },
                                playbackState = playbackState,
                                onSongClick = { song -> onSongClick(song, highlightTracks) }
                            )
                        }
                    }
                }
                HomeSectionId.ALL_SONGS -> {
                    val allTracksPreview = uiState.songs.take(25)
                    if (allTracksPreview.isNotEmpty()) {
                        item(key = "retro_home_all_songs_header") {
                            Text(
                                text = "All Songs",
                                fontFamily = GoogleSansFlexFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        item(key = "retro_home_all_songs_group") {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                allTracksPreview.forEach { song ->
                                    val isCurrent = playbackState.currentSong?.id == song.id
                                    SongListItem(
                                        song = song,
                                        isPlayingCurrent = isCurrent,
                                        isActivelyPlaying = isCurrent && playbackState.isPlaying,
                                        onClick = { onSongClick(song, allTracksPreview) },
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
        }
    }
}

@Composable
private fun RetroDefaultHomeTopBar(
    customHeaderGifUri: String?,
    onOpenCustomizeLayout: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val extendedColors = LocalEchoXExtendedColors.current
    val context = LocalContext.current
    val customGif = customHeaderGifUri?.takeIf { it.isNotBlank() }
    val gifModel: Any = customGif ?: R.raw.home_mascot
    val gifRequest = remember(context, gifModel) {
        ImageRequest.Builder(context)
            .data(gifModel)
            .size(192, 144)
            .crossfade(false)
            .apply {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    decoderFactory(coil.decode.ImageDecoderDecoder.Factory())
                } else {
                    decoderFactory(coil.decode.GifDecoder.Factory())
                }
                repeatCount(-1)
            }
            .build()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag("retro_home_header")
    ) {
        Surface(
            shape = CircleShape,
            color = extendedColors.settingsButtonBg,
            modifier = Modifier
                .align(Alignment.CenterStart)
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

        val brandTitle = buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            ) {
                append("Bit")
            }
            withStyle(
                SpanStyle(
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold
                )
            ) {
                append("Flow")
            }
        }
        val homeHeaderFontFamily = LocalHomeHeaderFontFamily.current
        Text(
            text = brandTitle,
            fontFamily = homeHeaderFontFamily,
            fontSize = 26.sp,
            letterSpacing = (-0.5).sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 122.dp)
                .testTag("default_home_brand_title")
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(
                    width = 1.5.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                ),
                tonalElevation = 2.dp,
                modifier = Modifier
                    .size(width = 60.dp, height = 46.dp)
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

@Composable
private fun ScenicWelcomeBannerCard(
    userName: String,
    userAvatarUri: String?,
    customBannerUri: String?,
    bannerBlur: Boolean,
    bannerBlurRadius: Float,
    bannerDim: Float,
    reducedMotion: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val homeHeaderFontFamily = LocalHomeHeaderFontFamily.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = if (pressed) 22.dp else 28.dp,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "bannerCardCorner"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "bannerCardScale"
    )
    val shape = RoundedCornerShape(corner)
    val displayName = userName.trim().ifEmpty { "Username" }

    Surface(
        shape = shape,
        tonalElevation = 3.dp,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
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
            .testTag("default_home_banner_card")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            HomeBannerArtworkLayer(
                customBannerUri = customBannerUri,
                bannerBlur = bannerBlur,
                bannerBlurRadius = bannerBlurRadius,
                bannerDim = bannerDim,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.08f),
                                Color.Black.copy(alpha = 0.62f)
                            )
                        )
                    )
            )

            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.36f),
                border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.35f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Customize name, avatar and banner",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Customize",
                        fontFamily = homeHeaderFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        color = Color.White
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                    modifier = Modifier
                        .size(56.dp)
                        .border(2.dp, Color.White.copy(alpha = 0.88f), CircleShape)
                        .clip(CircleShape)
                        .testTag("default_home_avatar")
                ) {
                    if (!userAvatarUri.isNullOrBlank()) {
                        AsyncImage(
                            model = remember(context, userAvatarUri) {
                                ImageRequest.Builder(context)
                                    .data(userAvatarUri)
                                    .crossfade(160)
                                    .build()
                            },
                            contentDescription = "Profile photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "Default profile icon",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Welcome,",
                        fontFamily = homeHeaderFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.94f)
                    )
                    Text(
                        text = displayName,
                        fontFamily = homeHeaderFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        lineHeight = 28.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("default_home_welcome_name")
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpressiveHomeActionsBar(
    uiState: MusicLibraryUiState,
    searchExpanded: Boolean,
    reducedMotion: Boolean,
    onToggleSearch: () -> Unit,
    onSyncClick: () -> Unit,
    onRequestPermissionClick: () -> Unit,
    onImportFilesClick: () -> Unit,
    onImportFolderClick: () -> Unit
) {
    val extendedColors = LocalEchoXExtendedColors.current
    val customBgConfig = LocalCustomBackgroundConfig.current
    val customBgActive = customBgConfig.isActive
    val cardAlpha = if (customBgActive) customBgConfig.cardOpacity.coerceIn(0.48f, 0.94f) else 1f
    var addMenuExpanded by remember { mutableStateOf(false) }

    val searchContainerColor by animateColorAsState(
        targetValue = if (searchExpanded) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = cardAlpha)
        },
        animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion),
        label = "searchPillBg"
    )
    val searchContentColor by animateColorAsState(
        targetValue = if (searchExpanded) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion),
        label = "searchPillFg"
    )

    val startShape = RoundedCornerShape(
        topStart = 24.dp,
        bottomStart = 24.dp,
        topEnd = 10.dp,
        bottomEnd = 10.dp
    )
    val middleShape = RoundedCornerShape(10.dp)
    val endShape = RoundedCornerShape(
        topStart = 10.dp,
        bottomStart = 10.dp,
        topEnd = 24.dp,
        bottomEnd = 24.dp
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = startShape,
            color = searchContainerColor,
            modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .height(48.dp)
                .clip(startShape)
                .clickable(onClick = onToggleSearch)
                .testTag("default_home_search_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search library",
                    tint = searchContentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Search",
                    fontFamily = GoogleSansFlexFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = searchContentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Surface(
            shape = middleShape,
            color = extendedColors.syncActionBg.copy(alpha = cardAlpha),
            modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .height(48.dp)
                .clip(middleShape)
                .clickable(enabled = !uiState.isSyncing) {
                    if (uiState.hasAudioPermission) onSyncClick() else onRequestPermissionClick()
                }
                .testTag("home_sync_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Sync,
                    contentDescription = null,
                    tint = extendedColors.syncActionContent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = when {
                        uiState.isSyncing -> "Syncing..."
                        uiState.hasAudioPermission -> "Sync"
                        else -> "Grant"
                    },
                    fontFamily = GoogleSansFlexFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = extendedColors.syncActionContent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            Surface(
                shape = endShape,
                color = extendedColors.addActionBg.copy(alpha = cardAlpha),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .clip(endShape)
                    .clickable { addMenuExpanded = true }
                    .testTag("home_add_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = extendedColors.addActionContent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Import",
                        fontFamily = GoogleSansFlexFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = extendedColors.addActionContent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
                    text = {
                        Text(
                            "Import folder",
                            fontFamily = GoogleSansFlexFontFamily
                        )
                    },
                    leadingIcon = { Icon(Icons.Rounded.FolderOpen, contentDescription = null) },
                    onClick = {
                        addMenuExpanded = false
                        onImportFolderClick()
                    }
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            "Import audio files",
                            fontFamily = GoogleSansFlexFontFamily
                        )
                    },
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

@Composable
private fun RetroHomeSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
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
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "Filter songs, artists, albums...",
                        fontFamily = GoogleSansFlexFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = GoogleSansFlexFontFamily,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input")
                )
            }
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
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

@Composable
private fun QuickActionPillsGrid(
    reducedMotion: Boolean,
    onHistoryClick: () -> Unit,
    onLastAddedClick: () -> Unit,
    onMostPlayedClick: () -> Unit,
    onShuffleClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickActionPillButton(
                label = "History",
                icon = Icons.Rounded.History,
                reducedMotion = reducedMotion,
                onClick = onHistoryClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_history_card")
            )
            QuickActionPillButton(
                label = "Last added",
                icon = Icons.Rounded.LibraryAdd,
                reducedMotion = reducedMotion,
                onClick = onLastAddedClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_recent_card")
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickActionPillButton(
                label = "Most played",
                icon = Icons.AutoMirrored.Rounded.TrendingUp,
                reducedMotion = reducedMotion,
                onClick = onMostPlayedClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_most_played_card")
            )
            QuickActionPillButton(
                label = "Shuffle",
                icon = Icons.Rounded.Shuffle,
                reducedMotion = reducedMotion,
                onClick = onShuffleClick,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_shuffle_card")
            )
        }
    }
}

@Composable
private fun QuickActionPillButton(
    label: String,
    icon: ImageVector,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customBgConfig = LocalCustomBackgroundConfig.current
    val customBgActive = customBgConfig.isActive
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = if (pressed) 16.dp else 24.dp,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "quickPillCorner"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "quickPillScale"
    )
    val shape = RoundedCornerShape(corner)
    val containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.let { base ->
        if (customBgActive) base.copy(alpha = customBgConfig.cardOpacity.coerceIn(0.45f, 0.92f)) else base
    }

    Surface(
        shape = shape,
        color = containerColor,
        tonalElevation = if (customBgActive) 0.dp else 2.dp,
        shadowElevation = if (customBgActive) 0.dp else 1.dp,
        border = BorderStroke(
            width = 0.6.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        ),
        modifier = modifier
            .height(54.dp)
            .minimumInteractiveComponentSize()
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
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                fontFamily = GoogleSansFlexFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SuggestionsCollageSection(
    allSongs: List<SongEntity>,
    recentSongs: List<SongEntity>,
    reducedMotion: Boolean,
    onPlayMix: (List<SongEntity>) -> Unit,
    onSongClick: (SongEntity, List<SongEntity>) -> Unit
) {
    val customBgConfig = LocalCustomBackgroundConfig.current
    val customBgActive = customBgConfig.isActive
    var refreshSeed by rememberSaveable { mutableIntStateOf(0) }
    val pool = remember(allSongs, recentSongs) {
        if (allSongs.size >= 8) allSongs else (recentSongs + allSongs).distinctBy { it.id }
    }
    val mixSongs = remember(pool, refreshSeed) {
        if (pool.isEmpty()) {
            emptyList()
        } else {
            val shuffled = if (refreshSeed == 0) {
                pool
            } else {
                pool.shuffled(Random(refreshSeed * 7919 + pool.size))
            }
            List(8) { index -> shuffled[index % shuffled.size] }
        }
    }
    val uniqueQueue = remember(mixSongs) { mixSongs.distinctBy { it.id } }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("default_home_suggestions"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Suggestions",
                fontFamily = GoogleSansFlexFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            IconButton(
                onClick = { refreshSeed += 1 },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("default_home_suggestions_refresh")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Refresh suggestions",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (mixSongs.isNotEmpty()) {
            val originRecorder = LocalSongLaunchOriginRecorder.current
            val gap = 8.dp
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val smallTile: Dp = ((maxWidth - gap * 4) / 5f).coerceAtLeast(44.dp)
                val largeTile: Dp = smallTile * 2 + gap

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(gap)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        val mixSurfaceColor = MaterialTheme.colorScheme.surfaceContainerHigh.let {
                            if (customBgActive) it.copy(alpha = customBgConfig.cardOpacity.coerceIn(0.48f, 0.92f)) else it
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = mixSurfaceColor,
                            tonalElevation = 2.dp,
                            modifier = Modifier
                                .size(largeTile)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onPlayMix(uniqueQueue) }
                                .testTag("default_home_new_music_mix")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                contentAlignment = Alignment.TopStart
                            ) {
                                Text(
                                    text = "New\nMusic\nMix",
                                    fontFamily = GoogleSansRoundedBoldFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp,
                                    lineHeight = 29.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(gap)
                        ) {
                            SuggestionCoverTile(
                                song = mixSongs[0],
                                size = smallTile,
                                cornerRadius = 14.dp,
                                reducedMotion = reducedMotion,
                                originRecorder = originRecorder,
                                onClick = { onSongClick(mixSongs[0], uniqueQueue) },
                                modifier = Modifier.testTag("default_home_suggestion_tile_0")
                            )
                            SuggestionCoverTile(
                                song = mixSongs[2],
                                size = smallTile,
                                cornerRadius = 14.dp,
                                reducedMotion = reducedMotion,
                                originRecorder = originRecorder,
                                onClick = { onSongClick(mixSongs[2], uniqueQueue) },
                                modifier = Modifier.testTag("default_home_suggestion_tile_2")
                            )
                        }

                        SuggestionCoverTile(
                            song = mixSongs[1],
                            size = largeTile,
                            cornerRadius = 18.dp,
                            reducedMotion = reducedMotion,
                            originRecorder = originRecorder,
                            onClick = { onSongClick(mixSongs[1], uniqueQueue) },
                            modifier = Modifier.testTag("default_home_suggestion_tile_1")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        for (idx in 3..7) {
                            val song = mixSongs[idx]
                            SuggestionCoverTile(
                                song = song,
                                size = smallTile,
                                cornerRadius = 14.dp,
                                reducedMotion = reducedMotion,
                                originRecorder = originRecorder,
                                onClick = { onSongClick(song, uniqueQueue) },
                                modifier = Modifier.testTag("default_home_suggestion_tile_$idx")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionCoverTile(
    song: SongEntity,
    size: Dp,
    cornerRadius: Dp,
    reducedMotion: Boolean,
    originRecorder: ((androidx.compose.ui.geometry.Rect?) -> Unit)?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember(song.id) { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "suggestionTileScale"
    )
    val tileCoordsRef = remember(song.id) { RetroLayoutCoordsRef() }
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onGloballyPositioned { tileCoordsRef.value = it }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = {
                    val coords = tileCoordsRef.value
                    originRecorder?.invoke(
                        if (coords != null && coords.isAttached) coords.boundsInRoot() else null
                    )
                    onClick()
                }
            )
    ) {
        AlbumArtwork(
            artUri = song.effectiveArtUri,
            contentDescription = song.title,
            shape = shape,
            iconSize = (size * 0.4f).coerceIn(18.dp, 42.dp),
            decodeSizePx = 360,
            allowAnimation = true,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun HomeAlbumsRowSection(
    title: String,
    albums: List<AlbumGroup>,
    onAlbumClick: (AlbumGroup) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            fontFamily = GoogleSansFlexFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 4.dp)
        ) {
            items(
                items = albums,
                key = { "home_album_${it.albumKey}" }
            ) { album ->
                Column(
                    modifier = Modifier
                        .width(134.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onAlbumClick(album) }
                        .padding(bottom = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AlbumArtwork(
                        artUri = album.artUri,
                        contentDescription = album.title,
                        shape = RoundedCornerShape(18.dp),
                        iconSize = 36.dp,
                        decodeSizePx = 360,
                        allowAnimation = true,
                        modifier = Modifier.size(134.dp)
                    )
                    Text(
                        text = album.title,
                        fontFamily = GoogleSansFlexFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = album.artist,
                        fontFamily = GoogleSansFlexFontFamily,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeArtistsRowSection(
    title: String,
    artists: List<ArtistGroup>,
    onArtistClick: (ArtistGroup) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            fontFamily = GoogleSansFlexFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(end = 4.dp)
        ) {
            items(
                items = artists,
                key = { "home_artist_${it.artistName}" }
            ) { artist ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .width(102.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onArtistClick(artist) }
                        .padding(vertical = 4.dp)
                ) {
                    AlbumArtwork(
                        artUri = artist.artUri,
                        contentDescription = artist.artistName,
                        shape = CircleShape,
                        iconSize = 32.dp,
                        decodeSizePx = 300,
                        allowAnimation = false,
                        modifier = Modifier.size(92.dp)
                    )
                    Text(
                        text = artist.artistName,
                        fontFamily = GoogleSansFlexFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeTracksRowSection(
    title: String,
    songs: List<SongEntity>,
    playbackState: PlaybackUiState,
    onSongClick: (SongEntity) -> Unit
) {
    val originRecorder = LocalSongLaunchOriginRecorder.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            fontFamily = GoogleSansFlexFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 4.dp)
        ) {
            items(
                items = songs,
                key = { "home_row_song_${it.id}" }
            ) { song ->
                val isCurrent = playbackState.currentSong?.id == song.id
                val cardCoordsRef = remember(song.id) { RetroLayoutCoordsRef() }
                Column(
                    modifier = Modifier
                        .width(126.dp)
                        .onGloballyPositioned { cardCoordsRef.value = it }
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            val coords = cardCoordsRef.value
                            originRecorder?.invoke(
                                if (coords != null && coords.isAttached) coords.boundsInRoot() else null
                            )
                            onSongClick(song)
                        }
                        .padding(bottom = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(modifier = Modifier.size(126.dp)) {
                        AlbumArtwork(
                            artUri = song.effectiveArtUri,
                            contentDescription = song.title,
                            shape = RoundedCornerShape(16.dp),
                            iconSize = 34.dp,
                            decodeSizePx = 340,
                            allowAnimation = true,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (isCurrent) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = if (playbackState.isPlaying) "Playing" else "Paused",
                                    fontFamily = GoogleSansFlexFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = song.title,
                        fontFamily = GoogleSansFlexFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = song.artist,
                        fontFamily = GoogleSansFlexFontFamily,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun HomeBannerArtworkLayer(
    customBannerUri: String?,
    bannerBlur: Boolean,
    bannerBlurRadius: Float,
    bannerDim: Float,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clampedRadius = bannerBlurRadius.coerceIn(4f, 32f)
    val clampedDim = bannerDim.coerceIn(0f, 0.85f)

    Box(modifier = modifier) {
        if (bannerBlur && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            var blurredBitmap by remember(customBannerUri, clampedRadius) {
                mutableStateOf<ImageBitmap?>(null)
            }
            LaunchedEffect(customBannerUri, clampedRadius) {
                blurredBitmap = loadFallbackBlurredBannerBitmap(
                    context = context,
                    uriString = customBannerUri,
                    defaultDrawableResId = R.drawable.img_home_default_banner,
                    radiusDp = clampedRadius
                )
            }
            val bmp = blurredBitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = "Home banner artwork",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (!customBannerUri.isNullOrBlank()) {
                AsyncImage(
                    model = remember(context, customBannerUri) {
                        ImageRequest.Builder(context)
                            .data(customBannerUri)
                            .crossfade(180)
                            .build()
                    },
                    contentDescription = "Home banner artwork",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    painter = painterResource(R.drawable.img_home_default_banner),
                    contentDescription = "Default home banner artwork",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            val blurMod = if (bannerBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Modifier.blur(
                    radius = clampedRadius.dp,
                    edgeTreatment = BlurredEdgeTreatment.Rectangle
                )
            } else {
                Modifier
            }
            if (!customBannerUri.isNullOrBlank()) {
                AsyncImage(
                    model = remember(context, customBannerUri) {
                        ImageRequest.Builder(context)
                            .data(customBannerUri)
                            .crossfade(180)
                            .build()
                    },
                    contentDescription = "Home banner artwork",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurMod)
                )
            } else {
                Image(
                    painter = painterResource(R.drawable.img_home_default_banner),
                    contentDescription = "Default home banner artwork",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurMod)
                )
            }
        }

        if (clampedDim > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = clampedDim))
            )
        }
    }
}

@Composable
fun HomeBannerAppearanceControls(
    customBannerUri: String?,
    bannerBlur: Boolean,
    bannerBlurRadius: Float,
    bannerDim: Float,
    onBannerBlurChange: (Boolean) -> Unit,
    onBannerBlurRadiusChange: (Float) -> Unit,
    onBannerDimChange: (Float) -> Unit,
    tagPrefix: String,
    showPreview: Boolean = true
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (showPreview) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .testTag("${tagPrefix}_preview")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    HomeBannerArtworkLayer(
                        customBannerUri = customBannerUri,
                        bannerBlur = bannerBlur,
                        bannerBlurRadius = bannerBlurRadius,
                        bannerDim = bannerDim,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.56f),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = if (bannerBlur) "Blurred" else "Original (Sharp)",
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Blur banner photo",
                    fontFamily = GoogleSansFlexFontFamily,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "Softly blur the banner for calmer readability",
                    fontFamily = GoogleSansFlexFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = bannerBlur,
                onCheckedChange = onBannerBlurChange,
                modifier = Modifier.testTag("${tagPrefix}_blur_switch")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Keep banner as it is (sharp)",
                    fontFamily = GoogleSansFlexFontFamily,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "Display the banner photo unblurred with full crispness",
                    fontFamily = GoogleSansFlexFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = !bannerBlur,
                onCheckedChange = { keepSharp -> onBannerBlurChange(!keepSharp) },
                modifier = Modifier.testTag("${tagPrefix}_sharp_switch")
            )
        }

        if (bannerBlur) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Banner Blur Strength",
                        fontFamily = GoogleSansFlexFontFamily,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "${bannerBlurRadius.roundToInt()} dp",
                        fontFamily = GoogleSansFlexFontFamily,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = bannerBlurRadius.coerceIn(4f, 32f),
                    onValueChange = { raw ->
                        val snapped = (raw / 2f).roundToInt() * 2f
                        onBannerBlurRadiusChange(snapped.coerceIn(4f, 32f))
                    },
                    valueRange = 4f..32f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("${tagPrefix}_blur_radius_slider")
                )
            }
        }

        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Banner Dim",
                    fontFamily = GoogleSansFlexFontFamily,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "${(bannerDim.coerceIn(0f, 0.85f) * 100f).roundToInt()}%",
                    fontFamily = GoogleSansFlexFontFamily,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(
                value = bannerDim.coerceIn(0f, 0.85f),
                onValueChange = { raw ->
                    val stepped = ((raw * 20f).roundToInt() / 20f).coerceIn(0f, 0.85f)
                    onBannerDimChange(stepped)
                },
                valueRange = 0f..0.85f,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${tagPrefix}_dim_slider")
            )
        }
    }
}

@Composable
fun HomeProfileEditDialog(
    currentName: String,
    currentAvatarUri: String?,
    currentBannerUri: String?,
    bannerBlur: Boolean = false,
    bannerBlurRadius: Float = 18f,
    bannerDim: Float = 0.0f,
    onSaveName: (String) -> Unit,
    onPickAvatar: () -> Unit,
    onClearAvatar: () -> Unit,
    onPickBanner: () -> Unit,
    onClearBanner: () -> Unit,
    onBannerBlurChange: (Boolean) -> Unit = {},
    onBannerBlurRadiusChange: (Float) -> Unit = {},
    onBannerDimChange: (Float) -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var draftName by rememberSaveable(currentName) { mutableStateOf(currentName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Text(
                text = "Customize Home Profile",
                fontFamily = GoogleSansFlexFontFamily,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    label = { Text("Display Name", fontFamily = GoogleSansFlexFontFamily) },
                    placeholder = { Text("Username", fontFamily = GoogleSansFlexFontFamily) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_profile_name_input")
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                    ) {
                        if (!currentAvatarUri.isNullOrBlank()) {
                            AsyncImage(
                                model = remember(context, currentAvatarUri) {
                                    ImageRequest.Builder(context)
                                        .data(currentAvatarUri)
                                        .crossfade(150)
                                        .build()
                                },
                                contentDescription = "Selected avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onPickAvatar,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("home_profile_pick_avatar_button")
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (currentAvatarUri.isNullOrBlank()) "Avatar" else "Change",
                                fontFamily = GoogleSansFlexFontFamily,
                                maxLines = 1
                            )
                        }
                        if (!currentAvatarUri.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = onClearAvatar,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_profile_clear_avatar_button")
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Reset avatar", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Welcome Banner Art",
                        fontFamily = GoogleSansFlexFontFamily,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onPickBanner,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("home_profile_pick_banner_button")
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (currentBannerUri.isNullOrBlank()) "Custom Banner" else "Change Banner",
                                fontFamily = GoogleSansFlexFontFamily,
                                maxLines = 1
                            )
                        }
                        if (!currentBannerUri.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = onClearBanner,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_profile_clear_banner_button")
                            ) {
                                Text("Default", fontFamily = GoogleSansFlexFontFamily)
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    HomeBannerAppearanceControls(
                        customBannerUri = currentBannerUri,
                        bannerBlur = bannerBlur,
                        bannerBlurRadius = bannerBlurRadius,
                        bannerDim = bannerDim,
                        onBannerBlurChange = onBannerBlurChange,
                        onBannerBlurRadiusChange = onBannerBlurRadiusChange,
                        onBannerDimChange = onBannerDimChange,
                        tagPrefix = "dialog_home_banner",
                        showPreview = true
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSaveName(draftName)
                    onDismiss()
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("home_profile_save_button")
            ) {
                Text("Save", fontFamily = GoogleSansFlexFontFamily)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("Cancel", fontFamily = GoogleSansFlexFontFamily)
            }
        }
    )
}
