package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = BentoDarkOlive,
    secondary = BentoGold,
    tertiary = BentoClay,
    background = BentoDarkBg,
    surface = BentoDarkCard,
    onPrimary = Color(0xFF11140F),
    onSecondary = Color(0xFF332000),
    onBackground = BentoDarkText,
    onSurface = BentoDarkText,
    surfaceVariant = Color(0xFF2E332A),
    onSurfaceVariant = Color(0xFFE2E4D5)
)

private val LightColorScheme = lightColorScheme(
    primary = BentoOliveDark,
    secondary = BentoGold,
    tertiary = BentoClay,
    background = BentoBg,
    surface = BentoWhite,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = BentoText,
    onSurface = BentoText,
    surfaceVariant = BentoOliveLight,
    onSurfaceVariant = BentoOliveDark
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
