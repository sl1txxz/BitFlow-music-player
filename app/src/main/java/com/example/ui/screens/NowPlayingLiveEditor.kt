package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.data.preferences.NowPlayingBackdropStyle
import com.example.data.preferences.NowPlayingButtonOrder
import com.example.data.preferences.NowPlayingControlsAlignment
import com.example.data.preferences.NowPlayingControlsPlacement
import com.example.data.preferences.NowPlayingLyricsPlacement
import com.example.data.preferences.NowPlayingPlayButtonShape
import com.example.data.preferences.NowPlayingSeekBarStyle
import com.example.data.preferences.UserPreferences
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.NowPlayingAccentMode
import com.example.ui.theme.NowPlayingLook
import com.example.ui.theme.rememberReducedMotion
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

@Immutable
data class NowPlayingCustomizationDraft(
    val nowPlayingLook: NowPlayingLook = NowPlayingLook.DEFAULT,
    val albumArtScale: Float = 1.0f,
    val albumArtHorizontalAlign: Float = 0f,
    val albumArtVerticalAlign: Float = 0f,
    val controlsPlacement: NowPlayingControlsPlacement = NowPlayingControlsPlacement.BELOW_SEEK_BAR,
    val controlsAlignment: NowPlayingControlsAlignment = NowPlayingControlsAlignment.CENTER,
    val buttonOrder: NowPlayingButtonOrder = NowPlayingButtonOrder.PREV_PLAY_NEXT,
    val controlsAlpha: Float = 1.0f,
    val lyricsPlacement: NowPlayingLyricsPlacement = NowPlayingLyricsPlacement.BELOW_SEEK_BAR,
    val lyricsAlignment: NowPlayingControlsAlignment = NowPlayingControlsAlignment.LEFT,
    val artCornerRadiusDp: Float = 28f,
    val showArtShadow: Boolean = true,
    val titleAlignment: NowPlayingControlsAlignment = NowPlayingControlsAlignment.CENTER,
    val showLyricsPreview: Boolean = true,
    val showBottomDock: Boolean = true,
    val showSeekTimes: Boolean = true,
    val showAmbientGlow: Boolean = true,
    val seekBarStyle: NowPlayingSeekBarStyle = NowPlayingSeekBarStyle.WAVY,
    val controlScale: Float = 1.0f,
    val cardCornerRadiusDp: Float = 22f,
    val elementSpacingDp: Float = 10f,
    val titleScale: Float = 1.0f,
    val showAlbumName: Boolean = false,
    val showTrackBadge: Boolean = false,
    val showHeaderThemeToggle: Boolean = true,
    val nowPlayingAccentMode: NowPlayingAccentMode = NowPlayingAccentMode.ALBUM_ART,
    val cardStyleFullWidthSeekBar: Boolean = true,
    val showRemainingTime: Boolean = false,
    val playButtonShape: NowPlayingPlayButtonShape = NowPlayingPlayButtonShape.ROUNDED,
    val backdropStyle: NowPlayingBackdropStyle = NowPlayingBackdropStyle.GRADIENT,
    val showArtistName: Boolean = true,
    val showFavoriteButton: Boolean = true,
    val showSecondaryControls: Boolean = true,
    val showVolumeSlider: Boolean = true,
    val lyricsTextScale: Float = 1.0f,
    val playPauseArtZoom: Boolean = true
) {
    fun hasChangesComparedTo(other: NowPlayingCustomizationDraft): Boolean {
        return nowPlayingLook != other.nowPlayingLook ||
            abs(albumArtScale - other.albumArtScale) > 0.001f ||
            abs(albumArtHorizontalAlign - other.albumArtHorizontalAlign) > 0.001f ||
            abs(albumArtVerticalAlign - other.albumArtVerticalAlign) > 0.001f ||
            controlsPlacement != other.controlsPlacement ||
            controlsAlignment != other.controlsAlignment ||
            buttonOrder != other.buttonOrder ||
            abs(controlsAlpha - other.controlsAlpha) > 0.001f ||
            lyricsPlacement != other.lyricsPlacement ||
            lyricsAlignment != other.lyricsAlignment ||
            abs(artCornerRadiusDp - other.artCornerRadiusDp) > 0.01f ||
            showArtShadow != other.showArtShadow ||
            titleAlignment != other.titleAlignment ||
            showLyricsPreview != other.showLyricsPreview ||
            showBottomDock != other.showBottomDock ||
            showSeekTimes != other.showSeekTimes ||
            showAmbientGlow != other.showAmbientGlow ||
            seekBarStyle != other.seekBarStyle ||
            abs(controlScale - other.controlScale) > 0.001f ||
            abs(cardCornerRadiusDp - other.cardCornerRadiusDp) > 0.01f ||
            abs(elementSpacingDp - other.elementSpacingDp) > 0.01f ||
            abs(titleScale - other.titleScale) > 0.001f ||
            showAlbumName != other.showAlbumName ||
            showTrackBadge != other.showTrackBadge ||
            showHeaderThemeToggle != other.showHeaderThemeToggle ||
            nowPlayingAccentMode != other.nowPlayingAccentMode ||
            cardStyleFullWidthSeekBar != other.cardStyleFullWidthSeekBar ||
            showRemainingTime != other.showRemainingTime ||
            playButtonShape != other.playButtonShape ||
            backdropStyle != other.backdropStyle ||
            showArtistName != other.showArtistName ||
            showFavoriteButton != other.showFavoriteButton ||
            showSecondaryControls != other.showSecondaryControls ||
            showVolumeSlider != other.showVolumeSlider ||
            abs(lyricsTextScale - other.lyricsTextScale) > 0.001f ||
            playPauseArtZoom != other.playPauseArtZoom
    }

    companion object {
        fun resetKeepingLook(look: NowPlayingLook): NowPlayingCustomizationDraft =
            NowPlayingCustomizationDraft(nowPlayingLook = look)

        fun fromPreferences(prefs: UserPreferences): NowPlayingCustomizationDraft =
            NowPlayingCustomizationDraft(
                nowPlayingLook = prefs.nowPlayingLook,
                albumArtScale = prefs.albumArtScale,
                albumArtHorizontalAlign = prefs.albumArtHorizontalAlign,
                albumArtVerticalAlign = prefs.albumArtVerticalAlign,
                controlsPlacement = prefs.controlsPlacement,
                controlsAlignment = prefs.controlsAlignment,
                buttonOrder = prefs.buttonOrder,
                controlsAlpha = prefs.controlsAlpha,
                lyricsPlacement = prefs.lyricsPlacement,
                lyricsAlignment = prefs.lyricsAlignment,
                artCornerRadiusDp = prefs.artCornerRadiusDp,
                showArtShadow = prefs.showArtShadow,
                titleAlignment = prefs.titleAlignment,
                showLyricsPreview = prefs.showLyricsPreview,
                showBottomDock = prefs.showBottomDock,
                showSeekTimes = prefs.showSeekTimes,
                showAmbientGlow = prefs.showAmbientGlow,
                seekBarStyle = prefs.seekBarStyle,
                controlScale = prefs.controlScale,
                cardCornerRadiusDp = prefs.cardCornerRadiusDp,
                elementSpacingDp = prefs.elementSpacingDp,
                titleScale = prefs.titleScale,
                showAlbumName = prefs.showAlbumName,
                showTrackBadge = prefs.showTrackBadge,
                showHeaderThemeToggle = prefs.showHeaderThemeToggle,
                nowPlayingAccentMode = prefs.nowPlayingAccentMode,
                cardStyleFullWidthSeekBar = prefs.cardStyleFullWidthSeekBar,
                showRemainingTime = prefs.showRemainingTime,
                playButtonShape = prefs.playButtonShape,
                backdropStyle = prefs.backdropStyle,
                showArtistName = prefs.showArtistName,
                showFavoriteButton = prefs.showFavoriteButton,
                showSecondaryControls = prefs.showSecondaryControls,
                showVolumeSlider = prefs.showVolumeSlider,
                lyricsTextScale = prefs.lyricsTextScale,
                playPauseArtZoom = prefs.playPauseArtZoom
            )
    }
}

