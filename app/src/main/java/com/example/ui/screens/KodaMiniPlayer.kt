/*
 * Koda Mini Player Bar for EchoX / BitFlow.
 *
 * Adapted idiomatically in Kotlin + Jetpack Compose from:
 * Koda (com.ivor.ivormusic) by Ivor (@Ivorisnoob) — GNU GPL v3.0
 * Repository: https://github.com/Ivorisnoob/Koda
 * Profile:    https://github.com/Ivorisnoob
 * Website:    https://ivorisnoob.lol
 */

package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.TransformResult
import androidx.graphics.shapes.toPath
import com.example.R
import com.example.data.local.SongEntity
import com.example.data.model.RepeatMode
import com.example.player.PlaybackUiState
import com.example.ui.components.AlbumArtwork
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.rememberReducedMotion
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.sin

/**
 * How the Koda mini player displays playback progress: the pill filling up
 * with a wavy accent tint behind the title, the rotating shape outline round
 * the artwork, or both (the default).
 */
enum class MiniPlayerProgress(val id: String) {
    BOTH("both"),
    FILL("fill"),
    OUTLINE("outline");

    val showsFill: Boolean get() = this != OUTLINE
    val showsOutline: Boolean get() = this != FILL

    companion object {
        fun fromId(id: String?): MiniPlayerProgress = entries.firstOrNull { it.id == id } ?: BOTH
    }
}

