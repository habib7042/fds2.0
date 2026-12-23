package com.fds.society.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

data class FdsExtraColors(
    val isDark: Boolean,
    val glassSurface: Color,
    val glassStrongSurface: Color,
    val glassBorder: Color,
    val glassHighlight: Color,
    val mutedText: Color,
    val success: Color,
    val warning: Color,
    val info: Color
)

val LocalFdsColors = staticCompositionLocalOf {
    FdsExtraColors(
        isDark = false,
        glassSurface = FdsLightCard,
        glassStrongSurface = FdsLightCardStrong,
        glassBorder = FdsLightBorder,
        glassHighlight = Color(0xA6FFFFFF),
        mutedText = FdsLightMutedFg,
        success = FdsLightPrimary,
        warning = FdsLightAmber,
        info = FdsLightBlue
    )
}

private val LightColorScheme = lightColorScheme(
    primary = FdsLightPrimary,
    onPrimary = Color.White,
    primaryContainer = FdsLightSecondary,
    onPrimaryContainer = FdsLightSecondaryFg,
    secondary = FdsLightPrimaryDark,
    onSecondary = Color.White,
    secondaryContainer = FdsLightSecondary,
    onSecondaryContainer = FdsLightSecondaryFg,
    tertiary = FdsLightAmber,
    onTertiary = Color.White,
    background = FdsLightBackground,
    onBackground = FdsLightForeground,
    surface = FdsLightCardStrong,
    onSurface = FdsLightForeground,
    surfaceVariant = FdsLightMuted,
    onSurfaceVariant = FdsLightMutedFg,
    outline = FdsLightBorder,
    error = FdsLightDestructive,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = FdsDarkPrimary,
    onPrimary = FdsDarkPrimaryFg,
    primaryContainer = FdsDarkSecondary,
    onPrimaryContainer = FdsDarkSecondaryFg,
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF06202C),
    secondaryContainer = FdsDarkSecondary,
    onSecondaryContainer = FdsDarkSecondaryFg,
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF281900),
    background = FdsDarkBackground,
    onBackground = FdsDarkForeground,
    surface = FdsDarkCardStrong,
    onSurface = FdsDarkForeground,
    surfaceVariant = FdsDarkMuted,
    onSurfaceVariant = FdsDarkMutedFg,
    outline = FdsDarkBorder,
    error = FdsDarkDestructive,
    onError = Color(0xFF2D0A0A)
)

private val FdsTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp,
        lineHeight = 38.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun FdsTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extras = if (darkTheme) {
        FdsExtraColors(
            isDark = true,
            glassSurface = FdsDarkCard,
            glassStrongSurface = FdsDarkCardStrong,
            glassBorder = FdsDarkBorder,
            glassHighlight = Color(0x1EFFFFFF),
            mutedText = FdsDarkMutedFg,
            success = Color(0xFF34D399),
            warning = Color(0xFFFBBF24),
            info = Color(0xFF38BDF8)
        )
    } else {
        FdsExtraColors(
            isDark = false,
            glassSurface = FdsLightCard,
            glassStrongSurface = FdsLightCardStrong,
            glassBorder = FdsLightBorder,
            glassHighlight = Color(0xB3FFFFFF),
            mutedText = FdsLightMutedFg,
            success = Color(0xFF059669),
            warning = Color(0xFFD97706),
            info = Color(0xFF0284C7)
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalFdsColors provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FdsTypography,
            content = content
        )
    }
}
