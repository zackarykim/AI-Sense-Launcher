package com.aisense.launcher.ui.weather

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.aisense.launcher.data.weather.WeatherKind
import com.aisense.launcher.data.weather.weatherKindFromCode
import kotlin.math.cos
import kotlin.math.sin

fun DrawScope.drawWeatherIcon(code: Int, isDay: Boolean, size: Size) {
    val kind = weatherKindFromCode(code, isDay)
    val cx = size.width * 0.55f
    val cy = size.height * 0.45f
    val r = size.minDimension * 0.22f

    // Sun / moon behind
    when (kind) {
        WeatherKind.SUNNY, WeatherKind.UNKNOWN -> {
            drawSun(cx + r * 0.2f, cy - r * 0.2f, r)
            if (code >= 1) drawCloud(cx - r * 0.2f, cy + r * 0.35f, r * 1.25f, alpha = 0.95f)
        }
        WeatherKind.CLEAR_NIGHT -> {
            drawMoon(cx + r * 0.2f, cy - r * 0.1f, r * 0.9f)
            if (code >= 1) drawCloud(cx - r * 0.2f, cy + r * 0.35f, r * 1.2f, alpha = 0.85f)
        }
        WeatherKind.CLOUDY -> {
            drawCloud(cx - r * 0.1f, cy + r * 0.1f, r * 1.4f, alpha = 1f)
            drawCloud(cx + r * 0.5f, cy - r * 0.2f, r * 1.0f, alpha = 0.75f, dark = true)
        }
        WeatherKind.RAIN, WeatherKind.THUNDER -> {
            drawCloud(cx, cy - r * 0.05f, r * 1.45f, alpha = 1f, dark = true)
            drawRain(cx, cy + r * 0.9f, r * 1.2f)
            if (kind == WeatherKind.THUNDER) drawLightning(cx + r * 0.1f, cy + r * 0.55f, r * 0.7f)
        }
        WeatherKind.SNOW -> {
            drawCloud(cx, cy - r * 0.05f, r * 1.45f, alpha = 1f)
            drawSnow(cx, cy + r * 0.95f, r * 1.1f)
        }
        WeatherKind.FOG -> {
            drawCloud(cx, cy - r * 0.1f, r * 1.3f, alpha = 0.8f)
            drawFog(cx, cy + r * 0.7f, r * 1.4f)
        }
    }
}

private fun DrawScope.drawSun(cx: Float, cy: Float, r: Float) {
    // glow
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0x77FFE57A), Color(0x22FFC94A), Color.Transparent),
            center = Offset(cx, cy), radius = r * 2.2f
        ),
        radius = r * 2.2f, center = Offset(cx, cy)
    )
    // rays
    for (i in 0 until 12) {
        val a = Math.toRadians((i * 30).toDouble())
        val inner = r * 1.15f
        val outer = r * if (i % 2 == 0) 1.85f else 1.55f
        drawLine(
            color = if (i % 2 == 0) Color(0xFFFFD86A) else Color(0xFFFFCC4A),
            start = Offset(cx + cos(a).toFloat() * inner, cy + sin(a).toFloat() * inner),
            end = Offset(cx + cos(a).toFloat() * outer, cy + sin(a).toFloat() * outer),
            strokeWidth = if (i % 2 == 0) 2.5.dp.toPx() else 1.8.dp.toPx(),
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
    // sun body
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFFFF3A3), Color(0xFFFFC233), Color(0xFFFF8A00)),
            center = Offset(cx - r * 0.2f, cy - r * 0.2f), radius = r * 1.2f
        ),
        radius = r, center = Offset(cx, cy)
    )
    // highlight
    drawCircle(Color(0x66FFFFFF), radius = r * 0.45f, center = Offset(cx - r * 0.25f, cy - r * 0.25f))
}

private fun DrawScope.drawMoon(cx: Float, cy: Float, r: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFF4F4E6), Color(0xFFDADACC), Color(0xFFBEBEAE)),
            center = Offset(cx - r * 0.2f, cy - r * 0.2f), radius = r
        ),
        radius = r, center = Offset(cx, cy)
    )
    // crescent cut
    drawCircle(Color(0xFF1A2030), radius = r * 0.82f, center = Offset(cx + r * 0.42f, cy - r * 0.15f))
    // glow
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0x2AFFFFEE), Color.Transparent), center = Offset(cx, cy), radius = r * 1.8f),
        radius = r * 1.8f, center = Offset(cx, cy)
    )
}

