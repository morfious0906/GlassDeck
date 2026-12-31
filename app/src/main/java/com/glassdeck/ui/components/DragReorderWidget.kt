package com.glassdeck.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.dragDetectionThreshold
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.RectF
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.drawContext
import androidx.compose.ui.graphics.drawscope.drawRect
import androidx.compose.ui.graphics.drawscope.drawRoundRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.px
import androidx.compose.ui.unit.sp
import com.glassdeck.data.GlassPreferences.GlassSettings
import com.glassdeck.ui.graphics.rememberGlassSurfaceShader
import com.glassdeck.ui.viewmodel.GlassDeckViewModel
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.ranges.coerceIn

@Composable
fun DragReorderWidgetContainer(
    modifier: Modifier = Modifier,
    settings: GlassSettings,
    viewModel: GlassDeckViewModel,
    width: Int,
    height: Int
) {
    val widgetOrder = viewModel.widgetOrder
    val draggingIndex = remember { mutableStateOf<Int?>(null) }
    val dragOffsetY = remember { mutableStateOf(0f) }
    val targetIndex = remember { mutableStateOf<Int?>(null) }
    val itemHeights = remember { mutableStateMapOf<Int, Float>() }

    val cardWidth = (width - 48.dp.toPx()).toFloat()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        widgetOrder.forEachIndexed { index, widgetId ->
            val isDragging = draggingIndex.value == index
            val currentDragOffset = if (isDragging) dragOffsetY.value else 0f
            val animProgress by animateFloatAsState(
                targetValue = if (isDragging) 1f else 0f,
                animationSpec = spring(dampingRatio = 0.85f, stiffness = 600f)
            )

            val scale = 1f - animProgress * 0.02f
            val elevation = 2.dp.toPx() + animProgress * 12.dp.toPx()
            val translationZ = elevation

            DragReorderWidget(
                widgetId = widgetId,
                index = index,
                isDragging = isDragging,
                dragOffsetY = currentDragOffset,
                scale = scale,
                translationZ = translationZ,
                settings = settings,
                viewModel = viewModel,
                width = cardWidth.roundToInt(),
                onDragStart = {
                    draggingIndex.value = index
                    targetIndex.value = index
                },
                onDragEnd = {
                    if (targetIndex.value != null && targetIndex.value != index) {
                        viewModel.reorderWidgets(index, targetIndex.value!!)
                    }
                    draggingIndex.value = null
                    dragOffsetY.value = 0f
                    targetIndex.value = null
                },
                onDragMove = { offset ->
                    dragOffsetY.value = offset
                    val itemHeight = itemHeights[index] ?: 200f
                    val newTarget = (index + (offset / itemHeight).roundToInt()).coerceIn(0, widgetOrder.size - 1)
                    if (newTarget != targetIndex.value) {
                        targetIndex.value = newTarget
                    }
                },
                onMeasureHeight = { height ->
                    itemHeights[index] = height
                }
            )
        }
    }
}

@Composable
fun DragReorderWidget(
    widgetId: String,
    index: Int,
    isDragging: Boolean,
    dragOffsetY: Float,
    scale: Float,
    translationZ: Float,
    settings: GlassSettings,
    viewModel: GlassDeckViewModel,
    width: Int,
    onDragStart: () -> Unit,
    onDragEnd: () -> Unit,
    onDragMove: (Float) -> Unit,
    onMeasureHeight: (Float) -> Unit
) {
    val widgetHeight = when (widgetId) {
        "media" -> 280.dp.toPx()
        "models" -> 400.dp.toPx()
        "status" -> 320.dp.toPx()
        else -> 200.dp.toPx()
    }

    Box(
        modifier = Modifier
            .width(width.px)
            .height(widgetHeight.px)
            .clip(RoundedCornerShape(32.dp))
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = 0f
                translationY = dragOffsetY
                this.translationZ = translationZ
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    dragDetectionThreshold = 8.dp,
                    onDragStart = { onDragStart() },
                    onDrag = { change ->
                        onDragMove(change.positionChange().y)
                    },
                    onDragEnd = { onDragEnd() },
                    onDragCancel = { onDragEnd() }
                )
            }
            .onGloballyPositioned { coords ->
                onMeasureHeight(coords.size.height.toFloat())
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
                    it.setFloatUniform("uGlassOpacity", settings.glassOpacity * (if (isDragging) 1.3f else 1f))
                    it.setFloatUniform("uRimIntensity", settings.rimIntensity * (if (isDragging) 1.5f else 1f))
                }
                drawContext.canvas.drawRect(
                    androidx.compose.ui.graphics.RectF(0f, 0f, w, h),
                    androidx.compose.ui.graphics.Paint().apply { shader = shader }
                )
            }
        }

        when (widgetId) {
            "media" -> SpatialMediaPlayer(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                settings = settings,
                width = width,
                height = widgetHeight.roundToInt()
            )
            "models" -> ModelStatusDeck(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                settings = settings,
                width = width,
                height = widgetHeight.roundToInt()
            )
            "status" -> SystemStatusWidget(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                settings = settings,
                width = width,
                height = widgetHeight.roundToInt()
            )
        }

        if (isDragging) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color(0xFF00D4AA).copy(alpha = 0.08f))
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.DragIndicator,
                        contentDescription = "",
                        tint = Color(0xFF00D4AA).copy(alpha = 0.6f),
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = "Drag to reorder",
                        fontSize = 12.sp,
                        color = Color(0xFF00D4AA).copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
