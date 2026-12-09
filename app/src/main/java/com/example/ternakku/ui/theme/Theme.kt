package com.example.ternakku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val TernakLightColorScheme = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = GreenOnPrimary,
    primaryContainer = GreenPrimaryContainer,
    onPrimaryContainer = GreenOnPrimaryContainer,
    secondary = EarthSecondary,
    onSecondary = EarthOnSecondary,
    secondaryContainer = EarthSecondaryContainer,
    onSecondaryContainer = EarthOnSecondaryContainer,
    tertiary = AmberTertiary,
    background = BackgroundLight,
    surface = SurfaceLight
)

@Composable
fun TernakKUTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TernakLightColorScheme,
        typography = Typography,
        content = content
    )
}
