package com.aisense.launcher.ui.workspace

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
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
import com.aisense.launcher.ui.icons.AppIconCache
import com.aisense.launcher.ui.icons.SenseIconPlate
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.aisense.launcher.ui.theme.SenseColors
import com.aisense.launcher.ui.widgets.SenseAnalogPhotoStackWidget
import com.aisense.launcher.ui.widgets.SenseBookmarksWidget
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
    badgeCounts: Map<String, Int> = emptyMap(),
    onLaunchApp: (String, String?, android.graphics.Rect?) -> Unit,
    onLaunchShortcut: (WorkspaceItemEntity) -> Unit = {},
    onRemoveItem: (WorkspaceItemEntity) -> Unit,
    onWeatherTap: () -> Unit,
    onTemperatureTap: () -> Unit = {},
    onCityTap: () -> Unit = {},
    onRefreshWeather: () -> Unit = {},
    weatherRefreshing: Boolean = false,
    onFolderOpen: (WorkspaceItemEntity) -> Unit = {},
    onLongPressEmpty: () -> Unit,
    onOpenAddPersonalize: () -> Unit = onLongPressEmpty,
    onPinchIn: () -> Unit,
    onMoveItem: ((WorkspaceItemEntity, Int, Int) -> Unit)? = null,
    onMoveItem2D: ((WorkspaceItemEntity, Int, Int, Int) -> Unit)? = null,
    onStartHomeIconDrag: ((WorkspaceItemEntity, Offset) -> Unit)? = null,
    onHomeDrag: ((Offset) -> Unit)? = null,
    onHomeDragEnd: (() -> Unit)? = null,
    onHomeDragCancel: (() -> Unit)? = null,
    onHomeLongPressTap: ((WorkspaceItemEntity) -> Unit)? = null,
    onAppWidgetLongPress: ((WorkspaceItemEntity) -> Unit)? = null,
    forceDragItemId: String? = null,
    onForceDragConsumed: () -> Unit = {},
    resizeItemId: String? = null,
    onResizeSpanY: ((WorkspaceItemEntity, Int) -> Unit)? = null,
    onResizeSpan: ((WorkspaceItemEntity, Int, Int) -> Unit)? = null,
    draggingItemId: String? = null,
    dragTargetCell: Pair<Int, Int>? = null,
    homeLocked: Boolean = false,
    onBlockedEdit: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragDx by remember { mutableFloatStateOf(0f) }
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
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val cols = settings.gridCols.coerceAtLeast(1)
            val rows = settings.gridRows.coerceAtLeast(1)
            val cellW = maxWidth / cols
            val cellH = maxHeight / rows
            val cellWPx = with(density) { cellW.toPx() }
            val cellHPx = with(density) { cellH.toPx() }

            items.forEach { item ->
                key(item.id) {
                val spanX = item.spanX.coerceAtLeast(1)
                val spanY = item.spanY.coerceAtLeast(1)
                val maxX = (cols - spanX).coerceAtLeast(0)
                val maxY = (rows - spanY).coerceAtLeast(0)
                val cellX = item.cellX.coerceIn(0, maxX)
                val cellY = item.cellY.coerceIn(0, maxY)
                val isDragging = draggingId == item.id || draggingItemId == item.id
                val xDp = cellW * cellX
                val yDp = cellH * cellY
                val wDp = cellW * spanX
                val hDp = cellH * spanY

                var itemRootTopLeft by remember(item.id) { mutableStateOf(Offset.Zero) }
                Box(
                    modifier = Modifier
                        .offset(x = xDp, y = yDp)
                        .size(width = wDp, height = hDp)
                        .offset { if (draggingId == item.id) IntOffset(dragDx.roundToInt(), dragDy.roundToInt()) else IntOffset.Zero }
                        .graphicsLayer { if (isDragging) { alpha = 0f } }
                        .padding(4.dp)
                        .then(if (resizeItemId == item.id && (item.type == "widget" || item.type == "sense_widget")) Modifier.border(2.dp, SenseColors.SenseGreen, RoundedCornerShape(10.dp)) else Modifier)
                        .onGloballyPositioned { itemRootTopLeft = it.boundsInRoot().topLeft }
                        .pointerInput(item.id, item.cellX, item.cellY, item.spanX, item.spanY, forceDragItemId, resizeItemId, cols, rows) {
                            if (resizeItemId == item.id) return@pointerInput
                            val dragDeadZonePx = with(density) { 8.dp.toPx() }
                            var dragStarted = false
                            var dragEngaged = false
                            var dragEnded = false
                            var dragStartRoot = Offset.Zero
                            var pendingAccumDx = 0f
                            var pendingAccumDy = 0f
                            detectDragGesturesAfterLongPress(
                                onDragStart = { offset ->
                                    if (homeLocked) {
                                        onBlockedEdit?.invoke()
                                        return@detectDragGesturesAfterLongPress
                                    }
                                    if ((item.type == "widget" || item.type == "sense_widget") && onAppWidgetLongPress != null && forceDragItemId != item.id) {
                                        onAppWidgetLongPress(item)
                                        return@detectDragGesturesAfterLongPress
                                    }
                                    if (forceDragItemId == item.id) onForceDragConsumed()
                                    // Defer visual drag until movement exceeds dead-zone to avoid jitter.
                                    dragStarted = true
                                    dragEngaged = false
                                    dragEnded = false
                                    dragDx = 0f
                                    dragDy = 0f
                                    pendingAccumDx = 0f
                                    pendingAccumDy = 0f
                                    dragStartRoot = itemRootTopLeft + offset
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    if (!dragStarted) return@detectDragGesturesAfterLongPress
                                    if (!dragEngaged) {
                                        pendingAccumDx += dragAmount.x
                                        pendingAccumDy += dragAmount.y
                                        val dist = kotlin.math.sqrt(pendingAccumDx * pendingAccumDx + pendingAccumDy * pendingAccumDy)
                                        if (dist < dragDeadZonePx) return@detectDragGesturesAfterLongPress
                                        // Threshold crossed: engage visuals now.
                                        draggingId = item.id
                                        dragEngaged = true
                                        dragDx = pendingAccumDx
                                        dragDy = pendingAccumDy
                                        onStartHomeIconDrag?.invoke(item, dragStartRoot)
                                        if (onStartHomeIconDrag != null) {
                                            onHomeDrag?.invoke(dragStartRoot + Offset(dragDx, dragDy))
                                        }
                                    } else {
                                        dragDx += dragAmount.x
                                        dragDy += dragAmount.y
                                        if (onStartHomeIconDrag != null) {
                                            val rootPos = dragStartRoot + Offset(dragDx, dragDy)
                                            onHomeDrag?.invoke(rootPos)
                                        }
                                    }
                                },
                                onDragEnd = {
                                    val dragged = items.find { it.id == draggingId }
                                    if (dragStarted && dragEngaged && onStartHomeIconDrag != null) {
                                        onHomeDragEnd?.invoke()
                                        dragEnded = true
                                    } else if (dragStarted && dragEngaged && dragged != null && (onMoveItem2D != null || onMoveItem != null)) {
                                        val targetCol = (dragged.cellX + (dragDx / cellWPx).roundToInt()).coerceIn(0, (cols - dragged.spanX.coerceAtLeast(1)).coerceAtLeast(0))
                                        val targetRow = (dragged.cellY + (dragDy / cellHPx).roundToInt()).coerceIn(0, (rows - dragged.spanY.coerceAtLeast(1)).coerceAtLeast(0))
                                        if (targetCol != dragged.cellX || targetRow != dragged.cellY) {
                                            val collision = items.any { other ->
                                                if (other.id == dragged.id || other.page != dragged.page) return@any false
                                                val r1 = targetCol until (targetCol + dragged.spanX.coerceAtLeast(1))
                                                val q1 = targetRow until (targetRow + dragged.spanY.coerceAtLeast(1))
                                                val r2 = other.cellX until (other.cellX + other.spanX.coerceAtLeast(1))
                                                val q2 = other.cellY until (other.cellY + other.spanY.coerceAtLeast(1))
                                                r1.any { it in r2 } && q1.any { it in q2 }
                                            }
                                            if (!collision) {
                                                if (onMoveItem2D != null) onMoveItem2D(dragged, dragged.page, targetCol, targetRow)
                                                else onMoveItem?.invoke(dragged, dragged.page, targetRow)
                                            }
                                        }
                                    }
                                    // If never engaged, treat as a stationary long-press tap (no drag visuals).
                                    if (dragStarted && !dragEngaged && !dragEnded) {
                                        onHomeLongPressTap?.invoke(item)
                                    }
                                    draggingId = null
                                    dragDx = 0f
                                    dragDy = 0f
                                    dragStarted = false
                                    dragEngaged = false
                                    pendingAccumDx = 0f
                                    pendingAccumDy = 0f
                                },
                                onDragCancel = {
                                    if (dragStarted && dragEngaged && !dragEnded && onStartHomeIconDrag != null) {
                                        onHomeDragCancel?.invoke()
                                    }
                                    draggingId = null
                                    dragDx = 0f
                                    dragDy = 0f
                                    dragStarted = false
                                    dragEngaged = false
                                    pendingAccumDx = 0f
                                    pendingAccumDy = 0f
                                }
                            )
                        }
                ) {
                    when (item.type) {
                        "sense_widget" -> SenseWidgetHost(item, weather, unlockTick, clockRollback, onWeatherTap, onTemperatureTap, onCityTap, onRefreshWeather, settings.tempUnit, weatherRefreshing) { onRemoveItem(item) }
                        "widget" -> AppWidgetHostView(item, appWidgetHost, appWidgetManager) { onRemoveItem(item) }
                        "folder" -> FolderShortcut(item, settings.iconFrames, settings.showIconLabels, onClick = { onFolderOpen(item) }, onLongClick = { /* drag handled by outer */ })
                        "shortcut" -> ShortcutIcon(item, settings.iconSquircle, settings.iconFrames, settings.showIconLabels, onClick = { onLaunchShortcut(item) }, onLongClick = {})
                        "app" -> {
                            val badgeCount = item.packageName?.let { badgeCounts[it] } ?: 0
                            AppShortcut(item, settings.iconSquircle, settings.iconFrames, settings.showIconLabels, badgeCount, { bounds -> onLaunchApp(item.packageName ?: "", item.componentName, bounds) }) { onRemoveItem(item) }
                        }
                    }
                    if (resizeItemId == item.id && (item.type == "widget" || item.type == "sense_widget")) {
                        Box(Modifier.matchParentSize().border(2.dp, SenseColors.SenseGreen, RoundedCornerShape(10.dp)))
                        Box(Modifier.align(Alignment.TopStart).padding(2.dp).size(14.dp).background(SenseColors.SenseGreen, RoundedCornerShape(2.dp)))
                        Box(Modifier.align(Alignment.TopEnd).padding(2.dp).size(14.dp).background(SenseColors.SenseGreen, RoundedCornerShape(2.dp)))
                        Box(Modifier.align(Alignment.BottomStart).padding(2.dp).size(14.dp).background(SenseColors.SenseGreen, RoundedCornerShape(2.dp)))
                        // bottom-end handle: drag to resize width+height
                        Box(
                            Modifier
                                .align(Alignment.BottomEnd)
                                .padding(2.dp)
                                .size(28.dp)
                                .background(SenseColors.SenseGreen, RoundedCornerShape(4.dp))
                                .pointerInput(item.id, item.spanX, item.spanY, cellWPx, cellHPx) {
                                    var accX = 0f
                                    var accY = 0f
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        accX += dragAmount.x
                                        accY += dragAmount.y
                                        val dCols = (accX / cellWPx).roundToInt()
                                        val dRows = (accY / cellHPx).roundToInt()
                                        if (dCols != 0 || dRows != 0) {
                                            val nextX = (item.spanX + dCols).coerceIn(1, (cols - item.cellX).coerceAtLeast(1))
                                            val nextY = (item.spanY + dRows).coerceIn(1, (rows - item.cellY).coerceAtLeast(1))
                                            if (nextX != item.spanX || nextY != item.spanY) {
                                                onResizeSpan?.invoke(item, nextX, nextY)
                                                if (dCols != 0) accX -= dCols * cellWPx
                                                if (dRows != 0) accY -= dRows * cellHPx
                                            } else {
                                                if (dCols != 0) accX = 0f
                                                if (dRows != 0) accY = 0f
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
                            Text("Resize ${item.spanX}x${item.spanY}", color = Color.White, fontSize = 10.sp)
                        }
                    }
                }
                }
            }

            if (items.isEmpty()) {
                // Pass-through overlay: only the card consumes touches.
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0x6622262B))
                            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(16.dp))
                            .clickable { onOpenAddPersonalize() }
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "This page is empty",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Tap + or long-press to add items",
                            color = Color(0xFFCDD5DD),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFF8FCB52), SenseColors.SenseGreenDark)))
                                .padding(horizontal = 16.dp, vertical = 9.dp)
                        ) {
                            Text("Add to home", color = Color(0xFF102000), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Drop target highlight overlay for drawer drag / home icon drag
            if (dragTargetCell != null) {
                val (c, r) = dragTargetCell
                val safeC = c.coerceIn(0, cols - 1)
                val safeR = r.coerceIn(0, rows - 1)
                Box(
                    Modifier
                        .offset(x = cellW * safeC, y = cellH * safeR)
                        .size(cellW, cellH)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x1A8BC34A))
                        .border(2.dp, Color(0xFFA6D84A), RoundedCornerShape(10.dp))
                ) {
                    // Inner inset glow for soft Sense green landing-zone feel
                    Box(
                        Modifier
                            .matchParentSize()
                            .padding(3.dp)
                            .border(1.dp, Color(0x55D7FF9A), RoundedCornerShape(7.dp))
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
    onTemperatureTap: () -> Unit,
    onCityTap: () -> Unit,
    onRefreshWeather: () -> Unit = {},
    tempUnit: String = "F",
    isRefreshing: Boolean = false,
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
            onRefresh = onRefreshWeather,
            tempUnit = tempUnit,
            isRefreshing = isRefreshing,
            modifier = Modifier.fillMaxWidth()
        )
        "analog_clock" -> com.aisense.launcher.ui.widgets.SenseAnalogClockWidget(modifier = Modifier.fillMaxSize())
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
        "agenda" -> com.aisense.launcher.ui.widgets.SenseAgendaWidget(modifier = Modifier.fillMaxSize())
        "search" -> com.aisense.launcher.ui.widgets.SenseSearchWidget(modifier = Modifier.fillMaxSize())
        "friend_stream" -> SenseFriendStreamWidget(modifier = Modifier.fillMaxSize())
        "bookmarks" -> SenseBookmarksWidget(modifier = Modifier.fillMaxSize())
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

@Composable
private fun ShortcutIcon(
    item: WorkspaceItemEntity,
    squircle: Boolean,
    showFrame: Boolean,
    showLabel: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize().defaultMinSize(minHeight = 64.dp)) {
        val shape = if (squircle) RoundedCornerShape(14.dp) else CircleShape
        SenseIconPlate(
            framed = showFrame,
            size = 56.dp,
            shape = shape,
            modifier = Modifier.clickable(onClick = onClick)
        ) {
            Text(item.title.take(1).ifBlank { "S" }, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }
        if (showLabel) {
            Spacer(Modifier.height(4.dp))
            Text(
                item.title,
                color = Color(0xFFFFFFFF),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = androidx.compose.ui.text.TextStyle(
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = Color(0xCC000000),
                        offset = Offset(1f, 1f),
                        blurRadius = 3f
                    )
                )
            )
        }
    }
}

@Composable
fun UnreadBadge(
    count: Int,
    modifier: Modifier = Modifier
) {
    if (count == 0) return
    val text = when {
        count < 0 -> ""
        count > 99 -> "99+"
        else -> count.toString()
    }
    val isDot = count < 0
    Box(
        modifier = modifier
            .then(if (isDot) Modifier.size(10.dp) else Modifier.defaultMinSize(minWidth = 18.dp, minHeight = 18.dp))
            .clip(RoundedCornerShape(9.dp))
            .background(Color(0xFFE53935))
            .border(1.dp, Color(0xCCFFFFFF), RoundedCornerShape(9.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (!isDot) {
            Text(
                text = text,
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 10.sp,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                maxLines = 1
            )
        }
    }
}

@Composable
fun AppShortcut(
    item: WorkspaceItemEntity,
    iconSquircle: Boolean,
    showIconFrames: Boolean,
    showLabel: Boolean,
    badgeCount: Int,
    onClick: (android.graphics.Rect?) -> Unit,
    onLongClick: () -> Unit
) {
    val context = LocalContext.current
    var iconBounds by remember { mutableStateOf<android.graphics.Rect?>(null) }
    val componentKey = remember(item.packageName, item.componentName) {
        val cn = item.componentName?.let { android.content.ComponentName.unflattenFromString(it) }
        val activityName = cn?.className ?: item.componentName.orEmpty()
        "${item.packageName.orEmpty()}/$activityName"
    }
    val iconBitmap by produceState<ImageBitmap?>(initialValue = AppIconCache.getCached(componentKey), key1 = componentKey) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { AppIconCache.getOrLoad(context, componentKey, item.packageName, item.componentName, 128) }
    }
    Column(
        modifier = Modifier
            .width(84.dp)
            .defaultMinSize(minHeight = 64.dp)
            .onGloballyPositioned { coords ->
                val pos = coords.boundsInRoot()
                iconBounds = android.graphics.Rect(pos.left.toInt(), pos.top.toInt(), pos.right.toInt(), pos.bottom.toInt())
            }
            .clickable(onClick = { onClick(iconBounds) })
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.TopEnd, modifier = Modifier.size(56.dp)) {
            SenseIconPlate(
                framed = showIconFrames,
                size = 56.dp,
                shape = if (iconSquircle) RoundedCornerShape(14.dp) else RoundedCornerShape(10.dp)
            ) {
                if (iconBitmap != null) {
                    Image(
                        bitmap = iconBitmap!!,
                        contentDescription = item.title,
                        modifier = Modifier.size(44.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Text("?", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            if (badgeCount != 0) {
                UnreadBadge(
                    count = badgeCount,
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-4).dp)
                )
            }
        }
        if (showLabel) {
            Spacer(Modifier.height(4.dp))
            Text(
                item.title,
                color = Color(0xFFFFFFFF),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = androidx.compose.ui.text.TextStyle(
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = Color(0xCC000000),
                        offset = Offset(1f, 1f),
                        blurRadius = 3f
                    )
                )
            )
        }
    }
}

@Composable
private fun FolderShortcut(
    item: WorkspaceItemEntity,
    showIconFrames: Boolean,
    showLabel: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val context = LocalContext.current
    val members = remember(item.componentName) { com.aisense.launcher.data.model.decodeFolderMembers(item.componentName) }
    val previewKeys = remember(members) {
        members.take(4).map { m ->
            val cn = android.content.ComponentName.unflattenFromString(m.componentName)
            val key = "${m.packageName}/${cn?.className ?: m.componentName}"
            Triple(key, m.packageName, m.componentName)
        }
    }
    val previewBitmaps by produceState<List<ImageBitmap?>>(initialValue = previewKeys.map { AppIconCache.getCached(it.first) }, key1 = previewKeys) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            previewKeys.map { (key, pkg, comp) -> AppIconCache.getOrLoad(context, key, pkg, comp, 96) }
        }
    }
    Column(
        modifier = Modifier
            .width(84.dp)
            .defaultMinSize(minHeight = 64.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SenseIconPlate(
            framed = showIconFrames,
            size = 56.dp,
            shape = RoundedCornerShape(14.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize().padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    for (row in 0..1) {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            for (col in 0..1) {
                                val idx = row * 2 + col
                                val bmp = previewBitmaps.getOrNull(idx)
                                val label = members.getOrNull(idx)?.title.orEmpty()
                                Box(
                                    Modifier
                                        .size(19.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(Color(0x2AFFFFFF))
                                        .border(0.5.dp, Color(0x33FFFFFF), RoundedCornerShape(5.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp,
                                            contentDescription = label,
                                            modifier = Modifier.size(16.dp),
                                            contentScale = ContentScale.Fit
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (showLabel) {
            Spacer(Modifier.height(4.dp))
            Text(
                item.title.ifBlank { "Folder" },
                color = Color(0xFFFFFFFF),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = androidx.compose.ui.text.TextStyle(
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = Color(0xCC000000),
                        offset = Offset(1f, 1f),
                        blurRadius = 3f
                    )
                )
            )
        }
    }
}
