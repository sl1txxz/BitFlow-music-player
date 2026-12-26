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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CropPortrait
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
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
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.LocalCustomBackgroundConfig
import com.example.ui.components.formatDuration
import com.example.ui.theme.AlbumArtPalette
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.NowPlayingAccentMode
import com.example.ui.theme.NowPlayingLook
import com.example.ui.theme.rememberReducedMotion
import java.util.Locale

@Immutable
internal data class CardStylePalette(
    val background: Color,
    val cardSurface: Color,
    val onCard: Color,
    val onCardMuted: Color,
    val playCard: Color,
    val onPlayCard: Color,
    val skipCard: Color,
    val onSkipCard: Color,
    val progressFill: Color,
    val progressTrack: Color,
    val onProgressFill: Color,
    val onProgressTrack: Color,
    val activeChipCard: Color,
    val onActiveChipCard: Color,
    val subtleBorder: Color,
    val isDark: Boolean
)

internal fun buildCardStylePalette(
    albumArtPalette: AlbumArtPalette?,
    fallbackColorScheme: ColorScheme,
    isDark: Boolean,
    accentMode: NowPlayingAccentMode
): CardStylePalette {
    if (accentMode == NowPlayingAccentMode.OCEAN_TEAL ||
        (accentMode == NowPlayingAccentMode.ALBUM_ART && albumArtPalette == null)
    ) {
        return if (isDark) {
            CardStylePalette(
                background = Color(0xFF090A0B),
                cardSurface = Color(0xFF1A1B1C),
                onCard = Color(0xFFEDF4F5),
                onCardMuted = Color(0xFF9AA5A8),
                playCard = Color(0xFF0B5D63),
                onPlayCard = Color(0xFFE7FBFF),
                skipCard = Color(0xFF1C3D49),
                onSkipCard = Color(0xFFD6F1F8),
                progressFill = Color(0xFF0B5D63),
                progressTrack = Color(0xFF1A1B1C),
                onProgressFill = Color(0xFFE7FBFF),
                onProgressTrack = Color(0xFFB5C2C6),
                activeChipCard = Color(0xFF1C3D49),
                onActiveChipCard = Color(0xFF9FF3FF),
                subtleBorder = Color.White.copy(alpha = 0.08f),
                isDark = true
            )
        } else {
            CardStylePalette(
                background = Color(0xFFFFFFFF),
                cardSurface = Color(0xFFDCE6E6),
                onCard = Color(0xFF0D1517),
                onCardMuted = Color(0xFF47575A),
                playCard = Color(0xFF9FF3FF),
                onPlayCard = Color(0xFF032329),
                skipCard = Color(0xFFCDECFB),
                onSkipCard = Color(0xFF07222D),
                progressFill = Color(0xFF9FF3FF),
                progressTrack = Color(0xFFDCE6E6),
                onProgressFill = Color(0xFF06252B),
                onProgressTrack = Color(0xFF233235),
                activeChipCard = Color(0xFFCDECFB),
                onActiveChipCard = Color(0xFF043038),
                subtleBorder = Color.Black.copy(alpha = 0.06f),
                isDark = false
            )
        }
    }

    val seed = when (accentMode) {
        NowPlayingAccentMode.ALBUM_ART -> albumArtPalette?.vibrant ?: fallbackColorScheme.primary
        NowPlayingAccentMode.THEME -> fallbackColorScheme.primary
        NowPlayingAccentMode.OCEAN_TEAL -> Color(0xFF0E8A96)
    }

    return if (isDark) {
        val bg = lerp(Color(0xFF08090B), seed, 0.08f)
        val card = lerp(Color(0xFF181A1D), seed, 0.14f)
        val play = lerp(seed, Color(0xFF0D1418), 0.34f)
        val onPlay = if (play.luminance() > 0.45f) Color(0xFF091114) else Color(0xFFF3FBFC)
        val skip = lerp(card, play, 0.42f)
        val onSkip = if (skip.luminance() > 0.45f) Color(0xFF0C1518) else Color(0xFFE7F2F5)
        val activeChip = lerp(card, seed, 0.30f)
        CardStylePalette(
            background = bg,
            cardSurface = card,
            onCard = Color(0xFFF0F4F5),
            onCardMuted = Color(0xFFA2ACB0),
            playCard = play,
            onPlayCard = onPlay,
            skipCard = skip,
            onSkipCard = onSkip,
            progressFill = play,
            progressTrack = card,
            onProgressFill = onPlay,
            onProgressTrack = Color(0xFFBFC8CC),
            activeChipCard = activeChip,
            onActiveChipCard = lerp(seed, Color.White, 0.65f),
            subtleBorder = Color.White.copy(alpha = 0.09f),
            isDark = true
        )
    } else {
        val bg = Color(0xFFFDFEFE)
        val card = lerp(Color(0xFFE2E8E9), seed, 0.12f)
        val play = lerp(seed, Color.White, 0.50f)
        val onPlay = if (play.luminance() > 0.38f) Color(0xFF0A1B1E) else Color.White
        val skip = lerp(seed, Color.White, 0.72f)
        val onSkip = if (skip.luminance() > 0.45f) Color(0xFF0E1D21) else Color.White
        val activeChip = lerp(seed, Color.White, 0.66f)
        CardStylePalette(
            background = bg,
            cardSurface = card,
            onCard = Color(0xFF0E1517),
            onCardMuted = Color(0xFF4B5A5E),
            playCard = play,
            onPlayCard = onPlay,
            skipCard = skip,
            onSkipCard = onSkip,
            progressFill = play,
            progressTrack = card,
            onProgressFill = onPlay,
            onProgressTrack = Color(0xFF28373B),
            activeChipCard = activeChip,
            onActiveChipCard = lerp(seed, Color.Black, 0.55f),
            subtleBorder = Color.Black.copy(alpha = 0.06f),
            isDark = false
        )
    }
}

