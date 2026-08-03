package com.fares.bikeshop.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Night = Color(0xFF222834)
val Ink = Color(0xFF242C3B)
val Slate = Color(0xFF353F54)
val Sky = Color(0xFF37B6E9)
val Indigo = Color(0xFF4B4CED)
val Muted = Color(0xFF9BA8BC)

private val BikeColors = darkColorScheme(
    primary = Sky,
    secondary = Indigo,
    background = Ink,
    surface = Night,
    surfaceVariant = Slate,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = Muted,
)

@Composable
fun BikeShopTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BikeColors,
        typography = MaterialTheme.typography,
        content = content,
    )
}
