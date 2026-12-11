package com.Bikciku4.Vassax.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val OlympusScheme = darkColorScheme(
    primary = TempleGold,
    onPrimary = OnGoldLabel,
    primaryContainer = StoneWarm,
    onPrimaryContainer = LightGold,
    secondary = EchoTeal,
    onSecondary = BasaltBlack,
    secondaryContainer = StoneRaised,
    onSecondaryContainer = TextSecondary,
    tertiary = LightGold,
    onTertiary = BasaltBlack,
    background = BasaltBlack,
    onBackground = TextPrimary,
    surface = StoneSurface,
    onSurface = TextPrimary,
    surfaceVariant = StoneRaised,
    onSurfaceVariant = TextSecondary,
    outline = SealedGrey,
    outlineVariant = LockedBorder,
    error = AlertRed,
    onError = TextPrimary
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = OlympusScheme,
        typography = AppTypography,
        content = content
    )
}
