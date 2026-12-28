package com.example.ui.theme

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.util.LruCache
import android.provider.Settings
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.get
import androidx.core.net.toUri
import com.example.player.PlaybackProgress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min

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
 * Automatically adapts damping and stiffness to the user's [AnimationIntensity] setting
 * (Calm, Balanced, or Extra Bouncy) while keeping opacity/color effects crisp and non-bouncy.
 */
object ExpressiveMotion {
    const val MINI_BOUNCE_DAMPING = 0.62f
    const val TACTILE_BOUNCE_DAMPING = 0.56f
    const val EXPAND_BOUNCE_DAMPING = 0.64f

    @Volatile
    var currentIntensity: AnimationIntensity = AnimationIntensity.BALANCED

    fun <T> spatialSpring(
        intensity: AnimationIntensity = currentIntensity
    ) = spring<T>(
        dampingRatio = intensity.resolveDamping(MINI_BOUNCE_DAMPING),
        stiffness = intensity.resolveStiffness(Spring.StiffnessMediumLow)
    )

    fun <T> bouncySpatialSpring(
        intensity: AnimationIntensity = currentIntensity
    ) = spring<T>(
        dampingRatio = intensity.resolveDamping(0.54f),
        stiffness = intensity.resolveStiffness(Spring.StiffnessMedium)
    )

