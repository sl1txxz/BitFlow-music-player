package com.example.ui.glass

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.rememberReducedMotion
import kotlin.math.roundToInt

/**
 * Connected dark-to-bright segmented glass capsule strip matching video 00:26–00:30
 * (`0.5× / 1× / 2× / 5×`), featuring a dark smoked container, sliding bright pastel
 * frosted pill indicator with dark ink, and smooth horizontal drag scrubbing.
 */
@Composable
fun <T> LiquidGlassSegmentedStrip(
    items: List<T>,
    selectedItem: T,
    labelProvider: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    sampleBackdrop: Boolean = false,
    testTagProvider: ((T) -> String)? = null
) {
    if (items.isEmpty()) return
    val appearance = LocalLiquidGlassAppearance.current
    val reducedMotion = rememberReducedMotion()
    val echoXHaptics = LocalEchoXHaptics.current
    val density = LocalDensity.current

    val selectedIndex = items.indexOf(selectedItem).coerceAtLeast(0)

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        variant = LiquidGlassVariant.SMOKED,
        cornerRadius = 25.dp,
        sampleBackdrop = sampleBackdrop
    ) {
        var isDragging by remember { mutableStateOf(false) }
        var dragFraction by remember { mutableFloatStateOf(selectedIndex.toFloat()) }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
                .pointerInput(items.size, selectedIndex) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            val slotW = (size.width.toFloat() / items.size.coerceAtLeast(1)).coerceAtLeast(1f)
                            dragFraction = (offset.x / slotW - 0.5f).coerceIn(0f, (items.size - 1).toFloat())
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val slotW = (size.width.toFloat() / items.size.coerceAtLeast(1)).coerceAtLeast(1f)
                            val next = (change.position.x / slotW - 0.5f).coerceIn(0f, (items.size - 1).toFloat())
                            if (next.roundToInt() != dragFraction.roundToInt()) {
                                echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                onSelect(items[next.roundToInt()])
                            }
                            dragFraction = next
                        },
                        onDragEnd = {
                            isDragging = false
                            val snapped = dragFraction.roundToInt().coerceIn(0, items.lastIndex)
                            onSelect(items[snapped])
                        },
                        onDragCancel = { isDragging = false }
                    )
                }
        ) {
            val slotWidth = maxWidth / items.size
            val targetIdx = if (isDragging) dragFraction else selectedIndex.toFloat()
            val animatedIdx by animateFloatAsState(
                targetValue = targetIdx,
                animationSpec = GlassPressPhysics.morphSpring(appearance.springPhysicsEnabled, reducedMotion),
                label = "segmentedStripIndicator"
            )
            val indicatorRadius by animateDpAsState(
                targetValue = if (isDragging) 16.dp else 21.dp,
                animationSpec = GlassPressPhysics.morphSpring(appearance.springPhysicsEnabled, reducedMotion),
                label = "segmentedStripCorner"
            )
            val offsetPx = with(density) { (slotWidth * animatedIdx).toPx() }

            // Bright pastel frosted active pill
            Box(
                modifier = Modifier
                    .offset { IntOffset(offsetPx.roundToInt(), 0) }
                    .width(slotWidth)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(indicatorRadius))
                    .background(appearance.pastelPeachSurface.copy(alpha = 0.92f))
            )

            Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                items.forEachIndexed { idx, item ->
                    val isSelected = idx == selectedIndex
                    val ink by animateColorAsState(
                        targetValue = if (isSelected) appearance.onPastelInk else appearance.onSmokedContent.copy(alpha = 0.88f),
                        animationSpec = GlassPressPhysics.colorSpec(reducedMotion),
                        label = "segmentedStripText"
                    )
                    val interaction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(21.dp))
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                                onClick = {
                                    echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                    onSelect(item)
                                }
                            )
                            .let { mod ->
                                val tag = testTagProvider?.invoke(item)
                                if (tag != null) mod.testTag(tag) else mod
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = labelProvider(item),
                            color = ink,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Immutable
data class GlassMorphStackAction(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

/**
 * Morphing `+` squircle glass button that unfolds upward into stacked frosted pastel
 * action pills above a dark smoked `×` dismiss orb (matching video frames 00:08–00:12).
 */
@Composable
fun LiquidGlassMorphingStackMenu(
    actions: List<GlassMorphStackAction>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    collapsedTestTag: String = "glass_morph_fab",
    sampleBackdrop: Boolean = true
) {
    if (actions.isEmpty()) return
    val appearance = LocalLiquidGlassAppearance.current
    val reducedMotion = rememberReducedMotion()
    val echoXHaptics = LocalEchoXHaptics.current

    BackHandler(enabled = expanded) {
        onExpandedChange(false)
    }

    val fabCorner by animateDpAsState(
        targetValue = if (expanded) 24.dp else 20.dp,
        animationSpec = GlassPressPhysics.morphSpring(appearance.springPhysicsEnabled, reducedMotion),
        label = "morphStackCorner"
    )
    val iconRotation by animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        animationSpec = GlassPressPhysics.morphSpring(appearance.springPhysicsEnabled, reducedMotion),
        label = "morphStackIconRot"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom) + scaleIn(initialScale = 0.85f),
            exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom) + scaleOut(targetScale = 0.88f)
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                actions.forEach { action ->
                    LiquidGlassSurface(
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("glass_stack_action_${action.id}"),
                        variant = LiquidGlassVariant.PASTEL_PEACH,
                        cornerRadius = 24.dp,
                        sampleBackdrop = sampleBackdrop,
                        onClick = {
                            echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onExpandedChange(false)
                            action.onClick()
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = action.icon,
                                contentDescription = action.label,
                                tint = appearance.onPastelInk,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = action.label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = appearance.onPastelInk,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Bottom trigger/dismiss orb: bright pastel '+' squircle -> dark smoked 'x' circle
        LiquidGlassSurface(
            modifier = Modifier
                .size(if (expanded) 48.dp else 56.dp)
                .testTag(collapsedTestTag),
            variant = if (expanded) LiquidGlassVariant.SMOKED else LiquidGlassVariant.PASTEL_PEACH,
            cornerRadius = fabCorner,
            sampleBackdrop = sampleBackdrop,
            onClick = {
                echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                onExpandedChange(!expanded)
            }
        ) {
            Icon(
                imageVector = if (expanded) Icons.Rounded.Close else Icons.Rounded.Add,
                contentDescription = if (expanded) "Close actions menu" else "Open quick actions",
                tint = if (expanded) appearance.onSmokedContent else appearance.onPastelInk,
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer { rotationZ = iconRotation }
            )
        }
    }
}
