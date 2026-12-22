/*
 * Shift Expressive Mini Player Bar & Floating Navigation Pill for EchoX.
 *
 * Adapted idiomatically in Kotlin + Jetpack Compose from Shift's ExpressiveBars.kt
 * (https://github.com/isaiahscape/shift, GPL-3.0).
 */

package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.example.data.local.SongEntity
import com.example.player.PlaybackUiState
import com.example.ui.SonoraRoutes
import com.example.ui.TopLevelDestination
import com.example.data.local.effectiveArtUri
import com.example.ui.components.AlbumArtwork
import com.example.ui.isTopLevelSelected
import com.example.ui.theme.AlbumArtPalette
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.extractAlbumArtPalette
import com.example.ui.theme.rememberReducedMotion
import kotlin.math.abs
import kotlin.math.roundToInt

private val BARS_GAP = 8.dp
private val BARS_SHADOW = 10.dp

private val NAV_SHAPE = RoundedCornerShape(percent = 50)
private val NAV_PADDING = 7.dp
private val TAB_HEIGHT = 48.dp
private val TAB_CLOSED = 52.dp
private val TAB_GLYPH = 24.dp
private val NAV_HEIGHT = TAB_HEIGHT + NAV_PADDING * 2

private val MINI_CORNER = 20.dp
private val MINI_SHAPE = RoundedCornerShape(MINI_CORNER)
private val MINI_ART = 46.dp
private val MINI_ART_CORNER = 10.dp
private val MINI_PADDING = 10.dp
private val MINI_PLAY = MINI_ART + MINI_PADDING * 2
private val MINI_ACTION_VISUAL = 36.dp
private val MINI_ACTION_TOUCH = 48.dp
private val MINI_NAME_ROOM = 56.dp
private val PLAY_RING_INSET = 5.dp
private val PLAY_RING_STROKE = 3.5.dp

@Immutable
private data class ShiftBarColors(
    val bar: Color,
    val barPill: Color,
    val mini: Color,
    val pill: Color,
    val onPill: Color,
    val play: Color,
    val onPlay: Color,
    val content: Color,
    val contentDim: Color
)

@Composable
private fun rememberShiftBarColors(
    artUri: String?,
    deep: Boolean = false
): ShiftBarColors {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val reducedMotion = rememberReducedMotion()
    val isDark = colorScheme.surface.luminance() < 0.5f

    var palette by remember(artUri) { mutableStateOf<AlbumArtPalette?>(null) }
    LaunchedEffect(artUri) {
        palette = if (artUri.isNullOrBlank()) null else extractAlbumArtPalette(context, artUri)
    }

    val seed = palette?.vibrant ?: colorScheme.primary
    val useDarkPalette = isDark || deep

    val targetBar = remember(seed, colorScheme, useDarkPalette) {
        if (useDarkPalette) {
            lerp(Color(0xFF0E1510), seed, 0.24f)
        } else {
            lerp(colorScheme.surfaceContainerHigh, seed, 0.12f)
        }
    }
    val targetBarPill = remember(targetBar, seed, useDarkPalette, colorScheme) {
        if (useDarkPalette) {
            lerp(targetBar, seed, 0.28f)
        } else {
            lerp(colorScheme.surfaceContainerHighest, seed, 0.18f)
        }
    }
    val targetMini = remember(seed, useDarkPalette) {
        if (useDarkPalette) {
            lerp(Color(0xFF14181A), seed, 0.30f)
        } else {
            lerp(Color(0xFF1C2023), seed, 0.25f)
        }
    }
    val targetPlay = remember(seed, useDarkPalette, colorScheme) {
        if (useDarkPalette) {
            lerp(seed, Color.White, 0.62f)
        } else {
            colorScheme.primary
        }
    }
    val targetOnPlay = remember(seed, targetPlay, useDarkPalette, colorScheme) {
        if (useDarkPalette) {
            if (targetPlay.luminance() > 0.45f) lerp(Color(0xFF0B120E), seed, 0.22f) else Color.White
        } else {
            colorScheme.onPrimary
        }
    }
    val targetContent = remember(seed, useDarkPalette, colorScheme) {
        if (useDarkPalette) {
            lerp(Color.White, seed, 0.10f)
        } else {
            colorScheme.onSurface
        }
    }
    val targetContentDim = remember(targetContent, useDarkPalette) {
        targetContent.copy(alpha = if (useDarkPalette) 0.72f else 0.66f)
    }
    val targetPill = remember(targetMini, useDarkPalette) {
        if (useDarkPalette) {
            lerp(targetMini, Color.White, 0.12f)
        } else {
            lerp(targetMini, Color.White, 0.14f)
        }
    }

    val spec = ExpressiveMotion.snappyTween<Color>(280, reducedMotion = reducedMotion)
    val bar by animateColorAsState(targetBar, spec, label = "shiftBar")
    val barPill by animateColorAsState(targetBarPill, spec, label = "shiftBarPill")
    val mini by animateColorAsState(targetMini, spec, label = "shiftMini")
    val pill by animateColorAsState(targetPill, spec, label = "shiftPill")
    val play by animateColorAsState(targetPlay, spec, label = "shiftPlay")
    val onPlay by animateColorAsState(targetOnPlay, spec, label = "shiftOnPlay")
    val content by animateColorAsState(targetContent, spec, label = "shiftContent")
    val contentDim by animateColorAsState(targetContentDim, spec, label = "shiftContentDim")

    return ShiftBarColors(
        bar = bar,
        barPill = barPill,
        mini = mini,
        pill = pill,
        onPill = content,
        play = play,
        onPlay = onPlay,
        content = content,
        contentDim = contentDim
    )
}

