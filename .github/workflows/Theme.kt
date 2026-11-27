package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = GovNavyPrimaryDark,
    onPrimary = GovOnPrimaryDark,
    primaryContainer = GovPrimaryContainerDark,
    onPrimaryContainer = Color(0xFFD6E9FF),
    secondary = Color(0xFF7BB8F7),
    onSecondary = Color(0xFF002F57),
    secondaryContainer = Color(0xFF173A5E),
    onSecondaryContainer = Color(0xFFD2E6FF),
    tertiary = Color(0xFFE6C15A),
    onTertiary = Color(0xFF3A2A00),
    background = GovBackgroundDark,
    onBackground = GovOnSurfaceDark,
    surface = GovSurfaceDark,
    onSurface = GovOnSurfaceDark,
    surfaceVariant = GovSurfaceVariantDark,
    onSurfaceVariant = GovOnSurfaceMutedDark,
    outline = Color(0xFF2B425B),
    error = GovErrorDark,
    onError = Color(0xFF470C0C),
    errorContainer = GovErrorContainerDark,
    onErrorContainer = Color(0xFFFFDAD6),
)

private val LightColorScheme = lightColorScheme(
    primary = GovNavyPrimary,
    onPrimary = Color.White,
    primaryContainer = GovIceContainer,
    onPrimaryContainer = GovOnIceContainer,
    secondary = GovRoyalBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCEBFF),
    onSecondaryContainer = Color(0xFF0A2E54),
    tertiary = GovGoldAccent,
    onTertiary = Color.White,
    tertiaryContainer = GovGoldContainer,
    onTertiaryContainer = GovOnGoldContainer,
    background = GovBackgroundLight,
    onBackground = GovOnSurfaceLight,
    surface = GovSurfaceLight,
    onSurface = GovOnSurfaceLight,
    surfaceVariant = GovSurfaceVariantLight,
    onSurfaceVariant = GovOnSurfaceMutedLight,
    outline = GovBorderLight,
    error = GovError,
    onError = Color.White,
    errorContainer = GovErrorContainer,
    onErrorContainer = Color(0xFF690005),
)

@Composable
fun KpkPifraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content,
    )
}
