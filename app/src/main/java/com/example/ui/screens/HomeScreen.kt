package com.example.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.SongEntity
import com.example.player.PlaybackUiState
import com.example.ui.MusicLibraryUiState
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.SongListItem
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.LocalEchoXExtendedColors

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
    onShuffleAll: () -> Unit,
    onOpenSmartCollection: (SmartCollectionType) -> Unit,
    onSongClick: (SongEntity, List<SongEntity>) -> Unit,
    onPlayNext: (SongEntity) -> Unit,
    onAddToQueue: (SongEntity) -> Unit,
    onToggleFavorite: (SongEntity) -> Unit,
    onAddToPlaylist: (SongEntity) -> Unit,
    onEditTrackInfo: (SongEntity) -> Unit
) {
    val extendedColors = LocalEchoXExtendedColors.current
    var addMenuExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 14.dp,
            bottom = bottomContentPadding + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "home_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ECHOX",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${uiState.allSongsCount} tracks • ${uiState.albums.size} albums",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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

        if (uiState.isSyncing) {
            item(key = "home_sync_progress") {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }

        item(key = "home_search_bar") {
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
                        if (uiState.searchQuery.isEmpty()) {
                            Text(
                                text = "Filter songs, artists, albums...",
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
                                .testTag("home_search_input")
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
        }

        item(key = "home_sync_add_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp, topEnd = 10.dp, bottomEnd = 10.dp),
                    color = extendedColors.syncActionBg,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp, topEnd = 10.dp, bottomEnd = 10.dp))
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
                        shape = RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp, topEnd = 24.dp, bottomEnd = 24.dp),
                        color = extendedColors.addActionBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp, topEnd = 24.dp, bottomEnd = 24.dp))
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

        item(key = "home_stats_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExpressiveStatCard(
                        title = "Shuffle All",
                        subtitle = "${uiState.allSongsCount} tracks",
                        icon = Icons.Rounded.Shuffle,
                        containerColor = extendedColors.shuffleCard,
                        contentColor = extendedColors.shuffleCardContent,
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
                        onClick = { onOpenSmartCollection(SmartCollectionType.RECENTLY_ADDED) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_recent_card")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExpressiveStatCard(
                        title = "Favorites",
                        subtitle = "${uiState.favoriteSongs.size} loved",
                        icon = Icons.Rounded.Favorite,
                        containerColor = extendedColors.favoritesCard,
                        contentColor = extendedColors.favoritesCardContent,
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
                        onClick = { onOpenSmartCollection(SmartCollectionType.MOST_PLAYED) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_most_played_card")
                    )
                }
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
        } else {
            val recentCarousel = uiState.recentSongs.take(10)
            if (recentCarousel.isNotEmpty() && uiState.searchQuery.isBlank()) {
                item(key = "home_recent_carousel_header") {
                    Text(
                        text = "Most Recent Music",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                item(key = "home_recent_carousel") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(recentCarousel, key = { "recent_${it.id}" }) { song ->
                            RecentCarouselCard(
                                song = song,
                                onClick = { onSongClick(song, uiState.recentSongs) }
                            )
                        }
                    }
                }
            }

            item(key = "home_latest_header") {
                Text(
                    text = if (uiState.searchQuery.isBlank()) "Latest Tracks" else "Search Results (${uiState.songs.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            val visibleTracks = if (uiState.searchQuery.isBlank()) uiState.songs.take(25) else uiState.songs
            if (visibleTracks.isEmpty()) {
                item(key = "home_no_matches") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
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
                items(visibleTracks, key = { "home_song_${it.id}" }) { song ->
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

@Composable
private fun ExpressiveStatCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = if (pressed) 28.dp else 22.dp,
        animationSpec = ExpressiveMotion.bouncySpatialSpring(),
        label = "statCardCorner"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = ExpressiveMotion.bouncySpatialSpring(),
        label = "statCardScale"
    )
    val shape = RoundedCornerShape(corner)

    Surface(
        shape = shape,
        color = containerColor,
        modifier = modifier
            .height(92.dp)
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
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

@Composable
private fun RecentCarouselCard(
    song: SongEntity,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .width(142.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            AlbumArtwork(
                artUri = song.artUri,
                contentDescription = song.title,
                shape = RoundedCornerShape(14.dp),
                iconSize = 38.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(122.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = song.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = song.artist,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