    fun <T> fastEffectsSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )

    fun <T> spatialFast(
        reducedMotion: Boolean = false,
        intensity: AnimationIntensity = currentIntensity
    ): FiniteAnimationSpec<T> =
        if (reducedMotion) snap()
        else spring(
            dampingRatio = intensity.resolveDamping(0.58f),
            stiffness = intensity.resolveStiffness(500f)
        )

    fun <T> pageEnterSpring(
        reducedMotion: Boolean = false,
        intensity: AnimationIntensity = currentIntensity
    ): FiniteAnimationSpec<T> =
        if (reducedMotion) snap()
        else spring(
            dampingRatio = intensity.resolveDamping(0.58f),
            stiffness = intensity.resolveStiffness(340f)
        )

    fun <T> pillSpatialSpring(
        reducedMotion: Boolean = false,
        intensity: AnimationIntensity = currentIntensity
    ): FiniteAnimationSpec<T> =
        if (reducedMotion) snap()
        else spring(
            dampingRatio = intensity.resolveDamping(0.50f),
            stiffness = intensity.resolveStiffness(420f)
        )

    fun effectsFast(reducedMotion: Boolean = false): FiniteAnimationSpec<Color> =
        if (reducedMotion) snap()
        else spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        )

    fun effectsFloatFast(reducedMotion: Boolean = false): FiniteAnimationSpec<Float> =
        if (reducedMotion) snap()
        else spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        )

    fun <T> miniBounceSpring(
        reducedMotion: Boolean = false,
        stiffness: Float = Spring.StiffnessMedium,
        dampingRatio: Float = MINI_BOUNCE_DAMPING,
        intensity: AnimationIntensity = currentIntensity
    ): FiniteAnimationSpec<T> =
        if (reducedMotion) snap()
        else spring(
            dampingRatio = intensity.resolveDamping(dampingRatio),
            stiffness = intensity.resolveStiffness(stiffness)
        )

    fun <T> expressiveExpandSpring(
        reducedMotion: Boolean = false,
        intensity: AnimationIntensity = currentIntensity
    ): FiniteAnimationSpec<T> =
        if (reducedMotion) snap()
        else spring(
            dampingRatio = intensity.resolveDamping(EXPAND_BOUNCE_DAMPING),
            stiffness = intensity.resolveStiffness(380f)
        )

    fun <T> snappyTween(
        durationMs: Int = 220,
        delayMs: Int = 0,
        reducedMotion: Boolean = false,
        intensity: AnimationIntensity = currentIntensity
    ): TweenSpec<T> {
        val durationScale = when (intensity) {
            AnimationIntensity.CALM -> 1.18f
            AnimationIntensity.BALANCED -> 1.0f
            AnimationIntensity.EXTRA_BOUNCY -> 0.88f
        }
        val scaledDuration = (durationMs * durationScale).toInt().coerceIn(0, 320)
        return tween(
            durationMillis = if (reducedMotion) 0 else scaledDuration,
            delayMillis = if (reducedMotion) 0 else delayMs.coerceAtLeast(0),
            easing = FastOutSlowInEasing
        )
    }

    fun <T> tactileSpring(
        reducedMotion: Boolean = false,
        intensity: AnimationIntensity = currentIntensity
    ): FiniteAnimationSpec<T> =
        if (reducedMotion) snap()
        else spring(
            dampingRatio = intensity.resolveDamping(TACTILE_BOUNCE_DAMPING),
            stiffness = intensity.resolveStiffness(820f)
        )

    fun <T> snappySpatialSpec(
        reducedMotion: Boolean = false,
        intensity: AnimationIntensity = currentIntensity
    ): FiniteAnimationSpec<T> =
        if (reducedMotion) snap()
        else spring(
            dampingRatio = intensity.resolveDamping(EXPAND_BOUNCE_DAMPING),
            stiffness = intensity.resolveStiffness(400f)
        )

    /**
     * Full-width upward slide-and-rise spring with a lively touchdown cushion bounce.
     */
    fun <T> sheetRiseSpring(
        reducedMotion: Boolean = false,
        intensity: AnimationIntensity = currentIntensity
    ): FiniteAnimationSpec<T> =
        if (reducedMotion) snap()
        else spring(
            dampingRatio = intensity.resolveDamping(0.62f),
            stiffness = intensity.resolveStiffness(300f)
        )

    /**
     * Emphasized-standard close curve for balanced, non-popping sheet dismissal.
     */
    fun <T> sheetCloseTween(
        durationMs: Int = 220,
        reducedMotion: Boolean = false
    ): TweenSpec<T> = tween(
        durationMillis = if (reducedMotion) 0 else durationMs.coerceIn(0, 300),
        easing = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)
    )

    /**
     * Smooth zero-bounce curve when minimizing Now Playing back to the mini player.
     */
    fun <T> sheetCollapseNoBounce(
        reducedMotion: Boolean = false,
        durationMs: Int = 240
    ): FiniteAnimationSpec<T> =
        if (reducedMotion) snap()
        else tween(
            durationMillis = durationMs.coerceIn(0, 320),
            easing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
        )

    /**
     * Direction-aware shared transition transform between the mini player and Now Playing:
     * keeps expressive expand feel when opening, and eliminates all bounce when minimizing.
     */
    @OptIn(ExperimentalSharedTransitionApi::class)
    fun miniPlayerBoundsTransform(
        reducedMotion: Boolean = false
    ): BoundsTransform = BoundsTransform { initialBounds, targetBounds ->
        val initialArea = initialBounds.width * initialBounds.height
        val targetArea = targetBounds.width * targetBounds.height
        if (targetArea > initialArea) {
            expressiveExpandSpring(reducedMotion)
        } else {
            sheetCollapseNoBounce(reducedMotion)
        }
    }
}

fun isSystemReducedMotion(context: Context): Boolean {
    return runCatching {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) <= 0f
    }.getOrDefault(false)
}

val LocalReducedMotion = staticCompositionLocalOf<Boolean?> { null }

val LocalPlaybackProgress = staticCompositionLocalOf<StateFlow<PlaybackProgress>?> { null }

