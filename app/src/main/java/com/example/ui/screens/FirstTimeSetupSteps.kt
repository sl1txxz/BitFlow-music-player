package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.lyrics.LyricsSource
import com.example.player.EqualizerSpec
import com.example.ui.MusicLibraryUiState
import com.example.ui.theme.HomeStyle

@Composable
internal fun ProfileSetupStep(
    uiState: MusicLibraryUiState,
    onHomeUserNameChange: (String) -> Unit,
    onPickAvatar: () -> Unit,
    onClearAvatar: () -> Unit,
    onHomeStyleChange: (HomeStyle) -> Unit
) {
    var nameDraft by rememberSaveable(uiState.homeUserName) {
        mutableStateOf(uiState.homeUserName)
    }

    SetupStepPageContainer(testTag = "setup_step_profile") {
        SetupStepHeading(
            title = "Home Profile",
            subtitle = "Personalize your Home greeting header, optional profile photo, and Home layout style."
        )

        // Live Home greeting card preview
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(56.dp)
                ) {
                    if (!uiState.homeUserAvatarUri.isNullOrBlank()) {
                        AsyncImage(
                            model = uiState.homeUserAvatarUri,
                            contentDescription = "Selected profile avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            val initial = nameDraft.trim().firstOrNull()?.uppercaseChar()
                            if (initial != null) {
                                Text(
                                    text = initial.toString(),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Good evening, ${nameDraft.trim().ifEmpty { "Listener" }}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${uiState.homeStyle.label.replaceFirstChar { it.uppercase() }} Home layout",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        SetupSectionCard(
            title = "Display Name & Avatar",
            subtitle = "Shown on your Home greeting card.",
            icon = Icons.Rounded.Person
        ) {
            OutlinedTextField(
                value = nameDraft,
                onValueChange = { incoming ->
                    val trimmedLen = incoming.take(40)
                    nameDraft = trimmedLen
                    onHomeUserNameChange(trimmedLen)
                },
                label = { Text("Your Name") },
                placeholder = { Text("Listener") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("setup_name_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onPickAvatar,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("setup_avatar_button")
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (uiState.homeUserAvatarUri.isNullOrBlank()) "Pick Avatar" else "Change Avatar")
                }

                if (!uiState.homeUserAvatarUri.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = onClearAvatar,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("setup_clear_avatar_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear avatar", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Clear")
                    }
                }
            }
        }

        SetupSectionCard(
            title = "Home Layout",
            subtitle = "Switch between Classic quick-action pills or the editorial BitFlow Home showcase.",
            icon = Icons.Rounded.Home
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HomeStyle.entries.forEach { style ->
                    val selected = uiState.homeStyle == style
                    val title = if (style == HomeStyle.DEFAULT) "Default" else "BitFlow"
                    val desc = if (style == HomeStyle.DEFAULT) {
                        "Quick-action pills & collage"
                    } else {
                        "Editorial showcase & cards"
                    }
                    Surface(
                        onClick = { onHomeStyleChange(style) },
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        },
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("setup_home_style_${style.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LyricsSetupStep(
    uiState: MusicLibraryUiState,
    onAutoFetchLyricsChange: (Boolean) -> Unit,
    onSelectLyricsSource: (LyricsSource) -> Unit,
    onPreferLocalLyricsChange: (Boolean) -> Unit,
    onPickLrcFolder: () -> Unit,
    onClearLrcFolder: () -> Unit,
    onLyricsRomanizationChange: (Boolean) -> Unit
) {
    val folderDisplay = remember(uiState.lrcFolderUri) {
        uiState.lrcFolderUri?.let { raw ->
            runCatching {
                Uri.parse(raw).lastPathSegment?.substringAfterLast(':')?.ifBlank { "Selected folder" }
            }.getOrNull() ?: "Selected folder"
        } ?: "Not selected"
    }

    SetupStepPageContainer(testTag = "setup_step_lyrics") {
        SetupStepHeading(
            title = "Lyrics & Local .lrc",
            subtitle = "Choose where synced lyrics come from, link an offline .lrc folder, and turn on optional romanization."
        )

        SetupSectionCard(
            title = "Online Lyrics Fetching",
            subtitle = "Automatically find synced lyrics while playing tracks.",
            icon = Icons.Rounded.Lyrics
        ) {
            SetupToggleRow(
                title = "Auto-Fetch Lyrics",
                subtitle = "Look up lyrics automatically when a song starts",
                checked = uiState.autoFetchLyrics,
                onCheckedChange = onAutoFetchLyricsChange,
                testTag = "setup_auto_fetch_lyrics_switch"
            )

            Text(
                text = "Preferred Source",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LyricsSource.entries.forEach { source ->
                    val selected = uiState.preferredLyricsSource == source
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectLyricsSource(source) },
                        label = { Text(source.label) },
                        leadingIcon = if (selected) {
                            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("setup_lyrics_source_${source.name.lowercase()}")
                    )
                }
            }
        }

        SetupSectionCard(
            title = "Offline .lrc & Translation",
            subtitle = "Use sidecar .lrc files or embedded audio tags first, and optionally transliterate non-Latin lyrics.",
            icon = Icons.Rounded.FolderOpen
        ) {
            SetupToggleRow(
                title = "Prefer Local & Embedded Lyrics",
                subtitle = "Check audio tags and your .lrc folder before online sources",
                checked = uiState.preferLocalLyrics,
                onCheckedChange = onPreferLocalLyricsChange,
                testTag = "setup_prefer_local_lyrics_switch"
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(
                            text = "Sidecar .lrc Folder",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = folderDisplay,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = onPickLrcFolder,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("setup_lrc_folder_button")
                        ) {
                            Text(if (uiState.lrcFolderUri == null) "Choose Folder" else "Change")
                        }
                        if (!uiState.lrcFolderUri.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = onClearLrcFolder,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("setup_clear_lrc_folder_button")
                            ) {
                                Text("Clear")
                            }
                        }
                    }
                }
            }

            SetupToggleRow(
                title = "Romanize Lyrics",
                subtitle = "Show romaji/romanized subtitles under Japanese, Korean & Chinese lines",
                checked = uiState.lyricsRomanizationEnabled,
                onCheckedChange = onLyricsRomanizationChange,
                testTag = "setup_romanization_switch"
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AudioAndReliabilitySetupStep(
    uiState: MusicLibraryUiState,
    onApplyEqPreset: (EqualizerSpec.Preset) -> Unit,
    onShakeToShuffleChange: (Boolean) -> Unit,
    onHapticsEnabledChange: (Boolean) -> Unit,
    onRequestBackgroundReadiness: () -> Unit,
    onOpenBatterySettings: () -> Unit
) {
    val activeEqLabel = if (uiState.eqEnabled) uiState.eqPreset else "Flat"
    val allBackgroundReady = uiState.hasNotificationPermission && uiState.isIgnoringBatteryOptimizations

    SetupStepPageContainer(testTag = "setup_step_audio") {
        SetupStepHeading(
            title = "Audio, Gestures & Battery",
            subtitle = "Pick a starting 12-band equalizer curve, configure shake-to-shuffle, and keep playback alive in the background."
        )

        SetupSectionCard(
            title = "12-Band Equalizer Quick Preset",
            subtitle = if (uiState.eqEnabled) {
                "Active curve: ${uiState.eqPreset} (customize bands anytime in Equalizer)"
            } else {
                "Currently Flat (EQ bypassed until you pick a tuned curve)"
            },
            icon = Icons.Rounded.Equalizer
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EqualizerSpec.PRESETS.forEach { preset ->
                    val selected = activeEqLabel.equals(preset.name, ignoreCase = true)
                    val safeTag = preset.name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
                    FilterChip(
                        selected = selected,
                        onClick = { onApplyEqPreset(preset) },
                        label = { Text(preset.name) },
                        leadingIcon = if (selected) {
                            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("setup_eq_preset_$safeTag")
                    )
                }
            }
        }

        SetupSectionCard(
            title = "Gestures & Haptics",
            subtitle = "Quick interactions while listening.",
            icon = Icons.Rounded.Shuffle
        ) {
            SetupToggleRow(
                title = "Shake to Shuffle",
                subtitle = "Give your phone a quick shake to jump to a random track",
                checked = uiState.shakeToShuffleEnabled,
                onCheckedChange = onShakeToShuffleChange,
                testTag = "setup_shake_shuffle_switch"
            )
            SetupToggleRow(
                title = "Haptic Feedback",
                subtitle = "Tactile taps on player controls, scrubbers, and sliders",
                checked = uiState.hapticsEnabled,
                onCheckedChange = onHapticsEnabledChange,
                testTag = "setup_haptics_switch"
            )
        }

        SetupSectionCard(
            title = "Background Playback Readiness",
            subtitle = "Android needs notification access and unrestricted battery mode so music never stops when your screen turns off.",
            icon = Icons.Rounded.BatteryChargingFull
        ) {
            ReadinessStatusRow(
                icon = Icons.Rounded.NotificationsActive,
                label = "Media Notification Permission",
                ready = uiState.hasNotificationPermission,
                readyText = "Allowed",
                pendingText = "Needed for lockscreen controls"
            )
            ReadinessStatusRow(
                icon = Icons.Rounded.BatteryChargingFull,
                label = "Battery Optimization",
                ready = uiState.isIgnoringBatteryOptimizations,
                readyText = "Unrestricted",
                pendingText = "Restricted — may pause playback"
            )

            if (allBackgroundReady) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "All set! BitFlow is ready for uninterrupted background playback.",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onRequestBackgroundReadiness,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("setup_battery_button")
                    ) {
                        Text("Allow Background Play")
                    }
                    OutlinedButton(
                        onClick = onOpenBatterySettings,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("setup_battery_settings_button")
                    ) {
                        Text("Settings")
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadinessStatusRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    ready: Boolean,
    readyText: String,
    pendingText: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (ready) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (ready) readyText else pendingText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (ready) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = if (ready) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                contentDescription = if (ready) "Ready" else "Action recommended",
                tint = if (ready) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
