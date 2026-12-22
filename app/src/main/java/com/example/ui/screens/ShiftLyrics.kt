/*
 * Swept Word-by-Word Lyrics UI for EchoX (Shift & Poster players).
 *
 * Adapted idiomatically in Kotlin + Jetpack Compose from Shift
 * (https://github.com/isaiahscape/shift, GPL-3.0).
 * Shimmer skeleton design credited to Auris (OreoMuncher45).
 */

package com.example.ui.screens

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SongEntity
import com.example.data.lyrics.LyricsRomanizer
import com.example.data.lyrics.SyncedLyricLine
import com.example.ui.LyricsUiState
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.LocalPlaybackProgress
import com.example.ui.theme.rememberReducedMotion
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

internal val SHIFT_LYRIC_EASING = CubicBezierEasing(0.41f, 0f, 0.12f, 0.99f)
internal const val UNSUNG_ALPHA = 0.42f
internal const val UNSUNG_ALPHA_STRIP = 0.54f
private val WIPE_FEATHER = 28.dp
internal val LINE_FALLOFF_ALPHA_PHONE = floatArrayOf(1f, 0.72f, 0.56f, 0.44f, 0.36f, 0.28f)
internal val LINE_FALLOFF_BLUR = arrayOf(0.dp, 0.9.dp, 1.3.dp, 2.0.dp, 2.8.dp)

/**
 * Smoothly scrolls a lyrics LazyColumn so the active line glides toward a
 * comfortable vertical focus band (`focusFraction` from the top). Uses
 * distance-scaled `animateScrollBy` when the item is already laid out for
 * silky, interruptible motion, and falls back to `animateScrollToItem` on
 * large seeks.
 */
internal suspend fun LazyListState.smoothScrollToLyricIndex(
    index: Int,
    reducedMotion: Boolean,
    focusFraction: Float = 0.30f
) {
    val total = layoutInfo.totalItemsCount
    if (total == 0) return
    val clampedIndex = index.coerceIn(0, total - 1)
    val viewportHeight = layoutInfo.viewportSize.height
    if (viewportHeight <= 0) {
        if (reducedMotion) scrollToItem(clampedIndex) else animateScrollToItem(clampedIndex)
        return
    }
    val visibleItem = layoutInfo.visibleItemsInfo.firstOrNull { it.index == clampedIndex }
    val itemHeight = visibleItem?.size ?: (viewportHeight * 0.08f).roundToInt()
    val desiredTopPx = if (clampedIndex == 0) {
        0
    } else {
        ((viewportHeight * focusFraction) - (itemHeight * 0.5f)).roundToInt().coerceAtLeast(0)
    }
    if (reducedMotion) {
        runCatching { scrollToItem(clampedIndex, -desiredTopPx) }
        return
    }
    if (visibleItem != null) {
        val delta = (visibleItem.offset - desiredTopPx).toFloat()
        if (abs(delta) > 2f) {
            val distanceRatio = (abs(delta) / viewportHeight.coerceAtLeast(1)).coerceIn(0.15f, 1.5f)
            val durationMs = (280f + distanceRatio * 240f).roundToInt().coerceIn(320, 620)
            runCatching {
                animateScrollBy(
                    value = delta,
                    animationSpec = tween(durationMillis = durationMs, easing = SHIFT_LYRIC_EASING)
                )
            }
        }
    } else {
        runCatching { animateScrollToItem(clampedIndex, -desiredTopPx) }
    }
}

/**
 * Softly feathers the top and bottom edges of a scrollable lyrics list so
 * lines melt in and out instead of clipping abruptly.
 */
internal fun Modifier.lyricsEdgeFadeMask(
    topFade: Float = 0.055f,
    bottomFade: Float = 0.14f
): Modifier = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        val topStop = topFade.coerceIn(0f, 0.4f)
        val bottomStop = (1f - bottomFade).coerceIn(topStop + 0.1f, 1f)
        drawRect(
            brush = Brush.verticalGradient(
                0f to Color.Transparent,
                topStop to Color.Black,
                bottomStop to Color.Black,
                1f to Color.Transparent
            ),
            blendMode = BlendMode.DstIn
        )
    }

