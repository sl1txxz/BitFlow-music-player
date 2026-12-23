/*
 * Extera Player Screen for EchoX.
 *
 * Adapted & rewritten idiomatically in Kotlin + Jetpack Compose from:
 * exteraGram for Android (https://github.com/exteraSquad/exteraGram)
 * Copyright @exteraGram, 2022-2026
 * Licensed under the GNU GPL v. 3 or later.
 */

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SongEntity
import com.example.data.lyrics.LyricsRomanizer
import com.example.data.model.RepeatMode
import com.example.data.preferences.NowPlayingBackdropStyle
import com.example.data.preferences.NowPlayingButtonOrder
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
import com.example.ui.theme.rememberReducedMotion
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class ExteraPlayerMode { COVER, LYRICS, QUEUE }

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun ExteraNowPlayingContent(
    song: SongEntity,
    playbackState: PlaybackUiState,
    favoriteSong: Boolean,
    lyricsState: LyricsUiState,
    albumArtPalette: AlbumArtPalette?,
    isDarkTheme: Boolean,
    backdropStyle: NowPlayingBackdropStyle,
    showAmbientGlow: Boolean,
    artCornerRadiusDp: Float,
    showArtShadow: Boolean,
    playPauseArtZoom: Boolean,
    showArtistName: Boolean,
    showAlbumName: Boolean,
    showFavoriteButton: Boolean,
    showSeekTimes: Boolean,
    showRemainingTime: Boolean,
    showLyricsPreview: Boolean = true,
    lyricsTextScale: Float,
    controlScale: Float,
    buttonOrder: NowPlayingButtonOrder,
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
    onSelectQueueIndex: (Int) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onPitchChange: (Float) -> Unit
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
        val base = buildExteraPlayerPalette(
            extractedSeedAndGlow = extractedSeedGlow,
            albumArtPalette = albumArtPalette,
            fallbackScheme = fallbackScheme,
            isDark = isDarkTheme,
            accentMode = accentMode
        )
        if (backdropStyle == NowPlayingBackdropStyle.PURE_BLACK) base.copy(background = Color.Black) else base
    }
    val animBg by animateColorAsState(rawPalette.background, ExpressiveMotion.snappyTween(280, reducedMotion = reducedMotion), label = "extBg")
    val animAccent by animateColorAsState(rawPalette.accent, ExpressiveMotion.snappyTween(260, reducedMotion = reducedMotion), label = "extAccent")
    val animOnAccent by animateColorAsState(rawPalette.onAccent, ExpressiveMotion.snappyTween(260, reducedMotion = reducedMotion), label = "extOnAccent")
    val palette = rawPalette.copy(background = animBg, accent = animAccent, onAccent = animOnAccent)

    var mode by rememberSaveable { mutableStateOf(ExteraPlayerMode.COVER) }
    var speedPopupVisible by remember { mutableStateOf(false) }
    var changePitchEnabled by rememberSaveable {
        mutableStateOf(abs(playbackState.playbackPitch - playbackState.playbackSpeed) < 0.03f && playbackState.playbackSpeed != 1.0f)
    }
    var holdText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(mode, showLyricsPreview, song.id) {
        onSubPaneOpenChange(mode != ExteraPlayerMode.COVER)
        if (mode == ExteraPlayerMode.LYRICS || showLyricsPreview) onPrepareLyrics()
    }
    DisposableEffect(Unit) {
        onDispose {
            onSubPaneOpenChange(false)
            onScrubStateChange(false)
        }
    }

    BackHandler(enabled = mode != ExteraPlayerMode.COVER || speedPopupVisible) {
        when {
            speedPopupVisible -> speedPopupVisible = false
            mode != ExteraPlayerMode.COVER -> mode = ExteraPlayerMode.COVER
        }
    }

    val compactMode = mode != ExteraPlayerMode.COVER
    val compactProgress by animateFloatAsState(
        targetValue = if (compactMode) 1f else 0f,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            spring(dampingRatio = 0.86f, stiffness = 420f)
        },
        label = "exteraCompactProgress"
    )
    val lyricsAlpha by animateFloatAsState(
        targetValue = if (mode == ExteraPlayerMode.LYRICS) 1f else 0f,
        animationSpec = ExpressiveMotion.snappyTween(200, reducedMotion = reducedMotion),
        label = "exteraLyricsAlpha"
    )
    val queueAlpha by animateFloatAsState(
        targetValue = if (mode == ExteraPlayerMode.QUEUE) 1f else 0f,
        animationSpec = ExpressiveMotion.snappyTween(200, reducedMotion = reducedMotion),
        label = "exteraQueueAlpha"
    )

    val liveProgress = rememberLivePlaybackProgress(playbackState)
    val duration = liveProgress.durationMs.coerceAtLeast(1L)
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember { mutableFloatStateOf(0f) }
    val seekFraction = if (isScrubbing) scrubFraction else (liveProgress.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    val displayPosMs = if (isScrubbing) (scrubFraction * duration).toLong() else liveProgress.positionMs

    val isArtShared = sharedTransitionScope != null && animatedVisibilityScope != null && mode == ExteraPlayerMode.COVER
    val artSharedModifier = if (isArtShared) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                sharedContentState = rememberSharedContentState(key = "mini_to_now_playing_art_${song.id}"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = ExpressiveMotion.miniPlayerBoundsTransform(reducedMotion)
            )
        }
    } else Modifier

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("extera_now_playing_screen")
    ) {
        if (!useCustomBgInNowPlaying && backdropStyle != NowPlayingBackdropStyle.ART_BLUR) {
            ExteraRhythmBackdrop(
                palette = palette,
                isPlaying = playbackState.isPlaying,
                showAmbientGlow = showAmbientGlow && backdropStyle != NowPlayingBackdropStyle.PURE_BLACK,
                compactProgress = compactProgress
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Header (`56.dp`): Chevron Down + Album/Now Playing + "Track X of N" + MoreVert
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onCollapse,
                    modifier = Modifier.testTag("now_playing_collapse")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Collapse player",
                        tint = palette.icon,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val headerTitle = if (showAlbumName && song.album.isNotBlank()) {
                        song.album
                    } else {
                        song.album.ifBlank { "Now Playing" }
                    }
                    Text(
                        text = headerTitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("extera_header_title")
                    )
                    val total = playbackState.queue.size.coerceAtLeast(1)
                    val currentPos = (playbackState.currentIndex + 1).coerceIn(1, total)
                    Text(
                        text = "Track $currentPos of $total",
                        fontSize = 13.sp,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("extera_track_counter")
                    )
                }

                Box {
                    IconButton(
                        onClick = onOpenMoreMenu,
                        modifier = Modifier.testTag("now_playing_more_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Audio & player options",
                            tint = palette.icon,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    moreDropdownContent()
                }
            }

            // 2 + 3. Upper Stage (Big Cover <-> Lyrics/Queue + Morphing Compact Thumbnail + Title Row)
            val localDensity = LocalDensity.current
            val artSwipeState = rememberHorizontalSwipeSkipState()
            val playScale by animateFloatAsState(
                targetValue = if (!playPauseArtZoom || playbackState.isPlaying) 1f else 0.94f,
                animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
                label = "exteraCoverScale"
            )
            val artCorner by animateDpAsState(
                targetValue = artCornerRadiusDp.coerceIn(0f, 48f).dp,
                animationSpec = ExpressiveMotion.snappySpatialSpec(reducedMotion),
                label = "exteraArtCorner"
            )
            var stageWidthPx by remember { mutableFloatStateOf(0f) }
            var stageHeightPx by remember { mutableFloatStateOf(0f) }
            var row3TopPx by remember { mutableFloatStateOf(-1f) }
            var row3HeightPx by remember { mutableFloatStateOf(0f) }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Stage 2: Swipe area for Cover mode + Lyrics / Queue panels
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .onSizeChanged {
                                stageWidthPx = it.width.toFloat()
                                stageHeightPx = it.height.toFloat()
                            }
                            .then(
                                if (mode == ExteraPlayerMode.COVER) {
                                    Modifier.horizontalSwipeToSkip(
                                        state = artSwipeState,
                                        reducedMotion = reducedMotion,
                                        enabled = !isScrubbing,
                                        onSkipNext = onSkipNext,
                                        onSkipPrevious = onSkipPrevious
                                    )
                                } else Modifier
                            )
                    ) {
                        val m = compactProgress.coerceIn(0f, 1f)
                        val smoothM = m * m * (3f - 2f * m)
                        val stageShiftPx = with(localDensity) { 16.dp.toPx() }

                        val showLyricsLayer = mode == ExteraPlayerMode.LYRICS || (lyricsAlpha * smoothM) > 0.02f
                        if (showLyricsLayer) {
                            val effectiveAlpha = (lyricsAlpha * smoothM).coerceIn(0f, 1f)
                            val layerScale = 0.94f + (0.06f * lyricsAlpha)
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        alpha = effectiveAlpha
                                        scaleX = layerScale
                                        scaleY = layerScale
                                        translationY = (1f - lyricsAlpha) * stageShiftPx
                                    }
                            ) {
                                ExteraLyricsStage(
                                    song = song,
                                    lyricsState = lyricsState,
                                    playbackPositionMs = liveProgress.positionMs,
                                    lyricsOffsetMs = lyricsOffsetMs,
                                    lyricsTextScale = lyricsTextScale,
                                    romanizationEnabled = lyricsRomanizationEnabled,
                                    palette = palette,
                                    onSeekTo = onSeekTo,
                                    onRetryFetch = onPrepareLyrics,
                                    onOpenFullEditor = onOpenFullLyricsEditor
                                )
                            }
                        }

                        val showQueueLayer = mode == ExteraPlayerMode.QUEUE || (queueAlpha * smoothM) > 0.02f
                        if (showQueueLayer) {
                            val effectiveAlpha = (queueAlpha * smoothM).coerceIn(0f, 1f)
                            val layerScale = 0.94f + (0.06f * queueAlpha)
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        alpha = effectiveAlpha
                                        scaleX = layerScale
                                        scaleY = layerScale
                                        translationY = (1f - queueAlpha) * stageShiftPx
                                    }
                            ) {
                                ExteraQueueStage(
                                    queue = playbackState.queue,
                                    currentIndex = playbackState.currentIndex,
                                    palette = palette,
                                    onSelectIndex = { idx ->
                                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                        onSelectQueueIndex(idx)
                                    }
                                )
                            }
                        }

                        if (mode == ExteraPlayerMode.COVER) {
                            NowPlayingSwipePreviewPill(
                                state = artSwipeState,
                                playbackState = playbackState,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 12.dp)
                            )
                        }
                    }

                    // Row 3: Title + Artist + Heart Row (reserves 50dp compact cover slot smoothly as compactProgress -> 1f)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { coords ->
                                row3TopPx = coords.positionInParent().y
                                row3HeightPx = coords.size.height.toFloat()
                            }
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val slotWidth = 62.dp * compactProgress.coerceIn(0f, 1f)
                        if (slotWidth > 0.5.dp) {
                            Spacer(Modifier.width(slotWidth))
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = song.title,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("extera_song_title")
                            )
                            if (showArtistName) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = song.artist,
                                    fontSize = 15.sp,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("extera_song_artist")
                                )
                            }
                        }

                        if (showFavoriteButton) {
                            IconButton(
                                onClick = onToggleFavorite,
                                modifier = Modifier.testTag("now_playing_favorite")
                            ) {
                                Icon(
                                    imageVector = if (favoriteSong) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = if (favoriteSong) "Remove from favorites" else "Add to favorites",
                                    tint = if (favoriteSong) palette.accent else palette.icon,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }

                // Single continuous morphing album artwork zooming between Big Cover <-> 50dp Row-3 thumbnail
                if (stageWidthPx > 0f && stageHeightPx > 0f) {
                    val sideFraction = (0.86f * liveArtScale.coerceIn(0.55f, 1.30f)).coerceIn(0.48f, 0.95f)
                    val minBigPx = with(localDensity) { 120.dp.toPx() }
                    val bigSidePx = minOf(stageWidthPx * sideFraction, stageHeightPx * 0.90f).coerceAtLeast(minBigPx)
                    val bigLeftPx = (stageWidthPx - bigSidePx) / 2f
                    val bigTopPx = (stageHeightPx - bigSidePx) / 2f

                    val compactSizePx = with(localDensity) { 50.dp.toPx() }
                    val compactLeftPx = with(localDensity) { 20.dp.toPx() }
                    val resolvedRow3Top = if (row3TopPx >= 0f) row3TopPx else stageHeightPx
                    val resolvedRow3Height = if (row3HeightPx > 0f) row3HeightPx else with(localDensity) { 70.dp.toPx() }
                    val compactTopPx = resolvedRow3Top + (resolvedRow3Height - compactSizePx) / 2f

                    val m = compactProgress.coerceIn(0f, 1f)
                    val currentLeftPx = exteraLerp(bigLeftPx, compactLeftPx, m)
                    val currentTopPx = exteraLerp(bigTopPx, compactTopPx, m)
                    val currentSizePx = exteraLerp(bigSidePx, compactSizePx, m).coerceAtLeast(compactSizePx)
                    val currentSizeDp = with(localDensity) { currentSizePx.toDp() }
                    val currentCornerDp = exteraLerp(artCorner.value, 14f, m).dp
                    val currentShape = RoundedCornerShape(currentCornerDp)
                    val currentPlayScale = exteraLerp(playScale, 1f, m)
                    val currentShadowDp = if (showArtShadow && currentCornerDp > 0.dp) {
                        exteraLerp(if (playbackState.isPlaying) 18f else 8f, 2f, m).dp
                    } else 0.dp

                    Box(
                        modifier = Modifier
                            .offset { IntOffset(currentLeftPx.roundToInt(), currentTopPx.roundToInt()) }
                            .size(currentSizeDp)
                            .graphicsLayer {
                                val swipe = artSwipeState.offsetX.value * (1f - m)
                                val frac = (swipe / artSwipeState.maxOffsetPx).coerceIn(-1f, 1f)
                                translationX = swipe * 0.8f
                                rotationY = frac * 10f * (1f - m)
                                cameraDistance = 12f * density
                                val s = currentPlayScale * (1f - abs(frac) * 0.04f)
                                scaleX = s
                                scaleY = s
                            }
                            .then(artSharedModifier)
                            .then(
                                if (!compactMode) {
                                    Modifier.pinchToResizeArtwork(
                                        currentScale = { liveArtScale },
                                        onScaleChange = onLiveArtScaleChange,
                                        onScaleCommit = onAlbumArtScaleCommit
                                    )
                                } else Modifier
                            )
                            .then(
                                if (currentShadowDp > 0.dp) {
                                    Modifier.shadow(elevation = currentShadowDp, shape = currentShape)
                                } else Modifier
                            )
                            .clip(currentShape)
                            .then(
                                if (compactMode) {
                                    Modifier.clickable { mode = ExteraPlayerMode.COVER }
                                } else Modifier
                            )
                            .testTag(if (compactMode) "extera_compact_cover" else "extera_cover_artwork")
                    ) {
                        AlbumArtwork(
                            artUri = song.effectiveArtUri,
                            contentDescription = if (compactMode) {
                                "Return to cover art for ${song.title}"
                            } else {
                                "Album cover for ${song.title}"
                            },
                            shape = currentShape,
                            iconSize = exteraLerp(72f, 24f, m).dp,
                            decodeSizePx = 1024,
                            allowAnimation = true,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            // 3b. Inline Live Lyrics Preview Strip (smoothly reveals in Cover mode when enabled)
            AnimatedVisibility(
                visible = showLyricsPreview && !compactMode,
                enter = fadeIn(ExpressiveMotion.snappyTween(220, reducedMotion = reducedMotion)) +
                    expandVertically(ExpressiveMotion.snappySpatialSpec(reducedMotion)),
                exit = fadeOut(ExpressiveMotion.snappyTween(160, reducedMotion = reducedMotion)) +
                    shrinkVertically(ExpressiveMotion.snappySpatialSpec(reducedMotion))
            ) {
                ExteraLyricsPreviewStrip(
                    song = song,
                    lyricsState = lyricsState,
                    positionMs = liveProgress.positionMs,
                    lyricsOffsetMs = lyricsOffsetMs,
                    isPlaying = playbackState.isPlaying,
                    palette = palette,
                    onClick = {
                        echoXHaptics.perform(EchoXHapticAction.TAB_SWITCH)
                        onPrepareLyrics()
                        mode = ExteraPlayerMode.LYRICS
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 8.dp)
                )
            }

            // 4. Wavy Seek Bar & Time Labels
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                ExteraWavySeekBar(
                    progress = seekFraction,
                    isPlaying = playbackState.isPlaying,
                    isScrubbing = isScrubbing,
                    playbackSpeed = playbackState.playbackSpeed,
                    durationMs = duration,
                    waveColor = palette.wave,
                    trackColor = palette.track,
                    bubbleColor = palette.accent,
                    bubbleTextColor = palette.onAccent,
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(y = (-6).dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatDuration(displayPosMs),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.textSecondary
                        )
                        Text(
                            text = if (showRemainingTime) {
                                formatRemainingDuration(displayPosMs, duration)
                            } else {
                                formatDuration(duration)
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.textSecondary
                        )
                    }
                }
            }

            // 5. Transport Controls Row (Shuffle + Prev/PlayPause/Next + Repeat) + Hold Badge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = holdText != null,
                    enter = fadeIn(ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion)),
                    exit = fadeOut(ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion)),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = (-28).dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = palette.surfaceContainer,
                        border = BorderStroke(1.dp, palette.divider)
                    ) {
                        Text(
                            text = holdText.orEmpty(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onToggleShuffle,
                        modifier = Modifier.testTag("now_playing_shuffle")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "Toggle shuffle",
                            tint = if (playbackState.shuffleEnabled) palette.accent else palette.icon.copy(alpha = 0.72f),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    ExteraControlsRow(
                        isPlaying = playbackState.isPlaying,
                        buttonOrder = buttonOrder,
                        tonalColor = palette.surfaceContainer,
                        onTonalColor = palette.text,
                        accentColor = palette.accent,
                        onAccentColor = palette.onAccent,
                        controlScale = controlScale,
                        onSkipPrevious = onSkipPrevious,
                        onTogglePlayPause = onTogglePlayPause,
                        onSkipNext = onSkipNext,
                        onHoldDirection = { dir, start, mult ->
                            if (start) {
                                holdText = if (dir < 0) "-${mult.roundToInt()}x" else "+${mult.roundToInt()}x"
                                val jumpMs = (dir * mult * 2500f).toLong()
                                val target = (liveProgress.positionMs + jumpMs).coerceIn(0L, duration - 100L)
                                onSeekTo(target)
                            } else {
                                holdText = null
                            }
                        }
                    )

                    IconButton(
                        onClick = onCycleRepeat,
                        modifier = Modifier.testTag("now_playing_repeat")
                    ) {
                        Icon(
                            imageVector = if (playbackState.repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                            contentDescription = "Cycle repeat mode",
                            tint = if (playbackState.repeatMode != RepeatMode.OFF) palette.accent else palette.icon.copy(alpha = 0.72f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // 6. Bottom Toolbar: Left Speed Pill ("1x") + Right Connected Segmented Pills (Lyrics / Queue)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 20.dp)
                    .testTag("now_playing_bottom_dock"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Surface(
                        onClick = {
                            echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            speedPopupVisible = !speedPopupVisible
                        },
                        shape = CircleShape,
                        color = Color.Transparent,
                        border = BorderStroke(
                            width = 1.5.dp,
                            color = if (playbackState.playbackSpeed != 1.0f || speedPopupVisible) {
                                palette.accent
                            } else {
                                palette.icon.copy(alpha = 0.45f)
                            }
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .width(64.dp)
                            .height(36.dp)
                            .testTag("extera_speed_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = formatExteraSpeed(playbackState.playbackSpeed),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (playbackState.playbackSpeed != 1.0f || speedPopupVisible) {
                                    palette.accent
                                } else {
                                    palette.icon
                                }
                            )
                        }
                    }

                    ExteraSpeedPopup(
                        expanded = speedPopupVisible,
                        currentSpeed = playbackState.playbackSpeed,
                        changePitchEnabled = changePitchEnabled,
                        palette = palette,
                        onSpeedChange = { speed ->
                            onSpeedChange(speed)
                            if (changePitchEnabled) onPitchChange(speed)
                        },
                        onToggleChangePitch = {
                            val next = !changePitchEnabled
                            changePitchEnabled = next
                            onPitchChange(if (next) playbackState.playbackSpeed else 1.0f)
                        },
                        onDismiss = { speedPopupVisible = false }
                    )
                }

                // Right segmented pill buttons matching Screenshot 4
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val lyricsSelected = mode == ExteraPlayerMode.LYRICS
                    val queueSelected = mode == ExteraPlayerMode.QUEUE
                    val lyricsShape = if (lyricsSelected) {
                        RoundedCornerShape(24.dp)
                    } else {
                        RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp, topEnd = 8.dp, bottomEnd = 8.dp)
                    }
                    val queueShape = if (queueSelected) {
                        RoundedCornerShape(24.dp)
                    } else {
                        RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp, topEnd = 24.dp, bottomEnd = 24.dp)
                    }

                    Surface(
                        onClick = {
                            echoXHaptics.perform(EchoXHapticAction.TAB_SWITCH)
                            mode = if (lyricsSelected) ExteraPlayerMode.COVER else ExteraPlayerMode.LYRICS
                        },
                        shape = lyricsShape,
                        color = if (lyricsSelected) palette.accent else palette.surfaceContainer,
                        modifier = Modifier
                            .width(64.dp)
                            .height(48.dp)
                            .testTag("extera_lyrics_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.FormatQuote,
                                contentDescription = "Toggle lyrics",
                                tint = if (lyricsSelected) palette.onAccent else palette.icon,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            echoXHaptics.perform(EchoXHapticAction.TAB_SWITCH)
                            mode = if (queueSelected) ExteraPlayerMode.COVER else ExteraPlayerMode.QUEUE
                        },
                        shape = queueShape,
                        color = if (queueSelected) palette.accent else palette.surfaceContainer,
                        modifier = Modifier
                            .width(64.dp)
                            .height(48.dp)
                            .testTag("extera_queue_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                                contentDescription = "Toggle queue",
                                tint = if (queueSelected) palette.onAccent else palette.icon,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun exteraLerp(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction

private enum class ExteraPreviewState { SYNCED, INTERLUDE, PLAIN, FETCHING, EMPTY }

@Composable
private fun ExteraLyricsPreviewStrip(
    song: SongEntity,
    lyricsState: LyricsUiState,
    positionMs: Long,
    lyricsOffsetMs: Long,
    isPlaying: Boolean,
    palette: ExteraPlayerPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val hasLyrics = hasMatchingLyricsForSong(
        lyricsContent = lyricsState.lyricsContent,
        queryTitle = lyricsState.queryTitle,
        songTitle = song.title,
        lyricsSongId = lyricsState.songId,
        songId = song.id
    )
    val syncedLines = remember(hasLyrics, lyricsState.lyricsContent) {
        if (hasLyrics) lyricsState.lyricsContent?.syncedLines.orEmpty() else emptyList()
    }
    val adjustedPos = (positionMs + lyricsOffsetMs).coerceAtLeast(0L)
    val activeIdx = remember(syncedLines, adjustedPos) {
        findActiveSyncedLineIndex(syncedLines, adjustedPos, lookaheadMs = 120L)
    }
    val smoothPosMs = rememberSmoothLyricPositionMs(
        key = song.id,
        positionMs = adjustedPos,
        isPlaying = isPlaying,
        enabled = syncedLines.isNotEmpty()
    )

    val currentLine = syncedLines.getOrNull(activeIdx)
    val fallbackPlain = remember(hasLyrics, lyricsState.lyricsContent) {
        if (hasLyrics && syncedLines.isEmpty()) {
            lyricsState.lyricsContent?.plainLyrics
                ?.lineSequence()
                ?.firstOrNull { it.isNotBlank() }
                ?.trim()
        } else null
    }
    val previewState = when {
        currentLine != null && !currentLine.isInterlude -> ExteraPreviewState.SYNCED
        currentLine?.isInterlude == true -> ExteraPreviewState.INTERLUDE
        fallbackPlain != null -> ExteraPreviewState.PLAIN
        lyricsState.isFetching -> ExteraPreviewState.FETCHING
        else -> ExteraPreviewState.EMPTY
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceContainer.copy(alpha = 0.62f),
        border = BorderStroke(1.dp, palette.divider.copy(alpha = 0.48f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("extera_lyrics_preview")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.FormatQuote,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(18.dp)
            )
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                AnimatedContent(
                    targetState = previewState,
                    transitionSpec = {
                        if (reducedMotion) {
                            fadeIn(snap()) togetherWith fadeOut(snap())
                        } else {
                            (fadeIn(tween(220, easing = SHIFT_LYRIC_EASING)) togetherWith
                                fadeOut(tween(150)))
                                .using(SizeTransform(clip = false))
                        }
                    },
                    label = "exteraPreviewMode"
                ) { modeState ->
                    when (modeState) {
                        ExteraPreviewState.SYNCED -> {
                            AnimatedContent(
                                targetState = song.id to activeIdx,
                                transitionSpec = {
                                    if (reducedMotion) {
                                        fadeIn(snap()) togetherWith fadeOut(snap())
                                    } else if (initialState.first != targetState.first) {
                                        (fadeIn(tween(220, easing = SHIFT_LYRIC_EASING)) togetherWith
                                            fadeOut(tween(150)))
                                            .using(SizeTransform(clip = false))
                                    } else {
                                        val forward = targetState.second >= initialState.second
                                        val enter = slideInVertically(
                                            animationSpec = tween(280, easing = SHIFT_LYRIC_EASING)
                                        ) { if (forward) it / 2 else -it / 2 } +
                                            fadeIn(tween(200, delayMillis = 40, easing = SHIFT_LYRIC_EASING))
                                        val exit = slideOutVertically(
                                            animationSpec = tween(220, easing = SHIFT_LYRIC_EASING)
                                        ) { if (forward) -it / 2 else it / 2 } +
                                            fadeOut(tween(140))
                                        (enter togetherWith exit).using(SizeTransform(clip = false))
                                    }
                                },
                                label = "exteraPreviewLine"
                            ) { (stateSongId, idx) ->
                                val line = if (stateSongId == song.id) syncedLines.getOrNull(idx) else null
                                if (line != null) {
                                    ShiftSweptLyricLine(
                                        line = line,
                                        nextLineTimeMs = syncedLines.getOrNull(idx + 1)?.timeMs,
                                        positionMsProvider = { smoothPosMs },
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                            lineHeight = 19.sp
                                        ),
                                        color = palette.text,
                                        dimAlpha = UNSUNG_ALPHA_STRIP,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                        ExteraPreviewState.INTERLUDE -> {
                            ShiftGapDots(
                                color = palette.accent.copy(alpha = 0.80f),
                                isPlaying = isPlaying && !reducedMotion
                            )
                        }
                        ExteraPreviewState.PLAIN -> {
                            Text(
                                text = fallbackPlain.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                ),
                                color = palette.text.copy(alpha = 0.86f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        ExteraPreviewState.FETCHING -> {
                            Text(
                                text = "Finding lyrics…",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                color = palette.textSecondary,
                                maxLines = 1
                            )
                        }
                        ExteraPreviewState.EMPTY -> {
                            Text(
                                text = "Tap for lyrics",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                color = palette.textSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowUp,
                contentDescription = "Open full lyrics",
                tint = palette.textSecondary.copy(alpha = 0.72f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ExteraLyricsStage(
    song: SongEntity,
    lyricsState: LyricsUiState,
    playbackPositionMs: Long,
    lyricsOffsetMs: Long,
    lyricsTextScale: Float,
    romanizationEnabled: Boolean,
    palette: ExteraPlayerPalette,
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
        Box(modifier = Modifier.fillMaxSize().testTag("extera_lyrics_stage"), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = palette.accent, modifier = Modifier.size(32.dp))
        }
        return
    }

    if (syncedLines.isEmpty() && plainLines.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
                .testTag("extera_lyrics_stage"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = lyricsState.errorMessage ?: "No lyrics found",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = palette.text,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onRetryFetch) {
                    Text("Retry", color = palette.accent, fontWeight = FontWeight.SemiBold)
                }
                TextButton(onClick = onOpenFullEditor) {
                    Text("Search / Edit", color = palette.textSecondary, fontWeight = FontWeight.Medium)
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
            override fun onPreScroll(available: androidx.compose.ui.geometry.Offset, source: NestedScrollSource): androidx.compose.ui.geometry.Offset {
                if (source == NestedScrollSource.UserInput) lastManualScrollMs = System.currentTimeMillis()
                return androidx.compose.ui.geometry.Offset.Zero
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
    val thumbProgress by remember {
        derivedStateOf {
            val total = listState.layoutInfo.totalItemsCount.coerceAtLeast(1)
            (listState.firstVisibleItemIndex.toFloat() / total.toFloat()).coerceIn(0f, 1f)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("extera_lyrics_stage")
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(start = 20.dp, end = 24.dp, top = 16.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollNested)
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.04f to Color.Black,
                            0.88f to Color.Black,
                            1.0f to Color.Transparent
                        ),
                        blendMode = BlendMode.DstIn
                    )
                }
        ) {
            if (syncedLines.isNotEmpty()) {
                itemsIndexed(syncedLines) { idx, line ->
                    val isActive = idx == activeIdx
                    val distance = if (activeIdx >= 0) kotlin.math.abs(idx - activeIdx) else 0
                    val targetAlpha = if (activeIdx < 0) 0.72f else LINE_FALLOFF_ALPHA_PHONE.getOrElse(distance) { 0.28f }
                    val lineAlpha by animateFloatAsState(
                        targetValue = targetAlpha,
                        animationSpec = tween(if (reducedMotion) 0 else 300, easing = SHIFT_LYRIC_EASING),
                        label = "extLyricAlpha"
                    )
                    val lineScale by animateFloatAsState(
                        targetValue = if (isActive) 1.02f else 0.96f,
                        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.78f, stiffness = 340f),
                        label = "extLyricScale"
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
                            .testTag("extera_lyric_line_$idx")
                    ) {
                        Text(
                            text = line.text,
                            fontSize = (22f * safeScale).sp,
                            lineHeight = (29f * safeScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.text
                        )
                        if (!romanized.isNullOrBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = romanized,
                                fontSize = (13f * safeScale).sp,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(plainLines) { idx, line ->
                    Text(
                        text = line,
                        fontSize = (20f * safeScale).sp,
                        lineHeight = (27f * safeScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.text.copy(alpha = 0.85f),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Right-edge slim vertical scroll indicator matching Screenshot 4
        var trackHeightPx by remember { mutableFloatStateOf(0f) }
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 6.dp)
                .width(4.dp)
                .fillMaxHeight(0.42f)
                .onSizeChanged { trackHeightPx = it.height.toFloat() }
                .clip(CircleShape)
                .background(palette.textSecondary.copy(alpha = 0.28f))
        ) {
            val thumbFrac = 0.32f
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(thumbFrac)
                    .align(Alignment.TopCenter)
                    .graphicsLayer {
                        val travel = (trackHeightPx * (1f - thumbFrac)).coerceAtLeast(0f)
                        translationY = thumbProgress * travel
                    }
                    .clip(CircleShape)
                    .background(palette.text.copy(alpha = 0.88f))
            )
        }
    }
}

@Composable
private fun ExteraQueueStage(
    queue: List<SongEntity>,
    currentIndex: Int,
    palette: ExteraPlayerPalette,
    onSelectIndex: (Int) -> Unit
) {
    val listState = rememberLazyListState()
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("extera_queue_stage")
    ) {
        itemsIndexed(queue, key = { idx, item -> "${idx}_${item.id}" }) { idx, item ->
            val isCurrent = idx == currentIndex
            Surface(
                onClick = { onSelectIndex(idx) },
                shape = RoundedCornerShape(14.dp),
                color = if (isCurrent) palette.accent.copy(alpha = 0.16f) else Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("extera_queue_item_$idx")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AlbumArtwork(
                        artUri = item.effectiveArtUri,
                        contentDescription = null,
                        shape = RoundedCornerShape(10.dp),
                        iconSize = 20.dp,
                        decodeSizePx = 160,
                        allowAnimation = false,
                        modifier = Modifier.size(44.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            fontSize = 15.sp,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (isCurrent) palette.accent else palette.text,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.artist,
                            fontSize = 13.sp,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = formatDuration(item.durationMs),
                        fontSize = 12.sp,
                        color = palette.textSecondary
                    )
                }
            }
        }
    }
}
