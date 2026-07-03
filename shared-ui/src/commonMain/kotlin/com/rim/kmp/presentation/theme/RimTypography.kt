package com.rim.kmp.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import com.rim.kmp.presentation.*

/**
 * Builds the Nunito font family from Compose Multiplatform resources.
 * 9 weights mapped to 8 TTF resources (ExtraLight covers both Thin 100 and ExtraLight 200).
 */
@Composable
fun rememberNunitoFontFamily(): FontFamily {
    val thin = Font(Res.font.nunito_extralight, weight = FontWeight.Thin)
    val extraLight = Font(Res.font.nunito_extralight, weight = FontWeight.ExtraLight)
    val light = Font(Res.font.nunito_light, weight = FontWeight.Light)
    val regular = Font(Res.font.nunito_regular, weight = FontWeight.Normal)
    val medium = Font(Res.font.nunito_medium, weight = FontWeight.Medium)
    val semiBold = Font(Res.font.nunito_semibold, weight = FontWeight.SemiBold)
    val bold = Font(Res.font.nunito_bold, weight = FontWeight.Bold)
    val extraBold = Font(Res.font.nunito_extrabold, weight = FontWeight.ExtraBold)
    val black = Font(Res.font.nunito_black, weight = FontWeight.Black)

    return remember(thin, extraLight, light, regular, medium, semiBold, bold, extraBold, black) {
        FontFamily(thin, extraLight, light, regular, medium, semiBold, bold, extraBold, black)
    }
}

/**
 * Typography matching the Flutter TextTheme in arch-refs/rim-flutter/lib/themes/dark/dark_theme_data.dart.
 * Uses [RimDesignTokens.textPrimary] as the default color — applied via RimTheme.
 * All styles use [NunitoFontFamily] to match the Flutter Nunito typeface.
 */
fun rimTypography(fontFamily: FontFamily): Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W300,
        fontSize = 96.sp,
        letterSpacing = (-1.5).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W300,
        fontSize = 60.sp,
        letterSpacing = (-0.5).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W400,
        fontSize = 48.sp,
        letterSpacing = 0.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W600,
        fontSize = 28.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W500,
        fontSize = 24.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W700,
        fontSize = 18.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W600,
        fontSize = 16.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W500,
        fontSize = 14.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W400,
        fontSize = 16.sp,
        letterSpacing = 0.5.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W400,
        fontSize = 14.sp,
        letterSpacing = 0.25.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W500,
        fontSize = 12.sp,
        letterSpacing = 0.4.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W600,
        fontSize = 14.sp,
        letterSpacing = 1.25.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W400,
        fontSize = 12.sp,
        letterSpacing = 1.5.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W600,
        fontSize = 10.sp,
        letterSpacing = 1.5.sp,
    ),
)