package com.glassdeck

import android.app.Application
import androidx.datastore.preferences.rxjava3.RxDataStore
import androidx.datastore.preferences.core.Preferences
import com.glassdeck.data.GlassPreferences

class GlassDeckApplication : Application() {

    private var dataStore: RxDataStore<Preferences>? = null

    override fun onCreate() {
        super.onCreate()
        GlassDeckApplication.instance = this
        dataStore = GlassPreferences.createDataStore(this)
    }

    fun getDataStore(): RxDataStore<Preferences> {
        return dataStore ?: GlassPreferences.createDataStore(this).also { dataStore = it }
    }

    companion object {
        var instance: GlassDeckApplication? = null
            private set
    }
}