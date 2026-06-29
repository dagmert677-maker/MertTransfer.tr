package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PitchGreen,
    secondary = DeepGrass,
    tertiary = AmberAlert,
    background = CharcoalBg,
    surface = CardDark,
    onPrimary = CharcoalBg,
    onSecondary = SoftWhite,
    onTertiary = CharcoalBg,
    onBackground = SoftWhite,
    onSurface = SoftWhite,
    outline = PitchBorder
)

private val LightColorScheme = lightColorScheme(
    primary = DeepGrass,
    secondary = PitchGreen,
    tertiary = AmberAlert,
    background = SoftWhite,
    surface = SoftWhite,
    onPrimary = SoftWhite,
    onSecondary = CharcoalBg,
    onTertiary = CharcoalBg,
    onBackground = CharcoalBg,
    onSurface = CharcoalBg,
    outline = PitchBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force premium dark theme by default for the athletic feel
    dynamicColor: Boolean = false, // Disable dynamic color to maintain MertTransfer's brand identity
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

