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
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.RectF
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.drawContext
import androidx.compose.ui.graphics.drawscope.drawRect
import androidx.compose.ui.graphics.drawscope.drawRoundRect
import androidx.compose.ui.input.pointer.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.px
import androidx.compose.ui.unit.sp
import com.glassdeck.data.GlassPreferences
import com.glassdeck.data.GlassPreferences.GlassSettings
import com.glassdeck.ui.graphics.AmbientMode
import com.glassdeck.ui.graphics.rememberGlassSurfaceShader
import kotlin.math.PI
import kotlin.math.coerceIn
import kotlin.math.max
import kotlin.math.min

@Composable
fun GlassLabPanel(
    modifier: Modifier = Modifier,
    settings: GlassSettings,
    viewModel: com.glassdeck.ui.viewmodel.GlassDeckViewModel,
    width: Int,
    height: Int
) {
    val cardWidth = (width - 48.dp.toPx()).toFloat()
    val expandedSections = remember { mutableStateMapOf<String, Boolean>() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GlassSectionCard(
            title = "Glass Material",
            icon = androidx.compose.material.icons.Icons.Filled.AutoAwesome,
            expanded = expandedSections["material"] ?: false,
            onToggle = { expandedSections["material"] = !(expandedSections["material"] ?: false) },
            settings = settings,
            viewModel = viewModel,
            width = cardWidth.roundToInt()
        ) {
            GlassSliderRow(
                label = "Glass Opacity / Tint",
                value = settings.glassOpacity,
                range = 0.05f..0.6f,
                onValueChange = { viewModel.updateSetting(GlassPreferences.GLASS_OPACITY, it) },
                valueFormat = "%.2f",
                width = cardWidth - 32.dp.toPx()
            )
            GlassSliderRow(
                label = "Blur Intensity",
                value = settings.blurIntensity,
                range = 5f..50f,
                onValueChange = { viewModel.updateSetting(GlassPreferences.BLUR_INTENSITY, it) },
                valueFormat = "%.0f",
                width = cardWidth - 32.dp.toPx()
            )
            GlassSliderRow(
                label = "Corner Radius",
                value = settings.cornerRadius,
                range = 16f..48f,
                onValueChange = { viewModel.updateSetting(GlassPreferences.CORNER_RADIUS, it) },
                valueFormat = "%.0f dp",
                width = cardWidth - 32.dp.toPx()
            )
        }

        GlassSectionCard(
            title = "Optical Effects",
            icon = androidx.compose.material.icons.Icons.Filled.RemoveRedEye,
            expanded = expandedSections["optical"] ?: false,
            onToggle = { expandedSections["optical"] = !(expandedSections["optical"] ?: false) },
            settings = settings,
            viewModel = viewModel,
            width = cardWidth.roundToInt()
        ) {
            GlassSliderRow(
                label = "Edge Refraction Strength",
                value = settings.refractionStrength,
                range = 0f..2.5f,
                onValueChange = { viewModel.updateSetting(GlassPreferences.REFRACTION_STRENGTH, it) },
                valueFormat = "%.2f",
                width = cardWidth - 32.dp.toPx()
            )
            GlassSliderRow(
                label = "Chromatic Dispersion",
                value = settings.dispersionStrength,
                range = 0f..1.5f,
                onValueChange = { viewModel.updateSetting(GlassPreferences.DISPERSION_STRENGTH, it) },
                valueFormat = "%.2f",
                width = cardWidth - 32.dp.toPx()
            )
            GlassSliderRow(
                label = "Fresnel Power",
                value = settings.fresnelPower,
                range = 1f..20f,
                onValueChange = { viewModel.updateSetting(GlassPreferences.FRESNEL_POWER, it) },
                valueFormat = "%.1f",
                width = cardWidth - 32.dp.toPx()
            )
            GlassSliderRow(
                label = "Fresnel Intensity",
                value = settings.fresnelIntensity,
                range = 0f..2f,
                onValueChange = { viewModel.updateSetting(GlassPreferences.FRESNEL_INTENSITY, it) },
                valueFormat = "%.2f",
                width = cardWidth - 32.dp.toPx()
            )
            GlassSliderRow(
                label = "Rim Width",
                value = settings.rimWidth,
                range = 0.02f..0.2f,
                onValueChange = { viewModel.updateSetting(GlassPreferences.RIM_WIDTH, it) },
                valueFormat = "%.3f",
                width = cardWidth - 32.dp.toPx()
            )
            GlassSliderRow(
                label = "Rim Intensity",
                value = settings.rimIntensity,
                range = 0f..2.5f,
                onValueChange = { viewModel.updateSetting(GlassPreferences.RIM_INTENSITY, it) },
                valueFormat = "%.2f",
                width = cardWidth - 32.dp.toPx()
            )
        }

        GlassSectionCard(
            title = "Light Tracking",
            icon = androidx.compose.material.icons.Icons.Filled.WbSunny,
            expanded = expandedSections["light"] ?: false,
            onToggle = { expandedSections["light"] = !(expandedSections["light"] ?: false) },
            settings = settings,
            viewModel = viewModel,
            width = cardWidth.roundToInt()
        ) {
            GlassToggleRow(
                label = "Gyroscope Light Tracking",
                description = "React to device tilt for dynamic specular highlights",
                checked = settings.useGyroLight,
                onCheckedChange = { viewModel.updateSetting(GlassPreferences.USE_GYRO_LIGHT, it) }
            )
            GlassToggleRow(
                label = "Touch Light Tracking",
                description = "Follow finger position for interactive rim lighting",
                checked = settings.useTouchLight,
                onCheckedChange = { viewModel.updateSetting(GlassPreferences.USE_TOUCH_LIGHT, it) }
            )
        }

        GlassSectionCard(
            title = "Ambient Background",
            icon = androidx.compose.material.icons.Icons.Filled.Palette,
            expanded = expandedSections["ambient"] ?: false,
            onToggle = { expandedSections["ambient"] = !(expandedSections["ambient"] ?: false) },
            settings = settings,
            viewModel = viewModel,
            width = cardWidth.roundToInt()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AmbientMode.values().forEach { mode ->
                    val isSelected = settings.ambientBackgroundMode == mode.ordinal
                    GlassOptionRow(
                        label = mode.label,
                        isSelected = isSelected,
                        onClick = { viewModel.updateSetting(GlassPreferences.AMBIENT_BACKGROUND_MODE, mode.ordinal) },
                        width = cardWidth - 32.dp.toPx()
                    )
                }
            }
        }

        GlassSectionCard(
            title = "Glass Tint Color",
            icon = androidx.compose.material.icons.Icons.Filled.ColorLens,
            expanded = expandedSections["tint"] ?: false,
            onToggle = { expandedSections["tint"] = !(expandedSections["tint"] ?: false) },
            settings = settings,
            viewModel = viewModel,
            width = cardWidth.roundToInt()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassColorSliderRow(
                    label = "Red",
                    value = settings.glassTintR,
                    color = Color.Red,
                    onValueChange = { viewModel.updateSetting(GlassPreferences.GLASS_TINT_R, it) },
                    width = cardWidth - 32.dp.toPx()
                )
                GlassColorSliderRow(
                    label = "Green",
                    value = settings.glassTintG,
                    color = Color.Green,
                    onValueChange = { viewModel.updateSetting(GlassPreferences.GLASS_TINT_G, it) },
                    width = cardWidth - 32.dp.toPx()
                )
                GlassColorSliderRow(
                    label = "Blue",
                    value = settings.glassTintB,
                    color = Color.Blue,
                    onValueChange = { viewModel.updateSetting(GlassPreferences.GLASS_TINT_B, it) },
                    width = cardWidth - 32.dp.toPx()
                )
                GlassColorSliderRow(
                    label = "Alpha",
                    value = settings.glassTintA,
                    color = Color.White,
                    onValueChange = { viewModel.updateSetting(GlassPreferences.GLASS_TINT_A, it) },
                    width = cardWidth - 32.dp.toPx()
                )
            }
        }

        GlassSectionCard(
            title = "Reset & Presets",
            icon = androidx.compose.material.icons.Icons.Filled.Restore,
            expanded = expandedSections["presets"] ?: false,
            onToggle = { expandedSections["presets"] = !(expandedSections["presets"] ?: false) },
            settings = settings,
            viewModel = viewModel,
            width = cardWidth.roundToInt()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassPresetButton(
                    label = "HarmonyOS 7 Default",
                    description = "Balanced glass with teal accents",
                    onClick = { applyPreset(viewModel, Preset.HARMONY_DEFAULT) },
                    width = cardWidth - 32.dp.toPx()
                )
                GlassPresetButton(
                    label = "Minimal Obsidian",
                    description = "Ultra-subtle, near-invisible glass",
                    onClick = { applyPreset(viewModel, Preset.MINIMAL_OBSIDIAN) },
                    width = cardWidth - 32.dp.toPx()
                )
                GlassPresetButton(
                    label = "Aurora Vivid",
                    description = "High dispersion, chromatic dispersion",
                    onClick = { applyPreset(viewModel, Preset.AURORA_VIVID) },
                    width = cardWidth - 32.dp.toPx()
                )
                GlassPresetButton(
                    label = "Performance Mode",
                    description = "Reduced blur, minimal effects for 120fps",
                    onClick = { applyPreset(viewModel, Preset.PERFORMANCE) },
                    width = cardWidth - 32.dp.toPx()
                )
            }
        }
    }
}

