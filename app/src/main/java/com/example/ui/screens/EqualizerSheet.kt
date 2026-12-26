package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.player.EqualizerSpec
import com.example.ui.glass.LiquidGlassSegmentedStrip
import com.example.ui.glass.LocalLiquidGlassAppearance
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EqualizerSheet(
    eqEnabled: Boolean,
    eqBandsDb: List<Float>,
    eqPreset: String,
    eqPreampDb: Float,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectPreset: (EqualizerSpec.Preset) -> Unit,
    onBandChange: (index: Int, valueDb: Float) -> Unit,
    onPreampChange: (Float) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val safeBands = EqualizerSpec.normalizeBands(eqBandsDb)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = MaterialTheme.colorScheme.primary

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .testTag("equalizer_sheet")
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Equalizer,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(26.dp)
                    )
                    Column {
                        Text(
                            text = "12-Band Equalizer",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (eqEnabled) "Active • $eqPreset" else "Bypassed",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = eqEnabled,
                        onCheckedChange = onToggleEnabled,
                        modifier = Modifier.testTag("eq_enable_switch")
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close equalizer")
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Smooth live frequency response curve
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    val midY = size.height / 2f
                    // Zero dB reference line
                    drawLine(
                        color = Color.White.copy(alpha = 0.16f),
                        start = Offset(0f, midY),
                        end = Offset(size.width, midY),
                        strokeWidth = 2f
                    )
                    val points = safeBands.mapIndexed { idx, db ->
                        val x = (idx.toFloat() / (EqualizerSpec.BAND_COUNT - 1)) * size.width
                        val normalized = (db / EqualizerSpec.MAX_DB).coerceIn(-1f, 1f)
                        val y = midY - normalized * (size.height * 0.44f)
                        Offset(x, y)
                    }
                    val curve = Path().apply {
                        if (points.isNotEmpty()) {
                            moveTo(points.first().x, points.first().y)
                            for (i in 0 until points.lastIndex) {
                                val p0 = points[i]
                                val p1 = points[i + 1]
                                val cx = (p0.x + p1.x) / 2f
                                cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                            }
                        }
                    }
                    val fillPath = Path().apply {
                        addPath(curve)
                        if (points.isNotEmpty()) {
                            lineTo(points.last().x, midY)
                            lineTo(points.first().x, midY)
                            close()
                        }
                    }
                    val curveColor = if (eqEnabled) accent else accent.copy(alpha = 0.35f)
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(curveColor.copy(alpha = 0.34f), Color.Transparent)
                        )
                    )
                    drawPath(
                        path = curve,
                        color = curveColor,
                        style = Stroke(width = 5f, cap = StrokeCap.Round)
                    )
                    points.forEach { pt ->
                        drawCircle(color = curveColor, radius = 5f, center = pt)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            val glassAppearance = LocalLiquidGlassAppearance.current
            if (glassAppearance.enabled) {
                val quickPresets = EqualizerSpec.PRESETS.take(4)
                val selectedQuick = quickPresets.firstOrNull {
                    it.name.equals(eqPreset, ignoreCase = true)
                }
                Text(
                    text = "Quick EQ Presets",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                LiquidGlassSegmentedStrip(
                    items = quickPresets,
                    selectedItem = selectedQuick ?: quickPresets.first(),
                    labelProvider = { it.name },
                    onSelect = onSelectPreset,
                    sampleBackdrop = false,
                    testTagProvider = { preset ->
                        "eq_preset_quick_${preset.name.lowercase().replace(' ', '_')}"
                    }
                )
                Spacer(Modifier.height(10.dp))
            }

            // Preset chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EqualizerSpec.PRESETS.forEach { preset ->
                    val selected = eqPreset.equals(preset.name, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectPreset(preset) },
                        label = { Text(preset.name) },
                        colors = if (glassAppearance.enabled) {
                            FilterChipDefaults.filterChipColors(
                                containerColor = glassAppearance.smokedSurface.copy(alpha = 0.72f),
                                labelColor = glassAppearance.onSmokedContent,
                                selectedContainerColor = glassAppearance.pastelPeachSurface,
                                selectedLabelColor = glassAppearance.onPastelInk
                            )
                        } else {
                            FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        },
                        modifier = Modifier.testTag("eq_preset_${preset.name.lowercase().replace(' ', '_')}")
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Preamp slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Preamp Gain",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = formatDb(eqPreampDb),
                    style = MaterialTheme.typography.labelLarge,
                    color = accent
                )
            }
            Slider(
                value = eqPreampDb,
                onValueChange = onPreampChange,
                valueRange = EqualizerSpec.MIN_DB..EqualizerSpec.MAX_DB,
                enabled = eqEnabled,
                colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("eq_preamp_slider")
            )

            Spacer(Modifier.height(8.dp))

            // 12 vertical scrollable frequency sliders
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                EqualizerSpec.FREQUENCY_LABELS.forEachIndexed { idx, label ->
                    val value = safeBands[idx]
                    Column(
                        modifier = Modifier
                            .width(54.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.6f),
                                RoundedCornerShape(14.dp)
                            )
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = formatDb(value),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (eqEnabled) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                        Box(
                            modifier = Modifier
                                .height(150.dp)
                                .width(44.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Slider(
                                value = value,
                                onValueChange = { onBandChange(idx, it) },
                                valueRange = EqualizerSpec.MIN_DB..EqualizerSpec.MAX_DB,
                                enabled = eqEnabled,
                                colors = SliderDefaults.colors(
                                    thumbColor = accent,
                                    activeTrackColor = accent,
                                    inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .width(136.dp)
                                    .graphicsLayer { rotationZ = -90f }
                                    .testTag("eq_band_slider_$idx")
                            )
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onReset,
                    modifier = Modifier.testTag("eq_reset_button")
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Reset Flat")
                }
            }
        }
    }
}

private fun formatDb(db: Float): String {
    val sign = if (db > 0.05f) "+" else ""
    return "$sign${String.format(Locale.US, "%.1f", db)} dB"
}
