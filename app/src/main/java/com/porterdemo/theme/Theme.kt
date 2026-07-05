package com.porterdemo.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = Green40,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Green90,
    onPrimaryContainer = Green10,
    secondary = Teal40,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Teal90,
    onSecondaryContainer = Color(0xFF002020),
    tertiary = Orange40,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Orange90,
    onTertiaryContainer = Color(0xFF2D1600),
    error = Red40,
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = NeutralGray99,
    onBackground = NeutralGray10,
    surface = SurfaceLight,
    onSurface = NeutralGray10,
    surfaceVariant = Green99,
    onSurfaceVariant = Color(0xFF424242),
    outline = Color(0xFF757575),
    outlineVariant = NeutralGray90,
    scrim = Color(0xFF000000),
    inverseSurface = NeutralGray20,
    inverseOnSurface = NeutralGray95,
    inversePrimary = Green80,
    surfaceDim = Color(0xFFDADADA),
    surfaceBright = NeutralGray99,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = NeutralGray95,
    surfaceContainer = Color(0xFFEEEEEE),
    surfaceContainerHigh = Color(0xFFE8E8E8),
    surfaceContainerHighest = NeutralGray90
)

private val DarkColorScheme = darkColorScheme(
    primary = Green80,
    onPrimary = Green20,
    primaryContainer = Green30,
    onPrimaryContainer = Green90,
    secondary = Teal80,
    onSecondary = Color(0xFF003733),
    secondaryContainer = Color(0xFF004F47),
    onSecondaryContainer = Teal90,
    tertiary = Orange80,
    onTertiary = Color(0xFF462A00),
    tertiaryContainer = Color(0xFF633F00),
    onTertiaryContainer = Orange90,
    error = Red80,
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = SurfaceDark,
    onBackground = NeutralGray90,
    surface = SurfaceDark,
    onSurface = NeutralGray90,
    surfaceVariant = NeutralGray30,
    onSurfaceVariant = NeutralGray90,
    outline = Color(0xFF9E9E9E),
    outlineVariant = NeutralGray30,
    scrim = Color(0xFF000000),
    inverseSurface = NeutralGray90,
    inverseOnSurface = NeutralGray20,
    inversePrimary = Green40,
    surfaceDim = Color(0xFF141414),
    surfaceBright = NeutralGray30,
    surfaceContainerLowest = Color(0xFF0A0A0A),
    surfaceContainerLow = NeutralGray20,
    surfaceContainer = NeutralGray20,
    surfaceContainerHigh = NeutralGray30,
    surfaceContainerHighest = Color(0xFF404040)
)

// Custom color extensions
data class ExtendedColors(
    val earningsGold: Color,
    val statusActive: Color,
    val statusPending: Color,
    val statusCompleted: Color,
    val statusCancelled: Color,
    val gradientStart: Color,
    val gradientEnd: Color,
    val cardBackground: Color
)

val LocalExtendedColors = staticCompositionLocalOf {
    ExtendedColors(
        earningsGold = EarningsGold,
        statusActive = StatusActive,
        statusPending = StatusPending,
        statusCompleted = StatusCompleted,
        statusCancelled = StatusCancelled,
        gradientStart = GradientStart,
        gradientEnd = GradientEnd,
        cardBackground = CardLight
    )
}

@Composable
fun PorterDemoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val extendedColors = if (darkTheme) {
        ExtendedColors(
            earningsGold = EarningsDark,
            statusActive = StatusActive,
            statusPending = StatusPending,
            statusCompleted = StatusCompleted,
            statusCancelled = StatusCancelled,
            gradientStart = GradientStartDark,
            gradientEnd = GradientEndDark,
            cardBackground = CardDark
        )
    } else {
        ExtendedColors(
            earningsGold = EarningsGold,
            statusActive = StatusActive,
            statusPending = StatusPending,
            statusCompleted = StatusCompleted,
            statusCancelled = StatusCancelled,
            gradientStart = GradientStart,
            gradientEnd = GradientEnd,
            cardBackground = CardLight
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}

object PorterTheme {
    val extendedColors: ExtendedColors
        @Composable
        get() = LocalExtendedColors.current
}