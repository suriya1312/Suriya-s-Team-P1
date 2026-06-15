package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = CosmicAccent, // Mystic Amethyst #9D4EDD
    secondary = Color(0xFF4EA8DE), // Celeste Blue #4EA8DE
    tertiary = CosmicMutedText,
    background = CosmicBackground, // Space Obsidian #0B0B1E
    surface = CosmicSurface, // Cosmic Midnight Nebula #151635
    onPrimary = Color.White,
    onSecondary = CosmicBackground,
    onTertiary = CosmicBackground,
    onBackground = CosmicOnSurface,
    onSurface = CosmicOnSurface,
    surfaceVariant = CosmicSurfaceVariant,
    onSurfaceVariant = CosmicMutedText,
    outline = CosmicBorder
)

private val LightColorScheme = lightColorScheme(
    primary = LightAccent,
    secondary = Color(0xFF2E7D32), // Emerald Green
    tertiary = LightMutedText,
    background = LightBackground,
    surface = LightSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = LightOnSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightMutedText,
    outline = LightBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Set default to false to showcase our beautiful custom Natchathiram theme
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
