package com.aisense.launcher.ui.workspace

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import kotlin.coroutines.cancellation.CancellationException
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aisense.launcher.ui.theme.SenseColors
import kotlin.math.roundToInt

@Composable
fun LeapWorkspace(
    currentPage: Int,
    pageCount: Int = 7,
    defaultHomePage: Int = 3,
    canAddPage: Boolean = true,
    canRemovePage: Boolean = true,
    onSelectPage: (Int) -> Unit,
    onSwapPages: (Int, Int) -> Unit,
    onAddPage: () -> Unit = {},
    onRemovePage: (Int) -> Unit = {},
    onSetDefaultHomePage: (Int) -> Unit = {},
    onDismiss: () -> Unit,
    pageContent: @Composable (page: Int) -> Unit
) {
    // 3-1-3 layout (acceptable per spec ruling), active page lime-green highlight.
    // Each cell renders live page content scaled to ~0.28.
    var draggingPage by remember { mutableStateOf<Int?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    val pageBounds = remember { mutableStateMapOf<Int, androidx.compose.ui.geometry.Rect>() }
    var rootPos by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD8101216))
            .statusBarsPadding()
            .navigationBarsPadding()
            .onGloballyPositioned { rootPos = it.positionInRoot() }
            .clickable(onClick = onDismiss)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("LEAP VIEW", color = Color(0xCCFFFFFF), fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            val safeDefaultHome = defaultHomePage.coerceIn(0, (pageCount - 1).coerceAtLeast(0))
            Text(
                "Home: Page ${safeDefaultHome + 1}",
                color = if (currentPage == safeDefaultHome) SenseColors.SenseGreen else Color(0xFFBBBBBB),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                if (canAddPage) {
                    Box(Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF3A3F46)).clickable { onAddPage() }.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text("Add panel", color = Color.White, fontSize = 12.sp)
                    }
                }
                if (canRemovePage) {
                    Box(Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF5A2E2E)).clickable { onRemovePage(currentPage) }.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text("Remove current", color = Color(0xFFFFD7D7), fontSize = 12.sp)
                    }
                }
                if (currentPage != safeDefaultHome) {
                    Box(Modifier.clip(RoundedCornerShape(8.dp)).background(SenseColors.SenseGreenDark).clickable { onSetDefaultHomePage(currentPage) }.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text("Set as home", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
            val pages = (0 until pageCount.coerceIn(1, 7)).toList()
            val rows = when (pages.size) {
                1 -> listOf(pages)
                2 -> listOf(pages)
                3 -> listOf(pages.take(2), pages.drop(2))
                4 -> listOf(pages.take(2), pages.drop(2))
                5 -> listOf(pages.take(3), pages.drop(3))
                6 -> listOf(pages.take(3), pages.drop(3))
                else -> listOf(pages.take(3), pages.drop(3).take(1), pages.drop(4))
            }
            rows.forEach { rowPages ->
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rowPages.forEach { page ->
                        val isActive = page == currentPage
                        val isDragging = draggingPage == page
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(0.94f)
                                .offset { if (isDragging) IntOffset(dragOffset.x.roundToInt(), dragOffset.y.roundToInt()) else IntOffset.Zero }
                                .onGloballyPositioned { coords ->
                                    val pos = coords.positionInRoot() - rootPos
                                    pageBounds[page] = androidx.compose.ui.geometry.Rect(pos.x, pos.y, pos.x + coords.size.width, pos.y + coords.size.height)
                                }
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFF3A3E45), Color(0xFF1E2127))))
                                .border(
                                    if (isActive) 3.dp else 1.dp,
                                    if (isActive) Color(0xFFA6D84A) else Color(0x66FFFFFF),
                                    RoundedCornerShape(8.dp)
                                )
                                .pointerInput(page) {
                                    val slop = 10.dp.toPx()
                                    awaitEachGesture {
                                        val down = awaitFirstDown(requireUnconsumed = false)
                                        val startPos = down.position
                                        var longPressed = false
                                        while (true) {
                                            val event = awaitPointerEvent(PointerEventPass.Main)
                                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                            if (change.changedToUpIgnoreConsumed() || !change.pressed) {
                                                return@awaitEachGesture
                                            }
                                            if ((change.position - startPos).getDistance() > slop) {
                                                return@awaitEachGesture
                                            }
                                            if ((change.uptimeMillis - down.uptimeMillis) >= 350L) {
                                                longPressed = true
                                                change.consume()
                                                break
                                            }
                                        }
                                        if (!longPressed) return@awaitEachGesture
                                        draggingPage = page
                                        dragOffset = Offset.Zero
                                        try {
                                            while (true) {
                                                val event = awaitPointerEvent()
                                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                                if (change.changedToUpIgnoreConsumed()) {
                                                    val dragged = draggingPage
                                                    if (dragged != null) {
                                                        val bounds = pageBounds[dragged]
                                                        if (bounds != null) {
                                                            val center = Offset(bounds.center.x + dragOffset.x, bounds.center.y + dragOffset.y)
                                                            val target = pageBounds.entries.firstOrNull { (k, r) -> k != dragged && r.contains(center) }?.key
                                                            if (target != null) onSwapPages(dragged, target)
                                                        }
                                                    }
                                                    draggingPage = null
                                                    dragOffset = Offset.Zero
                                                    break
                                                }
                                                dragOffset += (change.position - change.previousPosition)
                                                change.consume()
                                            }
                                        } catch (_: CancellationException) {
                                            draggingPage = null
                                            dragOffset = Offset.Zero
                                        }
                                    }
                                }
                                .clickable { if (draggingPage == null) onSelectPage(page) }
                        ) {
                            BoxWithConstraints(Modifier.fillMaxSize().clip(RoundedCornerShape(6.dp))) {
                                val scale = 0.28f
                                val fullW = maxWidth / scale
                                val fullH = maxHeight / scale
                                Box(Modifier.size(fullW, fullH).graphicsLayer { scaleX = scale; scaleY = scale; transformOrigin = TransformOrigin(0f, 0f) }) {
                                    // Live rendered page content
                                    pageContent(page)
                                }
                            }
                            Box(
                                Modifier
                                    .align(Alignment.TopStart)
                                    .fillMaxWidth()
                                    .height(20.dp)
                                    .background(Color(0x66000000)),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    "Panel ${page + 1}",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(start = 6.dp)
                                )
                            }
                            if (page == safeDefaultHome) {
                                Box(
                                    Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(4.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFA6D84A))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        "Home",
                                        color = Color.Black,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Box(
                                Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(4.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0x66000000))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${page + 1}/$pageCount",
                                    color = Color(0xFFEAF0F5),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(4.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0x66000000))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${page + 1}/$pageCount",
                                    color = Color(0xFFEAF0F5),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
            Text("Tap a panel to open. Press and hold, then drag to rearrange.", color = Color(0x99FFFFFF), fontSize = 11.sp, textAlign = TextAlign.Center)
        }
    }
}

