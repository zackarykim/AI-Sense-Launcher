package com.aisense.launcher.service

import android.service.notification.NotificationListenerService

/**
 * Minimal listener to allow MediaSessionManager.getActiveSessions() access
 * when the user grants notification access.
 */
class MediaNotificationListener : NotificationListenerService()
