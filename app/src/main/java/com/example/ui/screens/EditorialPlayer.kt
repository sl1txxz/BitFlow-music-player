/*
 * Editorial Player Screen for EchoX / BitFlow.
 *
 * Inspired by & adapted idiomatically in Kotlin + Jetpack Compose from:
 * Koda (com.ivor.ivormusic) by Ivor (@Ivorisnoob) — GNU GPL v3.0
 * Repository: https://github.com/Ivorisnoob/Koda
 * Profile:    https://github.com/Ivorisnoob
 * Website:    https://ivorisnoob.lol
 */

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode as AnimRepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.toPath
import com.example.data.local.SongEntity
import com.example.data.lyrics.LyricsRomanizer
import com.example.data.model.RepeatMode
import com.example.data.preferences.NowPlayingBackdropStyle
import com.example.player.PlaybackUiState
import com.example.ui.LyricsUiState
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.LocalCustomBackgroundConfig
import com.example.ui.components.formatDuration
import com.example.ui.theme.AlbumArtPalette
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.NowPlayingAccentMode
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.rememberReducedMotion
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Immutable
internal data class EditorialPlayerPalette(
    val field: Color,
    val accent: Color
)

/**
 * Pure-flat two-tone palette derived from album art (with [NowPlayingAccentMode] support).
 * Keeps contrast high in both dark and light themes without gradients or shadows.
 */
internal fun buildEditorialPlayerPalette(
    extractedSeedAndGlow: Pair<Int, List<Int>>?,
    albumArtPalette: AlbumArtPalette?,
    fallbackScheme: ColorScheme,
    isDark: Boolean,
    accentMode: NowPlayingAccentMode
): EditorialPlayerPalette {
    val seedArgb = when (accentMode) {
        NowPlayingAccentMode.ALBUM_ART -> extractedSeedAndGlow?.first
            ?: albumArtPalette?.vibrant?.toArgb()
            ?: fallbackScheme.primary.toArgb()
        NowPlayingAccentMode.THEME -> fallbackScheme.primary.toArgb()
        NowPlayingAccentMode.OCEAN_TEAL -> 0xFF0E8A96.toInt()
    }
    val lab = DoubleArray(3).also { ColorUtils.colorToLAB(seedArgb, it) }
    val chroma = hypot(lab[1], lab[2])
    val hue = atan2(lab[2], lab[1])
    val isNeutral = chroma < 10.0

    fun toneColor(targetL: Double, desiredChroma: Double): Color {
        val c = if (isNeutral) chroma.coerceAtMost(4.0) else desiredChroma
        val argb = ColorUtils.LABToColor(
            targetL.coerceIn(0.0, 100.0),
            c * cos(hue),
            c * sin(hue)
        )
        return Color(argb or 0xFF000000.toInt())
    }

    return if (isDark) {
        EditorialPlayerPalette(
            field = toneColor(targetL = 22.0, desiredChroma = chroma.coerceIn(18.0, 38.0)),
            accent = toneColor(targetL = 90.0, desiredChroma = chroma.coerceIn(12.0, 28.0))
        )
    } else {
        EditorialPlayerPalette(
            field = toneColor(targetL = 88.0, desiredChroma = chroma.coerceIn(14.0, 30.0)),
            accent = toneColor(targetL = 20.0, desiredChroma = chroma.coerceIn(18.0, 42.0))
        )
    }
}

private enum class EditorialPlayerMode { COVER, LYRICS, QUEUE }

/**
 * Two-tone magazine Editorial player:
 * - Pure flat field + single accent color (no gradients, shadows, or scrims).
 * - Die-cut album artwork morphing between MaterialShapes polygons on track change.
 * - Display serif italic headline + uppercase tracked artist.
 * - Asymmetric bento cluster: PLAY/PAUSE word pill + Next on row 1, Previous + wavy scrubber on row 2.
 * - Four two-tone toggle chips: Favorite, Shuffle, Repeat, Lyrics.
 */
