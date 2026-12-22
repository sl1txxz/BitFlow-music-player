/*
 * Poster Player Screen for EchoX.
 *
 * Adapted idiomatically in Kotlin + Jetpack Compose from Shift
 * (https://github.com/isaiahscape/shift, GPL-3.0).
 * Poster skin concept (curved rim artwork & curved seek arc) inspired by
 * Mochy Music by @realidkroo (https://github.com/realidkroo/Mochy-Music, GPL-3.0).
 */

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2

private enum class PosterPane { MAIN, LYRICS, QUEUE }

private val POSTER_SEEK_FOOTER = 38.dp
private const val POSTER_START_PEEK_MS = 3_000L
private const val POSTER_RELEASE_HOLD_MS = 1_400L

@Immutable
internal data class ShiftPlayerPalette(
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val accent: Color,
    val mutedAccent: Color,
    val ink: Color
)

internal fun buildShiftPlayerPalette(
    albumArtPalette: AlbumArtPalette?,
    fallbackScheme: ColorScheme,
    accentMode: NowPlayingAccentMode
): ShiftPlayerPalette {
    val seed = when (accentMode) {
        NowPlayingAccentMode.ALBUM_ART -> albumArtPalette?.vibrant ?: fallbackScheme.primary
        NowPlayingAccentMode.THEME -> fallbackScheme.primary
        NowPlayingAccentMode.OCEAN_TEAL -> Color(0xFF0E8A96)
    }
    val base = Color(0xFF141417)
    val bgTop = lerp(base, seed, 0.28f)
    val bgMid = lerp(base, seed, 0.48f)
    val bgBottom = lerp(base, seed, 0.14f)
    val ink = if (seed.luminance() < 0.35f) lerp(seed, Color.White, 0.72f) else lerp(seed, Color.White, 0.56f)
    return ShiftPlayerPalette(
        bgTop = bgTop,
        bgMid = bgMid,
        bgBottom = bgBottom,
        accent = Color.White,
        mutedAccent = Color.White.copy(alpha = 0.70f),
        ink = ink
    )
}

private fun posterRimPoint(size: Size, fraction: Float, curveHeight: Float): Offset =
    Offset(size.width * fraction, size.height * 0.95f - curveHeight * 0.33f * fraction * fraction)

private fun Path.addPosterMask(bounds: Size, footer: Float, curveHeightRef: Float?) {
    val size = Size(bounds.width, (bounds.height - footer).coerceAtLeast(1f))
    val curveHeight = (curveHeightRef ?: size.height).coerceAtMost(size.height)
    val leftY = posterRimPoint(size, 0f, curveHeight).y
    val midCtrlY = size.height * 0.95f - curveHeight * 0.11f
    val rightY = posterRimPoint(size, 1f, curveHeight).y
    moveTo(0f, leftY)
    cubicTo(size.width / 3f, leftY, size.width * 2f / 3f, midCtrlY, size.width, rightY)
    lineTo(size.width, 0f)
    lineTo(0f, 0f)
    close()
}

