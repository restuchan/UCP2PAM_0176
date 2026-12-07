package com.restu.ternakku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TernakColors = lightColorScheme(
    primary = Color(0xFF2E7D32),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF0B3D10),
    secondary = Color(0xFF6D4C41),
    tertiary = Color(0xFFF9A825),
    background = Color(0xFFF7FAF5),
    surface = Color.White,
    error = Color(0xFFC62828)
)

@Composable
fun TernakTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = TernakColors, content = content)
}