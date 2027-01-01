package com.example.widget

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class WeatherUpdateWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        return try {
            WeatherRepository.refresh(applicationContext)
            WidgetRenderer.updateWeather(applicationContext)
            WidgetRenderer.updateChronos(applicationContext)
            WidgetRenderer.updateClock(applicationContext)
            WidgetRenderer.updateSun(applicationContext)
            Result.success()
        } catch (t: Throwable) {
            Log.w(WIDGET_LOG_TAG, "Weather refresh failed", t)
            if (runAttemptCount < 3) Result.retry() else Result.success()
        }
    }
}
