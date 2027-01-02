package com.aisense.launcher.ui.weather

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aisense.launcher.data.persistence.LauncherSettings
import com.aisense.launcher.data.weather.ForecastDetail
import com.aisense.launcher.data.weather.WeatherState
import com.aisense.launcher.data.weather.conditionLabel
import com.aisense.launcher.data.weather.formatTemp
import com.aisense.launcher.ui.theme.SenseColors
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class RefreshUiState { IDLE, LOADING, SUCCESS, ERROR }

private fun safeTemp(tempF: Int, unit: String, loaded: Boolean): String {
    return if (loaded) formatTemp(tempF, unit) else "--"
}

@Composable
fun WeatherForecastSheet(
    weather: WeatherState,
    settings: LauncherSettings,
    tempUnit: String = "F",
    onDismiss: () -> Unit,
    onRefresh: () -> Unit,
    refreshWeather: suspend () -> WeatherState,
    loadDetail: suspend () -> ForecastDetail
) {
    var tab by remember { mutableIntStateOf(0) }
    var detail by remember { mutableStateOf<ForecastDetail?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var currentWeather by remember(weather) { mutableStateOf(weather) }
    var refreshState by remember { mutableStateOf(if (weather.error != null) RefreshUiState.ERROR else RefreshUiState.IDLE) }
    var statusMessage by remember(weather.lastUpdatedMillis, weather.error) {
        mutableStateOf(
            when {
                weather.error != null && weather.isLoaded -> "Update failed. Showing last known data."
                weather.error != null -> "Weather unavailable."
                weather.lastUpdatedMillis > 0L -> "Updated ${formatUpdatedTime(weather.lastUpdatedMillis)}"
                else -> "Not updated yet"
            }
        )
    }
    val scope = rememberCoroutineScope()

    suspend fun load(showLoading: Boolean) {
        if (showLoading) loading = true
        error = null
        val result = try {
            loadDetail()
        } catch (e: Exception) {
            ForecastDetail(city = currentWeather.city, error = e.message ?: "Unable to load forecast")
        }
        detail = result
        error = result.error
        loading = false
    }

    LaunchedEffect(weather.city, settings.useManualCity, settings.manualCity) {
        load(showLoading = true)
    }

    fun doRefresh() {
        if (refreshState == RefreshUiState.LOADING) return
        scope.launch {
            refreshState = RefreshUiState.LOADING
            statusMessage = "Refreshing..."
            val updated = try {
                refreshWeather()
            } catch (e: Exception) {
                currentWeather.copy(error = e.message ?: "Refresh failed")
            }
            currentWeather = if (updated.error != null && currentWeather.isLoaded) {
                updated.copy(
                    // keep last known good data but mark error and do not advance timestamp
                    city = if (updated.city.isNotBlank() && updated.city != "Loading...") updated.city else currentWeather.city,
                    condition = currentWeather.condition,
                    tempF = currentWeather.tempF,
                    highF = currentWeather.highF,
                    lowF = currentWeather.lowF,
                    weatherCode = currentWeather.weatherCode,
                    isDay = currentWeather.isDay,
                    isLoaded = true,
                    lastUpdatedMillis = currentWeather.lastUpdatedMillis
                )
            } else {
                updated
            }
            val resultDetail = try {
                loadDetail()
            } catch (e: Exception) {
                ForecastDetail(city = currentWeather.city, error = e.message ?: "Unable to load forecast")
            }
            detail = resultDetail
            error = resultDetail.error
            if (updated.error != null) {
                refreshState = RefreshUiState.ERROR
                statusMessage = if (currentWeather.isLoaded) {
                    "Update failed. Showing last known data."
                } else {
                    "Weather unavailable. Check network or location."
                }
            } else {
                refreshState = RefreshUiState.SUCCESS
                statusMessage = "Updated ${formatUpdatedTime(currentWeather.lastUpdatedMillis)}"
            }
            loading = false
            onRefresh()
        }
    }

    val panelShape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
    val panelFill = Brush.verticalGradient(
        listOf(Color(0xEE2B2F36), Color(0xF2181B20), Color(0xF2101215))
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0x99000000))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.72f)
                .clip(panelShape)
                .background(panelFill)
                .border(1.dp, Color(0x66FFFFFF), panelShape)
                .clickable(enabled = false) {}
        ) {
            // Inner top highlight (handle-free)
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0x22FFFFFF))
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            currentWeather.city.ifBlank { "Weather" },
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (currentWeather.isLoaded) currentWeather.condition else "Loading...",
                            color = Color(0xFFCCCCCC),
                            fontSize = 12.sp
                        )
                    }
                    TextButton(onClick = { doRefresh() }, enabled = refreshState != RefreshUiState.LOADING) {
                        Text(
                            if (refreshState == RefreshUiState.LOADING) "Refreshing..." else "Refresh",
                            color = Color(0xFFA6D84A),
                            fontSize = 13.sp
                        )
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = Color(0xFFD8DDE3), fontSize = 13.sp)
                    }
                }

                // Last updated / status
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)) {
                    if (refreshState == RefreshUiState.LOADING) {
                        CircularProgressIndicator(modifier = Modifier.size(12.dp), color = SenseColors.SenseGreen, strokeWidth = 1.5.dp)
                        Spacer(Modifier.width(6.dp))
                    }
                    val statusColor = when (refreshState) {
                        RefreshUiState.ERROR -> Color(0xFFFFCC80)
                        RefreshUiState.LOADING -> Color(0xFFBBDDB0)
                        else -> Color(0xFF9FB0A0)
                    }
                    Text(statusMessage, color = statusColor, fontSize = 11.sp)
                }

                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Now", "Hourly", "4-Day").forEachIndexed { i, label ->
                        val selected = tab == i
                        Box(
                            Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) Color(0xFF2A2E34) else Color.Transparent)
                                .clickable { tab = i },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                label,
                                color = if (selected) Color.White else Color(0xFFBFC6CF),
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                            if (selected) {
                                Box(
                                    Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .height(2.dp)
                                        .background(Color(0xFF7DBA2F))
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                if (loading) {
                    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = SenseColors.SenseGreen)
                    }
                    return@Column
                }

                val d = detail
                if (d == null || (error != null && !currentWeather.isLoaded)) {
                    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(error ?: "No forecast data", color = Color(0xFFFFCC80), fontSize = 13.sp)
                            Spacer(Modifier.height(8.dp))
                            TextButton(onClick = { doRefresh() }) { Text("Retry", color = SenseColors.SenseGreen) }
                        }
                    }
                    return@Column
                }

                when (tab) {
                    0 -> NowTab(currentWeather = currentWeather, detail = d, tempUnit = tempUnit)
                    1 -> HourlyTab(d, tempUnit)
                    2 -> DailyTab(d, tempUnit)
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.NowTab(currentWeather: WeatherState, detail: ForecastDetail, tempUnit: String) {
    val src = if (currentWeather.isLoaded) currentWeather else detail.current
    val loaded = src.isLoaded
    val condition = if (loaded) src.condition else "--"
    val high = safeTemp(src.highF, tempUnit, loaded)
    val low = safeTemp(src.lowF, tempUnit, loaded)
    val feelsLike = detail.feelsLikeF?.let { formatTemp(it, tempUnit) } ?: "--"
    val humidity = detail.humidity?.let { "${it}%" } ?: "--"
    val wind = detail.windMph?.let { "${it} mph" } ?: "--"

    Column(Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(safeTemp(src.tempF, tempUnit, loaded), color = Color.White, fontSize = 54.sp, fontWeight = FontWeight.Light)
        Text(condition, color = Color(0xFFEAEAEA), fontSize = 16.sp)
        Text("H $high  L $low", color = Color(0xFFCCCCCC), fontSize = 14.sp)
        Spacer(Modifier.height(6.dp))
        InfoRow("Feels like", feelsLike)
        InfoRow("Humidity", humidity)
        InfoRow("Wind", wind)
        Spacer(Modifier.weight(1f))
        Text("Powered by Open-Meteo", color = Color(0xFF888888), fontSize = 10.sp)
    }
}

@Composable
private fun ColumnScope.HourlyTab(detail: ForecastDetail, tempUnit: String) {
    if (detail.hourly.isEmpty()) {
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            Text("No hourly data", color = Color(0xFFCCCCCC))
        }
        return
    }
    LazyRow(
        modifier = Modifier.fillMaxWidth().weight(1f),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(detail.hourly) { h ->
            Column(
                modifier = Modifier
                    .width(72.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF262A30))
                    .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(12.dp))
                    .padding(vertical = 10.dp, horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(formatHour(h.time), color = Color(0xFFDDDDDD), fontSize = 11.sp)
                Spacer(Modifier.height(8.dp))
                Text(formatTemp(h.tempF, tempUnit), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text(conditionLabel(h.weatherCode), color = Color(0xFFBBBBBB), fontSize = 9.sp, maxLines = 2, lineHeight = 11.sp)
            }
        }
    }
    Text("Next 24 hours", color = Color(0xFF888888), fontSize = 10.sp)
}

