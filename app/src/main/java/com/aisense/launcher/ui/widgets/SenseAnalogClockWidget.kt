package com.aisense.launcher.ui.widgets

import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.aisense.launcher.ui.theme.SenseColors
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SenseAnalogClockWidget(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var tick by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Minute-level updates (low battery impact). Align to next minute boundary.
    LaunchedEffect(Unit) {
        while (true) {
            val now = System.currentTimeMillis()
            val cal = Calendar.getInstance().apply { timeInMillis = now }
            val sec = cal.get(Calendar.SECOND)
            val ms = cal.get(Calendar.MILLISECOND)
            val delayMs = ((60 - sec) * 1000L - ms).coerceIn(1_000L, 60_000L)
            delay(delayMs)
            tick = System.currentTimeMillis()
        }
    }

    val cal = remember(tick) { Calendar.getInstance().apply { timeInMillis = tick } }
    val minute = cal.get(Calendar.MINUTE)
    val hour = cal.get(Calendar.HOUR)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xD93A3A3A), Color(0xE61A1A1A))
                )
            )
            .border(1.dp, Color(0x1FFFFFFF), RoundedCornerShape(12.dp))
            .clickable { launchClock(context) }
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            val dialSize = min(maxWidth, maxHeight)
            val labelSize = (dialSize.value * 0.11f).coerceIn(9f, 14f).sp
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(dialSize * 0.82f)
                        .aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        val radius = size.minDimension / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)

                        // Outer ring
                        drawCircle(color = Color(0xFF2A3138), radius = radius, center = center)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF3A434D), Color(0xFF14181D)),
                                center = center,
                                radius = radius
                            ),
                            radius = radius * 0.96f,
                            center = center
                        )
                        drawCircle(
                            color = Color(0x66B7FF5A),
                            radius = radius * 0.96f,
                            center = center,
                            style = Stroke(width = radius * 0.035f)
                        )

                        // Ticks
                        for (i in 0 until 60) {
                            val angleDeg = i * 6f - 90f
                            val angle = Math.toRadians(angleDeg.toDouble())
                            val isHour = i % 5 == 0
                            val outer = radius * 0.90f
                            val inner = radius * if (isHour) 0.76f else 0.84f
                            val start = Offset(
                                center.x + cos(angle).toFloat() * inner,
                                center.y + sin(angle).toFloat() * inner
                            )
                            val end = Offset(
                                center.x + cos(angle).toFloat() * outer,
                                center.y + sin(angle).toFloat() * outer
                            )
                            drawLine(
                                color = if (isHour) Color(0xFFF1F5F2) else Color(0x88C9D2C8),
                                start = start,
                                end = end,
                                strokeWidth = if (isHour) radius * 0.03f else radius * 0.012f,
                                cap = StrokeCap.Round
                            )
                        }

                        fun hand(angleDeg: Float, length: Float, width: Float, color: Color, tail: Float = 0.18f) {
                            val angle = Math.toRadians((angleDeg - 90f).toDouble())
                            val end = Offset(
                                center.x + cos(angle).toFloat() * length,
                                center.y + sin(angle).toFloat() * length
                            )
                            val start = Offset(
                                center.x - cos(angle).toFloat() * (length * tail),
                                center.y - sin(angle).toFloat() * (length * tail)
                            )
                            drawLine(color = color, start = start, end = end, strokeWidth = width, cap = StrokeCap.Round)
                        }

                        val minuteAngle = minute * 6f
                        val hourAngle = ((hour % 12) + minute / 60f) * 30f

                        // Shadows
                        hand(hourAngle + 1.5f, radius * 0.52f, radius * 0.075f, Color(0x55000000))
                        hand(minuteAngle + 1.5f, radius * 0.74f, radius * 0.052f, Color(0x55000000))
                        // Hands
                        hand(hourAngle, radius * 0.52f, radius * 0.075f, Color(0xFFF3F6F2))
                        hand(minuteAngle, radius * 0.74f, radius * 0.052f, SenseColors.SenseGreen)

                        // Center cap
                        drawCircle(color = SenseColors.SenseGreen, radius = radius * 0.06f, center = center)
                        drawCircle(color = Color(0xFF111417), radius = radius * 0.025f, center = center)
                    }
                }
                Text(
                    text = String.format("%d:%02d %s", ((cal.get(Calendar.HOUR) + 11) % 12) + 1, minute, if (cal.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"),
                    color = Color(0xFFE8EFE6),
                    fontSize = labelSize,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private fun launchClock(context: Context) {
    try {
        context.startActivity(Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Exception) {
        try {
            context.startActivity(Intent(AlarmClock.ACTION_SET_ALARM).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            try {
                context.startActivity(Intent(AlarmClock.ACTION_SHOW_ALARMS))
            } catch (_: Exception) { /* no-op */ }
        }
    }
}
