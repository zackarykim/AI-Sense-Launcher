package com.aisense.launcher.data.persistence

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.launcherDataStore by preferencesDataStore(name = "launcher_settings")

object SettingsKeys {
    val GRID_COLS = intPreferencesKey("grid_cols")
    val GRID_ROWS = intPreferencesKey("grid_rows")
    val UNLOCK_WEATHER = booleanPreferencesKey("unlock_weather")
    val CLOCK_ROLLBACK = booleanPreferencesKey("clock_rollback")
    val ICON_SQUIRCLE = booleanPreferencesKey("icon_squircle")
    val HAPTICS = booleanPreferencesKey("haptics")
    val WALLPAPER_TYPE = stringPreferencesKey("wallpaper_type") // procedural|system
    val WALLPAPER_NAME = stringPreferencesKey("wallpaper_name")
    val WALLPAPER_URI = stringPreferencesKey("wallpaper_uri")
    val MANUAL_CITY = stringPreferencesKey("manual_city")
    val USE_MANUAL_CITY = booleanPreferencesKey("use_manual_city")
    val DRAWER_PAGINATED = booleanPreferencesKey("drawer_paginated")
    val WEATHER_LAST_JSON = stringPreferencesKey("weather_last_json")
    val WEATHER_LAST_TIME = longPreferencesKey("weather_last_time")
    val AUTO_UPDATE_CHECK = booleanPreferencesKey("auto_update_check")
    val UPDATE_LAST_CHECK = longPreferencesKey("update_last_check")
    val UPDATE_LAST_JSON = stringPreferencesKey("update_last_json")
    val ICON_FRAMES = booleanPreferencesKey("icon_frames")
    val SHOW_ICON_LABELS = booleanPreferencesKey("show_icon_labels")
    val DEFAULT_HOME_PAGE = intPreferencesKey("default_home_page")
    val PAGE_COUNT = intPreferencesKey("home_page_count")
    val DOCK_PHONE_ACTION = stringPreferencesKey("dock_phone_action")
    val DOCK_PHONE_PACKAGE = stringPreferencesKey("dock_phone_package")
    val DOCK_PHONE_COMPONENT = stringPreferencesKey("dock_phone_component")
    val HOME_LOCKED = booleanPreferencesKey("home_locked")
    val GESTURE_SWIPE_UP_DRAWER = booleanPreferencesKey("gesture_swipe_up_drawer")
    val GESTURE_SWIPE_DOWN_NOTIFICATIONS = booleanPreferencesKey("gesture_swipe_down_notifications")
    val GESTURE_PINCH_LEAP = booleanPreferencesKey("gesture_pinch_leap")
    val TEMP_UNIT = stringPreferencesKey("temp_unit") // "F" or "C"
    val WALLPAPER_DIM = stringPreferencesKey("wallpaper_dim") // off|low|medium|high
}

data class LauncherSettings(
    val gridCols: Int = 4,
    val gridRows: Int = 5,
    val unlockWeather: Boolean = true,
    val clockRollback: Boolean = true,
    val iconSquircle: Boolean = false,
    val haptics: Boolean = true,
    val wallpaperType: String = "procedural",
    val wallpaperName: String = "crimson_streaks",
    val wallpaperUri: String? = null,
    val manualCity: String = "",
    val useManualCity: Boolean = false,
    val drawerPaginated: Boolean = false,
    val autoUpdateCheck: Boolean = true,
    val updateLastCheck: Long = 0L,
    val updateLastJson: String = "",
    val iconFrames: Boolean = false,
    val showIconLabels: Boolean = true,
    val defaultHomePage: Int = 3,
    val pageCount: Int = 7,
    val dockPhoneAction: String = "phone",
    val dockPhonePackage: String = "",
    val dockPhoneComponent: String = "",
    val homeLocked: Boolean = false,
    val gestureSwipeUpDrawer: Boolean = true,
    val gestureSwipeDownNotifications: Boolean = true,
    val gesturePinchLeap: Boolean = true,
    val tempUnit: String = "F", // "F" or "C"
    val wallpaperDim: String = "off", // off|low|medium|high
)

