package com.redmi.liquiddialer.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalAmoledMode = compositionLocalOf { true }

private val DarkColorScheme = darkColorScheme(
    primary = GlassAccentGreen,
    onPrimary = Color.White,
    background = AmoledBlack,
    surface = DarkSurfaceElevated,
    surfaceVariant = DarkSurfaceCard,
    onBackground = TextPrimaryDark,
    onSurface = TextPrimaryDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = Color.White.copy(alpha = 0.2f)
)

private val LightColorScheme = lightColorScheme(
    primary = GlassAccentGreen,
    onPrimary = Color.White,
    background = LightBackground,
    surface = LightSurfaceElevated,
    surfaceVariant = LightSurfaceCard,
    onBackground = TextPrimaryLight,
    onSurface = TextPrimaryLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = Color.Black.copy(alpha = 0.15f)
)

@Composable
fun RedmiLiquidDialerTheme(
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    isAmoled: Boolean = true,
    content: @Composable () -> Unit
) {
    val colors = if (isDarkTheme) {
        if (isAmoled) DarkColorScheme.copy(background = AmoledBlack, surface = AmoledBlack)
        else DarkColorScheme
    } else {
        LightColorScheme
    }

    CompositionLocalProvider(LocalAmoledMode provides (isDarkTheme && isAmoled)) {
        MaterialTheme(
            colorScheme = colors,
            content = content
        )
    }
}
