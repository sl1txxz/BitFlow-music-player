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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.ColorScheme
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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

private enum class AccordPane { MAIN, LYRICS, QUEUE }

private data class AccordPlayerPalette(
    val bgTopLeft: Color,
    val bgMid: Color,
    val bgBottomRight: Color,
    val accent: Color,
    val onAccent: Color,
    val controlSurface: Color,
    val mutedInk: Color
)

private fun buildAccordPlayerPalette(
    albumArtPalette: AlbumArtPalette?,
    scheme: ColorScheme,
    accentMode: NowPlayingAccentMode
): AccordPlayerPalette {
    val vibrant = when (accentMode) {
        NowPlayingAccentMode.THEME -> scheme.primary
        NowPlayingAccentMode.OCEAN_TEAL -> Color(0xFF56CFE1)
        NowPlayingAccentMode.ALBUM_ART -> albumArtPalette?.vibrant ?: scheme.primary
    }
    val darkMuted = albumArtPalette?.darkSurface ?: Color(0xFF101916)
    val deepSeed = albumArtPalette?.seed ?: vibrant
    val bgTopLeft = lerp(Color(0xFF0E1715), deepSeed, 0.36f)
    val bgMid = lerp(Color(0xFF101417), darkMuted, 0.42f)
    val bgBottomRight = lerp(Color(0xFF0A0D0E), vibrant, 0.16f)
    val accent = lerp(vibrant, Color(0xFFD8F3DC), 0.38f)
    val onAccent = if (accent.luminance() > 0.52f) Color(0xFF0D1412) else Color.White
    return AccordPlayerPalette(
        bgTopLeft = bgTopLeft,
        bgMid = bgMid,
        bgBottomRight = bgBottomRight,
        accent = accent,
        onAccent = onAccent,
        controlSurface = Color.White.copy(alpha = 0.13f),
        mutedInk = Color.White.copy(alpha = 0.72f)
    )
}

