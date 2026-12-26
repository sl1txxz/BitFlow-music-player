package com.example.ui.glass

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.ui.theme.rememberReducedMotion

enum class LiquidGlassVariant {
    /** Deep smoked translucent glass with bright perimeter specular rim. */
    SMOKED,
    /** Bright milky pastel frosted glass (lavender/accent) with dark ink text/icons. */
    PASTEL_PILL,
    /** Soft warm peach pastel glass used on morphing FAB stack items & top capsules. */
    PASTEL_PEACH,
    /** Luminous aqua-pastel orb glass used on the long-press radial arc menu. */
    PASTEL_ORB
}

object GlassPressPhysics {
    fun <T> morphSpring(
        springPhysicsEnabled: Boolean = true,
        reducedMotion: Boolean = false
    ): FiniteAnimationSpec<T> = when {
        reducedMotion -> snap()
        springPhysicsEnabled -> spring(dampingRatio = 0.54f, stiffness = 480f)
        else -> tween(durationMillis = 180)
    }

    fun colorSpec(reducedMotion: Boolean = false): FiniteAnimationSpec<Color> =
        if (reducedMotion) snap() else spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 420f)
}

/**
 * Optical Liquid Glass surface.
 * When rendered above a [LiquidGlassBackdropHost], crops the exact underlying pixels from the
 * backdrop's offscreen [GraphicsLayer], applies blurred AGSL optical lens refraction + chromatic
 * bevel dispersion on API 33+ (RenderEffect blur on API 31-32), composites smoked/pastel frosted
 * tint, and finishes with a diagonal Fresnel specular rim border.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    variant: LiquidGlassVariant = LiquidGlassVariant.SMOKED,
    cornerRadius: Dp = 28.dp,
    shape: Shape = RoundedCornerShape(cornerRadius),
    tintOverride: Color? = null,
    sampleBackdrop: Boolean = true,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    role: Role? = if (onClick != null) Role.Button else null,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit
) {
    val appearance = LocalLiquidGlassAppearance.current
    val backdropState = LocalLiquidGlassBackdrop.current
    val insideBackdropRecording = LocalInsideBackdropRecording.current
    val reducedMotion = rememberReducedMotion()
    val density = LocalDensity.current

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (onClick != null && pressed && enabled) 0.94f else 1f,
        animationSpec = GlassPressPhysics.morphSpring(appearance.springPhysicsEnabled, reducedMotion),
        label = "glassSurfacePressScale"
    )

    var surfaceOriginInWindow by remember { mutableStateOf(Offset.Zero) }
    var surfaceSize by remember { mutableStateOf(IntSize.Zero) }
    val croppedLayer = rememberGraphicsLayer()

    val baseFillColor = tintOverride ?: when (variant) {
        LiquidGlassVariant.SMOKED ->
            appearance.smokedSurface.copy(alpha = appearance.effectiveOpacity.coerceIn(0.32f, 0.78f))
        LiquidGlassVariant.PASTEL_PILL ->
            appearance.pastelPillSurface.copy(alpha = (appearance.effectiveOpacity + 0.30f).coerceIn(0.68f, 0.92f))
        LiquidGlassVariant.PASTEL_PEACH ->
            appearance.pastelPeachSurface.copy(alpha = (appearance.effectiveOpacity + 0.28f).coerceIn(0.66f, 0.90f))
        LiquidGlassVariant.PASTEL_ORB ->
            appearance.pastelOrbSurface.copy(alpha = (appearance.effectiveOpacity + 0.22f).coerceIn(0.60f, 0.88f))
    }

    val animatedFill by animateColorAsState(
        targetValue = baseFillColor,
        animationSpec = GlassPressPhysics.colorSpec(reducedMotion),
        label = "glassSurfaceFill"
    )

    val cornerPx = with(density) { cornerRadius.toPx() }
    val blurPx = with(density) { appearance.effectiveBlurDp.dp.toPx() }
    val glassRenderEffect = remember(
        surfaceSize,
        cornerPx,
        blurPx,
        appearance.effectiveRefraction,
        appearance.effectiveRim
    ) {
        createLiquidGlassRenderEffect(
            widthPx = surfaceSize.width.toFloat(),
            heightPx = surfaceSize.height.toFloat(),
            cornerRadiusPx = cornerPx,
            blurRadiusPx = blurPx,
            refractionStrength = appearance.effectiveRefraction,
            rimIntensity = appearance.effectiveRim
        )
    }

    val rimBrush = remember(appearance.rimHighlightLight, appearance.rimHighlightDark, variant) {
        val topAlpha = if (variant == LiquidGlassVariant.SMOKED) 0.54f else 0.78f
        val midAlpha = if (variant == LiquidGlassVariant.SMOKED) 0.14f else 0.28f
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = topAlpha * appearance.effectiveRim.coerceIn(0.25f, 1f)),
                Color.White.copy(alpha = midAlpha * appearance.effectiveRim.coerceIn(0.25f, 1f)),
                Color.White.copy(alpha = (topAlpha * 0.65f) * appearance.effectiveRim.coerceIn(0.25f, 1f))
            )
        )
    }

    val sheenBrush = remember(variant) {
        when (variant) {
            LiquidGlassVariant.SMOKED -> Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.16f),
                    Color.Transparent,
                    Color.White.copy(alpha = 0.05f)
                )
            )
            else -> Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.36f),
                    Color.Transparent,
                    Color.Black.copy(alpha = 0.04f)
                )
            )
        }
    }

    val canSampleRealBackdrop = sampleBackdrop &&
        !insideBackdropRecording &&
        backdropState != null &&
        backdropState.hasRecordedContent &&
        glassRenderEffect != null

    val interactiveMod = if (onClick != null) {
        Modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                enabled = enabled,
                role = role,
                onClick = onClick
            )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .onGloballyPositioned { coords ->
                surfaceOriginInWindow = coords.positionInWindow()
            }
            .onSizeChanged { surfaceSize = it }
            .clip(shape)
            .border(BorderStroke(1.dp, rimBrush), shape)
            .then(interactiveMod),
        contentAlignment = contentAlignment
    ) {
        // Layer 1: Optical backdrop crop + blur + AGSL refraction
        if (canSampleRealBackdrop && backdropState != null) {
            Canvas(modifier = Modifier.matchParentSize()) {
                if (size.width >= 2f && size.height >= 2f) {
                    val relX = surfaceOriginInWindow.x - backdropState.hostOriginInWindow.x
                    val relY = surfaceOriginInWindow.y - backdropState.hostOriginInWindow.y
                    croppedLayer.renderEffect = glassRenderEffect
                    croppedLayer.record {
                        translate(left = -relX, top = -relY) {
                            drawLayer(backdropState.layer)
                        }
                    }
                    drawLayer(croppedLayer)
                }
            }
        }

        // Layer 2: Smoked/pastel frosted fill + specular top sheen
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(animatedFill)
                .background(sheenBrush)
        )

        // Layer 3: Sharp foreground glyphs & labels
        content()
    }
}

/**
 * Convenience animated pill/squircle morphing container matching the video's
 * Play/Pause (smoked square -> bright pastel capsule) and Skip (capsule -> squircle) physics.
 */
