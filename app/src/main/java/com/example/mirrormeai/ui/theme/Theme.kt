package com.example.mirrormeai.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LuxuryScheme = lightColorScheme(
    primary = Color(0xFFC5A572),
    onPrimary = Color(0xFF141414),
    secondary = Color(0xFF141414),
    onSecondary = Color.White,
    background = Color(0xFFF7F3EB),
    onBackground = Color(0xFF141414),
    surface = Color.White,
    onSurface = Color(0xFF141414),
    surfaceVariant = Color(0xFFECE5D8),
    onSurfaceVariant = Color(0xFF5C554B),
    outline = Color(0xFFD4C4A8)
)

@Composable
fun MirrorMeAITheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LuxuryScheme, typography = Typography, content = content)
}
