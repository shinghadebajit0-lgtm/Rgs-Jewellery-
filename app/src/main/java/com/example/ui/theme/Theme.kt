package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ShinghaDarkColorScheme = darkColorScheme(
    primary = AntiqueGold,
    onPrimary = OnGold,
    primaryContainer = GoldContainer,
    onPrimaryContainer = ChampagneGold,
    secondary = PlatinumSilver,
    onSecondary = ObsidianBg,
    secondaryContainer = SilverContainer,
    onSecondaryContainer = WarmIvory,
    tertiary = RubyAccent,
    onTertiary = WarmIvory,
    tertiaryContainer = RubyContainer,
    onTertiaryContainer = WarmIvory,
    background = ObsidianBg,
    onBackground = WarmIvory,
    surface = SlateSurface,
    onSurface = WarmIvory,
    surfaceVariant = SlateCard,
    onSurfaceVariant = SoftParchment,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateCard,
    surfaceContainerHigh = SlateCardElevated,
    surfaceContainerHighest = SlateOutlineSubtle,
    outline = SlateOutline,
    outlineVariant = SlateOutlineSubtle,
    error = RubyAccent,
    onError = WarmIvory,
    errorContainer = RubyContainer,
    onErrorContainer = WarmIvory
)

private val ShinghaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ShinghaJewelleryTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ShinghaDarkColorScheme,
        typography = AppTypography,
        shapes = ShinghaShapes,
        content = content
    )
}
