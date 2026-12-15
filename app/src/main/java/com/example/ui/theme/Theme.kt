package com.example.ui.theme

import android.os.Build
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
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
import androidx.compose.ui.unit.Dp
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

/**
 * Material 3 Expressive physics-driven spring motion specs aligned with m3.material.io.
 */
object ExpressiveMotion {
    fun <T> spatialSpring() = spring<T>(
        dampingRatio = 0.72f,
        stiffness = Spring.StiffnessMediumLow
    )

    fun <T> bouncySpatialSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium
    )

    fun <T> fastEffectsSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )
}

@Immutable
data class EchoXExtendedColors(
    val shuffleCard: Color,
    val shuffleCardContent: Color,
    val recentCard: Color,
    val recentCardContent: Color,
    val favoritesCard: Color,
    val favoritesCardContent: Color,
    val mostPlayedCard: Color,
    val mostPlayedCardContent: Color,
    val syncActionBg: Color,
    val syncActionContent: Color,
    val addActionBg: Color,
    val addActionContent: Color,
    val libraryBgTop: Color,
    val libraryBgBottom: Color,
    val settingsButtonBg: Color,
    val settingsButtonIcon: Color,
    val songCardBg: Color,
    val songCardMoreBg: Color,
    val pillTabInactiveBg: Color
)

private fun buildExtendedColors(
    colorScheme: ColorScheme,
    isDark: Boolean,
    usingDynamicColor: Boolean
): EchoXExtendedColors {
    return if (usingDynamicColor) {
        EchoXExtendedColors(
            shuffleCard = colorScheme.primaryContainer,
            shuffleCardContent = colorScheme.onPrimaryContainer,
            recentCard = colorScheme.tertiaryContainer,
            recentCardContent = colorScheme.onTertiaryContainer,
            favoritesCard = colorScheme.surfaceContainerHigh,
            favoritesCardContent = colorScheme.onSurface,
            mostPlayedCard = colorScheme.secondaryContainer,
            mostPlayedCardContent = colorScheme.onSecondaryContainer,
            syncActionBg = colorScheme.secondaryContainer,
            syncActionContent = colorScheme.onSecondaryContainer,
            addActionBg = colorScheme.primaryContainer,
            addActionContent = colorScheme.onPrimaryContainer,
            libraryBgTop = colorScheme.surface,
            libraryBgBottom = colorScheme.surfaceContainerLowest,
            settingsButtonBg = colorScheme.primaryContainer,
            settingsButtonIcon = colorScheme.onPrimaryContainer,
            songCardBg = colorScheme.surfaceContainerHigh,
            songCardMoreBg = colorScheme.surfaceContainerHighest,
            pillTabInactiveBg = colorScheme.surfaceContainer
        )
    } else if (isDark) {
        EchoXExtendedColors(
            shuffleCard = StatShuffleDark,
            shuffleCardContent = Color.White,
            recentCard = StatRecentDark,
            recentCardContent = Color.White,
            favoritesCard = StatFavoritesDark,
            favoritesCardContent = Color.White,
            mostPlayedCard = StatMostPlayedDark,
            mostPlayedCardContent = Color.White,
            syncActionBg = StatSyncButtonDark,
            syncActionContent = Color.White,
            addActionBg = StatAddButtonDark,
            addActionContent = Color.White,
            libraryBgTop = NavyBackground,
            libraryBgBottom = NavyBackgroundDeep,
            settingsButtonBg = CobaltSettingsBgDark,
            settingsButtonIcon = CobaltSettingsIconDark,
            songCardBg = NavySurfaceContainerHigh,
            songCardMoreBg = NavySurfaceContainerHighest,
            pillTabInactiveBg = NavySurfaceContainer
        )
    } else {
        EchoXExtendedColors(
            shuffleCard = StatShuffleLight,
            shuffleCardContent = MistOnSurface,
            recentCard = StatRecentLight,
            recentCardContent = MistOnSurface,
            favoritesCard = StatFavoritesLight,
            favoritesCardContent = MistOnSurface,
            mostPlayedCard = StatMostPlayedLight,
            mostPlayedCardContent = MistOnSurface,
            syncActionBg = StatSyncButtonLight,
            syncActionContent = MistOnSurface,
            addActionBg = StatAddButtonLight,
            addActionContent = MistOnSurface,
            libraryBgTop = MistBackground,
            libraryBgBottom = MistSurfaceLow,
            settingsButtonBg = CobaltSettingsBgLight,
            settingsButtonIcon = CobaltSettingsIconLight,
            songCardBg = MistSurfaceLowest,
            songCardMoreBg = MistSurfaceContainer,
            pillTabInactiveBg = MistSurfaceContainer
        )
    }
}

val LocalEchoXExtendedColors = staticCompositionLocalOf {
    buildExtendedColors(SonoraDarkColorScheme, isDark = true, usingDynamicColor = false)
}

val SonoraShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

enum class AppThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System")
}

@Composable
fun SonoraTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val usingDynamic = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colorScheme = when {
        usingDynamic -> {
            val context = LocalContext.current
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> SonoraDarkColorScheme
        else -> SonoraLightColorScheme
    }

    val extendedColors = buildExtendedColors(
        colorScheme = colorScheme,
        isDark = isDark,
        usingDynamicColor = usingDynamic
    )

    CompositionLocalProvider(LocalEchoXExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SonoraTypography,
            shapes = SonoraShapes,
            content = content
        )
    }
}
