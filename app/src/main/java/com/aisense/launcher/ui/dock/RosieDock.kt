package com.aisense.launcher.ui.dock

import android.content.Intent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.core.graphics.drawable.toBitmap
import com.aisense.launcher.ui.theme.SenseColors
import kotlin.math.min

@Composable
fun RosieDock(
    pagerState: PagerState,
    pageCount: Int,
    drawerOpen: Boolean,
    onAllAppsClick: () -> Unit,
    onPhoneClick: () -> Unit,
    onPhoneLongClick: () -> Unit = {},
    onPersonalizeClick: () -> Unit,
    phoneDropHighlighted: Boolean = false,
    onPhoneBoundsChanged: ((androidx.compose.ui.geometry.Rect) -> Unit)? = null,
    phoneLabel: String = "Phone",
    phoneIcon: android.graphics.drawable.Drawable? = null,
    phoneIsCustomApp: Boolean = false,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val navBars = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomInset = maxOf(navBars, 8.dp)

    val dockHeight = 136.dp
    val edgeHeight = 104.dp
    val totalHeight = dockHeight + bottomInset

    val pageOffset = pagerState.currentPage + pagerState.currentPageOffsetFraction

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight)
    ) {
        // Dock body drawn on canvas, extends behind nav bar
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val edgeH = edgeHeight.toPx()
            val apexH = dockHeight.toPx()
            val bottom = h

            val path = Path().apply {
                moveTo(0f, bottom)
                lineTo(0f, bottom - edgeH)
                // left slope up to apex with smooth cubic curves
                cubicTo(
                    w * 0.10f, bottom - edgeH,
                    w * 0.22f, bottom - apexH + 8f,
                    w * 0.35f, bottom - apexH + 2f
                )
                cubicTo(
                    w * 0.42f, bottom - apexH - 2f,
                    w * 0.46f, bottom - apexH,
                    w * 0.50f, bottom - apexH
                )
                // right side mirror
                cubicTo(
                    w * 0.54f, bottom - apexH,
                    w * 0.58f, bottom - apexH - 2f,
                    w * 0.65f, bottom - apexH + 2f
                )
                cubicTo(
                    w * 0.78f, bottom - apexH + 8f,
                    w * 0.90f, bottom - edgeH,
                    w * 1.0f, bottom - edgeH
                )
                lineTo(w, bottom)
                close()
            }

            // Soft upward shadow
            drawIntoCanvas { canvas ->
                val paint = Paint().apply {
                    color = Color(0x66000000)
                    asFrameworkPaint().apply {
                        isAntiAlias = true
                        setShadowLayer(18f, 0f, -6f, android.graphics.Color.argb(120, 0, 0, 0))
                    }
                }
                canvas.drawPath(path, paint)
            }

            // Main metallic fill
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(SenseColors.DockTop, SenseColors.DockMid, SenseColors.DockBottom),
                    startY = bottom - apexH,
                    endY = bottom
                )
            )

            // Subtle inner sheen / brushed texture lines
            clipPath(path) {
                // faint horizontal brushed lines
                val linePaint = Color(0x06FFFFFF)
                var y = bottom - apexH + 10f
                while (y < bottom) {
                    drawLine(
                        color = linePaint,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1f
                    )
                    y += 6f
                }
                // top inner glow
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0x14FFFFFF), Color.Transparent),
                        startY = bottom - apexH,
                        endY = bottom - apexH + 28f
                    ),
                    topLeft = Offset(0f, bottom - apexH),
                    size = Size(w, 28f)
                )
            }

            // Top specular highlight stroke (1.5dp) with center fade
            val highlightPath = Path().apply {
                moveTo(0f, bottom - edgeH)
                cubicTo(
                    w * 0.10f, bottom - edgeH,
                    w * 0.22f, bottom - apexH + 8f,
                    w * 0.35f, bottom - apexH + 2f
                )
                cubicTo(
                    w * 0.42f, bottom - apexH - 2f,
                    w * 0.46f, bottom - apexH,
                    w * 0.50f, bottom - apexH
                )
                cubicTo(
                    w * 0.54f, bottom - apexH,
                    w * 0.58f, bottom - apexH - 2f,
                    w * 0.65f, bottom - apexH + 2f
                )
                cubicTo(
                    w * 0.78f, bottom - apexH + 8f,
                    w * 0.90f, bottom - edgeH,
                    w * 1.0f, bottom - edgeH
                )
            }
            drawPath(
                path = highlightPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0x33FFFFFF),
                        Color(0x59FFFFFF),
                        Color(0x80FFFFFF),
                        Color(0x59FFFFFF),
                        Color(0x33FFFFFF)
                    ),
                    startX = 0f,
                    endX = w
                ),
                style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
            )

            // Faint bottom divider shadow above nav area
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color.Transparent, Color(0x33000000)),
                    startY = bottom - navBars.toPx() - 10f,
                    endY = bottom
                ),
                topLeft = Offset(0f, bottom - navBars.toPx() - 10f),
                size = Size(w, navBars.toPx() + 10f)
            )
        }

        // Page indicator riding along the dock's top arch curve
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(totalHeight)
                .align(Alignment.TopCenter)
        ) {
            val w = size.width
            val h = size.height
            val edgeH = edgeHeight.toPx()
            val apexH = dockHeight.toPx()
            val bottom = h

            fun dockCurveY(x: Float): Float {
                val tRaw = (x / w).coerceIn(0f, 1f)
                return if (tRaw <= 0.5f) {
                    if (tRaw <= 0.35f) {
                        val tt = tRaw / 0.35f
                        cubicBezierY(tt, bottom - edgeH, bottom - edgeH, bottom - apexH + 8f, bottom - apexH + 2f)
                    } else {
                        val tt = (tRaw - 0.35f) / 0.15f
                        cubicBezierY(tt, bottom - apexH + 2f, bottom - apexH - 2f, bottom - apexH, bottom - apexH)
                    }
                } else {
                    val tRawR = (tRaw - 0.5f) / 0.5f
                    if (tRawR <= 0.30f) {
                        val tt = tRawR / 0.30f
                        cubicBezierY(tt, bottom - apexH, bottom - apexH, bottom - apexH - 2f, bottom - apexH + 2f)
                    } else {
                        val tt = (tRawR - 0.30f) / 0.70f
                        cubicBezierY(tt, bottom - apexH + 2f, bottom - apexH + 8f, bottom - edgeH, bottom - edgeH)
                    }
                }
            }

            val total = pageCount.coerceAtLeast(1)
            val arcSpanFraction = (1f / total).coerceIn(0.10f, 0.28f)
            val travelStart = w * 0.04f
            val travelEnd = w * 0.96f
            val travelSpan = (travelEnd - travelStart).coerceAtLeast(1f)
            val indicatorSpan = travelSpan * arcSpanFraction
            val pageProgress = if (total <= 1) 0f else {
                ((pagerState.currentPage + pagerState.currentPageOffsetFraction) / (total - 1).toFloat()).coerceIn(0f, 1f)
            }
            val centerX = travelStart + travelSpan * pageProgress
            val startX = (centerX - indicatorSpan / 2f).coerceIn(travelStart, travelEnd - indicatorSpan)
            val endX = (startX + indicatorSpan).coerceAtMost(travelEnd)

            val indicatorPath = Path()
            val step = 2f
            var x = startX
            var first = true
            val yOffset = 7.dp.toPx()
            while (x <= endX) {
                val y = dockCurveY(x) - yOffset
                if (first) {
                    indicatorPath.moveTo(x, y)
                    first = false
                } else {
                    indicatorPath.lineTo(x, y)
                }
                x += step
            }
            // ensure end point
            val endY = dockCurveY(endX) - yOffset
            if (first) {
                indicatorPath.moveTo(endX, endY)
            } else {
                indicatorPath.lineTo(endX, endY)
            }

            // soft glow under arc
            drawPath(
                path = indicatorPath,
                color = Color(0x55FFFFFF),
                style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
            )
            // main arc indicator
            drawPath(
                path = indicatorPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xE6F2F4F6), Color(0xFFFFFFFF), Color(0xE6F2F4F6)),
                    startX = startX,
                    endX = endX
                ),
                style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // Buttons row (positioned above nav bar, fully inside dock body)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = bottomInset + 18.dp)
                .height(64.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: All Apps
            Box(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                DockSideButton(
                    isLeft = true,
                    drawerOpen = drawerOpen,
                    onClick = onAllAppsClick
                )
            }

            // Center: Phone pill
            Box(
                modifier = Modifier.weight(1.2f).fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                PhonePillButton(
                    onClick = onPhoneClick,
                    onLongClick = onPhoneLongClick,
                    dropHighlighted = phoneDropHighlighted,
                    onBoundsChanged = onPhoneBoundsChanged,
                    label = phoneLabel,
                    customIcon = phoneIcon,
                    isCustomApp = phoneIsCustomApp
                )
            }

            // Right: Personalize
            Box(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                DockSideButton(
                    isLeft = false,
                    drawerOpen = false,
                    onClick = onPersonalizeClick
                )
            }
        }
    }
}

