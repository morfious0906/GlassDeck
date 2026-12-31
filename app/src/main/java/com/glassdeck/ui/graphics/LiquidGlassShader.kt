package com.glassdeck.ui.graphics

import android.content.Context
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BlendMode
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.RectF
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicBlur
import android.util.Log
import androidx.compose.graphics.shaders.Shader
import androidx.compose.graphics.shaders.ShaderBuilder
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.AndroidShader
import androidx.compose.ui.graphics.GraphicsLayerModifier
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.RenderEffect as ComposeRenderEffect
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asAndroidShader
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.modifier.Modifier
import androidx.compose.ui.modifier.composed
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.px
import com.glassdeck.data.GlassPreferences.GlassSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.io.InputStream

@Composable
fun rememberLiquidGlassShader(
    settings: GlassSettings,
    width: Int,
    height: Int
): AndroidShader? = remember(settings, width, height) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
    try {
        val shaderBuilder = ShaderBuilder(resources = null)
        val source = loadShaderSource()
        val runtimeShader = androidx.graphics.shaders.RuntimeShader(source)
        runtimeShader.setFloatUniform("iResolution", width.toFloat(), height.toFloat())
        runtimeShader.setFloatUniform("uGlassOpacity", settings.glassOpacity)
        runtimeShader.setFloatUniform("uBlurIntensity", settings.blurIntensity)
        runtimeShader.setFloatUniform("uRefractionStrength", settings.refractionStrength)
        runtimeShader.setFloatUniform("uDispersionStrength", settings.dispersionStrength)
        runtimeShader.setFloatUniform("uFresnelPower", settings.fresnelPower)
        runtimeShader.setFloatUniform("uFresnelIntensity", settings.fresnelIntensity)
        runtimeShader.setFloatUniform("uRimWidth", settings.rimWidth)
        runtimeShader.setFloatUniform("uRimIntensity", settings.rimIntensity)
        runtimeShader.setFloatUniform("uCornerRadius", settings.cornerRadius)
        runtimeShader.setFloatUniform("uGlassTint",
            settings.glassTintR, settings.glassTintG, settings.glassTintB, settings.glassTintA
        )
        AndroidShader(runtimeShader)
    } catch (e: Exception) {
        Log.e("LiquidGlassShader", "Failed to create AGSL shader", e)
        null
    }
}

private fun loadShaderSource(): String {
    return """
        uniform float2 iResolution;
        uniform float iTime;
        uniform float uGlassOpacity;
        uniform float uBlurIntensity;
        uniform float uRefractionStrength;
        uniform float uDispersionStrength;
        uniform float uFresnelPower;
        uniform float uFresnelIntensity;
        uniform float uRimWidth;
        uniform float uRimIntensity;
        uniform float2 uLightPos;
        uniform float2 uTouchPos;
        uniform bool uUseGyroLight;
        uniform bool uUseTouchLight;
        uniform float uCornerRadius;
        uniform float4 uGlassTint;

        half4 main(float2 fragCoord) {
            float2 uv = fragCoord / iResolution;
            float2 center = float2(0.5, 0.5);

            float distFromCenter = length(uv - center);
            float maxDist = length(center);

            float roundedRect = 1.0;
            {
                float2 halfSize = float2(0.5, 0.5) - uCornerRadius / iResolution;
                float2 d = abs(uv - center) - halfSize;
                float2 dClamped = max(d, 0.0);
                float outsideDist = length(dClamped) + min(max(d.x, d.y), 0.0);
                roundedRect = 1.0 - smoothstep(0.0, uCornerRadius / iResolution.x, outsideDist);
            }

            float edgeDist = 1.0 - distFromCenter / maxDist;
            edgeDist = smoothstep(0.0, 0.15, edgeDist);

            float2 lightDir = uUseGyroLight ? (uLightPos - uv) : (uTouchPos - uv);
            float lightDist = length(lightDir);
            lightDir = normalize(lightDir);

            float2 viewDir = normalize(float2(0.0, 0.0) - (uv - center));
            float2 halfVec = normalize(lightDir + viewDir);

            float NdotH = max(dot(float2(0.0, 1.0), halfVec), 0.0);
            float fresnel = pow(NdotH, uFresnelPower) * uFresnelIntensity;
            fresnel *= roundedRect;

            float rim = smoothstep(1.0 - uRimWidth, 1.0, edgeDist) * uRimIntensity;
            rim *= roundedRect;

            float2 refractionUV = uv;
            float refractionOffset = uRefractionStrength * (1.0 - edgeDist) * roundedRect;

            float2 radialDir = normalize(uv - center);
            refractionUV += radialDir * refractionOffset * 0.02;

            float dispersion = uDispersionStrength * (1.0 - edgeDist) * roundedRect;

            half4 baseColor = half4(uGlassTint.rgb, uGlassTint.a * uGlassOpacity * roundedRect);

            float3 specular = half3(fresnel + rim);
            specular *= half3(1.0 + dispersion * 0.5, 1.0, 1.0 - dispersion * 0.3);

            float3 ambient = half3(0.02, 0.03, 0.05) * roundedRect;

            float3 finalColor = baseColor.rgb * (1.0 - uGlassOpacity * 0.5) + ambient + specular * 0.8;

            float vignette = 1.0 - smoothstep(0.7, 1.0, distFromCenter / maxDist) * 0.15;
            finalColor *= vignette;

            return half4(finalColor, baseColor.a * roundedRect);
        }
    """.trimIndent()
}

