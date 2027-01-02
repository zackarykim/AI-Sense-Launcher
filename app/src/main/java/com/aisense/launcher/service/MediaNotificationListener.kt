package com.aisense.launcher.service

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Notification listener used for media session access and unread badge counts.
 */
class MediaNotificationListener : NotificationListenerService() {
    companion object {
        private val _badgeCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
        val badgeCounts: StateFlow<Map<String, Int>> = _badgeCounts

        fun isAccessEnabled(context: Context): Boolean {
            return try {
                val enabled = NotificationManagerCompat.getEnabledListenerPackages(context)
                enabled.contains(context.packageName)
            } catch (_: Exception) {
                false
            }
        }

        fun openAccessSettings(context: Context) {
            try {
                context.startActivity(
                    Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            } catch (_: Exception) {
                try {
                    context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } catch (_: Exception) { }
            }
        }
    }

    override fun onListenerConnected() {
        refreshCounts()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        refreshCounts()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refreshCounts()
    }

    private fun refreshCounts() {
        val active = try {
            activeNotifications?.toList().orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
        val counts = linkedMapOf<String, Int>()
        for (sbn in active) {
            val pkg = sbn.packageName ?: continue
            val n = sbn.notification ?: continue
            if ((n.flags and android.app.Notification.FLAG_GROUP_SUMMARY) != 0) continue
            val explicit = n.number
            val prev = counts[pkg] ?: 0
            counts[pkg] = if (explicit > 0) maxOf(prev, explicit) else prev + 1
        }
        _badgeCounts.value = counts
    }
}
