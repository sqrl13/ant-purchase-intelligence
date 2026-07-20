package com.ant.intelligence.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object AntColors {
    val Cream = Color(0xFFFAF8F3)
    val Ink = Color(0xFF171927)
    val Green = Color(0xFF1DBB78)
    val GreenLight = Color(0xFFDFF5E9)
    val Orange = Color(0xFFFF6338)
    val OrangeLight = Color(0xFFFFE9DF)
    val Muted = Color(0xFF706B64)
    val Border = Color(0xFFE8E4DC)
}

@Composable
fun AntTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = AntColors.Green,
            onPrimary = Color.White,
            secondary = AntColors.Orange,
            background = AntColors.Cream,
            surface = Color.White,
            onSurface = AntColors.Ink,
            error = Color(0xFFB3261E),
        ),
        content = content,
    )
}