class SettingsRepository(private val context: Context) {
    val settings: Flow<LauncherSettings> = context.launcherDataStore.data.map { p ->
        LauncherSettings(
            gridCols = p[SettingsKeys.GRID_COLS] ?: 4,
            gridRows = p[SettingsKeys.GRID_ROWS] ?: 5,
            unlockWeather = p[SettingsKeys.UNLOCK_WEATHER] ?: true,
            clockRollback = p[SettingsKeys.CLOCK_ROLLBACK] ?: true,
            iconSquircle = p[SettingsKeys.ICON_SQUIRCLE] ?: false,
            haptics = p[SettingsKeys.HAPTICS] ?: true,
            wallpaperType = p[SettingsKeys.WALLPAPER_TYPE] ?: "procedural",
            wallpaperName = p[SettingsKeys.WALLPAPER_NAME] ?: "crimson_streaks",
            wallpaperUri = p[SettingsKeys.WALLPAPER_URI],
            manualCity = p[SettingsKeys.MANUAL_CITY] ?: "",
            useManualCity = p[SettingsKeys.USE_MANUAL_CITY] ?: false,
            drawerPaginated = p[SettingsKeys.DRAWER_PAGINATED] ?: false,
            autoUpdateCheck = p[SettingsKeys.AUTO_UPDATE_CHECK] ?: true,
            updateLastCheck = p[SettingsKeys.UPDATE_LAST_CHECK] ?: 0L,
            updateLastJson = p[SettingsKeys.UPDATE_LAST_JSON] ?: "",
            iconFrames = p[SettingsKeys.ICON_FRAMES] ?: false,
            showIconLabels = p[SettingsKeys.SHOW_ICON_LABELS] ?: true,
            defaultHomePage = (p[SettingsKeys.DEFAULT_HOME_PAGE] ?: 3).coerceIn(0, 6),
            pageCount = (p[SettingsKeys.PAGE_COUNT] ?: 7).coerceIn(1, 7),
            dockPhoneAction = p[SettingsKeys.DOCK_PHONE_ACTION] ?: "phone",
            dockPhonePackage = p[SettingsKeys.DOCK_PHONE_PACKAGE] ?: "",
            dockPhoneComponent = p[SettingsKeys.DOCK_PHONE_COMPONENT] ?: "",
            homeLocked = p[SettingsKeys.HOME_LOCKED] ?: false,
        gestureSwipeUpDrawer = p[SettingsKeys.GESTURE_SWIPE_UP_DRAWER] ?: true,
        gestureSwipeDownNotifications = p[SettingsKeys.GESTURE_SWIPE_DOWN_NOTIFICATIONS] ?: true,
        gesturePinchLeap = p[SettingsKeys.GESTURE_PINCH_LEAP] ?: true,
        tempUnit = if (p[SettingsKeys.TEMP_UNIT] == "C") "C" else "F",
        wallpaperDim = when (p[SettingsKeys.WALLPAPER_DIM]) { "low", "medium", "high" -> p[SettingsKeys.WALLPAPER_DIM]!!; else -> "off" },
        )
    }

    suspend fun <T> set(key: Preferences.Key<T>, value: T) {
        context.launcherDataStore.edit { it[key] = value }
    }

    suspend fun setGrid(cols: Int, rows: Int) {
        context.launcherDataStore.edit {
            it[SettingsKeys.GRID_COLS] = cols
            it[SettingsKeys.GRID_ROWS] = rows
        }
    }

    suspend fun setWallpaper(type: String, name: String, uri: String? = null) {
        context.launcherDataStore.edit {
            it[SettingsKeys.WALLPAPER_TYPE] = type
            it[SettingsKeys.WALLPAPER_NAME] = name
            if (uri != null) it[SettingsKeys.WALLPAPER_URI] = uri else it.remove(SettingsKeys.WALLPAPER_URI)
        }
    }

    suspend fun setDefaultHomePage(page: Int) {
        set(SettingsKeys.DEFAULT_HOME_PAGE, page.coerceIn(0, 6))
    }

    suspend fun getDefaultHomePage(): Int {
        val p = context.launcherDataStore.data.first()
        val count = (p[SettingsKeys.PAGE_COUNT] ?: 7).coerceIn(1, 7)
        return (p[SettingsKeys.DEFAULT_HOME_PAGE] ?: 3).coerceIn(0, (count - 1).coerceAtLeast(0))
    }

    suspend fun getPageCount(): Int {
        return (context.launcherDataStore.data.first()[SettingsKeys.PAGE_COUNT] ?: 7).coerceIn(1, 7)
    }

    suspend fun setPageCount(count: Int) {
        val safe = count.coerceIn(1, 7)
        context.launcherDataStore.edit {
            it[SettingsKeys.PAGE_COUNT] = safe
            val home = (it[SettingsKeys.DEFAULT_HOME_PAGE] ?: 3).coerceIn(0, 6)
            it[SettingsKeys.DEFAULT_HOME_PAGE] = home.coerceIn(0, (safe - 1).coerceAtLeast(0))
        }
    }

    suspend fun setDockPhoneAction(action: String, pkg: String = "", component: String = "") {
        context.launcherDataStore.edit {
            it[SettingsKeys.DOCK_PHONE_ACTION] = action
            it[SettingsKeys.DOCK_PHONE_PACKAGE] = pkg
            it[SettingsKeys.DOCK_PHONE_COMPONENT] = component
        }
    }

    suspend fun setWallpaperDim(dim: String) {
        val safe = when (dim) { "low", "medium", "high" -> dim; else -> "off" }
        set(SettingsKeys.WALLPAPER_DIM, safe)
    }
}




