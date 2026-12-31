# GlassDeck ProGuard Rules

# Keep AGSL shaders
-keep class androidx.graphics.shaders.** { *; }

# Keep DataStore
-keep class androidx.datastore.** { *; }

# Keep Coil
-keep class coil3.** { *; }
-keep class com.github.bumptech.glide.** { *; }

# Keep RxJava
-keep class io.reactivex.** { *; }
-keep class io.reactivex.rxjava3.** { *; }

# Keep WindowManager
-keep class androidx.window.** { *; }

# Keep Compose
-keep class androidx.compose.** { *; }

# Keep Kotlin Coroutines
-keep class kotlinx.coroutines.** { *; }

# Keep SensorManager
-keep class android.hardware.SensorManager { *; }
-keep class android.hardware.Sensor { *; }
-keep class android.hardware.SensorEvent { *; }
-keep class android.hardware.SensorEventListener { *; }

# Keep RenderEffect
-keep class android.graphics.RenderEffect { *; }

# Keep RuntimeShader
-keep class android.graphics.shaders.RuntimeShader { *; }

# Prevent obfuscation of shader uniforms
-keepclassmembers class * {
    @androidx.compose.graphics.shaders.* *;
}