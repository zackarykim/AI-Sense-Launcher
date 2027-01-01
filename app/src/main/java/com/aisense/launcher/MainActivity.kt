package com.aisense.launcher

import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableLongStateOf
import com.aisense.launcher.data.persistence.WorkspaceItemEntity
import com.aisense.launcher.ui.LauncherScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID

class MainActivity : ComponentActivity() {

    companion object {
        const val APPWIDGET_HOST_ID = 2048
        const val REQUEST_PICK_WIDGET = 1001
        const val REQUEST_CREATE_WIDGET = 1002
        const val REQUEST_BIND_WIDGET = 1003
    }

    lateinit var appWidgetHost: AppWidgetHost
        private set
    lateinit var appWidgetManager: AppWidgetManager
        private set

    val unlockTick = mutableLongStateOf(0L)
    private var pendingWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    private val unlockReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_USER_PRESENT) {
                unlockTick.longValue = System.currentTimeMillis()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        appWidgetManager = AppWidgetManager.getInstance(this)
        appWidgetHost = AppWidgetHost(this, APPWIDGET_HOST_ID)

        setContent {
            LauncherScreen(
                activity = this,
                unlockTick = unlockTick.longValue
            )
        }

        registerReceiver(unlockReceiver, IntentFilter(Intent.ACTION_USER_PRESENT))
    }

    override fun onStart() {
        super.onStart()
        try { appWidgetHost.startListening() } catch (_: Exception) {}
    }

    override fun onStop() {
        super.onStop()
        try { appWidgetHost.stopListening() } catch (_: Exception) {}
    }

    override fun onDestroy() {
        super.onDestroy()
        try { unregisterReceiver(unlockReceiver) } catch (_: Exception) {}
    }

    fun launchApp(packageName: String, componentName: String?, sourceBounds: android.graphics.Rect? = null) {
        try {
            val intent = if (componentName != null) {
                Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    component = ComponentName.unflattenFromString(componentName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            } else {
                packageManager.getLaunchIntentForPackage(packageName)
            }
            if (intent != null) {
                val opts = sourceBounds?.let {
                    try {
                        android.app.ActivityOptions.makeScaleUpAnimation(window.decorView, it.left, it.top, it.width().coerceAtLeast(1), it.height().coerceAtLeast(1)).toBundle()
                    } catch (_: Exception) { null }
                }
                if (opts != null) startActivity(intent, opts) else startActivity(intent)
            }
        } catch (_: Exception) {
            Toast.makeText(this, "Unable to launch app", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchDialer() {
        try {
            startActivity(Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            Toast.makeText(this, "No dialer available", Toast.LENGTH_SHORT).show()
        }
    }

    fun startWidgetPick() {
        pendingWidgetId = appWidgetHost.allocateAppWidgetId()
        val pickIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId)
        }
        @Suppress("DEPRECATION")
        startActivityForResult(pickIntent, REQUEST_PICK_WIDGET)
    }

    @Deprecated("Activity result")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val widgetId = data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId)
            ?: pendingWidgetId
        when (requestCode) {
            REQUEST_PICK_WIDGET -> {
                if (resultCode == Activity.RESULT_OK) {
                    configureOrAddWidget(widgetId)
                } else {
                    if (pendingWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                        try { appWidgetHost.deleteAppWidgetId(pendingWidgetId) } catch (_: Exception) {}
                    }
                }
            }
            REQUEST_CREATE_WIDGET, REQUEST_BIND_WIDGET -> {
                if (resultCode == Activity.RESULT_OK) {
                    addWidgetToWorkspace(widgetId)
                } else {
                    try { appWidgetHost.deleteAppWidgetId(widgetId) } catch (_: Exception) {}
                }
            }
        }
    }

    private fun configureOrAddWidget(widgetId: Int) {
        val info = appWidgetManager.getAppWidgetInfo(widgetId) ?: return
        val canBind = appWidgetManager.bindAppWidgetIdIfAllowed(widgetId, info.provider)
        if (!canBind) {
            val bindIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider)
            }
            @Suppress("DEPRECATION")
            startActivityForResult(bindIntent, REQUEST_BIND_WIDGET)
            return
        }
        if (info.configure != null) {
            try {
                appWidgetHost.startAppWidgetConfigureActivityForResult(this, widgetId, 0, REQUEST_CREATE_WIDGET, null)
                return
            } catch (_: Exception) { /* fall through */ }
        }
        addWidgetToWorkspace(widgetId)
    }

    private fun addWidgetToWorkspace(widgetId: Int) {
        val info = appWidgetManager.getAppWidgetInfo(widgetId) ?: return
        val app = application as AiSenseLauncherApp
        val db = app.database
        val item = WorkspaceItemEntity(
            id = UUID.randomUUID().toString(),
            page = 3, // center hub
            type = "widget",
            title = info.loadLabel(packageManager),
            packageName = info.provider.packageName,
            componentName = info.provider.flattenToString(),
            appWidgetId = widgetId,
            cellX = 0,
            cellY = 2,
            spanX = minOf(4, ((info.minWidth / 80).coerceAtLeast(2))),
            spanY = minOf(3, ((info.minHeight / 80).coerceAtLeast(1)))
        )
        CoroutineScope(Dispatchers.IO).launch {
            db.workspaceDao().upsert(item)
        }
        Toast.makeText(this, "Widget added to center screen", Toast.LENGTH_SHORT).show()
    }
}

