package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val SonoraDarkColorScheme = darkColorScheme(
    primary = PeriwinklePrimary,
    onPrimary = PeriwinkleOnPrimary,
    primaryContainer = PeriwinklePrimaryContainer,
    onPrimaryContainer = PeriwinkleOnPrimaryContainer,
    secondary = NavySecondary,
    onSecondary = NavyOnSecondary,
    secondaryContainer = NavySecondaryContainer,
    onSecondaryContainer = NavyOnSecondaryContainer,
    tertiary = RoseTertiary,
    onTertiary = RoseOnTertiary,
    tertiaryContainer = RoseTertiaryContainer,
    onTertiaryContainer = RoseOnTertiaryContainer,
    background = NavyBackground,
    onBackground = NavyOnSurface,
    surface = NavySurface,
    onSurface = NavyOnSurface,
    surfaceVariant = NavySurfaceContainerHigh,
    onSurfaceVariant = NavyOnSurfaceVariant,
    surfaceContainerLowest = NavySurfaceLowest,
    surfaceContainerLow = NavySurfaceLow,
    surfaceContainer = NavySurfaceContainer,
    surfaceContainerHigh = NavySurfaceContainerHigh,
    surfaceContainerHighest = NavySurfaceContainerHighest,
    outline = NavyOutline,
    outlineVariant = NavyOutlineVariant
)

private val SonoraLightColorScheme = lightColorScheme(
    primary = IndigoPrimary,
    onPrimary = IndigoOnPrimary,
    primaryContainer = IndigoPrimaryContainer,
    onPrimaryContainer = IndigoOnPrimaryContainer,
    secondary = MistSecondary,
    onSecondary = MistOnSecondary,
    secondaryContainer = MistSecondaryContainer,
    onSecondaryContainer = MistOnSecondaryContainer,
    tertiary = MistTertiary,
    onTertiary = MistOnTertiary,
    tertiaryContainer = MistTertiaryContainer,
    onTertiaryContainer = MistOnTertiaryContainer,
    background = MistBackground,
    onBackground = MistOnSurface,
    surface = MistSurface,
    onSurface = MistOnSurface,
    surfaceVariant = MistSurfaceContainerHigh,
    onSurfaceVariant = MistOnSurfaceVariant,
    surfaceContainerLowest = MistSurfaceLowest,
    surfaceContainerLow = MistSurfaceLow,
    surfaceContainer = MistSurfaceContainer,
    surfaceContainerHigh = MistSurfaceContainerHigh,
    surfaceContainerHighest = MistSurfaceContainerHighest,
    outline = MistOutline,
    outlineVariant = MistOutlineVariant
)

@Immutable
data class EchoXExtendedColors(
    val shuffleCard: Color,
    val recentCard: Color,
    val favoritesCard: Color,
    val mostPlayedCard: Color,
    val statCardContent: Color,
    val statCardSubtext: Color,
    val syncActionBg: Color,
    val addActionBg: Color,
    val actionIconTint: Color,
    val libraryBgTop: Color,
    val libraryBgBottom: Color,
    val settingsButtonBg: Color,
    val settingsButtonIcon: Color,
    val songCardBg: Color,
    val songCardMoreBg: Color,
    val pillTabInactiveBg: Color
)

private val DarkExtendedColors = EchoXExtendedColors(
    shuffleCard = StatShuffleDark,
    recentCard = StatRecentDark,
    favoritesCard = StatFavoritesDark,
    mostPlayedCard = StatMostPlayedDark,
    statCardContent = Color.White,
    statCardSubtext = Color(0xFFD7DFF5),
    syncActionBg = StatSyncButtonDark,
    addActionBg = StatAddButtonDark,
    actionIconTint = Color.White,
    libraryBgTop = NavyBackground,
    libraryBgBottom = NavyBackgroundDeep,
    settingsButtonBg = CobaltSettingsBgDark,
    settingsButtonIcon = CobaltSettingsIconDark,
    songCardBg = NavySurfaceContainerHigh,
    songCardMoreBg = NavySurfaceContainerHighest,
    pillTabInactiveBg = NavySurfaceContainer
)

private val LightExtendedColors = EchoXExtendedColors(
    shuffleCard = StatShuffleLight,
    recentCard = StatRecentLight,
    favoritesCard = StatFavoritesLight,
    mostPlayedCard = StatMostPlayedLight,
    statCardContent = MistOnSurface,
    statCardSubtext = MistOnSurfaceVariant,
    syncActionBg = StatSyncButtonLight,
    addActionBg = StatAddButtonLight,
    actionIconTint = MistOnSurface,
    libraryBgTop = MistBackground,
    libraryBgBottom = MistSurfaceLow,
    settingsButtonBg = CobaltSettingsBgLight,
    settingsButtonIcon = CobaltSettingsIconLight,
    songCardBg = MistSurfaceLowest,
    songCardMoreBg = MistSurfaceContainer,
    pillTabInactiveBg = MistSurfaceContainer
)

val LocalEchoXExtendedColors = staticCompositionLocalOf { DarkExtendedColors }

val SonoraShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

enum class AppThemeMode(val label: String) {
    DARK("Dark Navy"),
    LIGHT("Light Mist"),
    SYSTEM("Follow System")
}

@Composable
fun SonoraTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> SonoraDarkColorScheme
        else -> SonoraLightColorScheme
    }

    val extendedColors = if (isDark) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalEchoXExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SonoraTypography,
            shapes = SonoraShapes,
            content = content
        )
    }
}
