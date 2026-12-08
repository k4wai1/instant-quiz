// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.k4wai1.instantquiz.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val DarkQuizColors = darkColorScheme(
    primary = DarkLavender,
    onPrimary = DarkBackground,
    secondary = DarkSky,
    onSecondary = DarkBackground,
    tertiary = DarkMint,
    onTertiary = DarkBackground,
    error = DarkRose,
    onError = DarkBackground,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline
)

private val LightQuizColors = lightColorScheme(
    primary = LightLavender,
    onPrimary = Color.White,
    secondary = LightSky,
    onSecondary = Color.White,
    tertiary = LightMint,
    onTertiary = Color.White,
    error = LightRose,
    onError = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceHigh,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline
)

@Composable
fun InstantQuizTheme(lightTheme: Boolean = false, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalQuizPalette provides if (lightTheme) LightPalette else DarkPalette) {
        MaterialTheme(
            colorScheme = if (lightTheme) LightQuizColors else DarkQuizColors,
            content = content
        )
    }
}
