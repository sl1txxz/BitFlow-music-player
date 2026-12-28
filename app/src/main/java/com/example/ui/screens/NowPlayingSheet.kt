package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.util.LruCache
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode as AnimRepeatMode
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.graphics.get
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.SongEntity
import com.example.data.lyrics.LyricsContent
import com.example.data.lyrics.LyricsSource
import com.example.data.model.RepeatMode
import com.example.data.preferences.NowPlayingBackdropStyle
import com.example.data.preferences.NowPlayingButtonOrder
import com.example.data.preferences.NowPlayingControlsAlignment
import com.example.data.preferences.NowPlayingControlsPlacement
import com.example.data.preferences.NowPlayingLookSettings
import com.example.data.preferences.NowPlayingLyricsPlacement
import com.example.data.preferences.NowPlayingPlayButtonShape
import com.example.data.preferences.NowPlayingSeekBarStyle
import com.example.player.PlaybackProgress
import com.example.player.PlaybackUiState
import com.example.ui.LyricsUiState
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.CopyPlayerSettingsDialog
import com.example.ui.components.CustomBackgroundLayer
import com.example.data.tags.EditableAudioTags
import com.example.data.tags.TagWriteOutcome
import com.example.ui.components.EditTrackMetadataDialog
import com.example.ui.components.ExpressiveConnectedButtonGroup
import com.example.ui.components.LocalCustomBackgroundConfig
import com.example.ui.components.PlayerProfileQuickActionsRow
import com.example.ui.components.PlayerProfileSelectorRow
import com.example.ui.components.formatDuration
import com.example.ui.theme.AlbumArtPalette
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.GoogleSansRoundedBoldFontFamily
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.LocalPlaybackProgress
import com.example.ui.theme.MiniPlayerDefaultBerry
import com.example.ui.theme.NowPlayingBerryBase
import com.example.ui.theme.NowPlayingBerryDeep
import com.example.ui.theme.NowPlayingControlSurface
import com.example.ui.theme.NowPlayingDockBackground
import com.example.ui.theme.NowPlayingDockButton
import com.example.ui.theme.NowPlayingAccentMode
import com.example.ui.theme.NowPlayingLook
import com.example.ui.theme.NowPlayingPlayIcon
import com.example.ui.theme.NowPlayingPlaySurface
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.buildExpressiveNowPlayingPalette
import com.example.ui.theme.extractAlbumArtPalette
import com.example.ui.theme.rememberReducedMotion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MiniPlayerBar(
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
    val miniSwipeState = rememberHorizontalSwipeSkipState(thresholdDp = 56.dp, maxDragDp = 96.dp)

    var targetTint by remember(song.id) { mutableStateOf(MiniPlayerDefaultBerry) }
    LaunchedEffect(song.effectiveArtUri) {
        targetTint = extractDarkTintFromArt(context, song.effectiveArtUri) ?: MiniPlayerDefaultBerry
    }
    val miniBarColor by animateColorAsState(
        targetValue = targetTint,
        animationSpec = ExpressiveMotion.snappyTween(260, reducedMotion = reducedMotion),
        label = "miniPlayerTint"
    )

    val containerSharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "mini_to_now_playing_${song.id}"),
                animatedVisibilityScope = animatedVisibilityScope,
                enter = fadeIn(ExpressiveMotion.snappyTween(220, reducedMotion = reducedMotion)),
                exit = fadeOut(ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion)),
                boundsTransform = ExpressiveMotion.miniPlayerBoundsTransform(reducedMotion),
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(20.dp))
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
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(12.dp))
            )
        }
    } else {
        Modifier
    }

    val density = LocalDensity.current
    Box(
        modifier = modifier.fillMaxWidth()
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
            shape = RoundedCornerShape(22.dp),
            color = miniBarColor,
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    translationX = miniSwipeState.offsetX.value * 0.72f
                }
                .then(containerSharedModifier)
                .clip(RoundedCornerShape(22.dp))
                .horizontalSwipeToSkip(
                    state = miniSwipeState,
                    reducedMotion = reducedMotion,
                    onSkipNext = onSkipNext,
                    onSkipPrevious = onSkipPrevious
                )
                .clickable(onClick = onExpand)
                .testTag("mini_player_bar")
        ) {
            Column {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = 1f - miniSwipeState.progress * 0.14f
                            }
                            .padding(start = 12.dp, end = 10.dp, top = 10.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                AlbumArtwork(
                    artUri = song.effectiveArtUri,
                    contentDescription = song.title,
                    shape = RoundedCornerShape(10.dp),
                    iconSize = 22.dp,
                    allowAnimation = true,
                    modifier = Modifier
                        .size(44.dp)
                        .then(artworkSharedModifier)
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
                    animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
                    label = "miniPlayCorner"
                )
                val miniPlayScale by animateFloatAsState(
                    targetValue = if (miniPlayPressed) 0.86f else 1f,
                    animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
                    label = "miniPlayScale"
                )
                val miniPlayAlpha by animateFloatAsState(
                    targetValue = if (miniPlayPressed) 0.85f else 1f,
                    animationSpec = ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion),
                    label = "miniPlayAlpha"
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .graphicsLayer {
                            scaleX = miniPlayScale
                            scaleY = miniPlayScale
                            alpha = miniPlayAlpha
                        }
                        .clip(RoundedCornerShape(miniPlayCorner))
                        .clickable(
                            interactionSource = miniPlayInteraction,
                            indication = androidx.compose.material3.ripple(),
                            onClick = {
                                echoXHaptics.perform(EchoXHapticAction.PLAY_PAUSE)
                                onTogglePlayPause()
                            }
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
                            AnimatedContent(
                                targetState = playbackState.isPlaying,
                                transitionSpec = {
                                    (scaleIn(initialScale = 0.82f, animationSpec = ExpressiveMotion.snappyTween(170, reducedMotion = reducedMotion)) +
                                        fadeIn(ExpressiveMotion.snappyTween(150, reducedMotion = reducedMotion))) togetherWith
                                        (scaleOut(targetScale = 0.82f, animationSpec = ExpressiveMotion.snappyTween(120, reducedMotion = reducedMotion)) +
                                            fadeOut(ExpressiveMotion.snappyTween(120, reducedMotion = reducedMotion)))
                                },
                                label = "miniPlayIcon"
                            ) { playing ->
                                Icon(
                                    imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (playing) "Pause" else "Play",
                                    tint = NowPlayingPlayIcon,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                // Translucent circular Skip Next button
                val miniNextInteraction = remember { MutableInteractionSource() }
                val miniNextPressed by miniNextInteraction.collectIsPressedAsState()
                val miniNextScale by animateFloatAsState(
                    targetValue = if (miniNextPressed) 0.86f else 1f,
                    animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
                    label = "miniNextScale"
                )
                val miniNextAlpha by animateFloatAsState(
                    targetValue = if (miniNextPressed) 0.82f else 1f,
                    animationSpec = ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion),
                    label = "miniNextAlpha"
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .graphicsLayer {
                            scaleX = miniNextScale
                            scaleY = miniNextScale
                            alpha = miniNextAlpha
                        }
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = miniNextInteraction,
                            indication = androidx.compose.material3.ripple(),
                            onClick = {
                                echoXHaptics.perform(EchoXHapticAction.TRACK_SKIP)
                                onSkipNext()
                            }
                        )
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
            }
            MiniPlayerProgressIndicator(playbackState = playbackState)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun NowPlayingOverlay(
    playbackState: PlaybackUiState,
    favoriteSong: Boolean,
    lyricsState: LyricsUiState = LyricsUiState(),
    isExpanded: Boolean = true,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    nowPlayingLook: NowPlayingLook = NowPlayingLook.DEFAULT,
    onNowPlayingLookChange: (NowPlayingLook) -> Unit = {},
    albumArtScale: Float = 1.0f,
    onAlbumArtScaleChange: (Float) -> Unit = {},
    albumArtHorizontalAlign: Float = 0f,
    onAlbumArtHorizontalAlignChange: (Float) -> Unit = {},
    albumArtVerticalAlign: Float = 0f,
    onAlbumArtVerticalAlignChange: (Float) -> Unit = {},
    controlsPlacement: NowPlayingControlsPlacement = NowPlayingControlsPlacement.BELOW_SEEK_BAR,
    onControlsPlacementChange: (NowPlayingControlsPlacement) -> Unit = {},
    controlsAlignment: NowPlayingControlsAlignment = NowPlayingControlsAlignment.CENTER,
    onControlsAlignmentChange: (NowPlayingControlsAlignment) -> Unit = {},
    buttonOrder: NowPlayingButtonOrder = NowPlayingButtonOrder.PREV_PLAY_NEXT,
    onButtonOrderChange: (NowPlayingButtonOrder) -> Unit = {},
    controlsAlpha: Float = 1.0f,
    onControlsAlphaChange: (Float) -> Unit = {},
    lyricsPlacement: NowPlayingLyricsPlacement = NowPlayingLyricsPlacement.BELOW_SEEK_BAR,
    onLyricsPlacementChange: (NowPlayingLyricsPlacement) -> Unit = {},
    lyricsAlignment: NowPlayingControlsAlignment = NowPlayingControlsAlignment.LEFT,
    onLyricsAlignmentChange: (NowPlayingControlsAlignment) -> Unit = {},
    artCornerRadiusDp: Float = 28f,
    onArtCornerRadiusDpChange: (Float) -> Unit = {},
    showArtShadow: Boolean = true,
    onShowArtShadowChange: (Boolean) -> Unit = {},
    titleAlignment: NowPlayingControlsAlignment = NowPlayingControlsAlignment.CENTER,
    onTitleAlignmentChange: (NowPlayingControlsAlignment) -> Unit = {},
    showLyricsPreview: Boolean = true,
    onShowLyricsPreviewChange: (Boolean) -> Unit = {},
    showBottomDock: Boolean = true,
    onShowBottomDockChange: (Boolean) -> Unit = {},
    showSeekTimes: Boolean = true,
    onShowSeekTimesChange: (Boolean) -> Unit = {},
    showAmbientGlow: Boolean = true,
    onShowAmbientGlowChange: (Boolean) -> Unit = {},
    seekBarStyle: NowPlayingSeekBarStyle = NowPlayingSeekBarStyle.WAVY,
    onSeekBarStyleChange: (NowPlayingSeekBarStyle) -> Unit = {},
    controlScale: Float = 1.0f,
    onControlScaleChange: (Float) -> Unit = {},
    cardCornerRadiusDp: Float = 22f,
    onCardCornerRadiusDpChange: (Float) -> Unit = {},
    elementSpacingDp: Float = 10f,
    onElementSpacingDpChange: (Float) -> Unit = {},
    titleScale: Float = 1.0f,
    onTitleScaleChange: (Float) -> Unit = {},
    showAlbumName: Boolean = false,
    onShowAlbumNameChange: (Boolean) -> Unit = {},
    showTrackBadge: Boolean = false,
    onShowTrackBadgeChange: (Boolean) -> Unit = {},
    showHeaderThemeToggle: Boolean = true,
    onShowHeaderThemeToggleChange: (Boolean) -> Unit = {},
    nowPlayingAccentMode: NowPlayingAccentMode = NowPlayingAccentMode.ALBUM_ART,
    onNowPlayingAccentModeChange: (NowPlayingAccentMode) -> Unit = {},
    cardStyleFullWidthSeekBar: Boolean = true,
    onCardStyleFullWidthSeekBarChange: (Boolean) -> Unit = {},
    showRemainingTime: Boolean = false,
    onShowRemainingTimeChange: (Boolean) -> Unit = {},
    playButtonShape: NowPlayingPlayButtonShape = NowPlayingPlayButtonShape.ROUNDED,
    onPlayButtonShapeChange: (NowPlayingPlayButtonShape) -> Unit = {},
    backdropStyle: NowPlayingBackdropStyle = NowPlayingBackdropStyle.GRADIENT,
    onBackdropStyleChange: (NowPlayingBackdropStyle) -> Unit = {},
    showArtistName: Boolean = true,
    onShowArtistNameChange: (Boolean) -> Unit = {},
    showFavoriteButton: Boolean = true,
    onShowFavoriteButtonChange: (Boolean) -> Unit = {},
    showSecondaryControls: Boolean = true,
    onShowSecondaryControlsChange: (Boolean) -> Unit = {},
    showVolumeSlider: Boolean = true,
    onShowVolumeSliderChange: (Boolean) -> Unit = {},
    lyricsTextScale: Float = 1.0f,
    onLyricsTextScaleChange: (Float) -> Unit = {},
    playPauseArtZoom: Boolean = true,
    onPlayPauseArtZoomChange: (Boolean) -> Unit = {},
    isDarkTheme: Boolean = true,
    onToggleThemeMode: () -> Unit = {},
    onResetLayoutCustomization: () -> Unit = {},
    onApplyLayoutCustomization: ((NowPlayingCustomizationDraft) -> Unit)? = null,
    perPlayerSettings: Map<NowPlayingLook, NowPlayingLookSettings> = emptyMap(),
    onApplyAllPlayerCustomizations: ((Map<NowPlayingLook, NowPlayingLookSettings>) -> Unit)? = null,
    onNotifyMessage: ((String) -> Unit)? = null,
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
    onEditTrackTags: (
        songId: Long,
        tags: EditableAudioTags,
        newCoverUri: android.net.Uri?,
        deleteArtwork: Boolean,
        writeToFile: Boolean,
        refetchLyrics: Boolean,
        onResult: (TagWriteOutcome) -> Unit
    ) -> Unit = { _, _, _, _, _, _, onResult ->
        onResult(TagWriteOutcome.Success(wroteEmbeddedFile = false, message = "Saved tags"))
    },
    onCommitPendingTagWrite: (
        pending: TagWriteOutcome.RequiresWritePermission,
        songId: Long,
        tags: EditableAudioTags,
        newCoverUri: android.net.Uri?,
        deleteArtwork: Boolean,
        refetchLyrics: Boolean
    ) -> Unit = { _, _, _, _, _, _ -> },
    lyricsOffsetMs: Long = 0L,
    onAdjustLyricsOffset: (Long) -> Unit = {},
    onResetLyricsOffset: () -> Unit = {},
    lyricsRomanizationEnabled: Boolean = false,
    onToggleLyricsRomanization: (Boolean) -> Unit = {},
    onOpenEqualizer: () -> Unit = {}
) {
    val song = playbackState.currentSong ?: return
    val reducedMotion = rememberReducedMotion()
    val echoXHaptics = LocalEchoXHaptics.current
    val rawTogglePlayPause = onTogglePlayPause
    val rawSkipNext = onSkipNext
    val rawSkipPrevious = onSkipPrevious
    val rawToggleShuffle = onToggleShuffle
    val rawCycleRepeat = onCycleRepeat
    val rawToggleFavorite = onToggleFavorite
    val onTogglePlayPause: () -> Unit = {
        echoXHaptics.perform(EchoXHapticAction.PLAY_PAUSE)
        rawTogglePlayPause()
    }
    val onSkipNext: () -> Unit = {
        echoXHaptics.perform(EchoXHapticAction.TRACK_SKIP)
        rawSkipNext()
    }
    val onSkipPrevious: () -> Unit = {
        echoXHaptics.perform(EchoXHapticAction.TRACK_SKIP)
        rawSkipPrevious()
    }
    val onToggleShuffle: () -> Unit = {
        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
        rawToggleShuffle()
    }
    val onCycleRepeat: () -> Unit = {
        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
        rawCycleRepeat()
    }
    val onToggleFavorite: (SongEntity) -> Unit = { target ->
        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
        rawToggleFavorite(target)
    }
    val scope = rememberCoroutineScope()
    var showLyricsPanel by rememberSaveable { mutableStateOf(false) }

    val containerSharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "mini_to_now_playing_${song.id}"),
                animatedVisibilityScope = animatedVisibilityScope,
                enter = fadeIn(ExpressiveMotion.snappyTween(220, reducedMotion = reducedMotion)),
                exit = fadeOut(ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion)),
                boundsTransform = ExpressiveMotion.miniPlayerBoundsTransform(reducedMotion),
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(20.dp))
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
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(20.dp))
            )
        }
    } else {
        Modifier
    }

    val dismissDragY = remember { Animatable(0f) }
    var dismissDragAccumY by remember { mutableFloatStateOf(0f) }
    var dismissDragJob by remember { mutableStateOf<Job?>(null) }
    var containerHeightPx by remember { mutableFloatStateOf(0f) }
    val densityForDismiss = LocalDensity.current
    val dismissThresholdPx = with(densityForDismiss) { 108.dp.toPx() }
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
    LaunchedEffect(showLyricsPanel) {
        if (showLyricsPanel && (dismissDragY.value != 0f || dismissDragAccumY != 0f)) {
            dismissDragJob?.cancel()
            dismissDragJob = null
            dismissDragAccumY = 0f
            dismissDragY.snapTo(0f)
        }
    }

    val context = LocalContext.current
    var showQueueSheet by remember { mutableStateOf(false) }
    val queueBackdropScale by animateFloatAsState(
        targetValue = if (showQueueSheet) 0.90f else 1f,
        animationSpec = if (reducedMotion) snap() else ExpressiveMotion.sheetRiseSpring(reducedMotion = false),
        label = "queueBackdropScale"
    )
    var audioMenuExpanded by remember { mutableStateOf(false) }
    var showCustomizeSheet by remember { mutableStateOf(false) }
    var showCopyPlayerDialog by remember { mutableStateOf(false) }
    var editorTargetLook by remember { mutableStateOf(nowPlayingLook) }
    var pendingActiveLook by remember { mutableStateOf<NowPlayingLook?>(null) }
    var customizeDraftsMap by remember { mutableStateOf<Map<NowPlayingLook, NowPlayingCustomizationDraft>>(emptyMap()) }
    var customizeInitialMap by remember { mutableStateOf<Map<NowPlayingLook, NowPlayingCustomizationDraft>>(emptyMap()) }
    var customizeDidReset by remember { mutableStateOf(false) }
    var peekFullScreen by remember { mutableStateOf(false) }
    var showEditTrackInfoDialog by remember { mutableStateOf(false) }
    var showTagEditorSheet by remember { mutableStateOf(false) }
    var showLayoutPickerDialog by remember { mutableStateOf(false) }
    var isScrubbingSeekBar by remember { mutableStateOf(false) }
    var playerSubPaneOpen by remember(nowPlayingLook) { mutableStateOf(false) }
    LaunchedEffect(nowPlayingLook) {
        isScrubbingSeekBar = false
    }

    val committedSnapshot = NowPlayingCustomizationDraft(
        nowPlayingLook = nowPlayingLook,
        albumArtScale = albumArtScale,
        albumArtHorizontalAlign = albumArtHorizontalAlign,
        albumArtVerticalAlign = albumArtVerticalAlign,
        controlsPlacement = controlsPlacement,
        controlsAlignment = controlsAlignment,
        buttonOrder = buttonOrder,
        controlsAlpha = controlsAlpha,
        lyricsPlacement = lyricsPlacement,
        lyricsAlignment = lyricsAlignment,
        artCornerRadiusDp = artCornerRadiusDp,
        showArtShadow = showArtShadow,
        titleAlignment = titleAlignment,
        showLyricsPreview = showLyricsPreview,
        showBottomDock = showBottomDock,
        showSeekTimes = showSeekTimes,
        showAmbientGlow = showAmbientGlow,
        seekBarStyle = seekBarStyle,
        controlScale = controlScale,
        cardCornerRadiusDp = cardCornerRadiusDp,
        elementSpacingDp = elementSpacingDp,
        titleScale = titleScale,
        showAlbumName = showAlbumName,
        showTrackBadge = showTrackBadge,
        showHeaderThemeToggle = showHeaderThemeToggle,
        nowPlayingAccentMode = nowPlayingAccentMode,
        cardStyleFullWidthSeekBar = cardStyleFullWidthSeekBar,
        showRemainingTime = showRemainingTime,
        playButtonShape = playButtonShape,
        backdropStyle = backdropStyle,
        showArtistName = showArtistName,
        showFavoriteButton = showFavoriteButton,
        showSecondaryControls = showSecondaryControls,
        showVolumeSlider = showVolumeSlider,
        lyricsTextScale = lyricsTextScale,
        playPauseArtZoom = playPauseArtZoom
    )

    val baselineForLook: (NowPlayingLook) -> NowPlayingCustomizationDraft = { look ->
        val saved = perPlayerSettings[look]
        if (saved != null) saved.toDraft(look) else committedSnapshot.copy(nowPlayingLook = look)
    }

    val liveDraft = if (showCustomizeSheet) {
        customizeDraftsMap[editorTargetLook] ?: customizeInitialMap[editorTargetLook] ?: baselineForLook(editorTargetLook)
    } else {
        committedSnapshot
    }

    val selectEditorLook: (NowPlayingLook, Boolean) -> Unit = { look, switchActive ->
        if (customizeInitialMap[look] == null) {
            customizeInitialMap = customizeInitialMap + (look to baselineForLook(look))
        }
        val nextDraft = customizeDraftsMap[look] ?: customizeInitialMap[look] ?: baselineForLook(look)
        customizeDraftsMap = customizeDraftsMap + (look to nextDraft)
        editorTargetLook = look
        if (switchActive) {
            pendingActiveLook = look
        }
    }

    LaunchedEffect(nowPlayingLook) {
        if (!showCustomizeSheet) {
            editorTargetLook = nowPlayingLook
        }
    }
    LaunchedEffect(isExpanded) {
        if (!isExpanded && showCustomizeSheet) {
            showCustomizeSheet = false
            showCopyPlayerDialog = false
            customizeDraftsMap = emptyMap()
            customizeInitialMap = emptyMap()
            pendingActiveLook = null
            customizeDidReset = false
            peekFullScreen = false
        }
    }

    val hasPendingCustomizeChanges = showCustomizeSheet && (
        (pendingActiveLook != null && pendingActiveLook != nowPlayingLook) ||
            customizeDraftsMap.any { (look, draft) ->
                val initial = customizeInitialMap[look] ?: baselineForLook(look)
                draft.hasChangesComparedTo(initial)
            }
        )

    val openCustomizeEditor: () -> Unit = {
        val initialMap = NowPlayingLook.entries.associateWith { look ->
            if (look == nowPlayingLook) committedSnapshot else baselineForLook(look)
        }
        customizeInitialMap = initialMap
        customizeDraftsMap = mapOf(nowPlayingLook to (initialMap[nowPlayingLook] ?: committedSnapshot))
        editorTargetLook = nowPlayingLook
        pendingActiveLook = null
        customizeDidReset = false
        peekFullScreen = false
        showCustomizeSheet = true
    }
    val cancelCustomizeEditor: () -> Unit = {
        showCustomizeSheet = false
        showCopyPlayerDialog = false
        customizeDraftsMap = emptyMap()
        customizeInitialMap = emptyMap()
        editorTargetLook = nowPlayingLook
        pendingActiveLook = null
        customizeDidReset = false
        peekFullScreen = false
    }
    val applyCustomizeEditor: () -> Unit = {
        val changedSettings = buildMap<NowPlayingLook, NowPlayingLookSettings> {
            customizeDraftsMap.forEach { (look, draft) ->
                val initial = customizeInitialMap[look] ?: baselineForLook(look)
                if (draft.hasChangesComparedTo(initial)) {
                    put(look, NowPlayingLookSettings.fromDraft(draft))
                }
            }
        }
        val activeSwitch = pendingActiveLook?.takeIf { it != nowPlayingLook }

        if (onApplyAllPlayerCustomizations != null) {
            if (changedSettings.isNotEmpty()) {
                onApplyAllPlayerCustomizations(changedSettings)
            }
            if (activeSwitch != null) {
                onNowPlayingLookChange(activeSwitch)
            }
        } else {
            val targetLook = activeSwitch ?: nowPlayingLook
            val draftToApply = (customizeDraftsMap[targetLook] ?: liveDraft).copy(nowPlayingLook = targetLook)
            val initial = customizeInitialMap[targetLook] ?: committedSnapshot
            if (onApplyLayoutCustomization != null) {
                onApplyLayoutCustomization(draftToApply)
            } else {
                val resetBaseline = NowPlayingCustomizationDraft.resetKeepingLook(initial.nowPlayingLook)
                if (customizeDidReset && targetLook == editorTargetLook) {
                    onResetLayoutCustomization()
                    commitDraftDiffCallbacks(
                        draft = draftToApply,
                        baseline = resetBaseline,
                        onNowPlayingLookChange = onNowPlayingLookChange,
                        onAlbumArtScaleChange = onAlbumArtScaleChange,
                        onAlbumArtHorizontalAlignChange = onAlbumArtHorizontalAlignChange,
                        onAlbumArtVerticalAlignChange = onAlbumArtVerticalAlignChange,
                        onControlsPlacementChange = onControlsPlacementChange,
                        onControlsAlignmentChange = onControlsAlignmentChange,
                        onButtonOrderChange = onButtonOrderChange,
                        onControlsAlphaChange = onControlsAlphaChange,
                        onLyricsPlacementChange = onLyricsPlacementChange,
                        onLyricsAlignmentChange = onLyricsAlignmentChange,
                        onArtCornerRadiusDpChange = onArtCornerRadiusDpChange,
                        onShowArtShadowChange = onShowArtShadowChange,
                        onTitleAlignmentChange = onTitleAlignmentChange,
                        onShowLyricsPreviewChange = onShowLyricsPreviewChange,
                        onShowBottomDockChange = onShowBottomDockChange,
                        onShowSeekTimesChange = onShowSeekTimesChange,
                        onShowAmbientGlowChange = onShowAmbientGlowChange,
                        onSeekBarStyleChange = onSeekBarStyleChange,
                        onControlScaleChange = onControlScaleChange,
                        onCardCornerRadiusDpChange = onCardCornerRadiusDpChange,
                        onElementSpacingDpChange = onElementSpacingDpChange,
                        onTitleScaleChange = onTitleScaleChange,
                        onShowAlbumNameChange = onShowAlbumNameChange,
                        onShowTrackBadgeChange = onShowTrackBadgeChange,
                        onShowHeaderThemeToggleChange = onShowHeaderThemeToggleChange,
                        onNowPlayingAccentModeChange = onNowPlayingAccentModeChange,
                        onCardStyleFullWidthSeekBarChange = onCardStyleFullWidthSeekBarChange,
                        onShowRemainingTimeChange = onShowRemainingTimeChange,
                        onPlayButtonShapeChange = onPlayButtonShapeChange,
                        onBackdropStyleChange = onBackdropStyleChange,
                        onShowArtistNameChange = onShowArtistNameChange,
                        onShowFavoriteButtonChange = onShowFavoriteButtonChange,
                        onShowSecondaryControlsChange = onShowSecondaryControlsChange,
                        onShowVolumeSliderChange = onShowVolumeSliderChange,
                        onLyricsTextScaleChange = onLyricsTextScaleChange,
                        onPlayPauseArtZoomChange = onPlayPauseArtZoomChange
                    )
                } else {
                    commitDraftDiffCallbacks(
                        draft = draftToApply,
                        baseline = initial,
                        onNowPlayingLookChange = onNowPlayingLookChange,
                        onAlbumArtScaleChange = onAlbumArtScaleChange,
                        onAlbumArtHorizontalAlignChange = onAlbumArtHorizontalAlignChange,
                        onAlbumArtVerticalAlignChange = onAlbumArtVerticalAlignChange,
                        onControlsPlacementChange = onControlsPlacementChange,
                        onControlsAlignmentChange = onControlsAlignmentChange,
                        onButtonOrderChange = onButtonOrderChange,
                        onControlsAlphaChange = onControlsAlphaChange,
                        onLyricsPlacementChange = onLyricsPlacementChange,
                        onLyricsAlignmentChange = onLyricsAlignmentChange,
                        onArtCornerRadiusDpChange = onArtCornerRadiusDpChange,
                        onShowArtShadowChange = onShowArtShadowChange,
                        onTitleAlignmentChange = onTitleAlignmentChange,
                        onShowLyricsPreviewChange = onShowLyricsPreviewChange,
                        onShowBottomDockChange = onShowBottomDockChange,
                        onShowSeekTimesChange = onShowSeekTimesChange,
                        onShowAmbientGlowChange = onShowAmbientGlowChange,
                        onSeekBarStyleChange = onSeekBarStyleChange,
                        onControlScaleChange = onControlScaleChange,
                        onCardCornerRadiusDpChange = onCardCornerRadiusDpChange,
                        onElementSpacingDpChange = onElementSpacingDpChange,
                        onTitleScaleChange = onTitleScaleChange,
                        onShowAlbumNameChange = onShowAlbumNameChange,
                        onShowTrackBadgeChange = onShowTrackBadgeChange,
                        onShowHeaderThemeToggleChange = onShowHeaderThemeToggleChange,
                        onNowPlayingAccentModeChange = onNowPlayingAccentModeChange,
                        onCardStyleFullWidthSeekBarChange = onCardStyleFullWidthSeekBarChange,
                        onShowRemainingTimeChange = onShowRemainingTimeChange,
                        onPlayButtonShapeChange = onPlayButtonShapeChange,
                        onBackdropStyleChange = onBackdropStyleChange,
                        onShowArtistNameChange = onShowArtistNameChange,
                        onShowFavoriteButtonChange = onShowFavoriteButtonChange,
                        onShowSecondaryControlsChange = onShowSecondaryControlsChange,
                        onShowVolumeSliderChange = onShowVolumeSliderChange,
                        onLyricsTextScaleChange = onLyricsTextScaleChange,
                        onPlayPauseArtZoomChange = onPlayPauseArtZoomChange
                    )
                }
            }
        }
        if (changedSettings.isNotEmpty()) {
            val summary = if (changedSettings.size == 1) {
                "Saved ${changedSettings.keys.first().label} settings"
            } else {
                "Saved settings for ${changedSettings.size} players"
            }
            onNotifyMessage?.invoke(summary)
        }
        showCustomizeSheet = false
        showCopyPlayerDialog = false
        customizeDraftsMap = emptyMap()
        customizeInitialMap = emptyMap()
        editorTargetLook = activeSwitch ?: nowPlayingLook
        pendingActiveLook = null
        customizeDidReset = false
        peekFullScreen = false
    }

    BackHandler {
        if (showLyricsPanel) {
            showLyricsPanel = false
        } else {
            dismissDragJob?.cancel()
            dismissDragJob = null
            dismissDragAccumY = 0f
            scope.launch { dismissDragY.stop() }
            currentOnCollapse()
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

    var liveArtScale by remember { mutableFloatStateOf(liveDraft.albumArtScale.coerceIn(0.55f, 1.50f)) }
    LaunchedEffect(liveDraft.albumArtScale) {
        liveArtScale = liveDraft.albumArtScale.coerceIn(0.55f, 1.50f)
    }
    val handleArtScaleCommit: (Float) -> Unit = { scale ->
        liveArtScale = scale
        if (showCustomizeSheet) {
            customizeDraftsMap = customizeDraftsMap + (editorTargetLook to liveDraft.copy(albumArtScale = scale))
        } else {
            onAlbumArtScaleChange(scale)
        }
    }

    var extractedTint by remember(song.id) { mutableStateOf(NowPlayingBerryBase) }
    var albumArtPalette by remember(song.id) { mutableStateOf<AlbumArtPalette?>(null) }
    LaunchedEffect(song.effectiveArtUri) {
        extractedTint = extractDarkTintFromArt(context, song.effectiveArtUri) ?: NowPlayingBerryBase
        albumArtPalette = extractAlbumArtPalette(context, song.effectiveArtUri)
    }

    val animatedBaseBg by animateColorAsState(
        targetValue = extractedTint,
        animationSpec = ExpressiveMotion.snappyTween(260, reducedMotion = reducedMotion),
        label = "nowPlayingBg"
    )
    val deeperTint = remember(animatedBaseBg) {
        Color(
            red = (animatedBaseBg.red * 0.78f).coerceIn(0f, 1f),
            green = (animatedBaseBg.green * 0.78f).coerceIn(0f, 1f),
            blue = (animatedBaseBg.blue * 0.78f).coerceIn(0f, 1f),
            alpha = 1f
        )
    }

    val fallbackColorScheme = MaterialTheme.colorScheme
    val rawExpressivePalette = remember(albumArtPalette, fallbackColorScheme, liveDraft.nowPlayingAccentMode) {
        buildExpressiveNowPlayingPalette(albumArtPalette, fallbackColorScheme, liveDraft.nowPlayingAccentMode)
    }
    val rawCardStylePalette = remember(albumArtPalette, fallbackColorScheme, isDarkTheme, liveDraft.nowPlayingAccentMode) {
        buildCardStylePalette(albumArtPalette, fallbackColorScheme, isDarkTheme, liveDraft.nowPlayingAccentMode)
    }
    val expBgTop by animateColorAsState(
        rawExpressivePalette.bgTop,
        ExpressiveMotion.snappyTween(280, reducedMotion = reducedMotion),
        label = "expBgTop"
    )
    val expBgBottom by animateColorAsState(
        rawExpressivePalette.bgBottom,
        ExpressiveMotion.snappyTween(280, reducedMotion = reducedMotion),
        label = "expBgBottom"
    )
    val expPillAccent by animateColorAsState(
        rawExpressivePalette.pillAccent,
        ExpressiveMotion.snappyTween(280, reducedMotion = reducedMotion),
        label = "expPillAccent"
    )
    val expOnPillAccent by animateColorAsState(
        rawExpressivePalette.onPillAccent,
        ExpressiveMotion.snappyTween(280, reducedMotion = reducedMotion),
        label = "expOnPillAccent"
    )
    val expMenuBg by animateColorAsState(
        rawExpressivePalette.menuBg,
        ExpressiveMotion.snappyTween(280, reducedMotion = reducedMotion),
        label = "expMenuBg"
    )

    val isExpressiveLook = liveDraft.nowPlayingLook == NowPlayingLook.EXPRESSIVE
    val isExpressivePlusLook = liveDraft.nowPlayingLook == NowPlayingLook.EXPRESSIVE_PLUS
    val isCardStyleLook = liveDraft.nowPlayingLook == NowPlayingLook.CARD_STYLE
    val isExteraLook = liveDraft.nowPlayingLook == NowPlayingLook.EXTERA
    val isEditorialLook = liveDraft.nowPlayingLook == NowPlayingLook.EDITORIAL
    val isPosterLook = liveDraft.nowPlayingLook == NowPlayingLook.POSTER
    val isShiftLook = liveDraft.nowPlayingLook == NowPlayingLook.SHIFT
    val isAccordLook = liveDraft.nowPlayingLook == NowPlayingLook.ACCORD
    val isLightCardStyle = isCardStyleLook && !isDarkTheme
    val useLightMenuChrome = isLightCardStyle || ((isExteraLook || isEditorialLook) && !isDarkTheme)
    val hasRichPaletteLook = isExpressiveLook || isExpressivePlusLook
    val customBg = LocalCustomBackgroundConfig.current
    val useCustomBgInNowPlaying = customBg.isActive && customBg.applyToNowPlaying
    val isPureBlackBackdrop = liveDraft.backdropStyle == NowPlayingBackdropStyle.PURE_BLACK && !useCustomBgInNowPlaying
    val useArtBlurBackdrop = liveDraft.backdropStyle == NowPlayingBackdropStyle.ART_BLUR && !useCustomBgInNowPlaying && !song.effectiveArtUri.isNullOrBlank()
    val bgBrush = remember(
        liveDraft.nowPlayingLook,
        expBgTop,
        expBgBottom,
        animatedBaseBg,
        deeperTint,
        rawCardStylePalette.background,
        useCustomBgInNowPlaying,
        liveDraft.backdropStyle,
        isDarkTheme
    ) {
        when {
            liveDraft.backdropStyle == NowPlayingBackdropStyle.PURE_BLACK && !useCustomBgInNowPlaying -> Brush.verticalGradient(
                colors = listOf(Color.Black, Color.Black)
            )
            liveDraft.backdropStyle == NowPlayingBackdropStyle.ART_BLUR && !useCustomBgInNowPlaying -> Brush.verticalGradient(
                colors = listOf(Color.Black.copy(alpha = 0.36f), Color.Black.copy(alpha = 0.68f))
            )
            useCustomBgInNowPlaying -> when (liveDraft.nowPlayingLook) {
                NowPlayingLook.EXPRESSIVE -> Brush.verticalGradient(
                    colors = listOf(expBgTop.copy(alpha = 0.56f), expBgBottom.copy(alpha = 0.68f))
                )
                NowPlayingLook.EXPRESSIVE_PLUS -> Brush.verticalGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.58f))
                )
                NowPlayingLook.CARD_STYLE -> Brush.verticalGradient(
                    colors = listOf(
                        rawCardStylePalette.background.copy(alpha = 0.42f),
                        rawCardStylePalette.background.copy(alpha = 0.58f)
                    )
                )
                NowPlayingLook.EXTERA -> Brush.verticalGradient(
                    colors = listOf(
                        (if (isDarkTheme) Color(0xFF141413) else Color(0xFFF6F5F3)).copy(alpha = 0.42f),
                        (if (isDarkTheme) Color(0xFF0E0E0D) else Color(0xFFECEAE7)).copy(alpha = 0.62f)
                    )
                )
                NowPlayingLook.EDITORIAL -> Brush.verticalGradient(
                    colors = listOf(
                        (if (isDarkTheme) Color(0xFF1A1416) else Color(0xFFF4EFEA)).copy(alpha = 0.45f),
                        (if (isDarkTheme) Color(0xFF140F11) else Color(0xFFEDE6DF)).copy(alpha = 0.62f)
                    )
                )
                NowPlayingLook.POSTER, NowPlayingLook.SHIFT -> Brush.verticalGradient(
                    colors = listOf(
                        expBgTop.copy(alpha = 0.48f),
                        Color(0xFF141417).copy(alpha = 0.72f)
                    )
                )
                NowPlayingLook.ACCORD -> Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0E1715).copy(alpha = 0.56f),
                        expBgTop.copy(alpha = 0.44f),
                        Color(0xFF0A0D0E).copy(alpha = 0.72f)
                    )
                )
                NowPlayingLook.DEFAULT -> Brush.verticalGradient(
                    colors = listOf(
                        animatedBaseBg.copy(alpha = 0.52f),
                        deeperTint.copy(alpha = 0.60f),
                        NowPlayingBerryDeep.copy(alpha = 0.72f)
                    )
                )
            }
            else -> when (liveDraft.nowPlayingLook) {
                NowPlayingLook.EXPRESSIVE -> Brush.verticalGradient(colors = listOf(expBgTop, expBgBottom))
                NowPlayingLook.EXPRESSIVE_PLUS -> Brush.verticalGradient(colors = listOf(Color.Black, Color.Black))
                NowPlayingLook.CARD_STYLE -> Brush.verticalGradient(
                    colors = listOf(rawCardStylePalette.background, rawCardStylePalette.background)
                )
                NowPlayingLook.EXTERA -> {
                    val c = if (isDarkTheme) Color(0xFF171615) else Color(0xFFF8F7F5)
                    Brush.verticalGradient(colors = listOf(c, c))
                }
                NowPlayingLook.EDITORIAL -> {
                    val c = if (isDarkTheme) Color(0xFF1A1416) else Color(0xFFF4EFEA)
                    Brush.verticalGradient(colors = listOf(c, c))
                }
                NowPlayingLook.POSTER, NowPlayingLook.SHIFT -> Brush.verticalGradient(
                    colors = listOf(Color(0xFF18161C), Color(0xFF121216))
                )
                NowPlayingLook.ACCORD -> Brush.linearGradient(
                    colors = listOf(Color(0xFF0E1715), Color(0xFF101417), Color(0xFF0A0D0E))
                )
                NowPlayingLook.DEFAULT -> Brush.verticalGradient(colors = listOf(animatedBaseBg, deeperTint, NowPlayingBerryDeep))
            }
        }
    }
    val topBarButtonBg = when (liveDraft.nowPlayingLook) {
        NowPlayingLook.EXPRESSIVE -> Color.Black.copy(alpha = 0.30f)
        NowPlayingLook.EXPRESSIVE_PLUS -> Color.Black.copy(alpha = 0.46f)
        NowPlayingLook.CARD_STYLE -> rawCardStylePalette.cardSurface
        NowPlayingLook.EXTERA, NowPlayingLook.EDITORIAL, NowPlayingLook.POSTER, NowPlayingLook.SHIFT, NowPlayingLook.ACCORD -> Color.Transparent
        NowPlayingLook.DEFAULT -> NowPlayingControlSurface
    }
    val menuAccentColor = when {
        isCardStyleLook -> if (isLightCardStyle) lerp(rawCardStylePalette.playCard, Color.Black, 0.52f) else rawCardStylePalette.onActiveChipCard
        isExteraLook || isEditorialLook || isPosterLook || isShiftLook || isAccordLook -> expPillAccent
        hasRichPaletteLook -> expPillAccent
        else -> NowPlayingPlaySurface
    }
    val menuOnAccentColor = when {
        isCardStyleLook -> if (isLightCardStyle) Color.White else Color(0xFF062024)
        isExteraLook || isEditorialLook || isPosterLook || isShiftLook || isAccordLook -> expOnPillAccent
        hasRichPaletteLook -> expOnPillAccent
        else -> NowPlayingPlayIcon
    }
    val menuTextColor = if (useLightMenuChrome) Color(0xFF0E171A) else Color.White
    val menuMutedTextColor = if (useLightMenuChrome) Color(0xFF425459) else Color.White.copy(alpha = 0.78f)
    val menuDividerColor = if (useLightMenuChrome) Color.Black.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.12f)
    val menuUnselectedBg = if (useLightMenuChrome) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.14f)
    val menuBorderColor = if (useLightMenuChrome) Color.Black.copy(alpha = 0.09f) else Color.White.copy(alpha = 0.10f)
    val menuContainerColor = when {
        isCardStyleLook -> if (isLightCardStyle) Color(0xFFF3F7F7) else Color(0xFF15181A)
        isExteraLook || isEditorialLook -> if (isDarkTheme) Color(0xFF1E1D1C) else Color(0xFFF5F4F2)
        isPosterLook || isShiftLook || isAccordLook -> Color(0xFF1C1C22)
        isExpressivePlusLook -> Color(0xFF18181C)
        isExpressiveLook -> expMenuBg.copy(alpha = 1f)
        else -> NowPlayingDockBackground
    }

    val dragProgress = if (containerHeightPx > 0f) {
        (dismissDragY.value / (containerHeightPx * 0.42f)).coerceIn(0f, 1f)
    } else 0f
    val swipeScale = 1f - dragProgress * 0.06f
    val swipeAlpha = 1f - dragProgress * 0.24f
    val swipeCorner = (dragProgress * 28f).dp
    val canSwipeToCollapse = !showLyricsPanel &&
        !playerSubPaneOpen &&
        !isScrubbingSeekBar &&
        !audioMenuExpanded &&
        !showQueueSheet &&
        !showCustomizeSheet

    val ambientGlowProgress = remember(song.id) { Animatable(if (reducedMotion) 1f else 0f) }
    val artworkSongPop = remember(song.id) { Animatable(if (reducedMotion) 1f else 0.89f) }
    LaunchedEffect(isExpanded, song.id, reducedMotion) {
        if (isExpanded && !reducedMotion) {
            ambientGlowProgress.snapTo(0f)
            artworkSongPop.snapTo(0.89f)
            launch {
                ambientGlowProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = ExpressiveMotion.sheetRiseSpring(reducedMotion = false)
                )
            }
            artworkSongPop.animateTo(
                targetValue = 1f,
                animationSpec = ExpressiveMotion.pillSpatialSpring(reducedMotion = false)
            )
        } else {
            ambientGlowProgress.snapTo(1f)
            artworkSongPop.snapTo(1f)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
    LiveEditPreviewStage(
        isLiveEditing = showCustomizeSheet,
        peekFullScreen = peekFullScreen,
        hasPendingChanges = hasPendingCustomizeChanges,
        accentColor = menuAccentColor,
        onAccentColor = menuOnAccentColor,
        onTogglePeek = { peekFullScreen = !peekFullScreen },
        onApply = applyCustomizeEditor
    ) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(containerSharedModifier)
            .onSizeChanged { containerHeightPx = it.height.toFloat() }
            .draggable(
                orientation = Orientation.Vertical,
                enabled = canSwipeToCollapse,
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
                            velocityThresholdPxPerSec = 900f
                        )
                    ) {
                        currentOnCollapse()
                    } else {
                        dismissDragJob = scope.launch {
                            if (dismissDragY.value != finalY) {
                                dismissDragY.snapTo(finalY)
                            }
                            dismissDragY.animateTo(
                                targetValue = 0f,
                                animationSpec = ExpressiveMotion.miniBounceSpring(currentReducedMotion)
                            )
                        }
                    }
                }
            )
            .graphicsLayer {
                translationY = dismissDragY.value
                scaleX = swipeScale * queueBackdropScale
                scaleY = swipeScale * queueBackdropScale
                alpha = swipeAlpha
            }
            .clip(RoundedCornerShape(swipeCorner))
            .then(if (useCustomBgInNowPlaying || useArtBlurBackdrop) Modifier else Modifier.background(bgBrush))
            .testTag("now_playing_screen")
    ) {
        if (useCustomBgInNowPlaying) {
            CustomBackgroundLayer(
                config = customBg,
                scrimColor = Color.Black,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgBrush)
            )
        } else if (useArtBlurBackdrop) {
            val blurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Modifier.blur(radius = 34.dp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
            } else Modifier
            val blurContext = LocalContext.current
            AsyncImage(
                model = remember(blurContext, song.effectiveArtUri) {
                    ImageRequest.Builder(blurContext)
                        .data(song.effectiveArtUri)
                        .size(256)
                        .crossfade(280)
                        .build()
                },
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().then(blurMod)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgBrush)
            )
        }
        // Ambient artwork glow bloom on sheet rise
        if (!isExpressivePlusLook && !isCardStyleLook && !isExteraLook && !isEditorialLook && !isPosterLook && !isShiftLook && liveDraft.showAmbientGlow && !isPureBlackBackdrop) {
            val glowColor = if (isExpressiveLook) expPillAccent else NowPlayingPlaySurface
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val g = ambientGlowProgress.value.coerceIn(0f, 1.25f)
                        alpha = (g * 0.30f).coerceIn(0f, 0.42f)
                        val s = 0.68f + g * 0.38f
                        scaleX = s
                        scaleY = s
                    }
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                glowColor.copy(alpha = 0.65f),
                                glowColor.copy(alpha = 0.16f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        AnimatedContent(
            targetState = showLyricsPanel,
            transitionSpec = {
                if (reducedMotion) {
                    fadeIn(ExpressiveMotion.snappyTween(140, reducedMotion = true)) togetherWith
                        fadeOut(ExpressiveMotion.snappyTween(120, reducedMotion = true))
                } else if (targetState) {
                    (slideInVertically(
                        animationSpec = ExpressiveMotion.sheetRiseSpring(reducedMotion = false),
                        initialOffsetY = { fullHeight -> fullHeight / 5 }
                    ) + scaleIn(
                        initialScale = 0.92f,
                        animationSpec = ExpressiveMotion.sheetRiseSpring(reducedMotion = false)
                    ) + fadeIn(
                        animationSpec = ExpressiveMotion.snappyTween(230, reducedMotion = false)
                    )) togetherWith (
                        scaleOut(
                            targetScale = 0.84f,
                            animationSpec = ExpressiveMotion.snappyTween(240, reducedMotion = false)
                        ) + fadeOut(
                            animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = false)
                        )
                    )
                } else {
                    (scaleIn(
                        initialScale = 0.84f,
                        animationSpec = ExpressiveMotion.sheetRiseSpring(reducedMotion = false)
                    ) + fadeIn(
                        animationSpec = ExpressiveMotion.snappyTween(230, reducedMotion = false)
                    )) togetherWith (
                        slideOutVertically(
                            animationSpec = ExpressiveMotion.sheetCloseTween(220, reducedMotion = false),
                            targetOffsetY = { fullHeight -> fullHeight / 6 }
                        ) + scaleOut(
                            targetScale = 0.93f,
                            animationSpec = ExpressiveMotion.sheetCloseTween(220, reducedMotion = false)
                        ) + fadeOut(
                            animationSpec = ExpressiveMotion.sheetCloseTween(170, reducedMotion = false)
                        )
                    )
                }
            },
            label = "nowPlayingContent"
        ) { viewingLyrics ->
            if (viewingLyrics) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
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
                        transparentBackground = true,
                        lyricsSongId = lyricsState.songId,
                        lyricsOffsetMs = lyricsOffsetMs,
                        onAdjustLyricsOffset = onAdjustLyricsOffset,
                        onResetLyricsOffset = onResetLyricsOffset,
                        romanizationEnabled = lyricsRomanizationEnabled,
                        onToggleRomanization = onToggleLyricsRomanization
                    )
                }
            } else {

                val playerMoreMenu: @Composable () -> Unit = {
                    DropdownMenu(
                        expanded = audioMenuExpanded,
                        onDismissRequest = { audioMenuExpanded = false },
                        containerColor = menuContainerColor,
                        tonalElevation = 0.dp,
                        shadowElevation = 12.dp,
                        border = BorderStroke(1.dp, menuBorderColor),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .widthIn(min = 296.dp, max = 336.dp)
                            .testTag("now_playing_audio_menu")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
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
                                        color = menuTextColor
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            audioMenuExpanded = false
                                            showLayoutPickerDialog = true
                                        },
                                        modifier = Modifier.testTag("np_menu_open_layout_picker")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ViewCarousel,
                                            contentDescription = "Preview all ${NowPlayingLook.entries.size} looks",
                                            tint = menuAccentColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    val modified = playbackState.playbackSpeed != 1.0f ||
                                        playbackState.playbackPitch != 1.0f ||
                                        liveDraft.albumArtScale != 1.0f ||
                                        liveDraft.albumArtHorizontalAlign != 0f ||
                                        liveDraft.albumArtVerticalAlign != 0f ||
                                        liveDraft.controlsPlacement != NowPlayingControlsPlacement.BELOW_SEEK_BAR ||
                                        liveDraft.controlsAlignment != NowPlayingControlsAlignment.CENTER ||
                                        liveDraft.buttonOrder != NowPlayingButtonOrder.PREV_PLAY_NEXT ||
                                        liveDraft.controlsAlpha != 1.0f ||
                                        liveDraft.lyricsPlacement != NowPlayingLyricsPlacement.BELOW_SEEK_BAR ||
                                        liveDraft.lyricsAlignment != NowPlayingControlsAlignment.LEFT ||
                                        liveDraft.artCornerRadiusDp != 28f ||
                                        !liveDraft.showArtShadow ||
                                        liveDraft.titleAlignment != NowPlayingControlsAlignment.CENTER ||
                                        !liveDraft.showLyricsPreview ||
                                        !liveDraft.showBottomDock ||
                                        !liveDraft.showSeekTimes ||
                                        !liveDraft.showAmbientGlow ||
                                        liveDraft.seekBarStyle != NowPlayingSeekBarStyle.WAVY ||
                                        liveDraft.controlScale != 1.0f ||
                                        liveDraft.cardCornerRadiusDp != 22f ||
                                        liveDraft.elementSpacingDp != 10f ||
                                        liveDraft.titleScale != 1.0f ||
                                        liveDraft.showAlbumName ||
                                        liveDraft.showTrackBadge ||
                                        !liveDraft.showHeaderThemeToggle ||
                                        liveDraft.nowPlayingAccentMode != NowPlayingAccentMode.ALBUM_ART ||
                                        !liveDraft.cardStyleFullWidthSeekBar ||
                                        liveDraft.showRemainingTime ||
                                        liveDraft.playButtonShape != NowPlayingPlayButtonShape.ROUNDED ||
                                        liveDraft.backdropStyle != NowPlayingBackdropStyle.GRADIENT ||
                                        !liveDraft.showArtistName ||
                                        !liveDraft.showFavoriteButton ||
                                        !liveDraft.showSecondaryControls ||
                                        !liveDraft.showVolumeSlider ||
                                        liveDraft.lyricsTextScale != 1.0f ||
                                        !liveDraft.playPauseArtZoom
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
                                            tint = if (modified) menuAccentColor else menuTextColor.copy(alpha = 0.35f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "Reset",
                                            color = if (modified) menuAccentColor else menuTextColor.copy(alpha = 0.35f)
                                        )
                                    }
                                }
                            }

                            ExpressiveLookSelectorGrid(
                                selectedLook = liveDraft.nowPlayingLook,
                                onSelect = { look ->
                                    if (showCustomizeSheet) {
                                        selectEditorLook(look, true)
                                    } else {
                                        onNowPlayingLookChange(look)
                                    }
                                },
                                testTagProvider = { look -> "np_menu_look_${look.name.lowercase()}" },
                                selectedContainerColor = menuAccentColor,
                                selectedContentColor = menuOnAccentColor,
                                unselectedContainerColor = menuUnselectedBg,
                                unselectedContentColor = menuTextColor
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = menuUnselectedBg,
                                    onClick = {
                                        audioMenuExpanded = false
                                        openCustomizeEditor()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("now_playing_customize_button")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ZoomOutMap,
                                            contentDescription = null,
                                            tint = menuAccentColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "Style",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = menuTextColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = menuUnselectedBg,
                                    onClick = {
                                        audioMenuExpanded = false
                                        onOpenEqualizer()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("now_playing_equalizer_button")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Equalizer,
                                            contentDescription = null,
                                            tint = menuAccentColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "EQ",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = menuTextColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = menuUnselectedBg,
                                onClick = {
                                    audioMenuExpanded = false
                                    showTagEditorSheet = true
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("now_playing_tag_editor_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Sell,
                                        contentDescription = null,
                                        tint = menuAccentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Tag Editor",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = menuTextColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Edit file tags & embedded artwork",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = menuMutedTextColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = menuDividerColor)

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
                                            tint = menuMutedTextColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "Speed",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = menuTextColor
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
                                        inactiveTrackColor = menuUnselectedBg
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
                                            tint = menuMutedTextColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "Pitch",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = menuTextColor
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
                                        inactiveTrackColor = menuUnselectedBg
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("now_playing_pitch_slider")
                                )
                            }
                        }
                    }
                }

                if (isAccordLook) {
                    AccordNowPlayingContent(
                        song = song,
                        playbackState = playbackState,
                        favoriteSong = favoriteSong,
                        lyricsState = lyricsState,
                        albumArtPalette = albumArtPalette,
                        artCornerRadiusDp = liveDraft.artCornerRadiusDp,
                        showArtShadow = liveDraft.showArtShadow,
                        showArtistName = liveDraft.showArtistName,
                        showAlbumName = liveDraft.showAlbumName,
                        showTrackBadge = liveDraft.showTrackBadge,
                        showFavoriteButton = liveDraft.showFavoriteButton,
                        showLyricsPreview = liveDraft.showLyricsPreview,
                        showBottomDock = liveDraft.showBottomDock,
                        showSeekTimes = liveDraft.showSeekTimes,
                        showRemainingTime = liveDraft.showRemainingTime,
                        showSecondaryControls = liveDraft.showSecondaryControls,
                        showVolumeSlider = liveDraft.showVolumeSlider,
                        playPauseArtZoom = liveDraft.playPauseArtZoom,
                        titleScale = liveDraft.titleScale,
                        controlScale = liveDraft.controlScale,
                        lyricsTextScale = liveDraft.lyricsTextScale,
                        accentMode = liveDraft.nowPlayingAccentMode,
                        lyricsOffsetMs = lyricsOffsetMs,
                        lyricsRomanizationEnabled = lyricsRomanizationEnabled,
                        liveArtScale = liveArtScale,
                        onLiveArtScaleChange = { liveArtScale = it },
                        onAlbumArtScaleCommit = handleArtScaleCommit,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                        onCollapse = onCollapse,
                        onPrepareLyrics = onPrepareLyrics,
                        onOpenFullLyricsEditor = { showLyricsPanel = true },
                        onOpenMoreMenu = { audioMenuExpanded = true },
                        moreDropdownContent = playerMoreMenu,
                        onScrubStateChange = { isScrubbingSeekBar = it },
                        onSubPaneOpenChange = { playerSubPaneOpen = it },
                        onSeekTo = onSeekTo,
                        onToggleFavorite = { onToggleFavorite(song) },
                        onToggleShuffle = onToggleShuffle,
                        onCycleRepeat = onCycleRepeat,
                        onSkipPrevious = rawSkipPrevious,
                        onTogglePlayPause = onTogglePlayPause,
                        onSkipNext = rawSkipNext,
                        onSelectQueueIndex = onSelectQueueIndex
                    )
                } else if (isPosterLook) {
                    PosterNowPlayingContent(
                        song = song,
                        playbackState = playbackState,
                        favoriteSong = favoriteSong,
                        lyricsState = lyricsState,
                        albumArtPalette = albumArtPalette,
                        showArtistName = liveDraft.showArtistName,
                        showFavoriteButton = liveDraft.showFavoriteButton,
                        showSeekTimes = liveDraft.showSeekTimes,
                        lyricsTextScale = liveDraft.lyricsTextScale,
                        accentMode = liveDraft.nowPlayingAccentMode,
                        lyricsOffsetMs = lyricsOffsetMs,
                        lyricsRomanizationEnabled = lyricsRomanizationEnabled,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                        onCollapse = onCollapse,
                        onPrepareLyrics = onPrepareLyrics,
                        onOpenFullLyricsEditor = { showLyricsPanel = true },
                        onOpenMoreMenu = { audioMenuExpanded = true },
                        moreDropdownContent = playerMoreMenu,
                        onScrubStateChange = { isScrubbingSeekBar = it },
                        onSubPaneOpenChange = { playerSubPaneOpen = it },
                        onSeekTo = onSeekTo,
                        onToggleFavorite = { onToggleFavorite(song) },
                        onToggleShuffle = onToggleShuffle,
                        onCycleRepeat = onCycleRepeat,
                        onSkipPrevious = rawSkipPrevious,
                        onTogglePlayPause = onTogglePlayPause,
                        onSkipNext = rawSkipNext,
                        onSelectQueueIndex = onSelectQueueIndex
                    )
                } else if (isShiftLook) {
                    ShiftAppleNowPlayingContent(
                        song = song,
                        playbackState = playbackState,
                        favoriteSong = favoriteSong,
                        lyricsState = lyricsState,
                        albumArtPalette = albumArtPalette,
                        showArtistName = liveDraft.showArtistName,
                        showFavoriteButton = liveDraft.showFavoriteButton,
                        showSeekTimes = liveDraft.showSeekTimes,
                        showRemainingTime = liveDraft.showRemainingTime,
                        showVolumeSlider = liveDraft.showVolumeSlider,
                        lyricsTextScale = liveDraft.lyricsTextScale,
                        accentMode = liveDraft.nowPlayingAccentMode,
                        lyricsOffsetMs = lyricsOffsetMs,
                        lyricsRomanizationEnabled = lyricsRomanizationEnabled,
                        liveArtScale = liveArtScale,
                        onLiveArtScaleChange = { liveArtScale = it },
                        onAlbumArtScaleCommit = handleArtScaleCommit,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                        onCollapse = onCollapse,
                        onPrepareLyrics = onPrepareLyrics,
                        onOpenFullLyricsEditor = { showLyricsPanel = true },
                        onOpenMoreMenu = { audioMenuExpanded = true },
                        moreDropdownContent = playerMoreMenu,
                        onScrubStateChange = { isScrubbingSeekBar = it },
                        onSubPaneOpenChange = { playerSubPaneOpen = it },
                        onSeekTo = onSeekTo,
                        onToggleFavorite = { onToggleFavorite(song) },
                        onToggleShuffle = onToggleShuffle,
                        onCycleRepeat = onCycleRepeat,
                        onSkipPrevious = rawSkipPrevious,
                        onTogglePlayPause = onTogglePlayPause,
                        onSkipNext = rawSkipNext,
                        onSelectQueueIndex = onSelectQueueIndex
                    )
                } else if (isEditorialLook) {
                    EditorialNowPlayingContent(
                        song = song,
                        playbackState = playbackState,
                        favoriteSong = favoriteSong,
                        lyricsState = lyricsState,
                        albumArtPalette = albumArtPalette,
                        isDarkTheme = isDarkTheme,
                        backdropStyle = liveDraft.backdropStyle,
                        playPauseArtZoom = liveDraft.playPauseArtZoom,
                        showArtistName = liveDraft.showArtistName,
                        showFavoriteButton = liveDraft.showFavoriteButton,
                        showSeekTimes = liveDraft.showSeekTimes,
                        showRemainingTime = liveDraft.showRemainingTime,
                        lyricsTextScale = liveDraft.lyricsTextScale,
                        accentMode = liveDraft.nowPlayingAccentMode,
                        lyricsOffsetMs = lyricsOffsetMs,
                        lyricsRomanizationEnabled = lyricsRomanizationEnabled,
                        liveArtScale = liveArtScale,
                        onLiveArtScaleChange = { liveArtScale = it },
                        onAlbumArtScaleCommit = handleArtScaleCommit,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                        onCollapse = onCollapse,
                        onPrepareLyrics = onPrepareLyrics,
                        onOpenFullLyricsEditor = { showLyricsPanel = true },
                        onOpenMoreMenu = { audioMenuExpanded = true },
                        moreDropdownContent = playerMoreMenu,
                        onScrubStateChange = { isScrubbingSeekBar = it },
                        onSubPaneOpenChange = { playerSubPaneOpen = it },
                        onSeekTo = onSeekTo,
                        onToggleFavorite = { onToggleFavorite(song) },
                        onToggleShuffle = onToggleShuffle,
                        onCycleRepeat = onCycleRepeat,
                        onSkipPrevious = rawSkipPrevious,
                        onTogglePlayPause = onTogglePlayPause,
                        onSkipNext = rawSkipNext,
                        onSelectQueueIndex = onSelectQueueIndex
                    )
                } else if (isExteraLook) {
                    ExteraNowPlayingContent(
                        song = song,
                        playbackState = playbackState,
                        favoriteSong = favoriteSong,
                        lyricsState = lyricsState,
                        albumArtPalette = albumArtPalette,
                        isDarkTheme = isDarkTheme,
                        backdropStyle = liveDraft.backdropStyle,
                        showAmbientGlow = liveDraft.showAmbientGlow,
                        artCornerRadiusDp = liveDraft.artCornerRadiusDp,
                        showArtShadow = liveDraft.showArtShadow,
                        playPauseArtZoom = liveDraft.playPauseArtZoom,
                        showArtistName = liveDraft.showArtistName,
                        showAlbumName = liveDraft.showAlbumName,
                        showFavoriteButton = liveDraft.showFavoriteButton,
                        showSeekTimes = liveDraft.showSeekTimes,
                        showRemainingTime = liveDraft.showRemainingTime,
                        showLyricsPreview = liveDraft.showLyricsPreview,
                        lyricsTextScale = liveDraft.lyricsTextScale,
                        controlScale = liveDraft.controlScale,
                        buttonOrder = liveDraft.buttonOrder,
                        accentMode = liveDraft.nowPlayingAccentMode,
                        lyricsOffsetMs = lyricsOffsetMs,
                        lyricsRomanizationEnabled = lyricsRomanizationEnabled,
                        liveArtScale = liveArtScale,
                        onLiveArtScaleChange = { liveArtScale = it },
                        onAlbumArtScaleCommit = handleArtScaleCommit,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                        onCollapse = onCollapse,
                        onPrepareLyrics = onPrepareLyrics,
                        onOpenFullLyricsEditor = { showLyricsPanel = true },
                        onOpenMoreMenu = { audioMenuExpanded = true },
                        moreDropdownContent = playerMoreMenu,
                        onScrubStateChange = { isScrubbingSeekBar = it },
                        onSubPaneOpenChange = { playerSubPaneOpen = it },
                        onSeekTo = onSeekTo,
                        onToggleFavorite = { onToggleFavorite(song) },
                        onToggleShuffle = onToggleShuffle,
                        onCycleRepeat = onCycleRepeat,
                        onSkipPrevious = rawSkipPrevious,
                        onTogglePlayPause = onTogglePlayPause,
                        onSkipNext = rawSkipNext,
                        onSelectQueueIndex = onSelectQueueIndex,
                        onSpeedChange = onSpeedChange,
                        onPitchChange = onPitchChange
                    )
                } else if (isCardStyleLook) {
                    CardStyleNowPlayingContent(
                        song = song,
                        playbackState = playbackState,
                        favoriteSong = favoriteSong,
                        lyricsState = lyricsState,
                        palette = rawCardStylePalette,
                        isDarkTheme = isDarkTheme,
                        liveArtScale = liveArtScale,
                        onLiveArtScaleChange = { liveArtScale = it },
                        onAlbumArtScaleCommit = handleArtScaleCommit,
                        controlsPlacement = liveDraft.controlsPlacement,
                        controlsAlignment = liveDraft.controlsAlignment,
                        buttonOrder = liveDraft.buttonOrder,
                        controlsAlpha = liveDraft.controlsAlpha,
                        lyricsPlacement = liveDraft.lyricsPlacement,
                        lyricsAlignment = liveDraft.lyricsAlignment,
                        artCornerRadiusDp = liveDraft.artCornerRadiusDp,
                        showArtShadow = liveDraft.showArtShadow,
                        titleAlignment = liveDraft.titleAlignment,
                        titleScale = liveDraft.titleScale,
                        showAlbumName = liveDraft.showAlbumName,
                        showTrackBadge = liveDraft.showTrackBadge,
                        showHeaderThemeToggle = liveDraft.showHeaderThemeToggle,
                        showLyricsPreview = liveDraft.showLyricsPreview,
                        showBottomDock = liveDraft.showBottomDock,
                        showSeekTimes = liveDraft.showSeekTimes,
                        seekBarStyle = liveDraft.seekBarStyle,
                        cardStyleFullWidthSeekBar = liveDraft.cardStyleFullWidthSeekBar,
                        cardCornerRadiusDp = liveDraft.cardCornerRadiusDp,
                        elementSpacingDp = liveDraft.elementSpacingDp,
                        controlScale = liveDraft.controlScale,
                        audioMenuActive = audioMenuExpanded || playbackState.playbackSpeed != 1.0f || playbackState.playbackPitch != 1.0f,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                        onCollapse = onCollapse,
                        onToggleThemeMode = onToggleThemeMode,
                        onOpenLyrics = { showLyricsPanel = true },
                        onOpenQueue = { showQueueSheet = true },
                        onOpenMoreMenu = { audioMenuExpanded = true },
                        moreDropdownContent = playerMoreMenu,
                        onScrubStateChange = { isScrubbingSeekBar = it },
                        onSeekTo = onSeekTo,
                        onToggleFavorite = { onToggleFavorite(song) },
                        onToggleShuffle = onToggleShuffle,
                        onCycleRepeat = onCycleRepeat,
                        onSkipPrevious = rawSkipPrevious,
                        onTogglePlayPause = onTogglePlayPause,
                        onSkipNext = rawSkipNext,
                        showRemainingTime = liveDraft.showRemainingTime,
                        playButtonShape = liveDraft.playButtonShape,
                        showArtistName = liveDraft.showArtistName,
                        showFavoriteButton = liveDraft.showFavoriteButton,
                        showSecondaryControls = liveDraft.showSecondaryControls,
                        lyricsTextScale = liveDraft.lyricsTextScale,
                        playPauseArtZoom = liveDraft.playPauseArtZoom,
                        albumArtHorizontalAlign = liveDraft.albumArtHorizontalAlign,
                        albumArtVerticalAlign = liveDraft.albumArtVerticalAlign
                    )
                } else if (isExpressivePlusLook) {
                    ExpressivePlusNowPlayingContent(
                        song = song,
                        playbackState = playbackState,
                        favoriteSong = favoriteSong,
                        lyricsState = lyricsState,
                        liveArtScale = liveArtScale,
                        onLiveArtScaleChange = { liveArtScale = it },
                        onAlbumArtScaleCommit = handleArtScaleCommit,
                        controlsPlacement = liveDraft.controlsPlacement,
                        controlsAlignment = liveDraft.controlsAlignment,
                        buttonOrder = liveDraft.buttonOrder,
                        controlsAlpha = liveDraft.controlsAlpha,
                        lyricsPlacement = liveDraft.lyricsPlacement,
                        lyricsAlignment = liveDraft.lyricsAlignment,
                        artCornerRadiusDp = liveDraft.artCornerRadiusDp,
                        showArtShadow = liveDraft.showArtShadow,
                        titleAlignment = liveDraft.titleAlignment,
                        showLyricsPreview = liveDraft.showLyricsPreview,
                        showSeekTimes = liveDraft.showSeekTimes,
                        seekBarStyle = liveDraft.seekBarStyle,
                        controlScale = liveDraft.controlScale,
                        titleScale = liveDraft.titleScale,
                        elementSpacingDp = liveDraft.elementSpacingDp,
                        showAlbumName = liveDraft.showAlbumName,
                        showTrackBadge = liveDraft.showTrackBadge,
                        showHeaderThemeToggle = liveDraft.showHeaderThemeToggle,
                        isDarkTheme = isDarkTheme,
                        audioMenuActive = audioMenuExpanded || playbackState.playbackSpeed != 1.0f || playbackState.playbackPitch != 1.0f,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                        onCollapse = onCollapse,
                        onToggleThemeMode = onToggleThemeMode,
                        onOpenLyrics = { showLyricsPanel = true },
                        onOpenQueue = { showQueueSheet = true },
                        onOpenMoreMenu = { audioMenuExpanded = true },
                        moreDropdownContent = playerMoreMenu,
                        onScrubStateChange = { isScrubbingSeekBar = it },
                        onSeekTo = onSeekTo,
                        onToggleFavorite = { onToggleFavorite(song) },
                        onToggleShuffle = onToggleShuffle,
                        onCycleRepeat = onCycleRepeat,
                        onSkipPrevious = rawSkipPrevious,
                        onTogglePlayPause = onTogglePlayPause,
                        onSkipNext = rawSkipNext,
                        showRemainingTime = liveDraft.showRemainingTime,
                        playButtonShape = liveDraft.playButtonShape,
                        showArtistName = liveDraft.showArtistName,
                        showFavoriteButton = liveDraft.showFavoriteButton,
                        showSecondaryControls = liveDraft.showSecondaryControls,
                        lyricsTextScale = liveDraft.lyricsTextScale,
                        albumArtHorizontalAlign = liveDraft.albumArtHorizontalAlign,
                        albumArtVerticalAlign = liveDraft.albumArtVerticalAlign
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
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

                if (liveDraft.showHeaderThemeToggle) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = topBarButtonBg,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                onToggleThemeMode()
                            }
                            .testTag("now_playing_theme_toggle")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = if (isDarkTheme) "Switch to light theme" else "Switch to dark theme",
                                tint = Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }

                    Spacer(Modifier.width(6.dp))
                }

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

                // Corner Three-Dots button expanding Look switcher, Tag Editor, and Speed & Pitch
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

                    playerMoreMenu()
                }
            }

            Spacer(Modifier.height(10.dp))

            // Flexible center stage supporting Default (bigger album art) & Expressive (square artwork + Playfair title + lime controls)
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

                val safeControlsAlpha = liveDraft.controlsAlpha.coerceIn(0.15f, 1.0f)
                val safeControlScale = liveDraft.controlScale.coerceIn(0.85f, 1.15f)
                val resolvedTitleHorizAlign = when (liveDraft.titleAlignment) {
                    NowPlayingControlsAlignment.LEFT -> Alignment.Start
                    NowPlayingControlsAlignment.CENTER -> Alignment.CenterHorizontally
                    NowPlayingControlsAlignment.RIGHT -> Alignment.End
                }
                val resolvedTitleTextAlign = when (liveDraft.titleAlignment) {
                    NowPlayingControlsAlignment.LEFT -> TextAlign.Start
                    NowPlayingControlsAlignment.CENTER -> TextAlign.Center
                    NowPlayingControlsAlignment.RIGHT -> TextAlign.End
                }

                if (isExpressiveLook) {
                    val buttonSize = (if (compactHeight) 48.dp else 62.dp) * safeControlScale
                    val safeHAlign = liveDraft.albumArtHorizontalAlign.coerceIn(-1f, 1f)
                    val safeVAlign = liveDraft.albumArtVerticalAlign.coerceIn(-1f, 1f)
                    val maxArtAllowed = minOf(maxWidth, (maxHeight - 130.dp).coerceAtLeast(130.dp))
                    val minArtAllowed = (if (compactHeight) 64.dp else 110.dp).coerceAtMost(maxArtAllowed)
                    val baseSquareSize = if (compactHeight) {
                        minOf(maxWidth * 0.72f, (maxHeight - 244.dp).coerceIn(72.dp, 180.dp))
                    } else {
                        minOf(maxWidth * 0.78f, (maxHeight - 290.dp).coerceIn(190.dp, 316.dp))
                    }
                    val desiredSquareSize = (baseSquareSize * liveArtScale).coerceAtLeast(minArtAllowed)
                    val targetSquareLayoutSize = desiredSquareSize.coerceAtMost(maxArtAllowed)
                    val targetSquareOverflowZoom = (desiredSquareSize / targetSquareLayoutSize).coerceIn(1f, 1.60f)
                    val squareSize by animateDpAsState(
                        targetValue = targetSquareLayoutSize,
                        animationSpec = ExpressiveMotion.snappySpatialSpec(reducedMotion),
                        label = "expressiveResizedSquare"
                    )
                    val squareOverflowZoom by animateFloatAsState(
                        targetValue = targetSquareOverflowZoom,
                        animationSpec = ExpressiveMotion.snappySpatialSpec(reducedMotion),
                        label = "expressiveOverflowZoom"
                    )
                    val targetSquareCorner = if (playbackState.isPlaying) {
                        liveDraft.artCornerRadiusDp.coerceIn(0f, 48f)
                    } else {
                        (liveDraft.artCornerRadiusDp - 6f).coerceIn(0f, 48f)
                    }
                    val squareCorner by animateDpAsState(
                        targetValue = targetSquareCorner.dp,
                        animationSpec = ExpressiveMotion.snappySpatialSpec(reducedMotion),
                        label = "expressiveSquareCorner"
                    )
                    val squarePlayScale by animateFloatAsState(
                        targetValue = if (!liveDraft.playPauseArtZoom || playbackState.isPlaying) 1f else 0.92f,
                        animationSpec = ExpressiveMotion.snappySpatialSpec(reducedMotion),
                        label = "expressiveArtScale"
                    )
                    val expressiveMaxShiftX = maxOf(((maxWidth - squareSize) / 2f).coerceAtLeast(0.dp), maxWidth * 0.18f)
                    val expressiveMaxShiftY = 44.dp

                    val expressiveSeekBlock: @Composable () -> Unit = {
                        NowPlayingSeekSection(
                            playbackState = playbackState,
                            activeColor = expPillAccent,
                            inactiveColor = Color.White.copy(alpha = 0.26f),
                            timeTextColor = Color.White.copy(alpha = 0.90f),
                            timeTextStyle = MaterialTheme.typography.labelMedium,
                            seekBarStyle = liveDraft.seekBarStyle,
                            showSeekTimes = liveDraft.showSeekTimes,
                            showRemainingTime = liveDraft.showRemainingTime,
                            onScrubStateChange = { isScrubbingSeekBar = it },
                            onSeekTo = onSeekTo,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    val expressiveLyricsPreviewBlock: @Composable () -> Unit = {
                        LiveLyricPreviewBox(
                            lyricsState = lyricsState,
                            songTitle = song.title,
                            playbackState = playbackState,
                            accentColor = expPillAccent,
                            containerColor = Color.Black.copy(alpha = 0.22f),
                            alignment = liveDraft.lyricsAlignment,
                            textScale = liveDraft.lyricsTextScale,
                            onClick = { showLyricsPanel = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("expressive_lyrics_preview")
                        )
                    }

                    val expressiveTransportBlock: @Composable () -> Unit = {
                        ExpressiveTransportRow(
                            isPlaying = playbackState.isPlaying,
                            buttonSize = buttonSize,
                            compactHeight = compactHeight,
                            maxRowWidth = maxWidth,
                            accentColor = expPillAccent,
                            onAccentColor = expOnPillAccent,
                            alignment = liveDraft.controlsAlignment,
                            buttonOrder = liveDraft.buttonOrder,
                            buttonAlpha = safeControlsAlpha,
                            controlScale = safeControlScale,
                            playButtonShape = liveDraft.playButtonShape,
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
                        val expressiveArtSwipe = rememberHorizontalSwipeSkipState()
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalSwipeToSkip(
                                    state = expressiveArtSwipe,
                                    reducedMotion = reducedMotion,
                                    enabled = !isScrubbingSeekBar,
                                    onSkipNext = rawSkipNext,
                                    onSkipPrevious = rawSkipPrevious
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(squareSize)
                                    .aspectRatio(1f)
                                    .then(artworkSharedModifier)
                                    .pinchToResizeArtwork(
                                        currentScale = { liveArtScale },
                                        onScaleChange = { liveArtScale = it },
                                        onScaleCommit = handleArtScaleCommit
                                    )
                                    .testTag("expressive_square_artwork"),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(squareCorner),
                                    color = Color.Transparent,
                                    shadowElevation = if (!liveDraft.showArtShadow) 0.dp else if (playbackState.isPlaying) 14.dp else 6.dp,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            val swipePx = expressiveArtSwipe.offsetX.value
                                            val swipeProgress = expressiveArtSwipe.progress
                                            val tilt = (swipePx / expressiveArtSwipe.maxOffsetPx).coerceIn(-1f, 1f) * 3.5f
                                            translationX = (expressiveMaxShiftX.toPx() * safeHAlign) + swipePx * 0.92f
                                            translationY = expressiveMaxShiftY.toPx() * safeVAlign
                                            rotationZ = tilt
                                            scaleX = squarePlayScale * squareOverflowZoom * artworkSongPop.value * (1f - swipeProgress * 0.04f)
                                            scaleY = squarePlayScale * squareOverflowZoom * artworkSongPop.value * (1f - swipeProgress * 0.04f)
                                        }
                                ) {
                                    AlbumArtwork(
                                        artUri = song.effectiveArtUri,
                                        contentDescription = "Album cover for ${song.title}",
                                        shape = RoundedCornerShape(squareCorner),
                                        iconSize = (squareSize * 0.34f).coerceIn(36.dp, 120.dp),
                                        decodeSizePx = 800,
                                        allowAnimation = true,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            NowPlayingSwipePreviewPill(
                                state = expressiveArtSwipe,
                                playbackState = playbackState,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .zIndex(3f)
                            )
                        }

                        val safeTitleScale = liveDraft.titleScale.coerceIn(0.85f, 1.25f)
                        val safeSpacing = liveDraft.elementSpacingDp.coerceIn(4f, 22f).dp
                        val trackBadge = remember(song.mimeType, song.displayName, song.year, song.sizeBytes, liveDraft.showTrackBadge) {
                            if (liveDraft.showTrackBadge) formatTrackMetaBadge(song) else null
                        }
                        Spacer(Modifier.height(if (compactHeight) 4.dp else safeSpacing))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .staggeredSheetReveal(key = isExpanded to song.id, delayMs = 45L, reducedMotion = reducedMotion)
                                .graphicsLayer {
                                    translationX = expressiveArtSwipe.offsetX.value * 0.62f
                                },
                            horizontalAlignment = resolvedTitleHorizAlign
                        ) {
                            Text(
                                text = song.title,
                                fontFamily = PlayfairDisplayFontFamily,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Bold,
                                fontSize = ((if (compactHeight) 26f else 40f) * safeTitleScale).sp,
                                lineHeight = ((if (compactHeight) 30f else 44f) * safeTitleScale).sp,
                                color = expPillAccent,
                                textAlign = resolvedTitleTextAlign,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("expressive_title")
                            )
                            val expSubtitleLine = buildString {
                                if (liveDraft.showArtistName && song.artist.isNotBlank()) append(song.artist)
                                if (liveDraft.showAlbumName && song.album.isNotBlank()) {
                                    if (isNotEmpty()) append(" • ")
                                    append(song.album)
                                }
                            }
                            if (expSubtitleLine.isNotBlank()) {
                                Spacer(Modifier.height(if (compactHeight) 1.dp else 2.dp))
                                Text(
                                    text = expSubtitleLine,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White.copy(alpha = 0.86f),
                                    textAlign = resolvedTitleTextAlign,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (!trackBadge.isNullOrBlank()) {
                                Spacer(Modifier.height(4.dp))
                                TrackMetaBadgeChip(
                                    badgeText = trackBadge,
                                    containerColor = Color.Black.copy(alpha = 0.28f),
                                    contentColor = expPillAccent
                                )
                            }
                        }

                        Spacer(Modifier.height(if (compactHeight) 4.dp else safeSpacing))

                        val blockOrder = remember(liveDraft.controlsPlacement, liveDraft.lyricsPlacement) {
                            orderedNowPlayingBlocks(liveDraft.controlsPlacement, liveDraft.lyricsPlacement)
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .staggeredSheetReveal(key = isExpanded to song.id, delayMs = 90L, reducedMotion = reducedMotion)
                                .testTag("expressive_transport_grid"),
                            verticalArrangement = Arrangement.spacedBy(if (compactHeight) 6.dp else safeSpacing)
                        ) {
                            blockOrder.forEach { block ->
                                when (block) {
                                    NowPlayingContentBlock.SEEK_BAR -> expressiveSeekBlock()
                                    NowPlayingContentBlock.LYRICS_PREVIEW -> {
                                        if (liveDraft.showLyricsPreview) {
                                            expressiveLyricsPreviewBlock()
                                        }
                                    }
                                    NowPlayingContentBlock.CONTROLS -> expressiveTransportBlock()
                                }
                            }
                        }
                    }
                } else {
                    val showDefaultLyricPreview = liveDraft.showLyricsPreview && (hasMatchingLyricsForSong(
                        lyricsContent = lyricsState.lyricsContent,
                        queryTitle = lyricsState.queryTitle,
                        songTitle = song.title,
                        lyricsSongId = lyricsState.songId,
                        songId = song.id
                    ) || liveDraft.lyricsPlacement != NowPlayingLyricsPlacement.BELOW_SEEK_BAR)
                    val reservedVertical = (if (compactHeight) 182.dp else 224.dp) + if (showDefaultLyricPreview) 54.dp else 0.dp
                    val safeHAlign = liveDraft.albumArtHorizontalAlign.coerceIn(-1f, 1f)
                    val safeVAlign = liveDraft.albumArtVerticalAlign.coerceIn(-1f, 1f)
                    val maxArtAllowed = minOf(maxWidth, (maxHeight - 130.dp).coerceAtLeast(130.dp))
                    val minArtAllowed = (if (compactHeight) 64.dp else 110.dp).coerceAtMost(maxArtAllowed)
                    val baseArtSize = if (compactHeight) {
                        minOf(maxWidth * 0.80f, (maxHeight - reservedVertical).coerceIn(72.dp, 220.dp))
                    } else {
                        minOf(maxWidth * 0.78f, (maxHeight - reservedVertical).coerceIn(190.dp, 324.dp))
                    }
                    val desiredArtSize = (baseArtSize * liveArtScale).coerceAtLeast(minArtAllowed)
                    val targetArtLayoutSize = desiredArtSize.coerceAtMost(maxArtAllowed)
                    val targetArtOverflowZoom = (desiredArtSize / targetArtLayoutSize).coerceIn(1f, 1.60f)
                    val artSize by animateDpAsState(
                        targetValue = targetArtLayoutSize,
                        animationSpec = ExpressiveMotion.snappySpatialSpec(reducedMotion),
                        label = "defaultResizedArt"
                    )
                    val artOverflowZoom by animateFloatAsState(
                        targetValue = targetArtOverflowZoom,
                        animationSpec = ExpressiveMotion.snappySpatialSpec(reducedMotion),
                        label = "defaultOverflowZoom"
                    )
                    val defaultMaxShiftX = maxOf(((maxWidth - artSize) / 2f).coerceAtLeast(0.dp), maxWidth * 0.18f)
                    val defaultMaxShiftY = 44.dp
                    val afterArtGap = if (compactHeight) 6.dp else 14.dp
                    val beforeTransportGap = if (compactHeight) 6.dp else 12.dp
                    val afterTransportGap = if (compactHeight) 4.dp else 10.dp
                    val targetArtCorner = if (playbackState.isPlaying) {
                        liveDraft.artCornerRadiusDp.coerceIn(0f, 48f)
                    } else {
                        (liveDraft.artCornerRadiusDp - 8f).coerceIn(0f, 48f)
                    }
                    val artCorner by animateDpAsState(
                        targetValue = targetArtCorner.dp,
                        animationSpec = ExpressiveMotion.snappySpatialSpec(reducedMotion),
                        label = "nowPlayingArtCorner"
                    )
                    val artScale by animateFloatAsState(
                        targetValue = if (!liveDraft.playPauseArtZoom || playbackState.isPlaying) 1f else 0.92f,
                        animationSpec = ExpressiveMotion.snappySpatialSpec(reducedMotion),
                        label = "nowPlayingArtScale"
                    )

                    val defaultSeekBlock: @Composable () -> Unit = {
                        NowPlayingSeekSection(
                            playbackState = playbackState,
                            activeColor = NowPlayingPlaySurface,
                            inactiveColor = NowPlayingPlaySurface.copy(alpha = 0.28f),
                            timeTextColor = NowPlayingPlaySurface.copy(alpha = 0.88f),
                            timeTextStyle = MaterialTheme.typography.labelMedium,
                            spacerHeight = if (compactHeight) 2.dp else 4.dp,
                            seekBarStyle = liveDraft.seekBarStyle,
                            showSeekTimes = liveDraft.showSeekTimes,
                            showRemainingTime = liveDraft.showRemainingTime,
                            onScrubStateChange = { isScrubbingSeekBar = it },
                            onSeekTo = onSeekTo,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    val defaultLyricsPreviewBlock: @Composable () -> Unit = {
                        LiveLyricPreviewBox(
                            lyricsState = lyricsState,
                            songTitle = song.title,
                            playbackState = playbackState,
                            accentColor = NowPlayingPlaySurface,
                            containerColor = Color.Black.copy(alpha = 0.20f),
                            alignment = liveDraft.lyricsAlignment,
                            textScale = liveDraft.lyricsTextScale,
                            onClick = { showLyricsPanel = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("default_lyrics_preview")
                        )
                    }

                    val defaultTransportBlock: @Composable () -> Unit = {
                        SplitTransportButtonGroup(
                            isPlaying = playbackState.isPlaying,
                            alignment = liveDraft.controlsAlignment,
                            buttonOrder = liveDraft.buttonOrder,
                            buttonAlpha = safeControlsAlpha,
                            controlScale = safeControlScale,
                            playButtonShape = liveDraft.playButtonShape,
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
                        val defaultArtSwipe = rememberHorizontalSwipeSkipState()
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalSwipeToSkip(
                                    state = defaultArtSwipe,
                                    reducedMotion = reducedMotion,
                                    enabled = !isScrubbingSeekBar,
                                    onSkipNext = rawSkipNext,
                                    onSkipPrevious = rawSkipPrevious
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(artSize)
                                    .then(artworkSharedModifier)
                                    .pinchToResizeArtwork(
                                        currentScale = { liveArtScale },
                                        onScaleChange = { liveArtScale = it },
                                        onScaleCommit = handleArtScaleCommit
                                    )
                                    .testTag("default_square_artwork"),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(artCorner),
                                    color = Color.Transparent,
                                    shadowElevation = if (!liveDraft.showArtShadow) 0.dp else if (playbackState.isPlaying) 18.dp else 8.dp,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            val swipePx = defaultArtSwipe.offsetX.value
                                            val swipeProgress = defaultArtSwipe.progress
                                            val tilt = (swipePx / defaultArtSwipe.maxOffsetPx).coerceIn(-1f, 1f) * 3.5f
                                            translationX = (defaultMaxShiftX.toPx() * safeHAlign) + swipePx * 0.92f
                                            translationY = defaultMaxShiftY.toPx() * safeVAlign
                                            rotationZ = tilt
                                            scaleX = artScale * artOverflowZoom * artworkSongPop.value * (1f - swipeProgress * 0.04f)
                                            scaleY = artScale * artOverflowZoom * artworkSongPop.value * (1f - swipeProgress * 0.04f)
                                        }
                                ) {
                                    AlbumArtwork(
                                        artUri = song.effectiveArtUri,
                                        contentDescription = "Album cover for ${song.title}",
                                        shape = RoundedCornerShape(artCorner),
                                        iconSize = (artSize * 0.34f).coerceIn(36.dp, 128.dp),
                                        decodeSizePx = 800,
                                        allowAnimation = true,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            NowPlayingSwipePreviewPill(
                                state = defaultArtSwipe,
                                playbackState = playbackState,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .zIndex(3f)
                            )
                        }

                        val safeTitleScale = liveDraft.titleScale.coerceIn(0.85f, 1.25f)
                        val safeSpacing = liveDraft.elementSpacingDp.coerceIn(4f, 22f).dp
                        val trackBadge = remember(song.mimeType, song.displayName, song.year, song.sizeBytes, liveDraft.showTrackBadge) {
                            if (liveDraft.showTrackBadge) formatTrackMetaBadge(song) else null
                        }
                        Spacer(Modifier.height(afterArtGap))

                        // Centered Song Title & Artist
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .staggeredSheetReveal(key = isExpanded to song.id, delayMs = 45L, reducedMotion = reducedMotion)
                                .graphicsLayer {
                                    translationX = defaultArtSwipe.offsetX.value * 0.62f
                                },
                            horizontalAlignment = resolvedTitleHorizAlign
                        ) {
                            val baseDefaultTitleStyle = if (compactHeight) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall
                            Text(
                                text = song.title,
                                style = baseDefaultTitleStyle.copy(
                                    fontSize = baseDefaultTitleStyle.fontSize * safeTitleScale,
                                    lineHeight = baseDefaultTitleStyle.lineHeight * safeTitleScale
                                ),
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = resolvedTitleTextAlign,
                                maxLines = if (compactHeight) 1 else 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                            val defSubtitleLine = buildString {
                                if (liveDraft.showArtistName && song.artist.isNotBlank()) append(song.artist)
                                if (liveDraft.showAlbumName && song.album.isNotBlank()) {
                                    if (isNotEmpty()) append(" • ")
                                    append(song.album)
                                }
                            }
                            if (defSubtitleLine.isNotBlank()) {
                                Spacer(Modifier.height(if (compactHeight) 2.dp else 4.dp))
                                Text(
                                    text = defSubtitleLine,
                                    style = if (compactHeight) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.titleMedium,
                                    color = Color.White.copy(alpha = 0.78f),
                                    textAlign = resolvedTitleTextAlign,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (!trackBadge.isNullOrBlank()) {
                                Spacer(Modifier.height(5.dp))
                                TrackMetaBadgeChip(
                                    badgeText = trackBadge,
                                    containerColor = NowPlayingControlSurface,
                                    contentColor = Color.White.copy(alpha = 0.90f)
                                )
                            }
                        }

                        Spacer(Modifier.height(if (compactHeight) beforeTransportGap else safeSpacing))

                        val blockOrder = remember(liveDraft.controlsPlacement, liveDraft.lyricsPlacement) {
                            orderedNowPlayingBlocks(liveDraft.controlsPlacement, liveDraft.lyricsPlacement)
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .staggeredSheetReveal(key = isExpanded to song.id, delayMs = 90L, reducedMotion = reducedMotion),
                            verticalArrangement = Arrangement.spacedBy(if (compactHeight) afterTransportGap else safeSpacing)
                        ) {
                            blockOrder.forEach { block ->
                                when (block) {
                                    NowPlayingContentBlock.SEEK_BAR -> defaultSeekBlock()
                                    NowPlayingContentBlock.LYRICS_PREVIEW -> {
                                        if (showDefaultLyricPreview) {
                                            defaultLyricsPreviewBlock()
                                        }
                                    }
                                    NowPlayingContentBlock.CONTROLS -> defaultTransportBlock()
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Pinned Bottom Connected M3 Action Dock (Shuffle, Repeat, Favorite)
            val dockBgColor = if (isExpressiveLook) {
                Color.Black.copy(alpha = 0.30f)
            } else {
                NowPlayingDockBackground
            }
            val dockActiveBg = if (isExpressiveLook) expPillAccent else NowPlayingPlaySurface.copy(alpha = 0.28f)
            val dockActiveIcon = if (isExpressiveLook) expOnPillAccent else NowPlayingPlaySurface
            val dockInactiveBg = if (isExpressiveLook) Color.White.copy(alpha = 0.16f) else NowPlayingDockButton

            if (liveDraft.showBottomDock && (liveDraft.showSecondaryControls || liveDraft.showFavoriteButton)) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = dockBgColor,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .padding(bottom = 4.dp)
                        .staggeredSheetReveal(key = isExpanded to song.id, delayMs = 130L, reducedMotion = reducedMotion)
                        .testTag("now_playing_bottom_dock")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (liveDraft.showSecondaryControls) {
                            DockPillButton(
                                icon = Icons.Rounded.Shuffle,
                                contentDescription = "Shuffle",
                                active = playbackState.shuffleEnabled,
                                stateKey = playbackState.shuffleEnabled,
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
                                stateKey = playbackState.repeatMode,
                                isLeading = false,
                                isTrailing = !liveDraft.showFavoriteButton,
                                activeBg = dockActiveBg,
                                activeTint = dockActiveIcon,
                                inactiveBg = dockInactiveBg,
                                onClick = onCycleRepeat,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("now_playing_repeat")
                            )
                        }
                        if (liveDraft.showFavoriteButton) {
                            DockPillButton(
                                icon = if (favoriteSong) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = if (favoriteSong) "Remove favorite" else "Favorite",
                                active = favoriteSong,
                                stateKey = favoriteSong,
                                isLeading = !liveDraft.showSecondaryControls,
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
            }
        }
    }
    } // end LiveEditPreviewStage

    // Live Edit anchored split-screen customization dock (non-scrimmed so player stays sharp above)
    AnimatedVisibility(
        visible = showCustomizeSheet && !peekFullScreen,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = ExpressiveMotion.sheetRiseSpring(reducedMotion = reducedMotion)
        ) + fadeIn(ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion)),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = ExpressiveMotion.sheetCloseTween(180, reducedMotion = reducedMotion)
        ) + fadeOut(ExpressiveMotion.sheetCloseTween(140, reducedMotion = reducedMotion)),
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .fillMaxHeight(0.52f)
            .zIndex(6f)
    ) {
        val customizeScrollState = rememberScrollState()
        var sectionLookY by remember { mutableIntStateOf(0) }
        var sectionArtworkY by remember { mutableIntStateOf(0) }
        var sectionControlsY by remember { mutableIntStateOf(0) }
        var sectionLyricsY by remember { mutableIntStateOf(0) }
        var sectionElementsY by remember { mutableIntStateOf(0) }

        val updateDraft: ((NowPlayingCustomizationDraft) -> NowPlayingCustomizationDraft) -> Unit = { transform ->
            val current = customizeDraftsMap[editorTargetLook] ?: baselineForLook(editorTargetLook)
            val updated = transform(current).copy(nowPlayingLook = editorTargetLook)
            customizeDraftsMap = customizeDraftsMap + (editorTargetLook to updated)
            liveArtScale = updated.albumArtScale.coerceIn(0.55f, 1.50f)
        }

        LiveEditEditorDock(
            title = "Customize ${editorTargetLook.label}",
            hasPendingChanges = hasPendingCustomizeChanges,
            containerColor = menuContainerColor,
            textColor = menuTextColor,
            mutedTextColor = menuMutedTextColor,
            dividerColor = menuDividerColor,
            accentColor = menuAccentColor,
            onAccentColor = menuOnAccentColor,
            borderColor = menuBorderColor,
            onCancel = cancelCustomizeEditor,
            onApply = applyCustomizeEditor,
            headerTrailingContent = {
                PlayerProfileQuickActionsRow(
                    onCopyToClick = { showCopyPlayerDialog = true },
                    onResetClick = {
                        customizeDidReset = true
                        updateDraft { NowPlayingCustomizationDraft.resetKeepingLook(editorTargetLook) }
                    },
                    accentColor = menuAccentColor,
                    copyTestTag = "customize_copy_player_button",
                    resetTestTag = "customize_reset_button"
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(customizeScrollState)
                    .padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 20.dp)
                    .testTag("now_playing_customize_sheet"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PlayerProfileSelectorRow(
                    selectedLook = editorTargetLook,
                    activeLook = pendingActiveLook ?: nowPlayingLook,
                    onSelectLook = { look -> selectEditorLook(look, false) },
                    testTagPrefix = "np_editor",
                    selectedContainerColor = menuAccentColor,
                    selectedContentColor = menuOnAccentColor,
                    unselectedContainerColor = menuUnselectedBg,
                    unselectedContentColor = menuTextColor,
                    activeDotColor = menuAccentColor,
                    borderColor = menuBorderColor
                )

                // Album Art Size placed first so it's visible immediately in live preview dock
                Column(
                    modifier = Modifier.onGloballyPositioned { sectionArtworkY = it.positionInParent().y.roundToInt() }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.ZoomOutMap,
                                contentDescription = "Album art size",
                                tint = menuMutedTextColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Album Art Size",
                                style = MaterialTheme.typography.labelLarge,
                                color = menuTextColor
                            )
                        }
                        Text(
                            text = "${(liveArtScale * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = menuAccentColor
                        )
                    }
                    Slider(
                        value = liveArtScale.coerceIn(0.55f, 1.50f),
                        onValueChange = { raw ->
                            val stepped = ((raw * 20f).roundToInt() / 20f).coerceIn(0.55f, 1.50f)
                            updateDraft { it.copy(albumArtScale = stepped) }
                        },
                        valueRange = 0.55f..1.50f,
                        colors = SliderDefaults.colors(
                            thumbColor = menuAccentColor,
                            activeTrackColor = menuAccentColor,
                            inactiveTrackColor = menuUnselectedBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("now_playing_art_size_slider")
                    )
                }

                // Quick-jump section pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "Artwork" to sectionArtworkY,
                        "Look" to sectionLookY,
                        "Controls" to sectionControlsY,
                        "Lyrics" to sectionLyricsY,
                        "Elements" to sectionElementsY
                    ).forEach { (chipLabel, targetY) ->
                        Surface(
                            shape = CircleShape,
                            color = menuUnselectedBg,
                            border = BorderStroke(1.dp, menuBorderColor),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable {
                                    scope.launch { customizeScrollState.animateScrollTo(targetY) }
                                }
                                .testTag("customize_jump_${chipLabel.lowercase()}")
                        ) {
                            Text(
                                text = chipLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = menuTextColor,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Album Art Horizontal Alignment",
                            style = MaterialTheme.typography.labelLarge,
                            color = menuTextColor
                        )
                        Text(
                            text = formatArtAlignLabel(liveDraft.albumArtHorizontalAlign, "Left", "Right"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = menuAccentColor
                        )
                    }
                    Slider(
                        value = liveDraft.albumArtHorizontalAlign.coerceIn(-1f, 1f),
                        onValueChange = { raw ->
                            val snapped = ((raw * 20f).roundToInt() / 20f).coerceIn(-1f, 1f)
                            val normalized = if (snapped == 0f) 0f else snapped
                            updateDraft { it.copy(albumArtHorizontalAlign = normalized) }
                        },
                        valueRange = -1f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = menuAccentColor,
                            activeTrackColor = menuAccentColor,
                            inactiveTrackColor = menuUnselectedBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("now_playing_art_h_align_slider")
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Album Art Vertical Alignment",
                            style = MaterialTheme.typography.labelLarge,
                            color = menuTextColor
                        )
                        Text(
                            text = formatArtAlignLabel(liveDraft.albumArtVerticalAlign, "Top", "Bottom"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = menuAccentColor
                        )
                    }
                    Slider(
                        value = liveDraft.albumArtVerticalAlign.coerceIn(-1f, 1f),
                        onValueChange = { raw ->
                            val snapped = ((raw * 20f).roundToInt() / 20f).coerceIn(-1f, 1f)
                            val normalized = if (snapped == 0f) 0f else snapped
                            updateDraft { it.copy(albumArtVerticalAlign = normalized) }
                        },
                        valueRange = -1f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = menuAccentColor,
                            activeTrackColor = menuAccentColor,
                            inactiveTrackColor = menuUnselectedBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("now_playing_art_v_align_slider")
                    )
                }

                HorizontalDivider(color = menuDividerColor)

                // Player Look 2x2 selector inside Live Edit dock
                Column(
                    modifier = Modifier.onGloballyPositioned { sectionLookY = it.positionInParent().y.roundToInt() },
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Player Look",
                        style = MaterialTheme.typography.labelMedium,
                        color = menuMutedTextColor
                    )
                    ExpressiveLookSelectorGrid(
                        selectedLook = liveDraft.nowPlayingLook,
                        onSelect = { look -> selectEditorLook(look, true) },
                        testTagProvider = { look -> "np_customize_look_${look.name.lowercase()}" },
                        selectedContainerColor = menuAccentColor,
                        selectedContentColor = menuOnAccentColor,
                        unselectedContainerColor = menuUnselectedBg,
                        unselectedContentColor = menuTextColor
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = menuUnselectedBg,
                        onClick = { showLayoutPickerDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("np_customize_open_layout_picker")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ViewCarousel,
                                contentDescription = null,
                                tint = menuAccentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Visual layout picker",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = menuTextColor
                            )
                        }
                    }

                    Text(
                        text = "Color Accent Palette",
                        style = MaterialTheme.typography.labelMedium,
                        color = menuMutedTextColor
                    )
                    ExpressiveConnectedButtonGroup(
                        items = NowPlayingAccentMode.entries,
                        selectedItem = liveDraft.nowPlayingAccentMode,
                        labelProvider = { it.label },
                        onSelect = { am -> updateDraft { it.copy(nowPlayingAccentMode = am) } },
                        testTagProvider = { am -> "np_menu_accent_${am.name.lowercase()}" },
                        selectedContainerColor = menuAccentColor,
                        selectedContentColor = menuOnAccentColor,
                        unselectedContainerColor = menuUnselectedBg,
                        unselectedContentColor = menuTextColor
                    )

                    Text(
                        text = "Backdrop Style",
                        style = MaterialTheme.typography.labelMedium,
                        color = menuMutedTextColor
                    )
                    ExpressiveConnectedButtonGroup(
                        items = NowPlayingBackdropStyle.entries,
                        selectedItem = liveDraft.backdropStyle,
                        labelProvider = { it.label },
                        onSelect = { bs -> updateDraft { it.copy(backdropStyle = bs) } },
                        testTagProvider = { bs -> "np_menu_backdrop_${bs.name.lowercase()}" },
                        selectedContainerColor = menuAccentColor,
                        selectedContentColor = menuOnAccentColor,
                        unselectedContainerColor = menuUnselectedBg,
                        unselectedContentColor = menuTextColor
                    )
                }

                HorizontalDivider(color = menuDividerColor)

                Column(
                    modifier = Modifier.onGloballyPositioned { sectionControlsY = it.positionInParent().y.roundToInt() },
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Controls Position",
                        style = MaterialTheme.typography.labelMedium,
                        color = menuMutedTextColor
                    )
                    ExpressiveConnectedButtonGroup(
                        items = NowPlayingControlsPlacement.entries,
                        selectedItem = liveDraft.controlsPlacement,
                        labelProvider = { it.label },
                        onSelect = { cp -> updateDraft { it.copy(controlsPlacement = cp) } },
                        testTagProvider = { p -> "np_menu_placement_${p.name.lowercase()}" },
                        selectedContainerColor = menuAccentColor,
                        selectedContentColor = menuOnAccentColor,
                        unselectedContainerColor = menuUnselectedBg,
                        unselectedContentColor = menuTextColor
                    )

                    Text(
                        text = "Horizontal Alignment",
                        style = MaterialTheme.typography.labelMedium,
                        color = menuMutedTextColor
                    )
                    ExpressiveConnectedButtonGroup(
                        items = NowPlayingControlsAlignment.entries,
                        selectedItem = liveDraft.controlsAlignment,
                        labelProvider = { it.label },
                        onSelect = { ca -> updateDraft { it.copy(controlsAlignment = ca) } },
                        testTagProvider = { a -> "np_menu_align_${a.name.lowercase()}" },
                        selectedContainerColor = menuAccentColor,
                        selectedContentColor = menuOnAccentColor,
                        unselectedContainerColor = menuUnselectedBg,
                        unselectedContentColor = menuTextColor
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = null,
                            tint = menuMutedTextColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Button Order",
                            style = MaterialTheme.typography.labelMedium,
                            color = menuMutedTextColor
                        )
                    }
                    ExpressiveConnectedButtonGroup(
                        items = NowPlayingButtonOrder.entries,
                        selectedItem = liveDraft.buttonOrder,
                        labelProvider = {
                            when (it) {
                                NowPlayingButtonOrder.PREV_PLAY_NEXT -> "Prev | Play | Next"
                                NowPlayingButtonOrder.PLAY_PREV_NEXT -> "Play | Prev | Next"
                                NowPlayingButtonOrder.NEXT_PLAY_PREV -> "Next | Play | Prev"
                            }
                        },
                        onSelect = { bo -> updateDraft { it.copy(buttonOrder = bo) } },
                        testTagProvider = { o -> "np_menu_order_${o.name.lowercase()}" },
                        selectedContainerColor = menuAccentColor,
                        selectedContentColor = menuOnAccentColor,
                        unselectedContainerColor = menuUnselectedBg,
                        unselectedContentColor = menuTextColor
                    )

                    Text(
                        text = "Play Button Shape",
                        style = MaterialTheme.typography.labelMedium,
                        color = menuMutedTextColor
                    )
                    ExpressiveConnectedButtonGroup(
                        items = NowPlayingPlayButtonShape.entries,
                        selectedItem = liveDraft.playButtonShape,
                        labelProvider = { it.label },
                        onSelect = { ps -> updateDraft { it.copy(playButtonShape = ps) } },
                        testTagProvider = { ps -> "np_menu_play_shape_${ps.name.lowercase()}" },
                        selectedContainerColor = menuAccentColor,
                        selectedContentColor = menuOnAccentColor,
                        unselectedContainerColor = menuUnselectedBg,
                        unselectedContentColor = menuTextColor
                    )
                }

                HorizontalDivider(color = menuDividerColor)

                Column(
                    modifier = Modifier.onGloballyPositioned { sectionLyricsY = it.positionInParent().y.roundToInt() },
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Lyrics,
                            contentDescription = null,
                            tint = menuMutedTextColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Lyrics Preview Position",
                            style = MaterialTheme.typography.labelMedium,
                            color = menuMutedTextColor
                        )
                    }
                    ExpressiveConnectedButtonGroup(
                        items = NowPlayingLyricsPlacement.entries,
                        selectedItem = liveDraft.lyricsPlacement,
                        labelProvider = { it.label },
                        onSelect = { lp -> updateDraft { it.copy(lyricsPlacement = lp) } },
                        testTagProvider = { lp -> "np_menu_lyrics_placement_${lp.name.lowercase()}" },
                        selectedContainerColor = menuAccentColor,
                        selectedContentColor = menuOnAccentColor,
                        unselectedContainerColor = menuUnselectedBg,
                        unselectedContentColor = menuTextColor
                    )

                    Text(
                        text = "Lyrics Preview Alignment",
                        style = MaterialTheme.typography.labelMedium,
                        color = menuMutedTextColor
                    )
                    ExpressiveConnectedButtonGroup(
                        items = NowPlayingControlsAlignment.entries,
                        selectedItem = liveDraft.lyricsAlignment,
                        labelProvider = { it.label },
                        onSelect = { la -> updateDraft { it.copy(lyricsAlignment = la) } },
                        testTagProvider = { la -> "np_menu_lyrics_align_${la.name.lowercase()}" },
                        selectedContainerColor = menuAccentColor,
                        selectedContentColor = menuOnAccentColor,
                        unselectedContainerColor = menuUnselectedBg,
                        unselectedContentColor = menuTextColor
                    )

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Lyrics Text Size",
                                style = MaterialTheme.typography.labelLarge,
                                color = menuTextColor
                            )
                            Text(
                                text = "${(liveDraft.lyricsTextScale.coerceIn(0.85f, 1.35f) * 100f).roundToInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = menuAccentColor
                            )
                        }
                        Slider(
                            value = liveDraft.lyricsTextScale.coerceIn(0.85f, 1.35f),
                            onValueChange = { raw ->
                                val stepped = ((raw * 20f).roundToInt() / 20f).coerceIn(0.85f, 1.35f)
                                updateDraft { it.copy(lyricsTextScale = stepped) }
                            },
                            valueRange = 0.85f..1.35f,
                            colors = SliderDefaults.colors(
                                thumbColor = menuAccentColor,
                                activeTrackColor = menuAccentColor,
                                inactiveTrackColor = menuUnselectedBg
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("now_playing_lyrics_scale_slider")
                        )
                    }
                }

                HorizontalDivider(color = menuDividerColor)

                val transparencyPct = ((1f - liveDraft.controlsAlpha.coerceIn(0.15f, 1.0f)) * 100f).roundToInt()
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
                                tint = menuMutedTextColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Button Transparency",
                                style = MaterialTheme.typography.labelLarge,
                                color = menuTextColor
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
                        value = 1f - liveDraft.controlsAlpha.coerceIn(0.15f, 1.0f),
                        onValueChange = { transparency ->
                            val alpha = (1f - transparency).coerceIn(0.15f, 1.0f)
                            val stepped = ((alpha * 20f).roundToInt() / 20f).coerceIn(0.15f, 1.0f)
                            updateDraft { it.copy(controlsAlpha = stepped) }
                        },
                        valueRange = 0f..0.85f,
                        colors = SliderDefaults.colors(
                            thumbColor = menuAccentColor,
                            activeTrackColor = menuAccentColor,
                            inactiveTrackColor = menuUnselectedBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("now_playing_controls_alpha_slider")
                    )
                }

                // Control Size slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Control Button Size",
                            style = MaterialTheme.typography.labelLarge,
                            color = menuTextColor
                        )
                        Text(
                            text = "${(liveDraft.controlScale.coerceIn(0.85f, 1.15f) * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = menuAccentColor
                        )
                    }
                    Slider(
                        value = liveDraft.controlScale.coerceIn(0.85f, 1.15f),
                        onValueChange = { raw ->
                            val stepped = ((raw * 20f).roundToInt() / 20f).coerceIn(0.85f, 1.15f)
                            updateDraft { it.copy(controlScale = stepped) }
                        },
                        valueRange = 0.85f..1.15f,
                        colors = SliderDefaults.colors(
                            thumbColor = menuAccentColor,
                            activeTrackColor = menuAccentColor,
                            inactiveTrackColor = menuUnselectedBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("now_playing_control_scale_slider")
                    )
                }

                // Card Corner Radius slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Card Corner Radius",
                            style = MaterialTheme.typography.labelLarge,
                            color = menuTextColor
                        )
                        Text(
                            text = "${liveDraft.cardCornerRadiusDp.roundToInt()} dp",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = menuAccentColor
                        )
                    }
                    Slider(
                        value = liveDraft.cardCornerRadiusDp.coerceIn(8f, 32f),
                        onValueChange = { raw ->
                            val snapped = ((raw / 2f).roundToInt() * 2f).coerceIn(8f, 32f)
                            updateDraft { it.copy(cardCornerRadiusDp = snapped) }
                        },
                        valueRange = 8f..32f,
                        colors = SliderDefaults.colors(
                            thumbColor = menuAccentColor,
                            activeTrackColor = menuAccentColor,
                            inactiveTrackColor = menuUnselectedBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("now_playing_card_radius_slider")
                    )
                }

                // Element Spacing slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Element Spacing",
                            style = MaterialTheme.typography.labelLarge,
                            color = menuTextColor
                        )
                        Text(
                            text = "${liveDraft.elementSpacingDp.roundToInt()} dp",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = menuAccentColor
                        )
                    }
                    Slider(
                        value = liveDraft.elementSpacingDp.coerceIn(4f, 22f),
                        onValueChange = { raw ->
                            val snapped = ((raw / 2f).roundToInt() * 2f).coerceIn(4f, 22f)
                            updateDraft { it.copy(elementSpacingDp = snapped) }
                        },
                        valueRange = 4f..22f,
                        colors = SliderDefaults.colors(
                            thumbColor = menuAccentColor,
                            activeTrackColor = menuAccentColor,
                            inactiveTrackColor = menuUnselectedBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("now_playing_spacing_slider")
                    )
                }

                // Title Size Scale slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Title Size",
                            style = MaterialTheme.typography.labelLarge,
                            color = menuTextColor
                        )
                        Text(
                            text = "${(liveDraft.titleScale.coerceIn(0.85f, 1.25f) * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = menuAccentColor
                        )
                    }
                    Slider(
                        value = liveDraft.titleScale.coerceIn(0.85f, 1.25f),
                        onValueChange = { raw ->
                            val stepped = ((raw * 20f).roundToInt() / 20f).coerceIn(0.85f, 1.25f)
                            updateDraft { it.copy(titleScale = stepped) }
                        },
                        valueRange = 0.85f..1.25f,
                        colors = SliderDefaults.colors(
                            thumbColor = menuAccentColor,
                            activeTrackColor = menuAccentColor,
                            inactiveTrackColor = menuUnselectedBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("now_playing_title_scale_slider")
                    )
                }

                HorizontalDivider(color = menuDividerColor)

                // Artwork Corner Radius slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Artwork Corner Radius",
                            style = MaterialTheme.typography.labelLarge,
                            color = menuTextColor
                        )
                        Text(
                            text = "${liveDraft.artCornerRadiusDp.roundToInt()} dp",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = menuAccentColor
                        )
                    }
                    Slider(
                        value = liveDraft.artCornerRadiusDp.coerceIn(0f, 48f),
                        onValueChange = { raw ->
                            val snapped = ((raw / 2f).roundToInt() * 2f).coerceIn(0f, 48f)
                            updateDraft { it.copy(artCornerRadiusDp = snapped) }
                        },
                        valueRange = 0f..48f,
                        colors = SliderDefaults.colors(
                            thumbColor = menuAccentColor,
                            activeTrackColor = menuAccentColor,
                            inactiveTrackColor = menuUnselectedBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("now_playing_corner_radius_slider")
                    )
                }

                Text(
                    text = "Title Alignment",
                    style = MaterialTheme.typography.labelMedium,
                    color = menuMutedTextColor
                )
                ExpressiveConnectedButtonGroup(
                    items = NowPlayingControlsAlignment.entries,
                    selectedItem = liveDraft.titleAlignment,
                    labelProvider = { it.label },
                    onSelect = { ta -> updateDraft { it.copy(titleAlignment = ta) } },
                    testTagProvider = { ta -> "np_menu_title_align_${ta.name.lowercase()}" },
                    selectedContainerColor = menuAccentColor,
                    selectedContentColor = menuOnAccentColor,
                    unselectedContainerColor = menuUnselectedBg,
                    unselectedContentColor = menuTextColor
                )

                Text(
                    text = "Seek Bar Style",
                    style = MaterialTheme.typography.labelMedium,
                    color = menuMutedTextColor
                )
                ExpressiveConnectedButtonGroup(
                    items = NowPlayingSeekBarStyle.entries,
                    selectedItem = liveDraft.seekBarStyle,
                    labelProvider = { it.label },
                    onSelect = { sb -> updateDraft { it.copy(seekBarStyle = sb) } },
                    testTagProvider = { sb -> "np_menu_seek_style_${sb.name.lowercase()}" },
                    selectedContainerColor = menuAccentColor,
                    selectedContentColor = menuOnAccentColor,
                    unselectedContainerColor = menuUnselectedBg,
                    unselectedContentColor = menuTextColor
                )

                HorizontalDivider(color = menuDividerColor)

                Column(
                    modifier = Modifier.onGloballyPositioned { sectionElementsY = it.positionInParent().y.roundToInt() },
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CustomizeSwitchRow(
                        label = "Chunky Card Progress Bar",
                        checked = liveDraft.cardStyleFullWidthSeekBar,
                        accentColor = menuAccentColor,
                        onAccentColor = menuOnAccentColor,
                        labelColor = menuTextColor,
                        testTag = "np_toggle_card_seek_bar",
                        onCheckedChange = { checked -> updateDraft { it.copy(cardStyleFullWidthSeekBar = checked) } }
                    )
                    CustomizeSwitchRow(
                        label = "Show Album Name",
                        checked = liveDraft.showAlbumName,
                        accentColor = menuAccentColor,
                        onAccentColor = menuOnAccentColor,
                        labelColor = menuTextColor,
                        testTag = "np_toggle_album_name",
                        onCheckedChange = { checked -> updateDraft { it.copy(showAlbumName = checked) } }
                    )
                    CustomizeSwitchRow(
                        label = "Show Format & Size Badge",
                        checked = liveDraft.showTrackBadge,
                        accentColor = menuAccentColor,
                        onAccentColor = menuOnAccentColor,
                        labelColor = menuTextColor,
                        testTag = "np_toggle_track_badge",
                        onCheckedChange = { checked -> updateDraft { it.copy(showTrackBadge = checked) } }
                    )
                    CustomizeSwitchRow(
                        label = "Show Header Theme Toggle",
                        checked = liveDraft.showHeaderThemeToggle,
                        accentColor = menuAccentColor,
                        onAccentColor = menuOnAccentColor,
                        labelColor = menuTextColor,
                        testTag = "np_toggle_header_theme",
                        onCheckedChange = { checked -> updateDraft { it.copy(showHeaderThemeToggle = checked) } }
                    )
                    CustomizeSwitchRow(
                        label = "Artwork Shadow",
                        checked = liveDraft.showArtShadow,
                        accentColor = menuAccentColor,
                        onAccentColor = menuOnAccentColor,
                        labelColor = menuTextColor,
                        testTag = "np_toggle_art_shadow",
                        onCheckedChange = { checked -> updateDraft { it.copy(showArtShadow = checked) } }
                    )
                    CustomizeSwitchRow(
                        label = "Show Seek Timestamps",
                        checked = liveDraft.showSeekTimes,
                        accentColor = menuAccentColor,
                        onAccentColor = menuOnAccentColor,
                        labelColor = menuTextColor,
                        testTag = "np_toggle_seek_times",
                        onCheckedChange = { checked -> updateDraft { it.copy(showSeekTimes = checked) } }
                    )
                    CustomizeSwitchRow(
                        label = "Show Lyrics Preview",
                        checked = liveDraft.showLyricsPreview,
                        accentColor = menuAccentColor,
                        onAccentColor = menuOnAccentColor,
                        labelColor = menuTextColor,
                        testTag = "np_toggle_lyrics_preview",
                        onCheckedChange = { checked -> updateDraft { it.copy(showLyricsPreview = checked) } }
                    )
                    CustomizeSwitchRow(
                        label = "Show Bottom Action Dock",
                        checked = liveDraft.showBottomDock,
                        accentColor = menuAccentColor,
                        onAccentColor = menuOnAccentColor,
                        labelColor = menuTextColor,
                        testTag = "np_toggle_bottom_dock",
                        onCheckedChange = { checked -> updateDraft { it.copy(showBottomDock = checked) } }
                    )
                    CustomizeSwitchRow(
                        label = "Show Ambient Glow",
                        checked = liveDraft.showAmbientGlow,
                        accentColor = menuAccentColor,
                        onAccentColor = menuOnAccentColor,
                        labelColor = menuTextColor,
                        testTag = "np_toggle_ambient_glow",
                        onCheckedChange = { checked -> updateDraft { it.copy(showAmbientGlow = checked) } }
                    )
                    CustomizeSwitchRow(
                        label = "Show Remaining Time (-m:ss)",
                        checked = liveDraft.showRemainingTime,
                        accentColor = menuAccentColor,
                        onAccentColor = menuOnAccentColor,
                        labelColor = menuTextColor,
                        testTag = "np_toggle_remaining_time",
                        onCheckedChange = { checked -> updateDraft { it.copy(showRemainingTime = checked) } }
                    )
                    CustomizeSwitchRow(
                        label = "Show Artist Name",
                        checked = liveDraft.showArtistName,
                        accentColor = menuAccentColor,
                        onAccentColor = menuOnAccentColor,
                        labelColor = menuTextColor,
                        testTag = "np_toggle_artist_name",
                        onCheckedChange = { checked -> updateDraft { it.copy(showArtistName = checked) } }
                    )
                    CustomizeSwitchRow(
                        label = "Show Favorite Button",
                        checked = liveDraft.showFavoriteButton,
                        accentColor = menuAccentColor,
                        onAccentColor = menuOnAccentColor,
                        labelColor = menuTextColor,
                        testTag = "np_toggle_favorite_button",
                        onCheckedChange = { checked -> updateDraft { it.copy(showFavoriteButton = checked) } }
                    )
                    CustomizeSwitchRow(
                        label = "Show Shuffle & Repeat",
                        checked = liveDraft.showSecondaryControls,
                        accentColor = menuAccentColor,
                        onAccentColor = menuOnAccentColor,
                        labelColor = menuTextColor,
                        testTag = "np_toggle_secondary_controls",
                        onCheckedChange = { checked -> updateDraft { it.copy(showSecondaryControls = checked) } }
                    )
                    CustomizeSwitchRow(
                        label = "Show Volume Slider",
                        checked = liveDraft.showVolumeSlider,
                        accentColor = menuAccentColor,
                        onAccentColor = menuOnAccentColor,
                        labelColor = menuTextColor,
                        testTag = "np_toggle_volume_slider",
                        onCheckedChange = { checked -> updateDraft { it.copy(showVolumeSlider = checked) } }
                    )
                    CustomizeSwitchRow(
                        label = "Play/Pause Artwork Zoom",
                        checked = liveDraft.playPauseArtZoom,
                        accentColor = menuAccentColor,
                        onAccentColor = menuOnAccentColor,
                        labelColor = menuTextColor,
                        testTag = "np_toggle_art_zoom",
                        onCheckedChange = { checked -> updateDraft { it.copy(playPauseArtZoom = checked) } }
                    )
                }
            }
        }
    }

    // Intercept Back press while live-editing so the player's BackHandler doesn't collapse Now Playing first
    BackHandler(enabled = showCustomizeSheet) {
        if (peekFullScreen) {
            peekFullScreen = false
        } else {
            cancelCustomizeEditor()
        }
    }
    } // end outer Box

    if (showLayoutPickerDialog) {
        NowPlayingLayoutPickerDialog(
            selectedLook = liveDraft.nowPlayingLook,
            songTitle = song.title,
            songArtist = song.artist,
            artUri = song.effectiveArtUri,
            albumArtPalette = albumArtPalette,
            onApply = { look ->
                if (showCustomizeSheet) {
                    selectEditorLook(look, true)
                } else {
                    onNowPlayingLookChange(look)
                }
            },
            onDismiss = { showLayoutPickerDialog = false }
        )
    }

    if (showCopyPlayerDialog) {
        CopyPlayerSettingsDialog(
            sourceLook = editorTargetLook,
            activeLook = pendingActiveLook ?: nowPlayingLook,
            onSelectTarget = { targetLook ->
                val copied = liveDraft.copy(nowPlayingLook = targetLook)
                if (customizeInitialMap[targetLook] == null) {
                    customizeInitialMap = customizeInitialMap + (targetLook to baselineForLook(targetLook))
                }
                customizeDraftsMap = customizeDraftsMap + (targetLook to copied)
                showCopyPlayerDialog = false
                onNotifyMessage?.invoke("Copied ${editorTargetLook.label} settings to ${targetLook.label} — tap Apply to save")
            },
            onDismiss = { showCopyPlayerDialog = false }
        )
    }

    if (showQueueSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showQueueSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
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
                        val artZoom by animateFloatAsState(
                            targetValue = if (active) 1.06f else 1f,
                            animationSpec = if (reducedMotion) snap() else ExpressiveMotion.tactileSpring(reducedMotion = false),
                            label = "queueItemArtZoom"
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem()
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
                                artUri = item.effectiveArtUri,
                                contentDescription = item.title,
                                shape = RoundedCornerShape(8.dp),
                                iconSize = 20.dp,
                                allowAnimation = false,
                                modifier = Modifier
                                    .size(42.dp)
                                    .graphicsLayer {
                                        scaleX = artZoom
                                        scaleY = artZoom
                                    }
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

    if (showEditTrackInfoDialog) {
        EditTrackMetadataDialog(
            song = song,
            onSave = { newTitle, newArtist, newAlbum, newAlbumArtist, newGenre, newCoverUri, resetCustomCover, refetchLyrics ->
                onEditTrackMetadata(
                    song.id,
                    newTitle,
                    newArtist,
                    newAlbum,
                    newAlbumArtist,
                    newGenre,
                    newCoverUri,
                    resetCustomCover,
                    refetchLyrics
                )
            },
            onDismiss = { showEditTrackInfoDialog = false }
        )
    }

    if (showTagEditorSheet) {
        TagEditorSheet(
            song = song,
            onSaveTags = onEditTrackTags,
            onCommitPendingWrite = onCommitPendingTagWrite,
            onDismiss = { showTagEditorSheet = false }
        )
    }
}

internal enum class NowPlayingContentBlock {
    SEEK_BAR,
    LYRICS_PREVIEW,
    CONTROLS
}

internal fun orderedNowPlayingBlocks(
    controlsPlacement: NowPlayingControlsPlacement,
    lyricsPlacement: NowPlayingLyricsPlacement
): List<NowPlayingContentBlock> = when (controlsPlacement) {
    NowPlayingControlsPlacement.BELOW_SEEK_BAR -> when (lyricsPlacement) {
        NowPlayingLyricsPlacement.ABOVE_SEEK_BAR -> listOf(
            NowPlayingContentBlock.LYRICS_PREVIEW,
            NowPlayingContentBlock.SEEK_BAR,
            NowPlayingContentBlock.CONTROLS
        )
        NowPlayingLyricsPlacement.BELOW_SEEK_BAR -> listOf(
            NowPlayingContentBlock.SEEK_BAR,
            NowPlayingContentBlock.LYRICS_PREVIEW,
            NowPlayingContentBlock.CONTROLS
        )
        NowPlayingLyricsPlacement.BELOW_CONTROLS -> listOf(
            NowPlayingContentBlock.SEEK_BAR,
            NowPlayingContentBlock.CONTROLS,
            NowPlayingContentBlock.LYRICS_PREVIEW
        )
    }
    NowPlayingControlsPlacement.ABOVE_SEEK_BAR -> when (lyricsPlacement) {
        NowPlayingLyricsPlacement.ABOVE_SEEK_BAR -> listOf(
            NowPlayingContentBlock.LYRICS_PREVIEW,
            NowPlayingContentBlock.CONTROLS,
            NowPlayingContentBlock.SEEK_BAR
        )
        NowPlayingLyricsPlacement.BELOW_SEEK_BAR -> listOf(
            NowPlayingContentBlock.CONTROLS,
            NowPlayingContentBlock.SEEK_BAR,
            NowPlayingContentBlock.LYRICS_PREVIEW
        )
        NowPlayingLyricsPlacement.BELOW_CONTROLS -> listOf(
            NowPlayingContentBlock.CONTROLS,
            NowPlayingContentBlock.LYRICS_PREVIEW,
            NowPlayingContentBlock.SEEK_BAR
        )
    }
}

internal enum class TransportSlot {
    PREVIOUS,
    PLAY_PAUSE,
    NEXT
}

internal fun orderedTransportSlots(order: NowPlayingButtonOrder): List<TransportSlot> = when (order) {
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

internal fun Modifier.pinchToResizeArtwork(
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
                if (zoom != 1f || didPinch) {
                    didPinch = true
                    latestScale = (latestScale * zoom).coerceIn(0.55f, 1.50f)
                    onScaleChange(latestScale)
                    event.changes.forEach { if (it.pressed) it.consume() }
                }
            } else if (didPinch) {
                // Consume trailing single-finger motion while lifting off a pinch so it never triggers a track swipe.
                event.changes.forEach { if (it.pressed) it.consume() }
            }
        } while (event.changes.any { it.pressed })

        if (didPinch) {
            val snapped = ((latestScale * 20f).roundToInt() / 20f).coerceIn(0.55f, 1.50f)
            onScaleChange(snapped)
            onScaleCommit(snapped)
        }
    }
}

