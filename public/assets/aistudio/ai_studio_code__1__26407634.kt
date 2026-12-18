package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.StudioMainTab
import com.example.ui.theme.ExpressiveMotion

@Composable
fun FloatingPillNavBar(
  tabs: List<StudioMainTab>,
  currentTab: StudioMainTab,
  visible: Boolean,
  onSelectTab: (StudioMainTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  AnimatedVisibility(
    visible = visible,
    enter =
      slideInVertically(animationSpec = ExpressiveMotion.spatialFast()) { fullHeight ->
        fullHeight + (fullHeight / 2)
      } + fadeIn(animationSpec = ExpressiveMotion.effectsFloatFast()),
    exit =
      slideOutVertically(animationSpec = ExpressiveMotion.spatialFast()) { fullHeight ->
        fullHeight + (fullHeight / 2)
      } + fadeOut(animationSpec = ExpressiveMotion.effectsFloatFast()),
    modifier = modifier,
  ) {
    BoxWithConstraints(
      modifier = Modifier.navigationBarsPadding().padding(horizontal = 12.dp, vertical = 12.dp),
      contentAlignment = Alignment.Center,
    ) {
      val isCompactWidth = maxWidth < 380.dp
      val activeHorizontalPad = if (isCompactWidth) 12.dp else 14.dp
      val inactiveHorizontalPad = if (isCompactWidth) 11.dp else 13.dp

      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 6.dp,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f)),
        modifier = Modifier.testTag("floating_nav_bar"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(if (isCompactWidth) 2.dp else 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          tabs.forEach { tab ->
            val selected = tab == currentTab
            val pillColor by
              animateColorAsState(
                targetValue =
                  if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                animationSpec = ExpressiveMotion.effectsFast(),
                label = "pill_bg_${tab.name}",
              )
            val contentColor by
              animateColorAsState(
                targetValue =
                  if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = ExpressiveMotion.effectsFast(),
                label = "pill_fg_${tab.name}",
              )

            Surface(
              onClick = { onSelectTab(tab) },
              shape = CircleShape,
              color = pillColor,
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .height(48.dp)
                  .widthIn(min = 48.dp)
                  .animateContentSize(animationSpec = ExpressiveMotion.spatialFast())
                  .testTag(tab.testTag),
            ) {
              Row(
                modifier =
                  Modifier.padding(
                    horizontal = if (selected) activeHorizontalPad else inactiveHorizontalPad,
                  ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
              ) {
                Icon(
                  imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                  contentDescription = stringResource(tab.titleRes),
                  tint = contentColor,
                  modifier = Modifier.size(22.dp),
                )
                AnimatedVisibility(
                  visible = selected,
                  enter =
                    expandHorizontally(
                      animationSpec = ExpressiveMotion.spatialFast(),
                      expandFrom = Alignment.Start,
                    ) + fadeIn(animationSpec = ExpressiveMotion.effectsFloatFast()),
                  exit =
                    shrinkHorizontally(
                      animationSpec = ExpressiveMotion.spatialFast(),
                      shrinkTowards = Alignment.Start,
                    ) + fadeOut(animationSpec = ExpressiveMotion.effectsFloatFast()),
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                      text = stringResource(tab.titleRes),
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.Bold,
                      color = contentColor,
                      maxLines = 1,
                      softWrap = false,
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