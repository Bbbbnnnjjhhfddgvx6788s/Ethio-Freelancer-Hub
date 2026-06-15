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
    primary = RoyalBlue,
    onPrimary = Color.White,
    secondary = VibrantGold,
    onSecondary = Color(0xFF161E2E),
    background = DeepSlate,
    surface = SecondarySlate,
    onBackground = LightText,
    onSurface = LightText,
    outline = BorderSlate,
    primaryContainer = SecondarySlate,
    onPrimaryContainer = LightBlue
)

private val LightColorScheme = lightColorScheme(
    primary = RoyalBlue,
    onPrimary = Color.White,
    secondary = VibrantGold,
    onSecondary = Color(0xFF161E2E),
    background = Color(0xFFF8FAFC),
    surface = Color.White,
    onBackground = DarkText,
    onSurface = DarkText,
    outline = Color(0xFFE2E8F0),
    primaryContainer = LightBlue,
    onPrimaryContainer = RoyalBlue
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set to false to enforce branded Royal Blue & Gold theme
    content: @Composable () -> Unit,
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