/**
 * Pure decision helper for horizontal swipe-to-skip gestures.
 * Returns `1` for Skip Next (left), `-1` for Skip Previous (right), or `0` to snap back.
 */
internal fun resolveHorizontalSwipeSkipDecision(
    offsetPx: Float,
    velocityPxPerSec: Float,
    thresholdPx: Float,
    minFlickDistancePx: Float,
    velocityThresholdPxPerSec: Float = 650f,
    reverseCancelVelocityPxPerSec: Float = 250f
): Int {
    val safeThreshold = thresholdPx.coerceAtLeast(1f)
    val safeMinFlick = minFlickDistancePx.coerceIn(0f, safeThreshold)
    val flickNext = velocityPxPerSec < -velocityThresholdPxPerSec && offsetPx <= -safeMinFlick
    val dragNext = velocityPxPerSec <= reverseCancelVelocityPxPerSec && offsetPx <= -safeThreshold
    val flickPrev = velocityPxPerSec > velocityThresholdPxPerSec && offsetPx >= safeMinFlick
    val dragPrev = velocityPxPerSec >= -reverseCancelVelocityPxPerSec && offsetPx >= safeThreshold
    return when {
        (flickNext || dragNext) && !flickPrev -> 1
        (flickPrev || dragPrev) && !flickNext -> -1
        else -> 0
    }
}

