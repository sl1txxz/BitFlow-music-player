/*
 * Shift Mini Player Bar & SquirclePillShape for EchoX.
 *
 * Adapted idiomatically in Kotlin + Jetpack Compose from Shift
 * (https://github.com/isaiahscape/shift, GPL-3.0).
 */

package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.player.PlaybackUiState
import com.example.data.local.effectiveArtUri
import com.example.ui.components.AlbumArtwork
import com.example.ui.theme.AlbumArtPalette
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.extractAlbumArtPalette
import com.example.ui.theme.rememberReducedMotion
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * A pill cut as a fully rounded squircle (`|x|ⁿ + |y|ⁿ = 1`), adapted from Shift.
 * Past `n = 2` the shoulders sit fuller than a semicircle and meet the straight
 * edges with no abrupt jump in curvature.
 */
class SquirclePillShape(val exponent: Float = SQUIRCLE_PILL_EXPONENT) :
    CornerBasedShape(CornerSize(50), CornerSize(50), CornerSize(50), CornerSize(50)) {

    override fun copy(
        topStart: CornerSize,
        topEnd: CornerSize,
        bottomEnd: CornerSize,
        bottomStart: CornerSize
    ): CornerBasedShape = SquirclePillShape(exponent)

    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection
    ): Outline {
        val r = size.minDimension / 2f
        if (r <= 0f) return Outline.Rectangle(size.toRect())
        val w = size.width
        val h = size.height
        val path = Path()
        path.moveTo(r, 0f)
        path.lineTo(w - r, 0f)
        path.quarter(w - r, r, 1f, -1f, r, towardEdge = false)
        path.lineTo(w, h - r)
        path.quarter(w - r, h - r, 1f, 1f, r, towardEdge = true)
        path.lineTo(r, h)
        path.quarter(r, h - r, -1f, 1f, r, towardEdge = false)
        path.lineTo(0f, r)
        path.quarter(r, r, -1f, -1f, r, towardEdge = true)
        path.close()
        return Outline.Generic(path)
    }

    private fun Path.quarter(cx: Float, cy: Float, sx: Float, sy: Float, r: Float, towardEdge: Boolean) {
        val power = 2f / exponent
        for (i in 1..QUARTER_STEPS) {
            val step = if (towardEdge) i else QUARTER_STEPS - i
            val t = step * (Math.PI / 2) / QUARTER_STEPS
            val x = cos(t).toFloat().coerceAtLeast(0f).pow(power)
            val y = sin(t).toFloat().coerceAtLeast(0f).pow(power)
            lineTo(cx + sx * r * x, cy + sy * r * y)
        }
    }

    override fun equals(other: Any?): Boolean = other is SquirclePillShape && other.exponent == exponent
    override fun hashCode(): Int = exponent.hashCode()
    override fun toString(): String = "SquirclePillShape(exponent = $exponent)"
}

/** Tuned superellipse exponent from Shift (2f is a plain circular capsule). */
const val SQUIRCLE_PILL_EXPONENT = 2.1f
private const val QUARTER_STEPS = 32

private val ShiftMiniTrackSwipeThreshold = 72.dp
private val ShiftMiniPullExpandThreshold = 52.dp
private const val ShiftMiniPullExpandVelocity = -650f
private const val ShiftMiniPullBias = 1.5f
private val ShiftMiniPullLiftEase = 72.dp
private const val ShiftMiniPullLiftRate = 0.5f

private val ShiftMiniCoverSize = 42.dp
private val ShiftMiniCoverRadius = 12.dp
private val ShiftMiniHeight = 60.dp

private fun shiftPullLift(pulled: Float, ease: Float): Float =
    if (pulled <= 0f || ease <= 0f) {
        0f
    } else {
        ShiftMiniPullLiftRate * 2f * ease * (sqrt(1f + pulled / ease) - 1f)
    }

/**
 * Single-detector mini player gesture modifier adapted from Shift's `miniPlayerGestures`:
 * decides once past touch slop whether the drag is a horizontal track swipe or an angled
 * upward pull (`PULL_BIAS = 1.5f`, ~34°) with rubber-band lift and spring-back.
 */
