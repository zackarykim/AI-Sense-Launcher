package com.aisense.launcher.data.weather

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.Locale
import kotlin.coroutines.resume

@Serializable
data class GeoResponse(val results: List<GeoResult>? = null)

@Serializable
data class GeoResult(
    val name: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val country: String? = null,
    @SerialName("admin1") val admin1: String? = null
)

@Serializable
data class ForecastResponse(
    val current: CurrentWeather? = null,
    val daily: DailyWeather? = null
)

@Serializable
data class CurrentWeather(
    @SerialName("temperature_2m") val temperature: Double = 0.0,
    @SerialName("weather_code") val weatherCode: Int = 0,
    @SerialName("is_day") val isDay: Int = 1
)

@Serializable
data class DailyWeather(
    @SerialName("temperature_2m_max") val max: List<Double> = emptyList(),
    @SerialName("temperature_2m_min") val min: List<Double> = emptyList(),
    @SerialName("weather_code") val weatherCode: List<Int> = emptyList()
)

data class WeatherState(
    val city: String = "Loading...",
    val condition: String = "-",
    val tempF: Int = 0,
    val highF: Int = 0,
    val lowF: Int = 0,
    val weatherCode: Int = 0,
    val isDay: Boolean = true,
    val isLoaded: Boolean = false,
    val error: String? = null
)

enum class WeatherKind { SUNNY, CLEAR_NIGHT, CLOUDY, RAIN, THUNDER, SNOW, FOG, UNKNOWN }

fun weatherKindFromCode(code: Int, isDay: Boolean): WeatherKind = when (code) {
    0 -> if (isDay) WeatherKind.SUNNY else WeatherKind.CLEAR_NIGHT
    1, 2 -> if (isDay) WeatherKind.SUNNY else WeatherKind.CLEAR_NIGHT
    3 -> WeatherKind.CLOUDY
    45, 48 -> WeatherKind.FOG
    51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> WeatherKind.RAIN
    71, 73, 75, 77, 85, 86 -> WeatherKind.SNOW
    95, 96, 99 -> WeatherKind.THUNDER
    else -> WeatherKind.UNKNOWN
}

fun conditionLabel(code: Int): String = when (code) {
    0 -> "Clear"
    1 -> "Mostly clear"
    2 -> "Partly cloudy"
    3 -> "Overcast"
    45, 48 -> "Fog"
    51, 53, 55 -> "Drizzle"
    56, 57 -> "Freezing drizzle"
    61 -> "Light rain"
    63 -> "Rain"
    65 -> "Heavy rain"
    66, 67 -> "Freezing rain"
    71 -> "Light snow"
    73 -> "Snow"
    75 -> "Heavy snow"
    77 -> "Snow grains"
    80, 81, 82 -> "Showers"
    85, 86 -> "Snow showers"
    95 -> "Thunderstorm"
    96, 99 -> "Thunderstorm hail"
    else -> "Unknown"
}

class WeatherRepository(private val context: Context) {
    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true; isLenient = true })
        }
    }

    suspend fun fetchByManualCity(city: String): WeatherState = withContext(Dispatchers.IO) {
        try {
            val geo: GeoResponse = client.get("https://geocoding-api.open-meteo.com/v1/search") {
                parameter("name", city)
                parameter("count", 1)
                parameter("language", "en")
                parameter("format", "json")
            }.body()
            val result = geo.results?.firstOrNull() ?: return@withContext WeatherState(
                city = city, condition = "City not found", error = "not_found"
            )
            fetchForecast(result.latitude, result.longitude, result.name)
        } catch (e: Exception) {
            WeatherState(city = city, condition = "Unavailable", error = e.message)
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchByDeviceLocation(fallbackCity: String = "San Francisco"): WeatherState = withContext(Dispatchers.IO) {
        try {
            val fused = LocationServices.getFusedLocationProviderClient(context)
            val loc = withTimeoutOrNull(4000L) { getCurrentLocation(fused) }
            val resolvedLoc = loc ?: withTimeoutOrNull(2000L) {
                // try last known as quick fallback
                suspendCancellableCoroutine<android.location.Location?> { cont ->
                    fused.lastLocation
                        .addOnSuccessListener { cont.resume(it) }
                        .addOnFailureListener { cont.resume(null) }
                        .addOnCanceledListener { cont.resume(null) }
                }
            }
            if (resolvedLoc != null) {
                val city = withTimeoutOrNull(2000L) { reverseGeocode(resolvedLoc.latitude, resolvedLoc.longitude) } ?: fallbackCity
                return@withContext fetchForecast(resolvedLoc.latitude, resolvedLoc.longitude, city)
            }
            // fallback to manual/default city
            fetchByManualCity(fallbackCity)
        } catch (e: Exception) {
            try { fetchByManualCity(fallbackCity) } catch (_: Exception) {
                WeatherState(city = fallbackCity, condition = "Unavailable", error = e.message)
            }
        }
    }

    private suspend fun fetchForecast(lat: Double, lon: Double, city: String): WeatherState {
        val resp: ForecastResponse = client.get("https://api.open-meteo.com/v1/forecast") {
            parameter("latitude", lat)
            parameter("longitude", lon)
            parameter("current", "temperature_2m,weather_code,is_day")
            parameter("daily", "temperature_2m_max,temperature_2m_min,weather_code")
            parameter("temperature_unit", "fahrenheit")
            parameter("timezone", "auto")
            parameter("forecast_days", 1)
        }.body()
        val current = resp.current
        val daily = resp.daily
        val code = current?.weatherCode ?: daily?.weatherCode?.firstOrNull() ?: 0
        return WeatherState(
            city = city,
            condition = conditionLabel(code),
            tempF = (current?.temperature ?: 0.0).toInt(),
            highF = (daily?.max?.firstOrNull() ?: current?.temperature ?: 0.0).toInt(),
            lowF = (daily?.min?.firstOrNull() ?: current?.temperature ?: 0.0).toInt(),
            weatherCode = code,
            isDay = (current?.isDay ?: 1) == 1,
            isLoaded = true
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun getCurrentLocation(client: com.google.android.gms.location.FusedLocationProviderClient): android.location.Location? {
        return try {
            suspendCancellableCoroutine { cont ->
                val cts = CancellationTokenSource()
                client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                    .addOnSuccessListener { cont.resume(it) }
                    .addOnFailureListener { cont.resume(null) }
                    .addOnCanceledListener { cont.resume(null) }
                cont.invokeOnCancellation { cts.cancel() }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun reverseGeocode(lat: Double, lon: Double): String? {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            @Suppress("DEPRECATION")
            val list = geocoder.getFromLocation(lat, lon, 1)
            val addr = list?.firstOrNull()
            addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea
        } catch (_: Exception) {
            null
        }
    }
}

