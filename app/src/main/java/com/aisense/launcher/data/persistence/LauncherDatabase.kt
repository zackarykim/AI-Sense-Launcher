package com.aisense.launcher.data.persistence

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [WorkspaceItemEntity::class, SceneEntity::class, SceneItemEntity::class, HiddenAppEntity::class],
    version = 2,
    exportSchema = false
)
abstract class LauncherDatabase : RoomDatabase() {
    abstract fun workspaceDao(): WorkspaceDao
    abstract fun sceneDao(): SceneDao
    abstract fun hiddenAppsDao(): HiddenAppsDao

    companion object {
        @Volatile private var INSTANCE: LauncherDatabase? = null

        private val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE workspace_items ADD COLUMN shortcutIntent TEXT")
                db.execSQL("ALTER TABLE scene_items ADD COLUMN shortcutIntent TEXT")
            }
        }

        fun get(context: Context): LauncherDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                LauncherDatabase::class.java,
                "AI_SENSE_launcher.db"
            ).addMigrations(MIGRATION_1_2).fallbackToDestructiveMigration().build().also { INSTANCE = it }
        }
    }
}

