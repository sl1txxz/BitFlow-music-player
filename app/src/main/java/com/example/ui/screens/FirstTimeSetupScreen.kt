package com.example.ui.screens

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.lyrics.LyricsSource
import com.example.data.preferences.NowPlayingSeekBarStyle
import com.example.player.EqualizerSpec
import com.example.ui.MusicLibraryUiState
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.HomeStyle
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.MiniPlayerStyle
import kotlinx.coroutines.launch

internal const val SETUP_TOTAL_STEPS = 6

private val SETUP_STEP_TITLES = listOf(
    "Welcome",
    "Music Library",
    "Look & Theme",
    "Home Profile",
    "Lyrics",
    "Audio & Battery"
)

private val DEFAULT_EXCLUSION_FOLDERS = listOf(
    "Recordings",
    "Ringtones",
    "Notifications",
    "Alarms",
    "WhatsApp Audio",
    "Call"
)

@Composable
fun FirstTimeSetupScreen(
    uiState: MusicLibraryUiState,
    backupRestoredInSetup: Boolean = false,
    isReplayMode: Boolean = false,
    onRestoreBackup: () -> Unit = {},
    onRequestAudioPermission: () -> Unit = {},
    onRescanMusic: () -> Unit = {},
    onImportFolder: () -> Unit = {},
    onImportFiles: () -> Unit = {},
    onImportM3u: () -> Unit = {},
    onToggleFolderBlacklist: (folderName: String, blacklisted: Boolean) -> Unit = { _, _ -> },
    onThemeModeChange: (AppThemeMode) -> Unit = {},
    onDynamicColorChange: (Boolean) -> Unit = {},
    onAlbumArtThemeChange: (Boolean) -> Unit = {},
    onMiuixUiEnabledChange: (Boolean) -> Unit = {},
    onSeekBarStyleChange: (NowPlayingSeekBarStyle) -> Unit = {},
    onMiniPlayerStyleChange: (MiniPlayerStyle) -> Unit = {},
    onHomeUserNameChange: (String) -> Unit = {},
    onPickAvatar: () -> Unit = {},
    onClearAvatar: () -> Unit = {},
    onHomeStyleChange: (HomeStyle) -> Unit = {},
    onAutoFetchLyricsChange: (Boolean) -> Unit = {},
    onSelectLyricsSource: (LyricsSource) -> Unit = {},
    onPreferLocalLyricsChange: (Boolean) -> Unit = {},
    onPickLrcFolder: () -> Unit = {},
    onClearLrcFolder: () -> Unit = {},
    onLyricsRomanizationChange: (Boolean) -> Unit = {},
    onApplyEqPreset: (EqualizerSpec.Preset) -> Unit = {},
    onShakeToShuffleChange: (Boolean) -> Unit = {},
    onHapticsEnabledChange: (Boolean) -> Unit = {},
    onRequestBackgroundReadiness: () -> Unit = {},
    onOpenBatterySettings: () -> Unit = {},
    onFinish: () -> Unit = {},
    onSkip: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { SETUP_TOTAL_STEPS })
    val coroutineScope = rememberCoroutineScope()
    val haptics = LocalEchoXHaptics.current
    val currentStep = pagerState.currentPage

    BackHandler(enabled = currentStep > 0 || isReplayMode) {
        haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
        if (currentStep > 0) {
            coroutineScope.launch { pagerState.animateScrollToPage(currentStep - 1) }
        } else if (isReplayMode) {
            onSkip()
        }
    }

    val colorScheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.surface)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        colorScheme.primary.copy(alpha = 0.14f),
                        colorScheme.surface,
                        colorScheme.surfaceContainerLowest
                    )
                )
            )
            .testTag("setup_wizard_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            SetupTopHeader(
                currentStep = currentStep,
                stepName = SETUP_STEP_TITLES.getOrElse(currentStep) { "" },
                onSkip = {
                    haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                    onSkip()
                }
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                when (page) {
                    0 -> WelcomeSetupStep(
                        backupRestoredInSetup = backupRestoredInSetup,
                        onRestoreBackup = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onRestoreBackup()
                        },
                        onFinish = onFinish,
                        onReviewSteps = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            coroutineScope.launch { pagerState.animateScrollToPage(1) }
                        }
                    )
                    1 -> MusicLibrarySetupStep(
                        uiState = uiState,
                        onRequestAudioPermission = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onRequestAudioPermission()
                        },
                        onRescanMusic = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onRescanMusic()
                        },
                        onImportFolder = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onImportFolder()
                        },
                        onImportFiles = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onImportFiles()
                        },
                        onImportM3u = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onImportM3u()
                        },
                        onToggleFolderBlacklist = { folder, blocked ->
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onToggleFolderBlacklist(folder, blocked)
                        }
                    )
                    2 -> AppearanceSetupStep(
                        uiState = uiState,
                        onThemeModeChange = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onThemeModeChange(it)
                        },
                        onDynamicColorChange = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onDynamicColorChange(it)
                        },
                        onAlbumArtThemeChange = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onAlbumArtThemeChange(it)
                        },
                        onMiuixUiEnabledChange = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onMiuixUiEnabledChange(it)
                        },
                        onSeekBarStyleChange = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onSeekBarStyleChange(it)
                        },
                        onMiniPlayerStyleChange = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onMiniPlayerStyleChange(it)
                        }
                    )
                    3 -> ProfileSetupStep(
                        uiState = uiState,
                        onHomeUserNameChange = onHomeUserNameChange,
                        onPickAvatar = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onPickAvatar()
                        },
                        onClearAvatar = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onClearAvatar()
                        },
                        onHomeStyleChange = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onHomeStyleChange(it)
                        }
                    )
                    4 -> LyricsSetupStep(
                        uiState = uiState,
                        onAutoFetchLyricsChange = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onAutoFetchLyricsChange(it)
                        },
                        onSelectLyricsSource = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onSelectLyricsSource(it)
                        },
                        onPreferLocalLyricsChange = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onPreferLocalLyricsChange(it)
                        },
                        onPickLrcFolder = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onPickLrcFolder()
                        },
                        onClearLrcFolder = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onClearLrcFolder()
                        },
                        onLyricsRomanizationChange = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onLyricsRomanizationChange(it)
                        }
                    )
                    else -> AudioAndReliabilitySetupStep(
                        uiState = uiState,
                        onApplyEqPreset = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onApplyEqPreset(it)
                        },
                        onShakeToShuffleChange = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onShakeToShuffleChange(it)
                        },
                        onHapticsEnabledChange = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onHapticsEnabledChange(it)
                        },
                        onRequestBackgroundReadiness = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onRequestBackgroundReadiness()
                        },
                        onOpenBatterySettings = {
                            haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onOpenBatterySettings()
                        }
                    )
                }
            }

            SetupBottomNavigation(
                currentStep = currentStep,
                isReplayMode = isReplayMode,
                onBack = {
                    if (currentStep > 0) {
                        haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                        coroutineScope.launch { pagerState.animateScrollToPage(currentStep - 1) }
                    }
                },
                onNext = {
                    if (currentStep < SETUP_TOTAL_STEPS - 1) {
                        haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                        coroutineScope.launch { pagerState.animateScrollToPage(currentStep + 1) }
                    }
                },
                onFinish = {
                    haptics.perform(EchoXHapticAction.PREVIEW)
                    onFinish()
                }
            )
        }
    }
}

