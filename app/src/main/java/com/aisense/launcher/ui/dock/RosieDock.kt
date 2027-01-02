package com.aisense.launcher.ui.dock

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow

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
    onPhoneBoundsChanged: ((Rect) -> Unit)? = null,
    phoneLabel: String = "Phone",
    phoneIcon: android.graphics.drawable.Drawable? = null,
    phoneIsCustomApp: Boolean = false,
    modifier: Modifier = Modifier
) {
    val navBars = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomInset = maxOf(navBars, 8.dp)

    // Geometry (dp above nav padding): edge 76dp, apex 114dp.
    val edgeAboveNav = 76.dp
    val apexAboveNav = 114.dp
    val topPadding = 34.dp // room above apex for pill overhang + indicator
    val dockDrawHeight = topPadding + apexAboveNav
    val totalHeight = dockDrawHeight + bottomInset

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val bottom = h
            val apexY = topPadding.toPx()
            val edgeY = topPadding.toPx() + (apexAboveNav - edgeAboveNav).toPx()

            val path = buildDockPath(w = w, bottom = bottom, edgeY = edgeY, apexY = apexY)

            // Soft dark drop shadow above curve.
            drawIntoCanvas { canvas ->
                val paint = Paint().apply {
                    color = Color.Transparent
                    asFrameworkPaint().apply {
                        isAntiAlias = true
                        setShadowLayer(
                            12.dp.toPx(),
                            0f,
                            (-2).dp.toPx(),
                            android.graphics.Color.argb(120, 0, 0, 0)
                        )
                    }
                }
                canvas.drawPath(path, paint)
            }

            // Deep piano-black/obsidian vertical gradient.
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF23262B),
                        0.45f to Color(0xFF0E1013),
                        1.0f to Color(0xFF050607)
                    ),
                    startY = apexY,
                    endY = bottom
                )
            )

            clipPath(path) {
                // Upper-half curved glass reflection band.
                val reflectionBottom = apexY + (bottom - apexY) * 0.55f
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0x14FFFFFF), Color(0x08FFFFFF), Color.Transparent),
                        startY = apexY,
                        endY = reflectionBottom
                    ),
                    topLeft = Offset(0f, apexY),
                    size = Size(w, (reflectionBottom - apexY).coerceAtLeast(0f))
                )

                // Subtle lower depth to keep obsidian base rich.
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0x66000000)),
                        startY = bottom - 52.dp.toPx(),
                        endY = bottom
                    ),
                    topLeft = Offset(0f, bottom - 52.dp.toPx()),
                    size = Size(w, 52.dp.toPx())
                )
            }

            // Top rim 1.5dp metallic silver-white bevel (#33FFFFFF edges -> #99FFFFFF center peak).
            val rimPath = buildDockTopRimPath(w = w, edgeY = edgeY, apexY = apexY)
            drawPath(
                path = rimPath,
                color = Color(0x55000000),
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = rimPath,
                brush = Brush.horizontalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0x33FFFFFF),
                        0.5f to Color(0x99FFFFFF),
                        1.0f to Color(0x33FFFFFF)
                    ),
                    startX = 0f,
                    endX = w
                ),
                style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
            )

            // Faint smoked-glass curved track + active glowing capsule indicator.
            drawPageIndicatorArc(
                pagerState = pagerState,
                pageCount = pageCount,
                width = w,
                edgeY = edgeY,
                apexY = apexY
            )
        }

        // Buttons row. Side icons float with dark glass above them.
        // Labels sit 6dp above nav inset (row bottom padding includes nav inset).
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, end = 16.dp, bottom = bottomInset + 6.dp)
                .height(76.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Box(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentAlignment = Alignment.BottomCenter
            ) {
                DockSideAction(
                    isLeft = true,
                    drawerOpen = drawerOpen,
                    onClick = onAllAppsClick
                )
            }

            Box(
                modifier = Modifier
                    .weight(1.4f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.TopCenter
            ) {
                // Center pill centered at highest arch crest (apex).
                PhonePill(
                    onClick = onPhoneClick,
                    onLongClick = onPhoneLongClick,
                    dropHighlighted = phoneDropHighlighted,
                    onBoundsChanged = onPhoneBoundsChanged,
                    label = phoneLabel,
                    customIcon = phoneIcon,
                    isCustomApp = phoneIsCustomApp,
                    modifier = Modifier.padding(top = (topPadding - 25.dp).coerceAtLeast(0.dp))
                )
            }

            Box(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentAlignment = Alignment.BottomCenter
            ) {
                DockSideAction(
                    isLeft = false,
                    drawerOpen = false,
                    onClick = onPersonalizeClick
                )
            }
        }
    }
}