@Composable
internal fun Modifier.shiftMiniPlayerGestures(
    onExpand: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    reducedMotion: Boolean,
    onHorizontalDragChanged: (Float) -> Unit = {}
): Modifier {
    val currentOnExpand by rememberUpdatedState(onExpand)
    val currentOnNext by rememberUpdatedState(onNext)
    val currentOnPrevious by rememberUpdatedState(onPrevious)
    val currentOnDragX by rememberUpdatedState(onHorizontalDragChanged)
    val scope = rememberCoroutineScope()
    val liftY = remember { mutableFloatStateOf(0f) }
    val slideX = remember { mutableFloatStateOf(0f) }
    val settleJob = remember { arrayOfNulls<Job>(1) }

    return pointerInput(reducedMotion) {
        val trackThreshold = ShiftMiniTrackSwipeThreshold.toPx()
        val pullExpandThreshold = ShiftMiniPullExpandThreshold.toPx()
        val liftEase = ShiftMiniPullLiftEase.toPx()
        val maxVelocity = viewConfiguration.maximumFlingVelocity

        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val pointer = down.id
            var start: PointerInputChange? = null
            var vertical = false
            while (start == null) {
                val change = awaitPointerEvent().changes.firstOrNull { it.id == pointer }
                    ?: return@awaitEachGesture
                if (!change.pressed || change.isConsumed) return@awaitEachGesture
                val moved = change.position - down.position
                if (moved.getDistance() < viewConfiguration.touchSlop) continue
                vertical = moved.y < 0f && abs(moved.x) < -moved.y * ShiftMiniPullBias
                if (!vertical && abs(moved.x) < abs(moved.y)) return@awaitEachGesture
                change.consume()
                start = change
            }
            val slopped = start ?: return@awaitEachGesture
            settleJob[0]?.cancel()

            if (!vertical) {
                var dragged = slopped.position.x - down.position.x
                slideX.floatValue = dragged * 0.42f
                currentOnDragX(dragged)
                val finished = drag(pointer) { change ->
                    val dx = change.positionChange().x
                    dragged += dx
                    slideX.floatValue = dragged * 0.42f
                    currentOnDragX(dragged)
                    change.consume()
                }
                val startX = slideX.floatValue
                if (finished) {
                    when {
                        dragged <= -trackThreshold -> currentOnNext()
                        dragged >= trackThreshold -> currentOnPrevious()
                    }
                }
                currentOnDragX(0f)
                settleJob[0] = scope.launch {
                    if (reducedMotion) {
                        slideX.floatValue = 0f
                    } else {
                        animate(
                            initialValue = startX,
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = 0.72f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) { value, _ -> slideX.floatValue = value }
                    }
                }
                return@awaitEachGesture
            }

            val tracker = VelocityTracker()
            tracker.addPointerInputChange(down)
            tracker.addPointerInputChange(slopped)
            var pulled = -(slopped.position.y - down.position.y).coerceAtMost(0f)
            liftY.floatValue = shiftPullLift(pulled, liftEase)
            val finished = drag(pointer) { change ->
                val dy = change.positionChange().y
                change.consume()
                tracker.addPointerInputChange(change)
                pulled = (pulled - dy).coerceAtLeast(0f)
                liftY.floatValue = shiftPullLift(pulled, liftEase)
            }
            val velocityY = if (finished) {
                tracker.calculateVelocity().y.coerceIn(-maxVelocity, maxVelocity)
            } else 0f

            if (finished && (pulled >= pullExpandThreshold || velocityY <= ShiftMiniPullExpandVelocity)) {
                currentOnExpand()
            }
            val fromLift = liftY.floatValue
            settleJob[0] = scope.launch {
                if (reducedMotion) {
                    liftY.floatValue = 0f
                } else {
                    animate(
                        initialValue = fromLift,
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = 0.65f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) { value, _ -> liftY.floatValue = value }
                }
            }
        }
    }.graphicsLayer {
        translationY = -liftY.floatValue
        translationX = slideX.floatValue
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ShiftMiniPlayerBar(
    playbackState: PlaybackUiState,
    onExpand: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    modifier: Modifier = Modifier,
    onSkipPrevious: () -> Unit = {},
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    val song = playbackState.currentSong ?: return
    val context = LocalContext.current
    val reducedMotion = rememberReducedMotion()
    val echoXHaptics = LocalEchoXHaptics.current
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.surface.luminance() < 0.5f
    val scope = rememberCoroutineScope()

    val effectiveArtUri = song.effectiveArtUri()
    var artPalette by remember(effectiveArtUri) { mutableStateOf<AlbumArtPalette?>(null) }
    LaunchedEffect(effectiveArtUri) {
        artPalette = extractAlbumArtPalette(context, effectiveArtUri)
    }

    val tintSeed = artPalette?.vibrant ?: colorScheme.primary
    val targetSurface = remember(tintSeed, colorScheme, isDark) {
        if (isDark) {
            lerp(Color(0xFF1A1B20), tintSeed, 0.24f).copy(alpha = 0.92f)
        } else {
            lerp(colorScheme.surfaceContainerHigh, tintSeed, 0.14f).copy(alpha = 0.96f)
        }
    }
    val targetBorder = remember(isDark, tintSeed) {
        if (isDark) {
            lerp(Color.White, tintSeed, 0.30f).copy(alpha = 0.16f)
        } else {
            colorScheme.outlineVariant.copy(alpha = 0.45f)
        }
    }
    val surfaceColor by animateColorAsState(
        targetValue = targetSurface,
        animationSpec = ExpressiveMotion.snappyTween(280, reducedMotion = reducedMotion),
        label = "shiftMiniSurface"
    )
    val borderColor by animateColorAsState(
        targetValue = targetBorder,
        animationSpec = ExpressiveMotion.snappyTween(280, reducedMotion = reducedMotion),
        label = "shiftMiniBorder"
    )
    val contentColor = if (isDark) Color.White else colorScheme.onSurface
    val mutedColor = contentColor.copy(alpha = 0.68f)
    val accentBarColor = if (isDark) {
        lerp(tintSeed, Color.White, 0.52f)
    } else {
        colorScheme.primary
    }

    val liveProgress = rememberLivePlaybackProgress(playbackState)
    val progressFraction = if (liveProgress.durationMs > 0L) {
        (liveProgress.positionMs.toFloat() / liveProgress.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val pillShape = remember { SquirclePillShape() }
    val nextNudgeX = remember { Animatable(0f) }
    var dragPreviewX by remember { mutableFloatStateOf(0f) }
    val previewSwipeThresholdPx = with(LocalDensity.current) { 28.dp.toPx() }

    val containerSharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "mini_to_now_playing_${song.id}"),
                animatedVisibilityScope = animatedVisibilityScope,
                enter = fadeIn(ExpressiveMotion.snappyTween(220, reducedMotion = reducedMotion)),
                exit = fadeOut(ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion)),
                boundsTransform = ExpressiveMotion.miniPlayerBoundsTransform(reducedMotion),
                clipInOverlayDuringTransition = OverlayClip(pillShape)
            )
        }
    } else Modifier

    val artworkSharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                sharedContentState = rememberSharedContentState(key = "mini_to_now_playing_art_${song.id}"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = ExpressiveMotion.miniPlayerBoundsTransform(reducedMotion),
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(ShiftMiniCoverRadius))
            )
        }
    } else Modifier

    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("shift_mini_player_bar")
    ) {
        if (abs(dragPreviewX) >= previewSwipeThresholdPx) {
            val isPrev = dragPreviewX > 0f
            val label = if (isPrev) "Previous" else "Next"
            Surface(
                shape = pillShape,
                color = surfaceColor,
                border = BorderStroke(1.dp, borderColor),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(if (isPrev) Alignment.TopStart else Alignment.TopEnd)
                    .padding(horizontal = 6.dp)
                    .offset { IntOffset(0, -44.dp.roundToPx()) }
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Surface(
            shape = pillShape,
            color = surfaceColor,
            border = BorderStroke(1.dp, borderColor),
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(ShiftMiniHeight)
                .then(containerSharedModifier)
                .shiftMiniPlayerGestures(
                    onExpand = {
                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                        onExpand()
                    },
                    onNext = {
                        echoXHaptics.perform(EchoXHapticAction.TRACK_SKIP)
                        onSkipNext()
                    },
                    onPrevious = {
                        echoXHaptics.perform(EchoXHapticAction.TRACK_SKIP)
                        onSkipPrevious()
                    },
                    reducedMotion = reducedMotion,
                    onHorizontalDragChanged = { dragPreviewX = it }
                )
                .clip(pillShape)
                .clickable(onClick = onExpand)
                .testTag("mini_player_bar")
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Subtle glass top sheen
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.White.copy(alpha = if (isDark) 0.08f else 0.22f),
                                0.5f to Color.Transparent,
                                1f to Color.Black.copy(alpha = if (isDark) 0.14f else 0.02f)
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(ShiftMiniCoverSize)
                            .then(artworkSharedModifier)
                            .clip(RoundedCornerShape(ShiftMiniCoverRadius))
                    ) {
                        AnimatedContent(
                            targetState = song.id to effectiveArtUri,
                            transitionSpec = {
                                if (reducedMotion) {
                                    fadeIn(snap()) togetherWith fadeOut(snap())
                                } else {
                                    (scaleIn(initialScale = 0.86f, animationSpec = tween(220)) +
                                        fadeIn(tween(200))) togetherWith (
                                        scaleOut(targetScale = 0.86f, animationSpec = tween(160)) +
                                            fadeOut(tween(130))
                                    )
                                }
                            },
                            label = "shiftMiniArtSwap"
                        ) { (_, artUri) ->
                            AlbumArtwork(
                                artUri = artUri,
                                contentDescription = song.title,
                                shape = RoundedCornerShape(ShiftMiniCoverRadius),
                                iconSize = 20.dp,
                                decodeSizePx = 180,
                                allowAnimation = true,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    AnimatedContent(
                        targetState = song.id to (song.title to song.artist),
                        transitionSpec = {
                            if (reducedMotion) {
                                fadeIn(snap()) togetherWith fadeOut(snap())
                            } else {
                                fadeIn(tween(200, delayMillis = 30)) togetherWith fadeOut(tween(120))
                            }
                        },
                        label = "shiftMiniMetaSwap",
                        modifier = Modifier.weight(1f)
                    ) { (_, info) ->
                        Column(verticalArrangement = Arrangement.Center) {
                            Text(
                                text = info.first,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.5.sp
                                ),
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = info.second,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                color = mutedColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val playScale by animateFloatAsState(
                            targetValue = if (playbackState.isPlaying) 1f else 0.94f,
                            animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.72f, stiffness = 420f),
                            label = "shiftMiniPlayScale"
                        )
                        IconButton(
                            onClick = {
                                echoXHaptics.perform(EchoXHapticAction.PLAY_PAUSE)
                                onTogglePlayPause()
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("mini_player_play_pause")
                        ) {
                            AnimatedContent(
                                targetState = playbackState.isPlaying,
                                transitionSpec = {
                                    if (reducedMotion) fadeIn(snap()) togetherWith fadeOut(snap())
                                    else (scaleIn(initialScale = 0.78f, animationSpec = tween(160)) + fadeIn(tween(150))) togetherWith
                                        (scaleOut(targetScale = 0.78f, animationSpec = tween(120)) + fadeOut(tween(110)))
                                },
                                label = "shiftMiniPlayIcon"
                            ) { playing ->
                                Icon(
                                    imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (playing) "Pause" else "Play",
                                    tint = contentColor,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .graphicsLayer {
                                            scaleX = playScale
                                            scaleY = playScale
                                        }
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                echoXHaptics.perform(EchoXHapticAction.TRACK_SKIP)
                                if (!reducedMotion) {
                                    scope.launch {
                                        nextNudgeX.animateTo(4.5f, spring(dampingRatio = 0.5f, stiffness = 850f))
                                        nextNudgeX.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 420f))
                                    }
                                }
                                onSkipNext()
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("mini_player_next")
                        ) {
                            // Match Shift's MiniPlayerNextGlyph vertical squash (scaleY = 0.85f)
                            Icon(
                                imageVector = Icons.Rounded.FastForward,
                                contentDescription = "Next track",
                                tint = contentColor,
                                modifier = Modifier
                                    .size(25.dp)
                                    .graphicsLayer {
                                        scaleY = 0.85f
                                        translationX = nextNudgeX.value.dp.toPx()
                                    }
                            )
                        }
                    }
                }

                // Integrated hairline progress indicator along the bottom of the squircle pill
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 2.dp)
                        .height(2.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(contentColor.copy(alpha = 0.14f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressFraction)
                            .height(2.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(accentBarColor)
                    )
                }
            }
        }
    }
}
