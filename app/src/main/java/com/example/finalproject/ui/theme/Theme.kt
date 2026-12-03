package com.example.finalproject.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WearIqDarkColorScheme = darkColorScheme(
    primary = SunsetCoral,
    onPrimary = TextPrimary,
    primaryContainer = DeepRedContainer,
    onPrimaryContainer = TextPrimary,
    secondary = SkyAzure,
    onSecondary = TwilightNavy,
    tertiary = SoftLavender,
    background = TwilightNavy,
    onBackground = TextPrimary,
    surface = TwilightSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkNavyContainerHigh,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLow = TwilightSurface,
    surfaceContainerHigh = DarkNavyContainerHigh,
    outline = TextPrimary.copy(alpha = 0.22f),
    error = CoralRose,
    onError = TextPrimary
)

@Composable
fun FinalProjectTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = WearIqDarkColorScheme, typography = Typography, content = content)
}
