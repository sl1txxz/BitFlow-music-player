package com.example.ui.screens

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.local.SongEntity
import com.example.data.model.RepeatMode
import com.example.player.PlaybackProgress
import com.example.player.PlaybackUiState
import com.example.ui.LyricsUiState
import com.example.ui.components.AlbumArtwork
import com.example.ui.glass.GlassPressPhysics
import com.example.ui.glass.LiquidGlassAppearance
import com.example.ui.glass.LiquidGlassBackdropHost
import com.example.ui.glass.LiquidGlassSegmentedStrip
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.glass.LiquidGlassVariant
import com.example.ui.glass.LocalLiquidGlassAppearance
import com.example.ui.glass.buildLiquidGlassAppearance
import com.example.ui.theme.AlbumArtPalette
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.LocalPlaybackProgress
import com.example.ui.theme.rememberReducedMotion
import java.util.Locale

private val LIQUID_SPEED_PRESETS = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

/**
 * Full-bleed Liquid Glass Now Playing player matching the reference video (00:00–00:07):
 * - Full-bleed album art rendered inside a live [LiquidGlassBackdropHost] so every floating
 *   glass button refracts and blurs the actual cover art underneath.
 * - Center Play/Pause morphs between a compact dark smoked rounded square (while playing) and
 *   a wide bright pastel frosted pill (when paused).
 * - Flanking Skip Previous / Next pills morph into tall rounded squircles on press.
 * - Circular top glass `↓` and `⋮` buttons + inline lyrics & speed segmented strip drawer.
 */
