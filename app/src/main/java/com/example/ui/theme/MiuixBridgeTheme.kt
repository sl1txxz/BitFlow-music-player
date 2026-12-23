package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.TextStyles
import top.yukonga.miuix.kmp.theme.ThemeColorSpec
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle
import top.yukonga.miuix.kmp.theme.defaultTextStyles

import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop

val LocalIsMiuixUi = staticCompositionLocalOf { false }
val LocalMiuixSquircleEnabled = staticCompositionLocalOf { true }
val LocalMiuixBlurEnabled = staticCompositionLocalOf { true }
val LocalMiuixScrollEndHapticEnabled = staticCompositionLocalOf { true }
val LocalMiuixTopBarStyle = staticCompositionLocalOf { MiuixBarStyle.GLASS }
val LocalMiuixNavBarStyle = staticCompositionLocalOf { MiuixBarStyle.GLASS }
val LocalMiuixHazeState = staticCompositionLocalOf<HazeState?> { null }
val LocalMiuixBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }

val MiuixKeyColors: List<Pair<String, Color>> = listOf(
    "Blue" to Color(0xFF3482FF),
    "Green" to Color(0xFF36D167),
    "Purple" to Color(0xFF7C4DFF),
    "Yellow" to Color(0xFFFFB21D),
    "Orange" to Color(0xFFFF5722),
    "Pink" to Color(0xFFE91E63),
    "Teal" to Color(0xFF00BCD4)
)

val MiuixSpec2025SupportedPaletteStyles: Set<ThemePaletteStyle> = setOf(
    ThemePaletteStyle.TonalSpot,
    ThemePaletteStyle.Neutral,
    ThemePaletteStyle.Vibrant,
    ThemePaletteStyle.Expressive
)

fun miuixKeyColorFor(index: Int): Color? =
    if (index <= 0) null else MiuixKeyColors.getOrNull(index - 1)?.second

fun miuixColorSpecFor(index: Int): ThemeColorSpec =
    ThemeColorSpec.entries.getOrNull(index) ?: ThemeColorSpec.Spec2021

fun miuixPaletteStyleFor(index: Int): ThemePaletteStyle =
    ThemePaletteStyle.entries.getOrNull(index) ?: ThemePaletteStyle.TonalSpot

fun monetMiuixThemeController(
    mode: ColorSchemeMode,
    keyColor: Color?,
    colorSpec: ThemeColorSpec,
    paletteStyle: ThemePaletteStyle,
    isDark: Boolean? = null
): ThemeController = ThemeController(
    colorSchemeMode = mode,
    keyColor = keyColor,
    colorSpec = colorSpec,
    paletteStyle = paletteStyle,
    isDark = isDark
)

