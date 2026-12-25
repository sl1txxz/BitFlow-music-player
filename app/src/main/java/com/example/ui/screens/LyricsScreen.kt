package com.example.ui.screens

import android.content.Intent
import android.os.Build
import androidx.core.net.toUri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.lyrics.LyricsContent
import com.example.data.lyrics.LyricsRomanizer
import com.example.data.lyrics.LyricsSource
import com.example.data.lyrics.SyncedLyricWord
import com.example.player.PlaybackUiState
import com.example.ui.components.ExpressiveConnectedButtonGroup
import com.example.ui.components.formatDuration
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.GoogleSansRoundedBoldFontFamily
import com.example.ui.theme.GoogleSansRoundedFontFamily
import com.example.ui.theme.GoogleSansRoundedThinFontFamily
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.LocalPlaybackProgress
import com.example.ui.theme.LyricsBackCircleBg
import com.example.ui.theme.LyricsFloatingDockBg
import com.example.ui.theme.LyricsPlaySquircleIcon
import com.example.ui.theme.LyricsPlaySquircleSurface
import com.example.ui.theme.NowPlayingBerryBase
import com.example.ui.theme.NowPlayingBerryDeep
import com.example.ui.theme.NowPlayingControlSurface
import com.example.ui.theme.NowPlayingDockBackground
import com.example.ui.theme.NowPlayingPlayIcon
import com.example.ui.theme.NowPlayingPlaySurface
import com.example.ui.theme.rememberReducedMotion
import kotlinx.coroutines.delay
import java.net.URLEncoder

