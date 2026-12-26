package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.MusicLibraryUiState
import com.example.ui.glass.LiquidGlassBackdropHost
import com.example.ui.glass.LiquidGlassSegmentedStrip
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.glass.LiquidGlassVariant
import com.example.ui.glass.LocalLiquidGlassAppearance
import com.example.ui.glass.buildLiquidGlassAppearance
import com.example.ui.theme.LocalAlbumArtPalette
import com.example.ui.theme.NowPlayingLook
import kotlin.math.roundToInt

/**
 * BitFlow Glass & Typography Studio section rendered inside Settings, providing:
 * - Global Liquid Glass Mode toggle
 * - Quick switch to Liquid Glass Now Playing player
 * - Live refractive optical preview card
 * - Tuning sliders: Blur Radius, Refraction Strength, Smoked Opacity, Rim Intensity
 * - Spring Morph Physics toggle & Reset Tuning button
 * - Custom `.ttf` / `.otf` Font picker (`CustomFontManager`) & Google Sans restore
 */
@Composable
fun LiquidGlassSettingsSection(
    uiState: MusicLibraryUiState,
    onLiquidGlassEnabledChange: (Boolean) -> Unit,
    onBlurRadiusChange: (Float) -> Unit,
    onRefractionStrengthChange: (Float) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onRimIntensityChange: (Float) -> Unit,
    onSpringPhysicsChange: (Boolean) -> Unit,
    onResetGlassTuning: () -> Unit,
    onUseLiquidGlassPlayer: () -> Unit,
    onPickCustomFont: () -> Unit,
    onResetCustomFont: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val palette = LocalAlbumArtPalette.current
    var previewPlaying by remember { mutableStateOf(true) }
    var previewSpeed by remember { mutableStateOf("1×") }

    val livePreviewAppearance = remember(
        uiState.glassBlurRadiusDp,
        uiState.glassRefractionStrength,
        uiState.glassOpacity,
        uiState.glassRimIntensity,
        uiState.springPhysicsEnabled,
        scheme,
        palette
    ) {
        buildLiquidGlassAppearance(
            enabled = true,
            isDark = true,
            blurRadiusDp = uiState.glassBlurRadiusDp,
            refractionStrength = uiState.glassRefractionStrength,
            glassOpacity = uiState.glassOpacity,
            rimIntensity = uiState.glassRimIntensity,
            springPhysicsEnabled = uiState.springPhysicsEnabled,
            colorScheme = scheme,
            albumArtPalette = palette
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("liquid_glass_settings_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WaterDrop,
                    contentDescription = null,
                    tint = scheme.primary
                )
                Text(
                    text = "BitFlow Liquid Glass",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            TextButton(
                onClick = onResetGlassTuning,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("settings_glass_reset_button")
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Reset")
            }
        }

        // Master Liquid Glass Mode switch
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Text("Liquid Glass Mode", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Text(
                    text = "Vivid album-art backdrop with optical refraction, morphing glass bars & radial menus",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
            Switch(
                checked = uiState.liquidGlassEnabled,
                onCheckedChange = onLiquidGlassEnabledChange,
                modifier = Modifier.testTag("settings_liquid_glass_switch")
            )
        }

        // Live optical glass tuning preview (always live regardless of master toggle)
        Surface(
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .testTag("settings_glass_live_preview")
        ) {
            CompositionLocalProvider(LocalLiquidGlassAppearance provides livePreviewAppearance) {
                LiquidGlassBackdropHost(
                    modifier = Modifier.fillMaxSize(),
                    enabled = true,
                    backdrop = {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFF1A2244), Color(0xFF2B1C3E), Color(0xFF0E3242))
                                )
                            )
                            drawCircle(
                                color = Color(0xFFE6709A).copy(alpha = 0.85f),
                                radius = size.minDimension * 0.42f,
                                center = Offset(size.width * 0.24f, size.height * 0.35f)
                            )
                            drawCircle(
                                color = Color(0xFF42C7DE).copy(alpha = 0.82f),
                                radius = size.minDimension * 0.45f,
                                center = Offset(size.width * 0.78f, size.height * 0.62f)
                            )
                            drawCircle(
                                color = Color(0xFFF6C677).copy(alpha = 0.70f),
                                radius = size.minDimension * 0.28f,
                                center = Offset(size.width * 0.54f, size.height * 0.22f)
                            )
                        }
                    },
                    recordedContent = { Box(Modifier.fillMaxSize()) },
                    overlayContent = {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LiquidGlassSurface(
                                    modifier = Modifier.size(width = if (previewPlaying) 74.dp else 94.dp, height = 52.dp),
                                    variant = if (previewPlaying) LiquidGlassVariant.SMOKED else LiquidGlassVariant.PASTEL_PILL,
                                    cornerRadius = if (previewPlaying) 18.dp else 26.dp,
                                    onClick = { previewPlaying = !previewPlaying }
                                ) {
                                    Icon(
                                        imageVector = if (previewPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Preview morphing play pill",
                                        tint = if (previewPlaying) Color.White else livePreviewAppearance.onPastelInk,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                LiquidGlassSurface(
                                    modifier = Modifier.height(44.dp),
                                    variant = LiquidGlassVariant.PASTEL_ORB,
                                    cornerRadius = 22.dp,
                                    onClick = { previewPlaying = !previewPlaying }
                                ) {
                                    Text(
                                        text = if (previewPlaying) "Tap to Pause" else "Paused Pill",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = livePreviewAppearance.onPastelInk,
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    )
                                }
                            }

                            LiquidGlassSegmentedStrip(
                                items = listOf("0.5×", "1×", "2×", "5×"),
                                selectedItem = previewSpeed,
                                labelProvider = { it },
                                onSelect = { previewSpeed = it },
                                sampleBackdrop = true
                            )
                        }
                    }
                )
            }
        }

        if (uiState.nowPlayingLook != NowPlayingLook.LIQUID_GLASS) {
            OutlinedButton(
                onClick = onUseLiquidGlassPlayer,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("settings_use_liquid_glass_player_button")
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Use Liquid Glass Now Playing Style")
            }
        }

        // Glass Tuning Sliders
        GlassTuningSliderRow(
            label = "Blur Radius",
            valueText = "${uiState.glassBlurRadiusDp.roundToInt()} dp",
            value = uiState.glassBlurRadiusDp.coerceIn(4f, 36f),
            valueRange = 4f..36f,
            testTag = "settings_glass_blur_slider",
            onValueChange = { raw ->
                val snapped = (raw / 2f).roundToInt() * 2f
                onBlurRadiusChange(snapped.coerceIn(4f, 36f))
            }
        )

        GlassTuningSliderRow(
            label = "Lens Refraction Strength",
            valueText = "${(uiState.glassRefractionStrength.coerceIn(0f, 1f) * 100f).roundToInt()}%",
            value = uiState.glassRefractionStrength.coerceIn(0f, 1f),
            valueRange = 0f..1f,
            testTag = "settings_glass_refraction_slider",
            onValueChange = { raw ->
                val stepped = ((raw * 20f).roundToInt() / 20f).coerceIn(0f, 1f)
                onRefractionStrengthChange(stepped)
            }
        )

        GlassTuningSliderRow(
            label = "Smoked Fill Opacity",
            valueText = "${(uiState.glassOpacity.coerceIn(0.20f, 0.85f) * 100f).roundToInt()}%",
            value = uiState.glassOpacity.coerceIn(0.20f, 0.85f),
            valueRange = 0.20f..0.85f,
            testTag = "settings_glass_opacity_slider",
            onValueChange = { raw ->
                val stepped = ((raw * 20f).roundToInt() / 20f).coerceIn(0.20f, 0.85f)
                onOpacityChange(stepped)
            }
        )

        GlassTuningSliderRow(
            label = "Specular Rim Intensity",
            valueText = "${(uiState.glassRimIntensity.coerceIn(0f, 1f) * 100f).roundToInt()}%",
            value = uiState.glassRimIntensity.coerceIn(0f, 1f),
            valueRange = 0f..1f,
            testTag = "settings_glass_rim_slider",
            onValueChange = { raw ->
                val stepped = ((raw * 20f).roundToInt() / 20f).coerceIn(0f, 1f)
                onRimIntensityChange(stepped)
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text("Spring Morph Physics", style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = "Elastic capsule-to-squircle bounce on pills and radial orbs",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
            Switch(
                checked = uiState.springPhysicsEnabled,
                onCheckedChange = onSpringPhysicsChange,
                modifier = Modifier.testTag("settings_spring_physics_switch")
            )
        }

        HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.6f))

        // Custom Font Picker (.ttf / .otf via SAF)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.FontDownload, contentDescription = null, tint = scheme.primary)
                Column {
                    Text("App Font (.ttf / .otf)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = uiState.customFontName?.let { "Active: $it" } ?: "Default: Google Sans Rounded",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
            if (!uiState.customFontError.isNullOrBlank()) {
                Text(
                    text = uiState.customFontError,
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.error
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onPickCustomFont,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("settings_pick_custom_font_button")
                ) {
                    Icon(Icons.Rounded.FontDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (uiState.customFontPath != null) "Change Font" else "Import .ttf / .otf")
                }
                if (uiState.customFontPath != null) {
                    OutlinedButton(
                        onClick = onResetCustomFont,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("settings_reset_custom_font_button")
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Default")
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassTuningSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    testTag: String,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge,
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
