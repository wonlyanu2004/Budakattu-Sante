package com.example.budakattu_sante.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Dark Mode - Using deeper forest and earth tones
private val DarkColorScheme = darkColorScheme(
    primary = LightForest,
    secondary = WoodBrown,
    tertiary = ForestGreen,
    background = EarthDark,
    surface = EarthDark,
    onPrimary = White,
    onSecondary = White,
    onBackground = WarmCream,
    onSurface = WarmCream
)

// Light Mode - The core "Budakattu" Earthy UI Theme
private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,      // Represents nature [cite: 60]
    secondary = WoodBrown,     // Represents tribal crafts [cite: 60]
    tertiary = LightForest,
    background = WarmCream,    // For high readability in sunlight [cite: 60]
    surface = WarmCream,
    onPrimary = White,
    onSecondary = White,
    onBackground = EarthDark,
    onSurface = EarthDark
)

@Composable
fun BudakattuSanteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Set this to false to force your "Earthy" branding
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography, // Ensure you have ui/theme/Type.kt set up
        content = content
    )
}