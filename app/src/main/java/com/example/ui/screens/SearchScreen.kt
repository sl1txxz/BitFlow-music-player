package com.example.ui.screens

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
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.SongEntity
import com.example.data.model.AlbumGroup
import com.example.data.model.ArtistGroup
import com.example.player.PlaybackUiState
import com.example.ui.MusicLibraryUiState
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.ui.graphics.Brush
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.ContextualSelectionTopBarHost
import com.example.ui.components.SongListItem
import com.example.ui.glass.LiquidGlassSegmentedStrip
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.glass.LiquidGlassTopBar
import com.example.ui.glass.LiquidGlassVariant
import com.example.ui.glass.LocalLiquidGlassAppearance

private enum class SearchScope(val label: String) {
    ALL("All"),
    SONGS("Songs"),
    ALBUMS("Albums"),
    ARTISTS("Artists")
}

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
    onAddToPlaylist: (SongEntity) -> Unit,
    onEditTrackInfo: (SongEntity) -> Unit,
    onOpenSettings: () -> Unit = {}
) {
    var scope by rememberSaveable { mutableStateOf(SearchScope.ALL) }
    val q = uiState.searchQuery.trim()
    val glassAppearance = LocalLiquidGlassAppearance.current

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
    val quickPicks = remember(uiState.recentSongs) { uiState.recentSongs.take(10) }

    val searchListState = rememberLazyListState()

    val searchBarContent: @Composable () -> Unit = {
        val searchShape = RoundedCornerShape(24.dp)
        if (glassAppearance.enabled) {
            LiquidGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(48.dp),
                variant = LiquidGlassVariant.SMOKED,
                cornerRadius = 24.dp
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
                        tint = glassAppearance.onSmokedContent.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (uiState.searchQuery.isEmpty()) {
                            Text(
                                text = "Songs, artists, albums, composers...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = glassAppearance.onSmokedContent.copy(alpha = 0.65f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = uiState.searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = glassAppearance.onSmokedContent
                            ),
                            cursorBrush = SolidColor(glassAppearance.pastelPillSurface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_screen_input")
                        )
                    }
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = glassAppearance.onSmokedContent
                            )
                        }
                    }
                }
            }
        } else {
            Surface(
                shape = searchShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .height(48.dp)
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
                                text = "Songs, artists, albums, composers...",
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
                                .testTag("search_screen_input")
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
    }

    val searchListContent: @Composable (Dp) -> Unit = { topPadding ->
        LazyColumn(
            state = searchListState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = topPadding,
                bottom = bottomContentPadding + 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (q.isEmpty()) {
                if (quickPicks.isEmpty()) {
                    item(key = "search_empty_library") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Sync your device audio library to start searching tracks.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    item(key = "quick_picks_header") {
                        Text(
                            text = "Quick Picks",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 6.dp, bottom = 8.dp)
                        )
                    }
                    itemsIndexed(
                        items = quickPicks,
                        key = { _, song -> "qp_${song.id}" },
                        contentType = { _, _ -> "song" }
                    ) { _, song ->
                        val isCurrent = playbackState.currentSong?.id == song.id
                        SongListItem(
                            song = song,
                            isPlayingCurrent = isCurrent,
                            isActivelyPlaying = isCurrent && playbackState.isPlaying,
                            onClick = { onSongClick(song, quickPicks) },
                            onPlayNext = { onPlayNext(song) },
                            onAddToQueue = { onAddToQueue(song) },
                            onToggleFavorite = { onToggleFavorite(song) },
                            onAddToPlaylist = { onAddToPlaylist(song) },
                            onEditTrackInfo = onEditTrackInfo
                        )
                    }
                }
            } else {
                val showArtists = (scope == SearchScope.ALL || scope == SearchScope.ARTISTS) && matchingArtists.isNotEmpty()
                val showAlbums = (scope == SearchScope.ALL || scope == SearchScope.ALBUMS) && matchingAlbums.isNotEmpty()
                val showSongs = (scope == SearchScope.ALL || scope == SearchScope.SONGS) && uiState.songs.isNotEmpty()

                if (showArtists) {
                    item(key = "artists_header") {
                        Text(
                            text = "Artists (${matchingArtists.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
                        )
                    }
                    itemsIndexed(
                        items = matchingArtists,
                        key = { _, artist -> "art_${artist.artistName}" },
                        contentType = { _, _ -> "artist" }
                    ) { _, artist ->
                        val cardShape = RoundedCornerShape(16.dp)
                        Surface(
                            shape = cardShape,
                            color = if (glassAppearance.enabled) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(cardShape)
                                .clickable { onArtistClick(artist) }
                                .minimumInteractiveComponentSize()
                                .testTag("search_artist_${artist.artistName}")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(artist.artistName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${artist.songCount} songs • ${artist.albumCount} albums",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                if (showAlbums) {
                    item(key = "albums_header") {
                        Text(
                            text = "Albums (${matchingAlbums.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
                        )
                    }
                    itemsIndexed(
                        items = matchingAlbums,
                        key = { _, album -> "alb_${album.albumKey}" },
                        contentType = { _, _ -> "album" }
                    ) { _, album ->
                        val cardShape = RoundedCornerShape(16.dp)
                        Surface(
                            shape = cardShape,
                            color = if (glassAppearance.enabled) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(cardShape)
                                .clickable { onAlbumClick(album) }
                                .minimumInteractiveComponentSize()
                                .testTag("search_album_${album.albumKey}")
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AlbumArtwork(
                                    artUri = album.artUri,
                                    contentDescription = album.title,
                                    shape = RoundedCornerShape(10.dp),
                                    iconSize = 22.dp,
                                    modifier = Modifier.size(46.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(album.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "${album.artist} • ${album.songCount} tracks",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(Icons.Rounded.Album, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                if (showSongs) {
                    item(key = "songs_header") {
                        Text(
                            text = "Songs (${uiState.songs.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
                        )
                    }
                    itemsIndexed(
                        items = uiState.songs,
                        key = { _, song -> "s_${song.id}" },
                        contentType = { _, _ -> "song" }
                    ) { _, song ->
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

                if (!showArtists && !showAlbums && !showSongs) {
                    item(key = "search_no_results") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 44.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No results found for \"$q\"",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (glassAppearance.enabled) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("search_screen")
        ) {
            searchListContent(192.dp)

            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.background.copy(alpha = 0.24f),
                                Color.Transparent
                            )
                        )
                    )
            ) {
                ContextualSelectionTopBarHost(scopeSongs = uiState.songs) {
                    LiquidGlassTopBar(
                        title = "Search",
                        subtitle = if (q.isEmpty()) "All audio" else "${uiState.songs.size} matches",
                        leadingIcon = Icons.Rounded.Search,
                        leadingContentDescription = "Cycle search scope",
                        onLeadingClick = {
                            val nextIdx = (SearchScope.entries.indexOf(scope) + 1) % SearchScope.entries.size
                            scope = SearchScope.entries[nextIdx]
                        },
                        trailingIcon = Icons.Rounded.MoreHoriz,
                        trailingContentDescription = "Settings",
                        trailingTestTag = "search_settings_button",
                        onTrailingClick = onOpenSettings
                    )
                }
                searchBarContent()
                Spacer(Modifier.height(8.dp))
                LiquidGlassSegmentedStrip(
                    items = SearchScope.entries,
                    selectedItem = scope,
                    labelProvider = { it.label },
                    onSelect = { scope = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    testTagProvider = { "search_scope_${it.name.lowercase()}" }
                )
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("search_screen")
        ) {
            ContextualSelectionTopBarHost(scopeSongs = uiState.songs) {
                Text(
                    text = "Search",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 6.dp)
                )
            }
            searchBarContent()
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = SearchScope.entries,
                    key = { it.name }
                ) { item ->
                    FilterChip(
                        selected = scope == item,
                        onClick = { scope = item },
                        label = { Text(item.label) }
                    )
                }
            }
            Box(modifier = Modifier.weight(1f)) {
                searchListContent(4.dp)
            }
        }
    }
}
