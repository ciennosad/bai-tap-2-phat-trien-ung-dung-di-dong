package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.example.data.ThemeAccent

private fun buildLightColorScheme(accent: ThemeAccent): ColorScheme {
    val primary = accent.color
    val primaryContainer = lerp(primary, Color.White, 0.84f)
    val onPrimaryContainer = lerp(primary, Color.Black, 0.35f)
    val secondary = lerp(primary, LightOnBackground, 0.25f)
    val secondaryContainer = lerp(primary, Color.White, 0.88f)
    return lightColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        onSecondary = Color.White,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onPrimaryContainer,
        tertiary = BlocRedTop,
        onTertiary = Color.White,
        background = LightBackground,
        onBackground = LightOnBackground,
        surface = LightSurface,
        onSurface = LightOnSurface,
        surfaceVariant = LightSurfaceVariant,
        onSurfaceVariant = LightOnSurfaceVariant,
        outline = LightOutline,
        outlineVariant = LightOutline.copy(alpha = 0.6f),
        error = Color(0xFFDC2626),
        onError = Color.White
    )
}

private fun buildDarkColorScheme(accent: ThemeAccent): ColorScheme {
    val primary = lerp(accent.color, Color.White, 0.32f)
    val primaryContainer = lerp(accent.color, Color.Black, 0.38f)
    val onPrimaryContainer = lerp(accent.color, Color.White, 0.86f)
    val secondary = lerp(accent.color, Color.White, 0.48f)
    val secondaryContainer = lerp(accent.color, DarkSurface, 0.62f)
    return darkColorScheme(
        primary = primary,
        onPrimary = Color(0xFF0A1412),
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        onSecondary = Color(0xFF0A1412),
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onPrimaryContainer,
        tertiary = BlocRedTextDark,
        onTertiary = Color(0xFF3A0000),
        background = DarkBackground,
        onBackground = DarkOnBackground,
        surface = DarkSurface,
        onSurface = DarkOnSurface,
        surfaceVariant = DarkSurfaceVariant,
        onSurfaceVariant = DarkOnSurfaceVariant,
        outline = DarkOutline,
        outlineVariant = DarkOutline.copy(alpha = 0.6f),
        error = Color(0xFFF87171),
        onError = Color(0xFF3F0A0A)
    )
}

val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun KeHoachTheme(
    themeAccent: ThemeAccent = ThemeAccent.TEAL,
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        buildDarkColorScheme(themeAccent)
    } else {
        buildLightColorScheme(themeAccent)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
