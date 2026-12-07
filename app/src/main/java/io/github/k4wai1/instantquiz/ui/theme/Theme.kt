// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.k4wai1.instantquiz.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val QuizColors = darkColorScheme(
    primary = Lavender,
    onPrimary = Background,
    secondary = Sky,
    onSecondary = Background,
    tertiary = Mint,
    onTertiary = Background,
    error = Rose,
    onError = Background,
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceHigh,
    onSurfaceVariant = TextSecondary,
    outline = Outline
)

@Composable
fun InstantQuizTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = QuizColors,
        content = content
    )
}
