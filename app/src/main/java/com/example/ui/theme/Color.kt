package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Obsidian Academic Dark Surfaces
val ObsidianBg = Color(0xFF0A0E17)
val SlateSurface = Color(0xFF111827)
val CardSurface = Color(0xFF161F31)
val CardElevated = Color(0xFF1C273D)
val HairlineBorder = Color(0xFF26334D)
val SoftWhite = Color(0xFFF1F5F9)
val MutedText = Color(0xFF94A3B8)
val SubtleText = Color(0xFF64748B)

// Semantic Accents
val ElectricCyan = Color(0xFF38BDF8)
val ElectricCyanContainer = Color(0xFF0E334D)
val IndigoPulse = Color(0xFF818CF8)
val IndigoContainer = Color(0xFF222854)
val EmeraldMint = Color(0xFF34D399)
val EmeraldContainer = Color(0xFF0C342B)
val AmberGold = Color(0xFFFBBF24)
val AmberContainer = Color(0xFF3B2B0B)
val RoseCoral = Color(0xFFFB7185)
val RoseContainer = Color(0xFF3D1723)
val VioletGlow = Color(0xFFA78BFA)

fun subjectAccentColor(colorKey: String): Color = when (colorKey.uppercase()) {
    "CYAN" -> ElectricCyan
    "INDIGO" -> IndigoPulse
    "EMERALD" -> EmeraldMint
    "AMBER" -> AmberGold
    "CORAL" -> RoseCoral
    "VIOLET" -> VioletGlow
    else -> ElectricCyan
}

fun themeAccentPair(accentKey: String): Pair<Color, Color> = when (accentKey.uppercase()) {
    "INDIGO" -> IndigoPulse to IndigoContainer
    "EMERALD" -> EmeraldMint to EmeraldContainer
    "AMBER" -> AmberGold to AmberContainer
    else -> ElectricCyan to ElectricCyanContainer
}