private val MiuixShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun EchoXMiuixTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    dynamicColor: Boolean = true,
    miuixKeyColorIndex: Int = 0,
    miuixPaletteStyle: Int = 0,
    miuixColorSpec: Int = 0,
    miuixEnableSquircle: Boolean = true,
    miuixEnableBlur: Boolean = true,
    miuixScrollEndHapticEnabled: Boolean = true,
    miuixTopBarStyle: MiuixBarStyle = MiuixBarStyle.GLASS,
    miuixNavBarStyle: MiuixBarStyle = MiuixBarStyle.GLASS,
    customBackgroundActive: Boolean = false,
    customBackgroundCardOpacity: Float = 0.56f,
    animationIntensity: AnimationIntensity = AnimationIntensity.BALANCED,
    hapticsEnabled: Boolean = true,
    hapticStrength: HapticStrength = HapticStrength.MEDIUM,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val isDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val keyColor = miuixKeyColorFor(miuixKeyColorIndex)
    val useMonet = dynamicColor && (keyColor != null || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
    val schemeMode = when (themeMode) {
        AppThemeMode.DARK -> if (useMonet) ColorSchemeMode.MonetDark else ColorSchemeMode.Dark
        AppThemeMode.LIGHT -> if (useMonet) ColorSchemeMode.MonetLight else ColorSchemeMode.Light
        AppThemeMode.SYSTEM -> if (useMonet) ColorSchemeMode.MonetSystem else ColorSchemeMode.System
    }
    val spec = miuixColorSpecFor(miuixColorSpec)
    val style = miuixPaletteStyleFor(miuixPaletteStyle)

    val controller = remember(schemeMode, keyColor, spec, style, isDark) {
        ThemeController(
            colorSchemeMode = schemeMode,
            keyColor = keyColor,
            colorSpec = spec,
            paletteStyle = style,
            isDark = if (themeMode == AppThemeMode.SYSTEM) isDark else null
        )
    }

    val reducedMotion = remember(context) { isSystemReducedMotion(context) }
    val echoXHaptics = rememberEchoXHaptics(
        enabled = hapticsEnabled,
        strength = hapticStrength
    )
    ExpressiveMotion.currentIntensity = animationIntensity

    val miuixTextStyles = remember { buildMiSansTextStyles() }
    val shaderSupported = remember {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            runCatching { isRuntimeShaderSupported() }.getOrDefault(false)
    }
    val effectiveSquircle = miuixEnableSquircle && shaderSupported
    val effectiveBlur = miuixEnableBlur && shaderSupported

    MiuixTheme(
        controller = controller,
        textStyles = miuixTextStyles
    ) {
        val miuixColors = MiuixTheme.colorScheme
        val mappedScheme = remember(miuixColors, isDark) {
            miuixToMaterialColorScheme(miuixColors, isDark)
        }
        val extendedColors = remember(
            miuixColors,
            isDark,
            customBackgroundActive,
            customBackgroundCardOpacity
        ) {
            buildMiuixExtendedColors(
                miuix = miuixColors,
                customBackgroundActive = customBackgroundActive,
                cardOpacity = customBackgroundCardOpacity
            )
        }

        val rootBackdrop = if (effectiveBlur) {
            rememberLayerBackdrop()
        } else {
            null
        }

        CompositionLocalProvider(
            LocalIsMiuixUi provides true,
            LocalSquircleEnabled provides effectiveSquircle,
            LocalMiuixSquircleEnabled provides effectiveSquircle,
            LocalMiuixBlurEnabled provides miuixEnableBlur,
            LocalMiuixScrollEndHapticEnabled provides (miuixScrollEndHapticEnabled && hapticsEnabled),
            LocalMiuixTopBarStyle provides miuixTopBarStyle,
            LocalMiuixNavBarStyle provides miuixNavBarStyle,
            LocalMiuixBackdrop provides rootBackdrop,
            LocalEchoXExtendedColors provides extendedColors,
            LocalReducedMotion provides reducedMotion,
            LocalAnimationIntensity provides animationIntensity,
            LocalEchoXHaptics provides echoXHaptics
        ) {
            MaterialTheme(
                colorScheme = mappedScheme,
                typography = MiSansTypography,
                shapes = MiuixShapes,
                content = content
            )
        }
    }
}

private fun buildMiSansTextStyles(): TextStyles {
    val base = defaultTextStyles()
    return defaultTextStyles(
        main = base.main.copy(fontFamily = MiSansFontFamily),
        paragraph = base.paragraph.copy(fontFamily = MiSansFontFamily),
        body1 = base.body1.copy(fontFamily = MiSansFontFamily),
        body2 = base.body2.copy(fontFamily = MiSansFontFamily),
        button = base.button.copy(fontFamily = MiSansFontFamily),
        footnote1 = base.footnote1.copy(fontFamily = MiSansFontFamily),
        footnote2 = base.footnote2.copy(fontFamily = MiSansFontFamily),
        headline1 = base.headline1.copy(fontFamily = MiSansFontFamily),
        headline2 = base.headline2.copy(fontFamily = MiSansFontFamily),
        subtitle = base.subtitle.copy(fontFamily = MiSansFontFamily),
        title1 = base.title1.copy(fontFamily = MiSansFontFamily),
        title2 = base.title2.copy(fontFamily = MiSansFontFamily),
        title3 = base.title3.copy(fontFamily = MiSansFontFamily),
        title4 = base.title4.copy(fontFamily = MiSansFontFamily)
    )
}