@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun EditorialNowPlayingContent(
    song: SongEntity,
    playbackState: PlaybackUiState,
    favoriteSong: Boolean,
    lyricsState: LyricsUiState,
    albumArtPalette: AlbumArtPalette?,
    isDarkTheme: Boolean,
    backdropStyle: NowPlayingBackdropStyle,
    playPauseArtZoom: Boolean,
    showArtistName: Boolean,
    showFavoriteButton: Boolean,
    showSeekTimes: Boolean,
    showRemainingTime: Boolean,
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
    val context = LocalContext.current
    val reducedMotion = rememberReducedMotion()
    val echoXHaptics = LocalEchoXHaptics.current
    val fallbackScheme = MaterialTheme.colorScheme
    val customBg = LocalCustomBackgroundConfig.current
    val useCustomBgInNowPlaying = customBg.isActive && customBg.applyToNowPlaying

    var extractedSeedGlow by remember(song.effectiveArtUri) { mutableStateOf<Pair<Int, List<Int>>?>(null) }
    LaunchedEffect(song.effectiveArtUri) {
        extractedSeedGlow = extractExteraSeedAndGlow(context, song.effectiveArtUri)
    }

    val rawPalette = remember(extractedSeedGlow, albumArtPalette, fallbackScheme, isDarkTheme, accentMode, backdropStyle) {
        val base = buildEditorialPlayerPalette(
            extractedSeedAndGlow = extractedSeedGlow,
            albumArtPalette = albumArtPalette,
            fallbackScheme = fallbackScheme,
            isDark = isDarkTheme,
            accentMode = accentMode
        )
        if (backdropStyle == NowPlayingBackdropStyle.PURE_BLACK) {
            base.copy(field = Color.Black)
        } else {
            base
        }
    }

    val field by animateColorAsState(
        targetValue = rawPalette.field,
        animationSpec = ExpressiveMotion.snappyTween(280, reducedMotion = reducedMotion),
        label = "editorialField"
    )
    val accent by animateColorAsState(
        targetValue = rawPalette.accent,
        animationSpec = ExpressiveMotion.snappyTween(260, reducedMotion = reducedMotion),
        label = "editorialAccent"
    )

    var mode by rememberSaveable { mutableStateOf(EditorialPlayerMode.COVER) }

    LaunchedEffect(mode, song.id) {
        onSubPaneOpenChange(mode != EditorialPlayerMode.COVER)
        if (mode == EditorialPlayerMode.LYRICS) onPrepareLyrics()
    }
    DisposableEffect(Unit) {
        onDispose {
            onSubPaneOpenChange(false)
            onScrubStateChange(false)
        }
    }

    BackHandler(enabled = mode != EditorialPlayerMode.COVER) {
        mode = EditorialPlayerMode.COVER
    }

    val bgColor = when {
        useCustomBgInNowPlaying -> field.copy(alpha = 0.78f)
        backdropStyle == NowPlayingBackdropStyle.ART_BLUR -> field.copy(alpha = 0.72f)
        else -> field
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .testTag("editorial_now_playing_screen")
    ) {
        AnimatedContent(
            targetState = mode == EditorialPlayerMode.QUEUE,
            transitionSpec = {
                if (reducedMotion) {
                    fadeIn(snap()) togetherWith fadeOut(snap())
                } else if (targetState) {
                    (slideInVertically(
                        animationSpec = spring(dampingRatio = 0.86f, stiffness = 340f),
                        initialOffsetY = { it / 14 }
                    ) + scaleIn(
                        initialScale = 0.92f,
                        animationSpec = spring(dampingRatio = 0.84f, stiffness = 340f)
                    ) + fadeIn(ExpressiveMotion.snappyTween(220, reducedMotion = false))) togetherWith (
                        scaleOut(
                            targetScale = 0.86f,
                            animationSpec = ExpressiveMotion.snappyTween(220, reducedMotion = false)
                        ) + fadeOut(ExpressiveMotion.snappyTween(160, reducedMotion = false))
                    )
                } else {
                    (scaleIn(
                        initialScale = 0.86f,
                        animationSpec = spring(dampingRatio = 0.82f, stiffness = 330f)
                    ) + fadeIn(ExpressiveMotion.snappyTween(220, reducedMotion = false))) togetherWith (
                        slideOutVertically(
                            animationSpec = ExpressiveMotion.snappyTween(200, reducedMotion = false),
                            targetOffsetY = { it / 14 }
                        ) + scaleOut(
                            targetScale = 0.94f,
                            animationSpec = ExpressiveMotion.snappyTween(200, reducedMotion = false)
                        ) + fadeOut(ExpressiveMotion.snappyTween(150, reducedMotion = false))
                    )
                }
            },
            label = "editorialQueueTransition"
        ) { queueVisible ->
            if (queueVisible) {
                EditorialQueueView(
                    queue = playbackState.queue,
                    currentIndex = playbackState.currentIndex,
                    field = field,
                    accent = accent,
                    onCollapse = onCollapse,
                    onBackToPlayer = { mode = EditorialPlayerMode.COVER },
                    onSelectIndex = { idx ->
                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                        onSelectQueueIndex(idx)
                    }
                )
            } else {
                EditorialMainView(
                    song = song,
                    playbackState = playbackState,
                    favoriteSong = favoriteSong,
                    lyricsState = lyricsState,
                    showLyrics = mode == EditorialPlayerMode.LYRICS,
                    playPauseArtZoom = playPauseArtZoom,
                    showArtistName = showArtistName,
                    showFavoriteButton = showFavoriteButton,
                    showSeekTimes = showSeekTimes,
                    showRemainingTime = showRemainingTime,
                    lyricsTextScale = lyricsTextScale,
                    lyricsOffsetMs = lyricsOffsetMs,
                    lyricsRomanizationEnabled = lyricsRomanizationEnabled,
                    liveArtScale = liveArtScale,
                    onLiveArtScaleChange = onLiveArtScaleChange,
                    onAlbumArtScaleCommit = onAlbumArtScaleCommit,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope,
                    field = field,
                    accent = accent,
                    onCollapse = onCollapse,
                    onShowQueue = {
                        echoXHaptics.perform(EchoXHapticAction.TAB_SWITCH)
                        mode = EditorialPlayerMode.QUEUE
                    },
                    onToggleLyrics = {
                        echoXHaptics.perform(EchoXHapticAction.TAB_SWITCH)
                        mode = if (mode == EditorialPlayerMode.LYRICS) {
                            EditorialPlayerMode.COVER
                        } else {
                            EditorialPlayerMode.LYRICS
                        }
                    },
                    onPrepareLyrics = onPrepareLyrics,
                    onOpenFullLyricsEditor = onOpenFullLyricsEditor,
                    onOpenMoreMenu = onOpenMoreMenu,
                    moreDropdownContent = moreDropdownContent,
                    onScrubStateChange = onScrubStateChange,
                    onSeekTo = onSeekTo,
                    onToggleFavorite = onToggleFavorite,
                    onToggleShuffle = onToggleShuffle,
                    onCycleRepeat = onCycleRepeat,
                    onSkipPrevious = onSkipPrevious,
                    onTogglePlayPause = onTogglePlayPause,
                    onSkipNext = onSkipNext
                )
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun EditorialMainView(
    song: SongEntity,
    playbackState: PlaybackUiState,
    favoriteSong: Boolean,
    lyricsState: LyricsUiState,
    showLyrics: Boolean,
    playPauseArtZoom: Boolean,
    showArtistName: Boolean,
    showFavoriteButton: Boolean,
    showSeekTimes: Boolean,
    showRemainingTime: Boolean,
    lyricsTextScale: Float,
    lyricsOffsetMs: Long,
    lyricsRomanizationEnabled: Boolean,
    liveArtScale: Float,
    onLiveArtScaleChange: (Float) -> Unit,
    onAlbumArtScaleCommit: (Float) -> Unit,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    field: Color,
    accent: Color,
    onCollapse: () -> Unit,
    onShowQueue: () -> Unit,
    onToggleLyrics: () -> Unit,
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
    onSkipNext: () -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    val echoXHaptics = LocalEchoXHaptics.current
    val liveProgress = rememberLivePlaybackProgress(playbackState)
    val duration = liveProgress.durationMs.coerceAtLeast(1L)
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember { mutableFloatStateOf(0f) }
    val seekFraction = if (isScrubbing) {
        scrubFraction
    } else {
        (liveProgress.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    }
    val displayPosMs = if (isScrubbing) (scrubFraction * duration).toLong() else liveProgress.positionMs

    val artSwipeState = rememberHorizontalSwipeSkipState()
    val isArtShared = sharedTransitionScope != null && animatedVisibilityScope != null && !showLyrics
    val artSharedModifier = if (isArtShared) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                sharedContentState = rememberSharedContentState(key = "mini_to_now_playing_art_${song.id}"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = ExpressiveMotion.miniPlayerBoundsTransform(reducedMotion)
            )
        }
    } else Modifier

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .widthIn(max = 560.dp)
    ) {
        // ========== TOP BAR ==========
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EditorialCircleButton(
                onClick = onCollapse,
                accent = accent,
                field = field,
                size = 48.dp,
                modifier = Modifier.testTag("now_playing_collapse")
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Collapse player",
                    modifier = Modifier.size(26.dp)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EditorialCircleButton(
                    onClick = onShowQueue,
                    accent = accent,
                    field = field,
                    size = 48.dp,
                    modifier = Modifier.testTag("editorial_queue_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = "Up Next queue",
                        modifier = Modifier.size(22.dp)
                    )
                }

                Box {
                    EditorialCircleButton(
                        onClick = onOpenMoreMenu,
                        accent = accent,
                        field = field,
                        size = 48.dp,
                        modifier = Modifier.testTag("now_playing_more_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Audio & player options",
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    moreDropdownContent()
                }
            }
        }

        // ========== DIE-CUT ART / LYRICS ==========
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .then(
                    if (!showLyrics) {
                        Modifier.horizontalSwipeToSkip(
                            state = artSwipeState,
                            reducedMotion = reducedMotion,
                            enabled = !isScrubbing,
                            onSkipNext = onSkipNext,
                            onSkipPrevious = onSkipPrevious
                        )
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = showLyrics,
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(snap()) togetherWith fadeOut(snap())
                    } else if (targetState) {
                        (slideInVertically(
                            animationSpec = spring(dampingRatio = 0.85f, stiffness = 340f),
                            initialOffsetY = { it / 12 }
                        ) + scaleIn(
                            initialScale = 0.93f,
                            animationSpec = spring(dampingRatio = 0.85f, stiffness = 340f)
                        ) + fadeIn(ExpressiveMotion.snappyTween(220, reducedMotion = false))) togetherWith (
                            scaleOut(
                                targetScale = 0.80f,
                                animationSpec = ExpressiveMotion.snappyTween(220, reducedMotion = false)
                            ) + fadeOut(ExpressiveMotion.snappyTween(160, reducedMotion = false))
                        )
                    } else {
                        (scaleIn(
                            initialScale = 0.80f,
                            animationSpec = spring(dampingRatio = 0.80f, stiffness = 320f)
                        ) + fadeIn(ExpressiveMotion.snappyTween(240, reducedMotion = false))) togetherWith (
                            slideOutVertically(
                                animationSpec = ExpressiveMotion.snappyTween(190, reducedMotion = false),
                                targetOffsetY = { it / 12 }
                            ) + scaleOut(
                                targetScale = 0.93f,
                                animationSpec = ExpressiveMotion.snappyTween(190, reducedMotion = false)
                            ) + fadeOut(ExpressiveMotion.snappyTween(140, reducedMotion = false))
                        )
                    }
                },
                label = "editorialArtLyrics"
            ) { lyricsVisible ->
                if (lyricsVisible) {
                    EditorialLyricsStage(
                        song = song,
                        lyricsState = lyricsState,
                        playbackPositionMs = liveProgress.positionMs,
                        lyricsOffsetMs = lyricsOffsetMs,
                        lyricsTextScale = lyricsTextScale,
                        romanizationEnabled = lyricsRomanizationEnabled,
                        accent = accent,
                        onSeekTo = onSeekTo,
                        onRetryFetch = onPrepareLyrics,
                        onOpenFullEditor = onOpenFullLyricsEditor
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val dx = artSwipeState.offsetX.value
                                    translationX = dx * 0.65f
                                    rotationZ = dx / 80f
                                }
                                .then(
                                    Modifier.pinchToResizeArtwork(
                                        currentScale = { liveArtScale },
                                        onScaleChange = onLiveArtScaleChange,
                                        onScaleCommit = onAlbumArtScaleCommit
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            EditorialDieCutArt(
                                song = song,
                                isPlaying = playbackState.isPlaying,
                                playPauseArtZoom = playPauseArtZoom,
                                liveArtScale = liveArtScale,
                                accent = accent,
                                field = field,
                                sharedModifier = artSharedModifier,
                                onTap = {
                                    echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                    onTogglePlayPause()
                                }
                            )
                        }

                        NowPlayingSwipePreviewPill(
                            state = artSwipeState,
                            playbackState = playbackState,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 10.dp)
                        )
                    }
                }
            }
        }

        // ========== HEADLINE ==========
        EditorialHeadline(
            song = song,
            accent = accent,
            showArtistName = showArtistName,
            modifier = Modifier
                .fillMaxWidth()
                .horizontalSwipeToSkip(
                    state = artSwipeState,
                    reducedMotion = reducedMotion,
                    enabled = !showLyrics && !isScrubbing,
                    onSkipNext = onSkipNext,
                    onSkipPrevious = onSkipPrevious
                )
                .graphicsLayer {
                    translationX = artSwipeState.offsetX.value * 0.28f
                }
        )

        Spacer(Modifier.height(16.dp))

        // ========== ASYMMETRIC BENTO CONTROL CLUSTER ==========
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            // Row 1: PLAY / PAUSE word pill + Next
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EditorialWordPill(
                    isPlaying = playbackState.isPlaying,
                    onClick = {
                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                        onTogglePlayPause()
                    },
                    accent = accent,
                    field = field,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("now_playing_play_pause")
                )

                EditorialCircleButton(
                    onClick = {
                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                        onSkipNext()
                    },
                    accent = accent,
                    field = field,
                    size = 80.dp,
                    modifier = Modifier.testTag("now_playing_next")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next track",
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Row 2: Previous + wavy-played / flat-remaining scrubber
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                EditorialCircleButton(
                    onClick = {
                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                        onSkipPrevious()
                    },
                    accent = accent,
                    field = field,
                    size = 80.dp,
                    modifier = Modifier.testTag("now_playing_previous")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous track",
                        modifier = Modifier.size(34.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    EditorialWavyScrubber(
                        progress = seekFraction,
                        isPlaying = playbackState.isPlaying,
                        isScrubbing = isScrubbing,
                        playbackSpeed = playbackState.playbackSpeed,
                        activeColor = accent,
                        trackColor = accent.copy(alpha = 0.35f),
                        onScrubStart = { f ->
                            isScrubbing = true
                            scrubFraction = f
                            onScrubStateChange(true)
                        },
                        onScrubMove = { f -> scrubFraction = f },
                        onScrubEnd = { f ->
                            isScrubbing = false
                            onScrubStateChange(false)
                            onSeekTo((f * duration).toLong())
                        },
                        modifier = Modifier.testTag("now_playing_squiggly_bar")
                    )

                    if (showSeekTimes) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = formatDuration(displayPosMs),
                                style = MaterialTheme.typography.labelMedium,
                                color = accent.copy(alpha = 0.8f)
                            )
                            Text(
                                text = if (showRemainingTime) {
                                    formatRemainingDuration(displayPosMs, duration)
                                } else {
                                    formatDuration(duration)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = accent.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ========== 4 TWO-TONE TOGGLE CHIPS: Favorite, Shuffle, Repeat, Lyrics ==========
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                if (showFavoriteButton) {
                    EditorialChip(
                        checked = favoriteSong,
                        onClick = {
                            echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onToggleFavorite()
                        },
                        accent = accent,
                        field = field,
                        modifier = Modifier.testTag("now_playing_favorite")
                    ) {
                        Icon(
                            imageVector = if (favoriteSong) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (favoriteSong) "Remove from favorites" else "Add to favorites",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                EditorialChip(
                    checked = playbackState.shuffleEnabled,
                    onClick = {
                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                        onToggleShuffle()
                    },
                    accent = accent,
                    field = field,
                    modifier = Modifier.testTag("now_playing_shuffle")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "Toggle shuffle",
                        modifier = Modifier.size(20.dp)
                    )
                }

                EditorialChip(
                    checked = playbackState.repeatMode != RepeatMode.OFF,
                    onClick = {
                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                        onCycleRepeat()
                    },
                    accent = accent,
                    field = field,
                    modifier = Modifier.testTag("now_playing_repeat")
                ) {
                    Icon(
                        imageVector = if (playbackState.repeatMode == RepeatMode.ONE) {
                            Icons.Rounded.RepeatOne
                        } else {
                            Icons.Rounded.Repeat
                        },
                        contentDescription = "Cycle repeat mode",
                        modifier = Modifier.size(20.dp)
                    )
                }

                EditorialChip(
                    checked = showLyrics,
                    onClick = onToggleLyrics,
                    accent = accent,
                    field = field,
                    modifier = Modifier.testTag("editorial_lyrics_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lyrics,
                        contentDescription = "Toggle lyrics",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EditorialDieCutArt(
    song: SongEntity,
    isPlaying: Boolean,
    playPauseArtZoom: Boolean,
    liveArtScale: Float,
    accent: Color,
    field: Color,
    sharedModifier: Modifier,
    onTap: () -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    val dieCuts = remember {
        listOf(
            MaterialShapes.Flower,
            MaterialShapes.Clover4Leaf,
            MaterialShapes.Puffy,
            MaterialShapes.Cookie12Sided,
            MaterialShapes.SoftBurst
        )
    }
    val targetPolygon = remember(song.id) {
        dieCuts[abs(song.id.hashCode()) % dieCuts.size]
    }

    var morphFrom by remember { mutableStateOf(targetPolygon) }
    var morphTo by remember { mutableStateOf(targetPolygon) }
    val morphProgress = remember { Animatable(1f) }
    LaunchedEffect(targetPolygon, reducedMotion) {
        if (targetPolygon !== morphTo) {
            if (reducedMotion) {
                morphFrom = targetPolygon
                morphTo = targetPolygon
                morphProgress.snapTo(1f)
            } else {
                morphFrom = morphTo
                morphTo = targetPolygon
                morphProgress.snapTo(0f)
                morphProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
            }
        }
    }
    val morph = remember(morphFrom, morphTo) { Morph(morphFrom, morphTo) }
    val dieCutShape = remember(morph, morphProgress.value) {
        EditorialMorphShape(morph, morphProgress.value)
    }

    val artScale by animateFloatAsState(
        targetValue = if (!playPauseArtZoom || isPlaying) 1f else 0.94f,
        animationSpec = if (reducedMotion) {
            tween(0)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        },
        label = "editorialArtScale"
    )

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (maxWidth < 50.dp || maxHeight < 50.dp) return@BoxWithConstraints
        val sizeFactor = (0.90f * liveArtScale.coerceIn(0.55f, 1.30f)).coerceIn(0.50f, 0.96f)
        val artSize = minOf(maxWidth, maxHeight) * sizeFactor

        Box(
            modifier = Modifier
                .size(artSize)
                .graphicsLayer {
                    scaleX = artScale
                    scaleY = artScale
                }
                .then(sharedModifier)
                .clip(dieCutShape)
                .background(accent)
                .clickable(onClick = onTap)
                .testTag("editorial_die_cut_artwork"),
            contentAlignment = Alignment.Center
        ) {
            if (!song.effectiveArtUri.isNullOrBlank()) {
                AlbumArtwork(
                    artUri = song.effectiveArtUri,
                    contentDescription = "Album cover for ${song.title}",
                    shape = dieCutShape,
                    iconSize = artSize * 0.28f,
                    decodeSizePx = 1024,
                    allowAnimation = true,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = field,
                    modifier = Modifier.size(artSize * 0.3f)
                )
            }
        }
    }
}

@Composable
private fun EditorialHeadline(
    song: SongEntity,
    accent: Color,
    showArtistName: Boolean,
    modifier: Modifier = Modifier
) {
    val title = song.title.ifBlank { "Untitled" }
    val headlineStyle = when {
        title.length <= 12 -> MaterialTheme.typography.displayLarge
        title.length <= 24 -> MaterialTheme.typography.displayMedium
        else -> MaterialTheme.typography.displaySmall
    }
    Column(modifier = modifier.padding(horizontal = 24.dp)) {
        Text(
            text = title,
            style = headlineStyle.copy(
                fontFamily = PlayfairDisplayFontFamily,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Bold
            ),
            color = accent,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("editorial_song_title")
        )
        if (showArtistName) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = song.artist.ifBlank { "Unknown Artist" }.uppercase(),
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
                color = accent.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("editorial_song_artist")
            )
        }
    }
}

@Composable
private fun EditorialWordPill(
    isPlaying: Boolean,
    onClick: () -> Unit,
    accent: Color,
    field: Color,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = accent,
        contentColor = field
    ) {
        Box(contentAlignment = Alignment.Center) {
            AnimatedContent(
                targetState = isPlaying,
                transitionSpec = {
                    fadeIn(ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion)) togetherWith
                        fadeOut(ExpressiveMotion.snappyTween(120, reducedMotion = reducedMotion))
                },
                label = "editorialPlayWord"
            ) { playing ->
                val wordStyle = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 3.sp
                )
                Text(
                    text = if (playing) "PAUSE" else "PLAY",
                    style = wordStyle,
                    maxLines = 1,
                    softWrap = false,
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = 12.sp,
                        maxFontSize = wordStyle.fontSize,
                        stepSize = 1.sp
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun EditorialCircleButton(
    onClick: () -> Unit,
    accent: Color,
    field: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    FilledIconButton(
        onClick = onClick,
        shape = CircleShape,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = accent,
            contentColor = field
        ),
        modifier = modifier.size(size)
    ) {
        content()
    }
}

@Composable
private fun EditorialChip(
    checked: Boolean,
    onClick: () -> Unit,
    accent: Color,
    field: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (checked) accent else Color.Transparent,
        contentColor = if (checked) field else accent,
        modifier = modifier.size(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

/**
 * Flat two-tone wavy-played / flat-remaining scrubber whose wave settles flat when paused or scrubbing.
 */
@Composable
private fun EditorialWavyScrubber(
    progress: Float,
    isPlaying: Boolean,
    isScrubbing: Boolean,
    playbackSpeed: Float,
    activeColor: Color,
    trackColor: Color,
    onScrubStart: (Float) -> Unit,
    onScrubMove: (Float) -> Unit,
    onScrubEnd: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val ampFactor by animateFloatAsState(
        targetValue = if (isPlaying && !isScrubbing) 1f else 0f,
        animationSpec = ExpressiveMotion.snappyTween(220, reducedMotion = reducedMotion),
        label = "editorialWaveAmp"
    )
    val thumbWidthDp by animateDpAsState(
        targetValue = if (isScrubbing) 3.dp else 4.dp,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "editorialThumbWidth"
    )
    val thumbHeightDp by animateDpAsState(
        targetValue = if (isScrubbing) 22.dp else 18.dp,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "editorialThumbHeight"
    )
    val phase = if (isPlaying && !isScrubbing && !reducedMotion) {
        val transition = rememberInfiniteTransition(label = "editorialWavePhase")
        val periodMs = (1600f / playbackSpeed.coerceIn(0.5f, 2f)).roundToInt().coerceAtLeast(600)
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = periodMs, easing = LinearEasing),
                repeatMode = AnimRepeatMode.Restart
            ),
            label = "editorialWavePhaseVal"
        ).value
    } else 0f

    val path = remember { Path() }
    var lastFraction by remember { mutableFloatStateOf(progress.coerceIn(0f, 1f)) }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val f = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    lastFraction = f
                    onScrubStart(f)
                    onScrubEnd(f)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val f = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        lastFraction = f
                        onScrubStart(f)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val f = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        lastFraction = f
                        onScrubMove(f)
                    },
                    onDragEnd = { onScrubEnd(lastFraction) },
                    onDragCancel = { onScrubEnd(lastFraction) }
                )
            }
    ) {
        val strokePx = 4.dp.toPx()
        val thumbWidthPx = thumbWidthDp.toPx()
        val thumbHeightPx = thumbHeightDp.toPx()
        val thumbGapPx = 4.dp.toPx()
        val halfGap = thumbWidthPx / 2f + thumbGapPx
        val x0 = maxOf(strokePx / 2f, 2.dp.toPx())
        val x1 = (size.width - maxOf(strokePx / 2f, 2.dp.toPx())).coerceAtLeast(x0 + 1f)
        val cy = size.height / 2f
        val p = progress.coerceIn(0f, 1f)
        val hx = x0 + (x1 - x0) * p

        // Flat remaining track
        val trackStart = (hx + halfGap).coerceAtMost(x1)
        if (x1 - trackStart > 0.5f) {
            drawLine(
                color = trackColor,
                start = Offset(trackStart, cy),
                end = Offset(x1, cy),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )
        }

        // Wavy played portion (settles flat on pause/scrub)
        val waveEnd = hx - halfGap
        if (waveEnd > x0) {
            val ramp = when {
                p < 0.08f -> p / 0.08f
                else -> 1f
            }.coerceIn(0f, 1f)
            val ampPx = 3.5.dp.toPx() * ampFactor * ramp
            if (ampPx < 0.25f) {
                drawLine(
                    color = activeColor,
                    start = Offset(x0, cy),
                    end = Offset(waveEnd, cy),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round
                )
            } else {
                val wavelengthPx = 34.dp.toPx()
                val k = (2f * PI).toFloat() / wavelengthPx
                val stepPx = 1.5.dp.toPx()
                path.reset()
                path.moveTo(x0, cy + ampPx * sin(x0 * k + phase))
                var x = x0 + stepPx
                while (x < waveEnd) {
                    path.lineTo(x, cy + ampPx * sin(x * k + phase))
                    x += stepPx
                }
                path.lineTo(waveEnd, cy + ampPx * sin(waveEnd * k + phase))
                drawPath(
                    path = path,
                    color = activeColor,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }

        // Always-visible vertical pill thumb
        drawRoundRect(
            color = activeColor,
            topLeft = Offset(hx - thumbWidthPx / 2f, cy - thumbHeightPx / 2f),
            size = Size(thumbWidthPx, thumbHeightPx),
            cornerRadius = CornerRadius(thumbWidthPx / 2f, thumbWidthPx / 2f)
        )
    }
}

@Composable
private fun EditorialLyricsStage(
    song: SongEntity,
    lyricsState: LyricsUiState,
    playbackPositionMs: Long,
    lyricsOffsetMs: Long,
    lyricsTextScale: Float,
    romanizationEnabled: Boolean,
    accent: Color,
    onSeekTo: (Long) -> Unit,
    onRetryFetch: () -> Unit,
    onOpenFullEditor: () -> Unit
) {
    val content = lyricsState.lyricsContent
    val matchesSong = hasMatchingLyricsForSong(
        lyricsContent = content,
        queryTitle = lyricsState.queryTitle,
        songTitle = song.title,
        lyricsSongId = lyricsState.songId,
        songId = song.id
    )
    val syncedLines = if (matchesSong) content?.syncedLines.orEmpty() else emptyList()
    val plainLines = remember(content, matchesSong) {
        if (matchesSong) {
            content?.plainLyrics.orEmpty().lines().map { it.trim() }.filter { it.isNotEmpty() }
        } else emptyList()
    }

    if (lyricsState.isFetching && syncedLines.isEmpty() && plainLines.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("editorial_lyrics_stage"),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = accent, modifier = Modifier.size(32.dp))
        }
        return
    }

    if (syncedLines.isEmpty() && plainLines.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
                .testTag("editorial_lyrics_stage"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = lyricsState.errorMessage ?: "No lyrics found",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onRetryFetch) {
                    Text("Retry", color = accent, fontWeight = FontWeight.SemiBold)
                }
                TextButton(onClick = onOpenFullEditor) {
                    Text("Search / Edit", color = accent.copy(alpha = 0.72f))
                }
            }
        }
        return
    }

    val adjustedPos = (playbackPositionMs + lyricsOffsetMs).coerceAtLeast(0L)
    val activeIdx = remember(syncedLines, adjustedPos) {
        if (syncedLines.isNotEmpty()) findActiveSyncedLineIndex(syncedLines, adjustedPos) else -1
    }
    val listState = rememberLazyListState()
    var lastManualScrollMs by remember { mutableLongStateOf(0L) }
    val scrollNested = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) lastManualScrollMs = System.currentTimeMillis()
                return Offset.Zero
            }
        }
    }

    val reducedMotion = rememberReducedMotion()
    LaunchedEffect(activeIdx) {
        if (activeIdx >= 0 && System.currentTimeMillis() - lastManualScrollMs > 3_000L) {
            listState.smoothScrollToLyricIndex(
                index = activeIdx,
                reducedMotion = reducedMotion,
                focusFraction = 0.30f
            )
        }
    }

    val safeScale = lyricsTextScale.coerceIn(0.85f, 1.35f)
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .lyricsEdgeFadeMask(topFade = 0.06f, bottomFade = 0.14f)
            .nestedScroll(scrollNested)
            .testTag("editorial_lyrics_stage")
    ) {
        if (syncedLines.isNotEmpty()) {
            itemsIndexed(syncedLines) { idx, line ->
                val isActive = idx == activeIdx
                val distance = if (activeIdx >= 0) kotlin.math.abs(idx - activeIdx) else 0
                val targetAlpha = if (activeIdx < 0) 0.72f else LINE_FALLOFF_ALPHA_PHONE.getOrElse(distance) { 0.28f }
                val lineAlpha by animateFloatAsState(
                    targetValue = targetAlpha,
                    animationSpec = tween(if (reducedMotion) 0 else 300, easing = SHIFT_LYRIC_EASING),
                    label = "editorialLyricAlpha"
                )
                val lineScale by animateFloatAsState(
                    targetValue = if (isActive) 1.02f else 0.96f,
                    animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.78f, stiffness = 340f),
                    label = "editorialLyricScale"
                )
                val romanized = remember(line.text, romanizationEnabled) {
                    if (romanizationEnabled) LyricsRomanizer.romanizeOrNull(line.text) else null
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem()
                        .graphicsLayer {
                            alpha = lineAlpha
                            scaleX = lineScale
                            scaleY = lineScale
                            transformOrigin = TransformOrigin(0f, 0.5f)
                        }
                        .clickable { onSeekTo((line.timeMs - lyricsOffsetMs).coerceAtLeast(0L)) }
                        .padding(vertical = 2.dp)
                ) {
                    Text(
                        text = line.text,
                        fontSize = (22f * safeScale).sp,
                        lineHeight = (29f * safeScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    if (!romanized.isNullOrBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = romanized,
                            fontSize = (13f * safeScale).sp,
                            color = accent.copy(alpha = 0.72f)
                        )
                    }
                }
            }
        } else {
            itemsIndexed(plainLines) { _, line ->
                Text(
                    text = line,
                    fontSize = (20f * safeScale).sp,
                    lineHeight = (27f * safeScale).sp,
                    fontWeight = FontWeight.Bold,
                    color = accent.copy(alpha = 0.88f),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun EditorialQueueView(
    queue: List<SongEntity>,
    currentIndex: Int,
    field: Color,
    accent: Color,
    onCollapse: () -> Unit,
    onBackToPlayer: () -> Unit,
    onSelectIndex: (Int) -> Unit
) {
    val listState = rememberLazyListState()
    LaunchedEffect(currentIndex, queue.size) {
        if (currentIndex in queue.indices) {
            listState.scrollToItem(index = (currentIndex - 2).coerceAtLeast(0))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .widthIn(max = 560.dp)
            .testTag("editorial_queue_stage")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EditorialCircleButton(
                onClick = onCollapse,
                accent = accent,
                field = field,
                size = 48.dp,
                modifier = Modifier.testTag("editorial_queue_collapse")
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Collapse player",
                    modifier = Modifier.size(26.dp)
                )
            }

            Text(
                text = "Up Next",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = PlayfairDisplayFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Bold
                ),
                color = accent
            )

            EditorialCircleButton(
                onClick = onBackToPlayer,
                accent = accent,
                field = field,
                size = 48.dp,
                modifier = Modifier.testTag("editorial_queue_back_to_player")
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = "Now Playing",
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        if (queue.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Queue is empty",
                    style = MaterialTheme.typography.titleMedium,
                    color = accent.copy(alpha = 0.7f)
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(queue, key = { idx, item -> "${idx}_${item.id}" }) { idx, item ->
                    val isCurrent = idx == currentIndex
                    Surface(
                        onClick = { onSelectIndex(idx) },
                        shape = RoundedCornerShape(24.dp),
                        color = if (isCurrent) accent else field,
                        contentColor = if (isCurrent) field else accent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editorial_queue_item_$idx")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isCurrent) field.copy(alpha = 0.18f) else accent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                AlbumArtwork(
                                    artUri = item.effectiveArtUri,
                                    contentDescription = null,
                                    shape = RoundedCornerShape(12.dp),
                                    iconSize = 20.dp,
                                    decodeSizePx = 160,
                                    allowAnimation = false,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.graphicsLayer { alpha = 0.78f }
                                )
                            }
                            Text(
                                text = formatDuration(item.durationMs),
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.graphicsLayer { alpha = 0.78f }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Shape backed by a graphics-shapes [Morph] scaled to fill the composable bounds.
 */
private class EditorialMorphShape(
    private val morph: Morph,
    private val progress: Float
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = morph.toPath(progress).asComposePath()
        val bounds = morph.calculateBounds()
        val boundsWidth = (bounds[2] - bounds[0]).coerceAtLeast(0.001f)
        val boundsHeight = (bounds[3] - bounds[1]).coerceAtLeast(0.001f)
        val matrix = Matrix().apply {
            scale(size.width / boundsWidth, size.height / boundsHeight)
            translate(-bounds[0], -bounds[1])
        }
        path.transform(matrix)
        return Outline.Generic(path)
    }
}
