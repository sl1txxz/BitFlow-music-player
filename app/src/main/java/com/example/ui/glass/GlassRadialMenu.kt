package com.example.ui.glass

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.rememberReducedMotion
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Immutable
data class RadialMenuAction(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Immutable
internal data class ActiveRadialMenuRequest(
    val anchorInWindow: Offset,
    val title: String,
    val actions: List<RadialMenuAction>
)

@Stable
class LiquidGlassRadialController {
    internal var activeRequest by mutableStateOf<ActiveRadialMenuRequest?>(null)
        private set

    val isVisible: Boolean
        get() = activeRequest != null

    fun show(
        anchorInWindow: Offset,
        title: String,
        actions: List<RadialMenuAction>
    ) {
        if (actions.isEmpty()) return
        activeRequest = ActiveRadialMenuRequest(
            anchorInWindow = anchorInWindow,
            title = title,
            actions = actions.take(4)
        )
    }

    fun dismiss() {
        activeRequest = null
    }
}

val LocalLiquidGlassRadialController = staticCompositionLocalOf<LiquidGlassRadialController?> { null }

/**
 * Hosts the long-press radial arc glass menu in the top overlay layer so its pastel orbs
 * sit directly above and sample the live blurred album-art & screen content (video 00:16–00:21).
 */
@Composable
fun LiquidGlassRadialMenuHost(
    modifier: Modifier = Modifier,
    controller: LiquidGlassRadialController = remember { LiquidGlassRadialController() },
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLiquidGlassRadialController provides controller) {
        Box(modifier = modifier.fillMaxSize()) {
            content()
            LiquidGlassRadialOverlay(controller = controller)
        }
    }
}

/**
 * Renders the active radial arc glass menu overlay using [controller].
 * Place inside [LiquidGlassBackdropHost]'s `overlayContent` so each pastel orb crops,
 * blurs, and refracts the live recorded layer underneath.
 */
@Composable
fun LiquidGlassRadialOverlay(
    controller: LiquidGlassRadialController,
    modifier: Modifier = Modifier
) {
    var hostOriginInWindow by remember { mutableStateOf(Offset.Zero) }
    val request = controller.activeRequest
    BackHandler(enabled = request != null) {
        controller.dismiss()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                hostOriginInWindow = coords.positionInWindow()
            }
    ) {
        AnimatedVisibility(
            visible = request != null,
            enter = fadeIn() + scaleIn(initialScale = 0.88f),
            exit = fadeOut() + scaleOut(targetScale = 0.90f)
        ) {
            if (request != null) {
                RadialArcOverlay(
                    request = request,
                    hostOriginInWindow = hostOriginInWindow,
                    onDismiss = controller::dismiss
                )
            }
        }
    }
}