private fun shiftActionCount(innerWidth: Dp): Int {
    val fixed = MINI_ART + 12.dp + 4.dp + MINI_NAME_ROOM
    return ((innerWidth - fixed) / MINI_ACTION_TOUCH).toInt().coerceIn(1, 2)
}

private fun Modifier.shiftBarSurface(
    shape: RoundedCornerShape,
    shadowElevation: Dp = BARS_SHADOW,
    color: () -> Color
): Modifier =
    shadow(shadowElevation, shape)
        .clip(shape)
        .drawBehind { drawRect(color()) }

/**
 * Shift Expressive mini player ("shiftXpressive"): a cover-tinted card with artwork,
 * song title/artist, favorite heart and queue buttons, paired with a detached circular
 * Play/Pause disc that draws live track progress around its inner edge.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ShiftExpressiveMiniPlayerBar(
    playbackState: PlaybackUiState,
    isFavorite: Boolean,
    queueOpen: Boolean,
    onExpand: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onToggleFavorite: (SongEntity) -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier,
    onSkipPrevious: () -> Unit = {},
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    val song = playbackState.currentSong ?: return
    val reducedMotion = rememberReducedMotion()
    val echoXHaptics = LocalEchoXHaptics.current
    val effectiveArtUri = song.effectiveArtUri()
    val colors = rememberShiftBarColors(artUri = effectiveArtUri, deep = true)
    val liveProgress = rememberLivePlaybackProgress(playbackState)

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
                clipInOverlayDuringTransition = OverlayClip(MINI_SHAPE)
            )
        }
    } else Modifier

    val artworkSharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                sharedContentState = rememberSharedContentState(key = "mini_to_now_playing_art_${song.id}"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = ExpressiveMotion.miniPlayerBoundsTransform(reducedMotion),
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(MINI_ART_CORNER))
            )
        }
    } else Modifier

    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("shift_xpressive_mini_player_bar")
    ) {
        if (abs(dragPreviewX) >= previewSwipeThresholdPx) {
            val isPrev = dragPreviewX > 0f
            Surface(
                shape = CircleShape,
                color = colors.mini,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(if (isPrev) Alignment.TopStart else Alignment.TopEnd)
                    .padding(horizontal = 6.dp)
                    .offset { IntOffset(0, -44.dp.roundToPx()) }
            ) {
                Text(
                    text = if (isPrev) "Previous" else "Next",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.content,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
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
                    .shiftBarSurface(MINI_SHAPE, BARS_SHADOW) { colors.mini }
                    .clickable(onClick = onExpand)
                    .padding(start = 11.dp, end = 4.dp, top = MINI_PADDING, bottom = MINI_PADDING)
                    .testTag("mini_player_bar")
            ) {
                val actionCount = shiftActionCount(maxWidth)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(MINI_ART)
                            .then(artworkSharedModifier)
                            .clip(RoundedCornerShape(MINI_ART_CORNER))
                            .background(colors.pill)
                    ) {
                        AnimatedContent(
                            targetState = song.id to effectiveArtUri,
                            transitionSpec = {
                                if (reducedMotion) {
                                    fadeIn(snap()) togetherWith fadeOut(snap())
                                } else {
                                    (scaleIn(initialScale = 0.88f, animationSpec = tween(220)) +
                                        fadeIn(tween(200))) togetherWith (
                                        scaleOut(targetScale = 0.88f, animationSpec = tween(160)) +
                                            fadeOut(tween(130))
                                    )
                                }
                            },
                            label = "shiftXMiniArt"
                        ) { (_, artUri) ->
                            AlbumArtwork(
                                artUri = artUri,
                                contentDescription = song.title,
                                shape = RoundedCornerShape(MINI_ART_CORNER),
                                iconSize = 20.dp,
                                decodeSizePx = 180,
                                allowAnimation = true,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    AnimatedContent(
                        targetState = song.id to (song.title to song.artist),
                        transitionSpec = {
                            if (reducedMotion) {
                                fadeIn(snap()) togetherWith fadeOut(snap())
                            } else {
                                fadeIn(tween(200, delayMillis = 30)) togetherWith fadeOut(tween(120))
                            }
                        },
                        label = "shiftXMiniMeta",
                        modifier = Modifier.weight(1f)
                    ) { (_, info) ->
                        Column(verticalArrangement = Arrangement.Center) {
                            Text(
                                text = info.first,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.content,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = info.second,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.contentDim,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.width(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (actionCount >= 2) {
                            ShiftMiniAction(
                                icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                                lit = isFavorite,
                                colors = colors,
                                reducedMotion = reducedMotion,
                                testTag = "mini_player_favorite",
                                onClick = {
                                    echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                    onToggleFavorite(song)
                                }
                            )
                        }
                        ShiftMiniAction(
                            icon = Icons.AutoMirrored.Rounded.QueueMusic,
                            contentDescription = "Open queue",
                            lit = queueOpen,
                            colors = colors,
                            reducedMotion = reducedMotion,
                            testTag = "mini_player_queue",
                            onClick = {
                                echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                onOpenQueue()
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.width(BARS_GAP))

            ShiftMiniPlayDisc(
                isPlaying = playbackState.isPlaying,
                positionMs = liveProgress.positionMs,
                durationMs = liveProgress.durationMs,
                colors = colors,
                reducedMotion = reducedMotion,
                onClick = {
                    echoXHaptics.perform(EchoXHapticAction.PLAY_PAUSE)
                    onTogglePlayPause()
                }
            )
        }
    }
}

@Composable
private fun ShiftMiniAction(
    icon: ImageVector,
    contentDescription: String,
    lit: Boolean,
    colors: ShiftBarColors,
    reducedMotion: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val corner by animateDpAsState(
        targetValue = if (pressed) 7.dp else 11.dp,
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.7f, stiffness = 500f),
        label = "shiftMiniActionCorner"
    )
    val litAmount by animateFloatAsState(
        targetValue = if (lit) 1f else 0f,
        animationSpec = if (reducedMotion) snap() else tween(160),
        label = "shiftMiniActionLit"
    )
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(MINI_ACTION_TOUCH)
            .clip(CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(MINI_ACTION_VISUAL)
                .clip(RoundedCornerShape(corner))
                .drawBehind { drawRect(lerp(colors.pill, colors.play, litAmount)) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = lerp(colors.onPill, colors.onPlay, litAmount),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ShiftMiniPlayDisc(
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    colors: ShiftBarColors,
    reducedMotion: Boolean,
    onClick: () -> Unit
) {
    val played = if (durationMs > 0L) {
        (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val playScale by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.94f,
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "shiftMiniPlayDiscScale"
    )

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(MINI_PLAY)
            .shadow(BARS_SHADOW, CircleShape)
            .clip(CircleShape)
            .drawBehind {
                val ink = colors.onPlay
                drawRect(colors.play)
                val stroke = PLAY_RING_STROKE.toPx()
                val inset = PLAY_RING_INSET.toPx() + stroke / 2f
                val ring = Size(size.width - inset * 2f, size.height - inset * 2f)
                val topLeft = Offset(inset, inset)
                drawArc(
                    color = ink,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = ring,
                    alpha = 0.16f,
                    style = Stroke(width = stroke)
                )
                if (played > 0f) {
                    drawArc(
                        color = ink,
                        startAngle = -90f,
                        sweepAngle = 360f * played,
                        useCenter = false,
                        topLeft = topLeft,
                        size = ring,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
            }
            .clickable(
                role = Role.Button,
                onClick = onClick
            )
            .testTag("mini_player_play_pause"),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = isPlaying,
            transitionSpec = {
                if (reducedMotion) fadeIn(snap()) togetherWith fadeOut(snap())
                else (scaleIn(initialScale = 0.78f, animationSpec = tween(160)) + fadeIn(tween(150))) togetherWith
                    (scaleOut(targetScale = 0.78f, animationSpec = tween(120)) + fadeOut(tween(110)))
            },
            label = "shiftMiniDiscGlyph"
        ) { playing ->
            Icon(
                imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (playing) "Pause" else "Play",
                tint = colors.onPlay,
                modifier = Modifier
                    .size(30.dp)
                    .graphicsLayer {
                        scaleX = playScale
                        scaleY = playScale
                    }
            )
        }
    }
}

/**
 * Compact Up Next queue sheet launched from the shiftXpressive mini player's queue button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftExpressiveQueueSheet(
    playbackState: PlaybackUiState,
    onSelectQueueIndex: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val echoXHaptics = LocalEchoXHaptics.current
    val queue = playbackState.queue
    val currentIndex = playbackState.currentIndex
    val listState = rememberLazyListState()

    LaunchedEffect(currentIndex, queue.size) {
        if (currentIndex in queue.indices) {
            listState.scrollToItem((currentIndex - 1).coerceAtLeast(0))
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.testTag("shift_xpressive_queue_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Up Next",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${queue.size} ${if (queue.size == 1) "track" else "tracks"}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (queue.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Queue is empty",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp)
                ) {
                    itemsIndexed(
                        items = queue,
                        key = { index, song -> "${song.id}_$index" }
                    ) { index, song ->
                        val isCurrent = index == currentIndex
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isCurrent) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            } else {
                                Color.Transparent
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                    onSelectQueueIndex(index)
                                }
                                .testTag("shift_queue_item_$index")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AlbumArtwork(
                                    artUri = song.effectiveArtUri(),
                                    contentDescription = song.title,
                                    shape = RoundedCornerShape(10.dp),
                                    iconSize = 18.dp,
                                    decodeSizePx = 140,
                                    allowAnimation = false,
                                    modifier = Modifier.size(44.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = song.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isCurrent) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = song.artist,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isCurrent) {
                                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (isCurrent) {
                                    Icon(
                                        imageVector = Icons.Rounded.GraphicEq,
                                        contentDescription = "Now playing",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Shift floating navigation bar: a cover-tinted pill holding the primary tabs with a
 * single-value spring sliding indicator and drag scrubbing, paired with a detached
 * circular Search button that lights up when active.
 */
