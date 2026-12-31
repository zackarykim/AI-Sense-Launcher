package com.aisense.launcher.ui.weather

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.aisense.launcher.data.weather.WeatherKind
import kotlinx.coroutines.delay
import kotlin.math.*
import kotlin.random.Random

@Composable
fun WeatherUnlockOverlay(
    kind: WeatherKind?,
    nonce: Long,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (kind == null || kind == WeatherKind.UNKNOWN) return

    val progress = remember { Animatable(0f) }
    LaunchedEffect(nonce, kind) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 3000, easing = LinearEasing))
        onFinished()
    }

    val p = progress.value
    // Non-blocking: no pointerInput modifiers at all, so touches pass through.
    Canvas(modifier = modifier.fillMaxSize()) {
        when (kind) {
            WeatherKind.RAIN, WeatherKind.THUNDER -> drawRainOverlay(p)
            WeatherKind.SUNNY, WeatherKind.CLEAR_NIGHT -> drawSunnyOverlay(p)
            WeatherKind.CLOUDY, WeatherKind.FOG -> drawCloudyOverlay(p)
            WeatherKind.SNOW -> drawSnowOverlay(p)
            WeatherKind.UNKNOWN -> {}
        }
    }
}

// ---------------- RAIN + WIPERS ----------------

private data class Drop(var x: Float, var y: Float, var r: Float, var age: Float)

private val rainDrops = List(140) {
    Drop(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 6f + 3f, Random.nextFloat())
}

private fun DrawScope.drawRainOverlay(p: Float) {
    val w = size.width
    val h = size.height
    val fade = overlayFade(p)

    // darken slightly for storm feel
    drawRect(Color(0x22001020), size = size)

    // Wiper pivots at bottom corners
    val leftPivot = Offset(w * 0.08f, h * 0.92f)
    val rightPivot = Offset(w * 0.92f, h * 0.92f)
    val bladeLen = w * 0.62f

    // Wiper angle sweep: rest below screen, sweep up and back over 3s
    // phase 0..1 -> sweep up then down
    val sweep = wiperSweep(p) // 0 = resting, 1 = fully swept
    val leftAngle = -PI.toFloat() / 2f - 0.15f + sweep * 1.25f   // radians, pointing up-left to up-right
    val rightAngle = -PI.toFloat() / 2f + 0.15f - sweep * 1.25f

    // Update/draw droplets. A droplet is "cleared" if it falls inside either wiper's swept angular path.
    for (drop in rainDrops) {
        // animate downward drift
        val dy = ((drop.y + p * 0.35f + drop.age * 0.2f) % 1f)
        val dx = (drop.x + sin((p + drop.age) * 3f) * 0.01f + 1f) % 1f
        val px = dx * w
        val py = dy * h

        val clearedByLeft = isClearedByWiper(px, py, leftPivot, bladeLen, -PI.toFloat() / 2f - 0.15f, leftAngle)
        val clearedByRight = isClearedByWiper(px, py, rightPivot, bladeLen, rightAngle, -PI.toFloat() / 2f + 0.15f)

        if (!clearedByLeft && !clearedByRight) {
            drawDroplet(Offset(px, py), drop.r * (0.8f + 0.4f * sin(drop.age * 10f)), fade)
        }
    }

    // Rain streaks
    val streakCount = 90
    for (i in 0 until streakCount) {
        val seed = i * 1337
        val rx = ((seed % 1000) / 1000f + p * 0.08f) % 1f
        val ry = ((seed / 1000 % 1000) / 1000f + p * 1.4f) % 1f
        val x = rx * w
        val y = ry * h
        drawLine(
            color = Color(0x55A8D4FF).copy(alpha = 0.25f * fade),
            start = Offset(x, y),
            end = Offset(x - 8f, y + 28f),
            strokeWidth = 1.8f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }

    // Draw wiper blades
    drawWiper(leftPivot, bladeLen, leftAngle, fade, mirror = false)
    drawWiper(rightPivot, bladeLen, rightAngle, fade, mirror = true)

    // Water smear on wiped area hint
    drawWipeSheen(leftPivot, bladeLen, -PI.toFloat() / 2f - 0.15f, leftAngle, fade)
    drawWipeSheen(rightPivot, bladeLen, rightAngle, -PI.toFloat() / 2f + 0.15f, fade)
}

private fun wiperSweep(p: Float): Float {
    // 0-0.15: pause, 0.15-0.55: sweep up, 0.55-0.65 pause, 0.65-1.0: sweep down
    return when {
        p < 0.15f -> 0f
        p < 0.55f -> easeInOut((p - 0.15f) / 0.40f)
        p < 0.65f -> 1f
        else -> 1f - easeInOut((p - 0.65f) / 0.35f)
    }
}

private fun isClearedByWiper(
    px: Float, py: Float,
    pivot: Offset,
    bladeLen: Float,
    startAngle: Float,
    endAngle: Float
): Boolean {
    val dx = px - pivot.x
    val dy = py - pivot.y
    val dist = sqrt(dx * dx + dy * dy)
    if (dist > bladeLen + 20f || dist < 20f) return false
    // angle in same coordinate space (atan2 uses y down in screen coords which matches our drawing)
    val angle = atan2(dy, dx)
    val minA = min(startAngle, endAngle)
    val maxA = max(startAngle, endAngle)
    // include a small margin behind the blade
    return angle in minA..maxA
}

private fun DrawScope.drawDroplet(center: Offset, radius: Float, fade: Float) {
    // refracting droplet look
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0x66D8EEFF), Color(0x33A8C8E8), Color(0x1188AACC)),
            center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f),
            radius = radius
        ),
        radius = radius,
        center = center,
        alpha = fade
    )
    drawCircle(
        color = Color(0xAAFFFFFF),
        radius = radius * 0.25f,
        center = Offset(center.x - radius * 0.3f, center.y - radius * 0.35f),
        alpha = fade
    )
    drawCircle(
        color = Color(0x55FFFFFF),
        radius = radius,
        center = center,
        style = Stroke(width = 0.8f),
        alpha = fade
    )
}