@Composable
fun MorphingLiquidGlassPill(
    isAccentActive: Boolean,
    cornerRadius: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    minWidth: Dp = 48.dp,
    minHeight: Dp = 48.dp,
    activeVariant: LiquidGlassVariant = LiquidGlassVariant.PASTEL_PILL,
    inactiveVariant: LiquidGlassVariant = LiquidGlassVariant.SMOKED,
    sampleBackdrop: Boolean = true,
    content: @Composable BoxScope.(contentColor: Color) -> Unit
) {
    val appearance = LocalLiquidGlassAppearance.current
    val reducedMotion = rememberReducedMotion()
    val animatedCorner by animateDpAsState(
        targetValue = cornerRadius,
        animationSpec = GlassPressPhysics.morphSpring(appearance.springPhysicsEnabled, reducedMotion),
        label = "morphingGlassCorner"
    )
    val variant = if (isAccentActive) activeVariant else inactiveVariant
    val contentColor by animateColorAsState(
        targetValue = when (variant) {
            LiquidGlassVariant.SMOKED -> appearance.onSmokedContent
            else -> appearance.onPastelInk
        },
        animationSpec = GlassPressPhysics.colorSpec(reducedMotion),
        label = "morphingGlassInk"
    )

    LiquidGlassSurface(
        modifier = modifier.defaultMinSize(minWidth = minWidth, minHeight = minHeight),
        variant = variant,
        cornerRadius = animatedCorner,
        sampleBackdrop = sampleBackdrop,
        onClick = onClick
    ) {
        content(contentColor)
    }
}
