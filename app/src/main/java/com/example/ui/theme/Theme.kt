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

private val LightColorScheme = lightColorScheme(
    primary = NaturalGreen,
    onPrimary = Color.White,
    secondary = NaturalCardSecondary,
    onSecondary = NaturalTitle,
    tertiary = NaturalCardTertiary,
    onTertiary = Color.White,
    background = NaturalBackground,
    onBackground = NaturalText,
    surface = NaturalSurface,
    onSurface = NaturalText,
    surfaceVariant = NaturalSurfaceVariant,
    onSurfaceVariant = NaturalSubtitle,
    primaryContainer = NaturalGreen,
    onPrimaryContainer = Color.White,
    secondaryContainer = NaturalButtonLight,
    onSecondaryContainer = NaturalTitle,
    outline = NaturalBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Force disabled for our brand colors
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
