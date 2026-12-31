package com.glassdeck.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.drawContext
import androidx.compose.ui.graphics.drawscope.drawPath
import androidx.compose.ui.graphics.drawscope.drawRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.px
import androidx.compose.ui.unit.sp
import com.glassdeck.ui.graphics.LiquidGlassShader
import com.glassdeck.ui.graphics.rememberGlassSurfaceShader
import com.glassdeck.ui.viewmodel.GlassDeckViewModel
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

@Composable
fun FloatingBottomPill(
    modifier: Modifier = Modifier,
    viewModel: GlassDeckViewModel,
    settings: com.glassdeck.data.GlassPreferences.GlassSettings,
    onTabSelected: (Int) -> Unit,
    screenWidth: Int,
    screenHeight: Int
) {
    val tabs = listOf(
        TabItem(0, "Home", Icons.Home),
        TabItem(1, "Models", Icons.Models),
        TabItem(2, "Media", Icons.Media),
        TabItem(3, "Lab", Icons.Lab)
    )

    val selectedTab = viewModel.selectedTab.value
    val animProgress by animateFloatAsState(
        targetValue = selectedTab.toFloat(),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 1200f)
    )

    val dropletX by animateFloatAsState(
        targetValue = getTabCenterX(selectedTab, tabs.size, screenWidth),
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 1400f)
    )

    val dropletWidth by animateFloatAsState(
        targetValue = getTabWidth(tabs.size, screenWidth) * 1.4f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 1600f)
    )

    val pillHeight = 64.dp
    val pillWidth = (screenWidth - 48.dp.toPx()).toFloat()
    val pillLeft = 24.dp.toPx()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
    ) {
        Canvas(
            modifier = Modifier
                .width(pillWidth.px)
                .height(pillHeight.toPx())
                .offset(x = pillLeft.px, y = 0.dp)
        ) {
            val width = size.width
            val height = size.height
            val radius = height / 2

            val path = Path()
            path.addRoundRect(
                androidx.compose.ui.graphics.RectF(0f, 0f, width, height),
                radius, radius
            )

            val shader = rememberGlassSurfaceShader(settings, width.roundToInt(), height.roundToInt())
            if (shader != null) {
                val runtimeShader = (shader as androidx.compose.ui.graphics.AndroidShader).nativeShader as? androidx.graphics.shaders.RuntimeShader
                runtimeShader?.let {
                    it.setFloatUniform("iTime", (System.nanoTime() / 1e9f) % 1000f)
                    it.setFloatUniform("uLightPos", 0.5f, 0.3f)
                    it.setFloatUniform("uTouchPos", dropletX / width, 0.5f)
                    it.setFloatUniform("uUseGyroLight", settings.useGyroLight)
                    it.setFloatUniform("uUseTouchLight", settings.useTouchLight)
                }
                drawContext.canvas.drawPath(path, androidx.compose.ui.graphics.Paint().apply { shader = shader })
            } else {
                drawContext.canvas.drawPath(path, androidx.compose.ui.graphics.Paint().apply {
                    color = Color(0x80101828)
                    blendMode = BlendMode.SRC_OVER
                })
            }

            val dropletY = height / 2
            val dropletRadius = height * 0.38f
            val dropletPath = Path()
            dropletPath.addCircle(dropletX, dropletY, dropletRadius)

            val dropletShader = rememberGlassSurfaceShader(settings, width.roundToInt(), height.roundToInt())
            if (dropletShader != null) {
                val runtimeShader = (dropletShader as androidx.compose.ui.graphics.AndroidShader).nativeShader as? androidx.graphics.shaders.RuntimeShader
                runtimeShader?.let {
                    it.setFloatUniform("iTime", (System.nanoTime() / 1e9f) % 1000f)
                    it.setFloatUniform("uLightPos", 0.5f, 0.2f)
                    it.setFloatUniform("uTouchPos", 0.5f, 0.5f)
                    it.setFloatUniform("uUseGyroLight", settings.useGyroLight)
                    it.setFloatUniform("uUseTouchLight", settings.useTouchLight)
                    it.setFloatUniform("uGlassOpacity", settings.glassOpacity * 1.5f)
                    it.setFloatUniform("uRimIntensity", settings.rimIntensity * 1.3f)
                }
                drawContext.canvas.drawPath(dropletPath, androidx.compose.ui.graphics.Paint().apply { shader = dropletShader })
            } else {
                drawContext.canvas.drawPath(dropletPath, androidx.compose.ui.graphics.Paint().apply {
                    color = Color(0x6000D4AA)
                    blendMode = BlendMode.SCREEN
                })
            }
        }

        Row(
            modifier = Modifier
                .width(pillWidth.px)
                .height(pillHeight.toPx())
                .offset(x = pillLeft.px, y = 0.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = index == selectedTab
                val tabCenterX = getTabCenterX(index, tabs.size, screenWidth)
                val distance = abs(animProgress - index)
                val scale = 1f - min(distance * 0.15f, 0.3f)
                val alpha = 1f - min(distance * 0.3f, 0.6f)

                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .pointerInput(Unit) {
                            detectTapGestures(onTap = { onTabSelected(index) })
                        }
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            alpha = alpha
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (isSelected) Color.White else Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = tab.label,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.55f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

private data class TabItem(
    val index: Int,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private object Icons {
    val Home = androidx.compose.material.icons.Icons.Filled.Home
    val Models = androidx.compose.material.icons.Icons.Filled.Cpu
    val Media = androidx.compose.material.icons.Icons.Filled.AudioFile
    val Lab = androidx.compose.material.icons.Icons.Filled.Science
}

private fun getTabCenterX(index: Int, tabCount: Int, screenWidth: Int): Float {
    val pillWidth = (screenWidth - 48.dp.toPx()).toFloat()
    val pillLeft = 24.dp.toPx()
    val tabWidth = pillWidth / tabCount
    return pillLeft + tabWidth * (index + 0.5f)
}

private fun getTabWidth(tabCount: Int, screenWidth: Int): Float {
    val pillWidth = (screenWidth - 48.dp.toPx()).toFloat()
    return pillWidth / tabCount
}