private fun dockTopY(x: Float, width: Float, edgeY: Float, apexY: Float): Float {
    val normalized = ((x / width.coerceAtLeast(1f)) * 2f - 1f).coerceIn(-1f, 1f)
    val archCurve = cos(normalized * (PI.toFloat() / 2f)).pow(1.35f)
    return edgeY - (edgeY - apexY) * archCurve
}

private fun buildDockPath(w: Float, bottom: Float, edgeY: Float, apexY: Float): Path {
    val segments = 64
    return Path().apply {
        moveTo(0f, bottom)
        lineTo(0f, edgeY)
        for (i in 0..segments) {
            val x = w * i / segments.toFloat()
            val y = dockTopY(x, w, edgeY, apexY)
            lineTo(x, y)
        }
        lineTo(w, bottom)
        close()
    }
}

private fun buildDockTopRimPath(w: Float, edgeY: Float, apexY: Float): Path {
    val segments = 64
    return Path().apply {
        moveTo(0f, dockTopY(0f, w, edgeY, apexY))
        for (i in 1..segments) {
            val x = w * i / segments.toFloat()
            val y = dockTopY(x, w, edgeY, apexY)
            lineTo(x, y)
        }
    }
}

private fun DrawScope.drawPageIndicatorArc(
    pagerState: PagerState,
    pageCount: Int,
    width: Float,
    edgeY: Float,
    apexY: Float
) {
    val count = pageCount.coerceAtLeast(1)
    val trackInset = 8.dp.toPx() // follow topY - 8.dp
    val startX = width * 0.08f
    val endX = width * 0.92f
    val span = (endX - startX).coerceAtLeast(1f)
    val segments = 96

    fun curveY(x: Float): Float = dockTopY(x, width, edgeY, apexY) - trackInset

    // Faint smoked-glass curved track.
    for (i in 0 until segments) {
        val t0 = i / segments.toFloat()
        val t1 = (i + 1) / segments.toFloat()
        val x0 = startX + span * t0
        val x1 = startX + span * t1
        drawLine(
            color = Color(0x33FFFFFF),
            start = Offset(x0, curveY(x0)),
            end = Offset(x1, curveY(x1)),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // Active indicator: curved glowing white capsule segment.
    val activePos = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
        .coerceIn(0f, (count - 1).toFloat())
    val activeT = if (count == 1) 0.5f else activePos / (count - 1).toFloat()
    val arcWidth = (width * 0.88f / count.toFloat()).coerceIn(32.dp.toPx(), 72.dp.toPx())
    val centerX = startX + span * activeT
    val half = arcWidth / 2f
    val segStartX = (centerX - half).coerceIn(startX, endX)
    val segEndX = (centerX + half).coerceIn(startX, endX)
    val activeSegments = 36
    val activeSpan = (segEndX - segStartX).coerceAtLeast(1f)

    // Soft glow under capsule.
    for (i in 0 until activeSegments) {
        val t0 = i / activeSegments.toFloat()
        val t1 = (i + 1) / activeSegments.toFloat()
        val x0 = segStartX + activeSpan * t0
        val x1 = segStartX + activeSpan * t1
        drawLine(
            color = Color(0x55FFFFFF),
            start = Offset(x0, curveY(x0)),
            end = Offset(x1, curveY(x1)),
            strokeWidth = 8.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
    for (i in 0 until activeSegments) {
        val t0 = i / activeSegments.toFloat()
        val t1 = (i + 1) / activeSegments.toFloat()
        val x0 = segStartX + activeSpan * t0
        val x1 = segStartX + activeSpan * t1
        drawLine(
            color = Color(0xF2FFFFFF),
            start = Offset(x0, curveY(x0)),
            end = Offset(x1, curveY(x1)),
            strokeWidth = 5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun DockSideAction(
    isLeft: Boolean,
    drawerOpen: Boolean,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val iconColor = Color(0xFFF2F4F7)
    val label = if (isLeft) (if (drawerOpen) "Close" else "All apps") else "Personalize"

    Column(
        modifier = Modifier
            .size(width = 64.dp, height = 56.dp)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(34.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f

                // Pressed only: soft circular radial glow behind icon only (no box/border).
                if (pressed) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x2AFFFFFF), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = 28.dp.toPx()
                        ),
                        radius = 28.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                }

                if (isLeft) {
                    // Crisp filled upward/downward triangle above mini 2x2 grid icon (classic drawer emblem).
                    val tri = Path().apply {
                        if (!drawerOpen) {
                            // Upward triangle
                            moveTo(cx - 7.dp.toPx(), cy - 4.5.dp.toPx())
                            lineTo(cx, cy - 11.5.dp.toPx())
                            lineTo(cx + 7.dp.toPx(), cy - 4.5.dp.toPx())
                            close()
                        } else {
                            // Downward triangle for drawer "Close"
                            moveTo(cx - 7.dp.toPx(), cy - 11.5.dp.toPx())
                            lineTo(cx, cy - 4.5.dp.toPx())
                            lineTo(cx + 7.dp.toPx(), cy - 11.5.dp.toPx())
                            close()
                        }
                    }
                    // soft drop shadow
                    drawPath(tri, color = Color(0xAA000000), style = Stroke(width = 2.6.dp.toPx(), join = StrokeJoin.Round))
                    drawPath(tri, color = iconColor)
                    drawPath(tri, color = Color(0x66FFFFFF), style = Stroke(width = 0.8.dp.toPx(), join = StrokeJoin.Round))

                    // 2x2 mini grid icon below triangle
                    val dot = 4.2.dp.toPx()
                    val gap = 2.4.dp.toPx()
                    val gridW = dot * 2 + gap
                    val startX = cx - gridW / 2f
                    val startY = cy + 1.dp.toPx()
                    for (r in 0 until 2) {
                        for (c in 0 until 2) {
                            val dx = startX + c * (dot + gap)
                            val dy = startY + r * (dot + gap)
                            drawRoundRect(
                                color = Color(0x99000000),
                                topLeft = Offset(dx, dy + 1f),
                                size = Size(dot, dot),
                                cornerRadius = CornerRadius(1.1.dp.toPx(), 1.1.dp.toPx())
                            )
                            drawRoundRect(
                                color = iconColor,
                                topLeft = Offset(dx, dy),
                                size = Size(dot, dot),
                                cornerRadius = CornerRadius(1.1.dp.toPx(), 1.1.dp.toPx())
                            )
                        }
                    }
                } else {
                    // Floating 3D silver-white + emblem (24dp #F2F4F7 drop shadow).
                    val arm = 8.5.dp.toPx()
                    val stroke = 2.2.dp.toPx()
                    // drop shadow
                    drawLine(Color(0xAA000000), Offset(cx - arm, cy + 1.2f), Offset(cx + arm, cy + 1.2f), strokeWidth = stroke + 0.6f, cap = StrokeCap.Round)
                    drawLine(Color(0xAA000000), Offset(cx, cy - arm + 1.2f), Offset(cx, cy + arm + 1.2f), strokeWidth = stroke + 0.6f, cap = StrokeCap.Round)
                    // white plus
                    drawLine(iconColor, Offset(cx - arm, cy), Offset(cx + arm, cy), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(iconColor, Offset(cx, cy - arm), Offset(cx, cy + arm), strokeWidth = stroke, cap = StrokeCap.Round)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            color = Color(0xFFF0F2F5),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(
                shadow = Shadow(Color(0xAA000000), offset = Offset(0f, 1f), blurRadius = 2f)
            )
        )
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun PhonePill(
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    dropHighlighted: Boolean = false,
    onBoundsChanged: ((Rect) -> Unit)? = null,
    label: String = "Phone",
    customIcon: android.graphics.drawable.Drawable? = null,
    isCustomApp: Boolean = false,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressDarken by animateFloatAsState(if (pressed) 0.08f else 0f, label = "phonePress")
    val glossAlphaScale by animateFloatAsState(if (pressed) 0.72f else 1f, label = "phoneGloss")
    val density = LocalDensity.current
    val iconBitmap = remember(customIcon, isCustomApp) {
        if (!isCustomApp || customIcon == null) null
        else try {
            val sizePx = with(density) { 22.dp.roundToPx().coerceAtLeast(22) }
            customIcon.mutate().toBitmap(sizePx, sizePx).asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    val pillWidth = 156.dp
    val pillHeight = 50.dp
    val shape = RoundedCornerShape(50)

    Box(
        modifier = modifier
            .width(pillWidth)
            .height(pillHeight)
            .onGloballyPositioned { coords ->
                val pos = coords.positionInRoot()
                val sizePx = coords.size
                onBoundsChanged?.invoke(Rect(pos.x, pos.y, pos.x + sizePx.width, pos.y + sizePx.height))
            }
            .clip(shape)
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.matchParentSize()) {
            val corner = CornerRadius(size.height / 2f)

            // 6dp elevation shadow (soft)
            drawIntoCanvas { canvas ->
                val paint = Paint().apply {
                    color = Color.Transparent
                    asFrameworkPaint().apply {
                        isAntiAlias = true
                        setShadowLayer(
                            6.dp.toPx(),
                            0f,
                            3.dp.toPx(),
                            android.graphics.Color.argb(140, 0, 0, 0)
                        )
                    }
                }
                canvas.drawRoundRect(0f, 0f, size.width, size.height, corner.x, corner.y, paint)
            }

            // Fill: glossy dark smoked-charcoal #32363D top -> #17191D bottom
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF32363D), Color(0xFF17191D))
                ),
                cornerRadius = corner
            )

            // Subtle upper-half glass reflection gradient over top half.
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x38FFFFFF).copy(alpha = (0x38 / 255f) * glossAlphaScale),
                        Color(0x08FFFFFF).copy(alpha = (0x08 / 255f) * glossAlphaScale),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height * 0.50f
                ),
                topLeft = Offset(1f, 1f),
                size = Size(size.width - 2f, size.height * 0.50f),
                cornerRadius = CornerRadius((size.height - 2f) / 2f)
            )

            // Crisp 1dp outer silver-chrome rim (vertical gradient #80FFFFFF -> #26FFFFFF)
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0x80FFFFFF), Color(0x26FFFFFF))
                ),
                cornerRadius = corner,
                style = Stroke(width = 1.dp.toPx())
            )

            if (pressDarken > 0f) {
                drawRoundRect(color = Color.Black.copy(alpha = pressDarken), cornerRadius = corner)
            }
            if (dropHighlighted) {
                drawRoundRect(color = Color(0x3333B5E5), cornerRadius = corner)
                drawRoundRect(
                    color = Color(0xAA66D9EF),
                    cornerRadius = corner,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
        }

        // Centered content: icon + gap + label (vertically centered).
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(modifier = Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                if (isCustomApp && iconBitmap != null) {
                    androidx.compose.foundation.Image(
                        bitmap = iconBitmap,
                        contentDescription = label,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Canvas(Modifier.size(22.dp)) {
                        if (isCustomApp) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            drawRoundRect(
                                color = Color(0xFF607D8B),
                                topLeft = Offset(cx - 10.dp.toPx(), cy - 10.dp.toPx()),
                                size = Size(20.dp.toPx(), 20.dp.toPx()),
                                cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                            )
                            drawCircle(color = Color(0xFFECEFF1), radius = 4.dp.toPx(), center = Offset(cx, cy - 2.dp.toPx()))
                            drawRoundRect(
                                color = Color(0xFFECEFF1),
                                topLeft = Offset(cx - 5.dp.toPx(), cy + 2.dp.toPx()),
                                size = Size(10.dp.toPx(), 6.dp.toPx()),
                                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                            )
                        } else {
                            drawLimeHandsetIcon(
                                cx = size.width / 2f,
                                cy = size.height / 2f,
                                sizePx = size.minDimension
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (isCustomApp) label.ifBlank { "App" } else "Phone",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    shadow = Shadow(Color.Black.copy(alpha = 0.65f), offset = Offset(0f, 1f), blurRadius = 2f)
                )
            )
        }
    }
}

private fun DrawScope.drawLimeHandsetIcon(cx: Float, cy: Float, sizePx: Float) {
    val s = sizePx
    // Build a classic handset shape, then rotate 45 degrees (pointing up-right / classic dock angle).
    val bodyW = s * 0.28f
    val bodyH = s * 0.95f
    val capW = s * 0.46f
    val capH = s * 0.28f
    val left = cx - bodyW / 2f
    val right = cx + bodyW / 2f
    val top = cy - bodyH / 2f
    val bottom = cy + bodyH / 2f

    fun handsetPath(): Path = Path().apply {
        moveTo(cx - capW / 2f, top + capH * 0.35f)
        quadraticTo(cx - capW / 2f, top, cx, top)
        quadraticTo(cx + capW / 2f, top, cx + capW / 2f, top + capH * 0.35f)
        lineTo(cx + capW / 2f, top + capH)
        quadraticTo(cx + capW / 2f * 0.75f, top + capH * 1.05f, right, top + capH + s * 0.06f)
        cubicTo(right + s * 0.02f, cy - s * 0.15f, right + s * 0.02f, cy + s * 0.15f, right, bottom - capH - s * 0.06f)
        quadraticTo(cx + capW / 2f * 0.75f, bottom - capH * 1.05f, cx + capW / 2f, bottom - capH)
        lineTo(cx + capW / 2f, bottom - capH * 0.35f)
        quadraticTo(cx + capW / 2f, bottom, cx, bottom)
        quadraticTo(cx - capW / 2f, bottom, cx - capW / 2f, bottom - capH * 0.35f)
        lineTo(cx - capW / 2f, bottom - capH)
        quadraticTo(cx - capW / 2f * 0.75f, bottom - capH * 1.05f, left, bottom - capH - s * 0.06f)
        cubicTo(left - s * 0.02f, cy + s * 0.15f, left - s * 0.02f, cy - s * 0.15f, left, top + capH + s * 0.06f)
        quadraticTo(cx - capW / 2f * 0.75f, top + capH * 1.05f, cx - capW / 2f, top + capH)
        close()
    }

    drawIntoCanvas { canvas ->
        canvas.save()
        canvas.rotate(-45f, cx, cy)
        val path = handsetPath()
        // dark drop shadow
        drawPath(path, color = Color(0x99000000), style = Stroke(width = 1.8f))
        // glossy lime-green gradient #9CCC65 -> #558B2F
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFB7E07A), Color(0xFF9CCC65), Color(0xFF689F38), Color(0xFF558B2F)),
                startY = top,
                endY = bottom
            )
        )
        // thin white gloss highlight on upper curve
        val highlight = Path().apply {
            moveTo(cx - capW * 0.28f, top + capH * 0.18f)
            quadraticTo(cx - capW * 0.18f, top + s * 0.05f, cx, top + s * 0.04f)
            quadraticTo(cx + capW * 0.20f, top + s * 0.06f, cx + capW * 0.24f, top + capH * 0.30f)
            quadraticTo(cx + capW * 0.10f, top + capH * 0.16f, cx, top + capH * 0.14f)
            quadraticTo(cx - capW * 0.10f, top + capH * 0.16f, cx - capW * 0.28f, top + capH * 0.18f)
            close()
        }
        drawPath(highlight, color = Color(0xAAFFFFFF))
        // subtle inner shadow on receiver ends
        drawRoundRect(
            color = Color(0x22000000),
            topLeft = Offset(cx - capW * 0.26f, top + capH * 0.20f),
            size = Size(capW * 0.52f, capH * 0.22f),
            cornerRadius = CornerRadius(capH * 0.10f)
        )
        drawRoundRect(
            color = Color(0x22000000),
            topLeft = Offset(cx - capW * 0.26f, bottom - capH * 0.42f),
            size = Size(capW * 0.52f, capH * 0.22f),
            cornerRadius = CornerRadius(capH * 0.10f)
        )
        // edge
        drawPath(path, color = Color(0x33000000), style = Stroke(width = 0.8f))
        canvas.restore()
    }
}
