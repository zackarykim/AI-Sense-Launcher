package com.htc.launcher.ui.workspace

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.htc.launcher.data.persistence.LauncherSettings
import com.htc.launcher.data.persistence.WorkspaceItemEntity
import com.htc.launcher.data.weather.WeatherState
import com.htc.launcher.ui.theme.SenseColors
import kotlin.math.roundToInt

@Composable
fun LeapWorkspace(
    currentPage: Int,
    workspaceItems: List<WorkspaceItemEntity>,
    settings: LauncherSettings,
    weather: WeatherState,
    onSelectPage: (Int) -> Unit,
    onSwapPages: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    // 7 pages laid out as 3-1-3 (top row 3, middle 1, bottom 3) with center being page 3
    // active page gets lime-green highlight
    var draggingPage by remember { mutableStateOf<Int?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    val pageBounds = remember { mutableStateMapOf<Int, androidx.compose.ui.geometry.Rect>() }
    var rootPos by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC0A0C10))
            .statusBarsPadding()
            .navigationBarsPadding()
            .onGloballyPositioned { rootPos = it.positionInRoot() }
            .clickable(onClick = onDismiss)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "LEAP VIEW",
                color = Color(0xCCFFFFFF),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            val rows = listOf(listOf(0, 1, 2), listOf(3), listOf(4, 5, 6))
            rows.forEach { rowPages ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rowPages.forEach { page ->
                        val isActive = page == currentPage
                        val isDragging = draggingPage == page
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(0.92f)
                                .offset {
                                    if (isDragging) IntOffset(dragOffset.x.roundToInt(), dragOffset.y.roundToInt()) else IntOffset.Zero
                                }
                                .onGloballyPositioned { coords ->
                                    val pos = coords.positionInRoot() - rootPos
                                    pageBounds[page] = androidx.compose.ui.geometry.Rect(
                                        pos.x, pos.y, pos.x + coords.size.width, pos.y + coords.size.height
                                    )
                                }
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF3A3E45), Color(0xFF1E2127))
                                    )
                                )
                                .border(
                                    width = if (isActive) 3.dp else 1.dp,
                                    color = if (isActive) SenseColors.HtcGreen else Color(0x55FFFFFF),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .pointerInput(page) {
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = { draggingPage = page; dragOffset = Offset.Zero },
                                        onDragEnd = {
                                            val dragged = draggingPage
                                            if (dragged != null) {
                                                val bounds = pageBounds[dragged]
                                                if (bounds != null) {
                                                    val center = androidx.compose.ui.geometry.Offset(
                                                        bounds.center.x + dragOffset.x,
                                                        bounds.center.y + dragOffset.y
                                                    )
                                                    val target = pageBounds.entries.firstOrNull { (k, r) -> k != dragged && r.contains(center) }?.key
                                                    if (target != null) onSwapPages(dragged, target)
                                                }
                                            }
                                            draggingPage = null
                                            dragOffset = Offset.Zero
                                        },
                                        onDragCancel = { draggingPage = null; dragOffset = Offset.Zero },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            dragOffset += dragAmount
                                        }
                                    )
                                }
                                .clickable {
                                    if (draggingPage == null) onSelectPage(page)
                                }
                                .padding(6.dp)
                        ) {
                            MiniPagePreview(
                                page = page,
                                isActive = isActive,
                                items = workspaceItems.filter { it.page == page },
                                weatherCity = weather.city,
                                weatherTemp = if (weather.isLoaded) "${weather.tempF}°" else "--°"
                            )
                        }
                    }
                }
            }

            Text(
                "Tap a screen to open • Long-press and drag to swap",
                color = Color(0x99FFFFFF),
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 8.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun MiniPagePreview(
    page: Int,
    isActive: Boolean,
    items: List<WorkspaceItemEntity>,
    weatherCity: String,
    weatherTemp: String
) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                "Screen ${page + 1}",
                color = if (isActive) SenseColors.HtcGreen else Color(0xCCFFFFFF),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            if (isActive) Text("●", color = SenseColors.HtcGreen, fontSize = 10.sp)
        }
        Spacer(Modifier.height(4.dp))
        // Simplified mini layout
        val sorted = items.sortedBy { it.cellY * 10 + it.cellX }.take(4)
        if (sorted.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Empty", color = Color(0x55FFFFFF), fontSize = 10.sp)
            }
        } else {
            sorted.forEach { item ->
                val label = when {
                    item.type == "sense_widget" && item.senseWidgetType == "clock_weather" -> "🕒 $weatherCity $weatherTemp"
                    item.type == "sense_widget" && item.senseWidgetType == "quick_settings" -> "⚙ Quick Settings"
                    item.type == "sense_widget" && item.senseWidgetType == "people" -> "👤 People"
                    item.type == "sense_widget" && item.senseWidgetType == "friend_stream" -> "💬 Friend Stream"
                    item.type == "widget" -> "▣ ${item.title.ifBlank { "Widget" }}"
                    else -> "• ${item.title.ifBlank { item.packageName ?: "App" }}"
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0x22FFFFFF))
                        .padding(horizontal = 4.dp, vertical = 3.dp)
                ) {
                    Text(label, color = Color(0xEEDDDDDD), fontSize = 8.sp, maxLines = 1)
                }
            }
        }
    }
}