@Composable
internal fun ShiftNavigationBar(
    tabs: List<TopLevelDestination>,
    currentRoute: String?,
    visible: Boolean,
    onSelectRoute: (String) -> Unit,
    modifier: Modifier = Modifier,
    activeArtUri: String? = null,
    applyNavigationBarsPadding: Boolean = true
) {
    val reducedMotion = rememberReducedMotion()
    val colors = rememberShiftBarColors(artUri = activeArtUri, deep = false)
    val colorsState = rememberUpdatedState(colors)
    val echoXHaptics = LocalEchoXHaptics.current

    val selectedIndex = tabs.indexOfFirst { isTopLevelSelected(currentRoute, it.route) }
    val inBar = remember(tabs) { tabs.indices.filter { tabs[it].route != SonoraRoutes.ROUTE_SEARCH } }
    val apart = remember(tabs) { tabs.indices.filter { tabs[it].route == SonoraRoutes.ROUTE_SEARCH } }
    val barTabs = remember(tabs, inBar) { inBar.map { tabs[it] } }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            animationSpec = ExpressiveMotion.pillSpatialSpring(reducedMotion)
        ) { fullHeight -> fullHeight + (fullHeight / 2) } +
            expandVertically(
                animationSpec = ExpressiveMotion.pillSpatialSpring(reducedMotion),
                expandFrom = Alignment.Bottom,
                clip = false
            ) +
            fadeIn(animationSpec = ExpressiveMotion.effectsFloatFast(reducedMotion)),
        exit = slideOutVertically(
            animationSpec = ExpressiveMotion.spatialFast(reducedMotion)
        ) { fullHeight -> fullHeight + (fullHeight / 2) } +
            shrinkVertically(
                animationSpec = ExpressiveMotion.spatialFast(reducedMotion),
                shrinkTowards = Alignment.Bottom,
                clip = false
            ) +
            fadeOut(animationSpec = ExpressiveMotion.effectsFloatFast(reducedMotion)),
        modifier = modifier
    ) {
        val settled = transition.currentState == EnterExitState.Visible &&
            transition.targetState == EnterExitState.Visible
        val shadowElevation by animateDpAsState(
            targetValue = if (settled) BARS_SHADOW else 0.dp,
            animationSpec = if (settled && !reducedMotion) tween(160) else snap(),
            label = "shiftNavShadow"
        )
        val effectiveShadow = if (settled) shadowElevation else 0.dp

        Box(
            modifier = Modifier
                .then(if (applyNavigationBarsPadding) Modifier.navigationBarsPadding() else Modifier)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(BARS_GAP),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.testTag("floating_bottom_nav")
            ) {
                ShiftNavigationPill(
                    tabs = barTabs,
                    selectedIndex = inBar.indexOf(selectedIndex),
                    onTabSelected = { place ->
                        inBar.getOrNull(place)?.let { idx ->
                            echoXHaptics.perform(EchoXHapticAction.TAB_SWITCH)
                            onSelectRoute(tabs[idx].route)
                        }
                    },
                    colors = colorsState,
                    shadowElevation = effectiveShadow,
                    reducedMotion = reducedMotion,
                    modifier = Modifier.layout { measurable, constraints ->
                        val kept = (NAV_HEIGHT + BARS_GAP).roundToPx() * apart.size
                        val placeable = measurable.measure(
                            if (constraints.hasBoundedWidth) {
                                constraints.copy(
                                    maxWidth = (constraints.maxWidth - kept).coerceAtLeast(constraints.minWidth)
                                )
                            } else {
                                constraints
                            }
                        )
                        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                    }
                )

                apart.forEach { index ->
                    val tab = tabs[index]
                    val isSelected = index == selectedIndex
                    ShiftStandaloneTab(
                        tab = tab,
                        selected = isSelected,
                        colors = colorsState,
                        shadowElevation = effectiveShadow,
                        reducedMotion = reducedMotion,
                        onClick = {
                            echoXHaptics.perform(EchoXHapticAction.TAB_SWITCH)
                            onSelectRoute(tab.route)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ShiftStandaloneTab(
    tab: TopLevelDestination,
    selected: Boolean,
    colors: State<ShiftBarColors>,
    shadowElevation: Dp,
    reducedMotion: Boolean,
    onClick: () -> Unit
) {
    val on = animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = if (reducedMotion) snap() else tween(200),
        label = "shiftStandaloneTab"
    )
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(NAV_HEIGHT)
            .shiftBarSurface(NAV_SHAPE, shadowElevation) {
                lerp(colors.value.barPill, colors.value.play, on.value)
            }
            .selectable(
                selected = selected,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                role = Role.Tab,
                onClick = onClick
            )
            .semantics { contentDescription = tab.label }
            .testTag(tab.testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
            tint = lerp(colors.value.content, colors.value.onPlay, on.value),
            contentDescription = null,
            modifier = Modifier.size(TAB_GLYPH)
        )
    }
}

@Composable
private fun ShiftNavigationPill(
    tabs: List<TopLevelDestination>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    colors: State<ShiftBarColors>,
    shadowElevation: Dp,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    if (tabs.isEmpty()) return
    val echoXHaptics = LocalEchoXHaptics.current
    var rowWidth by remember { mutableIntStateOf(0) }
    val step = if (tabs.isNotEmpty()) rowWidth / tabs.size.toFloat() else 0f
    val rightToLeft = LocalLayoutDirection.current == LayoutDirection.Rtl

    val rested = remember { intArrayOf(0) }
    if (selectedIndex >= 0) rested[0] = selectedIndex.coerceAtMost(tabs.lastIndex)

    var dragged by remember { mutableFloatStateOf(Float.NaN) }
    val spatialSpec = if (reducedMotion) {
        snap<Float>()
    } else {
        spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
    }
    val place = animateFloatAsState(
        targetValue = if (dragged.isNaN()) rested[0].toFloat() else dragged,
        animationSpec = spatialSpec,
        label = "shiftTabPillPlace"
    )
    val shown = animateFloatAsState(
        targetValue = if (selectedIndex >= 0 || !dragged.isNaN()) 1f else 0f,
        animationSpec = spatialSpec,
        label = "shiftTabPillShown"
    )

    val currentStep by rememberUpdatedState(step)
    val currentIndex by rememberUpdatedState(selectedIndex)
    val currentRest by rememberUpdatedState(rested[0])
    val currentSelect by rememberUpdatedState(onTabSelected)
    val last = tabs.lastIndex

    Layout(
        content = {
            Box(
                Modifier.drawBehind {
                    drawRoundRect(
                        color = colors.value.play,
                        cornerRadius = CornerRadius(size.height / 2f),
                        alpha = shown.value.coerceIn(0f, 1f)
                    )
                }
            )
            tabs.forEachIndexed { index, tab ->
                ShiftNavigationTab(
                    tab = tab,
                    selected = index == selectedIndex,
                    openness = { (shown.value * (1f - abs(place.value - index))).coerceIn(0f, 1f) },
                    colors = colors,
                    onClick = { onTabSelected(index) }
                )
            }
        },
        modifier = modifier
            .shiftBarSurface(NAV_SHAPE, shadowElevation) { colors.value.bar }
            .padding(NAV_PADDING)
            .selectableGroup()
            .onSizeChanged { rowWidth = it.width }
            .pointerInput(last, rightToLeft) {
                if (last <= 0) return@pointerInput
                var at = 0f
                var ticked = 0
                detectHorizontalDragGestures(
                    onDragStart = {
                        at = currentRest.toFloat()
                        ticked = currentRest
                    },
                    onDragCancel = { dragged = Float.NaN },
                    onDragEnd = {
                        val landed = at.roundToInt().coerceIn(0, last)
                        if (landed != currentIndex) currentSelect(landed)
                        dragged = Float.NaN
                    }
                ) { change, delta ->
                    if (currentStep <= 0f) return@detectHorizontalDragGestures
                    change.consume()
                    val forward = if (rightToLeft) -delta else delta
                    at = (at + forward / currentStep).coerceIn(0f, last.toFloat())
                    dragged = at
                    if (at.roundToInt() != ticked) {
                        ticked = at.roundToInt()
                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                    }
                }
            }
    ) { measurables, constraints ->
        val height = TAB_HEIGHT.roundToPx()
        val closed = TAB_CLOSED.roundToPx()
        val room = (constraints.maxWidth - closed * last).coerceAtLeast(closed)
        val open = measurables.drop(1).map { it.maxIntrinsicWidth(height).coerceIn(closed, room) }
        val at = place.value.coerceIn(0f, last.toFloat())
        val there = shown.value.coerceIn(0f, 1f)
        val widths = open.mapIndexed { index, width ->
            lerp(closed, width, (there * (1f - abs(at - index))).coerceIn(0f, 1f))
        }
        val starts = widths.runningFold(0, Int::plus)

        val before = at.toInt().coerceIn(0, last)
        val after = (before + 1).coerceAtMost(last)
        val between = at - before
        val pillX = lerp(starts[before], starts[after], between) + ((place.value - at) * closed).roundToInt()
        val pillWidth = lerp(closed, lerp(open[before], open[after], between), there)

        val pill = measurables[0].measure(Constraints.fixed(pillWidth, height))
        val placed = measurables.drop(1).mapIndexed { index, tab ->
            tab.measure(Constraints.fixed(widths[index], height))
        }
        layout(starts.last(), height) {
            pill.placeRelative(pillX, 0)
            placed.forEachIndexed { index, tab -> tab.placeRelative(starts[index], 0) }
        }
    }
}

@Composable
private fun ShiftNavigationTab(
    tab: TopLevelDestination,
    selected: Boolean,
    openness: () -> Float,
    colors: State<ShiftBarColors>,
    onClick: () -> Unit
) {
    val open = openness()
    Row(
        modifier = Modifier
            .clip(NAV_SHAPE)
            .selectable(
                selected = selected,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .semantics { contentDescription = tab.label }
            .testTag(tab.testTag)
            .wrapContentWidth(Alignment.Start, unbounded = true)
            .padding(start = (TAB_CLOSED - TAB_GLYPH) / 2, end = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
            tint = lerp(colors.value.contentDim, colors.value.onPlay, open),
            contentDescription = null,
            modifier = Modifier.size(TAB_GLYPH)
        )
        Text(
            text = tab.label,
            color = colors.value.onPlay,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier
                .padding(start = 8.dp)
                .graphicsLayer { alpha = open }
                .clearAndSetSemantics { }
        )
    }
}
