package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF80D5D4),
    onPrimary = Color(0xFF003737),
    primaryContainer = HealthTealPrimary,
    onPrimaryContainer = HealthTealContainer,
    secondary = Color(0xFF87CEEB),
    onSecondary = Color(0xFF003544),
    secondaryContainer = HealthBlueSecondary,
    onSecondaryContainer = HealthBlueContainer,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant
)

private val LightColorScheme = lightColorScheme(
    primary = HealthTealPrimary,
    onPrimary = Color.White,
    primaryContainer = HealthTealContainer,
    onPrimaryContainer = HealthTealOnContainer,
    secondary = HealthBlueSecondary,
    onSecondary = Color.White,
    secondaryContainer = HealthBlueContainer,
    onSecondaryContainer = HealthBlueOnContainer,
    tertiary = HealthGreenTertiary,
    onTertiary = Color.White,
    tertiaryContainer = HealthGreenContainer,
    background = LightBackground,
    surface = LightSurface,
    surfaceVariant = LightSurfaceVariant,
    onBackground = Color(0xFF161D1D),
    onSurface = Color(0xFF161D1D)
)

@Composable
fun ChildNutritionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
