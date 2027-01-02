package com.aisense.launcher.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aisense.launcher.data.weather.WeatherState
import com.aisense.launcher.ui.clock.SenseFlipClock
import com.aisense.launcher.ui.theme.SenseColors
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val headlinesClient by lazy { HttpClient(Android) }

@Composable
fun SenseHeadlinesWidget(
    weather: WeatherState,
    unlockTick: Long,
    clockRollback: Boolean,
    onWeatherIconClick: () -> Unit,
    onTemperatureClick: () -> Unit,
    onCityClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var headlines by remember { mutableStateOf<List<String>>(emptyList()) }
    var index by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val result = withContext(Dispatchers.IO) { fetchNprHeadlines() }
        if (result.isNotEmpty()) {
            headlines = result
            error = false
        } else {
            error = true
        }
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0x5522252A))
            .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(10.dp))
    ) {
        // Compact clock/weather area
        Box(Modifier.fillMaxWidth().weight(1f)) {
            SenseFlipClock(
                weather = weather,
                unlockTick = unlockTick,
                clockRollback = clockRollback,
                onWeatherIconClick = onWeatherIconClick,
                onTemperatureClick = onTemperatureClick,
                onCityClick = onCityClick,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Sense-style dark metal RSS news ticker strip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF4A4F57), Color(0xFF23272D), Color(0xFF14171B))
                    )
                )
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .align(Alignment.TopCenter)
                    .background(Color(0x88FFFFFF))
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .align(Alignment.BottomCenter)
                    .background(Color(0x33000000))
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(Color(0xFF2F343A))
                        .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(7.dp))
                        .clickable {
                            if (headlines.isNotEmpty()) index = (index - 1 + headlines.size) % headlines.size
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("<", color = Color(0xFFA6D84A), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text("TOP STORIES", color = Color(0xFFA6D84A), fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text(
                        text = when {
                            headlines.isNotEmpty() -> headlines[index % headlines.size]
                            error -> "Headlines unavailable"
                            else -> "Loading headlines..."
                        },
                        color = Color(0xFFF2F2F2),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(Color(0xFF2F343A))
                        .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(7.dp))
                        .clickable {
                            if (headlines.isNotEmpty()) index = (index + 1) % headlines.size
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(">", color = Color(0xFFA6D84A), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

private suspend fun fetchNprHeadlines(): List<String> {
    return try {
        val xml = headlinesClient.get("https://feeds.npr.org/1001/rss.xml").bodyAsText()
        parseRssTitles(xml).take(10)
    } catch (_: Exception) {
        try {
            val xml = headlinesClient.get("https://rss.nytimes.com/services/xml/rss/nyt/HomePage.xml").bodyAsText()
            parseRssTitles(xml).take(10)
        } catch (_: Exception) {
            emptyList()
        }
    }
}

internal fun parseRssTitles(xml: String): List<String> {
    val titleRegex = Regex("<title>(?:<!\\[CDATA\\[)?(.*?)(?:\\]\\]>)?</title>", RegexOption.IGNORE_CASE)
    return titleRegex.findAll(xml)
        .map { it.groupValues[1].trim() }
        .filter { it.isNotBlank() && !it.equals("NPR Topics: News", ignoreCase = true) && !it.equals("NYT > Top Stories", ignoreCase = true) }
        .distinct()
        .toList()
}
