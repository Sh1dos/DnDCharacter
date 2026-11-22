package com.example.dndcharacter.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DnDColors = darkColorScheme(
    primary = Gold,
    onPrimary = Background,
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceLight,
    onSurfaceVariant = TextSecondary
)

@Composable
fun DnDCharacterTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DnDColors,
        content = content
    )
}