/**
 * Formats real track metadata (audio container/codec, release year, file size)
 * without fabricating missing values like bitrates.
 */
internal fun formatTrackMetaBadge(song: SongEntity): String? {
    val parts = mutableListOf<String>()

    val mime = song.mimeType.lowercase(Locale.US)
    val ext = song.displayName
        .substringAfterLast('.', missingDelimiterValue = "")
        .uppercase(Locale.US)
        .takeIf { it.length in 2..5 }
    val formatLabel = when {
        mime.contains("flac") || ext == "FLAC" -> "FLAC"
        mime.contains("wav") || mime.contains("x-wav") || ext == "WAV" -> "WAV"
        mime.contains("ogg") || mime.contains("opus") || ext == "OPUS" -> if (mime.contains("opus") || ext == "OPUS") "OPUS" else "OGG"
        mime.contains("mp4") || mime.contains("m4a") || mime.contains("aac") || ext == "M4A" || ext == "AAC" -> ext ?: "M4A"
        mime.contains("mpeg") || mime.contains("mp3") || ext == "MP3" -> "MP3"
        mime.contains("alac") || ext == "ALAC" -> "ALAC"
        mime.contains("webm") || ext == "WEBM" -> "WEBM"
        ext != null -> ext
        else -> null
    }
    if (!formatLabel.isNullOrBlank()) {
        parts += formatLabel
    }

    if (song.year in 1900..2100) {
        parts += song.year.toString()
    }

    if (song.sizeBytes >= 1024L * 1024L) {
        val mb = song.sizeBytes.toDouble() / (1024.0 * 1024.0)
        parts += String.format(Locale.US, "%.1f MB", mb)
    } else if (song.sizeBytes >= 1024L) {
        val kb = song.sizeBytes / 1024L
        parts += "$kb KB"
    }

    return if (parts.isEmpty()) null else parts.joinToString(" • ")
}

@Composable
internal fun TrackMetaBadgeChip(
    badgeText: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = containerColor,
        modifier = modifier.testTag("now_playing_track_badge")
    ) {
        Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
        )
    }
}

/**
 * Material 3 Expressive look selector grid so all player styles display in a
 * compact, symmetrical layout without excessive vertical height in menus.
 */
