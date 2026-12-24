package com.habitpact.android.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Green = Color(0xFF2E7D5B)
private val GreenLight = Color(0xFF7FD1A8)
private val Amber = Color(0xFFF2A541)

private val LightColors = lightColorScheme(
    primary = Green,
    secondary = Amber,
    tertiary = Color(0xFF3D6A8A),
)

private val DarkColors = darkColorScheme(
    primary = GreenLight,
    secondary = Amber,
    tertiary = Color(0xFF9CC7E6),
)

@Composable
fun HabitPactTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}
