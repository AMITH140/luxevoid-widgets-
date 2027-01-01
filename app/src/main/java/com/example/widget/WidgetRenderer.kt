package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import com.example.R

object WidgetRenderer {
    fun updateAll(context: Context) {
        updateBattery(context)
        updateMoon(context)
        updateMusic(context)
        updateSun(context)
        updateClock(context)
        updateWeather(context)
        updateStats(context)
        updateChronos(context)
    }

    fun updateBattery(context: Context, ids: IntArray = widgetIds(context, BatteryWidgetProvider::class.java)) {
        val manager = AppWidgetManager.getInstance(context)
        val snapshot = BatteryStats.read(context)
        ids.forEach { id ->
            manager.safeUpdate(context, id, R.layout.widget_battery) { views ->
                views.setTextViewText(R.id.batteryLevelSmall, "${snapshot.percent}%")
                views.setTextViewText(R.id.batteryLevelLarge, "${snapshot.percent}%")
                views.setProgressBar(R.id.batteryProgress, 100, snapshot.percent, false)
                views.setTextViewText(R.id.batteryStatus, snapshot.statusLabel)
                views.setTextViewText(R.id.batteryPower, snapshot.powerLabel)
                views.setTextViewText(R.id.batteryTime, snapshot.remainingLabel)
                views.setOnClickPendingIntent(R.id.widget_root, context.openAppPendingIntent(id))
            }
        }
    }

    fun updateMoon(context: Context, ids: IntArray = widgetIds(context, MoonWidgetProvider::class.java)) {
        val manager = AppWidgetManager.getInstance(context)
        val snapshot = MoonPhase.snapshot()
        ids.forEach { id ->
            manager.safeUpdate(context, id, R.layout.widget_moon) { views ->
                views.setTextViewText(R.id.moonPhase, snapshot.phaseName)
                views.setTextViewText(R.id.moonIllumination, "ILLUMINATION ${snapshot.illuminationPercent}%")
                views.setOnClickPendingIntent(R.id.widget_root, context.openAppPendingIntent(id))
            }
        }
    }

    fun updateMusic(
        context: Context,
        ids: IntArray = widgetIds(context, MusicWidgetProvider::class.java),
        snapshot: MusicSnapshot = MusicWidgetState.load(context)
    ) {
        val manager = AppWidgetManager.getInstance(context)
        ids.forEach { id ->
            manager.safeUpdate(context, id, R.layout.widget_music) { views ->
                views.setTextViewText(R.id.songTitle, snapshot.title)
                views.setTextViewText(R.id.songArtist, snapshot.artist)
                views.setProgressBar(R.id.musicProgress, 100, snapshot.progressPercent, false)
                views.setImageViewResource(R.id.playPauseIcon, snapshot.playIcon)
                views.setTextViewText(R.id.musicElapsed, MusicWidgetState.formatTime(snapshot.progressMs))
                views.setTextViewText(R.id.musicDuration, MusicWidgetState.formatTime(snapshot.durationMs))
                views.setOnClickPendingIntent(R.id.btnPlayPause, musicControlIntent(context, "TOGGLE", 1))
                views.setOnClickPendingIntent(R.id.btnNext, musicControlIntent(context, "NEXT", 2))
                views.setOnClickPendingIntent(R.id.btnPrev, musicControlIntent(context, "PREV", 3))
                views.setOnClickPendingIntent(R.id.widget_root, context.openAppPendingIntent(id))
            }
        }
    }

    fun updateSun(context: Context, ids: IntArray = widgetIds(context, SunWidgetProvider::class.java)) {
        val manager = AppWidgetManager.getInstance(context)
        val point = LocationResolver.resolve(context)
        val snapshot = SunTimes.snapshot(point.latitude, point.longitude)
        ids.forEach { id ->
            manager.safeUpdate(context, id, R.layout.widget_sun) { views ->
                views.setTextViewText(R.id.sunriseTime, snapshot.sunriseLabel)
                views.setTextViewText(R.id.sunsetTime, snapshot.sunsetLabel)
                views.setOnClickPendingIntent(R.id.widget_root, context.openAppPendingIntent(id))
            }
        }
    }

    fun updateClock(context: Context, ids: IntArray = widgetIds(context, ClockWidgetProvider::class.java)) {
        val manager = AppWidgetManager.getInstance(context)
        val weather = WeatherRepository.cached(context)
        ids.forEach { id ->
            manager.safeUpdate(context, id, R.layout.widget_clock) { views ->
                views.setTextViewText(R.id.clockWeatherTemp, weather.temperatureLabel)
                views.setImageViewResource(R.id.clockWeatherIcon, weather.iconRes)
                views.setOnClickPendingIntent(R.id.widget_root, context.openAppPendingIntent(id))
            }
        }
    }

    fun updateWeather(context: Context, ids: IntArray = widgetIds(context, WeatherWidgetProvider::class.java)) {
        val manager = AppWidgetManager.getInstance(context)
        val weather = WeatherRepository.cached(context)
        ids.forEach { id ->
            manager.safeUpdate(context, id, R.layout.widget_weather) { views ->
                views.setTextViewText(R.id.weatherTemp, weather.temperatureLabel)
                views.setTextViewText(R.id.weatherCondition, weather.condition)
                views.setTextViewText(R.id.weatherFeelsLike, weather.feelsLikeLabel)
                views.setTextViewText(R.id.weatherHigh, weather.highLabel)
                views.setTextViewText(R.id.weatherLow, weather.lowLabel)
                views.setImageViewResource(R.id.weatherIcon, weather.iconRes)
                views.setOnClickPendingIntent(R.id.widget_root, context.openAppPendingIntent(id))
            }
        }
    }

    fun updateStats(context: Context, ids: IntArray = widgetIds(context, StatsWidgetProvider::class.java)) {
        val manager = AppWidgetManager.getInstance(context)
        val storage = DeviceStats.storage()
        val memory = DeviceStats.memory(context)
        ids.forEach { id ->
            manager.safeUpdate(context, id, R.layout.widget_stats) { views ->
                views.setTextViewText(R.id.storageStats, DeviceStats.formatStorage(storage))
                views.setProgressBar(R.id.storageProgress, 100, storage.percent, false)
                views.setTextViewText(R.id.ramStats, DeviceStats.formatMemory(memory))
                views.setProgressBar(R.id.ramProgress, 100, memory.percent, false)
                views.setOnClickPendingIntent(R.id.widget_root, context.openAppPendingIntent(id))
            }
        }
    }

    fun updateChronos(context: Context, ids: IntArray = widgetIds(context, ChronosWidgetProvider::class.java)) {
        val manager = AppWidgetManager.getInstance(context)
        val weather = WeatherRepository.cached(context)
        ids.forEach { id ->
            manager.safeUpdate(context, id, R.layout.widget_chronos) { views ->
                views.setImageViewResource(R.id.chronosWeatherIcon, weather.iconRes)
                views.setTextViewText(R.id.chronosWeatherTemp, weather.chronosTempLabel)
                views.setOnClickPendingIntent(R.id.widget_root, context.openAppPendingIntent(id))
            }
        }
    }

    private fun musicControlIntent(context: Context, command: String, requestCode: Int) =
        android.app.PendingIntent.getBroadcast(
            context,
            requestCode,
            android.content.Intent(context, MusicWidgetProvider::class.java).apply {
                action = MusicWidgetState.ACTION_CONTROL
                putExtra(MusicWidgetState.EXTRA_COMMAND, command)
            },
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )
}
