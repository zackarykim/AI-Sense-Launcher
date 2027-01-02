package com.aisense.launcher.ui.weather

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aisense.launcher.data.weather.WeatherKind
import com.aisense.launcher.data.weather.weatherKindFromCode
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WeatherCanvasIcon(
    conditionCode: Int,
    isDay: Boolean,
    modifier: Modifier = Modifier,
    width: Dp = 96.dp,
    height: Dp = 68.dp
) {
    Canvas(modifier = modifier.size(width = width, height = height)) {
        drawWeatherIcon(code = conditionCode, isDay = isDay, size = size)
    }
}

fun DrawScope.drawWeatherIcon(code: Int, isDay: Boolean, size: Size) {
    val kind = weatherKindFromCode(code, isDay)
    val cx = size.width * 0.55f
    val cy = size.height * 0.45f
    val r = size.minDimension * 0.22f

    when {
        // Clear
        code == 0 && isDay -> {
            drawSun(cx + r * 0.1f, cy, r * 1.05f)
        }
        code == 0 && !isDay -> {
            drawMoon(cx + r * 0.1f, cy, r * 1.0f)
        }
        // Partly cloudy (1-2): sun/moon + layered clouds
        code == 1 || code == 2 -> {
            if (isDay) drawSun(cx + r * 0.55f, cy - r * 0.35f, r * 0.95f) else drawMoon(cx + r * 0.55f, cy - r * 0.25f, r * 0.85f)
            drawCloud(cx - r * 0.1f, cy + r * 0.35f, r * 1.35f, alpha = 0.98f)
            if (code == 2) drawCloud(cx + r * 0.45f, cy + r * 0.05f, r * 0.95f, alpha = 0.82f, dark = true)
        }
        // Overcast (3): rich dimensional multi-layered cumulus cloud
        code == 3 -> {
            drawOvercastCloud(cx, cy + r * 0.05f, r * 1.45f)
        }
        kind == WeatherKind.FOG -> {
            drawCloud(cx, cy - r * 0.1f, r * 1.3f, alpha = 0.9f)
            drawFog(cx, cy + r * 0.7f, r * 1.4f)
        }
        kind == WeatherKind.RAIN -> {
            drawOvercastCloud(cx, cy - r * 0.05f, r * 1.4f)
            drawRain(cx, cy + r * 0.95f, r * 1.2f)
        }
        kind == WeatherKind.THUNDER -> {
            drawOvercastCloud(cx, cy - r * 0.1f, r * 1.45f)
            drawRain(cx, cy + r * 0.95f, r * 1.2f)
            drawLightning(cx + r * 0.1f, cy + r * 0.55f, r * 0.7f)
        }
        kind == WeatherKind.SNOW -> {
            drawOvercastCloud(cx, cy - r * 0.05f, r * 1.4f)
            drawSnow(cx, cy + r * 0.95f, r * 1.1f)
        }
        kind == WeatherKind.CLEAR_NIGHT -> {
            drawMoon(cx + r * 0.2f, cy - r * 0.1f, r * 0.95f)
            if (code >= 1) drawCloud(cx - r * 0.2f, cy + r * 0.35f, r * 1.2f, alpha = 0.85f)
        }
        kind == WeatherKind.SUNNY || kind == WeatherKind.UNKNOWN -> {
            if (isDay) drawSun(cx + r * 0.2f, cy - r * 0.2f, r) else drawMoon(cx + r * 0.2f, cy - r * 0.1f, r * 0.9f)
            if (code > 0) drawCloud(cx - r * 0.2f, cy + r * 0.35f, r * 1.25f, alpha = 0.95f)
        }
        else -> {
            if (isDay) drawSun(cx + r * 0.1f, cy, r) else drawMoon(cx + r * 0.1f, cy, r * 0.9f)
        }
    }
}

private fun DrawScope.drawSun(cx: Float, cy: Float, r: Float) {
    // glow
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0x88FFE57A), Color(0x33FFC94A), Color.Transparent),
            center = Offset(cx, cy), radius = r * 2.3f
        ),
        radius = r * 2.3f, center = Offset(cx, cy)
    )
    // rays
    for (i in 0 until 12) {
        val a = Math.toRadians((i * 30).toDouble())
        val inner = r * 1.15f
        val outer = r * if (i % 2 == 0) 1.9f else 1.55f
        drawLine(
            color = if (i % 2 == 0) Color(0xFFFFD86A) else Color(0xFFFFCC4A),
            start = Offset(cx + cos(a).toFloat() * inner, cy + sin(a).toFloat() * inner),
            end = Offset(cx + cos(a).toFloat() * outer, cy + sin(a).toFloat() * outer),
            strokeWidth = if (i % 2 == 0) 2.6.dp.toPx() else 1.8.dp.toPx(),
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
    // sun body
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFFFF6A8), Color(0xFFFFD24A), Color(0xFFFF9800)),
            center = Offset(cx - r * 0.2f, cy - r * 0.2f), radius = r * 1.2f
        ),
        radius = r, center = Offset(cx, cy)
    )
    // highlight
    drawCircle(Color(0x77FFFFFF), radius = r * 0.45f, center = Offset(cx - r * 0.25f, cy - r * 0.25f))
}

