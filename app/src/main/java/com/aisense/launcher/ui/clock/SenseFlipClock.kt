package com.aisense.launcher.ui.clock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.text.format.DateFormat
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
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
    onWeatherClick: () -> Unit,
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
    val hour = if (is24) now.get(Calendar.HOUR_OF_DAY) else {
        val h = now.get(Calendar.HOUR)
        if (h == 0) 12 else h
    }
    val minute = now.get(Calendar.MINUTE)
    val hourStr = hour.toString().padStart(2, '0')
    val minuteStr = minute.toString().padStart(2, '0')
    val amPm = if (is24) "" else if (now.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"

    // Unlock rollback animation: roll back 2 minutes then flip forward to current
    var displayHour by remember { mutableStateOf(hourStr) }
    var displayMinute by remember { mutableStateOf(minuteStr) }
    var minuteFlipTrigger by remember { mutableIntStateOf(0) }
    var hourFlipTrigger by remember { mutableIntStateOf(0) }
    var prevMinute by remember { mutableStateOf(minuteStr) }
    var prevHour by remember { mutableStateOf(hourStr) }
    var rollbackTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

    // Handle real minute changes
    LaunchedEffect(hourStr, minuteStr) {
        if (displayMinute != minuteStr) {
            prevMinute = displayMinute
            displayMinute = minuteStr
            minuteFlipTrigger++
        }
        if (displayHour != hourStr) {
            prevHour = displayHour
            displayHour = hourStr
            hourFlipTrigger++
        }
    }

    // Handle unlock rollback
    LaunchedEffect(unlockTick) {
        if (unlockTick == 0L || !clockRollback) return@LaunchedEffect
        val cal = Calendar.getInstance()
        val realHourStr = run {
            val h = if (is24) cal.get(Calendar.HOUR_OF_DAY) else { val v = cal.get(Calendar.HOUR); if (v == 0) 12 else v }
            h.toString().padStart(2, '0')
        }
        val realMinStr = cal.get(Calendar.MINUTE).toString().padStart(2, '0')
        // roll back 2 minutes
        val back = Calendar.getInstance().apply { add(Calendar.MINUTE, -2) }
        val backHour = run {
            val h = if (is24) back.get(Calendar.HOUR_OF_DAY) else { val v = back.get(Calendar.HOUR); if (v == 0) 12 else v }
            h.toString().padStart(2, '0')
        }
        val backMin = back.get(Calendar.MINUTE).toString().padStart(2, '0')

        // show rolled-back time instantly, then flip forward stepwise to real time
        prevMinute = displayMinute
        prevHour = displayHour
        displayMinute = backMin
        displayHour = backHour
        if (backMin != prevMinute) minuteFlipTrigger++
        if (backHour != prevHour) hourFlipTrigger++
        delay(180)
        // step +1
        val mid = Calendar.getInstance().apply { add(Calendar.MINUTE, -1) }
        val midHour = run {
            val h = if (is24) mid.get(Calendar.HOUR_OF_DAY) else { val v = mid.get(Calendar.HOUR); if (v == 0) 12 else v }
            h.toString().padStart(2, '0')
        }
        val midMin = mid.get(Calendar.MINUTE).toString().padStart(2, '0')
        if (midMin != displayMinute) {
            prevMinute = displayMinute; displayMinute = midMin; minuteFlipTrigger++
        }
        if (midHour != displayHour) {
            prevHour = displayHour; displayHour = midHour; hourFlipTrigger++
        }
        delay(180)
        // real time
        if (realMinStr != displayMinute) {
            prevMinute = displayMinute; displayMinute = realMinStr; minuteFlipTrigger++
        }
        if (realHourStr != displayHour) {
            prevHour = displayHour; displayHour = realHourStr; hourFlipTrigger++
        }
    }

    val dayOfWeek = remember(now.get(Calendar.DAY_OF_YEAR), now.get(Calendar.YEAR)) {
        java.text.SimpleDateFormat("EEE, MMM d", java.util.Locale.getDefault()).format(now.time).uppercase()
    }

    Column(
        modifier = modifier.fillMaxWidth().padding(bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // City / date row above clock
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(modifier = Modifier.padding(bottom = 2.dp)) {
                Text(
                    text = weather.city.ifBlank { "My Location" },
                    color = Color(0xFFF2F2F2),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    style = androidx.compose.ui.text.TextStyle(
                        shadow = Shadow(Color.Black.copy(alpha = 0.8f), Offset(1f, 1f), 3f)
                    )
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = dayOfWeek,
                    color = Color(0xDDE8E8E8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    style = androidx.compose.ui.text.TextStyle(
                        shadow = Shadow(Color.Black.copy(alpha = 0.8f), Offset(1f, 1f), 2f)
                    )
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (weather.isLoaded) "${weather.tempF}\u00B0" else "--\u00B0",
                    color = Color(0xFFF5F5F5),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Light,
                    style = androidx.compose.ui.text.TextStyle(
                        shadow = Shadow(Color.Black.copy(alpha = 0.8f), Offset(1f, 1f), 4f)
                    )
                )
                Text(
                    text = if (weather.isLoaded) "H ${weather.highF}\u00B0  L ${weather.lowF}\u00B0" else "H --\u00B0  L --\u00B0",
                    color = Color(0xDDE8E8E8),
                    fontSize = 11.sp,
                    style = androidx.compose.ui.text.TextStyle(
                        shadow = Shadow(Color.Black.copy(alpha = 0.8f), Offset(1f, 1f), 2f)
                    )
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Clock cards + weather graphic
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.Top
            ) {
                FlipCard(
                    oldValue = prevHour,
                    newValue = displayHour,
                    flipTrigger = hourFlipTrigger,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(10.dp))
                FlipCard(
                    oldValue = prevMinute,
                    newValue = displayMinute,
                    flipTrigger = minuteFlipTrigger,
                    modifier = Modifier.weight(1f)
                )
            }

            // AM/PM badge
            if (amPm.isNotEmpty()) {
                Text(
                    text = amPm,
                    color = Color(0xFFE8E8E8),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 18.dp, top = 6.dp)
                        .background(Color(0x55000000), RoundedCornerShape(4.dp))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }

            // Weather graphic tucked at lower-right corner (compact, below digits)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 8.dp, y = 14.dp)
                    .size(72.dp)
                    .clickable(onClick = onWeatherClick)
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    drawWeatherIcon(
                        code = weather.weatherCode,
                        isDay = weather.isDay,
                        size = size
                    )
                }
            }
        }

        // Weather condition label below right flip card (outside tile)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp, end = 14.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                text = weather.condition,
                color = Color(0xF2F2F2F2),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                style = androidx.compose.ui.text.TextStyle(
                    shadow = Shadow(Color.Black.copy(alpha = 0.85f), Offset(1f, 2f), 4f)
                )
            )
        }
    }
}

