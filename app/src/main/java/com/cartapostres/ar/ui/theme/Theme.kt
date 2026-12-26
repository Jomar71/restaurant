package com.cartapostres.ar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CartaDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = MatteBlack,
    secondary = GoldHighlight,
    onSecondary = MatteBlack,
    background = MatteBlack,
    onBackground = CreamSerif,
    surface = MatteBlackSurface,
    onSurface = CreamSerif,
    surfaceVariant = MatteBlackElevated,
    onSurfaceVariant = WarmMuted,
    outline = GoldHairline
)

@Composable
fun CartaPostresTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CartaDarkColorScheme,
        typography = CartaTypography,
        content = content
    )
}
