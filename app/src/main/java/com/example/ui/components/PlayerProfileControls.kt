package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.LocalEchoXHaptics
import com.example.ui.theme.NowPlayingLook
import com.example.ui.theme.rememberReducedMotion

/**
 * Horizontally scrollable row of tonal pill chips allowing the user to pick
 * any of the 9 Now Playing player profiles to customize independently.
 * A subtle dot indicates which player is currently active.
 */
@Composable
fun PlayerProfileSelectorRow(
    selectedLook: NowPlayingLook,
    activeLook: NowPlayingLook,
    onSelectLook: (NowPlayingLook) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "settings",
    enabled: Boolean = true,
    selectedContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    selectedContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    unselectedContainerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    unselectedContentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    activeDotColor: Color = MaterialTheme.colorScheme.primary,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    contentPadding: PaddingValues = PaddingValues(horizontal = 0.dp)
) {
    val listState = rememberLazyListState()
    val haptics = LocalEchoXHaptics.current
    val reducedMotion = rememberReducedMotion()
    val looks = NowPlayingLook.entries

    LaunchedEffect(selectedLook) {
        val index = looks.indexOf(selectedLook)
        if (index >= 0) {
            if (reducedMotion) {
                listState.scrollToItem(index)
            } else {
                listState.animateScrollToItem(index)
            }
        }
    }

    LazyRow(
        state = listState,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_player_selector_row")
    ) {
        items(looks, key = { it.name }) { look ->
            val isSelected = look == selectedLook
            val isActive = look == activeLook
            val containerColor by animateColorAsState(
                targetValue = if (isSelected) selectedContainerColor else unselectedContainerColor,
                animationSpec = if (reducedMotion) snap() else tween(durationMillis = 180),
                label = "playerChipContainer"
            )
            val contentColor by animateColorAsState(
                targetValue = if (isSelected) selectedContentColor else unselectedContentColor,
                animationSpec = if (reducedMotion) snap() else tween(durationMillis = 180),
                label = "playerChipContent"
            )
            val strokeColor = if (isSelected) activeDotColor.copy(alpha = 0.72f) else borderColor.copy(alpha = 0.45f)
            val chipDescription = buildString {
                append(look.label)
                if (isActive) append(", active player")
                if (isSelected) append(", currently editing")
            }

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .semantics {
                        selected = isSelected
                        contentDescription = chipDescription
                    }
                    .clickable(enabled = enabled) {
                        haptics.perform(EchoXHapticAction.TAB_SWITCH)
                        onSelectLook(look)
                    }
                    .testTag("${testTagPrefix}_player_chip_${look.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = containerColor,
                    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, strokeColor)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isActive) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) contentColor else activeDotColor)
                            )
                        }
                        Text(
                            text = look.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact action buttons for copying the selected player's settings to another
 * player or resetting only the selected player to defaults.
 */
@Composable
fun PlayerProfileQuickActionsRow(
    onCopyToClick: () -> Unit,
    onResetClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    copyTestTag: String = "settings_copy_player_button",
    resetTestTag: String = "settings_reset_player_button",
    showResetLabel: Boolean = true
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        TextButton(
            onClick = onCopyToClick,
            enabled = enabled,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag(copyTestTag)
        ) {
            Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = "Copy player settings",
                tint = if (enabled) accentColor else accentColor.copy(alpha = 0.45f),
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "Copy to…",
                color = if (enabled) accentColor else accentColor.copy(alpha = 0.45f),
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
        TextButton(
            onClick = onResetClick,
            enabled = enabled,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag(resetTestTag)
        ) {
            if (!showResetLabel) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = "Reset player settings",
                    tint = if (enabled) accentColor else accentColor.copy(alpha = 0.45f),
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Text(
                    text = "Reset",
                    color = if (enabled) accentColor else accentColor.copy(alpha = 0.45f),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Dialog listing the other 8 Now Playing looks so the user can copy the source
 * player's customization profile to one destination player.
 */
@Composable
fun CopyPlayerSettingsDialog(
    sourceLook: NowPlayingLook,
    activeLook: NowPlayingLook,
    onSelectTarget: (NowPlayingLook) -> Unit,
    onDismiss: () -> Unit
) {
    val destinations = NowPlayingLook.entries.filter { it != sourceLook }
    val haptics = LocalEchoXHaptics.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        title = {
            Text(
                text = "Copy ${sourceLook.label} settings to…",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .testTag("copy_player_settings_dialog"),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Replaces the chosen player's layout, artwork, controls, and toggle settings. Your custom background photo stays shared.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                destinations.forEach { target ->
                    val isActive = target == activeLook
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                haptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                                onSelectTarget(target)
                            }
                            .testTag("copy_target_${target.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = target.label,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (isActive) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "Active",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("copy_player_cancel_button")
            ) {
                Text("Cancel")
            }
        }
    )
}
