package com.aisense.launcher.ui.clock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.provider.AlarmClock
import android.text.format.DateFormat
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aisense.launcher.data.weather.WeatherState
import com.aisense.launcher.ui.theme.SenseColors
import com.aisense.launcher.ui.weather.drawWeatherIcon
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.abs

@Composable
fun SenseFlipClock(
    weather: WeatherState,
    unlockTick: Long,
    clockRollback: Boolean,
    onWeatherIconClick: () -> Unit,
    onTemperatureClick: () -> Unit,
    onCityClick: () -> Unit,
    onRefresh: () -> Unit = {},
    tempUnit: String = "F",
    isRefreshing: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var now by remember { mutableStateOf(Calendar.getInstance()) }

    // Tick every second to detect minute changes
    LaunchedEffect(Unit) {
        while (true) {
            now = Calendar.getInstance()
            val msToNextMinute = (60 - now.get(Calendar.SECOND)) * 1000L - now.get(Calendar.MILLISECOND)
            delay(msToNextMinute.coerceIn(250L, 60_000L))
            now = Calendar.getInstance()
        }
    }

    // Also listen for time tick / time change
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, i: Intent?) { now = Calendar.getInstance() }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        context.registerReceiver(receiver, filter)
        onDispose { try { context.unregisterReceiver(receiver) } catch (_: Exception) {} }
    }

    val is24 = DateFormat.is24HourFormat(context)
    val reduceMotion = android.provider.Settings.Global.getFloat(
        context.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f
    ) == 0f
    fun hourString(cal: Calendar): String {
        val h = if (is24) cal.get(Calendar.HOUR_OF_DAY) else {
            val v = cal.get(Calendar.HOUR)
            if (v == 0) 12 else v
        }
        return h.toString().padStart(2, '0')
    }
    fun minuteString(cal: Calendar): String = cal.get(Calendar.MINUTE).toString().padStart(2, '0')

    val hourStr = hourString(now)
    val minuteStr = minuteString(now)
    val amPm = if (is24) "" else if (now.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"

    var displayHour by remember { mutableStateOf(hourStr) }
    var displayMinute by remember { mutableStateOf(minuteStr) }
    var minuteFlipTrigger by remember { mutableIntStateOf(0) }
    var hourFlipTrigger by remember { mutableIntStateOf(0) }
    var prevMinute by remember { mutableStateOf(minuteStr) }
    var prevHour by remember { mutableStateOf(hourStr) }
    var unlockAnimating by remember { mutableStateOf(false) }

    // Handle real minute/hour changes (guarded during unlock sequence).
    LaunchedEffect(hourStr, minuteStr, unlockAnimating) {
        if (unlockAnimating) return@LaunchedEffect
        val realCal = Calendar.getInstance()
        val realHour = hourString(realCal)
        val realMinute = minuteString(realCal)
        if (displayMinute != realMinute) {
            prevMinute = displayMinute
            displayMinute = realMinute
            minuteFlipTrigger++
        }
        if (displayHour != realHour) {
            prevHour = displayHour
            displayHour = realHour
            hourFlipTrigger++
        }
    }

    // Authentic unlock double-flip: hour flips once, minute flips twice in sequence (~720ms total).
    LaunchedEffect(unlockTick) {
        if (unlockTick == 0L || !clockRollback) return@LaunchedEffect
        unlockAnimating = true
        val realCal = Calendar.getInstance()
        val realHour = hourString(realCal)
        val realMinute = minuteString(realCal)

        // Prepare alternate values so flips are visually distinct then land on real time.
        val hourAltCal = Calendar.getInstance().apply { add(Calendar.HOUR_OF_DAY, -1) }
        val minAlt1Cal = Calendar.getInstance().apply { add(Calendar.MINUTE, -2) }
        val minAlt2Cal = Calendar.getInstance().apply { add(Calendar.MINUTE, -1) }
        val hourAlt = hourString(hourAltCal)
        val minAlt1 = minuteString(minAlt1Cal)
        val minAlt2 = minuteString(minAlt2Cal)

        // Total ~750ms: 3 visible flips (130ms fold + 170ms settle = 300ms each).
        // Flip 1 (hour) starts at 0ms.
        prevHour = if (displayHour == realHour) hourAlt else displayHour
        displayHour = realHour
        hourFlipTrigger++
        delay(150)

        // Flip 2 (minute) starts at 150ms (overlaps hour settle on different card).
        prevMinute = if (displayMinute == minAlt2) minAlt1 else minAlt2
        displayMinute = minAlt2
        minuteFlipTrigger++
        delay(300)

        // Flip 3 (minute) starts at 450ms after flip 2 completes; lands on real minute.
        prevMinute = minAlt2
        displayMinute = realMinute
        minuteFlipTrigger++
        delay(300)

        // Reconcile to current real time (timezone/time change/unlock boundary).
        val finalCal = Calendar.getInstance()
        val finalHour = hourString(finalCal)
        val finalMinute = minuteString(finalCal)
        if (displayMinute != finalMinute) {
            prevMinute = displayMinute
            displayMinute = finalMinute
            minuteFlipTrigger++
        }
        if (displayHour != finalHour) {
            prevHour = displayHour
            displayHour = finalHour
            hourFlipTrigger++
        }
        unlockAnimating = false
    }

    val dayOfWeek = remember(now.get(Calendar.DAY_OF_YEAR), now.get(Calendar.YEAR)) {
        java.text.SimpleDateFormat("EEE, MMM d", java.util.Locale.getDefault()).format(now.time).uppercase()
    }

    val noRipple = remember { MutableInteractionSource() }
    val tempText = if (weather.isLoaded) com.aisense.launcher.data.weather.formatTemp(weather.tempF, tempUnit) else "--\u00B0"
    val hiLoTextH = if (weather.isLoaded) "H ${com.aisense.launcher.data.weather.formatTemp(weather.highF, tempUnit)}" else "H --\u00B0"
    val hiLoTextL = if (weather.isLoaded) "L ${com.aisense.launcher.data.weather.formatTemp(weather.lowF, tempUnit)}" else "L --\u00B0"
    val cityText = weather.city.ifBlank { "My Location" }

    // 3-layer Z-stack (exact Sense geometry)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .height((36 + 148).dp),
        contentAlignment = Alignment.TopCenter
    ) {
        // Layer 1 - Dark smoked-glass base plate (starts 36.dp below top, 148.dp tall)
        Box(
            modifier = Modifier
                .padding(top = 36.dp)
                .fillMaxWidth()
                .height(148.dp)
                .shadow(8.dp, RoundedCornerShape(14.dp), clip = false)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xCC1E2024), Color(0xEB0B0C0E))
                    )
                )
                .border(1.dp, Color(0x59FFFFFF), RoundedCornerShape(14.dp))
        ) {
            // Layer 3 content inside dark base plate
            // Bottom-left weather text
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 14.dp, bottom = 12.dp)
                    .widthIn(max = 170.dp)
                    .clickable(interactionSource = noRipple, indication = null) { onCityClick() }
            ) {
                Text(
                    text = cityText,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    style = androidx.compose.ui.text.TextStyle(
                        shadow = Shadow(Color.Black.copy(alpha = 0.75f), Offset(1f, 1f), 3f)
                    )
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = weather.condition.ifBlank { "Partly Cloudy" },
                    color = Color(0xFFCFD4DC),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    style = androidx.compose.ui.text.TextStyle(
                        shadow = Shadow(Color.Black.copy(alpha = 0.7f), Offset(1f, 1f), 2f)
                    )
                )
                Spacer(Modifier.height(2.dp))
                val statusText = when {
                    isRefreshing -> "Refreshing weather..."
                    weather.error != null && weather.isLoaded -> "Update failed - tap to retry"
                    weather.error != null && !weather.isLoaded -> "Weather unavailable - tap to retry"
                    weather.lastUpdatedMillis > 0L -> "Updated  - tap to refresh"
                    else -> "Tap to refresh"
                }
                Text(
                    text = statusText,
                    color = if (weather.error != null) Color(0xFFFFCC80) else Color(0xFF9FB0A0),
                    fontSize = 9.sp,
                    maxLines = 1,
                    modifier = Modifier.clickable(interactionSource = noRipple, indication = null) { onRefresh() },
                    style = androidx.compose.ui.text.TextStyle(
                        shadow = Shadow(Color.Black.copy(alpha = 0.7f), Offset(1f, 1f), 2f)
                    )
                )
            }

            // Bottom-right weather text (baseline-aligned to left block bottom padding)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = dayOfWeek,
                    color = Color(0xFFCFD4DC),
                    fontSize = 11.sp,
                    style = androidx.compose.ui.text.TextStyle(
                        shadow = Shadow(Color.Black.copy(alpha = 0.7f), Offset(1f, 1f), 2f)
                    )
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Weather icon: 28dp visual, fixed box 10dp left of temp column, centered to temp
                    Box(
                        modifier = Modifier
                            .size(width = 28.dp, height = 48.dp)
                            .clickable(interactionSource = noRipple, indication = null, onClick = onWeatherIconClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(Modifier.size(28.dp)) {
                            drawWeatherIcon(
                                code = weather.weatherCode,
                                isDay = weather.isDay,
                                size = size
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.clickable(interactionSource = noRipple, indication = null) { onTemperatureClick() }
                    ) {
                        Text(
                            text = tempText,
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            style = androidx.compose.ui.text.TextStyle(
                                shadow = Shadow(Color.Black.copy(alpha = 0.75f), Offset(1f, 1f), 3f)
                            )
                        )
                        Spacer(Modifier.width(6.dp))
                        Column(
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = hiLoTextH,
                                color = Color(0xFFD7DCE2),
                                fontSize = 11.sp,
                                lineHeight = 12.sp,
                                style = androidx.compose.ui.text.TextStyle(
                                    shadow = Shadow(Color.Black.copy(alpha = 0.7f), Offset(1f, 1f), 2f)
                                )
                            )
                            Text(
                                text = hiLoTextL,
                                color = Color(0xFFD7DCE2),
                                fontSize = 11.sp,
                                lineHeight = 12.sp,
                                style = androidx.compose.ui.text.TextStyle(
                                    shadow = Shadow(Color.Black.copy(alpha = 0.7f), Offset(1f, 1f), 2f)
                                )
                            )
                        }
                    }
                }
            }

        }

        // Layer 2 - Two stepped white split-flap tiles (TopCenter, protrude 36dp above base)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 0.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            FlipCard(
                oldValue = prevHour,
                newValue = displayHour,
                flipTrigger = hourFlipTrigger,
                amPm = amPm,
                reduceMotion = reduceMotion,
                modifier = Modifier
                    .width(92.dp)
                    .height(88.dp)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        launchAlarmClock(context)
                    }
            )
            FlipCard(
                oldValue = prevMinute,
                newValue = displayMinute,
                flipTrigger = minuteFlipTrigger,
                amPm = null,
                reduceMotion = reduceMotion,
                modifier = Modifier
                    .width(92.dp)
                    .height(88.dp)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        launchAlarmClock(context)
                    }
            )
        }
    }
}