private fun DrawScope.drawWiper(pivot: Offset, length: Float, angleRad: Float, fade: Float, mirror: Boolean) {
    val end = Offset(pivot.x + cos(angleRad) * length, pivot.y + sin(angleRad) * length)
    // arm
    drawLine(
        color = Color(0xCC2A2D32),
        start = pivot,
        end = end,
        strokeWidth = 10f,
        cap = androidx.compose.ui.graphics.StrokeCap.Round,
        alpha = fade
    )
    drawLine(
        color = Color(0xFF5A5F66),
        start = pivot,
        end = end,
        strokeWidth = 5f,
        cap = androidx.compose.ui.graphics.StrokeCap.Round,
        alpha = fade
    )
    // blade rubber
    val bladeStart = Offset(pivot.x + cos(angleRad) * length * 0.25f, pivot.y + sin(angleRad) * length * 0.25f)
    drawLine(
        color = Color(0xDD1A1C1F),
        start = bladeStart,
        end = end,
        strokeWidth = 14f,
        cap = androidx.compose.ui.graphics.StrokeCap.Round,
        alpha = fade
    )
    drawLine(
        color = Color(0x88A8D0EE),
        start = bladeStart,
        end = end,
        strokeWidth = 3f,
        cap = androidx.compose.ui.graphics.StrokeCap.Round,
        alpha = fade * 0.6f
    )
    // pivot cap
    drawCircle(Color(0xFF3A3E44), radius = 12f, center = pivot, alpha = fade)
    drawCircle(Color(0xFF7A8088), radius = 6f, center = pivot, alpha = fade)
}

private fun DrawScope.drawWipeSheen(pivot: Offset, length: Float, start: Float, end: Float, fade: Float) {
    val minA = min(start, end)
    val maxA = max(start, end)
    if (abs(maxA - minA) < 0.01f) return
    val path = Path().apply {
        moveTo(pivot.x, pivot.y)
        val steps = 24
        for (i in 0..steps) {
            val a = minA + (maxA - minA) * i / steps
            lineTo(pivot.x + cos(a) * length, pivot.y + sin(a) * length)
        }
        close()
    }
    drawPath(path, color = Color(0x0CAAD4FF), alpha = fade)
}

// ---------------- SUNNY ----------------

private fun DrawScope.drawSunnyOverlay(p: Float) {
    val w = size.width
    val h = size.height
    val fade = overlayFade(p)

    // warm amber wash
    drawRect(
        brush = Brush.linearGradient(
            listOf(Color(0x33FFCC66).copy(alpha = 0.2f * fade), Color.Transparent, Color(0x11FFE0A0).copy(alpha = 0.1f * fade)),
            start = Offset(w, 0f),
            end = Offset(0f, h)
        )
    )

    // diagonal light rays from top-right
    val rayOrigin = Offset(w * 0.92f, -h * 0.05f)
    for (i in 0 until 7) {
        val baseAngle = PI.toFloat() * 0.55f + i * 0.08f
        val spread = 0.035f
        val len = h * 1.4f
        val path = Path().apply {
            moveTo(rayOrigin.x, rayOrigin.y)
            lineTo(rayOrigin.x + cos(baseAngle - spread) * len, rayOrigin.y + sin(baseAngle - spread) * len)
            lineTo(rayOrigin.x + cos(baseAngle + spread) * len, rayOrigin.y + sin(baseAngle + spread) * len)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.radialGradient(
                listOf(Color(0x55FFE89A).copy(alpha = 0.35f * fade), Color.Transparent),
                center = rayOrigin,
                radius = len
            ),
            blendMode = BlendMode.Screen
        )
    }

    // lens flare bokeh circles drifting
    val bokehs = listOf(
        Triple(0.75f, 0.18f, 38f), Triple(0.62f, 0.32f, 22f), Triple(0.48f, 0.48f, 56f),
        Triple(0.35f, 0.58f, 16f), Triple(0.22f, 0.72f, 28f), Triple(0.82f, 0.42f, 14f)
    )
    bokehs.forEachIndexed { i, (bx, by, r) ->
        val drift = sin((p * 2f + i) * 1.2f) * 18f
        val cx = bx * w + drift
        val cy = by * h + cos((p + i) * 0.8f) * 10f
        drawCircle(
            color = Color(0x44FFE8A0).copy(alpha = 0.18f * fade),
            radius = r,
            center = Offset(cx, cy),
            blendMode = BlendMode.Screen
        )
        drawCircle(
            color = Color(0x66FFF6CC).copy(alpha = 0.12f * fade),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = 1.5f),
            blendMode = BlendMode.Screen
        )
    }

    // bright sun hotspot
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0x88FFF8D0).copy(alpha = 0.5f * fade), Color(0x22FFD060).copy(alpha = 0.15f * fade), Color.Transparent),
            center = rayOrigin, radius = w * 0.35f
        ),
        radius = w * 0.35f,
        center = rayOrigin,
        blendMode = BlendMode.Screen
    )
}

