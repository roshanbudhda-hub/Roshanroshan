package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val RoshanLudoColorScheme = darkColorScheme(
    primary = BrassGold,
    onPrimary = TextOnGold,
    primaryContainer = MidnightElevated,
    onPrimaryContainer = BrassGoldSoft,
    secondary = LudoBlue,
    onSecondary = TextPrimary,
    secondaryContainer = MidnightCard,
    onSecondaryContainer = TextPrimary,
    tertiary = LudoGreen,
    onTertiary = TextPrimary,
    background = MidnightBg,
    onBackground = TextPrimary,
    surface = MidnightSurface,
    onSurface = TextPrimary,
    surfaceVariant = MidnightCard,
    onSurfaceVariant = TextSecondary,
    outline = MidnightElevated,
    error = LudoRed,
    onError = TextPrimary
)

@Composable
fun RoshanLudoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RoshanLudoColorScheme,
        typography = RoshanLudoTypography,
        content = content
    )
}