@Composable
fun rememberReducedMotion(): Boolean {
    LocalReducedMotion.current?.let { return it }
    val context = LocalContext.current
    return remember(context) { isSystemReducedMotion(context) }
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

@Immutable
data class AlbumArtPalette(
    val seed: Color,
    val vibrant: Color,
    val darkSurface: Color,
    val accent: Color
)

private fun buildExtendedColors(
    colorScheme: ColorScheme,
    isDark: Boolean,
    usingDynamicColor: Boolean,
    customBackgroundActive: Boolean = false,
    cardOpacity: Float = 0.56f
): EchoXExtendedColors {
    val base = if (usingDynamicColor) {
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

    if (!customBackgroundActive) return base
    val a = cardOpacity.coerceIn(0.15f, 0.95f)
    val accentA = (a + 0.14f).coerceIn(0.28f, 0.95f)
    return base.copy(
        shuffleCard = base.shuffleCard.copy(alpha = accentA),
        recentCard = base.recentCard.copy(alpha = accentA),
        favoritesCard = base.favoritesCard.copy(alpha = accentA),
        mostPlayedCard = base.mostPlayedCard.copy(alpha = accentA),
        syncActionBg = base.syncActionBg.copy(alpha = accentA),
        addActionBg = base.addActionBg.copy(alpha = accentA),
        libraryBgTop = Color.Transparent,
        libraryBgBottom = Color.Transparent,
        settingsButtonBg = base.settingsButtonBg.copy(alpha = accentA),
        songCardBg = base.songCardBg.copy(alpha = a),
        songCardMoreBg = base.songCardMoreBg.copy(alpha = (a + 0.10f).coerceIn(0.24f, 0.95f)),
        pillTabInactiveBg = base.pillTabInactiveBg.copy(alpha = a)
    )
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

val LocalAlbumArtPalette = staticCompositionLocalOf<AlbumArtPalette?> { null }

enum class NowPlayingLook(val label: String) {
    DEFAULT("Default"),
    EXPRESSIVE("Expressive"),
    EXPRESSIVE_PLUS("Expressive+"),
    CARD_STYLE("Card Style"),
    EXTERA("Extera"),
    ACCORD("Accord"),
    EDITORIAL("Editorial"),
    POSTER("Poster"),
    SHIFT("Shift")
}

enum class MiniPlayerStyle(val label: String) {
    EXPRESSIVE("Expressive"),
    EXTERA("Extera"),
    SHIFT("Shift"),
    SHIFT_XPRESSIVE("shiftXpressive"),
    KODA("Koda")
}

enum class NavigationStyle(val label: String) {
    DEFAULT("default"),
    SHIFT("shift")
}

enum class HomeStyle(val label: String) {
    DEFAULT("default"),
    ECHO_X("BitFlow")
}

enum class NowPlayingAccentMode(val label: String) {
    ALBUM_ART("Album Art"),
    THEME("App Theme"),
    OCEAN_TEAL("Ocean Teal")
}

@Composable
fun SonoraTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    dynamicColor: Boolean = true,
    albumArtTheme: Boolean = false,
    activeArtUri: String? = null,
    customBackgroundActive: Boolean = false,
    customBackgroundCardOpacity: Float = 0.56f,
    animationIntensity: AnimationIntensity = AnimationIntensity.BALANCED,
    hapticsEnabled: Boolean = true,
    hapticStrength: HapticStrength = HapticStrength.MEDIUM,
    springPhysicsEnabled: Boolean = true,
    customFontPath: String? = null,
    appFontPreset: AppFontPreset = AppFontPreset.GOOGLE_SANS_ROUNDED,
    fontFlexWidth: Float = 100f,
    fontFlexRoundness: Float = 100f,
    homeHeaderFont: HomeHeaderFontOption = HomeHeaderFontOption.MATCH_APP,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val isDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    var extractedPalette by remember { mutableStateOf<AlbumArtPalette?>(null) }
    LaunchedEffect(albumArtTheme, activeArtUri) {
        extractedPalette = if (albumArtTheme && !activeArtUri.isNullOrBlank()) {
            extractAlbumArtPalette(context, activeArtUri)
        } else {
            null
        }
    }

    val usingDynamic = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val baseScheme = when {
        usingDynamic -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> SonoraDarkColorScheme
        else -> SonoraLightColorScheme
    }

    val targetScheme = if (albumArtTheme && extractedPalette != null) {
        buildAlbumArtColorScheme(baseScheme, extractedPalette!!, isDark)
    } else {
        baseScheme
    }

    val animatedPrimary by animateColorAsState(targetScheme.primary, tween(450), label = "themePrimary")
    val animatedPrimaryContainer by animateColorAsState(targetScheme.primaryContainer, tween(450), label = "themePrimaryC")
    val animatedSecondaryContainer by animateColorAsState(targetScheme.secondaryContainer, tween(450), label = "themeSecondaryC")
    val animatedTertiaryContainer by animateColorAsState(targetScheme.tertiaryContainer, tween(450), label = "themeTertiaryC")
    val animatedBackground by animateColorAsState(targetScheme.background, tween(450), label = "themeBg")
    val animatedSurface by animateColorAsState(targetScheme.surface, tween(450), label = "themeSurface")
    val animatedSurfaceContainer by animateColorAsState(targetScheme.surfaceContainer, tween(450), label = "themeSC")
    val animatedSurfaceContainerHigh by animateColorAsState(targetScheme.surfaceContainerHigh, tween(450), label = "themeSCH")

    val colorScheme = targetScheme.copy(
        primary = animatedPrimary,
        primaryContainer = animatedPrimaryContainer,
        secondaryContainer = animatedSecondaryContainer,
        tertiaryContainer = animatedTertiaryContainer,
        background = animatedBackground,
        surface = animatedSurface,
        surfaceContainer = animatedSurfaceContainer,
        surfaceContainerHigh = animatedSurfaceContainerHigh
    )

    val usesDynamicPalette = usingDynamic || (albumArtTheme && extractedPalette != null)
    val extendedColors = remember(colorScheme, isDark, usesDynamicPalette, customBackgroundActive, customBackgroundCardOpacity) {
        buildExtendedColors(
            colorScheme = colorScheme,
            isDark = isDark,
            usingDynamicColor = usesDynamicPalette,
            customBackgroundActive = customBackgroundActive,
            cardOpacity = customBackgroundCardOpacity
        )
    }

    val reducedMotion = remember(context) { isSystemReducedMotion(context) }
    val echoXHaptics = rememberEchoXHaptics(
        enabled = hapticsEnabled,
        strength = hapticStrength
    )
    ExpressiveMotion.currentIntensity = animationIntensity

    val resolvedFontFamily = remember(appFontPreset, fontFlexWidth, fontFlexRoundness, customFontPath) {
        resolveAppFontFamily(
            preset = appFontPreset,
            flexWidth = fontFlexWidth,
            flexRoundness = fontFlexRoundness,
            customFontPath = customFontPath
        )
    }
    val resolvedHomeHeaderFont = remember(
        homeHeaderFont,
        appFontPreset,
        fontFlexWidth,
        fontFlexRoundness,
        customFontPath
    ) {
        resolveHomeHeaderFontFamily(
            option = homeHeaderFont,
            appPreset = appFontPreset,
            flexWidth = fontFlexWidth,
            flexRoundness = fontFlexRoundness,
            customFontPath = customFontPath
        )
    }
    val appTypography = remember(resolvedFontFamily) {
        buildAppTypography(resolvedFontFamily)
    }

    CompositionLocalProvider(
        LocalEchoXExtendedColors provides extendedColors,
        LocalAlbumArtPalette provides extractedPalette,
        LocalReducedMotion provides reducedMotion,
        LocalAnimationIntensity provides animationIntensity,
        LocalEchoXHaptics provides echoXHaptics,
        LocalHomeHeaderFontFamily provides resolvedHomeHeaderFont
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = appTypography,
            shapes = SonoraShapes,
            content = content
        )
    }
}

private fun buildAlbumArtColorScheme(
    base: ColorScheme,
    palette: AlbumArtPalette,
    isDark: Boolean
): ColorScheme {
    val seed = palette.vibrant
    return if (isDark) {
        val bg = lerp(Color(0xFF0A0B10), seed, 0.16f)
        val surface = lerp(Color(0xFF101219), seed, 0.18f)
        val sc = lerp(Color(0xFF161923), seed, 0.22f)
        val sch = lerp(Color(0xFF1E2230), seed, 0.26f)
        val schh = lerp(Color(0xFF282D3E), seed, 0.30f)
        val primary = lerp(seed, Color.White, 0.45f)
        val primaryContainer = lerp(seed, Color(0xFF1C1E26), 0.38f)
        val secondaryContainer = lerp(palette.accent, Color(0xFF1B1E28), 0.48f)
        val tertiaryContainer = lerp(palette.seed, Color(0xFF1E1A26), 0.44f)
        base.copy(
            primary = primary,
            onPrimary = if (primary.luminance() > 0.5f) Color(0xFF14161D) else Color.White,
            primaryContainer = primaryContainer,
            onPrimaryContainer = Color.White,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = Color.White,
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = Color.White,
            background = bg,
            surface = surface,
            surfaceContainerLowest = lerp(Color(0xFF07080C), seed, 0.12f),
            surfaceContainerLow = lerp(Color(0xFF12141C), seed, 0.16f),
            surfaceContainer = sc,
            surfaceContainerHigh = sch,
            surfaceContainerHighest = schh
        )
    } else {
        val bg = lerp(Color(0xFFFDFDFF), seed, 0.08f)
        val surface = lerp(Color(0xFFFAFAFD), seed, 0.08f)
        val primary = lerp(seed, Color.Black, 0.35f)
        val primaryContainer = lerp(seed, Color.White, 0.72f)
        val secondaryContainer = lerp(palette.accent, Color.White, 0.76f)
        val tertiaryContainer = lerp(palette.seed, Color.White, 0.74f)
        base.copy(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = primaryContainer,
            onPrimaryContainer = Color(0xFF151722),
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = Color(0xFF151722),
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = Color(0xFF151722),
            background = bg,
            surface = surface,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = lerp(Color(0xFFF5F6FA), seed, 0.08f),
            surfaceContainer = lerp(Color(0xFFEDEFF7), seed, 0.12f),
            surfaceContainerHigh = lerp(Color(0xFFE5E8F2), seed, 0.16f),
            surfaceContainerHighest = lerp(Color(0xFFDCE0EC), seed, 0.20f)
        )
    }
}

private val albumArtPaletteCache = object : LruCache<String, AlbumArtPalette>(48) {}

suspend fun extractAlbumArtPalette(
    context: Context,
    artUri: String?
): AlbumArtPalette? {
    if (artUri.isNullOrBlank()) return null
    albumArtPaletteCache.get(artUri)?.let { return it }
    return withContext(Dispatchers.IO) {
        albumArtPaletteCache.get(artUri)?.let { return@withContext it }
        try {
            val bitmap = context.contentResolver.openInputStream(artUri.toUri())?.use { stream ->
                val opts = BitmapFactory.Options().apply {
                    inSampleSize = 8
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
                BitmapFactory.decodeStream(stream, null, opts)
            } ?: return@withContext null

            var rSum = 0L
            var gSum = 0L
            var bSum = 0L
            var count = 0L
            var bestVibrantPixel = 0
            var bestSatScore = -1f

            try {
                val stepX = (bitmap.width / 10).coerceAtLeast(1)
                val stepY = (bitmap.height / 10).coerceAtLeast(1)
                val hsv = FloatArray(3)
                for (x in 0 until bitmap.width step stepX) {
                    for (y in 0 until bitmap.height step stepY) {
                        val pixel = bitmap[x, y]
                        val r = android.graphics.Color.red(pixel)
                        val g = android.graphics.Color.green(pixel)
                        val b = android.graphics.Color.blue(pixel)
                        rSum += r
                        gSum += g
                        bSum += b
                        count++

                        android.graphics.Color.RGBToHSV(r, g, b, hsv)
                        val sat = hsv[1]
                        val valB = hsv[2]
                        // Prefer colorful mid-bright pixels for vibrant accents
                        val score = sat * (1f - kotlin.math.abs(valB - 0.58f))
                        if (score > bestSatScore && valB > 0.18f) {
                            bestSatScore = score
                            bestVibrantPixel = pixel
                        }
                    }
                }
            } finally {
                bitmap.recycle()
            }
            if (count == 0L) return@withContext null

            val avgR = (rSum / count) / 255f
            val avgG = (gSum / count) / 255f
            val avgB = (bSum / count) / 255f
            val seed = Color(avgR, avgG, avgB, 1f)

            val vibrant = if (bestSatScore > 0.12f) {
                Color(
                    red = android.graphics.Color.red(bestVibrantPixel) / 255f,
                    green = android.graphics.Color.green(bestVibrantPixel) / 255f,
                    blue = android.graphics.Color.blue(bestVibrantPixel) / 255f,
                    alpha = 1f
                )
            } else {
                seed
            }

            val darkSurface = Color(
                red = (avgR * 0.42f + 0.12f).coerceIn(0.08f, 0.38f),
                green = (avgG * 0.34f + 0.08f).coerceIn(0.05f, 0.30f),
                blue = (avgB * 0.44f + 0.14f).coerceIn(0.08f, 0.42f),
                alpha = 1f
            )

            val accentHsv = FloatArray(3)
            android.graphics.Color.colorToHSV(
                android.graphics.Color.rgb(
                    (vibrant.red * 255).toInt(),
                    (vibrant.green * 255).toInt(),
                    (vibrant.blue * 255).toInt()
                ),
                accentHsv
            )
            accentHsv[0] = (accentHsv[0] + 48f) % 360f
            accentHsv[1] = max(0.45f, accentHsv[1])
            accentHsv[2] = min(0.92f, max(0.55f, accentHsv[2]))
            val accent = Color(android.graphics.Color.HSVToColor(accentHsv))

            AlbumArtPalette(
                seed = seed,
                vibrant = vibrant,
                darkSurface = darkSurface,
                accent = accent
            ).also { albumArtPaletteCache.put(artUri, it) }
        } catch (_: Throwable) {
            null
        }
    }
}

@Immutable
data class ExpressiveNowPlayingPalette(
    val bgTop: Color,
    val bgBottom: Color,
    val pillAccent: Color,
    val onPillAccent: Color,
    val titleColor: Color,
    val subtitleColor: Color,
    val seekActive: Color,
    val seekInactive: Color,
    val dockBg: Color,
    val dockInactiveBtn: Color,
    val menuBg: Color
)

fun buildExpressiveNowPlayingPalette(
    albumArtPalette: AlbumArtPalette?,
    fallbackColorScheme: ColorScheme,
    accentMode: NowPlayingAccentMode = NowPlayingAccentMode.ALBUM_ART
): ExpressiveNowPlayingPalette {
    val baseColor = when (accentMode) {
        NowPlayingAccentMode.ALBUM_ART -> albumArtPalette?.vibrant ?: fallbackColorScheme.primary
        NowPlayingAccentMode.THEME -> fallbackColorScheme.primary
        NowPlayingAccentMode.OCEAN_TEAL -> Color(0xFF0E8A96)
    }
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(
        android.graphics.Color.rgb(
            (baseColor.red * 255f).toInt().coerceIn(0, 255),
            (baseColor.green * 255f).toInt().coerceIn(0, 255),
            (baseColor.blue * 255f).toInt().coerceIn(0, 255)
        ),
        hsv
    )
    val hue = hsv[0]
    val srcSat = hsv[1]
    val isNeutralCover = srcSat < 0.08f
    val richSat = if (isNeutralCover) 0.06f else srcSat.coerceIn(0.42f, 0.82f)

    val bgTop = Color(
        android.graphics.Color.HSVToColor(
            floatArrayOf(hue, richSat, if (isNeutralCover) 0.28f else 0.44f)
        )
    )
    val bgBottom = Color(
        android.graphics.Color.HSVToColor(
            floatArrayOf(hue, (richSat * 1.05f).coerceAtMost(0.88f), if (isNeutralCover) 0.16f else 0.26f)
        )
    )
    val luminousHighlight = Color(
        android.graphics.Color.HSVToColor(
            floatArrayOf(hue, if (isNeutralCover) 0.04f else (richSat * 0.48f).coerceIn(0.24f, 0.48f), 0.96f)
        )
    )
    val pillAccent = lerp(luminousHighlight, Color.White, 0.16f)
    val onPillAccent = lerp(bgBottom, Color.Black, 0.58f)

    return ExpressiveNowPlayingPalette(
        bgTop = bgTop,
        bgBottom = bgBottom,
        pillAccent = pillAccent,
        onPillAccent = onPillAccent,
        titleColor = pillAccent,
        subtitleColor = Color.White.copy(alpha = 0.86f),
        seekActive = pillAccent,
        seekInactive = Color.White.copy(alpha = 0.26f),
        dockBg = Color.Black.copy(alpha = 0.24f),
        dockInactiveBtn = Color.White.copy(alpha = 0.15f),
        menuBg = lerp(bgBottom, Color.Black, 0.25f)
    )
}

