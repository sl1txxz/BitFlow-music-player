package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.lyrics.LyricsContent
import com.example.data.lyrics.LyricsSource
import com.example.player.PlaybackUiState
import com.example.ui.components.AlbumArtwork
import java.net.URLEncoder

@Composable
fun LyricsScreen(
    playbackState: PlaybackUiState,
    lyricsContent: LyricsContent?,
    isFetching: Boolean,
    errorMessage: String?,
    selectedSource: LyricsSource,
    queryTitle: String,
    queryArtist: String,
    bottomContentPadding: Dp,
    onQueryTitleChange: (String) -> Unit,
    onQueryArtistChange: (String) -> Unit,
    onSelectSource: (LyricsSource) -> Unit,
    onFetchLyrics: () -> Unit,
    onUseCurrentTrack: () -> Unit,
    onSeekToMs: (Long) -> Unit,
    onSaveCustomLyrics: (String) -> Unit,
    onClearLyrics: () -> Unit
) {
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }

    val activeSong = playbackState.currentSong
    val isSameAsCurrentSong = activeSong != null &&
        queryTitle.trim().equals(activeSong.title.trim(), ignoreCase = true)

    val activeLineIndex = remember(lyricsContent, playbackState.positionMs, isSameAsCurrentSong) {
        val lines = lyricsContent?.syncedLines.orEmpty()
        if (!isSameAsCurrentSong || lines.isEmpty()) -1
        else lines.indexOfLast { it.timeMs <= playbackState.positionMs + 250L }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(activeLineIndex) {
        if (activeLineIndex >= 2) {
            listState.animateScrollToItem((activeLineIndex - 1).coerceAtLeast(0))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("lyrics_screen")
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Lyrics", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = if (lyricsContent != null) {
                        "Source: ${lyricsContent.sourceName}${if (lyricsContent.isSynced) " • Time-synced" else ""}"
                    } else {
                        "Pull synced or full lyrics from web sources"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (lyricsContent != null) {
                IconButton(
                    onClick = { showEditDialog = true },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit lyrics")
                }
                IconButton(
                    onClick = onClearLyrics,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear cached lyrics")
                }
            }
        }

        // Now Playing Track Banner or Quick-Fill
        if (activeSong != null) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AlbumArtwork(
                        artUri = activeSong.artUri,
                        contentDescription = activeSong.title,
                        shape = RoundedCornerShape(10.dp),
                        iconSize = 22.dp,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeSong.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = activeSong.artist,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (!isSameAsCurrentSong) {
                        AssistChip(
                            onClick = onUseCurrentTrack,
                            label = { Text("Load playing") },
                            leadingIcon = {
                                Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        // Search inputs + Website Source selector
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = queryTitle,
                    onValueChange = onQueryTitleChange,
                    label = { Text("Song title") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("lyrics_title_input")
                )
                OutlinedTextField(
                    value = queryArtist,
                    onValueChange = onQueryArtistChange,
                    label = { Text("Artist") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("lyrics_artist_input")
                )
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(LyricsSource.entries) { src ->
                    FilterChip(
                        selected = selectedSource == src,
                        onClick = { onSelectSource(src) },
                        label = { Text(src.label) },
                        modifier = Modifier.testTag("lyrics_source_${src.name.lowercase()}")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onFetchLyrics,
                    enabled = queryTitle.isNotBlank() && !isFetching,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("lyrics_fetch_button")
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (isFetching) "Searching..." else "Pull Lyrics")
                }

                OutlinedButton(
                    onClick = { showEditDialog = true },
                    enabled = queryTitle.isNotBlank(),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Paste")
                }
            }
        }

        if (isFetching) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        errorMessage?.let { err ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (queryTitle.isNotBlank()) {
                        Text(
                            text = "Open directly on lyrics websites:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        WebLyricsQuickLinks(
                            title = queryTitle,
                            artist = queryArtist,
                            onOpenUrl = { url ->
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                }
                            }
                        )
                    }
                }
            }
        }

        // Lyrics Body
        if (lyricsContent == null && !isFetching && errorMessage == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 24.dp, end = 24.dp, bottom = bottomContentPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.Lyrics,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Ready to pull lyrics",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Play a song or enter a title & artist above to fetch synced or plain lyrics from LRCLIB, Lyrics.ovh, or Lyrist.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    if (queryTitle.isNotBlank()) {
                        Spacer(Modifier.height(16.dp))
                        WebLyricsQuickLinks(
                            title = queryTitle,
                            artist = queryArtist,
                            onOpenUrl = { url ->
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                }
                            }
                        )
                    }
                }
            }
        } else if (lyricsContent != null) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 12.dp,
                    bottom = bottomContentPadding + 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (lyricsContent.isSynced) {
                    itemsIndexed(lyricsContent.syncedLines) { idx, line ->
                        val isActive = idx == activeLineIndex
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isActive) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surface.copy(alpha = 0f)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = isSameAsCurrentSong) {
                                    onSeekToMs(line.timeMs)
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = line.text,
                                style = if (isActive) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f)
                            )
                        }
                    }
                } else {
                    val paragraphs = lyricsContent.plainLyrics.split("\n")
                    itemsIndexed(paragraphs) { _, line ->
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                item(key = "lyrics_web_footer") {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "More sources",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    WebLyricsQuickLinks(
                        title = lyricsContent.title,
                        artist = lyricsContent.artist,
                        onOpenUrl = { url ->
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                        }
                    )
                }
            }
        }
    }

    if (showEditDialog) {
        var draft by remember(lyricsContent) {
            mutableStateOf(lyricsContent?.plainLyrics.orEmpty())
        }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit or paste lyrics") },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = { Text("Paste plain text or [mm:ss.xx] LRC") },
                    minLines = 6,
                    maxLines = 12,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = draft.isNotBlank(),
                    onClick = {
                        onSaveCustomLyrics(draft)
                        showEditDialog = false
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun WebLyricsQuickLinks(
    title: String,
    artist: String,
    onOpenUrl: (String) -> Unit
) {
    val q = URLEncoder.encode("$artist $title".trim(), "UTF-8")
    val sites = listOf(
        "Genius" to "https://genius.com/search?q=$q",
        "AZLyrics" to "https://search.azlyrics.com/search.php?q=$q",
        "Musixmatch" to "https://www.musixmatch.com/search/$q"
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(sites) { (name, url) ->
            AssistChip(
                onClick = { onOpenUrl(url) },
                label = { Text(name) },
                leadingIcon = {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            )
        }
    }
}
