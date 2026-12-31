package com.aisense.launcher.ui.personalize

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
        else -> CrimsonStreaksWallpaper(modifier) // crimson_streaks default
    }
}

@Composable
fun CrimsonStreaksWallpaper(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(Color(0xFF09090B))
        val w = size.width
        val h = size.height
        // Deep obsidian base glow
        drawRect(
            brush = Brush.radialGradient(
                listOf(Color(0x22D32F2F), Color.Transparent),
                center = Offset(w * 0.55f, h * 0.45f),
                radius = w * 0.9f
            )
        )

        fun ribbon(color: Color, yBase: Float, amp: Float, thickness: Float, alpha: Float) {
            val path = Path().apply {
                moveTo(-40f, yBase)
                cubicTo(w * 0.20f, yBase - amp, w * 0.45f, yBase + amp * 0.85f, w * 0.62f, yBase - amp * 0.35f)
                cubicTo(w * 0.78f, yBase - amp * 0.95f, w * 0.90f, yBase + amp * 0.25f, w + 40f, yBase - amp * 0.15f)
            }
            drawPath(path, color.copy(alpha = alpha), style = Stroke(width = thickness, cap = StrokeCap.Round), blendMode = BlendMode.Screen)
            drawPath(path, color.copy(alpha = alpha * 0.45f), style = Stroke(width = thickness * 2.6f, cap = StrokeCap.Round), blendMode = BlendMode.Screen)
        }

        ribbon(Color(0xFFD32F2F), h * 0.28f, h * 0.10f, 10f, 0.90f)
        ribbon(Color(0xFFFF5252), h * 0.34f, h * 0.12f, 5f, 0.75f)
        ribbon(Color(0xFF7F0000), h * 0.46f, h * 0.14f, 14f, 0.85f)
        ribbon(Color(0xFFD32F2F), h * 0.58f, h * 0.11f, 8f, 0.70f)
        ribbon(Color(0xFFFF5252), h * 0.66f, h * 0.09f, 4f, 0.65f)
        ribbon(Color(0xFF7F0000), h * 0.74f, h * 0.13f, 12f, 0.55f)
        ribbon(Color(0xFFD32F2F), h * 0.18f, h * 0.08f, 6f, 0.45f)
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
                    size = Size(step - 1f, step - 1f)
                )
                x += step
            }
            y += step
            row++
        }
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
        val w = size.width
        val h = size.height
        // Deep emerald-to-forest vertical sky/meadow gradient
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF1B3B1A), Color(0xFF163317), Color(0xFF102913), Color(0xFF0D210E))
            )
        )

        // Soft golden-sunlight bokeh near upper third
        val bokeh = listOf(
            Triple(Offset(w * 0.72f, h * 0.22f), w * 0.16f, 0.18f),
            Triple(Offset(w * 0.58f, h * 0.28f), w * 0.10f, 0.12f),
            Triple(Offset(w * 0.82f, h * 0.34f), w * 0.12f, 0.10f),
            Triple(Offset(w * 0.35f, h * 0.18f), w * 0.08f, 0.08f),
            Triple(Offset(w * 0.64f, h * 0.16f), w * 0.06f, 0.10f)
        )
        bokeh.forEach { (center, radius, alpha) ->
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFFFE082).copy(alpha = alpha), Color.Transparent), center = center, radius = radius),
                radius = radius,
                center = center
            )
        }

        // Layered hills/meadow bands
        fun hill(yBase: Float, color: Color, amp: Float) {
            val path = Path().apply {
                moveTo(0f, yBase)
                cubicTo(w * 0.2f, yBase - amp, w * 0.45f, yBase + amp * 0.6f, w * 0.7f, yBase - amp * 0.3f)
                cubicTo(w * 0.86f, yBase - amp * 0.7f, w * 0.95f, yBase - amp * 0.1f, w, yBase - amp * 0.2f)
                lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(path, color)
        }
        hill(h * 0.55f, Color(0xFF1E4A1D), h * 0.06f)
        hill(h * 0.66f, Color(0xFF1A3F18), h * 0.07f)
        hill(h * 0.78f, Color(0xFF143315), h * 0.05f)

        // Layered curved grass blades
        val rnd = Random(7)
        val bladeColors = listOf(Color(0xFF6FAF3A), Color(0xFF8BC34A), Color(0xFF4E8F2A), Color(0xFF2E6B1F), Color(0xFFA5D66A))
        for (layer in 0 until 3) {
            val count = 90
            for (i in 0 until count) {
                val x = rnd.nextFloat() * w
                val baseY = h * (0.62f + layer * 0.10f + rnd.nextFloat() * 0.30f)
                val bladeH = (h * (0.06f + rnd.nextFloat() * 0.10f)) * (0.7f + layer * 0.2f)
                val lean = (rnd.nextFloat() - 0.5f) * w * 0.10f
                val color = bladeColors[(i + layer) % bladeColors.size].copy(alpha = 0.35f + rnd.nextFloat() * 0.35f)
                val path = Path().apply {
                    moveTo(x - 2f, baseY)
                    quadraticTo(x + lean * 0.45f, baseY - bladeH * 0.55f, x + lean, baseY - bladeH)
                    quadraticTo(x + lean * 0.55f, baseY - bladeH * 0.55f, x + 2f, baseY)
                    close()
                }
                drawPath(path, color)
            }
        }
    }
}
