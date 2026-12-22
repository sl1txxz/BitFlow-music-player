package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class HomeSectionId(
    val title: String,
    val description: String
) {
    BANNER(
        title = "Home Banner",
        description = "Hero welcome card and profile artwork"
    ),
    ACTION_BAR(
        title = "Quick Actions",
        description = "Search, shuffle, and library shortcuts"
    ),
    QUICK_PILLS(
        title = "Shortcuts",
        description = "Favorites, history, and top picks"
    ),
    SUGGESTIONS(
        title = "Suggestions",
        description = "Recommended tracks and mixes"
    ),
    RECENTLY_PLAYED(
        title = "Recently Played",
        description = "Your latest listening activity"
    ),
    TOP_ALBUMS(
        title = "Top Albums",
        description = "Most played and featured albums"
    ),
    TOP_ARTISTS(
        title = "Top Artists",
        description = "Artists across your library"
    ),
    ALL_SONGS(
        title = "All Songs",
        description = "Full track list on Home"
    );

    companion object {
        val defaultOrder: List<HomeSectionId> = entries.toList()

        fun normalizeOrder(rawOrder: List<HomeSectionId>): List<HomeSectionId> {
            val unique = rawOrder.distinct()
            val missing = entries.filterNot { it in unique }
            return unique + missing
        }

        fun decodeOrder(encoded: String?): List<HomeSectionId> {
            if (encoded.isNullOrBlank()) return defaultOrder
            val parsed = encoded.split(",")
                .mapNotNull { token ->
                    val clean = token.trim()
                    entries.firstOrNull { it.name.equals(clean, ignoreCase = true) }
                }
            return normalizeOrder(parsed)
        }

        fun encodeOrder(order: List<HomeSectionId>): String =
            normalizeOrder(order).joinToString(",") { it.name }

        fun decodeHidden(encoded: String?): Set<HomeSectionId> {
            if (encoded.isNullOrBlank()) return emptySet()
            return encoded.split(",")
                .mapNotNull { token ->
                    val clean = token.trim()
                    entries.firstOrNull { it.name.equals(clean, ignoreCase = true) }
                }
                .toSet()
        }

        fun encodeHidden(hidden: Set<HomeSectionId>): String =
            hidden.sortedBy { it.ordinal }.joinToString(",") { it.name }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeLayoutCustomizeSheet(
    sectionOrder: List<HomeSectionId>,
    hiddenSections: Set<HomeSectionId>,
    onMoveSection: (HomeSectionId, Int) -> Unit,
    onToggleSection: (HomeSectionId, Boolean) -> Unit,
    onResetLayout: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val ordered = HomeSectionId.normalizeOrder(sectionOrder)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier.testTag("home_layout_customize_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Customize Home Layout",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Reorder or hide sections shown on Home",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(
                    onClick = onResetLayout,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("home_layout_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(ordered, key = { _, section -> section.name }) { index, section ->
                    val isVisible = section !in hiddenSections
                    val canMoveUp = index > 0
                    val canMoveDown = index < ordered.lastIndex
                    val sectionKey = section.name.lowercase()

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = section.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isVisible) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    }
                                )
                                Text(
                                    text = section.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }

                            IconButton(
                                onClick = { onMoveSection(section, -1) },
                                enabled = canMoveUp,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_section_up_$sectionKey")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowUpward,
                                    contentDescription = "Move ${section.title} up"
                                )
                            }

                            IconButton(
                                onClick = { onMoveSection(section, 1) },
                                enabled = canMoveDown,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_section_down_$sectionKey")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDownward,
                                    contentDescription = "Move ${section.title} down"
                                )
                            }

                            Switch(
                                checked = isVisible,
                                onCheckedChange = { checked -> onToggleSection(section, checked) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_section_toggle_$sectionKey")
                            )
                        }
                    }
                }
            }
        }
    }
}
