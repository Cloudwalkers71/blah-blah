package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalGlossTheme = staticCompositionLocalOf { GlossThemes.LavenderFrost }

private val GlossShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GlossKeyTheme(
    spec: GlossThemeSpec = GlossThemes.LavenderFrost,
    content: @Composable () -> Unit
) {
    val colorScheme = if (spec.isLight) {
        lightColorScheme(
            primary = spec.primary,
            onPrimary = spec.onPrimary,
            primaryContainer = spec.tintColor.copy(alpha = 0.45f),
            onPrimaryContainer = spec.textPrimary,
            secondary = spec.secondary,
            onSecondary = Color.White,
            secondaryContainer = spec.surfaceElevated,
            onSecondaryContainer = spec.textPrimary,
            background = spec.surface,
            onBackground = spec.textPrimary,
            surface = spec.surface,
            onSurface = spec.textPrimary,
            surfaceVariant = spec.surfaceElevated,
            onSurfaceVariant = spec.textSecondary,
            outline = spec.primary.copy(alpha = 0.35f),
            outlineVariant = spec.textSecondary.copy(alpha = 0.16f),
            error = spec.danger,
            onError = Color.White
        )
    } else {
        darkColorScheme(
            primary = spec.primary,
            onPrimary = spec.onPrimary,
            primaryContainer = spec.specialKeyTop,
            onPrimaryContainer = spec.textPrimary,
            secondary = spec.secondary,
            onSecondary = Color(0xFF0A0614),
            secondaryContainer = spec.surfaceElevated,
            onSecondaryContainer = spec.textPrimary,
            background = spec.surface,
            onBackground = spec.textPrimary,
            surface = spec.surface,
            onSurface = spec.textPrimary,
            surfaceVariant = spec.surfaceElevated,
            onSurfaceVariant = spec.textSecondary,
            outline = spec.rimStart.copy(alpha = 0.35f),
            outlineVariant = spec.textSecondary.copy(alpha = 0.16f),
            error = spec.danger,
            onError = Color.White
        )
    }

    CompositionLocalProvider(LocalGlossTheme provides spec) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GlossTypography,
            shapes = GlossShapes,
            content = content
        )
    }
}
