package com.aisense.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.aisense.launcher.data.persistence.LauncherDatabase
import com.aisense.launcher.data.persistence.cleanupPackageFromWorkspace
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Cleans up launcher workspace entries when a package is uninstalled.
 * Ignores package replace/update events (EXTRA_REPLACING=true).
 */
class PackageRemovedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_PACKAGE_REMOVED) return

        // Ignore updates/replacements; only react to actual uninstall.
        if (intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) return

        val packageName = intent.data?.schemeSpecificPart?.trim().orEmpty()
        if (packageName.isEmpty()) return

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val db = LauncherDatabase.get(context.applicationContext)
                cleanupPackageFromWorkspace(db, packageName)
            } catch (t: Throwable) {
                Log.w(TAG, "Failed to clean up removed package: $packageName", t)
            } finally {
                try {
                    pendingResult.finish()
                } catch (_: Throwable) {
                    // no-op
                }
            }
        }
    }

    companion object {
        private const val TAG = "PackageRemovedRcvr"
    }
}
