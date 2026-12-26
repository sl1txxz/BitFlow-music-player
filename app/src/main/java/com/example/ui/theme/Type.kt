package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

enum class AppFontPreset(
    val label: String,
    val subtitle: String,
    val defaultFlexWidth: Float = 100f,
    val defaultFlexRoundness: Float = 100f
) {
    GOOGLE_SANS_ROUNDED(
        label = "Google Sans Rounded",
        subtitle = "Warm rounded geometric default",
        defaultFlexWidth = 100f,
        defaultFlexRoundness = 100f
    ),
    GOOGLE_SANS_FLEX_WIDE_ROUNDED(
        label = "Wide Google Sans Flex Rounded",
        subtitle = "Expanded variable width with rounded Flex strokes",
        defaultFlexWidth = 138f,
        defaultFlexRoundness = 100f
    ),
    GOOGLE_SANS_FLEX(
        label = "Google Sans Flex",
        subtitle = "Crisp geometric sans",
        defaultFlexWidth = 100f,
        defaultFlexRoundness = 0f
    ),
    OUTFIT(
        label = "Outfit",
        subtitle = "Modern wide-cut geometric sans"
    ),
    PLUS_JAKARTA_SANS(
        label = "Plus Jakarta Sans",
        subtitle = "Balanced editorial humanist sans"
    ),
    PLAYFAIR_DISPLAY(
        label = "Playfair Display",
        subtitle = "High-contrast serif display"
    ),
    CUSTOM(
        label = "Custom Font",
        subtitle = "Imported .ttf / .otf file"
    );

    val supportsFlexAxes: Boolean
        get() = this == GOOGLE_SANS_ROUNDED ||
            this == GOOGLE_SANS_FLEX_WIDE_ROUNDED ||
            this == GOOGLE_SANS_FLEX
}

enum class HomeHeaderFontOption(val label: String) {
    MATCH_APP("Match App"),
    GOOGLE_SANS_ROUNDED("GS Rounded"),
    GOOGLE_SANS_FLEX_WIDE_ROUNDED("Wide Flex Rounded"),
    GOOGLE_SANS_FLEX("GS Flex"),
    OUTFIT("Outfit"),
    PLUS_JAKARTA_SANS("Plus Jakarta"),
    PLAYFAIR_DISPLAY("Playfair"),
    CUSTOM("Custom .ttf/.otf")
}

private val GoogleSansWeights = listOf(
    FontWeight.Light,
    FontWeight.Normal,
    FontWeight.Medium,
    FontWeight.SemiBold,
    FontWeight.Bold
)

private val VariableFlexWeights = listOf(
    FontWeight.Thin,
    FontWeight.Light,
    FontWeight.Normal,
    FontWeight.Medium,
    FontWeight.SemiBold,
    FontWeight.Bold,
    FontWeight.ExtraBold
)

@OptIn(ExperimentalTextApi::class)
private fun googleSansFlexOptical(opticalSize: Float): FontFamily = FontFamily(
    GoogleSansWeights.map { weight ->
        Font(
            resId = R.font.google_sans_flex,
            weight = weight,
            variationSettings = FontVariation.Settings(
                FontVariation.weight(weight.weight),
                FontVariation.Setting("opsz", opticalSize.coerceIn(6f, 144f))
            )
        )
    }
)

/**
 * Builds a true variable Google Sans Flex Rounded [FontFamily] backed by
 * `google_sans_rounded_regular.ttf` (which exposes `wdth` 25..151, `wght` 1..1000,
 * `opsz` 6..144, and `GRAD` 0..100). When [roundness] drops below 35 near normal width,
 * switches smoothly to the crisp unrounded geometric [GoogleSansFlexGeometricFontFamily].
 */
