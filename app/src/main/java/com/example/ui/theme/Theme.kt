package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = SophisticatedAccent,
    secondary = CosmicTeal,
    tertiary = GoldPremiumStart,
    background = SophisticatedMidnight,
    surface = SophisticatedSurface,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = SophisticatedTextPrimary,
    onSurface = SophisticatedTextPrimary,
    outline = SophisticatedGlassBorder
)

private val LightColorScheme = darkColorScheme( // Force Sophisticated Dark for both themes as requested
    primary = SophisticatedAccent,
    secondary = CosmicTeal,
    tertiary = GoldPremiumStart,
    background = SophisticatedMidnight,
    surface = SophisticatedSurface,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = SophisticatedTextPrimary,
    onSurface = SophisticatedTextPrimary,
    outline = SophisticatedGlassBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Disable dynamic light/dark system schemes to force our gorgeous brand identity
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
