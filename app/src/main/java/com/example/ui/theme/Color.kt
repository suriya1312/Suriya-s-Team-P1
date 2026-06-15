package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Premium Cosmic Glassmorphism Theme (Dark Cosmic Nebula Theme)
val CosmicBackground = Color(0xFF0B0B1E)           // Deep Space Obsidian
val CosmicSurface = Color(0xFF151635)              // Cosmic Midnight Nebula
val CosmicSurfaceVariant = Color(0xFF1F204C)       // Highlight Space Purple/Blue
val CosmicAccent = Color(0xFF9D4EDD)               // Mystic Amethyst Highlight
val CosmicAccentContainer = Color(0xFF321A5E)      // Dark Amethyst Contrast
val CosmicOnSurface = Color(0xFFF8F9FA)            // Starlight White Primary Text
val CosmicMutedText = Color(0xFF9091B0)            // Soft Cosmic Silver Muted Text
val CosmicBorder = Color(0x26FFFFFF)               // Ultra-Thin Glass Border (15% white specularity)

// Beautiful Light Color Theme (Warm Ivory & Saffron Temple Sanctuary Theme)
val LightBackground = Color(0xFFFBF9F6)             // Soft Warm Ivory background
val LightSurface = Color(0xFFFFFFFF)                // Pure White card canvases
val LightSurfaceVariant = Color(0xFFF5EFE6)         // Cozy Pale Sand accent color
val LightAccent = Color(0xFFE65100)                 // Glorious Saffron Orange (Primary)
val LightAccentContainer = Color(0xFFFFF3E0)        // Calming Soft Gold container
val LightOnSurface = Color(0xFF2D241E)              // Deep Coffee/Charcoal for ultimate contrast
val LightMutedText = Color(0xFF7D6F64)              // Muted Clay Grey secondary text
val LightBorder = Color(0xFFEADBCE)                 // Gentle Warm Sand borders

// Legacy dark colors mapped cleanly to prevent breakage
val SophisticatedBackground = CosmicBackground
val SophisticatedSurface = CosmicSurface
val SophisticatedSurfaceVariant = CosmicSurfaceVariant
val SophisticatedAccent = CosmicAccent
val SophisticatedAccentContainer = CosmicAccentContainer
val SophisticatedOnSurface = CosmicOnSurface
val SophisticatedMutedText = CosmicMutedText
val SophisticatedBorder = CosmicBorder
val SophisticatedInnerBorder = CosmicBorder

// Traditional categories adjusted for excellent legibility on Sophisticated Dark
val SaffronPrimary = Color(0xFFFFAB40)        // Soft Glowing Saffron
val DeepRedSecondary = Color(0xFFFF7B7B)      // Soft Rose Crimson
val PureGoldTertiary = Color(0xFFFFD740)      // Sleek Amber Gold

// Legacy dark colors mapped cleanly to prevent breakage
val SaffronDarkPrimary = SophisticatedAccent
val DeepRedDarkSecondary = Color(0xFFB4E3B4)   // Clean Secure Mint
val ElegantGoldDark = SophisticatedMutedText
val CharcoalDarkBackground = SophisticatedBackground
val MahoganyDarkSurface = SophisticatedSurface

// Standard Universal Tones aligned with Sophisticated Dark
val SandGrey = SophisticatedMutedText
val AlertOrange = Color(0xFFFF9E40)
val StarGold = Color(0xFFFFD740)
val BadgeBlue = Color(0xFF80D8FF)

// Dynamic border that changes automatically based on active color scheme
val CardBorderColor: Color
    @Composable
    get() = MaterialTheme.colorScheme.outline


