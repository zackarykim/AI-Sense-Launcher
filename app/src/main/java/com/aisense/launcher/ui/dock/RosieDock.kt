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
import androidx.compose.ui.graphics.Shadow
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

    // Tighter crest (subtle arch) while keeping clear touch/layout room.
    val dockHeight = 132.dp
    val edgeHeight = 106.dp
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
                // left slope up to a tighter center crest
                cubicTo(
                    w * 0.14f, bottom - edgeH - 1f,
                    w * 0.30f, bottom - apexH + 14f,
                    w * 0.42f, bottom - apexH + 6f
                )
                cubicTo(
                    w * 0.47f, bottom - apexH + 1f,
                    w * 0.49f, bottom - apexH,
                    w * 0.50f, bottom - apexH
                )
                // right side mirror
                cubicTo(
                    w * 0.51f, bottom - apexH,
                    w * 0.53f, bottom - apexH + 1f,
                    w * 0.58f, bottom - apexH + 6f
                )
                cubicTo(
                    w * 0.70f, bottom - apexH + 14f,
                    w * 0.86f, bottom - edgeH - 1f,
                    w * 1.0f, bottom - edgeH
                )
                lineTo(w, bottom)
                close()
            }

            // Soft underside shadow so tray sits on wallpaper.
            drawIntoCanvas { canvas ->
                val paint = Paint().apply {
                    color = Color.Transparent
                    asFrameworkPaint().apply {
                        isAntiAlias = true
                        setShadowLayer(
                            10.dp.toPx(),
                            0f,
                            4.dp.toPx(),
                            android.graphics.Color.argb(102, 0, 0, 0) // #000 @ ~40%
                        )
                    }
                }
                canvas.drawPath(path, paint)
            }

            // Main brushed-metal fill (darker Evo-style).
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF6A6A6A),
                        Color(0xFF3E3E3E),
                        Color(0xFF1F1F1F)
                    ),
                    startY = bottom - apexH,
                    endY = bottom
                )
            )

            // Subtle horizontal brush texture / sheen lines.
            clipPath(path) {
                val lineColor = Color.White.copy(alpha = 0.035f)
                var y = bottom - apexH + 6f
                while (y < bottom) {
                    drawLine(
                        color = lineColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1f
                    )
                    y += 5f
                }
                // faint vertical brushed grain
                var x = 0f
                val grain = Color.White.copy(alpha = 0.012f)
                while (x < w) {
                    drawLine(
                        color = grain,
                        start = Offset(x, bottom - apexH),
                        end = Offset(x, bottom),
                        strokeWidth = 1f
                    )
                    x += 9f
                }
                // top inner sheen
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0x1AFFFFFF), Color.Transparent),
                        startY = bottom - apexH,
                        endY = bottom - apexH + 26f
                    ),
                    topLeft = Offset(0f, bottom - apexH),
                    size = Size(w, 26f)
                )
                // lower depth shadow
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0x33000000)),
                        startY = bottom - 42f,
                        endY = bottom
                    ),
                    topLeft = Offset(0f, bottom - 42f),
                    size = Size(w, 42f)
                )
            }

            // Crisp top edge highlight (1dp) across crest.
            val highlightPath = Path().apply {
                moveTo(0f, bottom - edgeH)
                cubicTo(
                    w * 0.14f, bottom - edgeH - 1f,
                    w * 0.30f, bottom - apexH + 14f,
                    w * 0.42f, bottom - apexH + 6f
                )
                cubicTo(
                    w * 0.47f, bottom - apexH + 1f,
                    w * 0.49f, bottom - apexH,
                    w * 0.50f, bottom - apexH
                )
                cubicTo(
                    w * 0.51f, bottom - apexH,
                    w * 0.53f, bottom - apexH + 1f,
                    w * 0.58f, bottom - apexH + 6f
                )
                cubicTo(
                    w * 0.70f, bottom - apexH + 14f,
                    w * 0.86f, bottom - edgeH - 1f,
                    w * 1.0f, bottom - edgeH
                )
            }
            drawPath(
                path = highlightPath,
                color = Color(0xFFCFCFCF).copy(alpha = 0.62f),
                style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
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
                    if (tRaw <= 0.42f) {
                        val tt = tRaw / 0.42f
                        cubicBezierY(tt, bottom - edgeH, bottom - edgeH - 1f, bottom - apexH + 14f, bottom - apexH + 6f)
                    } else {
                        val tt = (tRaw - 0.42f) / 0.08f
                        cubicBezierY(tt, bottom - apexH + 6f, bottom - apexH + 1f, bottom - apexH, bottom - apexH)
                    }
                } else {
                    val tRawR = (tRaw - 0.5f) / 0.5f
                    if (tRawR <= 0.16f) {
                        val tt = tRawR / 0.16f
                        cubicBezierY(tt, bottom - apexH, bottom - apexH, bottom - apexH + 1f, bottom - apexH + 6f)
                    } else {
                        val tt = (tRawR - 0.16f) / 0.84f
                        cubicBezierY(tt, bottom - apexH + 6f, bottom - apexH + 14f, bottom - edgeH - 1f, bottom - edgeH)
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
            val endY = dockCurveY(endX) - yOffset
            if (first) {
                indicatorPath.moveTo(endX, endY)
            } else {
                indicatorPath.lineTo(endX, endY)
            }

            drawPath(
                path = indicatorPath,
                color = Color(0x55FFFFFF),
                style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
            )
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
                .padding(start = 18.dp, end = 18.dp, bottom = bottomInset + 16.dp)
                .height(72.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentAlignment = Alignment.CenterStart
            ) {
                DockSideButton(
                    isLeft = true,
                    drawerOpen = drawerOpen,
                    onClick = onAllAppsClick
                )
            }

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

            Box(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentAlignment = Alignment.CenterEnd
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
    val glowAlpha by animateFloatAsState(if (pressed) 0.20f else 0f, label = "glow")
    val plateSize = 44.dp

    Column(
        modifier = Modifier
            .widthIn(min = 84.dp)
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(width = 48.dp, height = 48.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val p = (size.minDimension - plateSize.toPx()) / 2f
                val plate = Rect(p, p + 2.dp.toPx(), p + plateSize.toPx(), p + 2.dp.toPx() + plateSize.toPx())
                val rr = CornerRadius(10.dp.toPx(), 10.dp.toPx())

                // plate shadow
                drawRoundRect(
                    color = Color(0x66000000),
                    topLeft = Offset(plate.left, plate.top + 2.dp.toPx()),
                    size = Size(plate.width, plate.height),
                    cornerRadius = rr
                )
                // 3D metal plate body
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF7A7A7A), Color(0xFF4A4A4A), Color(0xFF2A2A2A)),
                        startY = plate.top,
                        endY = plate.bottom
                    ),
                    topLeft = plate.topLeft,
                    size = Size(plate.width, plate.height),
                    cornerRadius = rr
                )
                // top highlight
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0x66FFFFFF), Color(0x00FFFFFF)),
                        startY = plate.top,
                        endY = plate.top + plate.height * 0.45f
                    ),
                    topLeft = plate.topLeft,
                    size = Size(plate.width, plate.height * 0.45f),
                    cornerRadius = rr
                )
                // border
                drawRoundRect(
                    color = Color(0x55FFFFFF),
                    topLeft = plate.topLeft,
                    size = Size(plate.width, plate.height),
                    cornerRadius = rr,
                    style = Stroke(width = 1.dp.toPx())
                )
                drawRoundRect(
                    color = Color(0x55000000),
                    topLeft = Offset(plate.left, plate.top + plate.height - 1.5.dp.toPx()),
                    size = Size(plate.width, 1.5.dp.toPx()),
                    cornerRadius = CornerRadius(1.dp.toPx())
                )

                val cx = plate.center.x
                val cy = plate.center.y
                if (isLeft) {
                    // Chevron up/down indicating all-apps drawer state
                    val chevron = Path().apply {
                        if (!drawerOpen) {
                            moveTo(cx - 7.dp.toPx(), cy - 2.dp.toPx())
                            lineTo(cx, cy - 8.dp.toPx())
                            lineTo(cx + 7.dp.toPx(), cy - 2.dp.toPx())
                        } else {
                            moveTo(cx - 7.dp.toPx(), cy - 8.dp.toPx())
                            lineTo(cx, cy - 2.dp.toPx())
                            lineTo(cx + 7.dp.toPx(), cy - 8.dp.toPx())
                        }
                    }
                    drawPath(chevron, Color(0x99000000), style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawPath(chevron, Color(0xFFF2F4F6), style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))

                    // 3x3 tray dots grid (Sense app tray glyph)
                    val dot = 2.6.dp.toPx()
                    val gap = 2.2.dp.toPx()
                    val gridW = dot * 3 + gap * 2
                    val startX = cx - gridW / 2f
                    val startY = cy + 1.dp.toPx()
                    for (r in 0 until 3) {
                        for (c in 0 until 3) {
                            val dx = startX + c * (dot + gap)
                            val dy = startY + r * (dot + gap)
                            drawRoundRect(
                                color = Color(0x66000000),
                                topLeft = Offset(dx, dy + 0.8f),
                                size = Size(dot, dot),
                                cornerRadius = CornerRadius(0.8f, 0.8f)
                            )
                            drawRoundRect(
                                color = Color(0xFFE8ECEF),
                                topLeft = Offset(dx, dy),
                                size = Size(dot, dot),
                                cornerRadius = CornerRadius(0.8f, 0.8f)
                            )
                        }
                    }
                } else {
                    // Plus glyph for Personalize/Add
                    val arm = 8.dp.toPx()
                    val stroke = 2.4.dp.toPx()
                    drawLine(Color(0x99000000), Offset(cx - arm, cy + 1.2f), Offset(cx + arm, cy + 1.2f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(Color(0x99000000), Offset(cx, cy - arm + 1.2f), Offset(cx, cy + arm + 1.2f), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(Color(0xFFF2F4F6), Offset(cx - arm, cy), Offset(cx + arm, cy), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(Color(0xFFF2F4F6), Offset(cx, cy - arm), Offset(cx, cy + arm), strokeWidth = stroke, cap = StrokeCap.Round)
                    // small green accent dot
                    drawCircle(Color(0xFF8BC34A), radius = 2.8.dp.toPx(), center = Offset(cx + arm - 1.dp.toPx(), cy - arm + 1.dp.toPx()))
                    drawCircle(Color(0x33000000), radius = 2.8.dp.toPx(), center = Offset(cx + arm - 1.dp.toPx(), cy - arm + 1.dp.toPx()), style = Stroke(0.8f))
                }

                if (glowAlpha > 0f) {
                    drawRoundRect(
                        color = Color.White.copy(alpha = glowAlpha),
                        topLeft = plate.topLeft,
                        size = Size(plate.width, plate.height),
                        cornerRadius = rr
                    )
                }
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = if (isLeft) (if (drawerOpen) "Home" else "All apps") else "Personalize",
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = androidx.compose.ui.text.TextStyle(
                shadow = Shadow(Color.Black.copy(alpha = 0.85f), offset = Offset(0f, 2f), blurRadius = 2f)
            )
        )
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
    val pressDarken by animateFloatAsState(if (pressed) 0.12f else 0f, label = "press")
    val density = LocalDensity.current
    val iconBitmap = remember(customIcon, isCustomApp) {
        if (!isCustomApp || customIcon == null) null
        else try {
            val sizePx = with(density) { 26.dp.roundToPx().coerceAtLeast(24) }
            customIcon.mutate().toBitmap(sizePx, sizePx).asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }
    val showCustom = isCustomApp

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .widthIn(min = 132.dp)
                
                .wrapContentWidth()
                .defaultMinSize(minWidth = 148.dp, minHeight = 48.dp)
                .onGloballyPositioned { coords ->
                    val pos = coords.positionInRoot()
                    val sizePx = coords.size
                    onBoundsChanged?.invoke(androidx.compose.ui.geometry.Rect(pos.x, pos.y, pos.x + sizePx.width, pos.y + sizePx.height))
                }
                .clip(RoundedCornerShape(24.dp))
                .combinedClickable(interactionSource = interaction, indication = null, onClick = onClick, onLongClick = onLongClick),
            contentAlignment = Alignment.CenterStart
        ) {
            Canvas(Modifier.matchParentSize()) {
                val corner = CornerRadius(size.height / 2f)

                // outer shadow
                drawRoundRect(
                    color = Color(0x88000000),
                    topLeft = Offset(0f, 2f),
                    size = size,
                    cornerRadius = corner
                )

                // green tactile pill body with vertical gloss
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFA8D86A), Color(0xFF7FBA45), Color(0xFF3E7F1F), Color(0xFF2E6A14))
                    ),
                    cornerRadius = corner
                )

                // inner top gloss highlight
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0x88FFFFFF), Color(0x18FFFFFF), Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.55f
                    ),
                    topLeft = Offset(3f, 2f),
                    size = Size(size.width - 6f, size.height * 0.55f),
                    cornerRadius = CornerRadius((size.height - 4f) / 2f)
                )
                // bottom inner shadow
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0x33000000)),
                        startY = size.height * 0.6f,
                        endY = size.height
                    ),
                    topLeft = Offset(2f, size.height * 0.6f),
                    size = Size(size.width - 4f, size.height * 0.4f),
                    cornerRadius = CornerRadius((size.height - 4f) / 2f)
                )

                // thin darker border
                drawRoundRect(
                    color = Color(0x991F4F10),
                    cornerRadius = corner,
                    style = Stroke(width = 1.dp.toPx())
                )
                // subtle top edge highlight
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0x88D7F2A8), Color(0x00FFFFFF))
                    ),
                    cornerRadius = corner,
                    style = Stroke(width = 1.dp.toPx())
                )

                if (pressDarken > 0f) {
                    drawRoundRect(color = Color.Black.copy(alpha = pressDarken), cornerRadius = corner)
                }
                if (dropHighlighted) {
                    drawRoundRect(color = Color(0x5533B5E5), cornerRadius = corner)
                }

                if (showCustom && iconBitmap != null) {
                    val iconSize = 26.dp.toPx()
                    val left = 16.dp.toPx()
                    val top = (size.height - iconSize) / 2f
                    drawImage(
                        image = iconBitmap,
                        dstOffset = IntOffset(left.toInt(), top.toInt()),
                        dstSize = IntSize(iconSize.toInt(), iconSize.toInt())
                    )
                } else if (showCustom) {
                    val iconCx = 30.dp.toPx()
                    val iconCy = size.height * 0.5f
                    val r = 10.dp.toPx()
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
                    val iconCx = size.width * 0.28f
                    val iconCy = size.height * 0.5f
                    drawHandsetIcon(iconCx, iconCy, size.height * 0.40f)
                }
            }

            if (showCustom) {
                Text(
                    text = label.ifBlank { "App" },
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 48.dp, end = 18.dp),
                    style = androidx.compose.ui.text.TextStyle(
                        shadow = Shadow(Color.Black.copy(alpha = 0.75f), offset = Offset(0f, 1.5f), blurRadius = 2f)
                    )
                )
            } else {
                Row(
                    modifier = Modifier.padding(start = 30.dp, end = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(Modifier.width(22.dp))
                    Text(
                        text = "Phone",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.2.sp,
                        style = androidx.compose.ui.text.TextStyle(
                            shadow = Shadow(Color.Black.copy(alpha = 0.75f), offset = Offset(0f, 1.5f), blurRadius = 2f)
                        )
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawHandsetIcon(cx: Float, cy: Float, size: Float) {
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
            brush = Brush.verticalGradient(listOf(Color(0xFFF2FFF0), Color(0xFFDDEFD8)), startY = top, endY = bottom)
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

