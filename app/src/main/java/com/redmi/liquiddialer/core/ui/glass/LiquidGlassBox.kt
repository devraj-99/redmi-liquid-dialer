package com.redmi.liquiddialer.core.ui.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.runtimeShaderEffect
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.redmi.liquiddialer.core.shader.GlassLensShader
import dev.chrisbanes.haze.HazeState

/**
 * Liquid glass container. Samples the screen's source layer (rememberGlassState + glassSource)
 * and bends it at the edges with the AGSL lens shader. Content inside is drawn on top, sharp.
 */
@Composable
fun LiquidGlassBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    config: LiquidGlassConfig = DefaultLiquidGlassConfig,
    hazeState: HazeState? = null,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.liquidGlass(shape = shape, config = config, hazeState = hazeState)) {
        content()
    }
}

fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(20.dp),
    config: LiquidGlassConfig = DefaultLiquidGlassConfig,
    hazeState: HazeState? = null
): Modifier {
    val backdrop = glassBackdropFor(hazeState)
    if (backdrop == null) {
        // No source to sample (piece sits inside the source layer): plain clear tint + border.
        return this
            .clip(shape)
            .background(config.tintColor.copy(alpha = (config.tintOpacity + 0.08f).coerceAtMost(0.4f)), shape)
            .border(config.borderWidth, config.borderColor, shape)
    }
    return this
        .drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                colorControls(saturation = 1.15f)
                val large = size.minDimension > 160.dp.toPx()
                blur(if (large) 20.dp.toPx() else config.blur.toPx() * 0.5f)
                val cornerShape = shape as? CornerBasedShape
                if (cornerShape != null) {
                    val corner = minOf(
                        cornerShape.topStart.toPx(size, this),
                        cornerShape.topEnd.toPx(size, this),
                        cornerShape.bottomStart.toPx(size, this),
                        cornerShape.bottomEnd.toPx(size, this),
                        size.minDimension / 2f,
                    )
                    val height = corner.coerceIn(0f, 24.dp.toPx())
                    val amount = (size.minDimension * 0.3f).coerceIn(0f, 28.dp.toPx())
                    if (height > 0f && amount > 0f) {
                        try {
                            val width = size.width
                            val surfaceHeight = size.height
                            val offset = -(padding - height).coerceAtLeast(0f)
                            padding = (padding - height).coerceAtLeast(0f)
                            runtimeShaderEffect("DialerLens", GlassLensShader.SHADER_SRC, "content") {
                                setFloatUniform("size", width, surfaceHeight)
                                setFloatUniform("offset", offset, offset)
                                setFloatUniform("cornerRadii", floatArrayOf(corner, corner, corner, corner))
                                setFloatUniform("refractionHeight", height)
                                setFloatUniform("refractionAmount", -amount)
                                setFloatUniform("depthEffect", config.depth)
                                setFloatUniform("chromaticAberration", config.chromaticAberration)
                            }
                        } catch (t: Throwable) {
                            // blur-only fallback
                        }
                    }
                }
            },
            highlight = {
                Highlight(
                    width = 1.dp,
                    alpha = (config.rimIntensity * 0.7f).coerceIn(0f, 1f),
                    style = HighlightStyle.Default(angle = config.reflectionAngle),
                )
            },
            shadow = null,
            onDrawSurface = {
                val large = size.minDimension > 160.dp.toPx()
                drawRect(if (large) Color(0xFF14161A).copy(alpha = 0.55f) else config.tintColor.copy(alpha = config.tintOpacity))
            },
        )
        .border(config.borderWidth, Color.White.copy(alpha = 0.18f), shape)
}
