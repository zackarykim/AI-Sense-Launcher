package com.htc.launcher.ui.personalize

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import coil.compose.rememberAsyncImagePainter
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ProceduralWallpaper(name: String, modifier: Modifier = Modifier, systemUri: String? = null) {
    if (name == "system" && !systemUri.isNullOrBlank()) {
        Image(
            painter = rememberAsyncImagePainter(model = Uri.parse(systemUri)),
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
        return
    }
    when (name) {
        "carbon_fiber" -> CarbonFiberWallpaper(modifier)
        "sense_grass" -> SenseGrassWallpaper(modifier)
        else -> HtcStreaksWallpaper(modifier) // htc_streaks default
    }
}

@Composable
fun HtcStreaksWallpaper(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF0A1A10), Color(0xFF102818), Color(0xFF0A1A10))
            )
        )
        val w = size.width
        val h = size.height
        // flowing green streaks
        for (i in 0 until 10) {
            val yBase = h * (0.15f + i * 0.08f)
            val path = Path().apply {
                moveTo(-20f, yBase)
                cubicTo(w * 0.25f, yBase - 60f - i * 8f, w * 0.55f, yBase + 70f + i * 6f, w + 20f, yBase - 20f)
                lineTo(w + 20f, yBase + 40f)
                cubicTo(w * 0.55f, yBase + 110f + i * 6f, w * 0.25f, yBase - 20f - i * 8f, -20f, yBase + 40f)
                close()
            }
            val alpha = (0.10f - i * 0.006f).coerceAtLeast(0.02f)
            drawPath(path, Color(0xFF7CB342).copy(alpha = alpha))
            drawPath(path, Color(0xFFA5D66A).copy(alpha = alpha * 0.35f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f))
        }
        // subtle glow
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0x338BC34A), Color.Transparent),
                center = Offset(w * 0.7f, h * 0.35f),
                radius = w * 0.6f
            ),
            radius = w * 0.6f,
            center = Offset(w * 0.7f, h * 0.35f)
        )
    }
}

@Composable
fun CarbonFiberWallpaper(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(Color(0xFF141618))
        val step = 18f
        var y = 0f
        var row = 0
        while (y < size.height + step) {
            var x = 0f
            val offset = if (row % 2 == 0) 0f else step / 2f
            while (x < size.width + step) {
                val dark = ((x / step).toInt() + row) % 2 == 0
                drawRect(
                    color = if (dark) Color(0xFF1C1F23) else Color(0xFF111315),
                    topLeft = Offset(x - offset, y),
                    size = androidx.compose.ui.geometry.Size(step - 1f, step - 1f)
                )
                x += step
            }
            y += step
            row++
        }
        // vignette
        drawRect(
            brush = Brush.radialGradient(
                listOf(Color.Transparent, Color(0xAA000000)),
                center = Offset(size.width / 2f, size.height * 0.45f),
                radius = size.width * 0.9f
            )
        )
    }
}

@Composable
fun SenseGrassWallpaper(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF6BB7E8), Color(0xFF9BD3F5), Color(0xFF7EC86A), Color(0xFF4E9A3A))
            )
        )
        val w = size.width
        val h = size.height
        // sun glow
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0x66FFF59D), Color.Transparent),
                center = Offset(w * 0.75f, h * 0.18f),
                radius = w * 0.35f
            ),
            radius = w * 0.35f,
            center = Offset(w * 0.75f, h * 0.18f)
        )
        // hills
        val hill = Path().apply {
            moveTo(0f, h * 0.72f)
            cubicTo(w * 0.2f, h * 0.65f, w * 0.45f, h * 0.78f, w * 0.7f, h * 0.68f)
            cubicTo(w * 0.85f, h * 0.62f, w * 0.95f, h * 0.66f, w, h * 0.64f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        drawPath(hill, Color(0xFF5AA84A))
        val hill2 = Path().apply {
            moveTo(0f, h * 0.80f)
            cubicTo(w * 0.25f, h * 0.76f, w * 0.5f, h * 0.86f, w, h * 0.74f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        drawPath(hill2, Color(0xFF3E8A32))
        // simple grass blades
        val rnd = Random(42)
        for (i in 0 until 120) {
            val x = rnd.nextFloat() * w
            val baseY = h * (0.78f + rnd.nextFloat() * 0.22f)
            val bladeH = 18f + rnd.nextFloat() * 28f
            val lean = (rnd.nextFloat() - 0.5f) * 12f
            drawLine(
                color = Color(0xFF2E7D32).copy(alpha = 0.6f),
                start = Offset(x, baseY),
                end = Offset(x + lean, baseY - bladeH),
                strokeWidth = 2f,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
    }
}
