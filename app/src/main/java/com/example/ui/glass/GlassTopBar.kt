package com.example.ui.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EchoXHapticAction
import com.example.ui.theme.LocalEchoXHaptics

/**
 * Floating top glass capsule bar (`≡` leading menu/filter + pastel title chip + subtitle)
 * paired with a detached circular `...` glass button (video 00:13–00:15).
 * Positioned as an overlay so list content scrolls visibly underneath and refracts through it.
 */
@Composable
fun LiquidGlassTopBar(
    title: String,
    subtitle: String? = null,
    leadingIcon: ImageVector = Icons.Rounded.Menu,
    leadingContentDescription: String = "Menu",
    onLeadingClick: () -> Unit,
    trailingIcon: ImageVector = Icons.Rounded.MoreHoriz,
    trailingContentDescription: String = "Options",
    onTrailingClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingTestTag: String? = null,
    trailingTestTag: String? = null,
    secondaryActionIcon: ImageVector? = null,
    secondaryActionContentDescription: String? = null,
    secondaryActionTestTag: String? = null,
    onSecondaryActionClick: (() -> Unit)? = null,
    applyStatusBarsPadding: Boolean = false
) {
    val appearance = LocalLiquidGlassAppearance.current
    val echoXHaptics = LocalEchoXHaptics.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (applyStatusBarsPadding) Modifier.statusBarsPadding() else Modifier)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Floating smoked capsule combining leading filter/menu icon and pastel title chip
        LiquidGlassSurface(
            modifier = Modifier
                .weight(1f, fill = false)
                .height(52.dp),
            variant = LiquidGlassVariant.SMOKED,
            cornerRadius = 26.dp,
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(appearance.pastelPeachSurface.copy(alpha = 0.88f))
                        .clickable {
                            echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                            onLeadingClick()
                        }
                        .then(if (leadingTestTag != null) Modifier.testTag(leadingTestTag) else Modifier),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = leadingContentDescription,
                        tint = appearance.onPastelInk,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .background(appearance.pastelPeachSurface.copy(alpha = 0.90f))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = appearance.onPastelInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = appearance.onPastelInk.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Spacer(Modifier.width(2.dp))
            }
        }

        Spacer(Modifier.width(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (secondaryActionIcon != null && onSecondaryActionClick != null) {
                LiquidGlassSurface(
                    modifier = Modifier
                        .size(48.dp)
                        .then(if (secondaryActionTestTag != null) Modifier.testTag(secondaryActionTestTag) else Modifier),
                    variant = LiquidGlassVariant.SMOKED,
                    cornerRadius = 24.dp,
                    onClick = {
                        echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                        onSecondaryActionClick()
                    }
                ) {
                    Icon(
                        imageVector = secondaryActionIcon,
                        contentDescription = secondaryActionContentDescription ?: "Quick action",
                        tint = appearance.onSmokedContent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Detached circular pastel '...' glass orb
            LiquidGlassSurface(
                modifier = Modifier
                    .size(48.dp)
                    .then(if (trailingTestTag != null) Modifier.testTag(trailingTestTag) else Modifier),
                variant = LiquidGlassVariant.PASTEL_PEACH,
                cornerRadius = 24.dp,
                onClick = {
                    echoXHaptics.perform(EchoXHapticAction.CONTROL_TOGGLE)
                    onTrailingClick()
                }
            ) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = trailingContentDescription,
                    tint = appearance.onPastelInk,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
