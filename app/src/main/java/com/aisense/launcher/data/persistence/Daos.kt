package com.aisense.launcher.data.persistence

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkspaceDao {
    @Query("SELECT * FROM workspace_items ORDER BY page, cellY, cellX")
    fun observeItems(): Flow<List<WorkspaceItemEntity>>

    @Query("SELECT * FROM workspace_items WHERE page = :page")
    fun observePage(page: Int): Flow<List<WorkspaceItemEntity>>

    @Query("SELECT * FROM workspace_items")
    suspend fun getAll(): List<WorkspaceItemEntity>

    @Query("SELECT * FROM workspace_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): WorkspaceItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: WorkspaceItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<WorkspaceItemEntity>)

    @Delete
    suspend fun delete(item: WorkspaceItemEntity)

    @Query("DELETE FROM workspace_items WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM workspace_items")
    suspend fun clearAll()

    @Query("DELETE FROM workspace_items WHERE appWidgetId = :widgetId")
    suspend fun deleteByWidgetId(widgetId: Int)

    @Query("DELETE FROM workspace_items WHERE packageName = :packageName AND type IN ('app', 'shortcut')")
    suspend fun deleteByPackage(packageName: String)

    @Query("SELECT * FROM workspace_items WHERE type = 'folder'")
    suspend fun getFolders(): List<WorkspaceItemEntity>

    @Query("UPDATE workspace_items SET page = :newPage WHERE page = :oldPage")
    suspend fun movePage(oldPage: Int, newPage: Int)

    @Transaction
    suspend fun swapPages(a: Int, b: Int) {
        val temp = -100
        // move a -> temp, b -> a, temp -> b
        setPage(a, temp)
        setPage(b, a)
        setPage(temp, b)
    }

    @Query("UPDATE workspace_items SET page = :to WHERE page = :from")
    suspend fun setPage(from: Int, to: Int)
}

@Dao
interface SceneDao {
    @Query("SELECT * FROM scenes ORDER BY name")
    fun observeScenes(): Flow<List<SceneEntity>>

    @Query("SELECT * FROM scenes WHERE isActive = 1 LIMIT 1")
    fun observeActiveScene(): Flow<SceneEntity?>

    @Query("SELECT * FROM scenes")
    suspend fun getAll(): List<SceneEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(scene: SceneEntity)

    @Query("UPDATE scenes SET isActive = 0")
    suspend fun clearActive()

    @Query("UPDATE scenes SET isActive = 1 WHERE id = :id")
    suspend fun setActive(id: String)

    @Transaction
    suspend fun activate(id: String) {
        clearActive()
        setActive(id)
    }

    @Query("DELETE FROM scenes WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT * FROM scene_items WHERE sceneId = :sceneId")
    suspend fun itemsForScene(sceneId: String): List<SceneItemEntity>

    @Query("SELECT * FROM scene_items")
    suspend fun getAllSceneItems(): List<SceneItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSceneItems(items: List<SceneItemEntity>)

    @Query("DELETE FROM scene_items WHERE sceneId = :sceneId")
    suspend fun clearSceneItems(sceneId: String)

    @Query("DELETE FROM scene_items WHERE packageName = :packageName AND type IN ('app', 'shortcut')")
    suspend fun deleteByPackage(packageName: String)

    @Query("DELETE FROM scene_items WHERE id = :id")
    suspend fun deleteSceneItemById(id: String)

    @Query("SELECT * FROM scene_items WHERE type = 'folder'")
    suspend fun getFolderSceneItems(): List<SceneItemEntity>

    @Query("DELETE FROM scene_items")
    suspend fun clearAllSceneItems()

    @Query("DELETE FROM scenes")
    suspend fun clearAllScenes()
}

@Dao
interface HiddenAppsDao {
    @Query("SELECT componentName FROM hidden_apps")
    fun observeHidden(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun hide(entity: HiddenAppEntity)

    @Query("DELETE FROM hidden_apps WHERE componentName = :component")
    suspend fun unhide(component: String)
}

