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

    // Authentic unlock double-flip: hour flips once, minute flips twice in sequence (670ms total)
    LaunchedEffect(unlockTick) {
        if (unlockTick == 0L || !clockRollback) return@LaunchedEffect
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

        // Total ~670ms: 3 flips x ~223ms. Each flip uses a quick tween.
        // Flip 1 (hour) - 220ms
        prevHour = if (displayHour == realHour) hourAlt else displayHour
        displayHour = realHour
        hourFlipTrigger++
        delay(225)

        // Flip 2 (minute) - 220ms
        prevMinute = if (displayMinute == minAlt2) minAlt1 else minAlt2
        displayMinute = minAlt2
        minuteFlipTrigger++
        delay(225)

        // Flip 3 (minute) - 220ms lands on real minute
        prevMinute = minAlt2
        displayMinute = realMinute
        minuteFlipTrigger++

        // Ensure hour is also correct if it changed during animation
        if (displayHour != realHour) {
            prevHour = displayHour
            displayHour = realHour
            hourFlipTrigger++
        }
    }

    val dayOfWeek = remember(now.get(Calendar.DAY_OF_YEAR), now.get(Calendar.YEAR)) {
        java.text.SimpleDateFormat("EEE, MMM d", java.util.Locale.getDefault()).format(now.time).uppercase()
    }

    val noRipple = remember { MutableInteractionSource() }

    Column(
        modifier = modifier.fillMaxWidth().padding(bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // City / date row above clock
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(
                modifier = Modifier
                    .clickable(interactionSource = noRipple, indication = null) { onCityClick() }
                    .padding(bottom = 2.dp)
            ) {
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
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.clickable(interactionSource = noRipple, indication = null) { onTemperatureClick() }
            ) {
                Text(
                    text = if (weather.isLoaded) "\u00B0" else "--\u00B0",
                    color = Color(0xFFF5F5F5),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Light,
                    style = androidx.compose.ui.text.TextStyle(
                        shadow = Shadow(Color.Black.copy(alpha = 0.8f), Offset(1f, 1f), 4f)
                    )
                )
                Text(
                    text = if (weather.isLoaded) "H \u00B0  L \u00B0" else "H --\u00B0  L --\u00B0",
                    color = Color(0xDDE8E8E8),
                    fontSize = 11.sp,
                    style = androidx.compose.ui.text.TextStyle(
                        shadow = Shadow(Color.Black.copy(alpha = 0.8f), Offset(1f, 1f), 2f)
                    )
                )
            }
        }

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
                    modifier = Modifier
                        .weight(1f)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                            launchAlarmClock(context)
                        }
                )
                Spacer(Modifier.width(10.dp))
                FlipCard(
                    oldValue = prevMinute,
                    newValue = displayMinute,
                    flipTrigger = minuteFlipTrigger,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                            launchAlarmClock(context)
                        }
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
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onWeatherIconClick)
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
        // fold top half down: 0 -> -90 (fast)
        anim.animateTo(-90f, animationSpec = tween(110, easing = FastOutSlowInEasing))
        // swap to bottom-half falling: 90 -> 0 with bounce
        anim.snapTo(90f)
        anim.animateTo(
            0f,
            animationSpec = spring(
                dampingRatio = 0.58f,
                stiffness = 520f
            )
        )
        settledOld = newValue
        flipping = false
    }

    val cardShape = RoundedCornerShape(10.dp)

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
                    darken = progress * 0.45f,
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
                    darken = progress * 0.20f,
                    shadowSweep = progress,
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
                if (isTop) Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF5F6F8), Color(0xFFECEEF2)))
                else Brush.verticalGradient(listOf(Color(0xFFEAECEF), Color(0xFFE2E5E9), Color(0xFFD8DCE2)))
            )
    ) {
        // Numeral - full size, positioned so seam cuts through middle
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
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

        // Dynamic sweeping shadow gradient across the folding flap
        if (shadowSweep > 0f) {
            val sweepAlpha = (0.10f + shadowSweep * 0.35f).coerceIn(0f, 0.55f)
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
