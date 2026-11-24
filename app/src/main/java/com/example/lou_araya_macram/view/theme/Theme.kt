package com.example.lou_araya_macram.view.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Terracotta,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF3D7CC),
    onPrimaryContainer = Color(0xFF3E1A12),
    secondary = Olive,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE4D2),
    onSecondaryContainer = Color(0xFF1C2614),
    tertiary = Clay,
    background = Cream,
    onBackground = Ink,
    surface = Color(0xFFFFFBF6),
    onSurface = Ink,
    surfaceVariant = Sand,
    onSurfaceVariant = Color(0xFF56493E),
    outline = Color(0xFF8A7768),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE7B5A4),
    onPrimary = Color(0xFF4A241A),
    primaryContainer = Color(0xFF6E3B2E),
    onPrimaryContainer = Color(0xFFFFDAD2),
    secondary = Color(0xFFC5D0B6),
    onSecondary = Color(0xFF2A3420),
    secondaryContainer = Color(0xFF3E4A32),
    onSecondaryContainer = Color(0xFFE1EAD6),
    tertiary = Clay,
    background = Color(0xFF1C1712),
    onBackground = Color(0xFFF4EADF),
    surface = Color(0xFF2A231C),
    onSurface = Color(0xFFF4EADF),
    surfaceVariant = Color(0xFF4A3F35),
    onSurfaceVariant = Color(0xFFE4D3C4),
)

@Composable
fun Lou_Araya_MacraméTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content,
    )
}
