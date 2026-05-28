package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = SpaceCyan,
    onPrimary = CosmicMidnight,
    primaryContainer = CosmicSurfaceElevated,
    onPrimaryContainer = SpaceCyan,
    secondary = NebulaViolet,
    onSecondary = Color.White,
    secondaryContainer = CosmicSurface,
    onSecondaryContainer = NebulaViolet,
    tertiary = StarlightGold,
    onTertiary = CosmicMidnight,
    background = CosmicMidnight,
    onBackground = TextPrimary,
    surface = CosmicSurface,
    onSurface = TextPrimary,
    surfaceVariant = CosmicSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = TextMuted,
    error = AlertOrange
)

// Clean white-nebula stargazing daytime chart theme
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF00748F), // Deep space blue for light mode high readability
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F7FA),
    onPrimaryContainer = Color(0xFF004D5A),
    secondary = Color(0xFF8E24AA), // Vibrant violet
    onSecondary = Color.White,
    tertiary = Color(0xFFF57F17), // Rich gold/orange
    background = Color(0xFFF5F7FA), // Nebula cloud white
    onBackground = Color(0xFF1A1C1E),
    surface = Color.White,
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFE1E2EC),
    onSurfaceVariant = Color(0xFF44474F)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme by default to enhance immersion, can use isSystemInDarkTheme()
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