private fun DrawScope.drawCloud(cx: Float, cy: Float, r: Float, alpha: Float = 1f, dark: Boolean = false) {
    val base = if (dark) Color(0xFFD7DEE5) else Color(0xFFFFFFFF)
    val mid = if (dark) Color(0xFFAAB6C2) else Color(0xFFDCE3EA)
    val shadow = if (dark) Color(0xFF7F8D99) else Color(0xFFAEBBC7)
    fun c(color: Color) = color.copy(alpha = color.alpha * alpha)

    // shadow/base
    drawOval(c(shadow).copy(alpha = c(shadow).alpha * 0.9f), topLeft = Offset(cx - r, cy - r * 0.25f), size = Size(r * 2f, r * 0.85f))
    // puffs
    drawCircle(brush = Brush.radialGradient(listOf(c(base), c(mid)), center = Offset(cx - r * 0.45f, cy - r * 0.1f), radius = r * 0.65f),
        radius = r * 0.62f, center = Offset(cx - r * 0.45f, cy - r * 0.05f))
    drawCircle(brush = Brush.radialGradient(listOf(c(base), c(mid)), center = Offset(cx, cy - r * 0.25f), radius = r * 0.75f),
        radius = r * 0.72f, center = Offset(cx, cy - r * 0.15f))
    drawCircle(brush = Brush.radialGradient(listOf(c(base), c(mid)), center = Offset(cx + r * 0.5f, cy - r * 0.05f), radius = r * 0.6f),
        radius = r * 0.58f, center = Offset(cx + r * 0.5f, cy))
    // body fill
    drawOval(c(base), topLeft = Offset(cx - r * 0.85f, cy - r * 0.15f), size = Size(r * 1.8f, r * 0.72f))
    // highlight
    drawOval(c(Color.White.copy(alpha = 0.45f * alpha)), topLeft = Offset(cx - r * 0.45f, cy - r * 0.35f), size = Size(r * 0.9f, r * 0.35f))
}

private fun DrawScope.drawRain(cx: Float, cy: Float, width: Float) {
    val drops = listOf(-0.35f, -0.1f, 0.15f, 0.4f, -0.55f)
    drops.forEachIndexed { i, dx ->
        val x = cx + dx * width
        val y = cy + (i % 3) * 8f
        drawLine(
            color = Color(0xFFA9D7FF),
            start = Offset(x, y),
            end = Offset(x - 4f, y + 18f),
            strokeWidth = 2.2.dp.toPx(),
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}

private fun DrawScope.drawLightning(cx: Float, cy: Float, h: Float) {
    val path = Path().apply {
        moveTo(cx, cy - h * 0.5f)
        lineTo(cx - h * 0.18f, cy)
        lineTo(cx + h * 0.05f, cy - h * 0.05f)
        lineTo(cx - h * 0.12f, cy + h * 0.55f)
        lineTo(cx + h * 0.22f, cy - h * 0.02f)
        lineTo(cx + h * 0.02f, cy + h * 0.02f)
        close()
    }
    drawPath(path, Color(0xFFFFF59A))
    drawPath(path, Color(0xFFFFD86A), style = Stroke(width = 1.5f))
}

private fun DrawScope.drawSnow(cx: Float, cy: Float, width: Float) {
    val pts = listOf(-0.4f to 0f, -0.1f to 10f, 0.2f to 2f, 0.45f to 14f, -0.25f to 18f)
    pts.forEach { (dx, dy) ->
        drawCircle(Color(0xEEFFFFFF), radius = 3.5f, center = Offset(cx + dx * width, cy + dy))
        drawCircle(Color(0x88D0E8FF), radius = 5.5f, center = Offset(cx + dx * width, cy + dy))
    }
}

private fun DrawScope.drawFog(cx: Float, cy: Float, width: Float) {
    for (i in 0..2) {
        val y = cy + i * 10f
        val w = width * (1f - i * 0.1f)
        drawLine(
            Color(0xAFC2CFD8),
            start = Offset(cx - w / 2f, y),
            end = Offset(cx + w / 2f, y),
            strokeWidth = 3.5.dp.toPx(),
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}

