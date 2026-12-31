package com.glassdeck.ui.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.px
import androidx.compose.ui.unit.sp
import com.glassdeck.data.GlassPreferences.GlassSettings
import com.glassdeck.ui.components.DragReorderWidgetContainer
import com.glassdeck.ui.components.FloatingBottomPill
import com.glassdeck.ui.components.GlassLabPanel
import com.glassdeck.ui.graphics.AmbientBackground
import com.glassdeck.ui.graphics.AmbientMode
import com.glassdeck.ui.graphics.rememberGlassSurfaceShader
import com.glassdeck.ui.viewmodel.GlassDeckViewModel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

@Composable
fun MainScreen(
    viewModel: GlassDeckViewModel,
    settings: GlassSettings,
    screenWidth: Int,
    screenHeight: Int
) {
    val scrollState = rememberScrollState()
    val gyroX = viewModel.gyroX.value
    val gyroY = viewModel.gyroY.value
    val selectedTab = viewModel.selectedTab.value

    Box(modifier = Modifier.fillMaxSize()) {
        AmbientBackground(
            modifier = Modifier.fillMaxSize(),
            mode = AmbientMode.values()[settings.ambientBackgroundMode],
            gyroX = gyroX,
            gyroY = gyroY
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 120.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "GlassDeck",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = when (selectedTab) {
                                0 -> "Liquid Glass Dashboard"
                                1 -> "AI Model Observatory"
                                2 -> "Spatial Media Center"
                                3 -> "Glass Calibration Lab"
                                else -> "GlassDeck"
                            },
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.5f)
                        )
                    }
                    GlassProfileBadge(settings = settings, width = 120)
                }
            }

            when (selectedTab) {
                0 -> HomeTabContent(
                    settings = settings,
                    viewModel = viewModel,
                    width = screenWidth,
                    height = screenHeight
                )
                1 -> ModelsTabContent(
                    settings = settings,
                    viewModel = viewModel,
                    width = screenWidth,
                    height = screenHeight
                )
                2 -> MediaTabContent(
                    settings = settings,
                    viewModel = viewModel,
                    width = screenWidth,
                    height = screenHeight
                )
                3 -> GlassLabPanel(
                    modifier = Modifier.fillMaxWidth(),
                    settings = settings,
                    viewModel = viewModel,
                    width = screenWidth,
                    height = screenHeight
                )
            }
        }

        FloatingBottomPill(
            modifier = Modifier.fillMaxWidth(),
            viewModel = viewModel,
            settings = settings,
            onTabSelected = { viewModel.updateSelectedTab(it) },
            screenWidth = screenWidth,
            screenHeight = screenHeight
        )
    }
}

@Composable
fun HomeTabContent(
    settings: GlassSettings,
    viewModel: GlassDeckViewModel,
    width: Int,
    height: Int
) {
    DragReorderWidgetContainer(
        modifier = Modifier.fillMaxWidth(),
        settings = settings,
        viewModel = viewModel,
        width = width,
        height = height
    )
}

@Composable
fun ModelsTabContent(
    settings: GlassSettings,
    viewModel: GlassDeckViewModel,
    width: Int,
    height: Int
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ModelStatusDeck(
            modifier = Modifier.fillMaxWidth(),
            settings = settings,
            width = width,
            height = height
        )

        ApiProfilesSection(
            settings = settings,
            width = width
        )
    }
}

@Composable
fun MediaTabContent(
    settings: GlassSettings,
    viewModel: GlassDeckViewModel,
    width: Int,
    height: Int
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SpatialMediaPlayer(
            modifier = Modifier.fillMaxWidth(),
            settings = settings,
            width = width,
            height = height
        )

        MediaQueueSection(
            settings = settings,
            width = width
        )
    }
}

