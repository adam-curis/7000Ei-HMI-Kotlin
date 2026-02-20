package com.curissystem.curishmi.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = CurisPrimary,
    onPrimary = CurisOnPrimary,
    primaryContainer = CurisPrimaryContainer,
    onPrimaryContainer = CurisOnPrimaryContainer,
    secondary = CurisSecondary,
    onSecondary = CurisOnSecondary,
    secondaryContainer = CurisSecondaryContainer,
    onSecondaryContainer = CurisOnSecondaryContainer,
    background = CurisBackground,
    surface = CurisSurface,
    onBackground = CurisOnBackground,
    onSurface = CurisOnSurface,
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