private class PosterSeekArc(size: Size, inward: Float, horizontalInset: Float, curveHeight: Float) {
    private val points = Array(49) { index ->
        val x = horizontalInset + (size.width - horizontalInset * 2f) * index / 48f
        posterRimPoint(size, x / size.width.coerceAtLeast(1f), curveHeight) - Offset(0f, inward)
    }
    private val distance = FloatArray(points.size).apply {
        for (i in 1 until this.size) this[i] = this[i - 1] + (points[i] - points[i - 1]).getDistance()
    }
    val length: Float get() = distance.last()
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
    }

    fun project(position: Offset): Pair<Float, Float> {
        var best = Float.POSITIVE_INFINITY
        var at = 0f
        for (i in 1 until points.size) {
            val delta = position - points[i - 1]
            val edge = points[i] - points[i - 1]
            val t = ((delta.x * edge.x + delta.y * edge.y) /
                (edge.x * edge.x + edge.y * edge.y).coerceAtLeast(1f)).coerceIn(0f, 1f)
            val miss = (delta - edge * t).getDistanceSquared()
            if (miss < best) {
                best = miss
                at = distance[i - 1] + (distance[i] - distance[i - 1]) * t
            }
        }
        return at / length.coerceAtLeast(1f) to best
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun PosterNowPlayingContent(
    song: SongEntity,
    playbackState: PlaybackUiState,
    favoriteSong: Boolean,
    lyricsState: LyricsUiState,
    albumArtPalette: AlbumArtPalette?,
    showArtistName: Boolean,
    showFavoriteButton: Boolean,
    showSeekTimes: Boolean,
    lyricsTextScale: Float,
    accentMode: NowPlayingAccentMode,
    lyricsOffsetMs: Long,
    lyricsRomanizationEnabled: Boolean,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    onCollapse: () -> Unit,
    onPrepareLyrics: () -> Unit,
    onOpenFullLyricsEditor: () -> Unit,
    onOpenMoreMenu: () -> Unit,
    moreDropdownContent: @Composable () -> Unit,
    onScrubStateChange: (Boolean) -> Unit,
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
    val scope = rememberCoroutineScope()
    val fallbackScheme = MaterialTheme.colorScheme
    val rawPalette = remember(albumArtPalette, fallbackScheme, accentMode) {
        buildShiftPlayerPalette(albumArtPalette, fallbackScheme, accentMode)
    }

    val bgTop by animateColorAsState(rawPalette.bgTop, ExpressiveMotion.snappyTween(320, reducedMotion = reducedMotion), label = "posterBgTop")
    val bgMid by animateColorAsState(rawPalette.bgMid, ExpressiveMotion.snappyTween(320, reducedMotion = reducedMotion), label = "posterBgMid")
    val bgBottom by animateColorAsState(rawPalette.bgBottom, ExpressiveMotion.snappyTween(320, reducedMotion = reducedMotion), label = "posterBgBottom")
    val arcInk by animateColorAsState(rawPalette.ink, ExpressiveMotion.snappyTween(320, reducedMotion = reducedMotion), label = "posterInk")

    val liveProgress = rememberLivePlaybackProgress(playbackState)
    val durationMs = liveProgress.durationMs.coerceAtLeast(1L)
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember { mutableFloatStateOf(0f) }
    val shownFraction = if (isScrubbing) scrubFraction else (liveProgress.positionMs.toFloat() / durationMs).coerceIn(0f, 1f)

    var pane by rememberSaveable { mutableStateOf(PosterPane.MAIN) }
    BackHandler(enabled = pane != PosterPane.MAIN) {
        pane = PosterPane.MAIN
    }

    val swipeState = rememberHorizontalSwipeSkipState(thresholdDp = 64.dp, maxDragDp = 120.dp)
    val heartPop = remember { Animatable(1f) }
    var wasLiked by remember(song.id) { mutableStateOf(favoriteSong) }
    LaunchedEffect(favoriteSong) {
        if (favoriteSong && !wasLiked && !reducedMotion) {
            heartPop.snapTo(0.82f)
            heartPop.animateTo(1.22f, spring(dampingRatio = 0.42f, stiffness = 700f))
            heartPop.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 420f))
        }
        wasLiked = favoriteSong
    }

    val prevNudge = remember { Animatable(0f) }
    val nextNudge = remember { Animatable(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    0f to bgTop,
                    0.38f to bgMid,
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
                    } else if (targetState != PosterPane.MAIN && initialState == PosterPane.MAIN) {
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
                    } else if (targetState == PosterPane.MAIN) {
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
                label = "posterPane",
                modifier = Modifier.fillMaxSize()
            ) { currentPane ->
                val innerArtScope = this@SharedTransitionLayout
                val innerArtVisibility = this@AnimatedContent
                val paneArtSharedModifier = with(innerArtScope) {
                    Modifier.sharedElement(
                        sharedContentState = rememberSharedContentState(key = "poster_pane_art_${song.id}"),
                        animatedVisibilityScope = innerArtVisibility,
                        boundsTransform = paneBoundsTransform,
                        clipInOverlayDuringTransition = OverlayClip(
                            RoundedCornerShape(if (currentPane == PosterPane.MAIN) 0.dp else 10.dp)
                        )
                    )
                }
                when (currentPane) {
                    PosterPane.MAIN -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .navigationBarsPadding()
                            ) {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                val density = LocalDensity.current
                                val fontScale = density.fontScale
                                val stageHeight = maxHeight
                                val curveHeight = (stageHeight * 0.57f - POSTER_SEEK_FOOTER).coerceAtLeast(1.dp)
                                val lyricsRoom = minOf(stageHeight * 0.44f, maxOf(108.dp * fontScale, stageHeight * 0.28f))
                                val coverHeight = (minOf(stageHeight - lyricsRoom, maxWidth * 1.18f) - POSTER_SEEK_FOOTER).coerceAtLeast(1.dp)
                                val seekFooter = (9.dp + maxOf(23.dp, 16.dp * fontScale) + 4.dp - coverHeight * 0.05f).coerceAtLeast(12.dp)

                                var expandValue by remember { mutableFloatStateOf(0f) }

                                Column(modifier = Modifier.fillMaxSize()) {
                                    // Full-bleed curved rim artwork + curved seek arc
                                    PosterCurvedArtworkHero(
                                        song = song,
                                        shownFraction = { shownFraction },
                                        durationMs = liveProgress.durationMs,
                                        showSeekTimes = showSeekTimes,
                                        isPlaying = playbackState.isPlaying,
                                        reducedMotion = reducedMotion,
                                        arcInk = arcInk,
                                        curveHeight = curveHeight,
                                        seekFooter = seekFooter,
                                        artSharedModifier = paneArtSharedModifier,
                                        swipeOffsetX = { swipeState.offsetX.value },
                                        onSeekExpand = { expandValue = it },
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
                                        },
                                        onScrubCancel = {
                                            isScrubbing = false
                                            onScrubStateChange(false)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(coverHeight + seekFooter)
                                            .horizontalSwipeToSkip(
                                                state = swipeState,
                                                reducedMotion = reducedMotion,
                                                onSkipNext = onSkipNext,
                                                onSkipPrevious = onSkipPrevious
                                            )
                                    )

                                    // Inline synced lyrics spotlight directly under the curve
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                            .padding(start = 20.dp, end = 74.dp, top = 6.dp)
                                            .graphicsLayer {
                                                translationY = expandValue * 10.dp.toPx()
                                            }
                                    ) {
                                        PosterLyricsPreview(
                                            song = song,
                                            lyricsState = lyricsState,
                                            positionMs = liveProgress.positionMs,
                                            lyricsOffsetMs = lyricsOffsetMs,
                                            isPlaying = playbackState.isPlaying,
                                            accentColor = Color.White,
                                            onClick = {
                                                onPrepareLyrics()
                                                pane = PosterPane.LYRICS
                                            },
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }

                                // Top floating dismiss handle + collapse button
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .statusBarsPadding()
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.Black.copy(alpha = 0.28f),
                                        onClick = onCollapse,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(48.dp)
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

                                    Box(
                                        modifier = Modifier
                                            .size(34.dp, 4.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.35f))
                                    )

                                    Spacer(Modifier.size(48.dp))
                                }

                                // Swipe preview pill when skipping tracks
                                NowPlayingSwipePreviewPill(
                                    state = swipeState,
                                    playbackState = playbackState,
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .statusBarsPadding()
                                        .padding(top = 60.dp)
                                )
                            }

                            // Bottom info + footer actions
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 20.dp, end = 76.dp, bottom = 6.dp)
                            ) {
                                Text(
                                    text = song.title,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (showArtistName) {
                                    Text(
                                        text = song.artist,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.74f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                formatTrackMetaBadge(song)?.let { badge ->
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.56f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PosterFooterToggle(
                                    icon = Icons.Rounded.Shuffle,
                                    label = "Shuffle",
                                    active = playbackState.shuffleEnabled,
                                    testTag = "poster_shuffle_button",
                                    onClick = {
                                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                        onToggleShuffle()
                                    }
                                )
                                PosterFooterToggle(
                                    icon = Icons.Rounded.Lyrics,
                                    label = "Lyrics",
                                    active = false,
                                    testTag = "poster_lyrics_button",
                                    onClick = {
                                        onPrepareLyrics()
                                        pane = PosterPane.LYRICS
                                    }
                                )
                                PosterFooterToggle(
                                    icon = Icons.AutoMirrored.Rounded.QueueMusic,
                                    label = "Queue",
                                    active = false,
                                    testTag = "poster_queue_button",
                                    onClick = { pane = PosterPane.QUEUE }
                                )
                                PosterFooterToggle(
                                    icon = if (playbackState.repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                    label = "Repeat",
                                    active = playbackState.repeatMode != RepeatMode.OFF,
                                    testTag = "poster_repeat_button",
                                    onClick = {
                                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                        onCycleRepeat()
                                    }
                                )
                            }
                        }

                        // Signature vertical right-hand Poster control rail
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .navigationBarsPadding()
                                .padding(end = 12.dp, bottom = 72.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box {
                                PosterPillButton(
                                    icon = Icons.Rounded.MoreHoriz,
                                    contentDescription = "Audio & player options",
                                    reducedMotion = reducedMotion,
                                    testTag = "now_playing_more_button",
                                    onClick = onOpenMoreMenu
                                )
                                moreDropdownContent()
                            }
                            if (showFavoriteButton) {
                                PosterPillButton(
                                    icon = if (favoriteSong) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = if (favoriteSong) "Remove from favorites" else "Add to favorites",
                                    reducedMotion = reducedMotion,
                                    extraScale = heartPop.value,
                                    testTag = "poster_favorite_button",
                                    onClick = {
                                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                        onToggleFavorite()
                                    }
                                )
                            }
                            PosterPillButton(
                                icon = Icons.Rounded.SkipPrevious,
                                contentDescription = "Previous track",
                                reducedMotion = reducedMotion,
                                extraOffsetX = prevNudge.value.dp,
                                testTag = "poster_previous_button",
                                onClick = {
                                    if (!reducedMotion) {
                                        scope.launch {
                                            prevNudge.animateTo(-4.5f, spring(dampingRatio = 0.5f, stiffness = 900f))
                                            prevNudge.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 460f))
                                        }
                                    }
                                    echoXHaptics.perform(EchoXHapticAction.TRACK_SKIP)
                                    onSkipPrevious()
                                }
                            )
                            PosterPillButton(
                                icon = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                                reducedMotion = reducedMotion,
                                solid = true,
                                testTag = "poster_play_pause_button",
                                onClick = {
                                    echoXHaptics.perform(EchoXHapticAction.PLAY_PAUSE)
                                    onTogglePlayPause()
                                }
                            )
                            PosterPillButton(
                                icon = Icons.Rounded.SkipNext,
                                contentDescription = "Next track",
                                reducedMotion = reducedMotion,
                                extraOffsetX = nextNudge.value.dp,
                                testTag = "poster_next_button",
                                onClick = {
                                    if (!reducedMotion) {
                                        scope.launch {
                                            nextNudge.animateTo(4.5f, spring(dampingRatio = 0.5f, stiffness = 900f))
                                            nextNudge.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 460f))
                                        }
                                    }
                                    echoXHaptics.perform(EchoXHapticAction.TRACK_SKIP)
                                    onSkipNext()
                                }
                            )
                        }
                    }
                }

                PosterPane.LYRICS -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        ShiftSecondaryTopBar(
                            song = song,
                            titleLabel = "Lyrics",
                            onBack = { pane = PosterPane.MAIN },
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

                PosterPane.QUEUE -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        ShiftSecondaryTopBar(
                            song = song,
                            titleLabel = "Up Next",
                            onBack = { pane = PosterPane.MAIN },
                            onMore = onOpenMoreMenu,
                            moreDropdownContent = moreDropdownContent,
                            artworkModifier = paneArtSharedModifier
                        )
                        ShiftQueueList(
                            queue = playbackState.queue,
                            currentIndex = playbackState.currentIndex,
                            onSelectIndex = { idx ->
                                onSelectQueueIndex(idx)
                                pane = PosterPane.MAIN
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
private fun PosterCurvedArtworkHero(
    song: SongEntity,
    shownFraction: () -> Float,
    durationMs: Long,
    showSeekTimes: Boolean,
    isPlaying: Boolean,
    reducedMotion: Boolean,
    arcInk: Color,
    curveHeight: Dp,
    seekFooter: Dp,
    artSharedModifier: Modifier,
    swipeOffsetX: () -> Float,
    onSeekExpand: (Float) -> Unit,
    onScrub: (Float) -> Unit,
    onScrubFinish: () -> Unit,
    onScrubCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val measurer = rememberTextMeasurer()
    val timeStyle = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
    val endpointLabel = remember(durationMs, showSeekTimes) {
        if (showSeekTimes && durationMs > 0L) measurer.measure(formatDuration(durationMs), timeStyle) else null
    }
    var seeking by remember { mutableStateOf(false) }
    val expand = remember { Animatable(0f) }
    var wasSeeking by remember { mutableStateOf(false) }
    var lastPeekId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(seeking, reducedMotion) {
        if (seeking) {
            wasSeeking = true
            if (reducedMotion) expand.snapTo(1f)
            else expand.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = 340f))
        } else if (wasSeeking) {
            wasSeeking = false
            if (reducedMotion) expand.snapTo(0f)
            else {
                delay(POSTER_RELEASE_HOLD_MS)
                expand.animateTo(0f, spring(dampingRatio = 0.88f, stiffness = 420f))
            }
        }
    }

    LaunchedEffect(song.id, isPlaying, reducedMotion) {
        if (reducedMotion || !isPlaying || song.id == lastPeekId) return@LaunchedEffect
        lastPeekId = song.id
        expand.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = 340f))
        delay(POSTER_START_PEEK_MS)
        if (!seeking) {
            expand.animateTo(0f, spring(dampingRatio = 0.88f, stiffness = 420f))
        }
    }

    LaunchedEffect(expand.value) { onSeekExpand(expand.value) }

    val density = LocalDensity.current
    val gapPx = with(density) { 9.dp.toPx() }
    val footerPx = with(density) { seekFooter.toPx() }
    val refCurvePx = with(density) { curveHeight.toPx() }
    val mask = remember(footerPx, refCurvePx) {
        GenericShape { bounds, _ -> addPosterMask(bounds, footerPx, refCurvePx) }
    }

    fun buildArc(size: Size): PosterSeekArc {
        val inset = if (endpointLabel == null) size.width * 0.047f else {
            (endpointLabel.size.width + gapPx * 1.7f).coerceAtMost(size.width * 0.25f)
        }
        val cover = Size(size.width, (size.height - footerPx).coerceAtLeast(1f))
        return PosterSeekArc(cover, -gapPx, inset, minOf(refCurvePx, cover.height))
    }

    val currentOnScrub by rememberUpdatedState(onScrub)
    val currentOnFinish by rememberUpdatedState(onScrubFinish)
    val currentOnCancel by rememberUpdatedState(onScrubCancel)
    val currentShown by rememberUpdatedState(shownFraction)

    Box(modifier = modifier.clipToBounds()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(mask)
                .then(artSharedModifier)
        ) {
            AlbumArtwork(
                artUri = song.artUri,
                contentDescription = song.title,
                shape = RoundedCornerShape(0.dp),
                iconSize = 64.dp,
                decodeSizePx = 800,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { translationX = swipeOffsetX() * 0.45f }
            )
        }

        val rimSeekModifier = if (durationMs > 0L) {
            Modifier
                .pointerInput(durationMs) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val bounds = Size(size.width.toFloat(), size.height.toFloat())
                        val arc = buildArc(bounds)
                        val touchTolerancePx = 28.dp.toPx()
                        if (arc.project(down.position).second > touchTolerancePx * touchTolerancePx) {
                            return@awaitEachGesture
                        }
                        var dragging = false
                        var committed = false
                        try {
                            while (true) {
                                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    if (dragging) {
                                        currentOnFinish()
                                        committed = true
                                    }
                                    break
                                }
                                val delta = change.position - down.position
                                if (!dragging) {
                                    if (delta.getDistance() < viewConfiguration.touchSlop) continue
                                    dragging = true
                                    seeking = true
                                }
                                change.consume()
                                currentOnScrub(arc.project(change.position).first.coerceIn(0f, 1f))
                            }
                        } finally {
                            if (dragging) {
                                seeking = false
                                if (!committed) currentOnCancel()
                            }
                        }
                    }
                }
                .semantics {
                    val f = currentShown().coerceIn(0f, 1f)
                    progressBarRangeInfo = ProgressBarRangeInfo(f, 0f..1f)
                    stateDescription = "${formatDuration((f * durationMs).toLong())} / ${formatDuration(durationMs)}"
                    setProgress { value ->
                        currentOnScrub(value.coerceIn(0f, 1f))
                        currentOnFinish()
                        true
                    }
                }
                .onKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                    val step = 5_000f / durationMs
                    when (event.key) {
                        Key.DirectionLeft -> {
                            currentOnScrub((currentShown() - step).coerceIn(0f, 1f))
                            currentOnFinish()
                            true
                        }
                        Key.DirectionRight -> {
                            currentOnScrub((currentShown() + step).coerceIn(0f, 1f))
                            currentOnFinish()
                            true
                        }
                        else -> false
                    }
                }
                .focusable()
        } else Modifier

        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(rimSeekModifier)
                .drawWithCache {
                    val arc = buildArc(size)
                    val measure = PathMeasure().apply { setPath(arc.path, false) }
                    val playedPath = Path()
                    onDrawBehind {
                        val amount = expand.value.coerceIn(0f, 1f)
                        val progress = currentShown().coerceIn(0f, 1f)
                        val strokeWidth = (2.2f + 2.8f * amount).dp.toPx()
                        drawPath(arc.path, arcInk.copy(alpha = 0.45f), style = Stroke(strokeWidth, cap = StrokeCap.Round))
                        playedPath.reset()
                        if (measure.getSegment(0f, measure.length * progress, playedPath, true)) {
                            drawPath(playedPath, Color.White, style = Stroke(strokeWidth, cap = StrokeCap.Round))
                        }
                        if (endpointLabel != null && measure.length > 0f) {
                            val elapsed = measurer.measure(formatDuration((durationMs * progress).toLong()), timeStyle)
                            val timeColor = Color.White.copy(alpha = 0.72f)
                            for ((at, label) in listOf(0f to elapsed, measure.length to endpointLabel)) {
                                val pt = measure.getPosition(at)
                                val tan = measure.getTangent(at)
                                val angle = (atan2(tan.y, tan.x) * 180f / PI).toFloat()
                                val x = if (at == 0f) pt.x - label.size.width - gapPx else pt.x + gapPx
                                rotate(angle, pivot = pt) {
                                    drawText(label, color = timeColor, topLeft = Offset(x, pt.y - label.size.height / 2f))
                                }
                            }
                        }
                    }
                }
        )
    }
}

