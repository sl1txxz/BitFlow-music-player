package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.preferences.NowPlayingBackdropStyle
import com.example.ui.components.ExpressiveConnectedButtonGroup
import com.example.ui.components.PlayerProfileQuickActionsRow
import com.example.ui.components.PlayerProfileSelectorRow
import com.example.ui.theme.LocalIsMiuixUi
import com.example.ui.theme.NowPlayingLook
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.abs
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
    hasPendingChanges: Boolean? = null,
    editingLook: NowPlayingLook = NowPlayingLook.ACCORD,
    activeLook: NowPlayingLook = NowPlayingLook.ACCORD,
    onSelectEditingLook: ((NowPlayingLook) -> Unit)? = null,
    onCopyToClick: (() -> Unit)? = null,
    onApply: (() -> Unit)? = null,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val isMiuix = LocalIsMiuixUi.current
    val containerColor = if (isMiuix) {
        MiuixTheme.colorScheme.surfaceContainerHigh
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val textColor = if (isMiuix) MiuixTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface
    val mutedTextColor = if (isMiuix) MiuixTheme.colorScheme.onSurfaceVariantSummary else MaterialTheme.colorScheme.onSurfaceVariant
    val dividerColor = if (isMiuix) MiuixTheme.colorScheme.outline else MaterialTheme.colorScheme.outlineVariant
    val accentColor = if (isMiuix) MiuixTheme.colorScheme.primary else MaterialTheme.colorScheme.primary
    val onAccentColor = if (isMiuix) MiuixTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimary

    val initialSnapshot = remember {
        MiuixSnapshot(
            backdropStyle = backdropStyle,
            albumArtScale = albumArtScale,
            albumArtHorizontalAlign = albumArtHorizontalAlign,
            albumArtVerticalAlign = albumArtVerticalAlign,
            artCornerRadiusDp = artCornerRadiusDp,
            titleScale = titleScale,
            lyricsTextScale = lyricsTextScale,
            showAmbientGlow = showAmbientGlow,
            showArtShadow = showArtShadow,
            playPauseArtZoom = playPauseArtZoom,
            showArtistName = showArtistName,
            showAlbumName = showAlbumName,
            showFavoriteButton = showFavoriteButton,
            showSeekTimes = showSeekTimes,
            showRemainingTime = showRemainingTime,
            showVolumeSlider = showVolumeSlider,
            showBottomDock = showBottomDock,
            showLyricsPreview = showLyricsPreview
        )
    }

    val computedPendingChanges = hasPendingChanges ?: (
        backdropStyle != initialSnapshot.backdropStyle ||
            abs(albumArtScale - initialSnapshot.albumArtScale) > 0.001f ||
            abs(albumArtHorizontalAlign - initialSnapshot.albumArtHorizontalAlign) > 0.001f ||
            abs(albumArtVerticalAlign - initialSnapshot.albumArtVerticalAlign) > 0.001f ||
            abs(artCornerRadiusDp - initialSnapshot.artCornerRadiusDp) > 0.01f ||
            abs(titleScale - initialSnapshot.titleScale) > 0.001f ||
            abs(lyricsTextScale - initialSnapshot.lyricsTextScale) > 0.001f ||
            showAmbientGlow != initialSnapshot.showAmbientGlow ||
            showArtShadow != initialSnapshot.showArtShadow ||
            playPauseArtZoom != initialSnapshot.playPauseArtZoom ||
            showArtistName != initialSnapshot.showArtistName ||
            showAlbumName != initialSnapshot.showAlbumName ||
            showFavoriteButton != initialSnapshot.showFavoriteButton ||
            showSeekTimes != initialSnapshot.showSeekTimes ||
            showRemainingTime != initialSnapshot.showRemainingTime ||
            showVolumeSlider != initialSnapshot.showVolumeSlider ||
            showBottomDock != initialSnapshot.showBottomDock ||
            showLyricsPreview != initialSnapshot.showLyricsPreview
        )

    val cancelAndRevert: () -> Unit = {
        if (onApply == null) {
            if (backdropStyle != initialSnapshot.backdropStyle) onBackdropStyleChange(initialSnapshot.backdropStyle)
            if (abs(albumArtScale - initialSnapshot.albumArtScale) > 0.001f) onAlbumArtScaleChange(initialSnapshot.albumArtScale)
            if (abs(albumArtHorizontalAlign - initialSnapshot.albumArtHorizontalAlign) > 0.001f) onAlbumArtHorizontalAlignChange(initialSnapshot.albumArtHorizontalAlign)
            if (abs(albumArtVerticalAlign - initialSnapshot.albumArtVerticalAlign) > 0.001f) onAlbumArtVerticalAlignChange(initialSnapshot.albumArtVerticalAlign)
            if (abs(artCornerRadiusDp - initialSnapshot.artCornerRadiusDp) > 0.01f) onArtCornerRadiusDpChange(initialSnapshot.artCornerRadiusDp)
            if (abs(titleScale - initialSnapshot.titleScale) > 0.001f) onTitleScaleChange(initialSnapshot.titleScale)
            if (abs(lyricsTextScale - initialSnapshot.lyricsTextScale) > 0.001f) onLyricsTextScaleChange(initialSnapshot.lyricsTextScale)
            if (showAmbientGlow != initialSnapshot.showAmbientGlow) onShowAmbientGlowChange(initialSnapshot.showAmbientGlow)
            if (showArtShadow != initialSnapshot.showArtShadow) onShowArtShadowChange(initialSnapshot.showArtShadow)
            if (playPauseArtZoom != initialSnapshot.playPauseArtZoom) onPlayPauseArtZoomChange(initialSnapshot.playPauseArtZoom)
            if (showArtistName != initialSnapshot.showArtistName) onShowArtistNameChange(initialSnapshot.showArtistName)
            if (showAlbumName != initialSnapshot.showAlbumName) onShowAlbumNameChange(initialSnapshot.showAlbumName)
            if (showFavoriteButton != initialSnapshot.showFavoriteButton) onShowFavoriteButtonChange(initialSnapshot.showFavoriteButton)
            if (showSeekTimes != initialSnapshot.showSeekTimes) onShowSeekTimesChange(initialSnapshot.showSeekTimes)
            if (showRemainingTime != initialSnapshot.showRemainingTime) onShowRemainingTimeChange(initialSnapshot.showRemainingTime)
            if (showVolumeSlider != initialSnapshot.showVolumeSlider) onShowVolumeSliderChange(initialSnapshot.showVolumeSlider)
            if (showBottomDock != initialSnapshot.showBottomDock) onShowBottomDockChange(initialSnapshot.showBottomDock)
            if (showLyricsPreview != initialSnapshot.showLyricsPreview) onShowLyricsPreviewChange(initialSnapshot.showLyricsPreview)
        }
        onDismiss()
    }

    BackHandler(onBack = cancelAndRevert)

    Box(modifier = Modifier.fillMaxSize()) {
        LiveEditEditorDock(
            title = if (onSelectEditingLook != null) "Customize ${editingLook.label}" else "Customize Player",
            hasPendingChanges = computedPendingChanges,
            containerColor = containerColor,
            textColor = textColor,
            mutedTextColor = mutedTextColor,
            dividerColor = dividerColor,
            accentColor = accentColor,
            onAccentColor = onAccentColor,
            borderColor = dividerColor.copy(alpha = 0.55f),
            onCancel = cancelAndRevert,
            onApply = {
                if (onApply != null) onApply() else onDismiss()
            },
            headerTrailingContent = {
                if (onCopyToClick != null) {
                    PlayerProfileQuickActionsRow(
                        onCopyToClick = onCopyToClick,
                        onResetClick = onReset,
                        accentColor = accentColor,
                        copyTestTag = "miuix_customize_copy_player_button",
                        resetTestTag = "miuix_customize_reset_button"
                    )
                } else {
                    TextButton(
                        onClick = onReset,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("miuix_customize_reset_button")
                    ) {
                        Text("Reset")
                    }
                }
            },
            cancelButtonTestTag = "miuix_customize_cancel_button",
            applyButtonTestTag = "miuix_customize_apply_button",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.52f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .miuixScrollEndHaptic()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 20.dp)
                    .testTag("miuix_player_customize_sheet"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (onSelectEditingLook != null) {
                    PlayerProfileSelectorRow(
                        selectedLook = editingLook,
                        activeLook = activeLook,
                        onSelectLook = onSelectEditingLook,
                        testTagPrefix = "miuix_editor",
                        selectedContainerColor = accentColor,
                        selectedContentColor = onAccentColor,
                        unselectedContainerColor = containerColor,
                        unselectedContentColor = textColor,
                        activeDotColor = accentColor,
                        borderColor = dividerColor
                    )
                }
                Text(
                    text = "Backdrop Style",
                    style = MaterialTheme.typography.labelMedium,
                    color = mutedTextColor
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

                MiuixCustomizeSliderRow(
                    label = "Album Art Horizontal Alignment",
                    valueLabel = formatArtAlignLabel(albumArtHorizontalAlign, "Left", "Right"),
                    value = albumArtHorizontalAlign.coerceIn(-1f, 1f),
                    valueRange = -1f..1f,
                    onValueChange = { raw ->
                        val snapped = ((raw * 20f).roundToInt() / 20f).coerceIn(-1f, 1f)
                        onAlbumArtHorizontalAlignChange(if (snapped == 0f) 0f else snapped)
                    },
                    testTag = "miuix_customize_art_h_align_slider"
                )

                MiuixCustomizeSliderRow(
                    label = "Album Art Vertical Alignment",
                    valueLabel = formatArtAlignLabel(albumArtVerticalAlign, "Top", "Bottom"),
                    value = albumArtVerticalAlign.coerceIn(-1f, 1f),
                    valueRange = -1f..1f,
                    onValueChange = { raw ->
                        val snapped = ((raw * 20f).roundToInt() / 20f).coerceIn(-1f, 1f)
                        onAlbumArtVerticalAlignChange(if (snapped == 0f) 0f else snapped)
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

                HorizontalDivider(color = dividerColor)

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
}

private data class MiuixSnapshot(
    val backdropStyle: NowPlayingBackdropStyle,
    val albumArtScale: Float,
    val albumArtHorizontalAlign: Float,
    val albumArtVerticalAlign: Float,
    val artCornerRadiusDp: Float,
    val titleScale: Float,
    val lyricsTextScale: Float,
    val showAmbientGlow: Boolean,
    val showArtShadow: Boolean,
    val playPauseArtZoom: Boolean,
    val showArtistName: Boolean,
    val showAlbumName: Boolean,
    val showFavoriteButton: Boolean,
    val showSeekTimes: Boolean,
    val showRemainingTime: Boolean,
    val showVolumeSlider: Boolean,
    val showBottomDock: Boolean,
    val showLyricsPreview: Boolean
)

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
