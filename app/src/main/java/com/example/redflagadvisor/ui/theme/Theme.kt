package com.example.redflagadvisor.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PrimaryRose,
    onPrimary = Color.White,
    primaryContainer = PrimaryRoseLight,
    secondary = SignalYellowDark,
    tertiary = SignalGreenDark,
    background = SurfaceWarm,
    surface = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    error = SignalRedDark,
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryRoseLight,
    onPrimary = Color(0xFF3E0021),
    primaryContainer = PrimaryRose,
    secondary = SignalYellow,
    tertiary = SignalGreen,
    background = Color(0xFF1A1114),
    surface = Color(0xFF2A1F24),
    onBackground = Color(0xFFF5E6EB),
    onSurface = Color(0xFFF5E6EB),
    error = SignalRed,
)

@Composable
fun RedFlagAdvisorTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content,
    )
}
