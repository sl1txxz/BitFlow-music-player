package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.repeatCount
import com.example.data.local.SongEntity
import com.example.data.model.RepeatMode
import com.example.data.preferences.NowPlayingButtonOrder
import com.example.data.preferences.NowPlayingControlsAlignment
import com.example.data.preferences.NowPlayingControlsPlacement
import com.example.data.preferences.NowPlayingLyricsPlacement
import com.example.data.preferences.NowPlayingPlayButtonShape
import com.example.data.preferences.NowPlayingSeekBarStyle
import com.example.player.PlaybackUiState
import com.example.ui.LyricsUiState
import com.example.ui.components.LocalCustomBackgroundConfig
import com.example.ui.components.formatDuration
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.ExpressivePlusTypography
import com.example.ui.theme.rememberReducedMotion

private val ExpressivePlusNeutralMistTop = Color(0xFFE0D1D2)
private val ExpressivePlusNeutralMistBottom = Color(0xFFD2C1C3)
private val ExpressivePlusNoteTint = Color(0xFF9F9092)
private val ExpressivePlusDarkIcon = Color(0xFF0E0E11)

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalSharedTransitionApi::class)
@Composable
internal fun ExpressivePlusNowPlayingContent(
    song: SongEntity,
    playbackState: PlaybackUiState,
    favoriteSong: Boolean,
    lyricsState: LyricsUiState,
    liveArtScale: Float,
    onLiveArtScaleChange: (Float) -> Unit,
    onAlbumArtScaleCommit: (Float) -> Unit,
    controlsPlacement: NowPlayingControlsPlacement,
    controlsAlignment: NowPlayingControlsAlignment,
    buttonOrder: NowPlayingButtonOrder,
    controlsAlpha: Float,
    lyricsPlacement: NowPlayingLyricsPlacement,
    lyricsAlignment: NowPlayingControlsAlignment,
    artCornerRadiusDp: Float = 28f,
    showArtShadow: Boolean = true,
    titleAlignment: NowPlayingControlsAlignment = NowPlayingControlsAlignment.CENTER,
    showLyricsPreview: Boolean = true,
    showSeekTimes: Boolean = true,
    seekBarStyle: NowPlayingSeekBarStyle = NowPlayingSeekBarStyle.WAVY,
    controlScale: Float = 1.0f,
    titleScale: Float = 1.0f,
    elementSpacingDp: Float = 10f,
    showAlbumName: Boolean = false,
    showTrackBadge: Boolean = false,
    showHeaderThemeToggle: Boolean = true,
    isDarkTheme: Boolean = true,
    audioMenuActive: Boolean,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    onCollapse: () -> Unit,
    onToggleThemeMode: () -> Unit = {},
    onOpenLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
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
    showRemainingTime: Boolean = false,
    playButtonShape: NowPlayingPlayButtonShape = NowPlayingPlayButtonShape.ROUNDED,
    showArtistName: Boolean = true,
    showFavoriteButton: Boolean = true,
    showSecondaryControls: Boolean = true,
    lyricsTextScale: Float = 1.0f,
    albumArtHorizontalAlign: Float = 0f,
    albumArtVerticalAlign: Float = 0f
) {
    val reducedMotion = rememberReducedMotion()
    val context = LocalContext.current
    val customBg = LocalCustomBackgroundConfig.current
    val useCustomBgInPlayer = customBg.isActive && customBg.applyToNowPlaying
    val normalizedScale = liveArtScale.coerceIn(0.55f, 1.50f)
    val safeAlpha = controlsAlpha.coerceIn(0.15f, 1.0f)
    val safeControlScale = controlScale.coerceIn(0.85f, 1.15f)
    val safeTitleScale = titleScale.coerceIn(0.85f, 1.25f)
    val safeSpacing = elementSpacingDp.coerceIn(4f, 22f).dp
    val trackBadge = remember(song.mimeType, song.displayName, song.year, song.sizeBytes, showTrackBadge) {
        if (showTrackBadge) formatTrackMetaBadge(song) else null
    }

    val artworkSharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                sharedContentState = rememberSharedContentState(key = "mini_to_now_playing_art_${song.id}"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = ExpressiveMotion.miniPlayerBoundsTransform(reducedMotion)
            )
        }
    } else {
        Modifier
    }

    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        shapes = MaterialTheme.shapes,
        typography = ExpressivePlusTypography
    ) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(if (useCustomBgInPlayer) Color.Black.copy(alpha = 0.24f) else Color.Black)
    ) {
        val availableHeight = maxHeight
        val availableWidth = maxWidth
        val compactHeight = availableHeight < 520.dp
        val safeHAlign = albumArtHorizontalAlign.coerceIn(-1f, 1f)
        val safeVAlign = albumArtVerticalAlign.coerceIn(-1f, 1f)
        val maxUpperArtHeight = (availableHeight * if (compactHeight) 0.44f else 0.56f).coerceAtLeast(150.dp)
        val desiredArtHeight = (maxUpperArtHeight * (0.45f + 0.55f * normalizedScale)).coerceAtLeast(110.dp)
        val clampedArtHeight = desiredArtHeight.coerceAtMost(availableHeight * 0.78f)
        val targetOverflowZoom = if (normalizedScale > 1.0f) {
            maxOf(desiredArtHeight / clampedArtHeight, 1f + (normalizedScale - 1.0f) * 0.55f).coerceIn(1f, 1.55f)
        } else 1f
        val artHeight by animateDpAsState(
            targetValue = clampedArtHeight,
            animationSpec = ExpressiveMotion.snappySpatialSpec(reducedMotion),
            label = "expPlusArtHeight"
        )
        val artOverflowZoom by animateFloatAsState(
            targetValue = targetOverflowZoom,
            animationSpec = ExpressiveMotion.snappySpatialSpec(reducedMotion),
            label = "expPlusArtOverflowZoom"
        )
        val artHorizontalPad by animateDpAsState(
            targetValue = ((1f - normalizedScale).coerceAtLeast(0f) * 96f).dp,
            animationSpec = ExpressiveMotion.snappySpatialSpec(reducedMotion),
            label = "expPlusArtPad"
        )
        val artCorner by animateDpAsState(
            targetValue = when {
                normalizedScale < 0.98f -> artCornerRadiusDp.coerceIn(0f, 48f).dp
                artCornerRadiusDp != 28f -> artCornerRadiusDp.coerceIn(0f, 48f).dp
                else -> 0.dp
            },
            animationSpec = ExpressiveMotion.snappySpatialSpec(reducedMotion),
            label = "expPlusArtCorner"
        )
        val artTopPad by animateDpAsState(
            targetValue = if (normalizedScale < 0.98f) 66.dp else 0.dp,
            animationSpec = ExpressiveMotion.snappySpatialSpec(reducedMotion),
            label = "expPlusArtTopPad"
        )
        val maxShiftX = maxOf(artHorizontalPad, availableWidth * 0.16f)
        val maxShiftY = (availableHeight * 0.06f).coerceIn(24.dp, 48.dp)

        // Upper edge-to-edge album artwork fading into deep pure black below
        val artSwipeState = rememberHorizontalSwipeSkipState()
        val artShape = RoundedCornerShape(artCorner)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = artTopPad.coerceAtLeast(0.dp),
                    start = artHorizontalPad.coerceAtLeast(0.dp),
                    end = artHorizontalPad.coerceAtLeast(0.dp)
                )
                .height(artHeight)
                .graphicsLayer {
                    translationX = maxShiftX.toPx() * safeHAlign
                    translationY = maxShiftY.toPx() * safeVAlign
                }
                .then(artworkSharedModifier)
                .then(
                    if (showArtShadow && artCorner > 0.dp) {
                        Modifier.shadow(elevation = 16.dp, shape = artShape)
                    } else {
                        Modifier
                    }
                )
                .clip(artShape)
                .horizontalSwipeToSkip(
                    state = artSwipeState,
                    reducedMotion = reducedMotion,
                    onSkipNext = onSkipNext,
                    onSkipPrevious = onSkipPrevious
                )
                .pinchToResizeArtwork(
                    currentScale = { liveArtScale },
                    onScaleChange = onLiveArtScaleChange,
                    onScaleCommit = onAlbumArtScaleCommit
                )
                .testTag("expressive_plus_artwork"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val swipePx = artSwipeState.offsetX.value
                        val progress = artSwipeState.progress
                        translationX = swipePx * 0.55f
                        rotationZ = (swipePx / artSwipeState.maxOffsetPx).coerceIn(-1f, 1f) * 2.5f
                        scaleX = artOverflowZoom * (1f - progress * 0.03f)
                        scaleY = artOverflowZoom * (1f - progress * 0.03f)
                        alpha = 1f - progress * 0.26f
                    },
                contentAlignment = Alignment.Center
            ) {
                if (song.effectiveArtUri.isNullOrBlank()) {
                    ExpressivePlusFallbackArt(modifier = Modifier.fillMaxSize())
                } else {
                    val activeArt = song.effectiveArtUri
                    var artLoaded by remember(activeArt) { mutableStateOf(false) }
                    val imageRequest = remember(context, activeArt) {
                        ImageRequest.Builder(context)
                            .data(activeArt)
                            .memoryCacheKey("${activeArt}_anim_960")
                            .size(960)
                            .apply {
                                val decoder = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                                    coil.decode.ImageDecoderDecoder.Factory()
                                } else {
                                    coil.decode.GifDecoder.Factory()
                                }
                                decoderFactory(decoder)
                                repeatCount(-1)
                            }
                            .crossfade(160)
                            .build()
                    }
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (!artLoaded) {
                            ExpressivePlusFallbackArt(modifier = Modifier.fillMaxSize())
                        }
                        AsyncImage(
                            model = imageRequest,
                            contentDescription = "Album cover for ${song.title}",
                            contentScale = ContentScale.Crop,
                            onSuccess = { artLoaded = true },
                            onError = { artLoaded = false },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            // Smooth atmospheric fade into pitch-black lower section matching screenshot
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Black.copy(alpha = 0.08f),
                                0.56f to Color.Transparent,
                                0.78f to Color.Black.copy(alpha = if (useCustomBgInPlayer) 0.42f else 0.62f),
                                0.94f to Color.Black.copy(alpha = if (useCustomBgInPlayer) 0.62f else 0.94f),
                                1.0f to if (useCustomBgInPlayer) Color.Black.copy(alpha = 0.68f) else Color.Black
                            )
                        )
                    )
            )

            NowPlayingSwipePreviewPill(
                state = artSwipeState,
                playbackState = playbackState,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Foreground Controls & Top Floating Pill Cluster
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: translucent circular collapse on left, Lyrics + Queue + More on right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ExpressivePlusTopCircleButton(
                    icon = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Collapse player",
                    iconSize = 24.dp,
                    onClick = onCollapse,
                    modifier = Modifier.testTag("now_playing_collapse")
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showHeaderThemeToggle) {
                        ExpressivePlusTopCircleButton(
                            icon = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = if (isDarkTheme) "Switch to light theme" else "Switch to dark theme",
                            iconSize = 20.dp,
                            onClick = onToggleThemeMode,
                            modifier = Modifier.testTag("now_playing_theme_toggle")
                        )
                    }
                    ExpressivePlusTopCircleButton(
                        icon = Icons.Rounded.Lyrics,
                        contentDescription = "Open lyrics",
                        iconSize = 20.dp,
                        onClick = onOpenLyrics,
                        modifier = Modifier.testTag("now_playing_lyrics_button")
                    )
                    ExpressivePlusTopCircleButton(
                        icon = Icons.AutoMirrored.Rounded.PlaylistPlay,
                        contentDescription = "Up next queue",
                        iconSize = 22.dp,
                        onClick = onOpenQueue,
                        modifier = Modifier.testTag("now_playing_queue_button")
                    )
                    Box {
                        ExpressivePlusTopCircleButton(
                            icon = Icons.Rounded.MoreVert,
                            contentDescription = "Audio controls",
                            iconSize = 20.dp,
                            highlighted = audioMenuActive,
                            onClick = onOpenMoreMenu,
                            modifier = Modifier.testTag("now_playing_more_button")
                        )
                        moreDropdownContent()
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Lower black panel anchored to bottom with song info, customizable seek/lyrics/transport
            val lowerScrollModifier = if (availableHeight < 430.dp) {
                Modifier.verticalScroll(rememberScrollState())
            } else {
                Modifier
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(lowerScrollModifier)
                    .padding(horizontal = 20.dp)
                    .padding(bottom = if (compactHeight) 10.dp else 18.dp),
                verticalArrangement = Arrangement.spacedBy(if (compactHeight) (safeSpacing * 0.8f).coerceAtLeast(4.dp) else safeSpacing)
            ) {
                // Song Title & Artist on left, Heart & Inline Lyrics icon on right
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val titleHorizontalAlignment = when (titleAlignment) {
                        NowPlayingControlsAlignment.LEFT -> Alignment.Start
                        NowPlayingControlsAlignment.CENTER -> Alignment.CenterHorizontally
                        NowPlayingControlsAlignment.RIGHT -> Alignment.End
                    }
                    val titleTextAlign = when (titleAlignment) {
                        NowPlayingControlsAlignment.LEFT -> TextAlign.Start
                        NowPlayingControlsAlignment.CENTER -> TextAlign.Center
                        NowPlayingControlsAlignment.RIGHT -> TextAlign.End
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = titleHorizontalAlignment
                    ) {
                        val baseTitleStyle = if (compactHeight) {
                            MaterialTheme.typography.headlineSmallEmphasized
                        } else {
                            MaterialTheme.typography.headlineMediumEmphasized
                        }
                        Text(
                            text = song.title,
                            style = baseTitleStyle.copy(
                                fontSize = baseTitleStyle.fontSize * safeTitleScale,
                                lineHeight = baseTitleStyle.lineHeight * safeTitleScale
                            ),
                            color = Color.White,
                            textAlign = titleTextAlign,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("expressive_plus_title")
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
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White.copy(alpha = 0.76f),
                                textAlign = titleTextAlign,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (!trackBadge.isNullOrBlank()) {
                            Spacer(Modifier.height(4.dp))
                            TrackMetaBadgeChip(
                                badgeText = trackBadge,
                                containerColor = Color.White.copy(alpha = 0.14f),
                                contentColor = Color.White.copy(alpha = 0.90f)
                            )
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    if (showFavoriteButton) {
                        ExpressivePlusInlineIconAction(
                            icon = if (favoriteSong) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (favoriteSong) "Remove favorite" else "Favorite",
                            tint = if (favoriteSong) MaterialTheme.colorScheme.primary else Color.White,
                            onClick = onToggleFavorite,
                            modifier = Modifier.testTag("now_playing_favorite")
                        )
                    }

                    ExpressivePlusInlineIconAction(
                        icon = Icons.Rounded.Lyrics,
                        contentDescription = "View full lyrics",
                        tint = Color.White.copy(alpha = 0.92f),
                        onClick = onOpenLyrics,
                        modifier = Modifier.testTag("expressive_plus_inline_lyrics")
                    )
                }

                val seekBarBlock: @Composable () -> Unit = {
                    NowPlayingSeekSection(
                        playbackState = playbackState,
                        activeColor = Color.White,
                        inactiveColor = Color.White.copy(alpha = 0.24f),
                        timeTextColor = Color.White.copy(alpha = 0.78f),
                        timeTextStyle = MaterialTheme.typography.labelMediumEmphasized,
                        seekBarStyle = seekBarStyle,
                        showSeekTimes = showSeekTimes,
                        showRemainingTime = showRemainingTime,
                        onScrubStateChange = onScrubStateChange,
                        onSeekTo = onSeekTo,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                val lyricsPreviewBlock: @Composable () -> Unit = {
                    LiveLyricPreviewBox(
                        lyricsState = lyricsState,
                        songTitle = song.title,
                        playbackState = playbackState,
                        accentColor = Color.White,
                        containerColor = Color.White.copy(alpha = 0.11f),
                        alignment = lyricsAlignment,
                        textScale = lyricsTextScale,
                        onClick = onOpenLyrics,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("expressive_plus_lyrics_preview")
                    )
                }

                val transportBlock: @Composable () -> Unit = {
                    ExpressivePlusBottomTransportBar(
                        isPlaying = playbackState.isPlaying,
                        shuffleEnabled = playbackState.shuffleEnabled,
                        repeatMode = playbackState.repeatMode,
                        compactHeight = compactHeight,
                        alignment = controlsAlignment,
                        buttonOrder = buttonOrder,
                        buttonAlpha = safeAlpha,
                        controlScale = safeControlScale,
                        reducedMotion = reducedMotion,
                        onToggleShuffle = onToggleShuffle,
                        onCycleRepeat = onCycleRepeat,
                        onSkipPrevious = onSkipPrevious,
                        onTogglePlayPause = onTogglePlayPause,
                        onSkipNext = onSkipNext,
                        playButtonShape = playButtonShape,
                        showSecondaryControls = showSecondaryControls
                    )
                }

                val blockOrder = remember(controlsPlacement, lyricsPlacement) {
                    orderedNowPlayingBlocks(controlsPlacement, lyricsPlacement)
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(if (compactHeight) (safeSpacing * 0.8f).coerceAtLeast(4.dp) else safeSpacing)
                ) {
                    blockOrder.forEach { block ->
                        when (block) {
                            NowPlayingContentBlock.SEEK_BAR -> seekBarBlock()
                            NowPlayingContentBlock.LYRICS_PREVIEW -> {
                                if (showLyricsPreview) {
                                    lyricsPreviewBlock()
                                }
                            }
                            NowPlayingContentBlock.CONTROLS -> transportBlock()
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun ExpressivePlusFallbackArt(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                colors = listOf(
                    ExpressivePlusNeutralMistTop,
                    ExpressivePlusNeutralMistBottom
                )
            )
        ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = ExpressivePlusNoteTint,
            modifier = Modifier.size(104.dp)
        )
    }
}

@Composable
private fun ExpressivePlusTopCircleButton(
    icon: ImageVector,
    contentDescription: String,
    iconSize: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    val reducedMotion = rememberReducedMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "expPlusTopScale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (highlighted) {
            Color.Black.copy(alpha = 0.66f)
        } else {
            Color.Black.copy(alpha = 0.48f)
        },
        animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion),
        label = "expPlusTopBg"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .padding(3.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = bgColor,
            modifier = Modifier.size(42.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = Color.White,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
    }
}

@Composable
private fun ExpressivePlusInlineIconAction(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "expPlusInlineScale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun ExpressivePlusBottomTransportBar(
    isPlaying: Boolean,
    shuffleEnabled: Boolean,
    repeatMode: RepeatMode,
    compactHeight: Boolean,
    alignment: NowPlayingControlsAlignment,
    buttonOrder: NowPlayingButtonOrder,
    buttonAlpha: Float,
    controlScale: Float = 1.0f,
    reducedMotion: Boolean,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSkipPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    playButtonShape: NowPlayingPlayButtonShape = NowPlayingPlayButtonShape.ROUNDED,
    showSecondaryControls: Boolean = true
) {
    val safeAlpha = buttonAlpha.coerceIn(0.15f, 1.0f)
    val scaleFactor = controlScale.coerceIn(0.85f, 1.15f)
    val playSize = (if (compactHeight) 58.dp else 68.dp) * scaleFactor
    val sideButtonSize = (48.dp * scaleFactor).coerceAtLeast(48.dp)

    val playInteraction = remember { MutableInteractionSource() }
    val playPressed by playInteraction.collectIsPressedAsState()
    val playScale by animateFloatAsState(
        targetValue = if (playPressed) 0.93f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "expPlusPlayScale"
    )
    val playAlpha by animateFloatAsState(
        targetValue = if (playPressed) 0.86f else 1f,
        animationSpec = ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion),
        label = "expPlusPlayAlpha"
    )

    val playBorder = if (safeAlpha < 0.88f) {
        BorderStroke(1.dp, Color.White.copy(alpha = (0.48f * (1f - safeAlpha) + 0.16f).coerceIn(0.16f, 0.56f)))
    } else null
    val playIconTint = lerp(
        Color.White,
        ExpressivePlusDarkIcon,
        ((safeAlpha - 0.28f) / 0.48f).coerceIn(0f, 1f)
    )

    val shuffleTint by animateColorAsState(
        targetValue = if (shuffleEnabled) Color.White else Color.White.copy(alpha = 0.58f),
        animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion),
        label = "expPlusShuffleTint"
    )
    val repeatTint by animateColorAsState(
        targetValue = if (repeatMode != RepeatMode.OFF) Color.White else Color.White.copy(alpha = 0.58f),
        animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion),
        label = "expPlusRepeatTint"
    )

    val slots = remember(buttonOrder) { orderedTransportSlots(buttonOrder) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("now_playing_bottom_dock"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Shuffle button anchored at start
        if (showSecondaryControls) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleShuffle)
                    .testTag("now_playing_shuffle"),
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = "Shuffle",
                    tint = shuffleTint,
                    modifier = Modifier.size(22.dp)
                )
                if (shuffleEnabled) {
                    Spacer(Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }
        }

        // Center ordered transport cluster obeying alignment, buttonOrder & transparency
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp, alignment.toHorizontalAlignment()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            slots.forEach { slot ->
                when (slot) {
                    TransportSlot.PREVIOUS -> {
                        ExpressivePlusTransportSkipButton(
                            icon = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous track",
                            alphaFactor = safeAlpha,
                            buttonSize = sideButtonSize,
                            reducedMotion = reducedMotion,
                            onClick = onSkipPrevious,
                            modifier = Modifier.testTag("now_playing_previous")
                        )
                    }
                    TransportSlot.PLAY_PAUSE -> {
                        val resolvedPlayShape = when (playButtonShape) {
                            NowPlayingPlayButtonShape.CIRCLE -> CircleShape
                            NowPlayingPlayButtonShape.ROUNDED -> androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
                            NowPlayingPlayButtonShape.PILL -> CircleShape
                        }
                        val resolvedPlayWidth = if (playButtonShape == NowPlayingPlayButtonShape.PILL) playSize * 1.28f else playSize
                        Surface(
                            shape = resolvedPlayShape,
                            color = Color.White.copy(alpha = safeAlpha),
                            border = playBorder,
                            shadowElevation = if (safeAlpha >= 0.72f) 6.dp else 0.dp,
                            modifier = Modifier
                                .size(width = resolvedPlayWidth, height = playSize)
                                .graphicsLayer {
                                    scaleX = playScale
                                    scaleY = playScale
                                    alpha = playAlpha
                                }
                                .clip(resolvedPlayShape)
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
                                        (scaleIn(
                                            initialScale = 0.84f,
                                            animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion)
                                        ) + fadeIn(ExpressiveMotion.snappyTween(160, reducedMotion = reducedMotion))) togetherWith
                                            (scaleOut(
                                                targetScale = 0.84f,
                                                animationSpec = ExpressiveMotion.snappyTween(120, reducedMotion = reducedMotion)
                                            ) + fadeOut(ExpressiveMotion.snappyTween(120, reducedMotion = reducedMotion)))
                                    },
                                    label = "expPlusPlayIcon"
                                ) { playing ->
                                    Icon(
                                        imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (playing) "Pause" else "Play",
                                        tint = playIconTint,
                                        modifier = Modifier.size(if (compactHeight) 28.dp else 32.dp)
                                    )
                                }
                            }
                        }
                    }
                    TransportSlot.NEXT -> {
                        ExpressivePlusTransportSkipButton(
                            icon = Icons.Rounded.SkipNext,
                            contentDescription = "Next track",
                            alphaFactor = safeAlpha,
                            buttonSize = sideButtonSize,
                            reducedMotion = reducedMotion,
                            onClick = onSkipNext,
                            modifier = Modifier.testTag("now_playing_next")
                        )
                    }
                }
            }
        }

        // Repeat button anchored at end
        if (showSecondaryControls) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onCycleRepeat)
                    .testTag("now_playing_repeat"),
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = if (repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                    contentDescription = "Repeat mode",
                    tint = repeatTint,
                    modifier = Modifier.size(22.dp)
                )
                if (repeatMode != RepeatMode.OFF) {
                    Spacer(Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpressivePlusTransportSkipButton(
    icon: ImageVector,
    contentDescription: String,
    alphaFactor: Float,
    buttonSize: androidx.compose.ui.unit.Dp,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "expPlusSkipScale"
    )
    val pressAlpha by animateFloatAsState(
        targetValue = if (pressed) 0.72f else 1f,
        animationSpec = ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion),
        label = "expPlusSkipAlpha"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(buttonSize)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = pressAlpha * (0.45f + 0.55f * alphaFactor)
            }
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(30.dp)
        )
    }
}
