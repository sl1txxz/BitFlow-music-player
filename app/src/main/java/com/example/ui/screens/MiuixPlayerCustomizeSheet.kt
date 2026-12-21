package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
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
import com.example.data.preferences.NowPlayingBackdropStyle
import com.example.ui.components.ExpressiveConnectedButtonGroup
import com.example.ui.theme.LocalIsMiuixUi
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiuixPlayerCustomizeSheet(
    backdropStyle: NowPlayingBackdropStyle,
    onBackdropStyleChange: (NowPlayingBackdropStyle) -> Unit,
    albumArtScale: Float = 1.0f,
    onAlbumArtScaleChange: (Float) -> Unit = {},
    albumArtHorizontalAlign: Float = 0f,
    onAlbumArtHorizontalAlignChange: (Float) -> Unit = {},
    albumArtVerticalAlign: Float = 0f,
    onAlbumArtVerticalAlignChange: (Float) -> Unit = {},
    artCornerRadiusDp: Float,
    onArtCornerRadiusDpChange: (Float) -> Unit,
    titleScale: Float,
    onTitleScaleChange: (Float) -> Unit,
    lyricsTextScale: Float,
    onLyricsTextScaleChange: (Float) -> Unit,
    showAmbientGlow: Boolean,
    onShowAmbientGlowChange: (Boolean) -> Unit,
    showArtShadow: Boolean,
    onShowArtShadowChange: (Boolean) -> Unit,
    playPauseArtZoom: Boolean,
    onPlayPauseArtZoomChange: (Boolean) -> Unit,
    showArtistName: Boolean,
    onShowArtistNameChange: (Boolean) -> Unit,
    showAlbumName: Boolean,
    onShowAlbumNameChange: (Boolean) -> Unit,
    showFavoriteButton: Boolean,
    onShowFavoriteButtonChange: (Boolean) -> Unit,
    showSeekTimes: Boolean,
    onShowSeekTimesChange: (Boolean) -> Unit,
    showRemainingTime: Boolean,
    onShowRemainingTimeChange: (Boolean) -> Unit,
    showVolumeSlider: Boolean,
    onShowVolumeSliderChange: (Boolean) -> Unit,
    showBottomDock: Boolean,
    onShowBottomDockChange: (Boolean) -> Unit,
    showLyricsPreview: Boolean = true,
    onShowLyricsPreviewChange: (Boolean) -> Unit = {},
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isMiuix = LocalIsMiuixUi.current
    val containerColor = if (isMiuix) {
        MiuixTheme.colorScheme.surfaceContainerHigh
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = containerColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp)
                .testTag("miuix_player_customize_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Customize Player",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = onReset,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("miuix_customize_reset_button")
                ) {
                    Text("Reset")
                }
            }

            Text(
                text = "Backdrop Style",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ExpressiveConnectedButtonGroup(
                items = NowPlayingBackdropStyle.entries,
                selectedItem = backdropStyle,
                labelProvider = { it.label },
                onSelect = onBackdropStyleChange,
                testTagProvider = { "miuix_customize_backdrop_${it.name.lowercase()}" },
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                unselectedContentColor = MaterialTheme.colorScheme.onSurface
            )

            MiuixCustomizeSliderRow(
                label = "Album Art Size",
                valueLabel = "${(albumArtScale.coerceIn(0.55f, 1.50f) * 100f).roundToInt()}%",
                value = albumArtScale.coerceIn(0.55f, 1.50f),
                valueRange = 0.55f..1.50f,
                onValueChange = { raw ->
                    onAlbumArtScaleChange(((raw * 20f).roundToInt() / 20f).coerceIn(0.55f, 1.50f))
                },
                testTag = "miuix_customize_art_size_slider"
            )
            Text(
                text = "Tip: Pinch the album artwork directly to resize",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            MiuixCustomizeSliderRow(
                label = "Album Art Horizontal Alignment",
                valueLabel = formatArtAlignLabel(albumArtHorizontalAlign, "Left", "Right"),
                value = albumArtHorizontalAlign.coerceIn(-1f, 1f),
                valueRange = -1f..1f,
                onValueChange = { raw ->
                    onAlbumArtHorizontalAlignChange(((raw * 20f).roundToInt() / 20f).coerceIn(-1f, 1f))
                },
                testTag = "miuix_customize_art_h_align_slider"
            )

            MiuixCustomizeSliderRow(
                label = "Album Art Vertical Alignment",
                valueLabel = formatArtAlignLabel(albumArtVerticalAlign, "Top", "Bottom"),
                value = albumArtVerticalAlign.coerceIn(-1f, 1f),
                valueRange = -1f..1f,
                onValueChange = { raw ->
                    onAlbumArtVerticalAlignChange(((raw * 20f).roundToInt() / 20f).coerceIn(-1f, 1f))
                },
                testTag = "miuix_customize_art_v_align_slider"
            )

            MiuixCustomizeSliderRow(
                label = "Artwork Corner Radius",
                valueLabel = "${artCornerRadiusDp.roundToInt()} dp",
                value = artCornerRadiusDp.coerceIn(0f, 48f),
                valueRange = 0f..48f,
                onValueChange = { raw ->
                    onArtCornerRadiusDpChange(((raw / 2f).roundToInt() * 2f).coerceIn(0f, 48f))
                },
                testTag = "miuix_customize_art_radius_slider"
            )

            MiuixCustomizeSliderRow(
                label = "Title Size",
                valueLabel = "${(titleScale.coerceIn(0.85f, 1.25f) * 100f).roundToInt()}%",
                value = titleScale.coerceIn(0.85f, 1.25f),
                valueRange = 0.85f..1.25f,
                onValueChange = { raw ->
                    onTitleScaleChange(((raw * 20f).roundToInt() / 20f).coerceIn(0.85f, 1.25f))
                },
                testTag = "miuix_customize_title_scale_slider"
            )

            MiuixCustomizeSliderRow(
                label = "Lyrics Text Size",
                valueLabel = "${(lyricsTextScale.coerceIn(0.85f, 1.35f) * 100f).roundToInt()}%",
                value = lyricsTextScale.coerceIn(0.85f, 1.35f),
                valueRange = 0.85f..1.35f,
                onValueChange = { raw ->
                    onLyricsTextScaleChange(((raw * 20f).roundToInt() / 20f).coerceIn(0.85f, 1.35f))
                },
                testTag = "miuix_customize_lyrics_scale_slider"
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            MiuixCustomizeToggleRow("Show Ambient Glow", showAmbientGlow, "miuix_toggle_ambient_glow", onShowAmbientGlowChange)
            MiuixCustomizeToggleRow("Artwork Shadow", showArtShadow, "miuix_toggle_art_shadow", onShowArtShadowChange)
            MiuixCustomizeToggleRow("Play/Pause Artwork Zoom", playPauseArtZoom, "miuix_toggle_art_zoom", onPlayPauseArtZoomChange)
            MiuixCustomizeToggleRow("Show Artist Name", showArtistName, "miuix_toggle_artist_name", onShowArtistNameChange)
            MiuixCustomizeToggleRow("Show Album Name", showAlbumName, "miuix_toggle_album_name", onShowAlbumNameChange)
            MiuixCustomizeToggleRow("Show Favorite Button", showFavoriteButton, "miuix_toggle_favorite_button", onShowFavoriteButtonChange)
            MiuixCustomizeToggleRow("Show Seek Timestamps", showSeekTimes, "miuix_toggle_seek_times", onShowSeekTimesChange)
            MiuixCustomizeToggleRow("Show Remaining Time (-m:ss)", showRemainingTime, "miuix_toggle_remaining_time", onShowRemainingTimeChange)
            MiuixCustomizeToggleRow("Show Volume Slider", showVolumeSlider, "miuix_toggle_volume_slider", onShowVolumeSliderChange)
            MiuixCustomizeToggleRow("Show Bottom Action Dock", showBottomDock, "miuix_toggle_bottom_dock", onShowBottomDockChange)
            MiuixCustomizeToggleRow("Show Lyrics Preview", showLyricsPreview, "miuix_toggle_lyrics_preview", onShowLyricsPreviewChange)
        }
    }
}

@Composable
private fun MiuixCustomizeSliderRow(
    label: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}

@Composable
private fun MiuixCustomizeToggleRow(
    label: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