@Composable
private fun DockSideButton(
    isLeft: Boolean,
    drawerOpen: Boolean,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val glowAlpha by animateFloatAsState(if (pressed) 0.35f else 0f, label = "glow")

    Box(
        modifier = Modifier
            .size(width = 84.dp, height = 64.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // press glow
        Canvas(Modifier.fillMaxSize()) {
            if (glowAlpha > 0f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color.White.copy(alpha = glowAlpha), Color.Transparent),
                        center = center,
                        radius = size.minDimension * 0.7f
                    ),
                    radius = size.minDimension * 0.7f,
                    center = center
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(modifier = Modifier.size(28.dp)) {
                if (isLeft) {
                    // Chevron up/down
                    val path = Path().apply {
                        if (!drawerOpen) {
                            moveTo(size.width * 0.2f, size.height * 0.65f)
                            lineTo(size.width * 0.5f, size.height * 0.30f)
                            lineTo(size.width * 0.8f, size.height * 0.65f)
                        } else {
                            moveTo(size.width * 0.2f, size.height * 0.35f)
                            lineTo(size.width * 0.5f, size.height * 0.70f)
                            lineTo(size.width * 0.8f, size.height * 0.35f)
                        }
                    }
                    // shadow
                    drawPath(path, color = Color(0x99000000), style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawPath(path, color = Color(0xFFF2F4F6), style = Stroke(width = 2.8f, cap = StrokeCap.Round, join = StrokeJoin.Round))

                    // 2x2 grid icon below chevron
                    val gTop = size.height * 0.72f
                    val cell = 3.8f
                    val gap = 2.2f
                    val startX = size.width * 0.5f - cell - gap / 2f
                    val dotColor = Color(0xE6D8DDE2)
                    for (r in 0..1) for (c in 0..1) {
                        drawRoundRect(
                            color = dotColor,
                            topLeft = Offset(startX + c * (cell + gap), gTop + r * (cell + gap) - 6f),
                            size = Size(cell, cell),
                            cornerRadius = CornerRadius(0.8f)
                        )
                    }
                } else {
                    // Plus / personalize icon
                    val cx = size.width / 2f
                    val cy = size.height * 0.45f
                    val arm = size.width * 0.28f
                    val stroke = 3.2f
                    // shadow
                    drawLine(Color(0x99000000), Offset(cx - arm, cy + 1.5f), Offset(cx + arm, cy + 1.5f), strokeWidth = stroke + 1f, cap = StrokeCap.Round)
                    drawLine(Color(0x99000000), Offset(cx, cy - arm + 1.5f), Offset(cx, cy + arm + 1.5f), strokeWidth = stroke + 1f, cap = StrokeCap.Round)
                    // white
                    drawLine(Color(0xFFF2F4F6), Offset(cx - arm, cy), Offset(cx + arm, cy), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(Color(0xFFF2F4F6), Offset(cx, cy - arm), Offset(cx, cy + arm), strokeWidth = stroke, cap = StrokeCap.Round)
                    // small palette dot accent
                    drawCircle(Color(0xFF8BC34A), radius = 3.2f, center = Offset(cx + arm + 5f, cy - arm + 2f))
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (isLeft) if (drawerOpen) "Home" else "All apps" else "Add",
                color = Color(0xDDE8EAED),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun PhonePillButton(
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    dropHighlighted: Boolean = false,
    onBoundsChanged: ((androidx.compose.ui.geometry.Rect) -> Unit)? = null,
    label: String = "Phone",
    customIcon: android.graphics.drawable.Drawable? = null,
    isCustomApp: Boolean = false
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressDarken by animateFloatAsState(if (pressed) 0.15f else 0f, label = "press")
    val density = LocalDensity.current
    val iconBitmap = remember(customIcon, isCustomApp) {
        if (!isCustomApp || customIcon == null) null
        else try {
            val sizePx = with(density) { 28.dp.roundToPx().coerceAtLeast(24) }
            customIcon.mutate().toBitmap(sizePx, sizePx).asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }
    val showCustom = isCustomApp

    Box(
        modifier = Modifier
            .width(148.dp)
            .height(52.dp)
            .onGloballyPositioned { coords ->
                val pos = coords.positionInRoot()
                val sizePx = coords.size
                onBoundsChanged?.invoke(androidx.compose.ui.geometry.Rect(pos.x, pos.y, pos.x + sizePx.width, pos.y + sizePx.height))
            }
            .clip(RoundedCornerShape(50))
            .combinedClickable(interactionSource = interaction, indication = null, onClick = onClick, onLongClick = onLongClick),
        contentAlignment = Alignment.CenterStart
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val corner = CornerRadius(size.height / 2f)

            // outer shadow / raised edge
            drawRoundRect(
                color = Color(0xAA000000),
                topLeft = Offset(0f, 2f),
                size = size,
                cornerRadius = corner
            )

            // main pill body
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF3A3F46), Color(0xFF2A2E34), Color(0xFF16181C))
                ),
                cornerRadius = corner
            )
            // press darken
            if (pressDarken > 0f) {
                drawRoundRect(color = Color.Black.copy(alpha = pressDarken), cornerRadius = corner)
            }
            if (dropHighlighted) {
                drawRoundRect(color = Color(0x5533B5E5), cornerRadius = corner)
            }

            // top-lit border
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0x80FFFFFF), Color(0x18FFFFFF), Color(0x08FFFFFF))
                ),
                cornerRadius = corner,
                style = Stroke(width = 1.dp.toPx())
            )

            // inner top gloss
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0x18FFFFFF), Color.Transparent),
                    startY = 0f, endY = size.height * 0.45f
                ),
                topLeft = Offset(3f, 3f),
                size = Size(size.width - 6f, size.height * 0.45f),
                cornerRadius = CornerRadius((size.height - 6f) / 2f)
            )

            if (showCustom && iconBitmap != null) {
                val iconSize = 28.dp.toPx()
                val left = 14.dp.toPx()
                val top = (size.height - iconSize) / 2f
                drawImage(
                    image = iconBitmap,
                    dstOffset = IntOffset(left.toInt(), top.toInt()),
                    dstSize = IntSize(iconSize.toInt(), iconSize.toInt())
                )
            } else if (showCustom) {
                // Generic fallback icon when app icon is unavailable
                val iconCx = 28.dp.toPx()
                val iconCy = size.height * 0.5f
                val r = 11.dp.toPx()
                drawRoundRect(
                    color = Color(0xFF607D8B),
                    topLeft = Offset(iconCx - r, iconCy - r),
                    size = Size(r * 2f, r * 2f),
                    cornerRadius = CornerRadius(5.dp.toPx())
                )
                drawCircle(color = Color(0xFFECEFF1), radius = 4.dp.toPx(), center = Offset(iconCx, iconCy - 2.dp.toPx()))
                drawRoundRect(
                    color = Color(0xFFECEFF1),
                    topLeft = Offset(iconCx - 5.dp.toPx(), iconCy + 2.dp.toPx()),
                    size = Size(10.dp.toPx(), 6.dp.toPx()),
                    cornerRadius = CornerRadius(2.dp.toPx())
                )
            } else {
                // Default Phone handset icon (left side)
                val iconCx = size.width * 0.28f
                val iconCy = size.height * 0.5f
                drawHandsetIcon(iconCx, iconCy, size.height * 0.42f)
            }
        }

        if (showCustom) {
            Text(
                text = label.ifBlank { "App" },
                color = Color(0xFFF2F3F5),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 48.dp, end = 14.dp)
            )
        } else {
            Row(
                modifier = Modifier.padding(start = 28.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(Modifier.width(22.dp))
                Text(
                    text = "Phone",
                    color = Color(0xFFF2F3F5),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.2.sp
                )
            }
        }
    }
}

