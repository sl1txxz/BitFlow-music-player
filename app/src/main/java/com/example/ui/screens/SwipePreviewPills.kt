package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SongEntity
import com.example.data.model.RepeatMode
import com.example.player.PlaybackUiState
import com.example.ui.components.AlbumArtwork
import com.example.ui.theme.ExpressiveMotion
import kotlinx.coroutines.delay

private val PreviewPillBg = Color(0xFFFDFDFD)
private val PreviewPillFg = Color(0xFF1A1A1A)
private val PreviewPillSubtle = Color(0xFF6B6B6B)
private val PreviewThumbPlaceholderBg = Color(0xFFE5E5E5)

internal data class SwipePreviewTarget(
    val isRestart: Boolean,
    val isPrevious: Boolean,
    val label: String,
    val title: String,
    val artUri: String?
)

internal fun resolveSwipePreviewTarget(
    playbackState: PlaybackUiState,
    positionMs: Long,
    isSwipingPrevious: Boolean,
    isSwipingNext: Boolean,
    forNowPlaying: Boolean
): SwipePreviewTarget? {
    val queue = playbackState.queue
    val current = playbackState.currentSong
    val currentIndex = playbackState.currentIndex.takeIf { it in queue.indices }
        ?: current?.let { c -> queue.indexOfFirst { it.id == c.id } }?.takeIf { it >= 0 }
        ?: -1

    if (isSwipingPrevious) {
        val prevSong = resolveAdjacentQueueSong(
            queue = queue,
            currentIndex = currentIndex,
            forward = false,
            repeatMode = playbackState.repeatMode
        )
        val shouldRestart = positionMs > 3000L || prevSong == null
        return if (shouldRestart) {
            SwipePreviewTarget(
                isRestart = true,
                isPrevious = false,
                label = "RESTART",
                title = if (forNowPlaying) "Restart track" else "Restart",
                artUri = current?.effectiveArtUri
            )
        } else {
            SwipePreviewTarget(
                isRestart = false,
                isPrevious = true,
                label = "PREVIOUS",
                title = prevSong.title,
                artUri = prevSong.effectiveArtUri
            )
        }
    }

    if (isSwipingNext) {
        val nextSong = resolveAdjacentQueueSong(
            queue = queue,
            currentIndex = currentIndex,
            forward = true,
            repeatMode = playbackState.repeatMode
        )
        return SwipePreviewTarget(
            isRestart = false,
            isPrevious = false,
            label = "NEXT",
            title = nextSong?.title ?: current?.title ?: "Next track",
            artUri = nextSong?.effectiveArtUri
        )
    }

    return null
}

private fun resolveAdjacentQueueSong(
    queue: List<SongEntity>,
    currentIndex: Int,
    forward: Boolean,
    repeatMode: RepeatMode
): SongEntity? {
    if (queue.isEmpty()) return null
    if (queue.size == 1) return if (repeatMode == RepeatMode.ALL) queue.first() else null
    if (currentIndex < 0) return null
    val targetIndex = if (forward) currentIndex + 1 else currentIndex - 1
    return when {
        targetIndex in queue.indices -> queue[targetIndex]
        repeatMode == RepeatMode.ALL -> if (forward) queue.first() else queue.last()
        else -> null
    }
}

/**
 * Floating white capsule preview card shown above the Mini Player while swiping horizontally,
 * showing RESTART / PREVIOUS (left) or NEXT (right) with track thumbnail and title.
 */
