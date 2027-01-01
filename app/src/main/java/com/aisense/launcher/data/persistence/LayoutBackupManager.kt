package com.aisense.launcher.data.persistence

import android.content.Context
import android.net.Uri
import com.aisense.launcher.AiSenseLauncherApp
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.runBlocking

data class LayoutBackupPreview(
    val workspaceItemCount: Int,
    val sceneCount: Int,
    val pageCount: Int,
    val dockAction: String
)

object LayoutBackupManager {
    const val SCHEMA_VERSION = 1

    fun exportJson(
        context: Context,
        settings: LauncherSettings,
        workspaceItems: List<WorkspaceItemEntity>,
        scenes: List<SceneEntity>,
        sceneItems: Map<String, List<SceneItemEntity>>
    ): String {
        val root = JSONObject()
        root.put("schemaVersion", SCHEMA_VERSION)
        root.put("exportedAt", System.currentTimeMillis())
        root.put("appId", context.packageName)

        val prefs = JSONObject().apply {
            put("gridCols", settings.gridCols)
            put("gridRows", settings.gridRows)
            put("pageCount", settings.pageCount)
            put("defaultHomePage", settings.defaultHomePage)
            put("homeLocked", settings.homeLocked)
            put("iconSquircle", settings.iconSquircle)
            put("iconFrames", settings.iconFrames)
            put("haptics", settings.haptics)
            put("clockRollback", settings.clockRollback)
            put("unlockWeather", settings.unlockWeather)
            put("drawerPaginated", settings.drawerPaginated)
            put("autoUpdateCheck", settings.autoUpdateCheck)
            put("manualCity", settings.manualCity)
            put("useManualCity", settings.useManualCity)
            put("wallpaperType", settings.wallpaperType)
            put("wallpaperName", settings.wallpaperName)
            put("wallpaperUri", settings.wallpaperUri)
            put("dockPhoneAction", settings.dockPhoneAction)
            put("dockPhonePackage", settings.dockPhonePackage)
            put("dockPhoneComponent", settings.dockPhoneComponent)
            put("gestureSwipeUpDrawer", settings.gestureSwipeUpDrawer)
            put("gestureSwipeDownNotifications", settings.gestureSwipeDownNotifications)
            put("gesturePinchLeap", settings.gesturePinchLeap)
        }
        root.put("settings", prefs)

        val itemsArr = JSONArray()
        workspaceItems.forEach { itemsArr.put(it.toJson()) }
        root.put("workspaceItems", itemsArr)

        val scenesArr = JSONArray()
        scenes.forEach { scene ->
            val s = JSONObject().apply {
                put("id", scene.id)
                put("name", scene.name)
                put("isActive", scene.isActive)
                put("wallpaperType", scene.wallpaperType)
                put("wallpaperName", scene.wallpaperName)
                put("wallpaperUri", scene.wallpaperUri)
            }
            val si = JSONArray()
            (sceneItems[scene.id].orEmpty()).forEach { si.put(it.toJson()) }
            s.put("items", si)
            scenesArr.put(s)
        }
        root.put("scenes", scenesArr)
        return root.toString(2)
    }

    fun parsePreview(json: String): Result<LayoutBackupPreview> = runCatching {
        val root = JSONObject(json)
        val version = root.optInt("schemaVersion", -1)
        if (version != SCHEMA_VERSION) error("Unsupported backup version: $version")
        val items = root.getJSONArray("workspaceItems")
        val scenes = root.optJSONArray("scenes") ?: JSONArray()
        val settings = root.optJSONObject("settings") ?: JSONObject()
        LayoutBackupPreview(
            workspaceItemCount = items.length(),
            sceneCount = scenes.length(),
            pageCount = settings.optInt("pageCount", 7),
            dockAction = settings.optString("dockPhoneAction", "phone")
        )
    }

