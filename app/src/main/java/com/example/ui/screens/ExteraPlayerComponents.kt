/*
 * Extera Player UI Components for EchoX.
 *
 * Adapted & rewritten idiomatically in Kotlin + Jetpack Compose from:
 * exteraGram for Android (https://github.com/exteraSquad/exteraGram)
 * Copyright @exteraGram, 2022-2026
 * Licensed under the GNU GPL v. 3 or later.
 */

package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode as AnimRepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.get
import androidx.core.net.toUri
import com.example.data.preferences.NowPlayingButtonOrder
import com.example.ui.theme.AlbumArtPalette
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.NowPlayingAccentMode
import com.example.ui.theme.rememberReducedMotion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Immutable
internal data class ExteraPlayerPalette(
    val background: Color,
    val surfaceContainer: Color,
    val text: Color,
    val textSecondary: Color,
    val icon: Color,
    val accent: Color,
    val onAccent: Color,
    val wave: Color,
    val track: Color,
    val divider: Color,
    val glow: List<Color>,
    val isDark: Boolean
)

private val exteraSeedCache = object : LruCache<String, Pair<Int, List<Int>>>(64) {}

internal suspend fun extractExteraSeedAndGlow(
    context: Context,
    artUri: String?
): Pair<Int, List<Int>>? {
    if (artUri.isNullOrBlank()) return null
    exteraSeedCache.get(artUri)?.let { return it }
    return withContext(Dispatchers.IO) {
        exteraSeedCache.get(artUri)?.let { return@withContext it }
        try {
            val bitmap = context.contentResolver.openInputStream(artUri.toUri())?.use { stream ->
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeStream(stream, null, bounds)
                val maxDim = max(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
                val sample = (maxDim / 112).coerceAtLeast(1)
                context.contentResolver.openInputStream(artUri.toUri())?.use { second ->
                    BitmapFactory.decodeStream(
                        second,
                        null,
                        BitmapFactory.Options().apply {
                            inSampleSize = sample
                            inPreferredConfig = Bitmap.Config.ARGB_8888
                        }
                    )
                }
            } ?: return@withContext null

            val buckets = HashMap<Int, Long>()
            var total = 0L
            try {
                val stepX = (bitmap.width / 28).coerceAtLeast(1)
                val stepY = (bitmap.height / 28).coerceAtLeast(1)
                for (x in 0 until bitmap.width step stepX) {
                    for (y in 0 until bitmap.height step stepY) {
                        val px = bitmap[x, y]
                        if (android.graphics.Color.alpha(px) < 128) continue
                        val q = ((android.graphics.Color.red(px) shr 3) shl 10) or
                            ((android.graphics.Color.green(px) shr 3) shl 5) or
                            (android.graphics.Color.blue(px) shr 3)
                        buckets[q] = (buckets[q] ?: 0L) + 1L
                        total++
                    }
                }
            } finally {
                bitmap.recycle()
            }
            if (total <= 0L || buckets.isEmpty()) return@withContext null

            data class Swatch(val rgb: Int, val pop: Long, val lab: DoubleArray, val chroma: Double, val hue: Double)

            val swatches = buckets.entries
                .sortedByDescending { it.value }
                .take(24)
                .map { (q, pop) ->
                    val r = ((q shr 10) and 0x1F) * 255 / 31
                    val g = ((q shr 5) and 0x1F) * 255 / 31
                    val b = (q and 0x1F) * 255 / 31
                    val rgb = android.graphics.Color.rgb(r, g, b)
                    val lab = DoubleArray(3)
                    ColorUtils.colorToLAB(rgb, lab)
                    Swatch(rgb, pop, lab, hypot(lab[1], lab[2]), Math.toDegrees(atan2(lab[2], lab[1])))
                }

            var bestIdx = -1
            var domIdx = 0
            var bestScore = -Double.MAX_VALUE
            for (i in swatches.indices) {
                val s = swatches[i]
                if (s.pop > swatches[domIdx].pop) domIdx = i
                val prop = s.pop / total.toFloat()
                if (s.chroma < 8.0 || prop < 0.01f) continue
                var neighborhood = 0f
                for (j in swatches.indices) {
                    val o = swatches[j]
                    if (o.chroma >= 8.0 && hueDistanceDeg(s.hue, o.hue) <= 15.0) {
                        neighborhood += o.pop / total.toFloat()
                    }
                }
                val chromaScore = (s.chroma - 48.0) * if (s.chroma < 48.0) 0.1 else 0.3
                val score = neighborhood * 70.0 + chromaScore
                if (score > bestScore) {
                    bestScore = score
                    bestIdx = i
                }
            }
            val seed = (if (bestIdx >= 0) swatches[bestIdx] else swatches[domIdx]).rgb or 0xFF000000.toInt()

            val ordered = swatches.sortedByDescending {
                (it.pop / total.toDouble()) * (0.2 + it.chroma / 100.0 * 1.6)
            }
            val pickedLabs = ArrayList<DoubleArray>(4)
            val glowColors = ArrayList<Int>(4)
            val seedLab = DoubleArray(3).also { ColorUtils.colorToLAB(seed, it) }
            pickedLabs.add(seedLab)
            glowColors.add(seed)
            for (sw in ordered) {
                if (glowColors.size >= 4) break
                if (sw.pop / total.toDouble() < 0.01) continue
                if (pickedLabs.all { prev ->
                        val cA = hypot(sw.lab[1], sw.lab[2])
                        val cB = hypot(prev[1], prev[2])
                        (cA < 12.0) != (cB < 12.0) ||
                            abs(sw.lab[0] - prev[0]) > 22.0 ||
                            hueDistanceDeg(sw.hue, Math.toDegrees(atan2(prev[2], prev[1]))) > 22.0
                    }
                ) {
                    pickedLabs.add(sw.lab)
                    glowColors.add(sw.rgb or 0xFF000000.toInt())
                }
            }
            var fillIdx = glowColors.size
            while (glowColors.size < 4) {
                val base = pickedLabs[fillIdx % pickedLabs.size]
                val chroma = hypot(base[1], base[2])
                val hueRad = atan2(base[2], base[1]) + Math.toRadians(18.0 * fillIdx)
                val tone = (base[0] + if (fillIdx % 2 == 1) 12.0 else -12.0).coerceIn(0.0, 100.0)
                glowColors.add(
                    ColorUtils.LABToColor(tone, chroma * cos(hueRad), chroma * sin(hueRad)) or 0xFF000000.toInt()
                )
                fillIdx++
            }
            (seed to glowColors).also { exteraSeedCache.put(artUri, it) }
        } catch (_: Throwable) {
            null
        }
    }
}

private fun hueDistanceDeg(a: Double, b: Double): Double {
    val d = abs(a - b) % 360.0
    return if (d > 180.0) 360.0 - d else d
}

private fun labWithTone(seedArgb: Int, targetTone: Float, maxChroma: Double): Color {
    val lab = DoubleArray(3)
    ColorUtils.colorToLAB(seedArgb, lab)
    val chroma = hypot(lab[1], lab[2])
    val scale = if (chroma > maxChroma && chroma > 1e-6) maxChroma / chroma else 1.0
    val argb = ColorUtils.LABToColor(targetTone.toDouble(), lab[1] * scale, lab[2] * scale)
    return Color(argb or 0xFF000000.toInt())
}

private fun labAtChroma(seedArgb: Int, targetTone: Float, desiredChroma: Double): Color {
    val lab = DoubleArray(3)
    ColorUtils.colorToLAB(seedArgb, lab)
    val hue = atan2(lab[2], lab[1])
    val argb = ColorUtils.LABToColor(
        targetTone.toDouble(),
        desiredChroma * cos(hue),
        desiredChroma * sin(hue)
    )
    return Color(argb or 0xFF000000.toInt())
}

internal fun buildExteraPlayerPalette(
    extractedSeedAndGlow: Pair<Int, List<Int>>?,
    albumArtPalette: AlbumArtPalette?,
    fallbackScheme: ColorScheme,
    isDark: Boolean,
    accentMode: NowPlayingAccentMode
): ExteraPlayerPalette {
    val seedArgb = when (accentMode) {
        NowPlayingAccentMode.ALBUM_ART -> extractedSeedAndGlow?.first
            ?: albumArtPalette?.vibrant?.toArgb()
            ?: fallbackScheme.primary.toArgb()
        NowPlayingAccentMode.THEME -> fallbackScheme.primary.toArgb()
        NowPlayingAccentMode.OCEAN_TEAL -> 0xFF0E8A96.toInt()
    }
    val lab = DoubleArray(3).also { ColorUtils.colorToLAB(seedArgb, it) }
    val seedChroma = hypot(lab[1], lab[2])
    val isNeutral = seedChroma < 10.0

    val background = labWithTone(seedArgb, if (isDark) 10f else 98f, 6.0)
    val surfaceContainer = labWithTone(seedArgb, if (isDark) 17f else 92f, 8.0)
    val text = labWithTone(seedArgb, if (isDark) 93f else 10f, 4.0)
    val textSecondary = labWithTone(seedArgb, if (isDark) 70f else 44f, 10.0)
    val icon = labWithTone(seedArgb, if (isDark) 90f else 14f, 8.0)
    val accent = if (isNeutral) {
        labAtChroma(seedArgb, if (isDark) 88f else 24f, seedChroma.coerceAtMost(4.0))
    } else {
        labAtChroma(seedArgb, if (isDark) 82f else 40f, seedChroma.coerceIn(32.0, 56.0))
    }
    val onAccent = if (isNeutral) {
        labWithTone(seedArgb, if (isDark) 16f else 98f, 4.0)
    } else {
        labWithTone(seedArgb, if (isDark) 18f else 98f, 12.0)
    }
    val track = labWithTone(seedArgb, if (isDark) 28f else 88f, 14.0)
    val divider = textSecondary.copy(alpha = 0.22f)

    val tones = if (isDark) 36.0..60.0 else 72.0..88.0
    val rawGlow = extractedSeedAndGlow?.second?.takeIf {
        accentMode == NowPlayingAccentMode.ALBUM_ART && it.size == 4
    } ?: listOf(0.0, 50.0, -35.0, 0.0).mapIndexed { i, shift ->
        val hue = atan2(lab[2], lab[1]) + Math.toRadians(shift)
        val t = if (isDark) listOf(42f, 48f, 36f, 60f)[i] else listOf(78f, 84f, 74f, 88f)[i]
        val c = min(seedChroma, 70.0)
        ColorUtils.LABToColor(t.toDouble(), c * cos(hue), c * sin(hue)) or 0xFF000000.toInt()
    }

    val clampedGlow = rawGlow.map { cArgb ->
        val gLab = DoubleArray(3).also { ColorUtils.colorToLAB(cArgb, it) }
        val c = hypot(gLab[1], gLab[2])
        val s = if (c > 70.0) 70.0 / c else 1.0
        val t = gLab[0].coerceIn(tones.start, tones.endInclusive)
        Color(ColorUtils.LABToColor(t, gLab[1] * s, gLab[2] * s) or 0xFF000000.toInt())
    }

    return ExteraPlayerPalette(
        background = background,
        surfaceContainer = surfaceContainer,
        text = text,
        textSecondary = textSecondary,
        icon = icon,
        accent = accent,
        onAccent = onAccent,
        wave = accent,
        track = track,
        divider = divider,
        glow = clampedGlow,
        isDark = isDark
    )
}

@Immutable
internal data class ExteraMiniPlayerPalette(
    val surface: Color,
    val title: Color,
    val subtitle: Color,
    val accent: Color,
    val ringTrack: Color,
    val placeholderContainer: Color
)

internal fun buildExteraMiniPlayerPalette(
    extractedSeedAndGlow: Pair<Int, List<Int>>?,
    baseSurface: Color,
    fallbackScheme: ColorScheme,
    isDark: Boolean
): ExteraMiniPlayerPalette {
    val seedArgb = extractedSeedAndGlow?.first ?: fallbackScheme.primary.toArgb()
    val lab = DoubleArray(3).also { ColorUtils.colorToLAB(seedArgb, it) }
    val seedChroma = hypot(lab[1], lab[2])
    val isNeutral = seedChroma < 10.0

    val accent = if (isNeutral) {
        labAtChroma(seedArgb, if (isDark) 84f else 28f, seedChroma.coerceAtMost(4.0))
    } else {
        labAtChroma(seedArgb, if (isDark) 80f else 40f, seedChroma.coerceIn(32.0, 56.0))
    }
    val hasCoverSeed = extractedSeedAndGlow != null
    val title = if (hasCoverSeed) {
        labWithTone(seedArgb, if (isDark) 93f else 10f, 4.0)
    } else {
        fallbackScheme.onSurface
    }
    val subtitle = if (hasCoverSeed) {
        labWithTone(seedArgb, if (isDark) 70f else 44f, 10.0)
    } else {
        fallbackScheme.onSurfaceVariant
    }
    val tintFraction = if (hasCoverSeed) {
        if (isDark) 0.14f else 0.09f
    } else {
        0f
    }
    val surface = androidx.compose.ui.graphics.lerp(baseSurface, accent, tintFraction)
    val ringTrack = accent.copy(alpha = 0.30f)
    val placeholderContainer = accent.copy(alpha = if (isDark) 0.20f else 0.14f)
    return ExteraMiniPlayerPalette(
        surface = surface,
        title = title,
        subtitle = subtitle,
        accent = accent,
        ringTrack = ringTrack,
        placeholderContainer = placeholderContainer
    )
}

internal fun formatExteraSpeed(speed: Float): String {
    val tenths = (speed * 100f).roundToInt()
    return when {
        tenths % 100 == 0 -> "${tenths / 100}x"
        tenths % 10 == 0 -> "${tenths / 100}.${(tenths % 100) / 10}x"
        else -> String.format(Locale.US, "%.2fx", speed)
    }
}

private data class ExteraParticleSpec(
    val angleRad: Float,
    val radialOffsetFrac: Float,
    val sizeDp: Float,
    val speedScale: Float,
    val phaseOffset: Float,
    val brightness: Float,
    val colorIndex: Int
)

/**
 * Ambient radial blobs + floating dust particles adapted from exteraGram's RhythmBackground.
 */
@Composable
internal fun ExteraRhythmBackdrop(
    palette: ExteraPlayerPalette,
    isPlaying: Boolean,
    showAmbientGlow: Boolean,
    compactProgress: Float,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val orbitClock = if (!reducedMotion) {
        val transition = rememberInfiniteTransition(label = "exteraRhythmOrbit")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (isPlaying) 24_000 else 56_000, easing = LinearEasing),
                repeatMode = AnimRepeatMode.Restart
            ),
            label = "orbitAngle"
        ).value
    } else 0f

    val particleClock = if (!reducedMotion) {
        val transition = rememberInfiniteTransition(label = "exteraParticleDrift")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (isPlaying) 14_000 else 28_000, easing = LinearEasing),
                repeatMode = AnimRepeatMode.Restart
            ),
            label = "particleCycle"
        ).value
    } else 0.35f

    val particles = remember {
        val rnd = Random(1337)
        List(72) { idx ->
            ExteraParticleSpec(
                angleRad = (rnd.nextFloat() * 2f * PI).toFloat(),
                radialOffsetFrac = 0.22f + rnd.nextFloat() * 0.65f,
                sizeDp = if (rnd.nextFloat() < 0.22f) 1.6f else 0.95f,
                speedScale = 0.65f + rnd.nextFloat() * 0.7f,
                phaseOffset = rnd.nextFloat(),
                brightness = 0.45f + rnd.nextFloat() * 0.55f,
                colorIndex = idx % 4
            )
        }
    }

    val dim = 1f - 0.55f * compactProgress.coerceIn(0f, 1f)
    val blobSpin = remember { floatArrayOf(1f, 0.75f, -1.25f, 0.6f) }
    val blobAngles = remember { floatArrayOf(0f, (PI / 2).toFloat(), PI.toFloat(), (PI * 1.5).toFloat()) }
    val blobOrbitX = remember { floatArrayOf(0.30f, 0.34f, 0.26f, 0.38f) }
    val blobOrbitY = remember { floatArrayOf(0.26f, 0.30f, 0.22f, 0.34f) }
    val blobRadii = remember { floatArrayOf(1.02f, 0.94f, 0.96f, 0.86f) }
    val blobAlphaDark = remember { floatArrayOf(0.28f, 0.24f, 0.26f, 0.20f) }
    val blobAlphaLight = remember { floatArrayOf(0.20f, 0.17f, 0.18f, 0.14f) }

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(color = palette.background)
        if (!showAmbientGlow || size.width <= 0f || size.height <= 0f) return@Canvas

        val cx = size.width * 0.5f
        val cy = size.height * 0.42f
        val alphas = if (palette.isDark) blobAlphaDark else blobAlphaLight
        for (i in 0 until 4) {
            val a = orbitClock * blobSpin[i] + blobAngles[i]
            val bx = cx + cos(a) * blobOrbitX[i] * size.width
            val by = cy + sin(a) * blobOrbitY[i] * size.height
            val br = (blobRadii[i] * size.width).coerceAtLeast(1f)
            val blobColor = palette.glow[i % palette.glow.size]
            val baseAlpha = (alphas[i] * dim).coerceIn(0f, 0.85f)
            drawRect(
                brush = Brush.radialGradient(
                    0.0f to blobColor.copy(alpha = baseAlpha),
                    0.35f to blobColor.copy(alpha = baseAlpha * 0.65f),
                    0.72f to blobColor.copy(alpha = baseAlpha * 0.18f),
                    1.0f to Color.Transparent,
                    center = Offset(bx, by),
                    radius = br
                )
            )
        }

        // Subtle ambient floating dust specks matching Screenshot 3
        val centerStage = Offset(cx, size.height * 0.38f)
        val spreadRadius = size.width * 0.66f
        for (p in particles) {
            val life = ((particleClock * p.speedScale + p.phaseOffset) % 1f)
            val alpha = sin(life * PI).toFloat() * p.brightness * (if (isPlaying) 0.28f else 0.14f) * dim
            if (alpha < 0.015f) continue
            val drift = p.radialOffsetFrac + life * 0.32f
            val angle = p.angleRad + sin(life * 2f * PI).toFloat() * 0.18f
            val px = centerStage.x + cos(angle) * spreadRadius * drift
            val py = centerStage.y + sin(angle) * spreadRadius * drift
            if (px in -8f..(size.width + 8f) && py in -8f..(size.height + 8f)) {
                val baseDot = palette.glow[p.colorIndex]
                val dotColor = if (palette.isDark) {
                    androidx.compose.ui.graphics.lerp(Color.White, baseDot, 0.28f)
                } else {
                    androidx.compose.ui.graphics.lerp(baseDot, Color.Black, 0.32f)
                }
                drawCircle(
                    color = dotColor.copy(alpha = alpha),
                    radius = p.sizeDp.dp.toPx(),
                    center = Offset(px, py)
                )
            }
        }

        // Lower tonal readability scrim matching RhythmBackground
        drawRect(
            brush = Brush.verticalGradient(
                0.0f to Color.Transparent,
                0.52f to Color.Transparent,
                1.0f to palette.background.copy(alpha = 0.72f)
            )
        )
    }
}

