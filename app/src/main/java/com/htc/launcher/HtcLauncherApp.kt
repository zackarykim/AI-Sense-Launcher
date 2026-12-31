package com.htc.launcher

import android.app.Application
import com.htc.launcher.data.persistence.LauncherDatabase
import com.htc.launcher.data.persistence.SettingsRepository
import com.htc.launcher.data.weather.WeatherRepository

class HtcLauncherApp : Application() {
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
