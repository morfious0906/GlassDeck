package com.glassdeck.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectF
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.drawContext
import androidx.compose.ui.graphics.drawscope.drawLine
import androidx.compose.ui.graphics.drawscope.drawPath
import androidx.compose.ui.graphics.drawscope.drawRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.px
import androidx.compose.ui.unit.sp
import com.coil3.compose.AsyncImage
import com.coil3.compose.rememberAsyncImagePainter
import com.glassdeck.data.GlassPreferences.GlassSettings
import com.glassdeck.ui.graphics.LiquidGlassShader
import com.glassdeck.ui.graphics.rememberGlassSurfaceShader
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

@Composable
fun SpatialMediaPlayer(
    modifier: Modifier = Modifier,
    settings: GlassSettings,
    width: Int,
    height: Int
) {
    val progress by remember { mutableStateOf(0.35f) }
    val isPlaying by remember { mutableStateOf(true) }
    val visualizerBars = rememberVisualizerBars(32)
    val albumArtColors = rememberAlbumArtColors()

    val cardWidth = (width - 48.dp.toPx()).toFloat()
    val cardHeight = (cardWidth * 0.65f).toFloat()
    val artSize = (cardHeight * 0.85f).toFloat()

    Box(
        modifier = modifier
            .width(cardWidth.px)
            .height(cardHeight.px)
            .clip(RoundedCornerShape(32.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val shader = rememberGlassSurfaceShader(settings, w.roundToInt(), h.roundToInt())
            if (shader != null) {
                val runtimeShader = (shader as androidx.compose.ui.graphics.AndroidShader).nativeShader as? androidx.graphics.shaders.RuntimeShader
                runtimeShader?.let {
                    it.setFloatUniform("iTime", (System.nanoTime() / 1e9f) % 1000f)
                    it.setFloatUniform("uLightPos", 0.3f, 0.2f)
                    it.setFloatUniform("uTouchPos", progress, 0.5f)
                    it.setFloatUniform("uUseGyroLight", settings.useGyroLight)
                    it.setFloatUniform("uUseTouchLight", settings.useTouchLight)
                }
                drawContext.canvas.drawRect(
                    androidx.compose.ui.graphics.RectF(0f, 0f, w, h),
                    androidx.compose.ui.graphics.Paint().apply { shader = shader }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(artSize.px)
                    .clip(RoundedCornerShape(24.dp))
                    .graphicsLayer {
                        val scale = 1f + progress * 0.02f
                        scaleX = scale
                        scaleY = scale
                    }
            ) {
                AsyncImage(
                    model = "https://picsum.photos/seed/glassdeck-album/400/400",
                    contentDescription = "Album Art",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)))

                if (isPlaying) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Transparent)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val time = (System.nanoTime() / 1e9f) % 100f

                            for (i in 0 until 3) {
                                val phase = time * 0.5f + i * 2.0f
                                val radius = min(w, h) * (0.15f + sin(phase) * 0.05f)
                                val alpha = (0.04f + cos(phase * 0.7f) * 0.02f)

                                val paint = androidx.compose.ui.graphics.Paint().apply {
                                    color = albumArtColors[i % albumArtColors.size].copy(alpha = alpha)
                                    style = androidx.compose.ui.graphics.PaintingStyle.STROKE
                                    strokeWidth = 2.dp.toPx()
                                    blendMode = BlendMode.SCREEN
                                }
                                drawContext.canvas.drawCircle(w / 2, h / 2, radius, paint)
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Midnight Velocity",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                )
                Text(
                    text = "Neon Dreams • 2024",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.65f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "0:42", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                    Slider(
                        value = progress,
                        onValueChange = { /* progress = it */ },
                        modifier = Modifier.weight(1f),
                        colors = androidx.compose.material3.SliderDefaults.colors(
                            thumbColor = Color.White,
                            trackColor = Color.White.copy(alpha = 0.2f),
                            activeTrackColor = Color(0xFF00D4AA),
                            activeTickColor = Color(0xFF00D4AA)
                        )
                    )
                    Text(text = "3:18", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { /* previous */ }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.SkipPrevious,
                            contentDescription = "Previous",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    IconButton(onClick = { /* play/pause */ }) {
                        Icon(
                            imageVector = if (isPlaying)
                                androidx.compose.material.icons.Icons.Filled.Pause
                            else
                                androidx.compose.material.icons.Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    IconButton(onClick = { /* next */ }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.SkipNext,
                            contentDescription = "Next",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .width(80.dp)
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("VISUALIZER", fontSize = 9.sp, fontWeight = FontWeight.Medium, color = Color.White.copy(alpha = 0.4f))
                Box(modifier = Modifier.fillMaxHeight()) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val barWidth = w / visualizerBars.size
                        val time = (System.nanoTime() / 1e9f) % 100f

                        visualizerBars.forEachIndexed { i, bar ->
                            val barHeight = h * (0.1f + bar.amplitude * 0.85f)
                            val x = i * barWidth + barWidth * 0.1f
                            val y = h - barHeight

                            val paint = androidx.compose.ui.graphics.Paint().apply {
                                color = if (isPlaying)
                                    albumArtColors[i % albumArtColors.size].copy(alpha = 0.6f + bar.amplitude * 0.4f)
                                else
                                    Color.White.copy(alpha = 0.15f)
                                blendMode = BlendMode.SCREEN
                            }

                            val rect = RectF(x, y, x + barWidth * 0.8f, h.toFloat())
                            drawContext.canvas.drawRoundRect(rect, 2.dp.toPx(), 2.dp.toPx(), paint)
                        }
                    }
                }
            }
        }
    }
}

private data class VisualizerBar(var amplitude: Float)

private fun rememberVisualizerBars(count: Int): List<VisualizerBar> = remember(count) {
    (0 until count).map { VisualizerBar(amplitude = (Math.random() * 0.5 + 0.1).toFloat()) }
}

private fun rememberAlbumArtColors(): List<Color> = remember {
    listOf(
        Color(0xFF00D4AA),
        Color(0xFF00A6FF),
        Color(0xFFB850CE),
        Color(0xFF1FE8C4),
        Color(0xFF00F5D4),
        Color(0xFF8E3FAE)
    )
}