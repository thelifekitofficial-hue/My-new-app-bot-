package com.animex.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Accent = Color(0xFF6C5CE7)
private val Bg = Color(0xFF0E0E12)
private val Surface = Color(0xFF18181F)
private val Text = Color(0xFFEDEDF2)

private val DarkScheme = darkColorScheme(
    primary = Accent,
    background = Bg,
    surface = Surface,
    onBackground = Text,
    onSurface = Text
)

@Composable
fun AnimexTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkScheme,
        content = content
    )
}