/**
 * 1-to-1 Compose port of exteraGram WavySeekBar:
 * - 4dp stroke, 3dp sinusoidal wave amplitude when playing (flat when paused/dragging)
 * - 40dp wavelength, 24dp/s phase travel
 * - 4dp gap on both left & right of the vertical handle
 * - 4dp wide (2dp while dragging) x 18dp tall vertical pill thumb
 * - Floating drag timestamp tooltip bubble above handle
 */
@Composable
internal fun ExteraWavySeekBar(
    progress: Float,
    isPlaying: Boolean,
    isScrubbing: Boolean,
    playbackSpeed: Float,
    durationMs: Long,
    waveColor: Color,
    trackColor: Color,
    bubbleColor: Color,
    bubbleTextColor: Color,
    onScrubStart: (Float) -> Unit,
    onScrubMove: (Float) -> Unit,
    onScrubEnd: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val ampFactor by animateFloatAsState(
        targetValue = if (isPlaying && !isScrubbing) 1f else 0f,
        animationSpec = ExpressiveMotion.snappyTween(220, reducedMotion = reducedMotion),
        label = "exteraWaveAmp"
    )
    val handleWidthDp by animateDpAsState(
        targetValue = if (isScrubbing) 2.dp else 4.dp,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "exteraHandleWidth"
    )
    val bubbleScale by animateFloatAsState(
        targetValue = if (isScrubbing) 1f else 0f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "exteraBubbleScale"
    )

    val phase = if (isPlaying && !isScrubbing && !reducedMotion) {
        val transition = rememberInfiniteTransition(label = "exteraSeekPhase")
        val periodMs = (1667f / playbackSpeed.coerceIn(0.5f, 2f)).roundToInt().coerceAtLeast(600)
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = periodMs, easing = LinearEasing),
                repeatMode = AnimRepeatMode.Restart
            ),
            label = "wavePhase"
        ).value
    } else 0f

    val path = remember { Path() }
    var lastFraction by remember { mutableFloatStateOf(progress.coerceIn(0f, 1f)) }
    var barWidthPx by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .onSizeChanged { barWidthPx = it.width.toFloat() }
    ) {
        // Floating time bubble when scrubbing
        if (bubbleScale > 0.02f && durationMs > 0L) {
            val bubbleText = remember(lastFraction, durationMs) {
                com.example.ui.components.formatDuration((lastFraction * durationMs).toLong())
            }
            val approxW = with(density) { 58.dp.toPx() }
            val padPx = with(density) { 2.dp.toPx() }
            val handleCenterPx = padPx + (barWidthPx - padPx * 2f).coerceAtLeast(1f) * lastFraction
            val offsetX = (handleCenterPx - approxW / 2f)
                .coerceIn(0f, (barWidthPx - approxW).coerceAtLeast(0f))
                .roundToInt()

            Popup(
                alignment = Alignment.TopStart,
                offset = IntOffset(offsetX, with(density) { (-28).dp.roundToPx() })
            ) {
                Surface(
                    shape = CircleShape,
                    color = bubbleColor,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .height(26.dp)
                        .graphicsLayer {
                            scaleX = 0.6f + 0.4f * bubbleScale
                            scaleY = 0.6f + 0.4f * bubbleScale
                            alpha = bubbleScale.coerceIn(0f, 1f)
                        }
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        Text(
                            text = bubbleText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = bubbleTextColor
                        )
                    }
                }
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val f = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        lastFraction = f
                        onScrubStart(f)
                        onScrubEnd(f)
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            val f = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                            lastFraction = f
                            onScrubStart(f)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val f = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                            lastFraction = f
                            onScrubMove(f)
                        },
                        onDragEnd = { onScrubEnd(lastFraction) },
                        onDragCancel = { onScrubEnd(lastFraction) }
                    )
                }
        ) {
            val edgePx = 2.dp.toPx()
            val x0 = edgePx
            val x1 = (size.width - edgePx).coerceAtLeast(x0 + 1f)
            val cy = size.height / 2f
            val p = progress.coerceIn(0f, 1f)
            val hx = x0 + (x1 - x0) * p

            val lineWidthPx = 4.dp.toPx()
            val handleWidthPx = handleWidthDp.toPx()
            val handleHeightPx = 18.dp.toPx()
            val handleGapPx = 4.dp.toPx()
            val halfGap = handleWidthPx / 2f + handleGapPx

            // Right inactive track
            val trackStart = (hx + halfGap).coerceAtMost(x1)
            if (x1 - trackStart > 0.5f) {
                drawLine(
                    color = trackColor,
                    start = Offset(trackStart, cy),
                    end = Offset(x1, cy),
                    strokeWidth = lineWidthPx,
                    cap = StrokeCap.Round
                )
            }

            // Left active track (sine wave when playing, straight flat when paused/dragging)
            val waveEnd = hx - halfGap
            if (waveEnd > x0) {
                val ramp = when {
                    p < 0.1f -> p / 0.1f
                    p > 0.9f -> (1f - p) / 0.1f
                    else -> 1f
                }.coerceIn(0f, 1f)
                val ampPx = 3.dp.toPx() * ampFactor * ramp
                if (ampPx < 0.25f) {
                    drawLine(
                        color = waveColor,
                        start = Offset(x0, cy),
                        end = Offset(waveEnd, cy),
                        strokeWidth = lineWidthPx,
                        cap = StrokeCap.Round
                    )
                } else {
                    val wavelengthPx = 40.dp.toPx()
                    val k = (2f * PI).toFloat() / wavelengthPx
                    val stepPx = 1.5.dp.toPx()
                    path.reset()
                    path.moveTo(x0, cy + ampPx * sin(x0 * k + phase))
                    var x = x0 + stepPx
                    while (x < waveEnd) {
                        path.lineTo(x, cy + ampPx * sin(x * k + phase))
                        x += stepPx
                    }
                    path.lineTo(waveEnd, cy + ampPx * sin(waveEnd * k + phase))
                    drawPath(
                        path = path,
                        color = waveColor,
                        style = Stroke(width = lineWidthPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }

            // Vertical bar scrubber handle
            drawRoundRect(
                color = waveColor,
                topLeft = Offset(hx - handleWidthPx / 2f, cy - handleHeightPx / 2f),
                size = Size(handleWidthPx, handleHeightPx),
                cornerRadius = CornerRadius(handleWidthPx / 2f, handleWidthPx / 2f)
            )
        }
    }
}

/**
 * 1-to-1 Compose port of exteraGram PlayerControlsView:
 * - Paused Play button: 72dp x 72dp circle (36dp radius)
 * - Playing Play button: 96dp x 72dp squircle (24dp radius; 16dp pressed)
 * - Prev/Next buttons: 56dp x 56dp circles (12dp radius when pressed)
 * - Expressive +15% width growth & neighbor squeeze on press
 * - Long-hold (>300ms) on Prev/Next triggers accelerated rewind/fast-forward (3x->6x->12x / 4x->7x->13x)
 */
@Composable
internal fun ExteraControlsRow(
    isPlaying: Boolean,
    buttonOrder: NowPlayingButtonOrder,
    tonalColor: Color,
    onTonalColor: Color,
    accentColor: Color,
    onAccentColor: Color,
    controlScale: Float,
    onSkipPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onHoldDirection: (direction: Int, start: Boolean, multiplier: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val echoXHaptics = LocalEchoXHaptics.current
    val scope = rememberCoroutineScope()
    val safeScale = controlScale.coerceIn(0.85f, 1.15f)

    var pressedButton by remember { mutableIntStateOf(-1) } // 0=prev, 1=play, 2=next

    val skipBase = 56.dp * safeScale
    val playBaseWidth = (if (isPlaying) 96.dp else 72.dp) * safeScale
    val playHeight = 72.dp * safeScale
    val growth = 0.15f

    val targetPrevW = when (pressedButton) {
        0 -> skipBase * (1f + growth)
        1 -> skipBase - playBaseWidth * growth / 2f
        else -> skipBase
    }
    val targetPlayW = when (pressedButton) {
        1 -> playBaseWidth * (1f + growth)
        0, 2 -> playBaseWidth - skipBase * growth
        else -> playBaseWidth
    }
    val targetNextW = when (pressedButton) {
        2 -> skipBase * (1f + growth)
        1 -> skipBase - playBaseWidth * growth / 2f
        else -> skipBase
    }

    val prevW by animateDpAsState(targetPrevW, ExpressiveMotion.tactileSpring(reducedMotion), label = "exteraPrevW")
    val playW by animateDpAsState(targetPlayW, ExpressiveMotion.tactileSpring(reducedMotion), label = "exteraPlayW")
    val nextW by animateDpAsState(targetNextW, ExpressiveMotion.tactileSpring(reducedMotion), label = "exteraNextW")

    val prevRadius by animateDpAsState(
        targetValue = if (pressedButton == 0) 12.dp else skipBase / 2f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "exteraPrevRadius"
    )
    val playRadius by animateDpAsState(
        targetValue = when {
            pressedButton == 1 -> 16.dp
            isPlaying -> 24.dp
            else -> playHeight / 2f
        },
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "exteraPlayRadius"
    )
    val nextRadius by animateDpAsState(
        targetValue = if (pressedButton == 2) 12.dp else skipBase / 2f,
        animationSpec = ExpressiveMotion.tactileSpring(reducedMotion),
        label = "exteraNextRadius"
    )

    val playInteraction = remember { MutableInteractionSource() }
    val playIsPressed by playInteraction.collectIsPressedAsState()
    if (playIsPressed && pressedButton != 1) {
        pressedButton = 1
    } else if (!playIsPressed && pressedButton == 1) {
        pressedButton = -1
    }

    @Composable
    fun HoldableSkipButton(
        buttonId: Int,
        direction: Int,
        width: Dp,
        cornerRadius: Dp,
        iconVector: androidx.compose.ui.graphics.vector.ImageVector,
        contentDescription: String,
        tag: String,
        onTap: () -> Unit
    ) {
        val interactionSource = remember { MutableInteractionSource() }
        val currentOnTap by rememberUpdatedState(onTap)
        val currentOnHoldDirection by rememberUpdatedState(onHoldDirection)
        Surface(
            shape = RoundedCornerShape(cornerRadius),
            color = tonalColor,
            modifier = Modifier
                .width(width)
                .height(skipBase)
                .clip(RoundedCornerShape(cornerRadius))
                .indication(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple()
                )
                .semantics(mergeDescendants = true) {
                    role = Role.Button
                    this.contentDescription = contentDescription
                    onClick(label = contentDescription) {
                        currentOnTap()
                        true
                    }
                }
                .pointerInput(buttonId, direction) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        val press = PressInteraction.Press(down.position)
                        val pressJob = scope.launch { interactionSource.emit(press) }
                        pressedButton = buttonId
                        var isHolding = false
                        var stage = 1
                        val holdJob = scope.launch {
                            delay(300L)
                            isHolding = true
                            echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            val m1 = if (direction < 0) 3f else 4f
                            currentOnHoldDirection(direction, true, m1)
                            delay(2000L)
                            if (isHolding) {
                                stage = 2
                                val m2 = if (direction < 0) 6f else 7f
                                currentOnHoldDirection(direction, true, m2)
                                delay(2000L)
                                if (isHolding) {
                                    stage = 3
                                    val m3 = if (direction < 0) 12f else 13f
                                    currentOnHoldDirection(direction, true, m3)
                                }
                            }
                        }
                        var canceled = false
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                                ?: event.changes.firstOrNull()
                            if (change == null || !change.pressed) break
                            val x = change.position.x
                            val y = change.position.y
                            if (!isHolding && (x < -12f || x > size.width + 12f || y < -12f || y > size.height + 12f)) {
                                canceled = true
                                break
                            }
                        }
                        holdJob.cancel()
                        val wasCanceled = canceled
                        scope.launch {
                            pressJob.join()
                            interactionSource.emit(
                                if (wasCanceled) PressInteraction.Cancel(press)
                                else PressInteraction.Release(press)
                            )
                        }
                        if (pressedButton == buttonId) pressedButton = -1
                        if (isHolding) {
                            val mult = when {
                                direction < 0 && stage <= 1 -> 3f
                                direction < 0 && stage == 2 -> 6f
                                direction < 0 -> 12f
                                stage <= 1 -> 4f
                                stage == 2 -> 7f
                                else -> 13f
                            }
                            currentOnHoldDirection(direction, false, mult)
                        } else if (!wasCanceled) {
                            echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            currentOnTap()
                        }
                    }
                }
                .testTag(tag)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = contentDescription,
                    tint = onTonalColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }

    val slots = remember(buttonOrder) { orderedTransportSlots(buttonOrder) }
    Row(
        modifier = modifier.testTag("extera_controls_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        slots.forEach { slot ->
            when (slot) {
                TransportSlot.PREVIOUS -> HoldableSkipButton(
                    buttonId = 0,
                    direction = -1,
                    width = prevW,
                    cornerRadius = prevRadius,
                    iconVector = Icons.Rounded.SkipPrevious,
                    contentDescription = "Previous track",
                    tag = "now_playing_previous",
                    onTap = onSkipPrevious
                )
                TransportSlot.PLAY_PAUSE -> Surface(
                    shape = RoundedCornerShape(playRadius),
                    color = accentColor,
                    modifier = Modifier
                        .width(playW)
                        .height(playHeight)
                        .clip(RoundedCornerShape(playRadius))
                        .clickable(
                            interactionSource = playInteraction,
                            indication = androidx.compose.material3.ripple(),
                            onClick = {
                                echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                onTogglePlayPause()
                            }
                        )
                        .testTag("now_playing_play_pause")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AnimatedContent(
                            targetState = isPlaying,
                            transitionSpec = {
                                (scaleIn(initialScale = 0.85f, animationSpec = ExpressiveMotion.snappyTween(160, reducedMotion = reducedMotion)) +
                                    fadeIn(ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion))) togetherWith
                                    (scaleOut(targetScale = 0.85f, animationSpec = ExpressiveMotion.snappyTween(120, reducedMotion = reducedMotion)) +
                                        fadeOut(ExpressiveMotion.snappyTween(120, reducedMotion = reducedMotion)))
                            },
                            label = "exteraPlayPauseIcon"
                        ) { playing ->
                            Icon(
                                imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (playing) "Pause" else "Play",
                                tint = onAccentColor,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
                TransportSlot.NEXT -> HoldableSkipButton(
                    buttonId = 2,
                    direction = 1,
                    width = nextW,
                    cornerRadius = nextRadius,
                    iconVector = Icons.Rounded.SkipNext,
                    contentDescription = "Next track",
                    tag = "now_playing_next",
                    onTap = onSkipNext
                )
            }
        }
    }
}

/**
 * 1-to-1 Speed Slider + Presets + Change Pitch Popup matching Screenshot 1 (`SpeedPitchMenuItem` + `showSpeedMenu`).
 */
@Composable
internal fun ExteraSpeedPopup(
    expanded: Boolean,
    currentSpeed: Float,
    changePitchEnabled: Boolean,
    palette: ExteraPlayerPalette,
    onSpeedChange: (Float) -> Unit,
    onToggleChangePitch: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!expanded) return
    val density = LocalDensity.current
    val presets = remember {
        listOf(
            0.5f to "Slow",
            1.0f to "Normal",
            1.2f to "Medium",
            1.5f to "Fast",
            1.7f to "Very fast",
            2.0f to "Super Fast"
        )
    }
    var sliderWidthPx by remember { mutableFloatStateOf(0f) }

    Popup(
        alignment = Alignment.BottomStart,
        offset = IntOffset(0, with(density) { (-56).dp.roundToPx() }),
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true)
    ) {
        Column(
            modifier = Modifier
                .width(236.dp)
                .testTag("extera_speed_popup"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top rounded speed slider pill matching Screenshot 1
            val fraction = ((currentSpeed - 0.5f) / 1.5f).coerceIn(0f, 1f)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.surfaceContainer,
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, palette.divider),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .onSizeChanged { sliderWidthPx = it.width.toFloat() }
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val w = sliderWidthPx.coerceAtLeast(1f)
                            val f = (offset.x / w).coerceIn(0f, 1f)
                            val s = (0.5f + f * 1.5f).let { ((it * 20f).roundToInt() / 20f) }.coerceIn(0.5f, 2.0f)
                            onSpeedChange(s)
                        }
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            val w = sliderWidthPx.coerceAtLeast(1f)
                            val f = (change.position.x / w).coerceIn(0f, 1f)
                            val s = (0.5f + f * 1.5f).let { ((it * 20f).roundToInt() / 20f) }.coerceIn(0.5f, 2.0f)
                            onSpeedChange(s)
                        }
                    }
                    .testTag("extera_speed_slider")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction.coerceAtLeast(0.28f))
                            .background(palette.textSecondary.copy(alpha = 0.42f))
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatExteraSpeed(currentSpeed),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.text
                        )
                    }
                }
            }

            // Menu list card: 6 presets + divider + Change Pitch toggle
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.surfaceContainer,
                shadowElevation = 12.dp,
                border = BorderStroke(1.dp, palette.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    presets.forEach { (presetSpeed, label) ->
                        val isSelected = abs(currentSpeed - presetSpeed) < 0.05f
                        val tint = if (isSelected) palette.textSecondary else palette.text
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .clickable {
                                    onSpeedChange(presetSpeed)
                                    onDismiss()
                                }
                                .padding(horizontal = 16.dp)
                                .testTag("extera_speed_preset_${formatExteraSpeed(presetSpeed)}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatExteraSpeed(presetSpeed),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = tint,
                                modifier = Modifier.widthIn(min = 42.dp)
                            )
                            Text(
                                text = label,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal,
                                color = tint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    HorizontalDivider(
                        color = palette.divider,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable { onToggleChangePitch() }
                            .padding(horizontal = 16.dp)
                            .testTag("extera_change_pitch_item"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = palette.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Change Pitch",
                                fontSize = 15.sp,
                                color = palette.text
                            )
                        }
                        if (changePitchEnabled) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Enabled",
                                tint = palette.text,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
