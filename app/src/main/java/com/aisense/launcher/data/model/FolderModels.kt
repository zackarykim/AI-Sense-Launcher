package com.aisense.launcher.data.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class FolderMember(
    val title: String,
    val packageName: String,
    val componentName: String
)

private val folderJson = Json { ignoreUnknownKeys = true }

fun encodeFolderMembers(members: List<FolderMember>): String = folderJson.encodeToString(members)

fun decodeFolderMembers(raw: String?): List<FolderMember> {
    if (raw.isNullOrBlank()) return emptyList()
    return try { folderJson.decodeFromString<List<FolderMember>>(raw) } catch (_: Exception) { emptyList() }
}
