package com.coinexchange.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = SlateBlue,
    secondary = Seafoam,
    background = Cloud,
    surface = White,
    onPrimary = White,
    onSecondary = Ink,
    onBackground = Ink,
    onSurface = Ink,
)

@Composable
fun CoinExchangeTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content,
    )
}

