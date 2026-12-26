package com.example.ui.glass

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import com.example.ui.SonoraRoutes
import com.example.ui.TopLevelDestination
import com.example.ui.isTopLevelSelected
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.rememberReducedMotion
import kotlin.math.roundToInt

/**
 * Floating dark smoked Liquid Glass navigation capsule paired with a detached pastel
 * quick-action orb/squircle button (`Search` or `Add`), inspired by frames 00:22–00:25.
 * Supports tap switching plus smooth horizontal drag scrubbing across destinations.
 */
@Composable
internal fun GlassFloatingNavigationBar(
    tabs: List<TopLevelDestination>,
    currentRoute: String?,
    onSelectRoute: (String) -> Unit,
    visible: Boolean,
    onDetachedActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    applyNavigationBarsPadding: Boolean = true
) {
    val appearance = LocalLiquidGlassAppearance.current
    val reducedMotion = rememberReducedMotion()
    val echoXHaptics = LocalEchoXHaptics.current
    val density = LocalDensity.current

    val isLibrary = currentRoute == SonoraRoutes.ROUTE_LIBRARY
    val detachedIcon: ImageVector = if (isLibrary) Icons.Rounded.Add else Icons.Rounded.Search
    val detachedDesc = if (isLibrary) "Quick create or import" else "Search library"

    val selectedIndex = tabs.indexOfFirst { isTopLevelSelected(currentRoute, it.route) }.coerceAtLeast(0)

    AnimatedVisibility(
        visible = visible && tabs.isNotEmpty(),
        enter = fadeIn(ExpressiveMotion.snappyTween(220, reducedMotion = reducedMotion)) +
            slideInVertically(
                animationSpec = ExpressiveMotion.pillSpatialSpring(reducedMotion = reducedMotion),
                initialOffsetY = { it / 2 }
            ),
        exit = fadeOut(ExpressiveMotion.snappyTween(160, reducedMotion = reducedMotion)) +
            slideOutVertically(
                animationSpec = ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion),
                targetOffsetY = { it / 2 }
            ),
        modifier = modifier
            .fillMaxWidth()
            .then(if (applyNavigationBarsPadding) Modifier.navigationBarsPadding() else Modifier)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("floating_bottom_nav")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left/center floating smoked glass navigation capsule
            LiquidGlassSurface(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .widthIn(min = 240.dp, max = 380.dp)
                    .height(62.dp),
                variant = LiquidGlassVariant.SMOKED,
                cornerRadius = 31.dp,
                contentAlignment = Alignment.CenterStart
            ) {
                var isDragging by remember { mutableStateOf(false) }
                var dragFraction by remember { mutableFloatStateOf(selectedIndex.toFloat()) }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 5.dp, vertical = 5.dp)
                        .pointerInput(tabs.size, selectedIndex) {
                            detectHorizontalDragGestures(
                                onDragStart = { offset ->
                                    isDragging = true
                                    val tabW = (size.width.toFloat() / tabs.size.coerceAtLeast(1)).coerceAtLeast(1f)
                                    dragFraction = (offset.x / tabW - 0.5f).coerceIn(0f, (tabs.size - 1).toFloat())
                                },
                                onHorizontalDrag = { change, _ ->
                                    change.consume()
                                    val tabW = (size.width.toFloat() / tabs.size.coerceAtLeast(1)).coerceAtLeast(1f)
                                    val nextFrac = (change.position.x / tabW - 0.5f)
                                        .coerceIn(0f, (tabs.size - 1).toFloat())
                                    if (nextFrac.roundToInt() != dragFraction.roundToInt()) {
                                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                    }
                                    dragFraction = nextFrac
                                },
                                onDragEnd = {
                                    isDragging = false
                                    val snapped = dragFraction.roundToInt().coerceIn(0, tabs.lastIndex)
                                    val target = tabs[snapped]
                                    echoXHaptics.perform(EchoXHapticAction.TAB_SWITCH)
                                    onSelectRoute(target.route)
                                },
                                onDragCancel = {
                                    isDragging = false
                                }
                            )
                        }
                ) {
                    val slotWidth = maxWidth / tabs.size.coerceAtLeast(1)
                    val targetFloat = if (isDragging) dragFraction else selectedIndex.toFloat()
                    val animatedIndex by animateFloatAsState(
                        targetValue = targetFloat,
                        animationSpec = GlassPressPhysics.morphSpring(appearance.springPhysicsEnabled, reducedMotion),
                        label = "glassNavPillIndex"
                    )
                    val indicatorScale by animateFloatAsState(
                        targetValue = if (isDragging) 1.07f else 1f,
                        animationSpec = GlassPressPhysics.morphSpring(appearance.springPhysicsEnabled, reducedMotion),
                        label = "glassNavPillDragScale"
                    )

                    // Sliding pastel pill indicator behind the active tab
                    val offsetPx = with(density) { (slotWidth * animatedIndex).toPx() }
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(offsetPx.roundToInt(), 0) }
                            .width(slotWidth)
                            .fillMaxHeight()
                            .graphicsLayer {
                                scaleX = indicatorScale
                                scaleY = indicatorScale
                            }
                            .clip(RoundedCornerShape(26.dp))
                            .background(appearance.pastelPillSurface.copy(alpha = 0.88f))
                    )

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        tabs.forEachIndexed { idx, tab ->
                            val isActive = idx == selectedIndex
                            val iconColor by animateColorAsState(
                                targetValue = if (isActive) appearance.onPastelInk else appearance.onSmokedContent.copy(alpha = 0.88f),
                                animationSpec = GlassPressPhysics.colorSpec(reducedMotion),
                                label = "glassNavTabInk"
                            )
                            val interactionSource = remember { MutableInteractionSource() }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(26.dp))
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = null,
                                        onClick = {
                                            echoXHaptics.perform(EchoXHapticAction.TAB_SWITCH)
                                            onSelectRoute(tab.route)
                                        }
                                    )
                                    .testTag(tab.testTag),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (isActive) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label,
                                    tint = iconColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = tab.label,
                                    color = iconColor,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.5.sp,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Detached right-side bright pastel glass action button (Search / Add)
            val detachedCorner by animateDpAsState(
                targetValue = if (isLibrary) 20.dp else 30.dp,
                animationSpec = GlassPressPhysics.morphSpring(appearance.springPhysicsEnabled, reducedMotion),
                label = "glassDetachedCorner"
            )
            LiquidGlassSurface(
                modifier = Modifier
                    .size(58.dp)
                    .testTag("glass_detached_action_button"),
                variant = LiquidGlassVariant.PASTEL_PILL,
                cornerRadius = detachedCorner,
                onClick = {
                    echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                    onDetachedActionClick()
                }
            ) {
                Icon(
                    imageVector = detachedIcon,
                    contentDescription = detachedDesc,
                    tint = appearance.onPastelInk,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
