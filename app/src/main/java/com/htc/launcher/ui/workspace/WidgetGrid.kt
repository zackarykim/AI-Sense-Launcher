package com.htc.launcher.ui.workspace

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.htc.launcher.data.persistence.LauncherSettings
import com.htc.launcher.data.persistence.WorkspaceItemEntity
import com.htc.launcher.data.weather.WeatherState
import com.htc.launcher.ui.clock.SenseFlipClock
import com.htc.launcher.ui.widgets.SenseFriendStreamWidget
import com.htc.launcher.ui.widgets.SensePeopleWidget
import com.htc.launcher.ui.widgets.SenseQuickSettingsWidget
import kotlin.math.abs

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WidgetGridPage(
    page: Int,
    items: List<WorkspaceItemEntity>,
    settings: LauncherSettings,
    weather: WeatherState,
    unlockTick: Long,
    clockRollback: Boolean,
    appWidgetHost: AppWidgetHost,
    appWidgetManager: AppWidgetManager,
    onLaunchApp: (String, String?) -> Unit,
    onRemoveItem: (WorkspaceItemEntity) -> Unit,
    onWeatherTap: () -> Unit,
    onLongPressEmpty: () -> Unit,
    onPinchIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    var cumulativeScale by remember { mutableFloatStateOf(1f) }

    Box(
        modifier = modifier
            .pointerInput(page) {
                detectTransformGestures { _, _, zoom, _ ->
                    cumulativeScale *= zoom
                    if (cumulativeScale < 0.85f) {
                        cumulativeScale = 1f
                        onPinchIn()
                    }
                    // reset slowly when fingers apart
                    if (zoom > 1.02f) cumulativeScale = 1f
                }
            }
            .combinedClickable(
                onClick = {},
                onLongClick = onLongPressEmpty,
                indication = null,
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
            )
            .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 8.dp, start = 8.dp, end = 8.dp, bottom = 120.dp)
    ) {
        // Grid layout: 4 columns x 5 rows
        val cols = settings.gridCols.coerceIn(4, 5)
        val rows = settings.gridRows.coerceIn(4, 6)

        Column(modifier = Modifier.fillMaxSize()) {
            // Render items by row bands
            val sorted = items.sortedBy { it.cellY * 10 + it.cellX }
            for (item in sorted) {
                val heightDp = when {
                    item.type == "sense_widget" && item.senseWidgetType == "clock_weather" -> 210.dp
                    item.spanY >= 2 -> 180.dp
                    item.spanY == 1 && item.type == "sense_widget" -> 90.dp
                    else -> 96.dp
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(heightDp)
                        .padding(4.dp)
                ) {
                    when (item.type) {
                        "sense_widget" -> SenseWidgetHost(
                            item = item,
                            weather = weather,
                            unlockTick = unlockTick,
                            clockRollback = clockRollback,
                            onWeatherTap = onWeatherTap,
                            onRemove = { onRemoveItem(item) }
                        )
                        "widget" -> AppWidgetHostView(
                            item = item,
                            appWidgetHost = appWidgetHost,
                            appWidgetManager = appWidgetManager,
                            onRemove = { onRemoveItem(item) }
                        )
                        "app" -> AppShortcut(
                            item = item,
                            iconSquircle = settings.iconSquircle,
                            onClick = { onLaunchApp(item.packageName ?: "", item.componentName) },
                            onLongClick = { onRemoveItem(item) }
                        )
                    }
                }
            }

            // Empty hint on center page if sparse
            if (items.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Long-press to personalize\nPinch to Leap view",
                        color = Color(0x88FFFFFF),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun SenseWidgetHost(
    item: WorkspaceItemEntity,
    weather: WeatherState,
    unlockTick: Long,
    clockRollback: Boolean,
    onWeatherTap: () -> Unit,
    onRemove: () -> Unit
) {
    when (item.senseWidgetType) {
        "clock_weather" -> SenseFlipClock(
            weather = weather,
            unlockTick = unlockTick,
            clockRollback = clockRollback,
            onWeatherClick = onWeatherTap,
            modifier = Modifier.fillMaxWidth()
        )
        "quick_settings" -> SenseQuickSettingsWidget(modifier = Modifier.fillMaxSize())
        "people" -> SensePeopleWidget(modifier = Modifier.fillMaxSize())
        "friend_stream" -> SenseFriendStreamWidget(modifier = Modifier.fillMaxSize())
        else -> Box(
            Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp)).background(Color(0x66000000)),
            contentAlignment = Alignment.Center
        ) { Text("Unknown widget", color = Color.White) }
    }
}

@Composable
private fun AppWidgetHostView(
    item: WorkspaceItemEntity,
    appWidgetHost: AppWidgetHost,
    appWidgetManager: AppWidgetManager,
    onRemove: () -> Unit
) {
    val widgetId = item.appWidgetId ?: return
    val info = remember(widgetId) { appWidgetManager.getAppWidgetInfo(widgetId) }
    if (info == null) {
        Box(Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp)).background(Color(0x66000000)), contentAlignment = Alignment.Center) {
            Text("Widget unavailable (long-press to remove)", color = Color.White, fontSize = 12.sp)
        }
        return
    }
    AndroidView(
        factory = { ctx ->
            val hostView = appWidgetHost.createView(ctx, widgetId, info)
            hostView.setAppWidget(widgetId, info)
            hostView.layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            hostView
        },
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(10.dp))
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppShortcut(
    item: WorkspaceItemEntity,
    iconSquircle: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val context = LocalContext.current
    val pm = context.packageManager
    val icon = remember(item.componentName, item.packageName) {
        try {
            if (item.componentName != null) {
                val cn = android.content.ComponentName.unflattenFromString(item.componentName)
                if (cn != null) pm.getActivityIcon(cn) else pm.getApplicationIcon(item.packageName ?: "")
            } else {
                pm.getApplicationIcon(item.packageName ?: "")
            }
        } catch (_: Exception) { null }
    }
    Column(
        modifier = Modifier
            .width(84.dp)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(if (iconSquircle) RoundedCornerShape(14.dp) else RoundedCornerShape(10.dp))
                .background(Color(0x33FFFFFF)),
            contentAlignment = Alignment.Center
        ) {
            if (icon != null) {
                AndroidView(
                    factory = { ctx ->
                        android.widget.ImageView(ctx).apply {
                            setImageDrawable(icon)
                            scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                        }
                    },
                    modifier = Modifier.size(52.dp)
                )
            } else {
                Text("?", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = item.title,
            color = Color.White,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            style = androidx.compose.ui.text.TextStyle(
                shadow = androidx.compose.ui.graphics.Shadow(Color.Black, Offset(1f, 1f), 3f)
            )
        )
    }
}
