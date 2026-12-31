# GlassDeck - Liquid Glass Android App

A production-ready Native Android app implementing **true, physically-inspired Liquid Glass** aesthetics heavily inspired by **HarmonyOS 7**'s sleek, organic, spatial glass design language.

## Features

### Core Visual Philosophy: True Liquid Glass
- **AGSL RuntimeShaders** (Android 13+/API 33+) for GPU-accelerated optical glass
- **Refraction & Dispersion**: Custom shader with lens distortion, chromatic aberration, Fresnel rim lighting
- **Dynamic Light & Specular Rim**: Interactive specular sheen driven by touch position and gyroscope tilt
- **Adaptive Chromatic Blur**: Chained `RenderEffect.createBlurEffect()` with color saturation boost
- **HarmonyOS 7 Geometry**: Continuous rounded squircle corners (28-36dp), soft layered shadows, bouncy spring physics

### Modules & Widgets
1. **Floating Liquid Glass Control Pill** - Morphing pill-shaped navigation with liquid droplet active indicator
2. **Spatial Media Player** - Album art with ambient color bleed, interactive liquid progress scrubber, reactive visualizer bars
3. **AI & Model Status Deck** - Glass cards showing API profiles (NVIDIA NIM, Gemini, OpenRouter), latency badges, toggle chips
4. **Live Glass Lab** - Real-time calibration panel with sliders for all shader uniforms
5. **Drag-to-Reorder Widgets** - Smooth pointer-based dragging with spring snapping

### Tech Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose (Material 3 base, heavily customized)
- **Shaders**: AGSL `RuntimeShader` with `RenderEffect` blur fallback for Android 12-
- **Sensors**: `SensorManager` for gyroscope-reactive light tracking
- **State**: ViewModel + StateFlow + Jetpack DataStore (Preferences)
- **Target**: Smooth 60/120fps on mid-range to flagship ARM64 devices

## Project Structure

```
GlassDeck/
├── app/
│   ├── src/main/
│   │   ├── java/com/glassdeck/
│   │   │   ├── data/
│   │   │   │   └── GlassPreferences.kt          # DataStore preferences & settings
│   │   │   ├── ui/
│   │   │   │   ├── components/
│   │   │   │   │   ├── DragReorderWidget.kt     # Drag-to-reorder container
│   │   │   │   │   ├── FloatingBottomPill.kt    # Morphing navigation pill
│   │   │   │   │   ├── GlassLabPanel.kt         # Real-time calibration UI
│   │   │   │   │   ├── ModelStatusDeck.kt       # AI model status cards
│   │   │   │   │   ├── SpatialMediaPlayer.kt    # Media player with visualizer
│   │   │   │   │   └── SystemStatusWidget.kt    # System stats (in DragReorderWidget)
│   │   │   │   ├── graphics/
│   │   │   │   │   ├── AmbientBackground.kt     # Animated fluid mesh backgrounds
│   │   │   │   │   └── LiquidGlassShader.kt     # AGSL shader + Compose modifiers
│   │   │   │   ├── screen/
│   │   │   │   │   └── MainScreen.kt            # Main screen composition
│   │   │   │   └── viewmodel/
│   │   │   │       └── GlassDeckViewModel.kt    # ViewModel with sensor integration
│   │   │   ├── GlassDeckApplication.kt          # Application class
│   │   │   └── MainActivity.kt                  # Main activity with edge-to-edge
│   │   ├── res/
│   │   │   ├── raw/
│   │   │   │   └── liquid_glass.agsl            # AGSL shader source
│   │   │   ├── values/
│   │   │   │   ├── strings.xml
│   │   │   │   └── themes.xml
│   │   │   └── xml/
│   │   │       ├── backup_rules.xml
│   │   │       └── data_extraction_rules.xml
│   │   ├── build.gradle.kts
│   │   └── proguard-rules.pro
│   ├── build.gradle.kts
│   ├── gradle.properties
│   └── settings.gradle.kts
```

## Building

```bash
# Requires Android Studio Ladybug+ or Gradle 8.7+
# JDK 17 required

./gradlew assembleDebug
```

## Key Implementation Details

### AGSL Shader (`LiquidGlassShader.kt`)
- Custom `RuntimeShader` with uniforms for all glass parameters
- Real-time uniform updates via `graphicsLayer` modifier
- Fallback to `RenderEffect.createBlurEffect()` for API < 33
- Surface shader variant that samples backing content for true refraction

### Ambient Backgrounds (`AmbientBackground.kt`)
- **Fluid Dark**: Deep obsidian/teal/indigo mesh with organic wave deformation
- **Aurora**: Multi-layered chromatic beams with additive blending
- **Minimal Obsidian**: Subtle low-opacity grid for clean aesthetic
- Gyroscope-reactive mesh point displacement
- Vignette and glow orb effects

### Sensor Integration (`GlassDeckViewModel.kt`)
- Gyroscope listener at `SENSOR_DELAY_GAME` for low-latency tilt tracking
- Smoothed gyro values fed to shader uniforms
- Touch position tracking for interactive rim lighting
- All sensor data exposed as `StateFlow` for Compose consumption

### Data Persistence (`GlassPreferences.kt`)
- Jetpack DataStore Preferences for all calibration settings
- Type-safe preference keys with default values
- Reactive `Flow<GlassSettings>` for UI binding
- Widget order persistence for drag-reorder

### Performance Optimizations
- Shader uniforms updated only in draw phase via `graphicsLayer`
- Minimal recomposition - sensor/animation values passed via lambda
- `remember` with proper keys for expensive computations
- Spring animations with tuned damping/stiffness for 60/120fps

## Requirements
- **minSdk**: 28 (Android 9)
- **targetSdk**: 35 (Android 14)
- **compileSdk**: 35
- **JDK**: 17
- **AGP**: 8.7+
- **Kotlin**: 2.0.21
- **Compose BOM**: 2024.10.00

## Shader Uniforms (Live Calibration)

| Uniform | Default | Range | Description |
|---------|---------|-------|-------------|
| `uGlassOpacity` | 0.32 | 0.05-0.6 | Base glass transparency |
| `uBlurIntensity` | 25 | 5-50 | Background blur radius |
| `uRefractionStrength` | 1.0 | 0-2.5 | Edge lens distortion |
| `uDispersionStrength` | 0.5 | 0-1.5 | Chromatic aberration |
| `uFresnelPower` | 5.0 | 1-20 | Specular highlight sharpness |
| `uFresnelIntensity` | 0.8 | 0-2 | Specular brightness |
| `uRimWidth` | 0.08 | 0.02-0.2 | Inner glow width |
| `uRimIntensity` | 1.2 | 0-2.5 | Inner glow brightness |
| `uCornerRadius` | 32 | 16-48 | Squircle corner radius |

## License
MIT License - See LICENSE file for details.