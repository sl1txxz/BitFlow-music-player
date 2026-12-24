package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.SongEntity
import com.example.data.model.AlbumGroup
import com.example.data.model.ArtistGroup
import com.example.player.PlaybackUiState
import androidx.compose.foundation.BorderStroke
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.ContextualSelectionTopBarHost
import com.example.ui.components.SongListItem
import com.example.ui.components.formatDuration
import com.example.ui.theme.LocalIsMiuixUi
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun AlbumsGridContent(
    albums: List<AlbumGroup>,
    bottomContentPadding: Dp,
    onAlbumClick: (AlbumGroup) -> Unit,
    gridState: LazyGridState = rememberLazyGridState()
) {
    if (albums.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = bottomContentPadding + 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No albums available yet.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Adaptive(minSize = 156.dp),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = bottomContentPadding + 20.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("albums_grid")
    ) {
        items(
            items = albums,
            key = { it.albumKey },
            contentType = { "album_grid_card" }
        ) { album ->
            val isMiuix = LocalIsMiuixUi.current
            val cardShape = RoundedCornerShape(if (isMiuix) 16.dp else 20.dp)
            Surface(
                shape = cardShape,
                color = if (isMiuix) MiuixTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                border = if (isMiuix) BorderStroke(0.5.dp, MiuixTheme.colorScheme.dividerLine.copy(alpha = 0.55f)) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .clickable { onAlbumClick(album) }
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    AlbumArtwork(
                        artUri = album.artUri,
                        contentDescription = album.title,
                        shape = RoundedCornerShape(14.dp),
                        iconSize = 42.dp,
                        decodeSizePx = 420,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = album.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = album.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${album.songCount} ${if (album.songCount == 1) "track" else "tracks"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun ArtistsListContent(
    artists: List<ArtistGroup>,
    bottomContentPadding: Dp,
    onArtistClick: (ArtistGroup) -> Unit,
    listState: LazyListState = rememberLazyListState()
) {
    if (artists.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = bottomContentPadding + 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No artists available yet.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = bottomContentPadding + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("artists_list")
    ) {
        items(
            items = artists,
            key = { it.artistName },
            contentType = { "artist_row" }
        ) { artist ->
            val isMiuix = LocalIsMiuixUi.current
            val cardShape = RoundedCornerShape(if (isMiuix) 14.dp else 18.dp)
            Surface(
                shape = cardShape,
                color = if (isMiuix) MiuixTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                border = if (isMiuix) BorderStroke(0.5.dp, MiuixTheme.colorScheme.dividerLine.copy(alpha = 0.55f)) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .clickable { onArtistClick(artist) }
                    .minimumInteractiveComponentSize()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!artist.artUri.isNullOrBlank()) {
                        AlbumArtwork(
                            artUri = artist.artUri,
                            contentDescription = artist.artistName,
                            shape = CircleShape,
                            iconSize = 24.dp,
                            modifier = Modifier.size(50.dp)
                        )
                    } else {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = artist.artistName,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = artist.artistName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${artist.songCount} ${if (artist.songCount == 1) "song" else "songs"} • ${artist.albumCount} ${if (artist.albumCount == 1) "album" else "albums"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AlbumDetailScreen(
    albumTitle: String,
    albumArtist: String,
    artUri: String?,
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
    onEditTrackInfo: (SongEntity) -> Unit
) {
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
                    text = albumTitle,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        val albumListState = rememberLazyListState()
        LazyColumn(
            state = albumListState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                bottom = bottomContentPadding + 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "album_hero") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AlbumArtwork(
                        artUri = artUri,
                        contentDescription = albumTitle,
                        shape = RoundedCornerShape(24.dp),
                        iconSize = 64.dp,
                        decodeSizePx = 560,
                        modifier = Modifier.size(170.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = albumTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$albumArtist • ${songs.size} tracks • ${formatDuration(songs.sumOf { it.durationMs })}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))
                    val isMiuix = LocalIsMiuixUi.current
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onShuffleAll(songs) },
                            enabled = songs.isNotEmpty(),
                            shape = if (isMiuix) {
                                RoundedCornerShape(14.dp)
                            } else {
                                RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp, topEnd = 8.dp, bottomEnd = 8.dp)
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Shuffle")
                        }
                        FilledTonalButton(
                            onClick = { onPlayAll(songs) },
                            enabled = songs.isNotEmpty(),
                            shape = if (isMiuix) {
                                RoundedCornerShape(14.dp)
                            } else {
                                RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp, topEnd = 24.dp, bottomEnd = 24.dp)
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Play all")
                        }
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
                    onEditTrackInfo = onEditTrackInfo
                )
            }
        }
    }
}

@Composable
fun ArtistDetailScreen(
    artistName: String,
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
    onEditTrackInfo: (SongEntity) -> Unit
) {
    CollectionSongsDetailScreen(
        title = artistName,
        songs = songs,
        playbackState = playbackState,
        bottomContentPadding = bottomContentPadding,
        onBack = onBack,
        onPlayAll = onPlayAll,
        onShuffleAll = onShuffleAll,
        onSongClick = onSongClick,
        onPlayNext = onPlayNext,
        onAddToQueue = onAddToQueue,
        onToggleFavorite = onToggleFavorite,
        onAddToPlaylist = onAddToPlaylist,
        onEditTrackInfo = onEditTrackInfo
    )
}
