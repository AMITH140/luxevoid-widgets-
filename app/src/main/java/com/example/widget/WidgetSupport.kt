package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R

internal const val WIDGET_LOG_TAG = "LuxeWidgets"

internal fun Context.openAppPendingIntent(requestCode: Int): PendingIntent {
    val intent = Intent(this, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    return PendingIntent.getActivity(
        this,
        requestCode,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}

internal fun AppWidgetManager.safeUpdate(
    context: Context,
    appWidgetId: Int,
    layoutId: Int,
    bind: (RemoteViews) -> Unit
) {
    try {
        val views = RemoteViews(context.packageName, layoutId)
        bind(views)
        updateAppWidget(appWidgetId, views)
    } catch (t: Throwable) {
        Log.e(WIDGET_LOG_TAG, "Failed to update widget $appWidgetId with layout $layoutId", t)
        try {
            val fallback = RemoteViews(context.packageName, layoutId)
            fallback.setOnClickPendingIntent(R.id.widget_root, context.openAppPendingIntent(appWidgetId))
            updateAppWidget(appWidgetId, fallback)
        } catch (fallbackError: Throwable) {
            Log.e(WIDGET_LOG_TAG, "Fallback widget update failed for $appWidgetId", fallbackError)
        }
    }
}

internal fun widgetIds(context: Context, provider: Class<*>): IntArray {
    val manager = AppWidgetManager.getInstance(context)
    return manager.getAppWidgetIds(ComponentName(context, provider))
}

internal fun hasAnyWidgets(context: Context): Boolean {
    return PROVIDERS.any { widgetIds(context, it).isNotEmpty() }
}

internal val PROVIDERS = listOf(
    BatteryWidgetProvider::class.java,
    MoonWidgetProvider::class.java,
    MusicWidgetProvider::class.java,
    SunWidgetProvider::class.java,
    ClockWidgetProvider::class.java,
    WeatherWidgetProvider::class.java,
    StatsWidgetProvider::class.java,
    ChronosWidgetProvider::class.java
)