enum class Preset {
    HARMONY_DEFAULT,
    MINIMAL_OBSIDIAN,
    AURORA_VIVID,
    PERFORMANCE
}

private fun applyPreset(viewModel: com.glassdeck.ui.viewmodel.GlassDeckViewModel, preset: Preset) {
    when (preset) {
        Preset.HARMONY_DEFAULT -> {
            viewModel.updateSetting(GlassPreferences.GLASS_OPACITY, 0.32f)
            viewModel.updateSetting(GlassPreferences.BLUR_INTENSITY, 25f)
            viewModel.updateSetting(GlassPreferences.REFRACTION_STRENGTH, 1.0f)
            viewModel.updateSetting(GlassPreferences.DISPERSION_STRENGTH, 0.5f)
            viewModel.updateSetting(GlassPreferences.FRESNEL_POWER, 5.0f)
            viewModel.updateSetting(GlassPreferences.FRESNEL_INTENSITY, 0.8f)
            viewModel.updateSetting(GlassPreferences.RIM_WIDTH, 0.08f)
            viewModel.updateSetting(GlassPreferences.RIM_INTENSITY, 1.2f)
            viewModel.updateSetting(GlassPreferences.CORNER_RADIUS, 32f)
            viewModel.updateSetting(GlassPreferences.GLASS_TINT_R, 0.1f)
            viewModel.updateSetting(GlassPreferences.GLASS_TINT_G, 0.15f)
            viewModel.updateSetting(GlassPreferences.GLASS_TINT_B, 0.25f)
            viewModel.updateSetting(GlassPreferences.GLASS_TINT_A, 0.4f)
            viewModel.updateSetting(GlassPreferences.AMBIENT_BACKGROUND_MODE, AmbientMode.FLUID_DARK.ordinal)
            viewModel.updateSetting(GlassPreferences.USE_GYRO_LIGHT, true)
            viewModel.updateSetting(GlassPreferences.USE_TOUCH_LIGHT, true)
        }
        Preset.MINIMAL_OBSIDIAN -> {
            viewModel.updateSetting(GlassPreferences.GLASS_OPACITY, 0.12f)
            viewModel.updateSetting(GlassPreferences.BLUR_INTENSITY, 12f)
            viewModel.updateSetting(GlassPreferences.REFRACTION_STRENGTH, 0.3f)
            viewModel.updateSetting(GlassPreferences.DISPERSION_STRENGTH, 0.1f)
            viewModel.updateSetting(GlassPreferences.FRESNEL_POWER, 3.0f)
            viewModel.updateSetting(GlassPreferences.FRESNEL_INTENSITY, 0.3f)
            viewModel.updateSetting(GlassPreferences.RIM_WIDTH, 0.04f)
            viewModel.updateSetting(GlassPreferences.RIM_INTENSITY, 0.5f)
            viewModel.updateSetting(GlassPreferences.CORNER_RADIUS, 28f)
            viewModel.updateSetting(GlassPreferences.GLASS_TINT_R, 0.02f)
            viewModel.updateSetting(GlassPreferences.GLASS_TINT_G, 0.02f)
            viewModel.updateSetting(GlassPreferences.GLASS_TINT_B, 0.05f)
            viewModel.updateSetting(GlassPreferences.GLASS_TINT_A, 0.15f)
            viewModel.updateSetting(GlassPreferences.AMBIENT_BACKGROUND_MODE, AmbientMode.MINIMAL_OBSIDIAN.ordinal)
            viewModel.updateSetting(GlassPreferences.USE_GYRO_LIGHT, false)
            viewModel.updateSetting(GlassPreferences.USE_TOUCH_LIGHT, true)
        }
        Preset.AURORA_VIVID -> {
            viewModel.updateSetting(GlassPreferences.GLASS_OPACITY, 0.45f)
            viewModel.updateSetting(GlassPreferences.BLUR_INTENSITY, 35f)
            viewModel.updateSetting(GlassPreferences.REFRACTION_STRENGTH, 1.8f)
            viewModel.updateSetting(GlassPreferences.DISPERSION_STRENGTH, 1.2f)
            viewModel.updateSetting(GlassPreferences.FRESNEL_POWER, 8.0f)
            viewModel.updateSetting(GlassPreferences.FRESNEL_INTENSITY, 1.5f)
            viewModel.updateSetting(GlassPreferences.RIM_WIDTH, 0.12f)
            viewModel.updateSetting(GlassPreferences.RIM_INTENSITY, 1.8f)
            viewModel.updateSetting(GlassPreferences.CORNER_RADIUS, 36f)
            viewModel.updateSetting(GlassPreferences.GLASS_TINT_R, 0.15f)
            viewModel.updateSetting(GlassPreferences.GLASS_TINT_G, 0.05f)
            viewModel.updateSetting(GlassPreferences.GLASS_TINT_B, 0.3f)
            viewModel.updateSetting(GlassPreferences.GLASS_TINT_A, 0.5f)
            viewModel.updateSetting(GlassPreferences.AMBIENT_BACKGROUND_MODE, AmbientMode.AURORA.ordinal)
            viewModel.updateSetting(GlassPreferences.USE_GYRO_LIGHT, true)
            viewModel.updateSetting(GlassPreferences.USE_TOUCH_LIGHT, true)
        }
        Preset.PERFORMANCE -> {
            viewModel.updateSetting(GlassPreferences.GLASS_OPACITY, 0.25f)
            viewModel.updateSetting(GlassPreferences.BLUR_INTENSITY, 8f)
            viewModel.updateSetting(GlassPreferences.REFRACTION_STRENGTH, 0.5f)
            viewModel.updateSetting(GlassPreferences.DISPERSION_STRENGTH, 0.2f)
            viewModel.updateSetting(GlassPreferences.FRESNEL_POWER, 2.0f)
            viewModel.updateSetting(GlassPreferences.FRESNEL_INTENSITY, 0.4f)
            viewModel.updateSetting(GlassPreferences.RIM_WIDTH, 0.05f)
            viewModel.updateSetting(GlassPreferences.RIM_INTENSITY, 0.6f)
            viewModel.updateSetting(GlassPreferences.CORNER_RADIUS, 28f)
            viewModel.updateSetting(GlassPreferences.GLASS_TINT_R, 0.05f)
            viewModel.updateSetting(GlassPreferences.GLASS_TINT_G, 0.08f)
            viewModel.updateSetting(GlassPreferences.GLASS_TINT_B, 0.15f)
            viewModel.updateSetting(GlassPreferences.GLASS_TINT_A, 0.25f)
            viewModel.updateSetting(GlassPreferences.AMBIENT_BACKGROUND_MODE, AmbientMode.MINIMAL_OBSIDIAN.ordinal)
            viewModel.updateSetting(GlassPreferences.USE_GYRO_LIGHT, false)
            viewModel.updateSetting(GlassPreferences.USE_TOUCH_LIGHT, false)
        }
    }
}

