package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

private val GoogleSansWeights = listOf(
    FontWeight.Light,
    FontWeight.Normal,
    FontWeight.Medium,
    FontWeight.SemiBold,
    FontWeight.Bold
)

/**
 * Variable Google Sans Flex at a single optical size (`opsz`). Display text gets
 * tighter cuts while small labels stay open and crisp.
 */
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

val GoogleSansRoundedWideFontFamily: FontFamily = FontFamily(
    Font(R.font.outfit, FontWeight.Bold),
    Font(R.font.google_sans_rounded_bold, FontWeight.SemiBold),
    Font(R.font.google_sans_rounded_medium, FontWeight.Medium)
)

val GoogleSansFlexFontFamily: FontFamily = googleSansFlexOptical(16f)

val PlayfairDisplayFontFamily: FontFamily = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal),
    Font(R.font.playfair_display, FontWeight.Medium),
    Font(R.font.playfair_display, FontWeight.SemiBold),
    Font(R.font.playfair_display, FontWeight.Bold)
)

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
 * Builds the app-wide Material 3 typography using either the user's custom `.ttf`/`.otf`
 * font or the default Google Sans Rounded font family.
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