@Composable
private fun FlipCard(
    oldValue: String,
    newValue: String,
    flipTrigger: Int,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val anim = remember { Animatable(0f) }
    var settledOld by remember { mutableStateOf(newValue) }
    var settledNew by remember { mutableStateOf(newValue) }
    var flipping by remember { mutableStateOf(false) }

    LaunchedEffect(flipTrigger) {
        if (flipTrigger == 0) {
            settledOld = newValue
            settledNew = newValue
            return@LaunchedEffect
        }
        settledOld = oldValue
        settledNew = newValue
        flipping = true
        anim.snapTo(0f)
        // fold top half down: 0 -> -90
        anim.animateTo(-90f, animationSpec = tween(160))
        // swap to bottom-half falling: 90 -> 0 with bounce
        anim.snapTo(90f)
        anim.animateTo(
            0f,
            animationSpec = spring(
                dampingRatio = 0.55f,
                stiffness = 420f
            )
        )
        settledOld = newValue
        flipping = false
    }

    val cardShape = RoundedCornerShape(10.dp)
    val cardHeight = 116.dp
    val cardWidthFraction = 1f

    Box(
        modifier = modifier
            .aspectRatio(1.15f)
            .heightIn(min = 100.dp, max = 126.dp)
            .shadow(10.dp, cardShape, clip = false)
            .clip(cardShape)
            .background(Color(0xFFB0B7C0))
            .padding(1.dp)
    ) {
        // Static base showing the appropriate halves
        FlipCardStatic(
            topText = if (flipping && anim.value < 0f) settledOld else settledNew,
            bottomText = if (flipping && anim.value > 0f) settledNew else settledNew,
            modifier = Modifier.fillMaxSize()
        )

        // Animated top flap (folds down, shows old top)
        if (flipping && anim.value <= 0f) {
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
                    darken = (abs(anim.value) / 90f) * 0.35f,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Animated bottom flap (falls down, shows new bottom)
        if (flipping && anim.value >= 0f) {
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
                    darken = (abs(anim.value) / 90f) * 0.15f,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Hinge line & pins overlay
        Canvas(Modifier.fillMaxSize()) {
            val hingeY = size.height / 2f
            // dark mechanical split line
            drawRect(
                color = Color(0xFF2A2D32),
                topLeft = Offset(0f, hingeY - 1.25.dp.toPx()),
                size = Size(size.width, 2.5.dp.toPx())
            )
            // subtle highlight below hinge
            drawRect(
                color = Color(0x33FFFFFF),
                topLeft = Offset(8.dp.toPx(), hingeY + 1.25.dp.toPx()),
                size = Size(size.width - 16.dp.toPx(), 1.dp.toPx())
            )

            // Left/right metallic hinge brackets
            drawHingePin(Offset(8.dp.toPx(), hingeY))
            drawHingePin(Offset(size.width - 8.dp.toPx(), hingeY))
        }

        // Center seam shadow line across numerals
        Canvas(Modifier.fillMaxSize()) {
            val y = size.height / 2f
            drawLine(
                color = Color(0x33000000),
                start = Offset(10.dp.toPx(), y),
                end = Offset(size.width - 10.dp.toPx(), y),
                strokeWidth = 1f
            )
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
            modifier = Modifier.weight(1f).fillMaxWidth()
        )
        FlipHalf(
            text = bottomText,
            isTop = false,
            darken = 0f,
            modifier = Modifier.weight(1f).fillMaxWidth()
        )
    }
}

@Composable
private fun FlipHalf(
    text: String,
    isTop: Boolean,
    darken: Float,
    modifier: Modifier = Modifier
) {
    val shape = if (isTop) RoundedCornerShape(topStart = 9.dp, topEnd = 9.dp)
    else RoundedCornerShape(bottomStart = 9.dp, bottomEnd = 9.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                if (isTop) Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF5F6F8), Color(0xFFECEEF2)))
                else Brush.verticalGradient(listOf(Color(0xFFEAECEF), Color(0xFFE2E5E9), Color(0xFFD8DCE2)))
            )
    ) {
        // Numeral - full size, positioned so seam cuts through middle
        val density = LocalDensity.current
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            // We draw the full number but clip to half by layout; use a large text shifted
            Text(
                text = text,
                color = SenseColors.ClockText.copy(alpha = 0.96f),
                fontSize = 72.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-2).sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .wrapContentHeight(unbounded = true)
                    .offset(y = if (isTop) 28.dp else (-28).dp)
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

        if (darken > 0f) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = darken.coerceIn(0f, 0.5f))))
        }
    }
}

private fun DrawScope.drawHingePin(center: Offset) {
    // metallic cylindrical hinge pin
    drawCircle(Color(0xFF2A2D31), radius = 5.dp.toPx(), center = center)
    drawCircle(
        brush = Brush.linearGradient(
            listOf(Color(0xFF9AA0A8), Color(0xFF555B61), Color(0xFF3A3F45)),
            start = Offset(center.x - 4.dp.toPx(), center.y - 4.dp.toPx()),
            end = Offset(center.x + 4.dp.toPx(), center.y + 4.dp.toPx())
        ),
        radius = 4.dp.toPx(),
        center = center
    )
    drawCircle(Color(0x66FFFFFF), radius = 1.5.dp.toPx(), center = Offset(center.x - 1.dp.toPx(), center.y - 1.5.dp.toPx()))
}