fun Modifier.liquidGlass(
    settings: GlassSettings,
    viewModel: GlassDeckViewModel,
    width: Int,
    height: Int,
    cornerRadius: Float = 32f
) = composed(
    factory = {
        val shader = rememberLiquidGlassShader(settings, width, height)
        val blurEffect = rememberBlurEffect(settings.blurIntensity)
        val colorFilter = rememberColorMatrixFilter(settings)
        val gyroX = viewModel.gyroX
        val gyroY = viewModel.gyroY
        val touchX = viewModel.touchX
        val touchY = viewModel.touchY

        graphicsLayer {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shader != null) {
                this.shader = shader
                val runtimeShader = (shader as AndroidShader).nativeShader as? androidx.graphics.shaders.RuntimeShader
                runtimeShader?.let {
                    it.setFloatUniform("iTime", (System.nanoTime() / 1e9f) % 1000f)
                    it.setFloatUniform("uLightPos",
                        (0.5f + gyroX.value * 0.3f).coerceIn(0f, 1f),
                        (0.5f - gyroY.value * 0.3f).coerceIn(0f, 1f)
                    )
                    it.setFloatUniform("uTouchPos", touchX.value, touchY.value)
                    it.setFloatUniform("uUseGyroLight", settings.useGyroLight)
                    it.setFloatUniform("uUseTouchLight", settings.useTouchLight)
                }
            } else {
                this.renderEffect = blurEffect
            }
            this.clip = true
            this.shape = androidx.compose.ui.graphics.RoundedCornerShape(cornerRadius.dp)
            this.clipToBounds = true
        }
    }
)

@Composable
private fun rememberBlurEffect(intensity: Float): ComposeRenderEffect? {
    return remember(intensity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            RenderEffect.createBlurEffect(intensity, intensity, Shader.TileMode.CLAMP)
        } else null
    }
}

@Composable
private fun rememberColorMatrixFilter(settings: GlassSettings) = remember(settings) {
    val matrix = ColorMatrix()
    matrix.setSaturation(1.2f)
    val brightness = (settings.glassOpacity - 0.32f) * 50f
    matrix.postTranslate(0f, 0f, 0f, brightness)
    ColorMatrixColorFilter(matrix)
}

