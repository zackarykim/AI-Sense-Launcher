package com.aisense.launcher.ui.drawer

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.aisense.launcher.ui.theme.SenseColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

data class AppEntry(
    val label: String,
    val packageName: String,
    val componentName: String,
    val icon: Drawable?
)

suspend fun loadLaunchableApps(context: Context, hidden: Set<String>): List<AppEntry> = withContext(Dispatchers.IO) {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val activities = pm.queryIntentActivities(intent, 0)
    activities.mapNotNull { ri ->
        val cn = ComponentName(ri.activityInfo.packageName, ri.activityInfo.name).flattenToString()
        if (cn in hidden) return@mapNotNull null
        val label = ri.loadLabel(pm)?.toString() ?: ri.activityInfo.packageName
        val icon = try { ri.loadIcon(pm) } catch (_: Exception) { null }
        AppEntry(label, ri.activityInfo.packageName, cn, icon)
    }.sortedBy { it.label.lowercase() }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SenseAppDrawer(
    apps: List<AppEntry>,
    paginated: Boolean,
    showIconFrames: Boolean,
    onToggleLayout: () -> Unit,
    onAppClick: (AppEntry) -> Unit,
    onAppLongPress: (AppEntry) -> Unit,
    onAppDragStart: ((AppEntry, androidx.compose.ui.geometry.Offset) -> Unit)? = null,
    onAppDrag: ((androidx.compose.ui.geometry.Offset) -> Unit)? = null,
    onAppDragEnd: (() -> Unit)? = null,
    onAppDragCancel: (() -> Unit)? = null,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(apps, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) apps else apps.filter { it.label.lowercase().contains(q) }
    }
    val letters = remember(filtered) { filtered.map { it.label.firstOrNull()?.uppercaseChar()?.takeIf { c -> c.isLetter() } ?: '#' }.distinct() }
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()

    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val atTop by remember {
        derivedStateOf {
            gridState.firstVisibleItemIndex == 0 && gridState.firstVisibleItemScrollOffset == 0
        }
    }
    Box(
        modifier = modifier
            .offset { IntOffset(0, dragOffsetY.roundToInt()) }
            .background(Brush.verticalGradient(listOf(Color(0xF2111316), Color(0xF81A1D21), Color(0xFC111316))))
            .statusBarsPadding()
            .navigationBarsPadding()
            .pointerInput(atTop) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var totalDy = 0f
                    var totalDx = 0f
                    var decided = false
                    var closing = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break
                        if (!change.pressed) break
                        val delta = change.positionChange()
                        totalDx += delta.x
                        totalDy += delta.y
                        if (!decided && (kotlin.math.abs(totalDx) > 18f || kotlin.math.abs(totalDy) > 18f)) {
                            decided = true
                            closing = atTop && totalDy > 24f && kotlin.math.abs(totalDy) > kotlin.math.abs(totalDx) * 1.2f
                        }
                        if (closing) {
                            dragOffsetY = totalDy.coerceAtLeast(0f)
                            change.consume()
                        }
                    }
                    if (closing && totalDy > 140f) onClose() else dragOffsetY = 0f
                }
            }
    ) {
        Column(Modifier.fillMaxSize()) {
            // Header with search
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xFF3A3E44), Color(0xFF25282D), Color(0xFF1A1D21))))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("All Apps", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(10.dp))
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(Color(0x33FFFFFF)).padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    if (query.isEmpty()) Text("Search apps", color = Color(0xAAFFFFFF), fontSize = 13.sp)
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                        cursorBrush = SolidColor(SenseColors.SenseGreen),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.width(6.dp))
                TextButton(onClick = onToggleLayout) { Text(if (paginated) "List" else "Pages", color = SenseColors.SenseGreen) }
            }

            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (filtered.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(if (apps.isEmpty()) "Loading apps..." else "No apps found", color = Color(0xFFBBBBBB))
                    }
                } else if (paginated && query.isBlank()) {
                    val pageSize = 16
                    val pages = filtered.chunked(pageSize)
                    val pagerState = rememberPagerState(pageCount = { pages.size.coerceAtLeast(1) })
                    Column(Modifier.fillMaxSize()) {
                        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
                            val pageApps = pages.getOrNull(page).orEmpty()
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(4),
                                contentPadding = PaddingValues(12.dp, 12.dp, 28.dp, 24.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(pageApps, key = { it.componentName }) { entry -> DrawerAppIcon(entry, showIconFrames, onAppClick, onAppLongPress, onAppDragStart, onAppDrag, onAppDragEnd, onAppDragCancel) }
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.Center) {
                            repeat(pages.size) { i ->
                                val active = pagerState.currentPage == i
                                Box(Modifier.padding(3.dp).size(if (active) 8.dp else 6.dp).clip(RoundedCornerShape(50)).background(if (active) SenseColors.SenseGreen else Color(0x66FFFFFF)))
                            }
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        state = gridState,
                        contentPadding = PaddingValues(12.dp, 12.dp, 28.dp, 24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filtered, key = { it.componentName }) { entry -> DrawerAppIcon(entry, showIconFrames, onAppClick, onAppLongPress, onAppDragStart, onAppDrag, onAppDragEnd, onAppDragCancel) }
                    }
                }

                // A-Z fast scroll rail
                if (filtered.isNotEmpty()) {
                    val alpha = ('A'..'Z').map { it.toString() } + "#"
                    Column(
                        modifier = Modifier.align(Alignment.CenterEnd).padding(end = 2.dp, top = 8.dp, bottom = 8.dp).width(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        alpha.forEach { letter ->
                            Text(
                                text = letter,
                                color = if (letter.first() in letters.map { it.toString().first() }) SenseColors.SenseGreen else Color(0x99FFFFFF),
                                fontSize = 8.sp,
                                modifier = Modifier.clickable {
                                    val idx = filtered.indexOfFirst { e ->
                                        val c = e.label.firstOrNull()?.uppercaseChar() ?: '#'
                                        val key = if (c.isLetter()) c.toString() else "#"
                                        key == letter
                                    }
                                    if (idx >= 0) scope.launch { gridState.animateScrollToItem(idx) }
                                }
                            )
                        }
                    }
                }
            }

            // Bottom curved dock (seamless with home)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .background(Brush.verticalGradient(listOf(Color(0xFF3A3E44), Color(0xFF1A1D21))))
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.fillMaxWidth().height(1.dp).align(Alignment.TopCenter).background(Color(0x66FFFFFF)))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("^", color = SenseColors.SenseGreen, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Home", color = Color(0xFFEAEAEA), fontSize = 11.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAppIcon(
    entry: AppEntry,
    showIconFrames: Boolean,
    onClick: (AppEntry) -> Unit,
    onLongClick: (AppEntry) -> Unit,
    onDragStart: ((AppEntry, androidx.compose.ui.geometry.Offset) -> Unit)? = null,
    onDrag: ((androidx.compose.ui.geometry.Offset) -> Unit)? = null,
    onDragEnd: (() -> Unit)? = null,
    onDragCancel: (() -> Unit)? = null
) {
    var itemPos by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    Column(
        modifier = Modifier
            .onGloballyPositioned { itemPos = it.localToRoot(androidx.compose.ui.geometry.Offset.Zero) }
            .pointerInput(entry.componentName) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { offset ->
                        onLongClick(entry)
                        onDragStart?.invoke(entry, itemPos + offset)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        onDrag?.invoke(itemPos + change.position)
                    },
                    onDragEnd = { onDragEnd?.invoke() },
                    onDragCancel = { onDragCancel?.invoke() }
                )
            }
            .combinedClickable(onClick = { onClick(entry) }, onLongClick = { /* handled by drag gesture */ })
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (showIconFrames) Color(0x22FFFFFF) else Color(0x18FFFFFF))
                .then(if (showIconFrames) Modifier.border(1.dp, Color(0x26FFFFFF), RoundedCornerShape(12.dp)) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            if (entry.icon != null) {
                AndroidView(
                    factory = { ctx ->
                        android.widget.ImageView(ctx).apply {
                            setImageDrawable(entry.icon)
                            scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                        }
                    },
                    modifier = Modifier.size(50.dp)
                )
            } else {
                Text("?", color = Color.White)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = entry.label,
            color = Color(0xFFF0F0F0),
            fontSize = 11.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            lineHeight = 13.sp
        )
    }
}