@Composable
internal fun ExpressiveLookSelectorGrid(
    selectedLook: NowPlayingLook,
    onSelect: (NowPlayingLook) -> Unit,
    testTagProvider: (NowPlayingLook) -> String,
    enabled: Boolean = true,
    columns: Int = if (NowPlayingLook.entries.size >= 7) 3 else 2,
    selectedContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    selectedContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    unselectedContainerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    unselectedContentColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val echoXHaptics = LocalEchoXHaptics.current
    val rows = remember(columns) { NowPlayingLook.entries.chunked(columns.coerceAtLeast(1)) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = if (enabled) 1f else 0.42f },
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        rows.forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                pair.forEach { look ->
                    val selected = look == selectedLook
                    val interactionSource = remember { MutableInteractionSource() }
                    val pressed by interactionSource.collectIsPressedAsState()
                    val containerColor by animateColorAsState(
                        targetValue = if (selected) selectedContainerColor else unselectedContainerColor,
                        animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion),
                        label = "lookGridBg"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) selectedContentColor else unselectedContentColor,
                        animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion),
                        label = "lookGridFg"
                    )
                    val corner by animateDpAsState(
                        targetValue = if (selected) 20.dp else if (pressed) 16.dp else 12.dp,
                        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
                        label = "lookGridCorner"
                    )
                    val scale by animateFloatAsState(
                        targetValue = if (pressed && enabled) 0.96f else 1f,
                        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
                        label = "lookGridScale"
                    )
                    val icon = when (look) {
                        NowPlayingLook.DEFAULT -> Icons.Rounded.MusicNote
                        NowPlayingLook.EXPRESSIVE -> Icons.Rounded.AutoAwesome
                        NowPlayingLook.EXPRESSIVE_PLUS -> Icons.Rounded.Style
                        NowPlayingLook.CARD_STYLE -> Icons.Rounded.ViewAgenda
                        NowPlayingLook.EXTERA -> Icons.Rounded.Waves
                        NowPlayingLook.EDITORIAL -> Icons.Rounded.AutoStories
                        NowPlayingLook.POSTER -> Icons.Rounded.CropPortrait
                        NowPlayingLook.SHIFT -> Icons.Rounded.PhoneIphone
                        NowPlayingLook.LIQUID_GLASS -> Icons.Rounded.WaterDrop
                    }
                    Surface(
                        shape = RoundedCornerShape(corner),
                        color = containerColor,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .clip(RoundedCornerShape(corner))
                            .semantics { role = Role.RadioButton }
                            .clickable(
                                enabled = enabled,
                                interactionSource = interactionSource,
                                indication = androidx.compose.material3.ripple(),
                                onClick = {
                                    echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                    onSelect(look)
                                }
                            )
                            .testTag(testTagProvider(look))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = if (pair.size >= 3) 4.dp else 8.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(if (pair.size >= 3) 14.dp else 16.dp)
                            )
                            Spacer(Modifier.width(if (pair.size >= 3) 4.dp else 6.dp))
                            Text(
                                text = look.label,
                                style = if (pair.size >= 3) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalSharedTransitionApi::class)