private fun DrawScope.drawHandsetIcon(cx: Float, cy: Float, size: Float) {
    // Proper 45-degree angled telephone handset (earpiece + bridge + mouthpiece)
    val s = size
    val bodyW = s * 0.34f
    val bodyH = s * 1.25f
    val capW = s * 0.52f
    val capH = s * 0.34f
    val left = cx - bodyW / 2f
    val right = cx + bodyW / 2f
    val top = cy - bodyH / 2f
    val bottom = cy + bodyH / 2f

    fun makeHandset(): Path = Path().apply {
        moveTo(cx - capW / 2f, top + capH * 0.35f)
        quadraticTo(cx - capW / 2f, top, cx, top)
        quadraticTo(cx + capW / 2f, top, cx + capW / 2f, top + capH * 0.35f)
        lineTo(cx + capW / 2f, top + capH)
        quadraticTo(cx + capW / 2f * 0.75f, top + capH * 1.05f, cx + bodyW / 2f, top + capH + s * 0.06f)
        cubicTo(right, cy - s * 0.15f, right, cy + s * 0.15f, cx + bodyW / 2f, bottom - capH - s * 0.06f)
        quadraticTo(cx + capW / 2f * 0.75f, bottom - capH * 1.05f, cx + capW / 2f, bottom - capH)
        lineTo(cx + capW / 2f, bottom - capH * 0.35f)
        quadraticTo(cx + capW / 2f, bottom, cx, bottom)
        quadraticTo(cx - capW / 2f, bottom, cx - capW / 2f, bottom - capH * 0.35f)
        lineTo(cx - capW / 2f, bottom - capH)
        quadraticTo(cx - capW / 2f * 0.75f, bottom - capH * 1.05f, cx - bodyW / 2f, bottom - capH - s * 0.06f)
        cubicTo(left, cy + s * 0.15f, left, cy - s * 0.15f, cx - bodyW / 2f, top + capH + s * 0.06f)
        quadraticTo(cx - capW / 2f * 0.75f, top + capH * 1.05f, cx - capW / 2f, top + capH)
        close()
    }

    fun drawAll() {
        val handset = makeHandset()
        drawPath(handset, color = Color(0x66000000), style = Stroke(width = 2.2f))
        drawPath(
            path = handset,
            brush = Brush.verticalGradient(listOf(Color(0xFF9CCC65), Color(0xFF558B2F)), startY = top, endY = bottom)
        )
        drawRoundRect(
            color = Color(0x22000000),
            topLeft = Offset(cx - capW * 0.28f, top + capH * 0.18f),
            size = androidx.compose.ui.geometry.Size(capW * 0.56f, capH * 0.28f),
            cornerRadius = CornerRadius(capH * 0.1f)
        )
        drawRoundRect(
            color = Color(0x22000000),
            topLeft = Offset(cx - capW * 0.28f, bottom - capH * 0.46f),
            size = androidx.compose.ui.geometry.Size(capW * 0.56f, capH * 0.28f),
            cornerRadius = CornerRadius(capH * 0.1f)
        )
        val highlight = Path().apply {
            moveTo(cx - capW * 0.32f, top + capH * 0.20f)
            quadraticTo(cx - capW * 0.28f, top + s * 0.06f, cx, top + s * 0.04f)
            quadraticTo(cx + capW * 0.22f, top + s * 0.07f, cx + capW * 0.28f, top + capH * 0.28f)
            quadraticTo(cx + capW * 0.10f, top + capH * 0.18f, cx, top + capH * 0.16f)
            quadraticTo(cx - capW * 0.12f, top + capH * 0.18f, cx - capW * 0.32f, top + capH * 0.20f)
            close()
        }
        drawPath(highlight, color = Color(0x66FFFFFF))
        drawPath(handset, color = Color(0x33000000), style = Stroke(width = 1f))
    }

    drawIntoCanvas { canvas ->
        canvas.save()
        canvas.rotate(-45f, cx, cy)
        drawAll()
        canvas.restore()
    }
}

private fun cubicBezierY(t: Float, p0: Float, p1: Float, p2: Float, p3: Float): Float {
    val mt = 1f - t
    return mt * mt * mt * p0 + 3f * mt * mt * t * p1 + 3f * mt * t * t * p2 + t * t * t * p3
}
