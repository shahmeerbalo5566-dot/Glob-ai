package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppFontStyle

val PlusJakartaSansFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal)
)

val SpaceGroteskFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal)
)

val PlayfairDisplayFamily = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal)
)

val JetBrainsMonoFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal)
)

fun buildGlobTypography(fontStyle: AppFontStyle): Typography {
    val bodyFamily = when (fontStyle) {
        AppFontStyle.STYLISH -> PlayfairDisplayFamily
        AppFontStyle.BOLD -> SpaceGroteskFamily
        else -> PlusJakartaSansFamily
    }
    val displayFamily = when (fontStyle) {
        AppFontStyle.STYLISH -> PlayfairDisplayFamily
        else -> SpaceGroteskFamily
    }
    val scale = when (fontStyle) {
        AppFontStyle.SMALL -> 0.88f
        AppFontStyle.BIG -> 1.16f
        else -> 1.0f
    }
    val defaultWeight = if (fontStyle == AppFontStyle.BOLD) FontWeight.SemiBold else FontWeight.Normal

    return Typography(
        displaySmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (30f * scale).sp,
            lineHeight = (36f * scale).sp,
            letterSpacing = (-0.5).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (24f * scale).sp,
            lineHeight = (30f * scale).sp,
            letterSpacing = (-0.3).sp
        ),
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (20f * scale).sp,
            lineHeight = (26f * scale).sp
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (16f * scale).sp,
            lineHeight = (22f * scale).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = defaultWeight,
            fontSize = (15.5f * scale).sp,
            lineHeight = (23f * scale).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = defaultWeight,
            fontSize = (14f * scale).sp,
            lineHeight = (20f * scale).sp
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = defaultWeight,
            fontSize = (12.5f * scale).sp,
            lineHeight = (18f * scale).sp
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (14f * scale).sp,
            lineHeight = (18f * scale).sp
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (12f * scale).sp,
            lineHeight = (16f * scale).sp
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (11f * scale).sp,
            lineHeight = (14f * scale).sp
        )
    )
}