@Composable
internal fun CardStyleNowPlayingContent(
    song: SongEntity,
    playbackState: PlaybackUiState,
    favoriteSong: Boolean,
    lyricsState: LyricsUiState,
    palette: CardStylePalette,
    isDarkTheme: Boolean,
    liveArtScale: Float,
    onLiveArtScaleChange: (Float) -> Unit,
    onAlbumArtScaleCommit: (Float) -> Unit,
    controlsPlacement: NowPlayingControlsPlacement,
    controlsAlignment: NowPlayingControlsAlignment,
    buttonOrder: NowPlayingButtonOrder,
    controlsAlpha: Float,
    lyricsPlacement: NowPlayingLyricsPlacement,
    lyricsAlignment: NowPlayingControlsAlignment,
    artCornerRadiusDp: Float,
    showArtShadow: Boolean,
    titleAlignment: NowPlayingControlsAlignment,
    titleScale: Float,
    showAlbumName: Boolean,
    showTrackBadge: Boolean,
    showHeaderThemeToggle: Boolean,
    showLyricsPreview: Boolean,
    showBottomDock: Boolean,
    showSeekTimes: Boolean,
    seekBarStyle: NowPlayingSeekBarStyle,
    cardStyleFullWidthSeekBar: Boolean,
    cardCornerRadiusDp: Float,
    elementSpacingDp: Float,
    controlScale: Float,
    audioMenuActive: Boolean,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    onCollapse: () -> Unit,
    onToggleThemeMode: () -> Unit,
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
    playPauseArtZoom: Boolean = true,
    albumArtHorizontalAlign: Float = 0f,
    albumArtVerticalAlign: Float = 0f
) {
    val reducedMotion = rememberReducedMotion()
    val echoXHaptics = LocalEchoXHaptics.current
    val customBg = LocalCustomBackgroundConfig.current
    val useCustomBgInPlayer = customBg.isActive && customBg.applyToNowPlaying

    val safeCardRadius = cardCornerRadiusDp.coerceIn(8f, 32f).dp
    val safeSpacing = elementSpacingDp.coerceIn(4f, 22f).dp
    val safeAlpha = controlsAlpha.coerceIn(0.15f, 1.0f)
    val safeControlScale = controlScale.coerceIn(0.85f, 1.15f)
    val safeTitleScale = titleScale.coerceIn(0.85f, 1.25f)
    val normalizedArtScale = liveArtScale.coerceIn(0.55f, 1.50f)

    val cardBgAlpha = if (useCustomBgInPlayer) customBg.cardOpacity.coerceIn(0.45f, 0.92f) else 1f
    val cardSurface = palette.cardSurface.copy(alpha = cardBgAlpha)
    val playCardColor = palette.playCard.copy(alpha = safeAlpha)
    val skipCardColor = palette.skipCard.copy(alpha = safeAlpha)
    val borderStroke = if (useCustomBgInPlayer || safeAlpha < 0.85f) {
        BorderStroke(1.dp, palette.subtleBorder)
    } else null

    val animCardSurface by animateColorAsState(
        cardSurface,
        ExpressiveMotion.snappyTween(240, reducedMotion = reducedMotion),
        label = "csCardSurface"
    )
    val animOnCard by animateColorAsState(
        palette.onCard,
        ExpressiveMotion.snappyTween(240, reducedMotion = reducedMotion),
        label = "csOnCard"
    )
    val animOnCardMuted by animateColorAsState(
        palette.onCardMuted,
        ExpressiveMotion.snappyTween(240, reducedMotion = reducedMotion),
        label = "csOnCardMuted"
    )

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

    val titleHorizAlign = titleAlignment.toHorizontalAlignment()
    val titleTextAlign = when (titleAlignment) {
        NowPlayingControlsAlignment.LEFT -> TextAlign.Start
        NowPlayingControlsAlignment.CENTER -> TextAlign.Center
        NowPlayingControlsAlignment.RIGHT -> TextAlign.End
    }
    val trackBadge = remember(song.mimeType, song.displayName, song.year, song.sizeBytes, showTrackBadge) {
        if (showTrackBadge) formatTrackMetaBadge(song) else null
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("card_style_player")
    ) {
        val totalHeight = maxHeight
        val compactHeight = totalHeight < 560.dp
        val effectiveSpacing = if (compactHeight) (safeSpacing * 0.72f).coerceAtLeast(4.dp) else safeSpacing
        val topBtnSize = 48.dp
        val artCorner by animateDpAsState(
            targetValue = artCornerRadiusDp.coerceIn(0f, 48f).dp,
            animationSpec = ExpressiveMotion.snappySpatialSpec(reducedMotion),
            label = "cardStyleArtCorner"
        )
        val artPlayScale by animateFloatAsState(
            targetValue = if (!playPauseArtZoom || playbackState.isPlaying) 1f else 0.96f,
            animationSpec = ExpressiveMotion.snappySpatialSpec(reducedMotion),
            label = "cardStyleArtScale"
        )
        val scrollMod = if (totalHeight < 460.dp) Modifier.verticalScroll(rememberScrollState()) else Modifier

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .then(scrollMod)
                .padding(horizontal = 16.dp, vertical = if (compactHeight) 6.dp else 10.dp),
            verticalArrangement = Arrangement.spacedBy(effectiveSpacing)
        ) {
            // 1. Top Header Card Row: [Down] [NOW PLAYING] [Theme] [More]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(effectiveSpacing),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CardStyleIconButton(
                    icon = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Collapse player",
                    containerColor = animCardSurface,
                    contentColor = animOnCard,
                    cornerRadius = safeCardRadius.coerceAtMost(18.dp),
                    size = topBtnSize,
                    border = borderStroke,
                    onClick = onCollapse,
                    modifier = Modifier.testTag("now_playing_collapse")
                )

                Surface(
                    shape = RoundedCornerShape(safeCardRadius.coerceAtMost(18.dp)),
                    color = animCardSurface,
                    border = borderStroke,
                    modifier = Modifier
                        .weight(1f)
                        .height(topBtnSize)
                        .testTag("card_style_header_pill")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "NOW PLAYING",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 1.6.sp,
                            color = animOnCard,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                    }
                }

                if (showHeaderThemeToggle) {
                    CardStyleIconButton(
                        icon = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = if (isDarkTheme) "Switch to light theme" else "Switch to dark theme",
                        containerColor = animCardSurface,
                        contentColor = animOnCard,
                        cornerRadius = safeCardRadius.coerceAtMost(18.dp),
                        size = topBtnSize,
                        border = borderStroke,
                        onClick = {
                            echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onToggleThemeMode()
                        },
                        modifier = Modifier.testTag("card_style_theme_toggle")
                    )
                }

                Box {
                    CardStyleIconButton(
                        icon = Icons.Rounded.MoreVert,
                        contentDescription = "Audio controls",
                        containerColor = if (audioMenuActive) palette.activeChipCard else animCardSurface,
                        contentColor = if (audioMenuActive) palette.onActiveChipCard else animOnCard,
                        cornerRadius = safeCardRadius.coerceAtMost(18.dp),
                        size = topBtnSize,
                        border = borderStroke,
                        onClick = onOpenMoreMenu,
                        modifier = Modifier.testTag("now_playing_more_button")
                    )
                    moreDropdownContent()
                }
            }

            // 2. Hero Rounded Album Artwork Card (supports pinch-resize and swipe-to-skip)
            val artSwipeState = rememberHorizontalSwipeSkipState()
            val artModifier = if (totalHeight >= 460.dp) {
                Modifier.weight(1f).fillMaxWidth()
            } else {
                Modifier.height(170.dp).fillMaxWidth()
            }
            Box(
                modifier = artModifier
                    .horizontalSwipeToSkip(
                        state = artSwipeState,
                        reducedMotion = reducedMotion,
                        onSkipNext = onSkipNext,
                        onSkipPrevious = onSkipPrevious
                    ),
                contentAlignment = Alignment.Center
            ) {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    val safeHAlign = albumArtHorizontalAlign.coerceIn(-1f, 1f)
                    val safeVAlign = albumArtVerticalAlign.coerceIn(-1f, 1f)
                    val minArtW = 64.dp.coerceAtMost(maxWidth)
                    val minArtH = 64.dp.coerceAtMost(maxHeight)
                    val desiredFraction = if (normalizedArtScale <= 1.0f) {
                        (0.50f + 0.385f * normalizedArtScale).coerceAtLeast(0.55f)
                    } else {
                        0.885f * normalizedArtScale
                    }
                    val layoutFraction = desiredFraction.coerceIn(0.55f, 1.0f)
                    val targetOverflowZoom = (desiredFraction / layoutFraction).coerceIn(1f, 1.50f)
                    val targetArtW = (maxWidth * layoutFraction).coerceIn(
                        minArtW,
                        maxWidth.coerceAtLeast(minArtW)
                    )
                    val targetArtH = (maxHeight * layoutFraction).coerceIn(
                        minArtH,
                        maxHeight.coerceAtLeast(minArtH)
                    )
                    val animArtW by animateDpAsState(targetArtW, ExpressiveMotion.snappySpatialSpec(reducedMotion), label = "csArtW")
                    val animArtH by animateDpAsState(targetArtH, ExpressiveMotion.snappySpatialSpec(reducedMotion), label = "csArtH")
                    val animOverflowZoom by animateFloatAsState(targetOverflowZoom, ExpressiveMotion.snappySpatialSpec(reducedMotion), label = "csArtOverflow")
                    val maxShiftX = maxOf(((maxWidth - animArtW) / 2f).coerceAtLeast(0.dp), maxWidth * 0.16f)
                    val maxShiftY = maxOf(((maxHeight - animArtH) / 2f).coerceAtLeast(0.dp), 40.dp)

                    Box(
                        modifier = Modifier
                            .width(animArtW)
                            .height(animArtH)
                            .graphicsLayer {
                                translationX = maxShiftX.toPx() * safeHAlign
                                translationY = maxShiftY.toPx() * safeVAlign
                            }
                            .then(artworkSharedModifier)
                            .pinchToResizeArtwork(
                                currentScale = { liveArtScale },
                                onScaleChange = onLiveArtScaleChange,
                                onScaleCommit = onAlbumArtScaleCommit
                            )
                            .testTag("card_style_artwork"),
                        contentAlignment = Alignment.Center
                    ) {
                        val artShape = RoundedCornerShape(artCorner)
                        Surface(
                            shape = artShape,
                            color = animCardSurface,
                            shadowElevation = if (!showArtShadow) 0.dp else if (playbackState.isPlaying) 14.dp else 6.dp,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val swipePx = artSwipeState.offsetX.value
                                    val progress = artSwipeState.progress
                                    translationX = swipePx * 0.85f
                                    rotationZ = (swipePx / artSwipeState.maxOffsetPx).coerceIn(-1f, 1f) * 3.0f
                                    scaleX = artPlayScale * animOverflowZoom * (1f - progress * 0.04f)
                                    scaleY = artPlayScale * animOverflowZoom * (1f - progress * 0.04f)
                                }
                                .then(
                                    if (showArtShadow && artCorner > 0.dp) {
                                        Modifier.shadow(elevation = if (palette.isDark) 6.dp else 10.dp, shape = artShape)
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {
                            AlbumArtwork(
                                artUri = song.effectiveArtUri,
                                contentDescription = "Album cover for ${song.title}",
                                shape = artShape,
                                iconSize = 68.dp,
                                decodeSizePx = 960,
                                allowAnimation = true,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                NowPlayingSwipePreviewPill(
                    state = artSwipeState,
                    playbackState = playbackState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(3f)
                )
            }

            // 3. Title & Artist Card (+ optional album name and real metadata badge)
            Surface(
                shape = RoundedCornerShape(safeCardRadius),
                color = animCardSurface,
                border = borderStroke,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        translationX = artSwipeState.offsetX.value * 0.48f
                    }
                    .testTag("card_style_title_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = if (compactHeight) 10.dp else 14.dp),
                    horizontalAlignment = titleHorizAlign
                ) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = ((if (compactHeight) 20f else 23f) * safeTitleScale).sp,
                            lineHeight = ((if (compactHeight) 24f else 28f) * safeTitleScale).sp
                        ),
                        fontWeight = FontWeight.Bold,
                        color = animOnCard,
                        textAlign = titleTextAlign,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_style_title")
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
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = (14.5f * (0.92f + (safeTitleScale - 1f) * 0.4f)).sp
                            ),
                            color = animOnCardMuted,
                            textAlign = titleTextAlign,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (!trackBadge.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        TrackMetaBadgeChip(
                            badgeText = trackBadge,
                            containerColor = palette.activeChipCard,
                            contentColor = palette.onActiveChipCard
                        )
                    }
                }
            }

            // 4. Customizable ordered blocks: Chunky Progress Bar Card, Lyrics Preview Card, Transport Cards
            val seekBarBlock: @Composable () -> Unit = {
                if (cardStyleFullWidthSeekBar) {
                    CardStyleProgressBarCard(
                        playbackState = playbackState,
                        fillColor = palette.progressFill,
                        trackColor = animCardSurface,
                        onFillTextColor = palette.onProgressFill,
                        onTrackTextColor = palette.onProgressTrack,
                        cornerRadius = safeCardRadius,
                        showSeekTimes = showSeekTimes,
                        showRemainingTime = showRemainingTime,
                        height = if (compactHeight) 48.dp else 54.dp,
                        border = borderStroke,
                        onScrubStateChange = onScrubStateChange,
                        onSeekTo = onSeekTo,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(safeCardRadius),
                        color = animCardSurface,
                        border = borderStroke,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        NowPlayingSeekSection(
                            playbackState = playbackState,
                            activeColor = palette.playCard,
                            inactiveColor = animOnCardMuted.copy(alpha = 0.28f),
                            timeTextColor = animOnCardMuted,
                            timeTextStyle = MaterialTheme.typography.labelMedium,
                            seekBarStyle = seekBarStyle,
                            showSeekTimes = showSeekTimes,
                            showRemainingTime = showRemainingTime,
                            onScrubStateChange = onScrubStateChange,
                            onSeekTo = onSeekTo,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            val lyricsPreviewBlock: @Composable () -> Unit = {
                val hasMatchingLyrics = hasMatchingLyricsForSong(
                    lyricsContent = lyricsState.lyricsContent,
                    queryTitle = lyricsState.queryTitle,
                    songTitle = song.title,
                    lyricsSongId = lyricsState.songId,
                    songId = song.id
                )
                if (hasMatchingLyrics || lyricsPlacement != NowPlayingLyricsPlacement.BELOW_SEEK_BAR) {
                    LiveLyricPreviewBox(
                        lyricsState = lyricsState,
                        songTitle = song.title,
                        playbackState = playbackState,
                        accentColor = if (palette.isDark) palette.onActiveChipCard else palette.onPlayCard,
                        containerColor = animCardSurface,
                        alignment = lyricsAlignment,
                        textScale = lyricsTextScale,
                        onClick = onOpenLyrics,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_style_lyrics_preview")
                    )
                }
            }

            val transportBlock: @Composable () -> Unit = {
                val slots = remember(buttonOrder) { orderedTransportSlots(buttonOrder) }
                val cardHeight = ((if (compactHeight) 62.dp else 72.dp) * safeControlScale).coerceIn(54.dp, 88.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_style_transport_row"),
                    horizontalArrangement = Arrangement.spacedBy(effectiveSpacing, controlsAlignment.toHorizontalAlignment()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    slots.forEach { slot ->
                        when (slot) {
                            TransportSlot.PREVIOUS -> {
                                CardStyleTransportButton(
                                    icon = Icons.Rounded.SkipPrevious,
                                    contentDescription = "Previous track",
                                    containerColor = skipCardColor,
                                    contentColor = palette.onSkipCard,
                                    cornerRadius = safeCardRadius,
                                    height = cardHeight,
                                    border = borderStroke,
                                    onClick = onSkipPrevious,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("now_playing_previous")
                                )
                            }
                            TransportSlot.PLAY_PAUSE -> {
                                CardStylePlayPauseCard(
                                    isPlaying = playbackState.isPlaying,
                                    containerColor = playCardColor,
                                    contentColor = palette.onPlayCard,
                                    cornerRadius = safeCardRadius,
                                    buttonShape = playButtonShape,
                                    height = cardHeight,
                                    border = borderStroke,
                                    reducedMotion = reducedMotion,
                                    onClick = onTogglePlayPause,
                                    modifier = Modifier
                                        .weight(1.45f)
                                        .testTag("now_playing_play_pause")
                                )
                            }
                            TransportSlot.NEXT -> {
                                CardStyleTransportButton(
                                    icon = Icons.Rounded.SkipNext,
                                    contentDescription = "Next track",
                                    containerColor = skipCardColor,
                                    contentColor = palette.onSkipCard,
                                    cornerRadius = safeCardRadius,
                                    height = cardHeight,
                                    border = borderStroke,
                                    onClick = onSkipNext,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("now_playing_next")
                                )
                            }
                        }
                    }
                }
            }

            val blockOrder = remember(controlsPlacement, lyricsPlacement) {
                orderedNowPlayingBlocks(controlsPlacement, lyricsPlacement)
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(effectiveSpacing)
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

            // 5. Bottom 5-Card Action Dock: [Heart] [Shuffle] [Repeat] [Lyrics] [QUEUE]
            if (showBottomDock) {
                val dockBtnHeight = 48.dp
                val dockCorner = safeCardRadius.coerceAtMost(18.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("now_playing_bottom_dock"),
                    horizontalArrangement = Arrangement.spacedBy((effectiveSpacing * 0.72f).coerceAtLeast(5.dp)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showFavoriteButton) {
                        CardStyleIconButton(
                            icon = if (favoriteSong) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (favoriteSong) "Remove favorite" else "Favorite",
                            containerColor = if (favoriteSong) palette.activeChipCard else animCardSurface,
                            contentColor = if (favoriteSong) palette.onActiveChipCard else animOnCard,
                            cornerRadius = dockCorner,
                            size = dockBtnHeight,
                            border = borderStroke,
                            onClick = onToggleFavorite,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("now_playing_favorite")
                        )
                    }
                    if (showSecondaryControls) {
                        CardStyleIconButton(
                            icon = Icons.Rounded.Shuffle,
                            contentDescription = "Shuffle",
                            containerColor = if (playbackState.shuffleEnabled) palette.activeChipCard else animCardSurface,
                            contentColor = if (playbackState.shuffleEnabled) palette.onActiveChipCard else animOnCard,
                            cornerRadius = dockCorner,
                            size = dockBtnHeight,
                            border = borderStroke,
                            onClick = onToggleShuffle,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("now_playing_shuffle")
                        )
                        CardStyleIconButton(
                            icon = if (playbackState.repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                            contentDescription = "Repeat mode",
                            containerColor = if (playbackState.repeatMode != RepeatMode.OFF) palette.activeChipCard else animCardSurface,
                            contentColor = if (playbackState.repeatMode != RepeatMode.OFF) palette.onActiveChipCard else animOnCard,
                            cornerRadius = dockCorner,
                            size = dockBtnHeight,
                            border = borderStroke,
                            onClick = onCycleRepeat,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("now_playing_repeat")
                        )
                    }
                    CardStyleIconButton(
                        icon = Icons.Rounded.Lyrics,
                        contentDescription = "Open lyrics",
                        containerColor = animCardSurface,
                        contentColor = animOnCard,
                        cornerRadius = dockCorner,
                        size = dockBtnHeight,
                        border = borderStroke,
                        onClick = onOpenLyrics,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("now_playing_lyrics_button")
                    )
                    CardStyleQueuePillButton(
                        containerColor = animCardSurface,
                        contentColor = animOnCard,
                        cornerRadius = dockCorner,
                        height = dockBtnHeight,
                        border = borderStroke,
                        onClick = onOpenQueue,
                        modifier = Modifier
                            .weight(1.9f)
                            .testTag("now_playing_queue_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun CardStyleProgressBarCard(
    playbackState: PlaybackUiState,
    fillColor: Color,
    trackColor: Color,
    onFillTextColor: Color,
    onTrackTextColor: Color,
    cornerRadius: Dp,
    showSeekTimes: Boolean,
    height: Dp,
    border: BorderStroke?,
    onScrubStateChange: (Boolean) -> Unit,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier,
    showRemainingTime: Boolean = false
) {
    val liveProgress = rememberLivePlaybackProgress(playbackState)
    val echoXHaptics = LocalEchoXHaptics.current
    val duration = liveProgress.durationMs.coerceAtLeast(1L)
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    var widthPx by remember { mutableFloatStateOf(1f) }

    val targetFraction = if (isDragging) {
        dragFraction
    } else {
        (liveProgress.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    }
    val displayedMs = if (isDragging) (dragFraction * duration).toLong() else liveProgress.positionMs
    val shape = RoundedCornerShape(cornerRadius)

    Surface(
        shape = shape,
        color = trackColor,
        border = border,
        modifier = modifier
            .height(height)
            .clip(shape)
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(duration) {
                detectTapGestures { offset ->
                    val f = (offset.x / widthPx).coerceIn(0f, 1f)
                    echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                    onSeekTo((f * duration).toLong())
                }
            }
            .pointerInput(duration) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        dragFraction = (offset.x / widthPx).coerceIn(0f, 1f)
                        onScrubStateChange(true)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        dragFraction = (change.position.x / widthPx).coerceIn(0f, 1f)
                    },
                    onDragEnd = {
                        isDragging = false
                        onScrubStateChange(false)
                        onSeekTo((dragFraction * duration).toLong())
                    },
                    onDragCancel = {
                        isDragging = false
                        onScrubStateChange(false)
                    }
                )
            }
            .semantics { contentDescription = "Playback progress bar" }
            .testTag("card_style_progress_bar")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = targetFraction.coerceIn(0f, 1f))
                    .background(fillColor)
            )
            if (showSeekTimes) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatDuration(displayedMs),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                        color = if (targetFraction > 0.14f) onFillTextColor else onTrackTextColor,
                        maxLines = 1
                    )
                    Text(
                        text = if (showRemainingTime) {
                            formatRemainingDuration(displayedMs, duration)
                        } else {
                            formatDuration(duration)
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                        color = if (targetFraction > 0.88f) onFillTextColor else onTrackTextColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun CardStyleIconButton(
    icon: ImageVector,
    contentDescription: String,
    containerColor: Color,
    contentColor: Color,
    cornerRadius: Dp,
    size: Dp,
    border: BorderStroke?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "csIconBtnScale"
    )
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        shape = shape,
        color = containerColor,
        border = border,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(size)
            .widthIn(min = size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun CardStyleTransportButton(
    icon: ImageVector,
    contentDescription: String,
    containerColor: Color,
    contentColor: Color,
    cornerRadius: Dp,
    height: Dp,
    border: BorderStroke?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "csTransportScale"
    )
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        shape = shape,
        color = containerColor,
        border = border,
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun CardStylePlayPauseCard(
    isPlaying: Boolean,
    containerColor: Color,
    contentColor: Color,
    cornerRadius: Dp,
    height: Dp,
    border: BorderStroke?,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonShape: NowPlayingPlayButtonShape = NowPlayingPlayButtonShape.ROUNDED
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "csPlayScale"
    )
    val shape = when (buttonShape) {
        NowPlayingPlayButtonShape.CIRCLE -> RoundedCornerShape(height / 2f)
        NowPlayingPlayButtonShape.ROUNDED -> RoundedCornerShape(cornerRadius)
        NowPlayingPlayButtonShape.PILL -> CircleShape
    }
    Surface(
        shape = shape,
        color = containerColor,
        border = border,
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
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
                targetState = isPlaying,
                transitionSpec = {
                    (scaleIn(
                        initialScale = 0.80f,
                        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion)
                    ) + fadeIn(ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion))) togetherWith
                        (scaleOut(
                            targetScale = 0.80f,
                            animationSpec = ExpressiveMotion.snappyTween(100, reducedMotion = reducedMotion)
                        ) + fadeOut(ExpressiveMotion.snappyTween(100, reducedMotion = reducedMotion)))
                },
                label = "csPlayPauseIcon"
            ) { playing ->
                Icon(
                    imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (playing) "Pause" else "Play",
                    tint = contentColor,
                    modifier = Modifier.size(34.dp)
                )
            }
        }
    }
}

@Composable
private fun CardStyleQueuePillButton(
    containerColor: Color,
    contentColor: Color,
    cornerRadius: Dp,
    height: Dp,
    border: BorderStroke?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "csQueueScale"
    )
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        shape = shape,
        color = containerColor,
        border = border,
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                contentDescription = "Up next queue",
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "QUEUE",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