private fun launchAlarmClock(context: Context) {
    try {
        context.startActivity(Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Exception) {
        try {
            context.startActivity(Intent(AlarmClock.ACTION_SET_ALARM).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) { }
    }
}

@Composable
private fun FlipCard(
    oldValue: String,
    newValue: String,
    flipTrigger: Int,
    modifier: Modifier = Modifier,
    amPm: String? = null,
    reduceMotion: Boolean = false
) {
    val density = LocalDensity.current
    val anim = remember { Animatable(0f) }
    var settledOld by remember { mutableStateOf(newValue) }
    var settledNew by remember { mutableStateOf(newValue) }
    var flipping by remember { mutableStateOf(false) }

    LaunchedEffect(flipTrigger, reduceMotion) {
        if (flipTrigger == 0) {
            settledOld = newValue
            settledNew = newValue
            return@LaunchedEffect
        }
        settledOld = oldValue
        settledNew = newValue
        if (reduceMotion) {
            // Reduced motion: instant digit change, no flip animation.
            anim.snapTo(0f)
            settledOld = newValue
            flipping = false
            return@LaunchedEffect
        }
        flipping = true
        anim.snapTo(0f)
        // Fold top half down (130ms) then settle (170ms eased) = 300ms/flip.
        anim.animateTo(-90f, animationSpec = tween(130, easing = FastOutSlowInEasing))
        anim.snapTo(90f)
        anim.animateTo(0f, animationSpec = tween(170, easing = androidx.compose.animation.core.EaseOutCubic))
        settledOld = newValue
        flipping = false
    }

    val cardShape = RoundedCornerShape(10.dp)

    Box(
        modifier = modifier
            .shadow(10.dp, cardShape, clip = false)
            .clip(cardShape)
            .background(Color(0xFF26292E))
            .padding(1.5.dp)
    ) {
        // Static base showing the appropriate halves
        FlipCardStatic(
            topText = if (flipping && anim.value < 0f) settledOld else settledNew,
            bottomText = if (flipping && anim.value > 0f) settledNew else settledNew,
            modifier = Modifier.fillMaxSize()
        )

        // AM/PM label (hour tile only) - anchored inside top-left corner
        if (!amPm.isNullOrBlank()) {
            Text(
                text = amPm,
                color = Color(0xFFD8DDE3).copy(alpha = 0.70f),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 8.dp, top = 8.dp)
            )
        }

        // Animated top flap (folds down, shows old top)
        if (flipping && anim.value <= 0f) {
            val progress = (abs(anim.value) / 90f).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.5f)
                    .align(Alignment.TopCenter)
                    .graphicsLayer {
                        rotationX = anim.value
                        cameraDistance = 12f * density.density
                        transformOrigin = TransformOrigin(0.5f, 1f)
                        clip = false
                    }
            ) {
                FlipHalf(
                    text = settledOld,
                    isTop = true,
                    darken = progress * 0.62f,
                    shadowSweep = progress,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Animated bottom flap (falls down, shows new bottom)
        if (flipping && anim.value >= 0f) {
            val progress = (abs(anim.value) / 90f).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.5f)
                    .align(Alignment.BottomCenter)
                    .graphicsLayer {
                        rotationX = anim.value
                        cameraDistance = 12f * density.density
                        transformOrigin = TransformOrigin(0.5f, 0f)
                        clip = false
                    }
            ) {
                FlipHalf(
                    text = settledNew,
                    isTop = false,
                    darken = progress * 0.38f,
                    shadowSweep = progress,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Hinge line & pins overlay
        Canvas(Modifier.fillMaxSize()) {
            val hingeY = size.height / 2f
            // razor-sharp center split line, edge-to-edge across digits
            drawRect(
                color = Color(0x33000000),
                topLeft = Offset(0f, hingeY - 0.75.dp.toPx()),
                size = Size(size.width, 1.5.dp.toPx())
            )

            // Left/right metallic hinge pins (compact, outer edges)
            drawHingePin(Offset(4.5.dp.toPx(), hingeY))
            drawHingePin(Offset(size.width - 4.5.dp.toPx(), hingeY))
        }
    }
}

@Composable
private fun FlipCardStatic(
    topText: String,
    bottomText: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.clip(RoundedCornerShape(9.dp))) {
        FlipHalf(
            text = topText,
            isTop = true,
            darken = 0f,
            shadowSweep = 0f,
            modifier = Modifier.weight(1f).fillMaxWidth()
        )
        FlipHalf(
            text = bottomText,
            isTop = false,
            darken = 0f,
            shadowSweep = 0f,
            modifier = Modifier.weight(1f).fillMaxWidth()
        )
    }
}

@Composable
private fun FlipHalf(
    text: String,
    isTop: Boolean,
    darken: Float,
    shadowSweep: Float,
    modifier: Modifier = Modifier
) {
    val shape = if (isTop) RoundedCornerShape(topStart = 9.dp, topEnd = 9.dp)
    else RoundedCornerShape(bottomStart = 9.dp, bottomEnd = 9.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                if (isTop) Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF7F8FA)))
                else Brush.verticalGradient(listOf(Color(0xFFE6E9EF), Color(0xFFD5D9E2)))
            )
    ) {
        // Numeral - full size, positioned so seam cuts through middle
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = text,
                color = Color(0xFF181A1D),
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1).sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .wrapContentHeight(unbounded = true)
                    .offset(y = if (isTop) 22.dp else (-22).dp)
            )
        }

        // Top half subtle highlight
        if (isTop) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(18.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0x55FFFFFF), Color.Transparent)
                        )
                    )
            )
        } else {
            // bottom half subtle shadow at top
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0x12000000), Color.Transparent)
                        )
                    )
            )
        }

        // Dynamic sweeping shadow gradient across the folding flap
        if (shadowSweep > 0f) {
            val sweepAlpha = (0.12f + shadowSweep * 0.42f).coerceIn(0f, 0.62f)
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            if (isTop) listOf(Color.Transparent, Color.Black.copy(alpha = sweepAlpha))
                            else listOf(Color.Black.copy(alpha = sweepAlpha * 0.7f), Color.Transparent)
                        )
                    )
            )
        }

        if (darken > 0f) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = darken.coerceIn(0f, 0.5f))))
        }
    }
}

