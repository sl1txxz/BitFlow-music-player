package com.example.ui.glass

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.ui.theme.AlbumArtPalette

@Stable
class LiquidGlassBackdropState internal constructor(
    val layer: GraphicsLayer
) {
    var hostOriginInWindow by mutableStateOf(Offset.Zero)
        internal set

    var hasRecordedContent by mutableStateOf(false)
        internal set
}

val LocalLiquidGlassBackdrop = staticCompositionLocalOf<LiquidGlassBackdropState?> { null }

/**
 * Prevents glass surfaces inside the recorded backdrop subtree from attempting to
 * read or draw [LiquidGlassBackdropState.layer] while it is actively recording.
 */
val LocalInsideBackdropRecording = staticCompositionLocalOf { false }

/**
 * Hosts the live blurred album-art canvas + scrollable screen content inside a recorded
 * offscreen [GraphicsLayer], and renders floating glass overlays as siblings above it so
 * every floating capsule, nav pill, radial orb, and FAB menu refracts the real pixels underneath.
 */
@Composable
fun LiquidGlassBackdropHost(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    backdrop: @Composable () -> Unit,
    recordedContent: @Composable () -> Unit,
    overlayContent: @Composable BoxScope.() -> Unit
) {
    if (!enabled) {
        Box(modifier = modifier.fillMaxSize()) {
            recordedContent()
            overlayContent()
        }
        return
    }

    val graphicsLayer = rememberGraphicsLayer()
    val backdropState = remember(graphicsLayer) { LiquidGlassBackdropState(graphicsLayer) }

    CompositionLocalProvider(LocalLiquidGlassBackdrop provides backdropState) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .onGloballyPositioned { coords ->
                    backdropState.hostOriginInWindow = coords.positionInWindow()
                }
        ) {
            CompositionLocalProvider(LocalInsideBackdropRecording provides true) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithContent {
                            if (size.width >= 1f && size.height >= 1f) {
                                graphicsLayer.record {
                                    this@drawWithContent.drawContent()
                                }
                                backdropState.hasRecordedContent = true
                                drawLayer(graphicsLayer)
                            } else {
                                drawContent()
                            }
                        }
                ) {
                    backdrop()
                    recordedContent()
                }
            }

            CompositionLocalProvider(LocalInsideBackdropRecording provides false) {
                overlayContent()
            }
        }
    }
}

/**
 * Vivid blurred album-art backdrop behind all screens when Liquid Glass Mode is active,
 * falling back to a rich multi-lobe ambient aurora canvas when no artwork is playing.
 */
@Composable
fun VividAlbumArtBackdropCanvas(
    artUri: String?,
    albumArtPalette: AlbumArtPalette?,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val baseBg = if (isDark) Color(0xFF0B0E17) else Color(0xFFEAF0F9)
    val rawPrimary = albumArtPalette?.vibrant ?: Color(0xFF5C6CF0)
    val rawAccent = albumArtPalette?.accent ?: Color(0xFF39B9CE)
    val rawWarm = albumArtPalette?.seed ?: Color(0xFFC47DD8)

    val c1 by animateColorAsState(
        targetValue = if (isDark) lerp(rawPrimary, Color(0xFF141928), 0.36f) else lerp(rawPrimary, Color(0xFFDFE8FF), 0.56f),
        animationSpec = tween(550),
        label = "glassBackdropC1"
    )
    val c2 by animateColorAsState(
        targetValue = if (isDark) lerp(rawAccent, Color(0xFF10202C), 0.32f) else lerp(rawAccent, Color(0xFFD9F3F8), 0.54f),
        animationSpec = tween(550),
        label = "glassBackdropC2"
    )
    val c3 by animateColorAsState(
        targetValue = if (isDark) lerp(rawWarm, Color(0xFF1E1326), 0.34f) else lerp(rawWarm, Color(0xFFF7E4ED), 0.56f),
        animationSpec = tween(550),
        label = "glassBackdropC3"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(c1.copy(alpha = 0.72f), baseBg, c2.copy(alpha = 0.65f))
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(c1.copy(alpha = 0.85f), Color.Transparent),
                    center = Offset(w * 0.20f, h * 0.22f),
                    radius = w.coerceAtLeast(h) * 0.55f
                ),
                center = Offset(w * 0.20f, h * 0.22f),
                radius = w.coerceAtLeast(h) * 0.55f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(c2.copy(alpha = 0.78f), Color.Transparent),
                    center = Offset(w * 0.85f, h * 0.48f),
                    radius = w.coerceAtLeast(h) * 0.52f
                ),
                center = Offset(w * 0.85f, h * 0.48f),
                radius = w.coerceAtLeast(h) * 0.52f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(c3.copy(alpha = 0.76f), Color.Transparent),
                    center = Offset(w * 0.32f, h * 0.84f),
                    radius = w.coerceAtLeast(h) * 0.50f
                ),
                center = Offset(w * 0.32f, h * 0.84f),
                radius = w.coerceAtLeast(h) * 0.50f
            )
        }

        if (!artUri.isNullOrBlank()) {
            val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Modifier.blur(radius = 34.dp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
            } else {
                Modifier
            }
            AsyncImage(
                model = remember(context, artUri) {
                    ImageRequest.Builder(context)
                        .data(artUri)
                        .crossfade(350)
                        .build()
                },
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .then(blurModifier)
            )
            // Keep rich saturation visible behind smoked glass while preventing unreadable glare
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = if (isDark) {
                                listOf(
                                    Color(0xFF0A0D14).copy(alpha = 0.42f),
                                    Color(0xFF0B0E17).copy(alpha = 0.54f),
                                    Color(0xFF07090F).copy(alpha = 0.66f)
                                )
                            } else {
                                listOf(
                                    Color.White.copy(alpha = 0.34f),
                                    Color(0xFFF3F6FC).copy(alpha = 0.42f),
                                    Color(0xFFEAF0F8).copy(alpha = 0.48f)
                                )
                            }
                        )
                    )
            )
        }
    }
}
