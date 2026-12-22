/*
 * Extera Mini Player Bar for EchoX.
 *
 * Adapted & rewritten idiomatically in Kotlin + Jetpack Compose from:
 * exteraGram for Android (https://github.com/exteraSquad/exteraGram)
 * Copyright @exteraGram, 2022-2026
 * Licensed under the GNU GPL v. 3 or later.
 */

package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode as AnimRepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.player.PlaybackUiState
import com.example.data.local.effectiveArtUri
import com.example.ui.components.AlbumArtwork
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.rememberReducedMotion
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

private val ExteraMiniCapsuleRadius = 18.dp
private val ExteraMiniCoverSize = 40.dp
private val ExteraMiniCoverRadius = 12.dp
private val ExteraMiniRingRadius = 16.dp
private val ExteraMiniRingStroke = 2.5.dp
private val ExteraMiniRingGap = 2.dp
private const val ExteraMiniResetThreshold = 0.02f
private const val ExteraMiniResetMinDrop = 0.05f
private val ExteraMiniCubicEaseOut = CubicBezierEasing(0.33f, 0f, 0.2f, 1f)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ExteraMiniPlayerBar(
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
    val miniSwipeState = rememberHorizontalSwipeSkipState(thresholdDp = 56.dp, maxDragDp = 96.dp)

    val effectiveArtUri = song.effectiveArtUri()
    var extractedSeedGlow by remember(effectiveArtUri) { mutableStateOf<Pair<Int, List<Int>>?>(null) }
    LaunchedEffect(effectiveArtUri) {
        extractedSeedGlow = extractExteraSeedAndGlow(context, effectiveArtUri)
    }

    val rawPalette = remember(extractedSeedGlow, colorScheme, isDark) {
        buildExteraMiniPlayerPalette(
            extractedSeedAndGlow = extractedSeedGlow,
            baseSurface = colorScheme.surfaceContainerHigh,
            fallbackScheme = colorScheme,
            isDark = isDark
        )
    }
    val surfaceColor by animateColorAsState(
        targetValue = rawPalette.surface,
        animationSpec = ExpressiveMotion.snappyTween(250, reducedMotion = reducedMotion),
        label = "exteraMiniSurface"
    )
    val accentColor by animateColorAsState(
        targetValue = rawPalette.accent,
        animationSpec = ExpressiveMotion.snappyTween(250, reducedMotion = reducedMotion),
        label = "exteraMiniAccent"
    )
    val titleColor by animateColorAsState(
        targetValue = rawPalette.title,
        animationSpec = ExpressiveMotion.snappyTween(250, reducedMotion = reducedMotion),
        label = "exteraMiniTitle"
    )
    val subtitleColor by animateColorAsState(
        targetValue = rawPalette.subtitle,
        animationSpec = ExpressiveMotion.snappyTween(250, reducedMotion = reducedMotion),
        label = "exteraMiniSubtitle"
    )
    val ringTrackColor = accentColor.copy(alpha = 0.30f)

    val containerSharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "mini_to_now_playing_${song.id}"),
                animatedVisibilityScope = animatedVisibilityScope,
                enter = fadeIn(ExpressiveMotion.snappyTween(220, reducedMotion = reducedMotion)),
                exit = fadeOut(ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion)),
                boundsTransform = ExpressiveMotion.miniPlayerBoundsTransform(reducedMotion),
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(ExteraMiniCapsuleRadius))
            )
        }
    } else Modifier

    val artworkSharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                sharedContentState = rememberSharedContentState(key = "mini_to_now_playing_art_${song.id}"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = ExpressiveMotion.miniPlayerBoundsTransform(reducedMotion),
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(ExteraMiniCoverRadius))
            )
        }
    } else Modifier

    val density = LocalDensity.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("extera_mini_player_bar")
    ) {
        if (miniSwipeState.isSwipingPrevious || miniSwipeState.isSwipingNext) {
            MiniPlayerSwipePreviewPill(
                state = miniSwipeState,
                playbackState = playbackState,
                modifier = Modifier
                    .align(if (miniSwipeState.isSwipingPrevious) Alignment.TopStart else Alignment.TopEnd)
                    .padding(horizontal = 4.dp)
                    .offset { IntOffset(0, -with(density) { 54.dp.roundToPx() }) }
                    .zIndex(2f)
            )
        }

        Surface(
            shape = RoundedCornerShape(ExteraMiniCapsuleRadius),
            color = surfaceColor,
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    translationX = miniSwipeState.offsetX.value * 0.72f
                }
                .then(containerSharedModifier)
                .clip(RoundedCornerShape(ExteraMiniCapsuleRadius))
                .horizontalSwipeToSkip(
                    state = miniSwipeState,
                    reducedMotion = reducedMotion,
                    onSkipNext = onSkipNext,
                    onSkipPrevious = onSkipPrevious
                )
                .clickable(onClick = onExpand)
                .testTag("mini_player_bar")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = 1f - miniSwipeState.progress * 0.14f }
                    .padding(start = 8.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Cover art with scale-and-crossfade swap animation (extera SWAP_SCALE = 0.2f)
                Box(
                    modifier = Modifier
                        .size(ExteraMiniCoverSize)
                        .then(artworkSharedModifier)
                        .clip(RoundedCornerShape(ExteraMiniCoverRadius))
                ) {
                    AnimatedContent(
                        targetState = song.id to effectiveArtUri,
                        transitionSpec = {
                            (scaleIn(
                                initialScale = 0.8f,
                                animationSpec = ExpressiveMotion.snappyTween(220, reducedMotion = reducedMotion)
                            ) + fadeIn(
                                animationSpec = tween(
                                    durationMillis = if (reducedMotion) 0 else 190,
                                    delayMillis = if (reducedMotion) 0 else 30
                                )
                            )) togetherWith (scaleOut(
                                targetScale = 0.8f,
                                animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion)
                            ) + fadeOut(
                                animationSpec = ExpressiveMotion.snappyTween(110, reducedMotion = reducedMotion)
                            ))
                        },
                        label = "exteraMiniCoverSwap"
                    ) { (_, artUri) ->
                        AlbumArtwork(
                            artUri = artUri,
                            contentDescription = "Album cover for ${song.title}",
                            shape = RoundedCornerShape(ExteraMiniCoverRadius),
                            iconSize = 20.dp,
                            decodeSizePx = 192,
                            allowAnimation = true,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(Modifier.width(10.dp))

                // 2. Title & Subtitle switcher
                AnimatedContent(
                    targetState = song.id to (song.title to song.artist),
                    transitionSpec = {
                        (fadeIn(ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion)) +
                            slideInVertically(ExpressiveMotion.snappyTween(200, reducedMotion = reducedMotion)) { it / 3 }) togetherWith
                            (fadeOut(ExpressiveMotion.snappyTween(120, reducedMotion = reducedMotion)) +
                                slideOutVertically(ExpressiveMotion.snappyTween(150, reducedMotion = reducedMotion)) { -it / 3 })
                    },
                    label = "exteraMiniTextSwap",
                    modifier = Modifier.weight(1f)
                ) { (_, meta) ->
                    Column(verticalArrangement = Arrangement.Center) {
                        Text(
                            text = meta.first,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = titleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = meta.second,
                            fontSize = 13.sp,
                            color = subtitleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.width(4.dp))

                // 3. Slot 0: Previous button with ExpressiveStateDrawable press corner morph
                ExteraMiniActionSlot(
                    accentColor = accentColor,
                    reducedMotion = reducedMotion,
                    testTag = "mini_player_previous",
                    onClick = {
                        echoXHaptics.perform(EchoXHapticAction.TRACK_SKIP)
                        onSkipPrevious()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous track",
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // 4. Slot 1: Play/Pause with animated wavy circular progress ring
                ExteraMiniPlayRingSlot(
                    playbackState = playbackState,
                    accentColor = accentColor,
                    ringTrackColor = ringTrackColor,
                    reducedMotion = reducedMotion,
                    onClick = {
                        echoXHaptics.perform(EchoXHapticAction.PLAY_PAUSE)
                        onTogglePlayPause()
                    }
                )

                // 5. Slot 2: Next button with ExpressiveStateDrawable press corner morph
                ExteraMiniActionSlot(
                    accentColor = accentColor,
                    reducedMotion = reducedMotion,
                    testTag = "mini_player_next",
                    onClick = {
                        echoXHaptics.perform(EchoXHapticAction.TRACK_SKIP)
                        onSkipNext()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Skip next",
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExteraMiniActionSlot(
    accentColor: Color,
    reducedMotion: Boolean,
    testTag: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = if (pressed) 9.dp else 18.dp,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "exteraMiniBtnCorner"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "exteraMiniBtnScale"
    )

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(corner))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = accentColor),
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(corner),
            color = if (pressed) accentColor.copy(alpha = 0.14f) else Color.Transparent,
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                content()
            }
        }
    }
}

@Composable
private fun ExteraMiniPlayRingSlot(
    playbackState: PlaybackUiState,
    accentColor: Color,
    ringTrackColor: Color,
    reducedMotion: Boolean,
    onClick: () -> Unit
) {
    val liveProgress = rememberLivePlaybackProgress(playbackState)
    val rawProgress = if (liveProgress.durationMs > 0L) {
        (liveProgress.positionMs.toFloat() / liveProgress.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    // Smooth cubic decay when track progress resets from near-end back to start
    var prevTarget by remember { mutableFloatStateOf(rawProgress) }
    val resetAnim = remember { Animatable(0f) }
    LaunchedEffect(rawProgress) {
        if (rawProgress <= ExteraMiniResetThreshold && prevTarget - rawProgress >= ExteraMiniResetMinDrop) {
            resetAnim.snapTo(prevTarget)
            resetAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = if (reducedMotion) 0 else 400, easing = ExteraMiniCubicEaseOut)
            )
        }
        prevTarget = rawProgress
    }
    val displayedProgress = max(rawProgress, resetAnim.value).coerceIn(0f, 1f)

    val waveFactor by animateFloatAsState(
        targetValue = if (playbackState.isPlaying) 1f else 0f,
        animationSpec = ExpressiveMotion.snappyTween(220, reducedMotion = reducedMotion),
        label = "exteraMiniWaveFactor"
    )
    val wavePhase = if (playbackState.isPlaying && waveFactor > 0.01f && !reducedMotion) {
        val transition = rememberInfiniteTransition(label = "exteraMiniWavePhase")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1571, easing = LinearEasing),
                repeatMode = AnimRepeatMode.Restart
            ),
            label = "exteraMiniPhase"
        ).value
    } else 0f

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = if (pressed) 9.dp else 18.dp,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "exteraMiniPlayCorner"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "exteraMiniPlayScale"
    )
    val wavePath = remember { Path() }

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(corner))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = accentColor),
                onClick = onClick
            )
            .testTag("mini_player_play_pause"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(40.dp)
                .testTag("extera_mini_player_ring")
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val radius = ExteraMiniRingRadius.toPx()
            val strokePx = ExteraMiniRingStroke.toPx()
            val gapPx = ExteraMiniRingGap.toPx()
            val circumference = (2.0 * PI * radius).toFloat()
            val topLeft = Offset(cx - radius, cy - radius)
            val arcSize = Size(radius * 2f, radius * 2f)
            val strokeStyle = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val p = displayedProgress

            if (p < 1f) {
                val gapDeg = if (p > 0f) (gapPx + strokePx) / circumference * 360f else 0f
                val sweep = 360f * (1f - p) - gapDeg * 2f
                if (sweep > 0f) {
                    drawArc(
                        color = ringTrackColor,
                        startAngle = -90f + 360f * p + gapDeg,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = strokeStyle
                    )
                }
            }

            if (p > 0f) {
                val ramp = when {
                    p < 0.1f -> p / 0.1f
                    p > 0.9f -> (1f - p) / 0.1f
                    else -> 1f
                }.coerceIn(0f, 1f)
                val amplitude = 1.dp.toPx() * waveFactor * ramp
                if (amplitude < 0.25f) {
                    drawArc(
                        color = accentColor,
                        startAngle = -90f,
                        sweepAngle = 360f * p,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = strokeStyle
                    )
                } else {
                    val length = circumference * p
                    val wavelength = 11.dp.toPx()
                    val step = 1.dp.toPx()
                    val count = max(2, ceil(length / step).toInt())
                    wavePath.reset()
                    for (i in 0..count) {
                        val arc = length * i / count
                        val angle = -PI / 2.0 + arc / radius
                        val r = radius + amplitude * sin(arc / wavelength * 2f * PI + wavePhase).toFloat()
                        val x = cx + r * cos(angle).toFloat()
                        val y = cy + r * sin(angle).toFloat()
                        if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
                    }
                    drawPath(path = wavePath, color = accentColor, style = strokeStyle)
                }
            }
        }

        AnimatedContent(
            targetState = playbackState.isPlaying,
            transitionSpec = {
                (scaleIn(initialScale = 0.80f, animationSpec = ExpressiveMotion.snappyTween(160, reducedMotion = reducedMotion)) +
                    fadeIn(ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion))) togetherWith
                    (scaleOut(targetScale = 0.80f, animationSpec = ExpressiveMotion.snappyTween(120, reducedMotion = reducedMotion)) +
                        fadeOut(ExpressiveMotion.snappyTween(120, reducedMotion = reducedMotion)))
            },
            label = "exteraMiniPlayIcon"
        ) { playing ->
            Icon(
                imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (playing) "Pause" else "Play",
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
