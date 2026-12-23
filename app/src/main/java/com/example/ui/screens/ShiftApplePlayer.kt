/*
 * Shift Apple-Style Player Screen for EchoX.
 *
 * Adapted idiomatically in Kotlin + Jetpack Compose from Shift
 * (https://github.com/isaiahscape/shift, GPL-3.0).
 */

package com.example.ui.screens

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.local.SongEntity
import com.example.data.model.RepeatMode
import com.example.player.PlaybackUiState
import com.example.ui.LyricsUiState
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.formatDuration
import com.example.ui.theme.AlbumArtPalette
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.NowPlayingAccentMode
import com.example.ui.theme.rememberReducedMotion
import kotlin.math.roundToInt

private enum class ShiftPane { MAIN, LYRICS, QUEUE }

private const val SHIFT_PAUSED_ART_SCALE = 0.86f
private const val SHIFT_SCRUB_ART_SCALE = 0.94f
private val ShiftArtworkEasing = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1f)

/**
 * Apple Music-inspired Now Playing look ported from Shift:
 * - Artwork shrinks gracefully when paused (0.86x) or scrubbing (0.94x)
 * - Marquee-ready title & artist row paired with circular glass Star & More pills
 * - Single-line swept lyric strip directly above the hairline capsule scrubber
 * - Oversized clean transport glyphs (Rewind / Play-Pause / Fast-Forward)
 * - Real system AudioManager volume capsule flanked by speaker icons
 * - Bottom dock with Lyrics, Shuffle, Repeat, and Queue
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun ShiftAppleNowPlayingContent(
    song: SongEntity,
    playbackState: PlaybackUiState,
    favoriteSong: Boolean,
    lyricsState: LyricsUiState,
    albumArtPalette: AlbumArtPalette?,
    showArtistName: Boolean,
    showFavoriteButton: Boolean,
    showSeekTimes: Boolean,
    showRemainingTime: Boolean,
    showVolumeSlider: Boolean,
    lyricsTextScale: Float,
    accentMode: NowPlayingAccentMode,
    lyricsOffsetMs: Long,
    lyricsRomanizationEnabled: Boolean,
    liveArtScale: Float,
    onLiveArtScaleChange: (Float) -> Unit,
    onAlbumArtScaleCommit: (Float) -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    onCollapse: () -> Unit,
    onPrepareLyrics: () -> Unit,
    onOpenFullLyricsEditor: () -> Unit,
    onOpenMoreMenu: () -> Unit,
    moreDropdownContent: @Composable () -> Unit,
    onScrubStateChange: (Boolean) -> Unit,
    onSubPaneOpenChange: (Boolean) -> Unit = {},
    onSeekTo: (Long) -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSkipPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSelectQueueIndex: (Int) -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    val echoXHaptics = LocalEchoXHaptics.current
    val fallbackScheme = MaterialTheme.colorScheme
    val rawPalette = remember(albumArtPalette, fallbackScheme, accentMode) {
        buildShiftPlayerPalette(albumArtPalette, fallbackScheme, accentMode)
    }

    val bgTop by animateColorAsState(rawPalette.bgTop, ExpressiveMotion.snappyTween(340, reducedMotion = reducedMotion), label = "shiftBgTop")
    val bgMid by animateColorAsState(rawPalette.bgMid, ExpressiveMotion.snappyTween(340, reducedMotion = reducedMotion), label = "shiftBgMid")
    val bgBottom by animateColorAsState(rawPalette.bgBottom, ExpressiveMotion.snappyTween(340, reducedMotion = reducedMotion), label = "shiftBgBottom")

    val liveProgress = rememberLivePlaybackProgress(playbackState)
    val durationMs = liveProgress.durationMs.coerceAtLeast(1L)
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember { mutableFloatStateOf(0f) }
    val shownFraction = if (isScrubbing) scrubFraction else (liveProgress.positionMs.toFloat() / durationMs).coerceIn(0f, 1f)

    var pane by rememberSaveable { mutableStateOf(ShiftPane.MAIN) }
    LaunchedEffect(pane) {
        onSubPaneOpenChange(pane != ShiftPane.MAIN)
    }
    DisposableEffect(Unit) {
        onDispose {
            onSubPaneOpenChange(false)
            onScrubStateChange(false)
        }
    }
    BackHandler(enabled = pane != ShiftPane.MAIN) {
        pane = ShiftPane.MAIN
    }

    val targetArtScale = when {
        !playbackState.isPlaying -> SHIFT_PAUSED_ART_SCALE
        isScrubbing -> SHIFT_SCRUB_ART_SCALE
        else -> 1f
    } * liveArtScale.coerceIn(0.65f, 1.12f)
    val animatedArtScale by animateFloatAsState(
        targetValue = targetArtScale,
        animationSpec = if (reducedMotion) snap() else tween(260, easing = ShiftArtworkEasing),
        label = "shiftArtScale"
    )

    val artSharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                sharedContentState = rememberSharedContentState(key = "mini_to_now_playing_art_${song.id}"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = ExpressiveMotion.miniPlayerBoundsTransform(reducedMotion),
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(14.dp))
            )
        }
    } else Modifier

    val swipeState = rememberHorizontalSwipeSkipState(thresholdDp = 64.dp, maxDragDp = 120.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to bgTop,
                    0.44f to bgMid,
                    1f to bgBottom
                )
            )
    ) {
        SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
            val paneBoundsTransform = { _: androidx.compose.ui.geometry.Rect, _: androidx.compose.ui.geometry.Rect ->
                if (reducedMotion) snap() else spring<androidx.compose.ui.geometry.Rect>(
                    dampingRatio = 0.84f,
                    stiffness = 340f
                )
            }
            AnimatedContent(
                targetState = pane,
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(snap()) togetherWith fadeOut(snap())
                    } else if (targetState != ShiftPane.MAIN && initialState == ShiftPane.MAIN) {
                        (slideInVertically(
                            animationSpec = spring(dampingRatio = 0.86f, stiffness = 340f),
                            initialOffsetY = { it / 12 }
                        ) + scaleIn(
                            initialScale = 0.92f,
                            animationSpec = spring(dampingRatio = 0.84f, stiffness = 340f)
                        ) + fadeIn(tween(220, delayMillis = 40))) togetherWith (
                            scaleOut(
                                targetScale = 0.88f,
                                animationSpec = tween(220, easing = FastOutSlowInEasing)
                            ) + fadeOut(tween(150))
                        )
                    } else if (targetState == ShiftPane.MAIN) {
                        (scaleIn(
                            initialScale = 0.88f,
                            animationSpec = spring(dampingRatio = 0.82f, stiffness = 330f)
                        ) + fadeIn(tween(240, delayMillis = 30))) togetherWith (
                            slideOutVertically(
                                animationSpec = tween(200, easing = FastOutSlowInEasing),
                                targetOffsetY = { it / 14 }
                            ) + scaleOut(
                                targetScale = 0.93f,
                                animationSpec = tween(200, easing = FastOutSlowInEasing)
                            ) + fadeOut(tween(140))
                        )
                    } else {
                        (scaleIn(initialScale = 0.95f, animationSpec = spring(dampingRatio = 0.84f, stiffness = 360f)) +
                            fadeIn(tween(180, delayMillis = 30))) togetherWith (
                            scaleOut(targetScale = 0.96f, animationSpec = tween(130)) + fadeOut(tween(120))
                        )
                    }
                },
                label = "shiftPane",
                modifier = Modifier.fillMaxSize()
            ) { currentPane ->
                val innerArtScope = this@SharedTransitionLayout
                val innerArtVisibility = this@AnimatedContent
                val paneArtSharedModifier = with(innerArtScope) {
                    Modifier.sharedElement(
                        sharedContentState = rememberSharedContentState(key = "shift_pane_art_${song.id}"),
                        animatedVisibilityScope = innerArtVisibility,
                        boundsTransform = paneBoundsTransform,
                        clipInOverlayDuringTransition = OverlayClip(
                            RoundedCornerShape(if (currentPane == ShiftPane.MAIN) 14.dp else 10.dp)
                        )
                    )
                }
                when (currentPane) {
                    ShiftPane.MAIN -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 560.dp)
                                .padding(horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Top drag handle strip
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = onCollapse
                                    )
                                    .testTag("now_playing_collapse"),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp, 5.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.28f))
                                )
                            }

                            // Artwork stage (centered square with Apple-style paused shrink)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .horizontalSwipeToSkip(
                                        state = swipeState,
                                        reducedMotion = reducedMotion,
                                        enabled = !isScrubbing,
                                        onSkipNext = onSkipNext,
                                        onSkipPrevious = onSkipPrevious
                                    )
                                    .pinchToResizeArtwork(
                                        currentScale = { liveArtScale },
                                        onScaleChange = onLiveArtScaleChange,
                                        onScaleCommit = onAlbumArtScaleCommit
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                val elevation by animateDpAsState(
                                    targetValue = if (playbackState.isPlaying) 20.dp else 8.dp,
                                    animationSpec = if (reducedMotion) snap() else tween(260),
                                    label = "shiftArtShadow"
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .then(artSharedModifier)
                                ) {
                                    AlbumArtwork(
                                        artUri = song.effectiveArtUri,
                                        contentDescription = song.title,
                                        shape = RoundedCornerShape(14.dp),
                                        iconSize = 64.dp,
                                        decodeSizePx = 800,
                                        allowAnimation = true,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .graphicsLayer {
                                                scaleX = animatedArtScale
                                                scaleY = animatedArtScale
                                                translationX = swipeState.offsetX.value * 0.55f
                                            }
                                            .shadow(elevation, RoundedCornerShape(14.dp), clip = false)
                                            .then(paneArtSharedModifier)
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                                onClick = {
                                                    echoXHaptics.perform(EchoXHapticAction.PLAY_PAUSE)
                                                    onTogglePlayPause()
                                                }
                                            )
                                    )
                                }

                                NowPlayingSwipePreviewPill(
                                    state = swipeState,
                                    playbackState = playbackState,
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = 8.dp)
                                )
                            }

                            Spacer(Modifier.height(14.dp))

                            // Title + Artist paired with circular glass Star & More pills
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = song.title,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 21.sp
                                        ),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (showArtistName) {
                                        Text(
                                            text = song.artist,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 18.sp
                                            ),
                                            color = Color.White.copy(alpha = 0.72f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (showFavoriteButton) {
                                    ShiftGlassCircleButton(
                                        icon = if (favoriteSong) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                        contentDescription = if (favoriteSong) "Remove from favorites" else "Favorite",
                                        active = favoriteSong,
                                        testTag = "shift_favorite_button",
                                        onClick = {
                                            echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                            onToggleFavorite()
                                        }
                                    )
                                }
                                Box {
                                    ShiftGlassCircleButton(
                                        icon = Icons.Rounded.MoreHoriz,
                                        contentDescription = "Audio & player options",
                                        active = false,
                                        testTag = "now_playing_more_button",
                                        onClick = onOpenMoreMenu
                                    )
                                    moreDropdownContent()
                                }
                            }

                            Spacer(Modifier.height(6.dp))

                            // Current swept lyric strip directly above the scrubber
                            ShiftCurrentLyricStrip(
                                song = song,
                                lyricsState = lyricsState,
                                positionMs = liveProgress.positionMs,
                                lyricsOffsetMs = lyricsOffsetMs,
                                isPlaying = playbackState.isPlaying,
                                accentColor = Color.White,
                                onClick = {
                                    onPrepareLyrics()
                                    pane = ShiftPane.LYRICS
                                }
                            )

                            Spacer(Modifier.height(2.dp))

                            // Hairline pill scrubber + timestamps + optional format badge
                            ShiftHairlineScrubber(
                                fraction = shownFraction,
                                isScrubbing = isScrubbing,
                                durationMs = liveProgress.durationMs,
                                showTimes = showSeekTimes,
                                showRemaining = showRemainingTime,
                                centerLabel = formatTrackMetaBadge(song),
                                reducedMotion = reducedMotion,
                                onScrub = { frac ->
                                    isScrubbing = true
                                    scrubFraction = frac
                                    onScrubStateChange(true)
                                },
                                onScrubFinish = {
                                    val target = (scrubFraction * durationMs).toLong().coerceIn(0L, durationMs)
                                    isScrubbing = false
                                    onScrubStateChange(false)
                                    echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                    onSeekTo(target)
                                }
                            )

                            Spacer(Modifier.height(14.dp))

                            // Oversized clean transport glyphs
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ShiftTransportGlyph(
                                    icon = Icons.Rounded.FastRewind,
                                    contentDescription = "Previous track",
                                    iconSize = 42.dp,
                                    reducedMotion = reducedMotion,
                                    testTag = "shift_previous_button",
                                    onClick = {
                                        echoXHaptics.perform(EchoXHapticAction.TRACK_SKIP)
                                        onSkipPrevious()
                                    }
                                )
                                ShiftTransportGlyph(
                                    icon = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                                    iconSize = 54.dp,
                                    reducedMotion = reducedMotion,
                                    testTag = "shift_play_pause_button",
                                    onClick = {
                                        echoXHaptics.perform(EchoXHapticAction.PLAY_PAUSE)
                                        onTogglePlayPause()
                                    }
                                )
                                ShiftTransportGlyph(
                                    icon = Icons.Rounded.FastForward,
                                    contentDescription = "Next track",
                                    iconSize = 42.dp,
                                    reducedMotion = reducedMotion,
                                    testTag = "shift_next_button",
                                    onClick = {
                                        echoXHaptics.perform(EchoXHapticAction.TRACK_SKIP)
                                        onSkipNext()
                                    }
                                )
                            }

                            if (showVolumeSlider) {
                                Spacer(Modifier.height(16.dp))
                                ShiftSystemVolumeRow(reducedMotion = reducedMotion)
                            } else {
                                Spacer(Modifier.height(12.dp))
                            }

                            Spacer(Modifier.height(10.dp))

                            // Bottom 4-action dock: Lyrics, Shuffle, Repeat, Queue
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ShiftBottomDockButton(
                                    icon = Icons.Rounded.Lyrics,
                                    contentDescription = "Lyrics",
                                    active = false,
                                    testTag = "shift_lyrics_button",
                                    onClick = {
                                        onPrepareLyrics()
                                        pane = ShiftPane.LYRICS
                                    }
                                )
                                ShiftBottomDockButton(
                                    icon = Icons.Rounded.Shuffle,
                                    contentDescription = "Shuffle",
                                    active = playbackState.shuffleEnabled,
                                    testTag = "shift_shuffle_button",
                                    onClick = {
                                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                        onToggleShuffle()
                                    }
                                )
                                ShiftBottomDockButton(
                                    icon = if (playbackState.repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                    contentDescription = "Repeat",
                                    active = playbackState.repeatMode != RepeatMode.OFF,
                                    testTag = "shift_repeat_button",
                                    onClick = {
                                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                        onCycleRepeat()
                                    }
                                )
                                ShiftBottomDockButton(
                                    icon = Icons.AutoMirrored.Rounded.QueueMusic,
                                    contentDescription = "Up Next queue",
                                    active = false,
                                    testTag = "shift_queue_button",
                                    onClick = { pane = ShiftPane.QUEUE }
                                )
                            }
                        }
                    }
                }

                ShiftPane.LYRICS -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        ShiftSecondaryTopBar(
                            song = song,
                            titleLabel = "Lyrics",
                            onBack = { pane = ShiftPane.MAIN },
                            onMore = onOpenMoreMenu,
                            moreDropdownContent = moreDropdownContent,
                            artworkModifier = paneArtSharedModifier
                        )
                        ShiftFullLyricsPanel(
                            song = song,
                            lyricsState = lyricsState,
                            positionMs = liveProgress.positionMs,
                            lyricsOffsetMs = lyricsOffsetMs,
                            lyricsTextScale = lyricsTextScale,
                            romanizationEnabled = lyricsRomanizationEnabled,
                            isPlaying = playbackState.isPlaying,
                            accentColor = Color.White,
                            backdropTop = bgTop,
                            backdropBottom = bgBottom,
                            onSeekTo = onSeekTo,
                            onRetryFetch = onPrepareLyrics,
                            onOpenFullEditor = onOpenFullLyricsEditor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                ShiftPane.QUEUE -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        ShiftSecondaryTopBar(
                            song = song,
                            titleLabel = "Up Next",
                            onBack = { pane = ShiftPane.MAIN },
                            onMore = onOpenMoreMenu,
                            moreDropdownContent = moreDropdownContent,
                            artworkModifier = paneArtSharedModifier
                        )
                        ShiftQueueList(
                            queue = playbackState.queue,
                            currentIndex = playbackState.currentIndex,
                            onSelectIndex = { idx ->
                                onSelectQueueIndex(idx)
                                pane = ShiftPane.MAIN
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun ShiftGlassCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = if (active) 0.28f else 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun ShiftTransportGlyph(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    iconSize: androidx.compose.ui.unit.Dp,
    reducedMotion: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.84f else 1f,
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.56f, stiffness = 700f),
        label = "shiftTransportScale"
    )
    Surface(
        shape = CircleShape,
        color = if (pressed) Color.White.copy(alpha = 0.16f) else Color.Transparent,
        onClick = onClick,
        interactionSource = interaction,
        modifier = Modifier
            .size(68.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
private fun ShiftHairlineScrubber(
    fraction: Float,
    isScrubbing: Boolean,
    durationMs: Long,
    showTimes: Boolean,
    showRemaining: Boolean,
    centerLabel: String?,
    reducedMotion: Boolean,
    onScrub: (Float) -> Unit,
    onScrubFinish: () -> Unit
) {
    val barHeight by animateDpAsState(
        targetValue = if (isScrubbing) 14.dp else 7.dp,
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "shiftScrubHeight"
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .pointerInput(durationMs) {
                    detectTapGestures { offset ->
                        if (size.width > 0) {
                            onScrub((offset.x / size.width).coerceIn(0f, 1f))
                            onScrubFinish()
                        }
                    }
                }
                .pointerInput(durationMs) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            if (size.width > 0) {
                                onScrub((offset.x / size.width).coerceIn(0f, 1f))
                            }
                        },
                        onDragEnd = onScrubFinish,
                        onDragCancel = onScrubFinish,
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            if (size.width > 0) {
                                onScrub((change.position.x / size.width).coerceIn(0f, 1f))
                            }
                        }
                    )
                }
                .testTag("shift_scrubber"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.24f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction.coerceIn(0f, 1f))
                        .height(barHeight)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = if (isScrubbing) 1f else 0.85f))
                )
            }
        }
        if (showTimes || centerLabel != null) {
            val posMs = (fraction * durationMs).toLong().coerceIn(0L, durationMs)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (showTimes) formatDuration(posMs) else "",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White.copy(alpha = 0.65f)
                )
                if (centerLabel != null) {
                    Text(
                        text = centerLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.48f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = if (showTimes) {
                        if (showRemaining) formatRemainingDuration(posMs, durationMs) else formatDuration(durationMs)
                    } else "",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White.copy(alpha = 0.65f)
                )
            }
        }
    }
}

@Composable
private fun ShiftSystemVolumeRow(reducedMotion: Boolean) {
    val context = LocalContext.current
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }
    val maxVolume = remember(audioManager) {
        (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
    }
    var volumeLevel by remember {
        mutableFloatStateOf(
            ((audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: maxVolume / 2).toFloat() / maxVolume)
                .coerceIn(0f, 1f)
        )
    }
    var dragging by remember { mutableStateOf(false) }

    DisposableEffect(context, audioManager) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (!dragging && audioManager != null) {
                    volumeLevel = (audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVolume)
                        .coerceIn(0f, 1f)
                }
            }
        }
        val filter = IntentFilter("android.media.VOLUME_CHANGED_ACTION")
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }

    val barHeight by animateDpAsState(
        targetValue = if (dragging) 12.dp else 7.dp,
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "shiftVolHeight"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeDown,
            contentDescription = "Lower volume",
            tint = Color.White.copy(alpha = 0.65f),
            modifier = Modifier.size(18.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(30.dp)
                .pointerInput(maxVolume) {
                    detectTapGestures { offset ->
                        if (size.width > 0) {
                            val v = (offset.x / size.width).coerceIn(0f, 1f)
                            volumeLevel = v
                            audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, (v * maxVolume).roundToInt(), 0)
                        }
                    }
                }
                .pointerInput(maxVolume) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragging = true },
                        onDragEnd = { dragging = false },
                        onDragCancel = { dragging = false },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            if (size.width > 0) {
                                val v = (change.position.x / size.width).coerceIn(0f, 1f)
                                volumeLevel = v
                                audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, (v * maxVolume).roundToInt(), 0)
                            }
                        }
                    )
                }
                .testTag("shift_volume_slider"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.24f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(volumeLevel.coerceIn(0f, 1f))
                        .height(barHeight)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = if (dragging) 1f else 0.78f))
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = "Raise volume",
            tint = Color.White.copy(alpha = 0.65f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun ShiftBottomDockButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (active) Color.White.copy(alpha = 0.24f) else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) Color.White else Color.White.copy(alpha = 0.72f),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