@Composable
fun LiquidGlassNowPlayingContent(
    song: SongEntity,
    playbackState: PlaybackUiState,
    favoriteSong: Boolean,
    lyricsState: LyricsUiState,
    albumArtPalette: AlbumArtPalette?,
    showArtistName: Boolean,
    showFavoriteButton: Boolean,
    showSeekTimes: Boolean,
    showRemainingTime: Boolean,
    showLyricsPreview: Boolean,
    showSecondaryControls: Boolean,
    playPauseArtZoom: Boolean,
    lyricsTextScale: Float,
    lyricsOffsetMs: Long,
    lyricsRomanizationEnabled: Boolean,
    onCollapse: () -> Unit,
    onPrepareLyrics: () -> Unit,
    onOpenFullLyricsEditor: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenMoreMenu: () -> Unit,
    moreDropdownContent: @Composable BoxScope.() -> Unit,
    onScrubStateChange: (Boolean) -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSkipPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val baseAppearance = LocalLiquidGlassAppearance.current
    val reducedMotion = rememberReducedMotion()
    val echoXHaptics = LocalEchoXHaptics.current
    val scheme = MaterialTheme.colorScheme

    // Ensure full-bleed Liquid Glass Now Playing always uses vibrant dual-contrast optical glass
    // even if the user only picked NowPlayingLook.LIQUID_GLASS while global mode is off.
    val effectiveAppearance: LiquidGlassAppearance = remember(baseAppearance, albumArtPalette, scheme) {
        buildLiquidGlassAppearance(
            enabled = true,
            isDark = true,
            blurRadiusDp = baseAppearance.effectiveBlurDp,
            refractionStrength = baseAppearance.effectiveRefraction,
            glassOpacity = baseAppearance.effectiveOpacity,
            rimIntensity = baseAppearance.effectiveRim,
            springPhysicsEnabled = baseAppearance.springPhysicsEnabled,
            colorScheme = scheme,
            albumArtPalette = albumArtPalette
        )
    }

    val progressFlow = LocalPlaybackProgress.current
    val liveProgress = if (progressFlow != null) {
        progressFlow.collectAsStateWithLifecycle(initialValue = PlaybackProgress()).value
    } else {
        PlaybackProgress(playbackState.positionMs, playbackState.durationMs)
    }
    val durationMs = liveProgress.durationMs.coerceAtLeast(song.durationMs).coerceAtLeast(1L)
    val rawPosMs = liveProgress.positionMs.coerceIn(0L, durationMs)

    var isScrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember { mutableFloatStateOf(0f) }
    val activeFraction = if (isScrubbing) scrubFraction else (rawPosMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    val displayedPosMs = if (isScrubbing) (scrubFraction * durationMs).toLong() else rawPosMs

    var showSpeedStrip by remember { mutableStateOf(false) }

    LaunchedEffect(song.id) {
        onPrepareLyrics()
    }

    val artScale by animateFloatAsState(
        targetValue = if (playPauseArtZoom && playbackState.isPlaying) 1.05f else 1.0f,
        animationSpec = GlassPressPhysics.morphSpring(effectiveAppearance.springPhysicsEnabled, reducedMotion),
        label = "liquidPlayerArtZoom"
    )

    CompositionLocalProvider(LocalLiquidGlassAppearance provides effectiveAppearance) {
        LiquidGlassBackdropHost(
            modifier = modifier
                .fillMaxSize()
                .testTag("liquid_glass_now_playing_root"),
            enabled = true,
            backdrop = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0A0C12))
                ) {
                    val artUri = song.effectiveArtUri
                    if (!artUri.isNullOrBlank()) {
                        AsyncImage(
                            model = remember(context, artUri) {
                                ImageRequest.Builder(context)
                                    .data(artUri)
                                    .crossfade(350)
                                    .build()
                            },
                            contentDescription = "Full bleed album art",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = artScale
                                    scaleY = artScale
                                }
                        )
                    } else {
                        AlbumArtwork(
                            artUri = null,
                            contentDescription = song.title,
                            shape = RoundedCornerShape(0.dp),
                            iconSize = 64.dp,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Gentle legibility gradient at top & bottom without hiding vibrant mid artwork
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color.Black.copy(alpha = 0.32f),
                                    0.35f to Color.Black.copy(alpha = 0.08f),
                                    0.65f to Color.Black.copy(alpha = 0.22f),
                                    1.0f to Color.Black.copy(alpha = 0.72f)
                                )
                            )
                    )
                }
            },
            recordedContent = {
                // Scrimless spacer ensures BackdropHost captures artwork cleanly at full frame
                Box(modifier = Modifier.fillMaxSize())
            },
            overlayContent = {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top floating circular glass controls matching video 00:00-00:07
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassSurface(
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("now_playing_collapse_button"),
                            variant = LiquidGlassVariant.PASTEL_PILL,
                            cornerRadius = 24.dp,
                            onClick = {
                                echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                onCollapse()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Collapse player",
                                tint = effectiveAppearance.onPastelInk,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        // Subtle center smoked pill showing playback speed / format when non-default
                        if (playbackState.playbackSpeed != 1.0f) {
                            LiquidGlassSurface(
                                modifier = Modifier.height(36.dp),
                                variant = LiquidGlassVariant.SMOKED,
                                cornerRadius = 18.dp,
                                onClick = { showSpeedStrip = !showSpeedStrip }
                            ) {
                                Text(
                                    text = String.format(Locale.US, "%.2fx", playbackState.playbackSpeed),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                )
                            }
                        } else {
                            Spacer(Modifier.width(1.dp))
                        }

                        Box(contentAlignment = Alignment.Center) {
                            LiquidGlassSurface(
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("now_playing_more_button"),
                                variant = LiquidGlassVariant.PASTEL_PILL,
                                cornerRadius = 24.dp,
                                onClick = {
                                    echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                    onOpenMoreMenu()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = "Player options",
                                    tint = effectiveAppearance.onPastelInk,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            moreDropdownContent()
                        }
                    }

                    // Middle Morphing Hero Transport Controls (video 00:00–00:07)
                    LiquidGlassHeroTransportCluster(
                        isPlaying = playbackState.isPlaying,
                        onTogglePlayPause = onTogglePlayPause,
                        onSkipPrevious = onSkipPrevious,
                        onSkipNext = onSkipNext
                    )

                    // Bottom Metadata, Synced Lyrics Peek, Glass Seek Bar & Action Capsule
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Synced / cached lyrics peek inside a smoked glass card
                        if (showLyricsPreview && lyricsState.lyricsContent != null) {
                            val syncedLines = lyricsState.lyricsContent.syncedLines
                            val adjustedPos = (displayedPosMs + lyricsOffsetMs).coerceAtLeast(0L)
                            val activeLine = if (syncedLines.isNotEmpty()) {
                                val idx = syncedLines.indexOfLast { it.timeMs <= adjustedPos }.coerceAtLeast(0)
                                syncedLines.getOrNull(idx)?.text
                            } else {
                                lyricsState.lyricsContent.plainLyrics
                                    ?.lineSequence()
                                    ?.firstOrNull { it.isNotBlank() }
                            }
                            if (!activeLine.isNullOrBlank()) {
                                LiquidGlassSurface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("liquid_glass_lyrics_peek"),
                                    variant = LiquidGlassVariant.SMOKED,
                                    cornerRadius = 20.dp,
                                    onClick = onOpenFullLyricsEditor
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lyrics,
                                            contentDescription = null,
                                            tint = effectiveAppearance.pastelPillSurface,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = activeLine.trim(),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontSize = MaterialTheme.typography.bodyMedium.fontSize * lyricsTextScale.coerceIn(0.85f, 1.35f)
                                            ),
                                            color = Color.White,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        // Optional expandable speed segmented strip matching video 00:26-00:30
                        AnimatedVisibility(
                            visible = showSpeedStrip,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            val nearestPreset = LIQUID_SPEED_PRESETS.minByOrNull { kotlin.math.abs(it - playbackState.playbackSpeed) } ?: 1.0f
                            LiquidGlassSegmentedStrip(
                                items = LIQUID_SPEED_PRESETS,
                                selectedItem = nearestPreset,
                                labelProvider = { s -> if (s == 1.0f) "1×" else "${s.toString().removeSuffix(".0")}×" },
                                onSelect = onSpeedChange,
                                sampleBackdrop = true,
                                testTagProvider = { s -> "liquid_speed_preset_${s.toString().replace('.', '_')}" }
                            )
                        }

                        // Track Title, Artist & Favorite Heart
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = song.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (showArtistName) {
                                    Text(
                                        text = song.artist,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.80f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (showFavoriteButton) {
                                LiquidGlassSurface(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("now_playing_favorite_button"),
                                    variant = if (favoriteSong) LiquidGlassVariant.PASTEL_PILL else LiquidGlassVariant.SMOKED,
                                    cornerRadius = 24.dp,
                                    onClick = {
                                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                        onToggleFavorite()
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (favoriteSong) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = if (favoriteSong) "Remove from favorites" else "Add to favorites",
                                        tint = if (favoriteSong) effectiveAppearance.onPastelInk else Color.White,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        }

                        // Refractive glass seek bar
                        LiquidGlassSeekBar(
                            fraction = activeFraction,
                            accentColor = effectiveAppearance.pastelPillSurface,
                            onScrubStart = { frac ->
                                isScrubbing = true
                                scrubFraction = frac
                                onScrubStateChange(true)
                            },
                            onScrubChange = { frac ->
                                scrubFraction = frac
                            },
                            onScrubEnd = { frac ->
                                val target = (frac * durationMs).toLong().coerceIn(0L, durationMs)
                                isScrubbing = false
                                onScrubStateChange(false)
                                onSeekTo(target)
                            }
                        )

                        if (showSeekTimes) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = formatLiquidPlayerTime(displayedPosMs),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.82f)
                                )
                                val trailingTime = if (showRemainingTime) {
                                    "-${formatLiquidPlayerTime((durationMs - displayedPosMs).coerceAtLeast(0L))}"
                                } else {
                                    formatLiquidPlayerTime(durationMs)
                                }
                                Text(
                                    text = trailingTime,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.82f)
                                )
                            }
                        }

                        // Bottom smoked glass secondary dock
                        if (showSecondaryControls) {
                            LiquidGlassSurface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                variant = LiquidGlassVariant.SMOKED,
                                cornerRadius = 27.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val shuffleTint = if (playbackState.shuffleEnabled) {
                                        effectiveAppearance.pastelPillSurface
                                    } else {
                                        Color.White.copy(alpha = 0.82f)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable {
                                                echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                                onToggleShuffle()
                                            }
                                            .testTag("now_playing_shuffle_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Shuffle, contentDescription = "Toggle shuffle", tint = shuffleTint, modifier = Modifier.size(21.dp))
                                    }

                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable {
                                                echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                                showSpeedStrip = !showSpeedStrip
                                            }
                                            .testTag("liquid_glass_speed_toggle"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Speed,
                                            contentDescription = "Playback speed presets",
                                            tint = if (showSpeedStrip || playbackState.playbackSpeed != 1.0f) {
                                                effectiveAppearance.pastelPillSurface
                                            } else Color.White.copy(alpha = 0.82f),
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable {
                                                echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                                onOpenFullLyricsEditor()
                                            }
                                            .testTag("now_playing_lyrics_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Lyrics, contentDescription = "Open lyrics", tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(21.dp))
                                    }

                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable {
                                                echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                                onOpenQueue()
                                            }
                                            .testTag("now_playing_queue_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = "Open queue", tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(21.dp))
                                    }

                                    val repeatIcon = if (playbackState.repeatMode == RepeatMode.ONE) {
                                        Icons.Rounded.RepeatOne
                                    } else {
                                        Icons.Rounded.Repeat
                                    }
                                    val repeatTint = if (playbackState.repeatMode != RepeatMode.OFF) {
                                        effectiveAppearance.pastelPillSurface
                                    } else {
                                        Color.White.copy(alpha = 0.82f)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable {
                                                echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                                onCycleRepeat()
                                            }
                                            .testTag("now_playing_repeat_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(repeatIcon, contentDescription = "Cycle repeat mode", tint = repeatTint, modifier = Modifier.size(21.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        )
    }
}

/**
 * Center hero transport cluster directly reproducing frames 00:00–00:07:
 * - Playing: compact dark smoked rounded square (`||`) flanked by two pastel capsules (`⏮`, `⏭`).
 * - Paused: center button widens smoothly into a bright pastel frosted pill (`▶`).
 * - Pressing Prev/Next morphs the flanking capsule into a tall rounded squircle.
 */
@Composable
private fun LiquidGlassHeroTransportCluster(
    isPlaying: Boolean,
    onTogglePlayPause: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit
) {
    val appearance = LocalLiquidGlassAppearance.current
    val reducedMotion = rememberReducedMotion()
    val echoXHaptics = LocalEchoXHaptics.current

    val prevInteraction = remember { MutableInteractionSource() }
    val prevPressed by prevInteraction.collectIsPressedAsState()
    val nextInteraction = remember { MutableInteractionSource() }
    val nextPressed by nextInteraction.collectIsPressedAsState()

    val centerWidth by animateDpAsState(
        targetValue = if (isPlaying) 104.dp else 138.dp,
        animationSpec = GlassPressPhysics.morphSpring(appearance.springPhysicsEnabled, reducedMotion),
        label = "heroPlayWidth"
    )
    val centerCorner by animateDpAsState(
        targetValue = if (isPlaying) 24.dp else 40.dp,
        animationSpec = GlassPressPhysics.morphSpring(appearance.springPhysicsEnabled, reducedMotion),
        label = "heroPlayCorner"
    )
    val centerInk by animateColorAsState(
        targetValue = if (isPlaying) appearance.onSmokedContent else appearance.onPastelInk,
        animationSpec = GlassPressPhysics.colorSpec(reducedMotion),
        label = "heroPlayInk"
    )

    val prevWidth by animateDpAsState(
        targetValue = if (prevPressed) 70.dp else 62.dp,
        animationSpec = GlassPressPhysics.morphSpring(appearance.springPhysicsEnabled, reducedMotion),
        label = "heroPrevW"
    )
    val prevHeight by animateDpAsState(
        targetValue = if (prevPressed) 84.dp else 78.dp,
        animationSpec = GlassPressPhysics.morphSpring(appearance.springPhysicsEnabled, reducedMotion),
        label = "heroPrevH"
    )
    val prevCorner by animateDpAsState(
        targetValue = if (prevPressed) 20.dp else 31.dp,
        animationSpec = GlassPressPhysics.morphSpring(appearance.springPhysicsEnabled, reducedMotion),
        label = "heroPrevCorner"
    )

    val nextWidth by animateDpAsState(
        targetValue = if (nextPressed) 70.dp else 62.dp,
        animationSpec = GlassPressPhysics.morphSpring(appearance.springPhysicsEnabled, reducedMotion),
        label = "heroNextW"
    )
    val nextHeight by animateDpAsState(
        targetValue = if (nextPressed) 84.dp else 78.dp,
        animationSpec = GlassPressPhysics.morphSpring(appearance.springPhysicsEnabled, reducedMotion),
        label = "heroNextH"
    )
    val nextCorner by animateDpAsState(
        targetValue = if (nextPressed) 20.dp else 31.dp,
        animationSpec = GlassPressPhysics.morphSpring(appearance.springPhysicsEnabled, reducedMotion),
        label = "heroNextCorner"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
        modifier = Modifier.padding(vertical = 12.dp)
    ) {
        // Flanking Skip Previous capsule -> tall squircle on press
        LiquidGlassSurface(
            modifier = Modifier
                .size(width = prevWidth, height = prevHeight)
                .minimumInteractiveComponentSize()
                .clickable(
                    interactionSource = prevInteraction,
                    indication = null,
                    role = Role.Button,
                    onClick = {
                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                        onSkipPrevious()
                    }
                )
                .testTag("now_playing_prev_button"),
            variant = LiquidGlassVariant.PASTEL_PILL,
            cornerRadius = prevCorner
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipPrevious,
                contentDescription = "Previous track",
                tint = appearance.onPastelInk,
                modifier = Modifier.size(30.dp)
            )
        }

        // Morphing Center Play / Pause Glass Pill (Dark Smoked Square -> Bright Pastel Capsule)
        LiquidGlassSurface(
            modifier = Modifier
                .size(width = centerWidth, height = 78.dp)
                .testTag("now_playing_play_pause_button"),
            variant = if (isPlaying) LiquidGlassVariant.SMOKED else LiquidGlassVariant.PASTEL_PILL,
            cornerRadius = centerCorner,
            onClick = {
                echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                onTogglePlayPause()
            }
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                tint = centerInk,
                modifier = Modifier.size(38.dp)
            )
        }

        // Flanking Skip Next capsule -> tall squircle on press
        LiquidGlassSurface(
            modifier = Modifier
                .size(width = nextWidth, height = nextHeight)
                .minimumInteractiveComponentSize()
                .clickable(
                    interactionSource = nextInteraction,
                    indication = null,
                    role = Role.Button,
                    onClick = {
                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                        onSkipNext()
                    }
                )
                .testTag("now_playing_next_button"),
            variant = LiquidGlassVariant.PASTEL_PILL,
            cornerRadius = nextCorner
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = "Next track",
                tint = appearance.onPastelInk,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun LiquidGlassSeekBar(
    fraction: Float,
    accentColor: Color,
    onScrubStart: (Float) -> Unit,
    onScrubChange: (Float) -> Unit,
    onScrubEnd: (Float) -> Unit
) {
    var currentFrac by remember { mutableFloatStateOf(fraction) }
    var dragging by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val frac = (offset.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                    onScrubStart(frac)
                    onScrubEnd(frac)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        dragging = true
                        currentFrac = (offset.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                        onScrubStart(currentFrac)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        currentFrac = (change.position.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                        onScrubChange(currentFrac)
                    },
                    onDragEnd = {
                        dragging = false
                        onScrubEnd(currentFrac)
                    },
                    onDragCancel = {
                        dragging = false
                        onScrubEnd(currentFrac)
                    }
                )
            }
            .testTag("now_playing_seek_bar"),
        contentAlignment = Alignment.Center
    ) {
        val displayFrac = if (dragging) currentFrac else fraction
        val trackHeight by animateDpAsState(if (dragging) 10.dp else 6.dp, label = "glassSeekH")
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
        ) {
            val r = size.height / 2f
            drawRoundRect(
                color = Color.White.copy(alpha = 0.24f),
                topLeft = Offset.Zero,
                size = size,
                cornerRadius = CornerRadius(r, r)
            )
            val activeW = (size.width * displayFrac.coerceIn(0f, 1f)).coerceAtLeast(size.height)
            drawRoundRect(
                color = accentColor,
                topLeft = Offset.Zero,
                size = Size(activeW.coerceAtMost(size.width), size.height),
                cornerRadius = CornerRadius(r, r)
            )
        }
    }
}

private fun formatLiquidPlayerTime(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return String.format(Locale.US, "%d:%02d", mins, secs)
}
