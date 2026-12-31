package com.aisense.launcher.data.persistence

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [WorkspaceItemEntity::class, SceneEntity::class, SceneItemEntity::class, HiddenAppEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LauncherDatabase : RoomDatabase() {
    abstract fun workspaceDao(): WorkspaceDao
    abstract fun sceneDao(): SceneDao
    abstract fun hiddenAppsDao(): HiddenAppsDao

    companion object {
        @Volatile private var INSTANCE: LauncherDatabase? = null

        fun get(context: Context): LauncherDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                LauncherDatabase::class.java,
                "AI_SENSE_launcher.db"
            ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
        }
    }
}

