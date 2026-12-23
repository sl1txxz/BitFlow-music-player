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
import com.example.ui.theme.LocalIsMiuixUi
import com.example.ui.theme.LocalMiuixBackdrop
import com.example.ui.theme.LocalMiuixBlurEnabled
import com.example.ui.theme.LocalMiuixHazeState
import com.example.ui.theme.LocalMiuixNavBarStyle
import com.example.ui.theme.LocalMiuixScrollEndHapticEnabled
import com.example.ui.theme.LocalMiuixSquircleEnabled
import com.example.ui.theme.LocalMiuixTopBarStyle
import com.example.ui.theme.MiSansFontFamily
import com.example.ui.theme.MiuixBarStyle
import com.example.ui.theme.rememberReducedMotion
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurColors
import top.yukonga.miuix.kmp.blur.drawBackdrop
import top.yukonga.miuix.kmp.blur.textureBlurEffect
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Forward
import top.yukonga.miuix.kmp.icon.symbol.MiHome
import top.yukonga.miuix.kmp.icon.symbol.Music1
import top.yukonga.miuix.kmp.icon.symbol.Pause
import top.yukonga.miuix.kmp.icon.symbol.Play
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.squircle.squircleBorder
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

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
    val navBarStyle = LocalMiuixNavBarStyle.current
    val blurEnabled = LocalMiuixBlurEnabled.current
    val miuixBackdrop = LocalMiuixBackdrop.current
    val useGlassBar = navBarStyle == MiuixBarStyle.GLASS && blurEnabled && (miuixBackdrop != null || hazeState != null)

    val selectedIndex = remember(tabs, currentRoute) {
        tabs.indexOfFirst { isTopLevelSelected(currentRoute, it.route) }.coerceAtLeast(0)
    }

    val pillShape = CircleShape
    val pillHeight = 66.dp
    val innerInset = 4.dp
    val indicatorHeight = pillHeight - innerInset * 2

    val glassBaseTint = if (isDark) {
        Color(0xFF000000).copy(alpha = 0.28f)
    } else {
        Color(0xFFFFFFFF).copy(alpha = 0.48f)
    }
    val fallbackTint = if (useGlassBar) {
        if (isDark) {
            Color(0xFF1A1B1D).copy(alpha = 0.88f)
        } else {
            Color(0xFFF2F3F6).copy(alpha = 0.90f)
        }
    } else {
        miuixColors.surfaceContainer
    }
    val subtleHairline = if (isDark) {
        Color.White.copy(alpha = if (useGlassBar) 0.14f else 0.10f)
    } else {
        Color.Black.copy(alpha = 0.08f)
    }
    val indicatorColor = if (isDark) {
        if (useGlassBar) Color(0xFF28292A).copy(alpha = 0.92f) else miuixColors.surfaceContainerHighest
    } else {
        if (useGlassBar) Color(0xFFFFFFFF).copy(alpha = 0.95f) else miuixColors.surface
    }
    val activeContentColor = if (useGlassBar) {
        if (isDark) Color.White else Color(0xFF111214)
    } else {
        miuixColors.primary
    }
    val inactiveContentColor = if (useGlassBar) {
        if (isDark) {
            Color.White.copy(alpha = 0.90f)
        } else {
            Color(0xFF1F2126).copy(alpha = 0.78f)
        }
    } else {
        miuixColors.onSurfaceVariantActions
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
                .padding(horizontal = 20.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .widthIn(min = 248.dp, max = 336.dp)
                    .fillMaxWidth()
                    .height(pillHeight)
                    .shadow(
                        elevation = if (isDark) 10.dp else 8.dp,
                        shape = pillShape,
                        ambientColor = Color.Black.copy(alpha = if (isDark) 0.42f else 0.14f),
                        spotColor = Color.Black.copy(alpha = if (isDark) 0.48f else 0.16f)
                    )
                    .clip(pillShape)
                    .then(
                        when {
                            useGlassBar && miuixBackdrop != null -> {
                                Modifier.drawBackdrop(
                                    backdrop = miuixBackdrop,
                                    shape = { pillShape },
                                    effects = {
                                        textureBlurEffect(
                                            blurRadiusX = 24.dp.toPx(),
                                            blurRadiusY = 24.dp.toPx(),
                                            colors = BlurColors(listOf(BlendColorEntry(glassBaseTint)))
                                        )
                                    }
                                )
                            }
                            useGlassBar && hazeState != null -> {
                                Modifier.hazeEffect(state = hazeState, style = hazeStyle)
                            }
                            else -> {
                                Modifier.background(fallbackTint)
                            }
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
                        val indicatorWidth = (maxWidth / slotCount.toFloat()).coerceAtLeast(48.dp)
                        val maxTravel = (maxWidth - indicatorWidth).coerceAtLeast(0.dp)
                        val indicatorTargetX = (indicatorWidth * selectedIndex.toFloat()).coerceIn(0.dp, maxTravel)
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

                        Box(
                            modifier = Modifier
                                .offset(x = indicatorX)
                                .size(width = indicatorWidth, height = indicatorHeight)
                                .clip(CircleShape)
                                .background(indicatorColor)
                                .testTag("miuix_nav_active_indicator")
                        )

                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            tabs.forEachIndexed { idx, dest ->
                                val selected = idx == selectedIndex
                                val miuixSymbol = when (dest.route) {
                                    SonoraRoutes.ROUTE_HOME -> MiuixIcons.Symbol.MiHome
                                    SonoraRoutes.ROUTE_SEARCH -> MiuixIcons.Symbol.Search
                                    else -> MiuixIcons.Symbol.Music1
                                }
                                val iconTint by animateColorAsState(
                                    targetValue = if (selected) activeContentColor else inactiveContentColor,
                                    animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion),
                                    label = "miuixNavIconTint"
                                )

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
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
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    ) {
                                        Icon(
                                            painter = rememberSymbolPainter(
                                                symbol = miuixSymbol,
                                                weight = if (selected) SymbolWeights.Demibold else SymbolWeights.Medium
                                            ),
                                            contentDescription = dest.label,
                                            tint = iconTint,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = dest.label,
                                            color = iconTint,
                                            fontFamily = MiSansFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.testTag("${dest.testTag}_label")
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
    val navBarStyle = LocalMiuixNavBarStyle.current
    val blurEnabled = LocalMiuixBlurEnabled.current
    val squircleEnabled = LocalMiuixSquircleEnabled.current
    val miuixBackdrop = LocalMiuixBackdrop.current
    val useGlassBar = navBarStyle == MiuixBarStyle.GLASS && blurEnabled && (miuixBackdrop != null || hazeState != null)

    var artTint by remember(song.id) { mutableStateOf<Color?>(null) }
    LaunchedEffect(song.effectiveArtUri) {
        artTint = extractDarkTintFromArt(context, song.effectiveArtUri)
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
    val fallbackCardColor = remember(blendedBase, isDark, customBg.isActive, customBg.cardOpacity, useGlassBar) {
        val fallbackAlpha = when {
            customBg.isActive -> (customBg.cardOpacity + 0.24f).coerceIn(0.65f, 0.94f)
            !useGlassBar -> 0.98f
            isDark -> 0.88f
            else -> 0.92f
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

    val cardRadius = 18.dp
    val cardShape = RoundedCornerShape(cardRadius)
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
                boundsTransform = ExpressiveMotion.miniPlayerBoundsTransform(reducedMotion),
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
                boundsTransform = ExpressiveMotion.miniPlayerBoundsTransform(reducedMotion),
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
                .then(
                    if (squircleEnabled) {
                        Modifier.squircleClip(cardRadius)
                    } else {
                        Modifier.clip(cardShape)
                    }
                )
                .then(
                    when {
                        useGlassBar && miuixBackdrop != null -> {
                            Modifier.drawBackdrop(
                                backdrop = miuixBackdrop,
                                shape = { cardShape },
                                effects = {
                                    textureBlurEffect(
                                        blurRadiusX = 24.dp.toPx(),
                                        blurRadiusY = 24.dp.toPx(),
                                        colors = BlurColors(listOf(BlendColorEntry(animatedTint)))
                                    )
                                }
                            )
                        }
                        useGlassBar && hazeState != null -> {
                            Modifier.hazeEffect(state = hazeState, style = hazeStyle)
                        }
                        else -> {
                            Modifier.background(animatedFallback)
                        }
                    }
                )
                .then(
                    if (squircleEnabled) {
                        Modifier.squircleBorder(width = 0.5.dp, color = cardHairline, cornerRadius = cardRadius)
                    } else {
                        Modifier.border(width = 0.5.dp, color = cardHairline, shape = cardShape)
                    }
                )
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
                        artUri = song.effectiveArtUri,
                        contentDescription = song.title,
                        shape = RoundedCornerShape(10.dp),
                        iconSize = 20.dp,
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
                                        painter = rememberSymbolPainter(
                                            symbol = if (playing) MiuixIcons.Symbol.Pause else MiuixIcons.Symbol.Play,
                                            weight = SymbolWeights.Medium
                                        ),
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
                                    painter = rememberSymbolPainter(
                                        symbol = MiuixIcons.Symbol.Forward,
                                        weight = SymbolWeights.Medium
                                    ),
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
    cornerRadius: Int = 18,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val squircleEnabled = LocalMiuixSquircleEnabled.current
    val blurEnabled = LocalMiuixBlurEnabled.current
    val hazeState = LocalMiuixHazeState.current
    val customBg = LocalCustomBackgroundConfig.current
    val miuixColors = MiuixTheme.colorScheme
    val surfaceColor = miuixColors.surfaceContainer
    val shapeRadius = cornerRadius.dp
    val hairline = miuixColors.dividerLine.copy(alpha = 0.55f)
    val cardModifier = modifier
        .fillMaxWidth()
        .then(
            if (squircleEnabled) {
                Modifier.squircleClip(shapeRadius)
            } else {
                Modifier.clip(RoundedCornerShape(shapeRadius))
            }
        )
        .then(
            if (blurEnabled && hazeState != null && customBg.isActive) {
                val style = remember(surfaceColor, customBg.cardOpacity) {
                    HazeStyle(
                        backgroundColor = surfaceColor.copy(alpha = customBg.cardOpacity.coerceIn(0.35f, 0.90f)),
                        tint = HazeTint(surfaceColor.copy(alpha = (customBg.cardOpacity * 0.65f).coerceIn(0.25f, 0.68f))),
                        blurRadius = 22.dp,
                        noiseFactor = 0f
                    )
                }
                Modifier.hazeEffect(state = hazeState, style = style)
            } else {
                Modifier
            }
        )
        .then(
            if (squircleEnabled) {
                Modifier.squircleBorder(width = 0.5.dp, color = hairline, cornerRadius = shapeRadius)
            } else {
                Modifier.border(width = 0.5.dp, color = hairline, shape = RoundedCornerShape(shapeRadius))
            }
        )

    MiuixCard(
        modifier = cardModifier,
        cornerRadius = shapeRadius,
        insideMargin = PaddingValues(14.dp),
        colors = MiuixCardDefaults.defaultColors(
            color = if (blurEnabled && hazeState != null && customBg.isActive) Color.Transparent else surfaceColor,
            contentColor = miuixColors.onSurface
        ),
        content = content
    )
}

@Composable
internal fun Modifier.miuixCardChrome(
    cornerRadius: androidx.compose.ui.unit.Dp = 18.dp,
    borderColor: Color? = null,
    borderWidth: androidx.compose.ui.unit.Dp = 0.5.dp,
    applyLiveBlur: Boolean = true
): Modifier {
    if (!LocalIsMiuixUi.current) return this
    val squircleEnabled = LocalMiuixSquircleEnabled.current
    val blurEnabled = LocalMiuixBlurEnabled.current
    val hazeState = LocalMiuixHazeState.current
    val customBg = LocalCustomBackgroundConfig.current
    val miuixColors = MiuixTheme.colorScheme
    val resolvedBorder = borderColor ?: miuixColors.dividerLine.copy(alpha = 0.5f)
    val clipped = if (squircleEnabled) {
        this.squircleClip(cornerRadius)
    } else {
        this.clip(RoundedCornerShape(cornerRadius))
    }
    val blurred = if (applyLiveBlur && blurEnabled && hazeState != null && customBg.isActive) {
        val style = remember(miuixColors.surfaceContainer, customBg.cardOpacity) {
            HazeStyle(
                backgroundColor = miuixColors.surfaceContainer.copy(alpha = customBg.cardOpacity.coerceIn(0.35f, 0.92f)),
                tint = HazeTint(miuixColors.surfaceContainer.copy(alpha = (customBg.cardOpacity * 0.65f).coerceIn(0.24f, 0.68f))),
                blurRadius = 22.dp,
                noiseFactor = 0f
            )
        }
        clipped.hazeEffect(state = hazeState, style = style)
    } else {
        clipped
    }
    return if (squircleEnabled) {
        blurred.squircleBorder(width = borderWidth, color = resolvedBorder, cornerRadius = cornerRadius)
    } else {
        blurred.border(width = borderWidth, color = resolvedBorder, shape = RoundedCornerShape(cornerRadius))
    }
}

@Composable
internal fun Modifier.miuixScrollEndHaptic(): Modifier {
    val isMiuix = LocalIsMiuixUi.current
    val enabled = LocalMiuixScrollEndHapticEnabled.current
    return if (isMiuix && enabled) this.scrollEndHaptic() else this
}

@Composable
internal fun Modifier.miuixTopBarChrome(
    cornerRadius: androidx.compose.ui.unit.Dp = 0.dp
): Modifier {
    if (!LocalIsMiuixUi.current) return this
    val topBarStyle = LocalMiuixTopBarStyle.current
    val blurEnabled = LocalMiuixBlurEnabled.current
    val miuixBackdrop = LocalMiuixBackdrop.current
    val hazeState = LocalMiuixHazeState.current
    val miuixColors = MiuixTheme.colorScheme
    val useGlass = topBarStyle == MiuixBarStyle.GLASS && blurEnabled && (miuixBackdrop != null || hazeState != null)
    val glassTint = miuixColors.surface.copy(alpha = 0.72f)
    val shape = RoundedCornerShape(cornerRadius)
    return when {
        useGlass && miuixBackdrop != null -> {
            this.drawBackdrop(
                backdrop = miuixBackdrop,
                shape = { shape },
                effects = {
                    textureBlurEffect(
                        blurRadiusX = 20.dp.toPx(),
                        blurRadiusY = 20.dp.toPx(),
                        colors = BlurColors(listOf(BlendColorEntry(glassTint)))
                    )
                }
            )
        }
        useGlass && hazeState != null -> {
            val style = remember(glassTint, miuixColors.surface) {
                HazeStyle(
                    backgroundColor = miuixColors.surface.copy(alpha = 0.88f),
                    tint = HazeTint(glassTint),
                    blurRadius = 24.dp,
                    noiseFactor = 0f
                )
            }
            this.hazeEffect(state = hazeState, style = style)
        }
        topBarStyle == MiuixBarStyle.SOLID -> {
            this.background(miuixColors.surface)
        }
        else -> this
    }
}


