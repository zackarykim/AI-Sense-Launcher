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
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(Color(0x993A3A3A), Color(0xB31A1A1A))))
            .border(1.dp, Color(0x1FFFFFFF), RoundedCornerShape(12.dp))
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

        // Glossy dark-bordered RSS news ticker strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF3A3E44), Color(0xFF1A1D21), Color(0xFF101215))
                    )
                )
                .border(1.dp, Color(0xFF555A60))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF2A2E34))
                    .clickable {
                        if (headlines.isNotEmpty()) index = (index - 1 + headlines.size) % headlines.size
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("<", color = SenseColors.SenseGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text("TOP STORIES", color = SenseColors.SenseGreen, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text(
                    text = when {
                        headlines.isNotEmpty() -> headlines[index % headlines.size]
                        error -> "Headlines unavailable"
                        else -> "Loading headlines..."
                    },
                    color = Color(0xFFF0F0F0),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF2A2E34))
                    .clickable {
                        if (headlines.isNotEmpty()) index = (index + 1) % headlines.size
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(">", color = SenseColors.SenseGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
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