@OptIn(ExperimentalTextApi::class)
fun buildGoogleSansFlexRoundedFontFamily(
    width: Float = 100f,
    roundness: Float = 100f
): FontFamily {
    val clampedWidth = width.coerceIn(75f, 150f)
    val clampedRoundness = roundness.coerceIn(0f, 100f)
    if (clampedRoundness < 35f && clampedWidth in 97f..103f) {
        return GoogleSansFlexFontFamily
    }
    if (clampedRoundness >= 95f && clampedWidth in 98.5f..101.5f) {
        return GoogleSansRoundedFontFamily
    }
    val opsz = (16f + (clampedRoundness / 100f) * 20f).coerceIn(6f, 144f)
    val grade = ((clampedRoundness / 100f) * 14f).coerceIn(0f, 100f)
    return FontFamily(
        VariableFlexWeights.map { weight ->
            Font(
                resId = R.font.google_sans_rounded_regular,
                weight = weight,
                variationSettings = FontVariation.Settings(
                    FontVariation.weight(weight.weight),
                    FontVariation.Setting("wdth", clampedWidth),
                    FontVariation.Setting("opsz", opsz),
                    FontVariation.Setting("GRAD", grade)
                )
            )
        }
    )
}

val GoogleSansRoundedFontFamily: FontFamily = FontFamily(
    Font(R.font.google_sans_rounded_thin, FontWeight.Thin),
    Font(R.font.google_sans_rounded_light, FontWeight.Light),
    Font(R.font.google_sans_rounded_regular, FontWeight.Normal),
    Font(R.font.google_sans_rounded_medium, FontWeight.Medium),
    Font(R.font.google_sans_rounded_bold, FontWeight.SemiBold),
    Font(R.font.google_sans_rounded_bold, FontWeight.Bold)
)

val GoogleSansRoundedBoldFontFamily: FontFamily = FontFamily(
    Font(R.font.google_sans_rounded_bold, FontWeight.Bold),
    Font(R.font.google_sans_rounded_bold, FontWeight.SemiBold),
    Font(R.font.google_sans_rounded_bold, FontWeight.ExtraBold)
)

val GoogleSansRoundedThinFontFamily: FontFamily = FontFamily(
    Font(R.font.google_sans_rounded_thin, FontWeight.Thin),
    Font(R.font.google_sans_rounded_light, FontWeight.Light),
    Font(R.font.google_sans_rounded_thin, FontWeight.Normal)
)

val GoogleSansRoundedWideFontFamily: FontFamily =
    buildGoogleSansFlexRoundedFontFamily(width = 138f, roundness = 100f)

val GoogleSansFlexFontFamily: FontFamily = googleSansFlexOptical(16f)

val OutfitFontFamily: FontFamily = FontFamily(
    Font(R.font.outfit, FontWeight.Normal),
    Font(R.font.outfit, FontWeight.Medium),
    Font(R.font.outfit, FontWeight.SemiBold),
    Font(R.font.outfit, FontWeight.Bold)
)

val PlusJakartaSansFontFamily: FontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val PlayfairDisplayFontFamily: FontFamily = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal),
    Font(R.font.playfair_display, FontWeight.Medium),
    Font(R.font.playfair_display, FontWeight.SemiBold),
    Font(R.font.playfair_display, FontWeight.Bold)
)

fun resolveAppFontFamily(
    preset: AppFontPreset = AppFontPreset.GOOGLE_SANS_ROUNDED,
    flexWidth: Float = 100f,
    flexRoundness: Float = 100f,
    customFontPath: String? = null
): FontFamily = when (preset) {
    AppFontPreset.GOOGLE_SANS_ROUNDED ->
        buildGoogleSansFlexRoundedFontFamily(width = flexWidth, roundness = flexRoundness)
    AppFontPreset.GOOGLE_SANS_FLEX_WIDE_ROUNDED ->
        buildGoogleSansFlexRoundedFontFamily(width = flexWidth.coerceAtLeast(112f), roundness = flexRoundness.coerceAtLeast(50f))
    AppFontPreset.GOOGLE_SANS_FLEX ->
        if (flexRoundness >= 35f || flexWidth !in 97f..103f) {
            buildGoogleSansFlexRoundedFontFamily(width = flexWidth, roundness = flexRoundness)
        } else {
            GoogleSansFlexFontFamily
        }
    AppFontPreset.OUTFIT -> OutfitFontFamily
    AppFontPreset.PLUS_JAKARTA_SANS -> PlusJakartaSansFontFamily
    AppFontPreset.PLAYFAIR_DISPLAY -> PlayfairDisplayFontFamily
    AppFontPreset.CUSTOM ->
        CustomFontManager.resolveFontFamily(customFontPath)
            ?: buildGoogleSansFlexRoundedFontFamily(width = flexWidth, roundness = flexRoundness)
}

