package com.glassdeck.ui.graphics

import android.graphics.BlendMode
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RectF
import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.linearEasing
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.graphics.drawscope.DrawScope
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.BlendMode as ComposeBlendMode
import androidx.compose.ui.graphics.Path as ComposePath
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.VertexMode
import androidx.compose.ui.graphics.drawscope.drawContext
import androidx.compose.ui.graphics.drawscope.drawPath
import androidx.compose.ui.graphics.drawscope.drawRect
import androidx.compose.ui.graphics.drawscope.drawVertices
import androidx.compose.ui.graphics.vertices
import androidx.compose.ui.graphics.colorspace.ColorSpace
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.px
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

enum class AmbientMode(val label: String) {
    FLUID_DARK("Fluid Dark"),
    AURORA("Aurora"),
    MINIMAL_OBSIDIAN("Minimal Obsidian")
}

data class MeshPoint(
    var x: Float,
    var y: Float,
    var baseX: Float,
    var baseY: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var hue: Float = 0f,
    var saturation: Float = 1f,
    var brightness: Float = 1f
)

@Composable
fun AmbientBackground(
    modifier: Modifier = Modifier,
    mode: AmbientMode = AmbientMode.FLUID_DARK,
    time: Float = 0f,
    gyroX: Float = 0f,
    gyroY: Float = 0f
) {
    val transition = rememberInfiniteTransition(label = "")
    val animTime by transition.animateFloat(
        initialValue = 0f,
        targetValue = 3600f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = linearEasing()),
            repeatMode = androidx.compose.animation.core.RepeatMode.RESTART
        ),
        label = "ambientTime"
    )

    val meshPoints = rememberMeshPoints(mode)
    val colors = rememberColorPalette(mode)

    Box(
        modifier = modifier.fillMaxSize()
            .background(ComposeColor.Black)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val centerX = width / 2
            val centerY = height / 2

            drawAmbientMesh(
                canvas = this,
                points = meshPoints,
                colors = colors,
                width = width,
                height = height,
                time = animTime + time,
                gyroX = gyroX,
                gyroY = gyroY,
                mode = mode
            )
        }
    }
}

private fun rememberMeshPoints(mode: AmbientMode): List<MeshPoint> = remember(mode) {
    val points = mutableListOf<MeshPoint>()
    val gridSize = when (mode) {
        AmbientMode.FLUID_DARK -> 16
        AmbientMode.AURORA -> 20
        AmbientMode.MINIMAL_OBSIDIAN -> 12
    }
    val spacingX = 1f / (gridSize - 1)
    val spacingY = 1f / (gridSize - 1)

    for (y in 0 until gridSize) {
        for (x in 0 until gridSize) {
            val baseX = x * spacingX
            val baseY = y * spacingY
            val hue = when (mode) {
                AmbientMode.FLUID_DARK -> (0.55 + (x + y) * 0.02) % 1f
                AmbientMode.AURORA -> (0.4 + (x - y) * 0.03) % 1f
                AmbientMode.MINIMAL_OBSIDIAN -> 0.6f
            }
            val sat = when (mode) {
                AmbientMode.FLUID_DARK -> 0.6f + (x % 3) * 0.1f
                AmbientMode.AURORA -> 0.8f + (y % 2) * 0.1f
                AmbientMode.MINIMAL_OBSIDIAN -> 0.1f
            }
            val bri = when (mode) {
                AmbientMode.FLUID_DARK -> 0.3f + (y % 4) * 0.1f
                AmbientMode.AURORA -> 0.4f + (x % 3) * 0.1f
                AmbientMode.MINIMAL_OBSIDIAN -> 0.15f
            }
            points.add(MeshPoint(
                x = baseX, y = baseY,
                baseX = baseX, baseY = baseY,
                hue = hue, saturation = sat, brightness = bri
            ))
        }
    }
    points
}

