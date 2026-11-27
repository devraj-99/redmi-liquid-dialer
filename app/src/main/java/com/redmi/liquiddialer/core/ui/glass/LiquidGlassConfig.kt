package com.redmi.liquiddialer.core.ui.glass

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Parametric configuration for Liquid Glass UI.
 * Exposes all 8 mandatory parametric settings required by the specification.
 */
data class LiquidGlassConfig(
    val blur: Dp = 8.dp,                      // 8 to 12 dp (clear glass, not frosted)
    val refractionHeight: Float = 36f,         // in px
    val refractionAmount: Float = -24f,        // negative = bends inward
    val chromaticAberration: Float = 0.2f,     // 7-sample dispersion
    val depth: Float = 0.1f,                     // radial depth effect
    val tintOpacity: Float = 0.12f,            // 0.1 to 0.2 subtle white tint
    val rimIntensity: Float = 0.85f,           // 45-degree angled rim highlight
    val reflectionAngle: Float = 45f,          // 45 degrees reflection angle
    val borderWidth: Dp = 1.dp,                // 1 dp translucent white outline
    val borderColor: Color = Color.White.copy(alpha = 0.28f),
    val tintColor: Color = Color.White
)

val DefaultLiquidGlassConfig = LiquidGlassConfig()