@Composable
internal fun rememberSmoothLyricPositionMs(
    key: Any?,
    positionMs: Long,
    isPlaying: Boolean,
    enabled: Boolean = true
): Long {
    val reducedMotion = rememberReducedMotion()
    val hasLiveClock = LocalPlaybackProgress.current != null
    var smoothPosMs by remember(key) { mutableLongStateOf(positionMs) }
    LaunchedEffect(positionMs, isPlaying, reducedMotion, enabled, hasLiveClock) {
        smoothPosMs = positionMs
        if (!hasLiveClock || !isPlaying || reducedMotion || !enabled) return@LaunchedEffect
        val basePos = positionMs
        val startNs = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                smoothPosMs = basePos + ((now - startNs) / 1_000_000L)
            }
        }
    }
    return smoothPosMs
}

private val SKELETON_BLOCKS = listOf(
    floatArrayOf(0.95f, 0.52f),
    floatArrayOf(0.90f, 0.97f, 0.40f),
    floatArrayOf(0.66f),
    floatArrayOf(0.93f, 0.71f),
    floatArrayOf(0.87f, 0.94f, 0.35f)
)

internal fun isRtlLyricText(text: String): Boolean {
    var rtl = 0
    var ltr = 0
    for (ch in text) {
        if (ch.code in 0xFB1D..0xFB4F) return true
        when (Character.getDirectionality(ch)) {
            Character.DIRECTIONALITY_RIGHT_TO_LEFT,
            Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC -> rtl++
            Character.DIRECTIONALITY_LEFT_TO_RIGHT -> ltr++
        }
    }
    return rtl > ltr
}

/**
 * Computes how many characters of [line] should be revealed at [positionMs].
 * Uses Enhanced LRC word timestamps when present, and smoothly interpolates
 * across line duration for standard line-synced lyrics.
 */
internal fun revealedCharsForLine(
    line: SyncedLyricLine,
    nextLineTimeMs: Long?,
    positionMs: Long
): Float {
    val text = line.text
    if (text.isEmpty()) return 0f
    if (positionMs < line.timeMs) return 0f

    if (line.words.isNotEmpty()) {
        var cursor = 0
        for (i in line.words.indices) {
            val w = line.words[i]
            val idx = text.indexOf(w.text, startIndex = cursor)
            val startIdx = if (idx >= 0) idx else cursor
            val endIdx = (startIdx + w.text.length).coerceAtMost(text.length)
            val wStart = w.timeMs
            val wEnd = w.endTimeMs
                ?: line.words.getOrNull(i + 1)?.timeMs
                ?: nextLineTimeMs?.coerceAtMost(wStart + 2_200L)
                ?: (wStart + 650L)
            if (positionMs < wStart) return startIdx.toFloat()
            if (positionMs < wEnd) {
                val frac = ((positionMs - wStart).toFloat() / (wEnd - wStart).coerceAtLeast(1L))
                    .coerceIn(0f, 1f)
                return startIdx + (endIdx - startIdx) * frac
            }
            cursor = endIdx
        }
        return text.length.toFloat()
    }

    val endMs = (nextLineTimeMs?.takeIf { it > line.timeMs } ?: (line.timeMs + 3_400L))
        .coerceAtMost(line.timeMs + 7_500L)
    if (positionMs >= endMs) return text.length.toFloat()
    val frac = ((positionMs - line.timeMs).toFloat() / (endMs - line.timeMs).coerceAtLeast(1L))
        .coerceIn(0f, 1f)
    return text.length * frac
}

/**
 * Two-layer swept lyric text: dim full text + bright copy clipped to the live vocal position
 * with a feathered horizontal wipe edge. Works for both LTR and RTL scripts.
 */