@Composable
fun GlassSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    settings: GlassSettings,
    viewModel: com.glassdeck.ui.viewmodel.GlassDeckViewModel,
    width: Int,
    content: @Composable () -> Unit
) {
    val animHeight by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 800f)
    )

    Box(
        modifier = Modifier
            .width(width.px)
            .clip(RoundedCornerShape(24.dp))
            .pointerInput(Unit) {
                detectTapGestures(onTap = onToggle)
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
                    it.setFloatUniform("uLightPos", 0.15f, 0.1f)
                    it.setFloatUniform("uTouchPos", 0.5f, 0.5f)
                    it.setFloatUniform("uUseGyroLight", settings.useGyroLight)
                    it.setFloatUniform("uUseTouchLight", settings.useTouchLight)
                    it.setFloatUniform("uGlassOpacity", settings.glassOpacity * 0.8f)
                }
                drawContext.canvas.drawRect(
                    androidx.compose.ui.graphics.RectF(0f, 0f, w, h),
                    androidx.compose.ui.graphics.Paint().apply { shader = shader }
                )
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = icon, contentDescription = "", tint = Color(0xFF00D4AA), modifier = Modifier.size(22.dp).padding(end = 10.dp))
                    Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                }
                Icon(
                    imageVector = if (expanded) androidx.compose.material.icons.Icons.Filled.ExpandLess else androidx.compose.material.icons.Icons.Filled.ExpandMore,
                    contentDescription = "",
                    tint = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.size(22.dp).graphicsLayer { rotationZ = if (expanded) 180f else 0f }
                )
            }

            if (expanded || animHeight > 0.05f) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .height((contentMaxHeight * animHeight).px)
                        .graphicsLayer { alpha = animHeight },
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    content()
                }
            }
        }
    }
}

