package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent

abstract class LuxeWidgetProvider : AppWidgetProvider() {
    override fun onEnabled(context: Context) {
        WidgetScheduler.ensureScheduled(context)
        WidgetScheduler.enqueueWeather(context, replace = false)
    }

    override fun onDisabled(context: Context) {
        WidgetScheduler.ensureScheduled(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == AppWidgetManager.ACTION_APPWIDGET_UPDATE ||
            intent.action == AppWidgetManager.ACTION_APPWIDGET_OPTIONS_CHANGED
        ) {
            WidgetScheduler.ensureScheduled(context)
        }
    }
}

class BatteryWidgetProvider : LuxeWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetRenderer.updateBattery(context, appWidgetIds)
    }
}

class MoonWidgetProvider : LuxeWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetRenderer.updateMoon(context, appWidgetIds)
    }
}

class MusicWidgetProvider : LuxeWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            MusicWidgetState.ACTION_UPDATE -> {
                val snapshot = MusicSnapshot(
                    title = intent.getStringExtra(MusicWidgetState.EXTRA_TITLE) ?: "NO MEDIA",
                    artist = intent.getStringExtra(MusicWidgetState.EXTRA_ARTIST) ?: "--",
                    isPlaying = intent.getBooleanExtra(MusicWidgetState.EXTRA_PLAYING, false),
                    progressMs = intent.getLongExtra(MusicWidgetState.EXTRA_PROGRESS, 0L),
                    durationMs = intent.getLongExtra(MusicWidgetState.EXTRA_DURATION, 0L)
                )
                MusicWidgetState.save(context, snapshot)
                WidgetRenderer.updateMusic(context, snapshot = snapshot)
            }
            MusicWidgetState.ACTION_CONTROL -> {
                val command = intent.getStringExtra(MusicWidgetState.EXTRA_COMMAND) ?: return
                val serviceIntent = Intent(MusicWidgetState.ACTION_SERVICE_CONTROL).apply {
                    setPackage(context.packageName)
                    putExtra(MusicWidgetState.EXTRA_COMMAND, command)
                }
                context.sendBroadcast(serviceIntent)
            }
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetRenderer.updateMusic(context, appWidgetIds)
    }
}

class SunWidgetProvider : LuxeWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetRenderer.updateSun(context, appWidgetIds)
        WidgetScheduler.enqueueWeather(context, replace = false)
    }
}

class ClockWidgetProvider : LuxeWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetRenderer.updateClock(context, appWidgetIds)
        if (WeatherRepository.isStale(context)) {
            WidgetScheduler.enqueueWeather(context, replace = false)
        }
    }
}

class StatsWidgetProvider : LuxeWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetRenderer.updateStats(context, appWidgetIds)
    }
}

class ChronosWidgetProvider : LuxeWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetRenderer.updateChronos(context, appWidgetIds)
        if (WeatherRepository.isStale(context)) {
            WidgetScheduler.enqueueWeather(context, replace = false)
        }
    }
}

class WeatherWidgetProvider : LuxeWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetRenderer.updateWeather(context, appWidgetIds)
        if (WeatherRepository.isStale(context)) {
            WidgetScheduler.enqueueWeather(context, replace = true)
        }
    }
}
