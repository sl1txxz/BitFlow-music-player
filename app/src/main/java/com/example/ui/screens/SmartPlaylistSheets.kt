package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.SongEntity
import com.example.data.smart.SmartPlaylistDefinition
import com.example.data.smart.SmartPlaylistEvaluator
import com.example.data.smart.SmartPlaylistOperator
import com.example.data.smart.SmartPlaylistRule
import com.example.data.smart.SmartPlaylistRuleField
import com.example.data.smart.SmartPlaylistSortField
import com.example.ui.components.AlbumArtwork

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartPlaylistRuleBuilderSheet(
    allSongs: List<SongEntity>,
    initial: SmartPlaylistDefinition? = null,
    onDismiss: () -> Unit,
    onSave: (SmartPlaylistDefinition) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var matchAll by remember(initial) { mutableStateOf(initial?.matchAll ?: true) }
    var sortField by remember(initial) { mutableStateOf(initial?.sortField ?: SmartPlaylistSortField.DATE_ADDED) }
    var sortDescending by remember(initial) { mutableStateOf(initial?.sortDescending ?: true) }
    var limitText by remember(initial) {
        mutableStateOf(if ((initial?.limitCount ?: 0) > 0) initial!!.limitCount.toString() else "")
    }
    val rules = remember(initial) {
        mutableStateListOf<SmartPlaylistRule>().apply {
            val seed = initial?.rules.orEmpty()
            if (seed.isEmpty()) {
                add(SmartPlaylistRule(SmartPlaylistRuleField.PLAY_COUNT, SmartPlaylistOperator.GREATER_THAN, "0"))
            } else {
                addAll(seed)
            }
        }
    }

    val draft = SmartPlaylistDefinition(
        id = initial?.id ?: 0L,
        name = name.trim().ifBlank { "Smart Playlist" },
        matchAll = matchAll,
        rules = rules.toList(),
        sortField = sortField,
        sortDescending = sortDescending,
        limitCount = limitText.toIntOrNull()?.coerceAtLeast(0) ?: 0,
        isBuiltIn = false,
        createdAtMs = initial?.createdAtMs ?: System.currentTimeMillis()
    )
    val matchingCount = remember(allSongs, draft.matchAll, rules.toList(), draft.sortField, draft.sortDescending, draft.limitCount) {
        SmartPlaylistEvaluator.evaluate(draft, allSongs).size
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.testTag("smart_playlist_builder_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (initial == null) "New Smart Playlist" else "Edit Smart Playlist",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Playlist name") },
                placeholder = { Text("e.g., Late Night Chill") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("smart_playlist_name_input")
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Matches $matchingCount song${if (matchingCount == 1) "" else "s"} in your library",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("smart_playlist_preview_count")
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Match:", style = MaterialTheme.typography.labelLarge)
                FilterChip(
                    selected = matchAll,
                    onClick = { matchAll = true },
                    label = { Text("All rules") },
                    modifier = Modifier.testTag("smart_match_all_chip")
                )
                FilterChip(
                    selected = !matchAll,
                    onClick = { matchAll = false },
                    label = { Text("Any rule") },
                    modifier = Modifier.testTag("smart_match_any_chip")
                )
            }

            rules.forEachIndexed { index, rule ->
                SmartRuleRow(
                    rule = rule,
                    canRemove = rules.size > 1,
                    onUpdate = { updated -> rules[index] = updated },
                    onRemove = { if (rules.size > 1) rules.removeAt(index) }
                )
            }

            OutlinedButton(
                onClick = {
                    rules.add(
                        SmartPlaylistRule(
                            field = SmartPlaylistRuleField.GENRE,
                            operator = SmartPlaylistOperator.CONTAINS,
                            value = ""
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("smart_add_rule_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add rule")
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            Text("Sort & limit", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SmartPlaylistSortField.entries) { sf ->
                    FilterChip(
                        selected = sortField == sf,
                        onClick = { sortField = sf },
                        label = { Text(sf.label) }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = sortDescending,
                    onClick = { sortDescending = !sortDescending },
                    label = { Text(if (sortDescending) "Descending" else "Ascending") }
                )
                OutlinedTextField(
                    value = limitText,
                    onValueChange = { raw -> limitText = raw.filter { it.isDigit() }.take(4) },
                    label = { Text("Max tracks (optional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(6.dp))
            Button(
                onClick = {
                    onSave(draft.copy(name = name.trim()))
                },
                enabled = name.trim().isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("smart_playlist_save_button")
            ) {
                Text(if (initial == null) "Save Smart Playlist" else "Update Smart Playlist")
            }
        }
    }
}

@Composable
private fun SmartRuleRow(
    rule: SmartPlaylistRule,
    canRemove: Boolean,
    onUpdate: (SmartPlaylistRule) -> Unit,
    onRemove: () -> Unit
) {
    var fieldExpanded by remember { mutableStateOf(false) }
    var opExpanded by remember { mutableStateOf(false) }
    val validOps = remember(rule.field) { SmartPlaylistRule.operatorsFor(rule.field) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    FilledTonalButton(
                        onClick = { fieldExpanded = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text(rule.field.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    DropdownMenu(
                        expanded = fieldExpanded,
                        onDismissRequest = { fieldExpanded = false },
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        SmartPlaylistRuleField.entries.forEach { field ->
                            DropdownMenuItem(
                                text = { Text(field.label) },
                                onClick = {
                                    fieldExpanded = false
                                    val newOp = SmartPlaylistRule.operatorsFor(field).first()
                                    val newVal = if (field.isBoolean) "" else rule.value
                                    onUpdate(rule.copy(field = field, operator = newOp, value = newVal))
                                }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { opExpanded = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text(rule.operator.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    DropdownMenu(
                        expanded = opExpanded,
                        onDismissRequest = { opExpanded = false },
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        validOps.forEach { op ->
                            DropdownMenuItem(
                                text = { Text(op.label) },
                                onClick = {
                                    opExpanded = false
                                    onUpdate(rule.copy(operator = op))
                                }
                            )
                        }
                    }
                }

                if (canRemove) {
                    IconButton(onClick = onRemove) {
                        Icon(
                            Icons.Rounded.Delete,
                            contentDescription = "Remove rule",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            if (!rule.field.isBoolean) {
                OutlinedTextField(
                    value = rule.value,
                    onValueChange = { onUpdate(rule.copy(value = it)) },
                    label = { Text(if (rule.field.isNumeric) "Number" else "Value") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (rule.field.isNumeric) KeyboardType.Number else KeyboardType.Text
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartPlaylistDetailSheet(
    definition: SmartPlaylistDefinition,
    songs: List<SongEntity>,
    onDismiss: () -> Unit,
    onPlayAll: (List<SongEntity>) -> Unit,
    onShuffleAll: (List<SongEntity>) -> Unit,
    onSongClick: (SongEntity, List<SongEntity>) -> Unit,
    onBatchFetchLyrics: (List<SongEntity>) -> Unit,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.testTag("smart_playlist_detail_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = definition.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${songs.size} song${if (songs.size == 1) "" else "s"}" +
                            if (definition.subtitle.isNotBlank()) " • ${definition.subtitle}" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (onEdit != null) {
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("smart_detail_edit_button")) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit smart playlist")
                    }
                }
                if (onDelete != null) {
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("smart_detail_delete_button")) {
                        Icon(
                            Icons.Rounded.Delete,
                            contentDescription = "Delete smart playlist",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onPlayAll(songs) },
                    enabled = songs.isNotEmpty(),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Play")
                }
                FilledTonalButton(
                    onClick = { onShuffleAll(songs) },
                    enabled = songs.isNotEmpty(),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Shuffle")
                }
                IconButton(
                    onClick = { onBatchFetchLyrics(songs) },
                    enabled = songs.isNotEmpty(),
                    modifier = Modifier.testTag("smart_detail_batch_lyrics_button")
                ) {
                    Icon(Icons.Rounded.Lyrics, contentDescription = "Fetch missing lyrics for playlist")
                }
            }

            Spacer(Modifier.height(12.dp))
            if (songs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No songs match these rules yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(songs, key = { it.id }) { song ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSongClick(song, songs) }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AlbumArtwork(
                                artUri = song.effectiveArtUri,
                                contentDescription = song.title,
                                modifier = Modifier.size(44.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = song.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${song.artist} • ${song.album}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
            TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End).padding(bottom = 12.dp)) {
                Text("Close")
            }
        }
    }
}
