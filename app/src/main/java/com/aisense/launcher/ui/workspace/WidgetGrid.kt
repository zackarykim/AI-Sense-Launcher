package com.aisense.launcher.ui.workspace

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.aisense.launcher.data.persistence.LauncherSettings
import com.aisense.launcher.data.persistence.WorkspaceItemEntity
import com.aisense.launcher.data.weather.WeatherState
import kotlinx.coroutines.withTimeoutOrNull
import com.aisense.launcher.ui.clock.SenseFlipClock
import com.aisense.launcher.ui.icons.SenseIconPlate
import com.aisense.launcher.ui.theme.SenseColors
import com.aisense.launcher.ui.widgets.SenseAnalogPhotoStackWidget
import com.aisense.launcher.ui.widgets.SenseFriendStreamWidget
import com.aisense.launcher.ui.widgets.SenseHeadlinesWidget
import com.aisense.launcher.ui.widgets.SenseMusicControllerWidget
import com.aisense.launcher.ui.widgets.SensePeopleWidget
import com.aisense.launcher.ui.widgets.SenseQuickSettingsWidget
import kotlin.math.roundToInt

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
    onLaunchApp: (String, String?, android.graphics.Rect?) -> Unit,
    onRemoveItem: (WorkspaceItemEntity) -> Unit,
    onWeatherTap: () -> Unit,
    onTemperatureTap: () -> Unit = {},
    onCityTap: () -> Unit = {},
    onFolderOpen: (WorkspaceItemEntity) -> Unit = {},
    onLongPressEmpty: () -> Unit,
    onPinchIn: () -> Unit,
    onMoveItem: ((WorkspaceItemEntity, Int, Int) -> Unit)? = null,
    onStartHomeIconDrag: ((WorkspaceItemEntity, Offset) -> Unit)? = null,
    onHomeDrag: ((Offset) -> Unit)? = null,
    onHomeDragEnd: (() -> Unit)? = null,
    onHomeDragCancel: (() -> Unit)? = null,
    onAppWidgetLongPress: ((WorkspaceItemEntity) -> Unit)? = null,
    forceDragItemId: String? = null,
    onForceDragConsumed: () -> Unit = {},
    resizeItemId: String? = null,
    onResizeSpanY: ((WorkspaceItemEntity, Int) -> Unit)? = null,
    draggingItemId: String? = null,
    dragTargetCell: Pair<Int, Int>? = null,
    modifier: Modifier = Modifier
) {
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragDy by remember { mutableFloatStateOf(0f) }
    var pageBounds by remember { mutableStateOf(androidx.compose.ui.geometry.Rect.Zero) }
    val density = LocalDensity.current

    Box(
        modifier = modifier
            .onGloballyPositioned { pageBounds = it.boundsInRoot() }
            // Two-finger pinch only: never consume single-finger drags so HorizontalPager can swipe.
            .pointerInput(page) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    var cumulativeScale = 1f
                    var pinchTriggered = false
                    do {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.filter { it.pressed }
                        if (pressed.size >= 2) {
                            // calculate zoom from the two primary pointers
                            val p1 = pressed[0]
                            val p2 = pressed[1]
                            val prevDx = (p1.previousPosition.x - p2.previousPosition.x)
                            val prevDy = (p1.previousPosition.y - p2.previousPosition.y)
                            val dx = (p1.position.x - p2.position.x)
                            val dy = (p1.position.y - p2.position.y)
                            val prevDist = kotlin.math.sqrt(prevDx * prevDx + prevDy * prevDy)
                            val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                            if (prevDist > 10f && dist > 10f) {
                                val zoom = dist / prevDist
                                cumulativeScale *= zoom
                                if (!pinchTriggered && cumulativeScale < 0.85f) {
                                    pinchTriggered = true
                                    onPinchIn()
                                }
                                // consume only for multi-finger pinch
                                pressed.forEach { if (it.positionChange() != Offset.Zero) it.consume() }
                            }
                        }
                        // when only 1 finger is down: do nothing, never consume
                    } while (event.changes.any { it.pressed })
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
        Column(modifier = Modifier.fillMaxSize()) {
            val sorted = items.sortedWith(compareBy({ it.cellY }, { it.cellX }))
            sorted.forEachIndexed { index, item ->
                val cellUnitDp = 100.dp
                val heightDp = when {
                    item.type == "sense_widget" && item.senseWidgetType == "clock_weather" -> 210.dp
                    item.type == "sense_widget" && item.senseWidgetType == "headlines" -> 210.dp
                    item.type == "sense_widget" && item.senseWidgetType == "music_controller" -> 90.dp
                    item.type == "sense_widget" && item.senseWidgetType == "photo_stack" && item.spanY >= 3 -> 280.dp
                    item.type == "sense_widget" && item.senseWidgetType == "photo_stack" -> 180.dp
                    item.type == "widget" -> (cellUnitDp.value * item.spanY.coerceAtLeast(1)).dp
                    item.spanY == 1 && item.type == "sense_widget" -> 90.dp
                    else -> 96.dp
                }
                val isDragging = draggingId == item.id || draggingItemId == item.id
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(heightDp)
                        .offset { if (draggingId == item.id) IntOffset(0, dragDy.roundToInt()) else IntOffset.Zero }
                        .graphicsLayer { if (isDragging) { alpha = 0f } }
                        .padding(4.dp)
                        .then(if (resizeItemId == item.id && item.type == "widget") Modifier.border(2.dp, SenseColors.SenseGreen, RoundedCornerShape(10.dp)) else Modifier)
                        .pointerInput(item.id, sorted.size, forceDragItemId, resizeItemId) {
                            val slopPx = 10.dp.toPx()
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                if (resizeItemId == item.id) return@awaitEachGesture
                                val startPos = down.position
                                // explicit 350ms long-press with <10dp movement slop guard
                                val cancelled = withTimeoutOrNull(350L) {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull() ?: return@withTimeoutOrNull true
                                        if (!change.pressed) return@withTimeoutOrNull true
                                        if ((change.position - startPos).getDistance() >= slopPx) return@withTimeoutOrNull true
                                    }
                                    @Suppress("UNREACHABLE_CODE")
                                    true
                                }
                                if (cancelled != null) return@awaitEachGesture

                                // 350ms elapsed with pointer still down and within 10dp slop
                                if (item.type == "widget" && onAppWidgetLongPress != null && forceDragItemId != item.id) {
                                    onAppWidgetLongPress(item)
                                    return@awaitEachGesture
                                }
                                if (forceDragItemId == item.id) onForceDragConsumed()
                                draggingId = item.id
                                dragDy = 0f
                                onStartHomeIconDrag?.invoke(item, Offset(pageBounds.left + startPos.x, pageBounds.top + startPos.y))

                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull() ?: break
                                    if (!change.pressed) {
                                        val dragged = sorted.find { it.id == draggingId }
                                        if (onStartHomeIconDrag != null) {
                                            onHomeDragEnd?.invoke()
                                        } else if (dragged != null && onMoveItem != null) {
                                            val threshold = 80f
                                            when {
                                                dragDy < -threshold && index > 0 -> {
                                                    val target = sorted[index - 1]
                                                    onMoveItem(dragged, target.page, target.cellY)
                                                    onMoveItem(target, dragged.page, dragged.cellY)
                                                }
                                                dragDy > threshold && index < sorted.lastIndex -> {
                                                    val target = sorted[index + 1]
                                                    onMoveItem(dragged, target.page, target.cellY)
                                                    onMoveItem(target, dragged.page, dragged.cellY)
                                                }
                                            }
                                        }
                                        draggingId = null
                                        dragDy = 0f
                                        break
                                    }
                                    val dragAmount = change.position - change.previousPosition
                                    change.consume()
                                    dragDy += dragAmount.y
                                    if (onStartHomeIconDrag != null) {
                                        val rootPos = pageBounds.topLeft + change.position
                                        onHomeDrag?.invoke(rootPos)
                                    }
                                }
                            }
                        }
                ) {
                    when (item.type) {
                        "sense_widget" -> SenseWidgetHost(item, weather, unlockTick, clockRollback, onWeatherTap, onTemperatureTap, onCityTap) { onRemoveItem(item) }
                        "widget" -> AppWidgetHostView(item, appWidgetHost, appWidgetManager) { onRemoveItem(item) }
                        "folder" -> FolderShortcut(item, settings.iconFrames, onClick = { onFolderOpen(item) }, onLongClick = { /* drag handled by outer */ })
                        "app" -> AppShortcut(item, settings.iconSquircle, settings.iconFrames, { bounds -> onLaunchApp(item.packageName ?: "", item.componentName, bounds) }) { onRemoveItem(item) }
                    }
                    if (resizeItemId == item.id && item.type == "widget") {
                        // Visible resize frame (vertical-list layout: height/spanY is real; spanX not spatially applied)
                        Box(Modifier.matchParentSize().border(2.dp, SenseColors.SenseGreen, RoundedCornerShape(10.dp)))
                        // corner handles
                        Box(Modifier.align(Alignment.TopStart).padding(2.dp).size(14.dp).background(SenseColors.SenseGreen, RoundedCornerShape(2.dp)))
                        Box(Modifier.align(Alignment.TopEnd).padding(2.dp).size(14.dp).background(SenseColors.SenseGreen, RoundedCornerShape(2.dp)))
                        Box(Modifier.align(Alignment.BottomStart).padding(2.dp).size(14.dp).background(SenseColors.SenseGreen, RoundedCornerShape(2.dp)))
                        Box(
                            Modifier
                                .align(Alignment.BottomEnd)
                                .padding(2.dp)
                                .size(28.dp)
                                .background(SenseColors.SenseGreen, RoundedCornerShape(4.dp))
                                .pointerInput(item.id, item.spanY) {
                                    var acc = 0f
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        acc += dragAmount.y
                                        val step = 100.dp.toPx()
                                        val deltaRows = (acc / step).toInt()
                                        if (deltaRows != 0) {
                                            val next = (item.spanY + deltaRows).coerceIn(1, 6)
                                            if (next != item.spanY) {
                                                onResizeSpanY?.invoke(item, next)
                                                acc -= deltaRows * step
                                            } else {
                                                acc = 0f
                                            }
                                        }
                                    }
                                }
                        )
                        Box(
                            Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 4.dp)
                                .background(Color(0xAA000000), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text("Resize: height ${item.spanY} row(s)", color = Color.White, fontSize = 10.sp)
                        }
                    }
                }
            }

            if (items.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Long-press to personalize\nPinch to Leap view", color = Color(0x88FFFFFF), fontSize = 14.sp, textAlign = TextAlign.Center)
                }
            }
        }

        // Drop target highlight overlay for drawer drag / home icon drag
        if (dragTargetCell != null) {
            val (cols, rows) = settings.gridCols to settings.gridRows
            val cellW = (pageBounds.width / cols.coerceAtLeast(1)).takeIf { it > 0f } ?: 0f
            val topPad = with(density) { (WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 8.dp).toPx() }
            val gridH = (pageBounds.height - topPad - with(density) { 120.dp.toPx() }).coerceAtLeast(1f)
            val cellH = gridH / rows.coerceAtLeast(1)
            val (c, r) = dragTargetCell
            val left = with(density) { 8.dp.toPx() } + c * cellW
            val top = topPad + r * cellH
            Box(
                Modifier
                    .offset { IntOffset(left.roundToInt(), top.roundToInt()) }
                    .size(
                        width = with(density) { cellW.toDp() },
                        height = with(density) { cellH.toDp() }
                    )
                    .padding(6.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x338BC34A))
                    .border(2.dp, SenseColors.SenseGreen, RoundedCornerShape(10.dp))
            )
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
    onTemperatureTap: () -> Unit,
    onCityTap: () -> Unit,
    onRemove: () -> Unit
) {
    when (item.senseWidgetType) {
        "clock_weather" -> SenseFlipClock(
            weather = weather,
            unlockTick = unlockTick,
            clockRollback = clockRollback,
            onWeatherIconClick = onWeatherTap,
            onTemperatureClick = onTemperatureTap,
            onCityClick = onCityTap,
            modifier = Modifier.fillMaxWidth()
        )
        "headlines" -> SenseHeadlinesWidget(
            weather = weather,
            unlockTick = unlockTick,
            clockRollback = clockRollback,
            onWeatherIconClick = onWeatherTap,
            onTemperatureClick = onTemperatureTap,
            onCityClick = onCityTap,
            modifier = Modifier.fillMaxWidth()
        )
        "photo_stack" -> SenseAnalogPhotoStackWidget(modifier = Modifier.fillMaxSize())
        "music_controller" -> SenseMusicControllerWidget(modifier = Modifier.fillMaxSize())
        "quick_settings" -> SenseQuickSettingsWidget(modifier = Modifier.fillMaxSize())
        "people" -> SensePeopleWidget(modifier = Modifier.fillMaxSize())
        "friend_stream" -> SenseFriendStreamWidget(modifier = Modifier.fillMaxSize())
        else -> Box(Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp)).background(Color(0x66000000)), contentAlignment = Alignment.Center) { Text("Unknown widget", color = Color.White) }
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
            Text("Widget unavailable (remove and re-add)", color = Color.White, fontSize = 12.sp)
        }
        return
    }
    val density = LocalDensity.current
    val widthDp = (item.spanX.coerceAtLeast(1) * 100)
    val heightDp = (item.spanY.coerceAtLeast(1) * 100)
    AndroidView(
        factory = { ctx ->
            val hostView = appWidgetHost.createView(ctx, widgetId, info)
            hostView.setAppWidget(widgetId, info)
            hostView.layoutParams = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            hostView
        },
        update = { hostView ->
            try {
                @Suppress("DEPRECATION")
                hostView.updateAppWidgetSize(null, widthDp, heightDp, widthDp, heightDp)
            } catch (_: Exception) {}
            hostView.requestLayout()
        },
        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppShortcut(
    item: WorkspaceItemEntity,
    iconSquircle: Boolean,
    showIconFrames: Boolean,
    onClick: (android.graphics.Rect?) -> Unit,
    onLongClick: () -> Unit
) {
    val context = LocalContext.current
    val pm = context.packageManager
    var iconBounds by remember { mutableStateOf<android.graphics.Rect?>(null) }
    val icon = remember(item.componentName, item.packageName) {
        try {
            if (item.componentName != null) {
                val cn = android.content.ComponentName.unflattenFromString(item.componentName)
                if (cn != null) pm.getActivityIcon(cn) else pm.getApplicationIcon(item.packageName ?: "")
            } else pm.getApplicationIcon(item.packageName ?: "")
        } catch (_: Exception) { null }
    }
    Column(
        modifier = Modifier
            .width(84.dp)
            .onGloballyPositioned { coords ->
                val pos = coords.boundsInRoot()
                iconBounds = android.graphics.Rect(pos.left.toInt(), pos.top.toInt(), pos.right.toInt(), pos.bottom.toInt())
            }
            .combinedClickable(onClick = { onClick(iconBounds) }, onLongClick = onLongClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SenseIconPlate(
            framed = showIconFrames,
            size = 56.dp,
            shape = if (iconSquircle) RoundedCornerShape(14.dp) else RoundedCornerShape(10.dp)
        ) {
            if (icon != null) {
                AndroidView(factory = { ctx -> android.widget.ImageView(ctx).apply { setImageDrawable(icon); scaleType = android.widget.ImageView.ScaleType.FIT_CENTER } }, modifier = Modifier.size(44.dp))
            } else {
                Text("?", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(item.title, color = Color.White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
            style = androidx.compose.ui.text.TextStyle(shadow = androidx.compose.ui.graphics.Shadow(Color.Black, Offset(1f, 1f), 3f)))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FolderShortcut(
    item: WorkspaceItemEntity,
    showIconFrames: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val context = LocalContext.current
    val pm = context.packageManager
    val members = remember(item.componentName) { com.aisense.launcher.data.model.decodeFolderMembers(item.componentName) }
    val icons = remember(members) {
        members.take(4).map { m ->
            try {
                val cn = android.content.ComponentName.unflattenFromString(m.componentName)
                if (cn != null) pm.getActivityIcon(cn) else pm.getApplicationIcon(m.packageName)
            } catch (_: Exception) { null }
        }
    }
    Column(
        modifier = Modifier.width(84.dp).combinedClickable(onClick = onClick, onLongClick = onLongClick).padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SenseIconPlate(
            framed = showIconFrames,
            size = 56.dp,
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                for (row in 0..1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        for (col in 0..1) {
                            val idx = row * 2 + col
                            val icon = icons.getOrNull(idx)
                            Box(Modifier.size(18.dp).clip(RoundedCornerShape(5.dp)).background(Color(0x33FFFFFF)), contentAlignment = Alignment.Center) {
                                if (icon != null) {
                                    AndroidView(
                                        factory = { ctx -> android.widget.ImageView(ctx).apply { setImageDrawable(icon); scaleType = android.widget.ImageView.ScaleType.FIT_CENTER } },
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(item.title.ifBlank { "Folder" }, color = Color.White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
            style = androidx.compose.ui.text.TextStyle(shadow = androidx.compose.ui.graphics.Shadow(Color.Black, Offset(1f, 1f), 3f)))
    }
}
