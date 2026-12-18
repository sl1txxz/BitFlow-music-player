package com.example.ui.screens

import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.DragInteraction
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.lyrics.LyricsContent
import com.example.data.lyrics.LyricsSource
import com.example.player.PlaybackUiState
import com.example.ui.components.ExpressiveConnectedButtonGroup
import com.example.ui.components.formatDuration
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.GoogleSansRoundedBoldFontFamily
import com.example.ui.theme.GoogleSansRoundedFontFamily
import com.example.ui.theme.GoogleSansRoundedThinFontFamily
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
    showEnglishTranslation: Boolean = false,
    isTranslating: Boolean = false,
    translationError: String? = null,
    translationNote: String? = null,
    onToggleEnglishTranslation: () -> Unit = {},
    onRetryEnglishTranslation: () -> Unit = {}
) {
    val context = LocalContext.current
    val reducedMotion = rememberReducedMotion()
    var showEditDialog by remember { mutableStateOf(false) }
    var moreMenuExpanded by remember { mutableStateOf(false) }
    var searchPanelExpanded by rememberSaveable { mutableStateOf(false) }
    var viewMode by rememberSaveable { mutableStateOf(LyricsViewMode.SYNCED) }
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    val activeSong = playbackState.currentSong
    var extractedTint by remember(activeSong?.id) { mutableStateOf(NowPlayingBerryBase) }
    LaunchedEffect(activeSong?.artUri) {
        extractedTint = extractDarkTintFromArt(context, activeSong?.artUri) ?: NowPlayingBerryBase
    }
    val animatedBaseBg by animateColorAsState(
        targetValue = extractedTint,
        animationSpec = ExpressiveMotion.snappyTween(280, reducedMotion = reducedMotion),
        label = "lyricsBg"
    )
    val deeperTint = Color(
        red = (animatedBaseBg.red * 0.78f).coerceIn(0f, 1f),
        green = (animatedBaseBg.green * 0.78f).coerceIn(0f, 1f),
        blue = (animatedBaseBg.blue * 0.78f).coerceIn(0f, 1f),
        alpha = 1f
    )
    val bgBrush = Brush.verticalGradient(
        colors = listOf(animatedBaseBg, deeperTint, NowPlayingBerryDeep)
    )

    val isSameAsCurrentSong = activeSong != null &&
        queryTitle.trim().equals(activeSong.title.trim(), ignoreCase = true)

    val activeLineIndex = remember(lyricsContent, playbackState.positionMs, isSameAsCurrentSong) {
        val lines = lyricsContent?.syncedLines.orEmpty()
        if (!isSameAsCurrentSong || lines.isEmpty()) -1
        else lines.indexOfLast { it.timeMs <= playbackState.positionMs + 250L }
    }

    val listState = rememberLazyListState()
    var isAutoScrollPaused by remember { mutableStateOf(false) }
    var isProgrammaticScroll by remember { mutableStateOf(false) }
    var resumeSyncTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(listState.interactionSource) {
        listState.interactionSource.interactions.collect { interaction ->
            if (interaction is DragInteraction.Start) {
                isProgrammaticScroll = false
                isAutoScrollPaused = true
            }
        }
    }

    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress && !isProgrammaticScroll) {
            isAutoScrollPaused = true
        } else if (!listState.isScrollInProgress && isAutoScrollPaused) {
            delay(3500L)
            if (!listState.isScrollInProgress) {
                isAutoScrollPaused = false
                resumeSyncTrigger++
            }
        }
    }

    LaunchedEffect(
        activeLineIndex,
        viewMode,
        isAutoScrollPaused,
        resumeSyncTrigger,
        lyricsContent?.trackKey
    ) {
        if (viewMode == LyricsViewMode.SYNCED &&
            lyricsContent?.isSynced == true &&
            activeLineIndex >= 0 &&
            !isAutoScrollPaused
        ) {
            val viewportHeight = listState.layoutInfo.viewportSize.height
            val comfortableOffset = if (viewportHeight > 0) -(viewportHeight * 0.28f).toInt() else 0
            val targetIdx = if (viewportHeight > 0) activeLineIndex else (activeLineIndex - 1).coerceAtLeast(0)
            isProgrammaticScroll = true
            try {
                if (reducedMotion) {
                    listState.scrollToItem(targetIdx, comfortableOffset)
                } else {
                    listState.animateScrollToItem(targetIdx, comfortableOffset)
                }
            } finally {
                isProgrammaticScroll = false
            }
        }
    }

    val duration = playbackState.durationMs.coerceAtLeast(1L)
    val currentFraction = if (isDragging) {
        dragFraction
    } else {
        (playbackState.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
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
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = LyricsBackCircleBg.copy(alpha = 0.78f),
                    modifier = Modifier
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
                            containerColor = NowPlayingDockBackground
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
                    .padding(horizontal = 20.dp, vertical = 4.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val translateInteraction = remember { MutableInteractionSource() }
                val translatePressed by translateInteraction.collectIsPressedAsState()
                val translateScale by animateFloatAsState(
                    targetValue = if (translatePressed) 0.95f else 1f,
                    animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
                    label = "translateBtnScale"
                )
                Surface(
                    shape = CircleShape,
                    color = if (showEnglishTranslation) {
                        NowPlayingPlaySurface
                    } else {
                        NowPlayingControlSurface.copy(alpha = 0.72f)
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .graphicsLayer {
                            scaleX = translateScale
                            scaleY = translateScale
                        }
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = translateInteraction,
                            indication = androidx.compose.material3.ripple(),
                            onClick = onToggleEnglishTranslation
                        )
                        .testTag("lyrics_translate_en_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = "Translate lyrics to English",
                            tint = if (showEnglishTranslation) NowPlayingPlayIcon else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = when {
                                isTranslating -> "Translating to EN..."
                                showEnglishTranslation -> "English On"
                                else -> "Translate (EN)"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (showEnglishTranslation) NowPlayingPlayIcon else Color.White
                        )
                    }
                }

                if (lyricsContent?.hasWordByWordSync == true) {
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

            Spacer(Modifier.height(4.dp))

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
                            items(LyricsSource.entries) { src ->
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

            if (isFetching || isTranslating) {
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

            if (showEnglishTranslation && translationError != null) {
                Surface(
                    color = NowPlayingDockBackground.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("lyrics_translation_error")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = translationError,
                            style = MaterialTheme.typography.bodySmall,
                            color = NowPlayingPlaySurface,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = onRetryEnglishTranslation,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("lyrics_translation_retry_button")
                        ) {
                            Text("Retry", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            } else if (showEnglishTranslation && !translationNote.isNullOrBlank() && !isTranslating) {
                Surface(
                    color = NowPlayingControlSurface.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("lyrics_translation_note")
                ) {
                    Text(
                        text = translationNote,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.84f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // Scrolling Expressive Lyrics Body matching screenshot4
            val floatingControlsClearance = if (activeSong != null) 168.dp else 28.dp
            if (lyricsContent == null && isFetching) {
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
                            text = "Pulling lyrics...",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Checking LRCLIB, Lyrics.ovh, Lyrist, Genius & AZLyrics for synced & static lyrics.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.72f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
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
                        fadeIn(ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion)) togetherWith
                            fadeOut(ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion))
                    },
                    label = "lyricsModeCrossfade",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) { activeMode ->
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 14.dp,
                            bottom = bottomContentPadding + floatingControlsClearance
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("lyrics_list")
                    ) {
                        if (activeMode == LyricsViewMode.SYNCED && lyricsContent.isSynced) {
                            itemsIndexed(lyricsContent.syncedLines) { idx, line ->
                                val isActive = idx == activeLineIndex
                                val lineColor by animateColorAsState(
                                    targetValue = if (isActive) Color.White else Color.White.copy(alpha = 0.56f),
                                    animationSpec = ExpressiveMotion.snappyTween(210, reducedMotion = reducedMotion),
                                    label = "lyricLineColor"
                                )
                                val lineScale by animateFloatAsState(
                                    targetValue = if (isActive) 1.03f else 1f,
                                    animationSpec = ExpressiveMotion.snappyTween(210, reducedMotion = reducedMotion),
                                    label = "lyricLineScale"
                                )
                                val highlightAlpha by animateFloatAsState(
                                    targetValue = if (isActive) 0.11f else 0f,
                                    animationSpec = ExpressiveMotion.snappyTween(210, reducedMotion = reducedMotion),
                                    label = "lyricHighlightAlpha"
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White.copy(alpha = highlightAlpha))
                                        .clickable(enabled = isSameAsCurrentSong) {
                                            isAutoScrollPaused = false
                                            resumeSyncTrigger++
                                            onSeekToMs(line.timeMs)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                        .testTag(if (isActive) "lyrics_active_line" else "lyrics_inactive_line_$idx")
                                ) {
                                    val englishSubtitle = if (showEnglishTranslation) {
                                        lyricsContent.englishTranslations[idx]
                                            ?.trim()
                                            ?.takeIf { it.isNotEmpty() && !it.equals(line.text.trim(), ignoreCase = true) }
                                    } else null

                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        if (isActive && line.words.isNotEmpty()) {
                                            val wordAnnotated = remember(line.words, playbackState.positionMs) {
                                                buildAnnotatedString {
                                                    line.words.forEach { word ->
                                                        val spoken = word.timeMs <= playbackState.positionMs + 120L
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
                                                fontSize = 22.sp,
                                                lineHeight = 30.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.graphicsLayer {
                                                    scaleX = lineScale
                                                    scaleY = lineScale
                                                    transformOrigin = TransformOrigin(0f, 0.5f)
                                                }
                                            )
                                        } else {
                                            Text(
                                                text = line.text,
                                                fontFamily = if (isActive) {
                                                    GoogleSansRoundedBoldFontFamily
                                                } else {
                                                    GoogleSansRoundedThinFontFamily
                                                },
                                                fontSize = 22.sp,
                                                lineHeight = 30.sp,
                                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Thin,
                                                color = lineColor,
                                                modifier = Modifier.graphicsLayer {
                                                    scaleX = lineScale
                                                    scaleY = lineScale
                                                    transformOrigin = TransformOrigin(0f, 0.5f)
                                                }
                                            )
                                        }

                                        if (englishSubtitle != null) {
                                            Text(
                                                text = englishSubtitle,
                                                fontFamily = GoogleSansRoundedFontFamily,
                                                fontSize = 13.sp,
                                                lineHeight = 18.sp,
                                                fontWeight = FontWeight.Normal,
                                                color = if (isActive) {
                                                    NowPlayingPlaySurface.copy(alpha = 0.92f)
                                                } else {
                                                    Color.White.copy(alpha = 0.56f)
                                                },
                                                modifier = Modifier
                                                    .padding(top = 3.dp)
                                                    .testTag("lyrics_translation_line_$idx")
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            val linesToShow = if (lyricsContent.plainLyrics.isNotBlank()) {
                                lyricsContent.plainLyrics.split("\n").filter { it.isNotBlank() }
                            } else {
                                lyricsContent.syncedLines.map { it.text }
                            }
                            itemsIndexed(linesToShow) { idx, line ->
                                val englishSubtitle = if (showEnglishTranslation) {
                                    lyricsContent.englishTranslations[idx]
                                        ?.trim()
                                        ?.takeIf { it.isNotEmpty() && !it.equals(line.trim(), ignoreCase = true) }
                                } else null
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = line,
                                        fontFamily = GoogleSansRoundedFontFamily,
                                        fontSize = 21.sp,
                                        lineHeight = 29.sp,
                                        fontWeight = FontWeight.Normal,
                                        color = Color.White.copy(alpha = 0.9f),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (englishSubtitle != null) {
                                        Text(
                                            text = englishSubtitle,
                                            fontFamily = GoogleSansRoundedFontFamily,
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                            fontWeight = FontWeight.Normal,
                                            color = NowPlayingPlaySurface.copy(alpha = 0.85f),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 2.dp)
                                                .testTag("lyrics_static_translation_line_$idx")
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

                    // Dark floating pill seek dock matching screenshot4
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
                                    if (isDragging) (dragFraction * duration).toLong() else playbackState.positionMs
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.width(42.dp)
                            )

                            SquigglySeekBar(
                                progress = currentFraction,
                                isPlaying = playbackState.isPlaying && !isDragging,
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