/**
 * Wraps the live Now Playing screen and smoothly scales it into a crisp miniature viewport in the
 * upper half of the screen when [isLiveEditing] is active (and [peekFullScreen] is false).
 *
 * Measuring at full screen constraints and applying a GPU layer transform keeps the player's layout
 * proportions, relative bounds, and touch hit-targets completely intact during live editing.
 */
@Composable
fun LiveEditPreviewStage(
    isLiveEditing: Boolean,
    peekFullScreen: Boolean,
    hasPendingChanges: Boolean,
    accentColor: Color,
    onAccentColor: Color,
    onTogglePeek: () -> Unit,
    onApply: () -> Unit,
    modifier: Modifier = Modifier,
    previewStageRatio: Float = 0.48f,
    peekButtonTestTag: String = "customize_peek_button",
    resumeButtonTestTag: String = "customize_resume_edit_button",
    peekApplyButtonTestTag: String = "customize_peek_apply_button",
    content: @Composable () -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    val splitFraction by animateFloatAsState(
        targetValue = if (isLiveEditing && !peekFullScreen) 1f else 0f,
        animationSpec = ExpressiveMotion.snappyTween(durationMs = 240, reducedMotion = reducedMotion),
        label = "liveEditSplitFraction"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (isLiveEditing && splitFraction > 0.01f) {
                    Modifier.background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0A0C12),
                                Color(0xFF10131C),
                                Color(0xFF090B10)
                            )
                        )
                    )
                } else {
                    Modifier
                }
            )
    ) {
        val density = LocalDensity.current
        val topHeaderReservePx = with(density) { 46.dp.toPx() }
        val stageBottomPadPx = with(density) { 8.dp.toPx() }
        val sidePadPx = with(density) { 20.dp.toPx() }
        val cornerPx = with(density) { 22.dp.toPx() }

        // Scaled live viewport containing the full Now Playing screen
        Layout(
            content = content,
            modifier = Modifier
                .fillMaxSize()
                .testTag(if (isLiveEditing) "live_edit_preview_viewport" else "live_edit_full_viewport")
        ) { measurables, constraints ->
            val fullW = constraints.maxWidth.coerceAtLeast(1)
            val fullH = constraints.maxHeight.coerceAtLeast(1)
            val childConstraints = constraints.copy(minWidth = 0, minHeight = 0)
            val placeables = measurables.map { it.measure(childConstraints) }

            val stageH = fullH * previewStageRatio.coerceIn(0.38f, 0.56f)
            val availH = (stageH - topHeaderReservePx - stageBottomPadPx).coerceAtLeast(fullH * 0.25f)
            val availW = (fullW - sidePadPx * 2f).coerceAtLeast(fullW * 0.55f)
            val targetScale = min(availW / fullW.toFloat(), availH / fullH.toFloat()).coerceIn(0.28f, 1f)
            val scale = 1f + (targetScale - 1f) * splitFraction

            val scaledW = fullW * scale
            val scaledH = fullH * scale
            val xOffset = ((fullW - scaledW) / 2f).roundToInt()
            val targetY = topHeaderReservePx + ((availH - scaledH) / 2f).coerceAtLeast(0f)
            val yOffset = (targetY * splitFraction).roundToInt()

            layout(fullW, fullH) {
                placeables.forEach { placeable ->
                    placeable.placeRelativeWithLayer(x = xOffset, y = yOffset) {
                        transformOrigin = TransformOrigin(0f, 0f)
                        scaleX = scale
                        scaleY = scale
                        if (splitFraction > 0.02f) {
                            clip = true
                            shape = RoundedCornerShape((cornerPx / scale.coerceAtLeast(0.25f)).let { px ->
                                with(density) { (px * splitFraction).toDp() }
                            })
                            shadowElevation = 20f * splitFraction
                        }
                    }
                }
            }
        }

        // Studio header pill bar above the miniature preview
        AnimatedVisibility(
            visible = isLiveEditing && !peekFullScreen,
            enter = fadeIn(ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion)),
            exit = fadeOut(ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .zIndex(2f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier.testTag("live_preview_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (hasPendingChanges) accentColor else Color(0xFF4ADE80))
                        )
                        Text(
                            text = if (hasPendingChanges) "Live Preview · Edited" else "Live Preview",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onTogglePeek)
                        .testTag(peekButtonTestTag)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Fullscreen,
                            contentDescription = "Peek full-screen preview",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Peek",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Floating pill when user is peeking 1:1 full screen
        AnimatedVisibility(
            visible = isLiveEditing && peekFullScreen,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = ExpressiveMotion.snappyTween(200, reducedMotion = reducedMotion)
            ) + fadeIn(ExpressiveMotion.snappyTween(180, reducedMotion = reducedMotion)),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = ExpressiveMotion.snappyTween(160, reducedMotion = reducedMotion)
            ) + fadeOut(ExpressiveMotion.snappyTween(140, reducedMotion = reducedMotion)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .zIndex(5f)
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF141820).copy(alpha = 0.92f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                shadowElevation = 12.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(onClick = onTogglePeek)
                            .testTag(resumeButtonTestTag)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FullscreenExit,
                                contentDescription = "Resume editing",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Resume Editing",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = accentColor,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(onClick = onApply)
                            .testTag(peekApplyButtonTestTag)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Apply changes",
                                tint = onAccentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Apply",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = onAccentColor
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Non-scrimmed anchored bottom customization dock used in Live Edit mode.
 * Contains a compact header with title + Reset, a scrollable middle [content] slot, and a
 * sticky bottom Cancel / Apply bar.
 */
@Composable
fun LiveEditEditorDock(
    title: String,
    hasPendingChanges: Boolean,
    containerColor: Color,
    textColor: Color,
    mutedTextColor: Color,
    dividerColor: Color,
    accentColor: Color,
    onAccentColor: Color,
    borderColor: Color,
    onCancel: () -> Unit,
    onApply: () -> Unit,
    modifier: Modifier = Modifier,
    cancelButtonTestTag: String = "customize_cancel_button",
    applyButtonTestTag: String = "customize_apply_button",
    headerTrailingContent: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 18.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            // Grab handle + compact header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, start = 18.dp, end = 14.dp, bottom = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(36.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(mutedTextColor.copy(alpha = 0.38f))
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (headerTrailingContent != null) {
                        headerTrailingContent()
                    }
                }
            }

            HorizontalDivider(color = dividerColor)

            // Scrollable customize controls supplied by caller
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                content = content
            )

            HorizontalDivider(color = dividerColor)

            // Sticky Cancel / Apply confirmation footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, dividerColor),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = textColor
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag(cancelButtonTestTag)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onApply,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = onAccentColor
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp)
                        .testTag(applyButtonTestTag)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (hasPendingChanges) "Apply Changes" else "Done",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