private enum class LyricsViewMode {
    SYNCED,
    STATIC
}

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
    onBack: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onQueryTitleChange: (String) -> Unit,
    onQueryArtistChange: (String) -> Unit,
    onSelectSource: (LyricsSource) -> Unit,
    onFetchLyrics: () -> Unit,
    onUseCurrentTrack: () -> Unit,
    onSeekToMs: (Long) -> Unit,
    onSaveCustomLyrics: (String) -> Unit,
    onClearLyrics: () -> Unit,
    onEditTrackInfo: (() -> Unit)? = null,
    transparentBackground: Boolean = false,
    lyricsSongId: Long? = null,
    lyricsOffsetMs: Long = 0L,
    onAdjustLyricsOffset: ((Long) -> Unit)? = null,
    onResetLyricsOffset: (() -> Unit)? = null,
    romanizationEnabled: Boolean = false,
    onToggleRomanization: ((Boolean) -> Unit)? = null
) {
    val context = LocalContext.current
    val reducedMotion = rememberReducedMotion()
    val echoXHaptics = LocalEchoXHaptics.current
    var showEditDialog by remember { mutableStateOf(false) }
    var moreMenuExpanded by remember { mutableStateOf(false) }
    var searchPanelExpanded by rememberSaveable { mutableStateOf(false) }
    var viewMode by rememberSaveable { mutableStateOf(LyricsViewMode.SYNCED) }
    var lyricsEntered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { lyricsEntered = true }

    val activeSong = playbackState.currentSong
    val revealKey = lyricsEntered to (activeSong?.id ?: -1L)
    var extractedTint by remember(activeSong?.id) { mutableStateOf(NowPlayingBerryBase) }
    LaunchedEffect(activeSong?.effectiveArtUri) {
        extractedTint = extractDarkTintFromArt(context, activeSong?.effectiveArtUri) ?: NowPlayingBerryBase
    }
    val animatedBaseBg by animateColorAsState(
        targetValue = extractedTint,
        animationSpec = ExpressiveMotion.snappyTween(280, reducedMotion = reducedMotion),
        label = "lyricsBg"
    )
    val deeperTint = remember(animatedBaseBg) {
        Color(
            red = (animatedBaseBg.red * 0.78f).coerceIn(0f, 1f),
            green = (animatedBaseBg.green * 0.78f).coerceIn(0f, 1f),
            blue = (animatedBaseBg.blue * 0.78f).coerceIn(0f, 1f),
            alpha = 1f
        )
    }
    val bgBrush = remember(animatedBaseBg, deeperTint) {
        Brush.verticalGradient(
            colors = listOf(animatedBaseBg, deeperTint, NowPlayingBerryDeep)
        )
    }

    val isSameAsCurrentSong = activeSong != null &&
        (lyricsSongId == null || lyricsSongId == activeSong.id) &&
        queryTitle.trim().equals(activeSong.title.trim(), ignoreCase = true)

    var tappedJumpTarget by remember(activeSong?.id, lyricsContent?.trackKey) {
        mutableStateOf<Pair<Int, Long>?>(null)
    }
    var tappedJumpSettled by remember(activeSong?.id, lyricsContent?.trackKey) {
        mutableStateOf(false)
    }
    LaunchedEffect(tappedJumpTarget) {
        tappedJumpSettled = false
        if (tappedJumpTarget != null) {
            delay(800L)
            tappedJumpSettled = true
        }
    }

    val liveProgressState = LocalPlaybackProgress.current?.collectAsStateWithLifecycle()
    val currentPosMs = liveProgressState?.value?.positionMs ?: playbackState.positionMs
    LaunchedEffect(currentPosMs, tappedJumpTarget, tappedJumpSettled) {
        val jump = tappedJumpTarget
        if (jump != null && tappedJumpSettled && kotlin.math.abs(currentPosMs - jump.second) > 60L) {
            tappedJumpTarget = null
        }
    }

    val activeLineIndex by remember(
        lyricsContent,
        isSameAsCurrentSong,
        liveProgressState,
        playbackState.positionMs,
        playbackState.isPlaying,
        lyricsOffsetMs
    ) {
        derivedStateOf {
            val posMs = (liveProgressState?.value?.positionMs ?: playbackState.positionMs) + lyricsOffsetMs
            val lines = lyricsContent?.syncedLines.orEmpty()
            if (!isSameAsCurrentSong || lines.isEmpty()) {
                -1
            } else {
                val jump = tappedJumpTarget
                val toleranceMs = if (tappedJumpSettled) 60L else 650L
                if (jump != null &&
                    jump.first in lines.indices &&
                    kotlin.math.abs((liveProgressState?.value?.positionMs ?: playbackState.positionMs) - jump.second) <= toleranceMs
                ) {
                    jump.first
                } else {
                    findActiveSyncedLineIndex(
                        lines = lines,
                        positionMs = posMs,
                        lookaheadMs = if (playbackState.isPlaying) 180L else 0L
                    )
                }
            }
        }
    }

    val adjustedPosMs = (currentPosMs + lyricsOffsetMs).coerceAtLeast(0L)
    val smoothPosMs = rememberSmoothLyricPositionMs(
        key = activeSong?.id to lyricsContent?.trackKey,
        positionMs = adjustedPosMs,
        isPlaying = playbackState.isPlaying,
        enabled = lyricsContent?.isSynced == true
    )

    val listState = rememberLazyListState()
    var isAutoScrollPaused by remember { mutableStateOf(false) }
    var userHasDragged by remember { mutableStateOf(false) }
    var resumeSyncTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(listState.interactionSource) {
        listState.interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is DragInteraction.Start -> {
                    userHasDragged = true
                    isAutoScrollPaused = true
                }
                is DragInteraction.Stop,
                is DragInteraction.Cancel -> {
                    userHasDragged = false
                }
            }
        }
    }

    LaunchedEffect(isAutoScrollPaused, listState.isScrollInProgress, userHasDragged) {
        if (isAutoScrollPaused && !userHasDragged && !listState.isScrollInProgress) {
            delay(3500L)
            if (!userHasDragged && !listState.isScrollInProgress) {
                isAutoScrollPaused = false
                resumeSyncTrigger++
            }
        }
    }

    LaunchedEffect(activeSong?.id, lyricsContent?.trackKey) {
        isAutoScrollPaused = false
        userHasDragged = false
        tappedJumpTarget = null
        tappedJumpSettled = false
        val lines = lyricsContent?.syncedLines.orEmpty()
        if (lines.isEmpty() || activeLineIndex <= 0) {
            listState.scrollToItem(0, 0)
        } else {
            resumeSyncTrigger++
        }
    }

    LaunchedEffect(
        activeLineIndex,
        viewMode,
        isAutoScrollPaused,
        resumeSyncTrigger,
        lyricsContent?.trackKey
    ) {
        val syncedSize = lyricsContent?.syncedLines?.size ?: 0
        if (viewMode == LyricsViewMode.SYNCED &&
            lyricsContent?.isSynced == true &&
            syncedSize > 0 &&
            activeLineIndex in 0 until syncedSize &&
            !isAutoScrollPaused
        ) {
            listState.smoothScrollToLyricIndex(
                index = activeLineIndex.coerceIn(0, syncedSize - 1),
                reducedMotion = reducedMotion,
                focusFraction = 0.28f
            )
        }
    }

    val showPullPanel = searchPanelExpanded || lyricsContent == null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(if (transparentBackground) Modifier else Modifier.background(bgBrush))
            .testTag("lyrics_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
        ) {
            // Top bar matching screenshot4: Dark circular back button, centered "Lyrics", subtle search & more menu
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredSheetReveal(
                        key = revealKey,
                        delayMs = 0L,
                        reducedMotion = reducedMotion,
                        travelDp = 18f
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = LyricsBackCircleBg.copy(alpha = 0.78f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBack)
                        .align(Alignment.CenterStart)
                        .testTag("lyrics_back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Text(
                    text = "Lyrics",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Medium,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )

                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (searchPanelExpanded) NowPlayingPlaySurface else NowPlayingControlSurface.copy(alpha = 0.65f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable { searchPanelExpanded = !searchPanelExpanded }
                            .testTag("lyrics_search_toggle_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (searchPanelExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                                contentDescription = "Pull lyrics from web",
                                tint = if (searchPanelExpanded) NowPlayingPlayIcon else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Box {
                        Surface(
                            shape = CircleShape,
                            color = NowPlayingControlSurface.copy(alpha = 0.65f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable { moreMenuExpanded = true }
                                .testTag("lyrics_more_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = "Lyrics options",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = moreMenuExpanded,
                            onDismissRequest = { moreMenuExpanded = false },
                            containerColor = NowPlayingDockBackground,
                            tonalElevation = 0.dp,
                            shadowElevation = 12.dp,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f))
                        ) {
                            if (onEditTrackInfo != null && activeSong != null) {
                                DropdownMenuItem(
                                    text = { Text("Search / Edit Track Info", color = Color.White) },
                                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = NowPlayingPlaySurface) },
                                    onClick = {
                                        moreMenuExpanded = false
                                        onEditTrackInfo()
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Paste / Edit lyrics", color = Color.White) },
                                leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null, tint = NowPlayingPlaySurface) },
                                onClick = {
                                    moreMenuExpanded = false
                                    showEditDialog = true
                                }
                            )
                            if (activeSong != null && !isSameAsCurrentSong) {
                                DropdownMenuItem(
                                    text = { Text("Load playing track", color = Color.White) },
                                    leadingIcon = { Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = NowPlayingPlaySurface) },
                                    onClick = {
                                        moreMenuExpanded = false
                                        onUseCurrentTrack()
                                    }
                                )
                            }
                            if (lyricsContent != null) {
                                DropdownMenuItem(
                                    text = { Text("Clear cached lyrics", color = Color.White) },
                                    leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = NowPlayingPlaySurface) },
                                    onClick = {
                                        moreMenuExpanded = false
                                        onClearLyrics()
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // M3 Expressive Connected Synced / Static Button Group
            ExpressiveConnectedButtonGroup(
                items = LyricsViewMode.entries,
                selectedItem = viewMode,
                labelProvider = { mode ->
                    if (mode == LyricsViewMode.SYNCED) "Synced" else "Static"
                },
                onSelect = { selected ->
                    viewMode = selected
                    if (selected == LyricsViewMode.SYNCED) {
                        isAutoScrollPaused = false
                        resumeSyncTrigger++
                    }
                },
                testTagProvider = { mode -> "lyrics_mode_${mode.name.lowercase()}" },
                selectedContainerColor = NowPlayingPlaySurface,
                selectedContentColor = NowPlayingPlayIcon,
                unselectedContainerColor = NowPlayingControlSurface.copy(alpha = 0.72f),
                unselectedContentColor = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredSheetReveal(
                        key = revealKey,
                        delayMs = 55L,
                        reducedMotion = reducedMotion,
                        travelDp = 24f
                    )
                    .padding(horizontal = 20.dp, vertical = 4.dp)
            )

            if (lyricsContent?.hasWordByWordSync == true) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = NowPlayingPlaySurface.copy(alpha = 0.18f),
                        modifier = Modifier.testTag("lyrics_word_synced_badge")
                    ) {
                        Text(
                            text = "Word-synced",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = NowPlayingPlaySurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            if (lyricsContent != null) {
                LyricsExtrasBar(
                    lyricsOffsetMs = lyricsOffsetMs,
                    romanizationEnabled = romanizationEnabled,
                    onAdjustOffset = onAdjustLyricsOffset,
                    onResetOffset = onResetLyricsOffset,
                    onToggleRomanization = onToggleRomanization
                )
            } else {
                Spacer(Modifier.height(6.dp))
            }

            // Collapsible Online Lyrics Pull Panel (Search Title, Artist, Multi-Website Sources)
            AnimatedVisibility(
                visible = showPullPanel,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = NowPlayingDockBackground.copy(alpha = 0.85f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = queryTitle,
                                onValueChange = onQueryTitleChange,
                                label = { Text("Song title", color = Color.White.copy(alpha = 0.72f)) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = NowPlayingPlaySurface,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                                    cursorColor = NowPlayingPlaySurface
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("lyrics_title_input")
                            )
                            OutlinedTextField(
                                value = queryArtist,
                                onValueChange = onQueryArtistChange,
                                label = { Text("Artist", color = Color.White.copy(alpha = 0.72f)) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = NowPlayingPlaySurface,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                                    cursorColor = NowPlayingPlaySurface
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("lyrics_artist_input")
                            )
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(LyricsSource.entries, key = { it.name }) { src ->
                                FilterChip(
                                    selected = selectedSource == src,
                                    onClick = { onSelectSource(src) },
                                    label = { Text(src.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NowPlayingPlaySurface,
                                        selectedLabelColor = NowPlayingPlayIcon,
                                        containerColor = NowPlayingControlSurface.copy(alpha = 0.65f),
                                        labelColor = Color.White
                                    ),
                                    border = null,
                                    modifier = Modifier.testTag("lyrics_source_${src.name.lowercase()}")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onFetchLyrics()
                                    if (lyricsContent != null) searchPanelExpanded = false
                                },
                                enabled = queryTitle.isNotBlank() && !isFetching,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NowPlayingPlaySurface,
                                    contentColor = NowPlayingPlayIcon
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("lyrics_fetch_button")
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(if (isFetching) "Searching..." else "Pull Lyrics", fontWeight = FontWeight.SemiBold)
                            }

                            OutlinedButton(
                                onClick = { showEditDialog = true },
                                enabled = queryTitle.isNotBlank(),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Paste")
                            }
                        }

                        if (onEditTrackInfo != null && activeSong != null) {
                            OutlinedButton(
                                onClick = onEditTrackInfo,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("lyrics_edit_track_info_button")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Search / Edit Track Info")
                            }
                        }

                        if (queryTitle.isNotBlank()) {
                            WebLyricsQuickLinks(
                                title = queryTitle,
                                artist = queryArtist,
                                onOpenUrl = { url ->
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
                                    }
                                }
                            )
                        }
                    }
                }
            }

            if (isFetching) {
                LinearProgressIndicator(
                    color = NowPlayingPlaySurface,
                    trackColor = Color.White.copy(alpha = 0.18f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }

            errorMessage?.let { err ->
                Surface(
                    color = NowPlayingDockBackground.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodyMedium,
                        color = NowPlayingPlaySurface,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            // Scrolling Expressive Lyrics Body matching screenshot4
            val floatingControlsClearance = if (activeSong != null) 168.dp else 28.dp
            if (lyricsContent == null && isFetching) {
                ShiftLyricsSkeleton(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = 24.dp,
                            end = 24.dp,
                            top = 18.dp,
                            bottom = bottomContentPadding + floatingControlsClearance
                        )
                )
            } else if (lyricsContent == null && errorMessage == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = 28.dp,
                            end = 28.dp,
                            bottom = bottomContentPadding + floatingControlsClearance
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Lyrics,
                            contentDescription = null,
                            tint = NowPlayingPlaySurface,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Ready to pull lyrics",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Tap Pull Lyrics above to fetch time-synced or static lyrics from LRCLIB, Genius, AZLyrics, Lyrics.ovh, or Lyrist.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.72f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else if (lyricsContent != null) {
                AnimatedContent(
                    targetState = viewMode,
                    transitionSpec = {
                        if (reducedMotion) {
                            fadeIn(ExpressiveMotion.snappyTween(140, reducedMotion = true)) togetherWith
                                fadeOut(ExpressiveMotion.snappyTween(120, reducedMotion = true))
                        } else {
                            (slideInVertically(
                                animationSpec = ExpressiveMotion.sheetRiseSpring(reducedMotion = false),
                                initialOffsetY = { it / 14 }
                            ) + scaleIn(
                                initialScale = 0.96f,
                                animationSpec = ExpressiveMotion.sheetRiseSpring(reducedMotion = false)
                            ) + fadeIn(ExpressiveMotion.snappyTween(200, reducedMotion = false))) togetherWith (
                                slideOutVertically(
                                    animationSpec = ExpressiveMotion.sheetCloseTween(160, reducedMotion = false),
                                    targetOffsetY = { -it / 18 }
                                ) + fadeOut(ExpressiveMotion.snappyTween(140, reducedMotion = false))
                            )
                        }
                    },
                    label = "lyricsModeCrossfade",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .staggeredSheetReveal(
                            key = revealKey,
                            delayMs = 105L,
                            reducedMotion = reducedMotion,
                            travelDp = 32f
                        )
                ) { activeMode ->
                    val linesToShow = remember(lyricsContent.trackKey, lyricsContent.plainLyrics, lyricsContent.syncedLines) {
                        if (lyricsContent.plainLyrics.isNotBlank()) {
                            lyricsContent.plainLyrics.split("\n").filter { it.isNotBlank() }
                        } else {
                            lyricsContent.syncedLines.map { it.text }
                        }
                    }
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 20.dp,
                            bottom = bottomContentPadding + floatingControlsClearance + 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .lyricsEdgeFadeMask(topFade = 0.05f, bottomFade = 0.16f)
                            .testTag("lyrics_list")
                    ) {
                        if (activeMode == LyricsViewMode.SYNCED && lyricsContent.isSynced) {
                            itemsIndexed(
                                items = lyricsContent.syncedLines,
                                key = { idx, line -> "${lyricsContent.trackKey}_synced_${idx}_${line.timeMs}" },
                                contentType = { _, _ -> "synced_lyric" }
                            ) { idx, line ->
                                val isActive = idx == activeLineIndex
                                val distance = if (activeLineIndex >= 0) kotlin.math.abs(idx - activeLineIndex) else 0
                                val targetAlpha = when {
                                    isAutoScrollPaused -> 0.84f
                                    activeLineIndex < 0 -> 0.82f
                                    else -> LINE_FALLOFF_ALPHA_PHONE.getOrElse(distance) {
                                        LINE_FALLOFF_ALPHA_PHONE.last()
                                    }
                                }
                                val targetBlur = if (
                                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                                    !reducedMotion &&
                                    !isAutoScrollPaused &&
                                    activeLineIndex >= 0
                                ) {
                                    LINE_FALLOFF_BLUR.getOrElse(distance) { LINE_FALLOFF_BLUR.last() }
                                } else 0.dp
                                val animAlpha by animateFloatAsState(
                                    targetValue = targetAlpha,
                                    animationSpec = tween(if (reducedMotion) 0 else 320, easing = SHIFT_LYRIC_EASING),
                                    label = "lyricAlpha"
                                )
                                val animBlur by animateDpAsState(
                                    targetValue = targetBlur,
                                    animationSpec = tween(if (reducedMotion) 0 else 320, easing = SHIFT_LYRIC_EASING),
                                    label = "lyricBlur"
                                )
                                val lineScale by animateFloatAsState(
                                    targetValue = if (isActive) 1.02f else 0.96f,
                                    animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.78f, stiffness = 340f),
                                    label = "lyricScale"
                                )
                                val lineLiftDp by animateDpAsState(
                                    targetValue = if (isActive) (-2).dp else 0.dp,
                                    animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.80f, stiffness = 340f),
                                    label = "lyricLift"
                                )
                                val interaction = remember { MutableInteractionSource() }
                                val pressed by interaction.collectIsPressedAsState()
                                val pressScale by animateFloatAsState(
                                    targetValue = if (pressed) 0.95f else 1f,
                                    animationSpec = tween(if (reducedMotion) 0 else 120),
                                    label = "lyricPress"
                                )

                                if (line.isInterlude) {
                                    AnimatedVisibility(
                                        visible = isActive,
                                        enter = if (reducedMotion) fadeIn(snap()) else fadeIn(tween(240)) + expandVertically(spring(dampingRatio = 0.82f, stiffness = 360f)),
                                        exit = if (reducedMotion) fadeOut(snap()) else fadeOut(tween(180)) + shrinkVertically(tween(220))
                                    ) {
                                        ShiftGapDots(
                                            color = Color.White,
                                            isPlaying = playbackState.isPlaying && !reducedMotion,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                                        )
                                    }
                                } else {
                                    val lineStyle = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = GoogleSansRoundedBoldFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 25.5.sp,
                                        lineHeight = 32.5.sp
                                    )
                                    val romanized = remember(line.text, romanizationEnabled) {
                                        if (romanizationEnabled) LyricsRomanizer.romanizeOrNull(line.text)?.takeIf { it != line.text } else null
                                    }
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .animateItem()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(
                                                interactionSource = interaction,
                                                indication = null,
                                                enabled = isSameAsCurrentSong,
                                                onClick = {
                                                    echoXHaptics.perform(EchoXHapticAction.LYRIC_TAP)
                                                    val seekTarget = (line.timeMs - lyricsOffsetMs).coerceAtLeast(0L)
                                                    tappedJumpSettled = false
                                                    tappedJumpTarget = idx to seekTarget
                                                    isAutoScrollPaused = false
                                                    userHasDragged = false
                                                    resumeSyncTrigger++
                                                    onSeekToMs(seekTarget)
                                                }
                                            )
                                            .padding(horizontal = 4.dp, vertical = 4.dp)
                                            .graphicsLayer {
                                                alpha = animAlpha
                                                val s = lineScale * pressScale
                                                scaleX = s
                                                scaleY = s
                                                translationY = lineLiftDp.toPx()
                                                transformOrigin = TransformOrigin(0f, 0.5f)
                                            }
                                            .then(
                                                if (animBlur > 0.2.dp && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                                    Modifier.blur(animBlur, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                                                } else Modifier
                                            )
                                            .testTag(if (isActive) "lyrics_active_line" else "lyrics_inactive_line_$idx")
                                    ) {
                                        if (isActive) {
                                            ShiftSweptLyricLine(
                                                line = line,
                                                nextLineTimeMs = lyricsContent.syncedLines.getOrNull(idx + 1)?.timeMs,
                                                positionMsProvider = { smoothPosMs },
                                                style = lineStyle,
                                                color = Color.White,
                                                dimAlpha = UNSUNG_ALPHA,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        } else {
                                                val rtl = isRtlLyricText(line.text)
                                                Text(
                                                    text = line.text,
                                                    style = lineStyle.copy(
                                                        fontFamily = GoogleSansRoundedThinFontFamily,
                                                        fontWeight = FontWeight.Thin,
                                                        textAlign = if (rtl) TextAlign.Right else TextAlign.Left,
                                                        textDirection = if (rtl) TextDirection.Rtl else TextDirection.Ltr
                                                    ),
                                                    color = Color.White,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                            if (!romanized.isNullOrBlank()) {
                                                Text(
                                                    text = romanized,
                                                    fontFamily = GoogleSansRoundedFontFamily,
                                                    fontSize = 14.5.sp,
                                                    lineHeight = 19.sp,
                                                    color = NowPlayingPlaySurface.copy(alpha = if (isActive) 0.95f else 0.72f),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(top = 3.dp)
                                                        .testTag("lyrics_romanized_line_$idx")
                                                )
                                            }
                                    }
                                }
                            }
                        } else {
                            itemsIndexed(
                                items = linesToShow,
                                key = { idx, _ -> "${lyricsContent.trackKey}_static_$idx" },
                                contentType = { _, _ -> "static_lyric" }
                            ) { idx, line ->
                                val romanized = remember(line, romanizationEnabled) {
                                    if (romanizationEnabled) LyricsRomanizer.romanizeOrNull(line)?.takeIf { it != line } else null
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    val rtl = isRtlLyricText(line)
                                    Text(
                                        text = line,
                                        fontFamily = GoogleSansRoundedBoldFontFamily,
                                        fontSize = 23.sp,
                                        lineHeight = 30.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = if (rtl) TextAlign.Right else TextAlign.Left,
                                        color = Color.White.copy(alpha = 0.9f),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (!romanized.isNullOrBlank()) {
                                        Text(
                                            text = romanized,
                                            fontFamily = GoogleSansRoundedFontFamily,
                                            fontSize = 14.sp,
                                            lineHeight = 18.sp,
                                            color = NowPlayingPlaySurface.copy(alpha = 0.85f),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 2.dp)
                                                .testTag("lyrics_static_romanized_$idx")
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "lyrics_source_badge") {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Source: ${lyricsContent.sourceName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.55f),
                                modifier = Modifier.padding(horizontal = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Bottom Floating Play/Pause Squircle + Dark Squiggly Seek Pill Bar (matching screenshot4)
        if (activeSong != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .staggeredSheetReveal(
                        key = revealKey,
                        delayMs = 155L,
                        reducedMotion = reducedMotion,
                        travelDp = 38f
                    )
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                animatedBaseBg.copy(alpha = 0.85f),
                                NowPlayingBerryDeep.copy(alpha = 0.96f)
                            )
                        )
                    )
                    .padding(bottom = bottomContentPadding + 14.dp, top = 20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedVisibility(
                        visible = isAutoScrollPaused && viewMode == LyricsViewMode.SYNCED && lyricsContent?.isSynced == true && activeLineIndex >= 0,
                        enter = fadeIn(ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion)) +
                            scaleIn(initialScale = 0.92f, animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion)),
                        exit = fadeOut(ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion)) +
                            scaleOut(targetScale = 0.92f, animationSpec = ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion))
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = NowPlayingDockBackground.copy(alpha = 0.92f),
                            modifier = Modifier
                                .padding(bottom = 10.dp)
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable {
                                    isAutoScrollPaused = false
                                    resumeSyncTrigger++
                                }
                                .testTag("lyrics_resume_autoscroll_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Resume synced scrolling",
                                    tint = NowPlayingPlaySurface,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Re-sync lyrics",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // Floating M3 Expressive Play/Pause button (circle paused <-> squircle playing)
                    val playInteraction = remember { MutableInteractionSource() }
                    val playPressed by playInteraction.collectIsPressedAsState()
                    val playCorner by animateDpAsState(
                        targetValue = when {
                            playPressed -> 14.dp
                            playbackState.isPlaying -> 20.dp
                            else -> 36.dp
                        },
                        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
                        label = "lyricsPlayCorner"
                    )
                    val playScale by animateFloatAsState(
                        targetValue = if (playPressed) 0.93f else 1f,
                        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
                        label = "lyricsPlayScale"
                    )
                    val playAlpha by animateFloatAsState(
                        targetValue = if (playPressed) 0.86f else 1f,
                        animationSpec = ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion),
                        label = "lyricsPlayAlpha"
                    )
                    val playShape = RoundedCornerShape(playCorner)
                    Surface(
                        shape = playShape,
                        color = LyricsPlaySquircleSurface,
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .size(72.dp)
                            .graphicsLayer {
                                scaleX = playScale
                                scaleY = playScale
                                alpha = playAlpha
                            }
                            .clip(playShape)
                            .clickable(
                                interactionSource = playInteraction,
                                indication = androidx.compose.material3.ripple(),
                                onClick = onTogglePlayPause
                            )
                            .testTag("lyrics_play_pause_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AnimatedContent(
                                targetState = playbackState.isPlaying,
                                transitionSpec = {
                                    (scaleIn(initialScale = 0.84f, animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion)) +
                                        fadeIn(ExpressiveMotion.snappyTween(160, reducedMotion = reducedMotion))) togetherWith
                                        (scaleOut(targetScale = 0.84f, animationSpec = ExpressiveMotion.snappyTween(120, reducedMotion = reducedMotion)) +
                                            fadeOut(ExpressiveMotion.snappyTween(120, reducedMotion = reducedMotion)))
                                },
                                label = "lyricsPlayIcon"
                            ) { playing ->
                                Icon(
                                    imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (playing) "Pause" else "Play",
                                    tint = LyricsPlaySquircleIcon,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    LyricsFloatingSeekDock(
                        playbackState = playbackState,
                        onSeekToMs = { targetMs ->
                            tappedJumpTarget = null
                            tappedJumpSettled = false
                            onSeekToMs(targetMs)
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
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LyricsExtrasBar(
    lyricsOffsetMs: Long,
    romanizationEnabled: Boolean,
    onAdjustOffset: ((Long) -> Unit)?,
    onResetOffset: (() -> Unit)?,
    onToggleRomanization: ((Boolean) -> Unit)?
) {
    val offsetSec = lyricsOffsetMs / 1000.0
    val offsetLabel = if (lyricsOffsetMs == 0L) "0.0s" else String.format(java.util.Locale.US, "%+.1fs", offsetSec)

    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp)
            .testTag("lyrics_extras_bar"),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
    ) {
        if (onAdjustOffset != null) {
            Surface(
                shape = CircleShape,
                color = NowPlayingControlSurface.copy(alpha = 0.68f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    TextButton(
                        onClick = { onAdjustOffset(-500L) },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        modifier = Modifier.testTag("lyrics_offset_minus_500")
                    ) {
                        Text("-0.5", color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                    TextButton(
                        onClick = { onAdjustOffset(-100L) },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        modifier = Modifier.testTag("lyrics_offset_minus_100")
                    ) {
                        Text("-0.1", color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                    Text(
                        text = offsetLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (lyricsOffsetMs == 0L) Color.White.copy(alpha = 0.8f) else NowPlayingPlaySurface,
                        modifier = Modifier
                            .clickable(enabled = lyricsOffsetMs != 0L && onResetOffset != null) {
                                onResetOffset?.invoke()
                            }
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                            .testTag("lyrics_offset_value")
                    )
                    TextButton(
                        onClick = { onAdjustOffset(100L) },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        modifier = Modifier.testTag("lyrics_offset_plus_100")
                    ) {
                        Text("+0.1", color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                    TextButton(
                        onClick = { onAdjustOffset(500L) },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        modifier = Modifier.testTag("lyrics_offset_plus_500")
                    ) {
                        Text("+0.5", color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        if (onToggleRomanization != null) {
            FilterChip(
                selected = romanizationEnabled,
                onClick = { onToggleRomanization(!romanizationEnabled) },
                label = { Text("Romanize") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = NowPlayingPlaySurface,
                    selectedLabelColor = NowPlayingPlayIcon,
                    selectedLeadingIconColor = NowPlayingPlayIcon,
                    containerColor = NowPlayingControlSurface.copy(alpha = 0.68f),
                    labelColor = Color.White,
                    iconColor = Color.White
                ),
                border = null,
                modifier = Modifier.testTag("lyrics_romanize_toggle")
            )
        }
    }
}

@Composable
private fun WordSyncedLyricText(
    words: List<SyncedLyricWord>,
    playbackState: PlaybackUiState,
    fontSizeSp: Float,
    lyricsOffsetMs: Long = 0L
) {
    val liveProgress = rememberLivePlaybackProgress(playbackState)
    val posMs = liveProgress.positionMs + lyricsOffsetMs
    val wordAnnotated = remember(words, posMs) {
        buildAnnotatedString {
            words.forEach { word ->
                val spoken = word.timeMs <= posMs + 120L
                withStyle(
                    SpanStyle(
                        color = if (spoken) {
                            Color.White
                        } else {
                            Color.White.copy(alpha = 0.45f)
                        }
                    )
                ) {
                    append(word.text)
                }
            }
        }
    }
    Text(
        text = wordAnnotated,
        fontFamily = GoogleSansRoundedBoldFontFamily,
        fontSize = fontSizeSp.sp,
        lineHeight = (fontSizeSp + 7.5f).sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun LyricsFloatingSeekDock(
    playbackState: PlaybackUiState,
    onSeekToMs: (Long) -> Unit
) {
    val liveProgress = rememberLivePlaybackProgress(playbackState)
    val duration = liveProgress.durationMs.coerceAtLeast(1L)
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    val currentFraction = if (isDragging) {
        dragFraction
    } else {
        (liveProgress.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    }

    Surface(
        shape = RoundedCornerShape(32.dp),
        color = LyricsFloatingDockBg.copy(alpha = 0.94f),
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formatDuration(
                    if (isDragging) (dragFraction * duration).toLong() else liveProgress.positionMs
                ),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                modifier = Modifier.width(42.dp)
            )

            SquigglySeekBar(
                progress = currentFraction,
                isPlaying = playbackState.isPlaying,
                isScrubbing = isDragging,
                activeColor = NowPlayingPlaySurface,
                inactiveColor = Color.White.copy(alpha = 0.25f),
                onScrubStart = { fraction ->
                    isDragging = true
                    dragFraction = fraction
                },
                onScrubMove = { fraction ->
                    dragFraction = fraction
                },
                onScrubEnd = { fraction ->
                    isDragging = false
                    onSeekToMs((fraction * duration).toLong())
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
                    .testTag("lyrics_squiggly_bar")
            )

            Text(
                text = formatDuration(duration),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                textAlign = TextAlign.End,
                modifier = Modifier.width(42.dp)
            )
        }
    }
}

@Composable
private fun WebLyricsQuickLinks(
    title: String,
    artist: String,
    onOpenUrl: (String) -> Unit
) {
    val sites = remember(title, artist) {
        val q = URLEncoder.encode("$artist $title".trim(), "UTF-8")
        listOf(
            "NetEase" to "https://music.163.com/#/search/m/?s=$q&type=1",
            "Genius" to "https://genius.com/search?q=$q",
            "AZLyrics" to "https://search.azlyrics.com/search.php?q=$q",
            "Musixmatch" to "https://www.musixmatch.com/search/$q"
        )
    }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(sites) { (name, url) ->
            AssistChip(
                onClick = { onOpenUrl(url) },
                label = { Text(name, color = Color.White) },
                leadingIcon = {
                    Icon(
                        Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = NowPlayingPlaySurface,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )
        }
    }
}

internal fun findActiveSyncedLineIndex(
    lines: List<com.example.data.lyrics.SyncedLyricLine>,
    positionMs: Long,
    lookaheadMs: Long = 180L
): Int {
    if (lines.isEmpty() || positionMs < 0L) return -1
    val threshold = positionMs + lookaheadMs
    var candidate = -1
    for (i in lines.indices) {
        if (lines[i].timeMs <= threshold) {
            candidate = i
        }
    }
    return candidate
}