@Composable
fun rememberGlassSurfaceShader(
    settings: GlassSettings,
    width: Int,
    height: Int
): AndroidShader? = remember(settings, width, height) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
    try {
        val source = """
            uniform float2 iResolution;
            uniform float iTime;
            uniform float uGlassOpacity;
            uniform float uBlurIntensity;
            uniform float uRefractionStrength;
            uniform float uDispersionStrength;
            uniform float uFresnelPower;
            uniform float uFresnelIntensity;
            uniform float uRimWidth;
            uniform float uRimIntensity;
            uniform float2 uLightPos;
            uniform float2 uTouchPos;
            uniform bool uUseGyroLight;
            uniform bool uUseTouchLight;
            uniform float uCornerRadius;
            uniform float4 uGlassTint;
            uniform sampler2D uBacking;

            half4 main(float2 fragCoord) {
                float2 uv = fragCoord / iResolution;
                float2 center = float2(0.5, 0.5);

                float distFromCenter = length(uv - center);
                float maxDist = length(center);

                float roundedRect = 1.0;
                {
                    float2 halfSize = float2(0.5, 0.5) - uCornerRadius / iResolution;
                    float2 d = abs(uv - center) - halfSize;
                    float2 dClamped = max(d, 0.0);
                    float outsideDist = length(dClamped) + min(max(d.x, d.y), 0.0);
                    roundedRect = 1.0 - smoothstep(0.0, uCornerRadius / iResolution.x, outsideDist);
                }

                float edgeDist = 1.0 - distFromCenter / maxDist;
                edgeDist = smoothstep(0.0, 0.15, edgeDist);

                float2 lightDir = uUseGyroLight ? (uLightPos - uv) : (uTouchPos - uv);
                lightDir = normalize(lightDir);

                float2 viewDir = normalize(float2(0.0, 0.0) - (uv - center));
                float2 halfVec = normalize(lightDir + viewDir);

                float NdotH = max(dot(float2(0.0, 1.0), halfVec), 0.0);
                float fresnel = pow(NdotH, uFresnelPower) * uFresnelIntensity;
                fresnel *= roundedRect;

                float rim = smoothstep(1.0 - uRimWidth, 1.0, edgeDist) * uRimIntensity;
                rim *= roundedRect;

                float2 refractionUV = uv;
                float refractionOffset = uRefractionStrength * (1.0 - edgeDist) * roundedRect;
                float2 radialDir = normalize(uv - center);
                refractionUV += radialDir * refractionOffset * 0.02;

                float dispersion = uDispersionStrength * (1.0 - edgeDist) * roundedRect;

                half4 backingColor = sample(uBacking, refractionUV);
                half3 chromaticR = sample(uBacking, refractionUV + float2(dispersion * 0.008, 0.0)).rgb;
                half3 chromaticB = sample(uBacking, refractionUV - float2(0.0, dispersion * 0.005)).rgb;

                half3 refracted = half3(chromaticR.r, backingColor.g, chromaticB.b);

                half4 baseColor = half4(uGlassTint.rgb, uGlassTint.a * uGlassOpacity * roundedRect);

                float3 specular = half3(fresnel + rim);
                specular *= half3(1.0 + dispersion * 0.5, 1.0, 1.0 - dispersion * 0.3);

                float3 ambient = half3(0.02, 0.03, 0.05) * roundedRect;

                float3 finalColor = mix(refracted, baseColor.rgb, uGlassOpacity * 0.3) + ambient + specular * 0.6;

                float vignette = 1.0 - smoothstep(0.7, 1.0, distFromCenter / maxDist) * 0.15;
                finalColor *= vignette;

                return half4(finalColor, max(baseColor.a, backingColor.a * 0.3) * roundedRect);
            }
        """.trimIndent()

        val runtimeShader = androidx.graphics.shaders.RuntimeShader(source)
        runtimeShader.setFloatUniform("iResolution", width.toFloat(), height.toFloat())
        runtimeShader.setFloatUniform("uGlassOpacity", settings.glassOpacity)
        runtimeShader.setFloatUniform("uBlurIntensity", settings.blurIntensity)
        runtimeShader.setFloatUniform("uRefractionStrength", settings.refractionStrength)
        runtimeShader.setFloatUniform("uDispersionStrength", settings.dispersionStrength)
        runtimeShader.setFloatUniform("uFresnelPower", settings.fresnelPower)
        runtimeShader.setFloatUniform("uFresnelIntensity", settings.fresnelIntensity)
        runtimeShader.setFloatUniform("uRimWidth", settings.rimWidth)
        runtimeShader.setFloatUniform("uRimIntensity", settings.rimIntensity)
        runtimeShader.setFloatUniform("uCornerRadius", settings.cornerRadius)
        runtimeShader.setFloatUniform("uGlassTint",
            settings.glassTintR, settings.glassTintG, settings.glassTintB, settings.glassTintA
        )
        AndroidShader(runtimeShader)
    } catch (e: Exception) {
        android.util.Log.e("GlassSurfaceShader", "Failed to create surface shader", e)
        null
    }
}

fun Modifier.glassSurface(
    settings: GlassSettings,
    viewModel: GlassDeckViewModel,
    width: Int,
    height: Int,
    cornerRadius: Float = 32f
) = composed {
    val shader = rememberGlassSurfaceShader(settings, width, height)
    val gyroX = viewModel.gyroX
    val gyroY = viewModel.gyroY
    val touchX = viewModel.touchX
    val touchY = viewModel.touchY

    graphicsLayer {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shader != null) {
            this.shader = shader
            val runtimeShader = (shader as AndroidShader).nativeShader as? androidx.graphics.shaders.RuntimeShader
            runtimeShader?.let {
                it.setFloatUniform("iTime", (System.nanoTime() / 1e9f) % 1000f)
                it.setFloatUniform("uLightPos",
                    (0.5f + gyroX.value * 0.25f).coerceIn(0f, 1f),
                    (0.5f - gyroY.value * 0.25f).coerceIn(0f, 1f)
                )
                it.setFloatUniform("uTouchPos", touchX.value, touchY.value)
                it.setFloatUniform("uUseGyroLight", settings.useGyroLight)
                it.setFloatUniform("uUseTouchLight", settings.useTouchLight)
                it.setInputSampler("uBacking", androidx.compose.ui.graphics.Canvas.Companion.current?.canvasSnapshot ?: return@let)
            }
        } else {
            val blur = rememberBlurEffect(settings.blurIntensity)
            blur?.let { this.renderEffect = it }
        }
        this.clip = true
        this.shape = androidx.compose.ui.graphics.RoundedCornerShape(cornerRadius.dp)
        this.clipToBounds = true
    }
}