package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.ui.SonoraRoutes
import com.example.ui.TopLevelDestination
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.LocalCustomBackgroundConfig
import com.example.ui.isTopLevelSelected
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.MiSansFontFamily
import com.example.ui.theme.rememberReducedMotion
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Forward
import top.yukonga.miuix.kmp.icon.extended.Home
import top.yukonga.miuix.kmp.icon.extended.Music
import top.yukonga.miuix.kmp.icon.extended.Pause
import top.yukonga.miuix.kmp.icon.extended.Play
import top.yukonga.miuix.kmp.icon.extended.Search
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun MiuixBottomNavigationBar(
    tabs: List<TopLevelDestination>,
    currentRoute: String?,
    visible: Boolean,
    onSelectRoute: (String) -> Unit,
    modifier: Modifier = Modifier,
    applyNavigationBarsPadding: Boolean = true,
    hazeState: HazeState? = null
) {
    val reducedMotion = rememberReducedMotion()
    val echoXHaptics = LocalEchoXHaptics.current
    val miuixColors = MiuixTheme.colorScheme
    val isDark = miuixColors.background.luminance() < 0.5f

    val selectedIndex = remember(tabs, currentRoute) {
        tabs.indexOfFirst { isTopLevelSelected(currentRoute, it.route) }.coerceAtLeast(0)
    }

    val pillShape = CircleShape
    val pillHeight = 68.dp
    val innerInset = 4.dp
    val indicatorSize = pillHeight - innerInset * 2 // 60.dp true circle concentric with outer 34.dp radius

    val glassBaseTint = if (isDark) {
        Color(0xFF000000).copy(alpha = 0.24f)
    } else {
        Color(0xFFFFFFFF).copy(alpha = 0.38f)
    }
    val fallbackTint = if (isDark) {
        Color(0xFF1A1B1D).copy(alpha = 0.88f)
    } else {
        Color(0xFFF2F3F6).copy(alpha = 0.90f)
    }
    val subtleHairline = if (isDark) {
        Color.White.copy(alpha = 0.14f)
    } else {
        Color.Black.copy(alpha = 0.08f)
    }
    val indicatorColor = if (isDark) {
        Color(0xFF28292A)
    } else {
        Color(0xFFFFFFFF).copy(alpha = 0.94f)
    }
    val activeContentColor = if (isDark) Color.White else Color(0xFF111214)
    val inactiveContentColor = if (isDark) {
        Color.White.copy(alpha = 0.92f)
    } else {
        Color(0xFF1F2126).copy(alpha = 0.78f)
    }

    val hazeStyle = remember(glassBaseTint, fallbackTint) {
        HazeStyle(
            backgroundColor = fallbackTint,
            tint = HazeTint(glassBaseTint),
            blurRadius = 28.dp,
            noiseFactor = 0f
        )
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            animationSpec = ExpressiveMotion.snappyTween(210, reducedMotion = reducedMotion)
        ) { it / 2 } + expandVertically(
            animationSpec = ExpressiveMotion.snappyTween(210, reducedMotion = reducedMotion),
            expandFrom = Alignment.Bottom
        ) + fadeIn(ExpressiveMotion.snappyTween(160, reducedMotion = reducedMotion)),
        exit = slideOutVertically(
            animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion)
        ) { it / 2 } + shrinkVertically(
            animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion),
            shrinkTowards = Alignment.Bottom
        ) + fadeOut(ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (applyNavigationBarsPadding) Modifier.navigationBarsPadding() else Modifier)
                .padding(horizontal = 24.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(232.dp)
                    .height(pillHeight)
                    .shadow(
                        elevation = if (isDark) 10.dp else 8.dp,
                        shape = pillShape,
                        ambientColor = Color.Black.copy(alpha = if (isDark) 0.42f else 0.14f),
                        spotColor = Color.Black.copy(alpha = if (isDark) 0.48f else 0.16f)
                    )
                    .clip(pillShape)
                    .then(
                        if (hazeState != null) {
                            Modifier.hazeEffect(state = hazeState, style = hazeStyle)
                        } else {
                            Modifier.background(fallbackTint)
                        }
                    )
                    .border(width = 0.5.dp, color = subtleHairline, shape = pillShape)
                    .testTag("sonora_bottom_nav_bar")
            ) {
                if (tabs.isNotEmpty()) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerInset)
                    ) {
                        val slotCount = tabs.size.coerceAtLeast(1)
                        val maxTravel = (maxWidth - indicatorSize).coerceAtLeast(0.dp)
                        val stepFraction = if (slotCount > 1) {
                            selectedIndex.toFloat() / (slotCount - 1).toFloat()
                        } else {
                            0.5f
                        }
                        val indicatorTargetX = (maxTravel * stepFraction).coerceIn(0.dp, maxTravel)
                        val indicatorX by animateDpAsState(
                            targetValue = indicatorTargetX,
                            animationSpec = if (reducedMotion) {
                                snap()
                            } else {
                                spring(
                                    dampingRatio = 0.78f,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            },
                            label = "miuixGlassPillIndicatorX"
                        )

                        // Matte flat dark circular disc
                        Box(
                            modifier = Modifier
                                .offset(x = indicatorX)
                                .size(indicatorSize)
                                .clip(CircleShape)
                                .background(indicatorColor)
                                .testTag("miuix_nav_active_indicator")
                        )

                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            tabs.forEachIndexed { idx, dest ->
                                val selected = idx == selectedIndex
                                val miuixIcon = when (dest.route) {
                                    SonoraRoutes.ROUTE_HOME -> MiuixIcons.Home
                                    SonoraRoutes.ROUTE_SEARCH -> MiuixIcons.Search
                                    else -> MiuixIcons.Music
                                }
                                val iconTint by animateColorAsState(
                                    targetValue = if (selected) activeContentColor else inactiveContentColor,
                                    animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion),
                                    label = "miuixNavIconTint"
                                )

                                Box(
                                    modifier = Modifier
                                        .size(indicatorSize)
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            echoXHaptics.perform(EchoXHapticAction.TAB_SWITCH)
                                            onSelectRoute(dest.route)
                                        }
                                        .testTag(dest.testTag),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = miuixIcon,
                                        contentDescription = dest.label,
                                        tint = iconTint,
                                        modifier = Modifier.size(26.dp)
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

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun MiuixMiniPlayerBar(
    playbackState: PlaybackUiState,
    onExpand: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    modifier: Modifier = Modifier,
    onSkipPrevious: () -> Unit = {},
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    hazeState: HazeState? = null
) {
    val song = playbackState.currentSong ?: return
    val context = LocalContext.current
    val reducedMotion = rememberReducedMotion()
    val echoXHaptics = LocalEchoXHaptics.current
    val miniSwipeState = rememberHorizontalSwipeSkipState(thresholdDp = 56.dp, maxDragDp = 96.dp)
    val miuixColors = MiuixTheme.colorScheme
    val isDark = miuixColors.background.luminance() < 0.5f
    val customBg = LocalCustomBackgroundConfig.current

    var artTint by remember(song.id) { mutableStateOf<Color?>(null) }
    LaunchedEffect(song.artUri) {
        artTint = extractDarkTintFromArt(context, song.artUri)
    }

    val baseGlass = if (isDark) Color(0xFF1A1B1E) else Color(0xFFF6F7FA)
    val blendedBase = remember(artTint, baseGlass, isDark) {
        if (artTint != null) {
            lerp(baseGlass, artTint!!, if (isDark) 0.24f else 0.14f)
        } else {
            baseGlass
        }
    }
    val glassTintColor = remember(blendedBase, isDark, customBg.isActive, customBg.cardOpacity) {
        val targetAlpha = when {
            customBg.isActive -> (customBg.cardOpacity * 0.85f).coerceIn(0.45f, 0.72f)
            isDark -> 0.54f
            else -> 0.64f
        }
        blendedBase.copy(alpha = targetAlpha)
    }
    val fallbackCardColor = remember(blendedBase, isDark, customBg.isActive, customBg.cardOpacity) {
        val fallbackAlpha = if (customBg.isActive) {
            (customBg.cardOpacity + 0.24f).coerceIn(0.65f, 0.94f)
        } else {
            if (isDark) 0.88f else 0.92f
        }
        blendedBase.copy(alpha = fallbackAlpha)
    }

    val animatedTint by animateColorAsState(
        targetValue = glassTintColor,
        animationSpec = ExpressiveMotion.snappyTween(240, reducedMotion = reducedMotion),
        label = "miuixMiniTint"
    )
    val animatedFallback by animateColorAsState(
        targetValue = fallbackCardColor,
        animationSpec = ExpressiveMotion.snappyTween(240, reducedMotion = reducedMotion),
        label = "miuixMiniFallback"
    )

    val cardShape = RoundedCornerShape(18.dp)
    val cardHairline = if (isDark) {
        Color.White.copy(alpha = 0.12f)
    } else {
        Color.Black.copy(alpha = 0.08f)
    }
    val hazeStyle = remember(animatedTint, animatedFallback) {
        HazeStyle(
            backgroundColor = animatedFallback,
            tint = HazeTint(animatedTint),
            blurRadius = 28.dp,
            noiseFactor = 0f
        )
    }

    val containerSharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "mini_to_now_playing_${song.id}"),
                animatedVisibilityScope = animatedVisibilityScope,
                enter = fadeIn(ExpressiveMotion.snappyTween(200, reducedMotion = reducedMotion)),
                exit = fadeOut(ExpressiveMotion.snappyTween(160, reducedMotion = reducedMotion)),
                boundsTransform = BoundsTransform { _, _ ->
                    ExpressiveMotion.expressiveExpandSpring(reducedMotion)
                },
                clipInOverlayDuringTransition = OverlayClip(cardShape)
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
                boundsTransform = BoundsTransform { _, _ ->
                    ExpressiveMotion.expressiveExpandSpring(reducedMotion)
                },
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(10.dp))
            )
        }
    } else {
        Modifier
    }

    val density = LocalDensity.current
    val liveProgress = rememberLivePlaybackProgress(playbackState)
    val progressFraction = if (liveProgress.durationMs > 0L) {
        (liveProgress.positionMs.toFloat() / liveProgress.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val primaryTextColor = if (isDark) Color.White else Color(0xFF111214)
    val secondaryTextColor = if (isDark) Color.White.copy(alpha = 0.68f) else Color(0xFF2B2E34).copy(alpha = 0.72f)
    val nextButtonBg = if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f)

    Box(modifier = modifier.fillMaxWidth()) {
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

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    translationX = miniSwipeState.offsetX.value * 0.72f
                }
                .then(containerSharedModifier)
                .shadow(
                    elevation = if (isDark) 10.dp else 8.dp,
                    shape = cardShape,
                    ambientColor = Color.Black.copy(alpha = if (isDark) 0.40f else 0.14f),
                    spotColor = Color.Black.copy(alpha = if (isDark) 0.45f else 0.16f)
                )
                .clip(cardShape)
                .then(
                    if (hazeState != null) {
                        Modifier.hazeEffect(state = hazeState, style = hazeStyle)
                    } else {
                        Modifier.background(animatedFallback)
                    }
                )
                .border(width = 0.5.dp, color = cardHairline, shape = cardShape)
                .horizontalSwipeToSkip(
                    state = miniSwipeState,
                    reducedMotion = reducedMotion,
                    onSkipNext = onSkipNext,
                    onSkipPrevious = onSkipPrevious
                )
                .clickable(onClick = onExpand)
                .testTag("mini_player_bar")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = 1f - miniSwipeState.progress * 0.14f
                        }
                        .padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AlbumArtwork(
                        artUri = song.artUri,
                        contentDescription = song.title,
                        shape = RoundedCornerShape(10.dp),
                        iconSize = 20.dp,
                        modifier = Modifier
                            .size(44.dp)
                            .then(artworkSharedModifier)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = song.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = MiSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            color = primaryTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = song.artist,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = MiSansFontFamily,
                            color = secondaryTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                echoXHaptics.perform(EchoXHapticAction.PLAY_PAUSE)
                                onTogglePlayPause()
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("mini_player_play_pause"),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = miuixColors.primary,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                AnimatedContent(
                                    targetState = playbackState.isPlaying,
                                    transitionSpec = {
                                        (scaleIn(initialScale = 0.85f, animationSpec = ExpressiveMotion.snappyTween(150, reducedMotion = reducedMotion)) +
                                            fadeIn(ExpressiveMotion.snappyTween(130, reducedMotion = reducedMotion))) togetherWith
                                            (scaleOut(targetScale = 0.85f, animationSpec = ExpressiveMotion.snappyTween(110, reducedMotion = reducedMotion)) +
                                                fadeOut(ExpressiveMotion.snappyTween(110, reducedMotion = reducedMotion)))
                                    },
                                    label = "miuixMiniPlayIcon"
                                ) { playing ->
                                    Icon(
                                        imageVector = if (playing) MiuixIcons.Pause else MiuixIcons.Play,
                                        contentDescription = if (playing) "Pause" else "Play",
                                        tint = miuixColors.onPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable {
                                echoXHaptics.perform(EchoXHapticAction.TRACK_SKIP)
                                onSkipNext()
                            }
                            .padding(6.dp)
                            .testTag("mini_player_next"),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = nextButtonBg,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = MiuixIcons.Forward,
                                    contentDescription = "Skip next",
                                    tint = primaryTextColor,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { progressFraction },
                    color = miuixColors.primary,
                    trackColor = primaryTextColor.copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                )
            }
        }
    }
}

@Composable
internal fun MiuixSettingsCardGroup(
    modifier: Modifier = Modifier,
    cornerRadius: Int = 16,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    MiuixCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = cornerRadius.dp,
        insideMargin = PaddingValues(14.dp),
        colors = MiuixCardDefaults.defaultColors(
            color = MiuixTheme.colorScheme.surfaceContainer,
            contentColor = MiuixTheme.colorScheme.onSurface
        ),
        content = content
    )
}