/**
 * Restored Accord Now Playing experience:
 * - Diagonal artwork-tinted obsidian-emerald studio backdrop
 * - Hero rounded-square artwork with swipe-to-skip, pinch resize, and pause scale animation
 * - Marquee title row paired with frosted circular Star & More buttons
 * - Optional swept single-line synced lyric strip, capsule scrubber, and hardware volume bar
 * - Inline expandable Lyrics and Up Next queue panes with back handling
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun AccordNowPlayingContent(
    song: SongEntity,
    playbackState: PlaybackUiState,
    favoriteSong: Boolean,
    lyricsState: LyricsUiState,
    albumArtPalette: AlbumArtPalette?,
    artCornerRadiusDp: Float,
    showArtShadow: Boolean,
    showArtistName: Boolean,
    showAlbumName: Boolean,
    showTrackBadge: Boolean,
    showFavoriteButton: Boolean,
    showLyricsPreview: Boolean,
    showBottomDock: Boolean,
    showSeekTimes: Boolean,
    showRemainingTime: Boolean,
    showSecondaryControls: Boolean,
    showVolumeSlider: Boolean,
    playPauseArtZoom: Boolean,
    titleScale: Float,
    controlScale: Float,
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
    val scheme = MaterialTheme.colorScheme
    val rawPalette = remember(albumArtPalette, scheme, accentMode) {
        buildAccordPlayerPalette(albumArtPalette, scheme, accentMode)
    }

    val bgTopLeft by animateColorAsState(
        rawPalette.bgTopLeft,
        ExpressiveMotion.snappyTween(320, reducedMotion = reducedMotion),
        label = "accordBgTop"
    )
    val bgMid by animateColorAsState(
        rawPalette.bgMid,
        ExpressiveMotion.snappyTween(320, reducedMotion = reducedMotion),
        label = "accordBgMid"
    )
    val bgBottomRight by animateColorAsState(
        rawPalette.bgBottomRight,
        ExpressiveMotion.snappyTween(320, reducedMotion = reducedMotion),
        label = "accordBgBottom"
    )
    val accentColor by animateColorAsState(
        rawPalette.accent,
        ExpressiveMotion.snappyTween(260, reducedMotion = reducedMotion),
        label = "accordAccent"
    )

    val liveProgress = rememberLivePlaybackProgress(playbackState)
    val durationMs = liveProgress.durationMs.coerceAtLeast(1L)
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember { mutableFloatStateOf(0f) }
    val shownFraction = if (isScrubbing) {
        scrubFraction
    } else {
        (liveProgress.positionMs.toFloat() / durationMs).coerceIn(0f, 1f)
    }

    var pane by rememberSaveable { mutableStateOf(AccordPane.MAIN) }
    LaunchedEffect(pane) {
        onSubPaneOpenChange(pane != AccordPane.MAIN)
    }
    DisposableEffect(Unit) {
        onDispose {
            onSubPaneOpenChange(false)
            onScrubStateChange(false)
        }
    }
    BackHandler(enabled = pane != AccordPane.MAIN) {
        pane = AccordPane.MAIN
    }

    val zoomMultiplier = when {
        playPauseArtZoom && !playbackState.isPlaying -> 0.88f
        isScrubbing -> 0.94f
        else -> 1f
    } * liveArtScale.coerceIn(0.65f, 1.12f)
    val animatedArtScale by animateFloatAsState(
        targetValue = zoomMultiplier,
        animationSpec = if (reducedMotion) snap() else tween(240),
        label = "accordArtScale"
    )
    val artCorner = artCornerRadiusDp.coerceIn(4f, 40f).dp
    val safeTitleScale = titleScale.coerceIn(0.85f, 1.25f)
    val safeControlScale = controlScale.coerceIn(0.85f, 1.15f)

    val artSharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                sharedContentState = rememberSharedContentState(key = "mini_to_now_playing_art_${song.id}"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = ExpressiveMotion.miniPlayerBoundsTransform(reducedMotion),
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(artCorner))
            )
        }
    } else Modifier

    val swipeState = rememberHorizontalSwipeSkipState(thresholdDp = 64.dp, maxDragDp = 120.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(bgTopLeft, bgMid, bgBottomRight),
                    start = Offset(0f, 0f),
                    end = Offset(900f, 1900f)
                )
            )
            .testTag("accord_now_playing_screen")
    ) {
        SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
            val paneBoundsTransform = { _: androidx.compose.ui.geometry.Rect, _: androidx.compose.ui.geometry.Rect ->
                if (reducedMotion) snap() else spring<androidx.compose.ui.geometry.Rect>(
                    dampingRatio = 0.85f,
                    stiffness = 340f
                )
            }
            AnimatedContent(
                targetState = pane,
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(snap()) togetherWith fadeOut(snap())
                    } else if (targetState != AccordPane.MAIN && initialState == AccordPane.MAIN) {
                        (slideInVertically(
                            animationSpec = spring(dampingRatio = 0.86f, stiffness = 340f),
                            initialOffsetY = { it / 12 }
                        ) + scaleIn(
                            initialScale = 0.93f,
                            animationSpec = spring(dampingRatio = 0.84f, stiffness = 340f)
                        ) + fadeIn(tween(220, delayMillis = 30))) togetherWith (
                            scaleOut(
                                targetScale = 0.90f,
                                animationSpec = tween(180)
                            ) + fadeOut(tween(150))
                        )
                    } else {
                        (scaleIn(
                            initialScale = 0.93f,
                            animationSpec = tween(220)
                        ) + fadeIn(tween(200))) togetherWith (
                            slideOutVertically(
                                animationSpec = tween(190),
                                targetOffsetY = { it / 14 }
                            ) + fadeOut(tween(160))
                        )
                    }
                },
                label = "accordPaneTransition",
                modifier = Modifier.fillMaxSize()
            ) { currentPane ->
                val paneArtSharedModifier = Modifier.sharedElement(
                    sharedContentState = rememberSharedContentState(key = "accord_art_${song.id}"),
                    animatedVisibilityScope = this@AnimatedContent,
                    boundsTransform = paneBoundsTransform
                )

                when (currentPane) {
                    AccordPane.MAIN -> {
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
                                // Top drag bar pill (48dp touch target)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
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
                                            .size(40.dp, 5.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.34f))
                                    )
                                }

                                // Hero square album cover
                                BoxWithConstraints(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .clipToBounds()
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
                                        targetValue = when {
                                            !showArtShadow -> 0.dp
                                            playbackState.isPlaying -> 20.dp
                                            else -> 8.dp
                                        },
                                        animationSpec = if (reducedMotion) snap() else tween(240),
                                        label = "accordArtShadow"
                                    )
                                    val artSide = minOf(maxWidth, maxHeight).coerceAtLeast(48.dp)
                                    Box(
                                        modifier = Modifier
                                            .size(artSide)
                                            .then(artSharedModifier)
                                    ) {
                                        AlbumArtwork(
                                            artUri = song.effectiveArtUri,
                                            contentDescription = song.title,
                                            shape = RoundedCornerShape(artCorner),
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
                                                .shadow(elevation, RoundedCornerShape(artCorner), clip = false)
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

                                // Metadata row + frosted Favorite & More buttons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = song.title,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = (22f * safeTitleScale).sp
                                            ),
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.basicMarquee()
                                        )
                                        val metaLine = buildString {
                                            if (showArtistName && song.artist.isNotBlank()) append(song.artist)
                                            if (showAlbumName && song.album.isNotBlank()) {
                                                if (isNotEmpty()) append(" • ")
                                                append(song.album)
                                            }
                                        }
                                        if (metaLine.isNotBlank()) {
                                            Text(
                                                text = metaLine,
                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 15.sp
                                                ),
                                                color = rawPalette.mutedInk,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    if (showFavoriteButton) {
                                        AccordCirclePillButton(
                                            icon = if (favoriteSong) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                            contentDescription = if (favoriteSong) "Remove favorite" else "Favorite",
                                            active = favoriteSong,
                                            activeBg = accentColor.copy(alpha = 0.28f),
                                            activeTint = accentColor,
                                            testTag = "now_playing_favorite",
                                            onClick = {
                                                echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                                onToggleFavorite()
                                            }
                                        )
                                    }

                                    Box {
                                        AccordCirclePillButton(
                                            icon = Icons.Rounded.MoreHoriz,
                                            contentDescription = "Audio & player options",
                                            active = false,
                                            activeBg = rawPalette.controlSurface,
                                            activeTint = Color.White,
                                            testTag = "now_playing_more_button",
                                            onClick = onOpenMoreMenu
                                        )
                                        moreDropdownContent()
                                    }
                                }

                                if (showLyricsPreview) {
                                    Spacer(Modifier.height(6.dp))
                                    ShiftCurrentLyricStrip(
                                        song = song,
                                        lyricsState = lyricsState,
                                        positionMs = liveProgress.positionMs,
                                        lyricsOffsetMs = lyricsOffsetMs,
                                        isPlaying = playbackState.isPlaying,
                                        accentColor = accentColor,
                                        onClick = {
                                            onPrepareLyrics()
                                            pane = AccordPane.LYRICS
                                        }
                                    )
                                } else {
                                    Spacer(Modifier.height(6.dp))
                                }

                                val trackBadge = remember(song.mimeType, song.displayName, song.year, song.sizeBytes, showTrackBadge) {
                                    if (showTrackBadge) formatTrackMetaBadge(song) else null
                                }

                                AccordCapsuleScrubber(
                                    fraction = shownFraction,
                                    isScrubbing = isScrubbing,
                                    durationMs = liveProgress.durationMs,
                                    showTimes = showSeekTimes,
                                    showRemaining = showRemainingTime,
                                    accentColor = accentColor,
                                    centerLabel = trackBadge,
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

                                Spacer(Modifier.height(12.dp))

                                // Transport controls
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AccordTransportButton(
                                        icon = Icons.Rounded.FastRewind,
                                        contentDescription = "Previous track",
                                        iconSize = (38f * safeControlScale).dp,
                                        tint = Color.White,
                                        containerColor = Color.Transparent,
                                        reducedMotion = reducedMotion,
                                        testTag = "now_playing_previous",
                                        onClick = {
                                            echoXHaptics.perform(EchoXHapticAction.TRACK_SKIP)
                                            onSkipPrevious()
                                        }
                                    )
                                    AccordTransportButton(
                                        icon = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                                        iconSize = (42f * safeControlScale).dp,
                                        tint = rawPalette.onAccent,
                                        containerColor = accentColor,
                                        reducedMotion = reducedMotion,
                                        testTag = "now_playing_play_pause",
                                        onClick = {
                                            echoXHaptics.perform(EchoXHapticAction.PLAY_PAUSE)
                                            onTogglePlayPause()
                                        }
                                    )
                                    AccordTransportButton(
                                        icon = Icons.Rounded.FastForward,
                                        contentDescription = "Next track",
                                        iconSize = (38f * safeControlScale).dp,
                                        tint = Color.White,
                                        containerColor = Color.Transparent,
                                        reducedMotion = reducedMotion,
                                        testTag = "now_playing_next",
                                        onClick = {
                                            echoXHaptics.perform(EchoXHapticAction.TRACK_SKIP)
                                            onSkipNext()
                                        }
                                    )
                                }

                                if (showVolumeSlider) {
                                    Spacer(Modifier.height(14.dp))
                                    AccordSystemVolumeRow(
                                        accentColor = accentColor,
                                        reducedMotion = reducedMotion
                                    )
                                } else {
                                    Spacer(Modifier.height(10.dp))
                                }

                                if (showBottomDock) {
                                    Spacer(Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 10.dp)
                                            .testTag("now_playing_bottom_dock"),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AccordDockButton(
                                            icon = Icons.Rounded.FormatQuote,
                                            contentDescription = "Lyrics",
                                            active = false,
                                            accentColor = accentColor,
                                            testTag = "accord_lyrics_toggle",
                                            onClick = {
                                                echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                                onPrepareLyrics()
                                                pane = AccordPane.LYRICS
                                            }
                                        )
                                        if (showSecondaryControls) {
                                            AccordDockButton(
                                                icon = Icons.Rounded.Shuffle,
                                                contentDescription = "Shuffle",
                                                active = playbackState.shuffleEnabled,
                                                accentColor = accentColor,
                                                testTag = "accord_shuffle_button",
                                                onClick = {
                                                    echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                                    onToggleShuffle()
                                                }
                                            )
                                            AccordDockButton(
                                                icon = if (playbackState.repeatMode == RepeatMode.ONE) {
                                                    Icons.Rounded.RepeatOne
                                                } else {
                                                    Icons.Rounded.Repeat
                                                },
                                                contentDescription = "Repeat",
                                                active = playbackState.repeatMode != RepeatMode.OFF,
                                                accentColor = accentColor,
                                                testTag = "accord_repeat_button",
                                                onClick = {
                                                    echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                                    onCycleRepeat()
                                                }
                                            )
                                        }
                                        AccordDockButton(
                                            icon = Icons.AutoMirrored.Rounded.QueueMusic,
                                            contentDescription = "Up Next queue",
                                            active = false,
                                            accentColor = accentColor,
                                            testTag = "accord_queue_toggle",
                                            onClick = {
                                                echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                                pane = AccordPane.QUEUE
                                            }
                                        )
                                    }
                                } else {
                                    Spacer(Modifier.height(14.dp))
                                }
                            }
                        }
                    }

                    AccordPane.LYRICS -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .navigationBarsPadding()
                                .testTag("accord_lyrics_pane")
                        ) {
                            AccordSubPaneHeader(
                                song = song,
                                label = "Lyrics",
                                accentColor = accentColor,
                                extraAction = {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White.copy(alpha = 0.14f),
                                        onClick = onOpenFullLyricsEditor,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("accord_open_full_lyrics")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "Edit",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White
                                            )
                                        }
                                    }
                                },
                                onBack = { pane = AccordPane.MAIN },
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
                                accentColor = accentColor,
                                backdropTop = bgTopLeft,
                                backdropBottom = bgBottomRight,
                                onSeekTo = onSeekTo,
                                onRetryFetch = onPrepareLyrics,
                                onOpenFullEditor = onOpenFullLyricsEditor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    AccordPane.QUEUE -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .navigationBarsPadding()
                                .testTag("accord_queue_pane")
                        ) {
                            AccordSubPaneHeader(
                                song = song,
                                label = "Up Next",
                                accentColor = accentColor,
                                onBack = { pane = AccordPane.MAIN },
                                onMore = onOpenMoreMenu,
                                moreDropdownContent = moreDropdownContent,
                                artworkModifier = paneArtSharedModifier
                            )
                            ShiftQueueList(
                                queue = playbackState.queue,
                                currentIndex = playbackState.currentIndex,
                                onSelectIndex = { idx ->
                                    onSelectQueueIndex(idx)
                                    pane = AccordPane.MAIN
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
private fun AccordSubPaneHeader(
    song: SongEntity,
    label: String,
    accentColor: Color,
    onBack: () -> Unit,
    onMore: () -> Unit,
    moreDropdownContent: @Composable () -> Unit,
    artworkModifier: Modifier = Modifier,
    extraAction: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AlbumArtwork(
            artUri = song.effectiveArtUri,
            contentDescription = song.title,
            shape = RoundedCornerShape(10.dp),
            iconSize = 20.dp,
            allowAnimation = false,
            modifier = Modifier
                .size(44.dp)
                .then(artworkModifier)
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
                text = "$label · ${song.artist}",
                style = MaterialTheme.typography.bodySmall,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        extraAction?.invoke()
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("accord_subpane_back")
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
private fun AccordCirclePillButton(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    activeBg: Color,
    activeTint: Color,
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
                .size(36.dp)
                .clip(CircleShape)
                .background(if (active) activeBg else Color.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) activeTint else Color.White,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun AccordTransportButton(
    icon: ImageVector,
    contentDescription: String,
    iconSize: Dp,
    tint: Color,
    containerColor: Color,
    reducedMotion: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.86f else 1f,
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.58f, stiffness = 680f),
        label = "accordTransportScale"
    )
    Surface(
        shape = CircleShape,
        color = if (containerColor == Color.Transparent && pressed) {
            Color.White.copy(alpha = 0.16f)
        } else {
            containerColor
        },
        onClick = onClick,
        interactionSource = interaction,
        modifier = Modifier
            .size(72.dp)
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
                tint = tint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
private fun AccordCapsuleScrubber(
    fraction: Float,
    isScrubbing: Boolean,
    durationMs: Long,
    showTimes: Boolean,
    showRemaining: Boolean,
    accentColor: Color,
    centerLabel: String?,
    reducedMotion: Boolean,
    onScrub: (Float) -> Unit,
    onScrubFinish: () -> Unit
) {
    val barHeight by animateDpAsState(
        targetValue = if (isScrubbing) 14.dp else 7.dp,
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "accordScrubHeight"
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
                .testTag("accord_scrubber"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.20f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction.coerceIn(0f, 1f))
                        .height(barHeight)
                        .clip(CircleShape)
                        .background(if (isScrubbing) accentColor else Color.White.copy(alpha = 0.90f))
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
                    color = Color.White.copy(alpha = 0.72f)
                )
                if (centerLabel != null) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.12f),
                        border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.18f))
                    ) {
                        Text(
                            text = centerLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = if (showTimes) {
                        if (showRemaining) formatRemainingDuration(posMs, durationMs) else formatDuration(durationMs)
                    } else "",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White.copy(alpha = 0.72f)
                )
            }
        }
    }
}

@Composable
private fun AccordSystemVolumeRow(
    accentColor: Color,
    reducedMotion: Boolean
) {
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
        label = "accordVolHeight"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeDown,
            contentDescription = "Lower volume",
            tint = Color.White.copy(alpha = 0.68f),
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
                .testTag("accord_volume_slider"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(volumeLevel.coerceIn(0f, 1f))
                        .height(barHeight)
                        .clip(CircleShape)
                        .background(if (dragging) accentColor else Color.White.copy(alpha = 0.80f))
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = "Raise volume",
            tint = Color.White.copy(alpha = 0.68f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun AccordDockButton(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    accentColor: Color,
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
                .background(if (active) accentColor.copy(alpha = 0.24f) else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) accentColor else Color.White.copy(alpha = 0.76f),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