private fun miuixToMaterialColorScheme(miuix: Colors, isDark: Boolean): ColorScheme {
    return if (isDark) {
        darkColorScheme(
            primary = miuix.primary,
            onPrimary = miuix.onPrimary,
            primaryContainer = miuix.primaryContainer,
            onPrimaryContainer = miuix.onPrimaryContainer,
            secondary = miuix.secondary,
            onSecondary = miuix.onSecondary,
            secondaryContainer = miuix.secondaryContainer,
            onSecondaryContainer = miuix.onSecondaryContainer,
            tertiary = miuix.primaryVariant,
            onTertiary = miuix.onPrimaryVariant,
            tertiaryContainer = miuix.tertiaryContainer,
            onTertiaryContainer = miuix.onTertiaryContainer,
            error = miuix.error,
            onError = miuix.onError,
            errorContainer = miuix.errorContainer,
            onErrorContainer = miuix.onErrorContainer,
            background = miuix.background,
            onBackground = miuix.onBackground,
            surface = miuix.surface,
            onSurface = miuix.onSurface,
            surfaceVariant = miuix.surfaceVariant,
            onSurfaceVariant = miuix.onSurfaceVariantSummary,
            surfaceContainerLowest = miuix.background,
            surfaceContainerLow = miuix.surface,
            surfaceContainer = miuix.surfaceContainer,
            surfaceContainerHigh = miuix.surfaceContainerHigh,
            surfaceContainerHighest = miuix.surfaceContainerHighest,
            outline = miuix.outline,
            outlineVariant = miuix.dividerLine
        )
    } else {
        lightColorScheme(
            primary = miuix.primary,
            onPrimary = miuix.onPrimary,
            primaryContainer = miuix.primaryContainer,
            onPrimaryContainer = miuix.onPrimaryContainer,
            secondary = miuix.secondary,
            onSecondary = miuix.onSecondary,
            secondaryContainer = miuix.secondaryContainer,
            onSecondaryContainer = miuix.onSecondaryContainer,
            tertiary = miuix.primaryVariant,
            onTertiary = miuix.onPrimaryVariant,
            tertiaryContainer = miuix.tertiaryContainer,
            onTertiaryContainer = miuix.onTertiaryContainer,
            error = miuix.error,
            onError = miuix.onError,
            errorContainer = miuix.errorContainer,
            onErrorContainer = miuix.onErrorContainer,
            background = miuix.background,
            onBackground = miuix.onBackground,
            surface = miuix.surface,
            onSurface = miuix.onSurface,
            surfaceVariant = miuix.surfaceVariant,
            onSurfaceVariant = miuix.onSurfaceVariantSummary,
            surfaceContainerLowest = miuix.surfaceContainerHighest,
            surfaceContainerLow = miuix.surfaceContainerHigh,
            surfaceContainer = miuix.surfaceContainer,
            surfaceContainerHigh = miuix.surfaceContainerHigh,
            surfaceContainerHighest = miuix.surfaceContainerHighest,
            outline = miuix.outline,
            outlineVariant = miuix.dividerLine
        )
    }
}

private fun buildMiuixExtendedColors(
    miuix: Colors,
    customBackgroundActive: Boolean,
    cardOpacity: Float
): EchoXExtendedColors {
    val base = EchoXExtendedColors(
        shuffleCard = miuix.surfaceContainer,
        shuffleCardContent = miuix.onSurfaceContainer,
        recentCard = miuix.surfaceContainer,
        recentCardContent = miuix.onSurfaceContainer,
        favoritesCard = miuix.surfaceContainer,
        favoritesCardContent = miuix.onSurfaceContainer,
        mostPlayedCard = miuix.surfaceContainer,
        mostPlayedCardContent = miuix.onSurfaceContainer,
        syncActionBg = miuix.primaryContainer,
        syncActionContent = miuix.onPrimaryContainer,
        addActionBg = miuix.surfaceContainerHigh,
        addActionContent = miuix.onSurfaceContainerHigh,
        libraryBgTop = miuix.background,
        libraryBgBottom = miuix.background,
        settingsButtonBg = miuix.surfaceContainer,
        settingsButtonIcon = miuix.onSurface,
        songCardBg = miuix.surfaceContainer,
        songCardMoreBg = miuix.surfaceContainerHigh,
        pillTabInactiveBg = miuix.surfaceContainer
    )
    if (!customBackgroundActive) return base
    val a = cardOpacity.coerceIn(0.15f, 0.95f)
    val accentA = (a + 0.14f).coerceIn(0.28f, 0.95f)
    return base.copy(
        shuffleCard = base.shuffleCard.copy(alpha = a),
        recentCard = base.recentCard.copy(alpha = a),
        favoritesCard = base.favoritesCard.copy(alpha = a),
        mostPlayedCard = base.mostPlayedCard.copy(alpha = a),
        syncActionBg = base.syncActionBg.copy(alpha = accentA),
        addActionBg = base.addActionBg.copy(alpha = a),
        libraryBgTop = Color.Transparent,
        libraryBgBottom = Color.Transparent,
        settingsButtonBg = base.settingsButtonBg.copy(alpha = accentA),
        songCardBg = base.songCardBg.copy(alpha = a),
        songCardMoreBg = base.songCardMoreBg.copy(alpha = (a + 0.10f).coerceIn(0.24f, 0.95f)),
        pillTabInactiveBg = base.pillTabInactiveBg.copy(alpha = a)
    )
}
