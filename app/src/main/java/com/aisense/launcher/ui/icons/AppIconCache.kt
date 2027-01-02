package com.aisense.launcher.ui.icons

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.util.concurrent.ConcurrentHashMap

object AppIconCache {
    private val cache = ConcurrentHashMap<String, ImageBitmap>()

    fun componentKey(packageName: String, activityName: String?): String {
        val act = activityName?.takeIf { it.isNotBlank() } ?: ""
        return "$packageName/$act"
    }

    fun componentKey(componentName: String?): String {
        if (componentName.isNullOrBlank()) return ""
        val cn = ComponentName.unflattenFromString(componentName)
        return if (cn != null) componentKey(cn.packageName, cn.className) else componentName
    }

    fun getCached(key: String): ImageBitmap? = cache[key]

    fun put(key: String, bitmap: ImageBitmap) {
        cache[key] = bitmap
    }

    fun getOrLoad(context: Context, key: String, packageName: String?, componentName: String?, sizePx: Int): ImageBitmap? {
        if (key.isBlank()) return null
        getCached(key)?.let { return it }
        val loaded = loadIconBitmap(context, packageName, componentName, sizePx) ?: return null
        // putIfAbsent to stay thread-safe; keep first bitmap.
        val existing = cache.putIfAbsent(key, loaded)
        return existing ?: loaded
    }

    fun loadIconBitmap(
        context: Context,
        packageName: String?,
        componentName: String?,
        sizePx: Int
    ): ImageBitmap? {
        val pm = context.packageManager
        val drawable: Drawable = try {
            val cn = componentName?.let { ComponentName.unflattenFromString(it) }
            when {
                cn != null -> {
                    try {
                        pm.getActivityIcon(cn)
                    } catch (_: Exception) {
                        val pkg = packageName ?: cn.packageName
                        pm.getApplicationIcon(pkg)
                    }
                }
                !packageName.isNullOrBlank() -> pm.getApplicationIcon(packageName)
                else -> return null
            }
        } catch (_: Exception) {
            return null
        }
        return drawableToDedicatedBitmap(drawable, sizePx)
    }

    fun drawableToDedicatedBitmap(drawable: Drawable, sizePx: Int): ImageBitmap {
        val size = sizePx.coerceAtLeast(1)
        // Brand-new dedicated Bitmap and fresh Canvas for every single app.
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val mutated = drawable.mutate().constantState?.newDrawable()?.mutate() ?: drawable.mutate()
        mutated.setBounds(0, 0, size, size)
        mutated.draw(canvas)
        return bitmap.asImageBitmap()
    }
}
