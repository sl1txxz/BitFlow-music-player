package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SongEntity
import com.example.player.PlaybackUiState
import com.example.ui.MusicLibraryUiState
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.SongListItem
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.LocalEchoXExtendedColors
import java.util.Calendar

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
    onCreatePlaylist: (String) -> Unit,
    onOpenSettingsClick: () -> Unit,
    onShuffleAllClick: () -> Unit,
    onOpenSmartCollection: (SmartCollectionType) -> Unit,
    onSongClick: (SongEntity, List<SongEntity>) -> Unit,
    onPlayNext: (SongEntity) -> Unit,
    onAddToQueue: (SongEntity) -> Unit,
    onToggleFavorite: (SongEntity) -> Unit,
    onAddToPlaylist: (SongEntity) -> Unit
) {
    val extendedColors = LocalEchoXExtendedColors.current
    var addMenuExpanded by remember { mutableStateOf(false) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "homeSyncRotation")
    val syncRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "homeSyncAngle"
    )

    val greeting = remember { timeBasedGreeting() }
    val recentCarouselSongs = remember(uiState.recentSongs) {
        uiState.recentSongs.take(12)
    }
    val recentListSongs = remember(uiState.recentSongs) {
        uiState.recentSongs.take(8)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomContentPadding + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header Bar matching reference screenshot
        item(key = "home_top_bar") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Brand vinyl disc badge
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Album,
                            contentDescription = "EchoX",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Inline pill search bar
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (uiState.searchQuery.isEmpty()) {
                                Text(
                                    text = "Search songs, ...",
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
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Connected M3 Expressive Sync + Add button pair
                val syncInteraction = remember { MutableInteractionSource() }
                val syncPressed by syncInteraction.collectIsPressedAsState()
                val syncInnerCorner by animateDpAsState(
                    targetValue = if (syncPressed) 18.dp else 8.dp,
                    animationSpec = ExpressiveMotion.bouncySpatialSpring(),
                    label = "homeSyncCorner"
                )
                val syncScale by animateFloatAsState(
                    targetValue = if (syncPressed) 0.92f else 1f,
                    animationSpec = ExpressiveMotion.bouncySpatialSpring(),
                    label = "homeSyncScale"
                )

                val addInteraction = remember { MutableInteractionSource() }
                val addPressed by addInteraction.collectIsPressedAsState()
                val addInnerCorner by animateDpAsState(
                    targetValue = if (addPressed) 18.dp else 8.dp,
                    animationSpec = ExpressiveMotion.bouncySpatialSpring(),
                    label = "homeAddCorner"
                )
                val addScale by animateFloatAsState(
                    targetValue = if (addPressed) 0.92f else 1f,
                    animationSpec = ExpressiveMotion.bouncySpatialSpring(),
                    label = "homeAddScale"
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val syncShape = RoundedCornerShape(
                        topStart = 22.dp,
                        bottomStart = 22.dp,
                        topEnd = syncInnerCorner,
                        bottomEnd = syncInnerCorner
                    )
                    Surface(
                        shape = syncShape,
                        color = extendedColors.syncActionBg,
                        modifier = Modifier
                            .size(44.dp)
                            .graphicsLayer {
                                scaleX = syncScale
                                scaleY = syncScale
                            }
                            .clip(syncShape)
                            .clickable(
                                interactionSource = syncInteraction,
                                indication = androidx.compose.material3.ripple()
                            ) {
                                if (uiState.hasAudioPermission) onSyncClick() else onRequestPermissionClick()
                            }
                            .testTag("home_sync_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Sync,
                                contentDescription = "Sync music",
                                tint = extendedColors.syncActionContent,
                                modifier = Modifier
                                    .size(20.dp)
                                    .then(if (uiState.isSyncing) Modifier.rotate(syncRotation) else Modifier)
                            )
                        }
                    }

                    Box {
                        val addShape = RoundedCornerShape(
                            topStart = addInnerCorner,
                            bottomStart = addInnerCorner,
                            topEnd = 22.dp,
                            bottomEnd = 22.dp
                        )
                        Surface(
                            shape = addShape,
                            color = extendedColors.addActionBg,
                            modifier = Modifier
                                .size(44.dp)
                                .graphicsLayer {
                                    scaleX = addScale
                                    scaleY = addScale
                                }
                                .clip(addShape)
                                .clickable(
                                    interactionSource = addInteraction,
                                    indication = androidx.compose.material3.ripple()
                                ) { addMenuExpanded = true }
                                .testTag("home_add_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Import or create",
                                    tint = extendedColors.addActionContent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = addMenuExpanded,
                            onDismissRequest = { addMenuExpanded = false },
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            DropdownMenuItem(
                                text = { Text("Add music folder") },
                                leadingIcon = { Icon(Icons.Rounded.FolderOpen, contentDescription = null) },
                                onClick = {
                                    addMenuExpanded = false
                                    onImportFolderClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Add audio files") },
                                leadingIcon = { Icon(Icons.Rounded.AudioFile, contentDescription = null) },
                                onClick = {
                                    addMenuExpanded = false
                                    onImportFilesClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("New playlist") },
                                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = null) },
                                onClick = {
                                    addMenuExpanded = false
                                    showCreatePlaylistDialog = true
                                }
                            )
                        }
                    }
                }

                // M3 Expressive Equalizer / Library settings button
                val settingsInteraction = remember { MutableInteractionSource() }
                val settingsPressed by settingsInteraction.collectIsPressedAsState()
                val settingsCorner by animateDpAsState(
                    targetValue = if (settingsPressed) 14.dp else 22.dp,
                    animationSpec = ExpressiveMotion.bouncySpatialSpring(),
                    label = "homeSettingsCorner"
                )
                val settingsShape = RoundedCornerShape(settingsCorner)
                Surface(
                    shape = settingsShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(settingsShape)
                        .clickable(
                            interactionSource = settingsInteraction,
                            indication = androidx.compose.material3.ripple(),
                            onClick = onOpenSettingsClick
                        )
                        .testTag("home_settings_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Library & settings",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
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

        // If user is searching from Home, show live filtered search results immediately
        if (uiState.searchQuery.isNotBlank()) {
            item(key = "home_search_header") {
                Text(
                    text = "Search results (${uiState.songs.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (uiState.songs.isEmpty()) {
                item(key = "home_search_empty") {
                    Text(
                        text = "No tracks matching \"${uiState.searchQuery}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            } else {
                items(uiState.songs, key = { "search_${it.id}" }) { song ->
                    val isCurrent = playbackState.currentSong?.id == song.id
                    SongListItem(
                        song = song,
                        isPlayingCurrent = isCurrent,
                        isActivelyPlaying = isCurrent && playbackState.isPlaying,
                        onClick = { onSongClick(song, uiState.songs) },
                        onPlayNext = { onPlayNext(song) },
                        onAddToQueue = { onAddToQueue(song) },
                        onToggleFavorite = { onToggleFavorite(song) },
                        onAddToPlaylist = { onAddToPlaylist(song) }
                    )
                }
            }
        } else {
            // Greeting Section ("ECHOX" overline + "Good Evening" / time greeting)
            item(key = "home_greeting") {
                Column(modifier = Modifier.padding(top = 4.dp)) {
                    Text(
                        text = "ECHOX",
                        style = MaterialTheme.typography.labelMedium,
                        letterSpacing = 1.6.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // 2x2 Stats Grid matching uploaded screenshot
            item(key = "home_stats_grid") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HomeStatCard(
                            title = "Shuffle All",
                            count = uiState.allSongsCount,
                            icon = Icons.Rounded.Shuffle,
                            containerColor = extendedColors.shuffleCard,
                            contentColor = extendedColors.shuffleCardContent,
                            subtitleColor = extendedColors.shuffleCardContent.copy(alpha = 0.84f),
                            onClick = onShuffleAllClick,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stat_card_shuffle_all")
                        )
                        HomeStatCard(
                            title = "Recently Added",
                            count = uiState.recentSongs.size,
                            icon = Icons.Rounded.Schedule,
                            containerColor = extendedColors.recentCard,
                            contentColor = extendedColors.recentCardContent,
                            subtitleColor = extendedColors.recentCardContent.copy(alpha = 0.84f),
                            onClick = { onOpenSmartCollection(SmartCollectionType.RECENTLY_ADDED) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stat_card_recently_added")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HomeStatCard(
                            title = "Favorites",
                            count = uiState.favoriteSongs.size,
                            icon = Icons.Rounded.Favorite,
                            containerColor = extendedColors.favoritesCard,
                            contentColor = extendedColors.favoritesCardContent,
                            subtitleColor = extendedColors.favoritesCardContent.copy(alpha = 0.84f),
                            onClick = { onOpenSmartCollection(SmartCollectionType.FAVORITES) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stat_card_favorites")
                        )
                        HomeStatCard(
                            title = "Most Played",
                            count = uiState.mostPlayedSongs.size,
                            icon = Icons.AutoMirrored.Rounded.TrendingUp,
                            containerColor = extendedColors.mostPlayedCard,
                            contentColor = extendedColors.mostPlayedCardContent,
                            subtitleColor = extendedColors.mostPlayedCardContent.copy(alpha = 0.84f),
                            onClick = { onOpenSmartCollection(SmartCollectionType.MOST_PLAYED) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stat_card_most_played")
                        )
                    }
                }
            }

            if (uiState.allSongsCount == 0) {
                item(key = "home_empty_prompt") {
                    Card(
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Sync your music library",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = if (uiState.hasAudioPermission) {
                                    "Tap Sync music to scan audio files on your device and populate your recent tracks."
                                } else {
                                    "Grant audio access to sync music from your host device, or add folders and audio files manually."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    if (uiState.hasAudioPermission) onSyncClick() else onRequestPermissionClick()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(if (uiState.hasAudioPermission) "Sync device music" else "Grant audio access")
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onImportFolderClick,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Folder")
                                }
                                OutlinedButton(
                                    onClick = onImportFilesClick,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Files")
                                }
                            }
                        }
                    }
                }
            } else {
                // Most Recent Music horizontal carousel
                item(key = "home_recent_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Most Recent Music",
                            style = MaterialTheme.typography.titleLarge
                        )
                        TextButton(
                            onClick = { onOpenSmartCollection(SmartCollectionType.RECENTLY_ADDED) }
                        ) {
                            Text("See all")
                        }
                    }
                }

                item(key = "home_recent_carousel") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(recentCarouselSongs, key = { "recent_card_${it.id}" }) { song ->
                            val isCurrent = playbackState.currentSong?.id == song.id
                            Column(
                                modifier = Modifier
                                    .width(142.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSongClick(song, uiState.recentSongs) }
                                    .padding(bottom = 4.dp)
                            ) {
                                AlbumArtwork(
                                    artUri = song.artUri,
                                    contentDescription = "Cover art for ${song.title}",
                                    shape = RoundedCornerShape(16.dp),
                                    iconSize = 42.dp,
                                    modifier = Modifier.size(142.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = song.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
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
                }

                // Latest Tracks list
                item(key = "home_latest_tracks_header") {
                    Text(
                        text = "Latest Tracks",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(recentListSongs, key = { "recent_row_${it.id}" }) { song ->
                    val isCurrent = playbackState.currentSong?.id == song.id
                    SongListItem(
                        song = song,
                        isPlayingCurrent = isCurrent,
                        isActivelyPlaying = isCurrent && playbackState.isPlaying,
                        onClick = { onSongClick(song, uiState.recentSongs) },
                        onPlayNext = { onPlayNext(song) },
                        onAddToQueue = { onAddToQueue(song) },
                        onToggleFavorite = { onToggleFavorite(song) },
                        onAddToPlaylist = { onAddToPlaylist(song) }
                    )
                }
            }
        }
    }

    if (showCreatePlaylistDialog) {
        var playlistName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            title = { Text("New playlist") },
            text = {
                OutlinedTextField(
                    value = playlistName,
                    onValueChange = { playlistName = it },
                    label = { Text("Playlist name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = playlistName.isNotBlank(),
                    onClick = {
                        onCreatePlaylist(playlistName.trim())
                        showCreatePlaylistDialog = false
                    }
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylistDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun HomeStatCard(
    title: String,
    count: Int,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    subtitleColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val cornerRadius by animateDpAsState(
        targetValue = if (pressed) 30.dp else 26.dp,
        animationSpec = ExpressiveMotion.bouncySpatialSpring(),
        label = "statCardCorner"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.965f else 1f,
        animationSpec = ExpressiveMotion.bouncySpatialSpring(),
        label = "statCardScale"
    )
    val cardShape = RoundedCornerShape(cornerRadius)

    Surface(
        shape = cardShape,
        color = containerColor,
        modifier = modifier
            .height(94.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(cardShape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.width(14.dp))
            Column(verticalArrangement = Arrangement.Center) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor,
                    maxLines = 1
                )
            }
        }
    }
}

private fun timeBasedGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        in 17..21 -> "Good Evening"
        else -> "Good Night"
    }
}
