package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.TopLevelDestination
import com.example.ui.isTopLevelSelected
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.rememberReducedMotion

@Composable
internal fun FloatingPillNavBar(
    tabs: List<TopLevelDestination>,
    currentRoute: String?,
    visible: Boolean,
    onSelectRoute: (String) -> Unit,
    modifier: Modifier = Modifier,
    applyNavigationBarsPadding: Boolean = true
) {
    val reducedMotion = rememberReducedMotion()
    val echoXHaptics = LocalEchoXHaptics.current
    val scrollState = rememberScrollState()
    val capsuleBounce = remember { Animatable(1f) }
    LaunchedEffect(currentRoute) {
        if (!reducedMotion && currentRoute != null) {
            capsuleBounce.snapTo(0.93f)
            capsuleBounce.animateTo(
                targetValue = 1f,
                animationSpec = ExpressiveMotion.pillSpatialSpring(reducedMotion = false)
            )
        } else {
            capsuleBounce.snapTo(1f)
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            animationSpec = ExpressiveMotion.pillSpatialSpring(reducedMotion)
        ) { fullHeight ->
            fullHeight + (fullHeight / 2)
        } + expandVertically(
            animationSpec = ExpressiveMotion.pillSpatialSpring(reducedMotion),
            expandFrom = Alignment.Bottom
        ) + fadeIn(animationSpec = ExpressiveMotion.effectsFloatFast(reducedMotion)),
        exit = slideOutVertically(
            animationSpec = ExpressiveMotion.spatialFast(reducedMotion)
        ) { fullHeight ->
            fullHeight + (fullHeight / 2)
        } + shrinkVertically(
            animationSpec = ExpressiveMotion.spatialFast(reducedMotion),
            shrinkTowards = Alignment.Bottom
        ) + fadeOut(animationSpec = ExpressiveMotion.effectsFloatFast(reducedMotion)),
        modifier = modifier
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .then(if (applyNavigationBarsPadding) Modifier.navigationBarsPadding() else Modifier)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            val isCompactWidth = maxWidth < 380.dp
            val activeHorizontalPad = if (isCompactWidth) 12.dp else 14.dp
            val inactiveHorizontalPad = if (isCompactWidth) 11.dp else 13.dp

            val customBg = LocalCustomBackgroundConfig.current
            Surface(
                shape = CircleShape,
                color = if (customBg.isActive) {
                    MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = (customBg.cardOpacity + 0.22f).coerceIn(0.45f, 0.94f))
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                tonalElevation = if (customBg.isActive) 0.dp else 6.dp,
                shadowElevation = 10.dp,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (customBg.isActive) Color.White.copy(alpha = 0.20f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f)
                ),
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = capsuleBounce.value
                        scaleY = capsuleBounce.value
                    }
                    .animateContentSize(animationSpec = ExpressiveMotion.pillSpatialSpring(reducedMotion))
                    .testTag("floating_bottom_nav")
            ) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(scrollState)
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .testTag("floating_bottom_nav_scroller"),
                    horizontalArrangement = Arrangement.spacedBy(if (isCompactWidth) 2.dp else 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        val selected = isTopLevelSelected(currentRoute, tab.route)
                        val pillColor by animateColorAsState(
                            targetValue = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                Color.Transparent
                            },
                            animationSpec = ExpressiveMotion.effectsFast(reducedMotion),
                            label = "pill_bg_${tab.route}"
                        )
                        val contentColor by animateColorAsState(
                            targetValue = if (selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            animationSpec = ExpressiveMotion.effectsFast(reducedMotion),
                            label = "pill_fg_${tab.route}"
                        )
                        val pillPop = remember { Animatable(1f) }
                        val iconBounce = remember { Animatable(1f) }
                        val iconTilt = remember { Animatable(0f) }
                        LaunchedEffect(selected) {
                            if (selected && !reducedMotion) {
                                pillPop.snapTo(0.84f)
                                pillPop.animateTo(
                                    targetValue = 1f,
                                    animationSpec = ExpressiveMotion.pillSpatialSpring(reducedMotion = false)
                                )
                            } else {
                                pillPop.snapTo(1f)
                            }
                        }
                        LaunchedEffect(selected) {
                            if (selected && !reducedMotion) {
                                iconBounce.snapTo(0.68f)
                                iconBounce.animateTo(
                                    targetValue = 1f,
                                    animationSpec = ExpressiveMotion.pillSpatialSpring(reducedMotion = false)
                                )
                            } else {
                                iconBounce.snapTo(1f)
                            }
                        }
                        LaunchedEffect(selected) {
                            if (selected && !reducedMotion) {
                                iconTilt.snapTo(-12f)
                                iconTilt.animateTo(
                                    targetValue = 0f,
                                    animationSpec = ExpressiveMotion.pillSpatialSpring(reducedMotion = false)
                                )
                            } else {
                                iconTilt.snapTo(0f)
                            }
                        }

                        Surface(
                            onClick = {
                                echoXHaptics.perform(EchoXHapticAction.TAB_SWITCH)
                                onSelectRoute(tab.route)
                            },
                            shape = CircleShape,
                            color = pillColor,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                                .widthIn(min = 48.dp)
                                .graphicsLayer {
                                    scaleX = pillPop.value
                                    scaleY = pillPop.value
                                }
                                .animateContentSize(animationSpec = ExpressiveMotion.pillSpatialSpring(reducedMotion))
                                .testTag(tab.testTag)
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = if (selected) activeHorizontalPad else inactiveHorizontalPad
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label,
                                    tint = contentColor,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .graphicsLayer {
                                            scaleX = iconBounce.value
                                            scaleY = iconBounce.value
                                            rotationZ = iconTilt.value
                                        }
                                )
                                AnimatedVisibility(
                                    visible = selected,
                                    enter = expandHorizontally(
                                        animationSpec = ExpressiveMotion.pillSpatialSpring(reducedMotion),
                                        expandFrom = Alignment.Start
                                    ) + fadeIn(animationSpec = ExpressiveMotion.effectsFloatFast(reducedMotion)),
                                    exit = shrinkHorizontally(
                                        animationSpec = ExpressiveMotion.pillSpatialSpring(reducedMotion),
                                        shrinkTowards = Alignment.Start
                                    ) + fadeOut(animationSpec = ExpressiveMotion.effectsFloatFast(reducedMotion))
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = contentColor,
                                            maxLines = 1,
                                            softWrap = false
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
