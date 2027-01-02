package com.aisense.launcher.ui.drawer

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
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
import com.aisense.launcher.ui.icons.AppIconCache
import com.aisense.launcher.ui.icons.SenseIconPlate
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.ImageBitmap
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
    showIconLabels: Boolean = true,
    badgeCounts: Map<String, Int> = emptyMap(),
    hapticsEnabled: Boolean = true,
    onToggleLayout: () -> Unit,
    onAppClick: (AppEntry, android.graphics.Rect?) -> Unit,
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
    val view = androidx.compose.ui.platform.LocalView.current
    var scrubLetter by remember { mutableStateOf<String?>(null) }
    var scrubBubbleVisible by remember { mutableStateOf(false) }
    var scrubHideJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val atTop by remember {
        derivedStateOf {
            gridState.firstVisibleItemIndex == 0 && gridState.firstVisibleItemScrollOffset == 0
        }
    }
    Box(
        modifier = modifier
            .offset { IntOffset(0, dragOffsetY.roundToInt()) }
            .background(Brush.verticalGradient(listOf(Color(0xF2111316), Color(0xF81A1D21), Color(0xFC0B0D10))))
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
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF4A4F57), Color(0xFF2A2E34), Color(0xFF1A1D21))
                            )
                        )
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "All apps",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(
                            shadow = androidx.compose.ui.graphics.Shadow(
                                Color.Black.copy(alpha = 0.85f),
                                Offset(0f, 2f),
                                3f
                            )
                        )
                    )
                    Spacer(Modifier.width(10.dp))
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0x22FFFFFF))
                            .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(18.dp))
                            .padding(start = 8.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Canvas(Modifier.size(16.dp)) {
                            val c = Color(0xBBDDE3E8)
                            val stroke = 1.6.dp.toPx()
                            val r = size.minDimension * 0.34f
                            val center = Offset(size.width * 0.44f, size.height * 0.44f)
                            drawCircle(
                                color = c,
                                radius = r,
                                center = center,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
                            )
                            val handleStart = Offset(center.x + r * 0.72f, center.y + r * 0.72f)
                            val handleEnd = Offset(size.width * 0.92f, size.height * 0.92f)
                            drawLine(c, handleStart, handleEnd, strokeWidth = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (query.isEmpty()) {
                                Text("Search", color = Color(0xBBDDE3E8), fontSize = 13.sp)
                            }
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                                cursorBrush = SolidColor(Color.White),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (query.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .semantics { contentDescription = "Clear search"; role = Role.Button }
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = { query = "" }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(Modifier.size(16.dp)) {
                                    val c = Color(0xFFD8DDE3)
                                    val stroke = 1.8.dp.toPx()
                                    val pad = size.minDimension * 0.22f
                                    drawLine(c, Offset(pad, pad), Offset(size.width - pad, size.height - pad), strokeWidth = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                    drawLine(c, Offset(size.width - pad, pad), Offset(pad, size.height - pad), strokeWidth = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                }
                            }
                        } else {
                            Spacer(Modifier.width(8.dp))
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    val toggleDesc = if (paginated) "Switch to list view" else "Switch to paged view"
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .semantics { contentDescription = toggleDesc; role = Role.Button }
                            .clickable(
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                indication = null,
                                onClick = onToggleLayout
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(Modifier.size(18.dp)) {
                            val c = Color(0xFFE8ECEF)
                            if (paginated) {
                                // list glyph (three lines)
                                val stroke = 1.8.dp.toPx()
                                val left = 1.dp.toPx()
                                val right = size.width - 1.dp.toPx()
                                val ys = listOf(size.height * 0.25f, size.height * 0.5f, size.height * 0.75f)
                                ys.forEach { y ->
                                    drawLine(c, Offset(left, y), Offset(right, y), strokeWidth = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                }
                            } else {
                                // grid glyph (2x2)
                                val gap = 2.5.dp.toPx()
                                val cell = ((size.width - gap) / 2f)
                                val r = 1.5.dp.toPx()
                                for (row in 0..1) for (col in 0..1) {
                                    val left = col * (cell + gap)
                                    val top = row * (cell + gap)
                                    drawRoundRect(
                                        color = c,
                                        topLeft = Offset(left, top),
                                        size = androidx.compose.ui.geometry.Size(cell, cell),
                                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(r, r)
                                    )
                                }
                            }
                        }
                    }
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color(0x66000000))
                )
            }

            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (filtered.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val emptyText = if (apps.isEmpty()) "Loading apps..." else "No apps found"
                            Text(
                                text = emptyText,
                                color = Color(0xFFD8DDE3),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                style = TextStyle(
                                    shadow = androidx.compose.ui.graphics.Shadow(
                                        Color(0xAA000000),
                                        Offset(1f, 1f),
                                        2f
                                    )
                                )
                            )
                            if (apps.isNotEmpty() && query.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Try a different search",
                                    color = Color(0xFF9AA1AA),
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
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
                                items(pageApps, key = { it.componentName }) { entry -> DrawerAppIcon(entry, showIconFrames, showIconLabels, badgeCounts[entry.packageName] ?: 0, onAppClick, onAppLongPress, onAppDragStart, onAppDrag, onAppDragEnd, onAppDragCancel) }
                            }
                        }
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(28.dp)
                                .background(Color(0x14000000))
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .align(Alignment.TopCenter)
                                    .background(Color(0x22FFFFFF))
                            )
                            Row(
                                Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(pages.size) { i ->
                                    val active = pagerState.currentPage == i
                                    Box(
                                        Modifier
                                            .size(if (active) 8.dp else 6.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(if (active) Color(0xFFA6D84A) else Color(0x66FFFFFF))
                                            .then(
                                                if (active) Modifier.border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(50))
                                                else Modifier
                                            )
                                    )
                                }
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
                        items(filtered, key = { it.componentName }) { entry -> DrawerAppIcon(entry, showIconFrames, showIconLabels, badgeCounts[entry.packageName] ?: 0, onAppClick, onAppLongPress, onAppDragStart, onAppDrag, onAppDragEnd, onAppDragCancel) }
                    }
                }

                // A-Z fast scroll rail (scrub + bubble)
                if (filtered.isNotEmpty() && (!paginated || query.isNotBlank())) {
                    val alpha = ('A'..'Z').map { it.toString() } + "#"
                    val onLetterSelected: (String) -> Unit = { letter ->
                        val idx = filtered.indexOfFirst { e ->
                            val c = e.label.firstOrNull()?.uppercaseChar() ?: '#'
                            val key = if (c.isLetter()) c.toString() else "#"
                            key == letter
                        }
                        if (idx >= 0) scope.launch { gridState.animateScrollToItem(idx) }
                        if (scrubLetter != letter) {
                            if (hapticsEnabled) {
                                view.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
                            }
                            scrubLetter = letter
                        }
                        scrubBubbleVisible = true
                        scrubHideJob?.cancel()
                        scrubHideJob = scope.launch {
                            kotlinx.coroutines.delay(550)
                            scrubBubbleVisible = false
                        }
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 4.dp, top = 8.dp, bottom = 8.dp)
                            .width(18.dp)
                            .onGloballyPositioned { /* height available via size */ }
                            .pointerInput(alpha, filtered, hapticsEnabled) {
                                fun letterForY(y: Float, height: Float): String {
                                    val clamped = y.coerceIn(0f, (height - 1f).coerceAtLeast(0f))
                                    val idx = ((clamped / height.coerceAtLeast(1f)) * alpha.size).toInt().coerceIn(0, alpha.lastIndex)
                                    return alpha[idx]
                                }
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    onLetterSelected(letterForY(down.position.y, h))
                                    down.consume()
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (change.changedToUpIgnoreConsumed() || !change.pressed) {
                                            scrubHideJob?.cancel()
                                            scrubHideJob = scope.launch {
                                                kotlinx.coroutines.delay(500)
                                                scrubBubbleVisible = false
                                            }
                                            break
                                        }
                                        onLetterSelected(letterForY(change.position.y, h))
                                        change.consume()
                                    }
                                }
                            },
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        alpha.forEach { letter ->
                            val hasMatch = letters.any { it.toString() == letter }
                            val isActive = scrubBubbleVisible && scrubLetter == letter
                            Text(
                                text = letter,
                                color = when {
                                    isActive -> Color.White
                                    hasMatch -> Color(0xFFA6D84A)
                                    else -> Color(0x88FFFFFF)
                                },
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    if (scrubBubbleVisible && scrubLetter != null) {
                        Box(
                            Modifier
                                .align(Alignment.Center)
                                .size(64.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xE61A1D21))
                                .border(1.dp, Color(0xFF77A6D84A), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = scrubLetter ?: "",
                                color = Color(0xFFA6D84A),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                style = androidx.compose.ui.text.TextStyle(
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFA6D84A),
                                    shadow = androidx.compose.ui.graphics.Shadow(
                                        color = Color(0x99000000),
                                        offset = androidx.compose.ui.geometry.Offset(0f, 2f),
                                        blurRadius = 4f
                                    )
                                )
                            )
                        }
                    }
                }
            }

            // Bottom curved dock (seamless with home)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(76.dp)
                    .background(Brush.verticalGradient(listOf(Color(0xFF3C4047), Color(0xFF23272D), Color(0xFF15181C)))),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.fillMaxWidth().height(1.dp).align(Alignment.TopCenter).background(Color(0x88FFFFFF)))
                Box(Modifier.fillMaxWidth().height(1.dp).align(Alignment.TopCenter).offset(y = 1.dp).background(Color(0x44000000)))
                val pillInteraction = remember { MutableInteractionSource() }
                val pillPressed by pillInteraction.collectIsPressedAsState()
                Box(
                    modifier = Modifier
                        .width(132.dp)
                        .height(40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF4A4F57), Color(0xFF262A30))))
                        .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(20.dp))
                        .clickable(interactionSource = pillInteraction, indication = null, onClick = onClose),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(20.dp)
                            .align(Alignment.TopCenter)
                            .background(Color(0x18FFFFFF))
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Canvas(Modifier.size(16.dp)) {
                            val c = Color(0xFFF0F2F5)
                            val w = size.width
                            val h = size.height
                            val roof = androidx.compose.ui.graphics.Path().apply {
                                moveTo(w * 0.50f, h * 0.12f)
                                lineTo(w * 0.90f, h * 0.50f)
                                lineTo(w * 0.10f, h * 0.50f)
                                close()
                            }
                            drawPath(roof, c)
                            drawRect(
                                color = c,
                                topLeft = Offset(w * 0.22f, h * 0.48f),
                                size = androidx.compose.ui.geometry.Size(w * 0.56f, h * 0.40f)
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Text("Home", color = Color(0xFFF0F2F5), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    if (pillPressed) {
                        Box(Modifier.matchParentSize().background(Color(0x14000000)))
                    }
                }
            }
        }

        // Drawer body backdrop overlays (no new assets)
        Box(
            Modifier
                .fillMaxWidth()
                .height(2.dp)
                .align(Alignment.TopCenter)
                .background(Color(0x10FFFFFF))
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(96.dp)
                .align(Alignment.BottomCenter)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x33000000))))
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAppIcon(
    entry: AppEntry,
    showIconFrames: Boolean,
    showLabel: Boolean,
    badgeCount: Int,
    onClick: (AppEntry, android.graphics.Rect?) -> Unit,
    onLongClick: (AppEntry) -> Unit,
    onDragStart: ((AppEntry, androidx.compose.ui.geometry.Offset) -> Unit)? = null,
    onDrag: ((androidx.compose.ui.geometry.Offset) -> Unit)? = null,
    onDragEnd: (() -> Unit)? = null,
    onDragCancel: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var itemPos by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    var iconBounds by remember { mutableStateOf<android.graphics.Rect?>(null) }
    val componentKey = remember(entry.packageName, entry.componentName) {
        val cn = android.content.ComponentName.unflattenFromString(entry.componentName)
        val activityName = cn?.className ?: entry.componentName
        "/"
    }
    val iconBitmap by produceState<ImageBitmap?>(initialValue = AppIconCache.getCached(componentKey), key1 = componentKey) {
        value = withContext(Dispatchers.IO) { AppIconCache.getOrLoad(context, componentKey, entry.packageName, entry.componentName, 128) }
    }
    Column(
        modifier = Modifier
            .defaultMinSize(minWidth = 64.dp, minHeight = 64.dp)
            .onGloballyPositioned {
                itemPos = it.localToRoot(androidx.compose.ui.geometry.Offset.Zero)
                val b = it.boundsInRoot()
                iconBounds = android.graphics.Rect(b.left.toInt(), b.top.toInt(), b.right.toInt(), b.bottom.toInt())
            }
            .pointerInput(entry.componentName) {
                var dragStarted = false
                detectDragGesturesAfterLongPress(
                    onDragStart = { offset ->
                        dragStarted = false
                        onLongClick(entry)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        if (!dragStarted) {
                            dragStarted = true
                            onDragStart?.invoke(entry, itemPos + change.position)
                        }
                        onDrag?.invoke(itemPos + change.position)
                    },
                    onDragEnd = { if (dragStarted) onDragEnd?.invoke() },
                    onDragCancel = { if (dragStarted) onDragCancel?.invoke() }
                )
            }
            .combinedClickable(onClick = { onClick(entry, iconBounds) }, onLongClick = { onLongClick(entry) })
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.TopEnd, modifier = Modifier.size(56.dp)) {
            SenseIconPlate(
                framed = showIconFrames,
                size = 56.dp,
                shape = RoundedCornerShape(14.dp)
            ) {
                if (iconBitmap != null) {
                    Image(
                        bitmap = iconBitmap!!,
                        contentDescription = entry.label,
                        modifier = Modifier.size(44.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Text("?", color = Color.White)
                }
            }
            if (badgeCount != 0) {
                com.aisense.launcher.ui.workspace.UnreadBadge(
                    count = badgeCount,
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-4).dp)
                )
            }
        }
        if (showLabel) {
            Spacer(Modifier.height(5.dp))
            Text(
                text = entry.label,
                color = Color(0xFFFFFFFF),
                fontSize = 11.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                lineHeight = 13.sp,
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