/**
 * Pure decision helper for vertical swipe-to-collapse gestures.
 */
internal fun shouldTriggerVerticalDismiss(
    offsetYPx: Float,
    velocityYPxPerSec: Float,
    thresholdPx: Float,
    minFlickDistancePx: Float,
    velocityThresholdPxPerSec: Float = 900f
): Boolean {
    val safeThreshold = thresholdPx.coerceAtLeast(1f)
    val safeMinFlick = minFlickDistancePx.coerceIn(0f, safeThreshold)
    return offsetYPx >= safeThreshold || (velocityYPxPerSec > velocityThresholdPxPerSec && offsetYPx >= safeMinFlick)
}

internal class HorizontalSwipeSkipState(
    val offsetX: Animatable<Float, AnimationVector1D>,
    val thresholdPx: Float,
    val maxOffsetPx: Float
) {
    private val safeThresholdPx: Float = thresholdPx.coerceAtLeast(1f)
    internal var activeOwner: Any? = null
    internal var dragAccumX: Float = 0f
    internal var dragJob: Job? = null
    internal var crossedThreshold: Boolean = false

    val progress: Float
        get() = (abs(offsetX.value) / safeThresholdPx).coerceIn(0f, 1f)
    val isSwipingNext: Boolean by derivedStateOf {
        offsetX.value < -safeThresholdPx * 0.22f
    }
    val isSwipingPrevious: Boolean by derivedStateOf {
        offsetX.value > safeThresholdPx * 0.22f
    }
}

