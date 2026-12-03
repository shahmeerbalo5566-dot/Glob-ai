package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.data.AppBackgroundMode
import com.example.data.AppFontStyle

@Immutable
data class GlobExtendedColors(
    val isDark: Boolean,
    val glassSurface: Color,
    val glassBorder: Color,
    val elevatedSurface: Color,
    val userBubbleBg: Color,
    val aiBubbleBg: Color,
    val subtleText: Color,
    val purpleGradient: Brush,
    val ambientGlow: Color
)

val LocalGlobColors = staticCompositionLocalOf {
    GlobExtendedColors(
        isDark = true,
        glassSurface = DarkGlass,
        glassBorder = DarkBorder,
        elevatedSurface = DarkSurfaceElevated,
        userBubbleBg = GlobPurpleDeep,
        aiBubbleBg = DarkSurface,
        subtleText = DarkTextSecondary,
        purpleGradient = Brush.linearGradient(listOf(GlobPurpleDeep, GlobPurpleBright)),
        ambientGlow = Color(0x338B5CF6)
    )
}

private val GlobDarkColorScheme = darkColorScheme(
    primary = GlobPurple,
    onPrimary = Color.White,
    primaryContainer = GlobPurpleDeep,
    onPrimaryContainer = Color(0xFFEDE9FE),
    secondary = GlobIndigo,
    onSecondary = Color.White,
    background = DarkBg,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    error = ErrorRose
)

private val GlobBlackColorScheme = darkColorScheme(
    primary = GlobPurpleBright,
    onPrimary = Color.White,
    primaryContainer = GlobPurpleDeep,
    onPrimaryContainer = Color.White,
    secondary = GlobIndigo,
    onSecondary = Color.White,
    background = BlackBg,
    onBackground = BlackTextPrimary,
    surface = BlackSurface,
    onSurface = BlackTextPrimary,
    surfaceVariant = BlackSurfaceElevated,
    onSurfaceVariant = BlackTextSecondary,
    outline = BlackBorder,
    error = ErrorRose
)

private val GlobWhiteColorScheme = lightColorScheme(
    primary = GlobPurpleDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = Color(0xFF2E1065),
    secondary = GlobIndigo,
    onSecondary = Color.White,
    background = WhiteBg,
    onBackground = WhiteTextPrimary,
    surface = WhiteSurface,
    onSurface = WhiteTextPrimary,
    surfaceVariant = WhiteSurfaceElevated,
    onSurfaceVariant = WhiteTextSecondary,
    outline = WhiteBorder,
    error = ErrorRose
)

@Composable
fun GlobAiTheme(
    backgroundMode: AppBackgroundMode = AppBackgroundMode.DARK,
    fontStyle: AppFontStyle = AppFontStyle.NORMAL,
    content: @Composable () -> Unit
) {
    val colorScheme = when (backgroundMode) {
        AppBackgroundMode.DARK -> GlobDarkColorScheme
        AppBackgroundMode.BLACK -> GlobBlackColorScheme
        AppBackgroundMode.WHITE -> GlobWhiteColorScheme
    }

    val extended = when (backgroundMode) {
        AppBackgroundMode.DARK -> GlobExtendedColors(
            isDark = true,
            glassSurface = DarkGlass,
            glassBorder = DarkBorder,
            elevatedSurface = DarkSurfaceElevated,
            userBubbleBg = GlobPurpleDeep,
            aiBubbleBg = DarkSurface,
            subtleText = DarkTextSecondary,
            purpleGradient = Brush.linearGradient(listOf(GlobPurpleDeep, GlobPurpleBright, GlobIndigo)),
            ambientGlow = Color(0x368B5CF6)
        )
        AppBackgroundMode.BLACK -> GlobExtendedColors(
            isDark = true,
            glassSurface = BlackGlass,
            glassBorder = BlackBorder,
            elevatedSurface = BlackSurfaceElevated,
            userBubbleBg = GlobPurpleDeep,
            aiBubbleBg = BlackSurface,
            subtleText = BlackTextSecondary,
            purpleGradient = Brush.linearGradient(listOf(GlobPurpleDeep, GlobPurpleBright, GlobIndigo)),
            ambientGlow = Color(0x2D8B5CF6)
        )
        AppBackgroundMode.WHITE -> GlobExtendedColors(
            isDark = false,
            glassSurface = WhiteGlass,
            glassBorder = WhiteBorder,
            elevatedSurface = WhiteSurfaceElevated,
            userBubbleBg = GlobPurpleDeep,
            aiBubbleBg = WhiteSurface,
            subtleText = WhiteTextSecondary,
            purpleGradient = Brush.linearGradient(listOf(GlobPurpleDeep, GlobPurple, GlobIndigo)),
            ambientGlow = Color(0x1F8B5CF6)
        )
    }

    val typography = buildGlobTypography(fontStyle)

    CompositionLocalProvider(LocalGlobColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