fun resolveHomeHeaderFontFamily(
    option: HomeHeaderFontOption = HomeHeaderFontOption.MATCH_APP,
    appPreset: AppFontPreset = AppFontPreset.GOOGLE_SANS_ROUNDED,
    flexWidth: Float = 100f,
    flexRoundness: Float = 100f,
    customFontPath: String? = null
): FontFamily = when (option) {
    HomeHeaderFontOption.MATCH_APP ->
        resolveAppFontFamily(appPreset, flexWidth, flexRoundness, customFontPath)
    HomeHeaderFontOption.GOOGLE_SANS_ROUNDED -> GoogleSansRoundedFontFamily
    HomeHeaderFontOption.GOOGLE_SANS_FLEX_WIDE_ROUNDED ->
        buildGoogleSansFlexRoundedFontFamily(width = flexWidth.coerceAtLeast(138f), roundness = 100f)
    HomeHeaderFontOption.GOOGLE_SANS_FLEX -> GoogleSansFlexFontFamily
    HomeHeaderFontOption.OUTFIT -> OutfitFontFamily
    HomeHeaderFontOption.PLUS_JAKARTA_SANS -> PlusJakartaSansFontFamily
    HomeHeaderFontOption.PLAYFAIR_DISPLAY -> PlayfairDisplayFontFamily
    HomeHeaderFontOption.CUSTOM ->
        CustomFontManager.resolveFontFamily(customFontPath) ?: GoogleSansRoundedFontFamily
}

val LocalHomeHeaderFontFamily = staticCompositionLocalOf<FontFamily> { GoogleSansRoundedFontFamily }

private fun TextStyle.withAppFont(customFont: FontFamily?): TextStyle {
    val family = customFont ?: GoogleSansRoundedFontFamily
    return copy(fontFamily = family)
}

private val BaseSonoraTypography = Typography(
    displayLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 42.sp,
        lineHeight = 48.sp,
        letterSpacing = (-0.5).sp
    ),
    displayMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.3).sp
    ),
    displaySmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 34.sp
    ),
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

/**
 * Builds the app-wide Material 3 typography using the resolved [FontFamily]
 * (selected preset, Flex width/roundness axes, or imported `.ttf`/`.otf`).
 */
fun buildAppTypography(customFont: FontFamily? = null): Typography = with(BaseSonoraTypography) {
    Typography(
        displayLarge = displayLarge.withAppFont(customFont),
        displayMedium = displayMedium.withAppFont(customFont),
        displaySmall = displaySmall.withAppFont(customFont),
        headlineLarge = headlineLarge.withAppFont(customFont),
        headlineMedium = headlineMedium.withAppFont(customFont),
        headlineSmall = headlineSmall.withAppFont(customFont),
        titleLarge = titleLarge.withAppFont(customFont),
        titleMedium = titleMedium.withAppFont(customFont),
        titleSmall = titleSmall.withAppFont(customFont),
        bodyLarge = bodyLarge.withAppFont(customFont),
        bodyMedium = bodyMedium.withAppFont(customFont),
        bodySmall = bodySmall.withAppFont(customFont),
        labelLarge = labelLarge.withAppFont(customFont),
        labelMedium = labelMedium.withAppFont(customFont),
        labelSmall = labelSmall.withAppFont(customFont)
    )
}

val SonoraTypography: Typography = buildAppTypography(null)

val ExpressivePlusTypography: Typography = SonoraTypography.copy(
    headlineMedium = SonoraTypography.headlineMedium.copy(
        fontSize = 26.sp,
        lineHeight = 31.sp,
        letterSpacing = (-0.4).sp
    ),
    titleMedium = SonoraTypography.titleMedium.copy(
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = SonoraTypography.bodyLarge.copy(
        fontSize = 16.sp,
        lineHeight = 22.sp
    )
)
