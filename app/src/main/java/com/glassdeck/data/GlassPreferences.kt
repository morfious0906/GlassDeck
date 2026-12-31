package com.glassdeck.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesKeys
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.rxjava3.RxPreferenceDataStoreBuilder
import androidx.datastore.preferences.rxjava3.RxDataStore
import io.reactivex.rxjava3.core.Flowable
import io.reactivex.rxjava3.core.Single

object GlassPreferences {
    private const val NAME = "glass_deck_preferences"

    val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
    val BLUR_INTENSITY = floatPreferencesKey("blur_intensity")
    val REFRACTION_STRENGTH = floatPreferencesKey("refraction_strength")
    val DISPERSION_STRENGTH = floatPreferencesKey("dispersion_strength")
    val FRESNEL_POWER = floatPreferencesKey("fresnel_power")
    val FRESNEL_INTENSITY = floatPreferencesKey("fresnel_intensity")
    val RIM_WIDTH = floatPreferencesKey("rim_width")
    val RIM_INTENSITY = floatPreferencesKey("rim_intensity")
    val GLASS_TINT_R = floatPreferencesKey("glass_tint_r")
    val GLASS_TINT_G = floatPreferencesKey("glass_tint_g")
    val GLASS_TINT_B = floatPreferencesKey("glass_tint_b")
    val GLASS_TINT_A = floatPreferencesKey("glass_tint_a")
    val AMBIENT_BACKGROUND_MODE = intPreferencesKey("ambient_background_mode")
    val USE_GYRO_LIGHT = booleanPreferencesKey("use_gyro_light")
    val USE_TOUCH_LIGHT = booleanPreferencesKey("use_touch_light")
    val CORNER_RADIUS = floatPreferencesKey("corner_radius")
    val SELECTED_TAB = intPreferencesKey("selected_tab")
    val WIDGET_ORDER = stringPreferencesKey("widget_order")

    fun createDataStore(context: Context): RxDataStore<Preferences> =
        RxPreferenceDataStoreBuilder(context, NAME).build()

    data class GlassSettings(
        val glassOpacity: Float = 0.32f,
        val blurIntensity: Float = 25f,
        val refractionStrength: Float = 1.0f,
        val dispersionStrength: Float = 0.5f,
        val fresnelPower: Float = 5.0f,
        val fresnelIntensity: Float = 0.8f,
        val rimWidth: Float = 0.08f,
        val rimIntensity: Float = 1.2f,
        val glassTintR: Float = 0.1f,
        val glassTintG: Float = 0.15f,
        val glassTintB: Float = 0.25f,
        val glassTintA: Float = 0.4f,
        val ambientBackgroundMode: Int = 0,
        val useGyroLight: Boolean = true,
        val useTouchLight: Boolean = true,
        val cornerRadius: Float = 32f,
        val selectedTab: Int = 0,
        val widgetOrder: String = "media,models,status"
    )

    companion object {
        fun toSettings(prefs: Preferences): GlassSettings = GlassSettings(
            glassOpacity = prefs[GLASS_OPACITY] ?: 0.32f,
            blurIntensity = prefs[BLUR_INTENSITY] ?: 25f,
            refractionStrength = prefs[REFRACTION_STRENGTH] ?: 1.0f,
            dispersionStrength = prefs[DISPERSION_STRENGTH] ?: 0.5f,
            fresnelPower = prefs[FRESNEL_POWER] ?: 5.0f,
            fresnelIntensity = prefs[FRESNEL_INTENSITY] ?: 0.8f,
            rimWidth = prefs[RIM_WIDTH] ?: 0.08f,
            rimIntensity = prefs[RIM_INTENSITY] ?: 1.2f,
            glassTintR = prefs[GLASS_TINT_R] ?: 0.1f,
            glassTintG = prefs[GLASS_TINT_G] ?: 0.15f,
            glassTintB = prefs[GLASS_TINT_B] ?: 0.25f,
            glassTintA = prefs[GLASS_TINT_A] ?: 0.4f,
            ambientBackgroundMode = prefs[AMBIENT_BACKGROUND_MODE] ?: 0,
            useGyroLight = prefs[USE_GYRO_LIGHT] ?: true,
            useTouchLight = prefs[USE_TOUCH_LIGHT] ?: true,
            cornerRadius = prefs[CORNER_RADIUS] ?: 32f,
            selectedTab = prefs[SELECTED_TAB] ?: 0,
            widgetOrder = prefs[WIDGET_ORDER] ?: "media,models,status"
        )

        fun fromSettings(settings: GlassSettings, prefs: Preferences): Preferences =
            prefs.toMutablePreferences().apply {
                put(GLASS_OPACITY, settings.glassOpacity)
                put(BLUR_INTENSITY, settings.blurIntensity)
                put(REFRACTION_STRENGTH, settings.refractionStrength)
                put(DISPERSION_STRENGTH, settings.dispersionStrength)
                put(FRESNEL_POWER, settings.fresnelPower)
                put(FRESNEL_INTENSITY, settings.fresnelIntensity)
                put(RIM_WIDTH, settings.rimWidth)
                put(RIM_INTENSITY, settings.rimIntensity)
                put(GLASS_TINT_R, settings.glassTintR)
                put(GLASS_TINT_G, settings.glassTintG)
                put(GLASS_TINT_B, settings.glassTintB)
                put(GLASS_TINT_A, settings.glassTintA)
                put(AMBIENT_BACKGROUND_MODE, settings.ambientBackgroundMode)
                put(USE_GYRO_LIGHT, settings.useGyroLight)
                put(USE_TOUCH_LIGHT, settings.useTouchLight)
                put(CORNER_RADIUS, settings.cornerRadius)
                put(SELECTED_TAB, settings.selectedTab)
                put(WIDGET_ORDER, settings.widgetOrder)
            }.freeze()
    }
}