private fun rememberColorPalette(mode: AmbientMode): List<Long> = remember(mode) {
    when (mode) {
        AmbientMode.FLUID_DARK -> listOf(
            0xFF0A0E1A, 0xFF0D1B2A, 0xFF1B2A4A, 0xFF003D4D,
            0xFF007B83, 0xFF00A693, 0xFF00C9A8, 0xFF1FE8C4
        )
        AmbientMode.AURORA -> listOf(
            0xFF050510, 0xFF1A0A2E, 0xFF2D1B4E, 0xFF4A1E6E,
            0xFF6B2D8E, 0xFF8E3FAE, 0xFFB850CE, 0xFFE070EE,
            0xFF00F5D4, 0xFF00D4AA, 0xFF00B388
        )
        AmbientMode.MINIMAL_OBSIDIAN -> listOf(
            0xFF030305, 0xFF0A0A0D, 0xFF121216, 0xFF1A1A1F,
            0xFF222228, 0xFF2A2A30, 0xFF333338
        )
    }
}

private fun drawAmbientMesh(
    canvas: DrawScope,
    points: List<MeshPoint>,
    colors: List<Long>,
    width: Float,
    height: Float,
    time: Float,
    gyroX: Float,
    gyroY: Float,
    mode: AmbientMode
) {
    val gridSize = when (mode) {
        AmbientMode.FLUID_DARK -> 16
        AmbientMode.AURORA -> 20
        AmbientMode.MINIMAL_OBSIDIAN -> 12
    }

    val timeSeconds = time / 1000f
    val gyroInfluenceX = gyroX * 30f
    val gyroInfluenceY = gyroY * 30f

    for (point in points) {
        val wave1 = sin(timeSeconds * 0.8 + point.baseX * 6.0 + point.baseY * 4.0)
        val wave2 = cos(timeSeconds * 0.6 + point.baseX * 4.0 - point.baseY * 5.0)
        val wave3 = sin(timeSeconds * 0.4 + point.baseX * 8.0 + point.baseY * 2.0)

        val displacement = (wave1 * 0.015 + wave2 * 0.01 + wave3 * 0.005) * width * 0.5
        val displacementY = (wave1 * 0.01 + wave2 * 0.015 + wave3 * 0.008) * height * 0.5

        point.vx = point.vx * 0.92f + (displacement + gyroInfluenceX) * 0.08f
        point.vy = point.vy * 0.92f + (displacementY + gyroInfluenceY) * 0.08f

        point.x = (point.baseX * width + point.vx).coerceIn(0f, width)
        point.y = (point.baseY * height + point.vy).coerceIn(0f, height)
    }

    val paint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.FILL
    }

    val path = Path()

    for (gy in 0 until gridSize - 1) {
        for (gx in 0 until gridSize - 1) {
            val i0 = gy * gridSize + gx
            val i1 = gy * gridSize + gx + 1
            val i2 = (gy + 1) * gridSize + gx + 1
            val i3 = (gy + 1) * gridSize + gx

            val p0 = points[i0]
            val p1 = points[i1]
            val p2 = points[i2]
            val p3 = points[i3]

            val avgHue = (p0.hue + p1.hue + p2.hue + p3.hue) / 4
            val avgSat = (p0.saturation + p1.saturation + p2.saturation + p3.saturation) / 4
            val avgBri = (p0.brightness + p1.brightness + p2.brightness + p3.brightness) / 4

            val colorInt = hsvToColor(avgHue * 360f, avgSat, avgBri)
            val alpha = when (mode) {
                AmbientMode.FLUID_DARK -> 0.18f
                AmbientMode.AURORA -> 0.25f
                AmbientMode.MINIMAL_OBSIDIAN -> 0.08f
            }

            paint.color = Color.argb((alpha * 255).toInt(), Color.red(colorInt), Color.green(colorInt), Color.blue(colorInt))
            paint.blendMode = when (mode) {
                AmbientMode.FLUID_DARK -> BlendMode.SCREEN
                AmbientMode.AURORA -> BlendMode.PLUS
                AmbientMode.MINIMAL_OBSIDIAN -> BlendMode.SRC_OVER
            }

            path.reset()
            path.moveTo(p0.x, p0.y)
            path.cubicTo(
                (p0.x + p1.x) / 2, p0.y,
                (p0.x + p1.x) / 2, p1.y,
                p1.x, p1.y
            )
            path.cubicTo(
                p1.x, (p1.y + p2.y) / 2,
                p2.x, (p1.y + p2.y) / 2,
                p2.x, p2.y
            )
            path.cubicTo(
                (p2.x + p3.x) / 2, p2.y,
                (p2.x + p3.x) / 2, p3.y,
                p3.x, p3.y
            )
            path.cubicTo(
                p3.x, (p3.y + p0.y) / 2,
                p0.x, (p3.y + p0.y) / 2,
                p0.x, p0.y
            )
            path.close()

            canvas.drawContext.canvas.drawPath(path, paint)
        }
    }

    if (mode == AmbientMode.AURORA) {
        drawAuroraBeams(canvas, width, height, timeSeconds)
    } else if (mode == AmbientMode.FLUID_DARK) {
        drawGlowOrbs(canvas, width, height, timeSeconds)
    }

    drawVignette(canvas, width, height, mode)
}

