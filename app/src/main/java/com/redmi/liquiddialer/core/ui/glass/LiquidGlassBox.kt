package com.redmi.liquiddialer.core.ui.glass

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.redmi.liquiddialer.core.shader.GlassLensShader
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Liquid Glass Container Composable
 * Real liquid glass with inward lens refraction, chromatic dispersion, 45° rim highlight,
 * subtle white tint, and Haze fallback.
 */
@Composable
fun LiquidGlassBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    config: LiquidGlassConfig = DefaultLiquidGlassConfig,
    hazeState: HazeState? = null,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .liquidGlass(shape = shape, config = config, hazeState = hazeState)
    ) {
        content()
    }
}

/**
 * Modifier Pipeline for Liquid Glass
 * Applies effects in strict sequence:
 * 1. Shape clipping & Haze blur fallback (8-12dp clean blur)
 * 2. RuntimeShader lens refraction & chromatic dispersion (Android 13+)
 * 3. 45° Rim Light / Highlight
 * 4. Subtle 0.1-0.2 alpha white tint
 * 5. 1dp translucent white border outline
 */
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(20.dp),
    config: LiquidGlassConfig = DefaultLiquidGlassConfig,
    hazeState: HazeState? = null
): Modifier {
    val angleRad = (config.reflectionAngle * PI / 180.0).toFloat()
    val highlightBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.55f * config.rimIntensity),
            Color.White.copy(alpha = 0.18f * config.rimIntensity),
            Color.White.copy(alpha = 0.02f),
            Color.White.copy(alpha = 0.10f * config.rimIntensity)
        ),
        start = Offset.Zero,
        end = Offset(300f * cos(angleRad), 300f * sin(angleRad))
    )

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.65f),
            Color.White.copy(alpha = 0.20f),
            Color.White.copy(alpha = 0.08f),
            Color.White.copy(alpha = 0.35f)
        ),
        start = Offset.Zero,
        end = Offset(200f * cos(angleRad), 200f * sin(angleRad))
    )

    return this
        .clip(shape)
        .then(
            if (hazeState != null) {
                Modifier.hazeEffect(state = hazeState) {
                    this.blurRadius = config.blur
                }
            } else Modifier
        )
        // RuntimeShader lens effect on Android 13+ (API 33+)
        .then(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Modifier.graphicsLayer {
                    try {
                        val shader = GlassLensShader.createShader()
                        if (shader != null) {
                            shader.setFloatUniform("size", size.width, size.height)
                            shader.setFloatUniform("offset", 0f, 0f)
                            shader.setFloatUniform("cornerRadii", 24f, 24f, 24f, 24f)
                            shader.setFloatUniform("refractionHeight", config.refractionHeight)
                            shader.setFloatUniform("refractionAmount", config.refractionAmount)
                            shader.setFloatUniform("depthEffect", config.depth)
                            shader.setFloatUniform("chromaticAberration", config.chromaticAberration)
                            renderEffect = RenderEffect.createRuntimeShaderEffect(shader, "content").asComposeRenderEffect()
                        }
                    } catch (e: Throwable) {
                        // Safe fallback to Haze blur on failure
                    }
                }
            } else Modifier
        )
        // Subtle white tint (alpha 0.1 to 0.2)
        .background(config.tintColor.copy(alpha = config.tintOpacity), shape)
        // 45° Rim Light surface highlight
        .drawWithContent {
            drawContent()
            drawRect(brush = highlightBrush)
        }
        // 1 dp translucent white outline/border
        .border(config.borderWidth, borderBrush, shape)
}
