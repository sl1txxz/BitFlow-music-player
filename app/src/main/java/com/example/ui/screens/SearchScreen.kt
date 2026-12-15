package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SongEntity
import com.example.data.model.AlbumGroup
import com.example.data.model.ArtistGroup
import com.example.player.PlaybackUiState
import com.example.ui.MusicLibraryUiState
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.SongListItem
import com.example.ui.theme.LocalEchoXExtendedColors

@Composable
fun SearchScreen(
    uiState: MusicLibraryUiState,
    playbackState: PlaybackUiState,
    bottomContentPadding: Dp,
    onSearchQueryChange: (String) -> Unit,
    onSongClick: (SongEntity, List<SongEntity>) -> Unit,
    onAlbumClick: (AlbumGroup) -> Unit,
    onArtistClick: (ArtistGroup) -> Unit,
    onPlayNext: (SongEntity) -> Unit,
    onAddToQueue: (SongEntity) -> Unit,
    onToggleFavorite: (SongEntity) -> Unit,
    onAddToPlaylist: (SongEntity) -> Unit
) {
    val extendedColors = LocalEchoXExtendedColors.current
    val bgBrush = Brush.verticalGradient(
        colors = listOf(extendedColors.libraryBgTop, extendedColors.libraryBgBottom)
    )

    val q = uiState.searchQuery.trim()
    val matchingAlbums = remember(uiState.albums, q) {
        if (q.isEmpty()) emptyList()
        else uiState.albums.filter {
            it.title.contains(q, ignoreCase = true) || it.artist.contains(q, ignoreCase = true)
        }
    }
    val matchingArtists = remember(uiState.artists, q) {
        if (q.isEmpty()) emptyList()
        else uiState.artists.filter { it.artistName.contains(q, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .testTag("search_screen")
    ) {
        Text(
            text = "Search",
            fontSize = 32.sp,
            fontWeight = FontWeight.Normal,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 10.dp)
        )

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Songs, artists, albums, composers...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedBorderColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .testTag("search_tab_input")
        )

        Spacer(Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 12.dp)
        ) {
            if (q.isEmpty()) {
                val recentOrAll = uiState.recentSongs.ifEmpty { uiState.songs }.take(15)
                if (recentOrAll.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 24.dp, end = 24.dp, bottom = bottomContentPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Sync your library from Home or Library Settings to search songs, albums, and artists.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 12.dp,
                            end = 12.dp,
                            top = 14.dp,
                            bottom = bottomContentPadding + 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item(key = "quick_discover") {
                            Text(
                                text = "Quick Picks",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                            )
                        }
                        items(recentOrAll, key = { "qp_${it.id}" }) { song ->
                            val isCurrent = playbackState.currentSong?.id == song.id
                            SongListItem(
                                song = song,
                                isPlayingCurrent = isCurrent,
                                isActivelyPlaying = isCurrent && playbackState.isPlaying,
                                onClick = { onSongClick(song, recentOrAll) },
                                onPlayNext = { onPlayNext(song) },
                                onAddToQueue = { onAddToQueue(song) },
                                onToggleFavorite = { onToggleFavorite(song) },
                                onAddToPlaylist = { onAddToPlaylist(song) }
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 12.dp,
                        end = 12.dp,
                        top = 14.dp,
                        bottom = bottomContentPadding + 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (matchingArtists.isNotEmpty()) {
                        item(key = "search_artists_header") {
                            Text(
                                text = "Artists",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                        item(key = "search_artists_row") {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(matchingArtists, key = { it.artistName }) { artist ->
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = extendedColors.songCardBg,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .clickable { onArtistClick(artist) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            AlbumArtwork(
                                                artUri = artist.artUri,
                                                contentDescription = artist.artistName,
                                                shape = CircleShape,
                                                iconSize = 18.dp,
                                                modifier = Modifier.size(36.dp)
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Text(
                                                text = artist.artistName,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (matchingAlbums.isNotEmpty()) {
                        item(key = "search_albums_header") {
                            Text(
                                text = "Albums",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                        item(key = "search_albums_row") {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(matchingAlbums, key = { it.albumKey }) { album ->
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = extendedColors.songCardBg,
                                        modifier = Modifier
                                            .width(136.dp)
                                            .clip(RoundedCornerShape(20.dp))
                                            .clickable { onAlbumClick(album) }
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            AlbumArtwork(
                                                artUri = album.artUri,
                                                contentDescription = album.title,
                                                shape = RoundedCornerShape(12.dp),
                                                iconSize = 32.dp,
                                                modifier = Modifier.size(116.dp)
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = album.title,
                                                style = MaterialTheme.typography.labelLarge,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item(key = "search_songs_header") {
                        Text(
                            text = "Songs (${uiState.songs.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }

                    if (uiState.songs.isEmpty()) {
                        item(key = "search_songs_empty") {
                            Text(
                                text = "No tracks matching \"$q\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp)
                            )
                        }
                    } else {
                        items(uiState.songs, key = { "sr_${it.id}" }) { song ->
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
                }
            }
        }
    }
}
