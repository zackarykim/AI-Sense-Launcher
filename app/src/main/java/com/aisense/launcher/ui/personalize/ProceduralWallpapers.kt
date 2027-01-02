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
        "sense_night" -> SenseNightWallpaper(modifier)
        "crimson_streaks" -> CrimsonStreaksWallpaper(modifier)
        else -> SenseNightWallpaper(modifier) // fresh-install default: dark blue/charcoal abstract
    }
}

@Composable
fun CrimsonStreaksWallpaper(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(Color(0xFF060607))
        val w = size.width
        val h = size.height
        // Deep obsidian base glow
        drawRect(
            brush = Brush.radialGradient(
                listOf(Color(0x44E53935), Color(0x14000000), Color.Transparent),
                center = Offset(w * 0.56f, h * 0.44f),
                radius = w * 0.9f
            )
        )

        fun ribbon(color: Color, yBase: Float, amp: Float, thickness: Float, alpha: Float) {
            val path = Path().apply {
                moveTo(-40f, yBase)
                cubicTo(w * 0.20f, yBase - amp, w * 0.45f, yBase + amp * 0.85f, w * 0.62f, yBase - amp * 0.35f)
                cubicTo(w * 0.78f, yBase - amp * 0.95f, w * 0.90f, yBase + amp * 0.25f, w + 40f, yBase - amp * 0.15f)
            }
            drawPath(path, color.copy(alpha = alpha * 0.35f), style = Stroke(width = thickness * 3.2f, cap = StrokeCap.Round), blendMode = BlendMode.Screen)
            drawPath(path, color.copy(alpha = alpha), style = Stroke(width = thickness, cap = StrokeCap.Round), blendMode = BlendMode.Screen)
        }

        // Deep crimson base ribbons
        ribbon(Color(0xFF7A0000), h * 0.30f, h * 0.10f, 14f, 0.85f)
        ribbon(Color(0xFF7A0000), h * 0.62f, h * 0.13f, 16f, 0.75f)
        // Bright ruby mid ribbons
        ribbon(Color(0xFFEF3A36), h * 0.38f, h * 0.12f, 8f, 0.80f)
        ribbon(Color(0xFFEF3A36), h * 0.54f, h * 0.10f, 7f, 0.72f)
        ribbon(Color(0xFFEF3A36), h * 0.20f, h * 0.08f, 6f, 0.50f)
        // Hot pink / white core highlights
        ribbon(Color(0xFFFF9A90), h * 0.36f, h * 0.11f, 3.5f, 0.72f)
        ribbon(Color(0xFFFF9A90), h * 0.56f, h * 0.09f, 3f, 0.62f)
        ribbon(Color(0xFFFFFFFF), h * 0.35f, h * 0.10f, 1.5f, 0.36f)
        ribbon(Color(0xFFFFFFFF), h * 0.55f, h * 0.08f, 1.2f, 0.30f)
        // Extra depth
        ribbon(Color(0xFF7A0000), h * 0.76f, h * 0.12f, 12f, 0.50f)
        ribbon(Color(0xFFEF3A36), h * 0.72f, h * 0.09f, 4f, 0.45f)
    }
}

@Composable
fun CarbonFiberWallpaper(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Color(0xFF121416))
        val step = 18f
        var y = 0f
        var row = 0
        while (y < h + step) {
            var x = 0f
            val offset = if (row % 2 == 0) 0f else step / 2f
            while (x < w + step) {
                val dark = ((x / step).toInt() + row) % 2 == 0
                drawRect(
                    color = if (dark) Color(0xFF1B1E22) else Color(0xFF101214),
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
                colors = listOf(Color.Transparent, Color(0xB0000000)),
                center = Offset(w / 2f, h * 0.45f),
                radius = w * 0.85f
            )
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0x10FFFFFF), Color.Transparent),
                startY = 0f,
                endY = h * 0.18f
            ),
            topLeft = Offset.Zero,
            size = Size(w, h * 0.18f)
        )
    }
}

