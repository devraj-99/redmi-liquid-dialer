package com.redmi.liquiddialer.core.shader

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import org.intellij.lang.annotations.Language

/**
 * AGSL Glass Lens Shader
 * Real liquid glass that bends and refracts content behind it
 * (Convex lens effect + 7-sample chromatic dispersion).
 * Reference: GlassLensShader.kt (devraj-99/netmax-v3)
 */
object GlassLensShader {

    @Language("AGSL")
    const val SHADER_SRC = """
        uniform shader content;
        uniform float2 size;
        uniform float2 offset;
        uniform float4 cornerRadii; // top-left, top-right, bottom-right, bottom-left
        uniform float refractionHeight;
        uniform float refractionAmount;
        uniform float depthEffect;
        uniform float chromaticAberration;

        float selectRadius(float2 p, float2 halfSize, float4 r) {
            if (p.x < 0.0) {
                return (p.y < 0.0) ? r.x : r.w;
            } else {
                return (p.y < 0.0) ? r.y : r.z;
            }
        }

        float roundedBoxSDF(float2 p, float2 b, float4 r) {
            float radius = selectRadius(p, b, r);
            float2 q = abs(p) - b + float2(radius);
            return min(max(q.x, q.y), 0.0) + length(max(q, float2(0.0))) - radius;
        }

        float circleMap(float x) {
            x = clamp(x, 0.0, 1.0);
            return 1.0 - sqrt(max(0.0, 1.0 - x * x));
        }

        half4 main(float2 fragCoord) {
            float2 localCoord = fragCoord - offset;
            float2 halfSize = size * 0.5;
            float2 centerCoord = localCoord - halfSize;

            float dist = roundedBoxSDF(centerCoord, halfSize, cornerRadii);

            // If completely outside the glass element, discard or sample normal
            if (dist > 0.0) {
                return content.eval(fragCoord);
            }

            // Internal distance from edge (dist <= 0, so -dist is positive depth inside)
            float edgeDist = -dist;
            float2 displacement = float2(0.0);

            // 1. Refraction strip near edge
            if (edgeDist < refractionHeight && refractionHeight > 0.001) {
                float eps = 1.0;
                float dX = roundedBoxSDF(centerCoord + float2(eps, 0.0), halfSize, cornerRadii) -
                           roundedBoxSDF(centerCoord - float2(eps, 0.0), halfSize, cornerRadii);
                float dY = roundedBoxSDF(centerCoord + float2(0.0, eps), halfSize, cornerRadii) -
                           roundedBoxSDF(centerCoord - float2(0.0, eps), halfSize, cornerRadii);
                float2 normal = normalize(float2(dX, dY));

                float normDist = edgeDist / refractionHeight;
                float factor = circleMap(1.0 - normDist) * refractionAmount;
                displacement += normal * factor;
            }

            // 2. Radial depth effect from center
            float distFromCenter = length(centerCoord);
            float maxDim = length(halfSize);
            if (maxDim > 0.0) {
                float2 dirFromCenter = normalize(centerCoord);
                displacement += dirFromCenter * (distFromCenter / maxDim) * depthEffect;
            }

            // 3. Chromatic Aberration / Dispersion (7-sample kernel)
            if (abs(chromaticAberration) > 0.001) {
                float chroma = chromaticAberration;
                float3 col = float3(0.0);
                float totalWeight = 0.0;

                // 7 samples along displacement / normal vector
                float2 sampleDir = (length(displacement) > 0.001) ? normalize(displacement) : float2(0.0, 1.0);

                for (int i = -3; i <= 3; i++) {
                    float step = float(i) / 3.0;
                    float2 sampleCoord = fragCoord + displacement + (sampleDir * step * chroma);
                    half4 s = content.eval(sampleCoord);

                    // Blend wavelengths into R, G, B channels
                    float weight = 1.0 - abs(step) * 0.2;
                    float rW = max(0.0, 1.0 - abs(step - 0.7));
                    float gW = max(0.0, 1.0 - abs(step));
                    float bW = max(0.0, 1.0 - abs(step + 0.7));

                    col.r += s.r * rW * weight;
                    col.g += s.g * gW * weight;
                    col.b += s.b * bW * weight;
                    totalWeight += weight;
                }

                if (totalWeight > 0.0) {
                    col /= (totalWeight * 0.4);
                }
                return half4(col.r, col.g, col.b, 1.0);
            }

            return content.eval(fragCoord + displacement);
        }
    """

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun createShader(): RuntimeShader? {
        return try {
            RuntimeShader(SHADER_SRC)
        } catch (e: Throwable) {
            null
        }
    }
}