fun SystemStatusWidget(
    modifier: Modifier = Modifier,
    settings: GlassSettings,
    width: Int,
    height: Int
) {
    val stats = rememberSystemStats()

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "System Status", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(text = "Live", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color(0xFF00D4AA))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            stats.forEach { stat ->
                StatCard(
                    stat = stat,
                    settings = settings,
                    width = ((width - 48.dp.toPx()) / 3).roundToInt()
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            stats.chunked(2).forEachIndexed { rowIndex, pair ->
                Column(modifier = Modifier.weight(1f)) {
                    pair.forEach { stat ->
                        MiniStatCard(
                            stat = stat,
                            settings = settings,
                            width = ((width - 48.dp.toPx()) / 2).roundToInt()
                        )
                    }
                }
            }
        }
    }
}

private data class SystemStat(
    val label: String,
    val value: String,
    val unit: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color,
    val trend: Float
)

private fun rememberSystemStats(): List<SystemStat> = remember {
    listOf(
        SystemStat("GPU", "78", "%", androidx.compose.material.icons.Icons.Filled.Memory, Color(0xFF00D4AA), 0.1f),
        SystemStat("NPU", "45", "%", androidx.compose.material.icons.Icons.Filled.Psychology, Color(0xFFB850CE), -0.05f),
        SystemStat("RAM", "6.2", "GB", androidx.compose.material.icons.Icons.Filled.Storage, Color(0xFF1FE8C4), 0.02f),
        SystemStat("Temp", "42", "°C", androidx.compose.material.icons.Icons.Filled.DeviceThermostat, Color(0xFFF5A623), 0.0f),
        SystemStat("FPS", "118", "", androidx.compose.material.icons.Icons.Filled.Speed, Color(0xFF00D4AA), 0.0f),
        SystemStat("Battery", "84", "%", androidx.compose.material.icons.Icons.Filled.BatteryFull, Color(0xFF1FE8C4), -0.01f)
    )
}

@Composable
fun StatCard(
    stat: SystemStat,
    settings: GlassSettings,
    width: Int
) {
    Box(
        modifier = Modifier
            .width(width.px)
            .height(80.dp)
            .clip(RoundedCornerShape(20.dp))
            .padding(16.dp)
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
                    it.setFloatUniform("uTouchPos", 0.5f, 0.5f)
                    it.setFloatUniform("uUseGyroLight", settings.useGyroLight)
                    it.setFloatUniform("uUseTouchLight", settings.useTouchLight)
                    it.setFloatUniform("uGlassOpacity", settings.glassOpacity * 0.9f)
                }
                drawContext.canvas.drawRect(
                    androidx.compose.ui.graphics.RectF(0f, 0f, w, h),
                    androidx.compose.ui.graphics.Paint().apply { shader = shader }
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = stat.icon, contentDescription = "", tint = stat.color, modifier = Modifier.size(20.dp))
                Box(
                    modifier = Modifier
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(stat.color.copy(alpha = 0.2f))
                ) {
                    Text(
                        text = if (stat.trend > 0) "▲ ${abs(stat.trend * 100).toInt()}%" else if (stat.trend < 0) "▼ ${abs(stat.trend * 100).toInt()}%" else "—",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (stat.trend > 0) Color(0xFF00D4AA) else if (stat.trend < 0) Color(0xFFE84D4D) else Color.White.copy(alpha = 0.5f)
                    )
                }
            }
            Text(text = stat.value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(text = "${stat.label} ${stat.unit}", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
        }
    }
}

@Composable
fun MiniStatCard(
    stat: SystemStat,
    settings: GlassSettings,
    width: Int
) {
    Box(
        modifier = Modifier
            .width(width.px)
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .padding(12.dp)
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
                    it.setFloatUniform("uTouchPos", 0.5f, 0.5f)
                    it.setFloatUniform("uUseGyroLight", settings.useGyroLight)
                    it.setFloatUniform("uUseTouchLight", settings.useTouchLight)
                    it.setFloatUniform("uGlassOpacity", settings.glassOpacity * 0.7f)
                }
                drawContext.canvas.drawRect(
                    androidx.compose.ui.graphics.RectF(0f, 0f, w, h),
                    androidx.compose.ui.graphics.Paint().apply { shader = shader }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = stat.icon, contentDescription = "", tint = stat.color.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(text = stat.value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(text = stat.label, fontSize = 10.sp, color = Color.White.copy(alpha = 0.5f))
            }
        }
    }
}