@Composable
private fun RadialArcOverlay(
    request: ActiveRadialMenuRequest,
    hostOriginInWindow: Offset,
    onDismiss: () -> Unit
) {
    val appearance = LocalLiquidGlassAppearance.current
    val reducedMotion = rememberReducedMotion()
    val echoXHaptics = LocalEchoXHaptics.current
    val density = LocalDensity.current

    var hoveredIndex by remember(request) { mutableStateOf<Int?>(null) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.34f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .testTag("glass_radial_menu_overlay")
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val edgeMarginPx = with(density) { 108.dp.toPx() }
        val radiusPx = with(density) { 86.dp.toPx() }
        val orbSizeDp = 54.dp
        val orbHalfPx = with(density) { (orbSizeDp / 2f).toPx() }

        val rawX = (request.anchorInWindow.x - hostOriginInWindow.x).coerceIn(edgeMarginPx, (widthPx - edgeMarginPx).coerceAtLeast(edgeMarginPx))
        val rawY = (request.anchorInWindow.y - hostOriginInWindow.y).coerceIn(edgeMarginPx, (heightPx - edgeMarginPx).coerceAtLeast(edgeMarginPx))
        val center = Offset(rawX, rawY)

        // Fan orbs around an upper-right/upper-left arc that fits cleanly on screen
        val baseStartDeg = when {
            rawX > widthPx * 0.65f -> -165.0
            rawX < widthPx * 0.35f -> -85.0
            else -> -140.0
        }
        val sweepStepDeg = 46.0
        val orbCenters = remember(request, center, baseStartDeg, radiusPx) {
            request.actions.indices.map { i ->
                val rad = Math.toRadians(baseStartDeg + i * sweepStepDeg)
                Offset(
                    x = center.x + (radiusPx * cos(rad)).toFloat(),
                    y = center.y + (radiusPx * sin(rad)).toFloat()
                )
            }
        }

        // Support drag-hover anywhere across the overlay to preview & trigger orbs smoothly
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(orbCenters, request) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            val pos = event.changes.firstOrNull()?.position ?: continue
                            val hitThreshold = with(density) { 42.dp.toPx() }
                            var nearest: Int? = null
                            var bestDist = Float.MAX_VALUE
                            orbCenters.forEachIndexed { idx, orbPos ->
                                val d = hypot(pos.x - orbPos.x, pos.y - orbPos.y)
                                if (d < hitThreshold && d < bestDist) {
                                    bestDist = d
                                    nearest = idx
                                }
                            }
                            if (nearest != hoveredIndex) {
                                hoveredIndex = nearest
                                if (nearest != null) {
                                    echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                }
                            }
                        }
                    }
                }
        )

        // Active tooltip pill above anchor
        val activeAction = hoveredIndex?.let { request.actions.getOrNull(it) }
        val badgeText = activeAction?.label ?: request.title
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = appearance.smokedSurface.copy(alpha = 0.86f),
            modifier = Modifier
                .offset {
                    IntOffset(
                        (center.x - orbHalfPx * 2f).roundToInt().coerceIn(24, (widthPx - 220f).roundToInt().coerceAtLeast(24)),
                        (center.y + orbHalfPx + with(density) { 18.dp.toPx() }).roundToInt()
                    )
                }
        ) {
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
            )
        }

        // Central touch/dismiss orb
        LiquidGlassSurface(
            modifier = Modifier
                .offset {
                    IntOffset(
                        (center.x - orbHalfPx).roundToInt(),
                        (center.y - orbHalfPx).roundToInt()
                    )
                }
                .size(orbSizeDp),
            variant = LiquidGlassVariant.SMOKED,
            cornerRadius = orbSizeDp / 2f,
            onClick = onDismiss
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Dismiss radial menu",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }

        // 4 floating pastel-aqua radial glass orbs (circle -> expanded rounded squircle on hover)
        request.actions.forEachIndexed { idx, action ->
            val orbCenter = orbCenters[idx]
            val isHovered = hoveredIndex == idx
            val orbCorner by animateDpAsState(
                targetValue = if (isHovered) 16.dp else orbSizeDp / 2f,
                animationSpec = GlassPressPhysics.morphSpring(appearance.springPhysicsEnabled, reducedMotion),
                label = "radialOrbCorner"
            )
            val orbScale by animateFloatAsState(
                targetValue = if (isHovered) 1.18f else 1.0f,
                animationSpec = GlassPressPhysics.morphSpring(appearance.springPhysicsEnabled, reducedMotion),
                label = "radialOrbScale"
            )

            Column(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (orbCenter.x - orbHalfPx).roundToInt(),
                            (orbCenter.y - orbHalfPx).roundToInt()
                        )
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LiquidGlassSurface(
                    modifier = Modifier
                        .size(orbSizeDp)
                        .graphicsLayer {
                            scaleX = orbScale
                            scaleY = orbScale
                        }
                        .testTag("glass_radial_orb_${action.id}"),
                    variant = if (isHovered) LiquidGlassVariant.PASTEL_PILL else LiquidGlassVariant.PASTEL_ORB,
                    cornerRadius = orbCorner,
                    onClick = {
                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                        onDismiss()
                        action.onClick()
                    }
                ) {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = action.label,
                        tint = appearance.onPastelInk,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.height(2.dp))
            }
        }
    }
}