@Composable
fun GlassProfileBadge(
    settings: GlassSettings,
    width: Int
) {
    Box(
        modifier = Modifier
            .width(width.px)
            .height(36.dp)
            .clip(RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val shader = rememberGlassSurfaceShader(settings, w.roundToInt(), h.roundToInt())
            if (shader != null) {
                val runtimeShader = (shader as androidx.compose.ui.graphics.AndroidShader).nativeShader as? androidx.graphics.shaders.RuntimeShader
                runtimeShader?.let {
                    it.setFloatUniform("iTime", (System.nanoTime() / 1e9f) % 1000f)
                    it.setFloatUniform("uLightPos", 0.5f, 0.2f)
                    it.setFloatUniform("uTouchPos", 0.5f, 0.5f)
                    it.setFloatUniform("uUseGyroLight", settings.useGyroLight)
                    it.setFloatUniform("uUseTouchLight", settings.useTouchLight)
                    it.setFloatUniform("uGlassOpacity", settings.glassOpacity * 1.5f)
                }
                drawContext.canvas.drawRect(
                    androidx.compose.ui.graphics.RectF(0f, 0f, w, h),
                    androidx.compose.ui.graphics.Paint().apply { shader = shader }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.AutoAwesome,
                contentDescription = "",
                tint = Color(0xFF00D4AA),
                modifier = Modifier.size(16.dp).padding(end = 4.dp)
            )
            Text(
                text = "HarmonyOS 7",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
        }
    }
}

@Composable
fun ApiProfilesSection(
    settings: GlassSettings,
    width: Int
) {
    val profiles = rememberApiProfiles()
    val cardWidth = (width - 48.dp.toPx()).toFloat()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "API Profiles", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(text = "${profiles.count { it.isConnected }} Connected", fontSize = 13.sp, color = Color.White.copy(alpha = 0.55f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            profiles.forEach { profile ->
                ApiProfileCard(
                    profile = profile,
                    settings = settings,
                    width = ((cardWidth - 20.dp.toPx()) / 3).roundToInt()
                )
            }
        }
    }
}

private data class ApiProfile(
    val name: String,
    val endpoint: String,
    val isConnected: Boolean,
    val latency: Int,
    val color: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private fun rememberApiProfiles(): List<ApiProfile> = remember {
    listOf(
        ApiProfile("NVIDIA NIM", "api.nvidia.com", true, 67, Color(0xFF76B900), androidx.compose.material.icons.Icons.Filled.Cloud),
        ApiProfile("Gemini", "generativelanguage.googleapis.com", true, 142, Color(0xFF4285F4), androidx.compose.material.icons.Icons.Filled.Psychology),
        ApiProfile("OpenRouter", "openrouter.ai", false, 0, Color(0xFFE84D4D), androidx.compose.material.icons.Icons.Filled.Public)
    )
}

@Composable
fun ApiProfileCard(
    profile: ApiProfile,
    settings: GlassSettings,
    width: Int
) {
    Box(
        modifier = Modifier
            .width(width.px)
            .height(100.dp)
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
                    it.setFloatUniform("uLightPos", 0.2f, 0.15f)
                    it.setFloatUniform("uTouchPos", 0.5f, 0.5f)
                    it.setFloatUniform("uUseGyroLight", settings.useGyroLight)
                    it.setFloatUniform("uUseTouchLight", settings.useTouchLight)
                    it.setFloatUniform("uGlassOpacity", settings.glassOpacity * (if (profile.isConnected) 1f else 0.6f))
                }
                drawContext.canvas.drawRect(
                    androidx.compose.ui.graphics.RectF(0f, 0f, w, h),
                    androidx.compose.ui.graphics.Paint().apply { shader = shader }
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxSize(),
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
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(profile.color.copy(alpha = 0.2f))
                    ) {
                        Icon(imageVector = profile.icon, contentDescription = "", tint = profile.color, modifier = Modifier.size(16.dp).padding(8.dp))
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(text = profile.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(text = profile.endpoint, fontSize = 10.sp, color = Color.White.copy(alpha = 0.5f))
                    }
                }
                Box(
                    modifier = Modifier
                        .size(8.dp, 8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (profile.isConnected) Color(0xFF00D4AA) else Color.White.copy(alpha = 0.3f))
                        .graphicsLayer {
                            if (profile.isConnected) {
                                val pulse = (System.nanoTime() / 1e9f) % 2f
                                alpha = 0.5f + sin(pulse * PI) * 0.5f
                            }
                        }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (profile.isConnected) "${profile.latency}ms latency" : "Disconnected",
                    fontSize = 11.sp,
                    color = if (profile.isConnected) Color.White.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.4f)
                )
                if (profile.isConnected) {
                    Box(
                        modifier = Modifier
                            .width(50.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(1.5.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val progress = (profile.latency / 300f).coerceIn(0f, 1f)
                            val barWidth = w * (1f - progress)
                            val color = when {
                                profile.latency < 100 -> Color(0xFF00D4AA)
                                profile.latency < 200 -> Color(0xFFF5A623)
                                else -> Color(0xFFE84D4D)
                            }
                            drawContext.canvas.drawRect(
                                RectF(0f, 0f, barWidth, size.height),
                                androidx.compose.ui.graphics.Paint().apply {
                                    color = color.copy(alpha = 0.8f)
                                    blendMode = BlendMode.SCREEN
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MediaQueueSection(
    settings: GlassSettings,
    width: Int
) {
    val queue = rememberMediaQueue()
    val cardWidth = (width - 48.dp.toPx()).toFloat()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Up Next", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(text = "${queue.size} tracks", fontSize = 13.sp, color = Color.White.copy(alpha = 0.55f))
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            queue.forEachIndexed { index, track ->
                MediaQueueItem(
                    track = track,
                    index = index,
                    isPlaying = index == 0,
                    settings = settings,
                    width = cardWidth.roundToInt()
                )
            }
        }
    }
}

private data class MediaTrack(
    val title: String,
    val artist: String,
    val duration: String,
    val color: Color,
    val artUrl: String
)

private fun rememberMediaQueue(): List<MediaTrack> = remember {
    listOf(
        MediaTrack("Midnight Velocity", "Neon Dreams", "3:18", Color(0xFF00D4AA), "https://picsum.photos/seed/track1/100/100"),
        MediaTrack("Aurora Borealis", "Synthwave Collective", "4:22", Color(0xFFB850CE), "https://picsum.photos/seed/track2/100/100"),
        MediaTrack("Quantum Tunnel", "Cybernetic Soul", "2:56", Color(0xFF1FE8C4), "https://picsum.photos/seed/track3/100/100"),
        MediaTrack("Neon Rain", "Retro Future", "3:45", Color(0xFFF5A623), "https://picsum.photos/seed/track4/100/100"),
        MediaTrack("Digital Dawn", "Electric Hearts", "4:10", Color(0xFF00D4AA), "https://picsum.photos/seed/track5/100/100")
    )
}

@Composable
fun MediaQueueItem(
    track: MediaTrack,
    index: Int,
    isPlaying: Boolean,
    settings: GlassSettings,
    width: Int
) {
    Box(
        modifier = Modifier
            .width(width.px)
            .height(64.dp)
            .clip(RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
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
                    it.setFloatUniform("uGlassOpacity", settings.glassOpacity * (if (isPlaying) 1.2f else 0.7f))
                }
                drawContext.canvas.drawRect(
                    androidx.compose.ui.graphics.RectF(0f, 0f, w, h),
                    androidx.compose.ui.graphics.Paint().apply { shader = shader }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${index + 1}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = if (isPlaying) track.color else Color.White.copy(alpha = 0.4f)
            )

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(track.color.copy(alpha = 0.3f))
            ) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = androidx.compose.ui.res.R.drawable.ic_launcher_background),
                    contentDescription = "",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = track.title, fontSize = 13.sp, fontWeight = if (isPlaying) FontWeight.Medium else FontWeight.Normal, color = Color.White, maxLines = 1, overflow = androidx.compose.ui.text.TextOverflow.Ellipsis)
                Text(text = track.artist, fontSize = 11.sp, color = Color.White.copy(alpha = 0.55f), maxLines = 1, overflow = androidx.compose.ui.text.TextOverflow.Ellipsis)
            }

            Text(text = track.duration, fontSize = 11.sp, color = if (isPlaying) track.color else Color.White.copy(alpha = 0.4f))
        }
    }
}