@Composable
fun SenseGrassWallpaper(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        // Warm sunlit emerald sky gradient
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF2E5A27), Color(0xFF1E4420), Color(0xFF142E12), Color(0xFF091708))
            )
        )

        // Soft golden sunbeams / bokeh orbs at top
        val bokeh = listOf(
            Triple(Offset(w * 0.72f, h * 0.18f), w * 0.18f, 0.18f),
            Triple(Offset(w * 0.58f, h * 0.26f), w * 0.11f, 0.13f),
            Triple(Offset(w * 0.82f, h * 0.32f), w * 0.13f, 0.11f),
            Triple(Offset(w * 0.35f, h * 0.16f), w * 0.09f, 0.10f),
            Triple(Offset(w * 0.64f, h * 0.14f), w * 0.07f, 0.11f),
            Triple(Offset(w * 0.48f, h * 0.10f), w * 0.20f, 0.07f)
        )
        bokeh.forEach { (center, radius, alpha) ->
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFFFE082).copy(alpha = alpha), Color(0xFFFFD54F).copy(alpha = alpha * 0.35f), Color.Transparent),
                    center = center, radius = radius
                ),
                radius = radius,
                center = center
            )
        }
        // subtle sunbeam shafts
        drawRect(
            brush = Brush.radialGradient(
                listOf(Color(0x22FFF6B8), Color.Transparent),
                center = Offset(w * 0.68f, h * 0.12f),
                radius = w * 0.58f
            )
        )

        // Layered meadow bands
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

        // Layered curved grass blades (150+)
        val rnd = Random(7)
        val darkBlades = listOf(Color(0xFF1E4A14), Color(0xFF2A5C1A), Color(0xFF244F18))
        val midBlades = listOf(Color(0xFF4E8F2A), Color(0xFF5FA334), Color(0xFF6FAF3A))
        val brightBlades = listOf(Color(0xFF8FD14A), Color(0xFFAEE06A), Color(0xFFD2EE8A))
        val layers = listOf(
            Triple(0.58f, 0.95f, darkBlades) to 60,
            Triple(0.64f, 0.98f, midBlades) to 60,
            Triple(0.72f, 1.02f, brightBlades) to 50
        )
        layers.forEachIndexed { layerIndex, (cfg, count) ->
            val (baseMin, baseMax, colors) = cfg
            for (i in 0 until count) {
                val x = rnd.nextFloat() * w
                val baseY = h * (baseMin + rnd.nextFloat() * (baseMax - baseMin))
                val bladeH = h * (0.06f + rnd.nextFloat() * 0.11f) * (0.75f + layerIndex * 0.18f)
                val lean = (rnd.nextFloat() - 0.5f) * w * 0.12f
                val color = colors[(i + layerIndex) % colors.size].copy(alpha = (0.30f + rnd.nextFloat() * 0.45f).coerceIn(0f, 1f))
                val path = Path().apply {
                    moveTo(x - 2.2f, baseY)
                    quadraticTo(x + lean * 0.45f, baseY - bladeH * 0.55f, x + lean, baseY - bladeH)
                    quadraticTo(x + lean * 0.55f, baseY - bladeH * 0.55f, x + 2.2f, baseY)
                    close()
                }
                drawPath(path, color)
                // specular highlight on foreground blades
                if (layerIndex == 2 && i % 3 == 0) {
                    val hl = Path().apply {
                        moveTo(x - 0.6f, baseY - bladeH * 0.15f)
                        quadraticTo(x + lean * 0.40f, baseY - bladeH * 0.55f, x + lean * 0.85f, baseY - bladeH * 0.88f)
                        quadraticTo(x + lean * 0.42f, baseY - bladeH * 0.55f, x + 0.6f, baseY - bladeH * 0.15f)
                        close()
                    }
                    drawPath(hl, Color(0x66E8F5A8))
                }
            }
        }
    }
}

@Composable
fun SenseNightWallpaper(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        // Dark blue / charcoal abstract base
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF1A2230), Color(0xFF121922), Color(0xFF0C1118), Color(0xFF080B10))
            )
        )
        // Soft blue glow
        drawRect(
            brush = Brush.radialGradient(
                listOf(Color(0x334A6A8A), Color(0x14101820), Color.Transparent),
                center = Offset(w * 0.55f, h * 0.35f),
                radius = w * 0.95f
            )
        )
        // Subtle cool highlight
        drawRect(
            brush = Brush.radialGradient(
                listOf(Color(0x182A3E55), Color.Transparent),
                center = Offset(w * 0.25f, h * 0.70f),
                radius = w * 0.75f
            )
        )

        fun ribbon(color: Color, yBase: Float, amp: Float, thickness: Float, alpha: Float) {
            val path = Path().apply {
                moveTo(-40f, yBase)
                cubicTo(w * 0.20f, yBase - amp, w * 0.45f, yBase + amp * 0.85f, w * 0.62f, yBase - amp * 0.35f)
                cubicTo(w * 0.78f, yBase - amp * 0.95f, w * 0.90f, yBase + amp * 0.25f, w + 40f, yBase - amp * 0.15f)
            }
            drawPath(path, color.copy(alpha = alpha * 0.28f), style = Stroke(width = thickness * 3.0f, cap = StrokeCap.Round))
            drawPath(path, color.copy(alpha = alpha), style = Stroke(width = thickness, cap = StrokeCap.Round))
        }

        // Charcoal / steel ribbons
        ribbon(Color(0xFF3A4656), h * 0.28f, h * 0.10f, 14f, 0.55f)
        ribbon(Color(0xFF2C3644), h * 0.60f, h * 0.12f, 16f, 0.50f)
        // Blue-gray ribbons
        ribbon(Color(0xFF5A7A98), h * 0.38f, h * 0.11f, 7f, 0.35f)
        ribbon(Color(0xFF4C6A86), h * 0.52f, h * 0.09f, 6f, 0.30f)
        // Subtle light edges
        ribbon(Color(0xFF8AA0B8), h * 0.36f, h * 0.10f, 2.2f, 0.18f)
        ribbon(Color(0xFF9AB0C8), h * 0.54f, h * 0.08f, 1.8f, 0.14f)
        // Depth
        ribbon(Color(0xFF223040), h * 0.74f, h * 0.11f, 12f, 0.45f)
    }
}
