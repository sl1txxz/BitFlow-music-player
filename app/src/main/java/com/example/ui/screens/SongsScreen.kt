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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.SongEntity
import com.example.data.model.SortOrder
import com.example.player.PlaybackUiState
import com.example.ui.MusicLibraryUiState
import com.example.ui.components.SongListItem
import com.example.ui.components.SortOrderDropdownMenu
import com.example.ui.theme.ExpressiveMotion

@Composable
fun SongsScreen(
    uiState: MusicLibraryUiState,
    playbackState: PlaybackUiState,
    bottomContentPadding: Dp,
    onSearchQueryChange: (String) -> Unit,
    onSelectSortOrder: (SortOrder) -> Unit,
    onSyncClick: () -> Unit,
    onRequestPermissionClick: () -> Unit,
    onImportFilesClick: () -> Unit,
    onImportFolderClick: () -> Unit,
    onSongClick: (SongEntity) -> Unit,
    onShuffleAll: () -> Unit,
    onPlayAll: () -> Unit,
    onPlayNext: (SongEntity) -> Unit,
    onAddToQueue: (SongEntity) -> Unit,
    onToggleFavorite: (SongEntity) -> Unit,
    onAddToPlaylist: (SongEntity) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxSize()
    ) {
        SongsListPanel(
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
            onPlayNext = onPlayNext,
            onAddToQueue = onAddToQueue,
            onToggleFavorite = onToggleFavorite,
            onAddToPlaylist = onAddToPlaylist
        )
    }
}

@Composable
fun SongsListPanel(
    uiState: MusicLibraryUiState,
    playbackState: PlaybackUiState,
    bottomContentPadding: Dp,
    onSelectSortOrder: (SortOrder) -> Unit,
    onSyncClick: () -> Unit,
    onRequestPermissionClick: () -> Unit,
    onImportFilesClick: () -> Unit,
    onImportFolderClick: () -> Unit,
    onSongClick: (SongEntity) -> Unit,
    onShuffleAll: () -> Unit,
    onPlayNext: (SongEntity) -> Unit,
    onAddToQueue: (SongEntity) -> Unit,
    onToggleFavorite: (SongEntity) -> Unit,
    onAddToPlaylist: (SongEntity) -> Unit
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        if (uiState.isSyncing) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
            )
        }

        if (uiState.allSongsCount == 0) {
            EmptyLibraryState(
                hasAudioPermission = uiState.hasAudioPermission,
                isSyncing = uiState.isSyncing,
                bottomPadding = bottomContentPadding,
                onRequestPermission = onRequestPermissionClick,
                onSyncClick = onSyncClick,
                onImportFilesClick = onImportFilesClick,
                onImportFolderClick = onImportFolderClick
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = 12.dp,
                    bottom = bottomContentPadding + 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header row inside Songs panel: M3 Expressive Shuffle pill left + Sort squircle right
                item(key = "songs_quick_actions") {
                    val shuffleInteraction = remember { MutableInteractionSource() }
                    val shufflePressed by shuffleInteraction.collectIsPressedAsState()
                    val shuffleCorner by animateDpAsState(
                        targetValue = if (shufflePressed) 14.dp else 22.dp,
                        animationSpec = ExpressiveMotion.bouncySpatialSpring(),
                        label = "shufflePillCorner"
                    )
                    val shuffleScale by animateFloatAsState(
                        targetValue = if (shufflePressed) 0.95f else 1f,
                        animationSpec = ExpressiveMotion.bouncySpatialSpring(),
                        label = "shufflePillScale"
                    )

                    val sortInteraction = remember { MutableInteractionSource() }
                    val sortPressed by sortInteraction.collectIsPressedAsState()
                    val sortCorner by animateDpAsState(
                        targetValue = if (sortPressed) 12.dp else 22.dp,
                        animationSpec = ExpressiveMotion.bouncySpatialSpring(),
                        label = "sortBtnCorner"
                    )
                    val sortScale by animateFloatAsState(
                        targetValue = if (sortPressed) 0.93f else 1f,
                        animationSpec = ExpressiveMotion.bouncySpatialSpring(),
                        label = "sortBtnScale"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val shuffleShape = RoundedCornerShape(shuffleCorner)
                        Surface(
                            shape = shuffleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .height(44.dp)
                                .graphicsLayer {
                                    scaleX = shuffleScale
                                    scaleY = shuffleScale
                                }
                                .clip(shuffleShape)
                                .clickable(
                                    interactionSource = shuffleInteraction,
                                    indication = androidx.compose.material3.ripple(),
                                    onClick = onShuffleAll
                                )
                                .testTag("songs_shuffle_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Shuffle",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        Box {
                            val sortShape = RoundedCornerShape(sortCorner)
                            Surface(
                                shape = sortShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                modifier = Modifier
                                    .size(44.dp)
                                    .graphicsLayer {
                                        scaleX = sortScale
                                        scaleY = sortScale
                                    }
                                    .clip(sortShape)
                                    .clickable(
                                        interactionSource = sortInteraction,
                                        indication = androidx.compose.material3.ripple()
                                    ) { sortMenuExpanded = true }
                                    .testTag("songs_sort_menu_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Sort,
                                        contentDescription = "Sort order options",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            SortOrderDropdownMenu(
                                expanded = sortMenuExpanded,
                                currentSortOrder = uiState.sortOrder,
                                onSelectSortOrder = onSelectSortOrder,
                                onDismiss = { sortMenuExpanded = false }
                            )
                        }
                    }
                }

                if (uiState.songs.isEmpty() && uiState.searchQuery.isNotBlank()) {
                    item(key = "no_search_matches") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp, horizontal = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No tracks matching \"${uiState.searchQuery}\"",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(
                        items = uiState.songs,
                        key = { it.id }
                    ) { song ->
                        val isCurrent = playbackState.currentSong?.id == song.id
                        SongListItem(
                            song = song,
                            isPlayingCurrent = isCurrent,
                            isActivelyPlaying = isCurrent && playbackState.isPlaying,
                            onClick = { onSongClick(song) },
                            onPlayNext = { onPlayNext(song) },
                            onAddToQueue = { onAddToQueue(song) },
                            onToggleFavorite = { onToggleFavorite(song) },
                            onAddToPlaylist = { onAddToPlaylist(song) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyLibraryState(
    hasAudioPermission: Boolean,
    isSyncing: Boolean,
    bottomPadding: Dp,
    onRequestPermission: () -> Unit,
    onSyncClick: () -> Unit,
    onImportFilesClick: () -> Unit,
    onImportFolderClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 20.dp, end = 20.dp, bottom = bottomPadding),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(68.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.LibraryMusic,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                Text(
                    text = if (hasAudioPermission) "No music synced yet" else "Access device audio",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = if (hasAudioPermission) {
                        "Tap Sync music to scan your device storage, or import audio folders and files directly."
                    } else {
                        "Grant audio access so EchoX can sync your host device's music files, or import songs manually."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(20.dp))

                if (hasAudioPermission) {
                    Button(
                        onClick = onSyncClick,
                        enabled = !isSyncing,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("empty_sync_button")
                    ) {
                        Icon(Icons.Rounded.Sync, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (isSyncing) "Syncing..." else "Sync device music")
                    }
                } else {
                    Button(
                        onClick = onRequestPermission,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("empty_grant_permission_button")
                    ) {
                        Text("Grant audio access")
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onImportFolderClick,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Folder")
                    }
                    OutlinedButton(
                        onClick = onImportFilesClick,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Files")
                    }
                }
            }
        }
    }
}
