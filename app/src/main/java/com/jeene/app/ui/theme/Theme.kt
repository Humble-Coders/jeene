package com.jeene.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val JeeneColorScheme = darkColorScheme(
    primary = Violet500,
    onPrimary = TextOnAccent,
    primaryContainer = Violet600,
    onPrimaryContainer = TextPrimary,
    secondary = Violet400,
    onSecondary = TextOnAccent,
    tertiary = Amber400,
    onTertiary = Canvas,
    background = Canvas,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceChip,
    onSurfaceVariant = TextSecondary,
    outline = BorderViolet,
    error = Color(0xFFE0577A),
)

@Composable
fun JeeneTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = JeeneColorScheme,
        typography = JeeneTypography,
        content = content,
    )
}