@Composable
internal fun ShiftSweptLyricLine(
    line: SyncedLyricLine,
    nextLineTimeMs: Long?,
    positionMsProvider: () -> Long,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    dimAlpha: Float = UNSUNG_ALPHA,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    feather: Boolean = true,
    alwaysLit: Boolean = false
) {
    val rtl = remember(line.text) { isRtlLyricText(line.text) }
    val resolvedStyle = remember(style, rtl) {
        style.copy(
            textAlign = if (rtl) TextAlign.Right else TextAlign.Left,
            textDirection = if (rtl) TextDirection.Rtl else TextDirection.Ltr
        )
    }
    var layout by remember(line.text) { mutableStateOf<TextLayoutResult?>(null) }
    val annotated = remember(line.text) { AnnotatedString(line.text) }

    Box(
        modifier = modifier,
        contentAlignment = if (rtl) Alignment.TopEnd else Alignment.TopStart
    ) {
        Text(
            text = annotated,
            style = resolvedStyle,
            color = color,
            maxLines = maxLines,
            overflow = overflow,
            onTextLayout = { layout = it },
            modifier = Modifier.graphicsLayer { alpha = if (alwaysLit) 1f else dimAlpha }
        )

        if (!alwaysLit) {
            Text(
                text = annotated,
                style = resolvedStyle,
                color = color,
                maxLines = maxLines,
                overflow = overflow,
                modifier = Modifier
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        val measured = layout ?: return@drawWithContent
                        val pos = positionMsProvider()
                        val revealed = revealedCharsForLine(line, nextLineTimeMs, pos)
                        if (revealed <= 0f) return@drawWithContent
                        if (revealed >= line.text.length - 0.01f) {
                            drawContent()
                            return@drawWithContent
                        }

                        val revealedInt = revealed.toInt().coerceIn(0, line.text.length)
                        val frac = revealed - revealedInt

                        for (visualLine in 0 until measured.lineCount) {
                            val lineStart = measured.getLineStart(visualLine)
                            val lineEndAll = measured.getLineEnd(visualLine, visibleEnd = false)
                            if (revealed <= lineStart) break

                            val lineLeft = measured.getLineLeft(visualLine)
                            val lineRight = measured.getLineRight(visualLine)
                            val top = if (visualLine == 0) 0f else measured.getLineTop(visualLine)
                            val bottom = if (visualLine == measured.lineCount - 1) size.height else measured.getLineBottom(visualLine)

                            val cut = revealed < lineEndAll
                            val charX = if (cut && revealedInt in lineStart..lineEndAll) {
                                val boxA = measured.getHorizontalPosition(revealedInt, usePrimaryDirection = true)
                                val nextIdx = (revealedInt + 1).coerceAtMost(line.text.length)
                                val boxB = measured.getHorizontalPosition(nextIdx, usePrimaryDirection = true)
                                (boxA + (boxB - boxA) * frac).coerceIn(lineLeft, lineRight)
                            } else {
                                if (rtl) lineLeft else lineRight
                            }

                            val featherPx = if (feather && cut) {
                                minOf(
                                    WIPE_FEATHER.toPx(),
                                    if (rtl) lineRight - charX else charX - lineLeft
                                )
                            } else 0f

                            val lead = if (rtl) {
                                (charX - featherPx).coerceAtLeast(lineLeft)
                            } else {
                                (charX + featherPx).coerceAtMost(lineRight)
                            }

                            val clipLeft = if (rtl) lead else lineLeft
                            val clipRight = if (rtl) lineRight else lead
                            if (clipLeft >= clipRight) continue

                            clipRect(left = clipLeft, top = top, right = clipRight, bottom = bottom) {
                                this@drawWithContent.drawContent()
                            }

                            if (featherPx > 1f) {
                                clipRect(top = top, bottom = bottom) {
                                    drawRect(
                                        brush = Brush.horizontalGradient(
                                            0f to Color.White,
                                            1f to Color.Transparent,
                                            startX = charX,
                                            endX = if (rtl) charX - featherPx else charX + featherPx
                                        ),
                                        blendMode = BlendMode.DstIn
                                    )
                                }
                            }
                        }
                    }
            )
        }
    }
}

/**
 * Single-line swept lyric strip pinned directly above the scrubber in Shift player.
 */
