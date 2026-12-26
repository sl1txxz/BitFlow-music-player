package com.example.ui.glass

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect

/**
 * AGSL optical lens refraction shader for Liquid Glass surfaces (Android 13 / API 33+).
 * Samples from the blurred backdrop shader (`uniform shader composable`), bends edge pixels
 * inward/outward using a rounded-rectangle signed distance field, adds subtle chromatic
 * dispersion at the bevel, and overlays a directional Fresnel specular sheen.
 */
private const val LIQUID_GLASS_AGSL_SRC = """
    uniform shader composable;
    uniform float2 uResolution;
    uniform float uCornerRadius;
    uniform float uRefractionStrength;
    uniform float uRimIntensity;

    float sdRoundedBox(float2 p, float2 b, float r) {
        float2 q = abs(p) - b + float2(r, r);
        return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
    }

    half4 main(float2 fragCoord) {
        float2 halfSize = max(uResolution * 0.5, float2(1.0, 1.0));
        float r = clamp(uCornerRadius, 1.0, min(halfSize.x, halfSize.y));
        float2 p = fragCoord - halfSize;

        float dist = sdRoundedBox(p, halfSize, r);
        // Approximate inward normal via finite gradient
        float2 e = float2(1.5, 0.0);
        float dx = sdRoundedBox(p + e.xy, halfSize, r) - sdRoundedBox(p - e.xy, halfSize, r);
        float dy = sdRoundedBox(p + e.yx, halfSize, r) - sdRoundedBox(p - e.yx, halfSize, r);
        float2 grad = normalize(float2(dx, dy) + float2(0.0001, 0.0001));

        // Bevel rim zone thickness inside the glass edge
        float bevelWidth = clamp(min(halfSize.x, halfSize.y) * 0.42, 10.0, 34.0);
        float edgeT = clamp(1.0 + dist / bevelWidth, 0.0, 1.0);
        float lensCurve = edgeT * edgeT * (3.0 - 2.0 * edgeT);

        // Refract samples near perimeter; keep interior readable
        float maxShiftPx = (6.0 + 18.0 * uRefractionStrength);
        float2 shift = grad * (lensCurve * maxShiftPx);
        float2 sampleBase = clamp(fragCoord - shift, float2(0.0, 0.0), uResolution - float2(1.0, 1.0));

        // Subtle chromatic dispersion along lens bevel
        float disp = (0.8 + 2.6 * uRefractionStrength) * lensCurve;
        float2 uvR = clamp(sampleBase - grad * disp, float2(0.0, 0.0), uResolution - float2(1.0, 1.0));
        float2 uvB = clamp(sampleBase + grad * disp, float2(0.0, 0.0), uResolution - float2(1.0, 1.0));

        half rCh = composable.eval(uvR).r;
        half gCh = composable.eval(sampleBase).g;
        half bCh = composable.eval(uvB).b;
        half aCh = composable.eval(sampleBase).a;
        half3 color = half3(rCh, gCh, bCh);

        // Directional Fresnel catchlight (strongest top-left & opposite bottom-right rim)
        float diagLight = clamp(dot(grad, normalize(float2(-0.707, -0.707))), -1.0, 1.0);
        float topLeftRim = smoothstep(0.0, 1.0, -diagLight) * pow(edgeT, 1.8);
        float bottomRightRim = smoothstep(0.25, 1.0, diagLight) * pow(edgeT, 2.2) * 0.45;
        float rimGlow = (topLeftRim + bottomRightRim) * (0.14 + 0.34 * uRimIntensity);

        color = clamp(color + half3(rimGlow, rimGlow, rimGlow * 1.05), 0.0, 1.0);
        return half4(color, aCh);
    }
"""

internal fun createLiquidGlassRenderEffect(
    widthPx: Float,
    heightPx: Float,
    cornerRadiusPx: Float,
    blurRadiusPx: Float,
    refractionStrength: Float,
    rimIntensity: Float
): RenderEffect? {
    if (widthPx < 2f || heightPx < 2f) return null
    val safeBlur = blurRadiusPx.coerceIn(1f, 80f)

    return runCatching {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                val blurEffect = AndroidRenderEffect.createBlurEffect(
                    safeBlur,
                    safeBlur,
                    Shader.TileMode.CLAMP
                )
                if (refractionStrength > 0.02f) {
                    val shader = RuntimeShader(LIQUID_GLASS_AGSL_SRC).apply {
                        setFloatUniform("uResolution", widthPx, heightPx)
                        setFloatUniform("uCornerRadius", cornerRadiusPx.coerceAtLeast(1f))
                        setFloatUniform("uRefractionStrength", refractionStrength.coerceIn(0f, 1f))
                        setFloatUniform("uRimIntensity", rimIntensity.coerceIn(0f, 1f))
                    }
                    val shaderEffect = AndroidRenderEffect.createRuntimeShaderEffect(shader, "composable")
                    AndroidRenderEffect.createChainEffect(shaderEffect, blurEffect).asComposeRenderEffect()
                } else {
                    blurEffect.asComposeRenderEffect()
                }
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                AndroidRenderEffect.createBlurEffect(
                    safeBlur,
                    safeBlur,
                    Shader.TileMode.CLAMP
                ).asComposeRenderEffect()
            }
            else -> null
        }
    }.getOrNull()
}
