package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object WidgetScheduler {
    const val ACTION_TICK = "com.avero.luxewidgets.WIDGET_TICK"
    private const val ALARM_REQUEST = 7101
    private const val WEATHER_WORK = "luxe_weather_refresh"
    private const val WEATHER_PERIODIC = "luxe_weather_periodic"
    private const val INTERVAL_MS = 15 * 60 * 1000L

    fun ensureScheduled(context: Context) {
        val appContext = context.applicationContext
        if (hasAnyWidgets(appContext)) {
            scheduleAlarm(appContext)
            enqueueWeather(appContext, replace = false)
        } else {
            cancel(appContext)
        }
    }

    fun refreshAll(context: Context) {
        val appContext = context.applicationContext
        WidgetRenderer.updateAll(appContext)
        if (WeatherRepository.isStale(appContext) || widgetIds(appContext, WeatherWidgetProvider::class.java).isNotEmpty() ||
            widgetIds(appContext, ChronosWidgetProvider::class.java).isNotEmpty() ||
            widgetIds(appContext, ClockWidgetProvider::class.java).isNotEmpty()
        ) {
            enqueueWeather(appContext, replace = true)
        }
    }

    fun enqueueWeather(context: Context, replace: Boolean) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val oneTime = OneTimeWorkRequestBuilder<WeatherUpdateWorker>()
            .setConstraints(constraints)
            .build()
        workManager(context)?.enqueueUniqueWork(
            WEATHER_WORK,
            if (replace) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP,
            oneTime
        )
        val periodic = PeriodicWorkRequestBuilder<WeatherUpdateWorker>(30, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()
        workManager(context)?.enqueueUniquePeriodicWork(
            WEATHER_PERIODIC,
            ExistingPeriodicWorkPolicy.KEEP,
            periodic
        )
    }

    private fun scheduleAlarm(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        alarmManager.setInexactRepeating(
            AlarmManager.ELAPSED_REALTIME,
            SystemClock.elapsedRealtime() + INTERVAL_MS,
            INTERVAL_MS,
            tickIntent(context)
        )
    }

    private fun cancel(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager?.cancel(tickIntent(context))
        workManager(context)?.cancelUniqueWork(WEATHER_WORK)
        workManager(context)?.cancelUniqueWork(WEATHER_PERIODIC)
    }

    private fun workManager(context: Context) = try {
        WorkManager.getInstance(context.applicationContext)
    } catch (_: Throwable) {
        null
    }

    private fun tickIntent(context: Context): PendingIntent {
        val intent = Intent(context, WidgetTickReceiver::class.java).setAction(ACTION_TICK)
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