private val KODA_MINI_HEIGHT = 68.dp
private val MINI_ARTWORK_SLOT = 52.dp
private val MINI_COVER_SIZE = 40.dp
private val MINI_OUTLINE_WIDTH = 3.dp
private val KODA_MINI_BUTTONS_RESERVE = 108.dp
private const val MINI_SHAPE_FIT = 0.48f
private const val MINI_SPIN_DEGREES_PER_SECOND = 36f
private const val MINI_SHAPE_HOLD_SECONDS = 1.6f
private const val MINI_SHAPE_MORPH_SECONDS = 0.9f
private const val MINI_FILL_STRENGTH = 0.26f
private val MINI_FILL_WAVE_AMPLITUDE = 4.dp
private val MINI_FILL_WAVELENGTH = 34.dp
private const val MINI_FILL_WAVE_SPEED = 3.2f

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun KodaMiniPlayerBar(
    playbackState: PlaybackUiState,
    onExpand: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    modifier: Modifier = Modifier,
    onSkipPrevious: () -> Unit = {},
    compact: Boolean = false,
    onExpandFromCompact: () -> Unit = {},
    progressStyle: MiniPlayerProgress = MiniPlayerProgress.BOTH,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    val song = playbackState.currentSong ?: return
    val reducedMotion = rememberReducedMotion()
    val echoXHaptics = LocalEchoXHaptics.current
    val swipeState = rememberHorizontalSwipeSkipState(thresholdDp = 56.dp, maxDragDp = 120.dp)

    val liveProgress = rememberLivePlaybackProgress(playbackState)
    val smoothFraction = rememberKodaSmoothProgress(
        positionMs = liveProgress.positionMs,
        durationMs = liveProgress.durationMs,
        isPlaying = playbackState.isPlaying,
        playbackSpeed = playbackState.playbackSpeed,
        reducedMotion = reducedMotion
    )
    val progressNow: () -> Float = { smoothFraction.value }

    val collapseProgress by animateFloatAsState(
        targetValue = if (compact) 1f else 0f,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            spring(
                dampingRatio = 0.86f,
                stiffness = Spring.StiffnessMediumLow
            )
        },
        label = "kodaMiniCollapseProgress"
    )
    val clampedCollapse = collapseProgress.coerceIn(0f, 1f)
    val fillAlphaNow: () -> Float = { (1f - collapseProgress.coerceIn(0f, 1f) / 0.45f).coerceIn(0f, 1f) }
    val detailAlphaNow: () -> Float = { (1f - collapseProgress.coerceIn(0f, 1f) / 0.40f).coerceIn(0f, 1f) }
    val buttonsAlphaNow: () -> Float = { (1f - collapseProgress.coerceIn(0f, 1f) / 0.35f).coerceIn(0f, 1f) }
    val outlineAlphaNow: () -> Float = if (progressStyle.showsOutline) {
        { 1f }
    } else {
        { 1f - fillAlphaNow() }
    }

    val pillShape = RoundedCornerShape(50)
    val contentColor = MaterialTheme.colorScheme.onPrimaryContainer

    val currentIndex = remember(playbackState.queue, song.id, playbackState.currentIndex) {
        playbackState.currentIndex.takeIf { it in playbackState.queue.indices }
            ?: playbackState.queue.indexOfFirst { it.id == song.id }.takeIf { it >= 0 }
            ?: -1
    }
    val previousSong = remember(playbackState.queue, currentIndex, playbackState.repeatMode) {
        resolveKodaAdjacentSong(
            queue = playbackState.queue,
            currentIndex = currentIndex,
            forward = false,
            repeatMode = playbackState.repeatMode
        )
    }
    val nextSong = remember(playbackState.queue, currentIndex, playbackState.repeatMode) {
        resolveKodaAdjacentSong(
            queue = playbackState.queue,
            currentIndex = currentIndex,
            forward = true,
            repeatMode = playbackState.repeatMode
        )
    }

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
                clipInOverlayDuringTransition = OverlayClip(CircleShape)
            )
        }
    } else Modifier

    val playLabel = stringResource(R.string.mini_player_play)
    val pauseLabel = stringResource(R.string.mini_player_pause)
    val nextLabel = stringResource(R.string.mini_player_next)
    val artLabel = stringResource(R.string.mini_player_album_art)
    val expandPillLabel = stringResource(R.string.mini_player_expand_pill)
    val openNowPlayingLabel = stringResource(R.string.mini_player_open_now_playing)

    val currentCompact by rememberUpdatedState(compact)
    val currentOnExpand by rememberUpdatedState(onExpand)
    val currentOnExpandFromCompact by rememberUpdatedState(onExpandFromCompact)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .testTag("koda_mini_player_bar"),
        contentAlignment = Alignment.CenterEnd
    ) {
        val expandedWidth = maxWidth.coerceAtLeast(KODA_MINI_HEIGHT)
        val pillWidth = lerp(expandedWidth, KODA_MINI_HEIGHT, clampedCollapse)
        val buttonsReserveEnd = lerp(KODA_MINI_BUTTONS_RESERVE, 0.dp, clampedCollapse)

        Surface(
            modifier = Modifier
                .width(pillWidth)
                .height(KODA_MINI_HEIGHT)
                .then(containerSharedModifier)
                .clip(pillShape)
                .horizontalSwipeToSkip(
                    state = swipeState,
                    reducedMotion = reducedMotion,
                    enabled = !compact,
                    onSkipNext = onSkipNext,
                    onSkipPrevious = onSkipPrevious
                )
                .clickable(
                    onClickLabel = if (compact) expandPillLabel else openNowPlayingLabel,
                    role = Role.Button,
                    onClick = {
                        if (currentCompact) {
                            echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            currentOnExpandFromCompact()
                        } else {
                            currentOnExpand()
                        }
                    }
                )
                .testTag("mini_player_bar"),
            shape = pillShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = contentColor,
            shadowElevation = 6.dp,
            tonalElevation = 2.dp
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (progressStyle.showsFill) {
                    KodaMiniProgressFill(
                        progress = progressNow,
                        isPlaying = playbackState.isPlaying,
                        reducedMotion = reducedMotion,
                        detailAlpha = fillAlphaNow
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                ) {
                    KodaMiniSkipCarousel(
                        swipeState = swipeState,
                        previousSong = previousSong,
                        nextSong = nextSong,
                        contentColor = contentColor,
                        artLabel = artLabel,
                        detailAlpha = detailAlphaNow,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(end = buttonsReserveEnd)
                            .clip(RoundedCornerShape(topStart = 26.dp, bottomStart = 26.dp))
                    ) {
                        val artistSubtitle = song.artist.ifBlank { "Unknown Artist" }
                        KodaMiniSongIdentity(
                            song = song,
                            subtitle = artistSubtitle,
                            contentColor = contentColor,
                            detailAlpha = detailAlphaNow,
                            titleTag = "mini_player_title",
                            subtitleTag = "mini_player_subtitle"
                        ) {
                            val artworkInteraction = remember { MutableInteractionSource() }
                            val artworkPressed by artworkInteraction.collectIsPressedAsState()
                            val artworkScale by animateFloatAsState(
                                targetValue = if (artworkPressed && !compact && !reducedMotion) 0.92f else 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                label = "kodaMiniArtworkScale"
                            )

                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(MINI_ARTWORK_SLOT)
                                    .clip(CircleShape)
                                    .then(
                                        if (!compact) {
                                            Modifier.clickable(
                                                interactionSource = artworkInteraction,
                                                indication = null,
                                                onClickLabel = if (playbackState.isPlaying) pauseLabel else playLabel,
                                                role = Role.Button,
                                                onClick = {
                                                    echoXHaptics.perform(EchoXHapticAction.PLAY_PAUSE)
                                                    onTogglePlayPause()
                                                }
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .testTag("koda_mini_artwork_toggle"),
                                contentAlignment = Alignment.Center
                            ) {
                                KodaMiniPlayingArtwork(
                                    song = song,
                                    artLabel = artLabel,
                                    isPlaying = playbackState.isPlaying,
                                    reducedMotion = reducedMotion,
                                    progress = progressNow,
                                    trackColor = contentColor.copy(alpha = 0.20f),
                                    outlineAlpha = outlineAlphaNow,
                                    coverModifier = Modifier
                                        .scale(artworkScale)
                                        .then(artworkSharedModifier)
                                )
                            }
                        }
                    }

                    if (!compact || clampedCollapse < 0.35f) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .graphicsLayer { alpha = buttonsAlphaNow() },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilledIconButton(
                                onClick = {
                                    echoXHaptics.perform(EchoXHapticAction.PLAY_PAUSE)
                                    onTogglePlayPause()
                                },
                                enabled = !compact,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("mini_player_play_pause"),
                                shapes = IconButtonDefaults.shapes(),
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Icon(
                                    imageVector = if (playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (playbackState.isPlaying) pauseLabel else playLabel,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(4.dp))

                            IconButton(
                                onClick = {
                                    echoXHaptics.perform(EchoXHapticAction.TRACK_SKIP)
                                    onSkipNext()
                                },
                                enabled = !compact,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("mini_player_next"),
                                shapes = IconButtonDefaults.shapes(),
                                colors = IconButtonDefaults.iconButtonColors(
                                    contentColor = contentColor
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SkipNext,
                                    contentDescription = nextLabel,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberKodaSmoothProgress(
    positionMs: Long,
    durationMs: Long,
    isPlaying: Boolean,
    playbackSpeed: Float,
    reducedMotion: Boolean
): State<Float> {
    val targetFraction = remember { mutableFloatStateOf(0f) }
    val currentPos by rememberUpdatedState(positionMs)
    val currentDur by rememberUpdatedState(durationMs)
    val currentSpeed by rememberUpdatedState(playbackSpeed.coerceIn(0.25f, 4f))

    val baseFraction = if (durationMs > 0L) {
        (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    LaunchedEffect(positionMs, durationMs) {
        targetFraction.floatValue = baseFraction
    }

    LaunchedEffect(isPlaying, durationMs, positionMs, reducedMotion) {
        targetFraction.floatValue = baseFraction
        if (!isPlaying || durationMs <= 0L || reducedMotion) return@LaunchedEffect
        val anchorPos = currentPos
        val dur = currentDur
        val startNanos = withFrameNanos { it }
        while (isActive) {
            withFrameNanos { now ->
                val elapsedMs = ((now - startNanos) / 1_000_000.0) * currentSpeed
                val interpolated = ((anchorPos + elapsedMs) / dur.toDouble()).toFloat().coerceIn(0f, 1f)
                targetFraction.floatValue = interpolated
            }
        }
    }

    return targetFraction
}

@Composable
private fun KodaMiniProgressFill(
    progress: () -> Float,
    isPlaying: Boolean,
    reducedMotion: Boolean,
    detailAlpha: () -> Float = { 1f }
) {
    val phase = remember { mutableFloatStateOf(0f) }
    val animateWave = isPlaying && !reducedMotion
    val amplitude by animateFloatAsState(
        targetValue = if (animateWave) 1f else 0f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 450),
        label = "kodaMiniFillWave"
    )
    LaunchedEffect(animateWave) {
        if (!animateWave) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (isActive) {
            withFrameNanos { now ->
                val seconds = (now - last) / 1_000_000_000f
                last = now
                phase.floatValue = (phase.floatValue + seconds * MINI_FILL_WAVE_SPEED) % (2f * PI.toFloat())
            }
        }
    }

    val fillColor = MaterialTheme.colorScheme.primary.copy(alpha = MINI_FILL_STRENGTH)
    val path = remember { Path() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                val fraction = progress().coerceIn(0f, 1f)
                val strength = detailAlpha().coerceIn(0f, 1f)
                if (fraction <= 0f || strength <= 0f) return@drawBehind
                val edge = size.width * fraction
                val wave = MINI_FILL_WAVE_AMPLITUDE.toPx() * amplitude
                val wavelength = MINI_FILL_WAVELENGTH.toPx().coerceAtLeast(1f)
                path.rewind()
                path.moveTo(0f, 0f)
                val steps = 16
                for (step in 0..steps) {
                    val y = size.height * step / steps
                    val x = (edge + wave * sin(2f * PI.toFloat() * y / wavelength + phase.floatValue))
                        .coerceIn(0f, size.width)
                    path.lineTo(x, y)
                }
                path.lineTo(0f, size.height)
                path.close()
                drawPath(path = path, color = fillColor, alpha = strength)
            }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun KodaMiniSkipCarousel(
    swipeState: HorizontalSwipeSkipState,
    previousSong: SongEntity?,
    nextSong: SongEntity?,
    contentColor: Color,
    artLabel: String,
    detailAlpha: () -> Float,
    modifier: Modifier = Modifier,
    currentContent: @Composable () -> Unit
) {
    BoxWithConstraints(modifier = modifier) {
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)

        if (previousSong != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val dx = swipeState.offsetX.value
                        alpha = if (dx > 1f) 1f else 0f
                        translationX = dx - widthPx
                    }
                    .testTag("koda_mini_peek_previous")
            ) {
                KodaMiniSongIdentity(
                    song = previousSong,
                    subtitle = previousSong.artist.ifBlank { "Unknown Artist" },
                    contentColor = contentColor,
                    detailAlpha = detailAlpha
                ) {
                    KodaRestingArtworkSlot(previousSong, artLabel)
                }
            }
        }

        if (nextSong != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val dx = swipeState.offsetX.value
                        alpha = if (dx < -1f) 1f else 0f
                        translationX = widthPx + dx
                    }
                    .testTag("koda_mini_peek_next")
            ) {
                KodaMiniSongIdentity(
                    song = nextSong,
                    subtitle = nextSong.artist.ifBlank { "Unknown Artist" },
                    contentColor = contentColor,
                    detailAlpha = detailAlpha
                ) {
                    KodaRestingArtworkSlot(nextSong, artLabel)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = swipeState.offsetX.value
                }
        ) {
            currentContent()
        }
    }
}

@Composable
private fun KodaMiniSongIdentity(
    song: SongEntity,
    subtitle: String,
    contentColor: Color,
    detailAlpha: () -> Float = { 1f },
    titleTag: String? = null,
    subtitleTag: String? = null,
    artwork: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        artwork()
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .graphicsLayer { alpha = detailAlpha() }
        ) {
            Text(
                text = song.title.ifBlank { "Untitled" },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = if (titleTag != null) Modifier.testTag(titleTag) else Modifier
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = if (subtitleTag != null) Modifier.testTag(subtitleTag) else Modifier
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun KodaRestingArtworkSlot(
    song: SongEntity,
    artLabel: String
) {
    val restingPolygon = remember { kodaFittedToCircle(MaterialShapes.Cookie9Sided) }
    val shape = remember(restingPolygon) { KodaUnitPolygonShape(restingPolygon) }
    Box(
        modifier = Modifier.size(MINI_ARTWORK_SLOT),
        contentAlignment = Alignment.Center
    ) {
        KodaCoverImage(
            song = song,
            artLabel = artLabel,
            modifier = Modifier
                .size(MINI_COVER_SIZE)
                .clip(shape)
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun KodaMiniPlayingArtwork(
    song: SongEntity,
    artLabel: String,
    isPlaying: Boolean,
    reducedMotion: Boolean,
    progress: () -> Float,
    trackColor: Color,
    outlineAlpha: () -> Float,
    coverModifier: Modifier = Modifier
) {
    val shapes = remember {
        KodaCoverShapes(
            listOf(
                MaterialShapes.Cookie9Sided,
                MaterialShapes.Clover4Leaf,
                MaterialShapes.Cookie6Sided,
                MaterialShapes.Flower,
                MaterialShapes.Cookie4Sided
            ).map(::kodaFittedToCircle)
        )
    }
    val angle = remember { mutableFloatStateOf(0f) }
    val shapeSeconds = remember { mutableFloatStateOf(0f) }
    val step = MINI_SHAPE_HOLD_SECONDS + MINI_SHAPE_MORPH_SECONDS

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            angle.floatValue = 0f
            shapeSeconds.floatValue = 0f
        }
    }

    LaunchedEffect(isPlaying, reducedMotion) {
        if (!isPlaying || reducedMotion) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (isActive) {
            withFrameNanos { now ->
                val seconds = (now - last) / 1_000_000_000f
                last = now
                angle.floatValue = (angle.floatValue + seconds * MINI_SPIN_DEGREES_PER_SECOND) % 360f
                shapeSeconds.floatValue = (shapeSeconds.floatValue + seconds) % (step * shapes.count)
            }
        }
    }

    fun morphIndex(): Int = (shapeSeconds.floatValue / step).toInt().coerceIn(0, shapes.count - 1)
    fun morphProgress(): Float {
        val clock = shapeSeconds.floatValue
        val moving = ((clock - morphIndex() * step - MINI_SHAPE_HOLD_SECONDS) / MINI_SHAPE_MORPH_SECONDS)
            .coerceIn(0f, 1f)
        return moving * moving * (3f - 2f * moving)
    }

    val progressColor = MaterialTheme.colorScheme.primary
    val wedge = remember { Path() }

    Box(
        modifier = Modifier
            .size(MINI_ARTWORK_SLOT)
            .drawBehind {
                val lineAlpha = outlineAlpha().coerceIn(0f, 1f)
                if (lineAlpha <= 0f) return@drawBehind
                val strokeWidth = MINI_OUTLINE_WIDTH.toPx()
                val outline = shapes.path(
                    index = morphIndex(),
                    progress = morphProgress(),
                    side = (size.minDimension - strokeWidth).coerceAtLeast(1f),
                    inset = strokeWidth / 2f
                )
                val stroke = Stroke(width = strokeWidth, join = StrokeJoin.Round)
                val turn = angle.floatValue

                rotate(turn) {
                    drawPath(path = outline, color = trackColor, alpha = lineAlpha, style = stroke)
                }

                val fraction = progress().coerceIn(0f, 1f)
                if (fraction >= 0.999f) {
                    rotate(turn) {
                        drawPath(path = outline, color = progressColor, alpha = lineAlpha, style = stroke)
                    }
                } else if (fraction > 0f) {
                    val reach = size.maxDimension
                    wedge.rewind()
                    wedge.moveTo(center.x, center.y)
                    wedge.arcTo(
                        rect = Rect(center.x - reach, center.y - reach, center.x + reach, center.y + reach),
                        startAngleDegrees = -90f,
                        sweepAngleDegrees = 360f * fraction,
                        forceMoveTo = false
                    )
                    wedge.close()
                    clipPath(wedge) {
                        rotate(turn) {
                            drawPath(path = outline, color = progressColor, alpha = lineAlpha, style = stroke)
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        KodaCoverImage(
            song = song,
            artLabel = artLabel,
            modifier = coverModifier
                .size(MINI_COVER_SIZE)
                .graphicsLayer {
                    rotationZ = angle.floatValue
                    shape = shapes.shape(morphIndex(), morphProgress())
                    clip = true
                }
        )
    }
}

@Composable
private fun KodaCoverImage(
    song: SongEntity,
    artLabel: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        val artUri = song.effectiveArtUri
        if (!artUri.isNullOrBlank()) {
            AlbumArtwork(
                artUri = artUri,
                contentDescription = "$artLabel: ${song.title}",
                shape = androidx.compose.ui.graphics.RectangleShape,
                iconSize = 20.dp,
                decodeSizePx = 180,
                allowAnimation = true,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

internal fun resolveKodaAdjacentSong(
    queue: List<SongEntity>,
    currentIndex: Int,
    forward: Boolean,
    repeatMode: RepeatMode
): SongEntity? {
    if (queue.isEmpty()) return null
    if (queue.size == 1) return if (repeatMode == RepeatMode.ALL) queue.first() else null
    if (currentIndex < 0) return null
    val targetIndex = if (forward) currentIndex + 1 else currentIndex - 1
    return when {
        targetIndex in queue.indices -> queue[targetIndex]
        repeatMode == RepeatMode.ALL -> if (forward) queue.first() else queue.last()
        else -> null
    }
}

private fun kodaFittedToCircle(polygon: RoundedPolygon): RoundedPolygon {
    val bounds = polygon.calculateMaxBounds()
    val radius = (bounds[2] - bounds[0]) / 2f
    if (radius <= 0f) return polygon
    val centerX = (bounds[0] + bounds[2]) / 2f
    val centerY = (bounds[1] + bounds[3]) / 2f
    val scale = MINI_SHAPE_FIT / radius
    return polygon.transformed { x, y ->
        TransformResult(
            0.5f + (x - centerX) * scale,
            0.5f + (y - centerY) * scale
        )
    }
}

private class KodaCoverShapes(polygons: List<RoundedPolygon>) {
    val count: Int = polygons.size
    private val morphs: List<Morph> = List(polygons.size) { index ->
        Morph(polygons[index], polygons[(index + 1) % polygons.size])
    }

    fun path(index: Int, progress: Float, side: Float, inset: Float): Path {
        val safeIndex = index.coerceIn(0, morphs.lastIndex)
        val composePath = morphs[safeIndex].toPath(progress.coerceIn(0f, 1f)).asComposePath()
        val matrix = Matrix().apply {
            translate(inset, inset)
            scale(side, side)
        }
        composePath.transform(matrix)
        return composePath
    }

    fun shape(index: Int, progress: Float): Shape {
        val safeIndex = index.coerceIn(0, morphs.lastIndex)
        val morph = morphs[safeIndex]
        val clamped = progress.coerceIn(0f, 1f)
        return object : Shape {
            override fun createOutline(
                size: Size,
                layoutDirection: LayoutDirection,
                density: Density
            ): Outline {
                val composePath = morph.toPath(clamped).asComposePath()
                val matrix = Matrix().apply {
                    scale(size.width, size.height)
                }
                composePath.transform(matrix)
                return Outline.Generic(composePath)
            }
        }
    }
}

private class KodaUnitPolygonShape(
    private val polygon: RoundedPolygon
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val composePath = polygon.toPath().asComposePath()
        val matrix = Matrix().apply {
            scale(size.width, size.height)
        }
        composePath.transform(matrix)
        return Outline.Generic(composePath)
    }
}