@Composable
private fun SetupTopHeader(
    currentStep: Int,
    stepName: String,
    onSkip: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "Step ${currentStep + 1} / $SETUP_TOTAL_STEPS",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Text(
                    text = stepName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            TextButton(
                onClick = onSkip,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("setup_skip_button")
            ) {
                Text("Skip")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(SETUP_TOTAL_STEPS) { index ->
                val targetColor = when {
                    index == currentStep -> MaterialTheme.colorScheme.primary
                    index < currentStep -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                    else -> MaterialTheme.colorScheme.surfaceContainerHighest
                }
                val animatedColor by animateColorAsState(targetValue = targetColor, label = "stepPill")
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(animatedColor)
                )
            }
        }
    }
}

@Composable
private fun SetupBottomNavigation(
    currentStep: Int,
    isReplayMode: Boolean,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f),
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (currentStep > 0) {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("setup_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Back")
                    }
                } else if (isReplayMode) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "Setup Replay",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                } else {
                    Spacer(Modifier.width(1.dp))
                }

                if (currentStep < SETUP_TOTAL_STEPS - 1) {
                    Button(
                        onClick = onNext,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("setup_next_button")
                    ) {
                        Text(if (currentStep == 0) "Get Started" else "Continue")
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    Button(
                        onClick = onFinish,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("setup_finish_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Finish Setup")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WelcomeSetupStep(
    backupRestoredInSetup: Boolean,
    onRestoreBackup: () -> Unit,
    onFinish: () -> Unit,
    onReviewSteps: () -> Unit
) {
    SetupStepPageContainer(testTag = "setup_step_welcome") {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_home_default_banner),
                    contentDescription = "BitFlow welcome default banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                0.42f to Color.Transparent,
                                1f to MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.90f)
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "BitFlow",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Lossless Local Music Studio",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Welcome to BitFlow",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Let's scan your music, filter out ringtones or voice memos, customize your look, and tune lyrics and EQ in under a minute.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HighlightPill(Icons.Rounded.MusicNote, "Offline Hi-Fi")
            HighlightPill(Icons.Rounded.Palette, "Custom Themes")
            HighlightPill(Icons.AutoMirrored.Rounded.QueueMusic, "Synced Lyrics")
            HighlightPill(Icons.Rounded.AutoAwesome, "12-Band EQ")
        }

        SetupSectionCard(
            title = "Returning to BitFlow?",
            subtitle = "Restore an exported BitFlow settings JSON backup right away to bring back your theme, player layout, EQ curve, and folder rules.",
            icon = Icons.Rounded.Restore
        ) {
            if (backupRestoredInSetup) {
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
                            text = "Backup restored! You can open BitFlow right now or walk through steps to check device folders and permissions.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onFinish,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("setup_restore_finish_button")
                    ) {
                        Text("Finish & Open")
                    }
                    OutlinedButton(
                        onClick = onReviewSteps,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("setup_restore_review_button")
                    ) {
                        Text("Review Steps")
                    }
                }
            } else {
                OutlinedButton(
                    onClick = onRestoreBackup,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("setup_restore_backup_button")
                ) {
                    Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Restore Backup (.json)")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MusicLibrarySetupStep(
    uiState: MusicLibraryUiState,
    onRequestAudioPermission: () -> Unit,
    onRescanMusic: () -> Unit,
    onImportFolder: () -> Unit,
    onImportFiles: () -> Unit,
    onImportM3u: () -> Unit,
    onToggleFolderBlacklist: (folderName: String, blacklisted: Boolean) -> Unit
) {
    val folderCounts = remember(uiState.allSongsUnfiltered) {
        uiState.allSongsUnfiltered
            .mapNotNull { it.folderName.trim().takeIf { name -> name.isNotEmpty() } }
            .groupingBy { it }
            .eachCount()
    }
    val exclusionFolders = remember(folderCounts, uiState.blacklistedFolders) {
        val seenLower = mutableSetOf<String>()
        val ordered = mutableListOf<String>()
        fun addUnique(name: String) {
            val cleaned = name.trim()
            if (cleaned.isNotEmpty() && seenLower.add(cleaned.lowercase())) {
                ordered.add(cleaned)
            }
        }
        DEFAULT_EXCLUSION_FOLDERS.forEach(::addUnique)
        uiState.blacklistedFolders.sorted().forEach(::addUnique)
        folderCounts.keys.sortedByDescending { folderCounts[it] ?: 0 }.forEach(::addUnique)
        ordered
    }

    SetupStepPageContainer(testTag = "setup_step_music") {
        SetupStepHeading(
            title = "Music Library & Cleanup",
            subtitle = "Grant audio permission to scan your device, exclude noisy folders, or import playlists and music folders directly."
        )

        SetupSectionCard(
            title = "Device Music Scan",
            subtitle = if (uiState.hasAudioPermission) {
                "${uiState.allSongsCount} visible tracks (${uiState.allSongsUnfiltered.size} scanned total)"
            } else {
                "Allow BitFlow to read your device audio files for automatic library discovery."
            },
            icon = Icons.Rounded.LibraryMusic
        ) {
            if (uiState.hasAudioPermission) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Audio Access Granted",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = onRescanMusic,
                        enabled = !uiState.isSyncing,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("setup_rescan_button")
                    ) {
                        if (uiState.isSyncing) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(if (uiState.isSyncing) "Scanning..." else "Rescan")
                    }
                }
            } else {
                Button(
                    onClick = onRequestAudioPermission,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("setup_grant_scan_button")
                ) {
                    Icon(Icons.Rounded.LibraryMusic, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Grant Audio Access & Scan")
                }
            }
        }

        SetupSectionCard(
            title = "Exclude Unwanted Folders",
            subtitle = "Tap any folder below to hide call recordings, ringtones, or voice notes from your library.",
            icon = Icons.Rounded.VisibilityOff
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                exclusionFolders.forEach { folder ->
                    val isBlocked = uiState.blacklistedFolders.any { it.equals(folder, ignoreCase = true) }
                    val count = folderCounts.entries
                        .firstOrNull { it.key.equals(folder, ignoreCase = true) }
                        ?.value
                    val label = if (count != null) "$folder ($count)" else folder
                    val safeTag = folder.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
                    FilterChip(
                        selected = isBlocked,
                        onClick = { onToggleFolderBlacklist(folder, !isBlocked) },
                        label = { Text(label) },
                        leadingIcon = if (isBlocked) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.VisibilityOff,
                                    contentDescription = "Excluded",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("setup_folder_chip_$safeTag")
                    )
                }
            }
        }

        SetupSectionCard(
            title = "Import Folders & Playlists",
            subtitle = "Add specific music directories, individual audio tracks, or existing .m3u / .m3u8 playlists.",
            icon = Icons.Rounded.FolderOpen
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onImportFolder,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("setup_import_folder_button")
                ) {
                    Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Folder")
                }
                FilledTonalButton(
                    onClick = onImportFiles,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("setup_import_files_button")
                ) {
                    Icon(Icons.Rounded.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Audio Files")
                }
            }
            OutlinedButton(
                onClick = onImportM3u,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("setup_import_m3u_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Import .m3u / .m3u8 Playlist")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceSetupStep(
    uiState: MusicLibraryUiState,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onAlbumArtThemeChange: (Boolean) -> Unit,
    onMiuixUiEnabledChange: (Boolean) -> Unit,
    onSeekBarStyleChange: (NowPlayingSeekBarStyle) -> Unit,
    onMiniPlayerStyleChange: (MiniPlayerStyle) -> Unit
) {
    SetupStepPageContainer(testTag = "setup_step_appearance") {
        SetupStepHeading(
            title = "Look & Theme Studio",
            subtitle = "Changes apply live right here so you can preview colors, glass surfaces, and mini-player styles."
        )

        SetupSectionCard(
            title = "Color Theme",
            subtitle = "Choose Light, Dark, or follow your device system theme.",
            icon = Icons.Rounded.Palette
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppThemeMode.entries.forEach { mode ->
                    val selected = uiState.themeMode == mode
                    FilterChip(
                        selected = selected,
                        onClick = { onThemeModeChange(mode) },
                        label = { Text(mode.label) },
                        leadingIcon = if (selected) {
                            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("setup_theme_mode_${mode.name.lowercase()}")
                    )
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                SetupToggleRow(
                    title = "Dynamic Color",
                    subtitle = "Pull accent colors from your wallpaper",
                    checked = uiState.dynamicColor,
                    onCheckedChange = onDynamicColorChange,
                    testTag = "setup_dynamic_color_switch"
                )
            }

            SetupToggleRow(
                title = "Album Art Theme",
                subtitle = if (uiState.miuixUiEnabled) {
                    "Turn off MIUIX UI to enable album art tinting"
                } else {
                    "Tint the app palette from the current track's cover"
                },
                checked = uiState.albumArtTheme,
                enabled = !uiState.miuixUiEnabled,
                onCheckedChange = onAlbumArtThemeChange,
                testTag = "setup_album_art_theme_switch"
            )

            SetupToggleRow(
                title = "MIUIX Glass UI",
                subtitle = "Frosted glass bars and HyperOS-inspired surfaces",
                checked = uiState.miuixUiEnabled,
                onCheckedChange = onMiuixUiEnabledChange,
                testTag = "setup_miuix_switch"
            )
        }

        SetupSectionCard(
            title = "Seek Bar & Mini-Player",
            subtitle = "Fine-tune scrubber animations and the bottom mini-player bar.",
            icon = Icons.Rounded.GraphicEq
        ) {
            Text(
                text = "Seek Bar Style",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NowPlayingSeekBarStyle.entries.forEach { style ->
                    val selected = uiState.seekBarStyle == style
                    FilterChip(
                        selected = selected,
                        onClick = { onSeekBarStyleChange(style) },
                        label = { Text(style.label) },
                        leadingIcon = if (selected) {
                            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("setup_seek_style_${style.name.lowercase()}")
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            Text(
                text = "Mini-Player Style",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniPlayerStyle.entries.forEach { style ->
                    val selected = uiState.miniPlayerStyle == style
                    FilterChip(
                        selected = selected,
                        onClick = { onMiniPlayerStyleChange(style) },
                        label = { Text(style.label) },
                        leadingIcon = if (selected) {
                            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("setup_mini_player_${style.name.lowercase()}")
                    )
                }
            }
        }
    }
}

@Composable
internal fun SetupStepPageContainer(
    testTag: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            content()
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
internal fun SetupStepHeading(
    title: String,
    subtitle: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
internal fun SetupSectionCard(
    title: String,
    subtitle: String? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            content()
        }
    }
}

@Composable
internal fun SetupToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = if (enabled) 1f else 0.45f },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag(testTag)
        )
    }
}

@Composable
private fun HighlightPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}
