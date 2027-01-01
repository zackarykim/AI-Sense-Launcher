package com.aisense.launcher

import android.app.Application
import com.aisense.launcher.data.persistence.LauncherDatabase
import com.aisense.launcher.data.persistence.SettingsRepository
import com.aisense.launcher.data.weather.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow

data class PendingWidgetPlacement(
    val appWidgetId: Int,
    val provider: String,
    val spanX: Int,
    val spanY: Int,
    val title: String
)

class AiSenseLauncherApp : Application() {
    val pendingWidgetPlacement = MutableStateFlow<PendingWidgetPlacement?>(null)
    lateinit var database: LauncherDatabase
        private set
    lateinit var settings: SettingsRepository
        private set
    lateinit var weather: WeatherRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = LauncherDatabase.get(this)
        settings = SettingsRepository(this)
        weather = WeatherRepository(this)
    }
}

