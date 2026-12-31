package com.glassdeck.ui.viewmodel

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.datastore.preferences.rxjava3.RxDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.glassdeck.data.GlassPreferences
import com.glassdeck.data.GlassPreferences.GlassSettings
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.core.Flowable
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.schedulers.Schedulers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class GlassDeckViewModel(
    private val context: Context,
    private val dataStore: RxDataStore<Preferences>
) : ViewModel() {

    private val disposables = CompositeDisposable()
    private var sensorManager: SensorManager? = null
    private var gyroSensor: Sensor? = null
    private var gyroListener: SensorEventListener? = null

    private val _settings = MutableStateFlow<GlassSettings>(GlassSettings())
    val settings = _settings.asStateFlow().distinctUntilChanged()

    private val _gyroX = MutableStateFlow(0f)
    private val _gyroY = MutableStateFlow(0f)
    val gyroX = _gyroX.asStateFlow()
    val gyroY = _gyroY.asStateFlow()

    private val _touchX = MutableStateFlow(0.5f)
    private val _touchY = MutableStateFlow(0.5f)
    val touchX = _touchX.asStateFlow()
    val touchY = _touchY.asStateFlow()

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab = _selectedTab.asStateFlow()

    private val _widgetOrder = mutableStateListOf<String>("media", "models", "status")
    val widgetOrder = _widgetOrder

    init {
        loadSettings()
        initSensors()
    }

    private fun loadSettings() {
        disposables.add(
            dataStore.data
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe { prefs ->
                    _settings.value = GlassPreferences.toSettings(prefs)
                    _selectedTab.value = prefs[GlassPreferences.SELECTED_TAB] ?: 0
                    val order = prefs[GlassPreferences.WIDGET_ORDER] ?: "media,models,status"
                    _widgetOrder.clear()
                    _widgetOrder.addAll(order.split(","))
                }
        )
    }

    private fun initSensors() {
        sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager?
        gyroSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

        gyroListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    val x = it.values[0]
                    val y = it.values[1]
                    _gyroX.value = (_gyroX.value * 0.9f + x * 0.1f).coerceIn(-1f, 1f)
                    _gyroY.value = (_gyroY.value * 0.9f + y * 0.1f).coerceIn(-1f, 1f)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        gyroSensor?.let {
            sensorManager?.registerListener(gyroListener!!, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    fun updateSetting(key: GlassPreferences.PreferencesKeys<*>, value: Any) {
        val current = _settings.value
        val updated = when (key) {
            GlassPreferences.GLASS_OPACITY -> current.copy(glassOpacity = value as Float)
            GlassPreferences.BLUR_INTENSITY -> current.copy(blurIntensity = value as Float)
            GlassPreferences.REFRACTION_STRENGTH -> current.copy(refractionStrength = value as Float)
            GlassPreferences.DISPERSION_STRENGTH -> current.copy(dispersionStrength = value as Float)
            GlassPreferences.FRESNEL_POWER -> current.copy(fresnelPower = value as Float)
            GlassPreferences.FRESNEL_INTENSITY -> current.copy(fresnelIntensity = value as Float)
            GlassPreferences.RIM_WIDTH -> current.copy(rimWidth = value as Float)
            GlassPreferences.RIM_INTENSITY -> current.copy(rimIntensity = value as Float)
            GlassPreferences.GLASS_TINT_R -> current.copy(glassTintR = value as Float)
            GlassPreferences.GLASS_TINT_G -> current.copy(glassTintG = value as Float)
            GlassPreferences.GLASS_TINT_B -> current.copy(glassTintB = value as Float)
            GlassPreferences.GLASS_TINT_A -> current.copy(glassTintA = value as Float)
            GlassPreferences.AMBIENT_BACKGROUND_MODE -> current.copy(ambientBackgroundMode = value as Int)
            GlassPreferences.USE_GYRO_LIGHT -> current.copy(useGyroLight = value as Boolean)
            GlassPreferences.USE_TOUCH_LIGHT -> current.copy(useTouchLight = value as Boolean)
            GlassPreferences.CORNER_RADIUS -> current.copy(cornerRadius = value as Float)
            GlassPreferences.SELECTED_TAB -> {
                _selectedTab.value = value as Int
                current.copy(selectedTab = value as Int)
            }
            GlassPreferences.WIDGET_ORDER -> current.copy(widgetOrder = value as String)
            else -> current
        }
        _settings.value = updated
        saveSettings(updated)
    }

    private fun saveSettings(settings: GlassSettings) {
        viewModelScope.launch {
            withContext(Schedulers.io()) {
                dataStore.updateDataAsync { prefs ->
                    GlassPreferences.fromSettings(settings, prefs)
                }.await()
            }
        }
    }

    fun updateTouchPosition(x: Float, y: Float) {
        _touchX.value = x.coerceIn(0f, 1f)
        _touchY.value = y.coerceIn(0f, 1f)
    }

    fun updateSelectedTab(index: Int) {
        _selectedTab.value = index
        updateSetting(GlassPreferences.SELECTED_TAB, index)
    }

    fun reorderWidgets(fromIndex: Int, toIndex: Int) {
        if (fromIndex != toIndex && fromIndex in _widgetOrder.indices && toIndex in _widgetOrder.indices) {
            val item = _widgetOrder.removeAt(fromIndex)
            _widgetOrder.add(toIndex, item)
            updateSetting(GlassPreferences.WIDGET_ORDER, _widgetOrder.joinToString(","))
        }
    }

    override fun onCleared() {
        super.onCleared()
        disposables.clear()
        gyroSensor?.let { sensorManager?.unregisterListener(gyroListener!!, it) }
    }

    companion object {
        @Composable
        fun rememberViewModel(context: Context, dataStore: RxDataStore<Preferences>): GlassDeckViewModel =
            remember { GlassDeckViewModel(context, dataStore) }
    }
}