@Composable
internal fun rememberHorizontalSwipeSkipState(
    thresholdDp: Dp = 64.dp,
    maxDragDp: Dp = 116.dp
): HorizontalSwipeSkipState {
    val density = LocalDensity.current
    val thresholdPx = with(density) { thresholdDp.toPx() }.coerceAtLeast(1f)
    val maxOffsetPx = with(density) { maxDragDp.toPx() }.coerceAtLeast(thresholdPx)
    val offsetX = remember { Animatable(0f) }
    return remember(thresholdPx, maxOffsetPx) {
        HorizontalSwipeSkipState(
            offsetX = offsetX,
            thresholdPx = thresholdPx,
            maxOffsetPx = maxOffsetPx
        )
    }
}

@Composable
internal fun Modifier.horizontalSwipeToSkip(
    state: HorizontalSwipeSkipState,
    reducedMotion: Boolean,
    enabled: Boolean = true,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit
): Modifier {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val echoXHaptics = LocalEchoXHaptics.current
    val ownerToken = remember { Any() }
    val currentState by rememberUpdatedState(state)
    val currentReducedMotion by rememberUpdatedState(reducedMotion)
    val currentOnSkipNext by rememberUpdatedState(onSkipNext)
    val currentOnSkipPrevious by rememberUpdatedState(onSkipPrevious)
    val minFlickDistancePx = remember(density, state.thresholdPx) {
        minOf(with(density) { 18.dp.toPx() }, state.thresholdPx * 0.28f)
    }

    DisposableEffect(state, ownerToken) {
        onDispose {
            if (state.activeOwner === ownerToken) {
                state.activeOwner = null
                state.crossedThreshold = false
                state.dragAccumX = 0f
                state.dragJob?.cancel()
                state.dragJob = scope.launch { state.offsetX.snapTo(0f) }
            }
        }
    }

    val draggableState = rememberDraggableState { delta ->
        val activeState = currentState
        if (activeState.activeOwner !== ownerToken) return@rememberDraggableState
        val next = (activeState.dragAccumX + delta).coerceIn(-activeState.maxOffsetPx, activeState.maxOffsetPx)
        activeState.dragAccumX = next
        val isPast = abs(next) >= activeState.thresholdPx
        if (isPast && !activeState.crossedThreshold) {
            activeState.crossedThreshold = true
            echoXHaptics.perform(EchoXHapticAction.TAB_SWITCH)
        } else if (!isPast && activeState.crossedThreshold) {
            activeState.crossedThreshold = false
        }
        activeState.dragJob?.cancel()
        activeState.dragJob = scope.launch { activeState.offsetX.snapTo(next) }
    }
    return this.draggable(
        orientation = Orientation.Horizontal,
        enabled = enabled,
        state = draggableState,
        onDragStarted = {
            val activeState = currentState
            activeState.activeOwner = ownerToken
            activeState.dragJob?.cancel()
            activeState.dragJob = null
            activeState.dragAccumX = activeState.offsetX.value.coerceIn(-activeState.maxOffsetPx, activeState.maxOffsetPx)
            activeState.crossedThreshold = abs(activeState.dragAccumX) >= activeState.thresholdPx
        },
        onDragStopped = { velocity ->
            val activeState = currentState
            if (activeState.activeOwner !== ownerToken) return@draggable
            activeState.activeOwner = null
            activeState.dragJob?.cancel()
            activeState.dragJob = null
            activeState.crossedThreshold = false
            val finalOffset = activeState.dragAccumX
            activeState.dragAccumX = 0f
            when (
                resolveHorizontalSwipeSkipDecision(
                    offsetPx = finalOffset,
                    velocityPxPerSec = velocity,
                    thresholdPx = activeState.thresholdPx,
                    minFlickDistancePx = minFlickDistancePx
                )
            ) {
                1 -> {
                    echoXHaptics.perform(EchoXHapticAction.SWIPE_TRIGGER)
                    currentOnSkipNext()
                }
                -1 -> {
                    echoXHaptics.perform(EchoXHapticAction.SWIPE_TRIGGER)
                    currentOnSkipPrevious()
                }
            }
            activeState.dragJob = scope.launch {
                if (activeState.offsetX.value != finalOffset) {
                    activeState.offsetX.snapTo(finalOffset)
                }
                activeState.offsetX.animateTo(
                    targetValue = 0f,
                    animationSpec = ExpressiveMotion.pillSpatialSpring(currentReducedMotion)
                )
            }
        }
    )
}

