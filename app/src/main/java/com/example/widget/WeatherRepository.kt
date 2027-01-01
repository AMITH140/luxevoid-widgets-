package com.example.widget

import android.content.Context
import com.example.R
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

data class WeatherSnapshot(
    val temperatureC: Int,
    val feelsLikeC: Int,
    val highC: Int,
    val lowC: Int,
    val condition: String,
    val iconRes: Int,
    val fetchedAtMillis: Long
) {
    val temperatureLabel: String get() = "${temperatureC}°"
    val feelsLikeLabel: String get() = "${feelsLikeC}°"
    val highLabel: String get() = "${highC}°"
    val lowLabel: String get() = "${lowC}°"
    val chronosTempLabel: String get() = "${temperatureC}°C"
}

object WeatherRepository {
    private const val PREFS = "luxe_weather"
    private const val KEY_TEMP = "temp"
    private const val KEY_FEELS = "feels"
    private const val KEY_HIGH = "high"
    private const val KEY_LOW = "low"
    private const val KEY_CODE = "code"
    private const val KEY_FETCHED = "fetched"
    private const val MAX_AGE_MS = 45 * 60 * 1000L

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    fun cached(context: Context): WeatherSnapshot {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_TEMP)) return placeholder()
        val code = prefs.getInt(KEY_CODE, 3)
        return WeatherSnapshot(
            temperatureC = prefs.getInt(KEY_TEMP, 0),
            feelsLikeC = prefs.getInt(KEY_FEELS, 0),
            highC = prefs.getInt(KEY_HIGH, 0),
            lowC = prefs.getInt(KEY_LOW, 0),
            condition = conditionFor(code),
            iconRes = iconFor(code),
            fetchedAtMillis = prefs.getLong(KEY_FETCHED, 0L)
        )
    }

    fun isStale(context: Context, now: Long = System.currentTimeMillis()): Boolean {
        val fetched = cached(context).fetchedAtMillis
        return fetched == 0L || now - fetched > MAX_AGE_MS
    }

    fun refresh(context: Context): WeatherSnapshot {
        val point = LocationResolver.resolve(context)
        val url =
            "https://api.open-meteo.com/v1/forecast?latitude=${point.latitude}&longitude=${point.longitude}" +
                "&current=temperature_2m,apparent_temperature,weather_code" +
                "&daily=temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=1"
        val request = Request.Builder().url(url).get().build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("Weather request failed: ${response.code}")
            }
            val body = response.body?.string().orEmpty()
            val snapshot = parse(body)
            persist(context, snapshot, weatherCode(body))
            return snapshot
        }
    }

    fun parse(json: String, fetchedAtMillis: Long = System.currentTimeMillis()): WeatherSnapshot {
        val root = JSONObject(json)
        val current = root.getJSONObject("current")
        val daily = root.getJSONObject("daily")
        val code = current.optInt("weather_code", 3)
        return WeatherSnapshot(
            temperatureC = current.getDouble("temperature_2m").roundToInt(),
            feelsLikeC = current.getDouble("apparent_temperature").roundToInt(),
            highC = daily.getJSONArray("temperature_2m_max").getDouble(0).roundToInt(),
            lowC = daily.getJSONArray("temperature_2m_min").getDouble(0).roundToInt(),
            condition = conditionFor(code),
            iconRes = iconFor(code),
            fetchedAtMillis = fetchedAtMillis
        )
    }

    fun conditionFor(code: Int): String = when (code) {
        0 -> "CLEAR"
        1 -> "MAINLY CLEAR"
        2 -> "PARTLY CLOUDY"
        3 -> "CLOUDY"
        45, 48 -> "FOG"
        51, 53, 55, 56, 57 -> "DRIZZLE"
        61, 63, 65, 66, 67, 80, 81, 82 -> "RAIN"
        71, 73, 75, 77, 85, 86 -> "SNOW"
        95, 96, 99 -> "STORM"
        else -> "CLOUDY"
    }

    fun iconFor(code: Int): Int = when (code) {
        0, 1 -> R.drawable.ic_sun
        2 -> R.drawable.ic_cloud
        71, 73, 75, 77, 85, 86 -> R.drawable.ic_moon
        else -> R.drawable.ic_cloud
    }

    private fun persist(context: Context, snapshot: WeatherSnapshot, code: Int) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt(KEY_TEMP, snapshot.temperatureC)
            .putInt(KEY_FEELS, snapshot.feelsLikeC)
            .putInt(KEY_HIGH, snapshot.highC)
            .putInt(KEY_LOW, snapshot.lowC)
            .putInt(KEY_CODE, code)
            .putLong(KEY_FETCHED, snapshot.fetchedAtMillis)
            .apply()
    }

    private fun weatherCode(json: String): Int =
        JSONObject(json).getJSONObject("current").optInt("weather_code", 3)

    private fun placeholder() = WeatherSnapshot(
        temperatureC = 0,
        feelsLikeC = 0,
        highC = 0,
        lowC = 0,
        condition = "UPDATING",
        iconRes = R.drawable.ic_cloud,
        fetchedAtMillis = 0L
    )
}