private val contentMaxHeight = 400.dp

@Composable
fun GlassSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    valueFormat: String,
    width: Float
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
            Text(text = valueFormat.format(value), fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF00D4AA))
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.SliderDefaults.colors(
                thumbColor = Color(0xFF00D4AA),
                trackColor = Color.White.copy(alpha = 0.12f),
                activeTrackColor = Color(0xFF00D4AA).copy(alpha = 0.6f),
                inactiveTrackColor = Color.White.copy(alpha = 0.08f)
            )
        )
    }
}

@Composable
fun GlassColorSliderRow(
    label: String,
    value: Float,
    color: Color,
    onValueChange: (Float) -> Unit,
    width: Float
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(color).padding(end = 8.dp))
                Text(text = label, fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
            }
            Text(text = "%.2f".format(value), fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF00D4AA))
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..1f,
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.SliderDefaults.colors(
                thumbColor = color,
                trackColor = Color.White.copy(alpha = 0.12f),
                activeTrackColor = color.copy(alpha = 0.6f),
                inactiveTrackColor = Color.White.copy(alpha = 0.08f)
            )
        )
    }
}

@Composable
fun GlassToggleRow(
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = label, fontSize = 13.sp, color = Color.White.copy(alpha = 0.85f))
            Text(text = description, fontSize = 10.sp, color = Color.White.copy(alpha = 0.45f))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = androidx.compose.material3.SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF00D4AA),
                checkedTrackColor = Color(0xFF00D4AA).copy(alpha = 0.3f),
                uncheckedThumbColor = Color.White.copy(alpha = 0.5f),
                uncheckedTrackColor = Color.White.copy(alpha = 0.12f)
            )
        )
    }
}

@Composable
fun GlassOptionRow(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    width: Float
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSelected) Color(0xFF00D4AA).copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f))
            .border(if (isSelected) 1.5.dp else 1.dp, if (isSelected) Color(0xFF00D4AA).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.1f), RoundedCornerShape(14.dp))
            .pointerInput(Unit) {
                detectTapGestures(onTap = onClick)
            }
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, fontSize = 13.sp, color = if (isSelected) Color(0xFF00D4AA) else Color.White.copy(alpha = 0.75f))
            if (isSelected) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.CheckCircle,
                    contentDescription = "",
                    tint = Color(0xFF00D4AA),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun GlassPresetButton(
    label: String,
    description: String,
    onClick: () -> Unit,
    width: Float
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
            .pointerInput(Unit) {
                detectTapGestures(onTap = onClick)
            }
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.White)
                Text(text = description, fontSize = 10.sp, color = Color.White.copy(alpha = 0.5f))
            }
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.ChevronRight,
                contentDescription = "",
                tint = Color.White.copy(alpha = 0.4f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}