package com.curissystem.curishmi.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// MAUI parity: primary = button/CTA #1C4CA1; body text #595959
private val LightColorScheme = lightColorScheme(
    primary = CurisButton,
    onPrimary = CurisOnPrimary,
    primaryContainer = CurisPrimaryContainer,
    onPrimaryContainer = CurisOnPrimaryContainer,
    secondary = CurisSecondary,
    onSecondary = CurisOnSecondary,
    secondaryContainer = CurisSecondaryContainer,
    onSecondaryContainer = CurisOnSecondaryContainer,
    background = CurisBackground,
    surface = CurisSurface,
    onBackground = CurisBodyText,
    onSurface = CurisBodyText,
    error = CurisError,
    onError = CurisOnError
)

@Composable
fun CurisHMITheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = CurisTypography,
        content = content
    )
}
