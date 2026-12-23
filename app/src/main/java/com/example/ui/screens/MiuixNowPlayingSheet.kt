package com.example.ui.screens

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp as lerpDp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.local.SongEntity
import com.example.data.lyrics.LyricsSource
import com.example.data.model.RepeatMode
import com.example.data.preferences.NowPlayingBackdropStyle
import com.example.data.preferences.NowPlayingControlsAlignment
import com.example.player.PlaybackUiState
import com.example.ui.LyricsUiState
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.CustomBackgroundLayer
import com.example.ui.components.EditTrackMetadataDialog
import com.example.ui.components.LocalCustomBackgroundConfig
import com.example.ui.components.formatDuration
import com.example.ui.theme.AlbumArtPalette
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.NowPlayingLook
import com.example.ui.theme.extractAlbumArtPalette
import com.example.ui.theme.rememberReducedMotion
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Favorites
import top.yukonga.miuix.kmp.icon.symbol.FavoritesFill
import top.yukonga.miuix.kmp.icon.symbol.VolumeUp
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import java.util.Locale
import kotlin.math.roundToInt

internal enum class MiuixPlayerTab {
    PLAYER,
    LYRICS,
    QUEUE
}

internal fun formatRemainingDuration(positionMs: Long, durationMs: Long): String {
    if (durationMs <= 0L) return "-0:00"
    val remainingMs = (durationMs - positionMs).coerceAtLeast(0L)
    return "-${formatDuration(remainingMs)}"
}

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MiuixAccordNowPlayingOverlay(
    playbackState: PlaybackUiState,
    favoriteSong: Boolean,
    lyricsState: LyricsUiState = LyricsUiState(),
    isExpanded: Boolean = true,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    onCollapse: () -> Unit,
    onPrepareLyrics: () -> Unit = {},
    onSelectLyricsSource: (LyricsSource) -> Unit = {},
    onFetchLyrics: () -> Unit = {},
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
    onEditTrackMetadata: (
        songId: Long,
        title: String,
        artist: String,
        album: String,
        albumArtist: String,
        genre: String,
        newCoverUri: android.net.Uri?,
        resetCustomCover: Boolean,
        refetchLyrics: Boolean
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    showPlayerLookSwitcher: Boolean = false,
    onNowPlayingLookChange: (NowPlayingLook) -> Unit = {},
    onOpenCustomize: (() -> Unit)? = null,
    backdropStyle: NowPlayingBackdropStyle = NowPlayingBackdropStyle.GRADIENT,
    showAmbientGlow: Boolean = true,
    artCornerRadiusDp: Float = 14f,
    albumArtScale: Float = 1.0f,
    onAlbumArtScaleChange: (Float) -> Unit = {},
    albumArtHorizontalAlign: Float = 0f,
    albumArtVerticalAlign: Float = 0f,
    showArtShadow: Boolean = true,
    titleScale: Float = 1.0f,
    showArtistName: Boolean = true,
    showAlbumName: Boolean = false,
    showFavoriteButton: Boolean = true,
    showSeekTimes: Boolean = true,
    showRemainingTime: Boolean = true,
    showVolumeSlider: Boolean = true,
    showBottomDock: Boolean = true,
    lyricsTextScale: Float = 1.0f,
    playPauseArtZoom: Boolean = true,
    showLyricsPreview: Boolean = true,
    lyricsAlignment: NowPlayingControlsAlignment = NowPlayingControlsAlignment.CENTER
) {
    val song = playbackState.currentSong ?: return
    val context = LocalContext.current
    val reducedMotion = rememberReducedMotion()
    val echoXHaptics = LocalEchoXHaptics.current
    val scope = rememberCoroutineScope()

    var activeTab by rememberSaveable { mutableStateOf(MiuixPlayerTab.PLAYER) }
    var moreMenuExpanded by remember { mutableStateOf(false) }
    var showAudioParamsDialog by remember { mutableStateOf(false) }
    var showEditLyricsDialog by remember { mutableStateOf(false) }
    var showEditTrackInfoDialog by remember { mutableStateOf(false) }
    var isScrubbingSeek by remember { mutableStateOf(false) }
    var isScrubbingVolume by remember { mutableStateOf(false) }
    var liveArtScale by remember { mutableFloatStateOf(albumArtScale.coerceIn(0.55f, 1.50f)) }
    LaunchedEffect(albumArtScale) {
        liveArtScale = albumArtScale.coerceIn(0.55f, 1.50f)
    }

    val dismissDragY = remember { Animatable(0f) }
    var dismissDragAccumY by remember { mutableFloatStateOf(0f) }
    var dismissDragJob by remember { mutableStateOf<Job?>(null) }
    var containerHeightPx by remember { mutableFloatStateOf(0f) }
    val densityForDismiss = LocalDensity.current
    val dismissThresholdPx = with(densityForDismiss) { 112.dp.toPx() }
    val minDismissFlickPx = with(densityForDismiss) { 24.dp.toPx() }
    val currentOnCollapse by rememberUpdatedState(onCollapse)
    val currentReducedMotion by rememberUpdatedState(reducedMotion)

    LaunchedEffect(isExpanded, song.id) {
        dismissDragJob?.cancel()
        dismissDragJob = null
        dismissDragAccumY = 0f
        if (isExpanded && dismissDragY.value != 0f) {
            dismissDragY.animateTo(
                targetValue = 0f,
                animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion)
            )
        }
    }

    LaunchedEffect(song.id) {
        onPrepareLyrics()
    }
    LaunchedEffect(song.id, activeTab) {
        if (activeTab == MiuixPlayerTab.LYRICS) {
            onPrepareLyrics()
        }
    }

    BackHandler {
        if (activeTab != MiuixPlayerTab.PLAYER) {
            activeTab = MiuixPlayerTab.PLAYER
        } else {
            dismissDragJob?.cancel()
            dismissDragJob = null
            dismissDragAccumY = 0f
            scope.launch { dismissDragY.stop() }
            currentOnCollapse()
        }
    }

    var artPalette by remember(song.id) { mutableStateOf<AlbumArtPalette?>(null) }
    LaunchedEffect(song.effectiveArtUri) {
        artPalette = extractAlbumArtPalette(context, song.effectiveArtUri)
    }

    val targetTopBg = remember(artPalette) {
        computeAccordTopColor(artPalette)
    }
    val targetBloomBg = remember(artPalette) {
        computeAccordBloomColor(artPalette)
    }
    val targetBottomBg = remember(artPalette) {
        computeAccordBottomColor(artPalette)
    }

    val animTopBg by animateColorAsState(
        targetValue = targetTopBg,
        animationSpec = ExpressiveMotion.snappyTween(300, reducedMotion = reducedMotion),
        label = "accordTopBg"
    )
    val animBloomBg by animateColorAsState(
        targetValue = targetBloomBg,
        animationSpec = ExpressiveMotion.snappyTween(300, reducedMotion = reducedMotion),
        label = "accordBloomBg"
    )
    val animBottomBg by animateColorAsState(
        targetValue = targetBottomBg,
        animationSpec = ExpressiveMotion.snappyTween(300, reducedMotion = reducedMotion),
        label = "accordBottomBg"
    )

    val containerSharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "mini_to_now_playing_${song.id}"),
                animatedVisibilityScope = animatedVisibilityScope,
                enter = fadeIn(ExpressiveMotion.snappyTween(220, reducedMotion = reducedMotion)),
                exit = fadeOut(ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion)),
                boundsTransform = ExpressiveMotion.miniPlayerBoundsTransform(reducedMotion),
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(16.dp))
            )
        }
    } else {
        Modifier
    }

    val artworkSharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                sharedContentState = rememberSharedContentState(key = "mini_to_now_playing_art_${song.id}"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = ExpressiveMotion.miniPlayerBoundsTransform(reducedMotion),
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(14.dp))
            )
        }
    } else {
        Modifier
    }

    // Dual zoom animations:
    // 1. tabProgress: smoothly shrinks center album art (0f) <-> compact 48.dp header art (1f)
    //    Use DampingRatioNoBouncy so padding/size never bounce negative.
    // 2. playPauseArtScale: smooth zoom out when paused (0.86f) <-> zoom in when playing (1.0f)
    val tabProgress by animateFloatAsState(
        targetValue = if (activeTab == MiuixPlayerTab.PLAYER) 0f else 1f,
        animationSpec = if (reducedMotion) snap() else spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = 340f
        ),
        label = "accordTabTransition"
    )
    val safeTabProgress = tabProgress.coerceIn(0f, 1f)
    val playPauseArtScale by animateFloatAsState(
        targetValue = if (!playPauseArtZoom || playbackState.isPlaying) 1.0f else 0.86f,
        animationSpec = if (reducedMotion) snap() else spring(
            dampingRatio = 0.78f,
            stiffness = 360f
        ),
        label = "accordPlayPauseZoom"
    )

    val customBg = LocalCustomBackgroundConfig.current
    val useCustomBg = customBg.isActive && customBg.applyToNowPlaying
    val isPureBlackBackdrop = backdropStyle == NowPlayingBackdropStyle.PURE_BLACK && !useCustomBg
    val useArtBlurBackdrop = backdropStyle == NowPlayingBackdropStyle.ART_BLUR && !useCustomBg && !song.effectiveArtUri.isNullOrBlank()
    val verticalBackdropBrush = remember(animTopBg, animBloomBg, animBottomBg, useCustomBg, backdropStyle) {
        when {
            useCustomBg -> Brush.verticalGradient(
                colors = listOf(
                    animTopBg.copy(alpha = 0.45f),
                    animBottomBg.copy(alpha = 0.65f)
                )
            )
            backdropStyle == NowPlayingBackdropStyle.PURE_BLACK -> Brush.verticalGradient(
                colors = listOf(Color.Black, Color.Black)
            )
            backdropStyle == NowPlayingBackdropStyle.ART_BLUR -> Brush.verticalGradient(
                colors = listOf(
                    Color.Black.copy(alpha = 0.34f),
                    Color.Black.copy(alpha = 0.62f)
                )
            )
            else -> Brush.verticalGradient(
                0.0f to animTopBg,
                0.45f to lerp(animTopBg, animBottomBg, 0.42f),
                1.0f to animBottomBg
            )
        }
    }

    val dragFraction = if (containerHeightPx > 0f) {
        (dismissDragY.value / containerHeightPx).coerceIn(0f, 1f)
    } else 0f

    val canSwipeCollapse = activeTab == MiuixPlayerTab.PLAYER &&
        !isScrubbingSeek &&
        !isScrubbingVolume &&
        !moreMenuExpanded &&
        !showAudioParamsDialog &&
        !showEditLyricsDialog &&
        !showEditTrackInfoDialog

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("miuix_now_playing_screen")
            .onSizeChanged { containerHeightPx = it.height.toFloat() }
            .graphicsLayer {
                translationY = dismissDragY.value
                val scale = lerp(1f, 0.94f, dragFraction)
                scaleX = scale
                scaleY = scale
                alpha = 1f - (dragFraction * 0.16f)
                shape = RoundedCornerShape(lerp(0f, 26f, dragFraction).dp)
                clip = dismissDragY.value > 1f
            }
            .then(containerSharedModifier)
            .background(animBottomBg)
            .draggable(
                orientation = Orientation.Vertical,
                enabled = canSwipeCollapse,
                state = rememberDraggableState { delta ->
                    val next = (dismissDragAccumY + delta).coerceAtLeast(0f)
                    if (next != dismissDragAccumY) {
                        dismissDragAccumY = next
                        dismissDragJob?.cancel()
                        dismissDragJob = scope.launch { dismissDragY.snapTo(next) }
                    }
                },
                onDragStarted = {
                    dismissDragJob?.cancel()
                    dismissDragJob = null
                    dismissDragAccumY = dismissDragY.value.coerceAtLeast(0f)
                },
                onDragStopped = { velocity ->
                    dismissDragJob?.cancel()
                    dismissDragJob = null
                    val finalY = dismissDragAccumY
                    dismissDragAccumY = 0f
                    if (
                        shouldTriggerVerticalDismiss(
                            offsetYPx = finalY,
                            velocityYPxPerSec = velocity,
                            thresholdPx = dismissThresholdPx,
                            minFlickDistancePx = minDismissFlickPx,
                            velocityThresholdPxPerSec = 1100f
                        )
                    ) {
                        val targetY = containerHeightPx.coerceAtLeast(dismissThresholdPx * 2f)
                        dismissDragJob = scope.launch {
                            if (dismissDragY.value != finalY) {
                                dismissDragY.snapTo(finalY)
                            }
                            dismissDragY.animateTo(
                                targetValue = targetY,
                                animationSpec = ExpressiveMotion.sheetCloseTween(180, reducedMotion = currentReducedMotion)
                            )
                            currentOnCollapse()
                        }
                    } else {
                        dismissDragJob = scope.launch {
                            if (dismissDragY.value != finalY) {
                                dismissDragY.snapTo(finalY)
                            }
                            dismissDragY.animateTo(
                                targetValue = 0f,
                                animationSpec = ExpressiveMotion.pillSpatialSpring(currentReducedMotion)
                            )
                        }
                    }
                }
            )
    ) {
        if (useCustomBg) {
            CustomBackgroundLayer(
                config = customBg,
                scrimColor = animBottomBg,
                modifier = Modifier.fillMaxSize()
            )
        } else if (useArtBlurBackdrop) {
            val blurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Modifier.blur(radius = 34.dp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
            } else Modifier
            AsyncImage(
                model = remember(context, song.effectiveArtUri) {
                    ImageRequest.Builder(context)
                        .data(song.effectiveArtUri)
                        .size(256)
                        .crossfade(280)
                        .build()
                },
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().then(blurMod)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(verticalBackdropBrush)
        )
        // Subtle Accord-style diagonal atmospheric sheen matching the top-right highlight in screenshots
        if (showAmbientGlow && !isPureBlackBackdrop) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            animBloomBg.copy(alpha = if (useCustomBg || useArtBlurBackdrop) 0.24f else 0.56f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.32f),
                        radius = size.maxDimension * 0.68f
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.32f),
                    radius = size.maxDimension * 0.68f
                )
            }
        }

        val liveProgress = rememberLivePlaybackProgress(playbackState)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top subtle drag handle pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 6.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (activeTab != MiuixPlayerTab.PLAYER) {
                                activeTab = MiuixPlayerTab.PLAYER
                            } else {
                                onCollapse()
                            }
                        }
                    )
                    .testTag("miuix_player_drag_handle"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.26f))
                )
            }

            // Coordinated Hero + Content section that smoothly shrinks artwork to compact 48.dp header
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val availWidth = maxWidth
                val availHeight = maxHeight
                val safeArtScale = liveArtScale.coerceIn(0.55f, 1.50f)
                val safeHAlign = albumArtHorizontalAlign.coerceIn(-1f, 1f)
                val safeVAlign = albumArtVerticalAlign.coerceIn(-1f, 1f)
                val maxPlayerArtByHeight = (availHeight - 94.dp).coerceAtLeast(80.dp)
                val maxPlayerArtByWidth = (availWidth - 12.dp).coerceAtLeast(80.dp).coerceAtMost(336.dp)
                val baseFullArtSize = minOf(maxPlayerArtByWidth, maxPlayerArtByHeight).coerceAtLeast(48.dp)
                val maxAllowedArtSize = minOf(
                    (availWidth + 32.dp).coerceAtLeast(48.dp),
                    (availHeight - 86.dp).coerceAtLeast(48.dp)
                ).coerceAtLeast(48.dp)
                val minAllowedArtSize = 112.dp.coerceAtMost(maxAllowedArtSize)
                val desiredFullArtSize = (baseFullArtSize * safeArtScale).coerceAtLeast(minAllowedArtSize)
                val targetFullArtSize = desiredFullArtSize.coerceIn(minAllowedArtSize, maxAllowedArtSize)
                val targetArtOverflowZoom = (desiredFullArtSize / targetFullArtSize).coerceIn(1f, 1.55f)
                val fullArtSize by animateDpAsState(
                    targetValue = targetFullArtSize,
                    animationSpec = ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion),
                    label = "accordFullArtSize"
                )
                val artOverflowZoom by animateFloatAsState(
                    targetValue = targetArtOverflowZoom,
                    animationSpec = ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion),
                    label = "accordArtOverflowZoom"
                )
                val compactArtSize = 48.dp
                val artSize = lerpDp(fullArtSize, compactArtSize, safeTabProgress).coerceAtLeast(1.dp)
                val artCorner = lerpDp(artCornerRadiusDp.coerceIn(0f, 48f).dp, 10.dp, safeTabProgress).coerceAtLeast(0.dp)

                val maxShiftX = maxOf(((availWidth - fullArtSize) / 2f).coerceAtLeast(0.dp), availWidth * 0.18f)
                val fullArtX = ((availWidth - fullArtSize) / 2f) + (maxShiftX * safeHAlign)
                val artX = lerpDp(fullArtX, 0.dp, safeTabProgress)
                val topPlayerOffset = ((availHeight - (fullArtSize + 86.dp)) * 0.42f).coerceIn(6.dp, 26.dp)
                val maxShiftY = (availHeight * 0.08f).coerceIn(28.dp, 56.dp)
                val artY = lerpDp(topPlayerOffset + (maxShiftY * safeVAlign), 4.dp, safeTabProgress)

                val metaStartPad = lerpDp(0.dp, compactArtSize + 14.dp, safeTabProgress).coerceAtLeast(0.dp)
                val metaY = lerpDp(topPlayerOffset + fullArtSize + 20.dp, 2.dp, safeTabProgress).coerceAtLeast(0.dp)
                val heroSectionHeight = lerpDp(
                    topPlayerOffset + fullArtSize + 84.dp,
                    60.dp,
                    safeTabProgress
                ).coerceAtLeast(60.dp)
                val effectiveArtZoom = lerp(artOverflowZoom, 1f, safeTabProgress)

                val artSwipeState = rememberHorizontalSwipeSkipState(thresholdDp = 64.dp, maxDragDp = 110.dp)

                Column(modifier = Modifier.fillMaxSize()) {
                    // Upper coordinated container for Art + Title/Artist/Star/More
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(heroSectionHeight)
                    ) {
                        Box(
                            modifier = Modifier
                                .offset(x = artX, y = artY)
                                .size(artSize)
                                .graphicsLayer {
                                    scaleX = playPauseArtScale * effectiveArtZoom
                                    scaleY = playPauseArtScale * effectiveArtZoom
                                    translationX = if (activeTab == MiuixPlayerTab.PLAYER) {
                                        artSwipeState.offsetX.value * 0.78f
                                    } else 0f
                                }
                                .shadow(
                                    elevation = if (showArtShadow) lerpDp(18.dp, 4.dp, safeTabProgress).coerceAtLeast(0.dp) else 0.dp,
                                    shape = RoundedCornerShape(artCorner),
                                    ambientColor = Color.Black.copy(alpha = 0.55f),
                                    spotColor = Color.Black.copy(alpha = 0.65f)
                                )
                                .clip(RoundedCornerShape(artCorner))
                                .then(
                                    if (activeTab == MiuixPlayerTab.PLAYER) {
                                        Modifier
                                            .pinchToResizeArtwork(
                                                currentScale = { liveArtScale },
                                                onScaleChange = { liveArtScale = it },
                                                onScaleCommit = onAlbumArtScaleChange
                                            )
                                            .horizontalSwipeToSkip(
                                                state = artSwipeState,
                                                reducedMotion = reducedMotion,
                                                enabled = !isScrubbingSeek && !isScrubbingVolume,
                                                onSkipNext = {
                                                    echoXHaptics.perform(EchoXHapticAction.TRACK_SKIP)
                                                    onSkipNext()
                                                },
                                                onSkipPrevious = {
                                                    echoXHaptics.perform(EchoXHapticAction.TRACK_SKIP)
                                                    onSkipPrevious()
                                                }
                                            )
                                    } else {
                                        Modifier.clickable {
                                            echoXHaptics.perform(EchoXHapticAction.TAB_SWITCH)
                                            activeTab = MiuixPlayerTab.PLAYER
                                        }
                                    }
                                )
                                .then(artworkSharedModifier)
                                .testTag("miuix_player_artwork")
                        ) {
                            AlbumArtwork(
                                artUri = song.effectiveArtUri,
                                contentDescription = "Album artwork for ${song.title}",
                                shape = RoundedCornerShape(artCorner),
                                iconSize = lerpDp(64.dp, 22.dp, safeTabProgress).coerceAtLeast(1.dp),
                                decodeSizePx = 720,
                                allowAnimation = true,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        if (activeTab == MiuixPlayerTab.PLAYER) {
                            SwipeToSkipOverlayBadge(
                                state = artSwipeState,
                                modifier = Modifier
                                    .offset(x = artX, y = artY)
                                    .size(artSize)
                            )
                        }

                        // Metadata + Star + More row
                        Row(
                            modifier = Modifier
                                .offset(y = metaY)
                                .fillMaxWidth()
                                .padding(start = metaStartPad)
                                .testTag("miuix_player_metadata_row"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .then(
                                        if (activeTab != MiuixPlayerTab.PLAYER) {
                                            Modifier.clickable {
                                                echoXHaptics.perform(EchoXHapticAction.TAB_SWITCH)
                                                activeTab = MiuixPlayerTab.PLAYER
                                            }
                                        } else Modifier
                                    )
                            ) {
                                val safeTitleScale = titleScale.coerceIn(0.85f, 1.25f)
                                Text(
                                    text = song.title,
                                    color = Color.White,
                                    fontSize = (lerp(20f, 16f, safeTabProgress).coerceAtLeast(12f) * safeTitleScale).sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val subtitleLine = buildString {
                                    if (showArtistName && song.artist.isNotBlank()) append(song.artist)
                                    if (showAlbumName && song.album.isNotBlank()) {
                                        if (isNotEmpty()) append(" • ")
                                        append(song.album)
                                    }
                                }
                                if (subtitleLine.isNotBlank()) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = subtitleLine,
                                        color = Color.White.copy(alpha = 0.62f),
                                        fontSize = lerp(16f, 14f, safeTabProgress).coerceAtLeast(11f).sp,
                                        fontWeight = FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(Modifier.width(6.dp))

                            // Star Favorite circular translucent button (48.dp touch target)
                            if (showFavoriteButton) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .clickable {
                                            echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                            onToggleFavorite(song)
                                        }
                                        .padding(6.dp)
                                        .testTag("miuix_player_favorite"),
                                    contentAlignment = Alignment.Center
                                ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (favoriteSong) {
                                                Color.White.copy(alpha = 0.24f)
                                            } else {
                                                Color.White.copy(alpha = 0.14f)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = rememberSymbolPainter(
                                            symbol = if (favoriteSong) MiuixIcons.Symbol.FavoritesFill else MiuixIcons.Symbol.Favorites,
                                            weight = SymbolWeights.Medium
                                        ),
                                        contentDescription = if (favoriteSong) "Remove from favorites" else "Add to favorites",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            }

                            // More circular translucent button (48.dp touch target)
                            Box {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .clickable { moreMenuExpanded = true }
                                        .padding(6.dp)
                                        .testTag("miuix_player_more"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MoreVert,
                                            contentDescription = "More player options",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                DropdownMenu(
                                    expanded = moreMenuExpanded,
                                    onDismissRequest = { moreMenuExpanded = false },
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(if (playbackState.shuffleEnabled) "Shuffle: On" else "Shuffle: Off")
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Shuffle, contentDescription = null)
                                        },
                                        onClick = {
                                            moreMenuExpanded = false
                                            echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                            onToggleShuffle()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            val label = when (playbackState.repeatMode) {
                                                RepeatMode.OFF -> "Repeat: Off"
                                                RepeatMode.ALL -> "Repeat: All"
                                                RepeatMode.ONE -> "Repeat: One"
                                            }
                                            Text(label)
                                        },
                                        leadingIcon = {
                                            Icon(
                                                if (playbackState.repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                                contentDescription = null
                                            )
                                        },
                                        onClick = {
                                            moreMenuExpanded = false
                                            echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                            onCycleRepeat()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Audio Speed & Pitch") },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Speed, contentDescription = null)
                                        },
                                        onClick = {
                                            moreMenuExpanded = false
                                            showAudioParamsDialog = true
                                        }
                                    )
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                    DropdownMenuItem(
                                        text = { Text("Fetch / Refresh Lyrics") },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                                        },
                                        onClick = {
                                            moreMenuExpanded = false
                                            onFetchLyrics()
                                            activeTab = MiuixPlayerTab.LYRICS
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Edit Lyrics") },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Edit, contentDescription = null)
                                        },
                                        onClick = {
                                            moreMenuExpanded = false
                                            showEditLyricsDialog = true
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Edit Track Info") },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Tune, contentDescription = null)
                                        },
                                        onClick = {
                                            moreMenuExpanded = false
                                            showEditTrackInfoDialog = true
                                        }
                                    )
                                    if (onOpenCustomize != null) {
                                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                        DropdownMenuItem(
                                            text = {
                                                Text(if (showPlayerLookSwitcher) "Customize & Player Look" else "Customize Player")
                                            },
                                            leadingIcon = {
                                                Icon(Icons.Rounded.GraphicEq, contentDescription = null)
                                            },
                                            onClick = {
                                                moreMenuExpanded = false
                                                onOpenCustomize()
                                            },
                                            modifier = Modifier.testTag("accord_open_customize_menu_item")
                                        )
                                    }
                                    if (showPlayerLookSwitcher) {
                                        NowPlayingLook.entries.filter { it != NowPlayingLook.ACCORD }.forEach { look ->
                                            DropdownMenuItem(
                                                text = { Text("Switch to ${look.label}") },
                                                onClick = {
                                                    moreMenuExpanded = false
                                                    echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                                    onNowPlayingLookChange(look)
                                                },
                                                modifier = Modifier.testTag("accord_switch_look_${look.name.lowercase()}")
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Lower expandable content area for Lyrics or Queue
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        if (activeTab != MiuixPlayerTab.PLAYER || safeTabProgress > 0.05f) {
                            val panelAlpha = ((safeTabProgress - 0.12f) / 0.88f).coerceIn(0f, 1f)
                            val panelScale = 0.94f + (0.06f * safeTabProgress)
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        alpha = panelAlpha
                                        scaleX = panelScale
                                        scaleY = panelScale
                                    }
                            ) {
                                when (activeTab) {
                                    MiuixPlayerTab.LYRICS -> {
                                        AccordLyricsListPanel(
                                            song = song,
                                            playbackState = playbackState,
                                            lyricsState = lyricsState,
                                            positionMs = liveProgress.positionMs,
                                            onSeekTo = onSeekTo,
                                            onFetchLyrics = onFetchLyrics,
                                            onSelectLyricsSource = onSelectLyricsSource,
                                            onOpenEditLyrics = { showEditLyricsDialog = true },
                                            textScale = lyricsTextScale
                                        )
                                    }
                                    MiuixPlayerTab.QUEUE -> {
                                        AccordQueuePanel(
                                            playbackState = playbackState,
                                            onSelectQueueIndex = onSelectQueueIndex
                                        )
                                    }
                                    MiuixPlayerTab.PLAYER -> Unit
                                }
                            }
                        }

                        if (showLyricsPreview && safeTabProgress < 0.90f) {
                            val previewAlpha = (1f - safeTabProgress * 2.2f).coerceIn(0f, 1f)
                            if (previewAlpha > 0f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 6.dp)
                                        .graphicsLayer { alpha = previewAlpha }
                                ) {
                                    LiveLyricPreviewBox(
                                        lyricsState = lyricsState,
                                        songTitle = song.title,
                                        playbackState = playbackState,
                                        accentColor = Color.White,
                                        containerColor = Color.White.copy(alpha = 0.12f),
                                        alignment = lyricsAlignment,
                                        textScale = lyricsTextScale,
                                        onClick = {
                                            echoXHaptics.perform(EchoXHapticAction.TAB_SWITCH)
                                            onPrepareLyrics()
                                            activeTab = MiuixPlayerTab.LYRICS
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("accord_lyrics_preview")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Seek Bar + Elapsed / Remaining Time
            AccordSeekBarSection(
                positionMs = liveProgress.positionMs,
                durationMs = liveProgress.durationMs.coerceAtLeast(playbackState.durationMs),
                showSeekTimes = showSeekTimes,
                showRemainingTime = showRemainingTime,
                onSeekTo = onSeekTo,
                onScrubChange = { isScrubbingSeek = it }
            )

            Spacer(Modifier.height(14.dp))

            // Centered Crisp Transport Row (Rewind, Play/Pause, Forward directly on gradient)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(56.dp)
                        .clip(CircleShape)
                        .clickable {
                            echoXHaptics.perform(EchoXHapticAction.TRACK_SKIP)
                            onSkipPrevious()
                        }
                        .testTag("miuix_player_previous"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FastRewind,
                        contentDescription = "Previous track",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(64.dp)
                        .clip(CircleShape)
                        .clickable {
                            echoXHaptics.perform(EchoXHapticAction.PLAY_PAUSE)
                            onTogglePlayPause()
                        }
                        .testTag("miuix_player_play_pause"),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = playbackState.isPlaying,
                        transitionSpec = {
                            (scaleIn(initialScale = 0.82f, animationSpec = ExpressiveMotion.snappyTween(150, reducedMotion = reducedMotion)) +
                                fadeIn(ExpressiveMotion.snappyTween(130, reducedMotion = reducedMotion))) togetherWith
                                (scaleOut(targetScale = 0.82f, animationSpec = ExpressiveMotion.snappyTween(110, reducedMotion = reducedMotion)) +
                                    fadeOut(ExpressiveMotion.snappyTween(110, reducedMotion = reducedMotion)))
                        },
                        label = "accordPlayIcon"
                    ) { playing ->
                        Icon(
                            imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (playing) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(46.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(56.dp)
                        .clip(CircleShape)
                        .clickable {
                            echoXHaptics.perform(EchoXHapticAction.TRACK_SKIP)
                            onSkipNext()
                        }
                        .testTag("miuix_player_next"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FastForward,
                        contentDescription = "Next track",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }

            if (showVolumeSlider) {
                Spacer(Modifier.height(10.dp))

                // Live System Media Volume Slider
                LiveSystemVolumeBar(
                    onScrubChange = { isScrubbingVolume = it }
                )
            }

            Spacer(Modifier.height(12.dp))

            // Bottom 2-icon Dock (Lyrics quote bubble left, Queue list right)
            if (showBottomDock) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                val lyricsSelected = activeTab == MiuixPlayerTab.LYRICS
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            echoXHaptics.perform(EchoXHapticAction.TAB_SWITCH)
                            activeTab = if (lyricsSelected) MiuixPlayerTab.PLAYER else MiuixPlayerTab.LYRICS
                        }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("miuix_player_lyrics_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 42.dp, height = 38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (lyricsSelected) Color.White.copy(alpha = 0.22f) else Color.Transparent
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        QuoteBubbleLyricsIcon(
                            tint = Color.White.copy(alpha = if (lyricsSelected) 1f else 0.72f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                val queueSelected = activeTab == MiuixPlayerTab.QUEUE
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            echoXHaptics.perform(EchoXHapticAction.TAB_SWITCH)
                            activeTab = if (queueSelected) MiuixPlayerTab.PLAYER else MiuixPlayerTab.QUEUE
                        }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("miuix_player_queue_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 42.dp, height = 38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (queueSelected) Color.White.copy(alpha = 0.22f) else Color.Transparent
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.FormatListBulleted,
                            contentDescription = "Queue",
                            tint = Color.White.copy(alpha = if (queueSelected) 1f else 0.72f),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
            } else {
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    if (showAudioParamsDialog) {
        MiuixAudioTuningDialog(
            speed = playbackState.playbackSpeed,
            pitch = playbackState.playbackPitch,
            onSpeedChange = onSpeedChange,
            onPitchChange = onPitchChange,
            onReset = onResetAudioParams,
            onDismiss = { showAudioParamsDialog = false }
        )
    }

    if (showEditLyricsDialog) {
        MiuixEditLyricsDialog(
            initialText = lyricsState.lyricsContent?.plainLyrics ?: "",
            hasExistingLyrics = lyricsState.lyricsContent != null,
            onSave = {
                onSaveCustomLyrics(it)
                showEditLyricsDialog = false
            },
            onClear = {
                onClearLyrics()
                showEditLyricsDialog = false
            },
            onDismiss = { showEditLyricsDialog = false }
        )
    }

    if (showEditTrackInfoDialog) {
        EditTrackMetadataDialog(
            song = song,
            onSave = { title, artist, album, albumArtist, genre, newCoverUri, resetCustomCover, refetchLyrics ->
                onEditTrackMetadata(
                    song.id,
                    title,
                    artist,
                    album,
                    albumArtist,
                    genre,
                    newCoverUri,
                    resetCustomCover,
                    refetchLyrics
                )
            },
            onDismiss = { showEditTrackInfoDialog = false }
        )
    }
}

@Composable
private fun AccordSeekBarSection(
    positionMs: Long,
    durationMs: Long,
    onSeekTo: (Long) -> Unit,
    onScrubChange: (Boolean) -> Unit,
    showSeekTimes: Boolean = true,
    showRemainingTime: Boolean = true
) {
    val safeDuration = durationMs.coerceAtLeast(1L)
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    val fraction = if (isDragging) {
        dragFraction
    } else {
        (positionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
    }
    val displayedPositionMs = if (isDragging) {
        (dragFraction * safeDuration).toLong()
    } else {
        positionMs
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        AccordCapsuleSlider(
            value = fraction,
            showThumb = isDragging,
            thumbRadiusDp = 6.dp,
            trackHeightDp = if (isDragging) 6.dp else 4.5.dp,
            activeColor = Color.White.copy(alpha = 0.88f),
            inactiveColor = Color.White.copy(alpha = 0.22f),
            onValueChange = { next ->
                if (!isDragging) {
                    isDragging = true
                    onScrubChange(true)
                }
                dragFraction = next
            },
            onValueChangeFinished = { finalFraction ->
                isDragging = false
                onScrubChange(false)
                onSeekTo((finalFraction * safeDuration).toLong())
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("miuix_player_seek_bar")
        )

        if (showSeekTimes) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDuration(displayedPositionMs),
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.44f),
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.testTag("miuix_player_elapsed_time")
                )
                Text(
                    text = if (showRemainingTime) {
                        formatRemainingDuration(displayedPositionMs, durationMs)
                    } else {
                        formatDuration(durationMs)
                    },
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.44f),
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.testTag("miuix_player_remaining_time")
                )
            }
        }
    }
}

@Composable
private fun LiveSystemVolumeBar(
    onScrubChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val audioManager = remember(context) {
        runCatching { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }.getOrNull()
    }
    val maxVolume = remember(audioManager) {
        runCatching {
            audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15
        }.getOrDefault(15)
    }
    var currentVolume by remember {
        mutableIntStateOf(
            runCatching {
                audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: (maxVolume / 2)
            }.getOrDefault(maxVolume / 2)
        )
    }
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember {
        mutableFloatStateOf((currentVolume.toFloat() / maxVolume.toFloat()).coerceIn(0f, 1f))
    }

    DisposableEffect(context, audioManager) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent?.action == "android.media.VOLUME_CHANGED_ACTION") {
                    val stream = runCatching {
                        intent.getIntExtra("android.media.EXTRA_VOLUME_STREAM_TYPE", AudioManager.STREAM_MUSIC)
                    }.getOrDefault(AudioManager.STREAM_MUSIC)
                    if (stream == AudioManager.STREAM_MUSIC && !isDragging) {
                        val updated = runCatching {
                            audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC)
                        }.getOrNull()
                        if (updated != null) {
                            currentVolume = updated.coerceIn(0, maxVolume)
                        }
                    }
                }
            }
        }
        val filter = IntentFilter("android.media.VOLUME_CHANGED_ACTION")
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("DEPRECATION")
                context.registerReceiver(receiver, filter)
            }
        }
        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    val sliderFraction = if (isDragging) {
        dragFraction
    } else {
        (currentVolume.toFloat() / maxVolume.toFloat()).coerceIn(0f, 1f)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeDown,
            contentDescription = "Lower volume",
            tint = Color.White.copy(alpha = 0.45f),
            modifier = Modifier.size(18.dp)
        )

        AccordCapsuleSlider(
            value = sliderFraction,
            showThumb = true,
            thumbRadiusDp = 5.5.dp,
            trackHeightDp = 4.dp,
            activeColor = Color.White.copy(alpha = 0.80f),
            inactiveColor = Color.White.copy(alpha = 0.22f),
            onValueChange = { next ->
                if (!isDragging) {
                    isDragging = true
                    onScrubChange(true)
                }
                dragFraction = next
                val targetStep = (next * maxVolume).roundToInt().coerceIn(0, maxVolume)
                if (targetStep != currentVolume) {
                    currentVolume = targetStep
                    runCatching {
                        audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, targetStep, 0)
                    }
                }
            },
            onValueChangeFinished = { finalFraction ->
                isDragging = false
                onScrubChange(false)
                val targetStep = (finalFraction * maxVolume).roundToInt().coerceIn(0, maxVolume)
                currentVolume = targetStep
                runCatching {
                    audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, targetStep, 0)
                }
            },
            modifier = Modifier
                .weight(1f)
                .testTag("miuix_volume_slider")
        )

        Icon(
            painter = rememberSymbolPainter(
                symbol = MiuixIcons.Symbol.VolumeUp,
                weight = SymbolWeights.Medium
            ),
            contentDescription = "Higher volume",
            tint = Color.White.copy(alpha = 0.68f),
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun AccordCapsuleSlider(
    value: Float,
    showThumb: Boolean,
    thumbRadiusDp: Dp,
    trackHeightDp: Dp,
    activeColor: Color,
    inactiveColor: Color,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val clamped = value.coerceIn(0f, 1f)
    var latestFraction by remember { mutableFloatStateOf(clamped) }
    var barWidthPx by remember { mutableFloatStateOf(1f) }
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnValueChangeFinished by rememberUpdatedState(onValueChangeFinished)

    Box(
        modifier = modifier
            .height(34.dp)
            .onSizeChanged { barWidthPx = it.width.toFloat().coerceAtLeast(1f) }
            .semantics(mergeDescendants = true) {
                progressBarRangeInfo = ProgressBarRangeInfo(clamped, 0f..1f)
            }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val safeWidth = barWidthPx.coerceAtLeast(1f)
                    val next = (offset.x / safeWidth).coerceIn(0f, 1f)
                    latestFraction = next
                    currentOnValueChange(next)
                    currentOnValueChangeFinished(next)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        val safeWidth = barWidthPx.coerceAtLeast(1f)
                        val next = (offset.x / safeWidth).coerceIn(0f, 1f)
                        latestFraction = next
                        currentOnValueChange(next)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val safeWidth = barWidthPx.coerceAtLeast(1f)
                        val next = (change.position.x / safeWidth).coerceIn(0f, 1f)
                        latestFraction = next
                        currentOnValueChange(next)
                    },
                    onDragEnd = {
                        currentOnValueChangeFinished(latestFraction)
                    },
                    onDragCancel = {
                        currentOnValueChangeFinished(latestFraction)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
        ) {
            val trackH = trackHeightDp.toPx()
            val yCenter = size.height / 2f
            val thumbR = if (showThumb) thumbRadiusDp.toPx() else 0f
            val corner = CornerRadius(trackH / 2f, trackH / 2f)

            drawRoundRect(
                color = inactiveColor,
                topLeft = Offset(0f, yCenter - trackH / 2f),
                size = Size(size.width, trackH),
                cornerRadius = corner
            )

            val activeW = (size.width * clamped).coerceIn(0f, size.width)
            if (activeW > 0f) {
                drawRoundRect(
                    color = activeColor,
                    topLeft = Offset(0f, yCenter - trackH / 2f),
                    size = Size(activeW, trackH),
                    cornerRadius = corner
                )
            }

            if (showThumb) {
                val thumbX = activeW.coerceIn(thumbR, (size.width - thumbR).coerceAtLeast(thumbR))
                drawCircle(
                    color = Color.White.copy(alpha = 0.94f),
                    radius = thumbR,
                    center = Offset(thumbX, yCenter)
                )
            }
        }
    }
}

@Composable
private fun AccordLyricsListPanel(
    song: SongEntity,
    playbackState: PlaybackUiState,
    lyricsState: LyricsUiState,
    positionMs: Long,
    onSeekTo: (Long) -> Unit,
    onFetchLyrics: () -> Unit,
    onSelectLyricsSource: (LyricsSource) -> Unit,
    onOpenEditLyrics: () -> Unit,
    textScale: Float = 1.0f
) {
    val safeTextScale = textScale.coerceIn(0.85f, 1.35f)
    val content = lyricsState.lyricsContent
    val isSameSong = (lyricsState.songId == null || lyricsState.songId == song.id) &&
        lyricsState.queryTitle.trim().equals(song.title.trim(), ignoreCase = true)

    val validContent = if (isSameSong && content != null) content else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("miuix_lyrics_view")
    ) {
        when {
            lyricsState.isFetching && validContent == null -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp)
                    Text(
                        text = "Loading lyrics...",
                        color = Color.White.copy(alpha = 0.72f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            validContent != null && validContent.syncedLines.isNotEmpty() -> {
                val lines = validContent.syncedLines
                val currentPositionMs by rememberUpdatedState(positionMs)
                val activeIndex by remember(lines, playbackState.isPlaying) {
                    derivedStateOf {
                        findActiveSyncedLineIndex(
                            lines = lines,
                            positionMs = currentPositionMs,
                            lookaheadMs = if (playbackState.isPlaying) 180L else 0L
                        )
                    }
                }
                val listState = rememberLazyListState()
                var userScrolling by remember { mutableStateOf(false) }

                LaunchedEffect(listState.interactionSource) {
                    listState.interactionSource.interactions.collect { interaction ->
                        when (interaction) {
                            is DragInteraction.Start -> userScrolling = true
                            is DragInteraction.Stop, is DragInteraction.Cancel -> {
                                delay(2400L)
                                userScrolling = false
                            }
                        }
                    }
                }

                val reducedMotion = rememberReducedMotion()
                LaunchedEffect(activeIndex, userScrolling, lines.size) {
                    if (!userScrolling && activeIndex >= 0 && lines.isNotEmpty()) {
                        listState.smoothScrollToLyricIndex(
                            index = activeIndex.coerceIn(0, lines.lastIndex),
                            reducedMotion = reducedMotion,
                            focusFraction = 0.30f
                        )
                    }
                }

                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(top = 20.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .miuixScrollEndHaptic()
                        .lyricsEdgeFadeMask(topFade = 0.06f, bottomFade = 0.14f)
                ) {
                    itemsIndexed(
                        items = lines,
                        key = { idx, line -> "${idx}_${line.timeMs}" }
                    ) { idx, line ->
                        val isActive = idx == activeIndex
                        val distance = if (activeIndex >= 0) kotlin.math.abs(idx - activeIndex) else 0
                        val targetAlpha = if (userScrolling || activeIndex < 0) 0.72f else LINE_FALLOFF_ALPHA_PHONE.getOrElse(distance) { 0.28f }
                        val lineColor by animateColorAsState(
                            targetValue = if (isActive) Color.White else Color.White.copy(alpha = targetAlpha),
                            animationSpec = ExpressiveMotion.snappyTween(280, reducedMotion = reducedMotion),
                            label = "accordLyricColor"
                        )
                        val lineScale by animateFloatAsState(
                            targetValue = if (isActive) 1.02f else 0.96f,
                            animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.78f, stiffness = 340f),
                            label = "accordLyricScale"
                        )

                        Text(
                            text = line.text.ifBlank { "•••" },
                            color = lineColor,
                            fontSize = (26f * safeTextScale).sp,
                            lineHeight = (33f * safeTextScale).sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Start,
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem()
                                .graphicsLayer {
                                    scaleX = lineScale
                                    scaleY = lineScale
                                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                                }
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSeekTo(line.timeMs) }
                                .padding(vertical = 4.dp)
                                .testTag(if (isActive) "miuix_active_lyric_line" else "miuix_lyric_line_$idx")
                        )
                    }
                }
            }
            validContent != null && validContent.plainLyrics.isNotBlank() -> {
                val plainLines = remember(validContent.plainLyrics) {
                    validContent.plainLyrics.lines().filter { it.isNotBlank() }
                }
                LazyColumn(
                    contentPadding = PaddingValues(top = 18.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(plainLines) { _, line ->
                        Text(
                            text = line,
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = (22f * safeTextScale).sp,
                            lineHeight = (29f * safeTextScale).sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = lyricsState.errorMessage?.takeIf { it.isNotBlank() } ?: "No lyrics found for this track yet.",
                        color = Color.White.copy(alpha = 0.72f),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.18f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onFetchLyrics() }
                                .minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = "Fetch Lyrics",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenEditLyrics() }
                                .minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = "Paste / Edit",
                                color = Color.White.copy(alpha = 0.90f),
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(LyricsSource.AUTO, LyricsSource.LRCLIB, LyricsSource.NETEASE).forEach { src ->
                            FilterChip(
                                selected = lyricsState.selectedSource == src,
                                onClick = {
                                    onSelectLyricsSource(src)
                                    onFetchLyrics()
                                },
                                label = { Text(src.label) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AccordQueuePanel(
    playbackState: PlaybackUiState,
    onSelectQueueIndex: (Int) -> Unit
) {
    val queue = playbackState.queue
    if (queue.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("miuix_queue_view"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Up Next queue is empty.",
                color = Color.White.copy(alpha = 0.65f),
                style = MaterialTheme.typography.bodyLarge
            )
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxSize()
            .miuixScrollEndHaptic()
            .testTag("miuix_queue_view")
    ) {
        itemsIndexed(
            items = queue,
            key = { idx, item -> "${idx}_${item.id}" }
        ) { idx, item ->
            val isCurrent = idx == playbackState.currentIndex
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isCurrent) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.07f),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelectQueueIndex(idx) }
                    .minimumInteractiveComponentSize()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AlbumArtwork(
                        artUri = item.effectiveArtUri,
                        contentDescription = item.title,
                        shape = RoundedCornerShape(8.dp),
                        iconSize = 18.dp,
                        allowAnimation = false,
                        modifier = Modifier.size(42.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            color = Color.White,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.artist,
                            color = Color.White.copy(alpha = 0.62f),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (isCurrent) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = "Now playing",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuoteBubbleLyricsIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val bubbleW = w * 0.88f
        val bubbleH = h * 0.68f
        val left = (w - bubbleW) / 2f
        val top = h * 0.12f

        val bubblePath = Path().apply {
            addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    left = left,
                    top = top,
                    right = left + bubbleW,
                    bottom = top + bubbleH,
                    cornerRadius = CornerRadius(w * 0.20f, w * 0.20f)
                )
            )
            // Subtle bottom-left speech tail
            moveTo(left + bubbleW * 0.26f, top + bubbleH - 1f)
            lineTo(left + bubbleW * 0.16f, top + bubbleH + h * 0.17f)
            lineTo(left + bubbleW * 0.45f, top + bubbleH - 1f)
            close()
        }
        drawPath(path = bubblePath, color = tint)

        // Two subtle quote marks punched out visually using dark translucent dots
        val dotColor = Color(0xFF1A1B1E)
        val dotR = w * 0.085f
        val dotY = top + bubbleH * 0.46f
        drawCircle(color = dotColor, radius = dotR, center = Offset(left + bubbleW * 0.36f, dotY))
        drawCircle(color = dotColor, radius = dotR, center = Offset(left + bubbleW * 0.64f, dotY))
    }
}

@Composable
private fun MiuixAudioTuningDialog(
    speed: Float,
    pitch: Float,
    onSpeedChange: (Float) -> Unit,
    onPitchChange: (Float) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Audio Tuning") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = String.format(Locale.US, "Playback Speed: %.2fx", speed.coerceIn(0.5f, 2.0f)),
                    style = MaterialTheme.typography.titleSmall
                )
                Slider(
                    value = speed.coerceIn(0.5f, 2.0f),
                    onValueChange = onSpeedChange,
                    valueRange = 0.5f..2.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                    )
                )
                Text(
                    text = String.format(Locale.US, "Pitch: %.2fx", pitch.coerceIn(0.5f, 2.0f)),
                    style = MaterialTheme.typography.titleSmall
                )
                Slider(
                    value = pitch.coerceIn(0.5f, 2.0f),
                    onValueChange = onPitchChange,
                    valueRange = 0.5f..2.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onReset) {
                Text("Reset 1.0x")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

@Composable
private fun MiuixEditLyricsDialog(
    initialText: String,
    hasExistingLyrics: Boolean,
    onSave: (String) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {
    var draft by remember(initialText) { mutableStateOf(initialText) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Lyrics") },
        text = {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                label = { Text("Paste LRC or plain lyrics") },
                minLines = 6,
                maxLines = 12,
                modifier = Modifier.fillMaxWidth()
            )
        },
        dismissButton = {
            Row {
                if (hasExistingLyrics) {
                    TextButton(onClick = onClear) { Text("Clear") }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
        confirmButton = {
            TextButton(
                enabled = draft.isNotBlank(),
                onClick = { onSave(draft) }
            ) {
                Text("Save")
            }
        }
    )
}

private fun computeAccordTopColor(palette: AlbumArtPalette?): Color {
    if (palette == null) return Color(0xFF1F2124)
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(
        android.graphics.Color.rgb(
            (palette.vibrant.red * 255f).toInt().coerceIn(0, 255),
            (palette.vibrant.green * 255f).toInt().coerceIn(0, 255),
            (palette.vibrant.blue * 255f).toInt().coerceIn(0, 255)
        ),
        hsv
    )
    if (hsv[1] < 0.10f) {
        return Color(0xFF232528)
    }
    hsv[1] = hsv[1].coerceIn(0.45f, 0.85f)
    hsv[2] = hsv[2].coerceIn(0.28f, 0.44f)
    return Color(android.graphics.Color.HSVToColor(hsv))
}

private fun computeAccordBloomColor(palette: AlbumArtPalette?): Color {
    if (palette == null) return Color(0xFF565960)
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(
        android.graphics.Color.rgb(
            (palette.vibrant.red * 255f).toInt().coerceIn(0, 255),
            (palette.vibrant.green * 255f).toInt().coerceIn(0, 255),
            (palette.vibrant.blue * 255f).toInt().coerceIn(0, 255)
        ),
        hsv
    )
    if (hsv[1] < 0.10f) {
        return Color(0xFF5C6066)
    }
    hsv[1] = hsv[1].coerceIn(0.55f, 0.90f)
    hsv[2] = hsv[2].coerceIn(0.42f, 0.58f)
    return Color(android.graphics.Color.HSVToColor(hsv))
}

private fun computeAccordBottomColor(palette: AlbumArtPalette?): Color {
    if (palette == null) return Color(0xFF0C0D0F)
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(
        android.graphics.Color.rgb(
            (palette.seed.red * 255f).toInt().coerceIn(0, 255),
            (palette.seed.green * 255f).toInt().coerceIn(0, 255),
            (palette.seed.blue * 255f).toInt().coerceIn(0, 255)
        ),
        hsv
    )
    if (hsv[1] < 0.10f) {
        return Color(0xFF0E0F12)
    }
    hsv[1] = hsv[1].coerceIn(0.52f, 0.88f)
    hsv[2] = 0.13f
    return Color(android.graphics.Color.HSVToColor(hsv))
}