private fun DrawScope.drawMoon(cx: Float, cy: Float, r: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFF7F7EE), Color(0xFFDCDCCF), Color(0xFFB8B8A8)),
            center = Offset(cx - r * 0.2f, cy - r * 0.2f), radius = r
        ),
        radius = r, center = Offset(cx, cy)
    )
    // crescent cut
    drawCircle(Color(0xFF171D28), radius = r * 0.82f, center = Offset(cx + r * 0.42f, cy - r * 0.15f))
    // glow
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0x33FFFFEE), Color.Transparent), center = Offset(cx, cy), radius = r * 1.8f),
        radius = r * 1.8f, center = Offset(cx, cy)
    )
}

private fun DrawScope.drawCloud(cx: Float, cy: Float, r: Float, alpha: Float = 1f, dark: Boolean = false) {
    val highlight = if (dark) Color(0xFFE0E6EC) else Color(0xFFFFFFFF)
    val body = if (dark) Color(0xFFB8C4CF) else Color(0xFFCFD8DC)
    val underside = if (dark) Color(0xFF7E8B96) else Color(0xFF90A4AE)
    fun c(color: Color) = color.copy(alpha = (color.alpha * alpha).coerceIn(0f, 1f))

    // underside shadow
    drawOval(c(underside), topLeft = Offset(cx - r, cy - r * 0.15f), size = Size(r * 2.05f, r * 0.9f))
    // body puffs
    drawCircle(brush = Brush.radialGradient(listOf(c(highlight), c(body)), center = Offset(cx - r * 0.45f, cy - r * 0.1f), radius = r * 0.7f),
        radius = r * 0.64f, center = Offset(cx - r * 0.45f, cy - r * 0.02f))
    drawCircle(brush = Brush.radialGradient(listOf(c(highlight), c(body)), center = Offset(cx, cy - r * 0.28f), radius = r * 0.82f),
        radius = r * 0.76f, center = Offset(cx, cy - r * 0.16f))
    drawCircle(brush = Brush.radialGradient(listOf(c(highlight), c(body)), center = Offset(cx + r * 0.52f, cy - r * 0.06f), radius = r * 0.66f),
        radius = r * 0.60f, center = Offset(cx + r * 0.52f, cy + r * 0.02f))
    // body fill
    drawOval(c(body), topLeft = Offset(cx - r * 0.88f, cy - r * 0.08f), size = Size(r * 1.86f, r * 0.72f))
    // highlight
    drawOval(c(Color.White.copy(alpha = 0.55f * alpha)), topLeft = Offset(cx - r * 0.45f, cy - r * 0.38f), size = Size(r * 0.95f, r * 0.36f))
}

// Overcast (3): rich dimensional multi-layered cumulus cloud (#FFFFFF highlight, #CFD8DC body, #607D8B underside shadow)
private fun DrawScope.drawOvercastCloud(cx: Float, cy: Float, r: Float) {
    val highlight = Color(0xFFFFFFFF)
    val body = Color(0xFFCFD8DC)
    val underside = Color(0xFF607D8B)
    val darkBody = Color(0xFFB0BEC5)

    // back layer (darker, offset)
    drawCircle(brush = Brush.radialGradient(listOf(darkBody, underside), center = Offset(cx + r * 0.35f, cy - r * 0.15f), radius = r * 0.85f),
        radius = r * 0.78f, center = Offset(cx + r * 0.35f, cy - r * 0.08f))
    drawOval(underside.copy(alpha = 0.95f), topLeft = Offset(cx - r * 0.75f, cy + r * 0.05f), size = Size(r * 1.9f, r * 0.78f))

    // mid/body layer
    drawCircle(brush = Brush.radialGradient(listOf(highlight, body), center = Offset(cx - r * 0.45f, cy - r * 0.05f), radius = r * 0.75f),
        radius = r * 0.68f, center = Offset(cx - r * 0.45f, cy))
    drawCircle(brush = Brush.radialGradient(listOf(highlight, body), center = Offset(cx, cy - r * 0.30f), radius = r * 0.9f),
        radius = r * 0.82f, center = Offset(cx, cy - r * 0.18f))
    drawCircle(brush = Brush.radialGradient(listOf(body, darkBody), center = Offset(cx + r * 0.55f, cy - r * 0.02f), radius = r * 0.7f),
        radius = r * 0.64f, center = Offset(cx + r * 0.55f, cy + r * 0.04f))

    // front body fill
    drawOval(body, topLeft = Offset(cx - r * 0.95f, cy - r * 0.05f), size = Size(r * 1.95f, r * 0.74f))

    // top highlights
    drawOval(Color.White.copy(alpha = 0.85f), topLeft = Offset(cx - r * 0.55f, cy - r * 0.42f), size = Size(r * 1.0f, r * 0.38f))
    drawCircle(Color.White.copy(alpha = 0.55f), radius = r * 0.22f, center = Offset(cx - r * 0.15f, cy - r * 0.18f))

    // underside shadow band
    drawOval(underside.copy(alpha = 0.55f), topLeft = Offset(cx - r * 0.7f, cy + r * 0.25f), size = Size(r * 1.45f, r * 0.28f))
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
            Color(0xBFC2CFD8),
            start = Offset(cx - w / 2f, y),
            end = Offset(cx + w / 2f, y),
            strokeWidth = 3.5.dp.toPx(),
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}
