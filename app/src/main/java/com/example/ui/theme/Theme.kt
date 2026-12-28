package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DoceFornoColorScheme = lightColorScheme(
    primary = StrawberryPink,
    onPrimary = Color.White,
    primaryContainer = StrawberrySoft,
    onPrimaryContainer = CocoaInk,
    secondary = PistachioMint,
    onSecondary = Color.White,
    secondaryContainer = PistachioSoft,
    onSecondaryContainer = CocoaInk,
    tertiary = CaramelGold,
    onTertiary = CocoaInk,
    tertiaryContainer = HoneyGlow,
    onTertiaryContainer = CocoaInk,
    background = CreamCanvas,
    onBackground = CocoaInk,
    surface = CreamSurface,
    onSurface = CocoaInk,
    surfaceVariant = CreamWarmCard,
    onSurfaceVariant = CocoaMuted,
    outline = CreamOutline,
    outlineVariant = CreamWarmCard,
    error = OvenRed,
    onError = Color.White
)

val DoceFornoShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun DoceFornoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DoceFornoColorScheme,
        typography = DoceFornoTypography,
        shapes = DoceFornoShapes,
        content = content
    )
}