private fun DrawScope.drawHingePin(center: Offset) {
    // compact metallic hinge pin: 5.dp wide x 10.dp tall
    val pinW = 5.dp.toPx()
    val pinH = 10.dp.toPx()
    val left = center.x - pinW / 2f
    val top = center.y - pinH / 2f
    drawRoundRect(
        color = Color(0xFF2A2D31),
        topLeft = Offset(left, top),
        size = Size(pinW, pinH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(pinW / 2f)
    )
    drawRoundRect(
        brush = Brush.linearGradient(
            listOf(Color(0xFFA3AAB2), Color(0xFF656B72), Color(0xFF3A3F45)),
            start = Offset(left, top),
            end = Offset(left + pinW, top + pinH)
        ),
        topLeft = Offset(left + 0.5.dp.toPx(), top + 0.5.dp.toPx()),
        size = Size((pinW - 1.dp.toPx()).coerceAtLeast(1f), (pinH - 1.dp.toPx()).coerceAtLeast(1f)),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius((pinW - 1.dp.toPx()) / 2f)
    )
    drawRoundRect(
        color = Color(0x55FFFFFF),
        topLeft = Offset(left + 1.dp.toPx(), top + 1.2.dp.toPx()),
        size = Size((pinW - 2.dp.toPx()).coerceAtLeast(1f), (pinH * 0.28f)),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius((pinW - 2.dp.toPx()) / 2f)
    )
}


