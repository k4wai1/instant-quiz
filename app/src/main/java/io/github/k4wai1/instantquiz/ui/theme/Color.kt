// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.k4wai1.instantquiz.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val DarkBackground = Color(0xFF0D0E14)
val DarkSurface = Color(0xFF161822)
val DarkSurfaceHigh = Color(0xFF1D2030)
val DarkOutline = Color(0xFF262938)
val DarkLavender = Color(0xFFCBA6F7)
val DarkSky = Color(0xFF89DCEB)
val DarkMint = Color(0xFFA6E3A1)
val DarkRose = Color(0xFFF38BA8)
val DarkTextPrimary = Color(0xFFCDD6F4)
val DarkTextSecondary = Color(0xFF9399B2)

val LightBackground = Color(0xFFF3F3FA)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceHigh = Color(0xFFE8E8F2)
val LightOutline = Color(0xFFD3D3E2)
val LightLavender = Color(0xFF7C4DDB)
val LightSky = Color(0xFF0E7490)
val LightMint = Color(0xFF15803D)
val LightRose = Color(0xFFBE123C)
val LightTextPrimary = Color(0xFF1E1E2A)
val LightTextSecondary = Color(0xFF5E6076)

data class QuizPalette(
    val background: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val outline: Color,
    val lavender: Color,
    val sky: Color,
    val mint: Color,
    val rose: Color,
    val textPrimary: Color,
    val textSecondary: Color
)

val DarkPalette = QuizPalette(
    background = DarkBackground,
    surface = DarkSurface,
    surfaceHigh = DarkSurfaceHigh,
    outline = DarkOutline,
    lavender = DarkLavender,
    sky = DarkSky,
    mint = DarkMint,
    rose = DarkRose,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary
)

val LightPalette = QuizPalette(
    background = LightBackground,
    surface = LightSurface,
    surfaceHigh = LightSurfaceHigh,
    outline = LightOutline,
    lavender = LightLavender,
    sky = LightSky,
    mint = LightMint,
    rose = LightRose,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary
)

val LocalQuizPalette = staticCompositionLocalOf { DarkPalette }

val Background: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalQuizPalette.current.background

val Surface: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalQuizPalette.current.surface

val SurfaceHigh: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalQuizPalette.current.surfaceHigh

val Outline: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalQuizPalette.current.outline

val Lavender: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalQuizPalette.current.lavender

val Sky: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalQuizPalette.current.sky

val Mint: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalQuizPalette.current.mint

val Rose: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalQuizPalette.current.rose

val TextPrimary: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalQuizPalette.current.textPrimary

val TextSecondary: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalQuizPalette.current.textSecondary
