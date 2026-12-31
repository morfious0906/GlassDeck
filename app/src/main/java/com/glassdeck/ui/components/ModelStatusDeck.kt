package com.glassdeck.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectF
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.drawContext
import androidx.compose.ui.graphics.drawscope.drawRect
import androidx.compose.ui.graphics.drawscope.drawRoundRect
import androidx.compose.ui.input.pointer.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.px
import androidx.compose.ui.unit.sp
import com.glassdeck.data.GlassPreferences.GlassSettings
import com.glassdeck.ui.graphics.rememberGlassSurfaceShader
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

@Composable
fun ModelStatusDeck(
    modifier: Modifier = Modifier,
    settings: GlassSettings,
    width: Int,
    height: Int
) {
    val models = rememberModels()
    val cardWidth = (width - 48.dp.toPx()).toFloat()
    val cardHeight = 140.dp.toPx()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "AI Model Status",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "${models.count { it.isActive }} Active",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.55f)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            models.forEachIndexed { index, model ->
                ModelStatusCard(
                    model = model,
                    settings = settings,
                    width = cardWidth.roundToInt(),
                    height = cardHeight.roundToInt()
                )
            }
        }
    }
}

@Composable
fun ModelStatusCard(
    model: ModelInfo,
    settings: GlassSettings,
    width: Int,
    height: Int
) {
    val isExpanded by remember { mutableStateOf(false) }
    val animProgress by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 1000f)
    )

    val latencyColor = when {
        model.latency < 100 -> Color(0xFF00D4AA)
        model.latency < 300 -> Color(0xFFF5A623)
        else -> Color(0xFFE84D4D)
    }

    Box(
        modifier = Modifier
            .width(width.px)
            .height((height * (1f + animProgress * 0.3f)).px)
            .clip(RoundedCornerShape(28.dp))
            .pointerInput(Unit) {
                detectTapGestures(onTap = { isExpanded = !isExpanded })
            }
            .graphicsLayer {
                translationZ = if (isExpanded) 8.dp.toPx() else 2.dp.toPx()
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val shader = rememberGlassSurfaceShader(settings, w.roundToInt(), h.roundToInt())
            if (shader != null) {
                val runtimeShader = (shader as androidx.compose.ui.graphics.AndroidShader).nativeShader as? androidx.graphics.shaders.RuntimeShader
                runtimeShader?.let {
                    it.setFloatUniform("iTime", (System.nanoTime() / 1e9f) % 1000f)
                    it.setFloatUniform("uLightPos", 0.2f, 0.15f)
                    it.setFloatUniform("uTouchPos", 0.5f, 0.5f)
                    it.setFloatUniform("uUseGyroLight", settings.useGyroLight)
                    it.setFloatUniform("uUseTouchLight", settings.useTouchLight)
                    it.setFloatUniform("uGlassOpacity", settings.glassOpacity * (if (model.isActive) 1.2f else 0.8f))
                    it.setFloatUniform("uRimIntensity", settings.rimIntensity * (if (model.isActive) 1.4f else 1.0f))
                }
                drawContext.canvas.drawRect(
                    androidx.compose.ui.graphics.RectF(0f, 0f, w, h),
                    androidx.compose.ui.graphics.Paint().apply { shader = shader }
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(model.color.copy(alpha = 0.3f))
                    ) {
                        Icon(
                            imageVector = model.icon,
                            contentDescription = "",
                            tint = model.color,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = model.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = model.provider,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.55f)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp, 8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (model.isActive) Color(0xFF00D4AA) else Color.White.copy(alpha = 0.3f))
                            .graphicsLayer {
                                if (model.isActive) {
                                    val pulse = (System.nanoTime() / 1e9f) % 2f
                                    alpha = 0.5f + sin(pulse * PI) * 0.5f
                                }
                            }
                    )

                    Text(
                        text = "${model.latency}ms",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = latencyColor
                    )

                    if (model.isActive) {
                        Box(
                            modifier = Modifier
                                .padding(start = 4.dp)
                                .width(60.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.White.copy(alpha = 0.15f))
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val progress = (model.latency / 500f).coerceIn(0f, 1f)
                                val barWidth = w * progress
                                drawContext.canvas.drawRect(
                                    RectF(0f, 0f, barWidth, size.height),
                                    androidx.compose.ui.graphics.Paint().apply {
                                        color = latencyColor.copy(alpha = 0.8f)
                                        blendMode = BlendMode.SCREEN
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (isExpanded || animProgress > 0.1f) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((40.dp * animProgress).px)
                        .graphicsLayer { alpha = animProgress },
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    model.capabilities.forEach { capability ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        ) {
                            Text(
                                text = capability,
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class ModelInfo(
    val name: String,
    val provider: String,
    val latency: Int,
    val isActive: Boolean,
    val color: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val capabilities: List<String>
)

private fun rememberModels(): List<ModelInfo> = remember {
    listOf(
        ModelInfo(
            name = "Nemotron 3 Ultra",
            provider = "NVIDIA NIM",
            latency = 67,
            isActive = true,
            color = Color(0xFF76B900),
            icon = androidx.compose.material.icons.Icons.Filled.Memory,
            capabilities = listOf("128k ctx", "Function Calling", "Streaming")
        ),
        ModelInfo(
            name = "Gemini 1.5 Pro",
            provider = "Google AI",
            latency = 142,
            isActive = true,
            color = Color(0xFF4285F4),
            icon = androidx.compose.material.icons.Icons.Filled.Psychology,
            capabilities = listOf("2M ctx", "Multimodal", "Code Exec")
        ),
        ModelInfo(
            name = "Claude 3.5 Sonnet",
            provider = "OpenRouter",
            latency = 203,
            isActive = false,
            color = Color(0xFFE84D4D),
            icon = androidx.compose.material.icons.Icons.Filled.AutoAwesome,
            capabilities = listOf("200k ctx", "Vision", "Artifacts")
        ),
        ModelInfo(
            name = "Llama 3.1 405B",
            provider = "OpenRouter",
            latency = 312,
            isActive = false,
            color = Color(0xFF00D4AA),
            icon = androidx.compose.material.icons.Icons.Filled.Code,
            capabilities = listOf("128k ctx", "Multilingual", "Tools")
        )
    )
}