@Composable
private fun ColumnScope.DailyTab(detail: ForecastDetail, tempUnit: String) {
    if (detail.daily.isEmpty()) {
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            Text("No daily data", color = Color(0xFFCCCCCC))
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxWidth().weight(1f),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(detail.daily) { d ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF262A30))
                    .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(formatDay(d.date), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(72.dp))
                Text(conditionLabel(d.weatherCode), color = Color(0xFFCCCCCC), fontSize = 12.sp, modifier = Modifier.weight(1f))
                Text("H ${formatTemp(d.highF, tempUnit)}", color = Color(0xFFF2F2F2), fontSize = 13.sp)
                Spacer(Modifier.width(10.dp))
                Text("L ${formatTemp(d.lowF, tempUnit)}", color = Color(0xFFAAAAAA), fontSize = 13.sp)
            }
        }
    }
    Text("4-day forecast", color = Color(0xFF888888), fontSize = 10.sp)
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF262A30))
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(label, color = Color(0xFFBBBBBB), fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(value, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun CityPickerDialog(
    currentCity: String,
    currentManualCity: String,
    useManualCity: Boolean,
    onDismiss: () -> Unit,
    onUseManualCity: (String) -> Unit,
    onUseDeviceLocation: () -> Unit
) {
    var city by remember(currentManualCity, currentCity) { mutableStateOf(currentManualCity.ifBlank { currentCity }) }
    val panelShape = RoundedCornerShape(16.dp)
    val panelFill = Brush.verticalGradient(
        listOf(Color(0xEE2B2F36), Color(0xF2181B20), Color(0xF2101215))
    )
    Box(
        Modifier.fillMaxSize().background(Color(0x99000000)).clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth()
                .clip(panelShape)
                .background(panelFill)
                .border(1.dp, Color(0x66FFFFFF), panelShape)
                .clickable(enabled = false) {}
        ) {
            // Inner top highlight
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0x22FFFFFF))
            )
            Column(modifier = Modifier.padding(18.dp)) {
                Text("Location", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier
                        .width(72.dp)
                        .height(2.dp)
                        .background(Color(0xFF7DBA2F))
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    if (useManualCity) "Using manual city" else "Using device location",
                    color = SenseColors.SenseGreen,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("City name") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = SenseColors.SenseGreen,
                        unfocusedBorderColor = Color(0xFF666666),
                        focusedLabelColor = SenseColors.SenseGreen,
                        unfocusedLabelColor = Color(0xFFAAAAAA),
                        cursorColor = SenseColors.SenseGreen
                    )
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF3A3F46))
                            .border(1.dp, Color(0xFF7DBA2F), RoundedCornerShape(10.dp))
                            .clickable { if (city.isNotBlank()) onUseManualCity(city.trim()) }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Use City", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Box(
                        Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF2A2E34))
                            .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(10.dp))
                            .clickable(onClick = onUseDeviceLocation)
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Device Location", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text("Cancel", color = Color(0xFFD8DDE3), fontSize = 12.sp)
                }
            }
        }
    }
}

private fun formatHour(iso: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
        val date = parser.parse(iso) ?: return iso.takeLast(5)
        SimpleDateFormat("ha", Locale.getDefault()).format(date)
    } catch (_: Exception) {
        iso.takeLast(5)
    }
}

private fun formatDay(iso: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = parser.parse(iso) ?: return iso
        SimpleDateFormat("EEE", Locale.getDefault()).format(date)
    } catch (_: Exception) {
        iso
    }
}

private fun formatUpdatedTime(millis: Long): String {
    if (millis <= 0L) return "unknown"
    return try {
        DateFormat.getTimeInstance(DateFormat.SHORT, Locale.getDefault()).format(Date(millis))
    } catch (_: Exception) {
        ""
    }
}