internal fun commitDraftDiffCallbacks(
    draft: NowPlayingCustomizationDraft,
    baseline: NowPlayingCustomizationDraft,
    onNowPlayingLookChange: (NowPlayingLook) -> Unit,
    onAlbumArtScaleChange: (Float) -> Unit,
    onAlbumArtHorizontalAlignChange: (Float) -> Unit,
    onAlbumArtVerticalAlignChange: (Float) -> Unit,
    onControlsPlacementChange: (NowPlayingControlsPlacement) -> Unit,
    onControlsAlignmentChange: (NowPlayingControlsAlignment) -> Unit,
    onButtonOrderChange: (NowPlayingButtonOrder) -> Unit,
    onControlsAlphaChange: (Float) -> Unit,
    onLyricsPlacementChange: (NowPlayingLyricsPlacement) -> Unit,
    onLyricsAlignmentChange: (NowPlayingControlsAlignment) -> Unit,
    onArtCornerRadiusDpChange: (Float) -> Unit,
    onShowArtShadowChange: (Boolean) -> Unit,
    onTitleAlignmentChange: (NowPlayingControlsAlignment) -> Unit,
    onShowLyricsPreviewChange: (Boolean) -> Unit,
    onShowBottomDockChange: (Boolean) -> Unit,
    onShowSeekTimesChange: (Boolean) -> Unit,
    onShowAmbientGlowChange: (Boolean) -> Unit,
    onSeekBarStyleChange: (NowPlayingSeekBarStyle) -> Unit,
    onControlScaleChange: (Float) -> Unit,
    onCardCornerRadiusDpChange: (Float) -> Unit,
    onElementSpacingDpChange: (Float) -> Unit,
    onTitleScaleChange: (Float) -> Unit,
    onShowAlbumNameChange: (Boolean) -> Unit,
    onShowTrackBadgeChange: (Boolean) -> Unit,
    onShowHeaderThemeToggleChange: (Boolean) -> Unit,
    onNowPlayingAccentModeChange: (NowPlayingAccentMode) -> Unit,
    onCardStyleFullWidthSeekBarChange: (Boolean) -> Unit,
    onShowRemainingTimeChange: (Boolean) -> Unit,
    onPlayButtonShapeChange: (NowPlayingPlayButtonShape) -> Unit,
    onBackdropStyleChange: (NowPlayingBackdropStyle) -> Unit,
    onShowArtistNameChange: (Boolean) -> Unit,
    onShowFavoriteButtonChange: (Boolean) -> Unit,
    onShowSecondaryControlsChange: (Boolean) -> Unit,
    onShowVolumeSliderChange: (Boolean) -> Unit,
    onLyricsTextScaleChange: (Float) -> Unit,
    onPlayPauseArtZoomChange: (Boolean) -> Unit
) {
    if (draft.nowPlayingLook != baseline.nowPlayingLook) onNowPlayingLookChange(draft.nowPlayingLook)
    if (abs(draft.albumArtScale - baseline.albumArtScale) > 0.001f) onAlbumArtScaleChange(draft.albumArtScale)
    if (abs(draft.albumArtHorizontalAlign - baseline.albumArtHorizontalAlign) > 0.001f) onAlbumArtHorizontalAlignChange(draft.albumArtHorizontalAlign)
    if (abs(draft.albumArtVerticalAlign - baseline.albumArtVerticalAlign) > 0.001f) onAlbumArtVerticalAlignChange(draft.albumArtVerticalAlign)
    if (draft.controlsPlacement != baseline.controlsPlacement) onControlsPlacementChange(draft.controlsPlacement)
    if (draft.controlsAlignment != baseline.controlsAlignment) onControlsAlignmentChange(draft.controlsAlignment)
    if (draft.buttonOrder != baseline.buttonOrder) onButtonOrderChange(draft.buttonOrder)
    if (abs(draft.controlsAlpha - baseline.controlsAlpha) > 0.001f) onControlsAlphaChange(draft.controlsAlpha)
    if (draft.lyricsPlacement != baseline.lyricsPlacement) onLyricsPlacementChange(draft.lyricsPlacement)
    if (draft.lyricsAlignment != baseline.lyricsAlignment) onLyricsAlignmentChange(draft.lyricsAlignment)
    if (abs(draft.artCornerRadiusDp - baseline.artCornerRadiusDp) > 0.01f) onArtCornerRadiusDpChange(draft.artCornerRadiusDp)
    if (draft.showArtShadow != baseline.showArtShadow) onShowArtShadowChange(draft.showArtShadow)
    if (draft.titleAlignment != baseline.titleAlignment) onTitleAlignmentChange(draft.titleAlignment)
    if (draft.showLyricsPreview != baseline.showLyricsPreview) onShowLyricsPreviewChange(draft.showLyricsPreview)
    if (draft.showBottomDock != baseline.showBottomDock) onShowBottomDockChange(draft.showBottomDock)
    if (draft.showSeekTimes != baseline.showSeekTimes) onShowSeekTimesChange(draft.showSeekTimes)
    if (draft.showAmbientGlow != baseline.showAmbientGlow) onShowAmbientGlowChange(draft.showAmbientGlow)
    if (draft.seekBarStyle != baseline.seekBarStyle) onSeekBarStyleChange(draft.seekBarStyle)
    if (abs(draft.controlScale - baseline.controlScale) > 0.001f) onControlScaleChange(draft.controlScale)
    if (abs(draft.cardCornerRadiusDp - baseline.cardCornerRadiusDp) > 0.01f) onCardCornerRadiusDpChange(draft.cardCornerRadiusDp)
    if (abs(draft.elementSpacingDp - baseline.elementSpacingDp) > 0.01f) onElementSpacingDpChange(draft.elementSpacingDp)
    if (abs(draft.titleScale - baseline.titleScale) > 0.001f) onTitleScaleChange(draft.titleScale)
    if (draft.showAlbumName != baseline.showAlbumName) onShowAlbumNameChange(draft.showAlbumName)
    if (draft.showTrackBadge != baseline.showTrackBadge) onShowTrackBadgeChange(draft.showTrackBadge)
    if (draft.showHeaderThemeToggle != baseline.showHeaderThemeToggle) onShowHeaderThemeToggleChange(draft.showHeaderThemeToggle)
    if (draft.nowPlayingAccentMode != baseline.nowPlayingAccentMode) onNowPlayingAccentModeChange(draft.nowPlayingAccentMode)
    if (draft.cardStyleFullWidthSeekBar != baseline.cardStyleFullWidthSeekBar) onCardStyleFullWidthSeekBarChange(draft.cardStyleFullWidthSeekBar)
    if (draft.showRemainingTime != baseline.showRemainingTime) onShowRemainingTimeChange(draft.showRemainingTime)
    if (draft.playButtonShape != baseline.playButtonShape) onPlayButtonShapeChange(draft.playButtonShape)
    if (draft.backdropStyle != baseline.backdropStyle) onBackdropStyleChange(draft.backdropStyle)
    if (draft.showArtistName != baseline.showArtistName) onShowArtistNameChange(draft.showArtistName)
    if (draft.showFavoriteButton != baseline.showFavoriteButton) onShowFavoriteButtonChange(draft.showFavoriteButton)
    if (draft.showSecondaryControls != baseline.showSecondaryControls) onShowSecondaryControlsChange(draft.showSecondaryControls)
    if (draft.showVolumeSlider != baseline.showVolumeSlider) onShowVolumeSliderChange(draft.showVolumeSlider)
    if (abs(draft.lyricsTextScale - baseline.lyricsTextScale) > 0.001f) onLyricsTextScaleChange(draft.lyricsTextScale)
    if (draft.playPauseArtZoom != baseline.playPauseArtZoom) onPlayPauseArtZoomChange(draft.playPauseArtZoom)
}

