package com.aisense.launcher.data.persistence

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A home screen item: app shortcut or widget placement. */
@Entity(tableName = "workspace_items")
data class WorkspaceItemEntity(
    @PrimaryKey val id: String,
    val page: Int,                 // 0..6
    val type: String,              // "app", "widget", "sense_widget"
    val title: String = "",
    val packageName: String? = null,
    val componentName: String? = null,
    val appWidgetId: Int? = null,
    val senseWidgetType: String? = null, // "quick_settings","people","friend_stream","clock_weather"
    val shortcutIntent: String? = null, // persisted shortcut intent URI for type="shortcut"
    val cellX: Int = 0,
    val cellY: Int = 0,
    val spanX: Int = 1,
    val spanY: Int = 1
)

@Entity(tableName = "scenes")
data class SceneEntity(
    @PrimaryKey val id: String,
    val name: String,
    val isActive: Boolean = false,
    val wallpaperType: String = "procedural", // procedural|system
    val wallpaperName: String = "crimson_streaks",
    val wallpaperUri: String? = null
)

/** Snapshot of items belonging to a scene. */
@Entity(tableName = "scene_items")
data class SceneItemEntity(
    @PrimaryKey val id: String,
    val sceneId: String,
    val page: Int,
    val type: String,
    val title: String = "",
    val packageName: String? = null,
    val componentName: String? = null,
    val appWidgetId: Int? = null,
    val senseWidgetType: String? = null,
    val shortcutIntent: String? = null,
    val cellX: Int = 0,
    val cellY: Int = 0,
    val spanX: Int = 1,
    val spanY: Int = 1
)

@Entity(tableName = "hidden_apps")
data class HiddenAppEntity(
    @PrimaryKey val componentName: String
)

