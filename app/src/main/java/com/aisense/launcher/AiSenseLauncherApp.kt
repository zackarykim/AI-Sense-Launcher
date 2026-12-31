package com.aisense.launcher

import android.app.Application
import com.aisense.launcher.data.persistence.LauncherDatabase
import com.aisense.launcher.data.persistence.SettingsRepository
import com.aisense.launcher.data.weather.WeatherRepository

class AiSenseLauncherApp : Application() {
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

