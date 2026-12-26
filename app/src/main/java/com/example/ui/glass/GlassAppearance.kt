package com.example.ui.glass

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.example.ui.theme.AlbumArtPalette

@Immutable
data class LiquidGlassAppearance(
    val enabled: Boolean = false,
    val isDark: Boolean = true,
    val blurRadiusDp: Float = 20f,
    val refractionStrength: Float = 0.65f,
    val glassOpacity: Float = 0.52f,
    val rimIntensity: Float = 0.72f,
    val springPhysicsEnabled: Boolean = true,
    val smokedSurface: Color = Color(0xFF14181F),
    val pastelPillSurface: Color = Color(0xFFDADAF8),
    val pastelPeachSurface: Color = Color(0xFFF3DDD7),
    val pastelOrbSurface: Color = Color(0xFFAEEAF3),
    val onPastelInk: Color = Color(0xFF12161E),
    val onSmokedContent: Color = Color.White,
    val rimHighlightLight: Color = Color.White.copy(alpha = 0.68f),
    val rimHighlightDark: Color = Color.White.copy(alpha = 0.16f)
) {
    val effectiveOpacity: Float
        get() = glassOpacity.coerceIn(0.20f, 0.85f)

    val effectiveBlurDp: Float
        get() = blurRadiusDp.coerceIn(4f, 36f)

    val effectiveRefraction: Float
        get() = refractionStrength.coerceIn(0f, 1f)

    val effectiveRim: Float
        get() = rimIntensity.coerceIn(0f, 1f)
}

val LocalLiquidGlassAppearance = staticCompositionLocalOf {
    LiquidGlassAppearance(enabled = false)
}

fun buildLiquidGlassAppearance(
    enabled: Boolean,
    isDark: Boolean,
    blurRadiusDp: Float,
    refractionStrength: Float,
    glassOpacity: Float,
    rimIntensity: Float,
    springPhysicsEnabled: Boolean,
    colorScheme: ColorScheme,
    albumArtPalette: AlbumArtPalette?
): LiquidGlassAppearance {
    val seed = albumArtPalette?.vibrant ?: colorScheme.primary
    val accent = albumArtPalette?.accent ?: colorScheme.tertiary

    // Dark smoked base tinted gently by track seed for rich dual-contrast glass
    val smokedBase = if (isDark) {
        lerp(Color(0xFF101319), seed, 0.14f)
    } else {
        lerp(Color(0xFF1C2029), seed, 0.12f)
    }

    // Milky pastel accent pill (lavender / icy cream like video 00:07 & 00:22)
    val pastelPill = lerp(seed, Color(0xFFF1EFFF), 0.72f)
    // Soft pastel peach/rose pill (for morphing stack & top capsule highlights like video 00:09–00:13)
    val pastelPeach = lerp(lerp(accent, Color(0xFFF6D9D5), 0.55f), Color.White, 0.34f)
    // Luminous cyan/aqua orb tint (like radial arc orbs in video 00:17–00:20)
    val pastelOrb = lerp(lerp(seed, Color(0xFF8BE2EE), 0.62f), Color.White, 0.28f)

    return LiquidGlassAppearance(
        enabled = enabled,
        isDark = isDark,
        blurRadiusDp = blurRadiusDp.coerceIn(4f, 36f),
        refractionStrength = refractionStrength.coerceIn(0f, 1f),
        glassOpacity = glassOpacity.coerceIn(0.20f, 0.85f),
        rimIntensity = rimIntensity.coerceIn(0f, 1f),
        springPhysicsEnabled = springPhysicsEnabled,
        smokedSurface = smokedBase,
        pastelPillSurface = pastelPill,
        pastelPeachSurface = pastelPeach,
        pastelOrbSurface = pastelOrb,
        onPastelInk = Color(0xFF12161E),
        onSmokedContent = Color.White,
        rimHighlightLight = Color.White.copy(alpha = (0.30f + 0.52f * rimIntensity.coerceIn(0f, 1f)).coerceIn(0.12f, 0.90f)),
        rimHighlightDark = Color.White.copy(alpha = (0.08f + 0.18f * rimIntensity.coerceIn(0f, 1f)).coerceIn(0.05f, 0.32f))
    )
}

@Composable
fun rememberLiquidGlassAppearance(
    enabled: Boolean,
    isDark: Boolean,
    blurRadiusDp: Float,
    refractionStrength: Float,
    glassOpacity: Float,
    rimIntensity: Float,
    springPhysicsEnabled: Boolean,
    albumArtPalette: AlbumArtPalette?
): LiquidGlassAppearance {
    val scheme = MaterialTheme.colorScheme
    return remember(
        enabled,
        isDark,
        blurRadiusDp,
        refractionStrength,
        glassOpacity,
        rimIntensity,
        springPhysicsEnabled,
        scheme.primary,
        scheme.tertiary,
        albumArtPalette
    ) {
        buildLiquidGlassAppearance(
            enabled = enabled,
            isDark = isDark,
            blurRadiusDp = blurRadiusDp,
            refractionStrength = refractionStrength,
            glassOpacity = glassOpacity,
            rimIntensity = rimIntensity,
            springPhysicsEnabled = springPhysicsEnabled,
            colorScheme = scheme,
            albumArtPalette = albumArtPalette
        )
    }
}
