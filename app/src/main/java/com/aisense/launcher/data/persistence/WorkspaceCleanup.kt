package com.aisense.launcher.data.persistence

import com.aisense.launcher.data.model.decodeFolderMembers
import com.aisense.launcher.data.model.encodeFolderMembers

/**
 * Removes home-workspace references to an uninstalled package.
 * - Deletes app/shortcut items that point to the package.
 * - Removes matching members from folder items; deletes folders that become empty.
 * - Applies to active workspace items and all scene snapshots.
 *
 * Safe to call multiple times (idempotent). Does not touch unrelated items.
 */
suspend fun cleanupPackageFromWorkspace(db: LauncherDatabase, packageName: String) {
    val pkg = packageName.trim()
    if (pkg.isEmpty()) return

    val workspaceDao = db.workspaceDao()
    val sceneDao = db.sceneDao()

    // Direct app/shortcut items in active workspace.
    workspaceDao.deleteByPackage(pkg)

    // Folder members in active workspace.
    val folders = workspaceDao.getFolders()
    for (folder in folders) {
        val members = decodeFolderMembers(folder.componentName)
        val remaining = members.filterNot { it.packageName == pkg }
        if (remaining.size == members.size) continue
        if (remaining.isEmpty()) {
            workspaceDao.deleteById(folder.id)
        } else {
            workspaceDao.upsert(folder.copy(componentName = encodeFolderMembers(remaining)))
        }
    }

    // Direct app/shortcut items in scene snapshots.
    sceneDao.deleteByPackage(pkg)

    // Folder members in scene snapshots.
    val sceneFolders = sceneDao.getFolderSceneItems()
    for (folder in sceneFolders) {
        val members = decodeFolderMembers(folder.componentName)
        val remaining = members.filterNot { it.packageName == pkg }
        if (remaining.size == members.size) continue
        if (remaining.isEmpty()) {
            sceneDao.deleteSceneItemById(folder.id)
        } else {
            sceneDao.upsertSceneItems(listOf(folder.copy(componentName = encodeFolderMembers(remaining))))
        }
    }
}
