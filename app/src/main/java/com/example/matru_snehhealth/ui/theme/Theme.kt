package com.example.matru_snehhealth.ui.theme

import android.app.Activity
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
    primary = RosePrimaryDark,
    secondary = TealSecondaryDark,
    tertiary = PeachTertiaryDark,
    background = MaternalDarkBackground,
    surface = MaternalDarkSurface,
    onPrimary = Color(0xFF1E0010),
    onSecondary = Color(0xFF001E3C),
    onBackground = Color(0xFFE3F2FD),
    onSurface = Color(0xFFE3F2FD)
)

private val LightColorScheme = lightColorScheme(
    primary = RosePrimary,
    secondary = TealSecondary,
    tertiary = PeachTertiary,
    background = MaternalBackground,
    surface = MaternalSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF2C2527),
    onSurface = Color(0xFF2C2527)
)

@Composable
fun MatruSnehHealthTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Enforce our custom beautiful theme rather than system colors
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