/*
 * UI integrated into BitFlow using TagWriter adapted from Retro Music Player
 * (https://github.com/RetroMusicPlayer/RetroMusicPlayer), licensed under GNU GPL v3.0.
 */
package com.example.ui.screens

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.SongEntity
import com.example.data.tags.EditableAudioTags
import com.example.data.tags.TagWriteOutcome
import com.example.data.tags.TagWriter
import com.example.ui.components.AlbumArtwork
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagEditorSheet(
    song: SongEntity,
    onSaveTags: (
        songId: Long,
        tags: EditableAudioTags,
        newCoverUri: Uri?,
        deleteArtwork: Boolean,
        writeToFile: Boolean,
        refetchLyrics: Boolean,
        onResult: (TagWriteOutcome) -> Unit
    ) -> Unit,
    onCommitPendingWrite: (
        pending: TagWriteOutcome.RequiresWritePermission,
        songId: Long,
        tags: EditableAudioTags,
        newCoverUri: Uri?,
        deleteArtwork: Boolean,
        refetchLyrics: Boolean
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var isLoadingTags by remember(song.id) { mutableStateOf(true) }
    var isSaving by remember(song.id) { mutableStateOf(false) }
    var statusMessage by remember(song.id) { mutableStateOf<String?>(null) }

    var loadedTags by remember(song.id) { mutableStateOf(EditableAudioTags.fromSong(song)) }
    var title by remember(song.id) { mutableStateOf(song.title) }
    var artist by remember(song.id) { mutableStateOf(song.artist) }
    var album by remember(song.id) { mutableStateOf(song.album) }
    var albumArtist by remember(song.id) { mutableStateOf(song.albumArtist) }
    var composer by remember(song.id) { mutableStateOf(song.composer) }
    var genre by remember(song.id) { mutableStateOf(song.genre) }
    var year by remember(song.id) { mutableStateOf(if (song.year > 0) song.year.toString() else "") }
    var trackNumber by remember(song.id) { mutableStateOf(if (song.trackNumber > 0) song.trackNumber.toString() else "") }
    var discNumber by remember(song.id) { mutableStateOf("") }
    var comment by remember(song.id) { mutableStateOf("") }
    var lyrics by remember(song.id) { mutableStateOf("") }

    var pendingCoverUri by remember(song.id) { mutableStateOf<Uri?>(null) }
    var deleteArtwork by remember(song.id) { mutableStateOf(false) }
    var writeToFile by remember(song.id) { mutableStateOf(true) }
    var refetchLyrics by remember(song.id) { mutableStateOf(true) }
    var showAdvancedFields by remember(song.id) { mutableStateOf(false) }

    var pendingWritePermission by remember(song.id) {
        mutableStateOf<TagWriteOutcome.RequiresWritePermission?>(null)
    }

    fun currentEditedTags(): EditableAudioTags = loadedTags.copy(
        title = title.trim(),
        artist = artist.trim().ifBlank { "Unknown Artist" },
        album = album.trim().ifBlank { "Unknown Album" },
        albumArtist = albumArtist.trim(),
        composer = composer.trim(),
        genre = genre.trim(),
        year = year.trim(),
        trackNumber = trackNumber.trim(),
        discNumber = discNumber.trim(),
        comment = comment.trim(),
        lyrics = lyrics
    )

    val writePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        val pending = pendingWritePermission
        pendingWritePermission = null
        if (result.resultCode == Activity.RESULT_OK && pending != null) {
            onCommitPendingWrite(
                pending,
                song.id,
                currentEditedTags(),
                pendingCoverUri,
                deleteArtwork,
                refetchLyrics
            )
            isSaving = false
            onDismiss()
        } else {
            pending?.let {
                runCatching { it.stagedCacheFile.delete() }
                runCatching { it.albumArtFile?.delete() }
            }
            statusMessage = "File write permission denied. Tags kept in BitFlow library."
            isSaving = false
        }
    }

    val coverPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { pickedUri ->
        if (pickedUri != null) {
            pendingCoverUri = pickedUri
            deleteArtwork = false
        }
    }

    LaunchedEffect(song.id) {
        isLoadingTags = true
        val tags = TagWriter.readTags(context, song)
        loadedTags = tags
        title = tags.title
        artist = tags.artist
        album = tags.album
        albumArtist = tags.albumArtist
        composer = tags.composer
        genre = tags.genre
        year = tags.year
        trackNumber = tags.trackNumber
        discNumber = tags.discNumber
        comment = tags.comment
        lyrics = tags.lyrics
        isLoadingTags = false
    }

    val previewArtUri = when {
        deleteArtwork -> null
        pendingCoverUri != null -> pendingCoverUri.toString()
        else -> song.effectiveArtUri
    }

    ModalBottomSheet(
        onDismissRequest = { if (!isSaving) onDismiss() },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.testTag("tag_editor_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 680.dp)
                .imePadding()
                .navigationBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Sell,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tag Editor",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val subtitle = buildList {
                        if (loadedTags.fileFormat.isNotBlank()) add(loadedTags.fileFormat)
                        if (loadedTags.bitrateLabel.isNotBlank()) add(loadedTags.bitrateLabel)
                        if (loadedTags.sampleRateLabel.isNotBlank()) add(loadedTags.sampleRateLabel)
                    }.joinToString(" · ").ifBlank { song.displayName.ifBlank { "Audio file metadata" } }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = { if (!isSaving) onDismiss() },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("tag_editor_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close tag editor"
                    )
                }
            }

            if (isLoadingTags) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            Spacer(Modifier.height(6.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // Scrollable form
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Cover art editor row
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AlbumArtwork(
                            artUri = previewArtUri,
                            contentDescription = "Cover art preview for $title",
                            shape = RoundedCornerShape(14.dp),
                            iconSize = 32.dp,
                            decodeSizePx = 320,
                            allowAnimation = true,
                            modifier = Modifier
                                .size(88.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                .testTag("tag_editor_cover_preview")
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    coverPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("tag_editor_pick_cover_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Image,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Change Artwork", maxLines = 1)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        pendingCoverUri = null
                                        deleteArtwork = true
                                    },
                                    enabled = !deleteArtwork,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("tag_editor_remove_cover_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("Remove", maxLines = 1)
                                }
                                if (pendingCoverUri != null || deleteArtwork) {
                                    OutlinedButton(
                                        onClick = {
                                            pendingCoverUri = null
                                            deleteArtwork = false
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("tag_editor_reset_cover_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.RestartAlt,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("Undo", maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }

                // Core tag fields
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    leadingIcon = { Icon(Icons.Rounded.MusicNote, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tag_editor_title_input")
                )

                OutlinedTextField(
                    value = artist,
                    onValueChange = { artist = it },
                    label = { Text("Artist") },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tag_editor_artist_input")
                )

                OutlinedTextField(
                    value = album,
                    onValueChange = { album = it },
                    label = { Text("Album") },
                    leadingIcon = { Icon(Icons.Rounded.Album, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tag_editor_album_input")
                )

                OutlinedTextField(
                    value = albumArtist,
                    onValueChange = { albumArtist = it },
                    label = { Text("Album Artist") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tag_editor_album_artist_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = genre,
                        onValueChange = { genre = it },
                        label = { Text("Genre") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("tag_editor_genre_input")
                    )
                    OutlinedTextField(
                        value = year,
                        onValueChange = { next ->
                            if (next.length <= 4 && next.all { it.isDigit() }) year = next
                        },
                        label = { Text("Year") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(0.7f)
                            .testTag("tag_editor_year_input")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = trackNumber,
                        onValueChange = { next ->
                            if (next.length <= 5 && next.all { it.isDigit() || it == '/' }) trackNumber = next
                        },
                        label = { Text("Track #") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tag_editor_track_input")
                    )
                    OutlinedTextField(
                        value = discNumber,
                        onValueChange = { next ->
                            if (next.length <= 5 && next.all { it.isDigit() || it == '/' }) discNumber = next
                        },
                        label = { Text("Disc #") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tag_editor_disc_input")
                    )
                }

                OutlinedTextField(
                    value = composer,
                    onValueChange = { composer = it },
                    label = { Text("Composer") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tag_editor_composer_input")
                )

                // Collapsible extra embedded tags (Comment & Lyrics)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    onClick = { showAdvancedFields = !showAdvancedFields },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("tag_editor_advanced_toggle")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Comment & Embedded Lyrics",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            imageVector = if (showAdvancedFields) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (showAdvancedFields) "Hide extra tags" else "Show extra tags"
                        )
                    }
                }

                AnimatedVisibility(visible = showAdvancedFields) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = comment,
                            onValueChange = { comment = it },
                            label = { Text("Comment") },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tag_editor_comment_input")
                        )
                        OutlinedTextField(
                            value = lyrics,
                            onValueChange = { lyrics = it },
                            label = { Text("Embedded Lyrics") },
                            minLines = 3,
                            maxLines = 8,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tag_editor_lyrics_input")
                        )
                    }
                }

                // Write options card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Write tags to audio file",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Updates embedded ID3/FLAC/MP4 tags via jaudiotagger",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = writeToFile,
                                onCheckedChange = { writeToFile = it },
                                modifier = Modifier.testTag("tag_editor_write_file_switch")
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Re-fetch lyrics after saving",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = refetchLyrics,
                                onCheckedChange = { refetchLyrics = it },
                                modifier = Modifier.testTag("tag_editor_refetch_lyrics_switch")
                            )
                        }
                    }
                }

                statusMessage?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                Text(
                    text = "Tag writer engine adapted from Retro Music Player (GPL-3.0).",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // Footer actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { if (!isSaving) onDismiss() },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tag_editor_cancel_button")
                ) {
                    Text("Cancel")
                }
                Spacer(Modifier.weight(1f))
                Button(
                    enabled = title.isNotBlank() && !isSaving,
                    onClick = {
                        isSaving = true
                        statusMessage = null
                        val edited = currentEditedTags()
                        onSaveTags(
                            song.id,
                            edited,
                            pendingCoverUri,
                            deleteArtwork,
                            writeToFile,
                            refetchLyrics
                        ) { outcome ->
                            scope.launch {
                                when (outcome) {
                                    is TagWriteOutcome.RequiresWritePermission -> {
                                        pendingWritePermission = outcome
                                        val req = IntentSenderRequest.Builder(outcome.pendingIntent.intentSender).build()
                                        writePermissionLauncher.launch(req)
                                    }
                                    is TagWriteOutcome.Success -> {
                                        isSaving = false
                                        onDismiss()
                                    }
                                    is TagWriteOutcome.Failure -> {
                                        isSaving = false
                                        onDismiss()
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tag_editor_save_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Save,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("Save Tags")
                }
            }
        }
    }
}
