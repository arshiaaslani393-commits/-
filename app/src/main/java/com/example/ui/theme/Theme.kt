package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val UnoDarkColorScheme = darkColorScheme(
    primary = GoldAccent,
    onPrimary = TextOnLight,
    primaryContainer = TableEmeraldLight,
    onPrimaryContainer = TextOnDark,
    secondary = UnoBlue,
    onSecondary = TextOnDark,
    secondaryContainer = SurfaceElevatedDark,
    onSecondaryContainer = TextOnDark,
    tertiary = UnoRed,
    onTertiary = TextOnDark,
    background = SurfaceDark,
    onBackground = TextOnDark,
    surface = SurfaceCardDark,
    onSurface = TextOnDark,
    surfaceVariant = SurfaceElevatedDark,
    onSurfaceVariant = TextSecondaryOnDark,
    error = ErrorCoral,
    onError = TextOnDark
)

val UnoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun UnoZarbTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = UnoDarkColorScheme,
        typography = UnoTypography,
        shapes = UnoShapes,
        content = content
    )
}