    fun importJson(
        context: Context,
        db: LauncherDatabase,
        app: AiSenseLauncherApp,
        json: String
    ): Result<LayoutBackupPreview> = runCatching {
        val root = JSONObject(json)
        val version = root.optInt("schemaVersion", -1)
        if (version != SCHEMA_VERSION) error("Unsupported backup version: $version")

        val settingsObj = root.optJSONObject("settings") ?: JSONObject()
        val itemsArr = root.getJSONArray("workspaceItems")
        val scenesArr = root.optJSONArray("scenes") ?: JSONArray()

        val workspaceItems = buildList {
            for (i in 0 until itemsArr.length()) add(workspaceItemFromJson(itemsArr.getJSONObject(i)))
        }
        val scenes = mutableListOf<SceneEntity>()
        val sceneItems = mutableMapOf<String, List<SceneItemEntity>>()
        for (i in 0 until scenesArr.length()) {
            val s = scenesArr.getJSONObject(i)
            val scene = SceneEntity(
                id = s.getString("id"),
                name = s.optString("name", "Scene"),
                isActive = s.optBoolean("isActive", false),
                wallpaperType = s.optString("wallpaperType", "procedural"),
                wallpaperName = s.optString("wallpaperName", "crimson_streaks"),
                wallpaperUri = s.optNullableString("wallpaperUri")
            )
            val siArr = s.optJSONArray("items") ?: JSONArray()
            val items = buildList {
                for (j in 0 until siArr.length()) add(sceneItemFromJson(siArr.getJSONObject(j)))
            }
            scenes += scene
            sceneItems[scene.id] = items
        }

        // Apply DB changes: clear then insert.
        runBlocking {
            db.workspaceDao().clearAll()
            db.sceneDao().clearAllSceneItems()
            db.sceneDao().clearAllScenes()
            if (workspaceItems.isNotEmpty()) db.workspaceDao().upsertAll(workspaceItems)
            scenes.forEach { db.sceneDao().upsert(it) }
            sceneItems.values.forEach { list -> if (list.isNotEmpty()) db.sceneDao().upsertSceneItems(list) }
        }

        // Apply settings
        val s = app.settings
        kotlinx.coroutines.runBlocking {
            s.setGrid(settingsObj.optInt("gridCols", 4), settingsObj.optInt("gridRows", 5))
            s.setPageCount(settingsObj.optInt("pageCount", 7))
            s.setDefaultHomePage(settingsObj.optInt("defaultHomePage", 3))
            s.set(SettingsKeys.HOME_LOCKED, settingsObj.optBoolean("homeLocked", false))
            s.set(SettingsKeys.ICON_SQUIRCLE, settingsObj.optBoolean("iconSquircle", false))
            s.set(SettingsKeys.ICON_FRAMES, settingsObj.optBoolean("iconFrames", false))
            s.set(SettingsKeys.HAPTICS, settingsObj.optBoolean("haptics", true))
            s.set(SettingsKeys.CLOCK_ROLLBACK, settingsObj.optBoolean("clockRollback", true))
            s.set(SettingsKeys.UNLOCK_WEATHER, settingsObj.optBoolean("unlockWeather", true))
            s.set(SettingsKeys.DRAWER_PAGINATED, settingsObj.optBoolean("drawerPaginated", false))
            s.set(SettingsKeys.AUTO_UPDATE_CHECK, settingsObj.optBoolean("autoUpdateCheck", true))
            s.set(SettingsKeys.MANUAL_CITY, settingsObj.optString("manualCity", ""))
            s.set(SettingsKeys.USE_MANUAL_CITY, settingsObj.optBoolean("useManualCity", false))
            s.setWallpaper(
                settingsObj.optString("wallpaperType", "procedural"),
                settingsObj.optString("wallpaperName", "crimson_streaks"),
                settingsObj.optNullableString("wallpaperUri")
            )
            s.setDockPhoneAction(
                settingsObj.optString("dockPhoneAction", "phone"),
                settingsObj.optString("dockPhonePackage", ""),
                settingsObj.optString("dockPhoneComponent", "")
            )
            s.set(SettingsKeys.GESTURE_SWIPE_UP_DRAWER, settingsObj.optBoolean("gestureSwipeUpDrawer", true))
            s.set(SettingsKeys.GESTURE_SWIPE_DOWN_NOTIFICATIONS, settingsObj.optBoolean("gestureSwipeDownNotifications", true))
            s.set(SettingsKeys.GESTURE_PINCH_LEAP, settingsObj.optBoolean("gesturePinchLeap", true))
        }

        LayoutBackupPreview(
            workspaceItemCount = workspaceItems.size,
            sceneCount = scenes.size,
            pageCount = settingsObj.optInt("pageCount", 7),
            dockAction = settingsObj.optString("dockPhoneAction", "phone")
        )
    }

    private fun WorkspaceItemEntity.toJson(): JSONObject = JSONObject().apply {
        put("id", id); put("page", page); put("type", type); put("title", title)
        put("packageName", packageName); put("componentName", componentName)
        put("appWidgetId", appWidgetId); put("senseWidgetType", senseWidgetType)
        put("shortcutIntent", shortcutIntent)
        put("cellX", cellX); put("cellY", cellY); put("spanX", spanX); put("spanY", spanY)
    }

    private fun SceneItemEntity.toJson(): JSONObject = JSONObject().apply {
        put("id", id); put("sceneId", sceneId); put("page", page); put("type", type); put("title", title)
        put("packageName", packageName); put("componentName", componentName)
        put("appWidgetId", appWidgetId); put("senseWidgetType", senseWidgetType)
        put("shortcutIntent", shortcutIntent)
        put("cellX", cellX); put("cellY", cellY); put("spanX", spanX); put("spanY", spanY)
    }

    private fun workspaceItemFromJson(o: JSONObject): WorkspaceItemEntity = WorkspaceItemEntity(
        id = o.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
        page = o.optInt("page", 0),
        type = o.optString("type", "app"),
        title = o.optString("title", ""),
        packageName = o.optNullableString("packageName"),
        componentName = o.optNullableString("componentName"),
        appWidgetId = if (o.has("appWidgetId") && !o.isNull("appWidgetId")) o.optInt("appWidgetId") else null,
        senseWidgetType = o.optNullableString("senseWidgetType"),
        shortcutIntent = o.optNullableString("shortcutIntent"),
        cellX = o.optInt("cellX", 0),
        cellY = o.optInt("cellY", 0),
        spanX = o.optInt("spanX", 1).coerceAtLeast(1),
        spanY = o.optInt("spanY", 1).coerceAtLeast(1)
    )

    private fun sceneItemFromJson(o: JSONObject): SceneItemEntity = SceneItemEntity(
        id = o.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
        sceneId = o.optString("sceneId"),
        page = o.optInt("page", 0),
        type = o.optString("type", "app"),
        title = o.optString("title", ""),
        packageName = o.optNullableString("packageName"),
        componentName = o.optNullableString("componentName"),
        appWidgetId = if (o.has("appWidgetId") && !o.isNull("appWidgetId")) o.optInt("appWidgetId") else null,
        senseWidgetType = o.optNullableString("senseWidgetType"),
        shortcutIntent = o.optNullableString("shortcutIntent"),
        cellX = o.optInt("cellX", 0),
        cellY = o.optInt("cellY", 0),
        spanX = o.optInt("spanX", 1).coerceAtLeast(1),
        spanY = o.optInt("spanY", 1).coerceAtLeast(1)
    )

    private fun JSONObject.optNullableString(key: String): String? {
        if (!has(key) || isNull(key)) return null
        val v = optString(key, "")
        return v.ifBlank { null }
    }
}
