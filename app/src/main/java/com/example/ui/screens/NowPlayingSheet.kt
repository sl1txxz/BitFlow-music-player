package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode as AnimRepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.example.data.local.SongEntity
import com.example.data.lyrics.LyricsSource
import com.example.data.model.RepeatMode
import com.example.player.PlaybackUiState
import com.example.ui.LyricsUiState
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.formatDuration
import com.example.ui.theme.MiniPlayerDefaultBerry
import com.example.ui.theme.NowPlayingBerryBase
import com.example.ui.theme.NowPlayingBerryDeep
import com.example.ui.theme.NowPlayingControlSurface
import com.example.ui.theme.NowPlayingDockBackground
import com.example.ui.theme.NowPlayingDockButton
import com.example.ui.theme.NowPlayingPlayIcon
import com.example.ui.theme.NowPlayingPlaySurface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun MiniPlayerBar(
    playbackState: PlaybackUiState,
    onExpand: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val song = playbackState.currentSong ?: return
    val context = LocalContext.current
    val progress = if (playbackState.durationMs > 0L) {
        (playbackState.positionMs.toFloat() / playbackState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    var targetTint by remember(song.id) { mutableStateOf(MiniPlayerDefaultBerry) }
    LaunchedEffect(song.artUri) {
        targetTint = extractDarkTintFromArt(context, song.artUri) ?: MiniPlayerDefaultBerry
    }
    val miniBarColor by animateColorAsState(
        targetValue = targetTint,
        animationSpec = tween(durationMillis = 400),
        label = "miniPlayerTint"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = miniBarColor,
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onExpand)
            .testTag("mini_player_bar")
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 10.dp, top = 10.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AlbumArtwork(
                    artUri = song.artUri,
                    contentDescription = song.title,
                    shape = RoundedCornerShape(10.dp),
                    iconSize = 22.dp,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(6.dp))

                // Blush-pink circular Play/Pause button matching screenshot3
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onTogglePlayPause)
                        .padding(3.dp)
                        .testTag("mini_player_play_pause"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = NowPlayingPlaySurface,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                                tint = NowPlayingPlayIcon,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Translucent circular Skip Next button matching screenshot3
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onSkipNext)
                        .padding(3.dp)
                        .testTag("mini_player_next"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "Skip next",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                color = NowPlayingPlaySurface.copy(alpha = 0.9f),
                trackColor = Color.White.copy(alpha = 0.12f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingOverlay(
    playbackState: PlaybackUiState,
    favoriteSong: Boolean,
    lyricsState: LyricsUiState = LyricsUiState(),
    onCollapse: () -> Unit,
    onPrepareLyrics: () -> Unit = {},
    onLyricsQueryTitleChange: (String) -> Unit = {},
    onLyricsQueryArtistChange: (String) -> Unit = {},
    onSelectLyricsSource: (LyricsSource) -> Unit = {},
    onFetchLyrics: () -> Unit = {},
    onUseCurrentTrackForLyrics: () -> Unit = {},
    onSaveCustomLyrics: (String) -> Unit = {},
    onClearLyrics: () -> Unit = {},
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: (SongEntity) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onPitchChange: (Float) -> Unit,
    onResetAudioParams: () -> Unit,
    onSelectQueueIndex: (Int) -> Unit
) {
    val song = playbackState.currentSong ?: return
    var showLyricsPanel by rememberSaveable { mutableStateOf(false) }

    BackHandler {
        if (showLyricsPanel) {
            showLyricsPanel = false
        } else {
            onCollapse()
        }
    }

    LaunchedEffect(song.id, showLyricsPanel) {
        if (showLyricsPanel) {
            onPrepareLyrics()
        }
    }

    val context = LocalContext.current
    var showQueueSheet by remember { mutableStateOf(false) }
    var audioMenuExpanded by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    var extractedTint by remember(song.id) { mutableStateOf(NowPlayingBerryBase) }
    LaunchedEffect(song.artUri) {
        extractedTint = extractDarkTintFromArt(context, song.artUri) ?: NowPlayingBerryBase
    }
    val animatedBaseBg by animateColorAsState(
        targetValue = extractedTint,
        animationSpec = tween(durationMillis = 450),
        label = "nowPlayingBg"
    )
    val deeperTint = Color(
        red = (animatedBaseBg.red * 0.78f).coerceIn(0f, 1f),
        green = (animatedBaseBg.green * 0.78f).coerceIn(0f, 1f),
        blue = (animatedBaseBg.blue * 0.78f).coerceIn(0f, 1f),
        alpha = 1f
    )

    val duration = playbackState.durationMs.coerceAtLeast(1L)
    val currentFraction = if (isDragging) {
        dragFraction
    } else {
        (playbackState.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    }

    val bgBrush = Brush.verticalGradient(
        colors = listOf(animatedBaseBg, deeperTint, NowPlayingBerryDeep)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("now_playing_screen")
    ) {
        AnimatedContent(
            targetState = showLyricsPanel,
            transitionSpec = {
                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
            },
            label = "nowPlayingContent"
        ) { viewingLyrics ->
            if (viewingLyrics) {
                LyricsScreen(
                    playbackState = playbackState,
                    lyricsContent = lyricsState.lyricsContent,
                    isFetching = lyricsState.isFetching,
                    errorMessage = lyricsState.errorMessage,
                    selectedSource = lyricsState.selectedSource,
                    queryTitle = lyricsState.queryTitle,
                    queryArtist = lyricsState.queryArtist,
                    bottomContentPadding = 0.dp,
                    onBack = { showLyricsPanel = false },
                    onTogglePlayPause = onTogglePlayPause,
                    onQueryTitleChange = onLyricsQueryTitleChange,
                    onQueryArtistChange = onLyricsQueryArtistChange,
                    onSelectSource = onSelectLyricsSource,
                    onFetchLyrics = onFetchLyrics,
                    onUseCurrentTrack = onUseCurrentTrackForLyrics,
                    onSeekToMs = onSeekTo,
                    onSaveCustomLyrics = onSaveCustomLyrics,
                    onClearLyrics = onClearLyrics,
                    transparentBackground = true
                )
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 560.dp)
                            .align(Alignment.Center)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
            // Top bar: collapse button, "Now Playing", Lyrics, Queue, and corner Three-Dots menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = NowPlayingControlSurface.copy(alpha = 0.72f),
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onCollapse)
                        .testTag("now_playing_collapse")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Collapse player",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(Modifier.width(14.dp))

                Text(
                    text = "Now Playing",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Medium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                // Lyrics button switches to integrated Lyrics view inside Now Playing
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NowPlayingControlSurface.copy(alpha = 0.72f),
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showLyricsPanel = true }
                        .testTag("now_playing_lyrics_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Lyrics,
                            contentDescription = "Open lyrics",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                // Queue button
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NowPlayingControlSurface.copy(alpha = 0.72f),
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showQueueSheet = true }
                        .testTag("now_playing_queue_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                            contentDescription = "Up next queue",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                // Corner Three-Dots button expanding Speed & Pitch controls
                Box {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (audioMenuExpanded || playbackState.playbackSpeed != 1.0f || playbackState.playbackPitch != 1.0f) {
                            NowPlayingPlaySurface.copy(alpha = 0.28f)
                        } else {
                            NowPlayingControlSurface.copy(alpha = 0.72f)
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { audioMenuExpanded = true }
                            .testTag("now_playing_more_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "Audio controls",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = audioMenuExpanded,
                        onDismissRequest = { audioMenuExpanded = false },
                        containerColor = NowPlayingDockBackground,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .widthIn(min = 286.dp, max = 324.dp)
                            .testTag("now_playing_audio_menu")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = null,
                                        tint = NowPlayingPlaySurface,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Speed & Pitch",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                }

                                val modified = playbackState.playbackSpeed != 1.0f || playbackState.playbackPitch != 1.0f
                                TextButton(
                                    onClick = onResetAudioParams,
                                    enabled = modified,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                    modifier = Modifier.testTag("reset_speed_pitch_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        tint = if (modified) NowPlayingPlaySurface else Color.White.copy(alpha = 0.35f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "Reset",
                                        color = if (modified) NowPlayingPlaySurface else Color.White.copy(alpha = 0.35f)
                                    )
                                }
                            }

                            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

                            // Speed slider
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Speed,
                                            contentDescription = "Playback speed",
                                            tint = Color.White.copy(alpha = 0.85f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "Speed",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White
                                        )
                                    }
                                    Text(
                                        text = String.format(Locale.US, "%.2fx", playbackState.playbackSpeed),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = NowPlayingPlaySurface
                                    )
                                }
                                Slider(
                                    value = playbackState.playbackSpeed,
                                    onValueChange = { raw ->
                                        val stepped = ((raw * 20f).roundToInt() / 20f).coerceIn(0.5f, 2.0f)
                                        onSpeedChange(stepped)
                                    },
                                    valueRange = 0.5f..2.0f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = NowPlayingPlaySurface,
                                        activeTrackColor = NowPlayingPlaySurface,
                                        inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("now_playing_speed_slider")
                                )
                            }

                            // Pitch slider
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Tune,
                                            contentDescription = "Playback pitch",
                                            tint = Color.White.copy(alpha = 0.85f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "Pitch",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White
                                        )
                                    }
                                    Text(
                                        text = String.format(Locale.US, "%.2fx", playbackState.playbackPitch),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = NowPlayingPlaySurface
                                    )
                                }
                                Slider(
                                    value = playbackState.playbackPitch,
                                    onValueChange = { raw ->
                                        val stepped = ((raw * 20f).roundToInt() / 20f).coerceIn(0.5f, 2.0f)
                                        onPitchChange(stepped)
                                    },
                                    valueRange = 0.5f..2.0f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = NowPlayingPlaySurface,
                                        activeTrackColor = NowPlayingPlaySurface,
                                        inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("now_playing_pitch_slider")
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(34.dp))

            // Large Centered Album Artwork (simple gray music note if missing)
            AlbumArtwork(
                artUri = song.artUri,
                contentDescription = "Album cover for ${song.title}",
                shape = RoundedCornerShape(24.dp),
                iconSize = 96.dp,
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .aspectRatio(1f)
            )

            Spacer(Modifier.height(32.dp))

            // Centered Song Title & Artist matching screenshot2
            Text(
                text = song.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = song.artist,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.78f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(26.dp))

            // Expressive Wavy / Squiggly Progress Bar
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
                    onSeekTo((fraction * duration).toLong())
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("now_playing_squiggly_bar")
            )

            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDuration(
                        if (isDragging) (dragFraction * duration).toLong() else playbackState.positionMs
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.78f)
                )
                Text(
                    text = formatDuration(duration),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }

            Spacer(Modifier.height(22.dp))

            // Primary Transport Controls (Circle Previous, Pastel Squircle Pause/Play, Circle Next)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = NowPlayingControlSurface.copy(alpha = 0.85f),
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onSkipPrevious)
                        .testTag("now_playing_previous")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous track",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = NowPlayingPlaySurface,
                    modifier = Modifier
                        .size(width = 84.dp, height = 74.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(onClick = onTogglePlayPause)
                        .testTag("now_playing_play_pause")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                            tint = NowPlayingPlayIcon,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = NowPlayingControlSurface.copy(alpha = 0.85f),
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onSkipNext)
                        .testTag("now_playing_next")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next track",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(26.dp))

            // Bottom Pill Action Dock (Shuffle, Repeat, Favorite)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = NowPlayingDockBackground.copy(alpha = 0.9f),
                modifier = Modifier.fillMaxWidth(0.84f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DockPillButton(
                        icon = Icons.Rounded.Shuffle,
                        contentDescription = "Shuffle",
                        active = playbackState.shuffleEnabled,
                        onClick = onToggleShuffle,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("now_playing_shuffle")
                    )
                    DockPillButton(
                        icon = if (playbackState.repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                        contentDescription = "Repeat mode",
                        active = playbackState.repeatMode != RepeatMode.OFF,
                        onClick = onCycleRepeat,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("now_playing_repeat")
                    )
                    DockPillButton(
                        icon = if (favoriteSong) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (favoriteSong) "Remove favorite" else "Favorite",
                        active = favoriteSong,
                        onClick = { onToggleFavorite(song) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("now_playing_favorite")
                    )
                }
            }

                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
    }

    if (showQueueSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showQueueSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Up Next (${playbackState.queue.size})",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                )
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.height(380.dp)
                ) {
                    itemsIndexed(playbackState.queue, key = { idx, s -> "${s.id}_$idx" }) { index, item ->
                        val active = index == playbackState.currentIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (active) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                    else Color.Transparent
                                )
                                .clickable {
                                    onSelectQueueIndex(index)
                                    showQueueSheet = false
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AlbumArtwork(
                                artUri = item.artUri,
                                contentDescription = item.title,
                                shape = RoundedCornerShape(8.dp),
                                iconSize = 20.dp,
                                modifier = Modifier.size(42.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = formatDuration(item.durationMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DockPillButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (active) NowPlayingPlaySurface.copy(alpha = 0.25f) else NowPlayingDockButton.copy(alpha = 0.85f),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) NowPlayingPlaySurface else Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
internal fun SquigglySeekBar(
    progress: Float,
    isPlaying: Boolean,
    activeColor: Color,
    inactiveColor: Color,
    onScrubStart: (Float) -> Unit,
    onScrubMove: (Float) -> Unit,
    onScrubEnd: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wavePhase")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = AnimRepeatMode.Restart
        ),
        label = "phase"
    )
    val effectivePhase = if (isPlaying) wavePhase else 0f

    Canvas(
        modifier = modifier
            .height(34.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val fraction = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onScrubStart(fraction)
                    onScrubEnd(fraction)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val fraction = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        onScrubStart(fraction)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val fraction = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        onScrubMove(fraction)
                    },
                    onDragEnd = {
                        onScrubEnd(progress)
                    },
                    onDragCancel = {
                        onScrubEnd(progress)
                    }
                )
            }
    ) {
        val centerY = size.height / 2f
        val thumbRadius = 8.dp.toPx()
        val usableWidth = (size.width - thumbRadius * 2f).coerceAtLeast(1f)
        val thumbX = thumbRadius + usableWidth * progress.coerceIn(0f, 1f)

        // Inactive flat line on right of thumb
        drawLine(
            color = inactiveColor,
            start = Offset(thumbX, centerY),
            end = Offset(size.width - thumbRadius, centerY),
            strokeWidth = 3.5.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Active wavy sinusoidal line on left of thumb
        val amplitude = 4.dp.toPx()
        val wavelength = 24.dp.toPx()
        val path = Path()
        val startX = thumbRadius
        val endX = thumbX
        if (endX > startX) {
            var x = startX
            val step = 2.dp.toPx()
            val startY = centerY + sin(((x - startX) / wavelength) * 2f * PI.toFloat() - effectivePhase) * amplitude
            path.moveTo(x, startY)
            while (x < endX) {
                x = (x + step).coerceAtMost(endX)
                val y = centerY + sin(((x - startX) / wavelength) * 2f * PI.toFloat() - effectivePhase) * amplitude
                path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = activeColor,
                style = Stroke(
                    width = 3.5.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }

        // Thumb circle
        drawCircle(
            color = activeColor,
            radius = thumbRadius,
            center = Offset(thumbX, centerY)
        )
    }
}

internal suspend fun extractDarkTintFromArt(
    context: android.content.Context,
    artUri: String?
): Color? = withContext(Dispatchers.IO) {
    if (artUri.isNullOrBlank()) return@withContext null
    try {
        val bitmap = context.contentResolver.openInputStream(artUri.toUri())?.use { stream ->
            val opts = BitmapFactory.Options().apply { inSampleSize = 8 }
            BitmapFactory.decodeStream(stream, null, opts)
        } ?: return@withContext null

        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var count = 0L
        val stepX = (bitmap.width / 8).coerceAtLeast(1)
        val stepY = (bitmap.height / 8).coerceAtLeast(1)
        for (x in 0 until bitmap.width step stepX) {
            for (y in 0 until bitmap.height step stepY) {
                val pixel = bitmap.getPixel(x, y)
                rSum += android.graphics.Color.red(pixel)
                gSum += android.graphics.Color.green(pixel)
                bSum += android.graphics.Color.blue(pixel)
                count++
            }
        }
        bitmap.recycle()
        if (count == 0L) return@withContext null

        val avgR = (rSum / count) / 255f
        val avgG = (gSum / count) / 255f
        val avgB = (bSum / count) / 255f

        // Blend with berry-plum dark base so white text/controls always have crisp contrast
        Color(
            red = (avgR * 0.42f + 0.14f).coerceIn(0.08f, 0.40f),
            green = (avgG * 0.32f + 0.06f).coerceIn(0.04f, 0.28f),
            blue = (avgB * 0.42f + 0.14f).coerceIn(0.08f, 0.40f),
            alpha = 1f
        )
    } catch (_: Throwable) {
        null
    }
}
