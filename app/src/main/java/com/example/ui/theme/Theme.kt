package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ClassProShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ClassProDarkTheme(
    accentKey: String = "CYAN",
    content: @Composable () -> Unit
) {
    val (primary, primaryContainer) = themeAccentPair(accentKey)
    val darkScheme = darkColorScheme(
        primary = primary,
        onPrimary = ObsidianBg,
        primaryContainer = primaryContainer,
        onPrimaryContainer = primary,
        secondary = IndigoPulse,
        onSecondary = ObsidianBg,
        secondaryContainer = IndigoContainer,
        onSecondaryContainer = IndigoPulse,
        tertiary = EmeraldMint,
        onTertiary = ObsidianBg,
        tertiaryContainer = EmeraldContainer,
        onTertiaryContainer = EmeraldMint,
        error = RoseCoral,
        onError = ObsidianBg,
        errorContainer = RoseContainer,
        onErrorContainer = RoseCoral,
        background = ObsidianBg,
        onBackground = SoftWhite,
        surface = SlateSurface,
        onSurface = SoftWhite,
        surfaceVariant = CardSurface,
        onSurfaceVariant = MutedText,
        surfaceContainerLowest = ObsidianBg,
        surfaceContainerLow = SlateSurface,
        surfaceContainer = CardSurface,
        surfaceContainerHigh = CardElevated,
        surfaceContainerHighest = ColorMixHelper.elevatedHighest,
        outline = HairlineBorder,
        outlineVariant = HairlineBorder.copy(alpha = 0.55f)
    )

    MaterialTheme(
        colorScheme = darkScheme,
        typography = ClassProTypography,
        shapes = ClassProShapes,
        content = content
    )
}

private object ColorMixHelper {
    val elevatedHighest = androidx.compose.ui.graphics.Color(0xFF23304A)
}