@Composable
internal fun SwipeToSkipOverlayBadge(
    state: HorizontalSwipeSkipState,
    modifier: Modifier = Modifier
) {
    val showNext = state.isSwipingNext
    val showPrev = state.isSwipingPrevious
    if (!showNext && !showPrev) return
    val badgeAlpha = (state.progress * 0.92f).coerceIn(0f, 0.92f)
    Box(modifier = modifier.padding(horizontal = 16.dp)) {
        Surface(
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.62f * badgeAlpha),
            modifier = Modifier
                .size(52.dp)
                .align(if (showPrev) Alignment.CenterStart else Alignment.CenterEnd)
                .testTag(if (showPrev) "artwork_swipe_prev_indicator" else "artwork_swipe_next_indicator")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (showPrev) Icons.Rounded.SkipPrevious else Icons.Rounded.SkipNext,
                    contentDescription = if (showPrev) "Previous track" else "Next track",
                    tint = Color.White.copy(alpha = badgeAlpha),
                    modifier = Modifier.size(28.dp)
                )
            }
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
    controlScale: Float = 1.0f,
    playButtonShape: NowPlayingPlayButtonShape = NowPlayingPlayButtonShape.ROUNDED,
    onSkipPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val safeAlpha = buttonAlpha.coerceIn(0.15f, 1.0f)
    val safeScale = controlScale.coerceIn(0.85f, 1.15f)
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
        targetValue = if (playPressed) 0.88f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "expPlayScale"
    )
    val playPressAlpha by animateFloatAsState(
        targetValue = if (playPressed) 0.86f else 1f,
        animationSpec = ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion),
        label = "expPlayAlpha"
    )

    val prevInteraction = remember { MutableInteractionSource() }
    val prevPressed by prevInteraction.collectIsPressedAsState()
    val prevScale by animateFloatAsState(
        targetValue = if (prevPressed) 0.94f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "expPrevScale"
    )
    val prevPressAlpha by animateFloatAsState(
        targetValue = if (prevPressed) 0.84f else 1f,
        animationSpec = ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion),
        label = "expPrevAlpha"
    )

    val nextInteraction = remember { MutableInteractionSource() }
    val nextPressed by nextInteraction.collectIsPressedAsState()
    val nextScale by animateFloatAsState(
        targetValue = if (nextPressed) 0.94f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "expNextScale"
    )
    val nextPressAlpha by animateFloatAsState(
        targetValue = if (nextPressed) 0.84f else 1f,
        animationSpec = ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion),
        label = "expNextAlpha"
    )

    val slots = remember(buttonOrder) { orderedTransportSlots(buttonOrder) }
    val playPillWidth = if (compactHeight) {
        98.dp * safeScale
    } else {
        minOf(132.dp * safeScale, (maxRowWidth - (buttonSize * 2) - 24.dp).coerceAtLeast(96.dp))
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp, alignment.toHorizontalAlignment()),
        verticalAlignment = Alignment.CenterVertically
    ) {
        slots.forEach { slot ->
            when (slot) {
                TransportSlot.PLAY_PAUSE -> {
                    val expPlayShape = when (playButtonShape) {
                        NowPlayingPlayButtonShape.CIRCLE -> CircleShape
                        NowPlayingPlayButtonShape.ROUNDED -> RoundedCornerShape(18.dp)
                        NowPlayingPlayButtonShape.PILL -> CircleShape
                    }
                    val expPlayWidth = if (playButtonShape == NowPlayingPlayButtonShape.CIRCLE) buttonSize else playPillWidth
                    Surface(
                        shape = expPlayShape,
                        color = playBg,
                        border = borderStroke,
                        modifier = Modifier
                            .width(expPlayWidth)
                            .height(buttonSize)
                            .graphicsLayer {
                                scaleX = playScale
                                scaleY = playScale
                                alpha = playPressAlpha
                            }
                            .clip(expPlayShape)
                            .clickable(
                                interactionSource = playInteraction,
                                indication = androidx.compose.material3.ripple(),
                                onClick = onTogglePlayPause
                            )
                            .testTag("now_playing_play_pause")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AnimatedContent(
                                targetState = isPlaying,
                                transitionSpec = {
                                    (scaleIn(initialScale = 0.88f, animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion)) +
                                        fadeIn(ExpressiveMotion.snappyTween(160, reducedMotion = reducedMotion))) togetherWith
                                        (scaleOut(targetScale = 0.88f, animationSpec = ExpressiveMotion.snappyTween(120, reducedMotion = reducedMotion)) +
                                            fadeOut(ExpressiveMotion.snappyTween(120, reducedMotion = reducedMotion)))
                                },
                                label = "expPlayPauseText"
                            ) { playing ->
                                Text(
                                    text = if (playing) "PAUSE" else "PLAY",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = if (compactHeight) 16.sp else 20.sp,
                                    letterSpacing = 1.sp,
                                    color = playFg
                                )
                            }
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
                                alpha = prevPressAlpha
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
                                alpha = nextPressAlpha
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
    onSkipPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    modifier: Modifier = Modifier,
    alignment: NowPlayingControlsAlignment = NowPlayingControlsAlignment.CENTER,
    buttonOrder: NowPlayingButtonOrder = NowPlayingButtonOrder.PREV_PLAY_NEXT,
    buttonAlpha: Float = 1.0f,
    controlScale: Float = 1.0f,
    playButtonShape: NowPlayingPlayButtonShape = NowPlayingPlayButtonShape.ROUNDED
) {
    val reducedMotion = rememberReducedMotion()
    val safeAlpha = buttonAlpha.coerceIn(0.15f, 1.0f)
    val safeScale = controlScale.coerceIn(0.85f, 1.15f)
    val prevInteraction = remember { MutableInteractionSource() }
    val prevPressed by prevInteraction.collectIsPressedAsState()
    val prevInnerCorner by animateDpAsState(
        targetValue = if (prevPressed) 20.dp else 8.dp,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "prevInnerCorner"
    )
    val prevScale by animateFloatAsState(
        targetValue = if (prevPressed) 0.94f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "prevScale"
    )
    val prevPressAlpha by animateFloatAsState(
        targetValue = if (prevPressed) 0.84f else 1f,
        animationSpec = ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion),
        label = "prevAlpha"
    )

    val playInteraction = remember { MutableInteractionSource() }
    val playPressed by playInteraction.collectIsPressedAsState()
    val playCorner by animateDpAsState(
        targetValue = when {
            playPressed -> 14.dp
            isPlaying -> 18.dp
            else -> 32.dp
        },
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "playCorner"
    )
    val playWidth by animateDpAsState(
        targetValue = when {
            playPressed -> 106.dp * safeScale
            isPlaying -> 100.dp * safeScale
            else -> 92.dp * safeScale
        },
        animationSpec = ExpressiveMotion.snappySpatialSpec(reducedMotion),
        label = "playWidth"
    )
    val playScale by animateFloatAsState(
        targetValue = if (playPressed) 0.88f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "playScale"
    )
    val playPressAlpha by animateFloatAsState(
        targetValue = if (playPressed) 0.86f else 1f,
        animationSpec = ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion),
        label = "playAlpha"
    )

    val nextInteraction = remember { MutableInteractionSource() }
    val nextPressed by nextInteraction.collectIsPressedAsState()
    val nextInnerCorner by animateDpAsState(
        targetValue = if (nextPressed) 20.dp else 8.dp,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "nextInnerCorner"
    )
    val nextScale by animateFloatAsState(
        targetValue = if (nextPressed) 0.94f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "nextScale"
    )
    val nextPressAlpha by animateFloatAsState(
        targetValue = if (nextPressed) 0.84f else 1f,
        animationSpec = ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion),
        label = "nextAlpha"
    )

    val sideBg = NowPlayingControlSurface.copy(alpha = (0.94f * safeAlpha).coerceIn(0.14f, 0.94f))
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
                            .width(72.dp * safeScale)
                            .height(60.dp * safeScale)
                            .graphicsLayer {
                                scaleX = prevScale
                                scaleY = prevScale
                                alpha = prevPressAlpha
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
                    val playShape = when (playButtonShape) {
                        NowPlayingPlayButtonShape.CIRCLE -> CircleShape
                        NowPlayingPlayButtonShape.ROUNDED -> RoundedCornerShape(playCorner)
                        NowPlayingPlayButtonShape.PILL -> CircleShape
                    }
                    val resolvedDefPlayWidth = if (playButtonShape == NowPlayingPlayButtonShape.CIRCLE) {
                        64.dp * safeScale
                    } else {
                        playWidth
                    }
                    Surface(
                        shape = playShape,
                        color = playBg,
                        border = playBorder,
                        shadowElevation = if (safeAlpha >= 0.72f) 6.dp else 0.dp,
                        modifier = Modifier
                            .width(resolvedDefPlayWidth)
                            .height(64.dp * safeScale)
                            .graphicsLayer {
                                scaleX = playScale
                                scaleY = playScale
                                alpha = playPressAlpha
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
                            AnimatedContent(
                                targetState = isPlaying,
                                transitionSpec = {
                                    (scaleIn(initialScale = 0.84f, animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion)) +
                                        fadeIn(ExpressiveMotion.snappyTween(160, reducedMotion = reducedMotion))) togetherWith
                                        (scaleOut(targetScale = 0.84f, animationSpec = ExpressiveMotion.snappyTween(120, reducedMotion = reducedMotion)) +
                                            fadeOut(ExpressiveMotion.snappyTween(120, reducedMotion = reducedMotion)))
                                },
                                label = "splitPlayPauseIcon"
                            ) { playing ->
                                Icon(
                                    imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (playing) "Pause" else "Play",
                                    tint = playIconTint,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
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
                            .width(72.dp * safeScale)
                            .height(60.dp * safeScale)
                            .graphicsLayer {
                                scaleX = nextScale
                                scaleY = nextScale
                                alpha = nextPressAlpha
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
    stateKey: Any = active,
    activeBg: Color = NowPlayingPlaySurface.copy(alpha = 0.28f),
    activeTint: Color = NowPlayingPlaySurface,
    inactiveBg: Color = NowPlayingDockButton
) {
    val reducedMotion = rememberReducedMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val outerRadius = 22.dp
    val innerRadius by animateDpAsState(
        targetValue = if (active || pressed) 22.dp else 8.dp,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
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
        animationSpec = ExpressiveMotion.snappyTween(200, reducedMotion = reducedMotion),
        label = "dockBg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (active) activeTint else Color.White,
        animationSpec = ExpressiveMotion.snappyTween(200, reducedMotion = reducedMotion),
        label = "dockTint"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "dockScale"
    )
    val pressAlpha by animateFloatAsState(
        targetValue = if (pressed) 0.82f else 1f,
        animationSpec = ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion),
        label = "dockAlpha"
    )

    Surface(
        shape = shape,
        color = bgColor,
        modifier = modifier
            .height(50.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                alpha = pressAlpha
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
    ) {
        Box(contentAlignment = Alignment.Center) {
            AnimatedContent(
                targetState = Pair(icon, stateKey),
                transitionSpec = {
                    (scaleIn(initialScale = 0.82f, animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion)) +
                        fadeIn(ExpressiveMotion.snappyTween(160, reducedMotion = reducedMotion))) togetherWith
                        (scaleOut(targetScale = 0.82f, animationSpec = ExpressiveMotion.snappyTween(120, reducedMotion = reducedMotion)) +
                            fadeOut(ExpressiveMotion.snappyTween(120, reducedMotion = reducedMotion)))
                },
                label = "dockIconTransition"
            ) { (resolvedIcon, _) ->
                Icon(
                    imageVector = resolvedIcon,
                    contentDescription = contentDescription,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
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
    isScrubbing: Boolean = false,
    scrubTimeLabel: String? = null,
    seekBarStyle: NowPlayingSeekBarStyle = NowPlayingSeekBarStyle.WAVY
) {
    val reducedMotion = rememberReducedMotion()
    val waveformPeaks = com.example.ui.components.LocalWaveformPeaks.current
    val isWaveform = seekBarStyle == NowPlayingSeekBarStyle.WAVEFORM
    val useWave = seekBarStyle == NowPlayingSeekBarStyle.WAVY
    val amplitudeState = animateFloatAsState(
        targetValue = if (useWave && isPlaying && !isScrubbing) 1f else 0f,
        animationSpec = ExpressiveMotion.snappyTween(220, reducedMotion = reducedMotion),
        label = "waveAmplitude"
    )
    val thumbHaloAlphaState = animateFloatAsState(
        targetValue = if (isScrubbing) 1f else 0f,
        animationSpec = ExpressiveMotion.snappyTween(160, reducedMotion = reducedMotion),
        label = "thumbHaloAlpha"
    )
    val thumbWidthDpState = animateDpAsState(
        targetValue = when {
            seekBarStyle == NowPlayingSeekBarStyle.THICK && isScrubbing -> 8.dp
            seekBarStyle == NowPlayingSeekBarStyle.THICK -> 6.dp
            isWaveform && isScrubbing -> 5.dp
            isWaveform -> 3.dp
            isScrubbing -> 6.dp
            else -> 4.dp
        },
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "thumbWidth"
    )
    val shouldAnimateWave = useWave && isPlaying && !isScrubbing && !reducedMotion
    val wavePhaseState = if (shouldAnimateWave) {
        val infiniteTransition = rememberInfiniteTransition(label = "wavePhase")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = LinearEasing),
                repeatMode = AnimRepeatMode.Restart
            ),
            label = "phase"
        )
    } else {
        null
    }
    val wavePath = remember { Path() }
    var barWidthPx by remember { mutableFloatStateOf(0f) }
    var lastScrubFraction by remember { mutableFloatStateOf(progress.coerceIn(0f, 1f)) }
    val density = LocalDensity.current

    Box(
        modifier = modifier
            .height(36.dp)
            .onSizeChanged { barWidthPx = it.width.toFloat() }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val fraction = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        lastScrubFraction = fraction
                        onScrubStart(fraction)
                        onScrubEnd(fraction)
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            val fraction = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                            lastScrubFraction = fraction
                            onScrubStart(fraction)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val fraction = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                            lastScrubFraction = fraction
                            onScrubMove(fraction)
                        },
                        onDragEnd = {
                            onScrubEnd(lastScrubFraction)
                        },
                        onDragCancel = {
                            onScrubEnd(lastScrubFraction)
                        }
                    )
                }
        ) {
            val centerY = size.height / 2f
            val strokePx = if (seekBarStyle == NowPlayingSeekBarStyle.THICK) 6.5.dp.toPx() else 4.dp.toPx()
            val thumbStrokePx = thumbWidthDpState.value.toPx()
            val thumbHalfWidth = thumbStrokePx / 2f
            val thumbHalfHeight = if (isScrubbing) 13.dp.toPx() else 11.dp.toPx()
            val trackGap = 6.dp.toPx()
            val horizontalPad = 4.dp.toPx()
            val usableWidth = (size.width - horizontalPad * 2f).coerceAtLeast(1f)
            val thumbX = horizontalPad + usableWidth * progress.coerceIn(0f, 1f)
            val trackRightEnd = size.width - horizontalPad

            if (isWaveform) {
                val peaks = if (waveformPeaks.isNotEmpty()) {
                    waveformPeaks
                } else {
                    com.example.data.audio.WaveformRepository.placeholderWaveform(1L)
                }
                val targetBarPitch = 4.5.dp.toPx()
                val renderBarCount = (usableWidth / targetBarPitch).toInt().coerceIn(24, peaks.size)
                val stepPx = usableWidth / renderBarCount.coerceAtLeast(1)
                val barStrokePx = (stepPx * 0.56f).coerceIn(1.8.dp.toPx(), 3.4.dp.toPx())
                val maxBarHalfH = (size.height * 0.40f).coerceAtLeast(6.dp.toPx())
                val minBarHalfH = 2.dp.toPx()
                val playedColor = activeColor
                val unplayedColor = inactiveColor.copy(alpha = (inactiveColor.alpha * 1.15f).coerceIn(0.26f, 0.72f))

                for (i in 0 until renderBarCount) {
                    val sampleIdx = ((i.toFloat() / renderBarCount.coerceAtLeast(1)) * peaks.size)
                        .toInt()
                        .coerceIn(0, peaks.lastIndex)
                    val amp = peaks[sampleIdx].coerceIn(0.14f, 1f)
                    val x = horizontalPad + i * stepPx + stepPx * 0.5f
                    if (kotlin.math.abs(x - thumbX) < thumbHalfWidth + 1.5.dp.toPx()) continue
                    val distFactor = if (isScrubbing) {
                        val dist = kotlin.math.abs(x - thumbX)
                        val boost = (1f - (dist / 22.dp.toPx())).coerceIn(0f, 1f)
                        1f + boost * 0.22f
                    } else {
                        1f
                    }
                    val halfH = (minBarHalfH + (maxBarHalfH - minBarHalfH) * amp * distFactor)
                        .coerceAtMost(size.height * 0.46f)
                    val barColor = if (x <= thumbX) playedColor else unplayedColor
                    drawLine(
                        color = barColor,
                        start = Offset(x, centerY - halfH),
                        end = Offset(x, centerY + halfH),
                        strokeWidth = barStrokePx,
                        cap = StrokeCap.Round
                    )
                }
            } else {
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

                // Active segment: wavy when playing, damped flat straight bar when paused or scrubbing
                val activeStart = horizontalPad
                val activeEnd = (thumbX - thumbHalfWidth - 2.dp.toPx()).coerceAtLeast(activeStart)
                val amplitude = 4.5.dp.toPx() * amplitudeState.value
                val wavelength = 34.dp.toPx()
                val effectivePhase = wavePhaseState?.value ?: 0f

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
                        wavePath.rewind()
                        var x = activeStart
                        val step = 2.dp.toPx()
                        val startY = centerY + sin(((x - activeStart) / wavelength) * 2f * PI.toFloat() - effectivePhase) * amplitude
                        wavePath.moveTo(x, startY)
                        while (x < activeEnd) {
                            x = (x + step).coerceAtMost(activeEnd)
                            val y = centerY + sin(((x - activeStart) / wavelength) * 2f * PI.toFloat() - effectivePhase) * amplitude
                            wavePath.lineTo(x, y)
                        }
                        drawPath(
                            path = wavePath,
                            color = activeColor,
                            style = Stroke(
                                width = strokePx,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }
            }

            // Soft halo glow around the morphing thumb pill while scrubbing
            val thumbHaloAlpha = thumbHaloAlphaState.value
            if (thumbHaloAlpha > 0.01f) {
                drawCircle(
                    color = activeColor.copy(alpha = 0.28f * thumbHaloAlpha),
                    radius = 16.dp.toPx() * (0.8f + 0.2f * thumbHaloAlpha),
                    center = Offset(thumbX, centerY)
                )
            }

            // Vertical rounded pill handle thumb matching reference screenshots
            drawLine(
                color = activeColor,
                start = Offset(thumbX, centerY - thumbHalfHeight),
                end = Offset(thumbX, centerY + thumbHalfHeight),
                strokeWidth = thumbStrokePx,
                cap = StrokeCap.Round
            )
        }

        // Floating scrub timestamp bubble centered over thumb (clamped within bar edges)
        if (isScrubbing && !scrubTimeLabel.isNullOrBlank() && barWidthPx > 0f) {
            val horizontalPadPx = with(density) { 4.dp.toPx() }
            val bubbleHalfPx = with(density) { 26.dp.toPx() }
            val usableWidthPx = (barWidthPx - horizontalPadPx * 2f).coerceAtLeast(1f)
            val rawCenterX = horizontalPadPx + usableWidthPx * progress.coerceIn(0f, 1f)
            val clampedX = (rawCenterX - bubbleHalfPx)
                .coerceIn(0f, (barWidthPx - bubbleHalfPx * 2f).coerceAtLeast(0f))
            val bubbleOffsetY = -with(density) { 30.dp.roundToPx() }
            Surface(
                shape = CircleShape,
                color = Color(0xFFFDFDFD),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .offset { IntOffset(clampedX.roundToInt(), bubbleOffsetY) }
                    .widthIn(min = 52.dp)
                    .zIndex(4f)
                    .testTag("seek_scrub_timestamp_bubble")
            ) {
                Text(
                    text = scrubTimeLabel,
                    color = Color(0xFF1A1A1A),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private val darkTintCache = object : LruCache<String, Color>(48) {}

internal suspend fun extractDarkTintFromArt(
    context: android.content.Context,
    artUri: String?
): Color? {
    if (artUri.isNullOrBlank()) return null
    darkTintCache.get(artUri)?.let { return it }
    return withContext(Dispatchers.IO) {
        darkTintCache.get(artUri)?.let { return@withContext it }
        try {
            val bitmap = context.contentResolver.openInputStream(artUri.toUri())?.use { stream ->
                val opts = BitmapFactory.Options().apply {
                    inSampleSize = 8
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
                BitmapFactory.decodeStream(stream, null, opts)
            } ?: return@withContext null

            var rSum = 0L
            var gSum = 0L
            var bSum = 0L
            var count = 0L
            try {
                val stepX = (bitmap.width / 8).coerceAtLeast(1)
                val stepY = (bitmap.height / 8).coerceAtLeast(1)
                for (x in 0 until bitmap.width step stepX) {
                    for (y in 0 until bitmap.height step stepY) {
                        val pixel = bitmap[x, y]
                        rSum += android.graphics.Color.red(pixel)
                        gSum += android.graphics.Color.green(pixel)
                        bSum += android.graphics.Color.blue(pixel)
                        count++
                    }
                }
            } finally {
                bitmap.recycle()
            }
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
            ).also { darkTintCache.put(artUri, it) }
        } catch (_: Throwable) {
            null
        }
    }
}

internal fun resolveCurrentLyricLine(
    lyricsContent: LyricsContent?,
    queryTitle: String,
    songTitle: String,
    positionMs: Long,
    lyricsSongId: Long? = null,
    songId: Long? = null
): String? {
    val content = lyricsContent ?: return null
    if (lyricsSongId != null && songId != null && lyricsSongId != songId) return null
    val cleanSongTitle = songTitle.trim()
    val titleMatches = cleanSongTitle.isNotEmpty() && (
        queryTitle.trim().equals(cleanSongTitle, ignoreCase = true) ||
            content.title.trim().equals(cleanSongTitle, ignoreCase = true)
        )
    if (!titleMatches) return null

    val synced = content.syncedLines
    if (synced.isNotEmpty()) {
        val active = synced.lastOrNull { it.timeMs <= positionMs + 180L && it.text.isNotBlank() }
            ?: synced.firstOrNull { it.text.isNotBlank() }
        return active?.text?.trim()?.takeIf { it.isNotEmpty() }
    }
    return content.plainLyrics
        .lineSequence()
        .map { it.trim() }
        .firstOrNull { it.isNotEmpty() }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun CurrentLyricPreviewStrip(
    currentLine: String?,
    isFetching: Boolean,
    accentColor: Color,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    alignment: NowPlayingControlsAlignment = NowPlayingControlsAlignment.LEFT,
    textScale: Float = 1.0f
) {
    val safeTextScale = textScale.coerceIn(0.85f, 1.35f)
    val reducedMotion = rememberReducedMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "lyricPreviewScale"
    )
    val displayText = when {
        !currentLine.isNullOrBlank() -> currentLine
        isFetching -> "Finding lyrics..."
        else -> "Tap for lyrics"
    }
    val textAlign = when (alignment) {
        NowPlayingControlsAlignment.LEFT -> TextAlign.Start
        NowPlayingControlsAlignment.CENTER -> TextAlign.Center
        NowPlayingControlsAlignment.RIGHT -> TextAlign.End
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
            horizontalArrangement = Arrangement.spacedBy(8.dp, alignment.toHorizontalAlignment())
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
                    fadeIn(ExpressiveMotion.snappyTween(150, reducedMotion = reducedMotion)) togetherWith
                        fadeOut(ExpressiveMotion.snappyTween(120, reducedMotion = reducedMotion))
                },
                label = "currentLyricLineAnim",
                modifier = Modifier.weight(1f, fill = false)
            ) { lineText ->
                val baseLyricStyle = MaterialTheme.typography.bodyMedium
                Text(
                    text = lineText,
                    style = if (currentLine.isNullOrBlank()) {
                        baseLyricStyle.copy(
                            fontSize = baseLyricStyle.fontSize * safeTextScale,
                            lineHeight = baseLyricStyle.lineHeight * safeTextScale
                        )
                    } else {
                        baseLyricStyle.copy(
                            fontFamily = GoogleSansRoundedBoldFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = baseLyricStyle.fontSize * safeTextScale,
                            lineHeight = baseLyricStyle.lineHeight * safeTextScale
                        )
                    },
                    color = if (currentLine.isNullOrBlank()) Color.White.copy(alpha = 0.68f) else Color.White,
                    textAlign = textAlign,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun rememberLivePlaybackProgress(playbackState: PlaybackUiState): PlaybackProgress {
    val flow = LocalPlaybackProgress.current
    return if (flow != null) {
        val collected by flow.collectAsStateWithLifecycle()
        val duration = if (collected.durationMs > 0L) collected.durationMs else playbackState.durationMs
        PlaybackProgress(
            positionMs = collected.positionMs,
            durationMs = duration
        )
    } else {
        PlaybackProgress(
            positionMs = playbackState.positionMs,
            durationMs = playbackState.durationMs
        )
    }
}

@Composable
private fun MiniPlayerProgressIndicator(playbackState: PlaybackUiState) {
    val liveProgress = rememberLivePlaybackProgress(playbackState)
    val progress = if (liveProgress.durationMs > 0L) {
        (liveProgress.positionMs.toFloat() / liveProgress.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    LinearProgressIndicator(
        progress = { progress },
        color = NowPlayingPlaySurface.copy(alpha = 0.9f),
        trackColor = Color.White.copy(alpha = 0.12f),
        modifier = Modifier
            .fillMaxWidth()
            .height(2.dp)
    )
}

@Composable
internal fun NowPlayingSeekSection(
    playbackState: PlaybackUiState,
    activeColor: Color,
    inactiveColor: Color,
    timeTextColor: Color,
    timeTextStyle: TextStyle,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier,
    spacerHeight: Dp = 0.dp,
    seekBarStyle: NowPlayingSeekBarStyle = NowPlayingSeekBarStyle.WAVY,
    showSeekTimes: Boolean = true,
    showRemainingTime: Boolean = false,
    onScrubStateChange: (Boolean) -> Unit = {}
) {
    val liveProgress = rememberLivePlaybackProgress(playbackState)
    val duration = liveProgress.durationMs.coerceAtLeast(1L)
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    val currentFraction = if (isDragging) {
        dragFraction
    } else {
        (liveProgress.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    }

    Column(modifier = modifier) {
        SquigglySeekBar(
            progress = currentFraction,
            isPlaying = playbackState.isPlaying,
            isScrubbing = isDragging,
            seekBarStyle = seekBarStyle,
            scrubTimeLabel = if (isDragging) formatDuration((dragFraction * duration).toLong()) else null,
            activeColor = activeColor,
            inactiveColor = inactiveColor,
            onScrubStart = { fraction ->
                isDragging = true
                dragFraction = fraction
                onScrubStateChange(true)
            },
            onScrubMove = { fraction ->
                dragFraction = fraction
            },
            onScrubEnd = { fraction ->
                isDragging = false
                onScrubStateChange(false)
                onSeekTo((fraction * duration).toLong())
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("now_playing_squiggly_bar")
        )

        if (showSeekTimes) {
            if (spacerHeight > 0.dp) {
                Spacer(Modifier.height(spacerHeight))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDuration(
                        if (isDragging) (dragFraction * duration).toLong() else liveProgress.positionMs
                    ),
                    style = timeTextStyle,
                    color = timeTextColor
                )
                Text(
                    text = if (showRemainingTime) {
                        val currentMs = if (isDragging) (dragFraction * duration).toLong() else liveProgress.positionMs
                        formatRemainingDuration(currentMs, duration)
                    } else {
                        formatDuration(duration)
                    },
                    style = timeTextStyle,
                    color = timeTextColor
                )
            }
        }
    }
}

@Composable
private fun CustomizeSwitchRow(
    label: String,
    checked: Boolean,
    accentColor: Color,
    onAccentColor: Color,
    testTag: String,
    labelColor: Color = Color.White,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = labelColor,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = onAccentColor,
                checkedTrackColor = accentColor,
                uncheckedThumbColor = labelColor.copy(alpha = 0.72f),
                uncheckedTrackColor = labelColor.copy(alpha = 0.16f)
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
internal fun LiveLyricPreviewBox(
    lyricsState: LyricsUiState,
    songTitle: String,
    playbackState: PlaybackUiState,
    accentColor: Color,
    containerColor: Color,
    alignment: NowPlayingControlsAlignment,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textScale: Float = 1.0f
) {
    val reducedMotion = rememberReducedMotion()
    val liveProgress = rememberLivePlaybackProgress(playbackState)
    val songId = playbackState.currentSong?.id
    val hasLyrics = hasMatchingLyricsForSong(
        lyricsContent = lyricsState.lyricsContent,
        queryTitle = lyricsState.queryTitle,
        songTitle = songTitle,
        lyricsSongId = lyricsState.songId,
        songId = songId
    )
    val syncedLines = remember(hasLyrics, lyricsState.lyricsContent) {
        if (hasLyrics) lyricsState.lyricsContent?.syncedLines.orEmpty() else emptyList()
    }
    if (syncedLines.isNotEmpty()) {
        val activeIdx = remember(syncedLines, liveProgress.positionMs) {
            findActiveSyncedLineIndex(syncedLines, liveProgress.positionMs, lookaheadMs = 150L)
        }
        val activeLine = syncedLines.getOrNull(activeIdx)
        val nextTimeMs = syncedLines.getOrNull(activeIdx + 1)?.timeMs
        val smoothPosMs = rememberSmoothLyricPositionMs(
            key = songId,
            positionMs = liveProgress.positionMs,
            isPlaying = playbackState.isPlaying,
            enabled = true
        )
        val boxAlign = when (alignment) {
            NowPlayingControlsAlignment.LEFT -> Alignment.CenterStart
            NowPlayingControlsAlignment.CENTER -> Alignment.Center
            NowPlayingControlsAlignment.RIGHT -> Alignment.CenterEnd
        }
        val textAlign = when (alignment) {
            NowPlayingControlsAlignment.LEFT -> TextAlign.Start
            NowPlayingControlsAlignment.CENTER -> TextAlign.Center
            NowPlayingControlsAlignment.RIGHT -> TextAlign.End
        }
        if (activeLine != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = containerColor,
                onClick = onClick,
                modifier = modifier.minimumInteractiveComponentSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = boxAlign
                ) {
                    if (activeLine.isInterlude) {
                        ShiftGapDots(
                            color = accentColor.copy(alpha = 0.78f),
                            isPlaying = playbackState.isPlaying && !reducedMotion
                        )
                    } else {
                        val safeScale = textScale.coerceIn(0.8f, 1.35f)
                        ShiftSweptLyricLine(
                            line = activeLine,
                            nextLineTimeMs = nextTimeMs,
                            positionMsProvider = { smoothPosMs },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = (15.5f * safeScale).sp,
                                lineHeight = (20.5f * safeScale).sp,
                                textAlign = textAlign
                            ),
                            color = accentColor,
                            dimAlpha = UNSUNG_ALPHA_STRIP,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            return
        }
    }

    val currentLyricPreview = remember(
        lyricsState.songId,
        lyricsState.lyricsContent,
        lyricsState.queryTitle,
        songId,
        songTitle,
        liveProgress.positionMs
    ) {
        resolveCurrentLyricLine(
            lyricsContent = lyricsState.lyricsContent,
            queryTitle = lyricsState.queryTitle,
            songTitle = songTitle,
            positionMs = liveProgress.positionMs,
            lyricsSongId = lyricsState.songId,
            songId = songId
        )
    }

    CurrentLyricPreviewStrip(
        currentLine = currentLyricPreview,
        isFetching = lyricsState.isFetching,
        accentColor = accentColor,
        containerColor = containerColor,
        alignment = alignment,
        textScale = textScale,
        onClick = onClick,
        modifier = modifier
    )
}

internal fun hasMatchingLyricsForSong(
    lyricsContent: LyricsContent?,
    queryTitle: String,
    songTitle: String,
    lyricsSongId: Long? = null,
    songId: Long? = null
): Boolean {
    val content = lyricsContent ?: return false
    if (lyricsSongId != null && songId != null && lyricsSongId != songId) return false
    val cleanSongTitle = songTitle.trim()
    val titleMatches = cleanSongTitle.isNotEmpty() && (
        queryTitle.trim().equals(cleanSongTitle, ignoreCase = true) ||
            content.title.trim().equals(cleanSongTitle, ignoreCase = true)
        )
    if (!titleMatches) return false
    return content.syncedLines.any { it.text.isNotBlank() } || content.plainLyrics.isNotBlank()
}

internal fun formatArtAlignLabel(value: Float, negLabel: String, posLabel: String): String {
    val pct = (value.coerceIn(-1f, 1f) * 100f).roundToInt()
    return when {
        pct == 0 -> "Center"
        pct < 0 -> "$negLabel ${-pct}%"
        else -> "$posLabel $pct%"
    }
}

internal fun formatRemainingDuration(positionMs: Long, durationMs: Long): String {
    val safeDuration = durationMs.coerceAtLeast(0L)
    val safePosition = positionMs.coerceIn(0L, safeDuration)
    val remaining = (safeDuration - safePosition).coerceAtLeast(0L)
    return if (remaining == 0L) "-0:00" else "-${formatDuration(remaining)}"
}