@Composable
private fun PosterPillButton(
    icon: ImageVector,
    contentDescription: String,
    reducedMotion: Boolean,
    testTag: String,
    extraScale: Float = 1f,
    extraOffsetX: Dp = 0.dp,
    solid: Boolean = false,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.85f else 1f,
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.54f, stiffness = 720f),
        label = "posterPillScale"
    )
    IconButton(
        onClick = onClick,
        interactionSource = interaction,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .graphicsLayer {
                    val s = pressScale * extraScale
                    scaleX = s
                    scaleY = s
                    translationX = extraOffsetX.toPx()
                }
                .background(
                    if (solid) Color.White else Color.White.copy(alpha = 0.14f),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (solid) Color(0xFF141417) else Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun PosterFooterToggle(
    icon: ImageVector,
    label: String,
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
                .background(if (active) Color.White.copy(alpha = 0.22f) else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color.White else Color.White.copy(alpha = 0.72f),
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
internal fun ShiftSecondaryTopBar(
    song: SongEntity,
    titleLabel: String,
    onBack: () -> Unit,
    onMore: () -> Unit,
    moreDropdownContent: @Composable () -> Unit,
    artworkModifier: Modifier = Modifier
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AlbumArtwork(
            artUri = song.artUri,
            contentDescription = song.title,
            shape = RoundedCornerShape(10.dp),
            iconSize = 20.dp,
            modifier = Modifier
                .size(44.dp)
                .then(artworkModifier)
                .clickable(onClick = onBack)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$titleLabel · ${song.artist}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.68f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("shift_subpane_back")
        ) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Back to player",
                tint = Color.White
            )
        }
        Box {
            IconButton(
                onClick = onMore,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("now_playing_more_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreHoriz,
                    contentDescription = "Audio & player options",
                    tint = Color.White
                )
            }
            moreDropdownContent()
        }
    }
}

@Composable
internal fun ShiftQueueList(
    queue: List<SongEntity>,
    currentIndex: Int,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (queue.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "Queue is empty",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.65f)
            )
        }
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
    ) {
        itemsIndexed(
            items = queue,
            key = { idx, item -> "${item.id}_$idx" }
        ) { index, item ->
            val active = index == currentIndex
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (active) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.05f),
                onClick = { onSelectIndex(index) },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("shift_queue_item_$index")
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AlbumArtwork(
                        artUri = item.artUri,
                        contentDescription = item.title,
                        shape = RoundedCornerShape(8.dp),
                        iconSize = 18.dp,
                        modifier = Modifier.size(44.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.artist,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.66f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (active) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = "Now playing",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