@Composable
internal fun MiniPlayerSwipePreviewPill(
    state: HorizontalSwipeSkipState,
    playbackState: PlaybackUiState,
    modifier: Modifier = Modifier
) {
    if (!state.isSwipingPrevious && !state.isSwipingNext) return
    val liveProgress = rememberLivePlaybackProgress(playbackState)
    val preview = resolveSwipePreviewTarget(
        playbackState = playbackState,
        positionMs = liveProgress.positionMs,
        isSwipingPrevious = state.isSwipingPrevious,
        isSwipingNext = state.isSwipingNext,
        forNowPlaying = false
    ) ?: return

    val isPrevSide = state.isSwipingPrevious

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PreviewPillBg,
        shadowElevation = 10.dp,
        modifier = modifier
            .widthIn(min = 128.dp, max = 256.dp)
            .graphicsLayer {
                val p = state.progress.coerceIn(0f, 1f)
                alpha = (p * 1.4f).coerceIn(0f, 1f)
                val s = 0.88f + p * 0.12f
                scaleX = s
                scaleY = s
                translationY = (1f - p) * 10f * density
            }
            .testTag(if (isPrevSide) "mini_player_swipe_prev_indicator" else "mini_player_swipe_next_indicator")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isPrevSide) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = null,
                    tint = PreviewPillFg,
                    modifier = Modifier.size(18.dp)
                )
                PreviewThumb(artUri = preview.artUri)
                Column(modifier = Modifier.widthIn(max = 160.dp)) {
                    Text(
                        text = preview.label,
                        color = PreviewPillSubtle,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        maxLines = 1
                    )
                    Text(
                        text = preview.title,
                        color = PreviewPillFg,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                PreviewThumb(artUri = preview.artUri)
                Column(modifier = Modifier.widthIn(max = 160.dp)) {
                    Text(
                        text = preview.label,
                        color = PreviewPillSubtle,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        maxLines = 1
                    )
                    Text(
                        text = preview.title,
                        color = PreviewPillFg,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = null,
                    tint = PreviewPillFg,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Floating white capsule preview pill shown alongside the Now Playing artwork while swiping
 * horizontally: "[|◄ Restart track]" / "[|◄ Previous title]" on left, or "[Next title ►|]" on right.
 */
@Composable
internal fun NowPlayingSwipePreviewPill(
    state: HorizontalSwipeSkipState,
    playbackState: PlaybackUiState,
    modifier: Modifier = Modifier
) {
    if (!state.isSwipingPrevious && !state.isSwipingNext) return
    val liveProgress = rememberLivePlaybackProgress(playbackState)
    val preview = resolveSwipePreviewTarget(
        playbackState = playbackState,
        positionMs = liveProgress.positionMs,
        isSwipingPrevious = state.isSwipingPrevious,
        isSwipingNext = state.isSwipingNext,
        forNowPlaying = true
    ) ?: return

    val isPrevSide = state.isSwipingPrevious

    Box(
        modifier = modifier.padding(horizontal = 10.dp),
        contentAlignment = if (isPrevSide) Alignment.CenterStart else Alignment.CenterEnd
    ) {
        Surface(
            shape = CircleShape,
            color = PreviewPillBg,
            shadowElevation = 10.dp,
            modifier = Modifier
                .widthIn(max = 228.dp)
                .graphicsLayer {
                    val p = state.progress.coerceIn(0f, 1f)
                    alpha = (p * 1.45f).coerceIn(0f, 1f)
                    val s = 0.86f + p * 0.14f
                    scaleX = s
                    scaleY = s
                    translationX = if (isPrevSide) (p - 1f) * 14f * density else (1f - p) * 14f * density
                }
                .testTag(if (isPrevSide) "artwork_swipe_prev_indicator" else "artwork_swipe_next_indicator")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isPrevSide) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous track",
                        tint = PreviewPillFg,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = preview.title,
                        color = PreviewPillFg,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = preview.title,
                        color = PreviewPillFg,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(7.dp))
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next track",
                        tint = PreviewPillFg,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewThumb(artUri: String?) {
    if (artUri.isNullOrBlank()) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(PreviewThumbPlaceholderBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = PreviewPillSubtle,
                modifier = Modifier.size(16.dp)
            )
        }
    } else {
        AlbumArtwork(
            artUri = artUri,
            contentDescription = null,
            shape = RoundedCornerShape(7.dp),
            iconSize = 14.dp,
            decodeSizePx = 96,
            modifier = Modifier.size(28.dp)
        )
    }
}

/**
 * Lightweight GPU-only staggered entrance reveal (alpha + subtle upward float) for Now Playing
 * text and controls when opening the sheet. Respects reduced motion.
 */
internal fun Modifier.staggeredSheetReveal(
    key: Any,
    delayMs: Long,
    reducedMotion: Boolean,
    travelDp: Float = 16f
): Modifier = composed {
    val progress = remember(key) { Animatable(if (reducedMotion) 1f else 0f) }
    LaunchedEffect(key, reducedMotion) {
        if (reducedMotion) {
            progress.snapTo(1f)
        } else {
            progress.snapTo(0f)
            if (delayMs > 0L) delay(delayMs)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = ExpressiveMotion.sheetRiseSpring(reducedMotion = false)
            )
        }
    }
    this.graphicsLayer {
        val t = progress.value
        val clamped = t.coerceIn(0f, 1f)
        val scale = 0.94f + (t * 0.06f)
        alpha = (clamped * 1.45f).coerceIn(0f, 1f)
        translationY = (1f - t) * travelDp * density
        scaleX = scale
        scaleY = scale
    }
}
