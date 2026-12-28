package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TempleLightColorScheme = lightColorScheme(
    primary = SacredMaroon,
    onPrimary = Color.White,
    primaryContainer = SacredMaroonLight.copy(alpha = 0.15f),
    onPrimaryContainer = SacredMaroonDark,

    secondary = SacredSaffron,
    onSecondary = Color.White,
    secondaryContainer = SacredSaffronLight.copy(alpha = 0.2f),
    onSecondaryContainer = SacredSaffronDark,

    tertiary = SacredGoldDark,
    onTertiary = Color.White,
    tertiaryContainer = SacredGoldLight.copy(alpha = 0.25f),
    onTertiaryContainer = SacredGoldDark,

    background = TempleCream,
    onBackground = TextPrimaryDark,

    surface = Color.White,
    onSurface = TextPrimaryDark,
    surfaceVariant = TempleCreamDark,
    onSurfaceVariant = TextSecondaryDark,

    outline = SacredGoldDark.copy(alpha = 0.4f),
    outlineVariant = TempleSand,
)

private val TempleDarkColorScheme = darkColorScheme(
    primary = SacredGoldLight,
    onPrimary = SacredMaroonDark,
    primaryContainer = SacredMaroon,
    onPrimaryContainer = SacredGoldLight,

    secondary = SacredSaffronLight,
    onSecondary = Color.Black,
    secondaryContainer = SacredMaroonLight,
    onSecondaryContainer = SacredGoldLight,

    tertiary = SacredGold,
    onTertiary = SacredMaroonDark,
    tertiaryContainer = SacredMaroonDark,
    onTertiaryContainer = SacredGoldLight,

    background = SurfaceDark,
    onBackground = TempleCream,

    surface = SurfaceDarkCard,
    onSurface = TempleCream,
    surfaceVariant = SurfaceDarkBorder,
    onSurfaceVariant = TempleSand,

    outline = SacredGold.copy(alpha = 0.5f),
    outlineVariant = SurfaceDarkBorder,
)

@Composable
fun HariHarMahadevTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) TempleDarkColorScheme else TempleLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

// Retain alias for existing callers
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    HariHarMahadevTheme(darkTheme = darkTheme, content = content)
}