private fun drawAuroraBeams(canvas: DrawScope, width: Float, height: Float, time: Float) {
    val paint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.FILL
        blendMode = BlendMode.PLUS
    }

    for (i in 0 until 3) {
        val phase = time * 0.3f + i * 2.0f
        val centerY = height * (0.3f + sin(phase) * 0.2f)
        val beamWidth = width * (0.8f + sin(phase * 1.3f) * 0.15f)
        val alpha = (0.04f + sin(phase * 0.7f) * 0.02f) * 255

        val hue = (0.45f + sin(phase * 0.5f) * 0.1f) * 360f
        val color = hsvToColor(hue, 0.9f, 0.8f)

        paint.color = Color.argb(alpha.toInt(), Color.red(color), Color.green(color), Color.blue(color))

        val rect = RectF(
            (width - beamWidth) / 2,
            centerY - height * 0.15f,
            (width + beamWidth) / 2,
            centerY + height * 0.15f
        )
        canvas.drawContext.canvas.drawRoundRect(rect, width * 0.1f, width * 0.1f, paint)
    }
}

private fun drawGlowOrbs(canvas: DrawScope, width: Float, height: Float, time: Float) {
    val paint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.FILL
        blendMode = BlendMode.SCREEN
    }

    for (i in 0 until 4) {
        val phase = time * 0.15f + i * 1.5f
        val x = width * (0.2f + 0.6f * (i / 3f) + sin(phase) * 0.15f)
        val y = height * (0.25f + cos(phase * 0.7f) * 0.2f)
        val radius = width * (0.12f + sin(phase * 0.5f) * 0.03f)
        val alpha = (0.03f + sin(phase * 0.4f) * 0.015f) * 255

        val hue = (0.55f + sin(phase * 0.3f) * 0.05f) * 360f
        val color = hsvToColor(hue, 0.7f, 0.9f)

        paint.color = Color.argb(alpha.toInt(), Color.red(color), Color.green(color), Color.blue(color))
        canvas.drawContext.canvas.drawCircle(x, y, radius, paint)
    }
}

private fun drawVignette(canvas: DrawScope, width: Float, height: Float, mode: AmbientMode) {
    val paint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.FILL
        blendMode = BlendMode.MULTIPLY
    }

    val centerX = width / 2
    val centerY = height / 2
    val maxRadius = sqrt(width * width + height * height) / 2

    val stops = when (mode) {
        AmbientMode.FLUID_DARK -> 5
        AmbientMode.AURORA -> 6
        AmbientMode.MINIMAL_OBSIDIAN -> 4
    }

    for (i in 0 until stops) {
        val progress = i / (stops - 1f)
        val radius = maxRadius * progress
        val alpha = when (mode) {
            AmbientMode.FLUID_DARK -> (progress * progress * 0.15f) * 255
            AmbientMode.AURORA -> (progress * progress * 0.2f) * 255
            AmbientMode.MINIMAL_OBSIDIAN -> (progress * 0.08f) * 255
        }
        paint.color = Color.argb(alpha.toInt(), 0, 0, 0)
        canvas.drawContext.canvas.drawCircle(centerX, centerY, radius, paint)
    }
}

private fun hsvToColor(hue: Float, saturation: Float, value: Float): Int {
    val h = (hue / 60f) % 6f
    val c = value * saturation
    val x = c * (1 - abs(h % 2f - 1f))
    val m = value - c

    val (r, g, b) = when {
        h < 1 -> c to x to 0f
        h < 2 -> x to c to 0f
        h < 3 -> 0f to c to x
        h < 4 -> 0f to x to c
        h < 5 -> x to 0f to c
        else -> c to 0f to x
    }

    Color.rgb(
        ((r + m) * 255).toInt(),
        ((g + m) * 255).toInt(),
        ((b + m) * 255).toInt()
    )
}