@Composable
internal fun ShiftCurrentLyricStrip(
    song: SongEntity,
    lyricsState: LyricsUiState,
    positionMs: Long,
    lyricsOffsetMs: Long,
    isPlaying: Boolean,
    accentColor: Color,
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
    val adjustedPos = (positionMs - lyricsOffsetMs).coerceAtLeast(0L)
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
    val nextTimeMs = syncedLines.getOrNull(activeIdx + 1)?.timeMs
    val fallbackPlain = remember(hasLyrics, lyricsState.lyricsContent) {
        if (hasLyrics && syncedLines.isEmpty()) {
            lyricsState.lyricsContent?.plainLyrics?.lineSequence()?.firstOrNull { it.isNotBlank() }?.trim()
        } else null
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag("shift_lyric_strip"),
        contentAlignment = Alignment.CenterStart
    ) {
        when {
            currentLine != null && !currentLine.isInterlude -> {
                AnimatedContent(
                    targetState = activeIdx,
                    transitionSpec = {
                        if (reducedMotion) {
                            fadeIn(snap()) togetherWith fadeOut(snap())
                        } else {
                            (slideInVertically(tween(260, easing = SHIFT_LYRIC_EASING)) { it / 2 } +
                                fadeIn(tween(180, delayMillis = 60))) togetherWith
                                (slideOutVertically(tween(220, easing = SHIFT_LYRIC_EASING)) { -it / 2 } +
                                    fadeOut(tween(130)))
                        }
                    },
                    label = "shiftStripLine"
                ) { idx ->
                    val line = syncedLines.getOrNull(idx)
                    if (line != null) {
                        ShiftSweptLyricLine(
                            line = line,
                            nextLineTimeMs = syncedLines.getOrNull(idx + 1)?.timeMs,
                            positionMsProvider = { smoothPosMs },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ),
                            color = accentColor,
                            dimAlpha = UNSUNG_ALPHA_STRIP,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            currentLine?.isInterlude == true -> {
                ShiftGapDots(color = accentColor.copy(alpha = 0.72f), isPlaying = isPlaying && !reducedMotion)
            }
            fallbackPlain != null -> {
                Text(
                    text = fallbackPlain,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
                    color = accentColor.copy(alpha = 0.76f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            lyricsState.isFetching -> {
                Text(
                    text = "Finding lyrics…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = accentColor.copy(alpha = 0.45f),
                    maxLines = 1
                )
            }
            else -> {
                Text(
                    text = "Tap for lyrics",
                    style = MaterialTheme.typography.bodyMedium,
                    color = accentColor.copy(alpha = 0.36f),
                    maxLines = 1
                )
            }
        }
    }
}

private enum class PosterPreviewContentState { SYNCED, PLAIN, FETCHING, FALLBACK }

private data class PosterLyricWindowState(
    val songId: Long,
    val startIdx: Int,
    val lines: List<SyncedLyricLine>
)

/**
 * Multi-line synced lyrics window for the Poster layout directly beneath the curved rim.
 */
@Composable
internal fun PosterLyricsPreview(
    song: SongEntity,
    lyricsState: LyricsUiState,
    positionMs: Long,
    lyricsOffsetMs: Long,
    isPlaying: Boolean,
    accentColor: Color,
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
    val nonGapSynced = remember(hasLyrics, lyricsState.lyricsContent) {
        if (hasLyrics) {
            lyricsState.lyricsContent?.syncedLines.orEmpty().filter { !it.isInterlude && it.text.isNotBlank() }
        } else emptyList()
    }
    val plainLines = remember(hasLyrics, lyricsState.lyricsContent) {
        if (hasLyrics && nonGapSynced.isEmpty()) {
            lyricsState.lyricsContent?.plainLyrics.orEmpty()
                .lineSequence()
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .take(4)
                .toList()
        } else emptyList()
    }

    val adjustedPos = (positionMs - lyricsOffsetMs).coerceAtLeast(0L)
    val smoothPosMs = rememberSmoothLyricPositionMs(
        key = song.id,
        positionMs = adjustedPos,
        isPlaying = isPlaying,
        enabled = nonGapSynced.isNotEmpty()
    )

    val contentState = when {
        nonGapSynced.isNotEmpty() -> PosterPreviewContentState.SYNCED
        plainLines.isNotEmpty() -> PosterPreviewContentState.PLAIN
        lyricsState.isFetching -> PosterPreviewContentState.FETCHING
        else -> PosterPreviewContentState.FALLBACK
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag("poster_lyrics_preview")
    ) {
        val maxCount = when {
            maxHeight < 92.dp -> 2
            maxHeight < 148.dp -> 3
            maxHeight < 210.dp -> 4
            else -> 5
        }
        AnimatedContent(
            targetState = contentState,
            transitionSpec = {
                if (reducedMotion) {
                    fadeIn(snap()) togetherWith fadeOut(snap())
                } else {
                    (fadeIn(tween(260, easing = SHIFT_LYRIC_EASING)) togetherWith
                        fadeOut(tween(180)))
                        .using(SizeTransform(clip = false))
                }
            },
            label = "posterPreviewMode"
        ) { modeState ->
            when (modeState) {
                PosterPreviewContentState.SYNCED -> {
                    if (nonGapSynced.isNotEmpty()) {
                        val activeIdx = findActiveSyncedLineIndex(nonGapSynced, adjustedPos, lookaheadMs = 150L)
                        val anchor = activeIdx.coerceAtLeast(0)
                        val startIdx = if (activeIdx > 0 && maxCount >= 3) anchor - 1 else anchor
                        val windowState = PosterLyricWindowState(
                            songId = song.id,
                            startIdx = startIdx,
                            lines = nonGapSynced
                        )
                        val rtl = isRtlLyricText(nonGapSynced[anchor].text)
                        CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                            AnimatedContent(
                                targetState = windowState,
                                contentKey = { it.songId to it.startIdx },
                                transitionSpec = {
                                    if (reducedMotion) {
                                        fadeIn(snap()) togetherWith fadeOut(snap())
                                    } else if (initialState.songId != targetState.songId) {
                                        (fadeIn(tween(260, easing = SHIFT_LYRIC_EASING)) togetherWith
                                            fadeOut(tween(180)))
                                            .using(SizeTransform(clip = false))
                                    } else {
                                        val forward = targetState.startIdx >= initialState.startIdx
                                        val enter = slideInVertically(
                                            animationSpec = tween(340, easing = SHIFT_LYRIC_EASING)
                                        ) { fullHeight ->
                                            val step = (fullHeight / maxCount.coerceAtLeast(2)).coerceAtLeast(18)
                                            if (forward) step else -step
                                        } + fadeIn(tween(240, delayMillis = 40, easing = SHIFT_LYRIC_EASING))
                                        val exit = slideOutVertically(
                                            animationSpec = tween(280, easing = SHIFT_LYRIC_EASING)
                                        ) { fullHeight ->
                                            val step = (fullHeight / maxCount.coerceAtLeast(2)).coerceAtLeast(18)
                                            if (forward) -step else step
                                        } + fadeOut(tween(180))
                                        (enter togetherWith exit).using(SizeTransform(clip = false))
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(
                                        if (nonGapSynced.size > maxCount) {
                                            Modifier.lyricsEdgeFadeMask(topFade = 0.04f, bottomFade = 0.16f)
                                        } else Modifier
                                    ),
                                label = "posterLyricsWindow"
                            ) { state ->
                                val lines = state.lines
                                if (lines.isNotEmpty()) {
                                    val wStart = state.startIdx.coerceIn(0, (lines.size - 1).coerceAtLeast(0))
                                    val wEnd = (wStart + maxCount).coerceAtMost(lines.size)
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        for (i in wStart until wEnd) {
                                            val line = lines[i]
                                            key(line.timeMs, i) {
                                                val isCurrent = state.songId == song.id && i == activeIdx
                                                val targetAlpha = when {
                                                    isCurrent -> 1f
                                                    activeIdx < 0 -> (0.58f - (i - wStart) * 0.14f).coerceAtLeast(0.28f)
                                                    i < activeIdx -> 0.34f
                                                    else -> (0.58f - (i - activeIdx - 1) * 0.14f).coerceAtLeast(0.28f)
                                                }
                                                val animAlpha by animateFloatAsState(
                                                    targetValue = targetAlpha,
                                                    animationSpec = tween(
                                                        durationMillis = if (reducedMotion) 0 else 280,
                                                        easing = SHIFT_LYRIC_EASING
                                                    ),
                                                    label = "posterLineAlpha"
                                                )
                                                val animScale by animateFloatAsState(
                                                    targetValue = if (isCurrent) 1.0f else 0.96f,
                                                    animationSpec = if (reducedMotion) snap() else spring(
                                                        dampingRatio = 0.84f,
                                                        stiffness = 360f
                                                    ),
                                                    label = "posterLineScale"
                                                )
                                                Crossfade(
                                                    targetState = isCurrent,
                                                    animationSpec = tween(
                                                        durationMillis = if (reducedMotion) 0 else 220,
                                                        easing = SHIFT_LYRIC_EASING
                                                    ),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .graphicsLayer {
                                                            alpha = animAlpha
                                                            scaleX = animScale
                                                            scaleY = animScale
                                                            transformOrigin = TransformOrigin(if (rtl) 1f else 0f, 0.5f)
                                                        },
                                                    label = "posterLineHighlight"
                                                ) { highlighted ->
                                                    if (highlighted) {
                                                        ShiftSweptLyricLine(
                                                            line = line,
                                                            nextLineTimeMs = lines.getOrNull(i + 1)?.timeMs,
                                                            positionMsProvider = { smoothPosMs },
                                                            style = MaterialTheme.typography.titleLarge.copy(
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 20.sp,
                                                                lineHeight = 25.sp
                                                            ),
                                                            color = accentColor,
                                                            dimAlpha = 0.45f,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.fillMaxWidth()
                                                        )
                                                    } else {
                                                        Text(
                                                            text = line.text,
                                                            color = accentColor,
                                                            style = MaterialTheme.typography.titleMedium.copy(
                                                                fontWeight = FontWeight.SemiBold,
                                                                fontSize = 18.sp
                                                            ),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.fillMaxWidth()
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
                PosterPreviewContentState.PLAIN -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        plainLines.take(maxCount).forEachIndexed { idx, text ->
                            Text(
                                text = text,
                                color = accentColor,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.SemiBold,
                                    fontSize = if (idx == 0) 19.sp else 17.sp
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.graphicsLayer {
                                    alpha = (0.90f - idx * 0.18f).coerceAtLeast(0.32f)
                                }
                            )
                        }
                    }
                }
                PosterPreviewContentState.FETCHING -> {
                    ShiftLyricsSkeleton(modifier = Modifier.fillMaxWidth(), barCount = 2)
                }
                PosterPreviewContentState.FALLBACK -> {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = accentColor.copy(alpha = 0.42f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Full Apple Music-style synced lyrics panel with depth alpha/blur falloff,
 * romanization toggle, and loading shimmer skeleton.
 */
@Composable
internal fun ShiftFullLyricsPanel(
    song: SongEntity,
    lyricsState: LyricsUiState,
    positionMs: Long,
    lyricsOffsetMs: Long,
    lyricsTextScale: Float,
    romanizationEnabled: Boolean,
    isPlaying: Boolean,
    accentColor: Color,
    backdropTop: Color,
    backdropBottom: Color,
    onSeekTo: (Long) -> Unit,
    onRetryFetch: () -> Unit,
    onOpenFullEditor: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val echoXHaptics = LocalEchoXHaptics.current
    val hasLyrics = hasMatchingLyricsForSong(
        lyricsContent = lyricsState.lyricsContent,
        queryTitle = lyricsState.queryTitle,
        songTitle = song.title,
        lyricsSongId = lyricsState.songId,
        songId = song.id
    )

    val allLines = remember(hasLyrics, lyricsState.lyricsContent) {
        if (!hasLyrics) emptyList()
        else {
            val content = lyricsState.lyricsContent!!
            if (content.syncedLines.isNotEmpty()) content.syncedLines
            else content.plainLyrics.lineSequence()
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .map { SyncedLyricLine(timeMs = 0L, text = it) }
                .toList()
        }
    }
    val isSynced = remember(allLines) { allLines.any { it.timeMs > 0L } }
    var showRomanized by remember(song.id, romanizationEnabled) { mutableStateOf(romanizationEnabled) }
    val subLines = remember(allLines, showRomanized) {
        if (!showRomanized) null
        else allLines.map { line ->
            if (line.isInterlude || line.text.isBlank()) null
            else LyricsRomanizer.romanizeOrNull(line.text)?.takeIf { it != line.text }
        }
    }
    val hasAnyRomanization = remember(allLines) {
        allLines.any { !it.isInterlude && LyricsRomanizer.romanizeOrNull(it.text) != null }
    }

    val adjustedPos = (positionMs - lyricsOffsetMs).coerceAtLeast(0L)
    val smoothPosMs = rememberSmoothLyricPositionMs(
        key = song.id,
        positionMs = adjustedPos,
        isPlaying = isPlaying,
        enabled = isSynced
    )

    val activeIdx = remember(allLines, isSynced, adjustedPos) {
        if (isSynced) findActiveSyncedLineIndex(allLines, adjustedPos, lookaheadMs = 150L) else -1
    }

    val listState = rememberLazyListState()
    var browsing by remember { mutableStateOf(false) }
    val nestedScroll = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput && abs(available.y) > 2f) {
                    browsing = true
                }
                return Offset.Zero
            }
        }
    }

    LaunchedEffect(browsing, listState.isScrollInProgress) {
        if (browsing && !listState.isScrollInProgress) {
            delay(3_200L)
            if (!listState.isScrollInProgress) {
                browsing = false
            }
        }
    }

    LaunchedEffect(activeIdx, isSynced, browsing) {
        if (isSynced && !browsing && activeIdx >= 0) {
            listState.smoothScrollToLyricIndex(
                index = activeIdx,
                reducedMotion = reducedMotion,
                focusFraction = 0.30f
            )
        }
    }

    val scale = lyricsTextScale.coerceIn(0.8f, 1.4f)

    Box(modifier = modifier.fillMaxSize()) {
        when {
            lyricsState.isFetching && allLines.isEmpty() -> {
                ShiftLyricsSkeleton(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 20.dp)
                )
            }
            allLines.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No lyrics found",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Fetch online lyrics or paste your own.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = accentColor.copy(alpha = 0.65f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = onRetryFetch,
                            modifier = Modifier.testTag("shift_lyrics_retry")
                        ) {
                            Text("Retry", color = accentColor)
                        }
                        TextButton(
                            onClick = onOpenFullEditor,
                            modifier = Modifier.testTag("shift_lyrics_editor")
                        ) {
                            Text("Add / Edit", color = accentColor)
                        }
                    }
                }
            }
            else -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Subtle header actions: source label, Romanize toggle, Share picker button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = lyricsState.lyricsContent?.sourceName?.uppercase() ?: "LYRICS",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                            color = accentColor.copy(alpha = 0.65f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (hasAnyRomanization) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(accentColor.copy(alpha = if (showRomanized) 0.28f else 0.12f))
                                    .clickable {
                                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                        showRomanized = !showRomanized
                                    }
                                    .testTag("shift_lyrics_romanize"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = "Toggle romanization",
                                    tint = accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(
                            start = 24.dp,
                            end = 24.dp,
                            top = 24.dp,
                            bottom = 120.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .lyricsEdgeFadeMask(topFade = 0.06f, bottomFade = 0.14f)
                            .nestedScroll(nestedScroll)
                    ) {
                        itemsIndexed(
                            items = allLines,
                            key = { idx, line -> "${song.id}_${idx}_${line.timeMs}" }
                        ) { index, line ->
                            val isCurrent = isSynced && index == activeIdx
                            val distance = if (isSynced && activeIdx >= 0) abs(index - activeIdx) else 0
                            val targetAlpha = when {
                                !isSynced -> 0.88f
                                browsing -> 0.82f
                                else -> LINE_FALLOFF_ALPHA_PHONE.getOrElse(distance) {
                                    LINE_FALLOFF_ALPHA_PHONE.last()
                                }
                            }
                            val targetBlur = if (
                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                                !reducedMotion &&
                                !browsing &&
                                isSynced &&
                                activeIdx >= 0
                            ) {
                                LINE_FALLOFF_BLUR.getOrElse(distance) { LINE_FALLOFF_BLUR.last() }
                            } else 0.dp

                            val animAlpha by animateFloatAsState(
                                targetValue = targetAlpha,
                                animationSpec = tween(if (reducedMotion) 0 else 320, easing = SHIFT_LYRIC_EASING),
                                label = "lyricAlpha"
                            )
                            val animBlur by animateDpAsState(
                                targetValue = targetBlur,
                                animationSpec = tween(if (reducedMotion) 0 else 320, easing = SHIFT_LYRIC_EASING),
                                label = "lyricBlur"
                            )
                            val lineScale by animateFloatAsState(
                                targetValue = if (isCurrent) 1.02f else 0.96f,
                                animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.78f, stiffness = 340f),
                                label = "lyricScale"
                            )
                            val lineLiftDp by animateDpAsState(
                                targetValue = if (isCurrent) (-2).dp else 0.dp,
                                animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.80f, stiffness = 340f),
                                label = "lyricLift"
                            )

                            val interaction = remember { MutableInteractionSource() }
                            val pressed by interaction.collectIsPressedAsState()
                            val pressScale by animateFloatAsState(
                                targetValue = if (pressed) 0.95f else 1f,
                                animationSpec = tween(if (reducedMotion) 0 else 120),
                                label = "lyricPress"
                            )

                            if (line.isInterlude) {
                                AnimatedVisibility(
                                    visible = isCurrent,
                                    enter = if (reducedMotion) fadeIn(snap()) else fadeIn(tween(240)) + expandVertically(spring(dampingRatio = 0.82f, stiffness = 360f)),
                                    exit = if (reducedMotion) fadeOut(snap()) else fadeOut(tween(180)) + shrinkVertically(tween(220))
                                ) {
                                    ShiftGapDots(
                                        color = accentColor,
                                        isPlaying = isPlaying && !reducedMotion,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            } else {
                                val lineStyle = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (26f * scale).sp,
                                    lineHeight = (33f * scale).sp
                                )
                                val subText = subLines?.getOrNull(index)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .animateItem()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(
                                            interactionSource = interaction,
                                            indication = null,
                                            enabled = isSynced,
                                            onClick = {
                                                echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                                onSeekTo((line.timeMs + lyricsOffsetMs).coerceAtLeast(0L))
                                            }
                                        )
                                        .padding(vertical = 4.dp)
                                        .graphicsLayer {
                                            alpha = animAlpha
                                            val s = lineScale * pressScale
                                            scaleX = s
                                            scaleY = s
                                            translationY = lineLiftDp.toPx()
                                            transformOrigin = TransformOrigin(0f, 0.5f)
                                        }
                                        .then(
                                            if (animBlur > 0.2.dp && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                                Modifier.blur(animBlur, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                                            } else Modifier
                                        )
                                ) {
                                    if (isCurrent) {
                                        ShiftSweptLyricLine(
                                            line = line,
                                            nextLineTimeMs = allLines.getOrNull(index + 1)?.timeMs,
                                            positionMsProvider = { smoothPosMs },
                                            style = lineStyle,
                                            color = accentColor,
                                            dimAlpha = UNSUNG_ALPHA,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    } else {
                                            val rtl = isRtlLyricText(line.text)
                                            Text(
                                                text = line.text,
                                                style = lineStyle.copy(
                                                    textAlign = if (rtl) TextAlign.Right else TextAlign.Left,
                                                    textDirection = if (rtl) TextDirection.Rtl else TextDirection.Ltr
                                                ),
                                                color = accentColor,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                        if (!subText.isNullOrBlank()) {
                                            Spacer(Modifier.height(3.dp))
                                            Text(
                                                text = subText,
                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                    fontSize = (16f * scale).sp,
                                                    fontWeight = FontWeight.Medium
                                                ),
                                                color = accentColor.copy(alpha = 0.72f),
                                                modifier = Modifier.fillMaxWidth()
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

@Composable
internal fun ShiftGapDots(
    color: Color,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val phase = if (isPlaying) {
        rememberInfiniteTransition(label = "shiftGapDots").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1_500, easing = LinearEasing)),
            label = "phase"
        )
    } else null

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { idx ->
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .graphicsLayer {
                        val p = phase?.value ?: 0.5f
                        val wave = sin(((p * 2f * PI) - idx * 0.9f)).toFloat() * 0.5f + 0.5f
                        alpha = 0.25f + wave * 0.75f
                        val s = 0.80f + wave * 0.28f
                        scaleX = s
                        scaleY = s
                    }
                    .background(color, CircleShape)
            )
        }
    }
}

@Composable
internal fun ShiftLyricsSkeleton(
    modifier: Modifier = Modifier,
    barCount: Int = SKELETON_BLOCKS.size
) {
    val reducedMotion = rememberReducedMotion()
    val sweep: State<Float>? = if (reducedMotion) null else {
        rememberInfiniteTransition(label = "shiftLyricsSkeleton").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1_400, easing = LinearEasing)),
            label = "sweep"
        )
    }
    val baseColor = Color.White.copy(alpha = 0.10f)
    val highlightColor = Color.White.copy(alpha = 0.26f)

    BoxWithConstraints(modifier = modifier) {
        val fullWidth = maxWidth
        Column(verticalArrangement = Arrangement.spacedBy(28.dp)) {
            SKELETON_BLOCKS.take(barCount).forEach { rows ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { fraction ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction)
                                .height(22.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .drawWithCache {
                                    if (sweep == null) {
                                        onDrawBehind { drawRect(baseColor) }
                                    } else {
                                        val fullPx = fullWidth.toPx()
                                        val band = (fullPx * 0.45f).coerceAtLeast(1f)
                                        val brush = Brush.horizontalGradient(
                                            colors = listOf(baseColor, highlightColor, baseColor),
                                            startX = 0f,
                                            endX = band
                                        )
                                        onDrawBehind {
                                            drawRect(baseColor)
                                            val startX = -band + sweep.value * (fullPx + band * 2f)
                                            translate(left = startX) {
                                                drawRect(brush = brush, size = size.copy(width = band))
                                            }
                                        }
                                    }
                                }
                        )
                    }
                }
            }
        }
    }
}
