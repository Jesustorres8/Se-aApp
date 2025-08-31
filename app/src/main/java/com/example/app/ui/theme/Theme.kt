package com.example.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = NeonYellow,
    onPrimary = Black,
    primaryContainer = GoldDark,
    onPrimaryContainer = Black,
    secondary = GoldLight,
    onSecondary = Black,
    background = Black,
    onBackground = NeonYellow,
    surface = BlackLight,
    onSurface = NeonYellow,
    surfaceVariant = Black,
    onSurfaceVariant = GoldLight,
    outline = GoldDark
)

private val LightColorScheme = lightColorScheme(
    primary = NeonYellow,
    onPrimary = Black,
    primaryContainer = GoldLight,
    onPrimaryContainer = Black,
    secondary = GoldDark,
    onSecondary = Black,
    background = Black,
    onBackground = NeonYellow,
    surface = BlackLight,
    onSurface = NeonYellow,
    surfaceVariant = Black,
    onSurfaceVariant = GoldLight,
    outline = GoldDark

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun APPTheme(
    darkTheme: Boolean = true,
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}