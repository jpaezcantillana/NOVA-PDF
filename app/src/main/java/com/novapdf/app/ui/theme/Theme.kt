package com.novapdf.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    secondary = Violet,
    background = Ink,
    onBackground = Color(0xFFF4F6FC),
    surface = Panel,
    onSurface = Color(0xFFF4F6FC),
    surfaceVariant = PanelElevated,
    onSurfaceVariant = TextMutedDark,
    outline = BorderDark
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF555DDB),
    onPrimary = Color.White,
    secondary = Color(0xFF7358B8),
    background = Mist,
    onBackground = Color(0xFF171B28),
    surface = Color.White,
    onSurface = Color(0xFF171B28),
    surfaceVariant = Color(0xFFE9ECF6),
    onSurfaceVariant = Color(0xFF626B80),
    outline = Color(0xFFD7DCE8)
)

@Composable
fun NovaPdfTheme(themeMode: String = "system", content: @Composable () -> Unit) {
    val dark = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = MaterialTheme.typography,
        content = content
    )
}
