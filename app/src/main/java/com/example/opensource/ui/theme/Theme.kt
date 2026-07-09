package com.example.opensource.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ===== DARK COLOR SCHEME =====
private val DarkColorScheme = darkColorScheme(
    primary = BrandViolet,
    onPrimary = Color.White,
    primaryContainer = BrandVioletDark.copy(alpha = 0.3f),
    onPrimaryContainer = BrandVioletLight,

    secondary = BrandCyan,
    onSecondary = Color.White,
    secondaryContainer = BrandCyanDark.copy(alpha = 0.3f),
    onSecondaryContainer = BrandCyanLight,

    tertiary = BrandMagenta,
    onTertiary = Color.White,
    tertiaryContainer = BrandMagentaDark.copy(alpha = 0.3f),
    onTertiaryContainer = BrandMagentaLight,

    background = DarkBackground,
    onBackground = DarkOnSurface,

    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,

    error = BrandDanger,
    onError = Color.White,
    errorContainer = BrandDanger.copy(alpha = 0.3f),
    onErrorContainer = BrandDanger,

    outline = Color.White.copy(alpha = 0.12f),
    outlineVariant = Color.White.copy(alpha = 0.08f)
)

// ===== LIGHT COLOR SCHEME =====
private val LightColorScheme = lightColorScheme(
    primary = BrandViolet,
    onPrimary = Color.White,
    primaryContainer = BrandVioletVeryLight,
    onPrimaryContainer = BrandVioletDark,

    secondary = BrandCyan,
    onSecondary = Color.White,
    secondaryContainer = BrandCyanVeryLight,
    onSecondaryContainer = BrandCyanDark,

    tertiary = BrandMagenta,
    onTertiary = Color.White,
    tertiaryContainer = BrandMagenta.copy(alpha = 0.12f),
    onTertiaryContainer = BrandMagentaDark,

    background = LightBackground,
    onBackground = LightOnSurface,

    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,

    error = BrandDanger,
    onError = Color.White,
    errorContainer = BrandDanger.copy(alpha = 0.12f),
    onErrorContainer = BrandDanger,

    outline = Color.Black.copy(alpha = 0.12f),
    outlineVariant = Color.Black.copy(alpha = 0.08f)
)

@Composable
fun FitTrackTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}