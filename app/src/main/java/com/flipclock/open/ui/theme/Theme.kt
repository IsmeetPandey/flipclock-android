package com.flipclock.open.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun FlipClockTheme(
    amoledBlack: Boolean = true,
    accentColor: Color = Color(0xFFEBEBEB),
    content: @Composable () -> Unit
) {
    val background = if (amoledBlack) Color.Black else Color(0xFF0E0E10)
    val surface = if (amoledBlack) Color(0xFF141416) else Color(0xFF1C1C1F)

    val colorScheme = darkColorScheme(
        primary = accentColor,
        onPrimary = Color.Black,
        secondary = Color(0xFF8E8E93),
        background = background,
        onBackground = Color(0xFFEBEBEB),
        surface = surface,
        onSurface = Color(0xFFEBEBEB),
        surfaceVariant = Color(0xFF1E1E22),
        onSurfaceVariant = Color(0xFFA0A0A8)
    )

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
