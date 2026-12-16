package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode as AnimRepeatMode
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.Edit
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
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.ZoomOutMap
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
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.example.data.local.SongEntity
import com.example.data.lyrics.LyricsContent
import com.example.data.lyrics.LyricsSource
import com.example.data.model.RepeatMode
import com.example.data.preferences.NowPlayingButtonOrder
import com.example.data.preferences.NowPlayingControlsAlignment
import com.example.data.preferences.NowPlayingControlsPlacement
import com.example.player.PlaybackUiState
import com.example.ui.LyricsUiState
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.EditTrackMetadataDialog
import com.example.ui.components.ExpressiveConnectedButtonGroup
import com.example.ui.components.formatDuration
import com.example.ui.theme.AlbumArtPalette
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.MiniPlayerDefaultBerry
import com.example.ui.theme.NowPlayingBerryBase
import com.example.ui.theme.NowPlayingBerryDeep
import com.example.ui.theme.NowPlayingControlSurface
import com.example.ui.theme.NowPlayingDockBackground
import com.example.ui.theme.NowPlayingDockButton
import com.example.ui.theme.NowPlayingLook
import com.example.ui.theme.NowPlayingPlayIcon
import com.example.ui.theme.NowPlayingPlaySurface
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.buildExpressiveNowPlayingPalette
import com.example.ui.theme.extractAlbumArtPalette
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

                // M3 Expressive morphing Play/Pause button (circle paused <-> soft squircle playing)
                val miniPlayInteraction = remember { MutableInteractionSource() }
                val miniPlayPressed by miniPlayInteraction.collectIsPressedAsState()
                val miniPlayCorner by animateDpAsState(
                    targetValue = when {
                        miniPlayPressed -> 10.dp
                        playbackState.isPlaying -> 12.dp
                        else -> 20.dp
                    },
                    animationSpec = ExpressiveMotion.bouncySpatialSpring(),
                    label = "miniPlayCorner"
                )
                val miniPlayScale by animateFloatAsState(
                    targetValue = if (miniPlayPressed) 0.92f else 1f,
                    animationSpec = ExpressiveMotion.bouncySpatialSpring(),
                    label = "miniPlayScale"
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .graphicsLayer {
                            scaleX = miniPlayScale
                            scaleY = miniPlayScale
                        }
                        .clip(RoundedCornerShape(miniPlayCorner))
                        .clickable(
                            interactionSource = miniPlayInteraction,
                            indication = androidx.compose.material3.ripple(),
                            onClick = onTogglePlayPause
                        )
                        .padding(3.dp)
                        .testTag("mini_player_play_pause"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(miniPlayCorner),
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
    nowPlayingLook: NowPlayingLook = NowPlayingLook.DEFAULT,
    onNowPlayingLookChange: (NowPlayingLook) -> Unit = {},
    albumArtScale: Float = 1.0f,
    onAlbumArtScaleChange: (Float) -> Unit = {},
    controlsPlacement: NowPlayingControlsPlacement = NowPlayingControlsPlacement.BELOW_SEEK_BAR,
    onControlsPlacementChange: (NowPlayingControlsPlacement) -> Unit = {},
    controlsAlignment: NowPlayingControlsAlignment = NowPlayingControlsAlignment.CENTER,
    onControlsAlignmentChange: (NowPlayingControlsAlignment) -> Unit = {},
    buttonOrder: NowPlayingButtonOrder = NowPlayingButtonOrder.PREV_PLAY_NEXT,
    onButtonOrderChange: (NowPlayingButtonOrder) -> Unit = {},
    controlsAlpha: Float = 1.0f,
    onControlsAlphaChange: (Float) -> Unit = {},
    onResetLayoutCustomization: () -> Unit = {},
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
    onSelectQueueIndex: (Int) -> Unit,
    onEditTrackMetadata: (songId: Long, title: String, artist: String, album: String, refetchLyrics: Boolean) -> Unit = { _, _, _, _, _ -> }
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

    LaunchedEffect(song.id) {
        onPrepareLyrics()
    }

    LaunchedEffect(song.id, showLyricsPanel) {
        if (showLyricsPanel) {
            onPrepareLyrics()
        }
    }

    val context = LocalContext.current
    var showQueueSheet by remember { mutableStateOf(false) }
    var audioMenuExpanded by remember { mutableStateOf(false) }
    var showCustomizeSheet by remember { mutableStateOf(false) }
    var showEditTrackInfoDialog by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    var liveArtScale by remember { mutableFloatStateOf(albumArtScale.coerceIn(0.55f, 1.15f)) }
    LaunchedEffect(albumArtScale) {
        liveArtScale = albumArtScale.coerceIn(0.55f, 1.15f)
    }

    var extractedTint by remember(song.id) { mutableStateOf(NowPlayingBerryBase) }
    var albumArtPalette by remember(song.id) { mutableStateOf<AlbumArtPalette?>(null) }
    LaunchedEffect(song.artUri) {
        extractedTint = extractDarkTintFromArt(context, song.artUri) ?: NowPlayingBerryBase
        albumArtPalette = extractAlbumArtPalette(context, song.artUri)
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

    val fallbackColorScheme = MaterialTheme.colorScheme
    val rawExpressivePalette = remember(albumArtPalette, fallbackColorScheme) {
        buildExpressiveNowPlayingPalette(albumArtPalette, fallbackColorScheme)
    }
    val expBgTop by animateColorAsState(rawExpressivePalette.bgTop, tween(480), label = "expBgTop")
    val expBgBottom by animateColorAsState(rawExpressivePalette.bgBottom, tween(480), label = "expBgBottom")
    val expPillAccent by animateColorAsState(rawExpressivePalette.pillAccent, tween(480), label = "expPillAccent")
    val expOnPillAccent by animateColorAsState(rawExpressivePalette.onPillAccent, tween(480), label = "expOnPillAccent")
    val expMenuBg by animateColorAsState(rawExpressivePalette.menuBg, tween(480), label = "expMenuBg")

    val duration = playbackState.durationMs.coerceAtLeast(1L)
    val currentFraction = if (isDragging) {
        dragFraction
    } else {
        (playbackState.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    }

    val isExpressiveLook = nowPlayingLook == NowPlayingLook.EXPRESSIVE
    val bgBrush = if (isExpressiveLook) {
        Brush.verticalGradient(colors = listOf(expBgTop, expBgBottom))
    } else {
        Brush.verticalGradient(colors = listOf(animatedBaseBg, deeperTint, NowPlayingBerryDeep))
    }
    val topBarButtonBg = if (isExpressiveLook) {
        Color.Black.copy(alpha = 0.22f)
    } else {
        NowPlayingControlSurface.copy(alpha = 0.72f)
    }
    val menuAccentColor = if (isExpressiveLook) expPillAccent else NowPlayingPlaySurface
    val menuOnAccentColor = if (isExpressiveLook) expOnPillAccent else NowPlayingPlayIcon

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
                    onEditTrackInfo = { showEditTrackInfoDialog = true },
                    transparentBackground = true
                )
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 560.dp)
                            .align(Alignment.Center)
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
            // Top bar: collapse button, "Now Playing", Lyrics, Queue, and corner Three-Dots menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = topBarButtonBg,
                    modifier = Modifier
                        .size(48.dp)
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

                Spacer(Modifier.width(12.dp))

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
                    color = topBarButtonBg,
                    modifier = Modifier
                        .size(48.dp)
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

                Spacer(Modifier.width(6.dp))

                // Queue button
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = topBarButtonBg,
                    modifier = Modifier
                        .size(48.dp)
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

                Spacer(Modifier.width(6.dp))

                // Corner Three-Dots button expanding Look switcher, Edit Track Info, and Speed & Pitch
                Box {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (audioMenuExpanded || playbackState.playbackSpeed != 1.0f || playbackState.playbackPitch != 1.0f) {
                            menuAccentColor.copy(alpha = 0.28f)
                        } else {
                            topBarButtonBg
                        },
                        modifier = Modifier
                            .size(48.dp)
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
                        containerColor = if (isExpressiveLook) expMenuBg else NowPlayingDockBackground,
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
                                        tint = menuAccentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Player & Audio",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                }

                                val modified = playbackState.playbackSpeed != 1.0f ||
                                    playbackState.playbackPitch != 1.0f ||
                                    albumArtScale != 1.0f ||
                                    controlsPlacement != NowPlayingControlsPlacement.BELOW_SEEK_BAR ||
                                    controlsAlignment != NowPlayingControlsAlignment.CENTER ||
                                    buttonOrder != NowPlayingButtonOrder.PREV_PLAY_NEXT ||
                                    controlsAlpha != 1.0f
                                TextButton(
                                    onClick = {
                                        onResetAudioParams()
                                        onResetLayoutCustomization()
                                    },
                                    enabled = modified,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                    modifier = Modifier.testTag("reset_speed_pitch_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        tint = if (modified) menuAccentColor else Color.White.copy(alpha = 0.35f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "Reset",
                                        color = if (modified) menuAccentColor else Color.White.copy(alpha = 0.35f)
                                    )
                                }
                            }

                            Text(
                                text = "Player Look",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                            ExpressiveConnectedButtonGroup(
                                items = NowPlayingLook.entries,
                                selectedItem = nowPlayingLook,
                                labelProvider = { it.label },
                                onSelect = onNowPlayingLookChange,
                                testTagProvider = { look -> "np_menu_look_${look.name.lowercase()}" },
                                selectedContainerColor = menuAccentColor,
                                selectedContentColor = menuOnAccentColor,
                                unselectedContainerColor = Color.White.copy(alpha = 0.14f),
                                unselectedContentColor = Color.White
                            )

                            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

                            TextButton(
                                onClick = {
                                    audioMenuExpanded = false
                                    showCustomizeSheet = true
                                },
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("now_playing_customize_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ZoomOutMap,
                                    contentDescription = null,
                                    tint = menuAccentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Customize Art & Buttons",
                                    color = Color.White,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            TextButton(
                                onClick = {
                                    audioMenuExpanded = false
                                    showEditTrackInfoDialog = true
                                },
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("now_playing_edit_track_info")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    tint = menuAccentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Search / Edit Track Info",
                                    color = Color.White,
                                    modifier = Modifier.weight(1f)
                                )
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
                                        color = menuAccentColor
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
                                        thumbColor = menuAccentColor,
                                        activeTrackColor = menuAccentColor,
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
                                        color = menuAccentColor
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
                                        thumbColor = menuAccentColor,
                                        activeTrackColor = menuAccentColor,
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

            Spacer(Modifier.height(10.dp))

            // Flexible center stage supporting Default (bigger album art) & Expressive (scalloped cloud + italic serif + 2-row asymmetric lime controls)
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val compactHeight = maxHeight < 430.dp
                val centerScrollModifier = if (maxHeight < 300.dp) {
                    Modifier.verticalScroll(rememberScrollState())
                } else {
                    Modifier
                }

                val currentLyricPreview by remember(
                    lyricsState.lyricsContent,
                    lyricsState.queryTitle,
                    lyricsState.isFetching,
                    song.title,
                    playbackState.positionMs
                ) {
                    derivedStateOf {
                        resolveCurrentLyricLine(
                            lyricsContent = lyricsState.lyricsContent,
                            queryTitle = lyricsState.queryTitle,
                            songTitle = song.title,
                            positionMs = playbackState.positionMs
                        )
                    }
                }

                val safeControlsAlpha = controlsAlpha.coerceIn(0.15f, 1.0f)

                if (isExpressiveLook) {
                    val buttonSize = if (compactHeight) 48.dp else 62.dp
                    val maxArtAllowed = minOf(maxWidth * 0.94f, (maxHeight - 170.dp).coerceAtLeast(130.dp))
                    val minArtAllowed = if (compactHeight) 64.dp else 110.dp
                    val baseSquareSize = if (compactHeight) {
                        minOf(maxWidth * 0.72f, (maxHeight - 244.dp).coerceIn(72.dp, 180.dp))
                    } else {
                        minOf(maxWidth * 0.90f, (maxHeight - 290.dp).coerceIn(190.dp, 326.dp))
                    }
                    val squareSize by animateDpAsState(
                        targetValue = (baseSquareSize * liveArtScale).coerceIn(minArtAllowed, maxArtAllowed),
                        animationSpec = ExpressiveMotion.fastEffectsSpring(),
                        label = "expressiveResizedSquare"
                    )
                    val squareCorner by animateDpAsState(
                        targetValue = if (playbackState.isPlaying) 24.dp else 18.dp,
                        animationSpec = ExpressiveMotion.spatialSpring(),
                        label = "expressiveSquareCorner"
                    )
                    val squarePlayScale by animateFloatAsState(
                        targetValue = if (playbackState.isPlaying) 1f else 0.96f,
                        animationSpec = ExpressiveMotion.spatialSpring(),
                        label = "expressiveArtScale"
                    )

                    val seekAndLyricsBlock: @Composable () -> Unit = {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            SquigglySeekBar(
                                progress = currentFraction,
                                isPlaying = playbackState.isPlaying,
                                isScrubbing = isDragging,
                                activeColor = expPillAccent,
                                inactiveColor = Color.White.copy(alpha = 0.26f),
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = formatDuration(
                                        if (isDragging) (dragFraction * duration).toLong() else playbackState.positionMs
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.90f)
                                )
                                Text(
                                    text = formatDuration(duration),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.90f)
                                )
                            }
                            Spacer(Modifier.height(if (compactHeight) 4.dp else 8.dp))
                            CurrentLyricPreviewStrip(
                                currentLine = currentLyricPreview,
                                isFetching = lyricsState.isFetching,
                                accentColor = expPillAccent,
                                containerColor = Color.Black.copy(alpha = 0.22f),
                                onClick = { showLyricsPanel = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("expressive_lyrics_preview")
                            )
                        }
                    }

                    val expressiveTransportBlock: @Composable () -> Unit = {
                        ExpressiveTransportRow(
                            isPlaying = playbackState.isPlaying,
                            buttonSize = buttonSize,
                            compactHeight = compactHeight,
                            maxRowWidth = maxWidth,
                            accentColor = expPillAccent,
                            onAccentColor = expOnPillAccent,
                            alignment = controlsAlignment,
                            buttonOrder = buttonOrder,
                            buttonAlpha = safeControlsAlpha,
                            onSkipPrevious = onSkipPrevious,
                            onTogglePlayPause = onTogglePlayPause,
                            onSkipNext = onSkipNext
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(centerScrollModifier),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Big crisp resizable square album artwork (Expressive Look)
                        Surface(
                            shape = RoundedCornerShape(squareCorner),
                            color = Color.Transparent,
                            shadowElevation = if (playbackState.isPlaying) 16.dp else 8.dp,
                            modifier = Modifier
                                .size(squareSize)
                                .aspectRatio(1f)
                                .graphicsLayer {
                                    scaleX = squarePlayScale
                                    scaleY = squarePlayScale
                                }
                                .pinchToResizeArtwork(
                                    currentScale = { liveArtScale },
                                    onScaleChange = { liveArtScale = it },
                                    onScaleCommit = onAlbumArtScaleChange
                                )
                                .testTag("expressive_square_artwork")
                        ) {
                            AlbumArtwork(
                                artUri = song.artUri,
                                contentDescription = "Album cover for ${song.title}",
                                shape = RoundedCornerShape(squareCorner),
                                iconSize = (squareSize * 0.34f).coerceIn(36.dp, 120.dp),
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(Modifier.height(if (compactHeight) 4.dp else 12.dp))

                        Text(
                            text = song.title,
                            fontFamily = PlayfairDisplayFontFamily,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compactHeight) 26.sp else 40.sp,
                            lineHeight = if (compactHeight) 30.sp else 44.sp,
                            color = expPillAccent,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("expressive_title")
                        )
                        Spacer(Modifier.height(if (compactHeight) 1.dp else 2.dp))
                        Text(
                            text = song.artist,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White.copy(alpha = 0.86f),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(if (compactHeight) 4.dp else 12.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("expressive_transport_grid"),
                            verticalArrangement = Arrangement.spacedBy(if (compactHeight) 6.dp else 12.dp)
                        ) {
                            if (controlsPlacement == NowPlayingControlsPlacement.ABOVE_SEEK_BAR) {
                                expressiveTransportBlock()
                                seekAndLyricsBlock()
                            } else {
                                seekAndLyricsBlock()
                                expressiveTransportBlock()
                            }
                        }
                    }
                } else {
                    val hasLyricsLine = !currentLyricPreview.isNullOrBlank()
                    val reservedVertical = (if (compactHeight) 182.dp else 224.dp) + if (hasLyricsLine) 54.dp else 0.dp
                    val maxArtAllowed = minOf(maxWidth * 0.96f, (maxHeight - 160.dp).coerceAtLeast(130.dp))
                    val minArtAllowed = if (compactHeight) 64.dp else 110.dp
                    val baseArtSize = if (compactHeight) {
                        minOf(maxWidth * 0.80f, (maxHeight - reservedVertical).coerceIn(72.dp, 220.dp))
                    } else {
                        minOf(maxWidth * 0.96f, (maxHeight - reservedVertical).coerceAtLeast(190.dp))
                    }
                    val artSize by animateDpAsState(
                        targetValue = (baseArtSize * liveArtScale).coerceIn(minArtAllowed, maxArtAllowed),
                        animationSpec = ExpressiveMotion.fastEffectsSpring(),
                        label = "defaultResizedArt"
                    )
                    val afterArtGap = if (compactHeight) 6.dp else 14.dp
                    val beforeTransportGap = if (compactHeight) 6.dp else 12.dp
                    val afterTransportGap = if (compactHeight) 4.dp else 10.dp
                    val artCorner by animateDpAsState(
                        targetValue = if (playbackState.isPlaying) 34.dp else 24.dp,
                        animationSpec = ExpressiveMotion.spatialSpring(),
                        label = "nowPlayingArtCorner"
                    )
                    val artScale by animateFloatAsState(
                        targetValue = if (playbackState.isPlaying) 1f else 0.965f,
                        animationSpec = ExpressiveMotion.spatialSpring(),
                        label = "nowPlayingArtScale"
                    )

                    val defaultSeekAndLyricsBlock: @Composable () -> Unit = {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            SquigglySeekBar(
                                progress = currentFraction,
                                isPlaying = playbackState.isPlaying,
                                isScrubbing = isDragging,
                                activeColor = NowPlayingPlaySurface,
                                inactiveColor = NowPlayingPlaySurface.copy(alpha = 0.28f),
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

                            Spacer(Modifier.height(if (compactHeight) 2.dp else 4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = formatDuration(
                                        if (isDragging) (dragFraction * duration).toLong() else playbackState.positionMs
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NowPlayingPlaySurface.copy(alpha = 0.88f)
                                )
                                Text(
                                    text = formatDuration(duration),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NowPlayingPlaySurface.copy(alpha = 0.88f)
                                )
                            }

                            if (!currentLyricPreview.isNullOrBlank()) {
                                Spacer(Modifier.height(if (compactHeight) 4.dp else 6.dp))
                                CurrentLyricPreviewStrip(
                                    currentLine = currentLyricPreview,
                                    isFetching = lyricsState.isFetching,
                                    accentColor = NowPlayingPlaySurface,
                                    containerColor = Color.Black.copy(alpha = 0.20f),
                                    onClick = { showLyricsPanel = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("default_lyrics_preview")
                                )
                            }
                        }
                    }

                    val defaultTransportBlock: @Composable () -> Unit = {
                        SplitTransportButtonGroup(
                            isPlaying = playbackState.isPlaying,
                            alignment = controlsAlignment,
                            buttonOrder = buttonOrder,
                            buttonAlpha = safeControlsAlpha,
                            onSkipPrevious = onSkipPrevious,
                            onTogglePlayPause = onTogglePlayPause,
                            onSkipNext = onSkipNext
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(centerScrollModifier),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Resizable Centered Album Artwork (Default Look)
                        Surface(
                            shape = RoundedCornerShape(artCorner),
                            color = Color.Transparent,
                            shadowElevation = if (playbackState.isPlaying) 18.dp else 8.dp,
                            modifier = Modifier
                                .size(artSize)
                                .graphicsLayer {
                                    scaleX = artScale
                                    scaleY = artScale
                                }
                                .pinchToResizeArtwork(
                                    currentScale = { liveArtScale },
                                    onScaleChange = { liveArtScale = it },
                                    onScaleCommit = onAlbumArtScaleChange
                                )
                                .testTag("default_square_artwork")
                        ) {
                            AlbumArtwork(
                                artUri = song.artUri,
                                contentDescription = "Album cover for ${song.title}",
                                shape = RoundedCornerShape(artCorner),
                                iconSize = (artSize * 0.34f).coerceIn(36.dp, 128.dp),
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(Modifier.height(afterArtGap))

                        // Centered Song Title & Artist
                        Text(
                            text = song.title,
                            style = if (compactHeight) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = if (compactHeight) 1 else 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(if (compactHeight) 2.dp else 4.dp))
                        Text(
                            text = song.artist,
                            style = if (compactHeight) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.78f),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(beforeTransportGap))

                        if (controlsPlacement == NowPlayingControlsPlacement.ABOVE_SEEK_BAR) {
                            defaultTransportBlock()
                            Spacer(Modifier.height(afterTransportGap))
                            defaultSeekAndLyricsBlock()
                        } else {
                            defaultSeekAndLyricsBlock()
                            Spacer(Modifier.height(afterTransportGap))
                            defaultTransportBlock()
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Pinned Bottom Connected M3 Action Dock (Shuffle, Repeat, Favorite)
            val dockBgColor = if (isExpressiveLook) {
                Color.Black.copy(alpha = 0.22f)
            } else {
                NowPlayingDockBackground.copy(alpha = 0.92f)
            }
            val dockActiveBg = if (isExpressiveLook) expPillAccent else NowPlayingPlaySurface.copy(alpha = 0.28f)
            val dockActiveIcon = if (isExpressiveLook) expOnPillAccent else NowPlayingPlaySurface
            val dockInactiveBg = if (isExpressiveLook) Color.White.copy(alpha = 0.14f) else NowPlayingDockButton.copy(alpha = 0.85f)

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = dockBgColor,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .padding(bottom = 4.dp)
                    .testTag("now_playing_bottom_dock")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DockPillButton(
                        icon = Icons.Rounded.Shuffle,
                        contentDescription = "Shuffle",
                        active = playbackState.shuffleEnabled,
                        isLeading = true,
                        isTrailing = false,
                        activeBg = dockActiveBg,
                        activeTint = dockActiveIcon,
                        inactiveBg = dockInactiveBg,
                        onClick = onToggleShuffle,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("now_playing_shuffle")
                    )
                    DockPillButton(
                        icon = if (playbackState.repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                        contentDescription = "Repeat mode",
                        active = playbackState.repeatMode != RepeatMode.OFF,
                        isLeading = false,
                        isTrailing = false,
                        activeBg = dockActiveBg,
                        activeTint = dockActiveIcon,
                        inactiveBg = dockInactiveBg,
                        onClick = onCycleRepeat,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("now_playing_repeat")
                    )
                    DockPillButton(
                        icon = if (favoriteSong) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (favoriteSong) "Remove favorite" else "Favorite",
                        active = favoriteSong,
                        isLeading = false,
                        isTrailing = true,
                        activeBg = dockActiveBg,
                        activeTint = dockActiveIcon,
                        inactiveBg = dockInactiveBg,
                        onClick = { onToggleFavorite(song) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("now_playing_favorite")
                    )
                }
            }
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

    if (showCustomizeSheet) {
        val customizeSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCustomizeSheet = false },
            sheetState = customizeSheetState,
            containerColor = if (isExpressiveLook) expMenuBg else NowPlayingDockBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, bottom = 28.dp)
                    .testTag("now_playing_customize_sheet"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Customize Art & Controls",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    TextButton(
                        onClick = {
                            liveArtScale = 1.0f
                            onResetLayoutCustomization()
                        },
                        modifier = Modifier.testTag("customize_reset_button")
                    ) {
                        Text("Reset", color = menuAccentColor)
                    }
                }

                // Album Art Size
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.ZoomOutMap,
                                contentDescription = "Album art size",
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Album Art Size",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "${(liveArtScale * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = menuAccentColor
                        )
                    }
                    Text(
                        text = "Tip: Pinch the album artwork directly to resize",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.65f)
                    )
                    Slider(
                        value = liveArtScale,
                        onValueChange = { raw ->
                            val stepped = ((raw * 20f).roundToInt() / 20f).coerceIn(0.55f, 1.15f)
                            liveArtScale = stepped
                            onAlbumArtScaleChange(stepped)
                        },
                        valueRange = 0.55f..1.15f,
                        colors = SliderDefaults.colors(
                            thumbColor = menuAccentColor,
                            activeTrackColor = menuAccentColor,
                            inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("now_playing_art_size_slider")
                    )
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

                Text(
                    text = "Controls Position",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.78f)
                )
                ExpressiveConnectedButtonGroup(
                    items = NowPlayingControlsPlacement.entries,
                    selectedItem = controlsPlacement,
                    labelProvider = { it.label },
                    onSelect = onControlsPlacementChange,
                    testTagProvider = { p -> "np_menu_placement_${p.name.lowercase()}" },
                    selectedContainerColor = menuAccentColor,
                    selectedContentColor = menuOnAccentColor,
                    unselectedContainerColor = Color.White.copy(alpha = 0.14f),
                    unselectedContentColor = Color.White
                )

                Text(
                    text = "Horizontal Alignment",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.78f)
                )
                ExpressiveConnectedButtonGroup(
                    items = NowPlayingControlsAlignment.entries,
                    selectedItem = controlsAlignment,
                    labelProvider = { it.label },
                    onSelect = onControlsAlignmentChange,
                    testTagProvider = { a -> "np_menu_align_${a.name.lowercase()}" },
                    selectedContainerColor = menuAccentColor,
                    selectedContentColor = menuOnAccentColor,
                    unselectedContainerColor = Color.White.copy(alpha = 0.14f),
                    unselectedContentColor = Color.White
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.78f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Button Order",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
                ExpressiveConnectedButtonGroup(
                    items = NowPlayingButtonOrder.entries,
                    selectedItem = buttonOrder,
                    labelProvider = {
                        when (it) {
                            NowPlayingButtonOrder.PREV_PLAY_NEXT -> "Prev | Play | Next"
                            NowPlayingButtonOrder.PLAY_PREV_NEXT -> "Play | Prev | Next"
                            NowPlayingButtonOrder.NEXT_PLAY_PREV -> "Next | Play | Prev"
                        }
                    },
                    onSelect = onButtonOrderChange,
                    testTagProvider = { o -> "np_menu_order_${o.name.lowercase()}" },
                    selectedContainerColor = menuAccentColor,
                    selectedContentColor = menuOnAccentColor,
                    unselectedContainerColor = Color.White.copy(alpha = 0.14f),
                    unselectedContentColor = Color.White
                )

                HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

                val transparencyPct = ((1f - controlsAlpha.coerceIn(0.15f, 1.0f)) * 100f).roundToInt()
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = "Button transparency",
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Button Transparency",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "$transparencyPct%",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = menuAccentColor
                        )
                    }
                    Slider(
                        value = 1f - controlsAlpha.coerceIn(0.15f, 1.0f),
                        onValueChange = { transparency ->
                            val alpha = (1f - transparency).coerceIn(0.15f, 1.0f)
                            onControlsAlphaChange(((alpha * 20f).roundToInt() / 20f).coerceIn(0.15f, 1.0f))
                        },
                        valueRange = 0f..0.85f,
                        colors = SliderDefaults.colors(
                            thumbColor = menuAccentColor,
                            activeTrackColor = menuAccentColor,
                            inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("now_playing_controls_alpha_slider")
                    )
                }
            }
        }
    }

    if (showEditTrackInfoDialog) {
        EditTrackMetadataDialog(
            song = song,
            onSave = { newTitle, newArtist, newAlbum, refetchLyrics ->
                onEditTrackMetadata(song.id, newTitle, newArtist, newAlbum, refetchLyrics)
            },
            onDismiss = { showEditTrackInfoDialog = false }
        )
    }
}

private enum class TransportSlot {
    PREVIOUS,
    PLAY_PAUSE,
    NEXT
}

private fun orderedTransportSlots(order: NowPlayingButtonOrder): List<TransportSlot> = when (order) {
    NowPlayingButtonOrder.PREV_PLAY_NEXT -> listOf(
        TransportSlot.PREVIOUS,
        TransportSlot.PLAY_PAUSE,
        TransportSlot.NEXT
    )
    NowPlayingButtonOrder.PLAY_PREV_NEXT -> listOf(
        TransportSlot.PLAY_PAUSE,
        TransportSlot.PREVIOUS,
        TransportSlot.NEXT
    )
    NowPlayingButtonOrder.NEXT_PLAY_PREV -> listOf(
        TransportSlot.NEXT,
        TransportSlot.PLAY_PAUSE,
        TransportSlot.PREVIOUS
    )
}

private fun NowPlayingControlsAlignment.toHorizontalAlignment(): Alignment.Horizontal = when (this) {
    NowPlayingControlsAlignment.LEFT -> Alignment.Start
    NowPlayingControlsAlignment.CENTER -> Alignment.CenterHorizontally
    NowPlayingControlsAlignment.RIGHT -> Alignment.End
}

private fun Modifier.pinchToResizeArtwork(
    currentScale: () -> Float,
    onScaleChange: (Float) -> Unit,
    onScaleCommit: (Float) -> Unit
): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        var latestScale = currentScale()
        var didPinch = false
        do {
            val event = awaitPointerEvent()
            val pressedCount = event.changes.count { it.pressed }
            if (pressedCount >= 2) {
                val zoom = event.calculateZoom()
                if (zoom != 1f) {
                    didPinch = true
                    latestScale = (latestScale * zoom).coerceIn(0.55f, 1.15f)
                    onScaleChange(latestScale)
                    event.changes.forEach { if (it.pressed) it.consume() }
                }
            }
        } while (event.changes.any { it.pressed })

        if (didPinch) {
            val snapped = ((latestScale * 20f).roundToInt() / 20f).coerceIn(0.55f, 1.15f)
            onScaleChange(snapped)
            onScaleCommit(snapped)
        }
    }
}

@Composable
private fun ExpressiveTransportRow(
    isPlaying: Boolean,
    buttonSize: Dp,
    compactHeight: Boolean,
    maxRowWidth: Dp,
    accentColor: Color,
    onAccentColor: Color,
    alignment: NowPlayingControlsAlignment,
    buttonOrder: NowPlayingButtonOrder,
    buttonAlpha: Float,
    onSkipPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeAlpha = buttonAlpha.coerceIn(0.15f, 1.0f)
    val playBg = accentColor.copy(alpha = safeAlpha)
    val sideBg = accentColor.copy(alpha = (0.92f * safeAlpha).coerceIn(0.12f, 0.92f))
    val borderStroke = if (safeAlpha < 0.88f) {
        BorderStroke(1.dp, accentColor.copy(alpha = (0.50f * (1f - safeAlpha) + 0.14f).coerceIn(0.14f, 0.58f)))
    } else null
    val playFg = lerp(
        Color.White,
        onAccentColor,
        ((safeAlpha - 0.28f) / 0.48f).coerceIn(0f, 1f)
    )

    val playInteraction = remember { MutableInteractionSource() }
    val playPressed by playInteraction.collectIsPressedAsState()
    val playScale by animateFloatAsState(
        targetValue = if (playPressed) 0.96f else 1f,
        animationSpec = ExpressiveMotion.spatialSpring(),
        label = "expPlayScale"
    )

    val prevInteraction = remember { MutableInteractionSource() }
    val prevPressed by prevInteraction.collectIsPressedAsState()
    val prevScale by animateFloatAsState(
        targetValue = if (prevPressed) 0.95f else 1f,
        animationSpec = ExpressiveMotion.spatialSpring(),
        label = "expPrevScale"
    )

    val nextInteraction = remember { MutableInteractionSource() }
    val nextPressed by nextInteraction.collectIsPressedAsState()
    val nextScale by animateFloatAsState(
        targetValue = if (nextPressed) 0.95f else 1f,
        animationSpec = ExpressiveMotion.spatialSpring(),
        label = "expNextScale"
    )

    val slots = remember(buttonOrder) { orderedTransportSlots(buttonOrder) }
    val playPillWidth = if (compactHeight) {
        98.dp
    } else {
        minOf(132.dp, (maxRowWidth - (buttonSize * 2) - 24.dp).coerceAtLeast(96.dp))
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp, alignment.toHorizontalAlignment()),
        verticalAlignment = Alignment.CenterVertically
    ) {
        slots.forEach { slot ->
            when (slot) {
                TransportSlot.PLAY_PAUSE -> {
                    Surface(
                        shape = CircleShape,
                        color = playBg,
                        border = borderStroke,
                        modifier = Modifier
                            .width(playPillWidth)
                            .height(buttonSize)
                            .graphicsLayer {
                                scaleX = playScale
                                scaleY = playScale
                            }
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = playInteraction,
                                indication = androidx.compose.material3.ripple(),
                                onClick = onTogglePlayPause
                            )
                            .testTag("now_playing_play_pause")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (isPlaying) "PAUSE" else "PLAY",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = if (compactHeight) 16.sp else 20.sp,
                                letterSpacing = 1.sp,
                                color = playFg
                            )
                        }
                    }
                }
                TransportSlot.PREVIOUS -> {
                    Surface(
                        shape = CircleShape,
                        color = sideBg,
                        border = borderStroke,
                        modifier = Modifier
                            .size(buttonSize)
                            .graphicsLayer {
                                scaleX = prevScale
                                scaleY = prevScale
                            }
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = prevInteraction,
                                indication = androidx.compose.material3.ripple(),
                                onClick = onSkipPrevious
                            )
                            .testTag("now_playing_previous")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = "Previous track",
                                tint = playFg,
                                modifier = Modifier.size(if (compactHeight) 24.dp else 28.dp)
                            )
                        }
                    }
                }
                TransportSlot.NEXT -> {
                    Surface(
                        shape = CircleShape,
                        color = sideBg,
                        border = borderStroke,
                        modifier = Modifier
                            .size(buttonSize)
                            .graphicsLayer {
                                scaleX = nextScale
                                scaleY = nextScale
                            }
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = nextInteraction,
                                indication = androidx.compose.material3.ripple(),
                                onClick = onSkipNext
                            )
                            .testTag("now_playing_next")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "Next track",
                                tint = playFg,
                                modifier = Modifier.size(if (compactHeight) 24.dp else 28.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SplitTransportButtonGroup(
    isPlaying: Boolean,
    alignment: NowPlayingControlsAlignment = NowPlayingControlsAlignment.CENTER,
    buttonOrder: NowPlayingButtonOrder = NowPlayingButtonOrder.PREV_PLAY_NEXT,
    buttonAlpha: Float = 1.0f,
    onSkipPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeAlpha = buttonAlpha.coerceIn(0.15f, 1.0f)
    val prevInteraction = remember { MutableInteractionSource() }
    val prevPressed by prevInteraction.collectIsPressedAsState()
    val prevInnerCorner by animateDpAsState(
        targetValue = if (prevPressed) 20.dp else 8.dp,
        animationSpec = ExpressiveMotion.spatialSpring(),
        label = "prevInnerCorner"
    )
    val prevScale by animateFloatAsState(
        targetValue = if (prevPressed) 0.94f else 1f,
        animationSpec = ExpressiveMotion.spatialSpring(),
        label = "prevScale"
    )

    val playInteraction = remember { MutableInteractionSource() }
    val playPressed by playInteraction.collectIsPressedAsState()
    val playCorner by animateDpAsState(
        targetValue = when {
            playPressed -> 14.dp
            isPlaying -> 18.dp
            else -> 32.dp
        },
        animationSpec = ExpressiveMotion.spatialSpring(),
        label = "playCorner"
    )
    val playWidth by animateDpAsState(
        targetValue = when {
            playPressed -> 106.dp
            isPlaying -> 100.dp
            else -> 92.dp
        },
        animationSpec = ExpressiveMotion.spatialSpring(),
        label = "playWidth"
    )
    val playScale by animateFloatAsState(
        targetValue = if (playPressed) 0.94f else 1f,
        animationSpec = ExpressiveMotion.spatialSpring(),
        label = "playScale"
    )

    val nextInteraction = remember { MutableInteractionSource() }
    val nextPressed by nextInteraction.collectIsPressedAsState()
    val nextInnerCorner by animateDpAsState(
        targetValue = if (nextPressed) 20.dp else 8.dp,
        animationSpec = ExpressiveMotion.spatialSpring(),
        label = "nextInnerCorner"
    )
    val nextScale by animateFloatAsState(
        targetValue = if (nextPressed) 0.94f else 1f,
        animationSpec = ExpressiveMotion.spatialSpring(),
        label = "nextScale"
    )

    val sideBg = NowPlayingControlSurface.copy(alpha = (0.85f * safeAlpha).coerceIn(0.10f, 0.85f))
    val playBg = NowPlayingPlaySurface.copy(alpha = safeAlpha)
    val sideBorder = if (safeAlpha < 0.88f) {
        BorderStroke(1.dp, Color.White.copy(alpha = (0.36f * (1f - safeAlpha) + 0.12f).coerceIn(0.12f, 0.45f)))
    } else null
    val playBorder = if (safeAlpha < 0.88f) {
        BorderStroke(1.dp, NowPlayingPlaySurface.copy(alpha = (0.48f * (1f - safeAlpha) + 0.14f).coerceIn(0.14f, 0.56f)))
    } else null
    val playIconTint = lerp(
        Color.White,
        NowPlayingPlayIcon,
        ((safeAlpha - 0.25f) / 0.50f).coerceIn(0f, 1f)
    )

    val slots = remember(buttonOrder) { orderedTransportSlots(buttonOrder) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp, alignment.toHorizontalAlignment()),
        verticalAlignment = Alignment.CenterVertically
    ) {
        slots.forEachIndexed { idx, slot ->
            val isFirst = idx == 0
            val isLast = idx == slots.lastIndex
            when (slot) {
                TransportSlot.PREVIOUS -> {
                    val prevShape = RoundedCornerShape(
                        topStart = if (isFirst) 30.dp else prevInnerCorner,
                        bottomStart = if (isFirst) 30.dp else prevInnerCorner,
                        topEnd = if (isLast) 30.dp else prevInnerCorner,
                        bottomEnd = if (isLast) 30.dp else prevInnerCorner
                    )
                    Surface(
                        shape = prevShape,
                        color = sideBg,
                        border = sideBorder,
                        modifier = Modifier
                            .width(72.dp)
                            .height(60.dp)
                            .graphicsLayer {
                                scaleX = prevScale
                                scaleY = prevScale
                            }
                            .clip(prevShape)
                            .clickable(
                                interactionSource = prevInteraction,
                                indication = androidx.compose.material3.ripple(),
                                onClick = onSkipPrevious
                            )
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
                }
                TransportSlot.PLAY_PAUSE -> {
                    val playShape = RoundedCornerShape(playCorner)
                    Surface(
                        shape = playShape,
                        color = playBg,
                        border = playBorder,
                        shadowElevation = if (safeAlpha >= 0.72f) 6.dp else 0.dp,
                        modifier = Modifier
                            .width(playWidth)
                            .height(64.dp)
                            .graphicsLayer {
                                scaleX = playScale
                                scaleY = playScale
                            }
                            .clip(playShape)
                            .clickable(
                                interactionSource = playInteraction,
                                indication = androidx.compose.material3.ripple(),
                                onClick = onTogglePlayPause
                            )
                            .testTag("now_playing_play_pause")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = playIconTint,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }
                TransportSlot.NEXT -> {
                    val nextShape = RoundedCornerShape(
                        topStart = if (isFirst) 30.dp else nextInnerCorner,
                        bottomStart = if (isFirst) 30.dp else nextInnerCorner,
                        topEnd = if (isLast) 30.dp else nextInnerCorner,
                        bottomEnd = if (isLast) 30.dp else nextInnerCorner
                    )
                    Surface(
                        shape = nextShape,
                        color = sideBg,
                        border = sideBorder,
                        modifier = Modifier
                            .width(72.dp)
                            .height(60.dp)
                            .graphicsLayer {
                                scaleX = nextScale
                                scaleY = nextScale
                            }
                            .clip(nextShape)
                            .clickable(
                                interactionSource = nextInteraction,
                                indication = androidx.compose.material3.ripple(),
                                onClick = onSkipNext
                            )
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
            }
        }
    }
}

@Composable
private fun DockPillButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    isLeading: Boolean,
    isTrailing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    activeBg: Color = NowPlayingPlaySurface.copy(alpha = 0.28f),
    activeTint: Color = NowPlayingPlaySurface,
    inactiveBg: Color = NowPlayingDockButton.copy(alpha = 0.85f)
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val outerRadius = 22.dp
    val innerRadius by animateDpAsState(
        targetValue = if (active || pressed) 22.dp else 8.dp,
        animationSpec = ExpressiveMotion.bouncySpatialSpring(),
        label = "dockInnerRadius"
    )
    val startCorner = if (isLeading) outerRadius else innerRadius
    val endCorner = if (isTrailing) outerRadius else innerRadius
    val shape = RoundedCornerShape(
        topStart = startCorner,
        bottomStart = startCorner,
        topEnd = endCorner,
        bottomEnd = endCorner
    )
    val bgColor by animateColorAsState(
        targetValue = if (active) activeBg else inactiveBg,
        animationSpec = ExpressiveMotion.fastEffectsSpring(),
        label = "dockBg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (active) activeTint else Color.White,
        animationSpec = ExpressiveMotion.fastEffectsSpring(),
        label = "dockTint"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = ExpressiveMotion.bouncySpatialSpring(),
        label = "dockScale"
    )

    Surface(
        shape = shape,
        color = bgColor,
        modifier = modifier
            .height(50.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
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
    modifier: Modifier = Modifier,
    isScrubbing: Boolean = false
) {
    val amplitudeFactor by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = ExpressiveMotion.spatialSpring(),
        label = "waveAmplitude"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "wavePhase")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = AnimRepeatMode.Restart
        ),
        label = "phase"
    )
    val effectivePhase = if (isPlaying && !isScrubbing) wavePhase else 0f

    Canvas(
        modifier = modifier
            .height(36.dp)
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
        val strokePx = 4.dp.toPx()
        val thumbHalfWidth = 2.dp.toPx()
        val thumbHalfHeight = 11.dp.toPx()
        val trackGap = 6.dp.toPx()
        val horizontalPad = 4.dp.toPx()
        val usableWidth = (size.width - horizontalPad * 2f).coerceAtLeast(1f)
        val thumbX = horizontalPad + usableWidth * progress.coerceIn(0f, 1f)
        val trackRightEnd = size.width - horizontalPad

        // Inactive flat track on right of vertical thumb bar (with gap matching M3 Expressive slider)
        val inactiveStart = thumbX + thumbHalfWidth + trackGap
        if (trackRightEnd > inactiveStart) {
            drawLine(
                color = inactiveColor,
                start = Offset(inactiveStart, centerY),
                end = Offset(trackRightEnd, centerY),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )
            // Stop-indicator dot at the far right end of the track
            drawCircle(
                color = activeColor,
                radius = strokePx / 2f,
                center = Offset(trackRightEnd, centerY)
            )
        }

        // Active segment: wavy when playing, flat straight bar when paused
        val activeStart = horizontalPad
        val activeEnd = (thumbX - thumbHalfWidth - 2.dp.toPx()).coerceAtLeast(activeStart)
        val amplitude = 4.5.dp.toPx() * amplitudeFactor
        val wavelength = 34.dp.toPx()

        if (activeEnd > activeStart) {
            if (amplitude <= 0.15f) {
                drawLine(
                    color = activeColor,
                    start = Offset(activeStart, centerY),
                    end = Offset(activeEnd, centerY),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round
                )
            } else {
                val path = Path()
                var x = activeStart
                val step = 1.5.dp.toPx()
                val startY = centerY + sin(((x - activeStart) / wavelength) * 2f * PI.toFloat() - effectivePhase) * amplitude
                path.moveTo(x, startY)
                while (x < activeEnd) {
                    x = (x + step).coerceAtMost(activeEnd)
                    val y = centerY + sin(((x - activeStart) / wavelength) * 2f * PI.toFloat() - effectivePhase) * amplitude
                    path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = activeColor,
                    style = Stroke(
                        width = strokePx,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }

        // Vertical rounded pill handle thumb matching reference screenshots
        drawLine(
            color = activeColor,
            start = Offset(thumbX, centerY - thumbHalfHeight),
            end = Offset(thumbX, centerY + thumbHalfHeight),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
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

internal fun resolveCurrentLyricLine(
    lyricsContent: LyricsContent?,
    queryTitle: String,
    songTitle: String,
    positionMs: Long
): String? {
    val content = lyricsContent ?: return null
    val titleMatches = queryTitle.isBlank() ||
        queryTitle.trim().equals(songTitle.trim(), ignoreCase = true) ||
        content.title.trim().equals(songTitle.trim(), ignoreCase = true)
    if (!titleMatches) return null

    val synced = content.syncedLines
    if (synced.isNotEmpty()) {
        val active = synced.lastOrNull { it.timeMs <= positionMs + 250L && it.text.isNotBlank() }
            ?: synced.firstOrNull { it.text.isNotBlank() }
        return active?.text?.trim()?.takeIf { it.isNotEmpty() }
    }
    return content.plainLyrics
        .lineSequence()
        .map { it.trim() }
        .firstOrNull { it.isNotEmpty() }
}

@Composable
private fun CurrentLyricPreviewStrip(
    currentLine: String?,
    isFetching: Boolean,
    accentColor: Color,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = ExpressiveMotion.spatialSpring(),
        label = "lyricPreviewScale"
    )
    val displayText = when {
        !currentLine.isNullOrBlank() -> currentLine
        isFetching -> "Finding lyrics..."
        else -> "Tap for lyrics"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Lyrics,
                contentDescription = "Current lyric preview",
                tint = accentColor,
                modifier = Modifier.size(16.dp)
            )
            AnimatedContent(
                targetState = displayText,
                transitionSpec = {
                    fadeIn(tween(150)) togetherWith fadeOut(tween(120))
                },
                label = "currentLyricLineAnim",
                modifier = Modifier.weight(1f)
            ) { lineText ->
                Text(
                    text = lineText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (currentLine.isNullOrBlank()) FontWeight.Normal else FontWeight.SemiBold,
                    color = if (currentLine.isNullOrBlank()) Color.White.copy(alpha = 0.68f) else Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