// ---------------- CLOUDY / FOG ----------------

private fun DrawScope.drawCloudyOverlay(p: Float) {
    val w = size.width
    val h = size.height
    val fade = overlayFade(p)

    // mist banks drifting horizontally across upper third
    for (i in 0 until 5) {
        val baseY = h * (0.05f + i * 0.08f)
        val drift = (p * (40f + i * 18f) * if (i % 2 == 0) 1f else -1f)
        val alpha = (0.10f - i * 0.012f).coerceAtLeast(0.03f) * fade
        val path = Path().apply {
            val startX = -w * 0.2f + drift
            moveTo(startX, baseY)
            cubicTo(startX + w * 0.25f, baseY - 30f, startX + w * 0.45f, baseY + 25f, startX + w * 0.7f, baseY - 10f)
            cubicTo(startX + w * 0.9f, baseY - 35f, startX + w * 1.1f, baseY + 15f, startX + w * 1.5f, baseY)
            lineTo(startX + w * 1.5f, baseY + 90f)
            lineTo(startX, baseY + 90f)
            close()
        }
        drawPath(path, color = Color(0xFFD8E2EC).copy(alpha = alpha))
        drawPath(path, color = Color(0xFFB8C6D4).copy(alpha = alpha * 0.4f), style = Stroke(width = 1.5f))
    }

    // overall soft haze
    drawRect(Color(0x18C8D6E2).copy(alpha = fade * 0.18f))
}

// ---------------- SNOW ----------------

private data class Flake(val x: Float, val y: Float, val r: Float, val speed: Float, val sway: Float, val phase: Float)
private val snowFlakes = List(90) {
    Flake(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 4f + 2f, Random.nextFloat() * 0.4f + 0.2f, Random.nextFloat() * 20f + 8f, Random.nextFloat() * 6.28f)
}

private fun DrawScope.drawSnowOverlay(p: Float) {
    val w = size.width
    val h = size.height
    val fade = overlayFade(p)

    // cool tint
    drawRect(Color(0x10305070).copy(alpha = fade * 0.12f))

    for (flake in snowFlakes) {
        val y = ((flake.y + p * flake.speed) % 1.05f) * h
        val x = (flake.x * w + sin(p * 4f + flake.phase) * flake.sway + w) % w
        val alpha = (0.55f + (flake.r / 6f) * 0.35f) * fade
        drawCircle(Color.White.copy(alpha = alpha.coerceIn(0f, 1f)), radius = flake.r, center = Offset(x, y))
        // soft glow
        drawCircle(Color(0x88D8EEFF).copy(alpha = alpha * 0.35f), radius = flake.r * 2.2f, center = Offset(x, y))
    }

    // Frosty rim accumulation along top edge of white flip-clock tiles.
    // The clock sits in the upper-middle area; we draw a frosty rim around that region.
    val clockTop = h * 0.12f
    val clockLeft = w * 0.06f
    val clockRight = w * 0.94f
    val rimHeight = 10f * (0.3f + 0.7f * (p / 0.6f).coerceIn(0f, 1f)) * fade
    val melt = ((p - 0.7f) / 0.3f).coerceIn(0f, 1f)
    val rimAlpha = (0.75f * (1f - melt * 0.7f)) * fade

    // top rim
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(Color.White.copy(alpha = rimAlpha), Color(0xCCEEF6FF).copy(alpha = rimAlpha * 0.4f), Color.Transparent),
            startY = clockTop - rimHeight, endY = clockTop + 6f
        ),
        topLeft = Offset(clockLeft, clockTop - rimHeight),
        size = Size(clockRight - clockLeft, rimHeight + 6f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f)
    )
    // small icy bumps
    for (i in 0 until 18) {
        val bx = clockLeft + (clockRight - clockLeft) * (i / 17f)
        val br = (3f + (i % 3) * 1.5f) * (1f - melt * 0.5f)
        drawCircle(Color.White.copy(alpha = rimAlpha * 0.8f), radius = br, center = Offset(bx, clockTop - rimHeight * 0.4f))
    }
}

private fun overlayFade(p: Float): Float = when {
    p < 0.08f -> p / 0.08f
    p > 0.82f -> (1f - p) / 0.18f
    else -> 1f
}

private fun easeInOut(t: Float): Float = t * t * (3f - 2f * t)

